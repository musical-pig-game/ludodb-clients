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

"""Response fields published on the LudoDB API page.

field() and missed() return keys that page does not name.
"""

TYPE_SOURCE = "api-docs"


class JsonDoc:
    def __init__(self, raw, known):
        self.raw = raw
        self._known = set(known)
        self.sha = None

    def field(self, name):
        """The JSON value at name, including a key the documented type omits."""
        if not isinstance(self.raw, dict):
            return None
        return self.raw.get(name)

    def missed(self):
        """Keys present on this object that the documented type does not name."""
        if not isinstance(self.raw, dict):
            return {}
        return {key: value for key, value in self.raw.items() if key not in self._known}


class DocList:
    def __init__(self, raw, item):
        self.raw = raw
        rows = raw if isinstance(raw, list) else []
        self.items = [item(row) for row in rows if isinstance(row, dict)]
        self.sha = None

    def __iter__(self):
        return iter(self.items)

    def __getitem__(self, index):
        return self.items[index]

    def __len__(self):
        return len(self.items)


def _child(raw, name):
    if not isinstance(raw, dict) or name not in raw:
        return None
    return raw[name]


def _text(raw, name):
    value = _child(raw, name)
    if not isinstance(value, str):
        return None
    return value


def _bool(raw, name):
    value = _child(raw, name)
    if not isinstance(value, bool):
        return None
    return value


def _num(raw, name):
    value = _child(raw, name)
    if isinstance(value, bool) or not isinstance(value, (int, float)):
        return None
    return value


def _strings(raw, name):
    value = _child(raw, name)
    if not isinstance(value, list):
        return []
    return [item for item in value if isinstance(item, str)]


def _nums(raw, name):
    value = _child(raw, name)
    if not isinstance(value, list):
        return []
    return [item for item in value if isinstance(item, (int, float)) and not isinstance(item, bool)]


def _unknown(raw, name):
    value = _child(raw, name)
    if not isinstance(value, list):
        return []
    return list(value)


def _obj(raw, name, cls):
    value = _child(raw, name)
    if not isinstance(value, dict):
        return None
    return cls(value)


def _objects(raw, name, cls):
    value = _child(raw, name)
    if not isinstance(value, list):
        return []
    return [cls(item) for item in value if isinstance(item, dict)]


class SteamFlag(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('exhausted',))

    @property
    def exhausted(self):
        return _bool(self.raw, "exhausted")


class CatalogCounts(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('titles', 'limit', 'priced',))

    @property
    def titles(self):
        return _num(self.raw, "titles")

    @property
    def limit(self):
        return _num(self.raw, "limit")

    @property
    def priced(self):
        return _num(self.raw, "priced")


class PulseCard(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('appid', 'name', 'currentPlayers',))

    @property
    def appid(self):
        return _num(self.raw, "appid")

    @property
    def name(self):
        return _text(self.raw, "name")

    @property
    def current_players(self):
        return _num(self.raw, "currentPlayers")


class SeriesPoint(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('t', 'v',))

    @property
    def t(self):
        return _num(self.raw, "t")

    @property
    def v(self):
        return _num(self.raw, "v")


class LookupRow(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('appid', 'name', 'headerImage', 'hits', 'firstAt', 'lastAt', 'hours', 'peakHourHits',))

    @property
    def appid(self):
        return _num(self.raw, "appid")

    @property
    def name(self):
        return _text(self.raw, "name")

    @property
    def header_image(self):
        return _text(self.raw, "headerImage")

    @property
    def hits(self):
        return _num(self.raw, "hits")

    @property
    def first_at(self):
        return _text(self.raw, "firstAt")

    @property
    def last_at(self):
        return _text(self.raw, "lastAt")

    @property
    def hours(self):
        return _num(self.raw, "hours")

    @property
    def peak_hour_hits(self):
        return _num(self.raw, "peakHourHits")


class MoverRow(JsonDoc):
    def __init__(self, raw):
        super().__init__(
            raw,
            (
                'appid',
                'name',
                'headerImage',
                'currentPlayers',
                'expected',
                'residualPct',
                'delta24h',
                'steamDeck',
                'mature',
                'reviewPositive',
                'reviewNegative',
                'reviewDelta',
            ),
        )

    @property
    def appid(self):
        return _num(self.raw, "appid")

    @property
    def name(self):
        return _text(self.raw, "name")

    @property
    def header_image(self):
        return _text(self.raw, "headerImage")

    @property
    def current_players(self):
        return _num(self.raw, "currentPlayers")

    @property
    def expected(self):
        return _num(self.raw, "expected")

    @property
    def residual_pct(self):
        return _num(self.raw, "residualPct")

    @property
    def delta24h(self):
        return _num(self.raw, "delta24h")

    @property
    def steam_deck(self):
        return _text(self.raw, "steamDeck")

    @property
    def mature(self):
        return _bool(self.raw, "mature")

    @property
    def review_positive(self):
        return _num(self.raw, "reviewPositive")

    @property
    def review_negative(self):
        return _num(self.raw, "reviewNegative")

    @property
    def review_delta(self):
        return _num(self.raw, "reviewDelta")


class NewReleaseRow(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('appid', 'name', 'releaseDate', 'currentPlayers',))

    @property
    def appid(self):
        return _num(self.raw, "appid")

    @property
    def name(self):
        return _text(self.raw, "name")

    @property
    def release_date(self):
        return _text(self.raw, "releaseDate")

    @property
    def current_players(self):
        return _num(self.raw, "currentPlayers")


class ChartDealRow(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('appid', 'name', 'priceCents', 'priceInitialCents',))

    @property
    def appid(self):
        return _num(self.raw, "appid")

    @property
    def name(self):
        return _text(self.raw, "name")

    @property
    def price_cents(self):
        return _num(self.raw, "priceCents")

    @property
    def price_initial_cents(self):
        return _num(self.raw, "priceInitialCents")


class UpcomingRow(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('appid', 'name', 'comingSoon', 'releaseDate',))

    @property
    def appid(self):
        return _num(self.raw, "appid")

    @property
    def name(self):
        return _text(self.raw, "name")

    @property
    def coming_soon(self):
        return _bool(self.raw, "comingSoon")

    @property
    def release_date(self):
        return _text(self.raw, "releaseDate")


class TrackedTitle(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('appid', 'name', 'currentPlayers',))

    @property
    def appid(self):
        return _num(self.raw, "appid")

    @property
    def name(self):
        return _text(self.raw, "name")

    @property
    def current_players(self):
        return _num(self.raw, "currentPlayers")


class TagSegment(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('name', 'titles', 'share',))

    @property
    def name(self):
        return _text(self.raw, "name")

    @property
    def titles(self):
        return _num(self.raw, "titles")

    @property
    def share(self):
        return _num(self.raw, "share")


class TagRollup(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('name', 'titles', 'share', 'rest', 'segments',))

    @property
    def name(self):
        return _text(self.raw, "name")

    @property
    def titles(self):
        return _num(self.raw, "titles")

    @property
    def share(self):
        return _num(self.raw, "share")

    @property
    def rest(self):
        return _num(self.raw, "rest")

    @property
    def segments(self):
        return _objects(self.raw, "segments", TagSegment)


class HeatmapDay(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('date', 'mean', 'peak',))

    @property
    def date(self):
        return _text(self.raw, "date")

    @property
    def mean(self):
        return _num(self.raw, "mean")

    @property
    def peak(self):
        return _num(self.raw, "peak")


class SaleEvent(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('name', 'kind', 'starts', 'ends', 'source',))

    @property
    def name(self):
        return _text(self.raw, "name")

    @property
    def kind(self):
        return _text(self.raw, "kind")

    @property
    def starts(self):
        return _text(self.raw, "starts")

    @property
    def ends(self):
        return _text(self.raw, "ends")

    @property
    def source(self):
        return _text(self.raw, "source")


class Deal(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('appid', 'name', 'cc', 'currency', 'cents', 'initialCents', 'discount',))

    @property
    def appid(self):
        return _num(self.raw, "appid")

    @property
    def name(self):
        return _text(self.raw, "name")

    @property
    def cc(self):
        return _text(self.raw, "cc")

    @property
    def currency(self):
        return _text(self.raw, "currency")

    @property
    def cents(self):
        return _num(self.raw, "cents")

    @property
    def initial_cents(self):
        return _num(self.raw, "initialCents")

    @property
    def discount(self):
        return _num(self.raw, "discount")


class UpdateRow(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('appid', 'name', 'buildId', 'branch', 'at',))

    @property
    def appid(self):
        return _num(self.raw, "appid")

    @property
    def name(self):
        return _text(self.raw, "name")

    @property
    def build_id(self):
        return _num(self.raw, "buildId")

    @property
    def branch(self):
        return _text(self.raw, "branch")

    @property
    def at(self):
        return _text(self.raw, "at")


class Ingest(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('kind', 'count', 'fingerprint', 'note', 'at',))

    @property
    def kind(self):
        return _text(self.raw, "kind")

    @property
    def count(self):
        return _num(self.raw, "count")

    @property
    def fingerprint(self):
        return _text(self.raw, "fingerprint")

    @property
    def note(self):
        return _text(self.raw, "note")

    @property
    def at(self):
        return _text(self.raw, "at")


class PlayerSnapshot(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('appid', 'current', 'sampledAt',))

    @property
    def appid(self):
        return _num(self.raw, "appid")

    @property
    def current(self):
        return _num(self.raw, "current")

    @property
    def sampled_at(self):
        return _text(self.raw, "sampledAt")


class GapFill(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('active', 'since', 'series',))

    @property
    def active(self):
        return _bool(self.raw, "active")

    @property
    def since(self):
        return _text(self.raw, "since")

    @property
    def series(self):
        return _objects(self.raw, "series", SeriesPoint)


class ForecastPeak(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('t', 'v',))

    @property
    def t(self):
        return _num(self.raw, "t")

    @property
    def v(self):
        return _num(self.raw, "v")


class ForecastModel(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('now', 'daily', 'sigma', 'mapePct', 'season', 'trajectory', 'kind',))

    @property
    def now(self):
        return _num(self.raw, "now")

    @property
    def daily(self):
        return _num(self.raw, "daily")

    @property
    def sigma(self):
        return _num(self.raw, "sigma")

    @property
    def mape_pct(self):
        return _num(self.raw, "mapePct")

    @property
    def season(self):
        return _text(self.raw, "season")

    @property
    def trajectory(self):
        return _text(self.raw, "trajectory")

    @property
    def kind(self):
        return _text(self.raw, "kind")


class ForecastLines(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('fit', 'low', 'likely', 'high', 'tags',))

    @property
    def fit(self):
        return _objects(self.raw, "fit", SeriesPoint)

    @property
    def low(self):
        return _objects(self.raw, "low", SeriesPoint)

    @property
    def likely(self):
        return _objects(self.raw, "likely", SeriesPoint)

    @property
    def high(self):
        return _objects(self.raw, "high", SeriesPoint)

    @property
    def tags(self):
        return _objects(self.raw, "tags", SeriesPoint)


class ReviewBucket(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('desc', 'total', 'positive', 'negative',))

    @property
    def desc(self):
        return _text(self.raw, "desc")

    @property
    def total(self):
        return _num(self.raw, "total")

    @property
    def positive(self):
        return _num(self.raw, "positive")

    @property
    def negative(self):
        return _num(self.raw, "negative")


class RegionalPrice(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('cc', 'currency', 'cents', 'initialCents', 'discount', 'sampledAt',))

    @property
    def cc(self):
        return _text(self.raw, "cc")

    @property
    def currency(self):
        return _text(self.raw, "currency")

    @property
    def cents(self):
        return _num(self.raw, "cents")

    @property
    def initial_cents(self):
        return _num(self.raw, "initialCents")

    @property
    def discount(self):
        return _num(self.raw, "discount")

    @property
    def sampled_at(self):
        return _text(self.raw, "sampledAt")


class BuildRow(JsonDoc):
    def __init__(self, raw):
        super().__init__(
            raw,
            (
                'buildId',
                'branch',
                'description',
                'timeUpdated',
                'depot',
                'manifest',
                'epochSecond',
                'fingerprint',
            ),
        )

    @property
    def build_id(self):
        return _num(self.raw, "buildId")

    @property
    def branch(self):
        return _text(self.raw, "branch")

    @property
    def description(self):
        return _text(self.raw, "description")

    @property
    def time_updated(self):
        return _text(self.raw, "timeUpdated")

    @property
    def depot(self):
        return _num(self.raw, "depot")

    @property
    def manifest(self):
        return _text(self.raw, "manifest")

    @property
    def epoch_second(self):
        return _num(self.raw, "epochSecond")

    @property
    def fingerprint(self):
        return _text(self.raw, "fingerprint")


class NewsItem(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('gid', 'title', 'url', 'at', 'feed',))

    @property
    def gid(self):
        return _text(self.raw, "gid")

    @property
    def title(self):
        return _text(self.raw, "title")

    @property
    def url(self):
        return _text(self.raw, "url")

    @property
    def at(self):
        return _text(self.raw, "at")

    @property
    def feed(self):
        return _text(self.raw, "feed")


class RegionSku(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('cc', 'available', 'reason',))

    @property
    def cc(self):
        return _text(self.raw, "cc")

    @property
    def available(self):
        return _bool(self.raw, "available")

    @property
    def reason(self):
        return _text(self.raw, "reason")


class FingerprintRow(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('fingerprint', 'appid', 'players', 'epochSecond', 'at', 'note',))

    @property
    def fingerprint(self):
        return _text(self.raw, "fingerprint")

    @property
    def appid(self):
        return _num(self.raw, "appid")

    @property
    def players(self):
        return _num(self.raw, "players")

    @property
    def epoch_second(self):
        return _num(self.raw, "epochSecond")

    @property
    def at(self):
        return _text(self.raw, "at")

    @property
    def note(self):
        return _text(self.raw, "note")


class PlayerVerifyResult(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('valid', 'fingerprint', 'appid', 'players', 'epochSecond', 'at', 'note',))

    @property
    def valid(self):
        return _bool(self.raw, "valid")

    @property
    def fingerprint(self):
        return _text(self.raw, "fingerprint")

    @property
    def appid(self):
        return _num(self.raw, "appid")

    @property
    def players(self):
        return _num(self.raw, "players")

    @property
    def epoch_second(self):
        return _num(self.raw, "epochSecond")

    @property
    def at(self):
        return _text(self.raw, "at")

    @property
    def note(self):
        return _text(self.raw, "note")


class BuildVerifyResult(JsonDoc):
    def __init__(self, raw):
        super().__init__(
            raw,
            (
                'valid',
                'fingerprint',
                'appid',
                'depot',
                'branch',
                'buildId',
                'manifest',
                'epochSecond',
                'at',
                'note',
            ),
        )

    @property
    def valid(self):
        return _bool(self.raw, "valid")

    @property
    def fingerprint(self):
        return _text(self.raw, "fingerprint")

    @property
    def appid(self):
        return _num(self.raw, "appid")

    @property
    def depot(self):
        return _num(self.raw, "depot")

    @property
    def branch(self):
        return _text(self.raw, "branch")

    @property
    def build_id(self):
        return _num(self.raw, "buildId")

    @property
    def manifest(self):
        return _text(self.raw, "manifest")

    @property
    def epoch_second(self):
        return _num(self.raw, "epochSecond")

    @property
    def at(self):
        return _text(self.raw, "at")

    @property
    def note(self):
        return _text(self.raw, "note")


class AppCard(JsonDoc):
    def __init__(self, raw):
        super().__init__(
            raw,
            (
                'appid',
                'name',
                'type',
                'headerImage',
                'developers',
                'publishers',
                'free',
                'mature',
                'requiredAge',
                'tags',
                'currentPlayers',
                'peakAll',
                'peak24h',
                'delta24h',
                'reviewPositive',
                'reviewNegative',
                'releaseDate',
                'comingSoon',
                'shortDescription',
                'usCents',
                'usInitialCents',
                'usLowCents',
                'steamDeck',
                'steamAi',
                'dlc',
                'editions',
            ),
        )

    @property
    def appid(self):
        return _num(self.raw, "appid")

    @property
    def name(self):
        return _text(self.raw, "name")

    @property
    def type_(self):
        return _text(self.raw, "type")

    @property
    def header_image(self):
        return _text(self.raw, "headerImage")

    @property
    def developers(self):
        return _text(self.raw, "developers")

    @property
    def publishers(self):
        return _text(self.raw, "publishers")

    @property
    def free(self):
        return _bool(self.raw, "free")

    @property
    def mature(self):
        return _bool(self.raw, "mature")

    @property
    def required_age(self):
        return _num(self.raw, "requiredAge")

    @property
    def tags(self):
        return _strings(self.raw, "tags")

    @property
    def current_players(self):
        return _num(self.raw, "currentPlayers")

    @property
    def peak_all(self):
        return _num(self.raw, "peakAll")

    @property
    def peak24h(self):
        return _num(self.raw, "peak24h")

    @property
    def delta24h(self):
        return _num(self.raw, "delta24h")

    @property
    def review_positive(self):
        return _num(self.raw, "reviewPositive")

    @property
    def review_negative(self):
        return _num(self.raw, "reviewNegative")

    @property
    def release_date(self):
        return _text(self.raw, "releaseDate")

    @property
    def coming_soon(self):
        return _bool(self.raw, "comingSoon")

    @property
    def short_description(self):
        return _text(self.raw, "shortDescription")

    @property
    def us_cents(self):
        return _num(self.raw, "usCents")

    @property
    def us_initial_cents(self):
        return _num(self.raw, "usInitialCents")

    @property
    def us_low_cents(self):
        return _num(self.raw, "usLowCents")

    @property
    def steam_deck(self):
        return _text(self.raw, "steamDeck")

    @property
    def steam_ai(self):
        return _bool(self.raw, "steamAi")

    @property
    def dlc(self):
        return _unknown(self.raw, "dlc")

    @property
    def editions(self):
        return _unknown(self.raw, "editions")


class Health(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('ok', 'name', 'operator', 'operatorUrl', 'steam', 'slow', 'catalog', 'notices',))

    @property
    def ok(self):
        return _bool(self.raw, "ok")

    @property
    def name(self):
        return _text(self.raw, "name")

    @property
    def operator(self):
        return _text(self.raw, "operator")

    @property
    def operator_url(self):
        return _text(self.raw, "operatorUrl")

    @property
    def steam(self):
        return _obj(self.raw, "steam", SteamFlag)

    @property
    def slow(self):
        return _bool(self.raw, "slow")

    @property
    def catalog(self):
        return _obj(self.raw, "catalog", CatalogCounts)

    @property
    def notices(self):
        return _unknown(self.raw, "notices")


class Pulse(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('comingSoon', 'updated', 'mostPlayed', 'topRated', 'deals', 'gems', 'moving', 'week',))

    @property
    def coming_soon(self):
        return _objects(self.raw, "comingSoon", PulseCard)

    @property
    def updated(self):
        return _objects(self.raw, "updated", PulseCard)

    @property
    def most_played(self):
        return _objects(self.raw, "mostPlayed", PulseCard)

    @property
    def top_rated(self):
        return _objects(self.raw, "topRated", PulseCard)

    @property
    def deals(self):
        return _objects(self.raw, "deals", PulseCard)

    @property
    def gems(self):
        return _objects(self.raw, "gems", PulseCard)

    @property
    def moving(self):
        return _objects(self.raw, "moving", PulseCard)

    @property
    def week(self):
        return _objects(self.raw, "week", PulseCard)


class CatalogCcu(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('current', 'sampledAt', 'series',))

    @property
    def current(self):
        return _num(self.raw, "current")

    @property
    def sampled_at(self):
        return _text(self.raw, "sampledAt")

    @property
    def series(self):
        return _objects(self.raw, "series", SeriesPoint)


class TrackedChart(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('counts', 'titles',))

    @property
    def counts(self):
        return _nums(self.raw, "counts")

    @property
    def titles(self):
        return _objects(self.raw, "titles", TrackedTitle)


class TagChart(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('titles', 'tags',))

    @property
    def titles(self):
        return _num(self.raw, "titles")

    @property
    def tags(self):
        return _objects(self.raw, "tags", TagRollup)


class Heatmap(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('label', 'titles', 'from', 'to', 'days',))

    @property
    def label(self):
        return _text(self.raw, "label")

    @property
    def titles(self):
        return _num(self.raw, "titles")

    @property
    def from_(self):
        return _text(self.raw, "from")

    @property
    def to(self):
        return _text(self.raw, "to")

    @property
    def days(self):
        return _objects(self.raw, "days", HeatmapDay)


class Policy(JsonDoc):
    def __init__(self, raw):
        super().__init__(
            raw,
            (
                'statement',
                'chartsEdited',
                'publisherOptOut',
                'operator',
                'operatorUrl',
                'recentIngests',
            ),
        )

    @property
    def statement(self):
        return _text(self.raw, "statement")

    @property
    def charts_edited(self):
        return _bool(self.raw, "chartsEdited")

    @property
    def publisher_opt_out(self):
        return _bool(self.raw, "publisherOptOut")

    @property
    def operator(self):
        return _text(self.raw, "operator")

    @property
    def operator_url(self):
        return _text(self.raw, "operatorUrl")

    @property
    def recent_ingests(self):
        return _objects(self.raw, "recentIngests", Ingest)


class PlayerSeries(JsonDoc):
    def __init__(self, raw):
        super().__init__(
            raw,
            (
                'appid',
                'current',
                'peak24h',
                'peakAll',
                'intervalMs',
                'sampledAt',
                'steam',
                'gapFill',
                'onLadder',
                'rank',
                'ladderMs',
                'series',
            ),
        )

    @property
    def appid(self):
        return _num(self.raw, "appid")

    @property
    def current(self):
        return _num(self.raw, "current")

    @property
    def peak24h(self):
        return _num(self.raw, "peak24h")

    @property
    def peak_all(self):
        return _num(self.raw, "peakAll")

    @property
    def interval_ms(self):
        return _num(self.raw, "intervalMs")

    @property
    def sampled_at(self):
        return _text(self.raw, "sampledAt")

    @property
    def steam(self):
        return _obj(self.raw, "steam", SteamFlag)

    @property
    def gap_fill(self):
        return _obj(self.raw, "gapFill", GapFill)

    @property
    def on_ladder(self):
        return _bool(self.raw, "onLadder")

    @property
    def rank(self):
        return _num(self.raw, "rank")

    @property
    def ladder_ms(self):
        return _num(self.raw, "ladderMs")

    @property
    def series(self):
        return _objects(self.raw, "series", SeriesPoint)


class Rank(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('appid', 'rank', 'onLadder', 'ladderMs', 'band',))

    @property
    def appid(self):
        return _num(self.raw, "appid")

    @property
    def rank(self):
        return _num(self.raw, "rank")

    @property
    def on_ladder(self):
        return _bool(self.raw, "onLadder")

    @property
    def ladder_ms(self):
        return _num(self.raw, "ladderMs")

    @property
    def band(self):
        return _text(self.raw, "band")


class Forecast(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('ok', 'horizonHours', 'lines', 'mapePct', 'missPct', 'trajectory', 'peak', 'model',))

    @property
    def ok(self):
        return _bool(self.raw, "ok")

    @property
    def horizon_hours(self):
        return _num(self.raw, "horizonHours")

    @property
    def lines(self):
        return _obj(self.raw, "lines", ForecastLines)

    @property
    def mape_pct(self):
        return _num(self.raw, "mapePct")

    @property
    def miss_pct(self):
        return _num(self.raw, "missPct")

    @property
    def trajectory(self):
        return _text(self.raw, "trajectory")

    @property
    def peak(self):
        return _obj(self.raw, "peak", ForecastPeak)

    @property
    def model(self):
        return _obj(self.raw, "model", ForecastModel)


class PriceHistory(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('appid', 'cc', 'lowCents', 'lowAt', 'series',))

    @property
    def appid(self):
        return _num(self.raw, "appid")

    @property
    def cc(self):
        return _text(self.raw, "cc")

    @property
    def low_cents(self):
        return _num(self.raw, "lowCents")

    @property
    def low_at(self):
        return _text(self.raw, "lowAt")

    @property
    def series(self):
        return _objects(self.raw, "series", SeriesPoint)


class Reviews(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('recent', 'language', 'languageCode', 'languageLabel',))

    @property
    def recent(self):
        return _obj(self.raw, "recent", ReviewBucket)

    @property
    def language(self):
        return _obj(self.raw, "language", ReviewBucket)

    @property
    def language_code(self):
        return _text(self.raw, "languageCode")

    @property
    def language_label(self):
        return _text(self.raw, "languageLabel")


class CoalescePending(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('status', 'ticket',))

    @property
    def status(self):
        return _text(self.raw, "status")

    @property
    def ticket(self):
        return _text(self.raw, "ticket")


class PlayerVerifyResponse(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('results',))

    @property
    def results(self):
        return _objects(self.raw, "results", PlayerVerifyResult)


class BuildVerifyResponse(JsonDoc):
    def __init__(self, raw):
        super().__init__(raw, ('results',))

    @property
    def results(self):
        return _objects(self.raw, "results", BuildVerifyResult)


class StudioResult:
    def __init__(self, apps, total):
        self.apps = apps
        self.total = total
        self.sha = None
