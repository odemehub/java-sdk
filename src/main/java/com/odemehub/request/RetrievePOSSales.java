package com.odemehub.request;

/**
 * POS sales asked after: the ones sent through the gateway and the Shopify
 * POS sales rung up on the team's devices, which carry no reference.
 */
public final class RetrievePOSSales extends Retrieve<RetrievePOSSales> {

    private RetrievePOSSales(String token, String reference, String createdFrom, String createdTo, Integer page, Integer perPage) {
        super(token, reference, createdFrom, createdTo, page, perPage, RetrievePOSSales::new);
    }

    /**
     * The one record with the token.
     */
    public static RetrievePOSSales byToken(String token) {
        return new RetrievePOSSales(Fields.required(token, "token"), null, null, null, null, null);
    }

    /**
     * The merchant's own reference for them.
     */
    public static RetrievePOSSales byReference(String reference) {
        return new RetrievePOSSales(null, Fields.required(reference, "reference"), null, null, null, null);
    }

    /**
     * The records made between two days, both included, as {@code YYYY-MM-DD}.
     */
    public static RetrievePOSSales between(String createdFrom, String createdTo) {
        return new RetrievePOSSales(null, null, Fields.required(createdFrom, "createdFrom"), Fields.required(createdTo, "createdTo"), null, null);
    }

    /**
     * The records made in the last seven days.
     */
    public static RetrievePOSSales latest() {
        return new RetrievePOSSales(null, null, null, null, null, null);
    }

    @Override
    public String path() {
        return "retrieve-pos-sales";
    }
}
