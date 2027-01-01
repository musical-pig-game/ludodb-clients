# LudoDB API clients

Clients for the public [LudoDB API](https://www.ludodb.com/api) at `https://api.ludodb.com`. No API key.

LudoDB is an independent data catalog. It is not affiliated with, sponsored by, or endorsed by Valve Corporation, or any game developer, publisher, or rightsholder. Operator: Musical Pig LLC.

The server allows 120 requests a minute per IP, at most 20 of those in any 10 seconds, and 120 distinct titles an hour. HTTP 429 refuses further requests for 10 seconds. JSON responses are a 30-second cache. CSV routes are a 5-minute snapshot.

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

One folder per language. Each folder's README is what npm, PyPI, Maven, and NuGet show.

| Folder | Package | Runtime |
| --- | --- | --- |
| [typescript](typescript) | `ludodb-sdk` (and `ludodb-sdk/react`) | Node 20+, browsers, React 18+ |
| [python](python) | `ludodb-sdk` | Python 3.10+ |
| [java](java) | `com.ludodb:ludodb-sdk` | Java 17+ |
| [csharp](csharp) | `LudoDb.Sdk` | .NET 8 |

Steps for each language are in that language's section below. Share one client. The gate and the latest ticket live on that instance, not on the process.

## Rate limits

The gate is off until you turn it on. Off means the call is sent immediately. The server can still answer 429.

Turn it on with the one-liner for your language (`rateLimit: true`, `rate_limit=True`, `RateLimit.paced()`, `RateLimit.Paced()`). That uses the published budget and waits until the call fits:

| Window | Default | `0` means |
| --- | --- | --- |
| Requests in a rolling minute | 120 | window off |
| Requests in any 10 seconds | 20 | window off |
| Distinct title ids in a rolling hour | 120 | window off |
| Pause after HTTP 429 | 10 seconds | no extra pause |

A repeat of a title id does not count as a new title. One call that names more new title ids than the cap throws before anything is sent. You cannot wait that out.

`onLimit` is `OnLimit.Wait` (sleep, then send) or `OnLimit.Throw` (raise a rate-limit error and send nothing). The same pair is `OnLimit.WAIT` / `OnLimit.THROW` in Python. Every number is an integer from 0 to 1,000,000. Lookback, horizon, tag scope, tag kind, store region, and review language are members too (`Lookback.Days90`, `Horizon.Days7`, `TagScope.Catalog`, `TagKind.User`, `Country.US`, `Language.EN`), not raw strings. `Language.EN` is English. The short code is `en`. The reviews query sends `english`, because `lang=en` is not a filter on this API. Dates, title ids, and search text stay plain values.

HTTP 429 still throws. The client does not retry that call. If the gate is on and the cooldown is above 0, the next call waits or throws for the remaining cooldown.

`rateLimitStatus()` (and the snake, camel, or Pascal name in the other languages) reports how full the windows are: enabled, requests in the last minute, requests in the last 10 seconds, distinct titles in the last hour, cooldown remaining in milliseconds, and the configured caps.

## Countries and languages

Store region and review language are members. Do not pass `"us"` or `"en"`.

`Country` is every ISO 3166-1 alpha-2 code, plus `EU` (euro prices, which the API documents) and `XK` (Kosovo). The query value is lowercase: `Country.US` is sent as `us`. `Country.GB` is the United Kingdom. There is no `UK` country code.

`Language` is every language the reviews endpoint filters. `Language.EN` is English. Its short code is `en`. The query value is `english`. Sending `lang=en` does not filter: the server answers with all reviews. `Language.UK` is Ukrainian (`uk` / `ukrainian`), not British English. Simplified Chinese is `Language.ZH_CN` (`zh-CN`, sent as `schinese`). Brazilian Portuguese is `Language.PT_BR` (`pt-BR`, sent as `brazilian`).

A code you read back from a response is still a string. `Country.fromWire("us")` and `Language.fromWire("en")` turn it into the member. Unknown codes are empty.

## Studios

Common developer and publisher names are string fields, not a closed enum. The value is the exact catalog token. A substring does not match.

`Studios.MusicalPig` (C# and TypeScript), `Studios.MUSICAL_PIG` (Java and Python) is `Musical Pig`. That name is included for the 2027 release. It may not be in the catalog until the game ships.

The same class holds the names people filter on often: `Valve`, `Ubisoft`, `Electronic Arts`, `CAPCOM`, `SEGA`, `Larian Studios`, `CD PROJEKT RED`, and the rest of the fields in that file. Any other name from `GET /api/v1/export/studios.csv` is still a plain string.

## Tickets

A busy GET can return HTTP 202 with a ticket. You do not have to read that response.

- Leave follow off (the default). The call throws a busy error. `ticketStatus()` is `open`, with the ticket id and the poll path. Call `coalesce(ticket)` when you want to poll once yourself.
- Turn follow on. The client polls its own base URL until the body is ready, or until it runs out of attempts (default 8, every 250 ms). The method then returns the body. The ticket never shows up in the return value.

`ticketStatus()` is the latest call on this client. A new call clears the previous ticket. Fields:

| Field | Meaning |
| --- | --- |
| `ticketed` | The latest call received a ticket |
| `ticket` | Ticket id, or null |
| `poll` | Poll path, or null. Polls stay on this client's base URL |
| `operation` | Method name, or null before the first call |
| `waitingMs` | Milliseconds on the ticket. While `waiting`, this is the time so far |
| `polls` | How many times this ticket has been polled |
| `state` | `TicketState.Idle`, `Waiting`, `Ready`, or `Open` |

`TicketState.Idle` means the latest call was not ticketed. `Waiting` means the client is polling (read it from another task while the call is in flight). `Ready` means the body arrived. `Open` means the ticket is yours to poll, or the poll stopped.

An invalid ticket id is not recorded.

## TypeScript setup

1. Node 20 or newer. The package is ESM.
2. From this repo, in `typescript`: `npm ci`, then `npm test`, then `npm run build`.
3. In your app, `npm install /path/to/ludodb-clients/typescript`. After you publish the package, `npm install ludodb-sdk`.
4. Import `LudoDb` from `ludodb-sdk`.

```ts
import { BuildSample, Country, Horizon, Language, Lookback, LudoDb, OnLimit, PlayerSample, Studios, TagKind, TagScope } from "ludodb-sdk";

const db = new LudoDb({ followCoalesce: true, rateLimit: true });
const health = await db.health();
```

`baseUrl` defaults to `https://api.ludodb.com`. `userAgent: false` omits the header. Browsers omit it on their own, because they forbid setting `User-Agent`.

## TypeScript rate limit

`rateLimit: true` waits inside the published limits. `false` or omitting it sends immediately.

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

const budget = db.rateLimitStatus();
// budget.enabled, budget.requestsInLastMinute, budget.cooldownRemainingMs
```

A local refusal throws `LudoDbRateLimitError` and sends nothing. A server 429 throws the same type, with the response body.

## TypeScript tickets

```ts
const db = new LudoDb({ followCoalesce: true, coalesceIntervalMs: 250, coalesceAttempts: 8 });
const card = await db.app(730, { cc: Country.US });
const status = db.ticketStatus();
if (status.ticketed) {
  // status.ticket, status.poll, status.state, status.waitingMs, status.polls
}
```

With follow left off, catch `LudoDbBusyError`. `db.ticketStatus().state` is then `TicketState.Open`, and `db.coalesce(status.ticket)` polls once.

## TypeScript endpoints

JSON methods return the fields published on the API page. A list is a `DocList` (`raw`, `items`, `get`, `size`). `field(name)` reads any key, including one that page does not name. `missed()` is those extra keys. A missing or wrong-typed field is null, or an empty list. CSV methods return `string`. `studio` returns `StudioResult` (`apps`, `total`). The Returns column names that wrapper. `sha` is the `X-Content-SHA256` response header when the endpoint sends one. It is not a JSON field. CSV leaves it on the client (`db.sha`).

`from` and `to` are a pair, at most 7 days apart. A string is `YYYY-MM-DD` (the whole UTC day) or unix seconds. A number is unix seconds. A `Date` is sent as unix seconds. Pass both or neither.

```ts
const health = await db.health();
health.ok;
health.field("region");
health.missed();
```

```ts
const start = new Date("2026-09-01T00:00:00Z");
const end = new Date("2026-09-07T23:59:59Z");
const sampled = new Date("2023-11-14T22:13:20Z");
const fp = "a".repeat(64);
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

`react` is an optional peer. The hook does not cancel the HTTP call. It ignores the result after unmount.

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

1. Python 3.10 or newer.
2. From this repo: `pip install -e "./python[dev]"`. After you publish, `pip install ludodb-sdk`. The import stays `from ludodb import ...`.
3. `from ludodb import BuildSample, Country, Horizon, Language, Lookback, LudoDb, OnLimit, PlayerSample, Studios, TagKind, TagScope`.

```python
from ludodb import BuildSample, Country, Horizon, Language, Lookback, LudoDb, OnLimit, PlayerSample, Studios, TagKind, TagScope

db = LudoDb(follow_coalesce=True, rate_limit=True)
health = db.health()
```

## Python rate limit

`rate_limit=True` waits inside the published limits. `None` and `False` send immediately. A dict overrides any number. Bool is not a number here.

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
budget = db.rate_limit_status()
# budget["enabled"], budget["requests_in_last_minute"], budget["cooldown_remaining_ms"]
```

## Python tickets

```python
db = LudoDb(follow_coalesce=True, coalesce_interval_s=0.25, coalesce_attempts=8)
card = db.app(730, cc=Country.US)
status = db.ticket_status()
if status["ticketed"]:
    status["ticket"], status["poll"], status["state"], status["waiting_ms"], status["polls"]
```

With follow left off, catch `LudoDbBusyError`. `ticket_status()["state"]` is then `TicketState.OPEN`.

## Python endpoints

JSON methods return the fields published on the API page. A list is a `DocList`. `raw` is the JSON the server sent. `field(name)` reads any key, including one that page does not name. `missed()` is those extra keys. A missing or wrong-typed field is `None`, or an empty list. CSV methods return `str`. `studio` returns `StudioResult` (`apps`, `total`). The Returns column names that wrapper. `sha` is the `X-Content-SHA256` response header when the endpoint sends one. It is not a JSON field. CSV leaves it on the client (`db.sha`). `from_` is the query named `from`. Pass both ends or neither. A string is `YYYY-MM-DD` or unix seconds. An int is unix seconds. A `date` is sent as `YYYY-MM-DD` (the whole UTC day). A `datetime` is sent as unix seconds.

```python
health = db.health()
health.ok
health.field("region")
health.missed()
```

```python
from datetime import date, datetime, timezone

start = date(2026, 9, 1)
end = date(2026, 9, 7)
sampled = datetime(2023, 11, 14, 22, 13, 20, tzinfo=timezone.utc)
fp = "a" * 64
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

1. Java 17 or newer. Jackson is a dependency of the artifact.
2. From this repo: `mvn -f java/pom.xml -DskipTests install`.
3. Depend on `com.ludodb:ludodb-sdk:1.0.0`.

```java
import com.ludodb.sdk.Country;
import com.ludodb.sdk.Horizon;
import com.ludodb.sdk.Language;
import com.ludodb.sdk.Lookback;
import com.ludodb.sdk.LudoDb;
import com.ludodb.sdk.OnLimit;
import com.ludodb.sdk.RateLimit;
import com.ludodb.sdk.Studios;
import com.ludodb.sdk.TagKind;
import com.ludodb.sdk.TagScope;

LudoDb db = new LudoDb(null, null, false, null, true, 250L, 8, null, RateLimit.paced());
db.health();
```

The short form `new LudoDb(RateLimit.paced())` turns the gate on and leaves follow off. `new LudoDb()` sends immediately and does not follow tickets.

Arguments of the long constructor, in order: base URL, user agent, omit user agent, transport, follow, poll interval milliseconds, poll attempts, sleeper, rate limit. Null keeps that default.

## Java rate limit

```java
RateLimit tight = new RateLimit(true, 60, 10, 40, 10, OnLimit.THROW);
LudoDb db = new LudoDb(tight);
var budget = db.rateLimitStatus();
// budget.enabled, budget.requestsInLastMinute, budget.cooldownRemainingMs
```

`RateLimit.off()` is the same as leaving the gate unset.

## Java tickets

```java
var status = db.ticketStatus();
if (status.ticketed) {
  // status.ticket, status.poll, status.state, status.waitingMs, status.polls
}
```

With follow left off, catch `LudoDbBusyException`. `ticket` and `poll` are on the exception and on `ticketStatus()`.

## Java endpoints

JSON methods return the fields published on the API page. A list is a `DocList`. `raw()` is the JSON the server sent. `field(name)` reads any key, including one that page does not name. `missed()` is those extra keys. A missing or wrong-typed field is null, or an empty list. CSV methods return `String`. `studio` returns `StudioResult` (`apps`, `total`). The Returns column names that wrapper. `sha()` is the `X-Content-SHA256` response header when the endpoint sends one. It is not a JSON field. CSV leaves it on the client (`db.sha()`). Pass both window ends or neither. A string is `YYYY-MM-DD` or unix seconds. An `int` or `long` is unix seconds. A `LocalDate` is sent as `YYYY-MM-DD` (the whole UTC day). An `Instant` or `Date` is sent as unix seconds.

```java
Health health = db.health();
Boolean up = health.ok();
health.field("region");
health.missed();
```

```java
LocalDate start = LocalDate.of(2026, 9, 1);
LocalDate end = LocalDate.of(2026, 9, 7);
Instant sampled = Instant.parse("2023-11-14T22:13:20Z");
String fp = "a".repeat(64);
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

1. .NET 8.
2. From this repo: `dotnet pack csharp/src/LudoDb.Sdk/LudoDb.Sdk.csproj -c Release`. Add the nupkg, or reference the project.
3. `using LudoDb.Sdk`.

```csharp
using LudoDb.Sdk;

var db = new LudoDb(new LudoDb.Options
{
    FollowCoalesce = true,
    RateLimit = RateLimit.Paced(),
});
var health = db.Health();
```

## C# rate limit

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
var budget = db.RateLimitStatus();
// budget.Enabled, budget.RequestsInLastMinute, budget.CooldownRemainingMs
```

`RateLimit.Off()` sends immediately. Leaving `Options.RateLimit` null does the same.

## C# tickets

```csharp
var status = db.TicketStatus();
if (status.Ticketed)
{
    // status.Ticket, status.Poll, status.State, status.WaitingMs, status.Polls
}
```

With follow left off, catch `LudoDbBusyException`. The ticket is on the exception and on `TicketStatus()`.

## C# endpoints

JSON methods return the fields published on the API page. A list is a `DocList<T>`. `Raw` is the JSON the server sent. `Field(name)` reads any key, including one that page does not name. `Missed()` is those extra keys. A missing or wrong-typed field is null, or an empty list. CSV methods return `string`. `Studio` returns `LudoDb.StudioResult` (`Apps`, `Total`). The rank call returns `AppRank` (C# cannot name that member `Rank` on a type named `Rank`). The field is still `Rank`. The Returns column names that wrapper. `Sha` is the `X-Content-SHA256` response header when the endpoint sends one. It is not a JSON field. CSV leaves it on the client (`db.Sha`). Pass both window ends or neither. A string is `YYYY-MM-DD` or unix seconds. An `int` or `long` is unix seconds. A `DateOnly` is sent as `YYYY-MM-DD` (the whole UTC day). A `DateTime` or `DateTimeOffset` is sent as unix seconds. `DateTimeKind.Unspecified` is treated as UTC.

```csharp
var health = db.Health();
bool? up = health.Ok;
health.Field("region");
health.Missed();
```

```csharp
var start = new DateOnly(2026, 9, 1);
var end = new DateOnly(2026, 9, 7);
var sampled = DateTimeOffset.Parse("2023-11-14T22:13:20Z");
var fp = new string('a', 64);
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

[openapi.json](openapi.json) is the catalog of operations. Each library's tests load that file and call every operation with the published example, so a path without a method fails the build. Tests use a fake transport or a local server. They do not call `https://api.ludodb.com`.

Coverage is 100% (line and branch; Java also checks instruction, method, and class; C# also checks method).

Lint is the usual tool for each language, not a custom ruleset: ESLint flat config (`eslint:recommended` and `typescript-eslint` recommended) plus Prettier, Ruff (`E`, `F`, `I`, `UP`), Spotless with google-java-format, and `dotnet format` with EditorConfig.

## Version

[VERSION](VERSION) is `1.0.0`. Tests run against that source. CI then sets `BUILD_VERSION` to the GitHub run number and packs `1.0.<run>` artifacts. [.github/workflows/ci.yml](.github/workflows/ci.yml) lints, tests, and uploads one artifact per language.

## License

Copyright 2027 Musical Pig LLC. The clients are released under the [Apache License, Version 2.0](LICENSE). Each source file carries that copyright, the Apache boilerplate, and `SPDX-License-Identifier: Apache-2.0`. [NOTICE](NOTICE) names the copyright holder. The same files are packed with the npm, PyPI, Maven, and NuGet artifacts.
