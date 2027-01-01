package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** BuildVerifyResponse fields from the LudoDB API page. {@link #field} reads any other key. */
public final class BuildVerifyResponse extends JsonDoc {
  public BuildVerifyResponse(JsonNode raw) {
    super(raw, "results");
  }

  public List<BuildVerifyResult> results() {
    return JsonValues.objects(node(), "results", BuildVerifyResult::new);
  }
}
