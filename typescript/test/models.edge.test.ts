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
import {
  AppCard,
  CatalogCounts,
  DocList,
  Health,
  JsonDoc,
  Pulse,
  TrackedChart,
} from "../src/models.js";

describe("response field edges", () => {
  it("treats a missing or wrong type as empty", () => {
    const blank = new Health(null);
    expect(blank.ok).toBeNull();
    expect(blank.name).toBeNull();
    expect(blank.steam).toBeNull();
    expect(blank.catalog).toBeNull();
    expect(blank.notices).toEqual([]);
    expect(blank.field("ok")).toBeUndefined();
    expect(blank.missed()).toEqual({});

    const wrong = new Health({
      ok: "yes",
      name: 1,
      steam: [],
      catalog: "no",
      notices: "no",
    });
    expect(wrong.ok).toBeNull();
    expect(wrong.name).toBeNull();
    expect(wrong.steam).toBeNull();
    expect(wrong.catalog).toBeNull();
    expect(wrong.notices).toEqual([]);

    const counts = new TrackedChart({ counts: [3, "s", 1.5] });
    expect(counts.counts).toEqual([3, 1.5]);
    expect(new TrackedChart({ counts: "no" }).counts).toEqual([]);

    expect(new CatalogCounts({ titles: "x" }).titles).toBeNull();
    expect(new AppCard({ tags: 1 }).tags).toEqual([]);

    const card = new AppCard({
      tags: ["s", 1],
      dlc: "no",
      editions: [1, { a: 1 }],
    });
    expect(card.tags).toEqual(["s"]);
    expect(card.dlc).toEqual([]);
    expect(card.editions).toEqual([1, { a: 1 }]);

    expect(new Pulse({ mostPlayed: "no" }).mostPlayed).toEqual([]);
    expect(
      new Pulse({
        mostPlayed: [1, { appid: 3, name: "s", currentPlayers: 3 }],
      }).mostPlayed,
    ).toHaveLength(1);

    expect(new DocList({ a: 1 }, Health).size).toBe(0);
    const array = new JsonDoc([], []);
    expect(array.field("a")).toBeUndefined();
    expect(array.missed()).toEqual({});
  });
});
