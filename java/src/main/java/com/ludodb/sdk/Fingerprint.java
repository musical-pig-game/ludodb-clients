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

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** SHA-256 fingerprints documented by the public API. */
public final class Fingerprint {
  Fingerprint() {}

  /** SHA-256 hex of the UTF-8 string {@code appid:players:epochSecond}. */
  public static String player(long appid, long players, long epochSecond) {
    return hex(digest(appid + ":" + players + ":" + epochSecond));
  }

  /** SHA-256 hex of {@code appid:depot:branch:buildId:manifest:epochSecond}. */
  public static String build(
      long appid, long depot, String branch, long buildId, String manifest, long epochSecond) {
    return hex(
        digest(
            appid
                + ":"
                + depot
                + ":"
                + branch
                + ":"
                + buildId
                + ":"
                + manifest
                + ":"
                + epochSecond));
  }

  private static String hex(byte[] digest) {
    StringBuilder text = new StringBuilder(digest.length * 2);
    for (byte piece : digest) {
      text.append(Character.forDigit((piece >> 4) & 0xf, 16));
      text.append(Character.forDigit(piece & 0xf, 16));
    }
    return text.toString();
  }

  @Generated
  private static byte[] digest(String text) {
    try {
      return MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
    } catch (NoSuchAlgorithmException ex) {
      throw new IllegalStateException(ex);
    }
  }
}
