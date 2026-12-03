package com.odemehub.response;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * The POS device a sale was sent to, as it is named in the panel.
 */
public final class POSSaleDevice {

    private final String token;
    private final String name;

    private POSSaleDevice(JsonNode posDevice) {
        this.token = Read.string(posDevice.path("token"));
        this.name = Read.string(posDevice.path("name"));
    }

    public static POSSaleDevice fromBody(JsonNode posDevice) {
        return new POSSaleDevice(posDevice);
    }

    static POSSaleDevice in(JsonNode posDevice) {
        return Read.object(posDevice) == null ? null : new POSSaleDevice(posDevice);
    }

    /** The device's token, which a sale names it by in {@code posDeviceToken}. */
    public String getToken() {
        return token;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "POSSaleDevice[token=" + token + ", name=" + name + "]";
    }
}
