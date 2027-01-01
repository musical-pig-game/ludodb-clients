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

"""One entry per operation in openapi.json. Tests fail when this list and the document disagree."""

OPERATIONS = (
    {"name": "health", "method": "GET", "path": "/api/v1/health", "query": ()},
    {"name": "pulse", "method": "GET", "path": "/api/v1/pulse", "query": ()},
    {"name": "catalog", "method": "GET", "path": "/api/v1/catalog", "query": ("cc",)},
    {"name": "catalog_lite", "method": "GET", "path": "/api/v1/catalog/lite", "query": ("cc",)},
    {"name": "catalog_ccu", "method": "GET", "path": "/api/v1/catalog/ccu", "query": ("from", "to")},
    {"name": "studio", "method": "GET", "path": "/api/v1/studio", "query": ("name", "cc")},
    {"name": "charts_players", "method": "GET", "path": "/api/v1/charts/players", "query": ()},
    {"name": "charts_gems", "method": "GET", "path": "/api/v1/charts/gems", "query": ()},
    {"name": "charts_lookups", "method": "GET", "path": "/api/v1/charts/lookups", "query": ()},
    {"name": "charts_searches", "method": "GET", "path": "/api/v1/charts/searches", "query": ()},
    {"name": "charts_movers", "method": "GET", "path": "/api/v1/charts/movers", "query": ()},
    {"name": "charts_new", "method": "GET", "path": "/api/v1/charts/new", "query": ("days",)},
    {"name": "charts_deals", "method": "GET", "path": "/api/v1/charts/deals", "query": ("cc",)},
    {"name": "charts_upcoming", "method": "GET", "path": "/api/v1/charts/upcoming", "query": ()},
    {"name": "charts_tracked", "method": "GET", "path": "/api/v1/charts/tracked", "query": ()},
    {"name": "charts_tags", "method": "GET", "path": "/api/v1/charts/tags", "query": ("scope", "type")},
    {
        "name": "scene_heatmap",
        "method": "GET",
        "path": "/api/v1/scene/heatmap",
        "query": ("tag", "studio", "appid"),
    },
    {"name": "sales", "method": "GET", "path": "/api/v1/sales", "query": ()},
    {"name": "deals", "method": "GET", "path": "/api/v1/deals", "query": ("cc",)},
    {"name": "updates", "method": "GET", "path": "/api/v1/updates", "query": ()},
    {"name": "policy", "method": "GET", "path": "/api/v1/policy", "query": ()},
    {"name": "search_apps", "method": "GET", "path": "/api/v1/apps", "query": ("q", "local")},
    {"name": "app", "method": "GET", "path": "/api/v1/apps/{id}", "query": ("cc",)},
    {"name": "apps_players", "method": "GET", "path": "/api/v1/apps/players", "query": ("ids",)},
    {"name": "similar_apps", "method": "GET", "path": "/api/v1/apps/{id}/similar", "query": ()},
    {
        "name": "players",
        "method": "GET",
        "path": "/api/v1/apps/{id}/players",
        "query": ("lite", "from", "to"),
    },
    {"name": "rank", "method": "GET", "path": "/api/v1/apps/{id}/rank", "query": ()},
    {"name": "forecast", "method": "GET", "path": "/api/v1/apps/{id}/forecast", "query": ("horizon",)},
    {"name": "prices", "method": "GET", "path": "/api/v1/apps/{id}/prices", "query": ()},
    {
        "name": "price_history",
        "method": "GET",
        "path": "/api/v1/apps/{id}/prices/history",
        "query": ("cc", "from", "to"),
    },
    {"name": "builds", "method": "GET", "path": "/api/v1/apps/{id}/builds", "query": ("from", "to")},
    {"name": "news", "method": "GET", "path": "/api/v1/apps/{id}/news", "query": ()},
    {"name": "reviews", "method": "GET", "path": "/api/v1/apps/{id}/reviews", "query": ("lang",)},
    {"name": "regions", "method": "GET", "path": "/api/v1/apps/{id}/regions", "query": ()},
    {"name": "export_apps_csv", "method": "GET", "path": "/api/v1/export/apps.csv", "query": (), "csv": True},
    {
        "name": "export_studios_csv",
        "method": "GET",
        "path": "/api/v1/export/studios.csv",
        "query": (),
        "csv": True,
    },
    {"name": "coalesce", "method": "GET", "path": "/api/v1/coalesce/{ticket}", "query": ()},
    {
        "name": "integrity",
        "method": "GET",
        "path": "/api/v1/integrity/apps/{id}",
        "query": ("from", "to"),
    },
    {
        "name": "integrity_for_players",
        "method": "GET",
        "path": "/api/v1/integrity/apps/{id}/players/{players}",
        "query": (),
    },
    {
        "name": "verify_integrity",
        "method": "POST",
        "path": "/api/v1/integrity/verify",
        "query": (),
        "body": True,
    },
    {
        "name": "verify_builds",
        "method": "POST",
        "path": "/api/v1/integrity/builds/verify",
        "query": (),
        "body": True,
    },
    {
        "name": "fingerprints_csv",
        "method": "GET",
        "path": "/api/v1/integrity/apps/{id}/fingerprints.csv",
        "query": ("from", "to"),
        "csv": True,
    },
    {
        "name": "build_fingerprints_csv",
        "method": "GET",
        "path": "/api/v1/integrity/apps/{id}/build-fingerprints.csv",
        "query": ("from", "to"),
        "csv": True,
    },
)


def operation(name):
    for item in OPERATIONS:
        if item["name"] == name:
            return item
    raise KeyError(f"unknown operation {name}")
