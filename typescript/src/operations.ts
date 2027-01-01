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

export interface Operation {
  readonly name: string;
  readonly method: "GET" | "POST";
  readonly path: string;
  readonly query: readonly string[];
  readonly csv?: boolean;
  readonly body?: boolean;
}

/**
 * One entry per operation in openapi.json.
 * Tests fail when this list and the document disagree.
 */
export const OPERATIONS = [
  { name: "health", method: "GET", path: "/api/v1/health", query: [] },
  { name: "pulse", method: "GET", path: "/api/v1/pulse", query: [] },
  { name: "catalog", method: "GET", path: "/api/v1/catalog", query: ["cc"] },
  {
    name: "catalogLite",
    method: "GET",
    path: "/api/v1/catalog/lite",
    query: ["cc"],
  },
  {
    name: "catalogCcu",
    method: "GET",
    path: "/api/v1/catalog/ccu",
    query: ["from", "to"],
  },
  {
    name: "studio",
    method: "GET",
    path: "/api/v1/studio",
    query: ["name", "cc"],
  },
  {
    name: "chartsPlayers",
    method: "GET",
    path: "/api/v1/charts/players",
    query: [],
  },
  { name: "chartsGems", method: "GET", path: "/api/v1/charts/gems", query: [] },
  {
    name: "chartsLookups",
    method: "GET",
    path: "/api/v1/charts/lookups",
    query: [],
  },
  {
    name: "chartsSearches",
    method: "GET",
    path: "/api/v1/charts/searches",
    query: [],
  },
  {
    name: "chartsMovers",
    method: "GET",
    path: "/api/v1/charts/movers",
    query: [],
  },
  {
    name: "chartsNew",
    method: "GET",
    path: "/api/v1/charts/new",
    query: ["days"],
  },
  {
    name: "chartsDeals",
    method: "GET",
    path: "/api/v1/charts/deals",
    query: ["cc"],
  },
  {
    name: "chartsUpcoming",
    method: "GET",
    path: "/api/v1/charts/upcoming",
    query: [],
  },
  {
    name: "chartsTracked",
    method: "GET",
    path: "/api/v1/charts/tracked",
    query: [],
  },
  {
    name: "chartsTags",
    method: "GET",
    path: "/api/v1/charts/tags",
    query: ["scope", "type"],
  },
  {
    name: "sceneHeatmap",
    method: "GET",
    path: "/api/v1/scene/heatmap",
    query: ["tag", "studio", "appid"],
  },
  { name: "sales", method: "GET", path: "/api/v1/sales", query: [] },
  { name: "deals", method: "GET", path: "/api/v1/deals", query: ["cc"] },
  { name: "updates", method: "GET", path: "/api/v1/updates", query: [] },
  { name: "policy", method: "GET", path: "/api/v1/policy", query: [] },
  {
    name: "searchApps",
    method: "GET",
    path: "/api/v1/apps",
    query: ["q", "local"],
  },
  { name: "app", method: "GET", path: "/api/v1/apps/{id}", query: ["cc"] },
  {
    name: "appsPlayers",
    method: "GET",
    path: "/api/v1/apps/players",
    query: ["ids"],
  },
  {
    name: "similarApps",
    method: "GET",
    path: "/api/v1/apps/{id}/similar",
    query: [],
  },
  {
    name: "players",
    method: "GET",
    path: "/api/v1/apps/{id}/players",
    query: ["lite", "from", "to"],
  },
  { name: "rank", method: "GET", path: "/api/v1/apps/{id}/rank", query: [] },
  {
    name: "forecast",
    method: "GET",
    path: "/api/v1/apps/{id}/forecast",
    query: ["horizon"],
  },
  {
    name: "prices",
    method: "GET",
    path: "/api/v1/apps/{id}/prices",
    query: [],
  },
  {
    name: "priceHistory",
    method: "GET",
    path: "/api/v1/apps/{id}/prices/history",
    query: ["cc", "from", "to"],
  },
  {
    name: "builds",
    method: "GET",
    path: "/api/v1/apps/{id}/builds",
    query: ["from", "to"],
  },
  { name: "news", method: "GET", path: "/api/v1/apps/{id}/news", query: [] },
  {
    name: "reviews",
    method: "GET",
    path: "/api/v1/apps/{id}/reviews",
    query: ["lang"],
  },
  {
    name: "regions",
    method: "GET",
    path: "/api/v1/apps/{id}/regions",
    query: [],
  },
  {
    name: "exportAppsCsv",
    method: "GET",
    path: "/api/v1/export/apps.csv",
    query: [],
    csv: true,
  },
  {
    name: "exportStudiosCsv",
    method: "GET",
    path: "/api/v1/export/studios.csv",
    query: [],
    csv: true,
  },
  {
    name: "coalesce",
    method: "GET",
    path: "/api/v1/coalesce/{ticket}",
    query: [],
  },
  {
    name: "integrity",
    method: "GET",
    path: "/api/v1/integrity/apps/{id}",
    query: ["from", "to"],
  },
  {
    name: "integrityForPlayers",
    method: "GET",
    path: "/api/v1/integrity/apps/{id}/players/{players}",
    query: [],
  },
  {
    name: "verifyIntegrity",
    method: "POST",
    path: "/api/v1/integrity/verify",
    query: [],
    body: true,
  },
  {
    name: "verifyBuilds",
    method: "POST",
    path: "/api/v1/integrity/builds/verify",
    query: [],
    body: true,
  },
  {
    name: "fingerprintsCsv",
    method: "GET",
    path: "/api/v1/integrity/apps/{id}/fingerprints.csv",
    query: ["from", "to"],
    csv: true,
  },
  {
    name: "buildFingerprintsCsv",
    method: "GET",
    path: "/api/v1/integrity/apps/{id}/build-fingerprints.csv",
    query: ["from", "to"],
    csv: true,
  },
] as const satisfies readonly Operation[];

export type OperationName = (typeof OPERATIONS)[number]["name"];

export function operation(name: OperationName): Operation {
  const found = OPERATIONS.find((item) => item.name === name);
  if (!found) throw new Error(`unknown operation ${name}`);
  return found;
}
