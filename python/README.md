# ludodb-sdk

Python client for the [LudoDB public API](https://www.ludodb.com/api) (Python 3.10+), operated by Musical Pig LLC and not affiliated with Valve Corporation. Host is `https://api.ludodb.com` with no API key; JSON is a 30-second cache and CSV is a 5-minute snapshot.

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

`pip install ludodb-sdk` (the import stays `ludodb`), or `pip install -e` this folder. Share one client so the gate and the latest ticket stay on that instance.

```python
from ludodb import (
    Country,
    Horizon,
    Language,
    Lookback,
    LudoDb,
    OnLimit,
    Studios,
    TagKind,
    TagScope,
    player_fingerprint,
)

db = LudoDb(follow_coalesce=True, rate_limit=True, user_agent=False)
health = db.health()
health.ok
health.sha
```


## Rate limits

`rate_limit=True` waits inside 120 requests a minute, 20 in any 10 seconds, 120 distinct titles an hour, and 10 seconds after HTTP 429. `None` and `False` send immediately.

```python
db = LudoDb(
    rate_limit={
        "requests_per_minute": 60,  # 0 turns this window off
        "burst_per_10_seconds": 10,
        "distinct_titles_per_hour": 40,  # a repeat title id is not a new title
        "cooldown_seconds": 10,
        "on_limit": OnLimit.THROW,  # WAIT sleeps; THROW raises LudoDbRateLimitError
    }
)
db.rate_limit_status()["requests_in_last_minute"]
db.rate_limit_status()["cooldown_remaining_ms"]
# A call over the title cap throws before it is sent. HTTP 429 is not retried.
```


## Countries and languages

Pass members, not raw codes. `Country.US` is sent as `us`, and reviews send `Language.EN` as `english` because `lang=en` does not filter.

```python
db.app(730, cc=Country.US)
db.reviews(730, lang=Language.EN)
Country.from_wire("us")  # None when the code is unknown
Language.from_wire("en")
# Language.UK is Ukrainian. Language.ZH_CN is schinese. Language.PT_BR is brazilian.
# Country.GB is the United Kingdom. Country.EU is euro prices. Country.XK is Kosovo.
```


## Studios

`Studios.MUSICAL_PIG` is the exact token `Musical Pig`, not a substring, and it may be missing until the 2027 release ships. Any other name from the studios CSV is still a plain string.

```python
db.studio(Studios.MUSICAL_PIG, cc=Country.US)
db.studio(Studios.VALVE)
db.export_studios_csv()
```


## Tickets

A busy GET returns HTTP 202: catch `LudoDbBusyError` and call `coalesce(ticket)` once, or set `follow_coalesce=True` (8 tries, every 0.25 seconds) and the method returns the body. `ticket_status()` is the latest call on this client, and a new call clears it.

```python
db = LudoDb(follow_coalesce=True, coalesce_interval_s=0.25, coalesce_attempts=8)
card = db.app(730, cc=Country.US)
status = db.ticket_status()
status["ticket"]
status["poll"]
status["state"]  # IDLE, WAITING, READY, or OPEN
status["waiting_ms"]
status["polls"]
```


## Endpoints

The Returns column is the wrapper, and `sha` is the `X-Content-SHA256` header (not a JSON field; CSV leaves it on `db.sha`). Pass both `from_` and `to` or neither (`from_` is the query `from`).

```python
health = db.health()
health.ok
health.sha
health.field("region")
health.missed()

studio = db.studio(Studios.MUSICAL_PIG, cc=Country.US)
studio.total
studio.sha

from datetime import date, datetime, timezone

start = date(2026, 9, 1)
end = date(2026, 9, 7)
sampled = datetime(2023, 11, 14, 22, 13, 20, tzinfo=timezone.utc)
fp = "a" * 64
player_fingerprint(730, 1000, int(sampled.timestamp()))
csv = db.export_apps_csv()
db.sha
# apps_players: 1 to 20 ids. Verify: 1 to 100 samples.
# fingerprint is 64 hex. of() takes the stored fields, not a dict.
# build_fingerprint recomputes the build SHA-256 the same way.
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



## License

Copyright 2027 Musical Pig LLC, released under the [Apache License, Version 2.0](LICENSE). Source files carry that copyright and `SPDX-License-Identifier: Apache-2.0`, and [NOTICE](NOTICE) names the holder.

