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
