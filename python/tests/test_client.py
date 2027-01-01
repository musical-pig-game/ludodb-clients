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
import threading
from datetime import date, datetime, timezone
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

import pytest

from ludodb import (
    DISCLAIMER,
    LIMITS,
    TYPE_SOURCE,
    VERSION,
    Country,
    Language,
    LudoDb,
    LudoDbBusyError,
    LudoDbError,
    LudoDbRateLimitError,
    LudoDbValidationError,
    Studios,
    urllib_transport,
)
from ludodb.http import http_error, is_pending, parse_json, read_ticket
from ludodb.operations import operation
from ludodb.samples import (
    BuildSample,
    PlayerSample,
    normalize_build_items,
    normalize_player_items,
)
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
    require_ticket,
    token,
)
from ludodb.vocab import Horizon, Lookback, TagKind, TagScope


def test_public_constants():
    assert VERSION
    assert "not affiliated" in DISCLAIMER
    assert "Valve Corporation" in DISCLAIMER
    assert "Musical Pig LLC" in DISCLAIMER
    assert LudoDb.disclaimer == DISCLAIMER
    assert LIMITS["requests_per_minute"] == 120
    assert TYPE_SOURCE == "api-docs"


def test_apache_license_names_the_owner():
    root = Path(__file__).resolve().parents[2]
    notice = (root / "LICENSE").read_text(encoding="utf-8")
    assert "Apache License" in notice
    assert "Version 2.0, January 2004" in notice
    assert "http://www.apache.org/licenses/" in notice
    attribution = (root / "NOTICE").read_text(encoding="utf-8")
    assert attribution == "ludodb-sdk\nCopyright 2027 Musical Pig LLC\n"
    for rel in ("typescript", "python", "java", "csharp"):
        assert (root / rel / "LICENSE").read_bytes() == (root / "LICENSE").read_bytes()
        assert (root / rel / "NOTICE").read_text(encoding="utf-8") == attribution
    holder = "Copyright 2027 Musical Pig LLC"
    spdx = "SPDX-License-Identifier: Apache-2.0"
    grant = 'Licensed under the Apache License, Version 2.0 (the "License");'
    missing = []
    for folder in (root / "python", root / "scripts"):
        for path in folder.rglob("*.py"):
            if any(part in {"__pycache__", ".pytest_cache"} for part in path.parts):
                continue
            head = "\n".join(path.read_text(encoding="utf-8").splitlines()[:20])
            if holder not in head or spdx not in head or grant not in head:
                missing.append(str(path.relative_to(root)))
    assert missing == []


def test_validation_helpers():
    assert normalize_base("https://api.ludodb.com") == "https://api.ludodb.com"
    assert normalize_base("https://api.ludodb.com/") == "https://api.ludodb.com"
    assert normalize_base("https://api.ludodb.com/v1") == "https://api.ludodb.com/v1"
    assert normalize_base("http://localhost:9/prefix/?q=1#h") == "http://localhost:9/prefix"
    with pytest.raises(LudoDbValidationError):
        normalize_base("not a url")
    with pytest.raises(LudoDbValidationError):
        normalize_base("ftp://files.example")
    with pytest.raises(LudoDbValidationError):
        normalize_base("https://user:secret@api.ludodb.com")
    with pytest.raises(LudoDbValidationError):
        normalize_base("https://user@api.ludodb.com")
    with pytest.raises(LudoDbValidationError):
        normalize_base("https://:secret@api.ludodb.com")
    with pytest.raises(LudoDbValidationError):
        normalize_base("http://[")

    assert fill_path("/api/v1/health", {}) == "/api/v1/health"
    assert fill_path("/api/v1/apps/{id}", {"id": 730}) == "/api/v1/apps/730"
    assert fill_path("/x/{id}", {"id": "a b"}) == "/x/a%20b"
    with pytest.raises(LudoDbValidationError):
        fill_path("/x/{id}", {})
    with pytest.raises(LudoDbValidationError):
        fill_path("/x/{id}", {"id": None})
    assert build_query(None) == ""
    assert build_query({}) == ""
    assert build_query({"a": None, "b": "", "c": "Valve Corp"}) == "?c=Valve+Corp"
    assert build_query({"n": 0}) == "?n=0"

    assert token(None) is None
    assert token("  ") is None
    assert token(" us ") == "us"
    with pytest.raises(LudoDbValidationError):
        token(1)
    assert flag(None) is None
    assert flag(False) is None
    assert flag(True) == "1"
    with pytest.raises(LudoDbValidationError):
        flag("yes")
    assert optional_query(None) is None
    assert optional_query("  ") is None
    assert optional_query("a" * 80) == "a" * 80
    assert len(optional_query("🎮" * 80)) == 80
    with pytest.raises(LudoDbValidationError):
        optional_query("a" * 81)
    assert optional_days(None) is None
    assert optional_days(Lookback.DAYS_90) == "90"
    with pytest.raises(LudoDbValidationError):
        optional_days(8)
    assert optional_horizon(None) is None
    assert optional_horizon(Horizon.DAYS_7) == "7d"
    with pytest.raises(LudoDbValidationError):
        optional_horizon("1d")
    assert optional_scope(None) is None
    assert optional_scope(TagScope.CATALOG) == "catalog"
    with pytest.raises(LudoDbValidationError):
        optional_scope("catalog")
    assert optional_kind(TagKind.USER) == "user"
    with pytest.raises(LudoDbValidationError):
        optional_kind("user")
    assert len(list(Country)) == 251
    assert Country.US.wire() == "us"
    assert Country.EU.wire() == "eu"
    assert Country.XK.wire() == "xk"
    assert Country.from_wire(" US ") is Country.US
    assert Country.from_wire("eu") is Country.EU
    assert Country.from_wire(None) is None
    assert Country.from_wire("  ") is None
    assert Country.from_wire("uk") is None
    assert Country.from_wire(1) is None
    assert all(Country.from_wire(item.wire()) is item for item in Country)
    assert len(list(Language)) == 31
    assert Language.EN.wire() == "english"
    assert Language.EN.code == "en"
    assert Language.EN.label == "English"
    assert Language.UK.code == "uk"
    assert Language.UK.wire() == "ukrainian"
    assert Language.from_wire("en") is Language.EN
    assert Language.from_wire(" ENGLISH ") is Language.EN
    assert Language.from_wire("zh-cn") is Language.ZH_CN
    assert Language.from_wire("brazilian") is Language.PT_BR
    assert Language.from_wire(None) is None
    assert Language.from_wire(" ") is None
    assert Language.from_wire(1) is None
    assert Language.from_wire("klingon") is None
    assert all(Language.from_wire(item.wire()) is item for item in Language)
    assert all(Language.from_wire(item.code) is item for item in Language)
    assert optional_country(None) is None
    assert optional_country(Country.US) == "us"
    with pytest.raises(LudoDbValidationError):
        optional_country("us")
    assert optional_language(None) is None
    assert optional_language(Language.EN) == "english"
    with pytest.raises(LudoDbValidationError):
        optional_language("en")
    studio_names = [getattr(Studios, name) for name in dir(Studios) if name.isupper()]
    assert studio_names
    assert len(studio_names) == len(set(studio_names))
    assert Studios.MUSICAL_PIG == "Musical Pig"
    assert Studios.VALVE == "Valve"
    assert all(isinstance(name, str) and name.strip() == name for name in studio_names)
    assert optional_window(None, None) == {}
    assert optional_window("2026-09-01", "2026-09-07") == {"from": "2026-09-01", "to": "2026-09-07"}
    assert optional_window("1788660090", "1788663690") == {"from": "1788660090", "to": "1788663690"}
    assert optional_window(10, 11) == {"from": "10", "to": "11"}
    assert optional_window(date(2026, 9, 1), date(2026, 9, 7)) == {
        "from": "2026-09-01",
        "to": "2026-09-07",
    }
    aware = datetime(1970, 1, 1, 0, 0, 10, tzinfo=timezone.utc)
    naive = datetime(1970, 1, 1, 0, 0, 11)
    assert optional_window(aware, naive) == {"from": "10", "to": "11"}
    with pytest.raises(LudoDbValidationError):
        optional_window("2026-09-01", None)
    with pytest.raises(LudoDbValidationError):
        optional_window("  ", "2026-09-01")
    with pytest.raises(LudoDbValidationError):
        optional_window("2026-02-31", "2026-03-01")
    with pytest.raises(LudoDbValidationError):
        optional_window("yesterday", "2026-09-01")
    with pytest.raises(LudoDbValidationError):
        optional_window(-1, 1)
    with pytest.raises(LudoDbValidationError):
        optional_window(True, 1)
    with pytest.raises(LudoDbValidationError):
        optional_window(1.5, 1)
    with pytest.raises(LudoDbValidationError):
        optional_window(datetime(1969, 1, 1, tzinfo=timezone.utc), 1)
    assert require_ticket("abc_DEF-1") == "abc_DEF-1"
    with pytest.raises(LudoDbValidationError):
        require_ticket("a/b")
    with pytest.raises(LudoDbValidationError):
        require_ticket("")
    with pytest.raises(LudoDbValidationError):
        require_ticket(1)
    assert normalize_ids([730]) == "730"
    assert normalize_ids(tuple(range(20))).endswith("19")
    with pytest.raises(LudoDbValidationError):
        normalize_ids([])
    with pytest.raises(LudoDbValidationError):
        normalize_ids([1] * 21)
    with pytest.raises(LudoDbValidationError):
        normalize_ids("730")
    with pytest.raises(LudoDbValidationError):
        normalize_ids([-1])
    with pytest.raises(LudoDbValidationError):
        normalize_ids([True])
    assert header_int({}, "x-studio-total") is None
    assert header_int({"x-studio-total": "  "}, "X-Studio-Total") is None
    assert header_int({"x-studio-total": "nope"}, "x-studio-total") is None
    assert header_int({"x-studio-total": "42"}, "x-studio-total") == 42
    assert header_int({"x-studio-total": "9" * 20}, "x-studio-total") is None
    sha = "d3626ac30a87e6f7a6428233b3c68299976865fa5508e4267c5415c76af7a772"
    assert content_sha(None) is None
    assert content_sha({}) is None
    assert content_sha({"other": "1"}) is None
    assert content_sha({"X-Content-SHA256": None}) is None
    assert content_sha({"X-Content-SHA256": "  "}) is None
    assert content_sha({"X-Content-SHA256": "ab"}) is None
    assert content_sha({"X-Content-SHA256": "g" * 64}) is None
    assert content_sha({"other": "1", "X-Content-SHA256": "  " + sha.upper() + "  "}) == sha

    digest = "A" * 64
    assert normalize_player_items([PlayerSample.fingerprint(digest)]) == ["a" * 64]
    assert normalize_player_items((PlayerSample.of(730, 0, 10),)) == [{"appid": 730, "players": 0, "epochSecond": 10}]
    assert PlayerSample.of(730, 0, aware).wire()["epochSecond"] == 10
    assert PlayerSample.of(730, 0, naive).wire()["epochSecond"] == 11
    assert PlayerSample.of(730, 0, date(1970, 1, 2)).wire()["epochSecond"] == 86400
    with pytest.raises(LudoDbValidationError):
        normalize_player_items([])
    with pytest.raises(LudoDbValidationError):
        normalize_player_items([PlayerSample.fingerprint("a" * 64)] * 101)
    with pytest.raises(LudoDbValidationError):
        normalize_player_items("nope")
    with pytest.raises(LudoDbValidationError):
        PlayerSample.fingerprint("abc")
    with pytest.raises(LudoDbValidationError):
        PlayerSample.fingerprint(None)
    with pytest.raises(LudoDbValidationError):
        PlayerSample.fingerprint(1)
    with pytest.raises(LudoDbValidationError):
        normalize_player_items([None])
    with pytest.raises(LudoDbValidationError):
        normalize_player_items([[]])
    with pytest.raises(LudoDbValidationError):
        PlayerSample.of(1.5, 1, 1)
    with pytest.raises(LudoDbValidationError):
        PlayerSample.of(1, 1, True)
    with pytest.raises(LudoDbValidationError):
        PlayerSample.of(1, 1, "10")
    with pytest.raises(LudoDbValidationError):
        PlayerSample.of(1, 1, -1)
    with pytest.raises(LudoDbValidationError):
        PlayerSample.of(1, 1, date(1969, 12, 31))
    with pytest.raises(LudoDbValidationError):
        PlayerSample.of(1, 1, datetime(1969, 1, 1))
    with pytest.raises(LudoDbValidationError):
        PlayerSample(None, None, None, None, object())
    built = BuildSample.of(730, 0, "public", 5, "", 9)
    assert normalize_build_items([built, BuildSample.fingerprint(digest)]) == [built.wire(), "a" * 64]
    assert BuildSample.of(730, 0, "public", 5, "", aware).wire()["epochSecond"] == 10
    assert BuildSample.of(730, 0, "public", 5, "", date(1970, 1, 1)).wire()["epochSecond"] == 0
    with pytest.raises(LudoDbValidationError):
        normalize_build_items([None])
    with pytest.raises(LudoDbValidationError):
        BuildSample.of(730, 0, 1, 5, "", 9)
    with pytest.raises(LudoDbValidationError):
        BuildSample.of(730, 0, "public", 5, None, 9)
    with pytest.raises(LudoDbValidationError):
        BuildSample.of(730, -1, "public", 5, "", 9)
    with pytest.raises(LudoDbValidationError):
        BuildSample(None, None, None, None, None, None, None, object())


def test_wire_helpers():
    assert read_ticket("not-json") == ("", "")
    assert read_ticket("null") == ("", "")
    assert read_ticket("[]") == ("", "")
    assert read_ticket("1") == ("", "")
    assert read_ticket(json.dumps({"ticket": 1, "poll": 2})) == ("", "")
    assert read_ticket(json.dumps({"ticket": "../x", "poll": "https://evil.example"})) == (
        "",
        "https://evil.example",
    )
    assert read_ticket(json.dumps({"ticket": "abc"})) == ("abc", "/api/v1/coalesce/abc")
    assert read_ticket(json.dumps({"ticket": "abc", "poll": "/api/v1/coalesce/abc"})) == (
        "abc",
        "/api/v1/coalesce/abc",
    )
    assert is_pending(202, json.dumps({"status": "pending"})) is False
    assert is_pending(200, "{") is False
    assert is_pending(200, "null") is False
    assert is_pending(200, "[]") is False
    assert is_pending(200, "1") is False
    assert is_pending(200, json.dumps({"status": "ready"})) is False
    assert is_pending(200, json.dumps({"status": "pending"})) is True
    assert parse_json('{"ok":true}', 200, "/p") == {"ok": True}
    with pytest.raises(LudoDbError) as caught:
        parse_json("{", 200, "/p")
    assert caught.value.code == "invalid_json"

    parsed = http_error(404, json.dumps({"error": "not_found"}), "/p")
    assert isinstance(parsed, LudoDbError)
    assert parsed.code == "not_found"
    assert str(parsed) == "not_found"
    empty = http_error(500, "   ", "/p")
    assert empty.code == "http_error"
    assert str(empty) == "HTTP 500"
    assert str(http_error(500, "  boom  ", "/p")) == "boom"
    assert str(http_error(500, "[]", "/p")) == "[]"
    assert str(http_error(500, "null", "/p")) == "null"
    assert "error" in str(http_error(500, json.dumps({"error": ""}), "/p"))
    assert "5" in str(http_error(500, json.dumps({"error": 5}), "/p"))
    assert len(str(http_error(500, "x" * 800, "/p"))) == 500
    limited = http_error(429, json.dumps({"error": "slow_down"}), "/p")
    assert isinstance(limited, LudoDbRateLimitError)
    assert str(limited) == "slow_down"
    assert limited.code == "rate_limit"
    bare = http_error(429, "", "/p")
    assert isinstance(bare, LudoDbRateLimitError)
    assert str(bare) == "HTTP 429"
    plain = LudoDbError("m", 1, "c", "/p")
    assert plain.body is None
    busy = LudoDbBusyError("wait", "/p", "t", "/poll")
    assert busy.status == 202
    other = LudoDbBusyError("wait", "/p", "", "", status=200, body="{}")
    assert other.status == 200
    assert LudoDbValidationError("bad").status == 0
    assert LudoDbRateLimitError("slow", "/p").body is None


def scripted(responses):
    urls = []

    def transport(method, url, headers, body):
        urls.append(url)
        if not responses:
            raise AssertionError("no scripted response")
        status, headers_out, text = responses.pop(0)
        return status, headers_out, text

    return transport, urls


def test_client_errors_and_coalesce():
    with pytest.raises(LudoDbValidationError):
        LudoDb(coalesce_interval_s=-1)
    with pytest.raises(LudoDbValidationError):
        LudoDb(coalesce_interval_s=float("nan"))
    with pytest.raises(LudoDbValidationError):
        LudoDb(coalesce_interval_s=float("inf"))
    with pytest.raises(LudoDbValidationError):
        LudoDb(coalesce_interval_s=True)
    with pytest.raises(LudoDbValidationError):
        LudoDb(coalesce_attempts=0)
    with pytest.raises(LudoDbValidationError):
        LudoDb(coalesce_attempts=True)
    with pytest.raises(LudoDbValidationError):
        LudoDb(coalesce_attempts=101)
    with pytest.raises(LudoDbValidationError):
        LudoDb(user_agent="   ")
    with pytest.raises(LudoDbValidationError):
        LudoDb(user_agent=1)

    transport, urls = scripted(
        [
            (202, {}, json.dumps({"ticket": "abc", "poll": "https://evil.example/x"})),
            (500, {}, json.dumps({"error": "not_found"})),
            (100, {}, ""),
            (200, {}, "{"),
        ]
    )
    client = LudoDb(transport=transport, sleep=lambda _s: None)
    with pytest.raises(LudoDbBusyError) as busy:
        client.health()
    assert busy.value.ticket == "abc"
    assert busy.value.poll == "https://evil.example/x"
    assert len(urls) == 1
    with pytest.raises(LudoDbError) as missing:
        client.health()
    assert missing.value.status == 500
    with pytest.raises(LudoDbError) as early:
        client.health()
    assert early.value.status == 100
    with pytest.raises(LudoDbError) as broken:
        client.health()
    assert broken.value.code == "invalid_json"

    sheets, _urls = scripted(
        [
            (202, {}, json.dumps({"ticket": "abc"})),
            (500, {}, "nope"),
            (100, {}, ""),
            (200, {}, ""),
        ]
    )
    csv = LudoDb(transport=sheets, sleep=lambda _s: None)
    with pytest.raises(LudoDbBusyError):
        csv.export_apps_csv()
    with pytest.raises(LudoDbError) as text:
        csv.export_apps_csv()
    assert str(text.value) == "nope"
    with pytest.raises(LudoDbError) as hundred:
        csv.export_apps_csv()
    assert hundred.value.status == 100
    assert csv.export_apps_csv() == ""

    followed, followed_urls = scripted(
        [
            (202, {}, json.dumps({"ticket": "bad/../x", "poll": "https://evil.example"})),
            (202, {}, json.dumps({"ticket": "ticket_1", "poll": "https://evil.example/steal"})),
            (200, {}, json.dumps({"status": "pending", "ticket": "ticket_1"})),
            (500, {}, "still-broken"),
            (202, {}, json.dumps({"ticket": "ticket_2"})),
            (202, {}, json.dumps({"status": "pending", "ticket": "ticket_2"})),
            (200, {}, json.dumps({"ok": True})),
        ]
    )
    slept = []
    polling = LudoDb(
        transport=followed,
        follow_coalesce=True,
        coalesce_attempts=2,
        coalesce_interval_s=0,
        sleep=lambda seconds: slept.append(seconds),
    )
    with pytest.raises(LudoDbBusyError):
        polling.health()
    assert len(followed_urls) == 1
    with pytest.raises(LudoDbError) as failed:
        polling.health()
    assert failed.value.path == "/api/v1/coalesce/ticket_1"
    assert slept == [0]
    assert polling.health().raw == {"ok": True}
    assert all("evil.example" not in url for url in followed_urls)

    quiet = LudoDb(
        transport=lambda *args: (200, {}, json.dumps({"ok": True})),
        follow_coalesce=True,
        coalesce_attempts=1,
        coalesce_interval_s=0,
        sleep=lambda _s: (_ for _ in ()).throw(AssertionError("sleep")),
    )
    assert quiet.health().raw == {"ok": True}

    once, once_urls = scripted(
        [
            (202, {}, json.dumps({"ticket": "only"})),
            (200, {}, json.dumps({"status": "pending"})),
        ]
    )
    single = LudoDb(
        transport=once,
        follow_coalesce=True,
        coalesce_attempts=1,
        coalesce_interval_s=0,
        sleep=lambda _s: (_ for _ in ()).throw(AssertionError("sleep")),
    )
    with pytest.raises(LudoDbBusyError):
        single.policy()
    assert len(once_urls) == 2

    hidden = []

    def capture(method, url, headers, body):
        hidden.append(headers)
        return 200, {}, json.dumps({"ok": True})

    assert LudoDb(transport=capture, user_agent=False).health().raw == {"ok": True}
    assert "user-agent" not in hidden[0]
    assert LudoDb(transport=capture, user_agent="  custom  ").health().raw == {"ok": True}
    assert hidden[1]["user-agent"] == "custom"

    studio_transport, _studio_urls = scripted(
        [
            (202, {}, json.dumps({"ticket": "later"})),
            (200, {}, json.dumps({"status": "pending"})),
            (200, {"x-studio-total": "7"}, json.dumps([{"appid": 730}])),
            (200, {}, json.dumps([{"appid": 570}])),
            (200, {"x-studio-total": "nope"}, json.dumps([{"appid": 570}])),
            (200, {}, json.dumps([{"appid": 1}])),
        ]
    )
    live = LudoDb(
        transport=studio_transport,
        follow_coalesce=True,
        coalesce_attempts=3,
        coalesce_interval_s=0,
    )
    valve = live.studio(Studios.VALVE)
    assert valve.apps.raw == [{"appid": 730}]
    assert valve.total == 7
    other = live.studio("Other", cc=Country.US)
    assert other.apps.raw == [{"appid": 570}]
    assert other.total is None
    plain = live.studio("Other")
    assert plain.apps.raw == [{"appid": 570}]
    assert plain.total is None
    with pytest.raises(LudoDbValidationError):
        live.studio("  ")
    with pytest.raises(LudoDbValidationError):
        live.scene_heatmap(appid=-1)
    assert live.scene_heatmap().raw == [{"appid": 1}]
    with pytest.raises(KeyError):
        operation("missing")


def test_content_sha_is_the_response_header():
    sha = "d3626ac30a87e6f7a6428233b3c68299976865fa5508e4267c5415c76af7a772"
    transport, _urls = scripted(
        [
            (200, {"X-Content-SHA256": sha.upper()}, json.dumps({"ok": True})),
            (200, {"X-Content-SHA256": sha}, json.dumps([{"appid": 730}])),
            (200, {"X-Content-SHA256": sha, "x-studio-total": "3"}, json.dumps([{"appid": 730}])),
            (200, {}, json.dumps({"ok": False})),
            (200, {"X-Content-SHA256": "zz"}, "appid,name\n"),
            (200, {"X-Content-SHA256": sha}, "appid,name\n"),
            (202, {"X-Content-SHA256": "b" * 64}, json.dumps({"ticket": "t1"})),
            (200, {"X-Content-SHA256": sha}, json.dumps({"ok": True})),
        ]
    )
    db = LudoDb(transport=transport, follow_coalesce=True, coalesce_interval_s=0, coalesce_attempts=2)
    health = db.health()
    assert health.sha == sha
    assert db.sha == sha
    assert health.field("sha") is None
    charts = db.charts_players()
    assert charts.sha == sha
    assert charts[0].sha is None
    studio = db.studio("Valve")
    assert studio.sha == sha
    assert studio.apps.sha is None
    assert studio.total == 3
    pulse = db.pulse()
    assert pulse.sha is None
    assert db.sha is None
    assert db.export_apps_csv() == "appid,name\n"
    assert db.sha is None
    assert db.export_apps_csv() == "appid,name\n"
    assert db.sha == sha
    again = db.health()
    assert again.sha == sha
    assert db.sha == sha


class Handler(BaseHTTPRequestHandler):
    def do_GET(self):
        if self.path.endswith("/boom"):
            body = b'{"error":"nope"}'
            status = 500
        else:
            body = b'{"ok":true}'
            status = 200
        self._send(status, body)

    def do_POST(self):
        length = int(self.headers.get("Content-Length", "0"))
        self.rfile.read(length)
        self._send(200, b'{"ok":true}')

    def _send(self, status, body):
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def log_message(self, fmt, *args):
        return


def test_urllib_transport_against_local_server():
    server = ThreadingHTTPServer(("127.0.0.1", 0), Handler)
    thread = threading.Thread(target=server.serve_forever, daemon=True)
    thread.start()
    try:
        base = f"http://127.0.0.1:{server.server_address[1]}"
        status, headers, text = urllib_transport("GET", base + "/api/v1/health", {"accept": "application/json"}, None)
        assert status == 200
        assert text == '{"ok":true}'
        assert "content-type" in headers
        client = LudoDb(base_url=base)
        assert client.health().raw == {"ok": True}
        status, _headers, text = urllib_transport("GET", base + "/boom", {"accept": "application/json"}, None)
        assert status == 500
        assert json.loads(text)["error"] == "nope"
        status, _headers, text = urllib_transport(
            "POST",
            base + "/api/v1/integrity/verify",
            {"content-type": "application/json", "accept": "application/json"},
            "{}",
        )
        assert status == 200
        assert text == '{"ok":true}'
    finally:
        server.shutdown()
        server.server_close()
