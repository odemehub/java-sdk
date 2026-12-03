package com.odemehub.request;

import com.odemehub.enums.POSPaymentType;
import java.util.Map;

/**
 * One part of a sale split between cash and cards: at most one cash part
 * and one to five card parts, two to six in all, adding up to what the sale
 * comes to. The cards are read on the device one after another.
 */
public final class POSSalePayment {

    private final POSPaymentType type;
    private final String amount;

    /**
     * @param type   {@code CASH} or {@code CARD}.
     * @param amount What this part pays, as digits with the kurus behind a point: "250.00".
     */
    public POSSalePayment(POSPaymentType type, String amount) {
        this.type = Fields.required(type, "type");
        this.amount = Fields.required(amount, "amount");
    }

    Map<String, Object> toBody() {
        return Fields.of(
            "type", type.getValue(),
            "amount", amount
        );
    }

    @Override
    public String toString() {
        return "POSSalePayment[type=" + type + ", amount=" + amount + "]";
    }
}
