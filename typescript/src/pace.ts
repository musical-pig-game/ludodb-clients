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

import { LudoDbRateLimitError, LudoDbValidationError } from "./errors.js";
import { ON_LIMITS, OnLimit, TicketState } from "./enums.js";
import { LIMITS } from "./limits.js";

/** Caller-facing rate-limit settings. `true` uses the published budget and waits. */
export interface RateLimitOptions {
  /** When false, calls are sent immediately. Default true when an object is passed. */
  enabled?: boolean;
  /** Requests in a rolling minute. `0` turns this window off. Default 120. */
  requestsPerMinute?: number;
  /** Requests in any 10 seconds. `0` turns this window off. Default 20. */
  burstPer10Seconds?: number;
  /** Distinct title ids in a rolling hour. `0` turns this window off. Default 120. */
  distinctTitlesPerHour?: number;
  /** Pause after HTTP 429, in seconds. `0` adds no extra pause. Default 10. */
  cooldownSeconds?: number;
  /** {@link OnLimit.Wait} sleeps until the call fits. {@link OnLimit.Throw} sends nothing. */
  onLimit?: OnLimit;
}

export interface ResolvedRateLimit {
  enabled: boolean;
  requestsPerMinute: number;
  burstPer10Seconds: number;
  distinctTitlesPerHour: number;
  cooldownSeconds: number;
  onLimit: OnLimit;
}

/** How full the local windows are. Counts are zero when the gate is off. */
export interface RateLimitStatus {
  enabled: boolean;
  requestsInLastMinute: number;
  requestsInLast10Seconds: number;
  distinctTitlesInLastHour: number;
  cooldownRemainingMs: number;
  requestsPerMinute: number;
  burstPer10Seconds: number;
  distinctTitlesPerHour: number;
  cooldownSeconds: number;
  onLimit: OnLimit;
}

/**
 * Latest coalesce ticket on this client.
 * `idle` means the latest call was not ticketed. `waiting` means the client is polling.
 * `ready` means the body arrived. `open` means the ticket is yours to poll, or the poll stopped.
 */
export interface TicketStatus {
  ticketed: boolean;
  ticket: string | null;
  poll: string | null;
  operation: string | null;
  waitingMs: number;
  polls: number;
  state: TicketState;
}

const BURST_MS = 10_000;
const MINUTE_MS = 60_000;
const HOUR_MS = 3_600_000;
const APPS = /\/apps\/(\d+)/;

type Query = Record<string, string | number | undefined> | undefined;

/**
 * Turns `true`, `false`, or a partial object into the gate settings.
 * Omitted and `false` leave the gate off, which is the default.
 */
export function resolveRateLimit(
  value: boolean | RateLimitOptions | undefined,
): ResolvedRateLimit {
  if (value == null || value === false) return disabled();
  if (value !== true && (typeof value !== "object" || Array.isArray(value))) {
    throw new LudoDbValidationError(
      "rateLimit must be true, false, or an object",
    );
  }
  const source: RateLimitOptions = value === true ? {} : value;
  if (typeof (source.enabled ?? true) !== "boolean") {
    throw new LudoDbValidationError("rateLimit.enabled must be a boolean");
  }
  return {
    enabled: source.enabled ?? true,
    requestsPerMinute: count(
      source.requestsPerMinute,
      LIMITS.requestsPerMinute,
      "requestsPerMinute",
    ),
    burstPer10Seconds: count(
      source.burstPer10Seconds,
      LIMITS.burstPer10Seconds,
      "burstPer10Seconds",
    ),
    distinctTitlesPerHour: count(
      source.distinctTitlesPerHour,
      LIMITS.distinctTitlesPerHour,
      "distinctTitlesPerHour",
    ),
    cooldownSeconds: count(
      source.cooldownSeconds,
      LIMITS.cooldownSeconds,
      "cooldownSeconds",
    ),
    onLimit: mode(source.onLimit),
  };
}

function disabled(): ResolvedRateLimit {
  return {
    enabled: false,
    requestsPerMinute: LIMITS.requestsPerMinute,
    burstPer10Seconds: LIMITS.burstPer10Seconds,
    distinctTitlesPerHour: LIMITS.distinctTitlesPerHour,
    cooldownSeconds: LIMITS.cooldownSeconds,
    onLimit: OnLimit.Wait,
  };
}

function count(
  value: number | undefined,
  fallback: number,
  label: string,
): number {
  const number = value ?? fallback;
  if (
    typeof number !== "number" ||
    !Number.isInteger(number) ||
    number < 0 ||
    number > 1_000_000
  ) {
    throw new LudoDbValidationError(
      `${label} must be an integer from 0 to 1000000`,
    );
  }
  return number;
}

function mode(value: OnLimit | undefined): OnLimit {
  if (value == null) return OnLimit.Wait;
  if ((ON_LIMITS as readonly OnLimit[]).includes(value)) return value;
  throw new LudoDbValidationError(
    "onLimit must be OnLimit.Wait or OnLimit.Throw",
  );
}

/** App ids named by a path (`/apps/{id}`) or by `ids` / `appid` query fields. */
export function titleIds(path: string, query: Query): number[] {
  const found: number[] = [];
  const app = APPS.exec(path);
  if (app) found.push(Number(app[1]));
  const raw = query?.ids;
  if (typeof raw === "string") {
    for (const part of raw.split(",")) {
      if (/^\d+$/.test(part)) found.push(Number(part));
    }
  }
  const appid = query?.appid;
  if (typeof appid === "number" && Number.isInteger(appid) && appid >= 0)
    found.push(appid);
  return [...new Set(found)];
}

/**
 * Local copy of the published budget.
 * The clock is `now()` plus time we asked `sleep` to skip when the clock did not move.
 */
export class Pace {
  private readonly stamps: number[] = [];
  private readonly titles = new Map<number, number>();
  private coolUntil = 0;
  private offset = 0;

  constructor(
    readonly config: ResolvedRateLimit,
    private readonly now: () => number,
    private readonly sleepFn: (ms: number) => Promise<void>,
  ) {}

  /** Milliseconds on the gate clock. */
  clock(): number {
    return this.now() + this.offset;
  }

  /**
   * Sleeps `ms` and, if the clock did not move that far, advances it anyway.
   * A test double that returns immediately still lets the windows expire.
   */
  async sleep(ms: number): Promise<void> {
    const start = this.clock();
    await this.sleepFn(ms);
    const moved = this.clock() - start;
    if (moved < ms) this.offset += ms - moved;
  }

  /** Waits, or throws, until this call fits. Disabled gates return immediately. */
  async before(path: string, query: Query): Promise<void> {
    if (!this.config.enabled) return;
    const ids = titleIds(path, query);
    for (;;) {
      const wait = this.delay(ids);
      if (wait < 0) {
        throw new LudoDbRateLimitError(
          "This call names more titles than distinctTitlesPerHour.",
          {
            path,
          },
        );
      }
      if (wait === 0) {
        this.mark(ids);
        return;
      }
      if (this.config.onLimit === OnLimit.Throw) {
        throw new LudoDbRateLimitError(
          `Local rate limit. Retry in ${wait} ms.`,
          { path },
        );
      }
      await this.sleep(wait);
    }
  }

  /** Starts the cooldown when the server answers 429. Ignored when the gate is off. */
  after(status: number): void {
    if (!this.config.enabled) return;
    if (status === 429 && this.config.cooldownSeconds > 0) {
      this.coolUntil = this.clock() + this.config.cooldownSeconds * 1000;
    }
  }

  /** Current windows. Prunes expired stamps first. */
  status(): RateLimitStatus {
    if (this.config.enabled) this.prune(this.clock());
    const now = this.clock();
    return {
      enabled: this.config.enabled,
      requestsInLastMinute: this.config.enabled ? this.stamps.length : 0,
      requestsInLast10Seconds: this.config.enabled ? this.inBurst(now) : 0,
      distinctTitlesInLastHour: this.config.enabled ? this.titles.size : 0,
      cooldownRemainingMs: this.config.enabled
        ? Math.max(0, this.coolUntil - now)
        : 0,
      requestsPerMinute: this.config.requestsPerMinute,
      burstPer10Seconds: this.config.burstPer10Seconds,
      distinctTitlesPerHour: this.config.distinctTitlesPerHour,
      cooldownSeconds: this.config.cooldownSeconds,
      onLimit: this.config.onLimit,
    };
  }

  private delay(ids: number[]): number {
    const now = this.clock();
    this.prune(now);
    let wait = Math.max(0, this.coolUntil - now);
    wait = Math.max(
      wait,
      this.windowWait(now, this.config.burstPer10Seconds, BURST_MS),
    );
    wait = Math.max(
      wait,
      this.windowWait(now, this.config.requestsPerMinute, MINUTE_MS),
    );
    const titles = this.titleWait(now, ids);
    if (titles < 0) return titles;
    return Math.max(wait, titles);
  }

  private windowWait(now: number, limit: number, span: number): number {
    if (limit <= 0) return 0;
    const start = now - span;
    let count = 0;
    let oldest = Number.POSITIVE_INFINITY;
    for (const ts of this.stamps) {
      if (ts > start) {
        count += 1;
        if (ts < oldest) oldest = ts;
      }
    }
    if (count < limit) return 0;
    return oldest + span - now;
  }

  private inBurst(now: number): number {
    const start = now - BURST_MS;
    let count = 0;
    for (const ts of this.stamps) if (ts > start) count += 1;
    return count;
  }

  private titleWait(now: number, ids: number[]): number {
    if (this.config.distinctTitlesPerHour <= 0 || ids.length === 0) return 0;
    const fresh = ids.filter((id) => !this.titles.has(id));
    if (fresh.length === 0) return 0;
    if (fresh.length > this.config.distinctTitlesPerHour) return -1;
    if (this.titles.size + fresh.length <= this.config.distinctTitlesPerHour)
      return 0;
    const overflow =
      this.titles.size + fresh.length - this.config.distinctTitlesPerHour;
    const oldest = [...this.titles.values()].sort((a, b) => a - b);
    return oldest[overflow - 1] + HOUR_MS - now;
  }

  private mark(ids: number[]): void {
    const now = this.clock();
    this.stamps.push(now);
    for (const id of ids) this.titles.set(id, now);
  }

  private prune(now: number): void {
    const keep = this.stamps.filter((ts) => now - ts < MINUTE_MS);
    this.stamps.length = 0;
    this.stamps.push(...keep);
    for (const [id, ts] of this.titles) {
      if (now - ts >= HOUR_MS) this.titles.delete(id);
    }
  }
}

const IDLE: TicketStatus = {
  ticketed: false,
  ticket: null,
  poll: null,
  operation: null,
  waitingMs: 0,
  polls: 0,
  state: TicketState.Idle,
};

/** Remembers the latest coalesce ticket so callers do not parse HTTP 202 themselves. */
export class TicketBook {
  private snap: TicketStatus = { ...IDLE };
  private started = 0;

  constructor(private readonly clock: () => number) {}

  /** Clears the previous ticket at the start of a user-facing call. */
  begin(operation: string): void {
    this.snap = { ...IDLE, operation };
    this.started = 0;
  }

  /** The server handed us a ticket and this client will poll it. */
  wait(ticket: string, poll: string): void {
    this.started = this.clock();
    this.snap = {
      ...this.snap,
      ticketed: true,
      ticket,
      poll,
      waitingMs: 0,
      polls: 0,
      state: TicketState.Waiting,
    };
  }

  /** The server handed us a ticket and the caller will poll it. */
  hand(ticket: string, poll: string): void {
    this.snap = {
      ...this.snap,
      ticketed: true,
      ticket,
      poll,
      waitingMs: 0,
      polls: 0,
      state: TicketState.Open,
    };
  }

  /** One poll was sent. */
  polled(): void {
    this.snap = {
      ...this.snap,
      polls: this.snap.polls + 1,
      waitingMs: this.elapsed(),
    };
  }

  /** The polled body is ready. */
  ready(): void {
    this.snap = {
      ...this.snap,
      state: TicketState.Ready,
      waitingMs: this.elapsed(),
    };
  }

  /** Polling stopped. The ticket is still the one to check. */
  open(): void {
    this.snap = {
      ...this.snap,
      state: TicketState.Open,
      waitingMs: this.elapsed(),
    };
  }

  /** Snapshot. While `waiting`, `waitingMs` is the time so far. */
  status(): TicketStatus {
    if (this.snap.state === TicketState.Waiting)
      return { ...this.snap, waitingMs: this.elapsed() };
    return { ...this.snap };
  }

  private elapsed(): number {
    return Math.max(0, this.clock() - this.started);
  }
}
