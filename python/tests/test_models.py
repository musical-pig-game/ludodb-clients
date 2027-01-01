# SPDX-License-Identifier: Apache-2.0
#
# Copyright 2027 Musical Pig LLC
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.

import json

from ludodb.models import (
    AppCard,
    BuildRow,
    BuildVerifyResponse,
    BuildVerifyResult,
    CatalogCcu,
    CatalogCounts,
    ChartDealRow,
    CoalescePending,
    Deal,
    DocList,
    FingerprintRow,
    Forecast,
    ForecastLines,
    ForecastModel,
    ForecastPeak,
    GapFill,
    Health,
    Heatmap,
    HeatmapDay,
    Ingest,
    JsonDoc,
    LookupRow,
    MoverRow,
    NewReleaseRow,
    NewsItem,
    PlayerSeries,
    PlayerSnapshot,
    PlayerVerifyResponse,
    PlayerVerifyResult,
    Policy,
    PriceHistory,
    Pulse,
    PulseCard,
    Rank,
    RegionalPrice,
    RegionSku,
    ReviewBucket,
    Reviews,
    SaleEvent,
    SeriesPoint,
    SteamFlag,
    TagChart,
    TagRollup,
    TagSegment,
    TrackedChart,
    TrackedTitle,
    UpcomingRow,
    UpdateRow,
)

SAMPLES = json.loads(
'{"SteamFlag": {"exhausted": true, "extra": true}, "CatalogCounts": {"titles": 3, "limit": 3, "priced": 3, "extra": true}, "PulseCard": {"appid": 3, "name": "s", "currentPlayers": 3, "extra": true}, "SeriesPoint": {"t": 3, "v": 3, "extra": true}, "LookupRow": {"appid": 3, "name": "s", "headerImage": "s", "hits": 3, "firstAt": "s", "lastAt": "s", "hours": 3, "peakHourHits": 3, "extra": true}, "MoverRow": {"appid": 3, "name": "s", "headerImage": "s", "currentPlayers": 3, "expected": 3, "residualPct": 1.5, "delta24h": 3, "steamDeck": "s", "mature": true, "reviewPositive": 3, "reviewNegative": 3, "reviewDelta": 3, "extra": true}, "NewReleaseRow": {"appid": 3, "name": "s", "releaseDate": "s", "currentPlayers": 3, "extra": true}, "ChartDealRow": {"appid": 3, "name": "s", "priceCents": 3, "priceInitialCents": 3, "extra": true}, "UpcomingRow": {"appid": 3, "name": "s", "comingSoon": true, "releaseDate": "s", "extra": true}, "TrackedTitle": {"appid": 3, "name": "s", "currentPlayers": 3, "extra": true}, "TagSegment": {"name": "s", "titles": 3, "share": 1.5, "extra": true}, "TagRollup": {"name": "s", "titles": 3, "share": 1.5, "rest": 3, "segments": [{"name": "s", "titles": 3, "share": 1.5, "extra": true}], "extra": true}, "HeatmapDay": {"date": "s", "mean": 3, "peak": 3, "extra": true}, "SaleEvent": {"name": "s", "kind": "s", "starts": "s", "ends": "s", "source": "s", "extra": true}, "Deal": {"appid": 3, "name": "s", "cc": "s", "currency": "s", "cents": 3, "initialCents": 3, "discount": 3, "extra": true}, "UpdateRow": {"appid": 3, "name": "s", "buildId": 3, "branch": "s", "at": "s", "extra": true}, "Ingest": {"kind": "s", "count": 3, "fingerprint": "s", "note": "s", "at": "s", "extra": true}, "PlayerSnapshot": {"appid": 3, "current": 3, "sampledAt": "s", "extra": true}, "GapFill": {"active": true, "since": "s", "series": [{"t": 3, "v": 3, "extra": true}], "extra": true}, "ForecastPeak": {"t": 3, "v": 3, "extra": true}, "ForecastModel": {"now": 3, "daily": 3, "sigma": 3, "mapePct": 1.5, "season": "s", "trajectory": "s", "kind": "s", "extra": true}, "ForecastLines": {"fit": [{"t": 3, "v": 3, "extra": true}], "low": [{"t": 3, "v": 3, "extra": true}], "likely": [{"t": 3, "v": 3, "extra": true}], "high": [{"t": 3, "v": 3, "extra": true}], "tags": [{"t": 3, "v": 3, "extra": true}], "extra": true}, "ReviewBucket": {"desc": "s", "total": 3, "positive": 3, "negative": 3, "extra": true}, "RegionalPrice": {"cc": "s", "currency": "s", "cents": 3, "initialCents": 3, "discount": 3, "sampledAt": "s", "extra": true}, "BuildRow": {"buildId": 3, "branch": "s", "description": "s", "timeUpdated": "s", "depot": 3, "manifest": "s", "epochSecond": 3, "fingerprint": "s", "extra": true}, "NewsItem": {"gid": "s", "title": "s", "url": "s", "at": "s", "feed": "s", "extra": true}, "RegionSku": {"cc": "s", "available": true, "reason": "s", "extra": true}, "FingerprintRow": {"fingerprint": "s", "appid": 3, "players": 3, "epochSecond": 3, "at": "s", "note": "s", "extra": true}, "PlayerVerifyResult": {"valid": true, "fingerprint": "s", "appid": 3, "players": 3, "epochSecond": 3, "at": "s", "note": "s", "extra": true}, "BuildVerifyResult": {"valid": true, "fingerprint": "s", "appid": 3, "depot": 3, "branch": "s", "buildId": 3, "manifest": "s", "epochSecond": 3, "at": "s", "note": "s", "extra": true}, "AppCard": {"appid": 3, "name": "s", "type": "s", "headerImage": "s", "developers": "s", "publishers": "s", "free": true, "mature": true, "requiredAge": 3, "tags": ["s"], "currentPlayers": 3, "peakAll": 3, "peak24h": 3, "delta24h": 3, "reviewPositive": 3, "reviewNegative": 3, "releaseDate": "s", "comingSoon": true, "shortDescription": "s", "usCents": 3, "usInitialCents": 3, "usLowCents": 3, "steamDeck": "s", "steamAi": true, "dlc": ["u"], "editions": ["u"], "extra": true}, "Health": {"ok": true, "name": "s", "operator": "s", "operatorUrl": "s", "steam": {"exhausted": true, "extra": true}, "slow": true, "catalog": {"titles": 3, "limit": 3, "priced": 3, "extra": true}, "notices": ["u"], "extra": true}, "Pulse": {"comingSoon": [{"appid": 3, "name": "s", "currentPlayers": 3, "extra": true}], "updated": [{"appid": 3, "name": "s", "currentPlayers": 3, "extra": true}], "mostPlayed": [{"appid": 3, "name": "s", "currentPlayers": 3, "extra": true}], "topRated": [{"appid": 3, "name": "s", "currentPlayers": 3, "extra": true}], "deals": [{"appid": 3, "name": "s", "currentPlayers": 3, "extra": true}], "gems": [{"appid": 3, "name": "s", "currentPlayers": 3, "extra": true}], "moving": [{"appid": 3, "name": "s", "currentPlayers": 3, "extra": true}], "week": [{"appid": 3, "name": "s", "currentPlayers": 3, "extra": true}], "extra": true}, "CatalogCcu": {"current": 3, "sampledAt": "s", "series": [{"t": 3, "v": 3, "extra": true}], "extra": true}, "TrackedChart": {"counts": [3], "titles": [{"appid": 3, "name": "s", "currentPlayers": 3, "extra": true}], "extra": true}, "TagChart": {"titles": 3, "tags": [{"name": "s", "titles": 3, "share": 1.5, "rest": 3, "segments": [{"name": "s", "titles": 3, "share": 1.5, "extra": true}], "extra": true}], "extra": true}, "Heatmap": {"label": "s", "titles": 3, "from": "s", "to": "s", "days": [{"date": "s", "mean": 3, "peak": 3, "extra": true}], "extra": true}, "Policy": {"statement": "s", "chartsEdited": true, "publisherOptOut": true, "operator": "s", "operatorUrl": "s", "recentIngests": [{"kind": "s", "count": 3, "fingerprint": "s", "note": "s", "at": "s", "extra": true}], "extra": true}, "PlayerSeries": {"appid": 3, "current": 3, "peak24h": 3, "peakAll": 3, "intervalMs": 3, "sampledAt": "s", "steam": {"exhausted": true, "extra": true}, "gapFill": {"active": true, "since": "s", "series": [{"t": 3, "v": 3, "extra": true}], "extra": true}, "onLadder": true, "rank": 3, "ladderMs": 3, "series": [{"t": 3, "v": 3, "extra": true}], "extra": true}, "Rank": {"appid": 3, "rank": 3, "onLadder": true, "ladderMs": 3, "band": "s", "extra": true}, "Forecast": {"ok": true, "horizonHours": 3, "lines": {"fit": [{"t": 3, "v": 3, "extra": true}], "low": [{"t": 3, "v": 3, "extra": true}], "likely": [{"t": 3, "v": 3, "extra": true}], "high": [{"t": 3, "v": 3, "extra": true}], "tags": [{"t": 3, "v": 3, "extra": true}], "extra": true}, "mapePct": 1.5, "missPct": 1.5, "trajectory": "s", "peak": {"t": 3, "v": 3, "extra": true}, "model": {"now": 3, "daily": 3, "sigma": 3, "mapePct": 1.5, "season": "s", "trajectory": "s", "kind": "s", "extra": true}, "extra": true}, "PriceHistory": {"appid": 3, "cc": "s", "lowCents": 3, "lowAt": "s", "series": [{"t": 3, "v": 3, "extra": true}], "extra": true}, "Reviews": {"recent": {"desc": "s", "total": 3, "positive": 3, "negative": 3, "extra": true}, "language": {"desc": "s", "total": 3, "positive": 3, "negative": 3, "extra": true}, "languageCode": "s", "languageLabel": "s", "extra": true}, "CoalescePending": {"status": "s", "ticket": "s", "extra": true}, "PlayerVerifyResponse": {"results": [{"valid": true, "fingerprint": "s", "appid": 3, "players": 3, "epochSecond": 3, "at": "s", "note": "s", "extra": true}], "extra": true}, "BuildVerifyResponse": {"results": [{"valid": true, "fingerprint": "s", "appid": 3, "depot": 3, "branch": "s", "buildId": 3, "manifest": "s", "epochSecond": 3, "at": "s", "note": "s", "extra": true}], "extra": true}}'  # noqa: E501
)

def test_helpers_cover_missing_and_wrong_types():
    doc = JsonDoc(None, ())
    assert doc.field('a') is None
    assert doc.missed() == {}
    doc = JsonDoc({'a': 1, 'b': 's'}, ('a',))
    assert doc.field('a') == 1
    assert doc.missed() == {'b': 's'}
    listed = DocList([{'a': 1}, 5, 'x'], lambda raw: raw)
    assert listed.raw == [{'a': 1}, 5, 'x']
    assert list(listed) == [{'a': 1}]
    assert listed[0] == {'a': 1}
    assert len(listed) == 1
    assert len(DocList(None, dict)) == 0
    assert JsonDoc({}, ()).missed() == {}
    from ludodb import models

    assert models._text({}, "a") is None
    assert models._text(None, "a") is None
    assert models._text({"a": 1}, "a") is None
    assert models._text({"a": "s"}, "a") == "s"
    assert models._bool(None, "a") is None
    assert models._bool({"a": None}, "a") is None
    assert models._bool({"a": 1}, "a") is None
    assert models._bool({"a": False}, "a") is False
    assert models._num(None, "a") is None
    assert models._num({"a": True}, "a") is None
    assert models._num({"a": "s"}, "a") is None
    assert models._num({"a": 1.5}, "a") == 1.5
    assert models._strings(None, "a") == []
    assert models._strings({"a": "s"}, "a") == []
    assert models._strings({"a": ["s", 1]}, "a") == ["s"]
    assert models._nums(None, "a") == []
    assert models._nums({}, "a") == []
    assert models._nums({"a": [1, True, "s", 1.5]}, "a") == [1, 1.5]
    assert models._unknown(None, "a") == []
    assert models._unknown({"a": 1}, "a") == []
    assert models._unknown({"a": [1, "s"]}, "a") == [1, "s"]
    assert models._obj(None, "a", dict) is None
    assert models._obj({"a": []}, "a", dict) is None
    assert models._obj({"a": {"k": 1}}, "a", dict) == {"k": 1}
    assert models._objects(None, "a", dict) == []
    assert models._objects({"a": 1}, "a", dict) == []
    assert models._objects({"a": [1, {"k": 1}]}, "a", dict) == [{"k": 1}]

def test_steam_flag():
    doc = SteamFlag(SAMPLES['SteamFlag'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.exhausted is True

def test_catalog_counts():
    doc = CatalogCounts(SAMPLES['CatalogCounts'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.titles == 3
    assert doc.limit == 3
    assert doc.priced == 3

def test_pulse_card():
    doc = PulseCard(SAMPLES['PulseCard'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.appid == 3
    assert doc.name == 's'
    assert doc.current_players == 3

def test_series_point():
    doc = SeriesPoint(SAMPLES['SeriesPoint'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.t == 3
    assert doc.v == 3

def test_lookup_row():
    doc = LookupRow(SAMPLES['LookupRow'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.appid == 3
    assert doc.name == 's'
    assert doc.header_image == 's'
    assert doc.hits == 3
    assert doc.first_at == 's'
    assert doc.last_at == 's'
    assert doc.hours == 3
    assert doc.peak_hour_hits == 3

def test_mover_row():
    doc = MoverRow(SAMPLES['MoverRow'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.appid == 3
    assert doc.name == 's'
    assert doc.header_image == 's'
    assert doc.current_players == 3
    assert doc.expected == 3
    assert doc.residual_pct == 1.5
    assert doc.delta24h == 3
    assert doc.steam_deck == 's'
    assert doc.mature is True
    assert doc.review_positive == 3
    assert doc.review_negative == 3
    assert doc.review_delta == 3

def test_new_release_row():
    doc = NewReleaseRow(SAMPLES['NewReleaseRow'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.appid == 3
    assert doc.name == 's'
    assert doc.release_date == 's'
    assert doc.current_players == 3

def test_chart_deal_row():
    doc = ChartDealRow(SAMPLES['ChartDealRow'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.appid == 3
    assert doc.name == 's'
    assert doc.price_cents == 3
    assert doc.price_initial_cents == 3

def test_upcoming_row():
    doc = UpcomingRow(SAMPLES['UpcomingRow'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.appid == 3
    assert doc.name == 's'
    assert doc.coming_soon is True
    assert doc.release_date == 's'

def test_tracked_title():
    doc = TrackedTitle(SAMPLES['TrackedTitle'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.appid == 3
    assert doc.name == 's'
    assert doc.current_players == 3

def test_tag_segment():
    doc = TagSegment(SAMPLES['TagSegment'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.name == 's'
    assert doc.titles == 3
    assert doc.share == 1.5

def test_tag_rollup():
    doc = TagRollup(SAMPLES['TagRollup'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.name == 's'
    assert doc.titles == 3
    assert doc.share == 1.5
    assert doc.rest == 3
    assert len(doc.segments) == 1

def test_heatmap_day():
    doc = HeatmapDay(SAMPLES['HeatmapDay'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.date == 's'
    assert doc.mean == 3
    assert doc.peak == 3

def test_sale_event():
    doc = SaleEvent(SAMPLES['SaleEvent'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.name == 's'
    assert doc.kind == 's'
    assert doc.starts == 's'
    assert doc.ends == 's'
    assert doc.source == 's'

def test_deal():
    doc = Deal(SAMPLES['Deal'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.appid == 3
    assert doc.name == 's'
    assert doc.cc == 's'
    assert doc.currency == 's'
    assert doc.cents == 3
    assert doc.initial_cents == 3
    assert doc.discount == 3

def test_update_row():
    doc = UpdateRow(SAMPLES['UpdateRow'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.appid == 3
    assert doc.name == 's'
    assert doc.build_id == 3
    assert doc.branch == 's'
    assert doc.at == 's'

def test_ingest():
    doc = Ingest(SAMPLES['Ingest'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.kind == 's'
    assert doc.count == 3
    assert doc.fingerprint == 's'
    assert doc.note == 's'
    assert doc.at == 's'

def test_player_snapshot():
    doc = PlayerSnapshot(SAMPLES['PlayerSnapshot'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.appid == 3
    assert doc.current == 3
    assert doc.sampled_at == 's'

def test_gap_fill():
    doc = GapFill(SAMPLES['GapFill'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.active is True
    assert doc.since == 's'
    assert len(doc.series) == 1

def test_forecast_peak():
    doc = ForecastPeak(SAMPLES['ForecastPeak'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.t == 3
    assert doc.v == 3

def test_forecast_model():
    doc = ForecastModel(SAMPLES['ForecastModel'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.now == 3
    assert doc.daily == 3
    assert doc.sigma == 3
    assert doc.mape_pct == 1.5
    assert doc.season == 's'
    assert doc.trajectory == 's'
    assert doc.kind == 's'

def test_forecast_lines():
    doc = ForecastLines(SAMPLES['ForecastLines'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert len(doc.fit) == 1
    assert len(doc.low) == 1
    assert len(doc.likely) == 1
    assert len(doc.high) == 1
    assert len(doc.tags) == 1

def test_review_bucket():
    doc = ReviewBucket(SAMPLES['ReviewBucket'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.desc == 's'
    assert doc.total == 3
    assert doc.positive == 3
    assert doc.negative == 3

def test_regional_price():
    doc = RegionalPrice(SAMPLES['RegionalPrice'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.cc == 's'
    assert doc.currency == 's'
    assert doc.cents == 3
    assert doc.initial_cents == 3
    assert doc.discount == 3
    assert doc.sampled_at == 's'

def test_build_row():
    doc = BuildRow(SAMPLES['BuildRow'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.build_id == 3
    assert doc.branch == 's'
    assert doc.description == 's'
    assert doc.time_updated == 's'
    assert doc.depot == 3
    assert doc.manifest == 's'
    assert doc.epoch_second == 3
    assert doc.fingerprint == 's'

def test_news_item():
    doc = NewsItem(SAMPLES['NewsItem'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.gid == 's'
    assert doc.title == 's'
    assert doc.url == 's'
    assert doc.at == 's'
    assert doc.feed == 's'

def test_region_sku():
    doc = RegionSku(SAMPLES['RegionSku'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.cc == 's'
    assert doc.available is True
    assert doc.reason == 's'

def test_fingerprint_row():
    doc = FingerprintRow(SAMPLES['FingerprintRow'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.fingerprint == 's'
    assert doc.appid == 3
    assert doc.players == 3
    assert doc.epoch_second == 3
    assert doc.at == 's'
    assert doc.note == 's'

def test_player_verify_result():
    doc = PlayerVerifyResult(SAMPLES['PlayerVerifyResult'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.valid is True
    assert doc.fingerprint == 's'
    assert doc.appid == 3
    assert doc.players == 3
    assert doc.epoch_second == 3
    assert doc.at == 's'
    assert doc.note == 's'

def test_build_verify_result():
    doc = BuildVerifyResult(SAMPLES['BuildVerifyResult'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.valid is True
    assert doc.fingerprint == 's'
    assert doc.appid == 3
    assert doc.depot == 3
    assert doc.branch == 's'
    assert doc.build_id == 3
    assert doc.manifest == 's'
    assert doc.epoch_second == 3
    assert doc.at == 's'
    assert doc.note == 's'

def test_app_card():
    doc = AppCard(SAMPLES['AppCard'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.appid == 3
    assert doc.name == 's'
    assert doc.type_ == 's'
    assert doc.header_image == 's'
    assert doc.developers == 's'
    assert doc.publishers == 's'
    assert doc.free is True
    assert doc.mature is True
    assert doc.required_age == 3
    assert len(doc.tags) == 1
    assert doc.current_players == 3
    assert doc.peak_all == 3
    assert doc.peak24h == 3
    assert doc.delta24h == 3
    assert doc.review_positive == 3
    assert doc.review_negative == 3
    assert doc.release_date == 's'
    assert doc.coming_soon is True
    assert doc.short_description == 's'
    assert doc.us_cents == 3
    assert doc.us_initial_cents == 3
    assert doc.us_low_cents == 3
    assert doc.steam_deck == 's'
    assert doc.steam_ai is True
    assert len(doc.dlc) == 1
    assert len(doc.editions) == 1

def test_health():
    doc = Health(SAMPLES['Health'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.ok is True
    assert doc.name == 's'
    assert doc.operator == 's'
    assert doc.operator_url == 's'
    assert doc.steam is not None
    assert doc.slow is True
    assert doc.catalog is not None
    assert len(doc.notices) == 1

def test_pulse():
    doc = Pulse(SAMPLES['Pulse'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert len(doc.coming_soon) == 1
    assert len(doc.updated) == 1
    assert len(doc.most_played) == 1
    assert len(doc.top_rated) == 1
    assert len(doc.deals) == 1
    assert len(doc.gems) == 1
    assert len(doc.moving) == 1
    assert len(doc.week) == 1

def test_catalog_ccu():
    doc = CatalogCcu(SAMPLES['CatalogCcu'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.current == 3
    assert doc.sampled_at == 's'
    assert len(doc.series) == 1

def test_tracked_chart():
    doc = TrackedChart(SAMPLES['TrackedChart'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert len(doc.counts) == 1
    assert len(doc.titles) == 1

def test_tag_chart():
    doc = TagChart(SAMPLES['TagChart'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.titles == 3
    assert len(doc.tags) == 1

def test_heatmap():
    doc = Heatmap(SAMPLES['Heatmap'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.label == 's'
    assert doc.titles == 3
    assert doc.from_ == 's'
    assert doc.to == 's'
    assert len(doc.days) == 1

def test_policy():
    doc = Policy(SAMPLES['Policy'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.statement == 's'
    assert doc.charts_edited is True
    assert doc.publisher_opt_out is True
    assert doc.operator == 's'
    assert doc.operator_url == 's'
    assert len(doc.recent_ingests) == 1

def test_player_series():
    doc = PlayerSeries(SAMPLES['PlayerSeries'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.appid == 3
    assert doc.current == 3
    assert doc.peak24h == 3
    assert doc.peak_all == 3
    assert doc.interval_ms == 3
    assert doc.sampled_at == 's'
    assert doc.steam is not None
    assert doc.gap_fill is not None
    assert doc.on_ladder is True
    assert doc.rank == 3
    assert doc.ladder_ms == 3
    assert len(doc.series) == 1

def test_rank():
    doc = Rank(SAMPLES['Rank'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.appid == 3
    assert doc.rank == 3
    assert doc.on_ladder is True
    assert doc.ladder_ms == 3
    assert doc.band == 's'

def test_forecast():
    doc = Forecast(SAMPLES['Forecast'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.ok is True
    assert doc.horizon_hours == 3
    assert doc.lines is not None
    assert doc.mape_pct == 1.5
    assert doc.miss_pct == 1.5
    assert doc.trajectory == 's'
    assert doc.peak is not None
    assert doc.model is not None

def test_price_history():
    doc = PriceHistory(SAMPLES['PriceHistory'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.appid == 3
    assert doc.cc == 's'
    assert doc.low_cents == 3
    assert doc.low_at == 's'
    assert len(doc.series) == 1

def test_reviews():
    doc = Reviews(SAMPLES['Reviews'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.recent is not None
    assert doc.language is not None
    assert doc.language_code == 's'
    assert doc.language_label == 's'

def test_coalesce_pending():
    doc = CoalescePending(SAMPLES['CoalescePending'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert doc.status == 's'
    assert doc.ticket == 's'

def test_player_verify_response():
    doc = PlayerVerifyResponse(SAMPLES['PlayerVerifyResponse'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert len(doc.results) == 1

def test_build_verify_response():
    doc = BuildVerifyResponse(SAMPLES['BuildVerifyResponse'])
    assert doc.field('extra') is True
    assert doc.field('absent') is None
    assert doc.missed() == {'extra': True}
    assert len(doc.results) == 1
