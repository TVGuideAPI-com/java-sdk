package com.tvguideapi;

import java.util.Map;

/**
 * Any error the API answers with. {@link #code()} is the API's own code (unauthorized, bad_request, unknown_parameter,
 * upgrade_required, not_found, rate_limited, quota_exceeded, too_many_at_once, server_error).
 * See https://tvguideapi.com/documentation
 */
public class ApiException extends RuntimeException {
    private final int status;
    private final String code;
    private final Map<String, String> headers;

    public ApiException(String message, int status, String code, Map<String, String> headers) {
        super(message);
        this.status = status;
        this.code = code;
        this.headers = headers == null ? Map.of() : headers;
    }

    public int status() { return status; }
    public String code() { return code; }
    public Map<String, String> headers() { return headers; }

    /** Seconds the API asks you to wait before the next call (Retry-After), or -1 if it did not say. */
    public int retryAfter() {
        String v = headers.get("retry-after");
        try { return v == null ? -1 : Integer.parseInt(v.trim()); } catch (NumberFormatException e) { return -1; }
    }

    /** The key is missing or not valid (401 unauthorized). Your keys: https://tvguideapi.com/account */
    public static final class Authentication extends ApiException {
        public Authentication(String m, int s, String c, Map<String, String> h) { super(m, s, c, h); }
    }

    /** The call needs a higher plan (403 upgrade_required). Plans: https://tvguideapi.com/pricing */
    public static final class UpgradeRequired extends ApiException {
        public UpgradeRequired(String m, int s, String c, Map<String, String> h) { super(m, s, c, h); }
    }

    /** No channel, show, episode or event has that id (404 not_found). */
    public static final class NotFound extends ApiException {
        public NotFound(String m, int s, String c, Map<String, String> h) { super(m, s, c, h); }
    }

    /** Too many calls a minute or at once, or the quota is used (429). See {@link #retryAfter()}. */
    public static final class RateLimit extends ApiException {
        public RateLimit(String m, int s, String c, Map<String, String> h) { super(m, s, c, h); }
    }

    /** A parameter is wrong or unknown (400 bad_request, unknown_parameter). */
    public static final class Validation extends ApiException {
        public Validation(String m, int s, String c, Map<String, String> h) { super(m, s, c, h); }
    }
}
