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

import { describe, expect, it } from "vitest";
import { OnLimit, TicketState } from "../src/enums.js";
import { LudoDb } from "../src/client.js";
import { LudoDbBusyError, LudoDbRateLimitError } from "../src/errors.js";
import type { WireResponse } from "../src/http.js";
import { titleIds } from "../src/pace.js";
import { Studios } from "../src/studios.js";

function wire(status: number, text: string): WireResponse {
  return { status, headers: {}, text };
}

function ok(): WireResponse {
  return wire(200, '{"ok":true}');
}

function clocked() {
  let time = 0;
  const slept: number[] = [];
  return {
    slept,
    now: () => time,
    sleep: async (ms: number) => {
      slept.push(ms);
    },
    advance: async (ms: number) => {
      slept.push(ms);
      time += ms;
    },
  };
}

describe("rate limit gate", () => {
  it("rejects bad settings and a bad clock", () => {
    expect(
      () => new LudoDb({ rateLimit: "yes" as unknown as boolean }),
    ).toThrow(/rateLimit must/);
    expect(() => new LudoDb({ rateLimit: [] as unknown as boolean })).toThrow(
      /rateLimit must/,
    );
    expect(
      () => new LudoDb({ rateLimit: { enabled: "yes" as unknown as boolean } }),
    ).toThrow(/enabled/);
    expect(() => new LudoDb({ rateLimit: { requestsPerMinute: 1.5 } })).toThrow(
      /requestsPerMinute/,
    );
    expect(() => new LudoDb({ rateLimit: { burstPer10Seconds: -1 } })).toThrow(
      /burstPer10Seconds/,
    );
    expect(
      () => new LudoDb({ rateLimit: { distinctTitlesPerHour: 1_000_001 } }),
    ).toThrow(/distinctTitlesPerHour/);
    expect(
      () =>
        new LudoDb({
          rateLimit: { cooldownSeconds: "2" as unknown as number },
        }),
    ).toThrow(/cooldownSeconds/);
    expect(
      () =>
        new LudoDb({ rateLimit: { onLimit: "later" as unknown as OnLimit } }),
    ).toThrow(/onLimit/);
    expect(() => new LudoDb({ now: 1 as unknown as () => number })).toThrow(
      /now/,
    );
    const off = new LudoDb({
      transport: async () => ok(),
      rateLimit: false,
    });
    expect(off.rateLimitStatus().enabled).toBe(false);
  });

  it("waits for the burst, the minute, and a 429 cooldown", async () => {
    const gate = clocked();
    const calls: string[] = [];
    const client = new LudoDb({
      transport: async (request) => {
        calls.push(request.url);
        return calls.length === 1 ? wire(429, '{"error":"slow_down"}') : ok();
      },
      rateLimit: {
        burstPer10Seconds: 1,
        requestsPerMinute: 100,
        cooldownSeconds: 10,
      },
      sleep: gate.sleep,
      now: gate.now,
    });
    expect(client.ticketStatus()).toMatchObject({
      ticketed: false,
      state: TicketState.Idle,
      waitingMs: 0,
    });
    await expect(client.health()).rejects.toBeInstanceOf(LudoDbRateLimitError);
    expect(client.rateLimitStatus().cooldownRemainingMs).toBe(10_000);
    expect(client.rateLimitStatus().requestsInLastMinute).toBe(1);
    await expect(client.health().then((health) => health.raw)).resolves.toEqual(
      {
        ok: true,
      },
    );
    expect(gate.slept[0]).toBe(10_000);
    expect(client.rateLimitStatus().requestsInLastMinute).toBe(2);
    expect(client.rateLimitStatus().requestsInLast10Seconds).toBe(1);
    expect(client.ticketStatus()).toMatchObject({
      ticketed: false,
      state: TicketState.Idle,
      operation: "health",
    });
  });

  it("moves the clock when sleep is real and throws when asked not to wait", async () => {
    const gate = clocked();
    const client = new LudoDb({
      transport: async () => ok(),
      rateLimit: {
        burstPer10Seconds: 2,
        requestsPerMinute: 2,
        onLimit: OnLimit.Throw,
      },
      sleep: gate.advance,
      now: gate.now,
    });
    await client.pulse();
    await client.policy();
    await expect(client.sales()).rejects.toBeInstanceOf(LudoDbRateLimitError);
    expect(gate.slept).toEqual([]);
    expect(client.rateLimitStatus().requestsInLastMinute).toBe(2);
    const waiting = new LudoDb({
      transport: async () => ok(),
      rateLimit: true,
      sleep: gate.advance,
      now: gate.now,
    });
    expect(waiting.rateLimitStatus()).toMatchObject({
      enabled: true,
      requestsPerMinute: 120,
      burstPer10Seconds: 20,
      distinctTitlesPerHour: 120,
      onLimit: OnLimit.Wait,
    });
    await waiting.health();
    const paced = new LudoDb({
      transport: async () => ok(),
      rateLimit: {
        burstPer10Seconds: 1,
        requestsPerMinute: 0,
        distinctTitlesPerHour: 0,
      },
      sleep: gate.advance,
      now: gate.now,
    });
    await paced.health();
    await paced.health();
    expect(gate.slept).toEqual([10_000]);
  });

  it("counts distinct titles and turns a window off with zero", async () => {
    const gate = clocked();
    const urls: string[] = [];
    const client = new LudoDb({
      transport: async (request) => {
        urls.push(request.url);
        return ok();
      },
      rateLimit: {
        burstPer10Seconds: 0,
        requestsPerMinute: 0,
        distinctTitlesPerHour: 1,
      },
      sleep: gate.sleep,
      now: gate.now,
    });
    await client.app(730);
    await client.app(730);
    expect(gate.slept).toEqual([]);
    expect(client.rateLimitStatus().distinctTitlesInLastHour).toBe(1);
    await client.app(570);
    expect(gate.slept[0]).toBe(3_600_000);
    expect(client.rateLimitStatus().distinctTitlesInLastHour).toBe(1);
    await expect(client.appsPlayers([1, 2])).rejects.toThrow(
      /distinctTitlesPerHour/,
    );
    expect(urls.some((url) => url.includes("/apps/players"))).toBe(false);
    await client.sceneHeatmap({ appid: 730 });
    const open = new LudoDb({
      transport: async () => ok(),
      rateLimit: {
        enabled: true,
        burstPer10Seconds: 0,
        requestsPerMinute: 1,
        distinctTitlesPerHour: 0,
        cooldownSeconds: 0,
        onLimit: OnLimit.Wait,
      },
      sleep: gate.sleep,
      now: gate.now,
    });
    await open.health();
    await open.health();
    expect(gate.slept.at(-1)).toBe(60_000);
  });

  it("does not add a cooldown when that pause is zero", async () => {
    const gate = clocked();
    const client = new LudoDb({
      transport: async () => wire(429, ""),
      rateLimit: {
        burstPer10Seconds: 0,
        requestsPerMinute: 0,
        cooldownSeconds: 0,
        onLimit: OnLimit.Throw,
      },
      sleep: gate.sleep,
      now: gate.now,
    });
    await expect(client.health()).rejects.toBeInstanceOf(LudoDbRateLimitError);
    await expect(client.health()).rejects.toBeInstanceOf(LudoDbRateLimitError);
    expect(gate.slept).toEqual([]);
    expect(client.rateLimitStatus().cooldownRemainingMs).toBe(0);
  });

  it("reads title ids from the path and the query", () => {
    expect(titleIds("/api/v1/health", undefined)).toEqual([]);
    expect(titleIds("/api/v1/apps/730", { cc: "us" })).toEqual([730]);
    expect(titleIds("/api/v1/apps/players", { ids: "730,nope,570" })).toEqual([
      730, 570,
    ]);
    expect(titleIds("/api/v1/scene/heatmap", { appid: 730 })).toEqual([730]);
    expect(titleIds("/api/v1/scene/heatmap", { appid: 1.5 })).toEqual([]);
    expect(titleIds("/api/v1/scene/heatmap", { appid: -1 })).toEqual([]);
    expect(titleIds("/api/v1/apps/730", { ids: "730" })).toEqual([730]);
  });
});

describe("ticket status", () => {
  it("records a ticket without polling when follow is off", async () => {
    const client = new LudoDb({
      transport: async () =>
        wire(
          202,
          JSON.stringify({ ticket: "abc", poll: "/api/v1/coalesce/abc" }),
        ),
      sleep: async () => {},
    });
    await expect(client.studio({ name: Studios.Valve })).rejects.toBeInstanceOf(
      LudoDbBusyError,
    );
    expect(client.ticketStatus()).toEqual({
      ticketed: true,
      ticket: "abc",
      poll: "/api/v1/coalesce/abc",
      operation: "studio",
      waitingMs: 0,
      polls: 0,
      state: TicketState.Open,
    });
    const blank = new LudoDb({
      transport: async () => wire(202, JSON.stringify({ ticket: "../x" })),
    });
    await expect(blank.health()).rejects.toBeInstanceOf(LudoDbBusyError);
    expect(blank.ticketStatus()).toMatchObject({
      ticketed: false,
      state: TicketState.Idle,
    });
  });

  it("hides the ticket while following and reports the wait", async () => {
    const gate = clocked();
    let seen: TicketState | undefined;
    const script = [
      wire(202, JSON.stringify({ ticket: "ticket_1" })),
      wire(200, JSON.stringify({ status: "pending", ticket: "ticket_1" })),
      wire(200, JSON.stringify({ ok: true })),
    ];
    const client = new LudoDb({
      transport: async (request) => {
        if (request.url.includes("coalesce")) {
          seen = client.ticketStatus().state;
          expect(client.ticketStatus().polls).toBeGreaterThan(0);
        }
        const next = script.shift();
        if (!next) throw new Error("transport down");
        return next;
      },
      followCoalesce: true,
      coalesceAttempts: 3,
      coalesceIntervalMs: 40,
      sleep: gate.sleep,
      now: gate.now,
    });
    await expect(client.health().then((health) => health.raw)).resolves.toEqual(
      {
        ok: true,
      },
    );
    expect(seen).toBe(TicketState.Waiting);
    expect(gate.slept).toEqual([40]);
    expect(client.ticketStatus()).toMatchObject({
      ticketed: true,
      ticket: "ticket_1",
      poll: "/api/v1/coalesce/ticket_1",
      operation: "health",
      waitingMs: 40,
      polls: 2,
      state: TicketState.Ready,
    });
  });

  it("keeps the ticket when a poll fails or the transport throws", async () => {
    const gate = clocked();
    const failed = [
      wire(202, JSON.stringify({ ticket: "only" })),
      wire(200, JSON.stringify({ status: "pending" })),
    ];
    const giveUp = new LudoDb({
      transport: async () => {
        const next = failed.shift();
        if (!next) throw new Error("empty");
        return next;
      },
      followCoalesce: true,
      coalesceAttempts: 1,
      coalesceIntervalMs: 5,
      sleep: gate.sleep,
      now: gate.now,
    });
    await expect(giveUp.policy()).rejects.toBeInstanceOf(LudoDbBusyError);
    expect(giveUp.ticketStatus()).toMatchObject({
      ticketed: true,
      ticket: "only",
      state: TicketState.Open,
      polls: 1,
      waitingMs: 0,
    });

    const broken = [
      wire(202, JSON.stringify({ ticket: "later" })),
      wire(500, '{"error":"not_found"}'),
    ];
    const http = new LudoDb({
      transport: async () => {
        const next = broken.shift();
        if (!next) throw new Error("empty");
        return next;
      },
      followCoalesce: true,
      coalesceAttempts: 2,
      coalesceIntervalMs: 0,
      sleep: gate.sleep,
      now: gate.now,
    });
    await expect(http.health()).rejects.toMatchObject({ status: 500 });
    expect(http.ticketStatus()).toMatchObject({
      ticket: "later",
      state: TicketState.Open,
      polls: 1,
    });

    let polls = 0;
    const boom = new LudoDb({
      transport: async () => {
        polls += 1;
        if (polls === 1) return wire(202, JSON.stringify({ ticket: "down" }));
        throw new Error("socket");
      },
      followCoalesce: true,
      coalesceAttempts: 2,
      coalesceIntervalMs: 0,
      sleep: async () => {},
    });
    await expect(boom.updates()).rejects.toThrow("socket");
    expect(boom.ticketStatus()).toMatchObject({
      ticket: "down",
      state: TicketState.Open,
      ticketed: true,
    });
  });
});
