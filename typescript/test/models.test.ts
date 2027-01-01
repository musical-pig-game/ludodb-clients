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
  DocList,
  JsonDoc,
  SteamFlag,
  CatalogCounts,
  PulseCard,
  SeriesPoint,
  LookupRow,
  MoverRow,
  NewReleaseRow,
  ChartDealRow,
  UpcomingRow,
  TrackedTitle,
  TagSegment,
  TagRollup,
  HeatmapDay,
  SaleEvent,
  Deal,
  UpdateRow,
  Ingest,
  PlayerSnapshot,
  GapFill,
  ForecastPeak,
  ForecastModel,
  ForecastLines,
  ReviewBucket,
  RegionalPrice,
  BuildRow,
  NewsItem,
  RegionSku,
  FingerprintRow,
  PlayerVerifyResult,
  BuildVerifyResult,
  AppCard,
  Health,
  Pulse,
  CatalogCcu,
  TrackedChart,
  TagChart,
  Heatmap,
  Policy,
  PlayerSeries,
  Rank,
  Forecast,
  PriceHistory,
  Reviews,
  CoalescePending,
  PlayerVerifyResponse,
  BuildVerifyResponse,
} from "../src/models.js";

const samples = {
  SteamFlag: { exhausted: true, extra: true },
  CatalogCounts: { titles: 3, limit: 3, priced: 3, extra: true },
  PulseCard: { appid: 3, name: "s", currentPlayers: 3, extra: true },
  SeriesPoint: { t: 3, v: 3, extra: true },
  LookupRow: {
    appid: 3,
    name: "s",
    headerImage: "s",
    hits: 3,
    firstAt: "s",
    lastAt: "s",
    hours: 3,
    peakHourHits: 3,
    extra: true,
  },
  MoverRow: {
    appid: 3,
    name: "s",
    headerImage: "s",
    currentPlayers: 3,
    expected: 3,
    residualPct: 1.5,
    delta24h: 3,
    steamDeck: "s",
    mature: true,
    reviewPositive: 3,
    reviewNegative: 3,
    reviewDelta: 3,
    extra: true,
  },
  NewReleaseRow: {
    appid: 3,
    name: "s",
    releaseDate: "s",
    currentPlayers: 3,
    extra: true,
  },
  ChartDealRow: {
    appid: 3,
    name: "s",
    priceCents: 3,
    priceInitialCents: 3,
    extra: true,
  },
  UpcomingRow: {
    appid: 3,
    name: "s",
    comingSoon: true,
    releaseDate: "s",
    extra: true,
  },
  TrackedTitle: { appid: 3, name: "s", currentPlayers: 3, extra: true },
  TagSegment: { name: "s", titles: 3, share: 1.5, extra: true },
  TagRollup: {
    name: "s",
    titles: 3,
    share: 1.5,
    rest: 3,
    segments: [{ name: "s", titles: 3, share: 1.5, extra: true }],
    extra: true,
  },
  HeatmapDay: { date: "s", mean: 3, peak: 3, extra: true },
  SaleEvent: {
    name: "s",
    kind: "s",
    starts: "s",
    ends: "s",
    source: "s",
    extra: true,
  },
  Deal: {
    appid: 3,
    name: "s",
    cc: "s",
    currency: "s",
    cents: 3,
    initialCents: 3,
    discount: 3,
    extra: true,
  },
  UpdateRow: {
    appid: 3,
    name: "s",
    buildId: 3,
    branch: "s",
    at: "s",
    extra: true,
  },
  Ingest: {
    kind: "s",
    count: 3,
    fingerprint: "s",
    note: "s",
    at: "s",
    extra: true,
  },
  PlayerSnapshot: { appid: 3, current: 3, sampledAt: "s", extra: true },
  GapFill: {
    active: true,
    since: "s",
    series: [{ t: 3, v: 3, extra: true }],
    extra: true,
  },
  ForecastPeak: { t: 3, v: 3, extra: true },
  ForecastModel: {
    now: 3,
    daily: 3,
    sigma: 3,
    mapePct: 1.5,
    season: "s",
    trajectory: "s",
    kind: "s",
    extra: true,
  },
  ForecastLines: {
    fit: [{ t: 3, v: 3, extra: true }],
    low: [{ t: 3, v: 3, extra: true }],
    likely: [{ t: 3, v: 3, extra: true }],
    high: [{ t: 3, v: 3, extra: true }],
    tags: [{ t: 3, v: 3, extra: true }],
    extra: true,
  },
  ReviewBucket: { desc: "s", total: 3, positive: 3, negative: 3, extra: true },
  RegionalPrice: {
    cc: "s",
    currency: "s",
    cents: 3,
    initialCents: 3,
    discount: 3,
    sampledAt: "s",
    extra: true,
  },
  BuildRow: {
    buildId: 3,
    branch: "s",
    description: "s",
    timeUpdated: "s",
    depot: 3,
    manifest: "s",
    epochSecond: 3,
    fingerprint: "s",
    extra: true,
  },
  NewsItem: { gid: "s", title: "s", url: "s", at: "s", feed: "s", extra: true },
  RegionSku: { cc: "s", available: true, reason: "s", extra: true },
  FingerprintRow: {
    fingerprint: "s",
    appid: 3,
    players: 3,
    epochSecond: 3,
    at: "s",
    note: "s",
    extra: true,
  },
  PlayerVerifyResult: {
    valid: true,
    fingerprint: "s",
    appid: 3,
    players: 3,
    epochSecond: 3,
    at: "s",
    note: "s",
    extra: true,
  },
  BuildVerifyResult: {
    valid: true,
    fingerprint: "s",
    appid: 3,
    depot: 3,
    branch: "s",
    buildId: 3,
    manifest: "s",
    epochSecond: 3,
    at: "s",
    note: "s",
    extra: true,
  },
  AppCard: {
    appid: 3,
    name: "s",
    type: "s",
    headerImage: "s",
    developers: "s",
    publishers: "s",
    free: true,
    mature: true,
    requiredAge: 3,
    tags: ["s"],
    currentPlayers: 3,
    peakAll: 3,
    peak24h: 3,
    delta24h: 3,
    reviewPositive: 3,
    reviewNegative: 3,
    releaseDate: "s",
    comingSoon: true,
    shortDescription: "s",
    usCents: 3,
    usInitialCents: 3,
    usLowCents: 3,
    steamDeck: "s",
    steamAi: true,
    dlc: ["u"],
    editions: ["u"],
    extra: true,
  },
  Health: {
    ok: true,
    name: "s",
    operator: "s",
    operatorUrl: "s",
    steam: { exhausted: true, extra: true },
    slow: true,
    catalog: { titles: 3, limit: 3, priced: 3, extra: true },
    notices: ["u"],
    extra: true,
  },
  Pulse: {
    comingSoon: [{ appid: 3, name: "s", currentPlayers: 3, extra: true }],
    updated: [{ appid: 3, name: "s", currentPlayers: 3, extra: true }],
    mostPlayed: [{ appid: 3, name: "s", currentPlayers: 3, extra: true }],
    topRated: [{ appid: 3, name: "s", currentPlayers: 3, extra: true }],
    deals: [{ appid: 3, name: "s", currentPlayers: 3, extra: true }],
    gems: [{ appid: 3, name: "s", currentPlayers: 3, extra: true }],
    moving: [{ appid: 3, name: "s", currentPlayers: 3, extra: true }],
    week: [{ appid: 3, name: "s", currentPlayers: 3, extra: true }],
    extra: true,
  },
  CatalogCcu: {
    current: 3,
    sampledAt: "s",
    series: [{ t: 3, v: 3, extra: true }],
    extra: true,
  },
  TrackedChart: {
    counts: [3],
    titles: [{ appid: 3, name: "s", currentPlayers: 3, extra: true }],
    extra: true,
  },
  TagChart: {
    titles: 3,
    tags: [
      {
        name: "s",
        titles: 3,
        share: 1.5,
        rest: 3,
        segments: [{ name: "s", titles: 3, share: 1.5, extra: true }],
        extra: true,
      },
    ],
    extra: true,
  },
  Heatmap: {
    label: "s",
    titles: 3,
    from: "s",
    to: "s",
    days: [{ date: "s", mean: 3, peak: 3, extra: true }],
    extra: true,
  },
  Policy: {
    statement: "s",
    chartsEdited: true,
    publisherOptOut: true,
    operator: "s",
    operatorUrl: "s",
    recentIngests: [
      {
        kind: "s",
        count: 3,
        fingerprint: "s",
        note: "s",
        at: "s",
        extra: true,
      },
    ],
    extra: true,
  },
  PlayerSeries: {
    appid: 3,
    current: 3,
    peak24h: 3,
    peakAll: 3,
    intervalMs: 3,
    sampledAt: "s",
    steam: { exhausted: true, extra: true },
    gapFill: {
      active: true,
      since: "s",
      series: [{ t: 3, v: 3, extra: true }],
      extra: true,
    },
    onLadder: true,
    rank: 3,
    ladderMs: 3,
    series: [{ t: 3, v: 3, extra: true }],
    extra: true,
  },
  Rank: {
    appid: 3,
    rank: 3,
    onLadder: true,
    ladderMs: 3,
    band: "s",
    extra: true,
  },
  Forecast: {
    ok: true,
    horizonHours: 3,
    lines: {
      fit: [{ t: 3, v: 3, extra: true }],
      low: [{ t: 3, v: 3, extra: true }],
      likely: [{ t: 3, v: 3, extra: true }],
      high: [{ t: 3, v: 3, extra: true }],
      tags: [{ t: 3, v: 3, extra: true }],
      extra: true,
    },
    mapePct: 1.5,
    missPct: 1.5,
    trajectory: "s",
    peak: { t: 3, v: 3, extra: true },
    model: {
      now: 3,
      daily: 3,
      sigma: 3,
      mapePct: 1.5,
      season: "s",
      trajectory: "s",
      kind: "s",
      extra: true,
    },
    extra: true,
  },
  PriceHistory: {
    appid: 3,
    cc: "s",
    lowCents: 3,
    lowAt: "s",
    series: [{ t: 3, v: 3, extra: true }],
    extra: true,
  },
  Reviews: {
    recent: { desc: "s", total: 3, positive: 3, negative: 3, extra: true },
    language: { desc: "s", total: 3, positive: 3, negative: 3, extra: true },
    languageCode: "s",
    languageLabel: "s",
    extra: true,
  },
  CoalescePending: { status: "s", ticket: "s", extra: true },
  PlayerVerifyResponse: {
    results: [
      {
        valid: true,
        fingerprint: "s",
        appid: 3,
        players: 3,
        epochSecond: 3,
        at: "s",
        note: "s",
        extra: true,
      },
    ],
    extra: true,
  },
  BuildVerifyResponse: {
    results: [
      {
        valid: true,
        fingerprint: "s",
        appid: 3,
        depot: 3,
        branch: "s",
        buildId: 3,
        manifest: "s",
        epochSecond: 3,
        at: "s",
        note: "s",
        extra: true,
      },
    ],
    extra: true,
  },
} as Record<string, unknown>;

describe("response models", () => {
  it("keeps keys the documented type does not name", () => {
    const blank = new JsonDoc(null, []);
    expect(blank.field("a")).toBeUndefined();
    expect(blank.missed()).toEqual({});
    const doc = new JsonDoc({ a: 1, b: "s" }, ["a"]);
    expect(doc.field("a")).toBe(1);
    expect(doc.missed()).toEqual({ b: "s" });
    const listed = new DocList([{ a: 1 }, 5], Health);
    expect(listed.raw).toEqual([{ a: 1 }, 5]);
    expect(listed.size).toBe(1);
    expect(listed.get(0).field("a")).toBe(1);
    expect(new DocList(null, Health).size).toBe(0);
  });
  it("reads SteamFlag", () => {
    const doc = new SteamFlag(samples.SteamFlag);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.exhausted).toBe(true);
  });
  it("reads CatalogCounts", () => {
    const doc = new CatalogCounts(samples.CatalogCounts);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.titles).toBe(3);
    expect(doc.limit).toBe(3);
    expect(doc.priced).toBe(3);
  });
  it("reads PulseCard", () => {
    const doc = new PulseCard(samples.PulseCard);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.appid).toBe(3);
    expect(doc.name).toBe("s");
    expect(doc.currentPlayers).toBe(3);
  });
  it("reads SeriesPoint", () => {
    const doc = new SeriesPoint(samples.SeriesPoint);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.t).toBe(3);
    expect(doc.v).toBe(3);
  });
  it("reads LookupRow", () => {
    const doc = new LookupRow(samples.LookupRow);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.appid).toBe(3);
    expect(doc.name).toBe("s");
    expect(doc.headerImage).toBe("s");
    expect(doc.hits).toBe(3);
    expect(doc.firstAt).toBe("s");
    expect(doc.lastAt).toBe("s");
    expect(doc.hours).toBe(3);
    expect(doc.peakHourHits).toBe(3);
  });
  it("reads MoverRow", () => {
    const doc = new MoverRow(samples.MoverRow);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.appid).toBe(3);
    expect(doc.name).toBe("s");
    expect(doc.headerImage).toBe("s");
    expect(doc.currentPlayers).toBe(3);
    expect(doc.expected).toBe(3);
    expect(doc.residualPct).toBe(1.5);
    expect(doc.delta24h).toBe(3);
    expect(doc.steamDeck).toBe("s");
    expect(doc.mature).toBe(true);
    expect(doc.reviewPositive).toBe(3);
    expect(doc.reviewNegative).toBe(3);
    expect(doc.reviewDelta).toBe(3);
  });
  it("reads NewReleaseRow", () => {
    const doc = new NewReleaseRow(samples.NewReleaseRow);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.appid).toBe(3);
    expect(doc.name).toBe("s");
    expect(doc.releaseDate).toBe("s");
    expect(doc.currentPlayers).toBe(3);
  });
  it("reads ChartDealRow", () => {
    const doc = new ChartDealRow(samples.ChartDealRow);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.appid).toBe(3);
    expect(doc.name).toBe("s");
    expect(doc.priceCents).toBe(3);
    expect(doc.priceInitialCents).toBe(3);
  });
  it("reads UpcomingRow", () => {
    const doc = new UpcomingRow(samples.UpcomingRow);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.appid).toBe(3);
    expect(doc.name).toBe("s");
    expect(doc.comingSoon).toBe(true);
    expect(doc.releaseDate).toBe("s");
  });
  it("reads TrackedTitle", () => {
    const doc = new TrackedTitle(samples.TrackedTitle);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.appid).toBe(3);
    expect(doc.name).toBe("s");
    expect(doc.currentPlayers).toBe(3);
  });
  it("reads TagSegment", () => {
    const doc = new TagSegment(samples.TagSegment);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.name).toBe("s");
    expect(doc.titles).toBe(3);
    expect(doc.share).toBe(1.5);
  });
  it("reads TagRollup", () => {
    const doc = new TagRollup(samples.TagRollup);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.name).toBe("s");
    expect(doc.titles).toBe(3);
    expect(doc.share).toBe(1.5);
    expect(doc.rest).toBe(3);
    expect(doc.segments).toHaveLength(1);
  });
  it("reads HeatmapDay", () => {
    const doc = new HeatmapDay(samples.HeatmapDay);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.date).toBe("s");
    expect(doc.mean).toBe(3);
    expect(doc.peak).toBe(3);
  });
  it("reads SaleEvent", () => {
    const doc = new SaleEvent(samples.SaleEvent);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.name).toBe("s");
    expect(doc.kind).toBe("s");
    expect(doc.starts).toBe("s");
    expect(doc.ends).toBe("s");
    expect(doc.source).toBe("s");
  });
  it("reads Deal", () => {
    const doc = new Deal(samples.Deal);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.appid).toBe(3);
    expect(doc.name).toBe("s");
    expect(doc.cc).toBe("s");
    expect(doc.currency).toBe("s");
    expect(doc.cents).toBe(3);
    expect(doc.initialCents).toBe(3);
    expect(doc.discount).toBe(3);
  });
  it("reads UpdateRow", () => {
    const doc = new UpdateRow(samples.UpdateRow);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.appid).toBe(3);
    expect(doc.name).toBe("s");
    expect(doc.buildId).toBe(3);
    expect(doc.branch).toBe("s");
    expect(doc.at).toBe("s");
  });
  it("reads Ingest", () => {
    const doc = new Ingest(samples.Ingest);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.kind).toBe("s");
    expect(doc.count).toBe(3);
    expect(doc.fingerprint).toBe("s");
    expect(doc.note).toBe("s");
    expect(doc.at).toBe("s");
  });
  it("reads PlayerSnapshot", () => {
    const doc = new PlayerSnapshot(samples.PlayerSnapshot);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.appid).toBe(3);
    expect(doc.current).toBe(3);
    expect(doc.sampledAt).toBe("s");
  });
  it("reads GapFill", () => {
    const doc = new GapFill(samples.GapFill);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.active).toBe(true);
    expect(doc.since).toBe("s");
    expect(doc.series).toHaveLength(1);
  });
  it("reads ForecastPeak", () => {
    const doc = new ForecastPeak(samples.ForecastPeak);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.t).toBe(3);
    expect(doc.v).toBe(3);
  });
  it("reads ForecastModel", () => {
    const doc = new ForecastModel(samples.ForecastModel);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.now).toBe(3);
    expect(doc.daily).toBe(3);
    expect(doc.sigma).toBe(3);
    expect(doc.mapePct).toBe(1.5);
    expect(doc.season).toBe("s");
    expect(doc.trajectory).toBe("s");
    expect(doc.kind).toBe("s");
  });
  it("reads ForecastLines", () => {
    const doc = new ForecastLines(samples.ForecastLines);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.fit).toHaveLength(1);
    expect(doc.low).toHaveLength(1);
    expect(doc.likely).toHaveLength(1);
    expect(doc.high).toHaveLength(1);
    expect(doc.tags).toHaveLength(1);
  });
  it("reads ReviewBucket", () => {
    const doc = new ReviewBucket(samples.ReviewBucket);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.desc).toBe("s");
    expect(doc.total).toBe(3);
    expect(doc.positive).toBe(3);
    expect(doc.negative).toBe(3);
  });
  it("reads RegionalPrice", () => {
    const doc = new RegionalPrice(samples.RegionalPrice);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.cc).toBe("s");
    expect(doc.currency).toBe("s");
    expect(doc.cents).toBe(3);
    expect(doc.initialCents).toBe(3);
    expect(doc.discount).toBe(3);
    expect(doc.sampledAt).toBe("s");
  });
  it("reads BuildRow", () => {
    const doc = new BuildRow(samples.BuildRow);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.buildId).toBe(3);
    expect(doc.branch).toBe("s");
    expect(doc.description).toBe("s");
    expect(doc.timeUpdated).toBe("s");
    expect(doc.depot).toBe(3);
    expect(doc.manifest).toBe("s");
    expect(doc.epochSecond).toBe(3);
    expect(doc.fingerprint).toBe("s");
  });
  it("reads NewsItem", () => {
    const doc = new NewsItem(samples.NewsItem);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.gid).toBe("s");
    expect(doc.title).toBe("s");
    expect(doc.url).toBe("s");
    expect(doc.at).toBe("s");
    expect(doc.feed).toBe("s");
  });
  it("reads RegionSku", () => {
    const doc = new RegionSku(samples.RegionSku);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.cc).toBe("s");
    expect(doc.available).toBe(true);
    expect(doc.reason).toBe("s");
  });
  it("reads FingerprintRow", () => {
    const doc = new FingerprintRow(samples.FingerprintRow);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.fingerprint).toBe("s");
    expect(doc.appid).toBe(3);
    expect(doc.players).toBe(3);
    expect(doc.epochSecond).toBe(3);
    expect(doc.at).toBe("s");
    expect(doc.note).toBe("s");
  });
  it("reads PlayerVerifyResult", () => {
    const doc = new PlayerVerifyResult(samples.PlayerVerifyResult);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.valid).toBe(true);
    expect(doc.fingerprint).toBe("s");
    expect(doc.appid).toBe(3);
    expect(doc.players).toBe(3);
    expect(doc.epochSecond).toBe(3);
    expect(doc.at).toBe("s");
    expect(doc.note).toBe("s");
  });
  it("reads BuildVerifyResult", () => {
    const doc = new BuildVerifyResult(samples.BuildVerifyResult);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.valid).toBe(true);
    expect(doc.fingerprint).toBe("s");
    expect(doc.appid).toBe(3);
    expect(doc.depot).toBe(3);
    expect(doc.branch).toBe("s");
    expect(doc.buildId).toBe(3);
    expect(doc.manifest).toBe("s");
    expect(doc.epochSecond).toBe(3);
    expect(doc.at).toBe("s");
    expect(doc.note).toBe("s");
  });
  it("reads AppCard", () => {
    const doc = new AppCard(samples.AppCard);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.appid).toBe(3);
    expect(doc.name).toBe("s");
    expect(doc.type).toBe("s");
    expect(doc.headerImage).toBe("s");
    expect(doc.developers).toBe("s");
    expect(doc.publishers).toBe("s");
    expect(doc.free).toBe(true);
    expect(doc.mature).toBe(true);
    expect(doc.requiredAge).toBe(3);
    expect(doc.tags).toHaveLength(1);
    expect(doc.currentPlayers).toBe(3);
    expect(doc.peakAll).toBe(3);
    expect(doc.peak24h).toBe(3);
    expect(doc.delta24h).toBe(3);
    expect(doc.reviewPositive).toBe(3);
    expect(doc.reviewNegative).toBe(3);
    expect(doc.releaseDate).toBe("s");
    expect(doc.comingSoon).toBe(true);
    expect(doc.shortDescription).toBe("s");
    expect(doc.usCents).toBe(3);
    expect(doc.usInitialCents).toBe(3);
    expect(doc.usLowCents).toBe(3);
    expect(doc.steamDeck).toBe("s");
    expect(doc.steamAi).toBe(true);
    expect(doc.dlc).toHaveLength(1);
    expect(doc.editions).toHaveLength(1);
  });
  it("reads Health", () => {
    const doc = new Health(samples.Health);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.ok).toBe(true);
    expect(doc.name).toBe("s");
    expect(doc.operator).toBe("s");
    expect(doc.operatorUrl).toBe("s");
    expect(doc.steam).not.toBeNull();
    expect(doc.slow).toBe(true);
    expect(doc.catalog).not.toBeNull();
    expect(doc.notices).toHaveLength(1);
  });
  it("reads Pulse", () => {
    const doc = new Pulse(samples.Pulse);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.comingSoon).toHaveLength(1);
    expect(doc.updated).toHaveLength(1);
    expect(doc.mostPlayed).toHaveLength(1);
    expect(doc.topRated).toHaveLength(1);
    expect(doc.deals).toHaveLength(1);
    expect(doc.gems).toHaveLength(1);
    expect(doc.moving).toHaveLength(1);
    expect(doc.week).toHaveLength(1);
  });
  it("reads CatalogCcu", () => {
    const doc = new CatalogCcu(samples.CatalogCcu);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.current).toBe(3);
    expect(doc.sampledAt).toBe("s");
    expect(doc.series).toHaveLength(1);
  });
  it("reads TrackedChart", () => {
    const doc = new TrackedChart(samples.TrackedChart);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.counts).toHaveLength(1);
    expect(doc.titles).toHaveLength(1);
  });
  it("reads TagChart", () => {
    const doc = new TagChart(samples.TagChart);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.titles).toBe(3);
    expect(doc.tags).toHaveLength(1);
  });
  it("reads Heatmap", () => {
    const doc = new Heatmap(samples.Heatmap);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.label).toBe("s");
    expect(doc.titles).toBe(3);
    expect(doc.from).toBe("s");
    expect(doc.to).toBe("s");
    expect(doc.days).toHaveLength(1);
  });
  it("reads Policy", () => {
    const doc = new Policy(samples.Policy);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.statement).toBe("s");
    expect(doc.chartsEdited).toBe(true);
    expect(doc.publisherOptOut).toBe(true);
    expect(doc.operator).toBe("s");
    expect(doc.operatorUrl).toBe("s");
    expect(doc.recentIngests).toHaveLength(1);
  });
  it("reads PlayerSeries", () => {
    const doc = new PlayerSeries(samples.PlayerSeries);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.appid).toBe(3);
    expect(doc.current).toBe(3);
    expect(doc.peak24h).toBe(3);
    expect(doc.peakAll).toBe(3);
    expect(doc.intervalMs).toBe(3);
    expect(doc.sampledAt).toBe("s");
    expect(doc.steam).not.toBeNull();
    expect(doc.gapFill).not.toBeNull();
    expect(doc.onLadder).toBe(true);
    expect(doc.rank).toBe(3);
    expect(doc.ladderMs).toBe(3);
    expect(doc.series).toHaveLength(1);
  });
  it("reads Rank", () => {
    const doc = new Rank(samples.Rank);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.appid).toBe(3);
    expect(doc.rank).toBe(3);
    expect(doc.onLadder).toBe(true);
    expect(doc.ladderMs).toBe(3);
    expect(doc.band).toBe("s");
  });
  it("reads Forecast", () => {
    const doc = new Forecast(samples.Forecast);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.ok).toBe(true);
    expect(doc.horizonHours).toBe(3);
    expect(doc.lines).not.toBeNull();
    expect(doc.mapePct).toBe(1.5);
    expect(doc.missPct).toBe(1.5);
    expect(doc.trajectory).toBe("s");
    expect(doc.peak).not.toBeNull();
    expect(doc.model).not.toBeNull();
  });
  it("reads PriceHistory", () => {
    const doc = new PriceHistory(samples.PriceHistory);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.appid).toBe(3);
    expect(doc.cc).toBe("s");
    expect(doc.lowCents).toBe(3);
    expect(doc.lowAt).toBe("s");
    expect(doc.series).toHaveLength(1);
  });
  it("reads Reviews", () => {
    const doc = new Reviews(samples.Reviews);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.recent).not.toBeNull();
    expect(doc.language).not.toBeNull();
    expect(doc.languageCode).toBe("s");
    expect(doc.languageLabel).toBe("s");
  });
  it("reads CoalescePending", () => {
    const doc = new CoalescePending(samples.CoalescePending);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.status).toBe("s");
    expect(doc.ticket).toBe("s");
  });
  it("reads PlayerVerifyResponse", () => {
    const doc = new PlayerVerifyResponse(samples.PlayerVerifyResponse);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.results).toHaveLength(1);
  });
  it("reads BuildVerifyResponse", () => {
    const doc = new BuildVerifyResponse(samples.BuildVerifyResponse);
    expect(doc.field("extra")).toBe(true);
    expect(doc.field("absent")).toBeUndefined();
    expect(doc.missed()).toEqual({ extra: true });
    expect(doc.results).toHaveLength(1);
  });
});
