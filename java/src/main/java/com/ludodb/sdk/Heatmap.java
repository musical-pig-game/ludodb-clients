package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** Heatmap fields from the LudoDB API page. {@link #field} reads any other key. */
public final class Heatmap extends JsonDoc {
  public Heatmap(JsonNode raw) {
    super(raw, "label", "titles", "from", "to", "days");
  }

  public String label() {
    return JsonValues.text(node(), "label");
  }

  public Long titles() {
    return JsonValues.lng(node(), "titles");
  }

  public String from() {
    return JsonValues.text(node(), "from");
  }

  public String to() {
    return JsonValues.text(node(), "to");
  }

  public List<HeatmapDay> days() {
    return JsonValues.objects(node(), "days", HeatmapDay::new);
  }
}
