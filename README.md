# TV Guide API for Java

[![JitPack](https://img.shields.io/badge/jitpack-TVGuideAPI--com%2Fjava--sdk-2ea44f)](https://jitpack.io/#TVGuideAPI-com/java-sdk)
[![Java](https://img.shields.io/badge/java-11%2B-f89820)](https://openjdk.org/)
[![Licence: MIT](https://img.shields.io/badge/licence-MIT-22c55e)](LICENSE)
[![API status](https://img.shields.io/badge/API-status-1f5bff)](https://tvguideapi.com/status)

The official Java client for the [TV Guide API](https://tvguideapi.com): worldwide TV listings for 250 countries, what is on now on every channel, sport on TV with where to watch it, show and episode data, and schedule history back to 2010, all as clean JSON with every time in UTC.

- [Get a free key](https://tvguideapi.com/account) (no card)
- [Read the documentation](https://tvguideapi.com/documentation)
- [See the plans](https://tvguideapi.com/pricing)
- [Browse the guide country by country](https://tvguideapi.com/coverage)

```java
TVGuideAPI tvg = new TVGuideAPI(System.getenv("TVG_KEY"));

for (Map<String, Object> row : tvg.countryNow("GB").list()) {
    System.out.println(row.get("name") + ": " + ((Map<?, ?>) row.get("now")).get("title"));
}
```

## Contents

- [Why the TV Guide API](#why-the-tv-guide-api)
- [Install](#install)
- [Your key](#your-key)
- [Quick start](#quick-start)
- [What is on now and tonight](#what-is-on-now-and-tonight)
- [Channels and schedules](#channels-and-schedules)
- [Countries](#countries)
- [Sport on TV](#sport-on-tv)
- [Shows and episodes](#shows-and-episodes)
- [The archive](#the-archive)
- [XMLTV and bulk files](#xmltv-and-bulk-files)
- [Keeping your copy in step](#keeping-your-copy-in-step)
- [Webhooks](#webhooks)
- [Paging](#paging)
- [Times and days](#times-and-days)
- [Errors and limits](#errors-and-limits)
- [Every method](#every-method)
- [TV guides by country](#tv-guides-by-country)
- [For AI agents](#for-ai-agents)
- [Support](#support)

## Why the TV Guide API

- 250 countries and tens of thousands of channels, from broadcasters' own guides, open XMLTV sources and our own collectors, joined to one channel registry. See [coverage by country](https://tvguideapi.com/coverage).
- Every listing checked against the other feeds for the same channel, with shifted clocks put right and the confidence said on each slot.
- Programmes joined to their show and episode (season, number, episode name, first air date, cast), so a slot is more than a title.
- Sport on TV: fixtures found in every country's guides, with every channel showing each match and whether it is live.
- An archive of past schedules back to 2010 for the channels we hold history for, with the same fields as today.
- XMLTV files and nightly bulk exports, a change feed, webhooks and an [MCP server](https://tvguideapi.com/mcp) for AI agents.

## Install

Java 11 or later. The client has no dependencies: it uses `java.net.http` and carries its own small JSON reader.

With Maven, from [JitPack](https://jitpack.io/#TVGuideAPI-com/java-sdk):

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.TVGuideAPI-com</groupId>
    <artifactId>java-sdk</artifactId>
    <version>1.0.0</version>
</dependency>
```

With Gradle:

```groovy
repositories { maven { url 'https://jitpack.io' } }
dependencies { implementation 'com.github.TVGuideAPI-com:java-sdk:1.0.0' }
```

## Your key

Sign in at [tvguideapi.com/account](https://tvguideapi.com/account) for a free key. The free key reads yesterday's schedules in full, every channel list and the coverage figures, so you can build before you pay. The [paid plans](https://tvguideapi.com/pricing) add today, now and next, the days ahead, sport on TV, the change feed, XMLTV files and the archive.

Keep the key out of your code:

```bash
export TVG_KEY=tvg_live_xxxxxxxx
```

`TVGuideAPI.builder().build()` reads `TVG_KEY` by itself, or pass the key: `new TVGuideAPI("tvg_live_...")`. The client sends it as `Authorization: Bearer <key>`. Never put a key in a URL: the API refuses it there.

## Quick start

```java
import com.tvguideapi.TVGuideAPI;
import java.util.Map;

TVGuideAPI tvg = new TVGuideAPI(System.getenv("TVG_KEY"));

// every channel in the United Kingdom, in the order its own guides list them
System.out.println(tvg.countryChannels("GB").list().size() + " channels");

// one channel's day
Map<String, Object> bbc = tvg.searchChannels("BBC One", Map.of("country", "GB")).list().get(0);
for (Map<String, Object> slot : tvg.schedule((String) bbc.get("id"), Map.of("date", "2026-12-24")).list()) {
    System.out.println(String.valueOf(slot.get("start")).substring(11, 16) + "  " + slot.get("title"));
}
```

Every method returns a `Response`:

| Property | What it holds |
|---|---|
| `data()`, `list()`, `object()` | the answer: as it came, as a list of maps, or as one map |
| `meta()` | `count`, `next` (the cursor for the next page) and `took_ms` |
| `rateLimitRemaining()`, `rateLimitLimit()`, `quotaRemaining()` | what your plan has left, from the headers |
| `status()`, `headers()` | the HTTP status and headers |

`next()` is the next page's cursor. Objects are `Map<String, Object>`, arrays `List<Object>` and numbers `Long` or `Double`; map them to your own classes with Jackson or Gson if you like.

## What is on now and tonight

```java
// now and next on every channel in a country, in one call
Response now = tvg.countryNow("US");

// prime time tonight from 8 pm local time
Response tonight = tvg.countryTonight("US", Map.of("from_hour", 20));

// now and next on chosen channels
tvg.now(Map.of("channels", "ch_32gwq228,ch_9kq2rtl1"));
tvg.channelNow("ch_32gwq228");
tvg.channelNext("ch_32gwq228", Map.of("count", 5));

// programmes airing live, and new series and season premieres
tvg.live(Map.of("country", "GB"));
tvg.premieres(Map.of("country", "GB", "days", 7));
```

Docs: [country now](https://tvguideapi.com/documentation/countries-country-now), [tonight](https://tvguideapi.com/documentation/countries-country-tonight), [now](https://tvguideapi.com/documentation/now), [next](https://tvguideapi.com/documentation/next), [channel now](https://tvguideapi.com/documentation/channels-id-now), [live](https://tvguideapi.com/documentation/live), [premieres](https://tvguideapi.com/documentation/premieres).

## Channels and schedules

```java
tvg.channels(Map.of("country", "DE", "category", "sports"));
tvg.searchChannels("Sky Sports");
tvg.channel("ch_32gwq228");

// a day cut at midnight in the zone you give; the times in the answer stay UTC
tvg.schedule("ch_32gwq228", Map.of("date", "2026-12-24", "tz", "Europe/Zagreb"));

// a grid for up to 50 channels over a window you choose
tvg.guide(Map.of("channels", "ch_32gwq228,ch_9kq2rtl1", "from", "2026-12-24T18:00:00Z", "to", "2026-12-24T23:00:00Z"));

// where a channel can be watched free (official players and FAST services)
tvg.freeView("ch_32gwq228");

// search every listing by words
tvg.searchListings("christmas special", Map.of("country", "GB"));
```

Docs: [channels](https://tvguideapi.com/documentation/channels), [find a channel](https://tvguideapi.com/documentation/channels-search), [a channel](https://tvguideapi.com/documentation/channels-id), [schedule](https://tvguideapi.com/documentation/channels-id-schedule), [guide grid](https://tvguideapi.com/documentation/guide), [free view](https://tvguideapi.com/documentation/channels-id-free-view), [listing search](https://tvguideapi.com/documentation/listings-search), [one listing](https://tvguideapi.com/documentation/listings-id).

## Countries

```java
tvg.countries();                  // every country with its channel counts
tvg.country("FR");                // one country and how full its data is
tvg.countryChannels("FR");        // its channels
tvg.countryCoverage("FR");        // share of programmes with a description, category, episode and more
```

Docs: [countries](https://tvguideapi.com/documentation/countries), [a country](https://tvguideapi.com/documentation/countries-country), [country channels](https://tvguideapi.com/documentation/countries-country-channels), [coverage](https://tvguideapi.com/documentation/countries-country-coverage). Every country has its own guide page with what is on now, sport this week and the endpoints filled in for it: see [TV guides by country](#tv-guides-by-country).

## Sport on TV

```java
// football on TV in the UK this week, with every channel showing each match
for (Map<String, Object> e : tvg.events(Map.of("country", "GB", "sport", "football", "days", 7)).list()) {
    Response who = tvg.eventBroadcasts(String.valueOf(e.get("id")), Map.of("country", "GB"));
}

tvg.liveEvents(Map.of("country", "US"));
tvg.upcomingEvents(Map.of("sport", "basketball"));
tvg.sports();
tvg.leagues(Map.of("sport", "football"));

// who holds a competition's rights, by country and season
tvg.rights("Premier League", Map.of("country", "TH"));

// for bars and venues: what to put on the screens tonight, live first
tvg.venueTonight("GB");
tvg.venueWeek("GB");
```

Docs: [events](https://tvguideapi.com/documentation/events), [an event](https://tvguideapi.com/documentation/events-id), [where to watch it](https://tvguideapi.com/documentation/events-id-broadcasts), [live](https://tvguideapi.com/documentation/events-live), [upcoming](https://tvguideapi.com/documentation/events-upcoming), [replays](https://tvguideapi.com/documentation/events-id-replays), [sports](https://tvguideapi.com/documentation/sports), [leagues](https://tvguideapi.com/documentation/leagues), [league events](https://tvguideapi.com/documentation/leagues-id-events), [team events](https://tvguideapi.com/documentation/teams-id-events), [rights](https://tvguideapi.com/documentation/rights), [venue tonight](https://tvguideapi.com/documentation/venue-tonight), [venue week](https://tvguideapi.com/documentation/venue-week).

## Shows and episodes

```java
Map<String, Object> show = tvg.searchShows("EastEnders").list().get(0);
String id = String.valueOf(show.get("id"));
tvg.show(id);
tvg.showEpisodes(id);
tvg.showCast(id);
tvg.showAirings(id);        // where and when it airs next, every channel and country
tvg.episode("ep_123");
tvg.episodeAirings("ep_123");
tvg.networks(Map.of("country", "GB"));
tvg.streaming();
```

A listing joined to its show carries `show` and `episode` objects with season, number, episode name and first air date; `episode.matched_by` says how the join was made.

Docs: [find a show](https://tvguideapi.com/documentation/shows-search), [a show](https://tvguideapi.com/documentation/shows-id), [episodes](https://tvguideapi.com/documentation/shows-id-episodes), [cast](https://tvguideapi.com/documentation/shows-id-cast), [airings](https://tvguideapi.com/documentation/shows-id-airings), [an episode](https://tvguideapi.com/documentation/episodes-id), [episode airings](https://tvguideapi.com/documentation/episodes-id-airings), [networks](https://tvguideapi.com/documentation/networks), [network shows](https://tvguideapi.com/documentation/networks-id-shows), [streaming services](https://tvguideapi.com/documentation/streaming).

## The archive

On the Archive plan, any channel's past schedules over any window of up to 31 days, with the same fields as today:

```java
tvg.history("ch_32gwq228", "2015-12-24", "2015-12-26");

// every past airing of a show
tvg.showHistory("show_4821");
```

Docs: [channel history](https://tvguideapi.com/documentation/channels-id-history), [show history](https://tvguideapi.com/documentation/shows-id-history). How far back each country goes is on its [coverage page](https://tvguideapi.com/coverage).

## XMLTV and bulk files

```java
// a country or a set of channels as an XMLTV file, up to 14 days ahead
Files.writeString(Path.of("guide.xml"), tvg.xmltv(Map.of("country", "GB", "days", 7)));

// the nightly files: JSON lines per country and one world file (Complete plan)
tvg.exports();
tvg.downloadExport("2026-12-21", "GB.jsonl.gz", Path.of("/tmp/GB.jsonl.gz"));
```

The XMLTV file works in Kodi, Plex, Jellyfin, Channels DVR, TiviMate and any IPTV player that reads XMLTV.

Docs: [XMLTV](https://tvguideapi.com/documentation/xmltv), [exports](https://tvguideapi.com/documentation/exports), [one export file](https://tvguideapi.com/documentation/exports-day-file).

## Keeping your copy in step

Read every listing that moved, appeared or went since a time you give, instead of downloading the guide again:

```java
for (Map<String, Object> change : tvg.paginate("/v1/changes", Map.of("since", lastRun, "country", "GB"))) {
    // apply it to your own store
}
```

Docs: [changes](https://tvguideapi.com/documentation/changes).

## Webhooks

Register a URL and the API calls it when a followed show, channel or event changes:

```java
Response hook = tvg.createWebhook("https://example.com/tv-hook", List.of("listing.changed"), Map.of("channels", List.of("ch_32gwq228")));
tvg.testWebhook(String.valueOf(hook.object().get("id")));
```

Check every call is ours before acting on it. Each call carries `X-TVG-Signature: t=<time>,v1=<hmac>`:

```java
// in your web framework's handler, with the raw request body
boolean ours = TVGuideAPI.verifyWebhook(rawBody, request.getHeader("X-TVG-Signature"), System.getenv("TVG_WEBHOOK_SECRET"));
if (!ours) { response.setStatus(401); return; }
```

Docs: [webhooks](https://tvguideapi.com/documentation/webhooks), [register one](https://tvguideapi.com/documentation/post-webhooks), [the events sent](https://tvguideapi.com/documentation/webhook-events).

## Paging

Long answers come in pages. `paginate()` follows `meta.next` for you and yields every item:

```java
for (Map<String, Object> channel : tvg.paginate("/v1/countries/US/channels", Map.of("limit", 500))) {
    System.out.println(channel.get("name"));
}
```

Ask for only the fields you need with `fields`, for example `Map.of("fields", "start,title,episode")`. Docs: [paging and fields](https://tvguideapi.com/documentation/paging).

## Times and days

Every time in every answer is UTC, written as `2026-12-24T19:00:00Z`. Where a day matters, pass `tz` as an IANA zone (`Europe/London`, `America/New_York`) and the day is cut at that zone's midnight; the times in the answer stay UTC. Docs: [times and days](https://tvguideapi.com/documentation/times-and-days).

## Errors and limits

Each error is its own exception, all inside `com.tvguideapi.ApiException`, which carries the API's `code()`, the HTTP `status()`, the message and `retryAfter()`:

| Exception | When | Code |
|---|---|---|
| `ApiException.Authentication` | key missing or not valid | `unauthorized` |
| `ApiException.UpgradeRequired` | the call needs a higher plan | `upgrade_required` |
| `ApiException.NotFound` | no channel, show, episode or event with that id | `not_found` |
| `ApiException.RateLimit` | too many calls a minute or at once, or the day's or month's quota used | `rate_limited`, `too_many_at_once`, `quota_exceeded` |
| `ApiException.Validation` | a parameter is wrong or unknown | `bad_request`, `unknown_parameter` |

A `429` or a server error is tried again up to twice, after the wait the API asks for. Change it with `TVGuideAPI.builder().retries(0).build()`. Your limits per plan are on the [pricing page](https://tvguideapi.com/pricing), and `tvg.usage()` gives your calls today and this month.

```java
try {
    tvg.countryNow("GB");
} catch (ApiException.UpgradeRequired e) {
    // the free key reads yesterday: today needs a paid plan
}
```

## Every method

Every method also has a form without `params`, for when you need none.

| Method | Endpoint | Docs |
|---|---|---|
| `channels(params)` | `GET /v1/channels` | [docs](https://tvguideapi.com/documentation/channels) |
| `searchChannels(q, params)` | `GET /v1/channels/search` | [docs](https://tvguideapi.com/documentation/channels-search) |
| `channel(id, params)` | `GET /v1/channels/{id}` | [docs](https://tvguideapi.com/documentation/channels-id) |
| `schedule(id, params)` | `GET /v1/channels/{id}/schedule` | [docs](https://tvguideapi.com/documentation/channels-id-schedule) |
| `channelNow(id, params)` | `GET /v1/channels/{id}/now` | [docs](https://tvguideapi.com/documentation/channels-id-now) |
| `channelNext(id, params)` | `GET /v1/channels/{id}/next` | [docs](https://tvguideapi.com/documentation/channels-id-next) |
| `freeView(id, params)` | `GET /v1/channels/{id}/free-view` | [docs](https://tvguideapi.com/documentation/channels-id-free-view) |
| `history(id, from, to, params)` | `GET /v1/channels/{id}/history` | [docs](https://tvguideapi.com/documentation/channels-id-history) |
| `countries(params)` | `GET /v1/countries` | [docs](https://tvguideapi.com/documentation/countries) |
| `country(cc, params)` | `GET /v1/countries/{cc}` | [docs](https://tvguideapi.com/documentation/countries-country) |
| `countryChannels(cc, params)` | `GET /v1/countries/{cc}/channels` | [docs](https://tvguideapi.com/documentation/countries-country-channels) |
| `countryNow(cc, params)` | `GET /v1/countries/{cc}/now` | [docs](https://tvguideapi.com/documentation/countries-country-now) |
| `countryTonight(cc, params)` | `GET /v1/countries/{cc}/tonight` | [docs](https://tvguideapi.com/documentation/countries-country-tonight) |
| `countryCoverage(cc, params)` | `GET /v1/countries/{cc}/coverage` | [docs](https://tvguideapi.com/documentation/countries-country-coverage) |
| `guide(params)` | `GET /v1/guide` | [docs](https://tvguideapi.com/documentation/guide) |
| `now(params)` | `GET /v1/now` | [docs](https://tvguideapi.com/documentation/now) |
| `nextUp(params)` | `GET /v1/next` | [docs](https://tvguideapi.com/documentation/next) |
| `listing(id, params)` | `GET /v1/listings/{id}` | [docs](https://tvguideapi.com/documentation/listings-id) |
| `searchListings(q, params)` | `GET /v1/listings/search` | [docs](https://tvguideapi.com/documentation/listings-search) |
| `premieres(params)` | `GET /v1/premieres` | [docs](https://tvguideapi.com/documentation/premieres) |
| `live(params)` | `GET /v1/live` | [docs](https://tvguideapi.com/documentation/live) |
| `changes(since, params)` | `GET /v1/changes` | [docs](https://tvguideapi.com/documentation/changes) |
| `exports(params)` | `GET /v1/exports` | [docs](https://tvguideapi.com/documentation/exports) |
| `searchShows(q, params)` | `GET /v1/shows/search` | [docs](https://tvguideapi.com/documentation/shows-search) |
| `show(id, params)` | `GET /v1/shows/{id}` | [docs](https://tvguideapi.com/documentation/shows-id) |
| `showEpisodes(id, params)` | `GET /v1/shows/{id}/episodes` | [docs](https://tvguideapi.com/documentation/shows-id-episodes) |
| `showCast(id, params)` | `GET /v1/shows/{id}/cast` | [docs](https://tvguideapi.com/documentation/shows-id-cast) |
| `showAirings(id, params)` | `GET /v1/shows/{id}/airings` | [docs](https://tvguideapi.com/documentation/shows-id-airings) |
| `showHistory(id, params)` | `GET /v1/shows/{id}/history` | [docs](https://tvguideapi.com/documentation/shows-id-history) |
| `episode(id, params)` | `GET /v1/episodes/{id}` | [docs](https://tvguideapi.com/documentation/episodes-id) |
| `episodeAirings(id, params)` | `GET /v1/episodes/{id}/airings` | [docs](https://tvguideapi.com/documentation/episodes-id-airings) |
| `streaming(params)` | `GET /v1/streaming` | [docs](https://tvguideapi.com/documentation/streaming) |
| `networks(params)` | `GET /v1/networks` | [docs](https://tvguideapi.com/documentation/networks) |
| `networkShows(id, params)` | `GET /v1/networks/{id}/shows` | [docs](https://tvguideapi.com/documentation/networks-id-shows) |
| `sports(params)` | `GET /v1/sports` | [docs](https://tvguideapi.com/documentation/sports) |
| `leagues(params)` | `GET /v1/leagues` | [docs](https://tvguideapi.com/documentation/leagues) |
| `leagueEvents(id, params)` | `GET /v1/leagues/{id}/events` | [docs](https://tvguideapi.com/documentation/leagues-id-events) |
| `events(params)` | `GET /v1/events` | [docs](https://tvguideapi.com/documentation/events) |
| `event(id, params)` | `GET /v1/events/{id}` | [docs](https://tvguideapi.com/documentation/events-id) |
| `eventBroadcasts(id, params)` | `GET /v1/events/{id}/broadcasts` | [docs](https://tvguideapi.com/documentation/events-id-broadcasts) |
| `liveEvents(params)` | `GET /v1/events/live` | [docs](https://tvguideapi.com/documentation/events-live) |
| `upcomingEvents(params)` | `GET /v1/events/upcoming` | [docs](https://tvguideapi.com/documentation/events-upcoming) |
| `eventReplays(id, params)` | `GET /v1/events/{id}/replays` | [docs](https://tvguideapi.com/documentation/events-id-replays) |
| `teamEvents(id, params)` | `GET /v1/teams/{id}/events` | [docs](https://tvguideapi.com/documentation/teams-id-events) |
| `rights(competition, params)` | `GET /v1/rights` | [docs](https://tvguideapi.com/documentation/rights) |
| `venueTonight(country, params)` | `GET /v1/venue/tonight` | [docs](https://tvguideapi.com/documentation/venue-tonight) |
| `venueWeek(country, params)` | `GET /v1/venue/week` | [docs](https://tvguideapi.com/documentation/venue-week) |
| `me(params)` | `GET /v1/me` | [docs](https://tvguideapi.com/documentation/me) |
| `usage(params)` | `GET /v1/usage` | [docs](https://tvguideapi.com/documentation/usage) |
| `status(params)` | `GET /v1/status` | [docs](https://tvguideapi.com/documentation/status) |
| `fields(params)` | `GET /v1/fields` | [docs](https://tvguideapi.com/documentation/fields) |
| `sources(params)` | `GET /v1/sources` | [docs](https://tvguideapi.com/documentation/sources) |
| `webhooks(params)` | `GET /v1/webhooks` | [docs](https://tvguideapi.com/documentation/webhooks) |
| `webhook(id, params)` | `GET /v1/webhooks/{id}` | [docs](https://tvguideapi.com/documentation/webhooks-id) |
| `deleteWebhook(id, params)` | `DELETE /v1/webhooks/{id}` | [docs](https://tvguideapi.com/documentation/delete-webhooks-id) |
| `testWebhook(id, params)` | `POST /v1/webhooks/{id}/test` | [docs](https://tvguideapi.com/documentation/post-webhooks-id-test) |
| `xmltv(params)` | `GET /v1/xmltv` | [docs](https://tvguideapi.com/documentation/xmltv) |
| `downloadExport(day, file, saveTo)` | `GET /v1/exports/{day}/{file}` | [docs](https://tvguideapi.com/documentation/exports-day-file) |
| `createWebhook(url, events, filter)` | `POST /v1/webhooks` | [docs](https://tvguideapi.com/documentation/post-webhooks) |
| `get(path, params)` | any GET path | |
| `paginate(path, params)` | any list, every page | [docs](https://tvguideapi.com/documentation/paging) |

The full specification is at [openapi.json](https://tvguideapi.com/openapi.json), and every change to the API is in the [changelog](https://tvguideapi.com/documentation/changelog).

## TV guides by country

Every country has its own TV guide page: what is on now, the channels and their owners, sport on TV this week with the channels showing it, and the API calls filled in for that country.

| Europe | Americas | Asia and Pacific | Middle East and Africa |
|---|---|---|---|
| [United Kingdom](https://tvguideapi.com/guide/united-kingdom) | [United States](https://tvguideapi.com/guide/united-states) | [Australia](https://tvguideapi.com/guide/australia) | [South Africa](https://tvguideapi.com/guide/south-africa) |
| [Ireland](https://tvguideapi.com/guide/ireland) | [Canada](https://tvguideapi.com/guide/canada) | [New Zealand](https://tvguideapi.com/guide/new-zealand) | [Nigeria](https://tvguideapi.com/guide/nigeria) |
| [Germany](https://tvguideapi.com/guide/germany) | [Mexico](https://tvguideapi.com/guide/mexico) | [India](https://tvguideapi.com/guide/india) | [Egypt](https://tvguideapi.com/guide/egypt) |
| [France](https://tvguideapi.com/guide/france) | [Brazil](https://tvguideapi.com/guide/brazil) | [Japan](https://tvguideapi.com/guide/japan) | [Saudi Arabia](https://tvguideapi.com/guide/saudi-arabia) |
| [Spain](https://tvguideapi.com/guide/spain) | [Argentina](https://tvguideapi.com/guide/argentina) | [South Korea](https://tvguideapi.com/guide/south-korea) | [United Arab Emirates](https://tvguideapi.com/guide/united-arab-emirates) |
| [Italy](https://tvguideapi.com/guide/italy) | [Chile](https://tvguideapi.com/guide/chile) | [Thailand](https://tvguideapi.com/guide/thailand) | [Qatar](https://tvguideapi.com/guide/qatar) |
| [Netherlands](https://tvguideapi.com/guide/netherlands) | [Colombia](https://tvguideapi.com/guide/colombia) | [Philippines](https://tvguideapi.com/guide/philippines) | [Morocco](https://tvguideapi.com/guide/morocco) |
| [Portugal](https://tvguideapi.com/guide/portugal) | [Peru](https://tvguideapi.com/guide/peru) | [Indonesia](https://tvguideapi.com/guide/indonesia) | [Kenya](https://tvguideapi.com/guide/kenya) |
| [Poland](https://tvguideapi.com/guide/poland) | [Panama](https://tvguideapi.com/guide/panama) | [Malaysia](https://tvguideapi.com/guide/malaysia) | [Israel](https://tvguideapi.com/guide/israel) |
| [Croatia](https://tvguideapi.com/guide/croatia) | [Jamaica](https://tvguideapi.com/guide/jamaica) | [Singapore](https://tvguideapi.com/guide/singapore) | |
| [Sweden](https://tvguideapi.com/guide/sweden) | | [Vietnam](https://tvguideapi.com/guide/vietnam) | |
| [Norway](https://tvguideapi.com/guide/norway) | | [Hong Kong](https://tvguideapi.com/guide/hong-kong) | |
| [Denmark](https://tvguideapi.com/guide/denmark) | | [Taiwan](https://tvguideapi.com/guide/taiwan) | |
| [Belgium](https://tvguideapi.com/guide/belgium) | | | |

Every other country is on the [coverage page](https://tvguideapi.com/coverage).

## For AI agents

- [MCP server](https://tvguideapi.com/mcp): the API as tools for Claude, ChatGPT and other agents
- [Agent skill](https://tvguideapi.com/skill.md) and [llms.txt](https://tvguideapi.com/llms.txt)
- [The documentation](https://tvguideapi.com/documentation), every endpoint with its parameters and answers

## Support

- Documentation: [tvguideapi.com/documentation](https://tvguideapi.com/documentation)
- API status: [tvguideapi.com/status](https://tvguideapi.com/status)
- Bugs in this client: [open an issue](https://github.com/TVGuideAPI-com/java-sdk/issues)
- Everything else: support@developerdata.net

The TV Guide API is run by [DeveloperData.net](https://developerdata.net). This client is MIT licensed; see [LICENSE](LICENSE). The data you read through it is under the [terms of the API](https://tvguideapi.com/terms).

Also available: the [PHP client](https://github.com/TVGuideAPI-com/php-sdk) and the [Python client](https://github.com/TVGuideAPI-com/python-sdk).
