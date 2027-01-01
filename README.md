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
| [TypeScript endpoints](#typescript-endpoints) | Every method |
| [TypeScript React](#typescript-react) | `useLudoQuery` |
| [Python setup](#python-setup) | pip install |
| [Python rate limit](#python-rate-limit) | `rate_limit=True` and overrides |
| [Python tickets](#python-tickets) | `ticket_status()` |
| [Python endpoints](#python-endpoints) | Every method |
| [Java setup](#java-setup) | Maven coordinate |
| [Java rate limit](#java-rate-limit) | `RateLimit.paced()` |
| [Java tickets](#java-tickets) | `ticketStatus()` |
| [Java endpoints](#java-endpoints) | Every method |
| [C# setup](#c-setup) | .NET 8 package |
| [C# rate limit](#c-rate-limit) | `RateLimit.Paced()` |
| [C# tickets](#c-tickets) | `TicketStatus()` |
| [C# endpoints](#c-endpoints) | Every method |
| [Contract](#contract) | OpenAPI, tests, coverage |
| [Version](#version) | `1.0.0` and CI build numbers |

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

JSON methods return the fields published on the API page. A list is a `DocList` (`raw`, `items`, `get`, `size`). `field(name)` reads any key, including one that page does not name. `missed()` is those extra keys. A missing or wrong-typed field is null, or an empty list. CSV methods return `string`. `studio` returns `StudioResult` (`apps`, `total`).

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

| Method | Call |
| --- | --- |
| `health` | `await db.health()` |
| `pulse` | `await db.pulse()` |
| `catalog` | `await db.catalog({ cc: Country.US })` |
| `catalogLite` | `await db.catalogLite({ cc: Country.US })` |
| `catalogCcu` | `await db.catalogCcu({ from: start, to: end })` |
| `studio` | `await db.studio({ name: Studios.MusicalPig, cc: Country.US })` |
| `chartsPlayers` | `await db.chartsPlayers()` |
| `chartsGems` | `await db.chartsGems()` |
| `chartsLookups` | `await db.chartsLookups()` |
| `chartsSearches` | `await db.chartsSearches()` |
| `chartsMovers` | `await db.chartsMovers()` |
| `chartsNew` | `await db.chartsNew({ days: Lookback.Days90 })` |
| `chartsDeals` | `await db.chartsDeals({ cc: Country.US })` |
| `chartsUpcoming` | `await db.chartsUpcoming()` |
| `chartsTracked` | `await db.chartsTracked()` |
| `chartsTags` | `await db.chartsTags({ scope: TagScope.Catalog, type: TagKind.User })` |
| `sceneHeatmap` | `await db.sceneHeatmap({ studio: Studios.Valve })` |
| `sales` | `await db.sales()` |
| `deals` | `await db.deals({ cc: Country.US })` |
| `updates` | `await db.updates()` |
| `policy` | `await db.policy()` |
| `searchApps` | `await db.searchApps({ q: "counter", local: true })` |
| `app` | `await db.app(730, { cc: Country.US })` |
| `appsPlayers` | `await db.appsPlayers([730, 570])` |
| `similarApps` | `await db.similarApps(730)` |
| `players` | `await db.players(730, { lite: true, from: start, to: end })` |
| `rank` | `await db.rank(730)` |
| `forecast` | `await db.forecast(730, { horizon: Horizon.Days7 })` |
| `prices` | `await db.prices(730)` |
| `priceHistory` | `await db.priceHistory(730, { cc: Country.US, from: start, to: end })` |
| `builds` | `await db.builds(730, { from: start, to: end })` |
| `news` | `await db.news(730)` |
| `reviews` | `await db.reviews(730, { lang: Language.EN })` |
| `regions` | `await db.regions(730)` |
| `exportAppsCsv` | `await db.exportAppsCsv()` |
| `exportStudiosCsv` | `await db.exportStudiosCsv()` |
| `coalesce` | `await db.coalesce(status.ticket)` |
| `integrity` | `await db.integrity(730, { from: start, to: end })` |
| `integrityForPlayers` | `await db.integrityForPlayers(730, 1000)` |
| `verifyIntegrity` | `await db.verifyIntegrity([PlayerSample.fingerprint(fp), PlayerSample.of(730, 1000, sampled)])` |
| `verifyBuilds` | `await db.verifyBuilds([BuildSample.fingerprint(fp), BuildSample.of(730, 731, "public", 1, fp, sampled)])` |
| `fingerprintsCsv` | `await db.fingerprintsCsv(730, { from: start, to: end })` |
| `buildFingerprintsCsv` | `await db.buildFingerprintsCsv(730, { from: start, to: end })` |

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

JSON methods return the fields published on the API page. A list is a `DocList`. `raw` is the JSON the server sent. `field(name)` reads any key, including one that page does not name. `missed()` is those extra keys. A missing or wrong-typed field is `None`, or an empty list. CSV methods return `str`. `studio` returns `StudioResult` (`apps`, `total`). `from_` is the query named `from`. Pass both ends or neither. A string is `YYYY-MM-DD` or unix seconds. An int is unix seconds. A `date` is sent as `YYYY-MM-DD` (the whole UTC day). A `datetime` is sent as unix seconds.

```python
from datetime import date, datetime, timezone

start = date(2026, 9, 1)
end = date(2026, 9, 7)
sampled = datetime(2023, 11, 14, 22, 13, 20, tzinfo=timezone.utc)
fp = "a" * 64
```

| Method | Call |
| --- | --- |
| `health` | `db.health()` |
| `pulse` | `db.pulse()` |
| `catalog` | `db.catalog(cc=Country.US)` |
| `catalog_lite` | `db.catalog_lite(cc=Country.US)` |
| `catalog_ccu` | `db.catalog_ccu(from_=start, to=end)` |
| `studio` | `db.studio(Studios.MUSICAL_PIG, cc=Country.US)` |
| `charts_players` | `db.charts_players()` |
| `charts_gems` | `db.charts_gems()` |
| `charts_lookups` | `db.charts_lookups()` |
| `charts_searches` | `db.charts_searches()` |
| `charts_movers` | `db.charts_movers()` |
| `charts_new` | `db.charts_new(days=Lookback.DAYS_90)` |
| `charts_deals` | `db.charts_deals(cc=Country.US)` |
| `charts_upcoming` | `db.charts_upcoming()` |
| `charts_tracked` | `db.charts_tracked()` |
| `charts_tags` | `db.charts_tags(scope=TagScope.CATALOG, type_=TagKind.USER)` |
| `scene_heatmap` | `db.scene_heatmap(studio=Studios.VALVE)` |
| `sales` | `db.sales()` |
| `deals` | `db.deals(cc=Country.US)` |
| `updates` | `db.updates()` |
| `policy` | `db.policy()` |
| `search_apps` | `db.search_apps(q="counter", local=True)` |
| `app` | `db.app(730, cc=Country.US)` |
| `apps_players` | `db.apps_players([730, 570])` |
| `similar_apps` | `db.similar_apps(730)` |
| `players` | `db.players(730, lite=True, from_=start, to=end)` |
| `rank` | `db.rank(730)` |
| `forecast` | `db.forecast(730, horizon=Horizon.DAYS_7)` |
| `prices` | `db.prices(730)` |
| `price_history` | `db.price_history(730, cc=Country.US, from_=start, to=end)` |
| `builds` | `db.builds(730, from_=start, to=end)` |
| `news` | `db.news(730)` |
| `reviews` | `db.reviews(730, lang=Language.EN)` |
| `regions` | `db.regions(730)` |
| `export_apps_csv` | `db.export_apps_csv()` |
| `export_studios_csv` | `db.export_studios_csv()` |
| `coalesce` | `db.coalesce(status["ticket"])` |
| `integrity` | `db.integrity(730, from_=start, to=end)` |
| `integrity_for_players` | `db.integrity_for_players(730, 1000)` |
| `verify_integrity` | `db.verify_integrity([PlayerSample.fingerprint(fp), PlayerSample.of(730, 1000, sampled)])` |
| `verify_builds` | `db.verify_builds([BuildSample.fingerprint(fp), BuildSample.of(730, 731, "public", 1, fp, sampled)])` |
| `fingerprints_csv` | `db.fingerprints_csv(730, from_=start, to=end)` |
| `build_fingerprints_csv` | `db.build_fingerprints_csv(730, from_=start, to=end)` |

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

JSON methods return the fields published on the API page. A list is a `DocList`. `raw()` is the JSON the server sent. `field(name)` reads any key, including one that page does not name. `missed()` is those extra keys. A missing or wrong-typed field is null, or an empty list. CSV methods return `String`. `studio` returns `StudioResult` (`apps`, `total`). Pass both window ends or neither. A string is `YYYY-MM-DD` or unix seconds. An `int` or `long` is unix seconds. A `LocalDate` is sent as `YYYY-MM-DD` (the whole UTC day). An `Instant` or `Date` is sent as unix seconds.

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

JSON methods return the fields published on the API page. A list is a `DocList<T>`. `Raw` is the JSON the server sent. `Field(name)` reads any key, including one that page does not name. `Missed()` is those extra keys. A missing or wrong-typed field is null, or an empty list. CSV methods return `string`. `Studio` returns `LudoDb.StudioResult` (`Apps`, `Total`). The rank call returns `AppRank` (C# cannot name that member `Rank` on a type named `Rank`). The field is still `Rank`. Pass both window ends or neither. A string is `YYYY-MM-DD` or unix seconds. An `int` or `long` is unix seconds. A `DateOnly` is sent as `YYYY-MM-DD` (the whole UTC day). A `DateTime` or `DateTimeOffset` is sent as unix seconds. `DateTimeKind.Unspecified` is treated as UTC.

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

| Method | Call |
| --- | --- |
| `Health` | `db.Health()` |
| `Pulse` | `db.Pulse()` |
| `Catalog` | `db.Catalog(Country.US)` |
| `CatalogLite` | `db.CatalogLite(Country.US)` |
| `CatalogCcu` | `db.CatalogCcu(start, end)` |
| `Studio` | `db.Studio(Studios.MusicalPig, Country.US)` |
| `ChartsPlayers` | `db.ChartsPlayers()` |
| `ChartsGems` | `db.ChartsGems()` |
| `ChartsLookups` | `db.ChartsLookups()` |
| `ChartsSearches` | `db.ChartsSearches()` |
| `ChartsMovers` | `db.ChartsMovers()` |
| `ChartsNew` | `db.ChartsNew(Lookback.Days90)` |
| `ChartsDeals` | `db.ChartsDeals(Country.US)` |
| `ChartsUpcoming` | `db.ChartsUpcoming()` |
| `ChartsTracked` | `db.ChartsTracked()` |
| `ChartsTags` | `db.ChartsTags(TagScope.Catalog, TagKind.User)` |
| `SceneHeatmap` | `db.SceneHeatmap(null, Studios.Valve, null)` |
| `Sales` | `db.Sales()` |
| `Deals` | `db.Deals(Country.US)` |
| `Updates` | `db.Updates()` |
| `Policy` | `db.Policy()` |
| `SearchApps` | `db.SearchApps("counter", true)` |
| `App` | `db.App(730, Country.US)` |
| `AppsPlayers` | `db.AppsPlayers(new object[] { 730L, 570L })` |
| `SimilarApps` | `db.SimilarApps(730)` |
| `Players` | `db.Players(730, true, start, end)` |
| `Rank` | `db.Rank(730)` |
| `Forecast` | `db.Forecast(730, Horizon.Days7)` |
| `Prices` | `db.Prices(730)` |
| `PriceHistory` | `db.PriceHistory(730, Country.US, start, end)` |
| `Builds` | `db.Builds(730, start, end)` |
| `News` | `db.News(730)` |
| `Reviews` | `db.Reviews(730, Language.EN)` |
| `Regions` | `db.Regions(730)` |
| `ExportAppsCsv` | `db.ExportAppsCsv()` |
| `ExportStudiosCsv` | `db.ExportStudiosCsv()` |
| `Coalesce` | `db.Coalesce(status.Ticket)` |
| `Integrity` | `db.Integrity(730, start, end)` |
| `IntegrityForPlayers` | `db.IntegrityForPlayers(730, 1000)` |
| `VerifyIntegrity` | `db.VerifyIntegrity(new[] { PlayerSample.Fingerprint(fp), PlayerSample.Of(730, 1000, sampled) })` |
| `VerifyBuilds` | `db.VerifyBuilds(new[] { BuildSample.Fingerprint(fp), BuildSample.Of(730, 731, "public", 1, fp, sampled) })` |
| `FingerprintsCsv` | `db.FingerprintsCsv(730, start, end)` |
| `BuildFingerprintsCsv` | `db.BuildFingerprintsCsv(730, start, end)` |

## Contract

[openapi.json](openapi.json) is the catalog of operations. Each library's tests load that file and call every operation with the published example, so a path without a method fails the build. Tests use a fake transport or a local server. They do not call `https://api.ludodb.com`.

Coverage is 100% (line and branch; Java also checks instruction, method, and class; C# also checks method).

Lint is the usual tool for each language, not a custom ruleset: ESLint flat config (`eslint:recommended` and `typescript-eslint` recommended) plus Prettier, Ruff (`E`, `F`, `I`, `UP`), Spotless with google-java-format, and `dotnet format` with EditorConfig.

## Version

[VERSION](VERSION) is `1.0.0`. Tests run against that source. CI then sets `BUILD_VERSION` to the GitHub run number and packs `1.0.<run>` artifacts. [.github/workflows/ci.yml](.github/workflows/ci.yml) lints, tests, and uploads one artifact per language.
