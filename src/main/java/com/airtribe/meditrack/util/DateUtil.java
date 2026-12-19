package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Date/time formatting and parsing helpers. */
public final class DateUtil {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(Constants.DATE_TIME_PATTERN);

    private DateUtil() {
    }

    public static String format(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(FORMATTER);
    }

    public static LocalDateTime parse(String text) {
        try {
            return LocalDateTime.parse(text.trim(), FORMATTER);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new InvalidDataException("Date must be in format " + Constants.DATE_TIME_PATTERN + ": " + text, e);
        }
    }

    /** True if the slot is within clinic hours. */
    public static boolean isWithinClinicHours(LocalDateTime dt) {
        int hour = dt.getHour();
        return hour >= Constants.CLINIC_OPEN_HOUR && hour < Constants.CLINIC_CLOSE_HOUR;
    }
}
