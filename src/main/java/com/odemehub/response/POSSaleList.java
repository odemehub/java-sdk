package com.odemehub.response;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/**
 * A page of the POS sales asked after, oldest first; an empty one when
 * nothing matched. The days are given only when the sales were asked for by
 * days, and are the ones the gateway used: the ones asked for, or the last
 * seven when none were.
 */
public final class POSSaleList {

    private final Result result;
    private final String createdFrom;
    private final String createdTo;
    private final Pagination pagination;
    private final List<POSSale> posSales;

    private POSSaleList(JsonNode body) {
        this.result = Result.fromBody(body);
        this.createdFrom = Read.nonEmptyString(body.path("created_from"));
        this.createdTo = Read.nonEmptyString(body.path("created_to"));
        this.pagination = Pagination.in(body.path("pagination"));
        this.posSales = Read.list(body.path("pos_sales"), POSSale::fromBody);
    }

    public static POSSaleList fromBody(JsonNode body) {
        return new POSSaleList(body);
    }

    public Result getResult() {
        return result;
    }

    /** The first day listed, {@code YYYY-MM-DD} in the team's timezone; null when they were asked for by token or reference. */
    public String getCreatedFrom() {
        return createdFrom;
    }

    /** The last day listed, the same way. */
    public String getCreatedTo() {
        return createdTo;
    }

    /** Which page this is and how many records there are in all; ask for the next with {@code page(...)}. Null only for an answer that carries none. */
    public Pagination getPagination() {
        return pagination;
    }

    public List<POSSale> getPosSales() {
        return posSales;
    }

    @Override
    public String toString() {
        return "POSSaleList[result=" + result + ", createdFrom=" + createdFrom + ", createdTo=" + createdTo
            + ", pagination=" + pagination + ", posSales=" + posSales + "]";
    }
}
