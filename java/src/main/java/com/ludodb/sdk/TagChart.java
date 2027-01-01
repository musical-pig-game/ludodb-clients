package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** TagChart fields from the LudoDB API page. {@link #field} reads any other key. */
public final class TagChart extends JsonDoc {
  public TagChart(JsonNode raw) {
    super(raw, "titles", "tags");
  }

  public Long titles() {
    return JsonValues.lng(node(), "titles");
  }

  public List<TagRollup> tags() {
    return JsonValues.objects(node(), "tags", TagRollup::new);
  }
}
