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

using System.Text.RegularExpressions;

namespace LudoDb.Sdk;

/// <summary>Local rate-limit windows and the latest coalesce ticket.</summary>
internal sealed class Gate
{
    private const long BurstMs = 10_000;
    private const long MinuteMs = 60_000;
    private const long HourMs = 3_600_000;
    private static readonly Regex Apps = new("/apps/(\\d+)", RegexOptions.Compiled);

    internal readonly RateLimit Config;
    private readonly Action<int> sleep;
    private readonly Func<long> now;
    private readonly List<long> stamps = new();
    private readonly Dictionary<long, long> titles = new();
    private long coolUntil;
    private long offset;
    private TicketStatus snap = new(false, null, null, null, 0, 0, TicketState.Idle);
    private long started;

    internal Gate(RateLimit? rateLimit, Action<int> sleep, Func<long>? now)
    {
        Config = rateLimit ?? RateLimit.Off();
        Config.Check();
        this.sleep = sleep;
        this.now = now ?? (() => DateTimeOffset.UtcNow.ToUnixTimeMilliseconds());
    }

    internal long Clock() => now() + offset;

    internal void Sleep(int ms)
    {
        var start = Clock();
        sleep(ms);
        var moved = Clock() - start;
        if (moved < ms) offset += ms - moved;
    }

    internal void Before(string path, IReadOnlyDictionary<string, object?>? query)
    {
        if (!Config.Enabled) return;
        var ids = TitleIds(path, query);
        while (true)
        {
            var wait = Delay(ids);
            if (wait < 0)
                throw new LudoDbRateLimitException("This call names more titles than distinctTitlesPerHour.", path, null);
            if (wait == 0)
            {
                Mark(ids);
                return;
            }
            if (Config.OnLimit == OnLimit.Throw)
                throw new LudoDbRateLimitException("Local rate limit. Retry in " + wait + " ms.", path, null);
            Sleep((int)wait);
        }
    }

    internal void After(int status)
    {
        if (!Config.Enabled) return;
        if (status == 429 && Config.CooldownSeconds > 0)
            coolUntil = Clock() + Config.CooldownSeconds * 1000L;
    }

    internal RateLimitStatus Status()
    {
        if (Config.Enabled) Prune(Clock());
        var time = Clock();
        return new RateLimitStatus(
            Config.Enabled,
            Config.Enabled ? stamps.Count : 0,
            Config.Enabled ? InBurst(time) : 0,
            Config.Enabled ? titles.Count : 0,
            Config.Enabled ? Math.Max(0L, coolUntil - time) : 0L,
            Config.RequestsPerMinute,
            Config.BurstPer10Seconds,
            Config.DistinctTitlesPerHour,
            Config.CooldownSeconds,
            Config.OnLimit);
    }

    internal void Begin(string operation)
    {
        snap = new TicketStatus(false, null, null, operation, 0, 0, TicketState.Idle);
        started = 0;
    }

    internal void Wait(string ticket, string poll)
    {
        started = Clock();
        snap = new TicketStatus(true, ticket, poll, snap.Operation, 0, 0, TicketState.Waiting);
    }

    internal void Hand(string ticket, string poll)
    {
        snap = new TicketStatus(true, ticket, poll, snap.Operation, 0, 0, TicketState.Open);
    }

    internal void Polled()
    {
        snap = new TicketStatus(snap.Ticketed, snap.Ticket, snap.Poll, snap.Operation, Elapsed(), snap.Polls + 1, snap.State);
    }

    internal void Ready()
    {
        snap = new TicketStatus(snap.Ticketed, snap.Ticket, snap.Poll, snap.Operation, Elapsed(), snap.Polls, TicketState.Ready);
    }

    internal void Open()
    {
        snap = new TicketStatus(snap.Ticketed, snap.Ticket, snap.Poll, snap.Operation, Elapsed(), snap.Polls, TicketState.Open);
    }

    internal TicketStatus Ticket()
    {
        if (snap.State == TicketState.Waiting)
            return new TicketStatus(snap.Ticketed, snap.Ticket, snap.Poll, snap.Operation, Elapsed(), snap.Polls, TicketState.Waiting);
        return snap;
    }

    internal static List<long> TitleIds(string? path, IReadOnlyDictionary<string, object?>? query)
    {
        var found = new List<long>();
        var match = Apps.Match(path ?? "");
        if (match.Success) found.Add(long.Parse(match.Groups[1].Value));
        if (query != null)
        {
            if (query.TryGetValue("ids", out var raw) && raw is string text)
            {
                foreach (var part in text.Split(','))
                {
                    if (part.Length > 0 && part.All(char.IsDigit)) found.Add(long.Parse(part));
                }
            }
            if (query.TryGetValue("appid", out var appid) && appid is long value && value >= 0 && !found.Contains(value))
                found.Add(value);
        }
        var unique = new List<long>();
        foreach (var item in found)
        {
            if (!unique.Contains(item)) unique.Add(item);
        }
        return unique;
    }

    private long Elapsed() => Math.Max(0L, Clock() - started);

    private long Delay(List<long> ids)
    {
        var time = Clock();
        Prune(time);
        var wait = Math.Max(0L, coolUntil - time);
        wait = Math.Max(wait, WindowWait(time, Config.BurstPer10Seconds, BurstMs));
        wait = Math.Max(wait, WindowWait(time, Config.RequestsPerMinute, MinuteMs));
        var titlesWait = TitleWait(time, ids);
        if (titlesWait < 0) return titlesWait;
        return Math.Max(wait, titlesWait);
    }

    private long WindowWait(long time, int limit, long span)
    {
        if (limit <= 0) return 0;
        var start = time - span;
        var count = 0;
        var oldest = long.MaxValue;
        foreach (var ts in stamps)
        {
            if (ts > start)
            {
                count += 1;
                if (ts < oldest) oldest = ts;
            }
        }
        if (count < limit) return 0;
        return oldest + span - time;
    }

    private int InBurst(long time)
    {
        var start = time - BurstMs;
        var count = 0;
        foreach (var ts in stamps)
            if (ts > start) count += 1;
        return count;
    }

    private long TitleWait(long time, List<long> ids)
    {
        if (Config.DistinctTitlesPerHour <= 0 || ids.Count == 0) return 0;
        var fresh = ids.Where(id => !titles.ContainsKey(id)).ToList();
        if (fresh.Count == 0) return 0;
        if (fresh.Count > Config.DistinctTitlesPerHour) return -1;
        if (titles.Count + fresh.Count <= Config.DistinctTitlesPerHour) return 0;
        var overflow = titles.Count + fresh.Count - Config.DistinctTitlesPerHour;
        var oldest = titles.Values.OrderBy(value => value).ToList();
        return oldest[overflow - 1] + HourMs - time;
    }

    private void Mark(List<long> ids)
    {
        var time = Clock();
        stamps.Add(time);
        foreach (var id in ids) titles[id] = time;
    }

    private void Prune(long time)
    {
        stamps.RemoveAll(ts => time - ts >= MinuteMs);
        var expired = titles.Where(pair => time - pair.Value >= HourMs).Select(pair => pair.Key).ToList();
        foreach (var id in expired) titles.Remove(id);
    }
}
