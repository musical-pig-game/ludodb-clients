package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** TagRollup fields from the LudoDB API page. {@link #field} reads any other key. */
public final class TagRollup extends JsonDoc {
  public TagRollup(JsonNode raw) {
    super(raw, "name", "titles", "share", "rest", "segments");
  }

  public String name() {
    return JsonValues.text(node(), "name");
  }

  public Long titles() {
    return JsonValues.lng(node(), "titles");
  }

  public Double share() {
    return JsonValues.dbl(node(), "share");
  }

  public Long rest() {
    return JsonValues.lng(node(), "rest");
  }

  public List<TagSegment> segments() {
    return JsonValues.objects(node(), "segments", TagSegment::new);
  }
}
