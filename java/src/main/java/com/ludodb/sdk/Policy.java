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

/** Policy fields from the LudoDB API page. {@link #field} reads any other key. */
public final class Policy extends JsonDoc {
  public Policy(JsonNode raw) {
    super(
        raw,
        "statement",
        "chartsEdited",
        "publisherOptOut",
        "operator",
        "operatorUrl",
        "recentIngests");
  }

  public String statement() {
    return JsonValues.text(node(), "statement");
  }

  public Boolean chartsEdited() {
    return JsonValues.bool(node(), "chartsEdited");
  }

  public Boolean publisherOptOut() {
    return JsonValues.bool(node(), "publisherOptOut");
  }

  public String operator() {
    return JsonValues.text(node(), "operator");
  }

  public String operatorUrl() {
    return JsonValues.text(node(), "operatorUrl");
  }

  public List<Ingest> recentIngests() {
    return JsonValues.objects(node(), "recentIngests", Ingest::new);
  }
}
