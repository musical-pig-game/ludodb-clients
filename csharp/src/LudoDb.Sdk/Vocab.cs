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

using System.Globalization;

namespace LudoDb.Sdk;

/// <summary>Published API budget. Client gates copy these unless a caller passes a tighter number.</summary>
public static class Limits
{
    /// <summary>Requests in a rolling minute.</summary>
    public const int RequestsPerMinute = 120;

    /// <summary>Requests in any 10 seconds.</summary>
    public const int BurstPer10Seconds = 20;

    /// <summary>Distinct title ids in a rolling hour.</summary>
    public const int DistinctTitlesPerHour = 120;

    /// <summary>Pause after HTTP 429, in seconds.</summary>
    public const int CooldownSeconds = 10;

    /// <summary>Largest window a caller may set.</summary>
    public const int MaxCount = 1_000_000;
}

/// <summary>What the local gate does when the next call does not fit.</summary>
public enum OnLimit
{
    /// <summary>Sleep until the call fits, then send it.</summary>
    Wait,

    /// <summary>Refuse before the request is sent.</summary>
    Throw,
}

/// <summary>Coalesce ticket on this client.</summary>
public enum TicketState
{
    /// <summary>The latest call was not ticketed.</summary>
    Idle,

    /// <summary>The client is polling.</summary>
    Waiting,

    /// <summary>The body arrived.</summary>
    Ready,

    /// <summary>The ticket is yours to poll, or the poll stopped.</summary>
    Open,
}

/// <summary>Released-title lookback. <see cref="Wires.Value(Lookback)"/> is the query value.</summary>
public enum Lookback
{
    /// <summary>7 days.</summary>
    Days7 = 7,

    /// <summary>30 days.</summary>
    Days30 = 30,

    /// <summary>90 days.</summary>
    Days90 = 90,

    /// <summary>182 days.</summary>
    Days182 = 182,

    /// <summary>365 days.</summary>
    Days365 = 365,
}

/// <summary>Forecast window.</summary>
public enum Horizon
{
    /// <summary>24 hours.</summary>
    Hours24,

    /// <summary>7 days.</summary>
    Days7,

    /// <summary>14 days.</summary>
    Days14,

    /// <summary>21 days.</summary>
    Days21,

    /// <summary>30 days.</summary>
    Days30,
}

/// <summary>Tag chart set. Null means the player ladder.</summary>
public enum TagScope
{
    /// <summary>Full catalog.</summary>
    Catalog,
}

/// <summary>Tag chart kind. Null means store tags.</summary>
public enum TagKind
{
    /// <summary>User tags.</summary>
    User,
}

/// <summary>Query values for the closed sets.</summary>
public static class Wires
{
    private static readonly string[] HorizonWires = ["24h", "7d", "14d", "21d", "30d"];
    private static readonly string[] ScopeWires = ["catalog"];
    private static readonly string[] KindWires = ["user"];

    /// <summary>Query value for a lookback, such as <c>90</c>.</summary>
    public static string Value(this Lookback days) => ((int)days).ToString(CultureInfo.InvariantCulture);

    /// <summary>Query value for a horizon, such as <c>7d</c>.</summary>
    public static string Value(this Horizon horizon) => HorizonWires[(int)horizon];

    /// <summary>Query value for a tag scope.</summary>
    public static string Value(this TagScope scope) => ScopeWires[(int)scope];

    /// <summary>Query value for a tag kind.</summary>
    public static string Value(this TagKind kind) => KindWires[(int)kind];
}
