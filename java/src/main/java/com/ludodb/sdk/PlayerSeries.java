package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** PlayerSeries fields from the LudoDB API page. {@link #field} reads any other key. */
public final class PlayerSeries extends JsonDoc {
  public PlayerSeries(JsonNode raw) {
    super(
        raw,
        "appid",
        "current",
        "peak24h",
        "peakAll",
        "intervalMs",
        "sampledAt",
        "steam",
        "gapFill",
        "onLadder",
        "rank",
        "ladderMs",
        "series");
  }

  public Long appid() {
    return JsonValues.lng(node(), "appid");
  }

  public Long current() {
    return JsonValues.lng(node(), "current");
  }

  public Long peak24h() {
    return JsonValues.lng(node(), "peak24h");
  }

  public Long peakAll() {
    return JsonValues.lng(node(), "peakAll");
  }

  public Long intervalMs() {
    return JsonValues.lng(node(), "intervalMs");
  }

  public String sampledAt() {
    return JsonValues.text(node(), "sampledAt");
  }

  public SteamFlag steam() {
    return JsonValues.obj(node(), "steam", SteamFlag::new);
  }

  public GapFill gapFill() {
    return JsonValues.obj(node(), "gapFill", GapFill::new);
  }

  public Boolean onLadder() {
    return JsonValues.bool(node(), "onLadder");
  }

  public Long rank() {
    return JsonValues.lng(node(), "rank");
  }

  public Long ladderMs() {
    return JsonValues.lng(node(), "ladderMs");
  }

  public List<SeriesPoint> series() {
    return JsonValues.objects(node(), "series", SeriesPoint::new);
  }
}
