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

"""Local rate-limit gate and the latest coalesce ticket.

The gate is off until ``rate_limit`` is set. ``True`` uses the published budget
and waits. A dict overrides any number. ``ticket_status`` is how a caller sees
a ticket without reading HTTP 202.
"""

import re
from time import time

from ludodb.errors import LudoDbRateLimitError, LudoDbValidationError
from ludodb.limits import LIMITS
from ludodb.vocab import OnLimit, TicketState

_BURST_MS = 10_000
_MINUTE_MS = 60_000
_HOUR_MS = 3_600_000
_APPS = re.compile(r"/apps/(\d+)")
_IDLE = {
    "ticketed": False,
    "ticket": None,
    "poll": None,
    "operation": None,
    "waiting_ms": 0,
    "polls": 0,
    "state": TicketState.IDLE,
}


def resolve_rate_limit(value):
    """``None`` and ``False`` leave the gate off. ``True`` waits on the published budget."""
    if value is None or value is False:
        return _disabled()
    if value is True:
        source = {}
    elif isinstance(value, dict):
        source = value
    else:
        raise LudoDbValidationError("rate_limit must be True, False, or a dict")
    enabled = source.get("enabled", True)
    if not isinstance(enabled, bool):
        raise LudoDbValidationError("rate_limit enabled must be a boolean")
    return {
        "enabled": enabled,
        "requests_per_minute": _count(
            source.get("requests_per_minute"), LIMITS["requests_per_minute"], "requests_per_minute"
        ),
        "burst_per_10_seconds": _count(
            source.get("burst_per_10_seconds"), LIMITS["burst_per_10_seconds"], "burst_per_10_seconds"
        ),
        "distinct_titles_per_hour": _count(
            source.get("distinct_titles_per_hour"),
            LIMITS["distinct_titles_per_hour"],
            "distinct_titles_per_hour",
        ),
        "cooldown_seconds": _count(source.get("cooldown_seconds"), LIMITS["cooldown_seconds"], "cooldown_seconds"),
        "on_limit": _mode(source.get("on_limit", OnLimit.WAIT)),
    }


def _disabled():
    return {
        "enabled": False,
        "requests_per_minute": LIMITS["requests_per_minute"],
        "burst_per_10_seconds": LIMITS["burst_per_10_seconds"],
        "distinct_titles_per_hour": LIMITS["distinct_titles_per_hour"],
        "cooldown_seconds": LIMITS["cooldown_seconds"],
        "on_limit": OnLimit.WAIT,
    }


def _count(value, fallback, label):
    number = fallback if value is None else value
    if isinstance(number, bool) or not isinstance(number, int) or number < 0 or number > 1_000_000:
        raise LudoDbValidationError(f"{label} must be an integer from 0 to 1000000")
    return number


def _mode(value):
    if isinstance(value, OnLimit):
        return value
    raise LudoDbValidationError("on_limit must be OnLimit.WAIT or OnLimit.THROW")


def title_ids(path, query):
    """App ids named by ``/apps/{id}`` or by the ``ids`` and ``appid`` query fields."""
    found = []
    match = _APPS.search(path or "")
    if match:
        found.append(int(match.group(1)))
    if query:
        raw = query.get("ids")
        if isinstance(raw, str):
            for part in raw.split(","):
                if part.isdigit():
                    found.append(int(part))
        appid = query.get("appid")
        if isinstance(appid, int) and not isinstance(appid, bool) and appid >= 0:
            found.append(appid)
    unique = []
    for item in found:
        if item not in unique:
            unique.append(item)
    return unique


class Pace:
    """Waits, or refuses, before a call would pass the configured budget."""

    def __init__(self, config, now=None, sleep=None):
        self.config = config
        self._now = (lambda: time() * 1000) if now is None else now
        self._sleep = sleep
        self._stamps = []
        self._titles = {}
        self._cool_until = 0
        self._offset = 0

    def clock(self):
        """Milliseconds on the gate clock."""
        return self._now() + self._offset

    def sleep_ms(self, ms):
        """Sleeps and advances the clock when ``sleep`` does not."""
        start = self.clock()
        self._sleep(ms / 1000)
        moved = self.clock() - start
        if moved < ms:
            self._offset += ms - moved

    def before(self, path, query):
        """Blocks until this call fits. A disabled gate returns immediately."""
        if not self.config["enabled"]:
            return
        ids = title_ids(path, query)
        while True:
            wait = self._delay(ids)
            if wait < 0:
                raise LudoDbRateLimitError("This call names more titles than distinct_titles_per_hour.", path)
            if wait == 0:
                self._mark(ids)
                return
            if self.config["on_limit"] is OnLimit.THROW:
                raise LudoDbRateLimitError(f"Local rate limit. Retry in {wait} ms.", path)
            self.sleep_ms(wait)

    def after(self, status):
        """Starts the cooldown when the server answers 429."""
        if not self.config["enabled"]:
            return
        if status == 429 and self.config["cooldown_seconds"] > 0:
            self._cool_until = self.clock() + self.config["cooldown_seconds"] * 1000

    def status(self):
        """How full the local windows are."""
        if self.config["enabled"]:
            self._prune(self.clock())
        now = self.clock()
        return {
            "enabled": self.config["enabled"],
            "requests_in_last_minute": len(self._stamps) if self.config["enabled"] else 0,
            "requests_in_last_10_seconds": self._in_burst(now) if self.config["enabled"] else 0,
            "distinct_titles_in_last_hour": len(self._titles) if self.config["enabled"] else 0,
            "cooldown_remaining_ms": max(0, self._cool_until - now) if self.config["enabled"] else 0,
            "requests_per_minute": self.config["requests_per_minute"],
            "burst_per_10_seconds": self.config["burst_per_10_seconds"],
            "distinct_titles_per_hour": self.config["distinct_titles_per_hour"],
            "cooldown_seconds": self.config["cooldown_seconds"],
            "on_limit": self.config["on_limit"],
        }

    def _delay(self, ids):
        now = self.clock()
        self._prune(now)
        wait = max(0, self._cool_until - now)
        wait = max(wait, self._window_wait(now, self.config["burst_per_10_seconds"], _BURST_MS))
        wait = max(wait, self._window_wait(now, self.config["requests_per_minute"], _MINUTE_MS))
        titles = self._title_wait(now, ids)
        if titles < 0:
            return titles
        return max(wait, titles)

    def _window_wait(self, now, limit, span):
        if limit <= 0:
            return 0
        start = now - span
        count = 0
        oldest = None
        for ts in self._stamps:
            if ts > start:
                count += 1
                if oldest is None or ts < oldest:
                    oldest = ts
        if count < limit:
            return 0
        return oldest + span - now

    def _in_burst(self, now):
        start = now - _BURST_MS
        return sum(1 for ts in self._stamps if ts > start)

    def _title_wait(self, now, ids):
        if self.config["distinct_titles_per_hour"] <= 0 or not ids:
            return 0
        fresh = [item for item in ids if item not in self._titles]
        if not fresh:
            return 0
        if len(fresh) > self.config["distinct_titles_per_hour"]:
            return -1
        if len(self._titles) + len(fresh) <= self.config["distinct_titles_per_hour"]:
            return 0
        overflow = len(self._titles) + len(fresh) - self.config["distinct_titles_per_hour"]
        oldest = sorted(self._titles.values())
        return oldest[overflow - 1] + _HOUR_MS - now

    def _mark(self, ids):
        now = self.clock()
        self._stamps.append(now)
        for item in ids:
            self._titles[item] = now

    def _prune(self, now):
        self._stamps = [ts for ts in self._stamps if now - ts < _MINUTE_MS]
        expired = [item for item, ts in self._titles.items() if now - ts >= _HOUR_MS]
        for item in expired:
            del self._titles[item]


class TicketBook:
    """Latest coalesce ticket on one client."""

    def __init__(self, clock):
        self._clock = clock
        self._snap = dict(_IDLE)
        self._started = 0

    def begin(self, operation):
        """Clears the previous ticket at the start of a call."""
        self._snap = dict(_IDLE)
        self._snap["operation"] = operation
        self._started = 0

    def wait(self, ticket, poll):
        """The client will poll this ticket."""
        self._started = self._clock()
        self._snap.update(ticketed=True, ticket=ticket, poll=poll, waiting_ms=0, polls=0, state=TicketState.WAITING)

    def hand(self, ticket, poll):
        """The caller has the ticket. The client will not poll it."""
        self._snap.update(ticketed=True, ticket=ticket, poll=poll, waiting_ms=0, polls=0, state=TicketState.OPEN)

    def polled(self):
        """One poll was sent."""
        self._snap["polls"] += 1
        self._snap["waiting_ms"] = self._elapsed()

    def ready(self):
        """The polled body is ready."""
        self._snap["state"] = TicketState.READY
        self._snap["waiting_ms"] = self._elapsed()

    def open(self):
        """Polling stopped. The ticket is still the one to check."""
        self._snap["state"] = TicketState.OPEN
        self._snap["waiting_ms"] = self._elapsed()

    def status(self):
        """Snapshot. While waiting, ``waiting_ms`` is the time so far."""
        if self._snap["state"] is TicketState.WAITING:
            snap = dict(self._snap)
            snap["waiting_ms"] = self._elapsed()
            return snap
        return dict(self._snap)

    def _elapsed(self):
        return max(0, self._clock() - self._started)
