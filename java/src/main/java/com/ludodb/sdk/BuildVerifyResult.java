package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** BuildVerifyResult fields from the LudoDB API page. {@link #field} reads any other key. */
public final class BuildVerifyResult extends JsonDoc {
  public BuildVerifyResult(JsonNode raw) {
    super(
        raw,
        "valid",
        "fingerprint",
        "appid",
        "depot",
        "branch",
        "buildId",
        "manifest",
        "epochSecond",
        "at",
        "note");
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

  public Long depot() {
    return JsonValues.lng(node(), "depot");
  }

  public String branch() {
    return JsonValues.text(node(), "branch");
  }

  public Long buildId() {
    return JsonValues.lng(node(), "buildId");
  }

  public String manifest() {
    return JsonValues.text(node(), "manifest");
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
