package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** ChartDealRow fields from the LudoDB API page. {@link #field} reads any other key. */
public final class ChartDealRow extends JsonDoc {
  public ChartDealRow(JsonNode raw) {
    super(raw, "appid", "name", "priceCents", "priceInitialCents");
  }

  public Long appid() {
    return JsonValues.lng(node(), "appid");
  }

  public String name() {
    return JsonValues.text(node(), "name");
  }

  public Long priceCents() {
    return JsonValues.lng(node(), "priceCents");
  }

  public Long priceInitialCents() {
    return JsonValues.lng(node(), "priceInitialCents");
  }
}
