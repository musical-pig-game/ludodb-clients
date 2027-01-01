package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.NullNode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** A JSON array of documented objects. Non-objects in the array are skipped. */
public final class DocList<T> {
  private final JsonNode raw;
  private final List<T> items;

  private DocList(JsonNode raw, List<T> items) {
    this.raw = raw == null ? NullNode.getInstance() : raw;
    this.items = items;
  }

  public static <T extends JsonDoc> DocList<T> of(JsonNode raw, Function<JsonNode, T> map) {
    List<T> items = new ArrayList<>();
    if (raw != null && raw.isArray()) {
      for (JsonNode item : raw) if (item.isObject()) items.add(map.apply(item));
    }
    return new DocList<>(raw, items);
  }

  public JsonNode raw() {
    return raw;
  }

  public List<T> items() {
    return items;
  }

  public int size() {
    return items.size();
  }

  public T get(int index) {
    return items.get(index);
  }
}
