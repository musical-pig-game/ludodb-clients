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

/** Released-title lookback. {@link #wire()} is the query value. */
public enum Lookback {
  DAYS_7(7),
  DAYS_30(30),
  DAYS_90(90),
  DAYS_182(182),
  DAYS_365(365);

  /** Day count, such as 90. */
  public final int days;

  Lookback(int days) {
    this.days = days;
  }

  /** Query value, such as {@code 90}. */
  public String wire() {
    return Integer.toString(days);
  }
}
