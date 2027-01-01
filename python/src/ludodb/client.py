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

"""Client for the LudoDB public API.

No API key. Do not send more than 120 requests a minute, 20 of those in any 10 seconds,
or 120 distinct titles an hour. A 429 refuses further requests for 10 seconds.

Not affiliated with, sponsored by, or endorsed by Valve Corporation.
"""

import json
from time import sleep as default_sleep

from ludodb.errors import LudoDbValidationError
from ludodb.gate import Pace, TicketBook, resolve_rate_limit
from ludodb.http import (
    busy_error,
    http_error,
    is_pending,
    parse_json,
    read_ticket,
    urllib_transport,
)
from ludodb.limits import DEFAULT_BASE_URL, DISCLAIMER
from ludodb.models import (
    AppCard,
    BuildRow,
    BuildVerifyResponse,
    CatalogCcu,
    ChartDealRow,
    CoalescePending,
    Deal,
    DocList,
    FingerprintRow,
    Forecast,
    Health,
    Heatmap,
    LookupRow,
    MoverRow,
    NewReleaseRow,
    NewsItem,
    PlayerSeries,
    PlayerSnapshot,
    PlayerVerifyResponse,
    Policy,
    PriceHistory,
    Pulse,
    Rank,
    RegionalPrice,
    RegionSku,
    Reviews,
    SaleEvent,
    StudioResult,
    TagChart,
    TrackedChart,
    UpcomingRow,
    UpdateRow,
)
from ludodb.operations import operation
from ludodb.samples import normalize_build_items, normalize_player_items
from ludodb.validate import (
    build_query,
    content_sha,
    fill_path,
    flag,
    header_int,
    normalize_base,
    normalize_ids,
    optional_country,
    optional_days,
    optional_horizon,
    optional_kind,
    optional_language,
    optional_query,
    optional_scope,
    optional_window,
    require_app_id,
    require_name,
    require_ticket,
    token,
)
from ludodb.version import VERSION
from ludodb.vocab import TicketState

_USER_AGENT = f"ludodb-sdk-python/{VERSION} (+https://www.ludodb.com/api)"


class LudoDb:
    """Calls ``https://api.ludodb.com`` unless ``base_url`` is set.

    ``rate_limit=True`` waits inside the published budget. ``follow_coalesce=True``
    polls a busy ticket for you. ``ticket_status()`` reports the ticket and the wait.
    """

    disclaimer = DISCLAIMER

    def __init__(
        self,
        base_url=None,
        user_agent=None,
        transport=None,
        follow_coalesce=False,
        coalesce_interval_s=0.25,
        coalesce_attempts=8,
        sleep=None,
        rate_limit=None,
        now=None,
    ):
        """Open a client.

        ``rate_limit`` is ``True`` (published limits, wait), ``False`` (send immediately),
        or a dict of ``requests_per_minute``, ``burst_per_10_seconds``,
        ``distinct_titles_per_hour``, ``cooldown_seconds``, and ``on_limit``
        (``OnLimit.WAIT`` or ``OnLimit.THROW``). ``now`` is a millisecond clock used by tests.
        """
        self.base_url = normalize_base(DEFAULT_BASE_URL if base_url is None else base_url)
        self.sha = None
        self._user_agent = _resolve_user_agent(user_agent)
        self._transport = urllib_transport if transport is None else transport
        self._follow = bool(follow_coalesce)
        if (
            isinstance(coalesce_interval_s, bool)
            or not isinstance(coalesce_interval_s, (int, float))
            or coalesce_interval_s < 0
            or coalesce_interval_s != coalesce_interval_s
            or coalesce_interval_s == float("inf")
        ):
            raise LudoDbValidationError("coalesce_interval_s must be a finite number >= 0")
        self._interval = coalesce_interval_s
        if (
            isinstance(coalesce_attempts, bool)
            or not isinstance(coalesce_attempts, int)
            or not 1 <= coalesce_attempts <= 100
        ):
            raise LudoDbValidationError("coalesce_attempts must be an integer from 1 to 100")
        self._attempts = coalesce_attempts
        self._sleep = default_sleep if sleep is None else sleep
        if now is not None and not callable(now):
            raise LudoDbValidationError("now must be a callable")
        self._pace = Pace(resolve_rate_limit(rate_limit), now, self._sleep)
        self._tickets = TicketBook(self._pace.clock)

    def ticket_status(self):
        """Whether the latest call was ticketed, the ticket, and how long it has waited.

        This is the latest call on this client.

        Example: ``status = db.ticket_status()``.
        """
        return self._tickets.status()

    def rate_limit_status(self):
        """How full the local rate-limit windows are.

        Example: ``budget = db.rate_limit_status()``.
        """
        return self._pace.status()

    def health(self):
        """Service health.

        Example: ``db.health()``.
        """
        return self._stamp(Health(self._json("health")))

    def pulse(self):
        """Homepage rails. Each key is a list of app cards.

        Example: ``db.pulse()``.
        """
        return self._stamp(Pulse(self._json("pulse")))

    def catalog(self, cc=None):
        """Full sampled catalog. ``cc`` is a :class:`~ludodb.country.Country`, such as ``Country.US``.

        Example: ``db.catalog(cc=Country.US)``.
        """
        return self._stamp(DocList(self._json("catalog", query={"cc": optional_country(cc)}), AppCard))

    def catalog_lite(self, cc=None):
        """Slim catalog cards for list pages.

        Example: ``db.catalog_lite(cc=Country.US)``.
        """
        return self._stamp(DocList(self._json("catalog_lite", query={"cc": optional_country(cc)}), AppCard))

    def catalog_ccu(self, from_=None, to=None):
        """Summed in-game count over time. ``from_`` and ``to`` are a pair.

        A string is ``YYYY-MM-DD`` or unix seconds. An int is unix seconds.
        A ``date`` is sent as ``YYYY-MM-DD``. A ``datetime`` is sent as unix seconds.

        Example: ``db.catalog_ccu(from_=date(2026, 9, 1), to=date(2026, 9, 7))``.
        """
        return self._stamp(CatalogCcu(self._json("catalog_ccu", query=optional_window(from_, to))))

    def studio(self, name, cc=None):
        """Titles for one developer or publisher. ``total`` is ``X-Studio-Total``.

        Example: ``db.studio(Studios.MUSICAL_PIG, cc=Country.US)``.
        """
        data, headers = self._call_json("studio", query={"name": require_name(name), "cc": optional_country(cc)})
        return self._stamp(StudioResult(DocList(data, AppCard), header_int(headers, "x-studio-total")))

    def charts_players(self):
        """Most played (top 100).

        Example: ``db.charts_players()``.
        """
        return self._stamp(DocList(self._json("charts_players"), AppCard))

    def charts_gems(self):
        """Hidden gems filter.

        Example: ``db.charts_gems()``.
        """
        return self._stamp(DocList(self._json("charts_gems"), AppCard))

    def charts_lookups(self):
        """Most opened titles. Query text and IPs are not stored.

        Example: ``db.charts_lookups()``.
        """
        return self._stamp(DocList(self._json("charts_lookups"), LookupRow))

    def charts_searches(self):
        """Titles that appeared in search. The search string is not stored.

        Example: ``db.charts_searches()``.
        """
        return self._stamp(DocList(self._json("charts_searches"), LookupRow))

    def charts_movers(self):
        """Unusual in-game counts versus that title's typical hour of week.

        Example: ``db.charts_movers()``.
        """
        return self._stamp(DocList(self._json("charts_movers"), MoverRow))

    def charts_new(self, days=None):
        """Released titles. ``days`` is a :class:`Lookback` member.

        Example: ``db.charts_new(days=Lookback.DAYS_90)``.
        """
        return self._stamp(DocList(self._json("charts_new", query={"days": optional_days(days)}), NewReleaseRow))

    def charts_deals(self, cc=None):
        """Current chart discounts for a region.

        Example: ``db.charts_deals(cc=Country.US)``.
        """
        return self._stamp(DocList(self._json("charts_deals", query={"cc": optional_country(cc)}), ChartDealRow))

    def charts_upcoming(self):
        """Upcoming releases.

        Example: ``db.charts_upcoming()``.
        """
        return self._stamp(DocList(self._json("charts_upcoming"), UpcomingRow))

    def charts_tracked(self):
        """Player-poll bands and the tracked in-game ladder.

        Example: ``db.charts_tracked()``.
        """
        return self._stamp(TrackedChart(self._json("charts_tracked")))

    def charts_tags(self, scope=None, type_=None):
        """Tag breakdown. :class:`TagScope` and :class:`TagKind` are the documented filters.

        Example: ``db.charts_tags(scope=TagScope.CATALOG, type_=TagKind.USER)``.
        """
        return self._stamp(
            TagChart(
                self._json(
                    "charts_tags",
                    query={"scope": optional_scope(scope), "type": optional_kind(type_)},
                )
            )
        )

    def scene_heatmap(self, tag=None, studio=None, appid=None):
        """Daily mean concurrent players for the last 12 months.

        When more than one filter is set, the server says appid wins over tag and studio.

        Example: ``db.scene_heatmap(studio=Studios.VALVE)``.
        """
        return self._stamp(Heatmap(self._json(
            "scene_heatmap",
            query={
                "tag": token(tag),
                "studio": token(studio),
                "appid": None if appid is None else require_app_id(appid, "appid"),
            },
        )))

    def sales(self):
        """Sale calendar.

        Example: ``db.sales()``.
        """
        return self._stamp(DocList(self._json("sales"), SaleEvent))

    def deals(self, cc=None):
        """Current discounts for a region.

        Example: ``db.deals(cc=Country.US)``.
        """
        return self._stamp(DocList(self._json("deals", query={"cc": optional_country(cc)}), Deal))

    def updates(self):
        """Recent depot build IDs.

        Example: ``db.updates()``.
        """
        return self._stamp(DocList(self._json("updates"), UpdateRow))

    def policy(self):
        """No-edit statement.

        Example: ``db.policy()``.
        """
        return self._stamp(Policy(self._json("policy")))

    def search_apps(self, q=None, local=None):
        """Title search. ``q`` is at most 80 characters. ``local`` skips the store fallback.

        Example: ``db.search_apps(q="counter", local=True)``.
        """
        return self._stamp(
            DocList(
                self._json("search_apps", query={"q": optional_query(q), "local": flag(local)}),
                AppCard,
            )
        )

    def app(self, app_id, cc=None):
        """App card. ``cc`` adds regional price fields.

        Example: ``db.app(730, cc=Country.US)``.
        """
        return self._stamp(
            AppCard(
                self._json(
                    "app",
                    path={"id": require_app_id(app_id)},
                    query={"cc": optional_country(cc)},
                )
            )
        )

    def apps_players(self, ids):
        """Current players for 1 to 20 titles.

        Example: ``db.apps_players([730, 570])``.
        """
        return self._stamp(DocList(self._json("apps_players", query={"ids": normalize_ids(ids)}), PlayerSnapshot))

    def similar_apps(self, app_id):
        """Same tags, similar review volume.

        Example: ``db.similar_apps(730)``.
        """
        return self._stamp(DocList(self._json("similar_apps", path={"id": require_app_id(app_id)}), AppCard))

    def players(self, app_id, lite=None, from_=None, to=None):
        """Player series. ``lite`` asks for the short shape.

        Example: ``db.players(730, lite=True, from_=date(2026, 9, 1), to=date(2026, 9, 7))``.
        """
        query = {"lite": flag(lite)}
        query.update(optional_window(from_, to))
        return self._stamp(PlayerSeries(self._json("players", path={"id": require_app_id(app_id)}, query=query)))

    def rank(self, app_id):
        """CCU rank and the chart update timer.

        Example: ``db.rank(730)``.
        """
        return self._stamp(Rank(self._json("rank", path={"id": require_app_id(app_id)})))

    def forecast(self, app_id, horizon=None):
        """Player estimates. ``horizon`` is a :class:`Horizon` member.

        Example: ``db.forecast(730, horizon=Horizon.DAYS_7)``.
        """
        return self._stamp(Forecast(self._json(
            "forecast",
            path={"id": require_app_id(app_id)},
            query={"horizon": optional_horizon(horizon)},
        )))

    def prices(self, app_id):
        """Regional prices.

        Example: ``db.prices(730)``.
        """
        return self._stamp(DocList(self._json("prices", path={"id": require_app_id(app_id)}), RegionalPrice))

    def price_history(self, app_id, cc=None, from_=None, to=None):
        """Price history and historical low.

        Example: ``db.price_history(730, cc=Country.US, from_=date(2026, 9, 1), to=date(2026, 9, 7))``.
        """
        query = {"cc": optional_country(cc)}
        query.update(optional_window(from_, to))
        return self._stamp(PriceHistory(self._json("price_history", path={"id": require_app_id(app_id)}, query=query)))

    def builds(self, app_id, from_=None, to=None):
        """Depot build history.

        Example: ``db.builds(730, from_=date(2026, 9, 1), to=date(2026, 9, 7))``.
        """
        return self._stamp(DocList(
            self._json("builds", path={"id": require_app_id(app_id)}, query=optional_window(from_, to)),
            BuildRow,
        ))

    def news(self, app_id):
        """Public Steam news.

        Example: ``db.news(730)``.
        """
        return self._stamp(DocList(self._json("news", path={"id": require_app_id(app_id)}), NewsItem))

    def reviews(self, app_id, lang=None):
        """Review summary. ``lang`` is a :class:`~ludodb.language.Language`. ``Language.EN`` is sent as ``english``.

        Example: ``db.reviews(730, lang=Language.EN)``.
        """
        return self._stamp(Reviews(
            self._json("reviews", path={"id": require_app_id(app_id)}, query={"lang": optional_language(lang)})
        ))

    def regions(self, app_id):
        """Region-locked SKUs.

        Example: ``db.regions(730)``.
        """
        return self._stamp(DocList(self._json("regions", path={"id": require_app_id(app_id)}), RegionSku))

    def export_apps_csv(self):
        """CSV dump. A 5-minute snapshot, not JSON.

        Example: ``db.export_apps_csv()``.
        """
        return self._text("export_apps_csv")

    def export_studios_csv(self):
        """Studio names and title counts.

        Example: ``db.export_studios_csv()``.
        """
        return self._text("export_studios_csv")

    def coalesce(self, ticket):
        """Poll a busy-request ticket once. This method does not loop.

        Prefer ``follow_coalesce=True`` so the ticket stays inside the client,
        then read ``ticket_status()``.

        Example: ``db.coalesce(status["ticket"])``.
        """
        return self._stamp(CoalescePending(self._json("coalesce", path={"ticket": require_ticket(ticket)})))

    def integrity(self, app_id, from_=None, to=None):
        """Fingerprints for one title. Omit both ends for the last 7 days.

        Example: ``db.integrity(730, from_=date(2026, 9, 1), to=date(2026, 9, 7))``.
        """
        return self._stamp(DocList(
            self._json("integrity", path={"id": require_app_id(app_id)}, query=optional_window(from_, to)),
            FingerprintRow,
        ))

    def integrity_for_players(self, app_id, players):
        """Fingerprints for one player count.

        Example: ``db.integrity_for_players(730, 1000)``.
        """
        return self._stamp(DocList(self._json(
            "integrity_for_players",
            path={"id": require_app_id(app_id), "players": require_app_id(players, "players")},
        ), FingerprintRow))

    def verify_integrity(self, items):
        """Check ``PlayerSample`` values. At most 100.

        Example: ``db.verify_integrity([PlayerSample.fingerprint(fp), PlayerSample.of(730, 1000, sampled)])``.
        """
        return self._stamp(
            PlayerVerifyResponse(
                self._json("verify_integrity", body={"items": normalize_player_items(items)})
            )
        )

    def verify_builds(self, items):
        """Check ``BuildSample`` values. At most 100. Not the player-sample call.

        Example::

            db.verify_builds(
                [
                    BuildSample.fingerprint(fp),
                    BuildSample.of(730, 731, "public", 1, fp, sampled),
                ]
            )
        """
        return self._stamp(
            BuildVerifyResponse(
                self._json("verify_builds", body={"items": normalize_build_items(items)})
            )
        )

    def fingerprints_csv(self, app_id, from_=None, to=None):
        """CSV of fingerprints for the player series this API returns.

        Example: ``db.fingerprints_csv(730, from_=date(2026, 9, 1), to=date(2026, 9, 7))``.
        """
        return self._text(
            "fingerprints_csv",
            path={"id": require_app_id(app_id)},
            query=optional_window(from_, to),
        )

    def build_fingerprints_csv(self, app_id, from_=None, to=None):
        """CSV of fingerprints for the build history this API returns.

        Example: ``db.build_fingerprints_csv(730, from_=date(2026, 9, 1), to=date(2026, 9, 7))``.
        """
        return self._text(
            "build_fingerprints_csv",
            path={"id": require_app_id(app_id)},
            query=optional_window(from_, to),
        )

    def _json(self, name, path=None, query=None, body=None):
        data, _headers = self._call_json(name, path, query, body)
        return data

    def _stamp(self, value):
        value.sha = self.sha
        return value

    def _call_json(self, name, path=None, query=None, body=None):
        spec = operation(name)
        rendered = fill_path(spec["path"], {} if path is None else path)
        status, headers, text = self._terminal(spec["method"], rendered, query, body, spec.get("csv"), name)
        if status == 202:
            raise busy_error(status, text, rendered)
        if status < 200 or status >= 300:
            raise http_error(status, text, rendered)
        self.sha = content_sha(headers)
        return parse_json(text, status, rendered), headers

    def _text(self, name, path=None, query=None, body=None):
        spec = operation(name)
        rendered = fill_path(spec["path"], {} if path is None else path)
        status, headers, text = self._terminal(spec["method"], rendered, query, body, True, name)
        if status == 202:
            raise busy_error(status, text, rendered)
        if status < 200 or status >= 300:
            raise http_error(status, text, rendered)
        self.sha = content_sha(headers)
        return text

    def _terminal(self, method, path, query, body, csv, name):
        self._tickets.begin(name)
        status, headers, text = self._request(method, path, query, body, csv)
        if status == 202 and self._follow:
            ticket, poll = read_ticket(text)
            if not ticket:
                raise busy_error(status, text, path)
            self._tickets.wait(ticket, poll)
            return self._poll(ticket)
        if status == 202:
            ticket, poll = read_ticket(text)
            if ticket:
                self._tickets.hand(ticket, poll)
        return status, headers, text

    def _poll(self, ticket):
        path = f"/api/v1/coalesce/{require_ticket(ticket)}"
        last = None
        try:
            for attempt in range(1, self._attempts + 1):
                if attempt > 1:
                    self._pace.sleep_ms(self._interval * 1000)
                self._tickets.polled()
                status, headers, text = self._request("GET", path, None, None, False)
                last = (status, headers, text)
                if status == 202 or is_pending(status, text):
                    continue
                if status < 200 or status >= 300:
                    self._tickets.open()
                    raise http_error(status, text, path)
                self._tickets.ready()
                return status, headers, text
            status, headers, text = last
            self._tickets.open()
            raise busy_error(status, text, path)
        except Exception:
            if self._tickets.status()["state"] is TicketState.WAITING:
                self._tickets.open()
            raise

    def _request(self, method, path, query, body, csv):
        self._pace.before(path, query)
        headers = {"accept": "text/csv, application/json" if csv else "application/json"}
        if self._user_agent:
            headers["user-agent"] = self._user_agent
        payload = None
        if body is not None:
            headers["content-type"] = "application/json"
            payload = json.dumps(body, separators=(",", ":"))
        url = f"{self.base_url}{path}{build_query({} if query is None else query)}"
        status, headers, text = self._transport(method, url, headers, payload)
        self._pace.after(status)
        return status, headers, text


def _resolve_user_agent(value):
    if value is False:
        return None
    if value is None:
        return _USER_AGENT
    if not isinstance(value, str):
        raise LudoDbValidationError("user_agent must be a string or False")
    trimmed = value.strip()
    if not trimmed:
        raise LudoDbValidationError("user_agent is empty")
    return trimmed
