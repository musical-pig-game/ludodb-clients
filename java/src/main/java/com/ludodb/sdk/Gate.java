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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.LongSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Local rate-limit windows and the latest coalesce ticket. */
final class Gate {
  private static final long BURST_MS = 10_000L;
  private static final long MINUTE_MS = 60_000L;
  private static final long HOUR_MS = 3_600_000L;
  private static final Pattern APPS = Pattern.compile("/apps/(\\d+)");

  final RateLimit config;
  private final LudoDb.Sleeper sleeper;
  private final LongSupplier now;
  private final List<Long> stamps = new ArrayList<>();
  private final Map<Long, Long> titles = new LinkedHashMap<>();
  private long coolUntil;
  private long offset;
  private TicketStatus snap = new TicketStatus(false, null, null, null, 0L, 0, TicketState.IDLE);
  private long started;

  Gate(RateLimit rateLimit, LudoDb.Sleeper sleeper, LongSupplier now) {
    this.config = rateLimit == null ? RateLimit.off() : rateLimit;
    this.sleeper = sleeper;
    this.now = now == null ? System::currentTimeMillis : now;
  }

  long clock() {
    return now.getAsLong() + offset;
  }

  void sleep(long ms) throws InterruptedException {
    long start = clock();
    sleeper.sleep(ms);
    long moved = clock() - start;
    if (moved < ms) offset += ms - moved;
  }

  void before(String path, Map<String, ?> query) throws InterruptedException {
    if (!config.enabled) return;
    List<Long> ids = titleIds(path, query);
    while (true) {
      long wait = delay(ids);
      if (wait < 0) {
        throw new LudoDbRateLimitException(
            "This call names more titles than distinctTitlesPerHour.", path, null);
      }
      if (wait == 0) {
        mark(ids);
        return;
      }
      if (config.onLimit == OnLimit.THROW) {
        throw new LudoDbRateLimitException(
            "Local rate limit. Retry in " + wait + " ms.", path, null);
      }
      sleep(wait);
    }
  }

  void after(int status) {
    if (!config.enabled) return;
    if (status == 429 && config.cooldownSeconds > 0) {
      coolUntil = clock() + config.cooldownSeconds * 1000L;
    }
  }

  RateLimitStatus status() {
    if (config.enabled) prune(clock());
    long time = clock();
    return new RateLimitStatus(
        config.enabled,
        config.enabled ? stamps.size() : 0,
        config.enabled ? inBurst(time) : 0,
        config.enabled ? titles.size() : 0,
        config.enabled ? Math.max(0L, coolUntil - time) : 0L,
        config.requestsPerMinute,
        config.burstPer10Seconds,
        config.distinctTitlesPerHour,
        config.cooldownSeconds,
        config.onLimit);
  }

  void begin(String operation) {
    snap = new TicketStatus(false, null, null, operation, 0L, 0, TicketState.IDLE);
    started = 0L;
  }

  void waitFor(String ticket, String poll) {
    started = clock();
    snap = new TicketStatus(true, ticket, poll, snap.operation, 0L, 0, TicketState.WAITING);
  }

  void hand(String ticket, String poll) {
    snap = new TicketStatus(true, ticket, poll, snap.operation, 0L, 0, TicketState.OPEN);
  }

  void polled() {
    snap =
        new TicketStatus(
            snap.ticketed,
            snap.ticket,
            snap.poll,
            snap.operation,
            elapsed(),
            snap.polls + 1,
            TicketState.WAITING);
  }

  void ready() {
    snap =
        new TicketStatus(
            snap.ticketed,
            snap.ticket,
            snap.poll,
            snap.operation,
            elapsed(),
            snap.polls,
            TicketState.READY);
  }

  void open() {
    snap =
        new TicketStatus(
            snap.ticketed,
            snap.ticket,
            snap.poll,
            snap.operation,
            elapsed(),
            snap.polls,
            TicketState.OPEN);
  }

  TicketStatus ticketStatus() {
    if (snap.state == TicketState.WAITING) {
      return new TicketStatus(
          snap.ticketed,
          snap.ticket,
          snap.poll,
          snap.operation,
          elapsed(),
          snap.polls,
          TicketState.WAITING);
    }
    return snap;
  }

  static List<Long> titleIds(String path, Map<String, ?> query) {
    LinkedHashSet<Long> found = new LinkedHashSet<>();
    Matcher match = APPS.matcher(path == null ? "" : path);
    if (match.find()) found.add(Long.parseLong(match.group(1)));
    if (query != null) {
      Object raw = query.get("ids");
      if (raw instanceof String text) {
        for (String part : text.split(",")) {
          if (part.matches("\\d+")) found.add(Long.parseLong(part));
        }
      }
      Object appid = query.get("appid");
      if (appid instanceof Long value && value >= 0) found.add(value);
    }
    return new ArrayList<>(found);
  }

  private long elapsed() {
    return Math.max(0L, clock() - started);
  }

  private long delay(List<Long> ids) {
    long time = clock();
    prune(time);
    long wait = Math.max(0L, coolUntil - time);
    wait = Math.max(wait, windowWait(time, config.burstPer10Seconds, BURST_MS));
    wait = Math.max(wait, windowWait(time, config.requestsPerMinute, MINUTE_MS));
    long titlesWait = titleWait(time, ids);
    if (titlesWait < 0) return titlesWait;
    return Math.max(wait, titlesWait);
  }

  private long windowWait(long time, int limit, long span) {
    if (limit <= 0) return 0L;
    long start = time - span;
    int count = 0;
    long oldest = Long.MAX_VALUE;
    for (long ts : stamps) {
      if (ts > start) {
        count += 1;
        if (ts < oldest) oldest = ts;
      }
    }
    if (count < limit) return 0L;
    return oldest + span - time;
  }

  private int inBurst(long time) {
    long start = time - BURST_MS;
    int count = 0;
    for (long ts : stamps) if (ts > start) count += 1;
    return count;
  }

  private long titleWait(long time, List<Long> ids) {
    if (config.distinctTitlesPerHour <= 0 || ids.isEmpty()) return 0L;
    List<Long> fresh = new ArrayList<>();
    for (Long id : ids) if (!titles.containsKey(id)) fresh.add(id);
    if (fresh.isEmpty()) return 0L;
    if (fresh.size() > config.distinctTitlesPerHour) return -1L;
    if (titles.size() + fresh.size() <= config.distinctTitlesPerHour) return 0L;
    int overflow = titles.size() + fresh.size() - config.distinctTitlesPerHour;
    List<Long> oldest = new ArrayList<>(titles.values());
    oldest.sort(Long::compare);
    return oldest.get(overflow - 1) + HOUR_MS - time;
  }

  private void mark(List<Long> ids) {
    long time = clock();
    stamps.add(time);
    for (Long id : ids) titles.put(id, time);
  }

  private void prune(long time) {
    stamps.removeIf(ts -> time - ts >= MINUTE_MS);
    titles.entrySet().removeIf(entry -> time - entry.getValue() >= HOUR_MS);
  }
}
