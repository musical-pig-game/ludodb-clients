package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** UpcomingRow fields from the LudoDB API page. {@link #field} reads any other key. */
public final class UpcomingRow extends JsonDoc {
  public UpcomingRow(JsonNode raw) {
    super(raw, "appid", "name", "comingSoon", "releaseDate");
  }

  public Long appid() {
    return JsonValues.lng(node(), "appid");
  }

  public String name() {
    return JsonValues.text(node(), "name");
  }

  public Boolean comingSoon() {
    return JsonValues.bool(node(), "comingSoon");
  }

  public String releaseDate() {
    return JsonValues.text(node(), "releaseDate");
  }
}
