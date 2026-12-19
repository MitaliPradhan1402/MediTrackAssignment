package com.airtribe.meditrack.util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe ID generator.
 * <p>Eager Singleton: the instance is created at class-load time.</p>
 * Uses AtomicInteger for lock-free concurrent increments.
 */
public final class IdGenerator {

    private static final IdGenerator INSTANCE = new IdGenerator();

    private final AtomicInteger patientCounter = new AtomicInteger();
    private final AtomicInteger doctorCounter = new AtomicInteger();
    private final AtomicInteger appointmentCounter = new AtomicInteger();
    private final AtomicInteger billCounter = new AtomicInteger();

    private IdGenerator() {
    }

    public static IdGenerator getInstance() {
        return INSTANCE;
    }

    public int nextPatientId() { return patientCounter.incrementAndGet(); }
    public int nextDoctorId() { return doctorCounter.incrementAndGet(); }
    public int nextAppointmentId() { return appointmentCounter.incrementAndGet(); }
    public int nextBillId() { return billCounter.incrementAndGet(); }

    /** Ensures future IDs are greater than ones loaded from disk. */
    public void syncPatient(int existingId) { patientCounter.accumulateAndGet(existingId, Math::max); }
    public void syncDoctor(int existingId) { doctorCounter.accumulateAndGet(existingId, Math::max); }
    public void syncAppointment(int existingId) { appointmentCounter.accumulateAndGet(existingId, Math::max); }
}
