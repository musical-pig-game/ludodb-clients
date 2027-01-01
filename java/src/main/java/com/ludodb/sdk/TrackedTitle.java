package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** TrackedTitle fields from the LudoDB API page. {@link #field} reads any other key. */
public final class TrackedTitle extends JsonDoc {
  public TrackedTitle(JsonNode raw) {
    super(raw, "appid", "name", "currentPlayers");
  }

  public Long appid() {
    return JsonValues.lng(node(), "appid");
  }

  public String name() {
    return JsonValues.text(node(), "name");
  }

  public Long currentPlayers() {
    return JsonValues.lng(node(), "currentPlayers");
  }
}
