package com.airtribe.meditrack.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * A patient. Implements Cloneable with deep-copy semantics for the
 * mutable medical history list.
 */
public class Patient extends Person implements Cloneable {

    private static final long serialVersionUID = 1L;

    private String bloodGroup;
    private List<String> medicalHistory;

    public Patient(int id, String name, int age, String phone, String email,
                   String bloodGroup, List<String> medicalHistory) {
        super(id, name, age, phone, email);
        this.bloodGroup = bloodGroup == null ? "" : bloodGroup;
        this.medicalHistory = medicalHistory == null ? new ArrayList<>() : new ArrayList<>(medicalHistory);
    }

    /** Constructor chaining. */
    public Patient(int id, String name, int age, String phone) {
        this(id, name, age, phone, "", "", null);
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public List<String> getMedicalHistory() {
        return medicalHistory;
    }

    public void addMedicalHistory(String entry) {
        medicalHistory.add(entry);
    }

    /** Shallow copy: the history list is shared with the original. */
    public Patient shallowCopy() {
        try {
            return (Patient) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Cloneable implemented", e);
        }
    }

    /** Deep copy: the history list is duplicated. */
    @Override
    public Patient clone() {
        Patient copy = shallowCopy();
        copy.medicalHistory = new ArrayList<>(this.medicalHistory);
        return copy;
    }

    @Override
    public String getEntityType() {
        return "Patient";
    }

    @Override
    public String getSearchableText() {
        return super.getSearchableText() + " " + String.join(" ", medicalHistory);
    }

    @Override
    protected String details() {
        return super.details() + ", blood " + (bloodGroup.isEmpty() ? "-" : bloodGroup)
                + ", history " + medicalHistory;
    }
}
