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
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Reads one documented field. A missing or wrong-typed value is null or an empty list. */
final class JsonValues {
  JsonValues() {}

  static String text(JsonNode raw, String name) {
    JsonNode value = child(raw, name);
    if (value == null || !value.isTextual()) return null;
    return value.asText();
  }

  static Boolean bool(JsonNode raw, String name) {
    JsonNode value = child(raw, name);
    if (value == null || !value.isBoolean()) return null;
    return value.booleanValue();
  }

  static Long lng(JsonNode raw, String name) {
    JsonNode value = child(raw, name);
    if (value == null || !value.isIntegralNumber()) return null;
    return value.longValue();
  }

  static Double dbl(JsonNode raw, String name) {
    JsonNode value = child(raw, name);
    if (value == null || !value.isNumber()) return null;
    return value.doubleValue();
  }

  static List<String> strings(JsonNode raw, String name) {
    JsonNode value = child(raw, name);
    List<String> items = new ArrayList<>();
    if (value == null || !value.isArray()) return items;
    for (JsonNode item : value) if (item.isTextual()) items.add(item.asText());
    return items;
  }

  static List<Long> longs(JsonNode raw, String name) {
    JsonNode value = child(raw, name);
    List<Long> items = new ArrayList<>();
    if (value == null || !value.isArray()) return items;
    for (JsonNode item : value) if (item.isIntegralNumber()) items.add(item.longValue());
    return items;
  }

  static List<JsonNode> unknown(JsonNode raw, String name) {
    JsonNode value = child(raw, name);
    List<JsonNode> items = new ArrayList<>();
    if (value == null || !value.isArray()) return items;
    value.forEach(items::add);
    return items;
  }

  static <T> T obj(JsonNode raw, String name, Function<JsonNode, T> map) {
    JsonNode value = child(raw, name);
    if (value == null || !value.isObject()) return null;
    return map.apply(value);
  }

  static <T> List<T> objects(JsonNode raw, String name, Function<JsonNode, T> map) {
    JsonNode value = child(raw, name);
    List<T> items = new ArrayList<>();
    if (value == null || !value.isArray()) return items;
    for (JsonNode item : value) if (item.isObject()) items.add(map.apply(item));
    return items;
  }

  private static JsonNode child(JsonNode raw, String name) {
    if (raw == null || !raw.isObject()) return null;
    return raw.get(name);
  }
}
