# ludodb-sdk

Java client for the [LudoDB public API](https://www.ludodb.com/api) (Java 17+), operated by Musical Pig LLC and not affiliated with Valve Corporation. Host is `https://api.ludodb.com` with no API key; JSON is a 30-second cache and CSV is a 5-minute snapshot.

## Contents

| Section | What it covers |
| --- | --- |
| [Setup](#setup) | Maven install and constructors |
| [Rate limits](#rate-limits) | `RateLimit.paced()` and overrides |
| [Countries and languages](#countries-and-languages) | `Country.US` and `Language.EN` |
| [Studios](#studios) | Common company names, including `Musical Pig` |
| [Tickets](#tickets) | Busy HTTP 202, and `ticketStatus()` |
| [Endpoints](#endpoints) | Every method and its wrapper |
| [License](#license) | Apache-2.0, Musical Pig LLC |

## Setup

Depend on `com.ludodb:ludodb-sdk:1.0.0` (Jackson is included), or `mvn install` this module. Share one client so the gate and the latest ticket stay on that instance.

```java
import com.ludodb.sdk.Country;
import com.ludodb.sdk.Fingerprint;
import com.ludodb.sdk.Horizon;
import com.ludodb.sdk.Language;
import com.ludodb.sdk.Lookback;
import com.ludodb.sdk.LudoDb;
import com.ludodb.sdk.OnLimit;
import com.ludodb.sdk.RateLimit;
import com.ludodb.sdk.Studios;
import com.ludodb.sdk.TagKind;
import com.ludodb.sdk.TagScope;
import java.time.Instant;
import java.time.LocalDate;

// base URL, user agent, omit user agent, transport, follow, interval ms, attempts, sleeper, rate limit
LudoDb db = new LudoDb(null, null, false, null, true, 250L, 8, null, RateLimit.paced());
db.health().sha();
```


## Rate limits

`RateLimit.paced()` waits inside 120 requests a minute, 20 in any 10 seconds, 120 distinct titles an hour, and 10 seconds after HTTP 429. `new LudoDb()` sends immediately.

```java
RateLimit tight = new RateLimit(true, 60, 10, 40, 10, OnLimit.THROW);
LudoDb db = new LudoDb(tight);
db.rateLimitStatus().requestsInLastMinute;
db.rateLimitStatus().cooldownRemainingMs;
// 0 turns that window off. A repeat title id is not a new title.
// WAIT sleeps. THROW raises LudoDbRateLimitException and sends nothing.
// A call over the title cap throws before it is sent. HTTP 429 is not retried.
```


## Countries and languages

Pass members, not raw codes. `Country.US` is sent as `us`, and reviews send `Language.EN` as `english` because `lang=en` does not filter.

```java
db.app(730L, Country.US);
db.reviews(730L, Language.EN);
Country.fromWire("us"); // null when the code is unknown
Language.fromWire("en");
// Language.UK is Ukrainian. Language.ZH_CN is schinese. Language.PT_BR is brazilian.
// Country.GB is the United Kingdom. Country.EU is euro prices. Country.XK is Kosovo.
```


## Studios

`Studios.MUSICAL_PIG` is the exact token `Musical Pig`, not a substring, and it may be missing until the 2027 release ships. Any other name from the studios CSV is still a plain string.

```java
db.studio(Studios.MUSICAL_PIG, Country.US);
db.studio(Studios.VALVE, null);
db.exportStudiosCsv();
```


## Tickets

A busy GET returns HTTP 202: catch `LudoDbBusyException` and call `coalesce(ticket)` once, or pass follow `true` (8 tries, every 250 ms) and the method returns the body. `ticketStatus()` is the latest call on this client, and a new call clears it.

```java
var status = db.ticketStatus();
status.ticket;
status.poll;
status.state; // IDLE, WAITING, READY, or OPEN
status.waitingMs;
status.polls;
```


## Endpoints

The Returns column is the wrapper, and `sha()` is the `X-Content-SHA256` header (not a JSON field; CSV leaves it on `db.sha()`). Pass both window ends or neither (`LocalDate` is `YYYY-MM-DD`, and `Instant` or `Date` is unix seconds).

```java
Health health = db.health();
health.ok();
health.sha();
health.field("region");
health.missed();

LudoDb.StudioResult studio = db.studio(Studios.MUSICAL_PIG, Country.US);
studio.total;
studio.sha();

LocalDate start = LocalDate.of(2026, 9, 1);
LocalDate end = LocalDate.of(2026, 9, 7);
Instant sampled = Instant.parse("2023-11-14T22:13:20Z");
String fp = "a".repeat(64);
Fingerprint.player(730L, 1000L, sampled.getEpochSecond());
String csv = db.exportAppsCsv();
db.sha();
// appsPlayers: 1 to 20 ids. Verify: 1 to 100 samples.
// fingerprint is 64 hex. of() takes the stored fields, not a map.
// Fingerprint.build recomputes the build SHA-256 the same way.
```



| Method | Returns | Call |
| --- | --- | --- |
| `health` | `Health` | `db.health()` |
| `pulse` | `Pulse` | `db.pulse()` |
| `catalog` | `DocList<AppCard>` | `db.catalog(Country.US)` |
| `catalogLite` | `DocList<AppCard>` | `db.catalogLite(Country.US)` |
| `catalogCcu` | `CatalogCcu` | `db.catalogCcu(start, end)` |
| `studio` | `StudioResult` | `db.studio(Studios.MUSICAL_PIG, Country.US)` |
| `chartsPlayers` | `DocList<AppCard>` | `db.chartsPlayers()` |
| `chartsGems` | `DocList<AppCard>` | `db.chartsGems()` |
| `chartsLookups` | `DocList<LookupRow>` | `db.chartsLookups()` |
| `chartsSearches` | `DocList<LookupRow>` | `db.chartsSearches()` |
| `chartsMovers` | `DocList<MoverRow>` | `db.chartsMovers()` |
| `chartsNew` | `DocList<NewReleaseRow>` | `db.chartsNew(Lookback.DAYS_90)` |
| `chartsDeals` | `DocList<ChartDealRow>` | `db.chartsDeals(Country.US)` |
| `chartsUpcoming` | `DocList<UpcomingRow>` | `db.chartsUpcoming()` |
| `chartsTracked` | `TrackedChart` | `db.chartsTracked()` |
| `chartsTags` | `TagChart` | `db.chartsTags(TagScope.CATALOG, TagKind.USER)` |
| `sceneHeatmap` | `Heatmap` | `db.sceneHeatmap(null, Studios.VALVE, null)` |
| `sales` | `DocList<SaleEvent>` | `db.sales()` |
| `deals` | `DocList<Deal>` | `db.deals(Country.US)` |
| `updates` | `DocList<UpdateRow>` | `db.updates()` |
| `policy` | `Policy` | `db.policy()` |
| `searchApps` | `DocList<AppCard>` | `db.searchApps("counter", true)` |
| `app` | `AppCard` | `db.app(730L, Country.US)` |
| `appsPlayers` | `DocList<PlayerSnapshot>` | `db.appsPlayers(List.of(730L, 570L))` |
| `similarApps` | `DocList<AppCard>` | `db.similarApps(730L)` |
| `players` | `PlayerSeries` | `db.players(730L, true, start, end)` |
| `rank` | `Rank` | `db.rank(730L)` |
| `forecast` | `Forecast` | `db.forecast(730L, Horizon.DAYS_7)` |
| `prices` | `DocList<RegionalPrice>` | `db.prices(730L)` |
| `priceHistory` | `PriceHistory` | `db.priceHistory(730L, Country.US, start, end)` |
| `builds` | `DocList<BuildRow>` | `db.builds(730L, start, end)` |
| `news` | `DocList<NewsItem>` | `db.news(730L)` |
| `reviews` | `Reviews` | `db.reviews(730L, Language.EN)` |
| `regions` | `DocList<RegionSku>` | `db.regions(730L)` |
| `exportAppsCsv` | `String` | `db.exportAppsCsv()` |
| `exportStudiosCsv` | `String` | `db.exportStudiosCsv()` |
| `coalesce` | `CoalescePending` | `db.coalesce(status.ticket)` |
| `integrity` | `DocList<FingerprintRow>` | `db.integrity(730L, start, end)` |
| `integrityForPlayers` | `DocList<FingerprintRow>` | `db.integrityForPlayers(730L, 1000L)` |
| `verifyIntegrity` | `PlayerVerifyResponse` | `db.verifyIntegrity(List.of(PlayerSample.fingerprint(fp), PlayerSample.of(730L, 1000L, sampled)))` |
| `verifyBuilds` | `BuildVerifyResponse` | `db.verifyBuilds(List.of(BuildSample.fingerprint(fp), BuildSample.of(730L, 731L, "public", 1L, fp, sampled)))` |
| `fingerprintsCsv` | `String` | `db.fingerprintsCsv(730L, start, end)` |
| `buildFingerprintsCsv` | `String` | `db.buildFingerprintsCsv(730L, start, end)` |



## License

Copyright 2027 Musical Pig LLC, released under the [Apache License, Version 2.0](LICENSE). Source files carry that copyright and `SPDX-License-Identifier: Apache-2.0`, and [NOTICE](NOTICE) names the holder.

