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

import { LIMITS } from "./limits.js";
import { LudoDbValidationError } from "./errors.js";
import {
  HORIZONS,
  Horizon,
  LOOKBACKS,
  Lookback,
  TAG_KINDS,
  TAG_SCOPES,
  TagKind,
  TagScope,
} from "./enums.js";
import { COUNTRIES, type Country } from "./country.js";
import { LANGUAGES, type Language } from "./language.js";

const DAY = /^(\d{4})-(\d{2})-(\d{2})$/;
const UNIX = /^\d+$/;
const TICKET = /^[A-Za-z0-9_-]{1,128}$/;

export function requireAppId(id: number, label = "id"): number {
  if (
    typeof id !== "number" ||
    !Number.isInteger(id) ||
    id < 0 ||
    id > Number.MAX_SAFE_INTEGER
  ) {
    throw new LudoDbValidationError(`${label} must be a non-negative integer`);
  }
  return id;
}

export type TimePoint = string | number | Date;

export function requireEpoch(value: number): number {
  return requireAppId(value, "epochSecond");
}

export function epochValue(value: number | Date): number {
  if (typeof value === "number") return requireEpoch(value);
  if (value instanceof Date) {
    const ms = value.getTime();
    if (Number.isNaN(ms)) {
      throw new LudoDbValidationError("epochSecond is not a real date");
    }
    return requireEpoch(Math.floor(ms / 1000));
  }
  throw new LudoDbValidationError(
    "epochSecond must be a non-negative integer or a Date",
  );
}

export function token(value: string | undefined | null): string | undefined {
  if (value == null) return undefined;
  if (typeof value !== "string") {
    throw new LudoDbValidationError("expected a string");
  }
  const trimmed = value.trim();
  return trimmed ? trimmed : undefined;
}

/** `true` is sent as `1`. `false` and omitted are not sent. */
export function flag(value: boolean | undefined): string | undefined {
  if (value === true) return "1";
  if (value === false || value == null) return undefined;
  throw new LudoDbValidationError("expected a boolean");
}

export function optionalQuery(q: string | undefined): string | undefined {
  const text = token(q);
  if (text == null) return undefined;
  if ([...text].length > LIMITS.searchMaxChars) {
    throw new LudoDbValidationError(
      `q is at most ${LIMITS.searchMaxChars} characters`,
    );
  }
  return text;
}

const COUNTRY_SET = new Set<Country>(COUNTRIES);
const LANGUAGE_SET = new Set<Language>(LANGUAGES);

/** `cc` query value. Pass a {@link Country} member, such as `Country.US`. */
export function optionalCountry(
  value: Country | undefined | null,
): string | undefined {
  if (value == null) return undefined;
  if (!COUNTRY_SET.has(value)) {
    throw new LudoDbValidationError("cc must be a Country value");
  }
  return value.wire;
}

/** `lang` query value. `Language.EN` is sent as `english`, not `en`. */
export function optionalLanguage(
  value: Language | undefined | null,
): string | undefined {
  if (value == null) return undefined;
  if (!LANGUAGE_SET.has(value)) {
    throw new LudoDbValidationError("lang must be a Language value");
  }
  return value.wire;
}

export function optionalDays(days: Lookback | undefined): string | undefined {
  if (days == null) return undefined;
  if (!(LOOKBACKS as readonly Lookback[]).includes(days)) {
    throw new LudoDbValidationError("days must be a Lookback value");
  }
  return days.wire();
}

export function optionalHorizon(
  horizon: Horizon | undefined,
): string | undefined {
  if (horizon == null) return undefined;
  if (!(HORIZONS as readonly Horizon[]).includes(horizon)) {
    throw new LudoDbValidationError("horizon must be a Horizon value");
  }
  return horizon.wire;
}

export function optionalScope(scope: TagScope | undefined): string | undefined {
  if (scope == null) return undefined;
  if (!(TAG_SCOPES as readonly TagScope[]).includes(scope)) {
    throw new LudoDbValidationError("scope must be a TagScope value");
  }
  return scope.wire;
}

export function optionalKind(kind: TagKind | undefined): string | undefined {
  if (kind == null) return undefined;
  if (!(TAG_KINDS as readonly TagKind[]).includes(kind)) {
    throw new LudoDbValidationError("type must be a TagKind value");
  }
  return kind.wire;
}

export function optionalWindow(
  from: TimePoint | undefined | null,
  to: TimePoint | undefined | null,
): { from?: string; to?: string } {
  if (from == null && to == null) return {};
  const start = renderBound("from", from);
  const end = renderBound("to", to);
  if (!start || !end) {
    throw new LudoDbValidationError("from and to must be set together");
  }
  return { from: start, to: end };
}

function renderBound(
  name: string,
  value: TimePoint | null | undefined,
): string | undefined {
  if (value == null) return undefined;
  if (typeof value === "string") {
    const text = token(value);
    if (!text) return undefined;
    checkBound(name, text);
    return text;
  }
  if (typeof value === "number") {
    if (
      !Number.isInteger(value) ||
      value < 0 ||
      value > Number.MAX_SAFE_INTEGER
    ) {
      throw new LudoDbValidationError(
        `${name} must be unix seconds or YYYY-MM-DD`,
      );
    }
    return String(value);
  }
  if (value instanceof Date) {
    const ms = value.getTime();
    if (Number.isNaN(ms)) {
      throw new LudoDbValidationError(`${name} is not a real UTC date`);
    }
    const seconds = Math.floor(ms / 1000);
    if (seconds < 0) {
      throw new LudoDbValidationError(
        `${name} must be unix seconds or YYYY-MM-DD`,
      );
    }
    return String(seconds);
  }
  throw new LudoDbValidationError(
    `${name} must be unix seconds, YYYY-MM-DD, or a Date`,
  );
}

function checkBound(name: string, value: string): void {
  const day = DAY.exec(value);
  if (day) {
    const year = Number(day[1]);
    const month = Number(day[2]);
    const date = Number(day[3]);
    const utc = new Date(Date.UTC(year, month - 1, date));
    if (
      utc.getUTCFullYear() !== year ||
      utc.getUTCMonth() !== month - 1 ||
      utc.getUTCDate() !== date
    ) {
      throw new LudoDbValidationError(`${name} is not a real UTC date`);
    }
    return;
  }
  if (UNIX.test(value)) return;
  throw new LudoDbValidationError(`${name} must be unix seconds or YYYY-MM-DD`);
}

export function requireName(name: string): string {
  const text = token(name);
  if (!text) throw new LudoDbValidationError("name is required");
  return text;
}

export function requireTicket(ticket: string): string {
  if (typeof ticket !== "string" || !TICKET.test(ticket)) {
    throw new LudoDbValidationError(
      "ticket must be 1-128 letters, digits, underscore, or hyphen",
    );
  }
  return ticket;
}

export function normalizeIds(ids: readonly number[]): string {
  if (
    !Array.isArray(ids) ||
    ids.length < 1 ||
    ids.length > LIMITS.appsPlayersMaxIds
  ) {
    throw new LudoDbValidationError(
      `ids must contain 1 to ${LIMITS.appsPlayersMaxIds} app ids`,
    );
  }
  return ids.map((id) => String(requireAppId(id))).join(",");
}

export function fillPath(
  template: string,
  params: Record<string, string | number>,
): string {
  return template.replace(/\{([^}]+)\}/g, (_match, key: string) => {
    if (
      !Object.prototype.hasOwnProperty.call(params, key) ||
      params[key] == null
    ) {
      throw new LudoDbValidationError(`missing path parameter ${key}`);
    }
    return encodeURIComponent(String(params[key]));
  });
}

export function buildQuery(
  query: Record<string, string | number | undefined>,
): string {
  const params = new URLSearchParams();
  for (const [key, value] of Object.entries(query)) {
    if (value === undefined || value === "") continue;
    params.append(key, String(value));
  }
  const text = params.toString();
  return text ? `?${text}` : "";
}

export function normalizeBase(input: string): string {
  let url: URL;
  try {
    url = new URL(input);
  } catch {
    throw new LudoDbValidationError("baseUrl is not a valid URL");
  }
  if (url.protocol !== "http:" && url.protocol !== "https:") {
    throw new LudoDbValidationError("baseUrl must be http or https");
  }
  if (url.username || url.password) {
    throw new LudoDbValidationError("baseUrl must not include credentials");
  }
  url.search = "";
  url.hash = "";
  const text = url.toString();
  return text.endsWith("/") ? text.slice(0, -1) : text;
}

export function headerInt(
  headers: Record<string, string>,
  name: string,
): number | null {
  const raw = headers[name.toLowerCase()];
  if (raw == null || raw.trim() === "") return null;
  if (!/^\d+$/.test(raw.trim())) return null;
  const value = Number(raw.trim());
  return Number.isSafeInteger(value) ? value : null;
}

export function contentSha(headers: Record<string, string>): string | null {
  const raw = Object.entries(headers).find(
    ([key]) => key.toLowerCase() === "x-content-sha256",
  )?.[1];
  if (raw == null) return null;
  const text = raw.trim().toLowerCase();
  return /^[0-9a-f]{64}$/.test(text) ? text : null;
}
