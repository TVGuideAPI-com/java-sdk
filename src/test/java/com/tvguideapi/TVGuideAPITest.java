package com.tvguideapi;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;

class TVGuideAPITest {
    static final class Fake implements Transport {
        final Deque<Result> answers = new ArrayDeque<>();
        final List<String> urls = new ArrayList<>();
        final List<Map<String, String>> headers = new ArrayList<>();

        Fake add(int status, Map<String, String> h, String body) { answers.add(new Result(status, h, body.getBytes(StandardCharsets.UTF_8))); return this; }

        @Override public Result send(String method, String url, Map<String, String> h, byte[] body) {
            urls.add(url); headers.add(h);
            return answers.isEmpty() ? new Result(500, Map.of(), "{}".getBytes()) : answers.poll();
        }
    }

    @Test void countryNow() {
        Fake f = new Fake().add(200, Map.of("x-ratelimit-remaining", "59"), "{\"data\":[{\"channel\":\"ch_1\",\"now\":{\"title\":\"EastEnders\"}}],\"meta\":{\"count\":1}}");
        Response r = TVGuideAPI.builder().apiKey("tvg_live_test").transport(f).build().countryNow("gb");
        assertEquals("https://api.tvguideapi.com/v1/countries/GB/now", f.urls.get(0));
        assertEquals("Bearer tvg_live_test", f.headers.get(0).get("Authorization"));
        assertEquals("EastEnders", ((Map<?, ?>) r.list().get(0).get("now")).get("title"));
        assertEquals(59, r.rateLimitRemaining());
    }

    @Test void paginateFollowsNext() {
        Fake f = new Fake().add(200, Map.of(), "{\"data\":[{\"i\":1},{\"i\":2}],\"meta\":{\"next\":\"c_2\"}}").add(200, Map.of(), "{\"data\":[{\"i\":3}],\"meta\":{\"next\":null}}");
        List<Object> got = new ArrayList<>();
        for (Map<String, Object> m : TVGuideAPI.builder().apiKey("k").transport(f).build().paginate("/v1/channels", Map.of())) got.add(m.get("i"));
        assertEquals(List.of(1L, 2L, 3L), got);
        assertTrue(f.urls.get(1).contains("cursor=c_2"));
    }

    @Test void errorsAreTyped() {
        Fake f = new Fake().add(403, Map.of(), "{\"error\":{\"code\":\"upgrade_required\",\"message\":\"Today needs the Live plan.\"}}");
        ApiException e = assertThrows(ApiException.UpgradeRequired.class, () -> TVGuideAPI.builder().apiKey("k").transport(f).build().countryNow("US"));
        assertEquals("upgrade_required", e.code());
        Fake g = new Fake().add(401, Map.of(), "{\"error\":{\"code\":\"unauthorized\",\"message\":\"That key is not valid.\"}}");
        assertThrows(ApiException.Authentication.class, () -> TVGuideAPI.builder().apiKey("bad").transport(g).build().me());
    }

    @Test void retriesOn429() {
        Fake f = new Fake().add(429, Map.of("retry-after", "1"), "{}").add(200, Map.of(), "{\"data\":{\"plan\":\"live\"},\"meta\":{}}");
        assertEquals("live", TVGuideAPI.builder().apiKey("k").retries(1).transport(f).build().me().object().get("plan"));
        assertEquals(2, f.urls.size());
    }

    @Test void whatIsNotSentAgain() {
        Fake f = new Fake().add(429, Map.of("retry-after", "9999"), "{\"error\":{\"code\":\"quota_exceeded\",\"message\":\"Used up.\"}}");
        assertThrows(ApiException.RateLimit.class, () -> TVGuideAPI.builder().apiKey("k").transport(f).build().me());
        assertEquals(1, f.urls.size());
        Fake g = new Fake().add(502, Map.of(), "<html>");
        assertThrows(ApiException.class, () -> TVGuideAPI.builder().apiKey("k").transport(g).build().testWebhook("wh_1"));
        assertEquals(1, g.urls.size());
    }

    @Test void webhookSignature() throws Exception {
        byte[] body = "{\"event\":\"listing.changed\"}".getBytes(StandardCharsets.UTF_8);
        long t = System.currentTimeMillis() / 1000;
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec("whsec_test".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        mac.update((t + ".").getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder(); for (byte x : mac.doFinal(body)) hex.append(String.format("%02x", x));
        assertTrue(TVGuideAPI.verifyWebhook(body, "t=" + t + ",v1=" + hex, "whsec_test"));
        assertFalse(TVGuideAPI.verifyWebhook("x".getBytes(), "t=" + t + ",v1=" + hex, "whsec_test"));
    }
}
