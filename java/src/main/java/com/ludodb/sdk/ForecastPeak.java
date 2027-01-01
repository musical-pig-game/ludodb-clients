package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** ForecastPeak fields from the LudoDB API page. {@link #field} reads any other key. */
public final class ForecastPeak extends JsonDoc {
  public ForecastPeak(JsonNode raw) {
    super(raw, "t", "v");
  }

  public Long t() {
    return JsonValues.lng(node(), "t");
  }

  public Long v() {
    return JsonValues.lng(node(), "v");
  }
}
