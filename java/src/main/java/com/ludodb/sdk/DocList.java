// SPDX-License-Identifier: Apache-2.0
//
// Copyright 2027 Musical Pig LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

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

  private String sha;

  /** {@code X-Content-SHA256} for this response, or null when the endpoint did not send it. */
  public String sha() {
    return sha;
  }

  void sha(String value) {
    this.sha = value;
  }
}
