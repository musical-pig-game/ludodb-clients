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

/** Forecast fields from the LudoDB API page. {@link #field} reads any other key. */
public final class Forecast extends JsonDoc {
  public Forecast(JsonNode raw) {
    super(raw, "ok", "horizonHours", "lines", "mapePct", "missPct", "trajectory", "peak", "model");
  }

  public Boolean ok() {
    return JsonValues.bool(node(), "ok");
  }

  public Long horizonHours() {
    return JsonValues.lng(node(), "horizonHours");
  }

  public ForecastLines lines() {
    return JsonValues.obj(node(), "lines", ForecastLines::new);
  }

  public Double mapePct() {
    return JsonValues.dbl(node(), "mapePct");
  }

  public Double missPct() {
    return JsonValues.dbl(node(), "missPct");
  }

  public String trajectory() {
    return JsonValues.text(node(), "trajectory");
  }

  public ForecastPeak peak() {
    return JsonValues.obj(node(), "peak", ForecastPeak::new);
  }

  public ForecastModel model() {
    return JsonValues.obj(node(), "model", ForecastModel::new);
  }
}
