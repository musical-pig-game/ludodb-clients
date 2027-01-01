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

/** Heatmap fields from the LudoDB API page. {@link #field} reads any other key. */
public final class Heatmap extends JsonDoc {
  public Heatmap(JsonNode raw) {
    super(raw, "label", "titles", "from", "to", "days");
  }

  public String label() {
    return JsonValues.text(node(), "label");
  }

  public Long titles() {
    return JsonValues.lng(node(), "titles");
  }

  public String from() {
    return JsonValues.text(node(), "from");
  }

  public String to() {
    return JsonValues.text(node(), "to");
  }

  public List<HeatmapDay> days() {
    return JsonValues.objects(node(), "days", HeatmapDay::new);
  }
}
