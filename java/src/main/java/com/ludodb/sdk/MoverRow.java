package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** MoverRow fields from the LudoDB API page. {@link #field} reads any other key. */
public final class MoverRow extends JsonDoc {
  public MoverRow(JsonNode raw) {
    super(
        raw,
        "appid",
        "name",
        "headerImage",
        "currentPlayers",
        "expected",
        "residualPct",
        "delta24h",
        "steamDeck",
        "mature",
        "reviewPositive",
        "reviewNegative",
        "reviewDelta");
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

  public Long currentPlayers() {
    return JsonValues.lng(node(), "currentPlayers");
  }

  public Long expected() {
    return JsonValues.lng(node(), "expected");
  }

  public Double residualPct() {
    return JsonValues.dbl(node(), "residualPct");
  }

  public Long delta24h() {
    return JsonValues.lng(node(), "delta24h");
  }

  public String steamDeck() {
    return JsonValues.text(node(), "steamDeck");
  }

  public Boolean mature() {
    return JsonValues.bool(node(), "mature");
  }

  public Long reviewPositive() {
    return JsonValues.lng(node(), "reviewPositive");
  }

  public Long reviewNegative() {
    return JsonValues.lng(node(), "reviewNegative");
  }

  public Long reviewDelta() {
    return JsonValues.lng(node(), "reviewDelta");
  }
}
