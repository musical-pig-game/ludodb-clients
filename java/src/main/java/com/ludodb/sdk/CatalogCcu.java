package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** CatalogCcu fields from the LudoDB API page. {@link #field} reads any other key. */
public final class CatalogCcu extends JsonDoc {
  public CatalogCcu(JsonNode raw) {
    super(raw, "current", "sampledAt", "series");
  }

  public Long current() {
    return JsonValues.lng(node(), "current");
  }

  public String sampledAt() {
    return JsonValues.text(node(), "sampledAt");
  }

  public List<SeriesPoint> series() {
    return JsonValues.objects(node(), "series", SeriesPoint::new);
  }
}
