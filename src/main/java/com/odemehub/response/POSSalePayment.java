package com.odemehub.response;

import com.fasterxml.jackson.databind.JsonNode;
import com.odemehub.enums.CardScheme;
import com.odemehub.enums.POSPaymentType;

/**
 * One part of a split POS sale: cash or a card, what it paid, and when it
 * was paid or given back.
 */
public final class POSSalePayment {

    private final POSPaymentType type;
    private final String amount;
    private final String authorizationCode;
    private final CardScheme scheme;
    private final String lastFourDigit;
    private final String paidAt;
    private final String cancelledAt;

    private POSSalePayment(JsonNode payment) {
        this.type = POSPaymentType.from(Read.optionalString(payment.path("type")));
        this.amount = Read.string(payment.path("amount"));
        this.authorizationCode = Read.nonEmptyString(payment.path("authorization_code"));
        this.scheme = CardScheme.from(Read.optionalString(payment.path("scheme")));
        this.lastFourDigit = Read.nonEmptyString(payment.path("last_four_digit"));
        this.paidAt = Read.nonEmptyString(payment.path("paid_at"));
        this.cancelledAt = Read.nonEmptyString(payment.path("cancelled_at"));
    }

    public static POSSalePayment fromBody(JsonNode payment) {
        return new POSSalePayment(payment);
    }

    /** {@code CASH} or {@code CARD}; null for a type this version does not know. */
    public POSPaymentType getType() {
        return type;
    }

    public String getAmount() {
        return amount;
    }

    /** The bank's authorization code for a card part; null for cash or a card not yet paid. */
    public String getAuthorizationCode() {
        return authorizationCode;
    }

    /** The card's scheme for a card part, once it is paid; null when the device does not say. */
    public CardScheme getScheme() {
        return scheme;
    }

    /** The last four digits of that card, the same way. */
    public String getLastFourDigit() {
        return lastFourDigit;
    }

    /** When the part was paid, ISO 8601 in UTC; null until it is. */
    public String getPaidAt() {
        return paidAt;
    }

    /** When the part was given back, ISO 8601 in UTC; null unless it was. */
    public String getCancelledAt() {
        return cancelledAt;
    }

    @Override
    public String toString() {
        return "POSSalePayment[type=" + type + ", amount=" + amount + ", authorizationCode=" + authorizationCode
            + ", paidAt=" + paidAt + ", cancelledAt=" + cancelledAt + "]";
    }
}
