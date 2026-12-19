package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.Validator;

/** A doctor working in the clinic. */
public class Doctor extends Person {

    private static final long serialVersionUID = 1L;

    private Specialization specialization;
    private double consultationFee;
    private int experienceYears;

    public Doctor(int id, String name, int age, String phone, String email,
                  Specialization specialization, double consultationFee, int experienceYears) {
        super(id, name, age, phone, email);
        if (specialization == null) {
            throw new com.airtribe.meditrack.exception.InvalidDataException("Specialization is required");
        }
        this.specialization = specialization;
        setConsultationFee(consultationFee);
        this.experienceYears = Math.max(0, experienceYears);
    }

    /** Constructor chaining without email/experience. */
    public Doctor(int id, String name, int age, String phone,
                  Specialization specialization, double consultationFee) {
        this(id, name, age, phone, "", specialization, consultationFee, 0);
    }

    public Specialization getSpecialization() {
        return specialization;
    }

    public void setSpecialization(Specialization specialization) {
        this.specialization = specialization;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        Validator.validateFee(consultationFee);
        this.consultationFee = consultationFee;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(int experienceYears) {
        this.experienceYears = experienceYears;
    }

    @Override
    public String getEntityType() {
        return "Doctor";
    }

    @Override
    public String getSearchableText() {
        return super.getSearchableText() + " " + specialization.name();
    }

    @Override
    protected String details() {
        return "Dr. " + super.details() + ", " + specialization + ", fee " + consultationFee
                + ", exp " + experienceYears + "y";
    }
}
