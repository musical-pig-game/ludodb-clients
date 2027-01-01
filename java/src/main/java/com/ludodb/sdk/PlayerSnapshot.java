package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** PlayerSnapshot fields from the LudoDB API page. {@link #field} reads any other key. */
public final class PlayerSnapshot extends JsonDoc {
  public PlayerSnapshot(JsonNode raw) {
    super(raw, "appid", "current", "sampledAt");
  }

  public Long appid() {
    return JsonValues.lng(node(), "appid");
  }

  public Long current() {
    return JsonValues.lng(node(), "current");
  }

  public String sampledAt() {
    return JsonValues.text(node(), "sampledAt");
  }
}
