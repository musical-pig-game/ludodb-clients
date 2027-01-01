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

/** PlayerSeries fields from the LudoDB API page. {@link #field} reads any other key. */
public final class PlayerSeries extends JsonDoc {
  public PlayerSeries(JsonNode raw) {
    super(
        raw,
        "appid",
        "current",
        "peak24h",
        "peakAll",
        "intervalMs",
        "sampledAt",
        "steam",
        "gapFill",
        "onLadder",
        "rank",
        "ladderMs",
        "series");
  }

  public Long appid() {
    return JsonValues.lng(node(), "appid");
  }

  public Long current() {
    return JsonValues.lng(node(), "current");
  }

  public Long peak24h() {
    return JsonValues.lng(node(), "peak24h");
  }

  public Long peakAll() {
    return JsonValues.lng(node(), "peakAll");
  }

  public Long intervalMs() {
    return JsonValues.lng(node(), "intervalMs");
  }

  public String sampledAt() {
    return JsonValues.text(node(), "sampledAt");
  }

  public SteamFlag steam() {
    return JsonValues.obj(node(), "steam", SteamFlag::new);
  }

  public GapFill gapFill() {
    return JsonValues.obj(node(), "gapFill", GapFill::new);
  }

  public Boolean onLadder() {
    return JsonValues.bool(node(), "onLadder");
  }

  public Long rank() {
    return JsonValues.lng(node(), "rank");
  }

  public Long ladderMs() {
    return JsonValues.lng(node(), "ladderMs");
  }

  public List<SeriesPoint> series() {
    return JsonValues.objects(node(), "series", SeriesPoint::new);
  }
}
