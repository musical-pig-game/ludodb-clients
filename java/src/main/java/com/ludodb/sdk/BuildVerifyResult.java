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

/** BuildVerifyResult fields from the LudoDB API page. {@link #field} reads any other key. */
public final class BuildVerifyResult extends JsonDoc {
  public BuildVerifyResult(JsonNode raw) {
    super(
        raw,
        "valid",
        "fingerprint",
        "appid",
        "depot",
        "branch",
        "buildId",
        "manifest",
        "epochSecond",
        "at",
        "note");
  }

  public Boolean valid() {
    return JsonValues.bool(node(), "valid");
  }

  public String fingerprint() {
    return JsonValues.text(node(), "fingerprint");
  }

  public Long appid() {
    return JsonValues.lng(node(), "appid");
  }

  public Long depot() {
    return JsonValues.lng(node(), "depot");
  }

  public String branch() {
    return JsonValues.text(node(), "branch");
  }

  public Long buildId() {
    return JsonValues.lng(node(), "buildId");
  }

  public String manifest() {
    return JsonValues.text(node(), "manifest");
  }

  public Long epochSecond() {
    return JsonValues.lng(node(), "epochSecond");
  }

  public String at() {
    return JsonValues.text(node(), "at");
  }

  public String note() {
    return JsonValues.text(node(), "note");
  }
}
