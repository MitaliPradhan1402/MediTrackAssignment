package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Payable;

/**
 * Base bill. Contains:
 * <ul>
 *   <li>Strategy pattern: {@link BillingStrategy} decides the discount.</li>
 *   <li>Overriding: subclasses override {@link #generateBill()}.</li>
 *   <li>Factory: {@link #create(BillType, int, Appointment)} returns the right subtype.</li>
 * </ul>
 */
public class Bill implements Payable {

    /** Strategy for computing a discount on a base amount. */
    @FunctionalInterface
    public interface BillingStrategy {
        double discount(double baseAmount);
    }

    /** Predefined strategies (lambdas). */
    public static final BillingStrategy NO_DISCOUNT = amount -> 0.0;
    public static final BillingStrategy SENIOR_DISCOUNT = amount -> amount * 0.20;
    public static final BillingStrategy FOLLOW_UP_DISCOUNT = amount -> amount * 0.50;

    /** Types the factory can produce. */
    public enum BillType { STANDARD, FOLLOW_UP, SENIOR_CITIZEN }

    protected final int billId;
    protected final Appointment appointment;
    protected BillingStrategy strategy;

    public Bill(int billId, Appointment appointment) {
        this(billId, appointment, NO_DISCOUNT);
    }

    public Bill(int billId, Appointment appointment, BillingStrategy strategy) {
        if (appointment == null) {
            throw new InvalidDataException("Appointment required for bill");
        }
        this.billId = billId;
        this.appointment = appointment;
        this.strategy = strategy;
    }

    public void setStrategy(BillingStrategy strategy) {
        this.strategy = strategy;
    }

    public int getBillId() {
        return billId;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    @Override
    public double getBaseAmount() {
        return appointment.getDoctor().getConsultationFee();
    }

    /** Tax applied after discount. */
    @Override
    public double calculateTax() {
        return (getBaseAmount() - strategy.discount(getBaseAmount())) * Constants.TAX_RATE;
    }

    @Override
    public double calculateTotal() {
        return getBaseAmount() - strategy.discount(getBaseAmount()) + calculateTax();
    }

    protected String billTypeName() {
        return "STANDARD";
    }

    /** Builds the immutable summary. Overridden by subclasses. */
    public BillSummary generateBill() {
        double base = getBaseAmount();
        return new BillSummary(billId, appointment.getId(), appointment.getPatient().getName(),
                billTypeName(), base, strategy.discount(base), calculateTax(), calculateTotal());
    }

    /** Factory method. */
    public static Bill create(BillType type, int billId, Appointment appointment) {
        switch (type) {
            case FOLLOW_UP:
                return new FollowUpBill(billId, appointment);
            case SENIOR_CITIZEN:
                return new SeniorCitizenBill(billId, appointment);
            case STANDARD:
            default:
                return new Bill(billId, appointment);
        }
    }

    /** Follow-up visit: 50% off the consultation fee. */
    public static class FollowUpBill extends Bill {
        public FollowUpBill(int billId, Appointment appointment) {
            super(billId, appointment, FOLLOW_UP_DISCOUNT);
        }

        @Override
        protected String billTypeName() {
            return "FOLLOW_UP";
        }

        @Override
        public BillSummary generateBill() {
            System.out.println("Applying follow-up discount (50%)...");
            return super.generateBill();
        }
    }

    /** Senior citizen: 20% off, plus a flat registration fee waiver of 0. */
    public static class SeniorCitizenBill extends Bill {
        public SeniorCitizenBill(int billId, Appointment appointment) {
            super(billId, appointment, SENIOR_DISCOUNT);
        }

        @Override
        protected String billTypeName() {
            return "SENIOR_CITIZEN";
        }

        @Override
        public BillSummary generateBill() {
            System.out.println("Applying senior citizen discount (20%)...");
            return super.generateBill();
        }
    }
}
