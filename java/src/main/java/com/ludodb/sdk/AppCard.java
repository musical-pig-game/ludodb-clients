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

/** AppCard fields from the LudoDB API page. {@link #field} reads any other key. */
public final class AppCard extends JsonDoc {
  public AppCard(JsonNode raw) {
    super(
        raw,
        "appid",
        "name",
        "type",
        "headerImage",
        "developers",
        "publishers",
        "free",
        "mature",
        "requiredAge",
        "tags",
        "currentPlayers",
        "peakAll",
        "peak24h",
        "delta24h",
        "reviewPositive",
        "reviewNegative",
        "releaseDate",
        "comingSoon",
        "shortDescription",
        "usCents",
        "usInitialCents",
        "usLowCents",
        "steamDeck",
        "steamAi",
        "dlc",
        "editions");
  }

  public Long appid() {
    return JsonValues.lng(node(), "appid");
  }

  public String name() {
    return JsonValues.text(node(), "name");
  }

  public String type() {
    return JsonValues.text(node(), "type");
  }

  public String headerImage() {
    return JsonValues.text(node(), "headerImage");
  }

  public String developers() {
    return JsonValues.text(node(), "developers");
  }

  public String publishers() {
    return JsonValues.text(node(), "publishers");
  }

  public Boolean free() {
    return JsonValues.bool(node(), "free");
  }

  public Boolean mature() {
    return JsonValues.bool(node(), "mature");
  }

  public Long requiredAge() {
    return JsonValues.lng(node(), "requiredAge");
  }

  public List<String> tags() {
    return JsonValues.strings(node(), "tags");
  }

  public Long currentPlayers() {
    return JsonValues.lng(node(), "currentPlayers");
  }

  public Long peakAll() {
    return JsonValues.lng(node(), "peakAll");
  }

  public Long peak24h() {
    return JsonValues.lng(node(), "peak24h");
  }

  public Long delta24h() {
    return JsonValues.lng(node(), "delta24h");
  }

  public Long reviewPositive() {
    return JsonValues.lng(node(), "reviewPositive");
  }

  public Long reviewNegative() {
    return JsonValues.lng(node(), "reviewNegative");
  }

  public String releaseDate() {
    return JsonValues.text(node(), "releaseDate");
  }

  public Boolean comingSoon() {
    return JsonValues.bool(node(), "comingSoon");
  }

  public String shortDescription() {
    return JsonValues.text(node(), "shortDescription");
  }

  public Long usCents() {
    return JsonValues.lng(node(), "usCents");
  }

  public Long usInitialCents() {
    return JsonValues.lng(node(), "usInitialCents");
  }

  public Long usLowCents() {
    return JsonValues.lng(node(), "usLowCents");
  }

  public String steamDeck() {
    return JsonValues.text(node(), "steamDeck");
  }

  public Boolean steamAi() {
    return JsonValues.bool(node(), "steamAi");
  }

  public List<JsonNode> dlc() {
    return JsonValues.unknown(node(), "dlc");
  }

  public List<JsonNode> editions() {
    return JsonValues.unknown(node(), "editions");
  }
}
