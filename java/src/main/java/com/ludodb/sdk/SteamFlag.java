package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** SteamFlag fields from the LudoDB API page. {@link #field} reads any other key. */
public final class SteamFlag extends JsonDoc {
  public SteamFlag(JsonNode raw) {
    super(raw, "exhausted");
  }

  public Boolean exhausted() {
    return JsonValues.bool(node(), "exhausted");
  }
}
