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

namespace LudoDb.Sdk;

/// <summary>Error from the LudoDB API or from this client before a request is sent.</summary>
public class LudoDbException : Exception
{
    /// <summary>HTTP status, or 0 when nothing was sent.</summary>
    public readonly int Status;

    /// <summary>Machine code such as <c>busy</c>, <c>rate_limit</c>, <c>validation</c>, <c>transport</c>, <c>interrupted</c>, <c>http_error</c>, or <c>invalid_json</c>.</summary>
    public readonly string Code;

    /// <summary>Request path, without the origin.</summary>
    public readonly string Path;

    /// <summary>Parsed error body, or null.</summary>
    public readonly object? Body;

    /// <summary>Error from the LudoDB API or from this client before a request is sent.</summary>
    public LudoDbException(string message, int status, string code, string path, object? body, Exception? inner = null)
        : base(message, inner)
    {
        Status = status;
        Code = code;
        Path = path;
        Body = body;
    }
}

/// <summary>HTTP 202, or a coalesce poll that did not finish.</summary>
public sealed class LudoDbBusyException : LudoDbException
{
    /// <summary>Ticket id from the HTTP 202 body.</summary>
    public readonly string Ticket;

    /// <summary>Poll path from the HTTP 202 body. The client only polls its own base URL.</summary>
    public readonly string Poll;

    /// <summary>HTTP 202, or a coalesce poll that did not finish.</summary>
    public LudoDbBusyException(string message, string path, string ticket, string poll, int status, object? body)
        : base(message, status, "busy", path, body)
    {
        Ticket = ticket;
        Poll = poll;
    }
}

/// <summary>HTTP 429. Further requests are refused for 10 seconds.</summary>
public sealed class LudoDbRateLimitException : LudoDbException
{
    /// <summary>HTTP 429. Further requests are refused for 10 seconds. Nothing was sent when this was raised by the local gate.</summary>
    public LudoDbRateLimitException(string message, string path, object? body)
        : base(message, 429, "rate_limit", path, body)
    {
    }
}

/// <summary>The call was rejected locally. Nothing was sent.</summary>
public sealed class LudoDbValidationException : LudoDbException
{
    /// <summary>The call was rejected locally. Nothing was sent.</summary>
    public LudoDbValidationException(string message)
        : base(message, 0, "validation", "", null)
    {
    }
}
