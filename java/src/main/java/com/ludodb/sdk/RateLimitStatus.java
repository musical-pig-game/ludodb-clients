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
