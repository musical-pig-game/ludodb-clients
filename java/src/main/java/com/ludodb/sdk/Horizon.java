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

/** Forecast window. {@link #wire} is the query value. */
public enum Horizon {
  HOURS_24("24h"),
  DAYS_7("7d"),
  DAYS_14("14d"),
  DAYS_21("21d"),
  DAYS_30("30d");

  /** Query value, such as {@code 7d}. */
  public final String wire;

  Horizon(String wire) {
    this.wire = wire;
  }
}
