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

import { describe, expect, it, vi } from "vitest";
import { readdirSync, readFileSync, statSync } from "node:fs";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath } from "node:url";
import { LudoDb } from "../src/client.js";
import {
  LudoDbBusyError,
  LudoDbError,
  LudoDbRateLimitError,
  LudoDbValidationError,
} from "../src/errors.js";
import {
  fetchTransport,
  httpError,
  isPendingBody,
  parseJsonBody,
  readTicket,
  type WireResponse,
} from "../src/http.js";
import {
  Country,
  COUNTRIES,
  DISCLAIMER,
  Horizon,
  Language,
  LANGUAGES,
  LIMITS,
  Lookback,
  LudoDb as PublicClient,
  TYPE_SOURCE,
  TagKind,
  TagScope,
  Studios,
  VERSION,
} from "../src/index.js";
import { operation } from "../src/operations.js";
import {
  buildQuery,
  fillPath,
  flag,
  contentSha,
  headerInt,
  normalizeBase,
  normalizeIds,
  optionalCountry,
  optionalDays,
  optionalHorizon,
  optionalKind,
  optionalLanguage,
  optionalQuery,
  optionalScope,
  optionalWindow,
  requireTicket,
  token,
} from "../src/validate.js";
import {
  BuildSample,
  PlayerSample,
  normalizeBuildItems,
  normalizePlayerItems,
} from "../src/samples.js";
import { VERSION as SOURCE_VERSION } from "../src/version.js";
import type { Transport } from "../src/http.js";

function wire(
  status: number,
  text: string,
  headers: Record<string, string> = {},
): WireResponse {
  return { status, headers, text };
}

function scripted(responses: WireResponse[]): {
  transport: Transport;
  urls: string[];
} {
  const urls: string[] = [];
  return {
    urls,
    transport: async (request) => {
      urls.push(request.url);
      const next = responses.shift();
      if (!next) throw new Error("no scripted response");
      return next;
    },
  };
}

describe("version and limits", () => {
  it("publishes the disclaimer and the documented caps", () => {
    expect(VERSION).toMatch(/^\d+\.\d+\.\d+$/);
    expect(VERSION).toBe(SOURCE_VERSION);
    expect(TYPE_SOURCE).toBe("api-docs");
    expect(
      new PublicClient({
        transport: async () => ({ status: 204, headers: {}, text: "" }),
      }),
    ).toBeInstanceOf(PublicClient);
    expect(DISCLAIMER).toContain("not affiliated");
    expect(DISCLAIMER).toContain("Valve Corporation");
    expect(DISCLAIMER).toContain("Musical Pig LLC");
    expect(LudoDb.disclaimer).toBe(DISCLAIMER);
    expect(LIMITS.requestsPerMinute).toBe(120);
    expect(LIMITS.searchMaxChars).toBe(80);
    expect(LIMITS.verifyMaxItems).toBe(100);
    expect(LIMITS.appsPlayersMaxIds).toBe(20);
  });
});

describe("validation helpers", () => {
  it("normalizes the base URL", () => {
    expect(normalizeBase("https://api.ludodb.com")).toBe(
      "https://api.ludodb.com",
    );
    expect(normalizeBase("https://api.ludodb.com/")).toBe(
      "https://api.ludodb.com",
    );
    expect(normalizeBase("https://api.ludodb.com/v1")).toBe(
      "https://api.ludodb.com/v1",
    );
    expect(normalizeBase("http://localhost:9/prefix/?q=1#h")).toBe(
      "http://localhost:9/prefix",
    );
    expect(() => normalizeBase("not a url")).toThrow(LudoDbValidationError);
    expect(() => normalizeBase("ftp://files.example")).toThrow(/http or https/);
    expect(() => normalizeBase("https://user:secret@api.ludodb.com")).toThrow(
      /credentials/,
    );
    expect(() => normalizeBase("https://user@api.ludodb.com")).toThrow(
      /credentials/,
    );
    expect(() => normalizeBase("https://:secret@api.ludodb.com")).toThrow(
      /credentials/,
    );
  });

  it("builds paths and query strings", () => {
    expect(fillPath("/api/v1/health", {})).toBe("/api/v1/health");
    expect(fillPath("/api/v1/apps/{id}", { id: 730 })).toBe("/api/v1/apps/730");
    expect(fillPath("/x/{id}", { id: "a b" })).toBe("/x/a%20b");
    expect(() => fillPath("/x/{id}", {})).toThrow(/missing path parameter id/);
    expect(() =>
      fillPath("/x/{id}", { id: undefined as unknown as number }),
    ).toThrow(/missing path/);
    expect(buildQuery({})).toBe("");
    expect(buildQuery({ a: undefined, b: "", c: "Valve Corp" })).toBe(
      "?c=Valve+Corp",
    );
    expect(buildQuery({ n: 0 })).toBe("?n=0");
  });

  it("checks tokens, flags, windows, and caps", () => {
    expect(token(undefined)).toBeUndefined();
    expect(token(null)).toBeUndefined();
    expect(token("  ")).toBeUndefined();
    expect(token(" us ")).toBe("us");
    expect(() => token(1 as unknown as string)).toThrow(/string/);
    expect(flag(undefined)).toBeUndefined();
    expect(flag(false)).toBeUndefined();
    expect(flag(true)).toBe("1");
    expect(() => flag("yes" as unknown as boolean)).toThrow(/boolean/);
    expect(optionalQuery(undefined)).toBeUndefined();
    expect(optionalQuery("  ")).toBeUndefined();
    expect(optionalQuery("a".repeat(80))).toBe("a".repeat(80));
    expect(optionalQuery("🎮".repeat(80))).toHaveLength(160);
    expect(() => optionalQuery("a".repeat(81))).toThrow(/80/);
    expect(optionalDays(undefined)).toBeUndefined();
    expect(optionalDays(Lookback.Days90)).toBe("90");
    expect(() => optionalDays({} as Lookback)).toThrow(/days/);
    expect(optionalHorizon(undefined)).toBeUndefined();
    expect(optionalHorizon(Horizon.Days7)).toBe("7d");
    expect(() => optionalHorizon({} as Horizon)).toThrow(/horizon/);
    expect(optionalScope(undefined)).toBeUndefined();
    expect(optionalScope(TagScope.Catalog)).toBe("catalog");
    expect(() => optionalScope({} as TagScope)).toThrow(/scope/);
    expect(optionalKind(TagKind.User)).toBe("user");
    expect(() => optionalKind({} as TagKind)).toThrow(/type/);
    expect(COUNTRIES).toHaveLength(251);
    expect(Country.US.wire).toBe("us");
    expect(Country.EU.wire).toBe("eu");
    expect(Country.XK.wire).toBe("xk");
    expect(Country.fromWire(" US ")).toBe(Country.US);
    expect(Country.fromWire("eu")).toBe(Country.EU);
    expect(Country.fromWire(null)).toBeUndefined();
    expect(Country.fromWire("  ")).toBeUndefined();
    expect(Country.fromWire("uk")).toBeUndefined();
    expect(LANGUAGES).toHaveLength(31);
    expect(Language.EN.wire).toBe("english");
    expect(Language.EN.code).toBe("en");
    expect(Language.UK.code).toBe("uk");
    expect(Language.fromWire("en")).toBe(Language.EN);
    expect(Language.fromWire(" ENGLISH ")).toBe(Language.EN);
    expect(Language.fromWire("zh-CN")).toBe(Language.ZH_CN);
    expect(Language.fromWire("brazilian")).toBe(Language.PT_BR);
    expect(Language.fromWire(null)).toBeUndefined();
    expect(Language.fromWire("")).toBeUndefined();
    expect(Language.fromWire("klingon")).toBeUndefined();
    for (const country of COUNTRIES) {
      expect(Country.fromWire(country.wire)).toBe(country);
    }
    for (const language of LANGUAGES) {
      expect(Language.fromWire(language.wire)).toBe(language);
      expect(Language.fromWire(language.code)).toBe(language);
    }
    expect(optionalCountry(undefined)).toBeUndefined();
    expect(optionalCountry(null)).toBeUndefined();
    expect(optionalCountry(Country.US)).toBe("us");
    expect(() => optionalCountry({} as Country)).toThrow(/Country/);
    expect(optionalLanguage(undefined)).toBeUndefined();
    expect(optionalLanguage(Language.EN)).toBe("english");
    expect(() => optionalLanguage({} as Language)).toThrow(/Language/);
    const studioNames = Object.values(Studios);
    expect(new Set(studioNames).size).toBe(studioNames.length);
    expect(Studios.MusicalPig).toBe("Musical Pig");
    expect(Studios.Valve).toBe("Valve");
    expect(
      studioNames.every((name) => name.trim() === name && name.length > 0),
    ).toBe(true);
    expect(optionalWindow(undefined, undefined)).toEqual({});
    expect(optionalWindow("2026-09-01", "2026-09-07")).toEqual({
      from: "2026-09-01",
      to: "2026-09-07",
    });
    expect(optionalWindow("1788660090", "1788663690")).toEqual({
      from: "1788660090",
      to: "1788663690",
    });
    expect(optionalWindow(10, 11)).toEqual({ from: "10", to: "11" });
    expect(optionalWindow(new Date(10_000), new Date(11_000))).toEqual({
      from: "10",
      to: "11",
    });
    expect(() => optionalWindow("2026-09-01", undefined)).toThrow(/together/);
    expect(() => optionalWindow("  ", "2026-09-01")).toThrow(/together/);
    expect(() => optionalWindow("2026-02-31", "2026-03-01")).toThrow(
      /real UTC date/,
    );
    expect(() => optionalWindow("yesterday", "2026-09-01")).toThrow(
      /unix seconds/,
    );
    expect(() => optionalWindow(-1, 1)).toThrow(/unix seconds/);
    expect(() => optionalWindow(1.5, 1)).toThrow(/unix seconds/);
    expect(() => optionalWindow(Number.MAX_SAFE_INTEGER + 1, 1)).toThrow(
      /unix seconds/,
    );
    expect(() => optionalWindow(new Date(Number.NaN), 1)).toThrow(
      /real UTC date/,
    );
    expect(() => optionalWindow(new Date(-5_000), 1)).toThrow(/unix seconds/);
    expect(() => optionalWindow(true as unknown as number, 1)).toThrow(/Date/);
    expect(requireTicket("abc_DEF-1")).toBe("abc_DEF-1");
    expect(() => requireTicket("a/b")).toThrow(/ticket/);
    expect(() => requireTicket("")).toThrow(/ticket/);
    expect(normalizeIds([730])).toBe("730");
    expect(
      normalizeIds(Array.from({ length: 20 }, (_, index) => index)),
    ).toContain("19");
    expect(() => normalizeIds([])).toThrow(/1 to 20/);
    expect(() => normalizeIds(Array.from({ length: 21 }, () => 1))).toThrow(
      /1 to 20/,
    );
    expect(() => normalizeIds("730" as unknown as number[])).toThrow(/1 to 20/);
    expect(() => normalizeIds([-1])).toThrow(/non-negative/);
    expect(headerInt({}, "x-studio-total")).toBeNull();
    expect(headerInt({ "x-studio-total": "  " }, "X-Studio-Total")).toBeNull();
    expect(
      headerInt({ "x-studio-total": "nope" }, "x-studio-total"),
    ).toBeNull();
    expect(headerInt({ "x-studio-total": "42" }, "x-studio-total")).toBe(42);
    expect(
      headerInt({ "x-studio-total": "9".repeat(20) }, "x-studio-total"),
    ).toBeNull();
    const sha =
      "d3626ac30a87e6f7a6428233b3c68299976865fa5508e4267c5415c76af7a772";
    expect(contentSha({})).toBeNull();
    expect(contentSha({ other: "1" })).toBeNull();
    expect(contentSha({ "X-Content-SHA256": "  " })).toBeNull();
    expect(contentSha({ "x-content-sha256": "ab" })).toBeNull();
    expect(contentSha({ "x-content-sha256": "g".repeat(64) })).toBeNull();
    expect(
      contentSha({
        other: "1",
        "X-Content-SHA256": `  ${sha.toUpperCase()}  `,
      }),
    ).toBe(sha);
  });

  it("normalizes verify payloads", () => {
    const hash = "A".repeat(64);
    const player = PlayerSample.of(730, 0, 10);
    expect(normalizePlayerItems([PlayerSample.fingerprint(hash)])).toEqual([
      "a".repeat(64),
    ]);
    expect(normalizePlayerItems([player])).toEqual([
      { appid: 730, players: 0, epochSecond: 10 },
    ]);
    expect(PlayerSample.of(730, 0, new Date(10_000)).wire()).toEqual(
      player.wire(),
    );
    expect(() => normalizePlayerItems([])).toThrow(/1 to 100/);
    expect(() =>
      normalizePlayerItems(
        Array.from({ length: 101 }, () => PlayerSample.fingerprint(hash)),
      ),
    ).toThrow(/100/);
    expect(() => normalizePlayerItems("nope" as unknown as [])).toThrow(
      /1 to 100/,
    );
    expect(() => PlayerSample.fingerprint("abc")).toThrow(/64 hex/);
    expect(() => PlayerSample.fingerprint(1 as unknown as string)).toThrow(
      /64 hex/,
    );
    expect(() =>
      normalizePlayerItems([null as unknown as PlayerSample]),
    ).toThrow(/PlayerSample/);
    expect(() => normalizePlayerItems([{} as unknown as PlayerSample])).toThrow(
      /PlayerSample/,
    );
    expect(() => PlayerSample.of(1.5, 1, 1)).toThrow(/integer/);
    expect(() => PlayerSample.of("730" as unknown as number, 1, 1)).toThrow(
      /integer/,
    );
    expect(() => PlayerSample.of(1, 1, -1)).toThrow(/non-negative/);
    expect(() => PlayerSample.of(1, 1, 1.5)).toThrow(/integer/);
    expect(() => PlayerSample.of(1, 1, Number.MAX_SAFE_INTEGER + 1)).toThrow(
      /integer/,
    );
    expect(() => PlayerSample.of(1, 1, new Date(Number.NaN))).toThrow(
      /real date/,
    );
    expect(() => PlayerSample.of(1, 1, new Date(-5_000))).toThrow(
      /non-negative/,
    );
    expect(() => PlayerSample.of(1, 1, "10" as unknown as number)).toThrow(
      /Date/,
    );
    const built = BuildSample.of(730, 0, "public", 5, "", 9);
    expect(normalizeBuildItems([built, BuildSample.fingerprint(hash)])).toEqual(
      [built.wire(), "a".repeat(64)],
    );
    expect(
      BuildSample.of(730, 0, "public", 5, "", new Date(9_000)).wire(),
    ).toEqual(built.wire());
    expect(() => normalizeBuildItems([null as unknown as BuildSample])).toThrow(
      /BuildSample/,
    );
    expect(() =>
      BuildSample.of(730, 0, 1 as unknown as string, 5, "", 9),
    ).toThrow(/strings/);
    expect(() =>
      BuildSample.of(730, 0, "public", 5, null as unknown as string, 9),
    ).toThrow(/strings/);
    expect(() => BuildSample.of(730, -1, "public", 5, "", 9)).toThrow(/depot/);
    expect(() =>
      BuildSample.of(730, 0, "public", 5, "", "9" as unknown as number),
    ).toThrow(/Date/);
  });
});

describe("wire helpers", () => {
  it("reads tickets and pending bodies", () => {
    expect(readTicket(wire(202, "not-json"))).toEqual({ ticket: "", poll: "" });
    expect(readTicket(wire(202, "null"))).toEqual({ ticket: "", poll: "" });
    expect(readTicket(wire(202, "[]"))).toEqual({ ticket: "", poll: "" });
    expect(readTicket(wire(202, "1"))).toEqual({ ticket: "", poll: "" });
    expect(
      readTicket(wire(202, JSON.stringify({ ticket: 1, poll: 2 }))),
    ).toEqual({
      ticket: "",
      poll: "",
    });
    expect(
      readTicket(
        wire(
          202,
          JSON.stringify({ ticket: "../x", poll: "https://evil.example" }),
        ),
      ),
    ).toEqual({
      ticket: "",
      poll: "https://evil.example",
    });
    expect(readTicket(wire(202, JSON.stringify({ ticket: "abc" })))).toEqual({
      ticket: "abc",
      poll: "/api/v1/coalesce/abc",
    });
    expect(
      readTicket(
        wire(
          202,
          JSON.stringify({ ticket: "abc", poll: "/api/v1/coalesce/abc" }),
        ),
      ),
    ).toEqual({
      ticket: "abc",
      poll: "/api/v1/coalesce/abc",
    });
    expect(isPendingBody(wire(200, "1"))).toBe(false);
    expect(isPendingBody(wire(200, "true"))).toBe(false);
    expect(isPendingBody(wire(200, "{"))).toBe(false);
    expect(isPendingBody(wire(200, "null"))).toBe(false);
    expect(isPendingBody(wire(200, "[]"))).toBe(false);
    expect(isPendingBody(wire(200, JSON.stringify({ status: "ready" })))).toBe(
      false,
    );
    expect(
      isPendingBody(wire(200, JSON.stringify({ status: "pending" }))),
    ).toBe(true);
    expect(parseJsonBody(wire(200, '{"ok":true}'), "/p")).toEqual({ ok: true });
    expect(() => parseJsonBody(wire(200, "{", {}), "/p")).toThrow(/not JSON/);
  });

  it("classifies HTTP errors", () => {
    const json = httpError(
      wire(404, JSON.stringify({ error: "not_found" })),
      "/p",
    );
    expect(json).toBeInstanceOf(LudoDbError);
    expect(json.code).toBe("not_found");
    expect(json.message).toBe("not_found");
    const empty = httpError(wire(500, "   "), "/p");
    expect(empty.code).toBe("http_error");
    expect(empty.message).toBe("HTTP 500");
    expect(empty.body).toBe("   ");
    const text = httpError(wire(500, "  boom  "), "/p");
    expect(text.message).toBe("boom");
    const raw = httpError(wire(500, "[]"), "/p");
    expect(raw.message).toBe("[]");
    const number = httpError(wire(500, "null"), "/p");
    expect(number.message).toBe("null");
    const missing = httpError(wire(500, JSON.stringify({ error: "" })), "/p");
    expect(missing.message).toContain("error");
    const typed = httpError(wire(500, JSON.stringify({ error: 5 })), "/p");
    expect(typed.message).toContain("5");
    const long = httpError(wire(500, "x".repeat(800)), "/p");
    expect(long.message).toHaveLength(500);
    const limited = httpError(
      wire(429, JSON.stringify({ error: "slow_down" })),
      "/p",
    );
    expect(limited).toBeInstanceOf(LudoDbRateLimitError);
    expect(limited.message).toBe("slow_down");
    expect(limited.code).toBe("rate_limit");
    const bare = httpError(wire(429, ""), "/p");
    expect(bare).toBeInstanceOf(LudoDbRateLimitError);
    expect(bare.message).toBe("HTTP 429");
    const plain = new LudoDbError("m", { status: 1, code: "c", path: "/p" });
    expect(plain.body).toBeNull();
    expect(plain.name).toBe("LudoDbError");
    const busy = new LudoDbBusyError("wait", {
      path: "/p",
      ticket: "t",
      poll: "/poll",
    });
    expect(busy.status).toBe(202);
    expect(busy.name).toBe("LudoDbBusyError");
    const busyStatus = new LudoDbBusyError("wait", {
      path: "/p",
      ticket: "",
      poll: "",
      status: 200,
      body: "{}",
    });
    expect(busyStatus.status).toBe(200);
    expect(new LudoDbValidationError("bad").status).toBe(0);
    expect(new LudoDbRateLimitError("slow", { path: "/p" }).body).toBeNull();
  });
});

describe("LudoDb HTTP", () => {
  it("uses fetch, the default base URL, and a caller fetch", async () => {
    const original = globalThis.fetch;
    const impl = vi.fn(async () => ({
      status: 200,
      headers: new Headers({ "X-Test": "yes" }),
      text: async () => JSON.stringify({ ok: true }),
    }));
    globalThis.fetch = impl as unknown as typeof fetch;
    try {
      const client = new LudoDb();
      expect(client.baseUrl).toBe("https://api.ludodb.com");
      await client.health();
      expect(impl).toHaveBeenCalledOnce();
    } finally {
      globalThis.fetch = original;
    }
    const custom = vi.fn(async () => {
      return {
        status: 200,
        headers: { forEach: () => {} },
        text: async () => JSON.stringify({ ok: true }),
      };
    });
    const local = new LudoDb({
      baseUrl: "http://127.0.0.1:9/",
      fetch: custom as unknown as typeof fetch,
    });
    const signal = new AbortController().signal;
    await local.health({ signal });
    expect(local.baseUrl).toBe("http://127.0.0.1:9");
    expect(custom).toHaveBeenCalledOnce();
    const transport = fetchTransport(custom as unknown as typeof fetch);
    await transport({
      url: "http://127.0.0.1:9/api/v1/health",
      method: "GET",
      headers: { accept: "application/json" },
      body: "{}",
      signal,
    });
    expect(custom).toHaveBeenCalledTimes(2);
  });

  it("omits the user agent in the browser and rejects a blank one", async () => {
    const transport = vi.fn<Transport>(async () =>
      wire(200, JSON.stringify({ ok: true })),
    );
    const browser = globalThis as { window?: unknown; document?: unknown };
    const prior = { window: browser.window, document: browser.document };
    browser.window = {};
    try {
      const noDocument = new LudoDb({ transport });
      await noDocument.health();
      expect(transport.mock.calls[0][0].headers["user-agent"]).toContain(
        "ludodb-sdk-typescript/",
      );
      browser.document = {};
      const hidden = new LudoDb({ transport });
      await hidden.health();
      expect(transport.mock.calls[1][0].headers["user-agent"]).toBeUndefined();
    } finally {
      if (prior.window === undefined) delete browser.window;
      else browser.window = prior.window;
      if (prior.document === undefined) delete browser.document;
      else browser.document = prior.document;
    }
    const off = new LudoDb({ transport, userAgent: false });
    await off.health();
    expect(transport.mock.calls[2][0].headers["user-agent"]).toBeUndefined();
    const named = new LudoDb({ transport, userAgent: "  custom  " });
    await named.health();
    expect(transport.mock.calls[3][0].headers["user-agent"]).toBe("custom");
    expect(() => new LudoDb({ userAgent: "   " })).toThrow(/empty/);
  });

  it("rejects bad constructor numbers and aborted signals", async () => {
    expect(() => new LudoDb({ coalesceIntervalMs: -1 })).toThrow(
      /coalesceIntervalMs/,
    );
    expect(() => new LudoDb({ coalesceIntervalMs: Number.NaN })).toThrow(
      /coalesceIntervalMs/,
    );
    expect(
      () => new LudoDb({ coalesceIntervalMs: Number.POSITIVE_INFINITY }),
    ).toThrow(/coalesceIntervalMs/);
    expect(() => new LudoDb({ coalesceAttempts: 0 })).toThrow(
      /coalesceAttempts/,
    );
    expect(() => new LudoDb({ coalesceAttempts: 1.5 })).toThrow(
      /coalesceAttempts/,
    );
    expect(() => new LudoDb({ coalesceAttempts: 101 })).toThrow(
      /coalesceAttempts/,
    );
    const transport = vi.fn(async () => wire(200, "{}"));
    const client = new LudoDb({
      transport,
      coalesceIntervalMs: 0,
      coalesceAttempts: 1,
    });
    const stopped = AbortSignal.abort(new Error("stop"));
    await expect(client.health({ signal: stopped })).rejects.toThrow("stop");
    const plain = AbortSignal.abort("plain");
    await expect(client.pulse({ signal: plain })).rejects.toThrow(DOMException);
    expect(transport).not.toHaveBeenCalled();
  });

  it("surfaces status codes for JSON and CSV", async () => {
    const json = scripted([
      wire(
        202,
        JSON.stringify({ ticket: "abc", poll: "https://evil.example/x" }),
      ),
      wire(500, JSON.stringify({ error: "not_found" })),
      wire(100, ""),
      wire(200, "{"),
    ]);
    const client = new LudoDb({
      transport: json.transport,
      sleep: async () => {},
    });
    const busy = await client.health().then(
      () => {
        throw new Error("expected busy");
      },
      (error: unknown) => error,
    );
    expect(busy).toBeInstanceOf(LudoDbBusyError);
    expect((busy as LudoDbBusyError).ticket).toBe("abc");
    expect((busy as LudoDbBusyError).poll).toBe("https://evil.example/x");
    expect(json.urls).toHaveLength(1);
    await expect(client.health()).rejects.toMatchObject({
      status: 500,
      code: "not_found",
    });
    await expect(client.health()).rejects.toMatchObject({
      status: 100,
      code: "http_error",
    });
    await expect(client.health()).rejects.toMatchObject({
      code: "invalid_json",
    });

    const csv = scripted([
      wire(202, JSON.stringify({ ticket: "abc" })),
      wire(500, "nope"),
      wire(100, ""),
      wire(200, ""),
    ]);
    const sheets = new LudoDb({
      transport: csv.transport,
      sleep: async () => {},
    });
    await expect(sheets.exportAppsCsv()).rejects.toBeInstanceOf(
      LudoDbBusyError,
    );
    await expect(sheets.exportAppsCsv()).rejects.toMatchObject({
      message: "nope",
    });
    await expect(sheets.exportAppsCsv()).rejects.toMatchObject({ status: 100 });
    await expect(sheets.exportAppsCsv()).resolves.toBe("");
  });

  it("follows a coalesce ticket only on this host", async () => {
    const responses = [
      wire(
        202,
        JSON.stringify({ ticket: "bad/../x", poll: "https://evil.example" }),
      ),
      wire(
        202,
        JSON.stringify({
          ticket: "ticket_1",
          poll: "https://evil.example/steal",
        }),
      ),
      wire(200, JSON.stringify({ status: "pending", ticket: "ticket_1" })),
      wire(500, "still-broken"),
      wire(202, JSON.stringify({ ticket: "ticket_2" })),
      wire(202, JSON.stringify({ status: "pending", ticket: "ticket_2" })),
      wire(200, JSON.stringify({ ok: true })),
    ];
    const { transport, urls } = scripted(responses);
    const slept: number[] = [];
    const client = new LudoDb({
      baseUrl: "https://api.ludodb.com",
      transport,
      followCoalesce: true,
      coalesceAttempts: 2,
      coalesceIntervalMs: 0,
      sleep: async (ms) => {
        slept.push(ms);
      },
    });
    await expect(client.health()).rejects.toBeInstanceOf(LudoDbBusyError);
    expect(urls).toHaveLength(1);

    await expect(client.health()).rejects.toMatchObject({
      status: 500,
      path: "/api/v1/coalesce/ticket_1",
    });
    expect(urls[1]).toBe("https://api.ludodb.com/api/v1/health");
    expect(urls[2]).toBe("https://api.ludodb.com/api/v1/coalesce/ticket_1");
    expect(urls[3]).toBe("https://api.ludodb.com/api/v1/coalesce/ticket_1");
    expect(slept).toEqual([0]);

    await expect(client.health().then((health) => health.raw)).resolves.toEqual(
      {
        ok: true,
      },
    );
    expect(urls.some((url) => url.includes("evil.example"))).toBe(false);

    const quiet = new LudoDb({
      transport: async () => wire(200, JSON.stringify({ ok: true })),
      followCoalesce: true,
      coalesceAttempts: 1,
      coalesceIntervalMs: 0,
      sleep: async () => {
        throw new Error("should not sleep");
      },
    });
    await expect(quiet.health().then((health) => health.raw)).resolves.toEqual({
      ok: true,
    });

    const once = scripted([
      wire(202, JSON.stringify({ ticket: "only" })),
      wire(200, JSON.stringify({ status: "pending" })),
    ]);
    const single = new LudoDb({
      transport: once.transport,
      followCoalesce: true,
      coalesceAttempts: 1,
      coalesceIntervalMs: 0,
      sleep: async () => {
        throw new Error("should not sleep");
      },
    });
    await expect(single.policy()).rejects.toBeInstanceOf(LudoDbBusyError);
    expect(once.urls).toHaveLength(2);
  });

  it("uses the default sleeper and keeps the studio header", async () => {
    const responses = [
      wire(202, JSON.stringify({ ticket: "later" })),
      wire(200, JSON.stringify({ status: "pending" })),
      wire(200, JSON.stringify([{ appid: 730 }]), { "x-studio-total": "7" }),
      wire(200, JSON.stringify([{ appid: 570 }])),
      wire(200, JSON.stringify([{ appid: 570 }]), { "x-studio-total": "nope" }),
      wire(200, JSON.stringify([{ appid: 1 }])),
    ];
    const { transport } = scripted(responses);
    const client = new LudoDb({
      transport,
      followCoalesce: true,
      coalesceAttempts: 3,
      coalesceIntervalMs: 0,
    });
    const signal = new AbortController().signal;
    const valve = await client.studio({ name: Studios.Valve }, { signal });
    expect(valve.apps.raw).toEqual([{ appid: 730 }]);
    expect(valve.total).toBe(7);
    const other = await client.studio({ name: "Other", cc: Country.US });
    expect(other.apps.raw).toEqual([{ appid: 570 }]);
    expect(other.total).toBeNull();
    const plain = await client.studio({ name: "Other" });
    expect(plain.apps.raw).toEqual([{ appid: 570 }]);
    expect(plain.total).toBeNull();
    await expect(client.studio({ name: "  " })).rejects.toThrow(/name/);
    expect(() => client.sceneHeatmap({ appid: -1 })).toThrow(/appid/);
    await expect(
      client.sceneHeatmap({}).then((row) => row.raw),
    ).resolves.toEqual([{ appid: 1 }]);
  });

  it("rejects an unknown operation name", () => {
    expect(() => operation("missing" as "health")).toThrow(/unknown operation/);
  });

  it("reads X-Content-SHA256 from the response, not the body", async () => {
    const sha =
      "d3626ac30a87e6f7a6428233b3c68299976865fa5508e4267c5415c76af7a772";
    const { transport } = scripted([
      wire(200, JSON.stringify({ ok: true }), {
        "X-Content-SHA256": sha.toUpperCase(),
      }),
      wire(200, JSON.stringify([{ appid: 730 }]), { "X-Content-SHA256": sha }),
      wire(200, JSON.stringify([{ appid: 730 }]), {
        "X-Content-SHA256": sha,
        "x-studio-total": "3",
      }),
      wire(200, JSON.stringify({ ok: false })),
      wire(200, "appid,name\n", { "X-Content-SHA256": "zz" }),
      wire(200, "appid,name\n", { "X-Content-SHA256": sha }),
      wire(202, JSON.stringify({ ticket: "t1" }), {
        "X-Content-SHA256": "b".repeat(64),
      }),
      wire(200, JSON.stringify({ ok: true }), { "X-Content-SHA256": sha }),
    ]);
    const db = new LudoDb({
      transport,
      followCoalesce: true,
      coalesceIntervalMs: 0,
      coalesceAttempts: 2,
    });
    const health = await db.health();
    expect(health.sha).toBe(sha);
    expect(db.sha).toBe(sha);
    expect(health.field("sha")).toBeUndefined();
    const charts = await db.chartsPlayers();
    expect(charts.sha).toBe(sha);
    expect(charts.get(0).sha).toBeNull();
    const studio = await db.studio({ name: "Valve" });
    expect(studio.sha).toBe(sha);
    expect(studio.apps.sha).toBeNull();
    expect(studio.total).toBe(3);
    const pulse = await db.pulse();
    expect(pulse.sha).toBeNull();
    expect(db.sha).toBeNull();
    await expect(db.exportAppsCsv()).resolves.toBe("appid,name\n");
    expect(db.sha).toBeNull();
    await expect(db.exportAppsCsv()).resolves.toBe("appid,name\n");
    expect(db.sha).toBe(sha);
    const again = await db.health();
    expect(again.sha).toBe(sha);
    expect(db.sha).toBe(sha);
  });
});

describe("license", () => {
  it("names Musical Pig LLC on the Apache license and in source files", () => {
    const root = resolve(dirname(fileURLToPath(import.meta.url)), "..");
    const license = readFileSync(join(root, "LICENSE"), "utf8");
    const attribution = readFileSync(join(root, "NOTICE"), "utf8");
    expect(license).toContain("Apache License");
    expect(license).toContain("Version 2.0, January 2004");
    expect(license).toContain("http://www.apache.org/licenses/");
    expect(attribution).toBe("ludodb-sdk\nCopyright 2027 Musical Pig LLC\n");
    const files = [
      ...walk(join(root, "src")),
      ...walk(join(root, "test")),
      ...walk(join(root, "scripts")),
    ];
    const missing = files.filter((path) => {
      const head = readFileSync(path, "utf8")
        .split("\n")
        .slice(0, 20)
        .join("\n");
      return (
        !head.includes("Copyright 2027 Musical Pig LLC") ||
        !head.includes("SPDX-License-Identifier: Apache-2.0") ||
        !head.includes(
          'Licensed under the Apache License, Version 2.0 (the "License");',
        )
      );
    });
    expect(missing).toEqual([]);
  });
});

function walk(dir: string): string[] {
  const out: string[] = [];
  for (const name of readdirSync(dir)) {
    const path = join(dir, name);
    if (statSync(path).isDirectory()) out.push(...walk(path));
    else if (/\.(ts|tsx|mjs)$/.test(name)) out.push(path);
  }
  return out;
}
