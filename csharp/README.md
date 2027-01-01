# LudoDb.Sdk

C# client for the [LudoDB public API](https://www.ludodb.com/api). .NET 8.

LudoDB is an independent data catalog. It is not affiliated with, sponsored by, or endorsed by Valve Corporation, or any game developer, publisher, or rightsholder. Operator: Musical Pig LLC.

Host: `https://api.ludodb.com`. No API key. JSON is a 30-second server cache. CSV is a 5-minute snapshot.

## Contents

| Section | What it covers |
| --- | --- |
| [Setup](#setup) | Package reference and options |
| [Rate limits](#rate-limits) | `RateLimit.Paced()` and overrides |
| [Countries and languages](#countries-and-languages) | `Country.US` and `Language.EN` |
| [Studios](#studios) | Common company names, including `Musical Pig` |
| [Tickets](#tickets) | Busy HTTP 202, and `TicketStatus()` |
| [Endpoints](#endpoints) | Every method |

## Setup

1. .NET 8.
2. Add the `LudoDb.Sdk` package, or reference `csharp/src/LudoDb.Sdk/LudoDb.Sdk.csproj`.
3. `using LudoDb.Sdk`.

Share one client. The gate and the latest ticket live on that instance.

```csharp
using LudoDb.Sdk;

var db = new LudoDb(new LudoDb.Options
{
    FollowCoalesce = true,
    RateLimit = RateLimit.Paced(),
});
var health = db.Health();
```

`BaseUrl` defaults to `https://api.ludodb.com`. `OmitUserAgent` drops the header. `UserAgent` replaces the default.

## Rate limits

The gate is off until you set `Options.RateLimit`. Off sends immediately. The server can still answer 429.

`RateLimit.Paced()` waits inside the published budget: 120 requests a minute, 20 of those in any 10 seconds, 120 distinct titles an hour, and 10 seconds after HTTP 429. `RateLimit.Off()` sends immediately. Set the fields to override a number. `0` turns that window off. Values are integers from 0 to 1,000,000.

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
// budget.Enabled, budget.RequestsInLastMinute, budget.RequestsInLast10Seconds
// budget.DistinctTitlesInLastHour, budget.CooldownRemainingMs
```

`OnLimit.Wait` sleeps until the call fits. `OnLimit.Throw` throws `LudoDbRateLimitException` and sends nothing. A repeat title id is not a new title. One call that names more new title ids than the cap throws before it is sent.

HTTP 429 still throws `LudoDbRateLimitException`. This client does not retry that call. If the gate is on, the next call waits or throws for the remaining cooldown.

## Countries and languages

`Country.US` is the United States and is sent as `us`. `Country` is every ISO 3166-1 alpha-2 code, plus `EU` (euro prices) and `XK` (Kosovo). `Country.GB` is the United Kingdom.

`Language.EN` is English. The short code is `en`. The reviews query sends `english`. `lang=en` is not a filter. `Language.UK` is Ukrainian. `Language.ZH_CN` is Simplified Chinese (`schinese`). `Language.PT_BR` is Brazilian Portuguese (`brazilian`).

`CountryWire.FromWire("us")` and `LanguageWire.FromWire("en")` turn a response code into the member. Unknown codes are null.

## Studios

Common developer and publisher names are string fields on `Studios`, not a closed enum. The value is the exact catalog token. A substring does not match.

`Studios.MusicalPig` is `Musical Pig`. That name is included for the 2027 release. It may not be in the catalog until the game ships.

The same class holds the names people filter on often: `Studios.Valve`, `Studios.Ubisoft`, `Studios.ElectronicArts`, `Studios.Capcom`, `Studios.Sega`, `Studios.Larian`, `Studios.CdProjektRed`, and the rest of the fields in [Studios.cs](src/LudoDb.Sdk/Studios.cs). Any other name from `GET /api/v1/export/studios.csv` is still a plain string.

## Tickets

A busy GET can return HTTP 202. You do not have to handle that response.

- `FollowCoalesce` left false: the call throws `LudoDbBusyException`. `TicketStatus().State` is `TicketState.Open`. `Coalesce(ticket)` polls once. The exception also carries `Ticket` and `Poll`.
- `FollowCoalesce = true`: the client polls its own base URL until the body is ready, or until it runs out of attempts (default 8, every 250 ms). The method returns the body.

```csharp
var status = db.TicketStatus();
if (status.Ticketed)
{
    // status.Ticket, status.Poll, status.Operation, status.State, status.WaitingMs, status.Polls
}
```

`State` is `TicketState.Idle`, `TicketState.Waiting` (read it from another thread while the call is in flight), `TicketState.Ready`, or `TicketState.Open`. A new call clears the previous ticket. `WaitingMs` is the time so far while `Waiting`.

## Endpoints

JSON methods return the fields published on the API page. A list is a `DocList<T>`. `Raw` is the JSON the server sent. `Field(name)` reads any key, including one that page does not name. `Missed()` is those extra keys. A missing or wrong-typed field is null, or an empty list. CSV methods return `string`. `Studio` returns `LudoDb.StudioResult` (`Apps`, `Total`). The rank call returns `AppRank`, because C# will not put a member named `Rank` on a type named `Rank`. The field is still `Rank`. Pass both window ends or neither. A string is `YYYY-MM-DD` or unix seconds. An `int` or `long` is unix seconds. A `DateOnly` is sent as `YYYY-MM-DD` (the whole UTC day). A `DateTime` or `DateTimeOffset` is sent as unix seconds. `DateTimeKind.Unspecified` is treated as UTC.

```csharp
Health health = db.Health();
bool? up = health.Ok;
health.Field("region");
health.Missed();
string? name = db.Pulse().MostPlayed[0].Name;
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

`days` is a `Lookback` (`Lookback.Days90`). `horizon` is a `Horizon` (`Horizon.Days7`). `AppsPlayers` takes 1 to 20 ids. Verify calls take 1 to 100 `PlayerSample` or `BuildSample` values. `Fingerprint` takes the hash. `Of` also accepts `DateTime` or `DateTimeOffset`. Do not build a dictionary.

`Fingerprint.Player` and `Fingerprint.Build` recompute the SHA-256 values documented on the API page. Every public method has an XML example for IntelliSense.
