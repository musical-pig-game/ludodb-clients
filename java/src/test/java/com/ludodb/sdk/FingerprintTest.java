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

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FingerprintTest {
  @Test
  void matchesThePublishedSamples() {
    new Fingerprint();
    assertEquals(
        "1c4d1f1226599271537c08d01d374751efeef0e2cccc114299f6e9a623b64c5d",
        Fingerprint.player(730, 547351, 1788660090L));
    assertEquals(
        "f13e80c9db67766443842cbdebd058d507558e97d915bcdb59d0f0cee16e5e8b",
        Fingerprint.build(730, 0, "public", 20458890L, "", 1787614760L));
  }
}
