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

/** BuildRow fields from the LudoDB API page. {@link #field} reads any other key. */
public final class BuildRow extends JsonDoc {
  public BuildRow(JsonNode raw) {
    super(
        raw,
        "buildId",
        "branch",
        "description",
        "timeUpdated",
        "depot",
        "manifest",
        "epochSecond",
        "fingerprint");
  }

  public Long buildId() {
    return JsonValues.lng(node(), "buildId");
  }

  public String branch() {
    return JsonValues.text(node(), "branch");
  }

  public String description() {
    return JsonValues.text(node(), "description");
  }

  public String timeUpdated() {
    return JsonValues.text(node(), "timeUpdated");
  }

  public Long depot() {
    return JsonValues.lng(node(), "depot");
  }

  public String manifest() {
    return JsonValues.text(node(), "manifest");
  }

  public Long epochSecond() {
    return JsonValues.lng(node(), "epochSecond");
  }

  public String fingerprint() {
    return JsonValues.text(node(), "fingerprint");
  }
}
