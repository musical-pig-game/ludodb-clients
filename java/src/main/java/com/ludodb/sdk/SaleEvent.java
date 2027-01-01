package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** SaleEvent fields from the LudoDB API page. {@link #field} reads any other key. */
public final class SaleEvent extends JsonDoc {
  public SaleEvent(JsonNode raw) {
    super(raw, "name", "kind", "starts", "ends", "source");
  }

  public String name() {
    return JsonValues.text(node(), "name");
  }

  public String kind() {
    return JsonValues.text(node(), "kind");
  }

  public String starts() {
    return JsonValues.text(node(), "starts");
  }

  public String ends() {
    return JsonValues.text(node(), "ends");
  }

  public String source() {
    return JsonValues.text(node(), "source");
  }
}
