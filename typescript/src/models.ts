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

/** Response fields published on the LudoDB API page. field() reads any other key. */
export const TYPE_SOURCE = "api-docs";

export class JsonDoc {
  readonly #known: ReadonlySet<string>;

  constructor(
    readonly raw: unknown,
    known: readonly string[],
  ) {
    this.#known = new Set(known);
    this.sha = null;
  }

  /** X-Content-SHA256 for this response, or null when the endpoint did not send it. */
  sha: string | null;

  field(name: string): unknown {
    if (!isRecord(this.raw)) return undefined;
    return this.raw[name];
  }

  missed(): Record<string, unknown> {
    if (!isRecord(this.raw)) return {};
    const extra: Record<string, unknown> = {};
    for (const [key, value] of Object.entries(this.raw)) {
      if (!this.#known.has(key)) extra[key] = value;
    }
    return extra;
  }
}

export class DocList<T> {
  readonly items: T[];

  constructor(
    readonly raw: unknown,
    item: new (raw: unknown) => T,
  ) {
    const rows = Array.isArray(raw) ? raw : [];
    this.items = rows.filter(isRecord).map((row) => new item(row));
    this.sha = null;
  }

  /** X-Content-SHA256 for this response, or null when the endpoint did not send it. */
  sha: string | null;

  get size(): number {
    return this.items.length;
  }

  get(index: number): T {
    return this.items[index];
  }
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return value != null && typeof value === "object" && !Array.isArray(value);
}

function child(raw: unknown, name: string): unknown {
  if (!isRecord(raw) || !Object.prototype.hasOwnProperty.call(raw, name))
    return undefined;
  return raw[name];
}

function text(raw: unknown, name: string): string | null {
  const value = child(raw, name);
  return typeof value === "string" ? value : null;
}

function bool(raw: unknown, name: string): boolean | null {
  const value = child(raw, name);
  return typeof value === "boolean" ? value : null;
}

function num(raw: unknown, name: string): number | null {
  const value = child(raw, name);
  return typeof value === "number" ? value : null;
}

function strings(raw: unknown, name: string): string[] {
  const value = child(raw, name);
  if (!Array.isArray(value)) return [];
  return value.filter((item): item is string => typeof item === "string");
}

function nums(raw: unknown, name: string): number[] {
  const value = child(raw, name);
  if (!Array.isArray(value)) return [];
  return value.filter((item): item is number => typeof item === "number");
}

function unknowns(raw: unknown, name: string): unknown[] {
  const value = child(raw, name);
  return Array.isArray(value) ? value : [];
}

function obj<T>(
  raw: unknown,
  name: string,
  make: (node: unknown) => T,
): T | null {
  const value = child(raw, name);
  return isRecord(value) ? make(value) : null;
}

function objects<T>(
  raw: unknown,
  name: string,
  make: (node: unknown) => T,
): T[] {
  const value = child(raw, name);
  if (!Array.isArray(value)) return [];
  return value.filter(isRecord).map((item) => make(item));
}

export class SteamFlag extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["exhausted"]);
  }

  get exhausted(): boolean | null {
    return bool(this.raw, "exhausted");
  }
}

export class CatalogCounts extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["titles", "limit", "priced"]);
  }

  get titles(): number | null {
    return num(this.raw, "titles");
  }

  get limit(): number | null {
    return num(this.raw, "limit");
  }

  get priced(): number | null {
    return num(this.raw, "priced");
  }
}

export class PulseCard extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["appid", "name", "currentPlayers"]);
  }

  get appid(): number | null {
    return num(this.raw, "appid");
  }

  get name(): string | null {
    return text(this.raw, "name");
  }

  get currentPlayers(): number | null {
    return num(this.raw, "currentPlayers");
  }
}

export class SeriesPoint extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["t", "v"]);
  }

  get t(): number | null {
    return num(this.raw, "t");
  }

  get v(): number | null {
    return num(this.raw, "v");
  }
}

export class LookupRow extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, [
      "appid",
      "name",
      "headerImage",
      "hits",
      "firstAt",
      "lastAt",
      "hours",
      "peakHourHits",
    ]);
  }

  get appid(): number | null {
    return num(this.raw, "appid");
  }

  get name(): string | null {
    return text(this.raw, "name");
  }

  get headerImage(): string | null {
    return text(this.raw, "headerImage");
  }

  get hits(): number | null {
    return num(this.raw, "hits");
  }

  get firstAt(): string | null {
    return text(this.raw, "firstAt");
  }

  get lastAt(): string | null {
    return text(this.raw, "lastAt");
  }

  get hours(): number | null {
    return num(this.raw, "hours");
  }

  get peakHourHits(): number | null {
    return num(this.raw, "peakHourHits");
  }
}

export class MoverRow extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, [
      "appid",
      "name",
      "headerImage",
      "currentPlayers",
      "expected",
      "residualPct",
      "delta24h",
      "steamDeck",
      "mature",
      "reviewPositive",
      "reviewNegative",
      "reviewDelta",
    ]);
  }

  get appid(): number | null {
    return num(this.raw, "appid");
  }

  get name(): string | null {
    return text(this.raw, "name");
  }

  get headerImage(): string | null {
    return text(this.raw, "headerImage");
  }

  get currentPlayers(): number | null {
    return num(this.raw, "currentPlayers");
  }

  get expected(): number | null {
    return num(this.raw, "expected");
  }

  get residualPct(): number | null {
    return num(this.raw, "residualPct");
  }

  get delta24h(): number | null {
    return num(this.raw, "delta24h");
  }

  get steamDeck(): string | null {
    return text(this.raw, "steamDeck");
  }

  get mature(): boolean | null {
    return bool(this.raw, "mature");
  }

  get reviewPositive(): number | null {
    return num(this.raw, "reviewPositive");
  }

  get reviewNegative(): number | null {
    return num(this.raw, "reviewNegative");
  }

  get reviewDelta(): number | null {
    return num(this.raw, "reviewDelta");
  }
}

export class NewReleaseRow extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["appid", "name", "releaseDate", "currentPlayers"]);
  }

  get appid(): number | null {
    return num(this.raw, "appid");
  }

  get name(): string | null {
    return text(this.raw, "name");
  }

  get releaseDate(): string | null {
    return text(this.raw, "releaseDate");
  }

  get currentPlayers(): number | null {
    return num(this.raw, "currentPlayers");
  }
}

export class ChartDealRow extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["appid", "name", "priceCents", "priceInitialCents"]);
  }

  get appid(): number | null {
    return num(this.raw, "appid");
  }

  get name(): string | null {
    return text(this.raw, "name");
  }

  get priceCents(): number | null {
    return num(this.raw, "priceCents");
  }

  get priceInitialCents(): number | null {
    return num(this.raw, "priceInitialCents");
  }
}

export class UpcomingRow extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["appid", "name", "comingSoon", "releaseDate"]);
  }

  get appid(): number | null {
    return num(this.raw, "appid");
  }

  get name(): string | null {
    return text(this.raw, "name");
  }

  get comingSoon(): boolean | null {
    return bool(this.raw, "comingSoon");
  }

  get releaseDate(): string | null {
    return text(this.raw, "releaseDate");
  }
}

export class TrackedTitle extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["appid", "name", "currentPlayers"]);
  }

  get appid(): number | null {
    return num(this.raw, "appid");
  }

  get name(): string | null {
    return text(this.raw, "name");
  }

  get currentPlayers(): number | null {
    return num(this.raw, "currentPlayers");
  }
}

export class TagSegment extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["name", "titles", "share"]);
  }

  get name(): string | null {
    return text(this.raw, "name");
  }

  get titles(): number | null {
    return num(this.raw, "titles");
  }

  get share(): number | null {
    return num(this.raw, "share");
  }
}

export class TagRollup extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["name", "titles", "share", "rest", "segments"]);
  }

  get name(): string | null {
    return text(this.raw, "name");
  }

  get titles(): number | null {
    return num(this.raw, "titles");
  }

  get share(): number | null {
    return num(this.raw, "share");
  }

  get rest(): number | null {
    return num(this.raw, "rest");
  }

  get segments(): TagSegment[] {
    return objects(this.raw, "segments", (node) => new TagSegment(node));
  }
}

export class HeatmapDay extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["date", "mean", "peak"]);
  }

  get date(): string | null {
    return text(this.raw, "date");
  }

  get mean(): number | null {
    return num(this.raw, "mean");
  }

  get peak(): number | null {
    return num(this.raw, "peak");
  }
}

export class SaleEvent extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["name", "kind", "starts", "ends", "source"]);
  }

  get name(): string | null {
    return text(this.raw, "name");
  }

  get kind(): string | null {
    return text(this.raw, "kind");
  }

  get starts(): string | null {
    return text(this.raw, "starts");
  }

  get ends(): string | null {
    return text(this.raw, "ends");
  }

  get source(): string | null {
    return text(this.raw, "source");
  }
}

export class Deal extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, [
      "appid",
      "name",
      "cc",
      "currency",
      "cents",
      "initialCents",
      "discount",
    ]);
  }

  get appid(): number | null {
    return num(this.raw, "appid");
  }

  get name(): string | null {
    return text(this.raw, "name");
  }

  get cc(): string | null {
    return text(this.raw, "cc");
  }

  get currency(): string | null {
    return text(this.raw, "currency");
  }

  get cents(): number | null {
    return num(this.raw, "cents");
  }

  get initialCents(): number | null {
    return num(this.raw, "initialCents");
  }

  get discount(): number | null {
    return num(this.raw, "discount");
  }
}

export class UpdateRow extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["appid", "name", "buildId", "branch", "at"]);
  }

  get appid(): number | null {
    return num(this.raw, "appid");
  }

  get name(): string | null {
    return text(this.raw, "name");
  }

  get buildId(): number | null {
    return num(this.raw, "buildId");
  }

  get branch(): string | null {
    return text(this.raw, "branch");
  }

  get at(): string | null {
    return text(this.raw, "at");
  }
}

export class Ingest extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["kind", "count", "fingerprint", "note", "at"]);
  }

  get kind(): string | null {
    return text(this.raw, "kind");
  }

  get count(): number | null {
    return num(this.raw, "count");
  }

  get fingerprint(): string | null {
    return text(this.raw, "fingerprint");
  }

  get note(): string | null {
    return text(this.raw, "note");
  }

  get at(): string | null {
    return text(this.raw, "at");
  }
}

export class PlayerSnapshot extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["appid", "current", "sampledAt"]);
  }

  get appid(): number | null {
    return num(this.raw, "appid");
  }

  get current(): number | null {
    return num(this.raw, "current");
  }

  get sampledAt(): string | null {
    return text(this.raw, "sampledAt");
  }
}

export class GapFill extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["active", "since", "series"]);
  }

  get active(): boolean | null {
    return bool(this.raw, "active");
  }

  get since(): string | null {
    return text(this.raw, "since");
  }

  get series(): SeriesPoint[] {
    return objects(this.raw, "series", (node) => new SeriesPoint(node));
  }
}

export class ForecastPeak extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["t", "v"]);
  }

  get t(): number | null {
    return num(this.raw, "t");
  }

  get v(): number | null {
    return num(this.raw, "v");
  }
}

export class ForecastModel extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, [
      "now",
      "daily",
      "sigma",
      "mapePct",
      "season",
      "trajectory",
      "kind",
    ]);
  }

  get now(): number | null {
    return num(this.raw, "now");
  }

  get daily(): number | null {
    return num(this.raw, "daily");
  }

  get sigma(): number | null {
    return num(this.raw, "sigma");
  }

  get mapePct(): number | null {
    return num(this.raw, "mapePct");
  }

  get season(): string | null {
    return text(this.raw, "season");
  }

  get trajectory(): string | null {
    return text(this.raw, "trajectory");
  }

  get kind(): string | null {
    return text(this.raw, "kind");
  }
}

export class ForecastLines extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["fit", "low", "likely", "high", "tags"]);
  }

  get fit(): SeriesPoint[] {
    return objects(this.raw, "fit", (node) => new SeriesPoint(node));
  }

  get low(): SeriesPoint[] {
    return objects(this.raw, "low", (node) => new SeriesPoint(node));
  }

  get likely(): SeriesPoint[] {
    return objects(this.raw, "likely", (node) => new SeriesPoint(node));
  }

  get high(): SeriesPoint[] {
    return objects(this.raw, "high", (node) => new SeriesPoint(node));
  }

  get tags(): SeriesPoint[] {
    return objects(this.raw, "tags", (node) => new SeriesPoint(node));
  }
}

export class ReviewBucket extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["desc", "total", "positive", "negative"]);
  }

  get desc(): string | null {
    return text(this.raw, "desc");
  }

  get total(): number | null {
    return num(this.raw, "total");
  }

  get positive(): number | null {
    return num(this.raw, "positive");
  }

  get negative(): number | null {
    return num(this.raw, "negative");
  }
}

export class RegionalPrice extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, [
      "cc",
      "currency",
      "cents",
      "initialCents",
      "discount",
      "sampledAt",
    ]);
  }

  get cc(): string | null {
    return text(this.raw, "cc");
  }

  get currency(): string | null {
    return text(this.raw, "currency");
  }

  get cents(): number | null {
    return num(this.raw, "cents");
  }

  get initialCents(): number | null {
    return num(this.raw, "initialCents");
  }

  get discount(): number | null {
    return num(this.raw, "discount");
  }

  get sampledAt(): string | null {
    return text(this.raw, "sampledAt");
  }
}

export class BuildRow extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, [
      "buildId",
      "branch",
      "description",
      "timeUpdated",
      "depot",
      "manifest",
      "epochSecond",
      "fingerprint",
    ]);
  }

  get buildId(): number | null {
    return num(this.raw, "buildId");
  }

  get branch(): string | null {
    return text(this.raw, "branch");
  }

  get description(): string | null {
    return text(this.raw, "description");
  }

  get timeUpdated(): string | null {
    return text(this.raw, "timeUpdated");
  }

  get depot(): number | null {
    return num(this.raw, "depot");
  }

  get manifest(): string | null {
    return text(this.raw, "manifest");
  }

  get epochSecond(): number | null {
    return num(this.raw, "epochSecond");
  }

  get fingerprint(): string | null {
    return text(this.raw, "fingerprint");
  }
}

export class NewsItem extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["gid", "title", "url", "at", "feed"]);
  }

  get gid(): string | null {
    return text(this.raw, "gid");
  }

  get title(): string | null {
    return text(this.raw, "title");
  }

  get url(): string | null {
    return text(this.raw, "url");
  }

  get at(): string | null {
    return text(this.raw, "at");
  }

  get feed(): string | null {
    return text(this.raw, "feed");
  }
}

export class RegionSku extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["cc", "available", "reason"]);
  }

  get cc(): string | null {
    return text(this.raw, "cc");
  }

  get available(): boolean | null {
    return bool(this.raw, "available");
  }

  get reason(): string | null {
    return text(this.raw, "reason");
  }
}

export class FingerprintRow extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, [
      "fingerprint",
      "appid",
      "players",
      "epochSecond",
      "at",
      "note",
    ]);
  }

  get fingerprint(): string | null {
    return text(this.raw, "fingerprint");
  }

  get appid(): number | null {
    return num(this.raw, "appid");
  }

  get players(): number | null {
    return num(this.raw, "players");
  }

  get epochSecond(): number | null {
    return num(this.raw, "epochSecond");
  }

  get at(): string | null {
    return text(this.raw, "at");
  }

  get note(): string | null {
    return text(this.raw, "note");
  }
}

export class PlayerVerifyResult extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, [
      "valid",
      "fingerprint",
      "appid",
      "players",
      "epochSecond",
      "at",
      "note",
    ]);
  }

  get valid(): boolean | null {
    return bool(this.raw, "valid");
  }

  get fingerprint(): string | null {
    return text(this.raw, "fingerprint");
  }

  get appid(): number | null {
    return num(this.raw, "appid");
  }

  get players(): number | null {
    return num(this.raw, "players");
  }

  get epochSecond(): number | null {
    return num(this.raw, "epochSecond");
  }

  get at(): string | null {
    return text(this.raw, "at");
  }

  get note(): string | null {
    return text(this.raw, "note");
  }
}

export class BuildVerifyResult extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, [
      "valid",
      "fingerprint",
      "appid",
      "depot",
      "branch",
      "buildId",
      "manifest",
      "epochSecond",
      "at",
      "note",
    ]);
  }

  get valid(): boolean | null {
    return bool(this.raw, "valid");
  }

  get fingerprint(): string | null {
    return text(this.raw, "fingerprint");
  }

  get appid(): number | null {
    return num(this.raw, "appid");
  }

  get depot(): number | null {
    return num(this.raw, "depot");
  }

  get branch(): string | null {
    return text(this.raw, "branch");
  }

  get buildId(): number | null {
    return num(this.raw, "buildId");
  }

  get manifest(): string | null {
    return text(this.raw, "manifest");
  }

  get epochSecond(): number | null {
    return num(this.raw, "epochSecond");
  }

  get at(): string | null {
    return text(this.raw, "at");
  }

  get note(): string | null {
    return text(this.raw, "note");
  }
}

export class AppCard extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, [
      "appid",
      "name",
      "type",
      "headerImage",
      "developers",
      "publishers",
      "free",
      "mature",
      "requiredAge",
      "tags",
      "currentPlayers",
      "peakAll",
      "peak24h",
      "delta24h",
      "reviewPositive",
      "reviewNegative",
      "releaseDate",
      "comingSoon",
      "shortDescription",
      "usCents",
      "usInitialCents",
      "usLowCents",
      "steamDeck",
      "steamAi",
      "dlc",
      "editions",
    ]);
  }

  get appid(): number | null {
    return num(this.raw, "appid");
  }

  get name(): string | null {
    return text(this.raw, "name");
  }

  get type(): string | null {
    return text(this.raw, "type");
  }

  get headerImage(): string | null {
    return text(this.raw, "headerImage");
  }

  get developers(): string | null {
    return text(this.raw, "developers");
  }

  get publishers(): string | null {
    return text(this.raw, "publishers");
  }

  get free(): boolean | null {
    return bool(this.raw, "free");
  }

  get mature(): boolean | null {
    return bool(this.raw, "mature");
  }

  get requiredAge(): number | null {
    return num(this.raw, "requiredAge");
  }

  get tags(): string[] {
    return strings(this.raw, "tags");
  }

  get currentPlayers(): number | null {
    return num(this.raw, "currentPlayers");
  }

  get peakAll(): number | null {
    return num(this.raw, "peakAll");
  }

  get peak24h(): number | null {
    return num(this.raw, "peak24h");
  }

  get delta24h(): number | null {
    return num(this.raw, "delta24h");
  }

  get reviewPositive(): number | null {
    return num(this.raw, "reviewPositive");
  }

  get reviewNegative(): number | null {
    return num(this.raw, "reviewNegative");
  }

  get releaseDate(): string | null {
    return text(this.raw, "releaseDate");
  }

  get comingSoon(): boolean | null {
    return bool(this.raw, "comingSoon");
  }

  get shortDescription(): string | null {
    return text(this.raw, "shortDescription");
  }

  get usCents(): number | null {
    return num(this.raw, "usCents");
  }

  get usInitialCents(): number | null {
    return num(this.raw, "usInitialCents");
  }

  get usLowCents(): number | null {
    return num(this.raw, "usLowCents");
  }

  get steamDeck(): string | null {
    return text(this.raw, "steamDeck");
  }

  get steamAi(): boolean | null {
    return bool(this.raw, "steamAi");
  }

  get dlc(): unknown[] {
    return unknowns(this.raw, "dlc");
  }

  get editions(): unknown[] {
    return unknowns(this.raw, "editions");
  }
}

export class Health extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, [
      "ok",
      "name",
      "operator",
      "operatorUrl",
      "steam",
      "slow",
      "catalog",
      "notices",
    ]);
  }

  get ok(): boolean | null {
    return bool(this.raw, "ok");
  }

  get name(): string | null {
    return text(this.raw, "name");
  }

  get operator(): string | null {
    return text(this.raw, "operator");
  }

  get operatorUrl(): string | null {
    return text(this.raw, "operatorUrl");
  }

  get steam(): SteamFlag | null {
    return obj(this.raw, "steam", (node) => new SteamFlag(node));
  }

  get slow(): boolean | null {
    return bool(this.raw, "slow");
  }

  get catalog(): CatalogCounts | null {
    return obj(this.raw, "catalog", (node) => new CatalogCounts(node));
  }

  get notices(): unknown[] {
    return unknowns(this.raw, "notices");
  }
}

export class Pulse extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, [
      "comingSoon",
      "updated",
      "mostPlayed",
      "topRated",
      "deals",
      "gems",
      "moving",
      "week",
    ]);
  }

  get comingSoon(): PulseCard[] {
    return objects(this.raw, "comingSoon", (node) => new PulseCard(node));
  }

  get updated(): PulseCard[] {
    return objects(this.raw, "updated", (node) => new PulseCard(node));
  }

  get mostPlayed(): PulseCard[] {
    return objects(this.raw, "mostPlayed", (node) => new PulseCard(node));
  }

  get topRated(): PulseCard[] {
    return objects(this.raw, "topRated", (node) => new PulseCard(node));
  }

  get deals(): PulseCard[] {
    return objects(this.raw, "deals", (node) => new PulseCard(node));
  }

  get gems(): PulseCard[] {
    return objects(this.raw, "gems", (node) => new PulseCard(node));
  }

  get moving(): PulseCard[] {
    return objects(this.raw, "moving", (node) => new PulseCard(node));
  }

  get week(): PulseCard[] {
    return objects(this.raw, "week", (node) => new PulseCard(node));
  }
}

export class CatalogCcu extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["current", "sampledAt", "series"]);
  }

  get current(): number | null {
    return num(this.raw, "current");
  }

  get sampledAt(): string | null {
    return text(this.raw, "sampledAt");
  }

  get series(): SeriesPoint[] {
    return objects(this.raw, "series", (node) => new SeriesPoint(node));
  }
}

export class TrackedChart extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["counts", "titles"]);
  }

  get counts(): number[] {
    return nums(this.raw, "counts");
  }

  get titles(): TrackedTitle[] {
    return objects(this.raw, "titles", (node) => new TrackedTitle(node));
  }
}

export class TagChart extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["titles", "tags"]);
  }

  get titles(): number | null {
    return num(this.raw, "titles");
  }

  get tags(): TagRollup[] {
    return objects(this.raw, "tags", (node) => new TagRollup(node));
  }
}

export class Heatmap extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["label", "titles", "from", "to", "days"]);
  }

  get label(): string | null {
    return text(this.raw, "label");
  }

  get titles(): number | null {
    return num(this.raw, "titles");
  }

  get from(): string | null {
    return text(this.raw, "from");
  }

  get to(): string | null {
    return text(this.raw, "to");
  }

  get days(): HeatmapDay[] {
    return objects(this.raw, "days", (node) => new HeatmapDay(node));
  }
}

export class Policy extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, [
      "statement",
      "chartsEdited",
      "publisherOptOut",
      "operator",
      "operatorUrl",
      "recentIngests",
    ]);
  }

  get statement(): string | null {
    return text(this.raw, "statement");
  }

  get chartsEdited(): boolean | null {
    return bool(this.raw, "chartsEdited");
  }

  get publisherOptOut(): boolean | null {
    return bool(this.raw, "publisherOptOut");
  }

  get operator(): string | null {
    return text(this.raw, "operator");
  }

  get operatorUrl(): string | null {
    return text(this.raw, "operatorUrl");
  }

  get recentIngests(): Ingest[] {
    return objects(this.raw, "recentIngests", (node) => new Ingest(node));
  }
}

export class PlayerSeries extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, [
      "appid",
      "current",
      "peak24h",
      "peakAll",
      "intervalMs",
      "sampledAt",
      "steam",
      "gapFill",
      "onLadder",
      "rank",
      "ladderMs",
      "series",
    ]);
  }

  get appid(): number | null {
    return num(this.raw, "appid");
  }

  get current(): number | null {
    return num(this.raw, "current");
  }

  get peak24h(): number | null {
    return num(this.raw, "peak24h");
  }

  get peakAll(): number | null {
    return num(this.raw, "peakAll");
  }

  get intervalMs(): number | null {
    return num(this.raw, "intervalMs");
  }

  get sampledAt(): string | null {
    return text(this.raw, "sampledAt");
  }

  get steam(): SteamFlag | null {
    return obj(this.raw, "steam", (node) => new SteamFlag(node));
  }

  get gapFill(): GapFill | null {
    return obj(this.raw, "gapFill", (node) => new GapFill(node));
  }

  get onLadder(): boolean | null {
    return bool(this.raw, "onLadder");
  }

  get rank(): number | null {
    return num(this.raw, "rank");
  }

  get ladderMs(): number | null {
    return num(this.raw, "ladderMs");
  }

  get series(): SeriesPoint[] {
    return objects(this.raw, "series", (node) => new SeriesPoint(node));
  }
}

export class Rank extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["appid", "rank", "onLadder", "ladderMs", "band"]);
  }

  get appid(): number | null {
    return num(this.raw, "appid");
  }

  get rank(): number | null {
    return num(this.raw, "rank");
  }

  get onLadder(): boolean | null {
    return bool(this.raw, "onLadder");
  }

  get ladderMs(): number | null {
    return num(this.raw, "ladderMs");
  }

  get band(): string | null {
    return text(this.raw, "band");
  }
}

export class Forecast extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, [
      "ok",
      "horizonHours",
      "lines",
      "mapePct",
      "missPct",
      "trajectory",
      "peak",
      "model",
    ]);
  }

  get ok(): boolean | null {
    return bool(this.raw, "ok");
  }

  get horizonHours(): number | null {
    return num(this.raw, "horizonHours");
  }

  get lines(): ForecastLines | null {
    return obj(this.raw, "lines", (node) => new ForecastLines(node));
  }

  get mapePct(): number | null {
    return num(this.raw, "mapePct");
  }

  get missPct(): number | null {
    return num(this.raw, "missPct");
  }

  get trajectory(): string | null {
    return text(this.raw, "trajectory");
  }

  get peak(): ForecastPeak | null {
    return obj(this.raw, "peak", (node) => new ForecastPeak(node));
  }

  get model(): ForecastModel | null {
    return obj(this.raw, "model", (node) => new ForecastModel(node));
  }
}

export class PriceHistory extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["appid", "cc", "lowCents", "lowAt", "series"]);
  }

  get appid(): number | null {
    return num(this.raw, "appid");
  }

  get cc(): string | null {
    return text(this.raw, "cc");
  }

  get lowCents(): number | null {
    return num(this.raw, "lowCents");
  }

  get lowAt(): string | null {
    return text(this.raw, "lowAt");
  }

  get series(): SeriesPoint[] {
    return objects(this.raw, "series", (node) => new SeriesPoint(node));
  }
}

export class Reviews extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["recent", "language", "languageCode", "languageLabel"]);
  }

  get recent(): ReviewBucket | null {
    return obj(this.raw, "recent", (node) => new ReviewBucket(node));
  }

  get language(): ReviewBucket | null {
    return obj(this.raw, "language", (node) => new ReviewBucket(node));
  }

  get languageCode(): string | null {
    return text(this.raw, "languageCode");
  }

  get languageLabel(): string | null {
    return text(this.raw, "languageLabel");
  }
}

export class CoalescePending extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["status", "ticket"]);
  }

  get status(): string | null {
    return text(this.raw, "status");
  }

  get ticket(): string | null {
    return text(this.raw, "ticket");
  }
}

export class PlayerVerifyResponse extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["results"]);
  }

  get results(): PlayerVerifyResult[] {
    return objects(this.raw, "results", (node) => new PlayerVerifyResult(node));
  }
}

export class BuildVerifyResponse extends JsonDoc {
  constructor(raw: unknown) {
    super(raw, ["results"]);
  }

  get results(): BuildVerifyResult[] {
    return objects(this.raw, "results", (node) => new BuildVerifyResult(node));
  }
}

export class StudioResult {
  constructor(
    readonly apps: DocList<AppCard>,
    readonly total: number | null,
  ) {
    this.sha = null;
  }

  /** X-Content-SHA256 for this response, or null when the endpoint did not send it. */
  sha: string | null;
}
