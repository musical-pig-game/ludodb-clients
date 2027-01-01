/** Shapes follow the examples in https://www.ludodb.com/openapi.json. Extra JSON fields are kept at runtime. */
export const TYPE_SOURCE = "openapi-examples";

export interface SteamFlag {
  exhausted: boolean;
}

export interface CatalogCounts {
  titles: number;
  limit: number;
  priced: number;
}

export interface Health {
  ok: boolean;
  name: string;
  operator: string;
  operatorUrl: string;
  steam: SteamFlag;
  slow: boolean;
  catalog: CatalogCounts;
  notices: unknown[];
}

export interface AppCard {
  appid: number;
  name: string;
  type?: string;
  headerImage?: string;
  developers?: string;
  publishers?: string;
  free?: boolean;
  mature?: boolean;
  requiredAge?: number;
  tags?: string[];
  currentPlayers?: number;
  peakAll?: number;
  peak24h?: number;
  delta24h?: number;
  reviewPositive?: number;
  reviewNegative?: number;
  releaseDate?: string;
  comingSoon?: boolean;
  shortDescription?: string;
  usCents?: number;
  usInitialCents?: number;
  usLowCents?: number;
  steamDeck?: string;
  steamAi?: boolean;
  dlc?: unknown[];
  editions?: unknown[];
}

export interface Pulse {
  comingSoon: AppCard[];
  updated: AppCard[];
  mostPlayed: AppCard[];
  topRated: AppCard[];
  deals: AppCard[];
  gems: AppCard[];
  moving: AppCard[];
  week: AppCard[];
}

export interface SeriesPoint {
  t: number;
  v: number;
}

export interface CatalogCcu {
  current: number;
  sampledAt: string;
  series: SeriesPoint[];
}

export interface StudioResult {
  apps: AppCard[];
  /** `X-Studio-Total`, the uncapped title count. Null when the header is absent or not an integer. */
  total: number | null;
}

export interface LookupRow {
  appid: number;
  name: string;
  headerImage: string;
  hits: number;
  firstAt: string;
  lastAt: string;
  hours: number;
  peakHourHits: number;
}

export interface MoverRow {
  appid: number;
  name: string;
  headerImage: string;
  currentPlayers: number;
  expected: number;
  residualPct: number;
  delta24h: number;
  steamDeck: string;
  mature: boolean;
  reviewPositive: number;
  reviewNegative: number;
  reviewDelta: number;
}

export interface NewReleaseRow {
  appid: number;
  name: string;
  releaseDate: string;
  currentPlayers: number;
}

export interface ChartDealRow {
  appid: number;
  name: string;
  priceCents: number;
  priceInitialCents: number;
}

export interface UpcomingRow {
  appid: number;
  name: string;
  comingSoon: boolean;
  releaseDate: string;
}

export interface TrackedChart {
  counts: number[];
  titles: AppCard[];
}

export interface TagSegment {
  name: string;
  titles: number;
  share: number;
}

export interface TagRollup {
  name: string;
  titles: number;
  share: number;
  rest?: number;
  segments?: TagSegment[];
}

export interface TagChart {
  titles: number;
  tags: TagRollup[];
}

export interface HeatmapDay {
  date: string;
  mean: number;
  peak: number;
}

export interface Heatmap {
  label: string;
  titles: number;
  from: string;
  to: string;
  days: HeatmapDay[];
}

export interface SaleEvent {
  name: string;
  kind: string;
  starts: string;
  ends: string;
  source: string;
}

export interface Deal {
  appid: number;
  name: string;
  cc: string;
  currency: string;
  cents: number;
  initialCents: number;
  discount: number;
}

export interface UpdateRow {
  appid: number;
  name: string;
  buildId: number;
  branch: string;
  at: string;
}

export interface PolicyIngest {
  kind: string;
  count: number;
  fingerprint: string;
  note: string;
  at: string;
}

export interface Policy {
  statement: string;
  chartsEdited: boolean;
  publisherOptOut: boolean;
  operator: string;
  operatorUrl: string;
  recentIngests: PolicyIngest[];
}

export interface PlayerSnapshot {
  appid: number;
  current: number;
  sampledAt: string;
}

export interface GapFill {
  active: boolean;
  since: string | null;
  series: SeriesPoint[];
}

export interface PlayerSeries {
  appid: number;
  current: number;
  peak24h: number;
  peakAll: number;
  intervalMs: number;
  sampledAt: string;
  steam: SteamFlag;
  gapFill: GapFill;
  onLadder: boolean;
  rank: number;
  ladderMs: number;
  series: SeriesPoint[];
}

export interface Rank {
  appid: number;
  rank: number;
  onLadder: boolean;
  ladderMs: number;
  band: string;
}

export interface Forecast {
  ok: boolean;
  horizonHours: number;
  lines: {
    fit: SeriesPoint[];
    low: SeriesPoint[];
    likely: SeriesPoint[];
    high: SeriesPoint[];
    tags: SeriesPoint[];
  };
  mapePct: number;
  missPct: number;
  trajectory: string;
  peak: SeriesPoint;
  model: {
    now: number;
    daily: number;
    sigma: number;
    mapePct: number;
    season: string;
    trajectory: string;
    kind: string;
  };
}

export interface RegionalPrice {
  cc: string;
  currency: string;
  cents: number;
  initialCents: number;
  discount: number;
  sampledAt: string;
}

export interface PriceHistory {
  appid: number;
  cc: string;
  lowCents: number;
  lowAt: string;
  series: SeriesPoint[];
}

export interface BuildRow {
  buildId: number;
  branch: string;
  description: string;
  timeUpdated: string;
  depot: number;
  manifest: string;
  epochSecond: number;
  fingerprint: string;
}

export interface NewsItem {
  gid: string;
  title: string;
  url: string;
  at: string;
  feed: string;
}

export interface ReviewBucket {
  desc: string;
  total: number;
  positive: number;
  negative: number;
}

export interface Reviews {
  recent: ReviewBucket;
  language: ReviewBucket;
  languageCode: string;
  languageLabel: string;
}

export interface RegionSku {
  cc: string;
  available: boolean;
  reason: string;
}

export interface FingerprintRow {
  fingerprint: string;
  appid: number | null;
  players: number | null;
  epochSecond: number | null;
  at: string;
  note: string;
}

export interface PlayerVerifyResult {
  valid: boolean;
  fingerprint: string;
  appid?: number | null;
  players?: number | null;
  epochSecond?: number | null;
  at?: string;
  note?: string;
}

export interface PlayerVerifyResponse {
  results: PlayerVerifyResult[];
}

export interface BuildVerifyResult {
  valid: boolean;
  fingerprint: string;
  appid?: number | null;
  depot?: number | null;
  branch?: string | null;
  buildId?: number | null;
  manifest?: string | null;
  epochSecond?: number | null;
  at?: string;
  note?: string;
}

export interface BuildVerifyResponse {
  results: BuildVerifyResult[];
}

export interface CoalescePending {
  status: string;
  ticket: string;
  poll?: string;
}
