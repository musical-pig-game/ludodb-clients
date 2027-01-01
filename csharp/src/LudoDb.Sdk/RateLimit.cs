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

/// <summary>
/// Local budget for one client.
/// <see cref="Paced"/> waits inside the published limits. Leave <see cref="LudoDb.Options.RateLimit"/>
/// null to send immediately.
/// </summary>
public sealed class RateLimit
{
    /// <summary>When false, calls are sent immediately.</summary>
    public bool Enabled = true;

    /// <summary>Requests in a rolling minute. Zero turns this window off.</summary>
    public int RequestsPerMinute = Limits.RequestsPerMinute;

    /// <summary>Requests in any 10 seconds. Zero turns this window off.</summary>
    public int BurstPer10Seconds = Limits.BurstPer10Seconds;

    /// <summary>Distinct title ids in a rolling hour. Zero turns this window off.</summary>
    public int DistinctTitlesPerHour = Limits.DistinctTitlesPerHour;

    /// <summary>Pause after HTTP 429, in seconds. Zero adds no extra pause.</summary>
    public int CooldownSeconds = Limits.CooldownSeconds;

    /// <summary><see cref="OnLimit.Wait"/> sleeps until the call fits. <see cref="OnLimit.Throw"/> refuses first.</summary>
    public OnLimit OnLimit = default;

    /// <summary>Published budget. The client waits instead of sending when a window is full.</summary>
    public static RateLimit Paced() => new();

    /// <summary>Send immediately. The server can still answer 429.</summary>
    public static RateLimit Off() => new() { Enabled = false };

    internal void Check()
    {
        Count(RequestsPerMinute, "requestsPerMinute");
        Count(BurstPer10Seconds, "burstPer10Seconds");
        Count(DistinctTitlesPerHour, "distinctTitlesPerHour");
        Count(CooldownSeconds, "cooldownSeconds");
    }

    private static void Count(int number, string label)
    {
        if (number < 0 || number > Limits.MaxCount)
            throw new LudoDbValidationException(label + " must be an integer from 0 to 1000000");
    }
}

/// <summary>How full the local rate-limit windows are. Counts are zero when the gate is off.</summary>
public sealed class RateLimitStatus
{
    /// <summary>When false, calls are sent immediately.</summary>
    public readonly bool Enabled;

    /// <summary>Requests recorded in the rolling minute.</summary>
    public readonly int RequestsInLastMinute;

    /// <summary>Requests recorded in the last 10 seconds.</summary>
    public readonly int RequestsInLast10Seconds;

    /// <summary>Distinct title ids recorded in the rolling hour.</summary>
    public readonly int DistinctTitlesInLastHour;

    /// <summary>Milliseconds left on the pause that follows HTTP 429.</summary>
    public readonly long CooldownRemainingMs;

    /// <summary>Configured requests in a rolling minute.</summary>
    public readonly int RequestsPerMinute;

    /// <summary>Configured requests in any 10 seconds.</summary>
    public readonly int BurstPer10Seconds;

    /// <summary>Configured distinct title ids in a rolling hour.</summary>
    public readonly int DistinctTitlesPerHour;

    /// <summary>Configured pause after HTTP 429, in seconds.</summary>
    public readonly int CooldownSeconds;

    /// <summary><see cref="OnLimit.Wait"/> or <see cref="OnLimit.Throw"/>.</summary>
    public readonly OnLimit OnLimit;

    internal RateLimitStatus(
        bool enabled,
        int requestsInLastMinute,
        int requestsInLast10Seconds,
        int distinctTitlesInLastHour,
        long cooldownRemainingMs,
        int requestsPerMinute,
        int burstPer10Seconds,
        int distinctTitlesPerHour,
        int cooldownSeconds,
        global::LudoDb.Sdk.OnLimit onLimit)
    {
        Enabled = enabled;
        RequestsInLastMinute = requestsInLastMinute;
        RequestsInLast10Seconds = requestsInLast10Seconds;
        DistinctTitlesInLastHour = distinctTitlesInLastHour;
        CooldownRemainingMs = cooldownRemainingMs;
        RequestsPerMinute = requestsPerMinute;
        BurstPer10Seconds = burstPer10Seconds;
        DistinctTitlesPerHour = distinctTitlesPerHour;
        CooldownSeconds = cooldownSeconds;
        OnLimit = onLimit;
    }
}

/// <summary>
/// Latest coalesce ticket on one client.
/// <see cref="TicketState.Idle"/> means the latest call was not ticketed.
/// <see cref="TicketState.Waiting"/> means the client is polling.
/// <see cref="TicketState.Ready"/> means the body arrived.
/// <see cref="TicketState.Open"/> means the ticket is yours to poll, or the poll stopped.
/// </summary>
public sealed class TicketStatus
{
    /// <summary>True when the latest call received a coalesce ticket.</summary>
    public readonly bool Ticketed;
    /// <summary>Ticket id, or null when the call was not ticketed.</summary>
    public readonly string? Ticket;
    /// <summary>Poll path, or null. The client only polls its own base URL.</summary>
    public readonly string? Poll;
    /// <summary>Operation name, such as Studio. Null before the first call.</summary>
    public readonly string? Operation;
    /// <summary>Milliseconds spent on the ticket. While waiting, this is the time so far.</summary>
    public readonly long WaitingMs;
    /// <summary>How many times this ticket has been polled.</summary>
    public readonly int Polls;
    /// <summary><see cref="TicketState.Idle"/>, <see cref="TicketState.Waiting"/>, <see cref="TicketState.Ready"/>, or <see cref="TicketState.Open"/>.</summary>
    public readonly TicketState State;

    internal TicketStatus(bool ticketed, string? ticket, string? poll, string? operation, long waitingMs, int polls, TicketState state)
    {
        Ticketed = ticketed;
        Ticket = ticket;
        Poll = poll;
        Operation = operation;
        WaitingMs = waitingMs;
        Polls = polls;
        State = state;
    }
}
