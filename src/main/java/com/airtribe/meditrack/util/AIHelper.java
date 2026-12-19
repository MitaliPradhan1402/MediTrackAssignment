package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Rule-based "AI": recommends a specialization from symptoms and suggests free slots.
 */
public final class AIHelper {

    private AIHelper() {
    }

    /** Scores each specialization by keyword hits; falls back to GENERAL_PHYSICIAN. */
    public static Specialization recommendSpecialization(String symptoms) {
        String text = symptoms == null ? "" : symptoms.toLowerCase();
        Specialization best = Specialization.GENERAL_PHYSICIAN;
        int bestScore = 0;
        for (Specialization s : Specialization.values()) {
            int score = 0;
            for (String keyword : s.getKeywords()) {
                if (text.contains(keyword)) {
                    score++;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = s;
            }
        }
        return best;
    }

    /** Doctors matching the recommended specialization, most experienced first. */
    public static List<Doctor> recommendDoctors(String symptoms, List<Doctor> doctors) {
        Specialization spec = recommendSpecialization(symptoms);
        return doctors.stream()
                .filter(d -> d.getSpecialization() == spec)
                .sorted((a, b) -> Integer.compare(b.getExperienceYears(), a.getExperienceYears()))
                .collect(Collectors.toList());
    }

    /** Next free hourly slots for a doctor on a date, skipping booked ones. */
    public static List<LocalDateTime> suggestSlots(Doctor doctor, LocalDate date,
                                                   List<Appointment> appointments, int count) {
        Set<LocalDateTime> booked = appointments.stream()
                .filter(a -> a.getDoctor().getId() == doctor.getId())
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .map(Appointment::getDateTime)
                .collect(Collectors.toSet());
        List<LocalDateTime> slots = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (int h = Constants.CLINIC_OPEN_HOUR; h < Constants.CLINIC_CLOSE_HOUR && slots.size() < count; h++) {
            LocalDateTime slot = LocalDateTime.of(date, LocalTime.of(h, 0));
            if (slot.isAfter(now) && !booked.contains(slot)) {
                slots.add(slot);
            }
        }
        return slots;
    }
}
