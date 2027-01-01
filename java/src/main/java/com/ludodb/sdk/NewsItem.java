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

/** NewsItem fields from the LudoDB API page. {@link #field} reads any other key. */
public final class NewsItem extends JsonDoc {
  public NewsItem(JsonNode raw) {
    super(raw, "gid", "title", "url", "at", "feed");
  }

  public String gid() {
    return JsonValues.text(node(), "gid");
  }

  public String title() {
    return JsonValues.text(node(), "title");
  }

  public String url() {
    return JsonValues.text(node(), "url");
  }

  public String at() {
    return JsonValues.text(node(), "at");
  }

  public String feed() {
    return JsonValues.text(node(), "feed");
  }
}
