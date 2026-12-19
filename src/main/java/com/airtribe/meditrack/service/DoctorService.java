package com.airtribe.meditrack.service;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

/** CRUD, search and stream analytics for doctors. */
public class DoctorService {

    private static final String HEADER = "id,name,age,phone,email,specialization,fee,experience";

    private final DataStore<Doctor> store = new DataStore<>();
    private final IdGenerator ids = IdGenerator.getInstance();

    public Doctor addDoctor(String name, int age, String phone, String email,
                            Specialization specialization, double fee, int experience) {
        Doctor doctor = new Doctor(ids.nextDoctorId(), name, age, phone, email, specialization, fee, experience);
        store.save(doctor);
        return doctor;
    }

    public Optional<Doctor> getDoctor(int id) {
        return store.findById(id);
    }

    public Doctor getDoctorOrThrow(int id) {
        return store.findById(id).orElseThrow(() -> new InvalidDataException("Doctor not found: " + id));
    }

    public List<Doctor> getAllDoctors() {
        return store.findAllSorted(Comparator.comparing(Doctor::getName));
    }

    public Doctor updateDoctor(int id, String phone, double fee) {
        Doctor d = getDoctorOrThrow(id);
        if (phone != null && !phone.isBlank()) {
            d.setPhone(phone);
        }
        if (fee > 0) {
            d.setConsultationFee(fee);
        }
        return d;
    }

    public boolean deleteDoctor(int id) {
        return store.delete(id);
    }

    /** Dynamic keyword search via Searchable default method. */
    public List<Doctor> search(String keyword) {
        return store.findAll(d -> d.matches(keyword));
    }

    // ---------- Streams & Lambdas ----------

    public List<Doctor> filterBySpecialization(Specialization specialization) {
        return store.findAll().stream()
                .filter(d -> d.getSpecialization() == specialization)
                .collect(Collectors.toList());
    }

    public double averageFee() {
        OptionalDouble avg = store.findAll().stream().mapToDouble(Doctor::getConsultationFee).average();
        return avg.orElse(0.0);
    }

    public Map<Specialization, Long> countBySpecialization() {
        return store.findAll().stream()
                .collect(Collectors.groupingBy(Doctor::getSpecialization, Collectors.counting()));
    }

    // ---------- Persistence ----------

    public void saveToCsv() throws IOException {
        List<String[]> rows = new ArrayList<>();
        for (Doctor d : store) {
            rows.add(new String[]{String.valueOf(d.getId()), d.getName(), String.valueOf(d.getAge()),
                    d.getPhone(), d.getEmail(), d.getSpecialization().name(),
                    String.valueOf(d.getConsultationFee()), String.valueOf(d.getExperienceYears())});
        }
        CSVUtil.writeCsv(Constants.DOCTOR_CSV, HEADER, rows);
    }

    public int loadFromCsv() throws IOException {
        int count = 0;
        for (String[] r : CSVUtil.readCsv(Constants.DOCTOR_CSV)) {
            int id = Validator.parseInt(r[0], "id");
            Doctor d = new Doctor(id, r[1], Validator.parseInt(r[2], "age"), r[3], r[4],
                    Specialization.fromString(r[5]), Validator.parseDouble(r[6], "fee"),
                    Validator.parseInt(r[7], "experience"));
            store.save(d);
            ids.syncDoctor(id);
            count++;
        }
        return count;
    }
}
