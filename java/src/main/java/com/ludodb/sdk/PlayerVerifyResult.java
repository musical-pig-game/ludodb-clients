package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** PlayerVerifyResult fields from the LudoDB API page. {@link #field} reads any other key. */
public final class PlayerVerifyResult extends JsonDoc {
  public PlayerVerifyResult(JsonNode raw) {
    super(raw, "valid", "fingerprint", "appid", "players", "epochSecond", "at", "note");
  }

  public Boolean valid() {
    return JsonValues.bool(node(), "valid");
  }

  public String fingerprint() {
    return JsonValues.text(node(), "fingerprint");
  }

  public Long appid() {
    return JsonValues.lng(node(), "appid");
  }

  public Long players() {
    return JsonValues.lng(node(), "players");
  }

  public Long epochSecond() {
    return JsonValues.lng(node(), "epochSecond");
  }

  public String at() {
    return JsonValues.text(node(), "at");
  }

  public String note() {
    return JsonValues.text(node(), "note");
  }
}
