package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** ReviewBucket fields from the LudoDB API page. {@link #field} reads any other key. */
public final class ReviewBucket extends JsonDoc {
  public ReviewBucket(JsonNode raw) {
    super(raw, "desc", "total", "positive", "negative");
  }

  public String desc() {
    return JsonValues.text(node(), "desc");
  }

  public Long total() {
    return JsonValues.lng(node(), "total");
  }

  public Long positive() {
    return JsonValues.lng(node(), "positive");
  }

  public Long negative() {
    return JsonValues.lng(node(), "negative");
  }
}
