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
 * Public limits published with the API.
 * Pass `rateLimit: true` on the client to wait inside this budget.
 * The client does not retry a 429. It does enforce the search, id-list, and verify caps
 * so a call that would be rejected is not sent.
 */
export const LIMITS = {
  requestsPerMinute: 120,
  burstPer10Seconds: 20,
  distinctTitlesPerHour: 120,
  cooldownSeconds: 10,
  jsonCacheSeconds: 30,
  csvSnapshotMinutes: 5,
  searchMaxChars: 80,
  verifyMaxItems: 100,
  appsPlayersMaxIds: 20,
} as const;

export const DEFAULT_BASE_URL = "https://api.ludodb.com";

export const DISCLAIMER =
  "LudoDB is an independent data catalog. It is not affiliated with, sponsored by, or endorsed by Valve Corporation, or any game developer, publisher, or rightsholder. Operator: Musical Pig LLC.";
