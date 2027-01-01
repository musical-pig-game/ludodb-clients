package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** Pulse fields from the LudoDB API page. {@link #field} reads any other key. */
public final class Pulse extends JsonDoc {
  public Pulse(JsonNode raw) {
    super(
        raw, "comingSoon", "updated", "mostPlayed", "topRated", "deals", "gems", "moving", "week");
  }

  public List<PulseCard> comingSoon() {
    return JsonValues.objects(node(), "comingSoon", PulseCard::new);
  }

  public List<PulseCard> updated() {
    return JsonValues.objects(node(), "updated", PulseCard::new);
  }

  public List<PulseCard> mostPlayed() {
    return JsonValues.objects(node(), "mostPlayed", PulseCard::new);
  }

  public List<PulseCard> topRated() {
    return JsonValues.objects(node(), "topRated", PulseCard::new);
  }

  public List<PulseCard> deals() {
    return JsonValues.objects(node(), "deals", PulseCard::new);
  }

  public List<PulseCard> gems() {
    return JsonValues.objects(node(), "gems", PulseCard::new);
  }

  public List<PulseCard> moving() {
    return JsonValues.objects(node(), "moving", PulseCard::new);
  }

  public List<PulseCard> week() {
    return JsonValues.objects(node(), "week", PulseCard::new);
  }
}
