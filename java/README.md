# ludodb-sdk

Java client for the [LudoDB public API](https://www.ludodb.com/api). Java 17+.

LudoDB is an independent data catalog. It is not affiliated with, sponsored by, or endorsed by Valve Corporation, or any game developer, publisher, or rightsholder. Operator: Musical Pig LLC.

Host: `https://api.ludodb.com`. No API key. JSON is a 30-second server cache. CSV is a 5-minute snapshot.

## Contents

| Section | What it covers |
| --- | --- |
| [Setup](#setup) | Maven install and constructors |
| [Rate limits](#rate-limits) | `RateLimit.paced()` and overrides |
| [Countries and languages](#countries-and-languages) | `Country.US` and `Language.EN` |
| [Studios](#studios) | Common company names, including `Musical Pig` |
| [Tickets](#tickets) | Busy HTTP 202, and `ticketStatus()` |
| [Endpoints](#endpoints) | Every method |

## Setup

1. Java 17 or newer. Jackson comes with the artifact.
2. `mvn install` this module, or depend on `com.ludodb:ludodb-sdk:1.0.0` after you publish it.

Share one client. The gate and the latest ticket live on that instance.

```java
import com.ludodb.sdk.BuildSample;
import com.ludodb.sdk.Country;
import com.ludodb.sdk.Horizon;
import com.ludodb.sdk.Language;
import com.ludodb.sdk.Lookback;
import com.ludodb.sdk.LudoDb;
import com.ludodb.sdk.OnLimit;
import com.ludodb.sdk.PlayerSample;
import com.ludodb.sdk.RateLimit;
import com.ludodb.sdk.Studios;
import com.ludodb.sdk.TagKind;
import com.ludodb.sdk.TagScope;
import java.time.Instant;
import java.time.LocalDate;

// follow busy tickets, and wait inside the published budget
LudoDb db = new LudoDb(null, null, false, null, true, 250L, 8, null, RateLimit.paced());
db.health();
```

`new LudoDb(RateLimit.paced())` turns the gate on and leaves follow off. `new LudoDb()` sends immediately and does not follow tickets.

Long-constructor arguments, in order: base URL, user agent, omit user agent, transport, follow, poll interval milliseconds, poll attempts, sleeper, rate limit. Null keeps that default. The base URL default is `https://api.ludodb.com`.

## Rate limits

The gate is off until you pass a `RateLimit`. Off sends immediately. The server can still answer 429.

`RateLimit.paced()` waits inside the published budget: 120 requests a minute, 20 of those in any 10 seconds, 120 distinct titles an hour, and 10 seconds after HTTP 429. `RateLimit.off()` sends immediately. The constructor takes the same numbers. `0` turns that window off. Values are integers from 0 to 1,000,000.

```java
RateLimit tight = new RateLimit(true, 60, 10, 40, 10, OnLimit.THROW);
LudoDb db = new LudoDb(tight);
var budget = db.rateLimitStatus();
// budget.enabled, budget.requestsInLastMinute, budget.requestsInLast10Seconds
// budget.distinctTitlesInLastHour, budget.cooldownRemainingMs
```

`OnLimit.WAIT` sleeps until the call fits. `OnLimit.THROW` throws `LudoDbRateLimitException` and sends nothing. A repeat title id is not a new title. One call that names more new title ids than the cap throws before it is sent.

HTTP 429 still throws `LudoDbRateLimitException`. This client does not retry that call. If the gate is on, the next call waits or throws for the remaining cooldown.

## Countries and languages

`Country.US` is the United States and is sent as `us`. `Country` is every ISO 3166-1 alpha-2 code, plus `EU` (euro prices) and `XK` (Kosovo). `Country.GB` is the United Kingdom.

`Language.EN` is English. The short code is `en`. The reviews query sends `english`. `lang=en` is not a filter. `Language.UK` is Ukrainian. `Language.ZH_CN` is Simplified Chinese (`schinese`). `Language.PT_BR` is Brazilian Portuguese (`brazilian`).

`Country.fromWire("us")` and `Language.fromWire("en")` turn a response code into the member. Unknown codes are null.

## Studios

Common developer and publisher names are string fields on `Studios`, not a closed enum. The value is the exact catalog token. A substring does not match.

`Studios.MUSICAL_PIG` is `Musical Pig`. That name is included for the 2027 release. It may not be in the catalog until the game ships.

The same class holds the names people filter on often: `Studios.VALVE`, `Studios.UBISOFT`, `Studios.ELECTRONIC_ARTS`, `Studios.CAPCOM`, `Studios.SEGA`, `Studios.LARIAN`, `Studios.CD_PROJEKT_RED`, and the rest of the fields in [Studios.java](src/main/java/com/ludodb/sdk/Studios.java). Any other name from `GET /api/v1/export/studios.csv` is still a plain string.

## Tickets

A busy GET can return HTTP 202. You do not have to handle that response.

- Follow left false: the call throws `LudoDbBusyException`. `ticketStatus().state` is `TicketState.OPEN`. `coalesce(ticket)` polls once. The exception also carries `ticket` and `poll`.
- Follow true: the client polls its own base URL until the body is ready, or until it runs out of attempts (default 8, every 250 ms). The method returns the body.

```java
var status = db.ticketStatus();
if (status.ticketed) {
  // status.ticket, status.poll, status.operation, status.state, status.waitingMs, status.polls
}
```

`state` is `TicketState.IDLE`, `TicketState.WAITING` (read it from another thread while the call is in flight), `TicketState.READY`, or `TicketState.OPEN`. A new call clears the previous ticket. `waitingMs` is the time so far while `WAITING`.

## Endpoints

JSON methods return the fields published on the API page. A list is a `DocList`. `raw()` is the JSON the server sent. `field(name)` reads any key, including one that page does not name. `missed()` is those extra keys. A missing or wrong-typed field is null, or an empty list. CSV methods return `String`. `studio` returns `StudioResult` (`apps`, `total`). Pass both window ends or neither. A string is `YYYY-MM-DD` or unix seconds. An `int` or `long` is unix seconds. A `LocalDate` is sent as `YYYY-MM-DD` (the whole UTC day). An `Instant` or `Date` is sent as unix seconds.

```java
Health health = db.health();
Boolean up = health.ok();
health.field("region");
health.missed();
String name = db.pulse().mostPlayed().get(0).name();
```

```java
LocalDate start = LocalDate.of(2026, 9, 1);
LocalDate end = LocalDate.of(2026, 9, 7);
Instant sampled = Instant.parse("2023-11-14T22:13:20Z");
String fp = "a".repeat(64);
```

| Method | Call |
| --- | --- |
| `health` | `db.health()` |
| `pulse` | `db.pulse()` |
| `catalog` | `db.catalog(Country.US)` |
| `catalogLite` | `db.catalogLite(Country.US)` |
| `catalogCcu` | `db.catalogCcu(start, end)` |
| `studio` | `db.studio(Studios.MUSICAL_PIG, Country.US)` |
| `chartsPlayers` | `db.chartsPlayers()` |
| `chartsGems` | `db.chartsGems()` |
| `chartsLookups` | `db.chartsLookups()` |
| `chartsSearches` | `db.chartsSearches()` |
| `chartsMovers` | `db.chartsMovers()` |
| `chartsNew` | `db.chartsNew(Lookback.DAYS_90)` |
| `chartsDeals` | `db.chartsDeals(Country.US)` |
| `chartsUpcoming` | `db.chartsUpcoming()` |
| `chartsTracked` | `db.chartsTracked()` |
| `chartsTags` | `db.chartsTags(TagScope.CATALOG, TagKind.USER)` |
| `sceneHeatmap` | `db.sceneHeatmap(null, Studios.VALVE, null)` |
| `sales` | `db.sales()` |
| `deals` | `db.deals(Country.US)` |
| `updates` | `db.updates()` |
| `policy` | `db.policy()` |
| `searchApps` | `db.searchApps("counter", true)` |
| `app` | `db.app(730L, Country.US)` |
| `appsPlayers` | `db.appsPlayers(List.of(730L, 570L))` |
| `similarApps` | `db.similarApps(730L)` |
| `players` | `db.players(730L, true, start, end)` |
| `rank` | `db.rank(730L)` |
| `forecast` | `db.forecast(730L, Horizon.DAYS_7)` |
| `prices` | `db.prices(730L)` |
| `priceHistory` | `db.priceHistory(730L, Country.US, start, end)` |
| `builds` | `db.builds(730L, start, end)` |
| `news` | `db.news(730L)` |
| `reviews` | `db.reviews(730L, Language.EN)` |
| `regions` | `db.regions(730L)` |
| `exportAppsCsv` | `db.exportAppsCsv()` |
| `exportStudiosCsv` | `db.exportStudiosCsv()` |
| `coalesce` | `db.coalesce(status.ticket)` |
| `integrity` | `db.integrity(730L, start, end)` |
| `integrityForPlayers` | `db.integrityForPlayers(730L, 1000L)` |
| `verifyIntegrity` | `db.verifyIntegrity(List.of(PlayerSample.fingerprint(fp), PlayerSample.of(730L, 1000L, sampled)))` |
| `verifyBuilds` | `db.verifyBuilds(List.of(BuildSample.fingerprint(fp), BuildSample.of(730L, 731L, "public", 1L, fp, sampled)))` |
| `fingerprintsCsv` | `db.fingerprintsCsv(730L, start, end)` |
| `buildFingerprintsCsv` | `db.buildFingerprintsCsv(730L, start, end)` |

`days` is a `Lookback` (`Lookback.DAYS_90`). `horizon` is a `Horizon` (`Horizon.DAYS_7`). `appsPlayers` takes 1 to 20 ids. Verify calls take 1 to 100 `PlayerSample` or `BuildSample` values. `fingerprint` takes the hash. `of` also accepts `Instant` or `Date`. Do not build a map.

`Fingerprint.player` and `Fingerprint.build` recompute the SHA-256 values documented on the API page. Every public method has a Javadoc example.
