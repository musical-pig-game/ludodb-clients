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

/** SaleEvent fields from the LudoDB API page. {@link #field} reads any other key. */
public final class SaleEvent extends JsonDoc {
  public SaleEvent(JsonNode raw) {
    super(raw, "name", "kind", "starts", "ends", "source");
  }

  public String name() {
    return JsonValues.text(node(), "name");
  }

  public String kind() {
    return JsonValues.text(node(), "kind");
  }

  public String starts() {
    return JsonValues.text(node(), "starts");
  }

  public String ends() {
    return JsonValues.text(node(), "ends");
  }

  public String source() {
    return JsonValues.text(node(), "source");
  }
}
