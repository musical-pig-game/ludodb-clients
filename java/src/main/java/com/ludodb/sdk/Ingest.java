package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** Ingest fields from the LudoDB API page. {@link #field} reads any other key. */
public final class Ingest extends JsonDoc {
  public Ingest(JsonNode raw) {
    super(raw, "kind", "count", "fingerprint", "note", "at");
  }

  public String kind() {
    return JsonValues.text(node(), "kind");
  }

  public Long count() {
    return JsonValues.lng(node(), "count");
  }

  public String fingerprint() {
    return JsonValues.text(node(), "fingerprint");
  }

  public String note() {
    return JsonValues.text(node(), "note");
  }

  public String at() {
    return JsonValues.text(node(), "at");
  }
}
