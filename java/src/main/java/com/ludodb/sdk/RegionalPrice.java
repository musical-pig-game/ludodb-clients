package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** RegionalPrice fields from the LudoDB API page. {@link #field} reads any other key. */
public final class RegionalPrice extends JsonDoc {
  public RegionalPrice(JsonNode raw) {
    super(raw, "cc", "currency", "cents", "initialCents", "discount", "sampledAt");
  }

  public String cc() {
    return JsonValues.text(node(), "cc");
  }

  public String currency() {
    return JsonValues.text(node(), "currency");
  }

  public Long cents() {
    return JsonValues.lng(node(), "cents");
  }

  public Long initialCents() {
    return JsonValues.lng(node(), "initialCents");
  }

  public Long discount() {
    return JsonValues.lng(node(), "discount");
  }

  public String sampledAt() {
    return JsonValues.text(node(), "sampledAt");
  }
}
