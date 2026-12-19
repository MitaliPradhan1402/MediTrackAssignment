package com.airtribe.meditrack.entity;

/** Doctor specializations, each with a keyword list used by the AI helper. */
public enum Specialization {
    GENERAL_PHYSICIAN("fever", "cold", "cough", "fatigue", "headache"),
    CARDIOLOGIST("chest pain", "palpitations", "breathlessness", "blood pressure"),
    DERMATOLOGIST("rash", "itching", "acne", "skin"),
    ORTHOPEDIC("joint pain", "back pain", "fracture", "knee"),
    PEDIATRICIAN("child", "infant", "vaccination"),
    NEUROLOGIST("migraine", "seizure", "numbness", "dizziness"),
    ENT("ear", "throat", "sinus", "nose");

    private final String[] keywords;

    Specialization(String... keywords) {
        this.keywords = keywords;
    }

    public String[] getKeywords() {
        return keywords.clone();
    }

    /** Case-insensitive lookup. */
    public static Specialization fromString(String value) {
        return Specialization.valueOf(value.trim().toUpperCase().replace(' ', '_'));
    }
}
