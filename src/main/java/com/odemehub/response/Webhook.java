package com.odemehub.response;

import com.fasterxml.jackson.databind.JsonNode;
import com.odemehub.enums.WebhookEvent;

/**
 * A word the gateway sent about something of the merchant's: an order
 * paid, a link paid, a subscription's state changed, a payment finished,
 * money given back, a POS sale ended, money moved on a bank account. It goes to the addresses the team set
 * for the event under Webhook in the panel, as plain JSON signed the way
 * every answer is.
 *
 * <p>It is a notification, never the answer. It names the thing by token —
 * with the payer's payment at it for a link, and the payment beside it when
 * money moved — and nothing else; ask the gateway what became of it
 * ({@code retrieveOrders}, {@code retrievePaymentLinks},
 * {@code retrieveLinkPayments}, {@code retrieveSubscriptions},
 * {@code retrievePayments}, {@code retrievePOSSales},
 * {@code retrieveBankTransactions}) and act on that. A
 * word may arrive more than once; the id tells the copies apart.
 */
public final class Webhook {

    private final String id;
    private final String event;
    private final String createdAt;
    private final String orderToken;
    private final String paymentLinkToken;
    private final String linkPaymentToken;
    private final String subscriptionToken;
    private final String transactionToken;
    private final String posSaleToken;
    private final String bankTransactionToken;

    private Webhook(JsonNode body) {
        this.id = Read.string(body.path("id"));
        this.event = Read.string(body.path("event"));
        this.createdAt = Read.nonEmptyString(body.path("created_at"));
        this.orderToken = Read.optionalString(body.path("order").path("token"));
        this.paymentLinkToken = Read.optionalString(body.path("payment_link").path("token"));
        this.linkPaymentToken = Read.optionalString(body.path("link_payment").path("token"));
        this.subscriptionToken = Read.optionalString(body.path("subscription").path("token"));
        this.transactionToken = Read.optionalString(body.path("transaction").path("token"));
        this.posSaleToken = Read.optionalString(body.path("pos_sale").path("token"));
        this.bankTransactionToken = Read.optionalString(body.path("bank_transaction").path("token"));
    }

    public static Webhook fromBody(JsonNode body) {
        return new Webhook(body);
    }

    /** The word's own token, the same on every delivery of it. */
    public String getId() {
        return id;
    }

    /** What happened, as the gateway writes it: {@code order.paid}, {@code subscription.active}... */
    public String getEvent() {
        return event;
    }

    /** What happened; null for an event this version does not know. */
    public WebhookEvent getWebhookEvent() {
        return WebhookEvent.from(event);
    }

    /** ISO 8601, UTC. */
    public String getCreatedAt() {
        return createdAt;
    }

    /** The order, for the {@code order.*} events. */
    public String getOrderToken() {
        return orderToken;
    }

    /** The payment link, for the {@code payment_link.*} events. */
    public String getPaymentLinkToken() {
        return paymentLinkToken;
    }

    /** The payer's payment at the link, for the {@code payment_link.*} events. */
    public String getLinkPaymentToken() {
        return linkPaymentToken;
    }

    /** The subscription, for the {@code subscription.*} events. */
    public String getSubscriptionToken() {
        return subscriptionToken;
    }

    /** The payment: for the {@code transaction.*} events, and beside the thing wherever money moved at it. */
    public String getTransactionToken() {
        return transactionToken;
    }

    /** The POS sale, for the {@code pos_sale.*} events. */
    public String getPosSaleToken() {
        return posSaleToken;
    }

    /** The bank movement, for the {@code bank_transaction.*} events. */
    public String getBankTransactionToken() {
        return bankTransactionToken;
    }

    @Override
    public String toString() {
        return "Webhook[id=" + id + ", event=" + event + ", orderToken=" + orderToken + ", paymentLinkToken=" + paymentLinkToken
            + ", linkPaymentToken=" + linkPaymentToken + ", subscriptionToken=" + subscriptionToken + ", transactionToken=" + transactionToken + ", posSaleToken=" + posSaleToken
            + ", bankTransactionToken=" + bankTransactionToken + "]";
    }
}
