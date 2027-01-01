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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.NullNode;
import java.util.List;
import org.junit.jupiter.api.Test;

class JsonDocTest {
  @Test
  void readsADocumentedFieldAndKeepsTheRest() {
    Health health =
        new Health(
            Wire.JSON.createObjectNode().put("ok", true).put("region", "us").putNull("name"));
    assertEquals(true, health.ok());
    assertNull(health.name());
    assertNull(health.field("absent"));
    assertEquals("us", health.field("region").asText());
    assertEquals("us", health.missed().get("region").asText());
    assertNull(health.missed().get("ok"));
    assertNull(new Health(null).field("ok"));
    assertTrue(new Health(NullNode.getInstance()).missed().isEmpty());
    assertNull(health.field(null));
  }

  @Test
  void wrongTypesAreNullAndListsSkipNonObjects() throws Exception {
    JsonNode raw =
        Wire.JSON
            .createObjectNode()
            .put("name", 1)
            .put("ok", "yes")
            .put("titles", 1.5)
            .put("share", 3)
            .putNull("note");
    assertNull(JsonValues.text(raw, "missing"));
    assertNull(JsonValues.text(raw, "name"));
    assertNull(JsonValues.text(raw, "note"));
    assertEquals("s", JsonValues.text(Wire.JSON.createObjectNode().put("name", "s"), "name"));
    assertNull(JsonValues.bool(raw, "missing"));
    assertNull(JsonValues.bool(raw, "ok"));
    assertNull(JsonValues.bool(raw, "note"));
    assertEquals(false, JsonValues.bool(Wire.JSON.createObjectNode().put("ok", false), "ok"));
    assertNull(JsonValues.lng(raw, "missing"));
    assertNull(JsonValues.lng(raw, "titles"));
    assertNull(JsonValues.lng(raw, "note"));
    assertEquals(3L, JsonValues.lng(Wire.JSON.createObjectNode().put("titles", 3), "titles"));
    assertNull(JsonValues.dbl(raw, "missing"));
    assertNull(JsonValues.dbl(raw, "note"));
    assertEquals(1.5d, JsonValues.dbl(raw, "titles"));
    assertEquals(3d, JsonValues.dbl(raw, "share"));
    assertTrue(JsonValues.strings(raw, "missing").isEmpty());
    assertTrue(JsonValues.strings(raw, "name").isEmpty());
    assertEquals(
        List.of("s"), JsonValues.strings(Wire.JSON.readTree("{\"tags\":[\"s\",1]}"), "tags"));
    assertTrue(JsonValues.longs(raw, "missing").isEmpty());
    assertTrue(JsonValues.longs(raw, "name").isEmpty());
    assertEquals(List.of(3L), JsonValues.longs(Wire.JSON.readTree("{\"n\":[3,1.5,\"s\"]}"), "n"));
    assertTrue(JsonValues.unknown(raw, "missing").isEmpty());
    assertTrue(JsonValues.unknown(raw, "name").isEmpty());
    assertEquals(2, JsonValues.unknown(Wire.JSON.readTree("{\"n\":[1,\"s\"]}"), "n").size());
    assertNull(JsonValues.obj(raw, "missing", Health::new));
    assertNull(JsonValues.obj(raw, "name", Health::new));
    assertEquals(
        true,
        JsonValues.obj(
                Wire.JSON.readTree("{\"steam\":{\"exhausted\":true}}"), "steam", SteamFlag::new)
            .exhausted());
    assertTrue(JsonValues.objects(raw, "missing", PulseCard::new).isEmpty());
    assertTrue(JsonValues.objects(raw, "name", PulseCard::new).isEmpty());
    assertEquals(
        1,
        JsonValues.objects(
                Wire.JSON.readTree(
                    "{\"rows\":[1,{\"appid\":3,\"name\":\"s\",\"currentPlayers\":3}]}"),
                "rows",
                PulseCard::new)
            .size());
    assertNull(JsonValues.text(null, "name"));
    assertNull(JsonValues.text(Wire.JSON.createArrayNode(), "name"));
    assertNotNull(new JsonValues());
    DocList<AppCard> mixed = DocList.of(Wire.JSON.readTree("[1,{\"appid\":3}]"), AppCard::new);
    assertEquals(1, mixed.size());
    assertEquals(3L, mixed.get(0).appid());
    assertEquals(1, mixed.items().size());
    assertTrue(mixed.raw().isArray());
    DocList<AppCard> empty = DocList.of(null, AppCard::new);
    assertEquals(0, empty.size());
    assertTrue(DocList.of(Wire.JSON.readTree("{\"a\":1}"), AppCard::new).items().isEmpty());
  }
}
