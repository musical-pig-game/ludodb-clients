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

  private String sha;

  /** {@code X-Content-SHA256} for this response, or null when the endpoint did not send it. */
  public final String sha() {
    return sha;
  }

  final void sha(String value) {
    this.sha = value;
  }
}
