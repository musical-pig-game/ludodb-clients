package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.NullNode;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** A JSON object plus the field names the API page documents for that object. */
public abstract class JsonDoc {
  private final JsonNode raw;
  private final Set<String> known;

  protected JsonDoc(JsonNode raw, String... known) {
    this.raw = raw == null ? NullNode.getInstance() : raw;
    this.known = Set.of(known);
  }

  /** The JSON value this wrapper was built from. */
  public final JsonNode raw() {
    return raw;
  }

  protected final JsonNode node() {
    return raw;
  }

  /** The value at name, including a key the documented type does not name. Null when absent. */
  public final JsonNode field(String name) {
    if (name == null || !raw.isObject()) return null;
    return raw.get(name);
  }

  /** Keys present on this object that the documented type does not name. */
  public final Map<String, JsonNode> missed() {
    Map<String, JsonNode> extra = new LinkedHashMap<>();
    if (!raw.isObject()) return extra;
    raw.fields()
        .forEachRemaining(
            entry -> {
              if (!known.contains(entry.getKey())) extra.put(entry.getKey(), entry.getValue());
            });
    return extra;
  }
}
