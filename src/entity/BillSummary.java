package com.airtribe.meditrack.entity;

import java.time.LocalDateTime;

/**
 * Immutable, thread-safe summary of a generated bill.
 * final class, final fields, no setters.
 */
public final class BillSummary {

    private final int billId;
    private final int appointmentId;
    private final String patientName;
    private final String billType;
    private final double baseAmount;
    private final double discount;
    private final double tax;
    private final double total;
    private final LocalDateTime generatedAt;

    public BillSummary(int billId, int appointmentId, String patientName, String billType,
                       double baseAmount, double discount, double tax, double total) {
        this.billId = billId;
        this.appointmentId = appointmentId;
        this.patientName = patientName;
        this.billType = billType;
        this.baseAmount = baseAmount;
        this.discount = discount;
        this.tax = tax;
        this.total = total;
        this.generatedAt = LocalDateTime.now();
    }

    public int getBillId() { return billId; }
    public int getAppointmentId() { return appointmentId; }
    public String getPatientName() { return patientName; }
    public String getBillType() { return billType; }
    public double getBaseAmount() { return baseAmount; }
    public double getDiscount() { return discount; }
    public double getTax() { return tax; }
    public double getTotal() { return total; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }

    @Override
    public String toString() {
        return String.format(
                "---------- BILL #%d (%s) ----------%n"
                        + "Appointment : %d%n"
                        + "Patient     : %s%n"
                        + "Base        : %10.2f%n"
                        + "Discount    : %10.2f%n"
                        + "Tax         : %10.2f%n"
                        + "TOTAL       : %10.2f%n"
                        + "------------------------------------",
                billId, billType, appointmentId, patientName, baseAmount, discount, tax, total);
    }
}
