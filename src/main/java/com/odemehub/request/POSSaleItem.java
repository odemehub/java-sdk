package com.odemehub.request;

import java.util.Map;

/**
 * One line of a sale rung up on a POS device, as it is printed on the
 * receipt: a name, how many, the price of one with the tax inside it, the
 * tax rate, and a discount on the line if there is one. The sale comes to
 * what its lines come to; it is never sent.
 */
public final class POSSaleItem {

    private final String name;
    private final int quantity;
    private final String unitAmount;
    private final int taxRate;
    private final String discountAmount;

    private POSSaleItem(Builder builder) {
        this.name = Fields.required(builder.name, "name");
        this.quantity = Fields.required(builder.quantity, "quantity");
        this.unitAmount = Fields.required(builder.unitAmount, "unitAmount");
        this.taxRate = Fields.required(builder.taxRate, "taxRate");
        this.discountAmount = builder.discountAmount;
    }

    public static Builder builder() {
        return new Builder();
    }

    Map<String, Object> toBody() {
        return Fields.said(
            "name", name,
            "quantity", quantity,
            "unit_amount", unitAmount,
            "tax_rate", taxRate,
            "discount_amount", discountAmount
        );
    }

    @Override
    public String toString() {
        return "POSSaleItem[name=" + name + ", quantity=" + quantity + ", unitAmount=" + unitAmount + ", taxRate=" + taxRate
            + ", discountAmount=" + discountAmount + "]";
    }

    public static final class Builder {

        private String name;
        private Integer quantity;
        private String unitAmount;
        private Integer taxRate;
        private String discountAmount;

        private Builder() {
        }

        /** What is sold, at most 255 characters; the receipt prints the first 40. */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /** 1 to 9999. */
        public Builder quantity(int quantity) {
            this.quantity = quantity;
            return this;
        }

        /** The price of one, tax included, as digits with the kurus behind a point: "50.00". */
        public Builder unitAmount(String unitAmount) {
            this.unitAmount = unitAmount;
            return this;
        }

        /** The tax inside the price, as a percentage: 0, 1, 10 or 20. */
        public Builder taxRate(int taxRate) {
            this.taxRate = taxRate;
            return this;
        }

        /** What is taken off the whole line, less than the line comes to: "10.00". */
        public Builder discountAmount(String discountAmount) {
            this.discountAmount = discountAmount;
            return this;
        }

        public POSSaleItem build() {
            return new POSSaleItem(this);
        }
    }
}
