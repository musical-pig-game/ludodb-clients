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

/** LookupRow fields from the LudoDB API page. {@link #field} reads any other key. */
public final class LookupRow extends JsonDoc {
  public LookupRow(JsonNode raw) {
    super(
        raw, "appid", "name", "headerImage", "hits", "firstAt", "lastAt", "hours", "peakHourHits");
  }

  public Long appid() {
    return JsonValues.lng(node(), "appid");
  }

  public String name() {
    return JsonValues.text(node(), "name");
  }

  public String headerImage() {
    return JsonValues.text(node(), "headerImage");
  }

  public Long hits() {
    return JsonValues.lng(node(), "hits");
  }

  public String firstAt() {
    return JsonValues.text(node(), "firstAt");
  }

  public String lastAt() {
    return JsonValues.text(node(), "lastAt");
  }

  public Long hours() {
    return JsonValues.lng(node(), "hours");
  }

  public Long peakHourHits() {
    return JsonValues.lng(node(), "peakHourHits");
  }
}
