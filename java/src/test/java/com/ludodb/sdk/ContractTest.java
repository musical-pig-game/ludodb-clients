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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class ContractTest {
  private static final Pattern IDENT = Pattern.compile("^[A-Za-z_][A-Za-z0-9_]*$");

  @Test
  void everyOperationHasAMethodAndParsesThePublishedExample() throws Exception {
    JsonNode spec = Wire.JSON.readTree(Path.of("..", "openapi.json").toFile());
    Set<String> documented = new TreeSet<>();
    spec.get("paths")
        .fields()
        .forEachRemaining(
            path ->
                path.getValue()
                    .fields()
                    .forEachRemaining(
                        method -> {
                          if (!method.getKey().equals("parameters")) {
                            documented.add(method.getKey().toUpperCase() + " " + path.getKey());
                          }
                        }));
    assertEquals(43, documented.size());
    Set<String> implemented = new TreeSet<>();
    for (Operations.Op item : Operations.ALL) {
      implemented.add(item.method() + " " + item.path());
      JsonNode operation = spec.get("paths").get(item.path()).get(item.method().toLowerCase());
      Set<String> query = new LinkedHashSet<>();
      Set<String> raw = new LinkedHashSet<>();
      List<String> pathParams = new ArrayList<>();
      if (operation.has("parameters")) {
        for (JsonNode param : operation.get("parameters")) {
          if ("query".equals(param.get("in").asText())) {
            raw.add(param.get("name").asText());
            if (IDENT.matcher(param.get("name").asText()).matches())
              query.add(param.get("name").asText());
          }
          if ("path".equals(param.get("in").asText())) pathParams.add(param.get("name").asText());
        }
      }
      if (raw.contains("from, to")) {
        query.add("from");
        query.add("to");
      }
      assertEquals(query, new LinkedHashSet<>(item.query()), item.path());
      Matcher placeholders = Pattern.compile("\\{([^}]+)\\}").matcher(item.path());
      List<String> names = new ArrayList<>();
      while (placeholders.find()) names.add(placeholders.group(1));
      assertEquals(new TreeSet<>(pathParams), new TreeSet<>(names), item.path());
      boolean named = false;
      for (var method : LudoDb.class.getMethods()) {
        if (method.getName().equals(item.name())) named = true;
      }
      assertTrue(named, item.name());
    }
    assertEquals(documented, implemented);

    JsonNode playerBody =
        spec.get("paths")
            .get("/api/v1/integrity/verify")
            .get("post")
            .get("requestBody")
            .get("content")
            .get("application/json")
            .get("example");
    JsonNode buildBody =
        spec.get("paths")
            .get("/api/v1/integrity/builds/verify")
            .get("post")
            .get("requestBody")
            .get("content")
            .get("application/json")
            .get("example");
    List<String> urls = new ArrayList<>();
    JsonNode[] example = new JsonNode[1];
    Wire.Transport transport =
        (method, url, headers, body) -> {
          urls.add(method + " " + url);
          String text = example[0].isTextual() ? example[0].asText() : example[0].toString();
          var responseHeaders = new java.util.LinkedHashMap<String, String>();
          if (url.contains("/api/v1/studio")) responseHeaders.put("x-studio-total", "42");
          if (body != null) assertTrue(headers.get("content-type").contains("json"));
          assertTrue(headers.get("user-agent").contains("ludodb-sdk-java/"));
          return new Wire.Response(200, responseHeaders, text);
        };
    LudoDb client = new LudoDb(null, null, false, transport, false, 0, 1, millis -> {});
    for (boolean full : new boolean[] {false, true}) {
      for (Operations.Op item : Operations.ALL) {
        if (full && item.query().isEmpty()) continue;
        JsonNode operation = spec.get("paths").get(item.path()).get(item.method().toLowerCase());
        example[0] =
            operation.get("responses").get("200").get("content").elements().next().get("example");
        int before = urls.size();
        Object result =
            invoke(client, item.name(), full, playerSamples(playerBody), buildSamples(buildBody));
        String sent = urls.get(urls.size() - 1);
        assertEquals(before + 1, urls.size());
        assertTrue(sent.startsWith(item.method() + " "), sent);
        if (full) {
          for (String key : item.query())
            assertTrue(sent.contains(key + "="), sent + " missing " + key);
        }
        if (item.name().equals("searchApps") && full) assertTrue(sent.contains("local=1"));
        if (item.name().equals("players") && full) assertTrue(sent.contains("lite=1"));
        if (item.name().equals("appsPlayers")) assertTrue(sent.contains("ids=730"));
        if (item.name().equals("studio")) {
          LudoDb.StudioResult studio = (LudoDb.StudioResult) result;
          assertEquals(example[0], studio.apps.raw());
          assertEquals(42L, studio.total);
        } else if (item.csv()) {
          assertEquals(example[0].asText(), result);
        } else if (result instanceof DocList<?> list) {
          assertEquals(example[0], list.raw());
        } else if (result instanceof JsonDoc doc) {
          assertEquals(example[0], doc.raw());
        } else {
          assertEquals(example[0], result);
        }
      }
    }
    assertFalse(Operations.ALL.isEmpty());
  }

  private static Object invoke(
      LudoDb client,
      String name,
      boolean full,
      List<PlayerSample> players,
      List<BuildSample> builds) {
    Country cc = full ? Country.US : null;
    String from = full ? "2026-09-01" : null;
    String to = full ? "2026-09-07" : null;
    return switch (name) {
      case "health" -> client.health();
      case "pulse" -> client.pulse();
      case "catalog" -> client.catalog(cc);
      case "catalogLite" -> client.catalogLite(cc);
      case "catalogCcu" -> client.catalogCcu(from, to);
      case "studio" -> client.studio(Studios.VALVE, cc);
      case "chartsPlayers" -> client.chartsPlayers();
      case "chartsGems" -> client.chartsGems();
      case "chartsLookups" -> client.chartsLookups();
      case "chartsSearches" -> client.chartsSearches();
      case "chartsMovers" -> client.chartsMovers();
      case "chartsNew" -> client.chartsNew(full ? Lookback.DAYS_90 : null);
      case "chartsDeals" -> client.chartsDeals(cc);
      case "chartsUpcoming" -> client.chartsUpcoming();
      case "chartsTracked" -> client.chartsTracked();
      case "chartsTags" ->
          client.chartsTags(full ? TagScope.CATALOG : null, full ? TagKind.USER : null);
      case "sceneHeatmap" ->
          client.sceneHeatmap(
              full ? "Indie" : null, full ? Studios.VALVE : null, full ? 730L : null);
      case "sales" -> client.sales();
      case "deals" -> client.deals(cc);
      case "updates" -> client.updates();
      case "policy" -> client.policy();
      case "searchApps" -> client.searchApps(full ? "counter" : null, full ? true : null);
      case "app" -> client.app(730, cc);
      case "appsPlayers" -> client.appsPlayers(List.of(730, 570));
      case "similarApps" -> client.similarApps(730);
      case "players" -> client.players(730, full ? true : null, from, to);
      case "rank" -> client.rank(730);
      case "forecast" -> client.forecast(730, full ? Horizon.DAYS_7 : null);
      case "prices" -> client.prices(730);
      case "priceHistory" -> client.priceHistory(730, cc, from, to);
      case "builds" -> client.builds(730, from, to);
      case "news" -> client.news(730);
      case "reviews" -> client.reviews(730, full ? Language.EN : null);
      case "regions" -> client.regions(730);
      case "exportAppsCsv" -> client.exportAppsCsv();
      case "exportStudiosCsv" -> client.exportStudiosCsv();
      case "coalesce" -> client.coalesce("a1b2c3d4e5f6g7h8i9j0");
      case "integrity" -> client.integrity(730, from, to);
      case "integrityForPlayers" -> client.integrityForPlayers(730, 547351);
      case "verifyIntegrity" -> client.verifyIntegrity(players);
      case "verifyBuilds" -> client.verifyBuilds(builds);
      case "fingerprintsCsv" -> client.fingerprintsCsv(730, from, to);
      case "buildFingerprintsCsv" -> client.buildFingerprintsCsv(730, from, to);
      default -> throw new IllegalStateException(name);
    };
  }

  private static List<PlayerSample> playerSamples(JsonNode body) {
    List<PlayerSample> items = new ArrayList<>();
    for (JsonNode item : body.get("items")) {
      if (item.isTextual()) items.add(PlayerSample.fingerprint(item.asText()));
      else {
        items.add(
            PlayerSample.of(
                item.get("appid").asLong(),
                item.get("players").asLong(),
                item.get("epochSecond").asLong()));
      }
    }
    return items;
  }

  private static List<BuildSample> buildSamples(JsonNode body) {
    List<BuildSample> items = new ArrayList<>();
    for (JsonNode item : body.get("items")) {
      if (item.isTextual()) items.add(BuildSample.fingerprint(item.asText()));
      else {
        items.add(
            BuildSample.of(
                item.get("appid").asLong(),
                item.get("depot").asLong(),
                item.get("branch").asText(),
                item.get("buildId").asLong(),
                item.get("manifest").asText(),
                item.get("epochSecond").asLong()));
      }
    }
    return items;
  }
}
