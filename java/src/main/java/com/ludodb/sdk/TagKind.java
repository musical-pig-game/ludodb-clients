package com.ludodb.sdk;

/** Tag chart kind. Omit the argument for store tags. */
public enum TagKind {
  /** User tags. */
  USER("user");

  /** Query value. */
  public final String wire;

  TagKind(String wire) {
    this.wire = wire;
  }
}
