package com.airtribe.meditrack.constants;

/**
 * Application-wide constants (tax rate, file paths, etc.).
 * Demonstrates static final fields and a static initialization block.
 */
public final class Constants {

    public static final double TAX_RATE = 0.18;
    public static final double DEFAULT_CONSULTATION_FEE = 500.0;
    public static final String DATA_DIR = "data";
    public static final String PATIENT_CSV = DATA_DIR + "/patients.csv";
    public static final String DOCTOR_CSV = DATA_DIR + "/doctors.csv";
    public static final String APPOINTMENT_CSV = DATA_DIR + "/appointments.csv";
    public static final String APPOINTMENT_SER = DATA_DIR + "/appointments.ser";
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm";
    public static final int CLINIC_OPEN_HOUR = 9;
    public static final int CLINIC_CLOSE_HOUR = 17;

    /** Application name, initialized in static block. */
    public static final String APP_NAME;
    public static final String APP_VERSION;

    static {
        APP_NAME = "MediTrack";
        APP_VERSION = "1.0.0";
    }

    private Constants() {
        // prevent instantiation
    }
}
