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

/** TagRollup fields from the LudoDB API page. {@link #field} reads any other key. */
public final class TagRollup extends JsonDoc {
  public TagRollup(JsonNode raw) {
    super(raw, "name", "titles", "share", "rest", "segments");
  }

  public String name() {
    return JsonValues.text(node(), "name");
  }

  public Long titles() {
    return JsonValues.lng(node(), "titles");
  }

  public Double share() {
    return JsonValues.dbl(node(), "share");
  }

  public Long rest() {
    return JsonValues.lng(node(), "rest");
  }

  public List<TagSegment> segments() {
    return JsonValues.objects(node(), "segments", TagSegment::new);
  }
}
