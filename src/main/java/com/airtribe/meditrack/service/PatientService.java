package com.airtribe.meditrack.service;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** CRUD and overloaded search for patients. */
public class PatientService {

    private static final String HEADER = "id,name,age,phone,email,bloodGroup,history";

    private final DataStore<Patient> store = new DataStore<>();
    private final IdGenerator ids = IdGenerator.getInstance();

    public Patient addPatient(String name, int age, String phone, String email,
                              String bloodGroup, List<String> history) {
        Patient p = new Patient(ids.nextPatientId(), name, age, phone, email, bloodGroup, history);
        store.save(p);
        return p;
    }

    public Patient getPatientOrThrow(int id) {
        return store.findById(id).orElseThrow(() -> new InvalidDataException("Patient not found: " + id));
    }

    public List<Patient> getAllPatients() {
        return store.findAllSorted(Comparator.comparingInt(Patient::getId));
    }

    public Patient updatePatient(int id, String phone, String email) {
        Patient p = getPatientOrThrow(id);
        if (phone != null && !phone.isBlank()) {
            p.setPhone(phone);
        }
        if (email != null && !email.isBlank()) {
            p.setEmail(email);
        }
        return p;
    }

    public boolean deletePatient(int id) {
        return store.delete(id);
    }

    // ---------- Overloaded searchPatient ----------

    /** Search by ID. */
    public Optional<Patient> searchPatient(int id) {
        return store.findById(id);
    }

    /** Search by (partial) name. */
    public List<Patient> searchPatient(String name) {
        String n = name.toLowerCase();
        return store.findAll(p -> p.getName().toLowerCase().contains(n));
    }

    /** Search by age range (inclusive). */
    public List<Patient> searchPatient(int minAge, int maxAge) {
        return store.findAll(p -> p.getAge() >= minAge && p.getAge() <= maxAge);
    }

    /** Dynamic keyword search via Searchable. */
    public List<Patient> search(String keyword) {
        return store.findAll(p -> p.matches(keyword));
    }

    // ---------- Persistence ----------

    public void saveToCsv() throws IOException {
        List<String[]> rows = new ArrayList<>();
        for (Patient p : store) {
            rows.add(new String[]{String.valueOf(p.getId()), p.getName(), String.valueOf(p.getAge()),
                    p.getPhone(), p.getEmail(), CSVUtil.clean(p.getBloodGroup()),
                    CSVUtil.clean(String.join(";", p.getMedicalHistory()))});
        }
        CSVUtil.writeCsv(Constants.PATIENT_CSV, HEADER, rows);
    }

    public int loadFromCsv() throws IOException {
        int count = 0;
        for (String[] r : CSVUtil.readCsv(Constants.PATIENT_CSV)) {
            int id = Validator.parseInt(r[0], "id");
            List<String> history = r[6].isBlank() ? new ArrayList<>() : Arrays.asList(r[6].split(";"));
            store.save(new Patient(id, r[1], Validator.parseInt(r[2], "age"), r[3], r[4], r[5], history));
            ids.syncPatient(id);
            count++;
        }
        return count;
    }
}
