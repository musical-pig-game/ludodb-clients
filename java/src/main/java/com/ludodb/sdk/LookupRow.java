package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** LookupRow fields from the LudoDB API page. {@link #field} reads any other key. */
public final class LookupRow extends JsonDoc {
  public LookupRow(JsonNode raw) {
    super(
        raw, "appid", "name", "headerImage", "hits", "firstAt", "lastAt", "hours", "peakHourHits");
  }

  public Long appid() {
    return JsonValues.lng(node(), "appid");
  }

  public String name() {
    return JsonValues.text(node(), "name");
  }

  public String headerImage() {
    return JsonValues.text(node(), "headerImage");
  }

  public Long hits() {
    return JsonValues.lng(node(), "hits");
  }

  public String firstAt() {
    return JsonValues.text(node(), "firstAt");
  }

  public String lastAt() {
    return JsonValues.text(node(), "lastAt");
  }

  public Long hours() {
    return JsonValues.lng(node(), "hours");
  }

  public Long peakHourHits() {
    return JsonValues.lng(node(), "peakHourHits");
  }
}
