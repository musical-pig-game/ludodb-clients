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

/**
 * Local budget for one client.
 *
 * <p>{@link #paced()} waits inside the published limits. {@link #off()} sends immediately. The
 * constructor takes the same numbers when you want a tighter cap.
 */
public final class RateLimit {
  public final boolean enabled;
  public final int requestsPerMinute;
  public final int burstPer10Seconds;
  public final int distinctTitlesPerHour;
  public final int cooldownSeconds;

  /** {@link OnLimit#WAIT} sleeps until the call fits. {@link OnLimit#THROW} refuses first. */
  public final OnLimit onLimit;

  /** Published budget. The client waits instead of sending. */
  public static RateLimit paced() {
    return new RateLimit(
        true,
        Limits.REQUESTS_PER_MINUTE,
        Limits.BURST_PER_10_SECONDS,
        Limits.DISTINCT_TITLES_PER_HOUR,
        Limits.COOLDOWN_SECONDS,
        OnLimit.WAIT);
  }

  /** Send immediately. The server can still answer 429. */
  public static RateLimit off() {
    return new RateLimit(
        false,
        Limits.REQUESTS_PER_MINUTE,
        Limits.BURST_PER_10_SECONDS,
        Limits.DISTINCT_TITLES_PER_HOUR,
        Limits.COOLDOWN_SECONDS,
        OnLimit.WAIT);
  }

  /**
   * @param enabled when false, calls are sent immediately
   * @param requestsPerMinute requests in a rolling minute; {@code 0} turns the window off
   * @param burstPer10Seconds requests in any 10 seconds; {@code 0} turns the window off
   * @param distinctTitlesPerHour distinct title ids in a rolling hour; {@code 0} turns it off
   * @param cooldownSeconds pause after HTTP 429; {@code 0} adds no extra pause
   * @param onLimit {@link OnLimit#WAIT} or {@link OnLimit#THROW}
   */
  public RateLimit(
      boolean enabled,
      int requestsPerMinute,
      int burstPer10Seconds,
      int distinctTitlesPerHour,
      int cooldownSeconds,
      OnLimit onLimit) {
    this.enabled = enabled;
    this.requestsPerMinute = count(requestsPerMinute, "requestsPerMinute");
    this.burstPer10Seconds = count(burstPer10Seconds, "burstPer10Seconds");
    this.distinctTitlesPerHour = count(distinctTitlesPerHour, "distinctTitlesPerHour");
    this.cooldownSeconds = count(cooldownSeconds, "cooldownSeconds");
    if (onLimit == null) {
      throw new LudoDbValidationException("onLimit is required");
    }
    this.onLimit = onLimit;
  }

  private static int count(int number, String label) {
    if (number < 0 || number > Limits.MAX_COUNT) {
      throw new LudoDbValidationException(label + " must be an integer from 0 to 1000000");
    }
    return number;
  }
}
