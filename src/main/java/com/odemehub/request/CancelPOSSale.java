package com.odemehub.request;

import java.util.Map;

/**
 * Giving up on a POS sale, named by its token in the address and again in
 * the body. Only a sale sent through the gateway, and only one that failed:
 * a Shopify POS sale is cancelled from Shopify POS. The cards a split sale
 * took are given back one call at a time; while the sale is still
 * {@code failed}, call again, and it is done once it is {@code cancelled}.
 */
public final class CancelPOSSale extends Message {

    private final String token;

    /**
     * @param token The sale's token in the gateway.
     */
    public CancelPOSSale(String token) {
        this.token = Fields.required(token, "token");
    }

    @Override
    public String path() {
        return "cancel-pos-sale/" + token;
    }

    @Override
    public Map<String, Object> toBody() {
        return Fields.of("token", token);
    }
}
