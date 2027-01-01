package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** Health fields from the LudoDB API page. {@link #field} reads any other key. */
public final class Health extends JsonDoc {
  public Health(JsonNode raw) {
    super(raw, "ok", "name", "operator", "operatorUrl", "steam", "slow", "catalog", "notices");
  }

  public Boolean ok() {
    return JsonValues.bool(node(), "ok");
  }

  public String name() {
    return JsonValues.text(node(), "name");
  }

  public String operator() {
    return JsonValues.text(node(), "operator");
  }

  public String operatorUrl() {
    return JsonValues.text(node(), "operatorUrl");
  }

  public SteamFlag steam() {
    return JsonValues.obj(node(), "steam", SteamFlag::new);
  }

  public Boolean slow() {
    return JsonValues.bool(node(), "slow");
  }

  public CatalogCounts catalog() {
    return JsonValues.obj(node(), "catalog", CatalogCounts::new);
  }

  public List<JsonNode> notices() {
    return JsonValues.unknown(node(), "notices");
  }
}
