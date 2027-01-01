package com.ludodb.sdk;

/** Forecast window. {@link #wire} is the query value. */
public enum Horizon {
  HOURS_24("24h"),
  DAYS_7("7d"),
  DAYS_14("14d"),
  DAYS_21("21d"),
  DAYS_30("30d");

  /** Query value, such as {@code 7d}. */
  public final String wire;

  Horizon(String wire) {
    this.wire = wire;
  }
}
