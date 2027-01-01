# ludodb-sdk

Python client for the [LudoDB public API](https://www.ludodb.com/api). Python 3.10+.

LudoDB is an independent data catalog. It is not affiliated with, sponsored by, or endorsed by Valve Corporation, or any game developer, publisher, or rightsholder. Operator: Musical Pig LLC.

Host: `https://api.ludodb.com`. No API key. JSON is a 30-second server cache. CSV is a 5-minute snapshot.

## Contents

| Section | What it covers |
| --- | --- |
| [Setup](#setup) | Install and construct a client |
| [Rate limits](#rate-limits) | `rate_limit=True` and overrides |
| [Countries and languages](#countries-and-languages) | `Country.US` and `Language.EN` |
| [Studios](#studios) | Common company names, including `Musical Pig` |
| [Tickets](#tickets) | Busy HTTP 202, and `ticket_status()` |
| [Endpoints](#endpoints) | Every method and its wrapper |
| [License](#license) | Apache-2.0, Musical Pig LLC |

## Setup

1. Python 3.10 or newer.
2. `pip install ludodb-sdk`, or `pip install -e` the `python` folder of this repo. The registry name is `ludodb-sdk`. The import stays `ludodb`.
3. `from ludodb import BuildSample, Country, Horizon, Language, Lookback, LudoDb, OnLimit, PlayerSample, Studios, TagKind, TagScope`.

Share one client. The gate and the latest ticket live on that instance.

```python
from ludodb import BuildSample, Country, Horizon, Language, Lookback, LudoDb, OnLimit, PlayerSample, Studios, TagKind, TagScope

db = LudoDb(follow_coalesce=True, rate_limit=True)
health = db.health()
```

`base_url` defaults to `https://api.ludodb.com`. `user_agent=False` omits the header. A string replaces the default.

## Rate limits

The gate is off until you set it. Off sends immediately. The server can still answer 429.

`rate_limit=True` waits inside the published budget: 120 requests a minute, 20 of those in any 10 seconds, 120 distinct titles an hour, and 10 seconds after HTTP 429. `None` and `False` send immediately. A dict overrides any number. `0` turns that window off. Bool is rejected as a number. Values are integers from 0 to 1,000,000.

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
# budget["enabled"], budget["requests_in_last_minute"], budget["requests_in_last_10_seconds"]
# budget["distinct_titles_in_last_hour"], budget["cooldown_remaining_ms"]
```

`OnLimit.WAIT` sleeps until the call fits. `OnLimit.THROW` raises `LudoDbRateLimitError` and sends nothing. A repeat title id is not a new title. One call that names more new title ids than the cap throws before it is sent.

HTTP 429 still throws `LudoDbRateLimitError`. This client does not retry that call. If the gate is on, the next call waits or throws for the remaining cooldown.

## Countries and languages

`Country.US` is the United States and is sent as `us`. `Country` is every ISO 3166-1 alpha-2 code, plus `EU` (euro prices) and `XK` (Kosovo). `Country.GB` is the United Kingdom.

`Language.EN` is English. The short code is `en`. The reviews query sends `english`. `lang=en` is not a filter. `Language.UK` is Ukrainian. `Language.ZH_CN` is Simplified Chinese (`schinese`). `Language.PT_BR` is Brazilian Portuguese (`brazilian`).

`Country.from_wire("us")` and `Language.from_wire("en")` turn a response code into the member. Unknown codes are `None`.

## Studios

Common developer and publisher names are string fields on `Studios`, not a closed enum. The value is the exact catalog token. A substring does not match.

`Studios.MUSICAL_PIG` is `Musical Pig`. That name is included for the 2027 release. It may not be in the catalog until the game ships.

The same class holds the names people filter on often: `Studios.VALVE`, `Studios.UBISOFT`, `Studios.ELECTRONIC_ARTS`, `Studios.CAPCOM`, `Studios.SEGA`, `Studios.LARIAN`, `Studios.CD_PROJEKT_RED`, and the rest of the fields in [src/ludodb/studios.py](src/ludodb/studios.py). Any other name from `GET /api/v1/export/studios.csv` is still a plain string.

## Tickets

A busy GET can return HTTP 202. You do not have to handle that response.

- Default (`follow_coalesce=False`): the call throws `LudoDbBusyError`. `ticket_status()["state"]` is `TicketState.OPEN`. `coalesce(ticket)` polls once.
- `follow_coalesce=True`: the client polls its own base URL until the body is ready, or until it runs out of attempts (default 8, every 0.25 seconds). The method returns the body.

```python
db = LudoDb(follow_coalesce=True, coalesce_interval_s=0.25, coalesce_attempts=8)
card = db.app(730, cc=Country.US)
status = db.ticket_status()
if status["ticketed"]:
    status["ticket"], status["poll"], status["operation"], status["state"]
    status["waiting_ms"], status["polls"]
```

`state` is `TicketState.IDLE`, `TicketState.WAITING` (read it from another thread while the call is in flight), `TicketState.READY`, or `TicketState.OPEN`. A new call clears the previous ticket. `waiting_ms` is the time so far while `WAITING`.

## Endpoints

JSON methods return the fields published on the API page. A list is a `DocList`. `raw` is the JSON the server sent. `field(name)` reads any key, including one that page does not name. `missed()` is those extra keys. A missing or wrong-typed field is `None`, or an empty list. CSV methods return `str`. `studio` returns `StudioResult` (`apps`, `total`). The Returns column names that wrapper. `sha` is the `X-Content-SHA256` response header when the endpoint sends one. It is not a JSON field. CSV leaves it on the client (`db.sha`).

```python
health = db.health()
health.ok
health.field("region")
health.missed()
```

`from_` is the query named `from`. Pass both ends or neither. A string is `YYYY-MM-DD` or unix seconds. An int is unix seconds. A `date` is sent as `YYYY-MM-DD` (the whole UTC day). A `datetime` is sent as unix seconds.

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

`days` is a `Lookback` (`Lookback.DAYS_90`). `horizon` is a `Horizon` (`Horizon.DAYS_7`). `apps_players` takes 1 to 20 ids. Verify calls take 1 to 100 `PlayerSample` or `BuildSample` values. `fingerprint` takes the hash. `of` takes the stored fields and unix seconds, a `date` (midnight UTC), or a `datetime`. Do not pass a dict.

`player_fingerprint` and `build_fingerprint` recompute the SHA-256 values documented on the API page. Every public method has a docstring example.

## License

Copyright 2027 Musical Pig LLC. Released under the [Apache License, Version 2.0](LICENSE). Source files carry that copyright and `SPDX-License-Identifier: Apache-2.0`. [NOTICE](NOTICE) names the copyright holder.
