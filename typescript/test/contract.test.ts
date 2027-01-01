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

import { readFileSync } from "node:fs";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";
import { describe, expect, it } from "vitest";
import { Country } from "../src/country.js";
import { Studios } from "../src/studios.js";
import { Horizon, Lookback, TagKind, TagScope } from "../src/enums.js";
import { Language } from "../src/language.js";
import { LudoDb } from "../src/client.js";
import { BuildSample, PlayerSample } from "../src/samples.js";
import type { WireRequest } from "../src/http.js";
import {
  OPERATIONS,
  type Operation,
  type OperationName,
} from "../src/operations.js";

interface SpecParameter {
  name: string;
  in: string;
  required?: boolean;
}

interface SpecOperation {
  parameters?: SpecParameter[];
  requestBody?: { content?: Record<string, { example?: unknown }> };
  responses?: Record<
    string,
    { content?: Record<string, { example?: unknown }> }
  >;
}

const spec = JSON.parse(
  readFileSync(
    join(dirname(fileURLToPath(import.meta.url)), "..", "..", "openapi.json"),
    "utf8",
  ),
) as {
  paths: Record<string, Record<string, SpecOperation>>;
};

const IDENTIFIER = /^[A-Za-z_][A-Za-z0-9_]*$/;

interface PlayerExample {
  items: Array<
    string | { appid: number; players: number; epochSecond: number }
  >;
}

interface BuildExample {
  items: Array<
    | string
    | {
        appid: number;
        depot: number;
        branch: string;
        buildId: number;
        manifest: string;
        epochSecond: number;
      }
  >;
}

function playerSamples(items: PlayerExample["items"]): PlayerSample[] {
  return items.map((item) =>
    typeof item === "string"
      ? PlayerSample.fingerprint(item)
      : PlayerSample.of(item.appid, item.players, item.epochSecond),
  );
}

function buildSamples(items: BuildExample["items"]): BuildSample[] {
  return items.map((item) =>
    typeof item === "string"
      ? BuildSample.fingerprint(item)
      : BuildSample.of(
          item.appid,
          item.depot,
          item.branch,
          item.buildId,
          item.manifest,
          item.epochSecond,
        ),
  );
}

function specOperations(): Map<
  string,
  { method: string; path: string; query: Set<string>; op: SpecOperation }
> {
  const map = new Map<
    string,
    { method: string; path: string; query: Set<string>; op: SpecOperation }
  >();
  for (const [path, methods] of Object.entries(spec.paths)) {
    for (const [method, op] of Object.entries(methods)) {
      if (method === "parameters") continue;
      const raw = (op.parameters ?? [])
        .filter((item) => item.in === "query")
        .map((item) => item.name);
      const query = new Set(raw.filter((name) => IDENTIFIER.test(name)));
      if (raw.includes("from, to")) {
        query.add("from");
        query.add("to");
      }
      map.set(`${method.toUpperCase()} ${path}`, {
        method: method.toUpperCase(),
        path,
        query,
        op,
      });
    }
  }
  return map;
}

function exampleOf(op: SpecOperation): unknown {
  const content = op.responses?.["200"]?.content ?? {};
  const media = content["application/json"] ?? content["text/csv"];
  if (!media || !("example" in media)) throw new Error("missing example");
  return media.example;
}

describe("openapi contract", () => {
  const documented = specOperations();

  it("lists every operation once and no others", () => {
    expect(documented.size).toBe(43);
    const keys = OPERATIONS.map((item) => `${item.method} ${item.path}`);
    expect(new Set(keys).size).toBe(keys.length);
    expect(keys.sort()).toEqual([...documented.keys()].sort());
    for (const item of OPERATIONS) {
      const specOp = documented.get(`${item.method} ${item.path}`);
      expect(specOp, item.path).toBeDefined();
      expect(new Set(item.query)).toEqual(specOp?.query);
      const pathParams = [...item.path.matchAll(/\{([^}]+)\}/g)].map(
        (match) => match[1],
      );
      const specParams = (specOp?.op.parameters ?? [])
        .filter((param) => param.in === "path")
        .map((param) => param.name);
      expect(pathParams.sort()).toEqual(specParams.sort());
      expect(typeof LudoDb.prototype[item.name as keyof LudoDb]).toBe(
        "function",
      );
    }
  });

  it("calls every method and parses the published example", async () => {
    const requests: WireRequest[] = [];
    let example: unknown = null;
    const client = new LudoDb({
      transport: async (request) => {
        requests.push(request);
        const url = new URL(request.url);
        const headers: Record<string, string> = {};
        if (url.pathname === "/api/v1/studio") headers["x-studio-total"] = "42";
        return {
          status: 200,
          headers,
          text: typeof example === "string" ? example : JSON.stringify(example),
        };
      },
      sleep: async () => {},
      coalesceIntervalMs: 0,
    });

    const playerBody = documented.get("POST /api/v1/integrity/verify")?.op
      .requestBody?.content?.["application/json"]?.example as PlayerExample;
    const buildBody = documented.get("POST /api/v1/integrity/builds/verify")?.op
      .requestBody?.content?.["application/json"]?.example as BuildExample;
    const players = playerSamples(playerBody.items);
    const builds = buildSamples(buildBody.items);

    const invoke = (
      mode: "min" | "full",
    ): Record<OperationName, () => Promise<unknown>> => {
      const full = mode === "full";
      const cc = full ? { cc: Country.US } : undefined;
      const span = full ? { from: "2026-09-01", to: "2026-09-07" } : undefined;
      return {
        health: () => client.health(),
        pulse: () => client.pulse(),
        catalog: () => client.catalog(cc),
        catalogLite: () => client.catalogLite(cc),
        catalogCcu: () => client.catalogCcu(span),
        studio: () =>
          client.studio(
            full
              ? { name: Studios.Valve, cc: Country.US }
              : { name: Studios.Valve },
          ),
        chartsPlayers: () => client.chartsPlayers(),
        chartsGems: () => client.chartsGems(),
        chartsLookups: () => client.chartsLookups(),
        chartsSearches: () => client.chartsSearches(),
        chartsMovers: () => client.chartsMovers(),
        chartsNew: () =>
          client.chartsNew(full ? { days: Lookback.Days90 } : undefined),
        chartsDeals: () => client.chartsDeals(cc),
        chartsUpcoming: () => client.chartsUpcoming(),
        chartsTracked: () => client.chartsTracked(),
        chartsTags: () =>
          client.chartsTags(
            full ? { scope: TagScope.Catalog, type: TagKind.User } : undefined,
          ),
        sceneHeatmap: () =>
          client.sceneHeatmap(
            full
              ? { tag: "Indie", studio: Studios.Valve, appid: 730 }
              : undefined,
          ),
        sales: () => client.sales(),
        deals: () => client.deals(cc),
        updates: () => client.updates(),
        policy: () => client.policy(),
        searchApps: () =>
          client.searchApps(full ? { q: "counter", local: true } : undefined),
        app: () => client.app(730, cc),
        appsPlayers: () => client.appsPlayers([730, 570]),
        similarApps: () => client.similarApps(730),
        players: () =>
          client.players(
            730,
            full ? { lite: true, from: span?.from, to: span?.to } : undefined,
          ),
        rank: () => client.rank(730),
        forecast: () =>
          client.forecast(730, full ? { horizon: Horizon.Days7 } : undefined),
        prices: () => client.prices(730),
        priceHistory: () =>
          client.priceHistory(
            730,
            full
              ? { cc: Country.US, from: span?.from, to: span?.to }
              : undefined,
          ),
        builds: () => client.builds(730, span),
        news: () => client.news(730),
        reviews: () =>
          client.reviews(730, full ? { lang: Language.EN } : undefined),
        regions: () => client.regions(730),
        exportAppsCsv: () => client.exportAppsCsv(),
        exportStudiosCsv: () => client.exportStudiosCsv(),
        coalesce: () => client.coalesce("a1b2c3d4e5f6g7h8i9j0"),
        integrity: () => client.integrity(730, span),
        integrityForPlayers: () => client.integrityForPlayers(730, 547351),
        verifyIntegrity: () => client.verifyIntegrity(players),
        verifyBuilds: () => client.verifyBuilds(builds),
        fingerprintsCsv: () => client.fingerprintsCsv(730, span),
        buildFingerprintsCsv: () => client.buildFingerprintsCsv(730, span),
      };
    };

    expect(Object.keys(invoke("min")).sort()).toEqual(
      OPERATIONS.map((item) => item.name).sort(),
    );

    for (const mode of ["min", "full"] as const) {
      const fns = invoke(mode);
      for (const raw of OPERATIONS) {
        const item = raw as Operation;
        if (mode === "full" && item.query.length === 0) continue;
        const specOp = documented.get(`${item.method} ${item.path}`);
        example = exampleOf(specOp!.op);
        const before = requests.length;
        const result = await fns[item.name as OperationName]();
        const request = requests[requests.length - 1];
        expect(requests.length).toBe(before + 1);
        const url = new URL(request.url);
        expect(request.method).toBe(item.method);
        expect(url.pathname).toBe(
          item.path
            .replace("{id}", "730")
            .replace("{players}", "547351")
            .replace("{ticket}", "a1b2c3d4e5f6g7h8i9j0"),
        );
        expect(url.origin).toBe("https://api.ludodb.com");
        if (mode === "full") {
          for (const key of item.query)
            expect(url.searchParams.get(key)).toBeTruthy();
        }
        if (item.name === "searchApps" && mode === "full") {
          expect(url.searchParams.get("q")).toBe("counter");
          expect(url.searchParams.get("local")).toBe("1");
        }
        if (item.name === "players" && mode === "full")
          expect(url.searchParams.get("lite")).toBe("1");
        if (item.name === "appsPlayers")
          expect(url.searchParams.get("ids")).toBe("730,570");
        expect(request.headers.accept).toBe(
          item.csv ? "text/csv, application/json" : "application/json",
        );
        expect(request.headers["user-agent"]).toContain(
          "ludodb-sdk-typescript/",
        );
        if (item.body) {
          expect(request.headers["content-type"]).toBe("application/json");
          expect(JSON.parse(request.body ?? "")).toEqual(
            item.name === "verifyIntegrity" ? playerBody : buildBody,
          );
        } else {
          expect(request.body).toBeUndefined();
        }
        const exampleBody = exampleOf(specOp!.op);
        if (item.name === "studio") {
          const studio = result as {
            apps: { raw: unknown };
            total: number | null;
          };
          expect(studio.apps.raw).toEqual(exampleBody);
          expect(studio.total).toBe(42);
        } else if (item.csv) {
          expect(result).toEqual(exampleBody);
        } else {
          expect((result as { raw: unknown }).raw).toEqual(exampleBody);
        }
      }
    }
  });
});
