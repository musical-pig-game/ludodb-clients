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

import java.time.Instant;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One item for {@link LudoDb#verifyIntegrity}.
 *
 * <p>Use {@link #fingerprint} for a stored hash, or {@link #of} for the app id, player count, and
 * sample time. The constructor is private so a call cannot leave out a field.
 */
public final class PlayerSample {
  private final String fingerprint;
  private final Long appid;
  private final Long players;
  private final Long epochSecond;

  private PlayerSample(String fingerprint, Long appid, Long players, Long epochSecond) {
    this.fingerprint = fingerprint;
    this.appid = appid;
    this.players = players;
    this.epochSecond = epochSecond;
  }

  /** A stored fingerprint. 64 hex characters. */
  public static PlayerSample fingerprint(String value) {
    return new PlayerSample(Checks.fingerprint(value), null, null, null);
  }

  /** App id, player count, and unix seconds. */
  public static PlayerSample of(long appid, long players, long epochSecond) {
    return new PlayerSample(
        null,
        Checks.appId(appid, "id"),
        Checks.appId(players, "players"),
        Checks.appId(epochSecond, "epochSecond"));
  }

  /** App id, player count, and an instant. The instant is sent as unix seconds. */
  public static PlayerSample of(long appid, long players, Instant when) {
    if (when == null) throw new LudoDbValidationException("epochSecond must be a date");
    return of(appid, players, when.getEpochSecond());
  }

  /** App id, player count, and a {@link Date}. The date is sent as unix seconds. */
  public static PlayerSample of(long appid, long players, Date when) {
    if (when == null) throw new LudoDbValidationException("epochSecond must be a date");
    return of(appid, players, when.toInstant());
  }

  Object wire() {
    if (fingerprint != null) return fingerprint;
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("appid", appid);
    body.put("players", players);
    body.put("epochSecond", epochSecond);
    return body;
  }
}
