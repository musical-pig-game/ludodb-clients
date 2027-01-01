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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class PaceTest {
  @Test
  void settings() {
    assertThrows(
        LudoDbValidationException.class, () -> new RateLimit(true, -1, 1, 1, 1, OnLimit.WAIT));
    assertThrows(
        LudoDbValidationException.class,
        () -> new RateLimit(true, 1, 1_000_001, 1, 1, OnLimit.WAIT));
    assertThrows(LudoDbValidationException.class, () -> new RateLimit(true, 1, 1, 1, 1, null));
    RateLimit paced = RateLimit.paced();
    assertTrue(paced.enabled);
    assertEquals(Limits.REQUESTS_PER_MINUTE, paced.requestsPerMinute);
    assertEquals(OnLimit.WAIT, paced.onLimit);
    assertEquals(OnLimit.THROW, new RateLimit(true, 0, 0, 0, 0, OnLimit.THROW).onLimit);
    LudoDb off = new LudoDb();
    assertFalse(off.rateLimitStatus().enabled);
    assertEquals(TicketState.IDLE, off.ticketStatus().state);
    assertNull(off.ticketStatus().ticket);
    LudoDb easy = new LudoDb(RateLimit.paced());
    assertTrue(easy.rateLimitStatus().enabled);
    assertEquals(20, easy.rateLimitStatus().burstPer10Seconds);
    assertEquals(120, easy.rateLimitStatus().distinctTitlesPerHour);
  }

  @Test
  void waitsForBurstAndCooldown() {
    AtomicLong time = new AtomicLong();
    List<Long> slept = new ArrayList<>();
    List<String> calls = new ArrayList<>();
    LudoDb client =
        client(
            (method, url, headers, body) -> {
              calls.add(url);
              return calls.size() == 1
                  ? json(429, "{\"error\":\"slow_down\"}")
                  : json(200, "{\"ok\":true}");
            },
            millis -> slept.add(millis),
            new RateLimit(true, 100, 1, 120, 10, OnLimit.WAIT),
            time::get);
    assertEquals(TicketState.IDLE, client.ticketStatus().state);
    assertEquals(0, client.ticketStatus().waitingMs);
    assertThrows(LudoDbRateLimitException.class, client::health);
    assertEquals(10_000L, client.rateLimitStatus().cooldownRemainingMs);
    assertEquals(1, client.rateLimitStatus().requestsInLastMinute);
    assertEquals(true, client.health().ok());
    assertEquals(List.of(10_000L), slept);
    assertEquals(2, client.rateLimitStatus().requestsInLastMinute);
    assertEquals(1, client.rateLimitStatus().requestsInLast10Seconds);
    assertEquals("health", client.ticketStatus().operation);
    assertFalse(client.ticketStatus().ticketed);
  }

  @Test
  void throwsWhenAskedAndMovesTheClock() {
    AtomicLong time = new AtomicLong();
    List<Long> slept = new ArrayList<>();
    LudoDb client =
        client(
            (method, url, headers, body) -> json(200, "{\"ok\":true}"),
            millis -> {
              slept.add(millis);
              time.addAndGet(millis);
            },
            new RateLimit(true, 2, 2, 120, 10, OnLimit.THROW),
            time::get);
    client.pulse();
    client.policy();
    assertThrows(LudoDbRateLimitException.class, client::sales);
    assertTrue(slept.isEmpty());
    assertEquals(2, client.rateLimitStatus().requestsInLastMinute);
    LudoDb paced =
        client(
            (method, url, headers, body) -> json(200, "{\"ok\":true}"),
            millis -> {
              slept.add(millis);
              time.addAndGet(millis);
            },
            new RateLimit(true, 0, 1, 0, 10, OnLimit.WAIT),
            time::get);
    paced.health();
    paced.health();
    assertEquals(List.of(10_000L), slept);
  }

  @Test
  void distinctTitlesAndZeroWindows() {
    AtomicLong time = new AtomicLong();
    List<Long> slept = new ArrayList<>();
    List<String> urls = new ArrayList<>();
    LudoDb client =
        client(
            (method, url, headers, body) -> {
              urls.add(url);
              return json(200, "{\"ok\":true}");
            },
            millis -> slept.add(millis),
            new RateLimit(true, 0, 0, 1, 10, OnLimit.WAIT),
            time::get);
    client.app(730L, null);
    client.app(730L, null);
    assertTrue(slept.isEmpty());
    assertEquals(1, client.rateLimitStatus().distinctTitlesInLastHour);
    client.app(570L, null);
    assertEquals(List.of(3_600_000L), slept);
    assertEquals(1, client.rateLimitStatus().distinctTitlesInLastHour);
    assertThrows(LudoDbRateLimitException.class, () -> client.appsPlayers(List.of(1L, 2L)));
    assertTrue(urls.stream().noneMatch(url -> url.contains("/apps/players")));
    client.sceneHeatmap(null, null, 730L);
    LudoDb open =
        client(
            (method, url, headers, body) -> json(200, "{\"ok\":true}"),
            millis -> slept.add(millis),
            new RateLimit(true, 1, 0, 0, 0, OnLimit.WAIT),
            time::get);
    open.health();
    open.health();
    assertEquals(60_000L, slept.get(slept.size() - 1));
  }

  @Test
  void zeroCooldownDoesNotPause() {
    List<Long> slept = new ArrayList<>();
    LudoDb client =
        client(
            (method, url, headers, body) -> json(429, ""),
            millis -> slept.add(millis),
            new RateLimit(true, 0, 0, 120, 0, OnLimit.THROW),
            () -> 0L);
    assertThrows(LudoDbRateLimitException.class, client::health);
    assertThrows(LudoDbRateLimitException.class, client::health);
    assertTrue(slept.isEmpty());
    assertEquals(0L, client.rateLimitStatus().cooldownRemainingMs);
  }

  @Test
  void interruptedRateLimitWait() {
    AtomicInteger calls = new AtomicInteger();
    LudoDb client =
        client(
            (method, url, headers, body) -> json(200, "{\"ok\":true}"),
            millis -> {
              throw new InterruptedException("stop");
            },
            new RateLimit(true, 100, 1, 120, 10, OnLimit.WAIT),
            () -> 0L);
    client.health();
    calls.incrementAndGet();
    LudoDbException error = assertThrows(LudoDbException.class, client::health);
    assertEquals("interrupted", error.code);
    assertTrue(Thread.currentThread().isInterrupted());
    Thread.interrupted();
    assertEquals(1, calls.get());
  }

  @Test
  void titleIds() {
    assertTrue(Gate.titleIds(null, null).isEmpty());
    assertEquals(List.of(730L), Gate.titleIds("/api/v1/apps/730", Map.of("cc", "us")));
    assertEquals(
        List.of(730L, 570L), Gate.titleIds("/api/v1/apps/players", Map.of("ids", "730,nope,570")));
    assertEquals(List.of(730L), Gate.titleIds("/api/v1/scene/heatmap", Map.of("appid", 730L)));
    assertTrue(Gate.titleIds("/api/v1/scene/heatmap", Map.of("appid", -1L)).isEmpty());
    assertEquals(List.of(730L), Gate.titleIds("/api/v1/apps/730", Map.of("ids", "730")));
    assertTrue(Gate.titleIds("/api/v1/health", Map.of("appid", "730")).isEmpty());
  }

  @Test
  void ticketWithoutFollow() {
    LudoDb client =
        client(
            (method, url, headers, body) ->
                json(202, "{\"ticket\":\"abc\",\"poll\":\"/api/v1/coalesce/abc\"}"),
            millis -> {},
            RateLimit.off(),
            () -> 0L);
    assertThrows(LudoDbBusyException.class, () -> client.studio(Studios.VALVE, null));
    TicketStatus status = client.ticketStatus();
    assertTrue(status.ticketed);
    assertEquals("abc", status.ticket);
    assertEquals("/api/v1/coalesce/abc", status.poll);
    assertEquals("studio", status.operation);
    assertEquals(0L, status.waitingMs);
    assertEquals(0, status.polls);
    assertEquals(TicketState.OPEN, status.state);
    LudoDb blank =
        client(
            (method, url, headers, body) -> json(202, "{\"ticket\":\"../x\"}"),
            millis -> {},
            null,
            null);
    assertThrows(LudoDbBusyException.class, blank::health);
    assertFalse(blank.ticketStatus().ticketed);
  }

  @Test
  void followReportsWait() {
    List<Wire.Response> script = new ArrayList<>();
    script.add(json(202, "{\"ticket\":\"ticket_1\"}"));
    script.add(json(200, "{\"status\":\"pending\",\"ticket\":\"ticket_1\"}"));
    script.add(json(200, "{\"ok\":true}"));
    List<TicketState> seen = new ArrayList<>();
    LudoDb[] holder = new LudoDb[1];
    holder[0] =
        new LudoDb(
            null,
            null,
            false,
            (method, url, headers, body) -> {
              if (url.contains("coalesce")) {
                seen.add(holder[0].ticketStatus().state);
                assertTrue(holder[0].ticketStatus().polls > 0);
              }
              return script.remove(0);
            },
            true,
            40L,
            3,
            millis -> {},
            RateLimit.off(),
            () -> 0L);
    assertEquals(true, holder[0].health().ok());
    assertEquals(List.of(TicketState.WAITING, TicketState.WAITING), seen);
    TicketStatus status = holder[0].ticketStatus();
    assertEquals("ticket_1", status.ticket);
    assertEquals("/api/v1/coalesce/ticket_1", status.poll);
    assertEquals("health", status.operation);
    assertEquals(40L, status.waitingMs);
    assertEquals(2, status.polls);
    assertEquals(TicketState.READY, status.state);
  }

  @Test
  void pollFailureKeepsTheTicket() {
    List<Wire.Response> failed = new ArrayList<>();
    failed.add(json(202, "{\"ticket\":\"only\"}"));
    failed.add(json(200, "{\"status\":\"pending\"}"));
    LudoDb giveUp =
        new LudoDb(
            null,
            null,
            false,
            (method, url, headers, body) -> failed.remove(0),
            true,
            5L,
            1,
            millis -> {},
            RateLimit.off(),
            () -> 0L);
    assertThrows(LudoDbBusyException.class, giveUp::policy);
    assertEquals(TicketState.OPEN, giveUp.ticketStatus().state);
    assertEquals("only", giveUp.ticketStatus().ticket);
    assertEquals(1, giveUp.ticketStatus().polls);

    List<Wire.Response> broken = new ArrayList<>();
    broken.add(json(202, "{\"ticket\":\"later\"}"));
    broken.add(json(500, "{\"error\":\"not_found\"}"));
    LudoDb http =
        new LudoDb(
            null,
            null,
            false,
            (method, url, headers, body) -> broken.remove(0),
            true,
            0L,
            2,
            millis -> {},
            RateLimit.off(),
            () -> 0L);
    assertEquals(500, assertThrows(LudoDbException.class, http::health).status);
    assertEquals("later", http.ticketStatus().ticket);
    assertEquals(TicketState.OPEN, http.ticketStatus().state);

    AtomicInteger polls = new AtomicInteger();
    LudoDb boom =
        new LudoDb(
            null,
            null,
            false,
            (method, url, headers, body) -> {
              if (polls.incrementAndGet() == 1) return json(202, "{\"ticket\":\"down\"}");
              throw new java.io.IOException("socket");
            },
            true,
            0L,
            2,
            millis -> {},
            null,
            null);
    assertEquals("socket", assertThrows(LudoDbException.class, boom::updates).getMessage());
    assertEquals("down", boom.ticketStatus().ticket);
    assertEquals(TicketState.OPEN, boom.ticketStatus().state);
  }

  private static LudoDb client(
      Wire.Transport transport,
      LudoDb.Sleeper sleeper,
      RateLimit limit,
      java.util.function.LongSupplier now) {
    return new LudoDb(null, null, false, transport, false, 0L, 1, sleeper, limit, now);
  }

  private static Wire.Response json(int status, String text) {
    return new Wire.Response(status, Map.of(), text);
  }
}
