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

/** ForecastModel fields from the LudoDB API page. {@link #field} reads any other key. */
public final class ForecastModel extends JsonDoc {
  public ForecastModel(JsonNode raw) {
    super(raw, "now", "daily", "sigma", "mapePct", "season", "trajectory", "kind");
  }

  public Long now() {
    return JsonValues.lng(node(), "now");
  }

  public Long daily() {
    return JsonValues.lng(node(), "daily");
  }

  public Long sigma() {
    return JsonValues.lng(node(), "sigma");
  }

  public Double mapePct() {
    return JsonValues.dbl(node(), "mapePct");
  }

  public String season() {
    return JsonValues.text(node(), "season");
  }

  public String trajectory() {
    return JsonValues.text(node(), "trajectory");
  }

  public String kind() {
    return JsonValues.text(node(), "kind");
  }
}
