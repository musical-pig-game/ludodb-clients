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
 * Closed values the client sends or reports.
 * Dates, title ids, and other live catalog data stay as plain values.
 * The wire string lives on the type. Call sites use the member, not the string.
 */

/** What the local gate does when the next call does not fit. */
export class OnLimit {
  private constructor(readonly name: "wait" | "throw") {}

  /** Sleep until the call fits, then send it. */
  static readonly Wait = new OnLimit("wait");

  /** Refuse before the request is sent. */
  static readonly Throw = new OnLimit("throw");
}

/** Coalesce ticket on this client. */
export class TicketState {
  private constructor(readonly name: "idle" | "waiting" | "ready" | "open") {}

  /** The latest call was not ticketed. */
  static readonly Idle = new TicketState("idle");

  /** The client is polling. */
  static readonly Waiting = new TicketState("waiting");

  /** The body arrived. */
  static readonly Ready = new TicketState("ready");

  /** The ticket is yours to poll, or the poll stopped. */
  static readonly Open = new TicketState("open");
}

/** Released-title lookback. The query value is {@link Lookback.days}. */
export class Lookback {
  private constructor(readonly days: number) {}

  static readonly Days7 = new Lookback(7);
  static readonly Days30 = new Lookback(30);
  static readonly Days90 = new Lookback(90);
  static readonly Days182 = new Lookback(182);
  static readonly Days365 = new Lookback(365);

  /** Query value, such as `90`. */
  wire(): string {
    return String(this.days);
  }
}

/** Forecast window. */
export class Horizon {
  private constructor(readonly wire: string) {}

  static readonly Hours24 = new Horizon("24h");
  static readonly Days7 = new Horizon("7d");
  static readonly Days14 = new Horizon("14d");
  static readonly Days21 = new Horizon("21d");
  static readonly Days30 = new Horizon("30d");
}

/** Tag chart set. Omit it for the player ladder. */
export class TagScope {
  private constructor(readonly wire: string) {}

  /** Full catalog. */
  static readonly Catalog = new TagScope("catalog");
}

/** Tag chart kind. Omit it for store tags. */
export class TagKind {
  private constructor(readonly wire: string) {}

  /** User tags. */
  static readonly User = new TagKind("user");
}

export const ON_LIMITS = [OnLimit.Wait, OnLimit.Throw] as const;
export const TICKET_STATES = [
  TicketState.Idle,
  TicketState.Waiting,
  TicketState.Ready,
  TicketState.Open,
] as const;
export const LOOKBACKS = [
  Lookback.Days7,
  Lookback.Days30,
  Lookback.Days90,
  Lookback.Days182,
  Lookback.Days365,
] as const;
export const HORIZONS = [
  Horizon.Hours24,
  Horizon.Days7,
  Horizon.Days14,
  Horizon.Days21,
  Horizon.Days30,
] as const;
export const TAG_SCOPES = [TagScope.Catalog] as const;
export const TAG_KINDS = [TagKind.User] as const;
