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

/** TagChart fields from the LudoDB API page. {@link #field} reads any other key. */
public final class TagChart extends JsonDoc {
  public TagChart(JsonNode raw) {
    super(raw, "titles", "tags");
  }

  public Long titles() {
    return JsonValues.lng(node(), "titles");
  }

  public List<TagRollup> tags() {
    return JsonValues.objects(node(), "tags", TagRollup::new);
  }
}
