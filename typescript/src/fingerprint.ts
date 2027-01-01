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

/**
 * SHA-256 hex of the UTF-8 string `appid:players:epochSecond`.
 * Same function the API documents for player-sample fingerprints.
 */
export async function playerFingerprint(
  appid: number,
  players: number,
  epochSecond: number,
): Promise<string> {
  return sha256Hex(`${appid}:${players}:${epochSecond}`);
}

/**
 * SHA-256 hex of the UTF-8 string `appid:depot:branch:buildId:manifest:epochSecond`.
 * `manifest` may be empty. Same function the API documents for build fingerprints.
 */
export async function buildFingerprint(input: {
  appid: number;
  depot: number;
  branch: string;
  buildId: number;
  manifest: string;
  epochSecond: number;
}): Promise<string> {
  return sha256Hex(
    `${input.appid}:${input.depot}:${input.branch}:${input.buildId}:${input.manifest}:${input.epochSecond}`,
  );
}

async function sha256Hex(text: string): Promise<string> {
  const digest = await crypto.subtle.digest(
    "SHA-256",
    new TextEncoder().encode(text),
  );
  return [...new Uint8Array(digest)]
    .map((byte) => byte.toString(16).padStart(2, "0"))
    .join("");
}
