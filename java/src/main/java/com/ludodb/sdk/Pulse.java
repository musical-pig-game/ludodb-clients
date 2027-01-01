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

/** Pulse fields from the LudoDB API page. {@link #field} reads any other key. */
public final class Pulse extends JsonDoc {
  public Pulse(JsonNode raw) {
    super(
        raw, "comingSoon", "updated", "mostPlayed", "topRated", "deals", "gems", "moving", "week");
  }

  public List<PulseCard> comingSoon() {
    return JsonValues.objects(node(), "comingSoon", PulseCard::new);
  }

  public List<PulseCard> updated() {
    return JsonValues.objects(node(), "updated", PulseCard::new);
  }

  public List<PulseCard> mostPlayed() {
    return JsonValues.objects(node(), "mostPlayed", PulseCard::new);
  }

  public List<PulseCard> topRated() {
    return JsonValues.objects(node(), "topRated", PulseCard::new);
  }

  public List<PulseCard> deals() {
    return JsonValues.objects(node(), "deals", PulseCard::new);
  }

  public List<PulseCard> gems() {
    return JsonValues.objects(node(), "gems", PulseCard::new);
  }

  public List<PulseCard> moving() {
    return JsonValues.objects(node(), "moving", PulseCard::new);
  }

  public List<PulseCard> week() {
    return JsonValues.objects(node(), "week", PulseCard::new);
  }
}
