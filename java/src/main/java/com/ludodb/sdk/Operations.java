// SPDX-License-Identifier: Apache-2.0
//
// Copyright 2027 Musical Pig LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package com.ludodb.sdk;

import java.util.List;

final class Operations {
  record Op(
      String name, String method, String path, List<String> query, boolean csv, boolean body) {}

  static final List<Op> ALL =
      List.of(
          op("health", "GET", "/api/v1/health"),
          op("pulse", "GET", "/api/v1/pulse"),
          op("catalog", "GET", "/api/v1/catalog", "cc"),
          op("catalogLite", "GET", "/api/v1/catalog/lite", "cc"),
          op("catalogCcu", "GET", "/api/v1/catalog/ccu", "from", "to"),
          op("studio", "GET", "/api/v1/studio", "name", "cc"),
          op("chartsPlayers", "GET", "/api/v1/charts/players"),
          op("chartsGems", "GET", "/api/v1/charts/gems"),
          op("chartsLookups", "GET", "/api/v1/charts/lookups"),
          op("chartsSearches", "GET", "/api/v1/charts/searches"),
          op("chartsMovers", "GET", "/api/v1/charts/movers"),
          op("chartsNew", "GET", "/api/v1/charts/new", "days"),
          op("chartsDeals", "GET", "/api/v1/charts/deals", "cc"),
          op("chartsUpcoming", "GET", "/api/v1/charts/upcoming"),
          op("chartsTracked", "GET", "/api/v1/charts/tracked"),
          op("chartsTags", "GET", "/api/v1/charts/tags", "scope", "type"),
          op("sceneHeatmap", "GET", "/api/v1/scene/heatmap", "tag", "studio", "appid"),
          op("sales", "GET", "/api/v1/sales"),
          op("deals", "GET", "/api/v1/deals", "cc"),
          op("updates", "GET", "/api/v1/updates"),
          op("policy", "GET", "/api/v1/policy"),
          op("searchApps", "GET", "/api/v1/apps", "q", "local"),
          op("app", "GET", "/api/v1/apps/{id}", "cc"),
          op("appsPlayers", "GET", "/api/v1/apps/players", "ids"),
          op("similarApps", "GET", "/api/v1/apps/{id}/similar"),
          op("players", "GET", "/api/v1/apps/{id}/players", "lite", "from", "to"),
          op("rank", "GET", "/api/v1/apps/{id}/rank"),
          op("forecast", "GET", "/api/v1/apps/{id}/forecast", "horizon"),
          op("prices", "GET", "/api/v1/apps/{id}/prices"),
          op("priceHistory", "GET", "/api/v1/apps/{id}/prices/history", "cc", "from", "to"),
          op("builds", "GET", "/api/v1/apps/{id}/builds", "from", "to"),
          op("news", "GET", "/api/v1/apps/{id}/news"),
          op("reviews", "GET", "/api/v1/apps/{id}/reviews", "lang"),
          op("regions", "GET", "/api/v1/apps/{id}/regions"),
          csv("exportAppsCsv", "/api/v1/export/apps.csv"),
          csv("exportStudiosCsv", "/api/v1/export/studios.csv"),
          op("coalesce", "GET", "/api/v1/coalesce/{ticket}"),
          op("integrity", "GET", "/api/v1/integrity/apps/{id}", "from", "to"),
          op("integrityForPlayers", "GET", "/api/v1/integrity/apps/{id}/players/{players}"),
          body("verifyIntegrity", "POST", "/api/v1/integrity/verify"),
          body("verifyBuilds", "POST", "/api/v1/integrity/builds/verify"),
          csv("fingerprintsCsv", "/api/v1/integrity/apps/{id}/fingerprints.csv", "from", "to"),
          csv(
              "buildFingerprintsCsv",
              "/api/v1/integrity/apps/{id}/build-fingerprints.csv",
              "from",
              "to"));

  Operations() {}

  static Op get(String name) {
    for (Op item : ALL) if (item.name().equals(name)) return item;
    throw new IllegalArgumentException("unknown operation " + name);
  }

  private static Op op(String name, String method, String path, String... query) {
    return new Op(name, method, path, List.of(query), false, false);
  }

  private static Op csv(String name, String path, String... query) {
    return new Op(name, "GET", path, List.of(query), true, false);
  }

  private static Op body(String name, String method, String path) {
    return new Op(name, method, path, List.of(), false, true);
  }
}
