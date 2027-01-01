package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** RegionSku fields from the LudoDB API page. {@link #field} reads any other key. */
public final class RegionSku extends JsonDoc {
  public RegionSku(JsonNode raw) {
    super(raw, "cc", "available", "reason");
  }

  public String cc() {
    return JsonValues.text(node(), "cc");
  }

  public Boolean available() {
    return JsonValues.bool(node(), "available");
  }

  public String reason() {
    return JsonValues.text(node(), "reason");
  }
}
