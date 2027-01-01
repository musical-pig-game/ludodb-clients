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

import {
  LudoDbBusyError,
  LudoDbError,
  LudoDbRateLimitError,
} from "./errors.js";

export interface WireRequest {
  url: string;
  method: string;
  headers: Record<string, string>;
  body?: string;
  signal?: AbortSignal;
}

export interface WireResponse {
  status: number;
  headers: Record<string, string>;
  text: string;
}

export type Transport = (request: WireRequest) => Promise<WireResponse>;

export function fetchTransport(
  fetchImpl: typeof fetch = globalThis.fetch,
): Transport {
  return async (request) => {
    const response = await fetchImpl(request.url, {
      method: request.method,
      headers: request.headers,
      body: request.body,
      signal: request.signal,
    });
    const headers: Record<string, string> = {};
    response.headers.forEach((value, key) => {
      headers[key.toLowerCase()] = value;
    });
    return { status: response.status, headers, text: await response.text() };
  };
}

export function defaultSleep(ms: number): Promise<void> {
  return new Promise((resolve) => {
    setTimeout(resolve, ms);
  });
}

const TICKET = /^[A-Za-z0-9_-]{1,128}$/;

export function parseJsonBody(response: WireResponse, path: string): unknown {
  try {
    return JSON.parse(response.text) as unknown;
  } catch {
    throw new LudoDbError("Response was not JSON", {
      status: response.status,
      code: "invalid_json",
      path,
      body: response.text,
    });
  }
}

export function isPendingBody(response: WireResponse): boolean {
  if (response.status !== 200) return false;
  try {
    const value = JSON.parse(response.text) as unknown;
    return (
      !!value &&
      typeof value === "object" &&
      !Array.isArray(value) &&
      (value as { status?: unknown }).status === "pending"
    );
  } catch {
    return false;
  }
}

export function readTicket(response: WireResponse): {
  ticket: string;
  poll: string;
} {
  let ticket = "";
  let poll = "";
  try {
    const value = JSON.parse(response.text) as unknown;
    if (value && typeof value === "object" && !Array.isArray(value)) {
      const record = value as { ticket?: unknown; poll?: unknown };
      if (typeof record.ticket === "string") ticket = record.ticket;
      if (typeof record.poll === "string") poll = record.poll;
    }
  } catch {
    ticket = "";
  }
  if (!TICKET.test(ticket)) {
    return { ticket: "", poll };
  }
  return { ticket, poll: poll || `/api/v1/coalesce/${ticket}` };
}

export function httpError(response: WireResponse, path: string): LudoDbError {
  let message = `HTTP ${response.status}`;
  const trimmed = response.text.trim();
  try {
    const value = JSON.parse(response.text) as unknown;
    if (value && typeof value === "object" && !Array.isArray(value)) {
      const error = (value as { error?: unknown }).error;
      if (typeof error === "string" && error) message = error;
    }
  } catch {
    if (trimmed) message = trimmed.slice(0, 500);
  }
  if (message === `HTTP ${response.status}` && trimmed)
    message = trimmed.slice(0, 500);
  if (response.status === 429) {
    return new LudoDbRateLimitError(message, { path, body: response.text });
  }
  return new LudoDbError(message, {
    status: response.status,
    code: message === `HTTP ${response.status}` ? "http_error" : message,
    path,
    body: response.text,
  });
}

export function busyError(
  response: WireResponse,
  path: string,
): LudoDbBusyError {
  const { ticket, poll } = readTicket(response);
  return new LudoDbBusyError("The server is busy. Poll the ticket.", {
    path,
    ticket,
    poll,
    status: response.status,
    body: response.text,
  });
}
