package com.ludodb.sdk;

/** Tag chart set. Omit the argument for the player ladder. */
public enum TagScope {
  /** Full catalog. */
  CATALOG("catalog");

  /** Query value. */
  public final String wire;

  TagScope(String wire) {
    this.wire = wire;
  }
}
