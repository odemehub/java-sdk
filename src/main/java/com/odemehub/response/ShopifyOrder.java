package com.odemehub.response;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * The Shopify order a sale rung up from Shopify POS belongs to.
 */
public final class ShopifyOrder {

    private final String id;
    private final String name;

    private ShopifyOrder(JsonNode shopifyOrder) {
        this.id = Read.string(shopifyOrder.path("id"));
        this.name = Read.string(shopifyOrder.path("name"));
    }

    public static ShopifyOrder fromBody(JsonNode shopifyOrder) {
        return new ShopifyOrder(shopifyOrder);
    }

    static ShopifyOrder in(JsonNode shopifyOrder) {
        return Read.object(shopifyOrder) == null ? null : new ShopifyOrder(shopifyOrder);
    }

    /** The order's id at Shopify. */
    public String getId() {
        return id;
    }

    /** The order's name as Shopify shows it: "#1001". */
    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "ShopifyOrder[id=" + id + ", name=" + name + "]";
    }
}
