package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** BuildRow fields from the LudoDB API page. {@link #field} reads any other key. */
public final class BuildRow extends JsonDoc {
  public BuildRow(JsonNode raw) {
    super(
        raw,
        "buildId",
        "branch",
        "description",
        "timeUpdated",
        "depot",
        "manifest",
        "epochSecond",
        "fingerprint");
  }

  public Long buildId() {
    return JsonValues.lng(node(), "buildId");
  }

  public String branch() {
    return JsonValues.text(node(), "branch");
  }

  public String description() {
    return JsonValues.text(node(), "description");
  }

  public String timeUpdated() {
    return JsonValues.text(node(), "timeUpdated");
  }

  public Long depot() {
    return JsonValues.lng(node(), "depot");
  }

  public String manifest() {
    return JsonValues.text(node(), "manifest");
  }

  public Long epochSecond() {
    return JsonValues.lng(node(), "epochSecond");
  }

  public String fingerprint() {
    return JsonValues.text(node(), "fingerprint");
  }
}
