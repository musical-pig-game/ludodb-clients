package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** Reviews fields from the LudoDB API page. {@link #field} reads any other key. */
public final class Reviews extends JsonDoc {
  public Reviews(JsonNode raw) {
    super(raw, "recent", "language", "languageCode", "languageLabel");
  }

  public ReviewBucket recent() {
    return JsonValues.obj(node(), "recent", ReviewBucket::new);
  }

  public ReviewBucket language() {
    return JsonValues.obj(node(), "language", ReviewBucket::new);
  }

  public String languageCode() {
    return JsonValues.text(node(), "languageCode");
  }

  public String languageLabel() {
    return JsonValues.text(node(), "languageLabel");
  }
}
