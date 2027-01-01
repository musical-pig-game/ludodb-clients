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

/** MoverRow fields from the LudoDB API page. {@link #field} reads any other key. */
public final class MoverRow extends JsonDoc {
  public MoverRow(JsonNode raw) {
    super(
        raw,
        "appid",
        "name",
        "headerImage",
        "currentPlayers",
        "expected",
        "residualPct",
        "delta24h",
        "steamDeck",
        "mature",
        "reviewPositive",
        "reviewNegative",
        "reviewDelta");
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

  public Long currentPlayers() {
    return JsonValues.lng(node(), "currentPlayers");
  }

  public Long expected() {
    return JsonValues.lng(node(), "expected");
  }

  public Double residualPct() {
    return JsonValues.dbl(node(), "residualPct");
  }

  public Long delta24h() {
    return JsonValues.lng(node(), "delta24h");
  }

  public String steamDeck() {
    return JsonValues.text(node(), "steamDeck");
  }

  public Boolean mature() {
    return JsonValues.bool(node(), "mature");
  }

  public Long reviewPositive() {
    return JsonValues.lng(node(), "reviewPositive");
  }

  public Long reviewNegative() {
    return JsonValues.lng(node(), "reviewNegative");
  }

  public Long reviewDelta() {
    return JsonValues.lng(node(), "reviewDelta");
  }
}
