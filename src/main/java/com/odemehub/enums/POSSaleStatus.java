package com.odemehub.enums;

/**
 * Where a sale sent to a POS device stands: queued, at the device, done, or
 * stopped before it was.
 */
public enum POSSaleStatus {

    /** Queued; the device has not taken it yet. */
    PENDING("pending"),
    /** At the device, waiting for the card or printing. */
    PROCESSING("processing"),
    /** The receipt is printed but the Shopify order is not marked paid yet; Shopify POS sales only. */
    PRINTED("printed"),
    /** Paid and the receipt printed. */
    COMPLETED("completed"),
    /** The money is taken but the receipt is not printed; send the same reference again to print it. */
    UNPRINTED("unprinted"),
    /** Nothing taken, or stopped partway; send the same reference again, or give up on it. */
    FAILED("failed"),
    /** Given up on. */
    ABANDONED("abandoned"),
    /** Completed, then given back. */
    REFUNDED("refunded");

    private final String value;

    POSSaleStatus(String value) {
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
    public static POSSaleStatus from(String value) {
        for (POSSaleStatus member : values()) {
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
