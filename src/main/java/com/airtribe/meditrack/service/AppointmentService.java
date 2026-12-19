package com.airtribe.meditrack.service;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillSummary;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * Appointment booking, cancellation, billing, notifications (Observer) and analytics.
 */
public class AppointmentService {

    /** Observer for appointment events. */
    @FunctionalInterface
    public interface AppointmentListener {
        void onEvent(String event, Appointment appointment);
    }

    private static final String HEADER = "id,doctorId,patientId,dateTime,status,reason";

    private final DataStore<Appointment> store = new DataStore<>();
    private final List<AppointmentListener> listeners = new CopyOnWriteArrayList<>();
    private final IdGenerator ids = IdGenerator.getInstance();
    private final DoctorService doctorService;
    private final PatientService patientService;
    private Timer reminderTimer;

    public AppointmentService(DoctorService doctorService, PatientService patientService) {
        this.doctorService = doctorService;
        this.patientService = patientService;
    }

    public void addListener(AppointmentListener listener) {
        listeners.add(listener);
    }

    private void notifyListeners(String event, Appointment a) {
        listeners.forEach(l -> l.onEvent(event, a));
    }

    public Appointment createAppointment(int doctorId, int patientId, LocalDateTime dateTime, String reason) {
        Doctor doctor = doctorService.getDoctorOrThrow(doctorId);
        Patient patient = patientService.getPatientOrThrow(patientId);
        if (!DateUtil.isWithinClinicHours(dateTime)) {
            throw new InvalidDataException("Appointment must be within clinic hours "
                    + Constants.CLINIC_OPEN_HOUR + ":00-" + Constants.CLINIC_CLOSE_HOUR + ":00");
        }
        boolean clash = store.findAll(a -> a.getDoctor().getId() == doctorId
                && a.getDateTime().equals(dateTime)
                && a.getStatus() != AppointmentStatus.CANCELLED).size() > 0;
        if (clash) {
            throw new InvalidDataException("Doctor already booked at " + DateUtil.format(dateTime));
        }
        Appointment a = new Appointment(ids.nextAppointmentId(), doctor, patient, dateTime,
                reason == null ? "" : CSVUtil.clean(reason));
        a.setStatus(AppointmentStatus.CONFIRMED);
        store.save(a);
        notifyListeners("CONFIRMED", a);
        return a;
    }

    public Appointment getAppointment(int id) throws AppointmentNotFoundException {
        return store.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException("Appointment not found: " + id));
    }

    public List<Appointment> getAllAppointments() {
        return store.findAllSorted(Appointment::compareTo);
    }

    public Appointment cancelAppointment(int id) throws AppointmentNotFoundException {
        Appointment a = getAppointment(id);
        if (a.getStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidDataException("Appointment already cancelled: " + id);
        }
        a.setStatus(AppointmentStatus.CANCELLED);
        notifyListeners("CANCELLED", a);
        return a;
    }

    /** Generates a bill through the factory; marks appointment completed. */
    public BillSummary generateBill(int appointmentId, Bill.BillType type) throws AppointmentNotFoundException {
        Appointment a = getAppointment(appointmentId);
        if (a.getStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidDataException("Cannot bill a cancelled appointment");
        }
        Bill bill = Bill.create(type, ids.nextBillId(), a);
        BillSummary summary = bill.generateBill(); // dynamic dispatch
        a.setStatus(AppointmentStatus.COMPLETED);
        return summary;
    }

    // ---------- Streams analytics ----------

    public Map<String, Long> appointmentsPerDoctor() {
        return store.findAll().stream()
                .collect(Collectors.groupingBy(a -> a.getDoctor().getName(), Collectors.counting()));
    }

    public Map<AppointmentStatus, Long> appointmentsByStatus() {
        return store.findAll().stream()
                .collect(Collectors.groupingBy(Appointment::getStatus, Collectors.counting()));
    }

    // ---------- Reminders (TimerTask) ----------

    /** Periodically prints reminders for upcoming confirmed appointments (next 24h). */
    public synchronized void startReminders(long periodMillis) {
        stopReminders();
        reminderTimer = new Timer("reminder-timer", true);
        reminderTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                LocalDateTime now = LocalDateTime.now();
                store.findAll(a -> a.getStatus() == AppointmentStatus.CONFIRMED
                                && a.getDateTime().isAfter(now)
                                && a.getDateTime().isBefore(now.plusHours(24)))
                        .forEach(a -> notifyListeners("REMINDER", a));
            }
        }, periodMillis, periodMillis);
    }

    public synchronized void stopReminders() {
        if (reminderTimer != null) {
            reminderTimer.cancel();
            reminderTimer = null;
        }
    }

    // ---------- Persistence ----------

    public void saveToCsv() throws IOException {
        List<String[]> rows = new ArrayList<>();
        for (Appointment a : store) {
            rows.add(new String[]{String.valueOf(a.getId()), String.valueOf(a.getDoctor().getId()),
                    String.valueOf(a.getPatient().getId()), DateUtil.format(a.getDateTime()),
                    a.getStatus().name(), CSVUtil.clean(a.getReason())});
        }
        CSVUtil.writeCsv(Constants.APPOINTMENT_CSV, HEADER, rows);
        CSVUtil.serialize(Constants.APPOINTMENT_SER, new ArrayList<>(store.findAll()));
    }

    public int loadFromCsv() throws IOException {
        int count = 0;
        for (String[] r : CSVUtil.readCsv(Constants.APPOINTMENT_CSV)) {
            int id = Validator.parseInt(r[0], "id");
            Doctor d = doctorService.getDoctorOrThrow(Validator.parseInt(r[1], "doctorId"));
            Patient p = patientService.getPatientOrThrow(Validator.parseInt(r[2], "patientId"));
            Appointment a = new Appointment(id, d, p, DateUtil.parse(r[3]), r[5]);
            a.setStatus(AppointmentStatus.valueOf(r[4]));
            store.save(a);
            ids.syncAppointment(id);
            count++;
        }
        return count;
    }

    /** Reads the serialized backup of appointments (demonstrates deserialization). */
    public List<Appointment> readSerializedBackup() throws IOException, ClassNotFoundException {
        return CSVUtil.deserialize(Constants.APPOINTMENT_SER);
    }
}
