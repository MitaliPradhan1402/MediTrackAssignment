package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.DateUtil;

import java.time.LocalDateTime;

/**
 * An appointment between a doctor and a patient.
 * clone() performs a deep copy of the nested Patient.
 */
public class Appointment extends MedicalEntity implements Cloneable, Comparable<Appointment> {

    private static final long serialVersionUID = 1L;

    private Doctor doctor;
    private Patient patient;
    private LocalDateTime dateTime;
    private AppointmentStatus status;
    private String reason;

    public Appointment(int id, Doctor doctor, Patient patient, LocalDateTime dateTime, String reason) {
        super(id);
        this.doctor = doctor;
        this.patient = patient;
        this.dateTime = dateTime;
        this.reason = reason == null ? "" : reason;
        this.status = AppointmentStatus.PENDING;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public Patient getPatient() {
        return patient;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    /**
     * Deep copy: patient is cloned (deep). Doctor is shared because it is
     * reference data and not modified through an appointment.
     */
    @Override
    public Appointment clone() {
        try {
            Appointment copy = (Appointment) super.clone();
            copy.patient = this.patient.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Cloneable implemented", e);
        }
    }

    @Override
    public int compareTo(Appointment other) {
        return this.dateTime.compareTo(other.dateTime);
    }

    @Override
    public String getEntityType() {
        return "Appointment";
    }

    @Override
    protected String details() {
        return DateUtil.format(dateTime) + " | Dr. " + doctor.getName() + " (" + doctor.getSpecialization()
                + ") | Patient " + patient.getName() + " | " + status + " | " + reason;
    }

    @Override
    public String toString() {
        return describe();
    }
}
