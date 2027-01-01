package com.ludodb.sdk;

/** Published API budget. Client gates copy these unless a caller passes a tighter number. */
public final class Limits {
  public static final int REQUESTS_PER_MINUTE = 120;
  public static final int BURST_PER_10_SECONDS = 20;
  public static final int DISTINCT_TITLES_PER_HOUR = 120;
  public static final int COOLDOWN_SECONDS = 10;
  public static final int MAX_COUNT = 1_000_000;

  public Limits() {}
}
