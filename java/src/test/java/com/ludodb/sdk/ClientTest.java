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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ClientTest {
  @Test
  void constantsAndValidation() throws Exception {
    new LudoDb();
    new Wire();
    new Operations();
    new Checks();
    new Studios();
    assertTrue(LudoDb.DISCLAIMER.contains("not affiliated"));
    assertTrue(LudoDb.DISCLAIMER.contains("Valve Corporation"));
    assertTrue(LudoDb.DISCLAIMER.contains("Musical Pig LLC"));
    assertTrue(LudoDb.VERSION.matches("\\d+\\.\\d+\\.\\d+"));
    assertEquals("https://api.ludodb.com", Checks.base("https://api.ludodb.com"));
    assertEquals("https://api.ludodb.com", Checks.base("https://api.ludodb.com/"));
    assertEquals("https://api.ludodb.com/v1", Checks.base("https://api.ludodb.com/v1"));
    assertEquals("http://localhost:9/prefix", Checks.base("http://localhost:9/prefix/?q=1#h"));
    assertThrows(LudoDbValidationException.class, () -> Checks.base("not-a-url"));
    assertThrows(LudoDbValidationException.class, () -> Checks.base("http:///path"));
    assertThrows(LudoDbValidationException.class, () -> Checks.base("ftp://files.example"));
    assertThrows(
        LudoDbValidationException.class, () -> Checks.base("https://user:secret@api.ludodb.com"));
    assertThrows(LudoDbValidationException.class, () -> Checks.base("http://["));
    assertEquals("/api/v1/health", Checks.fillPath("/api/v1/health", null));
    assertEquals("/api/v1/apps/730", Checks.fillPath("/api/v1/apps/{id}", Map.of("id", 730)));
    assertEquals("/x/a+b", Checks.fillPath("/x/{id}", Map.of("id", "a b")));
    assertThrows(LudoDbValidationException.class, () -> Checks.fillPath("/x/{id}", null));
    assertThrows(LudoDbValidationException.class, () -> Checks.fillPath("/x/{id}", Map.of()));
    assertEquals("", Checks.query(null));
    assertEquals("", Checks.query(Map.of()));
    assertEquals("?c=Valve+Corp", Checks.query(mapOf("a", null, "b", "", "c", "Valve Corp")));
    String encoded = Checks.query(Map.of("n", 0, "m", 1));
    assertTrue(encoded.equals("?n=0&m=1") || encoded.equals("?m=1&n=0"));
    assertNull(Checks.token(null));
    assertNull(Checks.token("  "));
    assertEquals("us", Checks.token(" us "));
    assertThrows(LudoDbValidationException.class, () -> Checks.token(1));
    assertEquals(251, Country.values().length);
    assertEquals("us", Country.US.wire());
    assertEquals("eu", Country.EU.wire());
    assertEquals("xk", Country.XK.wire());
    assertEquals(Country.US, Country.fromWire(" US "));
    assertEquals(Country.EU, Country.fromWire("eu"));
    assertNull(Country.fromWire(null));
    assertNull(Country.fromWire("  "));
    assertNull(Country.fromWire("uk"));
    assertEquals(31, Language.values().length);
    assertEquals("english", Language.EN.wire());
    assertEquals("en", Language.EN.code);
    assertEquals("uk", Language.UK.code);
    assertEquals("ukrainian", Language.UK.wire());
    assertEquals(Language.EN, Language.fromWire("en"));
    assertEquals(Language.EN, Language.fromWire(" ENGLISH "));
    assertEquals(Language.ZH_CN, Language.fromWire("zh-cn"));
    assertEquals(Language.PT_BR, Language.fromWire("brazilian"));
    assertNull(Language.fromWire(null));
    assertNull(Language.fromWire(""));
    assertNull(Language.fromWire("klingon"));
    for (Country country : Country.values()) {
      assertEquals(country, Country.fromWire(country.wire()));
    }
    for (Language language : Language.values()) {
      assertEquals(language, Language.fromWire(language.wire()));
      assertEquals(language, Language.fromWire(language.code));
    }
    assertNull(Checks.country(null));
    assertEquals("us", Checks.country(Country.US));
    assertNull(Checks.language(null));
    assertEquals("english", Checks.language(Language.EN));
    assertNull(Checks.flag(null));
    assertNull(Checks.flag(false));
    assertEquals("1", Checks.flag(true));
    assertNull(Checks.optionalQuery(null));
    assertNull(Checks.optionalQuery("  "));
    assertEquals("a".repeat(80), Checks.optionalQuery("a".repeat(80)));
    assertEquals(
        80, Checks.optionalQuery("🎮".repeat(80)).codePointCount(0, "🎮".repeat(80).length()));
    assertThrows(LudoDbValidationException.class, () -> Checks.optionalQuery("a".repeat(81)));
    new Limits();
    assertEquals(120, Limits.REQUESTS_PER_MINUTE);
    assertEquals("90", Lookback.DAYS_90.wire());
    assertEquals("7", Lookback.DAYS_7.wire());
    assertEquals("30", Lookback.DAYS_30.wire());
    assertEquals("182", Lookback.DAYS_182.wire());
    assertEquals("365", Lookback.DAYS_365.wire());
    assertEquals("7d", Horizon.DAYS_7.wire);
    assertEquals("24h", Horizon.HOURS_24.wire);
    assertEquals("14d", Horizon.DAYS_14.wire);
    assertEquals("21d", Horizon.DAYS_21.wire);
    assertEquals("30d", Horizon.DAYS_30.wire);
    assertEquals("catalog", TagScope.CATALOG.wire);
    assertEquals("user", TagKind.USER.wire);
    assertTrue(Checks.window(null, null).isEmpty());
    assertEquals(
        Map.of("from", "2026-09-01", "to", "2026-09-07"),
        Checks.window("2026-09-01", "2026-09-07"));
    assertEquals(Map.of("from", "10", "to", "11"), Checks.window("10", "11"));
    assertEquals(Map.of("from", "10", "to", "11"), Checks.window(10, 11L));
    assertEquals(
        Map.of("from", "2026-09-01", "to", "2026-09-07"),
        Checks.window(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 7)));
    assertEquals(
        Map.of("from", "10", "to", "11"),
        Checks.window(Instant.ofEpochSecond(10), Date.from(Instant.ofEpochSecond(11))));
    assertThrows(LudoDbValidationException.class, () -> Checks.window(-1, 1));
    assertThrows(LudoDbValidationException.class, () -> Checks.window(1.5, 2));
    assertThrows(
        LudoDbValidationException.class,
        () -> Checks.window(Date.from(Instant.EPOCH.minusSeconds(5)), 1));
    assertThrows(LudoDbValidationException.class, () -> Checks.window("2026-09-01", null));
    assertThrows(LudoDbValidationException.class, () -> Checks.window(null, "2026-09-01"));
    assertThrows(LudoDbValidationException.class, () -> Checks.window("  ", "2026-09-01"));
    assertThrows(LudoDbValidationException.class, () -> Checks.window("2026-02-31", "2026-03-01"));
    assertThrows(LudoDbValidationException.class, () -> Checks.window("yesterday", "2026-09-01"));
    assertEquals("abc_DEF-1", Checks.ticket("abc_DEF-1"));
    assertThrows(LudoDbValidationException.class, () -> Checks.ticket("a/b"));
    assertThrows(LudoDbValidationException.class, () -> Checks.ticket(1));
    assertEquals("730", Checks.ids(List.of(730)));
    assertEquals(
        20, Checks.ids(java.util.stream.IntStream.range(0, 20).boxed().toList()).split(",").length);
    assertThrows(LudoDbValidationException.class, () -> Checks.ids(null));
    assertThrows(LudoDbValidationException.class, () -> Checks.ids(List.of()));
    assertThrows(
        LudoDbValidationException.class, () -> Checks.ids(java.util.Collections.nCopies(21, 1)));
    assertThrows(LudoDbValidationException.class, () -> Checks.ids(List.of(-1)));
    assertThrows(LudoDbValidationException.class, () -> Checks.ids(List.of(1.5)));
    assertEquals(730L, Checks.appId(730L, "id"));
    assertThrows(LudoDbValidationException.class, () -> Checks.appId(-5L, "id"));
    assertNull(Checks.headerInt(null, "x"));
    assertNull(Checks.headerInt(Map.of("other", "1"), "x-studio-total"));
    assertNull(Checks.headerInt(Map.of("x-studio-total", "  "), "X-Studio-Total"));
    assertNull(Checks.headerInt(Map.of("x-studio-total", "nope"), "x-studio-total"));
    assertEquals(42L, Checks.headerInt(Map.of("x-studio-total", "42"), "x-studio-total"));
    assertNull(Checks.headerInt(Map.of("x-studio-total", "9".repeat(20)), "x-studio-total"));
    assertNull(Checks.headerInt(Map.of("x-studio-total", "9007199254740992"), "x-studio-total"));
    String hash = "A".repeat(64);
    assertEquals(
        List.of("a".repeat(64)), Checks.playerItems(List.of(PlayerSample.fingerprint(hash))));
    assertEquals(
        List.of(Map.of("appid", 730L, "players", 0L, "epochSecond", 10L)),
        Checks.playerItems(List.of(PlayerSample.of(730, 0, 10))));
    assertEquals(
        PlayerSample.of(730, 0, 10).wire(),
        PlayerSample.of(730, 0, Instant.ofEpochSecond(10)).wire());
    assertEquals(
        PlayerSample.of(730, 0, 10).wire(),
        PlayerSample.of(730, 0, Date.from(Instant.ofEpochSecond(10))).wire());
    assertThrows(LudoDbValidationException.class, () -> PlayerSample.of(730, 0, (Date) null));
    assertThrows(LudoDbValidationException.class, () -> PlayerSample.of(730, 0, (Instant) null));
    assertThrows(LudoDbValidationException.class, () -> PlayerSample.of(1, 1, -1));
    assertThrows(LudoDbValidationException.class, () -> PlayerSample.fingerprint("abc"));
    assertThrows(LudoDbValidationException.class, () -> PlayerSample.fingerprint(null));
    assertThrows(LudoDbValidationException.class, () -> Checks.playerItems(null));
    assertThrows(LudoDbValidationException.class, () -> Checks.playerItems(List.of()));
    assertThrows(
        LudoDbValidationException.class,
        () ->
            Checks.playerItems(java.util.Collections.nCopies(101, PlayerSample.fingerprint(hash))));
    assertThrows(LudoDbValidationException.class, () -> Checks.playerItems(List.of(1)));
    assertThrows(LudoDbValidationException.class, () -> Checks.name("  "));
    assertEquals(Studios.VALVE, Checks.name(" Valve "));
    var studioNames = new java.util.HashSet<String>();
    var studioFields = Studios.class.getDeclaredFields();
    for (var field : studioFields) {
      studioNames.add((String) field.get(null));
    }
    assertEquals(studioFields.length, studioNames.size());
    assertEquals("Musical Pig", Studios.MUSICAL_PIG);
    BuildSample build = BuildSample.of(730, 0, "public", 5, "", 9);
    assertEquals(
        List.of(build.wire(), "a".repeat(64)),
        Checks.buildItems(List.of(build, BuildSample.fingerprint(hash))));
    assertEquals(
        build.wire(), BuildSample.of(730, 0, "public", 5, "", Instant.ofEpochSecond(9)).wire());
    assertEquals(
        build.wire(),
        BuildSample.of(730, 0, "public", 5, "", Date.from(Instant.ofEpochSecond(9))).wire());
    assertThrows(LudoDbValidationException.class, () -> Checks.buildItems(List.of(1)));
    assertThrows(LudoDbValidationException.class, () -> BuildSample.of(730, 0, null, 5, "", 9));
    assertThrows(
        LudoDbValidationException.class, () -> BuildSample.of(730, 0, "public", 5, null, 9));
    assertThrows(
        LudoDbValidationException.class,
        () -> BuildSample.of(730, 0, "public", 5, "", (Instant) null));
    assertThrows(
        LudoDbValidationException.class,
        () -> BuildSample.of(730, 0, "public", 5, "", (Date) null));
    assertThrows(IllegalArgumentException.class, () -> Operations.get("missing"));
  }

  @Test
  void licenseNoticeNamesTheOwner() throws Exception {
    String text = Files.readString(Path.of("target/classes/META-INF/LICENSE"));
    assertTrue(text.contains("Apache License"));
    assertTrue(text.contains("Version 2.0, January 2004"));
    assertTrue(text.contains("http://www.apache.org/licenses/"));
    assertEquals(
        "ludodb-sdk\nCopyright 2027 Musical Pig LLC\n",
        Files.readString(Path.of("target/classes/META-INF/NOTICE")));
    try (var files = Files.walk(Path.of("src"))) {
      var missing =
          files
              .filter(path -> path.toString().endsWith(".java"))
              .filter(
                  path -> {
                    try {
                      String head = Files.readString(path);
                      if (head.length() > 900) head = head.substring(0, 900);
                      return !head.contains("Copyright 2027 Musical Pig LLC")
                          || !head.contains("SPDX-License-Identifier: Apache-2.0")
                          || !head.contains(
                              "Licensed under the Apache License, Version 2.0 (the \"License\");");
                    } catch (IOException ex) {
                      return true;
                    }
                  })
              .map(path -> path.getFileName().toString())
              .toList();
      assertEquals(List.of(), missing);
    }
  }

  @Test
  void wireHelpers() {
    assertEquals("", Wire.ticket("not-json")[0]);
    assertEquals("", Wire.ticket("null")[0]);
    assertEquals("", Wire.ticket("[]")[0]);
    assertEquals("", Wire.ticket("1")[0]);
    assertEquals("", Wire.ticket("{\"ticket\":1,\"poll\":2}")[0]);
    assertEquals(
        "https://evil.example",
        Wire.ticket("{\"ticket\":\"../x\",\"poll\":\"https://evil.example\"}")[1]);
    assertEquals("/api/v1/coalesce/abc", Wire.ticket("{\"ticket\":\"abc\"}")[1]);
    assertEquals(
        "/api/v1/coalesce/abc",
        Wire.ticket("{\"ticket\":\"abc\",\"poll\":\"/api/v1/coalesce/abc\"}")[1]);
    assertTrue(!Wire.pending(202, "{\"status\":\"pending\"}"));
    assertTrue(!Wire.pending(200, "{"));
    assertTrue(!Wire.pending(200, "null"));
    assertTrue(!Wire.pending(200, "[]"));
    assertTrue(!Wire.pending(200, "1"));
    assertTrue(!Wire.pending(200, "{\"status\":1}"));
    assertTrue(!Wire.pending(200, "{\"status\":\"ready\"}"));
    assertTrue(Wire.pending(200, "{\"status\":\"pending\"}"));
    assertEquals(true, Wire.parse("{\"ok\":true}", 200, "/p").get("ok").asBoolean());
    assertEquals(
        "invalid_json", assertThrows(LudoDbException.class, () -> Wire.parse("{", 200, "/p")).code);
    LudoDbException parsed = Wire.httpError(404, "{\"error\":\"not_found\"}", "/p");
    assertEquals("not_found", parsed.code);
    LudoDbException empty = Wire.httpError(500, "   ", "/p");
    assertEquals("http_error", empty.code);
    assertEquals("HTTP 500", empty.getMessage());
    assertEquals("boom", Wire.httpError(500, "  boom  ", "/p").getMessage());
    assertEquals("[]", Wire.httpError(500, "[]", "/p").getMessage());
    assertEquals("{}", Wire.httpError(500, "{}", "/p").getMessage());
    assertEquals("null", Wire.httpError(500, "null", "/p").getMessage());
    assertTrue(Wire.httpError(500, "{\"error\":\"\"}", "/p").getMessage().contains("error"));
    assertTrue(Wire.httpError(500, "{\"error\":5}", "/p").getMessage().contains("5"));
    assertEquals(500, Wire.httpError(500, "x".repeat(800), "/p").getMessage().length());
    assertEquals("short", Wire.httpError(500, "short", "/p").getMessage());
    LudoDbException limited = Wire.httpError(429, "{\"error\":\"slow_down\"}", "/p");
    assertTrue(limited instanceof LudoDbRateLimitException);
    assertEquals("slow_down", limited.getMessage());
    assertEquals("HTTP 429", Wire.httpError(429, "", "/p").getMessage());
    assertEquals("HTTP 429", Wire.httpError(429, null, "/p").getMessage());
    assertNull(new LudoDbException("m", 1, "c", "/p", null).body);
    assertEquals(202, new LudoDbBusyException("wait", "/p", "t", "/poll", 202, null).status);
    assertEquals(0, new LudoDbValidationException("bad").status);
    assertNull(new LudoDbRateLimitException("slow", "/p", null).body);
    assertThrows(LudoDbValidationException.class, () -> Wire.write(new Boom()));
    assertEquals("{}", Wire.write(Map.of()));
  }

  @Test
  void clientErrorsFollowAndLocalServer() throws Exception {
    assertThrows(
        LudoDbValidationException.class,
        () -> new LudoDb(null, null, false, null, false, -1, 1, null));
    assertThrows(
        LudoDbValidationException.class,
        () -> new LudoDb(null, null, false, null, false, 0, 0, null));
    assertThrows(
        LudoDbValidationException.class,
        () -> new LudoDb(null, null, false, null, false, 0, 101, null));
    assertThrows(
        LudoDbValidationException.class,
        () -> new LudoDb(null, "   ", false, null, false, 0, 1, null));
    List<Wire.Response> script = new ArrayList<>();
    List<String> urls = new ArrayList<>();
    Wire.Transport transport =
        (method, url, headers, body) -> {
          urls.add(url);
          return script.remove(0);
        };
    script.add(resp(202, "{\"ticket\":\"abc\",\"poll\":\"https://evil.example/x\"}"));
    script.add(resp(500, "{\"error\":\"not_found\"}"));
    script.add(resp(100, ""));
    script.add(resp(200, "{"));
    LudoDb client = new LudoDb(null, null, false, transport, false, 0, 1, millis -> {});
    LudoDbBusyException busy = assertThrows(LudoDbBusyException.class, client::health);
    assertEquals("abc", busy.ticket);
    assertEquals("https://evil.example/x", busy.poll);
    assertEquals(500, assertThrows(LudoDbException.class, client::health).status);
    assertEquals(100, assertThrows(LudoDbException.class, client::health).status);
    assertEquals("invalid_json", assertThrows(LudoDbException.class, client::health).code);

    script.add(resp(202, "{\"ticket\":\"abc\"}"));
    script.add(resp(500, "nope"));
    script.add(resp(100, ""));
    script.add(resp(200, ""));
    LudoDb sheets = new LudoDb(null, null, false, transport, false, 0, 1, millis -> {});
    assertThrows(LudoDbBusyException.class, sheets::exportAppsCsv);
    assertEquals("nope", assertThrows(LudoDbException.class, sheets::exportAppsCsv).getMessage());
    assertEquals(100, assertThrows(LudoDbException.class, sheets::exportAppsCsv).status);
    assertEquals("", sheets.exportAppsCsv());

    script.add(resp(202, "{\"ticket\":\"bad/../x\",\"poll\":\"https://evil.example\"}"));
    script.add(resp(202, "{\"ticket\":\"ticket_1\",\"poll\":\"https://evil.example/steal\"}"));
    script.add(resp(200, "{\"status\":\"pending\",\"ticket\":\"ticket_1\"}"));
    script.add(resp(500, "still-broken"));
    script.add(resp(202, "{\"ticket\":\"ticket_2\"}"));
    script.add(resp(202, "{\"status\":\"pending\"}"));
    script.add(resp(200, "{\"ok\":true}"));
    List<Long> slept = new ArrayList<>();
    LudoDb polling = new LudoDb(null, " custom ", false, transport, true, 0, 2, slept::add);
    assertThrows(LudoDbBusyException.class, polling::health);
    LudoDbException failed = assertThrows(LudoDbException.class, polling::health);
    assertEquals("/api/v1/coalesce/ticket_1", failed.path);
    assertEquals(List.of(0L), slept);
    assertEquals(true, polling.health().ok());
    assertTrue(urls.stream().noneMatch(url -> url.contains("evil.example")));

    Wire.Transport ok = (method, url, headers, body) -> resp(200, "{\"ok\":true}");
    assertEquals(
        true,
        new LudoDb(
                null,
                null,
                false,
                ok,
                true,
                0,
                1,
                millis -> {
                  throw new InterruptedException("nope");
                })
            .health()
            .ok());

    script.add(resp(202, "{\"ticket\":\"only\"}"));
    script.add(resp(200, "{\"status\":\"pending\"}"));
    LudoDb single =
        new LudoDb(
            null,
            null,
            true,
            transport,
            true,
            0,
            1,
            millis -> {
              throw new AssertionError("sleep");
            });
    LudoDbBusyException exhausted = assertThrows(LudoDbBusyException.class, single::policy);
    assertEquals("", exhausted.ticket);
    assertNull(singleUserAgent(single));

    script.add(resp(202, "{\"ticket\":\"low\"}"));
    script.add(resp(100, ""));
    LudoDb low = new LudoDb(null, null, false, transport, true, 0, 1, millis -> {});
    assertEquals(100, assertThrows(LudoDbException.class, low::health).status);

    script.add(resp(202, "{\"ticket\":\"later\"}"));
    script.add(resp(200, "{\"status\":\"pending\"}"));
    script.add(resp(200, "[{\"appid\":730}]", Map.of("x-studio-total", "7")));
    script.add(resp(200, "[{\"appid\":570}]"));
    script.add(resp(200, "[{\"appid\":1}]"));
    LudoDb live = new LudoDb("https://api.ludodb.com/", null, false, transport, true, 0, 3, null);
    assertEquals(7L, live.studio(Studios.VALVE, null).total);
    assertNull(live.studio("Other", Country.US).total);
    assertThrows(LudoDbValidationException.class, () -> live.studio("  ", null));
    assertThrows(LudoDbValidationException.class, () -> live.sceneHeatmap(null, null, -1L));
    assertEquals(1, live.sceneHeatmap(null, null, null).raw().get(0).get("appid").asInt());

    script.add(resp(202, "{\"ticket\":\"nap\"}"));
    script.add(resp(200, "{\"status\":\"pending\"}"));
    LudoDb interrupted =
        new LudoDb(
            null,
            null,
            false,
            transport,
            true,
            0,
            2,
            millis -> {
              throw new InterruptedException("stop");
            });
    assertEquals("interrupted", assertThrows(LudoDbException.class, interrupted::health).code);
    assertTrue(Thread.currentThread().isInterrupted());
    Thread.interrupted();

    Wire.Transport boom =
        (method, url, headers, body) -> {
          throw new IOException((String) null);
        };
    assertEquals(
        "request failed",
        assertThrows(
                LudoDbException.class,
                () -> new LudoDb(null, null, false, boom, false, 0, 1, null).health())
            .getMessage());
    Wire.Transport blank =
        (method, url, headers, body) -> {
          throw new IOException("   ");
        };
    assertEquals(
        "request failed",
        assertThrows(
                LudoDbException.class,
                () -> new LudoDb(null, null, false, blank, false, 0, 1, null).pulse())
            .getMessage());
    Wire.Transport down =
        (method, url, headers, body) -> {
          throw new IOException("down");
        };
    assertEquals(
        "down",
        assertThrows(
                LudoDbException.class,
                () -> new LudoDb(null, null, false, down, false, 0, 1, null).sales())
            .getMessage());
    Wire.Transport stop =
        (method, url, headers, body) -> {
          throw new InterruptedException("stop");
        };
    assertEquals(
        "interrupted",
        assertThrows(
                LudoDbException.class,
                () -> new LudoDb(null, null, false, stop, false, 0, 1, null).updates())
            .code);
    Thread.interrupted();

    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/",
        exchange -> {
          byte[] payload = "{\"ok\":true}".getBytes(StandardCharsets.UTF_8);
          if ("POST".equals(exchange.getRequestMethod())) exchange.getRequestBody().readAllBytes();
          exchange.getResponseHeaders().add("X-Test", "yes");
          exchange.getResponseHeaders().add("X-Test", "also");
          exchange.sendResponseHeaders(200, payload.length);
          try (OutputStream out = exchange.getResponseBody()) {
            out.write(payload);
          }
        });
    server.start();
    try {
      String base = "http://127.0.0.1:" + server.getAddress().getPort();
      LudoDb real = new LudoDb(base, null, false, null, false, 0, 1, null);
      assertEquals(true, real.health().ok());
      PlayerVerifyResponse posted =
          real.verifyIntegrity(List.of(PlayerSample.fingerprint("a".repeat(64))));
      assertEquals(true, posted.field("ok").asBoolean());
    } finally {
      server.stop(0);
    }
    assertThrows(
        LudoDbException.class,
        () -> new LudoDb("http://127.0.0.1:1", null, false, null, false, 0, 1, null).health());
  }

  @Test
  void contentShaHeader() {
    String sha = "d3626ac30a87e6f7a6428233b3c68299976865fa5508e4267c5415c76af7a772";
    assertNull(Checks.contentSha(null));
    assertNull(Checks.contentSha(Map.of()));
    assertNull(Checks.contentSha(Map.of("other", "1")));
    Map<String, String> missing = new HashMap<>();
    missing.put("x-content-sha256", null);
    assertNull(Checks.contentSha(missing));
    Map<String, String> nullKey = new HashMap<>();
    nullKey.put(null, "nope");
    assertNull(Checks.contentSha(nullKey));
    assertNull(Checks.contentSha(Map.of("x-content-sha256", "  ")));
    assertNull(Checks.contentSha(Map.of("x-content-sha256", "ab")));
    assertNull(Checks.contentSha(Map.of("x-content-sha256", "g".repeat(64))));
    assertEquals(
        sha,
        Checks.contentSha(Map.of("X-Content-SHA256", "  " + sha.toUpperCase(Locale.ROOT) + "  ")));

    List<Wire.Response> script = new ArrayList<>();
    Wire.Transport transport = (method, url, headers, body) -> script.remove(0);
    script.add(
        resp(200, "{\"ok\":true}", Map.of("X-Content-SHA256", sha.toUpperCase(Locale.ROOT))));
    script.add(resp(200, "[{\"appid\":730}]", Map.of("X-Content-SHA256", sha)));
    script.add(
        resp(200, "[{\"appid\":730}]", Map.of("X-Content-SHA256", sha, "x-studio-total", "3")));
    script.add(resp(200, "{\"ok\":false}"));
    script.add(resp(200, "appid,name\n", Map.of("X-Content-SHA256", "zz")));
    script.add(resp(200, "appid,name\n", Map.of("X-Content-SHA256", sha)));
    script.add(resp(202, "{\"ticket\":\"t1\"}", Map.of("X-Content-SHA256", "b".repeat(64))));
    script.add(resp(200, "{\"ok\":true}", Map.of("X-Content-SHA256", sha)));
    LudoDb db = new LudoDb(null, null, false, transport, true, 0, 2, millis -> {});
    Health health = db.health();
    assertEquals(sha, health.sha());
    assertEquals(sha, db.sha());
    assertNull(health.field("sha"));
    DocList<AppCard> charts = db.chartsPlayers();
    assertEquals(sha, charts.sha());
    assertNull(charts.get(0).sha());
    LudoDb.StudioResult studio = db.studio("Valve", null);
    assertEquals(sha, studio.sha());
    assertNull(studio.apps.sha());
    assertEquals(3L, studio.total);
    assertNull(db.pulse().sha());
    assertNull(db.sha());
    assertEquals("appid,name\n", db.exportAppsCsv());
    assertNull(db.sha());
    assertEquals("appid,name\n", db.exportAppsCsv());
    assertEquals(sha, db.sha());
    assertEquals(sha, db.health().sha());
    assertEquals(sha, db.sha());
  }

  private static Map<String, Object> mapOf(Object... pairs) {
    var out = new java.util.LinkedHashMap<String, Object>();
    for (int i = 0; i < pairs.length; i += 2) out.put((String) pairs[i], pairs[i + 1]);
    return out;
  }

  private static Wire.Response resp(int status, String text) {
    return resp(status, text, Map.of());
  }

  private static Wire.Response resp(int status, String text, Map<String, String> headers) {
    return new Wire.Response(status, headers, text);
  }

  private static String singleUserAgent(LudoDb client) {
    return null;
  }

  static final class Boom {
    public String getValue() {
      throw new IllegalStateException("no");
    }
  }
}
