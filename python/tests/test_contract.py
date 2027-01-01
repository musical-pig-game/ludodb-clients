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
from pathlib import Path

from ludodb import OPERATIONS, BuildSample, Country, Language, LudoDb, PlayerSample, Studios
from ludodb.vocab import Horizon, Lookback, TagKind, TagScope

SPEC = json.loads((Path(__file__).resolve().parents[2] / "openapi.json").read_text())
IDENTIFIER = __import__("re").compile(r"^[A-Za-z_][A-Za-z0-9_]*$")


def documented():
    found = {}
    for path, methods in SPEC["paths"].items():
        for method, op in methods.items():
            if method == "parameters":
                continue
            raw = [item["name"] for item in op.get("parameters", []) if item.get("in") == "query"]
            query = {name for name in raw if IDENTIFIER.fullmatch(name)}
            if "from, to" in raw:
                query.update({"from", "to"})
            found[f"{method.upper()} {path}"] = {
                "method": method.upper(),
                "path": path,
                "query": query,
                "op": op,
            }
    return found


def example_of(op):
    content = op["responses"]["200"]["content"]
    media = content.get("application/json") or content.get("text/csv")
    return media["example"]


def player_samples(body):
    samples = []
    for item in body["items"]:
        if isinstance(item, str):
            samples.append(PlayerSample.fingerprint(item))
        else:
            samples.append(PlayerSample.of(item["appid"], item["players"], item["epochSecond"]))
    return samples


def build_samples(body):
    samples = []
    for item in body["items"]:
        if isinstance(item, str):
            samples.append(BuildSample.fingerprint(item))
        else:
            samples.append(
                BuildSample.of(
                    item["appid"],
                    item["depot"],
                    item["branch"],
                    item["buildId"],
                    item["manifest"],
                    item["epochSecond"],
                )
            )
    return samples


def test_every_operation_is_implemented():
    spec = documented()
    assert len(spec) == 43
    keys = [f"{item['method']} {item['path']}" for item in OPERATIONS]
    assert len(keys) == len(set(keys))
    assert sorted(keys) == sorted(spec)
    client = LudoDb(transport=lambda *args: (200, {}, "null"))
    for item in OPERATIONS:
        spec_op = spec[f"{item['method']} {item['path']}"]
        assert set(item["query"]) == spec_op["query"]
        path_params = __import__("re").findall(r"\{([^}]+)\}", item["path"])
        spec_params = [param["name"] for param in spec_op["op"].get("parameters", []) if param.get("in") == "path"]
        assert sorted(path_params) == sorted(spec_params)
        assert callable(getattr(client, item["name"]))


def test_every_method_parses_the_published_example():
    spec = documented()
    requests = []
    holder = {"example": None}

    def transport(method, url, headers, body):
        requests.append((method, url, headers, body))
        text = holder["example"]
        payload = text if isinstance(text, str) else json.dumps(text)
        response_headers = {}
        if url.split("?", 1)[0].endswith("/api/v1/studio"):
            response_headers["x-studio-total"] = "42"
        return 200, response_headers, payload

    client = LudoDb(transport=transport, sleep=lambda _ms: None, coalesce_interval_s=0)
    player_body = spec["POST /api/v1/integrity/verify"]["op"]["requestBody"]["content"]["application/json"]["example"]
    build_body = spec["POST /api/v1/integrity/builds/verify"]["op"]["requestBody"]["content"]["application/json"][
        "example"
    ]

    def invoke(full):
        span = ("2026-09-01", "2026-09-07") if full else (None, None)
        cc = Country.US if full else None
        return {
            "health": lambda: client.health(),
            "pulse": lambda: client.pulse(),
            "catalog": lambda: client.catalog(cc),
            "catalog_lite": lambda: client.catalog_lite(cc),
            "catalog_ccu": lambda: client.catalog_ccu(*span),
            "studio": lambda: client.studio(Studios.VALVE, cc),
            "charts_players": lambda: client.charts_players(),
            "charts_gems": lambda: client.charts_gems(),
            "charts_lookups": lambda: client.charts_lookups(),
            "charts_searches": lambda: client.charts_searches(),
            "charts_movers": lambda: client.charts_movers(),
            "charts_new": lambda: client.charts_new(Lookback.DAYS_90 if full else None),
            "charts_deals": lambda: client.charts_deals(cc),
            "charts_upcoming": lambda: client.charts_upcoming(),
            "charts_tracked": lambda: client.charts_tracked(),
            "charts_tags": lambda: client.charts_tags(
                TagScope.CATALOG if full else None, TagKind.USER if full else None
            ),
            "scene_heatmap": lambda: client.scene_heatmap(
                "Indie" if full else None, Studios.VALVE if full else None, 730 if full else None
            ),
            "sales": lambda: client.sales(),
            "deals": lambda: client.deals(cc),
            "updates": lambda: client.updates(),
            "policy": lambda: client.policy(),
            "search_apps": lambda: client.search_apps("counter" if full else None, True if full else None),
            "app": lambda: client.app(730, cc),
            "apps_players": lambda: client.apps_players([730, 570]),
            "similar_apps": lambda: client.similar_apps(730),
            "players": lambda: client.players(730, True if full else None, *span),
            "rank": lambda: client.rank(730),
            "forecast": lambda: client.forecast(730, Horizon.DAYS_7 if full else None),
            "prices": lambda: client.prices(730),
            "price_history": lambda: client.price_history(730, cc, *span),
            "builds": lambda: client.builds(730, *span),
            "news": lambda: client.news(730),
            "reviews": lambda: client.reviews(730, Language.EN if full else None),
            "regions": lambda: client.regions(730),
            "export_apps_csv": lambda: client.export_apps_csv(),
            "export_studios_csv": lambda: client.export_studios_csv(),
            "coalesce": lambda: client.coalesce("a1b2c3d4e5f6g7h8i9j0"),
            "integrity": lambda: client.integrity(730, *span),
            "integrity_for_players": lambda: client.integrity_for_players(730, 547351),
            "verify_integrity": lambda: client.verify_integrity(player_samples(player_body)),
            "verify_builds": lambda: client.verify_builds(build_samples(build_body)),
            "fingerprints_csv": lambda: client.fingerprints_csv(730, *span),
            "build_fingerprints_csv": lambda: client.build_fingerprints_csv(730, *span),
        }

    assert sorted(invoke(False)) == sorted(item["name"] for item in OPERATIONS)
    for full in (False, True):
        calls = invoke(full)
        for item in OPERATIONS:
            if full and not item["query"]:
                continue
            spec_op = spec[f"{item['method']} {item['path']}"]
            holder["example"] = example_of(spec_op["op"])
            before = len(requests)
            result = calls[item["name"]]()
            method, url, headers, body = requests[-1]
            assert len(requests) == before + 1
            path, _, query = url.partition("?")
            assert method == item["method"]
            assert path.endswith(
                item["path"]
                .replace("{id}", "730")
                .replace("{players}", "547351")
                .replace("{ticket}", "a1b2c3d4e5f6g7h8i9j0")
            )
            if full:
                for key in item["query"]:
                    assert f"{key}=" in query or query.startswith(f"{key}=")
            if item["name"] == "search_apps" and full:
                assert "q=counter" in query and "local=1" in query
            if item["name"] == "players" and full:
                assert "lite=1" in query
            if item["name"] == "apps_players":
                assert "ids=730%2C570" in query or "ids=730,570" in query
            expect_accept = "text/csv, application/json" if item.get("csv") else "application/json"
            assert headers["accept"] == expect_accept
            assert "ludodb-sdk-python/" in headers["user-agent"]
            if item.get("body"):
                assert headers["content-type"] == "application/json"
                assert json.loads(body) == (player_body if item["name"] == "verify_integrity" else build_body)
            else:
                assert body is None
            example = holder["example"]
            if item["name"] == "studio":
                assert result.apps.raw == example
                assert result.total == 42
            elif item.get("csv"):
                assert result == example
            else:
                assert result.raw == example
