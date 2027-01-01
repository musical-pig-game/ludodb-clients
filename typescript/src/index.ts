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

export { LudoDb, type CallOptions, type LudoDbOptions } from "./client.js";
export {
  LudoDbBusyError,
  LudoDbError,
  LudoDbRateLimitError,
  LudoDbValidationError,
} from "./errors.js";
export { buildFingerprint, playerFingerprint } from "./fingerprint.js";
export {
  fetchTransport,
  type Transport,
  type WireRequest,
  type WireResponse,
} from "./http.js";
export { DEFAULT_BASE_URL, DISCLAIMER, LIMITS } from "./limits.js";
export { Country, COUNTRIES } from "./country.js";
export {
  Horizon,
  Lookback,
  OnLimit,
  TagKind,
  TagScope,
  TicketState,
} from "./enums.js";
export { Language, LANGUAGES } from "./language.js";
export {
  OPERATIONS,
  type Operation,
  type OperationName,
} from "./operations.js";
export type {
  RateLimitOptions,
  RateLimitStatus,
  TicketStatus,
} from "./pace.js";
export * from "./types.js";
export { BuildSample, PlayerSample } from "./samples.js";
export { Studios, type StudioName } from "./studios.js";
export type { TimePoint } from "./validate.js";
export { VERSION } from "./version.js";
