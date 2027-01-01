package com.ludodb.sdk;

/** Released-title lookback. {@link #wire()} is the query value. */
public enum Lookback {
  DAYS_7(7),
  DAYS_30(30),
  DAYS_90(90),
  DAYS_182(182),
  DAYS_365(365);

  /** Day count, such as 90. */
  public final int days;

  Lookback(int days) {
    this.days = days;
  }

  /** Query value, such as {@code 90}. */
  public String wire() {
    return Integer.toString(days);
  }
}
