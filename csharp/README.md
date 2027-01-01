# LudoDb.Sdk

C# client for the [LudoDB public API](https://www.ludodb.com/api) (.NET 8), operated by Musical Pig LLC and not affiliated with Valve Corporation. Host is `https://api.ludodb.com` with no API key; JSON is a 30-second cache and CSV is a 5-minute snapshot.

## Contents

| Section | What it covers |
| --- | --- |
| [Setup](#setup) | Package reference and options |
| [Rate limits](#rate-limits) | `RateLimit.Paced()` and overrides |
| [Countries and languages](#countries-and-languages) | `Country.US` and `Language.EN` |
| [Studios](#studios) | Common company names, including `Musical Pig` |
| [Tickets](#tickets) | Busy HTTP 202, and `TicketStatus()` |
| [Endpoints](#endpoints) | Every method and its wrapper |
| [License](#license) | Apache-2.0, Musical Pig LLC |

## Setup

Add the `LudoDb.Sdk` package, or reference `src/LudoDb.Sdk/LudoDb.Sdk.csproj`. Share one client so the gate and the latest ticket stay on that instance.

```csharp
using LudoDb.Sdk;

var db = new LudoDb(new LudoDb.Options
{
    FollowCoalesce = true,
    RateLimit = RateLimit.Paced(),
    OmitUserAgent = true, // BaseUrl defaults to the API host
});
var health = db.Health();
health.Ok;
health.Sha;
```


## Rate limits

`RateLimit.Paced()` waits inside 120 requests a minute, 20 in any 10 seconds, 120 distinct titles an hour, and 10 seconds after HTTP 429. Leave `RateLimit` null to send immediately.

```csharp
var db = new LudoDb(new LudoDb.Options
{
    RateLimit = new RateLimit
    {
        RequestsPerMinute = 60, // 0 turns this window off
        BurstPer10Seconds = 10,
        DistinctTitlesPerHour = 40, // a repeat title id is not a new title
        CooldownSeconds = 10,
        OnLimit = OnLimit.Throw, // Wait sleeps; Throw raises LudoDbRateLimitException
    },
});
db.RateLimitStatus().RequestsInLastMinute;
db.RateLimitStatus().CooldownRemainingMs;
// A call over the title cap throws before it is sent. HTTP 429 is not retried.
```


## Countries and languages

Pass members, not raw codes. `Country.US` is sent as `us`, and reviews send `Language.EN` as `english` because `lang=en` does not filter.

```csharp
db.App(730, Country.US);
db.Reviews(730, Language.EN);
CountryWire.FromWire("us"); // null when the code is unknown
LanguageWire.FromWire("en");
// Language.UK is Ukrainian. Language.ZH_CN is schinese. Language.PT_BR is brazilian.
// Country.GB is the United Kingdom. Country.EU is euro prices. Country.XK is Kosovo.
```


## Studios

`Studios.MusicalPig` is the exact token `Musical Pig`, not a substring, and it may be missing until the 2027 release ships. Any other name from the studios CSV is still a plain string.

```csharp
db.Studio(Studios.MusicalPig, Country.US);
db.Studio(Studios.Valve, null);
db.ExportStudiosCsv();
```


## Tickets

A busy GET returns HTTP 202: catch `LudoDbBusyException` and call `Coalesce(ticket)` once, or set `FollowCoalesce = true` (8 tries, every 250 ms) and the method returns the body. `TicketStatus()` is the latest call on this client, and a new call clears it.

```csharp
var status = db.TicketStatus();
status.Ticket;
status.Poll;
status.State; // Idle, Waiting, Ready, or Open
status.WaitingMs;
status.Polls;
```


## Endpoints

The Returns column is the wrapper (`Rank` returns `AppRank`), and `Sha` is the `X-Content-SHA256` header (not a JSON field; CSV leaves it on `db.Sha`). Pass both window ends or neither (`DateOnly` is `YYYY-MM-DD`, and `DateTime` is unix seconds with `Unspecified` treated as UTC).

```csharp
var health = db.Health();
health.Ok;
health.Sha;
health.Field("region");
health.Missed();

var studio = db.Studio(Studios.MusicalPig, Country.US);
studio.Total;
studio.Sha;

var start = new DateOnly(2026, 9, 1);
var end = new DateOnly(2026, 9, 7);
var sampled = DateTimeOffset.Parse("2023-11-14T22:13:20Z");
var fp = new string('a', 64);
Fingerprint.Player(730, 1000, sampled.ToUnixTimeSeconds());
var csv = db.ExportAppsCsv();
db.Sha;
// AppsPlayers: 1 to 20 ids. Verify: 1 to 100 samples.
// Fingerprint is 64 hex. Of() takes the stored fields, not a dictionary.
// Fingerprint.Build recomputes the build SHA-256 the same way.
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



## License

Copyright 2027 Musical Pig LLC, released under the [Apache License, Version 2.0](LICENSE). Source files carry that copyright and `SPDX-License-Identifier: Apache-2.0`, and [NOTICE](NOTICE) names the holder.

