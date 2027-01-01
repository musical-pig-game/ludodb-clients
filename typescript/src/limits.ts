/**
 * Public limits published with the API.
 * Pass `rateLimit: true` on the client to wait inside this budget.
 * The client does not retry a 429. It does enforce the search, id-list, and verify caps
 * so a call that would be rejected is not sent.
 */
export const LIMITS = {
  requestsPerMinute: 120,
  burstPer10Seconds: 20,
  distinctTitlesPerHour: 120,
  cooldownSeconds: 10,
  jsonCacheSeconds: 30,
  csvSnapshotMinutes: 5,
  searchMaxChars: 80,
  verifyMaxItems: 100,
  appsPlayersMaxIds: 20,
} as const;

export const DEFAULT_BASE_URL = "https://api.ludodb.com";

export const DISCLAIMER =
  "LudoDB is an independent data catalog. It is not affiliated with, sponsored by, or endorsed by Valve Corporation, or any game developer, publisher, or rightsholder. Operator: Musical Pig LLC.";
