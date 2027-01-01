package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** CoalescePending fields from the LudoDB API page. {@link #field} reads any other key. */
public final class CoalescePending extends JsonDoc {
  public CoalescePending(JsonNode raw) {
    super(raw, "status", "ticket");
  }

  public String status() {
    return JsonValues.text(node(), "status");
  }

  public String ticket() {
    return JsonValues.text(node(), "ticket");
  }
}
