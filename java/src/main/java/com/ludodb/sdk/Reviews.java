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

/** Reviews fields from the LudoDB API page. {@link #field} reads any other key. */
public final class Reviews extends JsonDoc {
  public Reviews(JsonNode raw) {
    super(raw, "recent", "language", "languageCode", "languageLabel");
  }

  public ReviewBucket recent() {
    return JsonValues.obj(node(), "recent", ReviewBucket::new);
  }

  public ReviewBucket language() {
    return JsonValues.obj(node(), "language", ReviewBucket::new);
  }

  public String languageCode() {
    return JsonValues.text(node(), "languageCode");
  }

  public String languageLabel() {
    return JsonValues.text(node(), "languageLabel");
  }
}
