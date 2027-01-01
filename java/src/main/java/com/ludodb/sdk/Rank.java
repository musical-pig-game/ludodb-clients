package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** Rank fields from the LudoDB API page. {@link #field} reads any other key. */
public final class Rank extends JsonDoc {
  public Rank(JsonNode raw) {
    super(raw, "appid", "rank", "onLadder", "ladderMs", "band");
  }

  public Long appid() {
    return JsonValues.lng(node(), "appid");
  }

  public Long rank() {
    return JsonValues.lng(node(), "rank");
  }

  public Boolean onLadder() {
    return JsonValues.bool(node(), "onLadder");
  }

  public Long ladderMs() {
    return JsonValues.lng(node(), "ladderMs");
  }

  public String band() {
    return JsonValues.text(node(), "band");
  }
}
