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

/** Error from the LudoDB API or from this client before a request is sent. */
export class LudoDbError extends Error {
  readonly status: number;
  readonly code: string;
  readonly path: string;
  readonly body: unknown;

  constructor(
    message: string,
    info: { status: number; code: string; path: string; body?: unknown },
  ) {
    super(message);
    this.name = "LudoDbError";
    this.status = info.status;
    this.code = info.code;
    this.path = info.path;
    this.body = info.body ?? null;
  }
}

/** HTTP 429. Further requests are refused for 10 seconds. */
export class LudoDbRateLimitError extends LudoDbError {
  constructor(message: string, info: { path: string; body?: unknown }) {
    super(message, {
      status: 429,
      code: "rate_limit",
      path: info.path,
      body: info.body,
    });
    this.name = "LudoDbRateLimitError";
  }
}

/**
 * The server is busy (HTTP 202) or a coalesce poll did not finish.
 * Poll `GET /api/v1/coalesce/{ticket}` or construct the client with `followCoalesce`.
 */
export class LudoDbBusyError extends LudoDbError {
  readonly ticket: string;
  readonly poll: string;

  constructor(
    message: string,
    info: {
      path: string;
      ticket: string;
      poll: string;
      status?: number;
      body?: unknown;
    },
  ) {
    super(message, {
      status: info.status ?? 202,
      code: "busy",
      path: info.path,
      body: info.body,
    });
    this.name = "LudoDbBusyError";
    this.ticket = info.ticket;
    this.poll = info.poll;
  }
}

/** The call was rejected locally. Nothing was sent. */
export class LudoDbValidationError extends LudoDbError {
  constructor(message: string) {
    super(message, { status: 0, code: "validation", path: "" });
    this.name = "LudoDbValidationError";
  }
}
