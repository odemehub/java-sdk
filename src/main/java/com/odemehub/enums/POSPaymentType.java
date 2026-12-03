package com.odemehub.enums;

/**
 * How a POS sale is paid: in cash, by card, or split into parts. A part of a
 * split sale is itself cash or card.
 */
public enum POSPaymentType {

    CASH("cash"),
    CARD("card"),
    SPLIT("split");

    private final String value;

    POSPaymentType(String value) {
        this.value = value;
    }

    /** The value as the gateway writes it. */
    public String getValue() {
        return value;
    }

    /**
     * The member for a value the gateway sent, or null for one this version
     * of the SDK does not know yet, so a new value never breaks reading.
     */
    public static POSPaymentType from(String value) {
        for (POSPaymentType member : values()) {
            if (member.value.equals(value)) {
                return member;
            }
        }

        return null;
    }

    @Override
    public String toString() {
        return value;
    }
}
