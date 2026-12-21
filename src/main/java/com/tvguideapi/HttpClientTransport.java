package com.tvguideapi;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/** The default transport: Java's own java.net.http client, HTTPS only, gzip accepted. */
public final class HttpClientTransport implements Transport {
    private final HttpClient http;
    private final Duration timeout;

    public HttpClientTransport(Duration timeout) {
        this.timeout = timeout;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).followRedirects(HttpClient.Redirect.NORMAL).build();
    }

    @Override
    public Result send(String method, String url, Map<String, String> headers, byte[] body) throws Exception {
        if (!url.startsWith("https://")) throw new IllegalArgumentException("Only HTTPS is used");
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(url)).timeout(timeout)
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofByteArray(body))
                .header("Accept-Encoding", "gzip");
        headers.forEach(b::header);
        HttpResponse<byte[]> r = http.send(b.build(), HttpResponse.BodyHandlers.ofByteArray());
        Map<String, String> h = new HashMap<>();
        for (Map.Entry<String, List<String>> e : r.headers().map().entrySet()) if (!e.getValue().isEmpty()) h.put(e.getKey().toLowerCase(), e.getValue().get(0));
        byte[] raw = r.body();
        if ("gzip".equalsIgnoreCase(h.get("content-encoding"))) {
            try (GZIPInputStream in = new GZIPInputStream(new ByteArrayInputStream(raw))) { raw = in.readAllBytes(); } catch (IOException e) { /* not gzip after all */ }
        }
        return new Result(r.statusCode(), h, raw);
    }
}
