package com.odemehub.response;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * The answer about one POS sale: sent just now, or cancelled. A step the
 * device turned down on a cancellation is not thrown: the result says why,
 * and the sale is as it was.
 */
public final class POSSaleDetails {

    private final Result result;
    private final POSSale posSale;

    private POSSaleDetails(JsonNode body) {
        this.result = Result.fromBody(body);
        this.posSale = POSSale.in(body.path("pos_sale"));
    }

    public static POSSaleDetails fromBody(JsonNode body) {
        return new POSSaleDetails(body);
    }

    public Result getResult() {
        return result;
    }

    /** The sale as it now stands. */
    public POSSale getPosSale() {
        return posSale;
    }

    @Override
    public String toString() {
        return "POSSaleDetails[result=" + result + ", posSale=" + posSale + "]";
    }
}
