package com.odemehub.response;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * One line of a POS sale, as the device was given it: the name cut to what
 * a receipt line takes.
 */
public final class POSSaleItem {

    private final String name;
    private final int quantity;
    private final String unitAmount;
    private final int taxRate;
    private final String discountAmount;

    private POSSaleItem(JsonNode item) {
        this.name = Read.string(item.path("name"));
        this.quantity = Read.integer(item.path("quantity"));
        this.unitAmount = Read.string(item.path("unit_amount"));
        this.taxRate = Read.integer(item.path("tax_rate"));
        this.discountAmount = Read.nonEmptyString(item.path("discount_amount"));
    }

    public static POSSaleItem fromBody(JsonNode item) {
        return new POSSaleItem(item);
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    /** The price of one, tax included, as digits with the kurus behind a point. */
    public String getUnitAmount() {
        return unitAmount;
    }

    /** The tax inside the price, as a percentage: 0, 1, 10 or 20. */
    public int getTaxRate() {
        return taxRate;
    }

    /** What is taken off the whole line; null when nothing is. */
    public String getDiscountAmount() {
        return discountAmount;
    }

    @Override
    public String toString() {
        return "POSSaleItem[name=" + name + ", quantity=" + quantity + ", unitAmount=" + unitAmount + ", taxRate=" + taxRate
            + ", discountAmount=" + discountAmount + "]";
    }
}
