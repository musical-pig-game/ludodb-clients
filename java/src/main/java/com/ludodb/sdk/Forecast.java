package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** Forecast fields from the LudoDB API page. {@link #field} reads any other key. */
public final class Forecast extends JsonDoc {
  public Forecast(JsonNode raw) {
    super(raw, "ok", "horizonHours", "lines", "mapePct", "missPct", "trajectory", "peak", "model");
  }

  public Boolean ok() {
    return JsonValues.bool(node(), "ok");
  }

  public Long horizonHours() {
    return JsonValues.lng(node(), "horizonHours");
  }

  public ForecastLines lines() {
    return JsonValues.obj(node(), "lines", ForecastLines::new);
  }

  public Double mapePct() {
    return JsonValues.dbl(node(), "mapePct");
  }

  public Double missPct() {
    return JsonValues.dbl(node(), "missPct");
  }

  public String trajectory() {
    return JsonValues.text(node(), "trajectory");
  }

  public ForecastPeak peak() {
    return JsonValues.obj(node(), "peak", ForecastPeak::new);
  }

  public ForecastModel model() {
    return JsonValues.obj(node(), "model", ForecastModel::new);
  }
}
