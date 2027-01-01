package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** ForecastModel fields from the LudoDB API page. {@link #field} reads any other key. */
public final class ForecastModel extends JsonDoc {
  public ForecastModel(JsonNode raw) {
    super(raw, "now", "daily", "sigma", "mapePct", "season", "trajectory", "kind");
  }

  public Long now() {
    return JsonValues.lng(node(), "now");
  }

  public Long daily() {
    return JsonValues.lng(node(), "daily");
  }

  public Long sigma() {
    return JsonValues.lng(node(), "sigma");
  }

  public Double mapePct() {
    return JsonValues.dbl(node(), "mapePct");
  }

  public String season() {
    return JsonValues.text(node(), "season");
  }

  public String trajectory() {
    return JsonValues.text(node(), "trajectory");
  }

  public String kind() {
    return JsonValues.text(node(), "kind");
  }
}
