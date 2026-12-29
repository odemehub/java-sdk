package com.odemehub.request;

import com.odemehub.enums.Currency;
import com.odemehub.enums.POSPaymentType;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * A sale sent to one of the team's POS devices, to be paid there and
 * printed on a fiscal receipt. The answer comes at once with the sale
 * queued; the device waits up to a minute for the card, and
 * {@code retrievePOSSales} or the {@code pos_sale.*} webhooks say how it
 * ended. The devices are added in the panel; one named by no token is the
 * team's default.
 *
 * <p>What the sale comes to is not sent: the gateway adds up the lines,
 * their discounts taken off. Only Turkish lira is taken.
 *
 * <p>A reference is rung up once, so a call sent again (a timeout, a retry)
 * never charges the customer twice: a sale still running or done comes back
 * as it is; one that stopped partway on its device carries on there, and has
 * to be sent the same as before; one that failed leaving nothing behind, or
 * was given up on, starts over with what is sent now.
 */
public final class CreatePOSSale extends Message {

    private final String reference;
    private final String posDeviceToken;
    private final Currency currency;
    private final POSPaymentType paymentType;
    private final List<POSSalePayment> payments;
    private final List<POSSaleItem> items;

    private CreatePOSSale(Builder builder) {
        this.reference = Fields.required(builder.reference, "reference");
        this.posDeviceToken = builder.posDeviceToken;
        this.currency = builder.currency;
        this.paymentType = Fields.required(builder.paymentType, "paymentType");
        this.payments = builder.payments == null ? null : List.copyOf(builder.payments);
        this.items = List.copyOf(Fields.required(builder.items, "items"));
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public String path() {
        return "create-pos-sale";
    }

    @Override
    public Map<String, Object> toBody() {
        return Fields.of(
            "pos_sale", Fields.said(
                "reference", reference,
                "pos_device_token", posDeviceToken,
                "currency", currency == null ? null : currency.getValue(),
                "payment_type", paymentType.getValue(),
                "payments", Fields.each(payments, POSSalePayment::toBody),
                "items", Fields.each(items, POSSaleItem::toBody)
            )
        );
    }

    public static final class Builder {

        private String reference;
        private String posDeviceToken;
        private Currency currency;
        private POSPaymentType paymentType;
        private List<POSSalePayment> payments;
        private List<POSSaleItem> items;

        private Builder() {
        }

        /**
         * The sale's key in the calling system, at most 64 letters, digits,
         * dots, hyphens and underscores. The same reference is never rung up
         * twice.
         */
        public Builder reference(String reference) {
            this.reference = reference;
            return this;
        }

        /** The device the sale goes to, by its token. Left out, the team's default device. */
        public Builder posDeviceToken(String posDeviceToken) {
            this.posDeviceToken = posDeviceToken;
            return this;
        }

        /** Only {@code TRY}; left out, it is Turkish lira all the same. */
        public Builder currency(Currency currency) {
            this.currency = currency;
            return this;
        }

        /** How the customer pays: {@code CASH}, {@code CARD}, or {@code SPLIT} into {@code payments}. */
        public Builder paymentType(POSPaymentType paymentType) {
            this.paymentType = paymentType;
            return this;
        }

        /**
         * The parts of a split sale, which a split sale has to have and any
         * other leaves unread: at most one cash part and one to five card
         * parts, adding up to what the sale comes to.
         */
        public Builder payments(List<POSSalePayment> payments) {
            this.payments = payments;
            return this;
        }

        public Builder payments(POSSalePayment... payments) {
            return payments(Arrays.asList(payments));
        }

        /** What is sold: 1 to 100 lines. */
        public Builder items(List<POSSaleItem> items) {
            this.items = items;
            return this;
        }

        public Builder items(POSSaleItem... items) {
            return items(Arrays.asList(items));
        }

        public CreatePOSSale build() {
            return new CreatePOSSale(this);
        }
    }
}
