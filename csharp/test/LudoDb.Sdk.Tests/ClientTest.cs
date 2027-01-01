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

using System.Net;
using System.Net.Sockets;
using System.Reflection;
using System.Text;
using System.Text.Json.Nodes;
using LudoDb.Sdk;
using Xunit;

namespace LudoDb.Sdk.Tests;

public class ClientTest
{
    [Fact]
    public void ConstantsAndValidation()
    {
        _ = new LudoDb();
        Assert.Contains("not affiliated", LudoDb.Disclaimer);
        Assert.Contains("Valve Corporation", LudoDb.Disclaimer);
        Assert.Contains("Musical Pig LLC", LudoDb.Disclaimer);
        var copyright = typeof(LudoDb).Assembly.GetCustomAttribute<AssemblyCopyrightAttribute>();
        var company = typeof(LudoDb).Assembly.GetCustomAttribute<AssemblyCompanyAttribute>();
        Assert.Equal("Copyright 2027 Musical Pig LLC", copyright?.Copyright);
        Assert.Equal("Musical Pig LLC", company?.Company);
        var dir = new DirectoryInfo(AppContext.BaseDirectory);
        while (dir != null && !File.Exists(Path.Combine(dir.FullName, "LudoDb.Sdk.sln")))
        {
            dir = dir.Parent;
        }
        if (dir == null) throw new InvalidOperationException("solution not found");
        var missing = new List<string>();
        foreach (var path in Directory.EnumerateFiles(dir.FullName, "*.cs", SearchOption.AllDirectories))
        {
            if (path.Contains($"{Path.DirectorySeparatorChar}bin{Path.DirectorySeparatorChar}")
                || path.Contains($"{Path.DirectorySeparatorChar}obj{Path.DirectorySeparatorChar}"))
            {
                continue;
            }
            var head = File.ReadAllText(path);
            if (head.Length > 900) head = head[..900];
            if (!head.Contains("Copyright 2027 Musical Pig LLC")
                || !head.Contains("SPDX-License-Identifier: Apache-2.0")
                || !head.Contains("Licensed under the Apache License, Version 2.0 (the \"License\");"))
            {
                missing.Add(path);
            }
        }
        Assert.Empty(missing);
        Assert.Matches(@"\d+\.\d+\.\d+", LudoDb.Version);
        Assert.Equal("https://api.ludodb.com", Checks.Base("https://api.ludodb.com"));
        Assert.Equal("https://api.ludodb.com", Checks.Base("https://api.ludodb.com/"));
        Assert.Equal("https://api.ludodb.com/v1", Checks.Base("https://api.ludodb.com/v1"));
        Assert.Equal("http://localhost:9/prefix", Checks.Base("http://localhost:9/prefix/?q=1#h"));
        Assert.Throws<LudoDbValidationException>(() => Checks.Base("not a url"));
        Assert.Throws<LudoDbValidationException>(() => Checks.Base("not-a-url"));
        Assert.Throws<LudoDbValidationException>(() => Checks.Base("ftp://files.example"));
        Assert.Throws<LudoDbValidationException>(() => Checks.Base("https://user:secret@api.ludodb.com"));
        Assert.Throws<LudoDbValidationException>(() => Checks.Base("http://["));
        Assert.Equal("/api/v1/health", Checks.FillPath("/api/v1/health", null));
        Assert.Equal("/api/v1/apps/730", Checks.FillPath("/api/v1/apps/{id}", Map("id", 730)));
        Assert.Equal("/x/a%20b", Checks.FillPath("/x/{id}", Map("id", "a b")));
        Assert.Throws<LudoDbValidationException>(() => Checks.FillPath("/x/{id}", null));
        Assert.Throws<LudoDbValidationException>(() => Checks.FillPath("/x/{id}", new Dictionary<string, object?>()));
        Assert.Throws<LudoDbValidationException>(() => Checks.FillPath("/x/{id}", Map("id", null)));
        Assert.Equal("", Checks.Query(null));
        Assert.Equal("", Checks.Query(new Dictionary<string, object?>()));
        Assert.Equal("", Checks.Query(Map("a", null, "b", "")));
        var encoded = Checks.Query(Map("n", 0L, "m", "Valve Corp", "z", new object()));
        Assert.Contains("n=0", encoded);
        Assert.Contains("m=Valve%20Corp", encoded);
        Assert.Contains("z=System.Object", encoded);
        Assert.Null(Checks.Token(null));
        Assert.Null(Checks.Token("  "));
        Assert.Equal("us", Checks.Token(" us "));
        Assert.Throws<LudoDbValidationException>(() => Checks.Token(1));
        Assert.Equal(251, Enum.GetValues<Country>().Length);
        Assert.Equal("us", Country.US.Value());
        Assert.Equal("eu", Country.EU.Value());
        Assert.Equal("xk", Country.XK.Value());
        Assert.Equal(Country.US, CountryWire.FromWire(" US "));
        Assert.Equal(Country.EU, CountryWire.FromWire("eu"));
        Assert.Null(CountryWire.FromWire(null));
        Assert.Null(CountryWire.FromWire("  "));
        Assert.Null(CountryWire.FromWire("uk"));
        Assert.Equal(31, Enum.GetValues<Language>().Length);
        Assert.Equal("english", Language.EN.Value());
        Assert.Equal("en", Language.EN.Code());
        Assert.Equal("uk", Language.UK.Code());
        Assert.Equal("ukrainian", Language.UK.Value());
        Assert.Equal(Language.EN, LanguageWire.FromWire("en"));
        Assert.Equal(Language.EN, LanguageWire.FromWire(" ENGLISH "));
        Assert.Equal(Language.ZH_CN, LanguageWire.FromWire("zh-cn"));
        Assert.Equal(Language.PT_BR, LanguageWire.FromWire("brazilian"));
        Assert.Null(LanguageWire.FromWire(null));
        Assert.Null(LanguageWire.FromWire(""));
        Assert.Null(LanguageWire.FromWire("klingon"));
        foreach (Country country in Enum.GetValues<Country>())
            Assert.Equal(country, CountryWire.FromWire(country.Value()));
        foreach (Language language in Enum.GetValues<Language>())
        {
            Assert.Equal(language, LanguageWire.FromWire(language.Value()));
            Assert.Equal(language, LanguageWire.FromWire(language.Code()));
        }
        Assert.Null(Checks.Flag(null));
        Assert.Null(Checks.Flag(false));
        Assert.Equal("1", Checks.Flag(true));
        Assert.Null(Checks.OptionalQuery(null));
        Assert.Null(Checks.OptionalQuery("  "));
        Assert.Equal(new string('a', 80), Checks.OptionalQuery(new string('a', 80)));
        Assert.Equal(80, new System.Globalization.StringInfo(Checks.OptionalQuery(string.Concat(Enumerable.Repeat("🎮", 80)))!).LengthInTextElements);
        Assert.Throws<LudoDbValidationException>(() => Checks.OptionalQuery(new string('a', 81)));
        Assert.Equal("90", Lookback.Days90.Value());
        Assert.Equal("7", Lookback.Days7.Value());
        Assert.Equal("30", Lookback.Days30.Value());
        Assert.Equal("182", Lookback.Days182.Value());
        Assert.Equal("365", Lookback.Days365.Value());
        Assert.Equal("24h", Horizon.Hours24.Value());
        Assert.Equal("7d", Horizon.Days7.Value());
        Assert.Equal("14d", Horizon.Days14.Value());
        Assert.Equal("21d", Horizon.Days21.Value());
        Assert.Equal("30d", Horizon.Days30.Value());
        Assert.Equal("catalog", TagScope.Catalog.Value());
        Assert.Equal("user", TagKind.User.Value());
        Assert.Empty(Checks.Window(null, null));
        Assert.Equal(new Dictionary<string, object?> { ["from"] = "2026-09-01", ["to"] = "2026-09-07" }, Checks.Window("2026-09-01", "2026-09-07"));
        Assert.Equal(new Dictionary<string, object?> { ["from"] = "10", ["to"] = "11" }, Checks.Window("10", "11"));
        Assert.Equal("2026-09-01", Checks.RenderBound("from", new DateOnly(2026, 9, 1)));
        Assert.Equal("10", Checks.RenderBound("from", 10));
        Assert.Equal("11", Checks.RenderBound("from", 11L));
        var utc = new DateTime(2026, 9, 1, 0, 0, 0, DateTimeKind.Utc);
        var unspecified = new DateTime(2026, 9, 1, 0, 0, 0, DateTimeKind.Unspecified);
        var local = new DateTime(2026, 9, 1, 0, 0, 0, DateTimeKind.Local);
        Assert.Equal(new DateTimeOffset(utc).ToUnixTimeSeconds().ToString(System.Globalization.CultureInfo.InvariantCulture), Checks.RenderBound("from", utc));
        Assert.Equal(Checks.RenderBound("from", utc), Checks.RenderBound("from", unspecified));
        Assert.Equal(new DateTimeOffset(local.ToUniversalTime()).ToUnixTimeSeconds().ToString(System.Globalization.CultureInfo.InvariantCulture), Checks.RenderBound("from", local));
        Assert.Equal("12", Checks.RenderBound("from", DateTimeOffset.FromUnixTimeSeconds(12)));
        Assert.Throws<LudoDbValidationException>(() => Checks.Window("2026-09-01", null));
        Assert.Throws<LudoDbValidationException>(() => Checks.Window(null, "2026-09-01"));
        Assert.Throws<LudoDbValidationException>(() => Checks.Window("  ", "2026-09-01"));
        Assert.Throws<LudoDbValidationException>(() => Checks.Window("2026-02-31", "2026-03-01"));
        Assert.Throws<LudoDbValidationException>(() => Checks.Window("yesterday", "2026-09-01"));
        Assert.Throws<LudoDbValidationException>(() => Checks.Window(-1, 1));
        Assert.Throws<LudoDbValidationException>(() => Checks.Window(true, 1));
        Assert.Equal(10L, Checks.Epoch(10));
        Assert.Equal(11L, Checks.Epoch(11L));
        Assert.Throws<LudoDbValidationException>(() => Checks.Epoch("no"));
        Assert.Throws<LudoDbValidationException>(() => Checks.Epoch(new DateTime(1969, 1, 1, 0, 0, 0, DateTimeKind.Utc)));
        Assert.Equal("abc_DEF-1", Checks.Ticket("abc_DEF-1"));
        Assert.Throws<LudoDbValidationException>(() => Checks.Ticket("a/b"));
        Assert.Throws<LudoDbValidationException>(() => Checks.Ticket(1));
        Assert.Equal("730", Checks.Ids(new object[] { 730 }));
        Assert.Equal(20, Checks.Ids(Enumerable.Range(0, 20).Cast<object>().ToList()).Split(',').Length);
        Assert.Throws<LudoDbValidationException>(() => Checks.Ids(null));
        Assert.Throws<LudoDbValidationException>(() => Checks.Ids(new object[] { }));
        Assert.Throws<LudoDbValidationException>(() => Checks.Ids(Enumerable.Repeat<object>(1, 21).ToList()));
        Assert.Throws<LudoDbValidationException>(() => Checks.Ids(new object[] { -1 }));
        Assert.Throws<LudoDbValidationException>(() => Checks.Ids(new object[] { 1.5 }));
        Assert.Equal(730L, Checks.AppId(730L, "id"));
        Assert.Equal(0L, Checks.AppId(0, "id"));
        Assert.Throws<LudoDbValidationException>(() => Checks.AppId(-5L, "id"));
        Assert.Null(Checks.HeaderInt(null, "x"));
        Assert.Null(Checks.HeaderInt(new Dictionary<string, string>(), "x-studio-total"));
        Assert.Null(Checks.HeaderInt(new Dictionary<string, string> { ["other"] = "1" }, "x-studio-total"));
        Assert.Null(Checks.HeaderInt(new Dictionary<string, string> { ["x-studio-total"] = "  " }, "X-Studio-Total"));
        Assert.Null(Checks.HeaderInt(new Dictionary<string, string> { ["x-studio-total"] = "nope" }, "x-studio-total"));
        Assert.Equal(42L, Checks.HeaderInt(new Dictionary<string, string> { ["x-studio-total"] = "42" }, "x-studio-total"));
        Assert.Null(Checks.HeaderInt(new Dictionary<string, string> { ["x-studio-total"] = new string('9', 20) }, "x-studio-total"));
        Assert.Null(Checks.HeaderInt(new Dictionary<string, string> { ["x-studio-total"] = "9007199254740992" }, "x-studio-total"));
        var hash = new string('A', 64);
        Assert.Equal(new object[] { new string('a', 64) }, Checks.PlayerItems(new[] { PlayerSample.Fingerprint(hash) }));
        var sample = PlayerSample.Of(730, 0, 10L);
        var dated = PlayerSample.Of(730, 0, DateTimeOffset.FromUnixTimeSeconds(10).UtcDateTime);
        var offset = PlayerSample.Of(730, 0, DateTimeOffset.FromUnixTimeSeconds(10));
        var normalized = Assert.IsType<Dictionary<string, object>>(sample.Wire());
        Assert.Equal(730L, normalized["appid"]);
        Assert.Equal(0L, normalized["players"]);
        Assert.Equal(10L, normalized["epochSecond"]);
        Assert.Equal(10L, Assert.IsType<Dictionary<string, object>>(dated.Wire())["epochSecond"]);
        Assert.Equal(10L, Assert.IsType<Dictionary<string, object>>(offset.Wire())["epochSecond"]);
        Assert.Throws<LudoDbValidationException>(() => Checks.PlayerItems(null));
        Assert.Throws<LudoDbValidationException>(() => Checks.PlayerItems(Array.Empty<PlayerSample>()));
        Assert.Throws<LudoDbValidationException>(() => Checks.PlayerItems(Enumerable.Repeat<PlayerSample?>(null, 101).ToList()));
        Assert.Throws<LudoDbValidationException>(() => PlayerSample.Fingerprint("abc"));
        Assert.Throws<LudoDbValidationException>(() => Checks.PlayerItems(new PlayerSample?[] { null }));
        Assert.Throws<LudoDbValidationException>(() => PlayerSample.Of(1, 1, -1));
        Assert.Throws<LudoDbValidationException>(() => Checks.Name("  "));
        Assert.Equal(Studios.Valve, Checks.Name(" Valve "));
        var studioFields = typeof(Studios).GetFields(BindingFlags.Public | BindingFlags.Static);
        var studioNames = new HashSet<string>();
        foreach (var field in studioFields)
            Assert.True(studioNames.Add((string)field.GetValue(null)!));
        Assert.Equal(studioFields.Length, studioNames.Count);
        Assert.Equal("Musical Pig", Studios.MusicalPig);
        var builtSample = BuildSample.Of(730, 0, "public", 5, "", 9L);
        var builtDated = BuildSample.Of(730, 0, "public", 5, "", new DateTime(2026, 9, 1, 0, 0, 0, DateTimeKind.Utc));
        var builtOffset = BuildSample.Of(730, 0, "public", 5, "", DateTimeOffset.FromUnixTimeSeconds(9));
        var builds = Checks.BuildItems(new[] { builtSample, BuildSample.Fingerprint(hash) });
        var built = Assert.IsType<Dictionary<string, object>>(builds[0]);
        Assert.Equal("", built["manifest"]);
        Assert.Equal(new string('a', 64), builds[1]);
        Assert.Equal(9L, Assert.IsType<Dictionary<string, object>>(builtOffset.Wire())["epochSecond"]);
        Assert.True(Assert.IsType<Dictionary<string, object>>(builtDated.Wire()).ContainsKey("epochSecond"));
        Assert.Throws<LudoDbValidationException>(() => Checks.BuildItems(new BuildSample?[] { null }));
        Assert.Throws<LudoDbValidationException>(() => BuildSample.Of(730, 0, null!, 5, "", 9));
        Assert.Throws<LudoDbValidationException>(() => BuildSample.Of(730, 0, "public", 5, null!, 9));
        Assert.Throws<ArgumentException>(() => Operations.Get("missing"));
    }

    [Fact]
    public void WireHelpers()
    {
        Assert.Equal("", Wire.ReadTicket("not-json").Ticket);
        Assert.Equal("", Wire.ReadTicket("null").Ticket);
        Assert.Equal("", Wire.ReadTicket("[]").Ticket);
        Assert.Equal("", Wire.ReadTicket("1").Ticket);
        Assert.Equal("", Wire.ReadTicket("{\"ticket\":1,\"poll\":2}").Ticket);
        Assert.Equal("https://evil.example", Wire.ReadTicket("{\"ticket\":\"../x\",\"poll\":\"https://evil.example\"}").Poll);
        Assert.Equal("/api/v1/coalesce/abc", Wire.ReadTicket("{\"ticket\":\"abc\"}").Poll);
        Assert.Equal("/api/v1/coalesce/abc", Wire.ReadTicket("{\"ticket\":\"abc\",\"poll\":\"/api/v1/coalesce/abc\"}").Poll);
        Assert.False(Wire.Pending(202, "{\"status\":\"pending\"}"));
        Assert.False(Wire.Pending(200, "{"));
        Assert.False(Wire.Pending(200, "null"));
        Assert.False(Wire.Pending(200, "[]"));
        Assert.False(Wire.Pending(200, "1"));
        Assert.False(Wire.Pending(200, "{}"));
        Assert.False(Wire.Pending(200, "{\"status\":1}"));
        Assert.False(Wire.Pending(200, "{\"status\":\"ready\"}"));
        Assert.True(Wire.Pending(200, "{\"status\":\"pending\"}"));
        Assert.True(Wire.Parse("{\"ok\":true}", 200, "/p")["ok"]!.GetValue<bool>());
        Assert.Equal("invalid_json", Assert.Throws<LudoDbException>(() => Wire.Parse("{", 200, "/p")).Code);
        Assert.Equal("invalid_json", Assert.Throws<LudoDbException>(() => Wire.Parse("null", 200, "/p")).Code);
        var parsed = Wire.HttpError(404, "{\"error\":\"not_found\"}", "/p");
        Assert.Equal("not_found", parsed.Code);
        var empty = Wire.HttpError(500, "   ", "/p");
        Assert.Equal("http_error", empty.Code);
        Assert.Equal("HTTP 500", empty.Message);
        Assert.Equal("boom", Wire.HttpError(500, "  boom  ", "/p").Message);
        Assert.Equal("[]", Wire.HttpError(500, "[]", "/p").Message);
        Assert.Equal("null", Wire.HttpError(500, "null", "/p").Message);
        Assert.Equal("{}", Wire.HttpError(500, "{}", "/p").Message);
        Assert.Contains("error", Wire.HttpError(500, "{\"error\":\"\"}", "/p").Message);
        Assert.Contains("5", Wire.HttpError(500, "{\"error\":5}", "/p").Message);
        Assert.Equal(500, Wire.HttpError(500, new string('x', 800), "/p").Message.Length);
        Assert.Equal("short", Wire.HttpError(500, "short", "/p").Message);
        Assert.Equal("HTTP 500", Wire.HttpError(500, "", "/p").Message);
        Assert.Equal("HTTP 500", Wire.HttpError(500, null, "/p").Message);
        var limited = Wire.HttpError(429, "{\"error\":\"slow_down\"}", "/p");
        Assert.IsType<LudoDbRateLimitException>(limited);
        Assert.Equal("slow_down", limited.Message);
        Assert.Equal("HTTP 429", Wire.HttpError(429, "", "/p").Message);
        Assert.Equal("HTTP 429", Wire.HttpError(429, null, "/p").Message);
        Assert.Null(new LudoDbException("m", 1, "c", "/p", null).Body);
        var busy = new LudoDbBusyException("wait", "/p", "t", "/poll", 202, null);
        Assert.Equal(202, busy.Status);
        Assert.Equal("t", busy.Ticket);
        Assert.Equal("/poll", busy.Poll);
        Assert.Equal(0, new LudoDbValidationException("bad").Status);
        Assert.Null(new LudoDbRateLimitException("slow", "/p", null).Body);
        Assert.Throws<LudoDbValidationException>(() => Wire.Write(new Boom()));
        Assert.Equal("{}", Wire.Write(new Dictionary<string, object>()));
        var wrapped = Wire.Busy(202, "{\"ticket\":\"abc\"}", "/p");
        Assert.Equal("abc", wrapped.Ticket);
    }

    [Fact]
    public void ClientErrorsFollowAndLocalServer()
    {
        Assert.Throws<LudoDbValidationException>(() => new LudoDb(new LudoDb.Options { CoalesceIntervalMs = -1 }));
        Assert.Throws<LudoDbValidationException>(() => new LudoDb(new LudoDb.Options { CoalesceAttempts = 0, CoalesceIntervalMs = 0 }));
        Assert.Throws<LudoDbValidationException>(() => new LudoDb(new LudoDb.Options { CoalesceAttempts = 101, CoalesceIntervalMs = 0 }));
        Assert.Throws<LudoDbValidationException>(() => new LudoDb(new LudoDb.Options { UserAgent = "   ", CoalesceIntervalMs = 0, CoalesceAttempts = 1 }));
        var script = new List<Wire.Response>();
        var urls = new List<string>();
        var headersSeen = new List<IReadOnlyDictionary<string, string>>();
        Wire.ITransport transport = new Script((method, url, headers, body) =>
        {
            urls.Add(url);
            headersSeen.Add(headers);
            return script[0].AlsoRemove(script);
        });
        script.Add(Resp(202, "{\"ticket\":\"abc\",\"poll\":\"https://evil.example/x\"}"));
        script.Add(Resp(500, "{\"error\":\"not_found\"}"));
        script.Add(Resp(100, ""));
        script.Add(Resp(200, "{"));
        var client = Client(transport, false, 1, _ => { });
        var busy = Assert.Throws<LudoDbBusyException>(() => client.Health());
        Assert.Equal("abc", busy.Ticket);
        Assert.Equal("https://evil.example/x", busy.Poll);
        Assert.Equal(500, Assert.Throws<LudoDbException>(() => client.Health()).Status);
        Assert.Equal(100, Assert.Throws<LudoDbException>(() => client.Health()).Status);
        Assert.Equal("invalid_json", Assert.Throws<LudoDbException>(() => client.Health()).Code);

        script.Add(Resp(202, "{\"ticket\":\"abc\"}"));
        script.Add(Resp(500, "nope"));
        script.Add(Resp(100, ""));
        script.Add(Resp(200, ""));
        var sheets = Client(transport, false, 1, _ => { });
        Assert.Throws<LudoDbBusyException>(() => sheets.ExportAppsCsv());
        Assert.Equal("nope", Assert.Throws<LudoDbException>(() => sheets.ExportAppsCsv()).Message);
        Assert.Equal(100, Assert.Throws<LudoDbException>(() => sheets.ExportAppsCsv()).Status);
        Assert.Equal("", sheets.ExportAppsCsv());

        script.Add(Resp(202, "{\"ticket\":\"bad/../x\",\"poll\":\"https://evil.example\"}"));
        script.Add(Resp(202, "{\"ticket\":\"ticket_1\",\"poll\":\"https://evil.example/steal\"}"));
        script.Add(Resp(200, "{\"status\":\"pending\",\"ticket\":\"ticket_1\"}"));
        script.Add(Resp(500, "still-broken"));
        script.Add(Resp(202, "{\"ticket\":\"ticket_2\"}"));
        script.Add(Resp(202, "{\"status\":\"pending\"}"));
        script.Add(Resp(200, "{\"ok\":true}"));
        var slept = new List<int>();
        var polling = Client(transport, true, 2, slept.Add, " custom ");
        Assert.Throws<LudoDbBusyException>(() => polling.Health());
        var failed = Assert.Throws<LudoDbException>(() => polling.Health());
        Assert.Equal("/api/v1/coalesce/ticket_1", failed.Path);
        Assert.Equal(new[] { 0 }, slept);
        Assert.Equal(true, polling.Health().Ok);
        Assert.DoesNotContain(urls, url => url.Contains("evil.example", StringComparison.Ordinal));
        Assert.Equal("custom", headersSeen[^1]["user-agent"]);

        script.Add(Resp(202, "{\"ticket\":\"only\"}"));
        script.Add(Resp(200, "{\"status\":\"pending\"}"));
        var single = Client(transport, true, 1, _ => throw new InvalidOperationException("sleep"), omit: true);
        var exhausted = Assert.Throws<LudoDbBusyException>(() => single.Policy());
        Assert.Equal("", exhausted.Ticket);
        Assert.DoesNotContain("user-agent", headersSeen[^1].Keys);

        script.Add(Resp(202, "{\"ticket\":\"low\"}"));
        script.Add(Resp(100, ""));
        var low = Client(transport, true, 1, _ => { });
        Assert.Equal(100, Assert.Throws<LudoDbException>(() => low.Health()).Status);

        script.Add(Resp(202, "{\"ticket\":\"later\"}"));
        script.Add(Resp(200, "{\"status\":\"pending\"}"));
        script.Add(Resp(200, "[{\"appid\":730}]", new Dictionary<string, string> { ["x-studio-total"] = "7" }));
        script.Add(Resp(200, "[{\"appid\":570}]"));
        script.Add(Resp(200, "[{\"appid\":1}]"));
        var live = new LudoDb(new LudoDb.Options
        {
            BaseUrl = "https://api.ludodb.com/",
            Transport = transport,
            FollowCoalesce = true,
            CoalesceIntervalMs = 0,
            CoalesceAttempts = 3,
        });
        Assert.Equal(7L, live.Studio(Studios.Valve, null).Total);
        Assert.Null(live.Studio("Other", Country.US).Total);
        Assert.Throws<LudoDbValidationException>(() => live.Studio("  ", null));
        Assert.Throws<LudoDbValidationException>(() => live.SceneHeatmap(null, null, -1L));
        Assert.Equal(1, live.SceneHeatmap(null, null, null).Raw[0]!["appid"]!.GetValue<int>());

        script.Add(Resp(202, "{\"ticket\":\"nap\"}"));
        script.Add(Resp(200, "{\"status\":\"pending\"}"));
        var interrupted = Client(transport, true, 2, _ => throw new InvalidOperationException("stop"));
        Assert.Equal("interrupted", Assert.Throws<LudoDbException>(() => interrupted.Health()).Code);

        Wire.ITransport boom = new Script((_, _, _, _) => throw new Exception(""));
        Assert.Equal("request failed", Assert.Throws<LudoDbException>(() => Client(boom, false, 1, null).Health()).Message);
        Wire.ITransport blank = new Script((_, _, _, _) => throw new Exception("   "));
        Assert.Equal("request failed", Assert.Throws<LudoDbException>(() => Client(blank, false, 1, null).Pulse()).Message);
        Wire.ITransport down = new Script((_, _, _, _) => throw new Exception("down"));
        Assert.Equal("down", Assert.Throws<LudoDbException>(() => Client(down, false, 1, null).Sales()).Message);

        using var server = Listen();
        var real = new LudoDb(new LudoDb.Options
        {
            BaseUrl = server.Prefix.TrimEnd('/'),
            CoalesceIntervalMs = 0,
            CoalesceAttempts = 1,
        });
        Assert.Equal(true, real.Health().Ok);
        var posted = real.VerifyIntegrity(new[] { PlayerSample.Fingerprint(new string('a', 64)) });
        Assert.True(posted.Field("ok")!.GetValue<bool>());
        server.Stop();
        Assert.Throws<LudoDbException>(() => new LudoDb(new LudoDb.Options { BaseUrl = "http://127.0.0.1:1", CoalesceIntervalMs = 0, CoalesceAttempts = 1 }).Health());
    }

    [Fact]
    public void ContentShaHeader()
    {
        const string sha = "d3626ac30a87e6f7a6428233b3c68299976865fa5508e4267c5415c76af7a772";
        Assert.Null(Checks.ContentSha(null));
        Assert.Null(Checks.ContentSha(new Dictionary<string, string>()));
        Assert.Null(Checks.ContentSha(new Dictionary<string, string> { ["other"] = "1" }));
        Assert.Null(Checks.ContentSha(new Dictionary<string, string> { ["X-Content-SHA256"] = null! }));
        Assert.Null(Checks.ContentSha(new Dictionary<string, string> { ["x-content-sha256"] = "  " }));
        Assert.Null(Checks.ContentSha(new Dictionary<string, string> { ["x-content-sha256"] = "ab" }));
        Assert.Null(Checks.ContentSha(new Dictionary<string, string> { ["x-content-sha256"] = new string('g', 64) }));
        Assert.Equal(sha, Checks.ContentSha(new Dictionary<string, string> { ["X-Content-SHA256"] = "  " + sha.ToUpperInvariant() + "  " }));

        var script = new List<Wire.Response>();
        Wire.ITransport transport = new Script((method, url, headers, body) => script[0].AlsoRemove(script));
        script.Add(Resp(200, "{\"ok\":true}", new Dictionary<string, string> { ["X-Content-SHA256"] = sha.ToUpperInvariant() }));
        script.Add(Resp(200, "[{\"appid\":730}]", new Dictionary<string, string> { ["X-Content-SHA256"] = sha }));
        script.Add(Resp(200, "[{\"appid\":730}]", new Dictionary<string, string> { ["X-Content-SHA256"] = sha, ["x-studio-total"] = "3" }));
        script.Add(Resp(200, "{\"ok\":false}"));
        script.Add(Resp(200, "appid,name\n", new Dictionary<string, string> { ["X-Content-SHA256"] = "zz" }));
        script.Add(Resp(200, "appid,name\n", new Dictionary<string, string> { ["X-Content-SHA256"] = sha }));
        script.Add(Resp(202, "{\"ticket\":\"t1\"}", new Dictionary<string, string> { ["X-Content-SHA256"] = new string('b', 64) }));
        script.Add(Resp(200, "{\"ok\":true}", new Dictionary<string, string> { ["X-Content-SHA256"] = sha }));
        var db = new LudoDb(new LudoDb.Options
        {
            Transport = transport,
            FollowCoalesce = true,
            CoalesceIntervalMs = 0,
            CoalesceAttempts = 2,
        });
        var health = db.Health();
        Assert.Equal(sha, health.Sha);
        Assert.Equal(sha, db.Sha);
        Assert.Null(health.Field("sha"));
        var charts = db.ChartsPlayers();
        Assert.Equal(sha, charts.Sha);
        Assert.Null(charts[0].Sha);
        var studio = db.Studio("Valve", null);
        Assert.Equal(sha, studio.Sha);
        Assert.Null(studio.Apps.Sha);
        Assert.Equal(3L, studio.Total);
        Assert.Null(db.Pulse().Sha);
        Assert.Null(db.Sha);
        Assert.Equal("appid,name\n", db.ExportAppsCsv());
        Assert.Null(db.Sha);
        Assert.Equal("appid,name\n", db.ExportAppsCsv());
        Assert.Equal(sha, db.Sha);
        Assert.Equal(sha, db.Health().Sha);
        Assert.Equal(sha, db.Sha);
    }

    private static LudoDb Client(Wire.ITransport transport, bool follow, int attempts, Action<int>? sleep, string? agent = null, bool omit = false)
    {
        return new LudoDb(new LudoDb.Options
        {
            Transport = transport,
            FollowCoalesce = follow,
            CoalesceIntervalMs = 0,
            CoalesceAttempts = attempts,
            Sleep = sleep,
            UserAgent = agent,
            OmitUserAgent = omit,
        });
    }

    private static Dictionary<string, object?> Map(string key, object? value, string? key2 = null, object? value2 = null, string? key3 = null, object? value3 = null)
    {
        var map = new Dictionary<string, object?> { [key] = value };
        if (key2 != null) map[key2] = value2;
        if (key3 != null) map[key3] = value3;
        return map;
    }

    private static Wire.Response Resp(int status, string text, Dictionary<string, string>? headers = null)
    {
        return new Wire.Response(status, headers ?? new Dictionary<string, string>(), text);
    }

    private static Listener Listen()
    {
        var tcp = new TcpListener(IPAddress.Loopback, 0);
        tcp.Start();
        var port = ((IPEndPoint)tcp.LocalEndpoint).Port;
        tcp.Stop();
        var listener = new HttpListener();
        var prefix = $"http://127.0.0.1:{port}/";
        listener.Prefixes.Add(prefix);
        listener.Start();
        var thread = new Thread(() =>
        {
            while (listener.IsListening)
            {
                HttpListenerContext context;
                try { context = listener.GetContext(); }
                catch (HttpListenerException) { break; }
                catch (ObjectDisposedException) { break; }
                try
                {
                    using var reader = new StreamReader(context.Request.InputStream, Encoding.UTF8);
                    _ = reader.ReadToEnd();
                    var payload = Encoding.UTF8.GetBytes("{\"ok\":true}");
                    context.Response.Headers.Add("X-Test", "yes");
                    context.Response.StatusCode = 200;
                    context.Response.ContentType = "application/json";
                    context.Response.ContentLength64 = payload.Length;
                    context.Response.OutputStream.Write(payload, 0, payload.Length);
                    context.Response.OutputStream.Close();
                }
                catch (HttpListenerException) { break; }
                catch (ObjectDisposedException) { break; }
                catch (InvalidOperationException) { break; }
            }
        });
        thread.IsBackground = true;
        thread.Start();
        return new Listener(listener, prefix, thread);
    }

    private sealed class Listener : IDisposable
    {
        private readonly HttpListener listener;
        internal readonly string Prefix;
        private readonly Thread thread;
        internal Listener(HttpListener listener, string prefix, Thread thread)
        {
            this.listener = listener;
            Prefix = prefix;
            this.thread = thread;
        }
        internal void Stop() => listener.Stop();
        public void Dispose()
        {
            listener.Close();
            thread.Join(1000);
        }
    }

    private sealed class Script : Wire.ITransport
    {
        private readonly Func<string, string, IReadOnlyDictionary<string, string>, string?, Wire.Response> send;
        internal Script(Func<string, string, IReadOnlyDictionary<string, string>, string?, Wire.Response> send) => this.send = send;
        public Wire.Response Send(string method, string url, IReadOnlyDictionary<string, string> headers, string? body)
            => send(method, url, headers, body);
    }

    private sealed class Boom
    {
        public string Value => throw new InvalidOperationException("no");
    }
}

static class ScriptList
{
    internal static Wire.Response AlsoRemove(this Wire.Response response, List<Wire.Response> script)
    {
        script.RemoveAt(0);
        return response;
    }
}
