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
import {
  busyError,
  defaultSleep,
  fetchTransport,
  httpError,
  isPendingBody,
  parseJsonBody,
  readTicket,
  type Transport,
  type WireResponse,
} from "./http.js";
import { DEFAULT_BASE_URL, DISCLAIMER } from "./limits.js";
import { Horizon, Lookback, TagKind, TagScope, TicketState } from "./enums.js";
import type { Country } from "./country.js";
import type { Language } from "./language.js";
import { operation, type OperationName } from "./operations.js";
import {
  Pace,
  resolveRateLimit,
  TicketBook,
  type RateLimitOptions,
  type RateLimitStatus,
  type TicketStatus,
} from "./pace.js";
import {
  AppCard,
  BuildRow,
  BuildVerifyResponse,
  CatalogCcu,
  ChartDealRow,
  CoalescePending,
  Deal,
  DocList,
  FingerprintRow,
  Forecast,
  Health,
  Heatmap,
  LookupRow,
  MoverRow,
  NewReleaseRow,
  NewsItem,
  PlayerSeries,
  PlayerSnapshot,
  PlayerVerifyResponse,
  Policy,
  PriceHistory,
  Pulse,
  Rank,
  RegionalPrice,
  RegionSku,
  Reviews,
  SaleEvent,
  StudioResult,
  TagChart,
  TrackedChart,
  UpcomingRow,
  UpdateRow,
} from "./models.js";
import {
  type BuildSample,
  type PlayerSample,
  normalizeBuildItems,
  normalizePlayerItems,
} from "./samples.js";
import {
  buildQuery,
  contentSha,
  fillPath,
  flag,
  headerInt,
  normalizeBase,
  normalizeIds,
  optionalDays,
  optionalHorizon,
  optionalKind,
  optionalLanguage,
  optionalQuery,
  optionalScope,
  optionalWindow,
  optionalCountry,
  requireAppId,
  requireName,
  requireTicket,
  type TimePoint,
  token,
} from "./validate.js";
import { VERSION } from "./version.js";

export interface CallOptions {
  signal?: AbortSignal;
}

export interface LudoDbOptions {
  /** Origin of the API. Default `https://api.ludodb.com`. */
  baseUrl?: string;
  /**
   * `false` omits the header (browsers do this on their own).
   * A string replaces the default. The default is sent only outside the browser,
   * because browsers forbid setting `User-Agent`.
   */
  userAgent?: string | false;
  /** Used when `transport` is omitted. */
  fetch?: typeof fetch;
  /** Replaces HTTP. Tests use this. */
  transport?: Transport;
  /**
   * When true, HTTP 202 is polled on this client's base URL until the body is ready.
   * The ticket stays out of your way. Read `ticketStatus()` if you still want it.
   */
  followCoalesce?: boolean;
  coalesceIntervalMs?: number;
  coalesceAttempts?: number;
  sleep?: (ms: number) => Promise<void>;
  /**
   * Local budget. `true` waits inside the published limits (120 a minute, 20 in 10 seconds,
   * 120 distinct titles an hour, 10 seconds after a 429). `false` sends immediately.
   * An object overrides any of those numbers. Default is off.
   */
  rateLimit?: boolean | RateLimitOptions;
  /** Clock in milliseconds. Tests use this. Default `Date.now`. */
  now?: () => number;
}

interface Invoke {
  query?: Record<string, string | number | undefined>;
  pathParams?: Record<string, string | number>;
  body?: unknown;
}

const USER_AGENT = `ludodb-sdk-typescript/${VERSION} (+https://www.ludodb.com/api)`;

function inBrowser(): boolean {
  return typeof window !== "undefined" && typeof document !== "undefined";
}

function resolveUserAgent(
  value: string | false | undefined,
): string | undefined {
  if (value === false) return undefined;
  if (value == null) return inBrowser() ? undefined : USER_AGENT;
  const trimmed = value.trim();
  if (!trimmed) throw new LudoDbValidationError("userAgent is empty");
  return trimmed;
}

/**
 * Client for the LudoDB public API.
 *
 * No API key. Do not send more than 120 requests a minute, 20 of those in any 10 seconds,
 * or 120 distinct titles an hour. A 429 refuses further requests for 10 seconds.
 * `rateLimit: true` waits for that budget instead of leaving it to you.
 *
 * A busy route can return HTTP 202 with a ticket. `followCoalesce: true` polls it for you.
 * `ticketStatus()` tells you whether the latest call was ticketed, which ticket, and how long it waited.
 *
 * Not affiliated with, sponsored by, or endorsed by Valve Corporation.
 */
export class LudoDb {
  static readonly disclaimer = DISCLAIMER;
  readonly baseUrl: string;
  /** X-Content-SHA256 from the latest successful response, or null when it sent none. */
  sha: string | null = null;
  private readonly userAgent: string | undefined;
  private readonly transport: Transport;
  private readonly followCoalesce: boolean;
  private readonly coalesceIntervalMs: number;
  private readonly coalesceAttempts: number;
  private readonly pace: Pace;
  private readonly tickets: TicketBook;

  constructor(options: LudoDbOptions = {}) {
    this.baseUrl = normalizeBase(options.baseUrl ?? DEFAULT_BASE_URL);
    this.userAgent = resolveUserAgent(options.userAgent);
    this.transport = options.transport ?? fetchTransport(options.fetch);
    this.followCoalesce = options.followCoalesce ?? false;
    const interval = options.coalesceIntervalMs ?? 250;
    if (
      typeof interval !== "number" ||
      !Number.isFinite(interval) ||
      interval < 0
    ) {
      throw new LudoDbValidationError(
        "coalesceIntervalMs must be a finite number >= 0",
      );
    }
    this.coalesceIntervalMs = interval;
    const attempts = options.coalesceAttempts ?? 8;
    if (!Number.isInteger(attempts) || attempts < 1 || attempts > 100) {
      throw new LudoDbValidationError(
        "coalesceAttempts must be an integer from 1 to 100",
      );
    }
    this.coalesceAttempts = attempts;
    if (options.now != null && typeof options.now !== "function") {
      throw new LudoDbValidationError("now must be a function");
    }
    const sleep = options.sleep ?? defaultSleep;
    this.pace = new Pace(
      resolveRateLimit(options.rateLimit),
      options.now ?? Date.now,
      sleep,
    );
    this.tickets = new TicketBook(() => this.pace.clock());
  }

  /**
   * Whether the latest call was ticketed, the ticket id, the poll path, and how long it has waited.
   * This is the latest call on this client. Share one client across overlapping calls and the snapshot is the last one.
   * @example const status = db.ticketStatus()
   */
  ticketStatus(): TicketStatus {
    return this.tickets.status();
  }

  /**
   * How full the local rate-limit windows are.
   * @example const budget = db.rateLimitStatus()
   */
  rateLimitStatus(): RateLimitStatus {
    return this.pace.status();
  }

  /**
   * Service health.
   * @example await db.health()
   */
  health(options?: CallOptions): Promise<Health> {
    return this.doc(Health, "health", undefined, options);
  }

  /**
   * Homepage rails. Each key is a list of pulse cards.
   * @example await db.pulse()
   */
  pulse(options?: CallOptions): Promise<Pulse> {
    return this.doc(Pulse, "pulse", undefined, options);
  }

  /**
   * Full sampled catalog. `cc` is a {@link Country}, such as `Country.US`.
   * @example await db.catalog({ cc: Country.US })
   */
  catalog(
    query?: { cc?: Country },
    options?: CallOptions,
  ): Promise<DocList<AppCard>> {
    return this.docs(
      AppCard,
      "catalog",
      { query: { cc: optionalCountry(query?.cc) } },
      options,
    );
  }

  /**
   * Slim catalog cards for list pages.
   * @example await db.catalogLite({ cc: Country.US })
   */
  catalogLite(
    query?: { cc?: Country },
    options?: CallOptions,
  ): Promise<DocList<AppCard>> {
    return this.docs(
      AppCard,
      "catalogLite",
      { query: { cc: optionalCountry(query?.cc) } },
      options,
    );
  }

  /**
   * Summed in-game count over time. `from` and `to` are a pair, at most 7 days.
   * A string is `YYYY-MM-DD` or unix seconds. A number is unix seconds.
   * A `Date` is sent as unix seconds.
   * @example await db.catalogCcu({ from: new Date("2026-09-01T00:00:00Z"), to: new Date("2026-09-07T23:59:59Z") })
   */
  catalogCcu(
    query?: { from?: TimePoint; to?: TimePoint },
    options?: CallOptions,
  ): Promise<CatalogCcu> {
    return this.doc(
      CatalogCcu,
      "catalogCcu",
      { query: optionalWindow(query?.from, query?.to) },
      options,
    );
  }

  /**
   * Titles for one developer or publisher, at most 1,000, ordered by in-game count.
   * `total` is the `X-Studio-Total` header.
   * @example await db.studio({ name: Studios.MusicalPig, cc: Country.US })
   */
  async studio(
    query: { name: string; cc?: Country },
    options?: CallOptions,
  ): Promise<StudioResult> {
    const result = await this.callJson(
      "studio",
      {
        query: { name: requireName(query.name), cc: optionalCountry(query.cc) },
      },
      options,
    );
    this.note(result.headers);
    return this.stamp(
      new StudioResult(
        new DocList(result.data, AppCard),
        headerInt(result.headers, "x-studio-total"),
      ),
    );
  }

  /**
   * Most played (top 100).
   * @example await db.chartsPlayers()
   */
  chartsPlayers(options?: CallOptions): Promise<DocList<AppCard>> {
    return this.docs(AppCard, "chartsPlayers", undefined, options);
  }

  /**
   * Hidden gems filter.
   * @example await db.chartsGems()
   */
  chartsGems(options?: CallOptions): Promise<DocList<AppCard>> {
    return this.docs(AppCard, "chartsGems", undefined, options);
  }

  /**
   * Most opened titles. Query text and IPs are not stored.
   * @example await db.chartsLookups()
   */
  chartsLookups(options?: CallOptions): Promise<DocList<LookupRow>> {
    return this.docs(LookupRow, "chartsLookups", undefined, options);
  }

  /**
   * Titles that appeared in search. The search string is not stored.
   * @example await db.chartsSearches()
   */
  chartsSearches(options?: CallOptions): Promise<DocList<LookupRow>> {
    return this.docs(LookupRow, "chartsSearches", undefined, options);
  }

  /**
   * Unusual in-game counts versus that title's typical hour of week.
   * @example await db.chartsMovers()
   */
  chartsMovers(options?: CallOptions): Promise<DocList<MoverRow>> {
    return this.docs(MoverRow, "chartsMovers", undefined, options);
  }

  /**
   * Released titles. `days` is a {@link Lookback} member.
   * @example await db.chartsNew({ days: Lookback.Days90 })
   */
  chartsNew(
    query?: { days?: Lookback },
    options?: CallOptions,
  ): Promise<DocList<NewReleaseRow>> {
    return this.docs(
      NewReleaseRow,
      "chartsNew",
      { query: { days: optionalDays(query?.days) } },
      options,
    );
  }

  /**
   * Current chart discounts for a region. `cc` is a {@link Country}.
   * @example await db.chartsDeals({ cc: Country.US })
   */
  chartsDeals(
    query?: { cc?: Country },
    options?: CallOptions,
  ): Promise<DocList<ChartDealRow>> {
    return this.docs(
      ChartDealRow,
      "chartsDeals",
      { query: { cc: optionalCountry(query?.cc) } },
      options,
    );
  }

  /**
   * Upcoming releases.
   * @example await db.chartsUpcoming()
   */
  chartsUpcoming(options?: CallOptions): Promise<DocList<UpcomingRow>> {
    return this.docs(UpcomingRow, "chartsUpcoming", undefined, options);
  }

  /**
   * Player-poll bands and the tracked in-game ladder.
   * @example await db.chartsTracked()
   */
  chartsTracked(options?: CallOptions): Promise<TrackedChart> {
    return this.doc(TrackedChart, "chartsTracked", undefined, options);
  }

  /**
   * Tag breakdown. {@link TagScope.Catalog} and {@link TagKind.User} are the documented filters.
   * @example await db.chartsTags({ scope: TagScope.Catalog, type: TagKind.User })
   */
  chartsTags(
    query?: { scope?: TagScope; type?: TagKind },
    options?: CallOptions,
  ): Promise<TagChart> {
    return this.doc(
      TagChart,
      "chartsTags",
      {
        query: {
          scope: optionalScope(query?.scope),
          type: optionalKind(query?.type),
        },
      },
      options,
    );
  }

  /**
   * Daily mean concurrent players, last 12 months.
   * When more than one filter is set, the server says appid wins over tag and studio.
   * @example await db.sceneHeatmap({ studio: Studios.Valve })
   */
  sceneHeatmap(
    query?: { tag?: string; studio?: string; appid?: number },
    options?: CallOptions,
  ): Promise<Heatmap> {
    return this.doc(
      Heatmap,
      "sceneHeatmap",
      {
        query: {
          tag: token(query?.tag),
          studio: token(query?.studio),
          appid:
            query?.appid == null
              ? undefined
              : requireAppId(query.appid, "appid"),
        },
      },
      options,
    );
  }

  /**
   * Sale calendar.
   * @example await db.sales()
   */
  sales(options?: CallOptions): Promise<DocList<SaleEvent>> {
    return this.docs(SaleEvent, "sales", undefined, options);
  }

  /**
   * Current discounts for a region. `cc` is a {@link Country}.
   * @example await db.deals({ cc: Country.US })
   */
  deals(
    query?: { cc?: Country },
    options?: CallOptions,
  ): Promise<DocList<Deal>> {
    return this.docs(
      Deal,
      "deals",
      { query: { cc: optionalCountry(query?.cc) } },
      options,
    );
  }

  /**
   * Recent depot build IDs.
   * @example await db.updates()
   */
  updates(options?: CallOptions): Promise<DocList<UpdateRow>> {
    return this.docs(UpdateRow, "updates", undefined, options);
  }

  /**
   * No-edit statement.
   * @example await db.policy()
   */
  policy(options?: CallOptions): Promise<Policy> {
    return this.doc(Policy, "policy", undefined, options);
  }

  /**
   * Title search. `q` is at most 80 characters. `local` skips the Steam store fallback.
   * @example await db.searchApps({ q: "counter", local: true })
   */
  searchApps(
    query?: { q?: string; local?: boolean },
    options?: CallOptions,
  ): Promise<DocList<AppCard>> {
    return this.docs(
      AppCard,
      "searchApps",
      { query: { q: optionalQuery(query?.q), local: flag(query?.local) } },
      options,
    );
  }

  /**
   * App card. `cc` adds regional price fields. Pass {@link Country}, such as `Country.US`.
   * @example await db.app(730, { cc: Country.US })
   */
  app(
    id: number,
    query?: { cc?: Country },
    options?: CallOptions,
  ): Promise<AppCard> {
    return this.doc(
      AppCard,
      "app",
      {
        pathParams: { id: requireAppId(id) },
        query: { cc: optionalCountry(query?.cc) },
      },
      options,
    );
  }

  /**
   * Current players for 1 to 20 titles. Unknown ids are omitted by the server.
   * @example await db.appsPlayers([730, 570])
   */
  appsPlayers(
    ids: readonly number[],
    options?: CallOptions,
  ): Promise<DocList<PlayerSnapshot>> {
    return this.docs(
      PlayerSnapshot,
      "appsPlayers",
      { query: { ids: normalizeIds(ids) } },
      options,
    );
  }

  /**
   * Same tags, similar review volume.
   * @example await db.similarApps(730)
   */
  similarApps(id: number, options?: CallOptions): Promise<DocList<AppCard>> {
    return this.docs(
      AppCard,
      "similarApps",
      { pathParams: { id: requireAppId(id) } },
      options,
    );
  }

  /**
   * Player series. `lite` asks for the short shape. `from` and `to` are a pair, at most 7 days.
   * @example await db.players(730, { lite: true, from: new Date("2026-09-01T00:00:00Z"), to: new Date("2026-09-07T23:59:59Z") })
   */
  players(
    id: number,
    query?: { lite?: boolean; from?: TimePoint; to?: TimePoint },
    options?: CallOptions,
  ): Promise<PlayerSeries> {
    return this.doc(
      PlayerSeries,
      "players",
      {
        pathParams: { id: requireAppId(id) },
        query: {
          lite: flag(query?.lite),
          ...optionalWindow(query?.from, query?.to),
        },
      },
      options,
    );
  }

  /**
   * CCU rank and the chart update timer (5m, 15m, 1h, 4h).
   * @example await db.rank(730)
   */
  rank(id: number, options?: CallOptions): Promise<Rank> {
    return this.doc(
      Rank,
      "rank",
      { pathParams: { id: requireAppId(id) } },
      options,
    );
  }

  /**
   * Player estimates. `horizon` is a {@link Horizon} member.
   * @example await db.forecast(730, { horizon: Horizon.Days7 })
   */
  forecast(
    id: number,
    query?: { horizon?: Horizon },
    options?: CallOptions,
  ): Promise<Forecast> {
    return this.doc(
      Forecast,
      "forecast",
      {
        pathParams: { id: requireAppId(id) },
        query: { horizon: optionalHorizon(query?.horizon) },
      },
      options,
    );
  }

  /**
   * Regional prices.
   * @example await db.prices(730)
   */
  prices(id: number, options?: CallOptions): Promise<DocList<RegionalPrice>> {
    return this.docs(
      RegionalPrice,
      "prices",
      { pathParams: { id: requireAppId(id) } },
      options,
    );
  }

  /**
   * Price history and historical low. `cc` is a {@link Country}.
   * @example await db.priceHistory(730, { cc: Country.US, from: new Date("2026-09-01T00:00:00Z"), to: new Date("2026-09-07T23:59:59Z") })
   */
  priceHistory(
    id: number,
    query?: { cc?: Country; from?: TimePoint; to?: TimePoint },
    options?: CallOptions,
  ): Promise<PriceHistory> {
    return this.doc(
      PriceHistory,
      "priceHistory",
      {
        pathParams: { id: requireAppId(id) },
        query: {
          cc: optionalCountry(query?.cc),
          ...optionalWindow(query?.from, query?.to),
        },
      },
      options,
    );
  }

  /**
   * Depot build history. `from` and `to` are optional and inclusive.
   * @example await db.builds(730, { from: new Date("2026-09-01T00:00:00Z"), to: new Date("2026-09-07T23:59:59Z") })
   */
  builds(
    id: number,
    query?: { from?: TimePoint; to?: TimePoint },
    options?: CallOptions,
  ): Promise<DocList<BuildRow>> {
    return this.docs(
      BuildRow,
      "builds",
      {
        pathParams: { id: requireAppId(id) },
        query: optionalWindow(query?.from, query?.to),
      },
      options,
    );
  }

  /**
   * Public Steam news.
   * @example await db.news(730)
   */
  news(id: number, options?: CallOptions): Promise<DocList<NewsItem>> {
    return this.docs(
      NewsItem,
      "news",
      { pathParams: { id: requireAppId(id) } },
      options,
    );
  }

  /**
   * Review summary.
   * `lang` is a {@link Language}. `Language.EN` is English and is sent as `english`.
   * @example await db.reviews(730, { lang: Language.EN })
   */
  reviews(
    id: number,
    query?: { lang?: Language },
    options?: CallOptions,
  ): Promise<Reviews> {
    return this.doc(
      Reviews,
      "reviews",
      {
        pathParams: { id: requireAppId(id) },
        query: { lang: optionalLanguage(query?.lang) },
      },
      options,
    );
  }

  /**
   * Region-locked SKUs.
   * @example await db.regions(730)
   */
  regions(id: number, options?: CallOptions): Promise<DocList<RegionSku>> {
    return this.docs(
      RegionSku,
      "regions",
      { pathParams: { id: requireAppId(id) } },
      options,
    );
  }

  /**
   * CSV dump. A 5-minute snapshot, not JSON.
   * @example await db.exportAppsCsv()
   */
  exportAppsCsv(options?: CallOptions): Promise<string> {
    return this.text("exportAppsCsv", undefined, options);
  }

  /**
   * Studio names and title counts. The name column is the value for `studio`.
   * @example await db.exportStudiosCsv()
   */
  exportStudiosCsv(options?: CallOptions): Promise<string> {
    return this.text("exportStudiosCsv", undefined, options);
  }

  /**
   * Poll a busy-request ticket once.
   * A pending body is returned as-is. This method does not loop; `followCoalesce` does.
   * Prefer `followCoalesce` so the ticket stays inside the client, then read `ticketStatus()`.
   * @example await db.coalesce(status.ticket)
   */
  coalesce(ticket: string, options?: CallOptions): Promise<CoalescePending> {
    return this.doc(
      CoalescePending,
      "coalesce",
      { pathParams: { ticket: requireTicket(ticket) } },
      options,
    );
  }

  /**
   * Fingerprints for one title. Omit both ends for the last 7 days. The window is at most 7 days.
   * @example await db.integrity(730, { from: new Date("2026-09-01T00:00:00Z"), to: new Date("2026-09-07T23:59:59Z") })
   */
  integrity(
    id: number,
    query?: { from?: TimePoint; to?: TimePoint },
    options?: CallOptions,
  ): Promise<DocList<FingerprintRow>> {
    return this.docs(
      FingerprintRow,
      "integrity",
      {
        pathParams: { id: requireAppId(id) },
        query: optionalWindow(query?.from, query?.to),
      },
      options,
    );
  }

  /**
   * Fingerprints for one player count. Newest first, at most 100.
   * @example await db.integrityForPlayers(730, 1000)
   */
  integrityForPlayers(
    id: number,
    players: number,
    options?: CallOptions,
  ): Promise<DocList<FingerprintRow>> {
    return this.docs(
      FingerprintRow,
      "integrityForPlayers",
      {
        pathParams: {
          id: requireAppId(id),
          players: requireAppId(players, "players"),
        },
      },
      options,
    );
  }

  /**
   * Check player samples. Pass {@link PlayerSample} values. At most 100.
   * @example await db.verifyIntegrity([PlayerSample.fingerprint(fp), PlayerSample.of(730, 1000, new Date("2023-11-14T22:13:20Z"))])
   */
  verifyIntegrity(
    items: readonly PlayerSample[],
    options?: CallOptions,
  ): Promise<PlayerVerifyResponse> {
    return this.doc(
      PlayerVerifyResponse,
      "verifyIntegrity",
      { body: { items: normalizePlayerItems(items) } },
      options,
    );
  }

  /**
   * Check build fingerprints. Pass {@link BuildSample} values. At most 100.
   * This is not the player-sample verify call.
   * @example await db.verifyBuilds([BuildSample.fingerprint(fp), BuildSample.of(730, 731, "public", 1, fp, new Date("2023-11-14T22:13:20Z"))])
   */
  verifyBuilds(
    items: readonly BuildSample[],
    options?: CallOptions,
  ): Promise<BuildVerifyResponse> {
    return this.doc(
      BuildVerifyResponse,
      "verifyBuilds",
      { body: { items: normalizeBuildItems(items) } },
      options,
    );
  }

  /**
   * CSV of fingerprints for the player series this API returns.
   * @example await db.fingerprintsCsv(730, { from: new Date("2026-09-01T00:00:00Z"), to: new Date("2026-09-07T23:59:59Z") })
   */
  fingerprintsCsv(
    id: number,
    query?: { from?: TimePoint; to?: TimePoint },
    options?: CallOptions,
  ): Promise<string> {
    return this.text(
      "fingerprintsCsv",
      {
        pathParams: { id: requireAppId(id) },
        query: optionalWindow(query?.from, query?.to),
      },
      options,
    );
  }

  /**
   * CSV of fingerprints for the build history this API returns.
   * @example await db.buildFingerprintsCsv(730, { from: new Date("2026-09-01T00:00:00Z"), to: new Date("2026-09-07T23:59:59Z") })
   */
  buildFingerprintsCsv(
    id: number,
    query?: { from?: TimePoint; to?: TimePoint },
    options?: CallOptions,
  ): Promise<string> {
    return this.text(
      "buildFingerprintsCsv",
      {
        pathParams: { id: requireAppId(id) },
        query: optionalWindow(query?.from, query?.to),
      },
      options,
    );
  }

  private doc<T extends { raw: unknown; sha: string | null }>(
    ctor: new (raw: unknown) => T,
    name: OperationName,
    invoke?: Invoke,
    options?: CallOptions,
  ): Promise<T> {
    return this.json(name, invoke, options).then((raw) =>
      this.stamp(new ctor(raw)),
    );
  }

  private docs<T extends { raw: unknown }>(
    ctor: new (raw: unknown) => T,
    name: OperationName,
    invoke?: Invoke,
    options?: CallOptions,
  ): Promise<DocList<T>> {
    return this.json(name, invoke, options).then((raw) =>
      this.stamp(new DocList(raw, ctor)),
    );
  }

  private json(
    name: OperationName,
    invoke?: Invoke,
    options?: CallOptions,
  ): Promise<unknown> {
    return this.callJson(name, invoke ?? {}, options).then((result) => {
      this.note(result.headers);
      return result.data;
    });
  }

  private note(headers: Record<string, string>): void {
    this.sha = contentSha(headers);
  }

  private stamp<T extends { sha: string | null }>(value: T): T {
    value.sha = this.sha;
    return value;
  }

  private async callJson(
    name: OperationName,
    invoke: Invoke,
    options?: CallOptions,
  ): Promise<{ data: unknown; headers: Record<string, string> }> {
    const op = operation(name);
    const path = fillPath(op.path, invoke.pathParams ?? {});
    const response = await this.terminal(
      name,
      op.method,
      path,
      invoke,
      Boolean(op.csv),
      options,
    );
    if (response.status === 202) throw busyError(response, path);
    if (response.status < 200 || response.status >= 300)
      throw httpError(response, path);
    return {
      data: parseJsonBody(response, path),
      headers: response.headers,
    };
  }

  private async text(
    name: OperationName,
    invoke?: Invoke,
    options?: CallOptions,
  ): Promise<string> {
    const spec = invoke ?? {};
    const op = operation(name);
    const path = fillPath(op.path, spec.pathParams ?? {});
    const response = await this.terminal(
      name,
      op.method,
      path,
      spec,
      true,
      options,
    );
    if (response.status === 202) throw busyError(response, path);
    if (response.status < 200 || response.status >= 300)
      throw httpError(response, path);
    this.note(response.headers);
    return response.text;
  }

  private async terminal(
    name: OperationName,
    method: "GET" | "POST",
    path: string,
    invoke: Invoke,
    csv: boolean,
    options?: CallOptions,
  ): Promise<WireResponse> {
    this.tickets.begin(name);
    const response = await this.request(method, path, invoke, csv, options);
    if (response.status === 202 && this.followCoalesce) {
      const ticket = readTicket(response);
      if (!ticket.ticket) throw busyError(response, path);
      this.tickets.wait(ticket.ticket, ticket.poll);
      return this.pollSuccess(ticket.ticket, options?.signal);
    }
    if (response.status === 202) {
      const ticket = readTicket(response);
      if (ticket.ticket) this.tickets.hand(ticket.ticket, ticket.poll);
    }
    return response;
  }

  private async pollSuccess(
    ticket: string,
    signal?: AbortSignal,
  ): Promise<WireResponse> {
    const path = `/api/v1/coalesce/${requireTicket(ticket)}`;
    let last!: WireResponse;
    try {
      for (let attempt = 1; attempt <= this.coalesceAttempts; attempt++) {
        if (attempt > 1) await this.pace.sleep(this.coalesceIntervalMs);
        this.tickets.polled();
        const response = await this.request("GET", path, {}, false, { signal });
        last = response;
        if (response.status === 202 || isPendingBody(response)) continue;
        if (response.status < 200 || response.status >= 300) {
          this.tickets.open();
          throw httpError(response, path);
        }
        this.tickets.ready();
        return response;
      }
      this.tickets.open();
      throw busyError(last, path);
    } catch (error) {
      if (this.tickets.status().state === TicketState.Waiting)
        this.tickets.open();
      throw error;
    }
  }

  private async request(
    method: "GET" | "POST",
    path: string,
    invoke: Invoke,
    csv: boolean,
    options?: CallOptions,
  ): Promise<WireResponse> {
    const signal = options?.signal;
    if (signal?.aborted) {
      const reason: unknown = signal.reason;
      throw reason instanceof Error
        ? reason
        : new DOMException("The operation was aborted", "AbortError");
    }
    await this.pace.before(path, invoke.query);
    const headers: Record<string, string> = {
      accept: csv ? "text/csv, application/json" : "application/json",
    };
    if (this.userAgent) headers["user-agent"] = this.userAgent;
    let body: string | undefined;
    if (invoke.body !== undefined) {
      headers["content-type"] = "application/json";
      body = JSON.stringify(invoke.body);
    }
    const url = `${this.baseUrl}${path}${buildQuery(invoke.query ?? {})}`;
    const response = await this.transport({
      url,
      method,
      headers,
      body,
      signal,
    });
    this.pace.after(response.status);
    return response;
  }
}
