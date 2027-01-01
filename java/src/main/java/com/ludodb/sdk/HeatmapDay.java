package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** HeatmapDay fields from the LudoDB API page. {@link #field} reads any other key. */
public final class HeatmapDay extends JsonDoc {
  public HeatmapDay(JsonNode raw) {
    super(raw, "date", "mean", "peak");
  }

  public String date() {
    return JsonValues.text(node(), "date");
  }

  public Long mean() {
    return JsonValues.lng(node(), "mean");
  }

  public Long peak() {
    return JsonValues.lng(node(), "peak");
  }
}
