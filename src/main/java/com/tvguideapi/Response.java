package com.tvguideapi;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * One answer: {@link #data()} (a List for lists, a Map for one object), {@link #meta()} (count, next cursor, took_ms)
 * and what your plan has left. https://tvguideapi.com/documentation/paging
 */
public final class Response {
    private final Object data;
    private final Map<String, Object> meta;
    private final int status;
    private final Map<String, String> headers;

    Response(Object data, Map<String, Object> meta, int status, Map<String, String> headers) {
        this.data = data;
        this.meta = meta == null ? Map.of() : meta;
        this.status = status;
        this.headers = headers == null ? Map.of() : headers;
    }

    public Object data() { return data; }
    public Map<String, Object> meta() { return meta; }
    public int status() { return status; }
    public Map<String, String> headers() { return headers; }

    /** The data as a list of objects (each a Map); empty when the answer is one object or nothing. */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> list() {
        return data instanceof List ? (List<Map<String, Object>>) data : Collections.emptyList();
    }

    /** The data as one object; empty when the answer is a list. */
    @SuppressWarnings("unchecked")
    public Map<String, Object> object() {
        return data instanceof Map ? (Map<String, Object>) data : Collections.emptyMap();
    }

    /** The cursor for the next page, or null on the last. */
    public String next() {
        Object n = meta.get("next");
        return n instanceof String && !((String) n).isEmpty() ? (String) n : null;
    }

    /** Calls left this minute (X-RateLimit-Remaining), or -1. */
    public long rateLimitRemaining() { return num("x-ratelimit-remaining"); }
    /** Calls allowed a minute on your plan (X-RateLimit-Limit), or -1. */
    public long rateLimitLimit() { return num("x-ratelimit-limit"); }
    /** Calls left today or this month (X-Quota-Remaining), or -1. */
    public long quotaRemaining() { return num("x-quota-remaining"); }

    private long num(String h) {
        try { return Long.parseLong(headers.getOrDefault(h, "-1").trim()); } catch (NumberFormatException e) { return -1; }
    }
}
