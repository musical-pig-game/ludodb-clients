package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** CatalogCounts fields from the LudoDB API page. {@link #field} reads any other key. */
public final class CatalogCounts extends JsonDoc {
  public CatalogCounts(JsonNode raw) {
    super(raw, "titles", "limit", "priced");
  }

  public Long titles() {
    return JsonValues.lng(node(), "titles");
  }

  public Long limit() {
    return JsonValues.lng(node(), "limit");
  }

  public Long priced() {
    return JsonValues.lng(node(), "priced");
  }
}
