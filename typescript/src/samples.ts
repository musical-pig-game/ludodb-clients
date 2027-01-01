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

import { LudoDbValidationError } from "./errors.js";
import { LIMITS } from "./limits.js";
import { epochValue, requireAppId } from "./validate.js";

/**
 * One item for `verifyIntegrity`.
 * `fingerprint` is a stored hash. `of` is the app id, player count, and sample time.
 */
export class PlayerSample {
  readonly #fingerprint?: string;
  readonly #appid?: number;
  readonly #players?: number;
  readonly #epoch?: number;

  private constructor(
    fingerprint: string | undefined,
    appid: number | undefined,
    players: number | undefined,
    epoch: number | undefined,
  ) {
    this.#fingerprint = fingerprint;
    this.#appid = appid;
    this.#players = players;
    this.#epoch = epoch;
  }

  /** A stored fingerprint. 64 hex characters. */
  static fingerprint(value: string): PlayerSample {
    return new PlayerSample(
      normalizeFingerprint(value),
      undefined,
      undefined,
      undefined,
    );
  }

  /** App id, player count, and unix seconds or a `Date` (sent as unix seconds). */
  static of(appid: number, players: number, when: number | Date): PlayerSample {
    return new PlayerSample(
      undefined,
      requireAppId(appid),
      requireAppId(players, "players"),
      epochValue(when),
    );
  }

  wire(): string | { appid: number; players: number; epochSecond: number } {
    if (this.#fingerprint != null) return this.#fingerprint;
    return {
      appid: this.#appid as number,
      players: this.#players as number,
      epochSecond: this.#epoch as number,
    };
  }
}

/**
 * One item for `verifyBuilds`.
 * `fingerprint` is a stored hash. `of` is the stored build fields.
 */
export class BuildSample {
  readonly #fingerprint?: string;
  readonly #appid?: number;
  readonly #depot?: number;
  readonly #branch?: string;
  readonly #buildId?: number;
  readonly #manifest?: string;
  readonly #epoch?: number;

  private constructor(
    fingerprint: string | undefined,
    appid: number | undefined,
    depot: number | undefined,
    branch: string | undefined,
    buildId: number | undefined,
    manifest: string | undefined,
    epoch: number | undefined,
  ) {
    this.#fingerprint = fingerprint;
    this.#appid = appid;
    this.#depot = depot;
    this.#branch = branch;
    this.#buildId = buildId;
    this.#manifest = manifest;
    this.#epoch = epoch;
  }

  /** A stored fingerprint. 64 hex characters. */
  static fingerprint(value: string): BuildSample {
    return new BuildSample(
      normalizeFingerprint(value),
      undefined,
      undefined,
      undefined,
      undefined,
      undefined,
      undefined,
    );
  }

  /**
   * Stored build fields. `manifest` may be empty.
   * `when` is unix seconds or a `Date` (sent as unix seconds).
   */
  static of(
    appid: number,
    depot: number,
    branch: string,
    buildId: number,
    manifest: string,
    when: number | Date,
  ): BuildSample {
    if (typeof branch !== "string" || typeof manifest !== "string") {
      throw new LudoDbValidationError("branch and manifest must be strings");
    }
    return new BuildSample(
      undefined,
      requireAppId(appid),
      requireAppId(depot, "depot"),
      branch,
      requireAppId(buildId, "buildId"),
      manifest,
      epochValue(when),
    );
  }

  wire():
    | string
    | {
        appid: number;
        depot: number;
        branch: string;
        buildId: number;
        manifest: string;
        epochSecond: number;
      } {
    if (this.#fingerprint != null) return this.#fingerprint;
    return {
      appid: this.#appid as number,
      depot: this.#depot as number,
      branch: this.#branch as string,
      buildId: this.#buildId as number,
      manifest: this.#manifest as string,
      epochSecond: this.#epoch as number,
    };
  }
}

export function normalizePlayerItems(
  items: readonly PlayerSample[],
): Array<string | { appid: number; players: number; epochSecond: number }> {
  return listed(items).map((item) => {
    if (!(item instanceof PlayerSample)) {
      throw new LudoDbValidationError("verify item must be a PlayerSample");
    }
    return item.wire();
  });
}

export function normalizeBuildItems(items: readonly BuildSample[]): Array<
  | string
  | {
      appid: number;
      depot: number;
      branch: string;
      buildId: number;
      manifest: string;
      epochSecond: number;
    }
> {
  return listed(items).map((item) => {
    if (!(item instanceof BuildSample)) {
      throw new LudoDbValidationError("verify item must be a BuildSample");
    }
    return item.wire();
  });
}

function listed<T>(items: readonly T[]): readonly T[] {
  if (
    !Array.isArray(items) ||
    items.length < 1 ||
    items.length > LIMITS.verifyMaxItems
  ) {
    throw new LudoDbValidationError(
      `items must contain 1 to ${LIMITS.verifyMaxItems} entries`,
    );
  }
  return items;
}

function normalizeFingerprint(value: string): string {
  if (typeof value !== "string" || !/^[0-9a-fA-F]{64}$/.test(value)) {
    throw new LudoDbValidationError("fingerprint must be 64 hex characters");
  }
  return value.toLowerCase();
}
