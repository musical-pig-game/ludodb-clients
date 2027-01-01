package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** FingerprintRow fields from the LudoDB API page. {@link #field} reads any other key. */
public final class FingerprintRow extends JsonDoc {
  public FingerprintRow(JsonNode raw) {
    super(raw, "fingerprint", "appid", "players", "epochSecond", "at", "note");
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
