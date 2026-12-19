package com.airtribe.meditrack.exception;

/** Thrown when an appointment with the given ID does not exist. */
public class AppointmentNotFoundException extends Exception {

    public AppointmentNotFoundException(String message) {
        super(message);
    }

    /** Supports exception chaining. */
    public AppointmentNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
