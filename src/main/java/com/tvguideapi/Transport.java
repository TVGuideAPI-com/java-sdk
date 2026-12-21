package com.tvguideapi;

import java.util.Map;

/** Sends one HTTP request. Swap it for your own (OkHttp, Apache HttpClient, a test double). */
@FunctionalInterface
public interface Transport {
    /** The answer: status, headers with lower-case names, body. */
    final class Result {
        public final int status;
        public final Map<String, String> headers;
        public final byte[] body;

        public Result(int status, Map<String, String> headers, byte[] body) {
            this.status = status;
            this.headers = headers;
            this.body = body;
        }
    }

    Result send(String method, String url, Map<String, String> headers, byte[] body) throws Exception;
}
