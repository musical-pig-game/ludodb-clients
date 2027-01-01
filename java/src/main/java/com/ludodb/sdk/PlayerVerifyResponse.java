package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** PlayerVerifyResponse fields from the LudoDB API page. {@link #field} reads any other key. */
public final class PlayerVerifyResponse extends JsonDoc {
  public PlayerVerifyResponse(JsonNode raw) {
    super(raw, "results");
  }

  public List<PlayerVerifyResult> results() {
    return JsonValues.objects(node(), "results", PlayerVerifyResult::new);
  }
}
