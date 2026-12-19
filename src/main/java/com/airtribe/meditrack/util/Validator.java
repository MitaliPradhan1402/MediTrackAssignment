package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.InvalidDataException;

import java.util.regex.Pattern;

/** Centralized validation used by entity setters and services. */
public final class Validator {

    private static final Pattern PHONE = Pattern.compile("\\d{10}");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$");

    private Validator() {
    }

    public static void validateName(String name) {
        if (name == null || name.trim().length() < 2) {
            throw new InvalidDataException("Name must have at least 2 characters");
        }
        if (name.contains(",")) {
            throw new InvalidDataException("Name must not contain commas");
        }
    }

    public static void validateAge(int age) {
        if (age < 0 || age > 120) {
            throw new InvalidDataException("Age must be between 0 and 120: " + age);
        }
    }

    public static void validatePhone(String phone) {
        if (phone == null || !PHONE.matcher(phone.trim()).matches()) {
            throw new InvalidDataException("Phone must be 10 digits: " + phone);
        }
    }

    /** Email is optional; empty is allowed. */
    public static void validateEmail(String email) {
        if (email != null && !email.isBlank() && !EMAIL.matcher(email.trim()).matches()) {
            throw new InvalidDataException("Invalid email: " + email);
        }
    }

    public static void validateFee(double fee) {
        if (fee <= 0) {
            throw new InvalidDataException("Fee must be positive: " + fee);
        }
    }

    /** Parses an int, chaining the NumberFormatException. */
    public static int parseInt(String value, String field) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new InvalidDataException("Invalid number for " + field + ": " + value, e);
        }
    }

    public static double parseDouble(String value, String field) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new InvalidDataException("Invalid decimal for " + field + ": " + value, e);
        }
    }
}
