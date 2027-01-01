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

/** How full the local rate-limit windows are. Counts are zero when the gate is off. */
public final class RateLimitStatus {
  public final boolean enabled;
  public final int requestsInLastMinute;
  public final int requestsInLast10Seconds;
  public final int distinctTitlesInLastHour;
  public final long cooldownRemainingMs;
  public final int requestsPerMinute;
  public final int burstPer10Seconds;
  public final int distinctTitlesPerHour;
  public final int cooldownSeconds;

  /** {@code wait} or {@code throw}. */
  /** {@link OnLimit#WAIT} or {@link OnLimit#THROW}. */
  public final OnLimit onLimit;

  public RateLimitStatus(
      boolean enabled,
      int requestsInLastMinute,
      int requestsInLast10Seconds,
      int distinctTitlesInLastHour,
      long cooldownRemainingMs,
      int requestsPerMinute,
      int burstPer10Seconds,
      int distinctTitlesPerHour,
      int cooldownSeconds,
      OnLimit onLimit) {
    this.enabled = enabled;
    this.requestsInLastMinute = requestsInLastMinute;
    this.requestsInLast10Seconds = requestsInLast10Seconds;
    this.distinctTitlesInLastHour = distinctTitlesInLastHour;
    this.cooldownRemainingMs = cooldownRemainingMs;
    this.requestsPerMinute = requestsPerMinute;
    this.burstPer10Seconds = burstPer10Seconds;
    this.distinctTitlesPerHour = distinctTitlesPerHour;
    this.cooldownSeconds = cooldownSeconds;
    this.onLimit = onLimit;
  }
}
