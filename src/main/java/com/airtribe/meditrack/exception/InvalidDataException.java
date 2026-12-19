package com.airtribe.meditrack.exception;

/** Thrown when input data fails validation. */
public class InvalidDataException extends RuntimeException {

    public InvalidDataException(String message) {
        super(message);
    }

    /** Supports exception chaining. */
    public InvalidDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
