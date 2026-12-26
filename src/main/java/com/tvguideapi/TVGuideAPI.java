package com.tvguideapi;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.StringJoiner;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * The TV Guide API client.
 *
 * <pre>{@code
 * TVGuideAPI tvg = new TVGuideAPI(System.getenv("TVG_KEY"));
 * for (Map<String, Object> row : tvg.countryNow("GB").list()) System.out.println(row.get("name"));
 * }</pre>
 *
 * Every method returns a {@link Response}. Every time in an answer is UTC. Full reference:
 * https://tvguideapi.com/documentation
 */
public final class TVGuideAPI {
    public static final String VERSION = "1.0.1";
    public static final String BASE_URL = "https://api.tvguideapi.com";

    private final String key;
    private final String baseUrl;
    private final int retries;
    private final Transport transport;

    /** A client with the default settings. Get a free key at https://tvguideapi.com/account */
    public TVGuideAPI(String apiKey) { this(builder().apiKey(apiKey)); }

    private TVGuideAPI(Builder b) {
        String k = b.apiKey == null ? System.getenv("TVG_KEY") : b.apiKey;
        if (k == null || k.isBlank()) throw new IllegalArgumentException("An API key is needed: get a free one at https://tvguideapi.com/account");
        this.key = k.trim();
        this.baseUrl = b.baseUrl.replaceAll("/+$", "");
        this.retries = Math.max(0, b.retries);
        this.transport = b.transport != null ? b.transport : new HttpClientTransport(b.timeout);
    }

    public static Builder builder() { return new Builder(); }

    /** Settings: key (defaults to TVG_KEY), base URL, timeout, retries on 429 and 5xx, and the transport. */
    public static final class Builder {
        private String apiKey;
        private String baseUrl = BASE_URL;
        private Duration timeout = Duration.ofSeconds(30);
        private int retries = 2;
        private Transport transport;

        public Builder apiKey(String v) { this.apiKey = v; return this; }
        public Builder baseUrl(String v) { this.baseUrl = v; return this; }
        public Builder timeout(Duration v) { this.timeout = v; return this; }
        public Builder retries(int v) { this.retries = v; return this; }
        public Builder transport(Transport v) { this.transport = v; return this; }
        public TVGuideAPI build() { return new TVGuideAPI(this); }
    }

    // ---------------------------------------------------------------- channels
    /** Every channel, filtered by country, category or logo. https://tvguideapi.com/documentation/channels */
    public Response channels(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/channels", qs);
    }
    /** Every channel, filtered by country, category or logo. https://tvguideapi.com/documentation/channels */
    public Response channels() { return channels(Map.of()); }
    /** Find a channel by name. https://tvguideapi.com/documentation/channels-search */
    public Response searchChannels(String q, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); qs.put("q", q); 
        return get("/v1/channels/search", qs);
    }
    /** Find a channel by name. https://tvguideapi.com/documentation/channels-search */
    public Response searchChannels(String q) { return searchChannels(q, Map.of()); }
    /** One channel. https://tvguideapi.com/documentation/channels-id */
    public Response channel(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/channels/" + enc(id), qs);
    }
    /** One channel. https://tvguideapi.com/documentation/channels-id */
    public Response channel(String id) { return channel(id, Map.of()); }
    /** A channel's day, slot by slot (params: date, tz, fields). https://tvguideapi.com/documentation/channels-id-schedule */
    public Response schedule(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/channels/" + enc(id) + "/schedule", qs);
    }
    /** A channel's day, slot by slot (params: date, tz, fields). https://tvguideapi.com/documentation/channels-id-schedule */
    public Response schedule(String id) { return schedule(id, Map.of()); }
    /** Now and next on a channel. https://tvguideapi.com/documentation/channels-id-now */
    public Response channelNow(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/channels/" + enc(id) + "/now", qs);
    }
    /** Now and next on a channel. https://tvguideapi.com/documentation/channels-id-now */
    public Response channelNow(String id) { return channelNow(id, Map.of()); }
    /** The next programmes on a channel (params: count). https://tvguideapi.com/documentation/channels-id-next */
    public Response channelNext(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/channels/" + enc(id) + "/next", qs);
    }
    /** The next programmes on a channel (params: count). https://tvguideapi.com/documentation/channels-id-next */
    public Response channelNext(String id) { return channelNext(id, Map.of()); }
    /** Where to watch a channel free. https://tvguideapi.com/documentation/channels-id-free-view */
    public Response freeView(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/channels/" + enc(id) + "/free-view", qs);
    }
    /** Where to watch a channel free. https://tvguideapi.com/documentation/channels-id-free-view */
    public Response freeView(String id) { return freeView(id, Map.of()); }
    /** A channel's past schedules, up to 31 days a call (Archive plan). https://tvguideapi.com/documentation/channels-id-history */
    public Response history(String id, String from, String to, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); qs.put("from", from); qs.put("to", to); 
        return get("/v1/channels/" + enc(id) + "/history", qs);
    }
    /** A channel's past schedules, up to 31 days a call (Archive plan). https://tvguideapi.com/documentation/channels-id-history */
    public Response history(String id, String from, String to) { return history(id, from, to, Map.of()); }

    // ---------------------------------------------------------------- countries
    /** Every country with its channel counts. https://tvguideapi.com/documentation/countries */
    public Response countries(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/countries", qs);
    }
    /** Every country with its channel counts. https://tvguideapi.com/documentation/countries */
    public Response countries() { return countries(Map.of()); }
    /** One country and how full its data is. https://tvguideapi.com/documentation/countries-country */
    public Response country(String cc, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/countries/" + cc(cc), qs);
    }
    /** One country and how full its data is. https://tvguideapi.com/documentation/countries-country */
    public Response country(String cc) { return country(cc, Map.of()); }
    /** Every channel in a country. https://tvguideapi.com/documentation/countries-country-channels */
    public Response countryChannels(String cc, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/countries/" + cc(cc) + "/channels", qs);
    }
    /** Every channel in a country. https://tvguideapi.com/documentation/countries-country-channels */
    public Response countryChannels(String cc) { return countryChannels(cc, Map.of()); }
    /** What is on now on every channel in a country. https://tvguideapi.com/documentation/countries-country-now */
    public Response countryNow(String cc, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/countries/" + cc(cc) + "/now", qs);
    }
    /** What is on now on every channel in a country. https://tvguideapi.com/documentation/countries-country-now */
    public Response countryNow(String cc) { return countryNow(cc, Map.of()); }
    /** Prime time tonight on every channel in a country (params: from_hour). https://tvguideapi.com/documentation/countries-country-tonight */
    public Response countryTonight(String cc, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/countries/" + cc(cc) + "/tonight", qs);
    }
    /** Prime time tonight on every channel in a country (params: from_hour). https://tvguideapi.com/documentation/countries-country-tonight */
    public Response countryTonight(String cc) { return countryTonight(cc, Map.of()); }
    /** How full a country's data is on a day (params: date). https://tvguideapi.com/documentation/countries-country-coverage */
    public Response countryCoverage(String cc, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/countries/" + cc(cc) + "/coverage", qs);
    }
    /** How full a country's data is on a day (params: date). https://tvguideapi.com/documentation/countries-country-coverage */
    public Response countryCoverage(String cc) { return countryCoverage(cc, Map.of()); }

    // ---------------------------------------------------------------- guide
    /** A guide grid for up to 50 channels, or a country (params: channels or country, from, to). https://tvguideapi.com/documentation/guide */
    public Response guide(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/guide", qs);
    }
    /** A guide grid for up to 50 channels, or a country (params: channels or country, from, to). https://tvguideapi.com/documentation/guide */
    public Response guide() { return guide(Map.of()); }
    /** What is on now across channels or countries. https://tvguideapi.com/documentation/now */
    public Response now(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/now", qs);
    }
    /** What is on now across channels or countries. https://tvguideapi.com/documentation/now */
    public Response now() { return now(Map.of()); }
    /** What comes next across channels or countries. https://tvguideapi.com/documentation/next */
    public Response nextUp(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/next", qs);
    }
    /** What comes next across channels or countries. https://tvguideapi.com/documentation/next */
    public Response nextUp() { return nextUp(Map.of()); }
    /** One programme slot. https://tvguideapi.com/documentation/listings-id */
    public Response listing(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/listings/" + enc(id), qs);
    }
    /** One programme slot. https://tvguideapi.com/documentation/listings-id */
    public Response listing(String id) { return listing(id, Map.of()); }
    /** Search the listings by words. https://tvguideapi.com/documentation/listings-search */
    public Response searchListings(String q, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); qs.put("q", q); 
        return get("/v1/listings/search", qs);
    }
    /** Search the listings by words. https://tvguideapi.com/documentation/listings-search */
    public Response searchListings(String q) { return searchListings(q, Map.of()); }
    /** New series and season premieres. https://tvguideapi.com/documentation/premieres */
    public Response premieres(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/premieres", qs);
    }
    /** New series and season premieres. https://tvguideapi.com/documentation/premieres */
    public Response premieres() { return premieres(Map.of()); }
    /** Programmes airing live. https://tvguideapi.com/documentation/live */
    public Response live(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/live", qs);
    }
    /** Programmes airing live. https://tvguideapi.com/documentation/live */
    public Response live() { return live(Map.of()); }
    /** Every listing that moved, appeared or went since a time. https://tvguideapi.com/documentation/changes */
    public Response changes(String since, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); qs.put("since", since); 
        return get("/v1/changes", qs);
    }
    /** Every listing that moved, appeared or went since a time. https://tvguideapi.com/documentation/changes */
    public Response changes(String since) { return changes(since, Map.of()); }
    /** The nightly bulk files (Complete plan). https://tvguideapi.com/documentation/exports */
    public Response exports(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/exports", qs);
    }
    /** The nightly bulk files (Complete plan). https://tvguideapi.com/documentation/exports */
    public Response exports() { return exports(Map.of()); }

    // ---------------------------------------------------------------- shows
    /** Find a show by name. https://tvguideapi.com/documentation/shows-search */
    public Response searchShows(String q, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); qs.put("q", q); 
        return get("/v1/shows/search", qs);
    }
    /** Find a show by name. https://tvguideapi.com/documentation/shows-search */
    public Response searchShows(String q) { return searchShows(q, Map.of()); }
    /** One show. https://tvguideapi.com/documentation/shows-id */
    public Response show(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/shows/" + enc(id), qs);
    }
    /** One show. https://tvguideapi.com/documentation/shows-id */
    public Response show(String id) { return show(id, Map.of()); }
    /** A show's episodes. https://tvguideapi.com/documentation/shows-id-episodes */
    public Response showEpisodes(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/shows/" + enc(id) + "/episodes", qs);
    }
    /** A show's episodes. https://tvguideapi.com/documentation/shows-id-episodes */
    public Response showEpisodes(String id) { return showEpisodes(id, Map.of()); }
    /** A show's cast. https://tvguideapi.com/documentation/shows-id-cast */
    public Response showCast(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/shows/" + enc(id) + "/cast", qs);
    }
    /** A show's cast. https://tvguideapi.com/documentation/shows-id-cast */
    public Response showCast(String id) { return showCast(id, Map.of()); }
    /** Where and when a show airs next. https://tvguideapi.com/documentation/shows-id-airings */
    public Response showAirings(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/shows/" + enc(id) + "/airings", qs);
    }
    /** Where and when a show airs next. https://tvguideapi.com/documentation/shows-id-airings */
    public Response showAirings(String id) { return showAirings(id, Map.of()); }
    /** Every past airing of a show (Archive plan). https://tvguideapi.com/documentation/shows-id-history */
    public Response showHistory(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/shows/" + enc(id) + "/history", qs);
    }
    /** Every past airing of a show (Archive plan). https://tvguideapi.com/documentation/shows-id-history */
    public Response showHistory(String id) { return showHistory(id, Map.of()); }
    /** One episode. https://tvguideapi.com/documentation/episodes-id */
    public Response episode(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/episodes/" + enc(id), qs);
    }
    /** One episode. https://tvguideapi.com/documentation/episodes-id */
    public Response episode(String id) { return episode(id, Map.of()); }
    /** Where and when an episode airs. https://tvguideapi.com/documentation/episodes-id-airings */
    public Response episodeAirings(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/episodes/" + enc(id) + "/airings", qs);
    }
    /** Where and when an episode airs. https://tvguideapi.com/documentation/episodes-id-airings */
    public Response episodeAirings(String id) { return episodeAirings(id, Map.of()); }
    /** Streaming services. https://tvguideapi.com/documentation/streaming */
    public Response streaming(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/streaming", qs);
    }
    /** Streaming services. https://tvguideapi.com/documentation/streaming */
    public Response streaming() { return streaming(Map.of()); }
    /** TV networks. https://tvguideapi.com/documentation/networks */
    public Response networks(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/networks", qs);
    }
    /** TV networks. https://tvguideapi.com/documentation/networks */
    public Response networks() { return networks(Map.of()); }
    /** A network's shows. https://tvguideapi.com/documentation/networks-id-shows */
    public Response networkShows(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/networks/" + enc(id) + "/shows", qs);
    }
    /** A network's shows. https://tvguideapi.com/documentation/networks-id-shows */
    public Response networkShows(String id) { return networkShows(id, Map.of()); }

    // ---------------------------------------------------------------- sport
    /** The sports held. https://tvguideapi.com/documentation/sports */
    public Response sports(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/sports", qs);
    }
    /** The sports held. https://tvguideapi.com/documentation/sports */
    public Response sports() { return sports(Map.of()); }
    /** Leagues and competitions. https://tvguideapi.com/documentation/leagues */
    public Response leagues(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/leagues", qs);
    }
    /** Leagues and competitions. https://tvguideapi.com/documentation/leagues */
    public Response leagues() { return leagues(Map.of()); }
    /** A league's events. https://tvguideapi.com/documentation/leagues-id-events */
    public Response leagueEvents(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/leagues/" + enc(id) + "/events", qs);
    }
    /** A league's events. https://tvguideapi.com/documentation/leagues-id-events */
    public Response leagueEvents(String id) { return leagueEvents(id, Map.of()); }
    /** Sport on TV by sport, league, country and day. https://tvguideapi.com/documentation/events */
    public Response events(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/events", qs);
    }
    /** Sport on TV by sport, league, country and day. https://tvguideapi.com/documentation/events */
    public Response events() { return events(Map.of()); }
    /** One event. https://tvguideapi.com/documentation/events-id */
    public Response event(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/events/" + enc(id), qs);
    }
    /** One event. https://tvguideapi.com/documentation/events-id */
    public Response event(String id) { return event(id, Map.of()); }
    /** Every channel showing an event, by country. https://tvguideapi.com/documentation/events-id-broadcasts */
    public Response eventBroadcasts(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/events/" + enc(id) + "/broadcasts", qs);
    }
    /** Every channel showing an event, by country. https://tvguideapi.com/documentation/events-id-broadcasts */
    public Response eventBroadcasts(String id) { return eventBroadcasts(id, Map.of()); }
    /** Events on now. https://tvguideapi.com/documentation/events-live */
    public Response liveEvents(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/events/live", qs);
    }
    /** Events on now. https://tvguideapi.com/documentation/events-live */
    public Response liveEvents() { return liveEvents(Map.of()); }
    /** Events coming up. https://tvguideapi.com/documentation/events-upcoming */
    public Response upcomingEvents(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/events/upcoming", qs);
    }
    /** Events coming up. https://tvguideapi.com/documentation/events-upcoming */
    public Response upcomingEvents() { return upcomingEvents(Map.of()); }
    /** Later showings of an event. https://tvguideapi.com/documentation/events-id-replays */
    public Response eventReplays(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/events/" + enc(id) + "/replays", qs);
    }
    /** Later showings of an event. https://tvguideapi.com/documentation/events-id-replays */
    public Response eventReplays(String id) { return eventReplays(id, Map.of()); }
    /** A team's events. https://tvguideapi.com/documentation/teams-id-events */
    public Response teamEvents(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/teams/" + enc(id) + "/events", qs);
    }
    /** A team's events. https://tvguideapi.com/documentation/teams-id-events */
    public Response teamEvents(String id) { return teamEvents(id, Map.of()); }
    /** Who holds a competition's rights, by country and season. https://tvguideapi.com/documentation/rights */
    public Response rights(String competition, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); qs.put("competition", competition); 
        return get("/v1/rights", qs);
    }
    /** Who holds a competition's rights, by country and season. https://tvguideapi.com/documentation/rights */
    public Response rights(String competition) { return rights(competition, Map.of()); }
    /** For bars and venues: what to show tonight, live first. https://tvguideapi.com/documentation/venue-tonight */
    public Response venueTonight(String country, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); qs.put("country", country); 
        return get("/v1/venue/tonight", qs);
    }
    /** For bars and venues: what to show tonight, live first. https://tvguideapi.com/documentation/venue-tonight */
    public Response venueTonight(String country) { return venueTonight(country, Map.of()); }
    /** For bars and venues: the week ahead. https://tvguideapi.com/documentation/venue-week */
    public Response venueWeek(String country, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); qs.put("country", country); 
        return get("/v1/venue/week", qs);
    }
    /** For bars and venues: the week ahead. https://tvguideapi.com/documentation/venue-week */
    public Response venueWeek(String country) { return venueWeek(country, Map.of()); }

    // ---------------------------------------------------------------- account
    /** Your key and plan. https://tvguideapi.com/documentation/me */
    public Response me(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/me", qs);
    }
    /** Your key and plan. https://tvguideapi.com/documentation/me */
    public Response me() { return me(Map.of()); }
    /** Your calls and limits. https://tvguideapi.com/documentation/usage */
    public Response usage(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/usage", qs);
    }
    /** Your calls and limits. https://tvguideapi.com/documentation/usage */
    public Response usage() { return usage(Map.of()); }
    /** The API's status and the freshness of every source. https://tvguideapi.com/documentation/status */
    public Response status(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/status", qs);
    }
    /** The API's status and the freshness of every source. https://tvguideapi.com/documentation/status */
    public Response status() { return status(Map.of()); }
    /** Field fill by country. https://tvguideapi.com/documentation/fields */
    public Response fields(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/fields", qs);
    }
    /** Field fill by country. https://tvguideapi.com/documentation/fields */
    public Response fields() { return fields(Map.of()); }
    /** The sources with their licences. https://tvguideapi.com/documentation/sources */
    public Response sources(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/sources", qs);
    }
    /** The sources with their licences. https://tvguideapi.com/documentation/sources */
    public Response sources() { return sources(Map.of()); }

    // ---------------------------------------------------------------- webhooks
    /** Your webhooks. https://tvguideapi.com/documentation/webhooks */
    public Response webhooks(Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/webhooks", qs);
    }
    /** Your webhooks. https://tvguideapi.com/documentation/webhooks */
    public Response webhooks() { return webhooks(Map.of()); }
    /** One webhook. https://tvguideapi.com/documentation/webhooks-id */
    public Response webhook(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return get("/v1/webhooks/" + enc(id), qs);
    }
    /** One webhook. https://tvguideapi.com/documentation/webhooks-id */
    public Response webhook(String id) { return webhook(id, Map.of()); }
    /** Remove a webhook. https://tvguideapi.com/documentation/delete-webhooks-id */
    public Response deleteWebhook(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return request("DELETE", "/v1/webhooks/" + enc(id), qs, null);
    }
    /** Remove a webhook. https://tvguideapi.com/documentation/delete-webhooks-id */
    public Response deleteWebhook(String id) { return deleteWebhook(id, Map.of()); }
    /** Send a test call to a webhook. https://tvguideapi.com/documentation/post-webhooks-id-test */
    public Response testWebhook(String id, Map<String, Object> params) {
        Map<String, Object> qs = new LinkedHashMap<>(params); 
        return request("POST", "/v1/webhooks/" + enc(id) + "/test", qs, null);
    }
    /** Send a test call to a webhook. https://tvguideapi.com/documentation/post-webhooks-id-test */
    public Response testWebhook(String id) { return testWebhook(id, Map.of()); }

    // --------------------------------------------------------- files and hooks

    /** A country or a set of channels as an XMLTV file, as text (params: country or channels, days). https://tvguideapi.com/documentation/xmltv */
    public String xmltv(Map<String, Object> params) { return new String(raw("/v1/xmltv", params), StandardCharsets.UTF_8); }

    /** Download one nightly bulk file to a path (Complete plan). https://tvguideapi.com/documentation/exports-day-file */
    public long downloadExport(String day, String file, Path saveTo) throws IOException {
        byte[] b = raw("/v1/exports/" + enc(day) + "/" + enc(file), Map.of());
        Files.write(saveTo, b);
        return b.length;
    }

    /** Register a webhook. https://tvguideapi.com/documentation/post-webhooks */
    public Response createWebhook(String url, List<String> events, Map<String, Object> filter) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("url", url); body.put("events", events); body.put("filter", filter);
        return request("POST", "/v1/webhooks", Map.of(), body);
    }

    /**
     * Check a webhook call is ours. Each call carries X-TVG-Signature: t=&lt;unix time&gt;,v1=&lt;hex&gt;, the HMAC-SHA256 of
     * "&lt;t&gt;.&lt;raw body&gt;" with your webhook's secret; calls older than toleranceSeconds are refused.
     * https://tvguideapi.com/documentation/webhook-events
     */
    public static boolean verifyWebhook(byte[] rawBody, String signatureHeader, String secret, long toleranceSeconds) {
        if (signatureHeader == null || secret == null) return false;
        long t = 0; String v1 = "";
        for (String part : signatureHeader.split(",")) {
            String[] kv = part.trim().split("=", 2);
            if (kv.length != 2) continue;
            if (kv[0].equals("t")) { try { t = Long.parseLong(kv[1]); } catch (NumberFormatException e) { return false; } }
            if (kv[0].equals("v1")) v1 = kv[1];
        }
        if (t <= 0 || v1.isEmpty() || Math.abs(System.currentTimeMillis() / 1000 - t) > toleranceSeconds) return false;
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            mac.update((t + ".").getBytes(StandardCharsets.UTF_8));
            byte[] h = mac.doFinal(rawBody);
            StringBuilder hex = new StringBuilder();
            for (byte x : h) hex.append(String.format("%02x", x));
            return java.security.MessageDigest.isEqual(hex.toString().getBytes(StandardCharsets.UTF_8), v1.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            return false;
        }
    }

    /** As above, five minutes' tolerance. */
    public static boolean verifyWebhook(byte[] rawBody, String signatureHeader, String secret) { return verifyWebhook(rawBody, signatureHeader, secret, 300); }

    // ----------------------------------------------------------------- plumbing

    /** Any GET path, for an endpoint this version has no method for yet. */
    public Response get(String path, Map<String, Object> params) { return request("GET", path, params, null); }

    /**
     * Every item across every page, following meta.next. https://tvguideapi.com/documentation/paging
     * <pre>{@code for (Map<String, Object> ch : tvg.paginate("/v1/countries/US/channels", Map.of("limit", 500))) ... }</pre>
     */
    public Iterable<Map<String, Object>> paginate(String path, Map<String, Object> params) {
        return () -> new Iterator<>() {
            private Iterator<Map<String, Object>> page = null;
            private String cursor = null;
            private boolean last = false;

            private void fill() {
                while ((page == null || !page.hasNext()) && !last) {
                    Map<String, Object> q = new LinkedHashMap<>(params);
                    if (cursor != null) q.put("cursor", cursor);
                    Response r = get(path, q);
                    page = r.list().iterator();
                    cursor = r.next();
                    if (cursor == null) last = true;
                }
            }

            @Override public boolean hasNext() { fill(); return page != null && page.hasNext(); }
            @Override public Map<String, Object> next() { if (!hasNext()) throw new NoSuchElementException(); return page.next(); }
        };
    }

    @SuppressWarnings("unchecked")
    public Response request(String method, String path, Map<String, Object> params, Map<String, Object> body) {
        Transport.Result r = call(method, path, params, body);
        Object j;
        try { j = r.body.length == 0 ? Map.of() : Json.parse(new String(r.body, StandardCharsets.UTF_8)); }
        catch (IllegalArgumentException e) { throw new ApiException("The answer was not JSON (HTTP " + r.status + ")", r.status, "bad_answer", r.headers); }
        Map<String, Object> m = j instanceof Map ? (Map<String, Object>) j : Map.of();
        Object meta = m.get("meta");
        return new Response(m.get("data"), meta instanceof Map ? (Map<String, Object>) meta : Map.of(), r.status, r.headers);
    }

    /** The body as bytes (XMLTV, bulk files). */
    public byte[] raw(String path, Map<String, Object> params) { return call("GET", path, params, null).body; }

    private Transport.Result call(String method, String path, Map<String, Object> params, Map<String, Object> body) {
        StringJoiner qs = new StringJoiner("&");
        if (params != null) for (Map.Entry<String, Object> e : params.entrySet()) {
            if (e.getValue() == null) continue;
            qs.add(enc(e.getKey()) + "=" + enc(value(e.getValue())));
        }
        String url = baseUrl + path + (qs.length() > 0 ? "?" + qs : "");
        Map<String, String> h = new LinkedHashMap<>();
        h.put("Authorization", "Bearer " + key);
        h.put("Accept", "application/json");
        h.put("User-Agent", "tvguideapi-java/" + VERSION + " (Java " + System.getProperty("java.version") + ")");
        byte[] payload = null;
        if (body != null) { h.put("Content-Type", "application/json"); payload = Json.write(body).getBytes(StandardCharsets.UTF_8); }
        Transport.Result r;
        for (int attempt = 0; ; attempt++) {
            try { r = transport.send(method, url, h, payload); if (r == null) throw new ApiException("The transport gave no answer", 0, "network", Map.of()); }
            catch (RuntimeException e) { throw e; }
            catch (Exception e) { throw new ApiException("Could not reach the API: " + e.getMessage(), 0, "network", Map.of()); }
            // a 429 or a 5xx is tried again, after the wait the API asks for (Retry-After). Not when the day's or month's
            // calls are used, and not a POST that may have been done: it could make a webhook twice
            boolean again = r.status == 429 ? !new String(r.body, StandardCharsets.UTF_8).contains("quota_exceeded") : r.status >= 500 && !method.equals("POST");
            if (again && attempt < retries) {
                int wait;
                try { wait = Integer.parseInt(r.headers.getOrDefault("retry-after", "").trim()); } catch (NumberFormatException e) { wait = 1 << attempt; }
                try { Thread.sleep(1000L * Math.max(1, Math.min(30, wait))); } catch (InterruptedException e) { Thread.currentThread().interrupt(); break; }
                continue;
            }
            break;
        }
        if (r.status >= 400) throw error(r);
        return r;
    }

    @SuppressWarnings("unchecked")
    private static ApiException error(Transport.Result r) {
        String code = "", msg = "";
        try {
            Object j = Json.parse(new String(r.body, StandardCharsets.UTF_8));
            Object e = j instanceof Map ? ((Map<String, Object>) j).getOrDefault("error", j) : null;
            if (e instanceof Map) { code = String.valueOf(((Map<String, Object>) e).getOrDefault("code", "")); msg = String.valueOf(((Map<String, Object>) e).getOrDefault("message", "")); }
        } catch (RuntimeException ignored) { /* not JSON */ }
        if (msg.isEmpty()) msg = "HTTP " + r.status;
        int s = r.status;
        if (s == 401 || code.equals("unauthorized")) return new ApiException.Authentication(msg, s, code.isEmpty() ? "unauthorized" : code, r.headers);
        if (code.equals("upgrade_required") || s == 402) return new ApiException.UpgradeRequired(msg, s, code.isEmpty() ? "upgrade_required" : code, r.headers);
        if (s == 404 || code.equals("not_found")) return new ApiException.NotFound(msg, s, code.isEmpty() ? "not_found" : code, r.headers);
        if (s == 429 || List.of("rate_limited", "quota_exceeded", "too_many_at_once").contains(code)) return new ApiException.RateLimit(msg, s, code.isEmpty() ? "rate_limited" : code, r.headers);
        if (s == 400 || s == 422 || List.of("bad_request", "unknown_parameter").contains(code)) return new ApiException.Validation(msg, s, code.isEmpty() ? "bad_request" : code, r.headers);
        return new ApiException(msg, s, code.isEmpty() ? "server_error" : code, r.headers);
    }

    private static String value(Object v) {
        if (v instanceof Iterable) { List<String> l = new ArrayList<>(); for (Object x : (Iterable<?>) v) l.add(String.valueOf(x)); return String.join(",", l); }
        return String.valueOf(v);
    }

    private static String enc(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8).replace("+", "%20"); }

    private static String cc(String cc) {
        String c = cc == null ? "" : cc.trim().toUpperCase();
        if (!c.matches("[A-Z]{2}")) throw new IllegalArgumentException("A country is its two-letter ISO code, such as GB or US");
        return c;
    }
}
