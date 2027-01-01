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

using LudoDb.Sdk;
using Xunit;

namespace LudoDb.Sdk.Tests;

public class PaceTest
{
    [Fact]
    public void Settings()
    {
        Assert.Throws<LudoDbValidationException>(() => new RateLimit { RequestsPerMinute = -1 }.Check());
        Assert.Throws<LudoDbValidationException>(() => new RateLimit { BurstPer10Seconds = 1_000_001 }.Check());
        var paced = RateLimit.Paced();
        Assert.True(paced.Enabled);
        Assert.Equal(Limits.RequestsPerMinute, paced.RequestsPerMinute);
        Assert.Equal(OnLimit.Wait, paced.OnLimit);
        Assert.Equal(OnLimit.Throw, new RateLimit { RequestsPerMinute = 0, BurstPer10Seconds = 0, DistinctTitlesPerHour = 0, CooldownSeconds = 0, OnLimit = OnLimit.Throw }.OnLimit);
        var off = new LudoDb();
        Assert.False(off.RateLimitStatus().Enabled);
        Assert.Equal(TicketState.Idle, off.TicketStatus().State);
        Assert.Null(off.TicketStatus().Ticket);
        var easy = new LudoDb(new LudoDb.Options { RateLimit = RateLimit.Paced() });
        Assert.True(easy.RateLimitStatus().Enabled);
        Assert.Equal(20, easy.RateLimitStatus().BurstPer10Seconds);
        Assert.Equal(120, easy.RateLimitStatus().DistinctTitlesPerHour);
    }

    [Fact]
    public void WaitsForBurstAndCooldown()
    {
        var time = 0L;
        var slept = new List<int>();
        var calls = new List<string>();
        var client = Client(
            (method, url, headers, body) =>
            {
                calls.Add(url);
                return calls.Count == 1 ? Json(429, "{\"error\":\"slow_down\"}") : Json(200, "{\"ok\":true}");
            },
            ms => slept.Add(ms),
            new RateLimit { RequestsPerMinute = 100, BurstPer10Seconds = 1, CooldownSeconds = 10 },
            () => time);
        Assert.Equal(TicketState.Idle, client.TicketStatus().State);
        Assert.Equal(0, client.TicketStatus().WaitingMs);
        Assert.Throws<LudoDbRateLimitException>(() => client.Health());
        Assert.Equal(10_000, client.RateLimitStatus().CooldownRemainingMs);
        Assert.Equal(1, client.RateLimitStatus().RequestsInLastMinute);
        Assert.Equal(true, client.Health().Ok);
        Assert.Equal(new[] { 10_000 }, slept);
        Assert.Equal(2, client.RateLimitStatus().RequestsInLastMinute);
        Assert.Equal(1, client.RateLimitStatus().RequestsInLast10Seconds);
        Assert.Equal("Health", client.TicketStatus().Operation);
        Assert.False(client.TicketStatus().Ticketed);
    }

    [Fact]
    public void ThrowsWhenAskedAndMovesTheClock()
    {
        var time = 0L;
        var slept = new List<int>();
        var client = Client(
            (_, _, _, _) => Json(200, "{\"ok\":true}"),
            ms =>
            {
                slept.Add(ms);
                time += ms;
            },
            new RateLimit { RequestsPerMinute = 2, BurstPer10Seconds = 2, OnLimit = OnLimit.Throw },
            () => time);
        client.Pulse();
        client.Policy();
        Assert.Throws<LudoDbRateLimitException>(() => client.Sales());
        Assert.Empty(slept);
        Assert.Equal(2, client.RateLimitStatus().RequestsInLastMinute);
        var paced = Client(
            (_, _, _, _) => Json(200, "{\"ok\":true}"),
            ms =>
            {
                slept.Add(ms);
                time += ms;
            },
            new RateLimit { RequestsPerMinute = 0, BurstPer10Seconds = 1, DistinctTitlesPerHour = 0 },
            () => time);
        paced.Health();
        paced.Health();
        Assert.Equal(new[] { 10_000 }, slept);
    }

    [Fact]
    public void DistinctTitlesAndZeroWindows()
    {
        var time = 0L;
        var slept = new List<int>();
        var urls = new List<string>();
        var client = Client(
            (_, url, _, _) =>
            {
                urls.Add(url);
                return Json(200, "{\"ok\":true}");
            },
            ms => slept.Add(ms),
            new RateLimit { RequestsPerMinute = 0, BurstPer10Seconds = 0, DistinctTitlesPerHour = 1 },
            () => time);
        client.App(730, null);
        client.App(730, null);
        Assert.Empty(slept);
        Assert.Equal(1, client.RateLimitStatus().DistinctTitlesInLastHour);
        client.App(570, null);
        Assert.Equal(new[] { 3_600_000 }, slept);
        Assert.Equal(1, client.RateLimitStatus().DistinctTitlesInLastHour);
        Assert.Throws<LudoDbRateLimitException>(() => client.AppsPlayers(new object[] { 1L, 2L }));
        Assert.DoesNotContain(urls, url => url.Contains("/apps/players", StringComparison.Ordinal));
        client.SceneHeatmap(null, null, 730L);
        var open = Client(
            (_, _, _, _) => Json(200, "{\"ok\":true}"),
            ms => slept.Add(ms),
            new RateLimit { RequestsPerMinute = 1, BurstPer10Seconds = 0, DistinctTitlesPerHour = 0, CooldownSeconds = 0 },
            () => time);
        open.Health();
        open.Health();
        Assert.Equal(60_000, slept[^1]);
    }

    [Fact]
    public void ZeroCooldownDoesNotPause()
    {
        var slept = new List<int>();
        var client = Client(
            (_, _, _, _) => Json(429, ""),
            ms => slept.Add(ms),
            new RateLimit { RequestsPerMinute = 0, BurstPer10Seconds = 0, CooldownSeconds = 0, OnLimit = OnLimit.Throw },
            () => 0L);
        Assert.Throws<LudoDbRateLimitException>(() => client.Health());
        Assert.Throws<LudoDbRateLimitException>(() => client.Health());
        Assert.Empty(slept);
        Assert.Equal(0, client.RateLimitStatus().CooldownRemainingMs);
    }

    [Fact]
    public void InterruptedRateLimitWait()
    {
        var client = Client(
            (_, _, _, _) => Json(200, "{\"ok\":true}"),
            _ => throw new InvalidOperationException("stop"),
            new RateLimit { RequestsPerMinute = 100, BurstPer10Seconds = 1 },
            () => 0L);
        client.Health();
        var error = Assert.Throws<LudoDbException>(() => client.Health());
        Assert.Equal("interrupted", error.Code);
    }

    [Fact]
    public void TitleIds()
    {
        Assert.Empty(Gate.TitleIds(null, null));
        Assert.Equal(new[] { 730L }, Gate.TitleIds("/api/v1/apps/730", new Dictionary<string, object?> { ["cc"] = "us" }));
        Assert.Equal(new[] { 730L, 570L }, Gate.TitleIds("/api/v1/apps/players", new Dictionary<string, object?> { ["ids"] = "730,nope,570" }));
        Assert.Equal(new[] { 730L }, Gate.TitleIds("/api/v1/scene/heatmap", new Dictionary<string, object?> { ["appid"] = 730L }));
        Assert.Empty(Gate.TitleIds("/api/v1/scene/heatmap", new Dictionary<string, object?> { ["appid"] = -1L }));
        Assert.Equal(new[] { 730L }, Gate.TitleIds("/api/v1/apps/730", new Dictionary<string, object?> { ["ids"] = "730,", ["appid"] = 730L }));
        Assert.Empty(Gate.TitleIds("/api/v1/health", new Dictionary<string, object?> { ["appid"] = "730" }));
    }

    [Fact]
    public void TicketWithoutFollow()
    {
        var client = Client(
            (_, _, _, _) => Json(202, "{\"ticket\":\"abc\",\"poll\":\"/api/v1/coalesce/abc\"}"),
            _ => { },
            RateLimit.Off(),
            () => 0L);
        Assert.Throws<LudoDbBusyException>(() => client.Studio(Studios.Valve, null));
        var status = client.TicketStatus();
        Assert.True(status.Ticketed);
        Assert.Equal("abc", status.Ticket);
        Assert.Equal("/api/v1/coalesce/abc", status.Poll);
        Assert.Equal("Studio", status.Operation);
        Assert.Equal(0, status.WaitingMs);
        Assert.Equal(0, status.Polls);
        Assert.Equal(TicketState.Open, status.State);
        var blank = Client((_, _, _, _) => Json(202, "{\"ticket\":\"../x\"}"), _ => { }, null, null);
        Assert.Throws<LudoDbBusyException>(() => blank.Health());
        Assert.False(blank.TicketStatus().Ticketed);
    }

    [Fact]
    public void FollowReportsWait()
    {
        var script = new List<Wire.Response>
        {
            Json(202, "{\"ticket\":\"ticket_1\"}"),
            Json(200, "{\"status\":\"pending\",\"ticket\":\"ticket_1\"}"),
            Json(200, "{\"ok\":true}"),
        };
        var seen = new List<TicketState>();
        LudoDb? client = null;
        client = new LudoDb(new LudoDb.Options
        {
            Transport = new Sender((method, url, headers, body) =>
            {
                if (url.Contains("coalesce", StringComparison.Ordinal))
                {
                    seen.Add(client!.TicketStatus().State);
                    Assert.True(client.TicketStatus().Polls > 0);
                }
                var next = script[0];
                script.RemoveAt(0);
                return next;
            }),
            FollowCoalesce = true,
            CoalesceIntervalMs = 40,
            CoalesceAttempts = 3,
            Sleep = _ => { },
            RateLimit = RateLimit.Off(),
            Now = () => 0L,
        });
        Assert.Equal(true, client.Health().Ok);
        Assert.Equal(new[] { TicketState.Waiting, TicketState.Waiting }, seen);
        var status = client.TicketStatus();
        Assert.Equal("ticket_1", status.Ticket);
        Assert.Equal("/api/v1/coalesce/ticket_1", status.Poll);
        Assert.Equal("Health", status.Operation);
        Assert.Equal(40, status.WaitingMs);
        Assert.Equal(2, status.Polls);
        Assert.Equal(TicketState.Ready, status.State);
    }

    [Fact]
    public void PollFailureKeepsTheTicket()
    {
        var failed = new List<Wire.Response>
        {
            Json(202, "{\"ticket\":\"only\"}"),
            Json(200, "{\"status\":\"pending\"}"),
        };
        var giveUp = new LudoDb(new LudoDb.Options
        {
            Transport = new Sender((_, _, _, _) =>
            {
                var next = failed[0];
                failed.RemoveAt(0);
                return next;
            }),
            FollowCoalesce = true,
            CoalesceIntervalMs = 5,
            CoalesceAttempts = 1,
            Sleep = _ => { },
            RateLimit = RateLimit.Off(),
            Now = () => 0L,
        });
        Assert.Throws<LudoDbBusyException>(() => giveUp.Policy());
        Assert.Equal(TicketState.Open, giveUp.TicketStatus().State);
        Assert.Equal("only", giveUp.TicketStatus().Ticket);
        Assert.Equal(1, giveUp.TicketStatus().Polls);

        var broken = new List<Wire.Response>
        {
            Json(202, "{\"ticket\":\"later\"}"),
            Json(500, "{\"error\":\"not_found\"}"),
        };
        var http = new LudoDb(new LudoDb.Options
        {
            Transport = new Sender((_, _, _, _) =>
            {
                var next = broken[0];
                broken.RemoveAt(0);
                return next;
            }),
            FollowCoalesce = true,
            CoalesceIntervalMs = 0,
            CoalesceAttempts = 2,
            Sleep = _ => { },
            RateLimit = RateLimit.Off(),
            Now = () => 0L,
        });
        Assert.Equal(500, Assert.Throws<LudoDbException>(() => http.Health()).Status);
        Assert.Equal("later", http.TicketStatus().Ticket);
        Assert.Equal(TicketState.Open, http.TicketStatus().State);

        var polls = 0;
        var boom = new LudoDb(new LudoDb.Options
        {
            Transport = new Sender((_, _, _, _) =>
            {
                polls += 1;
                if (polls == 1) return Json(202, "{\"ticket\":\"down\"}");
                throw new InvalidOperationException("socket");
            }),
            FollowCoalesce = true,
            CoalesceIntervalMs = 0,
            CoalesceAttempts = 2,
            Sleep = _ => { },
        });
        Assert.Equal("socket", Assert.Throws<LudoDbException>(() => boom.Updates()).Message);
        Assert.Equal("down", boom.TicketStatus().Ticket);
        Assert.Equal(TicketState.Open, boom.TicketStatus().State);
    }

    private static LudoDb Client(
        Func<string, string, IReadOnlyDictionary<string, string>, string?, Wire.Response> send,
        Action<int> sleep,
        RateLimit? limit,
        Func<long>? now)
    {
        return new LudoDb(new LudoDb.Options
        {
            Transport = new Sender(send),
            FollowCoalesce = false,
            CoalesceIntervalMs = 0,
            CoalesceAttempts = 1,
            Sleep = sleep,
            RateLimit = limit,
            Now = now,
        });
    }

    private static Wire.Response Json(int status, string text)
    {
        return new Wire.Response(status, new Dictionary<string, string>(), text);
    }

    private sealed class Sender : Wire.ITransport
    {
        private readonly Func<string, string, IReadOnlyDictionary<string, string>, string?, Wire.Response> send;

        internal Sender(Func<string, string, IReadOnlyDictionary<string, string>, string?, Wire.Response> send)
        {
            this.send = send;
        }

        public Wire.Response Send(string method, string url, IReadOnlyDictionary<string, string> headers, string? body)
        {
            return send(method, url, headers, body);
        }
    }
}
