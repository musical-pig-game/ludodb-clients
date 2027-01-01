package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** Deal fields from the LudoDB API page. {@link #field} reads any other key. */
public final class Deal extends JsonDoc {
  public Deal(JsonNode raw) {
    super(raw, "appid", "name", "cc", "currency", "cents", "initialCents", "discount");
  }

  public Long appid() {
    return JsonValues.lng(node(), "appid");
  }

  public String name() {
    return JsonValues.text(node(), "name");
  }

  public String cc() {
    return JsonValues.text(node(), "cc");
  }

  public String currency() {
    return JsonValues.text(node(), "currency");
  }

  public Long cents() {
    return JsonValues.lng(node(), "cents");
  }

  public Long initialCents() {
    return JsonValues.lng(node(), "initialCents");
  }

  public Long discount() {
    return JsonValues.lng(node(), "discount");
  }
}
