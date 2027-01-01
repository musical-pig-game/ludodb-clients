package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** PriceHistory fields from the LudoDB API page. {@link #field} reads any other key. */
public final class PriceHistory extends JsonDoc {
  public PriceHistory(JsonNode raw) {
    super(raw, "appid", "cc", "lowCents", "lowAt", "series");
  }

  public Long appid() {
    return JsonValues.lng(node(), "appid");
  }

  public String cc() {
    return JsonValues.text(node(), "cc");
  }

  public Long lowCents() {
    return JsonValues.lng(node(), "lowCents");
  }

  public String lowAt() {
    return JsonValues.text(node(), "lowAt");
  }

  public List<SeriesPoint> series() {
    return JsonValues.objects(node(), "series", SeriesPoint::new);
  }
}
