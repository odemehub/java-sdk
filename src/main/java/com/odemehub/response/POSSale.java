package com.odemehub.response;

import com.fasterxml.jackson.databind.JsonNode;
import com.odemehub.enums.CardScheme;
import com.odemehub.enums.Currency;
import com.odemehub.enums.POSPaymentType;
import com.odemehub.enums.POSSaleStatus;
import java.util.List;

/**
 * A sale rung up on one of the team's POS devices, as the gateway keeps it:
 * where it stands, what was sold, how it was paid and the receipt the device
 * printed. One sent through the gateway carries the merchant's reference;
 * one rung up from Shopify POS carries its Shopify order instead.
 */
public final class POSSale {

    private final String token;
    private final String reference;
    private final ShopifyOrder shopifyOrder;
    private final POSSaleStatus status;
    private final String amount;
    private final Currency currency;
    private final POSPaymentType paymentType;
    private final List<POSSalePayment> payments;
    private final List<POSSaleItem> items;
    private final POSSaleDevice posDevice;
    private final String receiptNo;
    private final String authorizationCode;
    private final CardScheme scheme;
    private final String lastFourDigit;
    private final String errorCode;
    private final String errorMessage;
    private final boolean isTest;
    private final String completedAt;
    private final String createdAt;

    private POSSale(JsonNode posSale) {
        this.token = Read.string(posSale.path("token"));
        this.reference = Read.nonEmptyString(posSale.path("reference"));
        this.shopifyOrder = ShopifyOrder.in(posSale.path("shopify_order"));
        this.status = POSSaleStatus.from(Read.optionalString(posSale.path("status")));
        this.amount = Read.string(posSale.path("amount"));
        this.currency = Currency.from(Read.optionalString(posSale.path("currency")));
        this.paymentType = POSPaymentType.from(Read.optionalString(posSale.path("payment_type")));
        this.payments = Read.list(posSale.path("payments"), POSSalePayment::fromBody);
        this.items = Read.list(posSale.path("items"), POSSaleItem::fromBody);
        this.posDevice = POSSaleDevice.in(posSale.path("pos_device"));
        this.receiptNo = Read.nonEmptyString(posSale.path("receipt_no"));
        this.authorizationCode = Read.nonEmptyString(posSale.path("authorization_code"));
        this.scheme = CardScheme.from(Read.optionalString(posSale.path("scheme")));
        this.lastFourDigit = Read.nonEmptyString(posSale.path("last_four_digit"));
        this.errorCode = Read.nonEmptyString(posSale.path("error_code"));
        this.errorMessage = Read.nonEmptyString(posSale.path("error_message"));
        this.isTest = Read.bool(posSale.path("is_test"));
        this.completedAt = Read.nonEmptyString(posSale.path("completed_at"));
        this.createdAt = Read.nonEmptyString(posSale.path("created_at"));
    }

    public static POSSale fromBody(JsonNode posSale) {
        return new POSSale(posSale);
    }

    /**
     * The sale an answer carries under this key, or null when it carries none.
     */
    static POSSale in(JsonNode posSale) {
        return Read.object(posSale) == null ? null : new POSSale(posSale);
    }

    /** The sale's token in the gateway; name it to ask after it or give up on it. */
    public String getToken() {
        return token;
    }

    /** The merchant's own reference for the sale; null for a Shopify POS sale. */
    public String getReference() {
        return reference;
    }

    /** The Shopify order the sale belongs to; null for a sale sent through the gateway. */
    public ShopifyOrder getShopifyOrder() {
        return shopifyOrder;
    }

    /** Where the sale stands; null for a state this version does not know. */
    public POSSaleStatus getStatus() {
        return status;
    }

    /** What the lines come to, their discounts taken off. */
    public String getAmount() {
        return amount;
    }

    /** Always {@code TRY}. */
    public Currency getCurrency() {
        return currency;
    }

    /** How the customer pays; null for a type this version does not know. */
    public POSPaymentType getPaymentType() {
        return paymentType;
    }

    /** The parts of a split sale, the cash part first; empty for a sale paid one way. */
    public List<POSSalePayment> getPayments() {
        return payments;
    }

    public List<POSSaleItem> getItems() {
        return items;
    }

    /** The device the sale was sent to. */
    public POSSaleDevice getPosDevice() {
        return posDevice;
    }

    /** The receipt's number on the device; null until one is printed. */
    public String getReceiptNo() {
        return receiptNo;
    }

    /** The bank's authorization code for a card sale; null otherwise. */
    public String getAuthorizationCode() {
        return authorizationCode;
    }

    /** The scheme of the card the sale was paid with; null until it is paid, or when the device does not say. */
    public CardScheme getScheme() {
        return scheme;
    }

    /** The last four digits of that card, the same way. */
    public String getLastFourDigit() {
        return lastFourDigit;
    }

    /** The device's code for why the sale stopped: "ERR_NO_PAPER"; null when it did not. */
    public String getErrorCode() {
        return errorCode;
    }

    /** Why the sale stopped, in words; null when it did not. */
    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isTest() {
        return isTest;
    }

    /** When the sale was completed, ISO 8601 in UTC; null until it is. */
    public String getCompletedAt() {
        return completedAt;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "POSSale[token=" + token + ", reference=" + reference + ", status=" + status + ", amount=" + amount
            + ", currency=" + currency + ", paymentType=" + paymentType + ", posDevice=" + posDevice + ", errorCode=" + errorCode + "]";
    }
}
