# LudoDB API clients

Clients for the public [LudoDB API](https://www.ludodb.com/api) at `https://api.ludodb.com` (no API key), operated by Musical Pig LLC and not affiliated with Valve Corporation. The server allows 120 requests a minute, 20 in any 10 seconds, and 120 distinct titles an hour; HTTP 429 pauses 10 seconds, JSON is cached 30 seconds, and CSV is a 5-minute snapshot.

## Contents

| Section | What it covers |
| --- | --- |
| [Setup](#setup) | Pick a language and install it |
| [Rate limits](#rate-limits) | The local gate, and how to turn it on |
| [Countries and languages](#countries-and-languages) | `Country.US` and `Language.EN` |
| [Studios](#studios) | Common company names, including `Musical Pig` |
| [Tickets](#tickets) | Busy HTTP 202, and how to read the ticket |
| [TypeScript setup](#typescript-setup) | Node, browsers, package install |
| [TypeScript rate limit](#typescript-rate-limit) | `rateLimit: true` and overrides |
| [TypeScript tickets](#typescript-tickets) | `ticketStatus()` |
| [TypeScript endpoints](#typescript-endpoints) | Every method and its wrapper |
| [TypeScript React](#typescript-react) | `useLudoQuery` |
| [Python setup](#python-setup) | pip install |
| [Python rate limit](#python-rate-limit) | `rate_limit=True` and overrides |
| [Python tickets](#python-tickets) | `ticket_status()` |
| [Python endpoints](#python-endpoints) | Every method and its wrapper |
| [Java setup](#java-setup) | Maven coordinate |
| [Java rate limit](#java-rate-limit) | `RateLimit.paced()` |
| [Java tickets](#java-tickets) | `ticketStatus()` |
| [Java endpoints](#java-endpoints) | Every method and its wrapper |
| [C# setup](#c-setup) | .NET 8 package |
| [C# rate limit](#c-rate-limit) | `RateLimit.Paced()` |
| [C# tickets](#c-tickets) | `TicketStatus()` |
| [C# endpoints](#c-endpoints) | Every method and its wrapper |
| [Contract](#contract) | OpenAPI, tests, coverage |
| [Version](#version) | `1.0.0` and CI build numbers |
| [License](#license) | Apache-2.0, Musical Pig LLC |

## Setup

One folder per language, and that folder's README is what the registry shows. Share one client so the gate and the latest ticket stay on that instance.

| Folder | Package | Runtime |
| --- | --- | --- |
| [typescript](typescript) | `ludodb-sdk` (and `ludodb-sdk/react`) | Node 20+, browsers, React 18+ |
| [python](python) | `ludodb-sdk` | Python 3.10+ |
| [java](java) | `com.ludodb:ludodb-sdk` | Java 17+ |
| [csharp](csharp) | `LudoDb.Sdk` | .NET 8 |

## Rate limits

The gate is off until you opt in with `rateLimit: true`, `rate_limit=True`, `RateLimit.paced()`, or `RateLimit.Paced()`. `OnLimit.Throw` sends nothing, a repeated title id is not a new title, and HTTP 429 is not retried.

| Window | Default | `0` means |
| --- | --- | --- |
| Requests in a rolling minute | 120 | window off |
| Requests in any 10 seconds | 20 | window off |
| Distinct title ids in a rolling hour | 120 | window off |
| Pause after HTTP 429 | 10 seconds | no extra pause |

```ts
const db = new LudoDb({ rateLimit: true });
db.rateLimitStatus().cooldownRemainingMs;
```

## Countries and languages

Pass members, not raw codes. `Country.US` is sent as `us`, review `Language.EN` is sent as `english` (`en` does not filter), and `Language.UK` is Ukrainian.

```ts
await db.app(730, { cc: Country.US });
await db.reviews(730, { lang: Language.EN });
Country.fromWire("us");
Language.fromWire("en");
```

```python
db.app(730, cc=Country.US)
Country.from_wire("us")
Language.from_wire("en")
```

```java
db.app(730L, Country.US);
Country.fromWire("us");
Language.fromWire("en");
```

```csharp
db.App(730, Country.US);
CountryWire.FromWire("us");
LanguageWire.FromWire("en");
```

## Studios

`Studios.MusicalPig` (TypeScript and C#) and `Studios.MUSICAL_PIG` (Java and Python) are the exact token `Musical Pig`, not a substring. The name is listed for the 2027 release and may be missing until the game ships.

```ts
await db.studio({ name: Studios.MusicalPig, cc: Country.US });
```

```java
db.studio(Studios.MUSICAL_PIG, Country.US);
```

## Tickets

A busy GET returns HTTP 202. Leave follow off and catch the busy error, or turn follow on (8 tries, every 250 ms) and the method returns the body.

| Field | Meaning |
| --- | --- |
| `ticketed` | The latest call received a ticket |
| `ticket` | Ticket id, or null |
| `poll` | Poll path, or null. Polls stay on this client's base URL |
| `operation` | Method name, or null before the first call |
| `waitingMs` | Milliseconds on the ticket. While `waiting`, this is the time so far |
| `polls` | How many times this ticket has been polled |
| `state` | `TicketState.Idle`, `Waiting`, `Ready`, or `Open` |

```ts
const status = db.ticketStatus();
status.ticket;
status.state; // Idle, Waiting, Ready, or Open
```

## TypeScript setup

Node 20+, ESM: `npm install ludodb-sdk`, or `npm install` the `typescript` folder. Share one client.

```ts
import { Country, LudoDb, OnLimit, Studios, playerFingerprint } from "ludodb-sdk";

const db = new LudoDb({
  followCoalesce: true,
  rateLimit: true,
  userAgent: false, // browsers omit User-Agent; baseUrl defaults to the API host
});
const health = await db.health();
health.sha;
```

## TypeScript rate limit

`rateLimit: true` waits inside the published limits, and omitting it sends immediately. `OnLimit.Throw` raises `LudoDbRateLimitError` and sends nothing.

```ts
const db = new LudoDb({
  rateLimit: {
    requestsPerMinute: 60,
    burstPer10Seconds: 10,
    distinctTitlesPerHour: 40,
    cooldownSeconds: 10,
    onLimit: OnLimit.Throw,
  },
});
db.rateLimitStatus().requestsInLastMinute;
```

## TypeScript tickets

With follow on, the call returns the body. With follow off, catch `LudoDbBusyError` and `db.coalesce(status.ticket)` polls once.

```ts
const db = new LudoDb({ followCoalesce: true, coalesceIntervalMs: 250, coalesceAttempts: 8 });
const card = await db.app(730, { cc: Country.US });
const status = db.ticketStatus();
status.ticket;
status.state;
status.waitingMs;
```

## TypeScript endpoints

The Returns column is the wrapper, and `sha` is the `X-Content-SHA256` header (not a JSON field; CSV leaves it on `db.sha`). Pass both `from` and `to` or neither, at most 7 days apart.

```ts
const health = await db.health();
health.ok;
health.sha;
health.field("region");
health.missed();

const start = new Date("2026-09-01T00:00:00Z");
const end = new Date("2026-09-07T23:59:59Z");
const sampled = new Date("2023-11-14T22:13:20Z");
const fp = "a".repeat(64);
await playerFingerprint(730, 1000, Math.floor(sampled.getTime() / 1000));
```


| Method | Returns | Call |
| --- | --- | --- |
| `health` | `Health` | `await db.health()` |
| `pulse` | `Pulse` | `await db.pulse()` |
| `catalog` | `DocList<AppCard>` | `await db.catalog({ cc: Country.US })` |
| `catalogLite` | `DocList<AppCard>` | `await db.catalogLite({ cc: Country.US })` |
| `catalogCcu` | `CatalogCcu` | `await db.catalogCcu({ from: start, to: end })` |
| `studio` | `StudioResult` | `await db.studio({ name: Studios.MusicalPig, cc: Country.US })` |
| `chartsPlayers` | `DocList<AppCard>` | `await db.chartsPlayers()` |
| `chartsGems` | `DocList<AppCard>` | `await db.chartsGems()` |
| `chartsLookups` | `DocList<LookupRow>` | `await db.chartsLookups()` |
| `chartsSearches` | `DocList<LookupRow>` | `await db.chartsSearches()` |
| `chartsMovers` | `DocList<MoverRow>` | `await db.chartsMovers()` |
| `chartsNew` | `DocList<NewReleaseRow>` | `await db.chartsNew({ days: Lookback.Days90 })` |
| `chartsDeals` | `DocList<ChartDealRow>` | `await db.chartsDeals({ cc: Country.US })` |
| `chartsUpcoming` | `DocList<UpcomingRow>` | `await db.chartsUpcoming()` |
| `chartsTracked` | `TrackedChart` | `await db.chartsTracked()` |
| `chartsTags` | `TagChart` | `await db.chartsTags({ scope: TagScope.Catalog, type: TagKind.User })` |
| `sceneHeatmap` | `Heatmap` | `await db.sceneHeatmap({ studio: Studios.Valve })` |
| `sales` | `DocList<SaleEvent>` | `await db.sales()` |
| `deals` | `DocList<Deal>` | `await db.deals({ cc: Country.US })` |
| `updates` | `DocList<UpdateRow>` | `await db.updates()` |
| `policy` | `Policy` | `await db.policy()` |
| `searchApps` | `DocList<AppCard>` | `await db.searchApps({ q: "counter", local: true })` |
| `app` | `AppCard` | `await db.app(730, { cc: Country.US })` |
| `appsPlayers` | `DocList<PlayerSnapshot>` | `await db.appsPlayers([730, 570])` |
| `similarApps` | `DocList<AppCard>` | `await db.similarApps(730)` |
| `players` | `PlayerSeries` | `await db.players(730, { lite: true, from: start, to: end })` |
| `rank` | `Rank` | `await db.rank(730)` |
| `forecast` | `Forecast` | `await db.forecast(730, { horizon: Horizon.Days7 })` |
| `prices` | `DocList<RegionalPrice>` | `await db.prices(730)` |
| `priceHistory` | `PriceHistory` | `await db.priceHistory(730, { cc: Country.US, from: start, to: end })` |
| `builds` | `DocList<BuildRow>` | `await db.builds(730, { from: start, to: end })` |
| `news` | `DocList<NewsItem>` | `await db.news(730)` |
| `reviews` | `Reviews` | `await db.reviews(730, { lang: Language.EN })` |
| `regions` | `DocList<RegionSku>` | `await db.regions(730)` |
| `exportAppsCsv` | `string` | `await db.exportAppsCsv()` |
| `exportStudiosCsv` | `string` | `await db.exportStudiosCsv()` |
| `coalesce` | `CoalescePending` | `await db.coalesce(status.ticket)` |
| `integrity` | `DocList<FingerprintRow>` | `await db.integrity(730, { from: start, to: end })` |
| `integrityForPlayers` | `DocList<FingerprintRow>` | `await db.integrityForPlayers(730, 1000)` |
| `verifyIntegrity` | `PlayerVerifyResponse` | `await db.verifyIntegrity([PlayerSample.fingerprint(fp), PlayerSample.of(730, 1000, sampled)])` |
| `verifyBuilds` | `BuildVerifyResponse` | `await db.verifyBuilds([BuildSample.fingerprint(fp), BuildSample.of(730, 731, "public", 1, fp, sampled)])` |
| `fingerprintsCsv` | `string` | `await db.fingerprintsCsv(730, { from: start, to: end })` |
| `buildFingerprintsCsv` | `string` | `await db.buildFingerprintsCsv(730, { from: start, to: end })` |

## TypeScript React

Pass a stable `load` to `useLudoQuery` (`react` is an optional peer). The hook does not cancel the HTTP call, and it ignores the result after unmount.

```tsx
import { useCallback } from "react";
import { LudoDb } from "ludodb-sdk";
import { useLudoQuery } from "ludodb-sdk/react";

const db = new LudoDb({ followCoalesce: true, rateLimit: true });

export function Health() {
  const load = useCallback(() => db.health(), []);
  const { data, error, loading } = useLudoQuery(load);
  if (loading) return null;
  if (error) return <p>{error.message}</p>;
  return <p>{data?.catalog?.titles}</p>;
}
```

## Python setup

Python 3.10+. `pip install ludodb-sdk` (the import stays `ludodb`), or `pip install -e "./python[dev]"` from this repo, and share one client.

```python
from ludodb import LudoDb, OnLimit, Studios, player_fingerprint

db = LudoDb(follow_coalesce=True, rate_limit=True)
health = db.health()
health.sha
```

## Python rate limit

`rate_limit=True` waits inside the published limits, and `None` or `False` sends immediately. A dict overrides a number, and a bool is not a number here.

```python
db = LudoDb(
    rate_limit={
        "requests_per_minute": 60,
        "burst_per_10_seconds": 10,
        "distinct_titles_per_hour": 40,
        "cooldown_seconds": 10,
        "on_limit": OnLimit.THROW,
    }
)
db.rate_limit_status()["requests_in_last_minute"]
```

## Python tickets

With follow on, the call returns the body. With follow off, catch `LudoDbBusyError` and `ticket_status()["state"]` is `TicketState.OPEN`.

```python
db = LudoDb(follow_coalesce=True, coalesce_interval_s=0.25, coalesce_attempts=8)
card = db.app(730, cc=Country.US)
status = db.ticket_status()
status["ticket"]
status["state"]
status["waiting_ms"]
```

## Python endpoints

The Returns column is the wrapper, and `sha` is the `X-Content-SHA256` header (not a JSON field; CSV leaves it on `db.sha`). Pass both `from_` and `to` or neither (`from_` is the query `from`).

```python
from datetime import date, datetime, timezone

health = db.health()
health.ok
health.sha
health.field("region")
health.missed()

start = date(2026, 9, 1)
end = date(2026, 9, 7)
sampled = datetime(2023, 11, 14, 22, 13, 20, tzinfo=timezone.utc)
fp = "a" * 64
player_fingerprint(730, 1000, int(sampled.timestamp()))
```


| Method | Returns | Call |
| --- | --- | --- |
| `health` | `Health` | `db.health()` |
| `pulse` | `Pulse` | `db.pulse()` |
| `catalog` | `DocList` of `AppCard` | `db.catalog(cc=Country.US)` |
| `catalog_lite` | `DocList` of `AppCard` | `db.catalog_lite(cc=Country.US)` |
| `catalog_ccu` | `CatalogCcu` | `db.catalog_ccu(from_=start, to=end)` |
| `studio` | `StudioResult` | `db.studio(Studios.MUSICAL_PIG, cc=Country.US)` |
| `charts_players` | `DocList` of `AppCard` | `db.charts_players()` |
| `charts_gems` | `DocList` of `AppCard` | `db.charts_gems()` |
| `charts_lookups` | `DocList` of `LookupRow` | `db.charts_lookups()` |
| `charts_searches` | `DocList` of `LookupRow` | `db.charts_searches()` |
| `charts_movers` | `DocList` of `MoverRow` | `db.charts_movers()` |
| `charts_new` | `DocList` of `NewReleaseRow` | `db.charts_new(days=Lookback.DAYS_90)` |
| `charts_deals` | `DocList` of `ChartDealRow` | `db.charts_deals(cc=Country.US)` |
| `charts_upcoming` | `DocList` of `UpcomingRow` | `db.charts_upcoming()` |
| `charts_tracked` | `TrackedChart` | `db.charts_tracked()` |
| `charts_tags` | `TagChart` | `db.charts_tags(scope=TagScope.CATALOG, type_=TagKind.USER)` |
| `scene_heatmap` | `Heatmap` | `db.scene_heatmap(studio=Studios.VALVE)` |
| `sales` | `DocList` of `SaleEvent` | `db.sales()` |
| `deals` | `DocList` of `Deal` | `db.deals(cc=Country.US)` |
| `updates` | `DocList` of `UpdateRow` | `db.updates()` |
| `policy` | `Policy` | `db.policy()` |
| `search_apps` | `DocList` of `AppCard` | `db.search_apps(q="counter", local=True)` |
| `app` | `AppCard` | `db.app(730, cc=Country.US)` |
| `apps_players` | `DocList` of `PlayerSnapshot` | `db.apps_players([730, 570])` |
| `similar_apps` | `DocList` of `AppCard` | `db.similar_apps(730)` |
| `players` | `PlayerSeries` | `db.players(730, lite=True, from_=start, to=end)` |
| `rank` | `Rank` | `db.rank(730)` |
| `forecast` | `Forecast` | `db.forecast(730, horizon=Horizon.DAYS_7)` |
| `prices` | `DocList` of `RegionalPrice` | `db.prices(730)` |
| `price_history` | `PriceHistory` | `db.price_history(730, cc=Country.US, from_=start, to=end)` |
| `builds` | `DocList` of `BuildRow` | `db.builds(730, from_=start, to=end)` |
| `news` | `DocList` of `NewsItem` | `db.news(730)` |
| `reviews` | `Reviews` | `db.reviews(730, lang=Language.EN)` |
| `regions` | `DocList` of `RegionSku` | `db.regions(730)` |
| `export_apps_csv` | `str` | `db.export_apps_csv()` |
| `export_studios_csv` | `str` | `db.export_studios_csv()` |
| `coalesce` | `CoalescePending` | `db.coalesce(status["ticket"])` |
| `integrity` | `DocList` of `FingerprintRow` | `db.integrity(730, from_=start, to=end)` |
| `integrity_for_players` | `DocList` of `FingerprintRow` | `db.integrity_for_players(730, 1000)` |
| `verify_integrity` | `PlayerVerifyResponse` | `db.verify_integrity([PlayerSample.fingerprint(fp), PlayerSample.of(730, 1000, sampled)])` |
| `verify_builds` | `BuildVerifyResponse` | `db.verify_builds([BuildSample.fingerprint(fp), BuildSample.of(730, 731, "public", 1, fp, sampled)])` |
| `fingerprints_csv` | `str` | `db.fingerprints_csv(730, from_=start, to=end)` |
| `build_fingerprints_csv` | `str` | `db.build_fingerprints_csv(730, from_=start, to=end)` |

## Java setup

Java 17+. `mvn -f java/pom.xml -DskipTests install`, or depend on `com.ludodb:ludodb-sdk:1.0.0`, and share one client.

```java
import com.ludodb.sdk.Fingerprint;
import com.ludodb.sdk.LudoDb;
import com.ludodb.sdk.OnLimit;
import com.ludodb.sdk.RateLimit;

// base URL, user agent, omit user agent, transport, follow, interval ms, attempts, sleeper, rate limit
LudoDb db = new LudoDb(null, null, false, null, true, 250L, 8, null, RateLimit.paced());
db.health().sha();
```

## Java rate limit

`new RateLimit(true, 60, 10, 40, 10, OnLimit.THROW)` overrides the published numbers. `RateLimit.off()` sends immediately, the same as leaving the gate unset.

```java
RateLimit tight = new RateLimit(true, 60, 10, 40, 10, OnLimit.THROW);
LudoDb db = new LudoDb(tight);
db.rateLimitStatus().requestsInLastMinute;
```

## Java tickets

With follow on, the call returns the body. With follow off, catch `LudoDbBusyException`; `ticket` and `poll` are on the exception and on `ticketStatus()`.

```java
var status = db.ticketStatus();
status.ticket;
status.state;
status.waitingMs;
```

## Java endpoints

The Returns column is the wrapper, and `sha()` is the `X-Content-SHA256` header (not a JSON field; CSV leaves it on `db.sha()`). Pass both window ends or neither (`LocalDate` is `YYYY-MM-DD`, and `Instant` or `Date` is unix seconds).

```java
import java.time.Instant;
import java.time.LocalDate;

Health health = db.health();
health.ok();
health.sha();
health.field("region");
health.missed();

LocalDate start = LocalDate.of(2026, 9, 1);
LocalDate end = LocalDate.of(2026, 9, 7);
Instant sampled = Instant.parse("2023-11-14T22:13:20Z");
String fp = "a".repeat(64);
Fingerprint.player(730L, 1000L, sampled.getEpochSecond());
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

## C# setup

.NET 8. Pack `csharp/src/LudoDb.Sdk/LudoDb.Sdk.csproj`, or reference that project, and share one client.

```csharp
using LudoDb.Sdk;

var db = new LudoDb(new LudoDb.Options
{
    FollowCoalesce = true,
    RateLimit = RateLimit.Paced(),
});
var health = db.Health();
health.Sha;
```

## C# rate limit

Set `Options.RateLimit` to override the published numbers. `RateLimit.Off()` sends immediately, the same as leaving it null.

```csharp
var db = new LudoDb(new LudoDb.Options
{
    RateLimit = new RateLimit
    {
        RequestsPerMinute = 60,
        BurstPer10Seconds = 10,
        DistinctTitlesPerHour = 40,
        CooldownSeconds = 10,
        OnLimit = OnLimit.Throw,
    },
});
db.RateLimitStatus().RequestsInLastMinute;
```

## C# tickets

With follow on, the call returns the body. With follow off, catch `LudoDbBusyException`; the ticket is on the exception and on `TicketStatus()`.

```csharp
var status = db.TicketStatus();
status.Ticket;
status.State;
status.WaitingMs;
```

## C# endpoints

The Returns column is the wrapper (`Rank` returns `AppRank`), and `Sha` is the `X-Content-SHA256` header (not a JSON field; CSV leaves it on `db.Sha`). Pass both window ends or neither (`DateOnly` is `YYYY-MM-DD`, and `DateTime` is unix seconds with `Unspecified` treated as UTC).

```csharp
var health = db.Health();
health.Ok;
health.Sha;
health.Field("region");
health.Missed();

var start = new DateOnly(2026, 9, 1);
var end = new DateOnly(2026, 9, 7);
var sampled = DateTimeOffset.Parse("2023-11-14T22:13:20Z");
var fp = new string('a', 64);
Fingerprint.Player(730, 1000, sampled.ToUnixTimeSeconds());
```


| Method | Returns | Call |
| --- | --- | --- |
| `Health` | `Health` | `db.Health()` |
| `Pulse` | `Pulse` | `db.Pulse()` |
| `Catalog` | `DocList<AppCard>` | `db.Catalog(Country.US)` |
| `CatalogLite` | `DocList<AppCard>` | `db.CatalogLite(Country.US)` |
| `CatalogCcu` | `CatalogCcu` | `db.CatalogCcu(start, end)` |
| `Studio` | `StudioResult` | `db.Studio(Studios.MusicalPig, Country.US)` |
| `ChartsPlayers` | `DocList<AppCard>` | `db.ChartsPlayers()` |
| `ChartsGems` | `DocList<AppCard>` | `db.ChartsGems()` |
| `ChartsLookups` | `DocList<LookupRow>` | `db.ChartsLookups()` |
| `ChartsSearches` | `DocList<LookupRow>` | `db.ChartsSearches()` |
| `ChartsMovers` | `DocList<MoverRow>` | `db.ChartsMovers()` |
| `ChartsNew` | `DocList<NewReleaseRow>` | `db.ChartsNew(Lookback.Days90)` |
| `ChartsDeals` | `DocList<ChartDealRow>` | `db.ChartsDeals(Country.US)` |
| `ChartsUpcoming` | `DocList<UpcomingRow>` | `db.ChartsUpcoming()` |
| `ChartsTracked` | `TrackedChart` | `db.ChartsTracked()` |
| `ChartsTags` | `TagChart` | `db.ChartsTags(TagScope.Catalog, TagKind.User)` |
| `SceneHeatmap` | `Heatmap` | `db.SceneHeatmap(null, Studios.Valve, null)` |
| `Sales` | `DocList<SaleEvent>` | `db.Sales()` |
| `Deals` | `DocList<Deal>` | `db.Deals(Country.US)` |
| `Updates` | `DocList<UpdateRow>` | `db.Updates()` |
| `Policy` | `Policy` | `db.Policy()` |
| `SearchApps` | `DocList<AppCard>` | `db.SearchApps("counter", true)` |
| `App` | `AppCard` | `db.App(730, Country.US)` |
| `AppsPlayers` | `DocList<PlayerSnapshot>` | `db.AppsPlayers(new object[] { 730L, 570L })` |
| `SimilarApps` | `DocList<AppCard>` | `db.SimilarApps(730)` |
| `Players` | `PlayerSeries` | `db.Players(730, true, start, end)` |
| `Rank` | `AppRank` | `db.Rank(730)` |
| `Forecast` | `Forecast` | `db.Forecast(730, Horizon.Days7)` |
| `Prices` | `DocList<RegionalPrice>` | `db.Prices(730)` |
| `PriceHistory` | `PriceHistory` | `db.PriceHistory(730, Country.US, start, end)` |
| `Builds` | `DocList<BuildRow>` | `db.Builds(730, start, end)` |
| `News` | `DocList<NewsItem>` | `db.News(730)` |
| `Reviews` | `Reviews` | `db.Reviews(730, Language.EN)` |
| `Regions` | `DocList<RegionSku>` | `db.Regions(730)` |
| `ExportAppsCsv` | `string` | `db.ExportAppsCsv()` |
| `ExportStudiosCsv` | `string` | `db.ExportStudiosCsv()` |
| `Coalesce` | `CoalescePending` | `db.Coalesce(status.Ticket)` |
| `Integrity` | `DocList<FingerprintRow>` | `db.Integrity(730, start, end)` |
| `IntegrityForPlayers` | `DocList<FingerprintRow>` | `db.IntegrityForPlayers(730, 1000)` |
| `VerifyIntegrity` | `PlayerVerifyResponse` | `db.VerifyIntegrity(new[] { PlayerSample.Fingerprint(fp), PlayerSample.Of(730, 1000, sampled) })` |
| `VerifyBuilds` | `BuildVerifyResponse` | `db.VerifyBuilds(new[] { BuildSample.Fingerprint(fp), BuildSample.Of(730, 731, "public", 1, fp, sampled) })` |
| `FingerprintsCsv` | `string` | `db.FingerprintsCsv(730, start, end)` |
| `BuildFingerprintsCsv` | `string` | `db.BuildFingerprintsCsv(730, start, end)` |

## Contract

[openapi.json](openapi.json) lists the operations, and each library's tests call every one with the published example without hitting `https://api.ludodb.com`. Coverage is 100% line and branch, and lint is ESLint plus Prettier, Ruff, Spotless, and `dotnet format`.

## Version

[VERSION](VERSION) is `1.0.0`, which is what the tests run. CI sets `BUILD_VERSION` to the GitHub run number and packs `1.0.<run>` artifacts.

## License

Copyright 2027 Musical Pig LLC, under the [Apache License, Version 2.0](LICENSE). Each source file carries that copyright and `SPDX-License-Identifier: Apache-2.0`, and [NOTICE](NOTICE) is packed with the npm, PyPI, Maven, and NuGet artifacts.

