package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** ForecastLines fields from the LudoDB API page. {@link #field} reads any other key. */
public final class ForecastLines extends JsonDoc {
  public ForecastLines(JsonNode raw) {
    super(raw, "fit", "low", "likely", "high", "tags");
  }

  public List<SeriesPoint> fit() {
    return JsonValues.objects(node(), "fit", SeriesPoint::new);
  }

  public List<SeriesPoint> low() {
    return JsonValues.objects(node(), "low", SeriesPoint::new);
  }

  public List<SeriesPoint> likely() {
    return JsonValues.objects(node(), "likely", SeriesPoint::new);
  }

  public List<SeriesPoint> high() {
    return JsonValues.objects(node(), "high", SeriesPoint::new);
  }

  public List<SeriesPoint> tags() {
    return JsonValues.objects(node(), "tags", SeriesPoint::new);
  }
}
