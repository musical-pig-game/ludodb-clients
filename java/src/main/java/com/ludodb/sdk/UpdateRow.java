package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** UpdateRow fields from the LudoDB API page. {@link #field} reads any other key. */
public final class UpdateRow extends JsonDoc {
  public UpdateRow(JsonNode raw) {
    super(raw, "appid", "name", "buildId", "branch", "at");
  }

  public Long appid() {
    return JsonValues.lng(node(), "appid");
  }

  public String name() {
    return JsonValues.text(node(), "name");
  }

  public Long buildId() {
    return JsonValues.lng(node(), "buildId");
  }

  public String branch() {
    return JsonValues.text(node(), "branch");
  }

  public String at() {
    return JsonValues.text(node(), "at");
  }
}
