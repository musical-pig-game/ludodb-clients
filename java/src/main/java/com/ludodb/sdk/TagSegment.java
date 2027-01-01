package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** TagSegment fields from the LudoDB API page. {@link #field} reads any other key. */
public final class TagSegment extends JsonDoc {
  public TagSegment(JsonNode raw) {
    super(raw, "name", "titles", "share");
  }

  public String name() {
    return JsonValues.text(node(), "name");
  }

  public Long titles() {
    return JsonValues.lng(node(), "titles");
  }

  public Double share() {
    return JsonValues.dbl(node(), "share");
  }
}
