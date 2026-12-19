package com.airtribe.meditrack;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.DoctorService;
import com.airtribe.meditrack.service.PatientService;
import com.airtribe.meditrack.util.AIHelper;
import com.airtribe.meditrack.util.AppConfig;
import com.airtribe.meditrack.util.DateUtil;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Menu-driven console UI for MediTrack.
 * Run with {@code --loadData} to load persisted CSV data at startup.
 */
public class Main {

    private static final DoctorService DOCTORS = new DoctorService();
    private static final PatientService PATIENTS = new PatientService();
    private static final AppointmentService APPOINTMENTS = new AppointmentService(DOCTORS, PATIENTS);
    private static final Scanner IN = new Scanner(System.in);

    static {
        System.out.println("Initializing " + Constants.APP_NAME + " v" + Constants.APP_VERSION + "...");
    }

    public static void main(String[] args) {
        AppConfig config = AppConfig.getInstance();
        config.setLoadData(Arrays.asList(args).contains("--loadData"));

        APPOINTMENTS.addListener((event, a) ->
                System.out.println("  [NOTIFY] " + event + ": appointment #" + a.getId()
                        + " for " + a.getPatient().getName() + " at " + DateUtil.format(a.getDateTime())));

        if (config.isLoadData()) {
            loadData();
        }
        APPOINTMENTS.startReminders(60_000);

        boolean running = true;
        while (running) {
            printMenu();
            String choice = IN.nextLine().trim();
            try {
                switch (choice) {
                    case "1": addDoctor(); break;
                    case "2": listDoctors(); break;
                    case "3": updateDoctor(); break;
                    case "4": deleteDoctor(); break;
                    case "5": addPatient(); break;
                    case "6": listPatients(); break;
                    case "7": updatePatient(); break;
                    case "8": deletePatient(); break;
                    case "9": searchPatient(); break;
                    case "10": searchDoctor(); break;
                    case "11": createAppointment(); break;
                    case "12": listAppointments(); break;
                    case "13": cancelAppointment(); break;
                    case "14": generateBill(); break;
                    case "15": recommendDoctor(); break;
                    case "16": analytics(); break;
                    case "17": saveData(); break;
                    case "0": running = false; break;
                    default: System.out.println("Invalid choice.");
                }
            } catch (InvalidDataException | AppointmentNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Error: invalid value - " + e.getMessage());
            }
        }
        APPOINTMENTS.stopReminders();
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("===== " + Constants.APP_NAME + " =====");
        System.out.println(" 1. Add Doctor          2. List Doctors        3. Update Doctor     4. Delete Doctor");
        System.out.println(" 5. Add Patient         6. List Patients       7. Update Patient    8. Delete Patient");
        System.out.println(" 9. Search Patient     10. Search Doctor");
        System.out.println("11. Book Appointment   12. View Appointments  13. Cancel Appointment");
        System.out.println("14. Generate Bill      15. AI Doctor Recommendation");
        System.out.println("16. Analytics          17. Save Data           0. Exit");
        System.out.print("Choice: ");
    }

    private static String ask(String prompt) {
        System.out.print(prompt);
        return IN.nextLine().trim();
    }

    private static int askInt(String prompt) {
        return com.airtribe.meditrack.util.Validator.parseInt(ask(prompt), prompt.trim());
    }

    private static double askDouble(String prompt) {
        return com.airtribe.meditrack.util.Validator.parseDouble(ask(prompt), prompt.trim());
    }

    // ---------- Doctors ----------

    private static void addDoctor() {
        String name = ask("Name: ");
        int age = askInt("Age: ");
        String phone = ask("Phone (10 digits): ");
        String email = ask("Email (optional): ");
        System.out.println("Specializations: " + Arrays.toString(Specialization.values()));
        Specialization spec = Specialization.fromString(ask("Specialization: "));
        double fee = askDouble("Consultation fee: ");
        int exp = askInt("Experience (years): ");
        System.out.println("Added: " + DOCTORS.addDoctor(name, age, phone, email, spec, fee, exp));
    }

    private static void listDoctors() {
        List<Doctor> all = DOCTORS.getAllDoctors();
        if (all.isEmpty()) {
            System.out.println("No doctors.");
        }
        all.forEach(System.out::println);
    }

    private static void updateDoctor() {
        int id = askInt("Doctor ID: ");
        String phone = ask("New phone (blank to keep): ");
        String feeText = ask("New fee (blank to keep): ");
        double fee = feeText.isEmpty() ? 0 : com.airtribe.meditrack.util.Validator.parseDouble(feeText, "fee");
        System.out.println("Updated: " + DOCTORS.updateDoctor(id, phone, fee));
    }

    private static void deleteDoctor() {
        int id = askInt("Doctor ID: ");
        System.out.println(DOCTORS.deleteDoctor(id) ? "Deleted." : "Doctor not found.");
    }

    private static void searchDoctor() {
        String keyword = ask("Keyword (name/specialization/phone): ");
        List<Doctor> found = DOCTORS.search(keyword);
        if (found.isEmpty()) {
            System.out.println("No match.");
        }
        found.forEach(System.out::println);
    }

    // ---------- Patients ----------

    private static void addPatient() {
        String name = ask("Name: ");
        int age = askInt("Age: ");
        String phone = ask("Phone (10 digits): ");
        String email = ask("Email (optional): ");
        String blood = ask("Blood group (optional): ");
        String history = ask("Medical history (semicolon-separated, optional): ");
        List<String> list = history.isEmpty() ? null : Arrays.asList(history.split(";"));
        System.out.println("Added: " + PATIENTS.addPatient(name, age, phone, email, blood, list));
    }

    private static void listPatients() {
        List<Patient> all = PATIENTS.getAllPatients();
        if (all.isEmpty()) {
            System.out.println("No patients.");
        }
        all.forEach(System.out::println);
    }

    private static void updatePatient() {
        int id = askInt("Patient ID: ");
        String phone = ask("New phone (blank to keep): ");
        String email = ask("New email (blank to keep): ");
        System.out.println("Updated: " + PATIENTS.updatePatient(id, phone, email));
    }

    private static void deletePatient() {
        int id = askInt("Patient ID: ");
        System.out.println(PATIENTS.deletePatient(id) ? "Deleted." : "Patient not found.");
    }

    private static void searchPatient() {
        String mode = ask("Search by 1) ID  2) Name  3) Age range: ");
        switch (mode) {
            case "1":
                System.out.println(PATIENTS.searchPatient(askInt("ID: "))
                        .map(Patient::toString).orElse("No match."));
                break;
            case "2":
                List<Patient> byName = PATIENTS.searchPatient(ask("Name: "));
                if (byName.isEmpty()) {
                    System.out.println("No match.");
                }
                byName.forEach(System.out::println);
                break;
            case "3":
                List<Patient> byAge = PATIENTS.searchPatient(askInt("Min age: "), askInt("Max age: "));
                if (byAge.isEmpty()) {
                    System.out.println("No match.");
                }
                byAge.forEach(System.out::println);
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    // ---------- Appointments ----------

    private static void createAppointment() {
        int doctorId = askInt("Doctor ID: ");
        int patientId = askInt("Patient ID: ");
        LocalDateTime dt = DateUtil.parse(ask("Date & time (" + Constants.DATE_TIME_PATTERN + "): "));
        String reason = ask("Reason: ");
        System.out.println("Booked: " + APPOINTMENTS.createAppointment(doctorId, patientId, dt, reason));
    }

    private static void listAppointments() {
        List<Appointment> all = APPOINTMENTS.getAllAppointments();
        if (all.isEmpty()) {
            System.out.println("No appointments.");
        }
        all.forEach(System.out::println);
    }

    private static void cancelAppointment() throws AppointmentNotFoundException {
        int id = askInt("Appointment ID: ");
        System.out.println("Cancelled: " + APPOINTMENTS.cancelAppointment(id));
    }

    private static void generateBill() throws AppointmentNotFoundException {
        int id = askInt("Appointment ID: ");
        System.out.println("Bill types: " + Arrays.toString(Bill.BillType.values()));
        Bill.BillType type = Bill.BillType.valueOf(ask("Type: ").toUpperCase());
        System.out.println(APPOINTMENTS.generateBill(id, type));
    }

    // ---------- AI ----------

    private static void recommendDoctor() {
        String symptoms = ask("Describe symptoms: ");
        Specialization spec = AIHelper.recommendSpecialization(symptoms);
        System.out.println("Recommended specialization: " + spec);
        List<Doctor> doctors = AIHelper.recommendDoctors(symptoms, DOCTORS.getAllDoctors());
        if (doctors.isEmpty()) {
            System.out.println("No doctor available for " + spec);
            return;
        }
        Doctor best = doctors.get(0);
        System.out.println("Suggested doctor: " + best);
        LocalDate date = LocalDate.now().plusDays(1);
        System.out.println("Free slots on " + date + ":");
        AIHelper.suggestSlots(best, date, APPOINTMENTS.getAllAppointments(), 5)
                .forEach(s -> System.out.println("  " + DateUtil.format(s)));
    }

    // ---------- Analytics ----------

    private static void analytics() {
        System.out.printf("Average consultation fee: %.2f%n", DOCTORS.averageFee());
        System.out.println("Doctors per specialization: " + DOCTORS.countBySpecialization());
        System.out.println("Appointments per doctor: " + APPOINTMENTS.appointmentsPerDoctor());
        System.out.println("Appointments by status: " + APPOINTMENTS.appointmentsByStatus());
    }

    // ---------- Persistence ----------

    private static void saveData() {
        try {
            DOCTORS.saveToCsv();
            PATIENTS.saveToCsv();
            APPOINTMENTS.saveToCsv();
            System.out.println("Data saved to " + AppConfig.getInstance().getDataDir() + "/");
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    private static void loadData() {
        try {
            int d = DOCTORS.loadFromCsv();
            int p = PATIENTS.loadFromCsv();
            int a = APPOINTMENTS.loadFromCsv();
            System.out.println("Loaded " + d + " doctors, " + p + " patients, " + a + " appointments.");
        } catch (IOException | InvalidDataException e) {
            System.out.println("Load failed: " + e.getMessage());
        }
    }
}
