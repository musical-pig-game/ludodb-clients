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
 * One item for {@link LudoDb#verifyBuilds}.
 *
 * <p>Use {@link #fingerprint} for a stored hash, or {@link #of} for the stored build fields. The
 * constructor is private so a call cannot leave out a field.
 */
public final class BuildSample {
  private final String fingerprint;
  private final Long appid;
  private final Long depot;
  private final String branch;
  private final Long buildId;
  private final String manifest;
  private final Long epochSecond;

  private BuildSample(
      String fingerprint,
      Long appid,
      Long depot,
      String branch,
      Long buildId,
      String manifest,
      Long epochSecond) {
    this.fingerprint = fingerprint;
    this.appid = appid;
    this.depot = depot;
    this.branch = branch;
    this.buildId = buildId;
    this.manifest = manifest;
    this.epochSecond = epochSecond;
  }

  /** A stored fingerprint. 64 hex characters. */
  public static BuildSample fingerprint(String value) {
    return new BuildSample(Checks.fingerprint(value), null, null, null, null, null, null);
  }

  /** Stored build fields. {@code manifest} may be empty. {@code epochSecond} is unix seconds. */
  public static BuildSample of(
      long appid, long depot, String branch, long buildId, String manifest, long epochSecond) {
    requireText(branch, manifest);
    return new BuildSample(
        null,
        Checks.appId(appid, "id"),
        Checks.appId(depot, "depot"),
        branch,
        Checks.appId(buildId, "buildId"),
        manifest,
        Checks.appId(epochSecond, "epochSecond"));
  }

  /** Same fields. The instant is sent as unix seconds. */
  public static BuildSample of(
      long appid, long depot, String branch, long buildId, String manifest, Instant when) {
    if (when == null) throw new LudoDbValidationException("epochSecond must be a date");
    return of(appid, depot, branch, buildId, manifest, when.getEpochSecond());
  }

  /** Same fields. The {@link Date} is sent as unix seconds. */
  public static BuildSample of(
      long appid, long depot, String branch, long buildId, String manifest, Date when) {
    if (when == null) throw new LudoDbValidationException("epochSecond must be a date");
    return of(appid, depot, branch, buildId, manifest, when.toInstant());
  }

  private static void requireText(String branch, String manifest) {
    if (branch == null || manifest == null) {
      throw new LudoDbValidationException("branch and manifest must be strings");
    }
  }

  Object wire() {
    if (fingerprint != null) return fingerprint;
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("appid", appid);
    body.put("depot", depot);
    body.put("branch", branch);
    body.put("buildId", buildId);
    body.put("manifest", manifest);
    body.put("epochSecond", epochSecond);
    return body;
  }
}
