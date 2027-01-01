package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** GapFill fields from the LudoDB API page. {@link #field} reads any other key. */
public final class GapFill extends JsonDoc {
  public GapFill(JsonNode raw) {
    super(raw, "active", "since", "series");
  }

  public Boolean active() {
    return JsonValues.bool(node(), "active");
  }

  public String since() {
    return JsonValues.text(node(), "since");
  }

  public List<SeriesPoint> series() {
    return JsonValues.objects(node(), "series", SeriesPoint::new);
  }
}
