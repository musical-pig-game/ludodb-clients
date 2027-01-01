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

import pytest

from ludodb import LudoDb, LudoDbBusyError, LudoDbError, LudoDbRateLimitError, LudoDbValidationError, Studios
from ludodb.gate import title_ids
from ludodb.vocab import OnLimit, TicketState


def _ok():
    return 200, {}, '{"ok": true}'


def _clock():
    state = {"time": 0, "slept": []}

    def now():
        return state["time"]

    def sleep(seconds):
        state["slept"].append(seconds)

    def advance(seconds):
        state["slept"].append(seconds)
        state["time"] += seconds * 1000

    return state, now, sleep, advance


def test_rate_limit_settings():
    with pytest.raises(LudoDbValidationError, match="rate_limit must"):
        LudoDb(rate_limit="yes")
    with pytest.raises(LudoDbValidationError, match="enabled"):
        LudoDb(rate_limit={"enabled": "yes"})
    with pytest.raises(LudoDbValidationError, match="requests_per_minute"):
        LudoDb(rate_limit={"requests_per_minute": 1.5})
    with pytest.raises(LudoDbValidationError, match="burst_per_10_seconds"):
        LudoDb(rate_limit={"burst_per_10_seconds": True})
    with pytest.raises(LudoDbValidationError, match="distinct_titles_per_hour"):
        LudoDb(rate_limit={"distinct_titles_per_hour": -1})
    with pytest.raises(LudoDbValidationError, match="cooldown_seconds"):
        LudoDb(rate_limit={"cooldown_seconds": 1_000_001})
    with pytest.raises(LudoDbValidationError, match="on_limit"):
        LudoDb(rate_limit={"on_limit": "later"})
    with pytest.raises(LudoDbValidationError, match="on_limit"):
        LudoDb(rate_limit={"on_limit": None})
    with pytest.raises(LudoDbValidationError, match="now"):
        LudoDb(now=1)
    assert LudoDb(transport=lambda *args: _ok(), rate_limit=False).rate_limit_status()["enabled"] is False
    assert LudoDb().ticket_status()["state"] is TicketState.IDLE


def test_waits_for_burst_and_cooldown():
    state, now, sleep, _advance = _clock()
    calls = []

    def transport(method, url, headers, body):
        calls.append(url)
        if len(calls) == 1:
            return 429, {}, '{"error": "slow_down"}'
        return _ok()

    client = LudoDb(
        transport=transport,
        rate_limit={"burst_per_10_seconds": 1, "requests_per_minute": 100, "cooldown_seconds": 10},
        sleep=sleep,
        now=now,
    )
    assert client.ticket_status() == {
        "ticketed": False,
        "ticket": None,
        "poll": None,
        "operation": None,
        "waiting_ms": 0,
        "polls": 0,
        "state": TicketState.IDLE,
    }
    with pytest.raises(LudoDbRateLimitError):
        client.health()
    assert client.rate_limit_status()["cooldown_remaining_ms"] == 10_000
    assert client.rate_limit_status()["requests_in_last_minute"] == 1
    assert client.health().raw == {"ok": True}
    assert state["slept"] == [10]
    snap = client.rate_limit_status()
    assert snap["requests_in_last_minute"] == 2
    assert snap["requests_in_last_10_seconds"] == 1
    assert client.ticket_status()["operation"] == "health"
    assert client.ticket_status()["ticketed"] is False


def test_throw_and_real_clock_move():
    state, now, _sleep, advance = _clock()
    client = LudoDb(
        transport=lambda *args: _ok(),
        rate_limit={"burst_per_10_seconds": 2, "requests_per_minute": 2, "on_limit": OnLimit.THROW},
        sleep=advance,
        now=now,
    )
    client.pulse()
    client.policy()
    with pytest.raises(LudoDbRateLimitError, match="Retry"):
        client.sales()
    assert state["slept"] == []
    assert client.rate_limit_status()["requests_in_last_minute"] == 2
    waiting = LudoDb(transport=lambda *args: _ok(), rate_limit=True, sleep=advance, now=now)
    status = waiting.rate_limit_status()
    assert status["enabled"] is True
    assert status["requests_per_minute"] == 120
    assert status["burst_per_10_seconds"] == 20
    assert status["on_limit"] is OnLimit.WAIT
    waiting.health()
    paced = LudoDb(
        transport=lambda *args: _ok(),
        rate_limit={"burst_per_10_seconds": 1, "requests_per_minute": 0, "distinct_titles_per_hour": 0},
        sleep=advance,
        now=now,
    )
    paced.health()
    paced.health()
    assert state["slept"] == [10]


def test_distinct_titles_and_zero_windows():
    state, now, sleep, _advance = _clock()
    urls = []

    def transport(method, url, headers, body):
        urls.append(url)
        return _ok()

    client = LudoDb(
        transport=transport,
        rate_limit={"burst_per_10_seconds": 0, "requests_per_minute": 0, "distinct_titles_per_hour": 1},
        sleep=sleep,
        now=now,
    )
    client.app(730)
    client.app(730)
    assert state["slept"] == []
    assert client.rate_limit_status()["distinct_titles_in_last_hour"] == 1
    client.app(570)
    assert state["slept"] == [3_600]
    assert client.rate_limit_status()["distinct_titles_in_last_hour"] == 1
    with pytest.raises(LudoDbRateLimitError, match="distinct_titles_per_hour"):
        client.apps_players([1, 2])
    assert not any("/apps/players" in url for url in urls)
    client.scene_heatmap(appid=730)
    open_gate = LudoDb(
        transport=lambda *args: _ok(),
        rate_limit={
            "enabled": True,
            "burst_per_10_seconds": 0,
            "requests_per_minute": 1,
            "distinct_titles_per_hour": 0,
            "cooldown_seconds": 0,
            "on_limit": OnLimit.WAIT,
        },
        sleep=sleep,
        now=now,
    )
    open_gate.health()
    open_gate.health()
    assert state["slept"][-1] == 60


def test_zero_cooldown_does_not_pause():
    state, now, sleep, _advance = _clock()
    client = LudoDb(
        transport=lambda *args: (429, {}, ""),
        rate_limit={
            "burst_per_10_seconds": 0,
            "requests_per_minute": 0,
            "cooldown_seconds": 0,
            "on_limit": OnLimit.THROW,
        },
        sleep=sleep,
        now=now,
    )
    with pytest.raises(LudoDbRateLimitError):
        client.health()
    with pytest.raises(LudoDbRateLimitError):
        client.health()
    assert state["slept"] == []
    assert client.rate_limit_status()["cooldown_remaining_ms"] == 0


def test_title_ids():
    assert title_ids("/api/v1/health", None) == []
    assert title_ids("/api/v1/apps/730", {"cc": "us"}) == [730]
    assert title_ids("/api/v1/apps/players", {"ids": "730,nope,570"}) == [730, 570]
    assert title_ids("/api/v1/scene/heatmap", {"appid": 730}) == [730]
    assert title_ids("/api/v1/scene/heatmap", {"appid": True}) == []
    assert title_ids("/api/v1/scene/heatmap", {"appid": -1}) == []
    assert title_ids("/api/v1/apps/730", {"ids": "730"}) == [730]
    assert title_ids("", {}) == []


def test_ticket_without_follow():
    client = LudoDb(
        transport=lambda *args: (202, {}, '{"ticket": "abc", "poll": "/api/v1/coalesce/abc"}'),
        sleep=lambda _seconds: None,
    )
    with pytest.raises(LudoDbBusyError):
        client.studio(Studios.VALVE)
    assert client.ticket_status() == {
        "ticketed": True,
        "ticket": "abc",
        "poll": "/api/v1/coalesce/abc",
        "operation": "studio",
        "waiting_ms": 0,
        "polls": 0,
        "state": TicketState.OPEN,
    }
    blank = LudoDb(transport=lambda *args: (202, {}, '{"ticket": "../x"}'))
    with pytest.raises(LudoDbBusyError):
        blank.health()
    assert blank.ticket_status()["ticketed"] is False


def test_follow_reports_wait():
    state, now, sleep, _advance = _clock()
    script = [
        (202, {}, '{"ticket": "ticket_1"}'),
        (200, {}, '{"status": "pending", "ticket": "ticket_1"}'),
        (200, {}, '{"ok": true}'),
    ]
    seen = {}

    def transport(method, url, headers, body):
        if "coalesce" in url:
            seen["state"] = client.ticket_status()["state"]
            assert client.ticket_status()["polls"] > 0
        return script.pop(0)

    client = LudoDb(
        transport=transport,
        follow_coalesce=True,
        coalesce_attempts=3,
        coalesce_interval_s=0.04,
        sleep=sleep,
        now=now,
    )
    assert client.health().raw == {"ok": True}
    assert seen["state"] is TicketState.WAITING
    assert state["slept"] == [0.04]
    assert client.ticket_status() == {
        "ticketed": True,
        "ticket": "ticket_1",
        "poll": "/api/v1/coalesce/ticket_1",
        "operation": "health",
        "waiting_ms": 40,
        "polls": 2,
        "state": TicketState.READY,
    }


def test_poll_failure_keeps_the_ticket():
    state, now, sleep, _advance = _clock()
    failed = [
        (202, {}, '{"ticket": "only"}'),
        (200, {}, '{"status": "pending"}'),
    ]
    give_up = LudoDb(
        transport=lambda *args: failed.pop(0),
        follow_coalesce=True,
        coalesce_attempts=1,
        coalesce_interval_s=0.005,
        sleep=sleep,
        now=now,
    )
    with pytest.raises(LudoDbBusyError):
        give_up.policy()
    assert give_up.ticket_status()["state"] is TicketState.OPEN
    assert give_up.ticket_status()["ticket"] == "only"
    assert give_up.ticket_status()["polls"] == 1

    broken = [
        (202, {}, '{"ticket": "later"}'),
        (500, {}, '{"error": "not_found"}'),
    ]
    http = LudoDb(
        transport=lambda *args: broken.pop(0),
        follow_coalesce=True,
        coalesce_attempts=2,
        coalesce_interval_s=0,
        sleep=sleep,
        now=now,
    )
    with pytest.raises(LudoDbError):
        http.health()
    assert http.ticket_status()["ticket"] == "later"
    assert http.ticket_status()["state"] is TicketState.OPEN

    polls = {"n": 0}

    def boom(method, url, headers, body):
        polls["n"] += 1
        if polls["n"] == 1:
            return 202, {}, '{"ticket": "down"}'
        raise RuntimeError("socket")

    down = LudoDb(
        transport=boom,
        follow_coalesce=True,
        coalesce_attempts=2,
        coalesce_interval_s=0,
        sleep=lambda _seconds: None,
    )
    with pytest.raises(RuntimeError, match="socket"):
        down.updates()
    assert down.ticket_status()["ticket"] == "down"
    assert down.ticket_status()["state"] is TicketState.OPEN
