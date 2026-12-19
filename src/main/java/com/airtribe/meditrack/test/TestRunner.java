package com.airtribe.meditrack.test;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillSummary;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.MedicalEntity;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.DoctorService;
import com.airtribe.meditrack.service.PatientService;
import com.airtribe.meditrack.util.AIHelper;
import com.airtribe.meditrack.util.IdGenerator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/** Manual test runner (no JUnit). Exits with code 1 on any failure. */
public class TestRunner {

    private static int passed;
    private static int failed;

    @FunctionalInterface
    interface TestCase {
        void run() throws Exception;
    }

    private static void test(String name, TestCase body) {
        try {
            body.run();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("[FAIL] " + name + " -> " + t);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void main(String[] args) {
        DoctorService ds = new DoctorService();
        PatientService ps = new PatientService();
        AppointmentService as = new AppointmentService(ds, ps);
        LocalDateTime slot = LocalDateTime.of(LocalDate.now().plusDays(2), LocalTime.of(10, 0));

        Doctor cardio = ds.addDoctor("Asha Rao", 45, "9876543210", "asha@clinic.com",
                Specialization.CARDIOLOGIST, 1000, 20);
        Doctor gp = ds.addDoctor("Vikram Shah", 38, "9876500000", "", Specialization.GENERAL_PHYSICIAN, 500, 10);
        Patient p1 = ps.addPatient("Ravi Kumar", 65, "9000000001", "", "O+", Arrays.asList("diabetes"));
        Patient p2 = ps.addPatient("Meena Iyer", 30, "9000000002", "meena@mail.com", "A+", null);

        test("Doctor CRUD", () -> {
            check(ds.getAllDoctors().size() == 2, "two doctors");
            ds.updateDoctor(gp.getId(), "9111111111", 600);
            check(gp.getConsultationFee() == 600, "fee updated");
            Doctor temp = ds.addDoctor("Temp Doc", 30, "9222222222", "", Specialization.ENT, 300, 1);
            check(ds.deleteDoctor(temp.getId()), "deleted");
            check(!ds.getDoctor(temp.getId()).isPresent(), "gone");
        });

        test("Validator rejects bad data", () -> {
            try {
                ps.addPatient("X", 200, "12", "bad", "", null);
                check(false, "should throw");
            } catch (InvalidDataException expected) {
                // ok
            }
        });

        test("Exception chaining on parse", () -> {
            try {
                com.airtribe.meditrack.util.Validator.parseInt("abc", "age");
                check(false, "should throw");
            } catch (InvalidDataException e) {
                check(e.getCause() instanceof NumberFormatException, "cause chained");
            }
        });

        test("Overloaded searchPatient", () -> {
            check(ps.searchPatient(p1.getId()).isPresent(), "by id");
            check(ps.searchPatient("meena").size() == 1, "by name");
            check(ps.searchPatient(60, 70).size() == 1, "by age");
        });

        test("Searchable default method", () -> {
            check(ds.search("cardio").size() == 1, "doctor by specialization");
            check(ps.search("diabetes").size() == 1, "patient by history");
        });

        test("Deep vs shallow copy of Patient", () -> {
            Patient shallow = p1.shallowCopy();
            Patient deep = p1.clone();
            check(shallow.getMedicalHistory() == p1.getMedicalHistory(), "shallow shares list");
            check(deep.getMedicalHistory() != p1.getMedicalHistory(), "deep has own list");
            deep.addMedicalHistory("hypertension");
            check(!p1.getMedicalHistory().contains("hypertension"), "original unaffected");
        });

        test("Appointment create/view/cancel", () -> {
            Appointment a = as.createAppointment(cardio.getId(), p1.getId(), slot, "chest pain");
            check(a.getStatus() == AppointmentStatus.CONFIRMED, "confirmed");
            check(as.getAppointment(a.getId()) == a, "view");
            as.cancelAppointment(a.getId());
            check(a.getStatus() == AppointmentStatus.CANCELLED, "cancelled");
        });

        test("Double booking rejected", () -> {
            as.createAppointment(gp.getId(), p2.getId(), slot, "fever");
            try {
                as.createAppointment(gp.getId(), p1.getId(), slot, "cold");
                check(false, "should throw");
            } catch (InvalidDataException expected) {
                // ok
            }
        });

        test("AppointmentNotFoundException", () -> {
            try {
                as.getAppointment(9999);
                check(false, "should throw");
            } catch (AppointmentNotFoundException expected) {
                // ok
            }
        });

        test("Deep copy of Appointment clones patient", () -> {
            Appointment a = as.createAppointment(cardio.getId(), p2.getId(), slot.plusHours(1), "checkup");
            Appointment copy = a.clone();
            check(copy.getPatient() != a.getPatient(), "patient cloned");
            check(copy.getPatient().equals(a.getPatient()), "same identity by equals");
        });

        test("Billing: factory + strategy + dynamic dispatch", () -> {
            Appointment a = as.createAppointment(cardio.getId(), p1.getId(), slot.plusHours(2), "follow up");
            Bill standard = Bill.create(Bill.BillType.STANDARD, 1, a);
            Bill senior = Bill.create(Bill.BillType.SENIOR_CITIZEN, 2, a);
            check(senior instanceof Bill.SeniorCitizenBill, "factory subtype");
            BillSummary s1 = standard.generateBill();
            BillSummary s2 = senior.generateBill();
            check(Math.abs(s1.getTotal() - 1180.0) < 0.001, "standard total 1180, got " + s1.getTotal());
            check(Math.abs(s2.getTotal() - 944.0) < 0.001, "senior total 944, got " + s2.getTotal());
            BillSummary viaService = as.generateBill(a.getId(), Bill.BillType.FOLLOW_UP);
            check(Math.abs(viaService.getTotal() - 590.0) < 0.001, "follow-up total 590");
            check(a.getStatus() == AppointmentStatus.COMPLETED, "completed after billing");
        });

        test("AI recommendation", () -> {
            check(AIHelper.recommendSpecialization("I have chest pain and palpitations")
                    == Specialization.CARDIOLOGIST, "cardio");
            check(AIHelper.recommendSpecialization("something odd") == Specialization.GENERAL_PHYSICIAN, "fallback");
            List<LocalDateTime> slots = AIHelper.suggestSlots(cardio, slot.toLocalDate(), as.getAllAppointments(), 3);
            check(slots.size() == 3 && !slots.contains(slot.plusHours(1)), "free slots exclude booked");
        });

        test("Streams analytics", () -> {
            check(ds.averageFee() == 800.0, "avg fee 800, got " + ds.averageFee());
            check(ds.filterBySpecialization(Specialization.CARDIOLOGIST).size() == 1, "filter");
            check(as.appointmentsPerDoctor().get("Asha Rao") == 3L, "per doctor");
        });

        test("equals/hashCode", () -> {
            Set<MedicalEntity> set = new HashSet<>();
            set.add(p1);
            set.add(p1.clone());
            check(set.size() == 1, "clone equal to original");
        });

        test("IdGenerator thread safety", () -> {
            IdGenerator gen = IdGenerator.getInstance();
            int start = gen.nextBillId();
            AtomicInteger dummy = new AtomicInteger();
            Thread[] threads = new Thread[4];
            for (int i = 0; i < threads.length; i++) {
                threads[i] = new Thread(() -> {
                    for (int j = 0; j < 1000; j++) {
                        gen.nextBillId();
                        dummy.incrementAndGet();
                    }
                });
                threads[i].start();
            }
            for (Thread t : threads) {
                t.join();
            }
            check(gen.nextBillId() == start + 4001, "no lost updates");
        });

        test("Primitive casting", () -> {
            double fee = 999.99;
            int rounded = (int) fee;            // narrowing
            long widened = rounded;             // widening
            check(rounded == 999 && widened == 999L, "casting");
        });

        System.out.println();
        System.out.println("Passed: " + passed + ", Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }
}
