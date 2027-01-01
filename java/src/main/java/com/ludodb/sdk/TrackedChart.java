package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** TrackedChart fields from the LudoDB API page. {@link #field} reads any other key. */
public final class TrackedChart extends JsonDoc {
  public TrackedChart(JsonNode raw) {
    super(raw, "counts", "titles");
  }

  public List<Long> counts() {
    return JsonValues.longs(node(), "counts");
  }

  public List<TrackedTitle> titles() {
    return JsonValues.objects(node(), "titles", TrackedTitle::new);
  }
}
