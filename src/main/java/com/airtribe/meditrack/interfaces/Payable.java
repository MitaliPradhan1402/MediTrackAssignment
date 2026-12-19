package com.airtribe.meditrack.interfaces;

import com.airtribe.meditrack.constants.Constants;

/**
 * Anything that has a payable amount.
 */
public interface Payable {

    /** Amount before tax. */
    double getBaseAmount();

    /** Default tax computation using the global tax rate. */
    default double calculateTax() {
        return getBaseAmount() * Constants.TAX_RATE;
    }

    /** Default total = base + tax. */
    default double calculateTotal() {
        return getBaseAmount() + calculateTax();
    }
}
