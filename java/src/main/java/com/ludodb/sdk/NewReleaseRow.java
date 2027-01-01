package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** NewReleaseRow fields from the LudoDB API page. {@link #field} reads any other key. */
public final class NewReleaseRow extends JsonDoc {
  public NewReleaseRow(JsonNode raw) {
    super(raw, "appid", "name", "releaseDate", "currentPlayers");
  }

  public Long appid() {
    return JsonValues.lng(node(), "appid");
  }

  public String name() {
    return JsonValues.text(node(), "name");
  }

  public String releaseDate() {
    return JsonValues.text(node(), "releaseDate");
  }

  public Long currentPlayers() {
    return JsonValues.lng(node(), "currentPlayers");
  }
}
