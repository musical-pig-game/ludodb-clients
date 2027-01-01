# ludodb-sdk

TypeScript client for the [LudoDB public API](https://www.ludodb.com/api). Node 20+, browsers, and React 18+.

LudoDB is an independent data catalog. It is not affiliated with, sponsored by, or endorsed by Valve Corporation, or any game developer, publisher, or rightsholder. Operator: Musical Pig LLC.

Host: `https://api.ludodb.com`. No API key. JSON is a 30-second server cache. CSV is a 5-minute snapshot.

## Contents

| Section                                             | What it covers                                |
| --------------------------------------------------- | --------------------------------------------- |
| [Setup](#setup)                                     | Install and construct a client                |
| [Rate limits](#rate-limits)                         | `rateLimit: true` and overrides               |
| [Countries and languages](#countries-and-languages) | `Country.US` and `Language.EN`                |
| [Studios](#studios)                                 | Common company names, including `Musical Pig` |
| [Tickets](#tickets)                                 | Busy HTTP 202, and `ticketStatus()`           |
| [Endpoints](#endpoints)                             | Every method and its wrapper                  |
| [React](#react)                                     | `useLudoQuery`                                |
| [License](#license)                                 | Apache-2.0, Musical Pig LLC                   |

## Setup

1. Node 20 or newer. The package is ESM.
2. `npm install ludodb-sdk`, or `npm install` the `typescript` folder of this repo.
3. Import `LudoDb` from `ludodb-sdk`.

Share one client. The gate and the latest ticket live on that instance.

```ts
import {
  BuildSample,
  Country,
  Horizon,
  Language,
  Lookback,
  LudoDb,
  OnLimit,
  PlayerSample,
  Studios,
  TagKind,
  TagScope,
} from "ludodb-sdk";

const db = new LudoDb({ followCoalesce: true, rateLimit: true });
const health = await db.health();
```

`baseUrl` defaults to `https://api.ludodb.com`. `userAgent: false` omits the header. Browsers omit it on their own, because they forbid setting `User-Agent`.

## Rate limits

The gate is off until you set it. Off sends immediately. The server can still answer 429.

`rateLimit: true` waits inside the published budget: 120 requests a minute, 20 of those in any 10 seconds, 120 distinct titles an hour, and 10 seconds after HTTP 429. `false` sends immediately. An object overrides any number. `0` turns that window off. Numbers are integers from 0 to 1,000,000.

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
// budget.enabled, budget.requestsInLastMinute, budget.requestsInLast10Seconds
// budget.distinctTitlesInLastHour, budget.cooldownRemainingMs
```

`OnLimit.Wait` sleeps until the call fits. `OnLimit.Throw` raises `LudoDbRateLimitError` and sends nothing. A repeat title id is not a new title. One call that names more new title ids than the cap throws before it is sent.

HTTP 429 still throws `LudoDbRateLimitError`. This client does not retry that call. If the gate is on, the next call waits or throws for the remaining cooldown.

## Countries and languages

`Country.US` is the United States and is sent as `us`. `Country` is every ISO 3166-1 alpha-2 code, plus `EU` (euro prices) and `XK` (Kosovo). `Country.GB` is the United Kingdom.

`Language.EN` is English. The short code is `en`. The reviews query sends `english`. `lang=en` is not a filter. `Language.UK` is Ukrainian. `Language.ZH_CN` is Simplified Chinese (`schinese`). `Language.PT_BR` is Brazilian Portuguese (`brazilian`).

`Country.fromWire("us")` and `Language.fromWire("en")` turn a response code into the member. Unknown codes are `undefined`.

## Studios

Common developer and publisher names are string fields on `Studios`, not a closed enum. The value is the exact catalog token. A substring does not match.

`Studios.MusicalPig` is `Musical Pig`. That name is included for the 2027 release. It may not be in the catalog until the game ships.

The same object holds the names people filter on often: `Studios.Valve`, `Studios.Ubisoft`, `Studios.ElectronicArts`, `Studios.Capcom`, `Studios.Sega`, `Studios.Larian`, `Studios.CdProjektRed`, and the rest of the fields in [src/studios.ts](src/studios.ts). Any other name from `GET /api/v1/export/studios.csv` is still a plain string.

## Tickets

A busy GET can return HTTP 202. You do not have to handle that response.

- Default (`followCoalesce` omitted or false): the call throws `LudoDbBusyError`. `ticketStatus()` is `open`, with the ticket id. `coalesce(ticket)` polls once.
- `followCoalesce: true`: the client polls its own base URL until the body is ready, or until it runs out of attempts (default 8, every 250 ms). The method returns the body.

```ts
const db = new LudoDb({
  followCoalesce: true,
  coalesceIntervalMs: 250,
  coalesceAttempts: 8,
});
const card = await db.app(730, { cc: Country.US });
const status = db.ticketStatus();
if (status.ticketed) {
  // status.ticket, status.poll, status.operation, status.state, status.waitingMs, status.polls
}
```

`state` is `TicketState.Idle` (not ticketed), `TicketState.Waiting` (a poll is in flight; read it from another task), `TicketState.Ready` (the body arrived), or `TicketState.Open` (the ticket is yours, or the poll stopped). A new call clears the previous ticket. `waitingMs` is the time so far while `Waiting`.

## Endpoints

JSON methods return the fields published on the API page. A list is a `DocList` (`raw`, `items`, `get`, `size`). `field(name)` reads any key, including one that page does not name. `missed()` is those extra keys. A missing or wrong-typed field is null, or an empty list. CSV methods return `string`. `studio` returns `StudioResult` (`apps`, `total`). The Returns column names that wrapper. `sha` is the `X-Content-SHA256` response header when the endpoint sends one. It is not a JSON field. CSV leaves it on the client (`db.sha`).

`from` and `to` are a pair, at most 7 days apart. A string is `YYYY-MM-DD` (the whole UTC day) or unix seconds. A number is unix seconds. A `Date` is sent as unix seconds. Pass both or neither. `days` is a `Lookback` (`Lookback.Days90`). `horizon` is a `Horizon` (`Horizon.Days7`).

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

| Method                 | Returns                   | Call                                                                                                       |
| ---------------------- | ------------------------- | ---------------------------------------------------------------------------------------------------------- |
| `health`               | `Health`                  | `await db.health()`                                                                                        |
| `pulse`                | `Pulse`                   | `await db.pulse()`                                                                                         |
| `catalog`              | `DocList<AppCard>`        | `await db.catalog({ cc: Country.US })`                                                                     |
| `catalogLite`          | `DocList<AppCard>`        | `await db.catalogLite({ cc: Country.US })`                                                                 |
| `catalogCcu`           | `CatalogCcu`              | `await db.catalogCcu({ from: start, to: end })`                                                            |
| `studio`               | `StudioResult`            | `await db.studio({ name: Studios.MusicalPig, cc: Country.US })`                                            |
| `chartsPlayers`        | `DocList<AppCard>`        | `await db.chartsPlayers()`                                                                                 |
| `chartsGems`           | `DocList<AppCard>`        | `await db.chartsGems()`                                                                                    |
| `chartsLookups`        | `DocList<LookupRow>`      | `await db.chartsLookups()`                                                                                 |
| `chartsSearches`       | `DocList<LookupRow>`      | `await db.chartsSearches()`                                                                                |
| `chartsMovers`         | `DocList<MoverRow>`       | `await db.chartsMovers()`                                                                                  |
| `chartsNew`            | `DocList<NewReleaseRow>`  | `await db.chartsNew({ days: Lookback.Days90 })`                                                            |
| `chartsDeals`          | `DocList<ChartDealRow>`   | `await db.chartsDeals({ cc: Country.US })`                                                                 |
| `chartsUpcoming`       | `DocList<UpcomingRow>`    | `await db.chartsUpcoming()`                                                                                |
| `chartsTracked`        | `TrackedChart`            | `await db.chartsTracked()`                                                                                 |
| `chartsTags`           | `TagChart`                | `await db.chartsTags({ scope: TagScope.Catalog, type: TagKind.User })`                                     |
| `sceneHeatmap`         | `Heatmap`                 | `await db.sceneHeatmap({ studio: Studios.Valve })`                                                         |
| `sales`                | `DocList<SaleEvent>`      | `await db.sales()`                                                                                         |
| `deals`                | `DocList<Deal>`           | `await db.deals({ cc: Country.US })`                                                                       |
| `updates`              | `DocList<UpdateRow>`      | `await db.updates()`                                                                                       |
| `policy`               | `Policy`                  | `await db.policy()`                                                                                        |
| `searchApps`           | `DocList<AppCard>`        | `await db.searchApps({ q: "counter", local: true })`                                                       |
| `app`                  | `AppCard`                 | `await db.app(730, { cc: Country.US })`                                                                    |
| `appsPlayers`          | `DocList<PlayerSnapshot>` | `await db.appsPlayers([730, 570])`                                                                         |
| `similarApps`          | `DocList<AppCard>`        | `await db.similarApps(730)`                                                                                |
| `players`              | `PlayerSeries`            | `await db.players(730, { lite: true, from: start, to: end })`                                              |
| `rank`                 | `Rank`                    | `await db.rank(730)`                                                                                       |
| `forecast`             | `Forecast`                | `await db.forecast(730, { horizon: Horizon.Days7 })`                                                       |
| `prices`               | `DocList<RegionalPrice>`  | `await db.prices(730)`                                                                                     |
| `priceHistory`         | `PriceHistory`            | `await db.priceHistory(730, { cc: Country.US, from: start, to: end })`                                     |
| `builds`               | `DocList<BuildRow>`       | `await db.builds(730, { from: start, to: end })`                                                           |
| `news`                 | `DocList<NewsItem>`       | `await db.news(730)`                                                                                       |
| `reviews`              | `Reviews`                 | `await db.reviews(730, { lang: Language.EN })`                                                             |
| `regions`              | `DocList<RegionSku>`      | `await db.regions(730)`                                                                                    |
| `exportAppsCsv`        | `string`                  | `await db.exportAppsCsv()`                                                                                 |
| `exportStudiosCsv`     | `string`                  | `await db.exportStudiosCsv()`                                                                              |
| `coalesce`             | `CoalescePending`         | `await db.coalesce(status.ticket)`                                                                         |
| `integrity`            | `DocList<FingerprintRow>` | `await db.integrity(730, { from: start, to: end })`                                                        |
| `integrityForPlayers`  | `DocList<FingerprintRow>` | `await db.integrityForPlayers(730, 1000)`                                                                  |
| `verifyIntegrity`      | `PlayerVerifyResponse`    | `await db.verifyIntegrity([PlayerSample.fingerprint(fp), PlayerSample.of(730, 1000, sampled)])`            |
| `verifyBuilds`         | `BuildVerifyResponse`     | `await db.verifyBuilds([BuildSample.fingerprint(fp), BuildSample.of(730, 731, "public", 1, fp, sampled)])` |
| `fingerprintsCsv`      | `string`                  | `await db.fingerprintsCsv(730, { from: start, to: end })`                                                  |
| `buildFingerprintsCsv` | `string`                  | `await db.buildFingerprintsCsv(730, { from: start, to: end })`                                             |

`studio` returns `StudioResult`. `apps` is a `DocList` of `AppCard`. `total` is the `X-Studio-Total` header. `appsPlayers` takes 1 to 20 ids. Verify calls take 1 to 100 `PlayerSample` or `BuildSample` values. `fingerprint` takes the 64-hex hash. `of` takes the stored fields and unix seconds or a `Date`. Do not pass a plain object.

`playerFingerprint(appid, players, epochSecond)` and `buildFingerprint(...)` recompute the SHA-256 values documented on the API page. Every public method has a JSDoc example.

## React

`react` is an optional peer. The hook does not cancel the HTTP call. It ignores the result after unmount. Pass a stable `load`.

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

## License

Copyright 2027 Musical Pig LLC. Released under the [Apache License, Version 2.0](LICENSE). Source files carry that copyright and `SPDX-License-Identifier: Apache-2.0`. [NOTICE](NOTICE) names the copyright holder.
