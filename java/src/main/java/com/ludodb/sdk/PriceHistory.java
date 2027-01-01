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

/** PriceHistory fields from the LudoDB API page. {@link #field} reads any other key. */
public final class PriceHistory extends JsonDoc {
  public PriceHistory(JsonNode raw) {
    super(raw, "appid", "cc", "lowCents", "lowAt", "series");
  }

  public Long appid() {
    return JsonValues.lng(node(), "appid");
  }

  public String cc() {
    return JsonValues.text(node(), "cc");
  }

  public Long lowCents() {
    return JsonValues.lng(node(), "lowCents");
  }

  public String lowAt() {
    return JsonValues.text(node(), "lowAt");
  }

  public List<SeriesPoint> series() {
    return JsonValues.objects(node(), "series", SeriesPoint::new);
  }
}
