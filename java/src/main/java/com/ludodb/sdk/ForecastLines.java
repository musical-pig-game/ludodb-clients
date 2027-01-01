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

/** ForecastLines fields from the LudoDB API page. {@link #field} reads any other key. */
public final class ForecastLines extends JsonDoc {
  public ForecastLines(JsonNode raw) {
    super(raw, "fit", "low", "likely", "high", "tags");
  }

  public List<SeriesPoint> fit() {
    return JsonValues.objects(node(), "fit", SeriesPoint::new);
  }

  public List<SeriesPoint> low() {
    return JsonValues.objects(node(), "low", SeriesPoint::new);
  }

  public List<SeriesPoint> likely() {
    return JsonValues.objects(node(), "likely", SeriesPoint::new);
  }

  public List<SeriesPoint> high() {
    return JsonValues.objects(node(), "high", SeriesPoint::new);
  }

  public List<SeriesPoint> tags() {
    return JsonValues.objects(node(), "tags", SeriesPoint::new);
  }
}
