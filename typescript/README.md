# ludodb-sdk

TypeScript client for the [LudoDB public API](https://www.ludodb.com/api) (Node 20+, browsers, React 18+), operated by Musical Pig LLC and not affiliated with Valve Corporation. Host is `https://api.ludodb.com` with no API key; JSON is a 30-second cache and CSV is a 5-minute snapshot.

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

`npm install ludodb-sdk` (ESM), or install the `typescript` folder of this repo. Share one client so the gate and the latest ticket stay on that instance.

```ts
import {
  Country,
  Horizon,
  Language,
  Lookback,
  LudoDb,
  OnLimit,
  Studios,
  TagKind,
  TagScope,
  playerFingerprint,
} from "ludodb-sdk";

const db = new LudoDb({
  followCoalesce: true,
  rateLimit: true,
  userAgent: false, // browsers omit User-Agent; baseUrl defaults to the API host
});
const health = await db.health();
health.ok;
health.sha;
```

## Rate limits

`rateLimit: true` waits inside 120 requests a minute, 20 in any 10 seconds, 120 distinct titles an hour, and 10 seconds after HTTP 429. Leave it unset to send immediately.

```ts
const db = new LudoDb({
  rateLimit: {
    requestsPerMinute: 60, // 0 turns this window off
    burstPer10Seconds: 10,
    distinctTitlesPerHour: 40, // a repeat title id is not a new title
    cooldownSeconds: 10,
    onLimit: OnLimit.Throw, // Wait sleeps; Throw raises LudoDbRateLimitError and sends nothing
  },
});
db.rateLimitStatus().requestsInLastMinute;
db.rateLimitStatus().cooldownRemainingMs;
// A call over the title cap throws before it is sent. HTTP 429 is not retried.
```

## Countries and languages

Pass members, not raw codes. `Country.US` is sent as `us`, and reviews send `Language.EN` as `english` because `lang=en` does not filter.

```ts
await db.app(730, { cc: Country.US });
await db.reviews(730, { lang: Language.EN });
Country.fromWire("us"); // undefined when the code is unknown
Language.fromWire("en");
// Language.UK is Ukrainian. Language.ZH_CN is schinese. Language.PT_BR is brazilian.
// Country.GB is the United Kingdom. Country.EU is euro prices. Country.XK is Kosovo.
```

## Studios

`Studios.MusicalPig` is the exact token `Musical Pig`, not a substring, and it may be missing until the 2027 release ships. Any other name from the studios CSV is still a plain string.

```ts
await db.studio({ name: Studios.MusicalPig, cc: Country.US });
await db.studio({ name: Studios.Valve });
await db.exportStudiosCsv();
```

## Tickets

A busy GET returns HTTP 202: catch `LudoDbBusyError` and call `coalesce(ticket)` once, or set `followCoalesce: true` (8 tries, every 250 ms) and the method returns the body. `ticketStatus()` is the latest call on this client, and a new call clears it.

```ts
const db = new LudoDb({
  followCoalesce: true,
  coalesceIntervalMs: 250,
  coalesceAttempts: 8,
});
const card = await db.app(730, { cc: Country.US });
const status = db.ticketStatus();
status.ticket;
status.poll;
status.state; // Idle, Waiting, Ready, or Open
status.waitingMs;
status.polls;
```

## Endpoints

The Returns column is the wrapper, and `sha` is the `X-Content-SHA256` header (not a JSON field; CSV leaves it on `db.sha`). Pass both `from` and `to` or neither, at most 7 days apart.

```ts
const health = await db.health();
health.ok;
health.sha;
health.field("region");
health.missed();

const studio = await db.studio({ name: Studios.MusicalPig, cc: Country.US });
studio.total;
studio.sha;

const start = new Date("2026-09-01T00:00:00Z");
const end = new Date("2026-09-07T23:59:59Z");
const sampled = new Date("2023-11-14T22:13:20Z");
const fp = "a".repeat(64);
await playerFingerprint(730, 1000, Math.floor(sampled.getTime() / 1000));
const csv = await db.exportAppsCsv();
db.sha;
// appsPlayers: 1 to 20 ids. Verify: 1 to 100 samples.
// fingerprint is 64 hex. of() takes the stored fields, not a plain object.
// buildFingerprint recomputes the build SHA-256 the same way.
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

## React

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

## License

Copyright 2027 Musical Pig LLC, released under the [Apache License, Version 2.0](LICENSE). Source files carry that copyright and `SPDX-License-Identifier: Apache-2.0`, and [NOTICE](NOTICE) names the holder.
