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

using System.Text.Json.Nodes;
using System.Text.RegularExpressions;
using LudoDb.Sdk;
using Xunit;

namespace LudoDb.Sdk.Tests;

public class ContractTest
{
    private static readonly Regex Ident = new("^[A-Za-z_][A-Za-z0-9_]*$", RegexOptions.CultureInvariant);

    [Fact]
    public void EveryOperationHasAMethodAndParsesThePublishedExample()
    {
        var spec = JsonNode.Parse(File.ReadAllText(Path.Combine(AppContext.BaseDirectory, "openapi.json")))!.AsObject();
        var documented = new SortedSet<string>();
        foreach (var path in spec["paths"]!.AsObject())
        {
            foreach (var method in path.Value!.AsObject())
            {
                if (method.Key != "parameters") documented.Add(method.Key.ToUpperInvariant() + " " + path.Key);
            }
        }
        Assert.Equal(43, documented.Count);
        var implemented = new SortedSet<string>();
        foreach (var item in Operations.All)
        {
            implemented.Add(item.Method + " " + item.Path);
            var operation = spec["paths"]![item.Path]![item.Method.ToLowerInvariant()]!.AsObject();
            var query = new List<string>();
            var raw = new HashSet<string>();
            var pathParams = new List<string>();
            if (operation["parameters"] is JsonArray parameters)
            {
                foreach (var param in parameters)
                {
                    var name = param!["name"]!.GetValue<string>();
                    if (param["in"]!.GetValue<string>() == "query")
                    {
                        raw.Add(name);
                        if (Ident.IsMatch(name)) query.Add(name);
                    }
                    if (param["in"]!.GetValue<string>() == "path") pathParams.Add(name);
                }
            }
            if (raw.Contains("from, to"))
            {
                query.Add("from");
                query.Add("to");
            }
            var expectedQuery = new HashSet<string>(query);
            Assert.Equal(expectedQuery, item.Query.ToHashSet());
            var names = Regex.Matches(item.Path, @"\{([^}]+)\}").Select(match => match.Groups[1].Value).ToList();
            Assert.Equal(pathParams.OrderBy(value => value), names.OrderBy(value => value));
            Assert.Contains(item.Name, typeof(LudoDb).GetMethods().Select(method => method.Name));
            Assert.Equal(operation["requestBody"] != null, item.Body);
            Assert.True(item.Csv == item.Path.EndsWith(".csv", StringComparison.Ordinal));
        }
        Assert.Equal(documented, implemented);

        var playerBody = spec["paths"]!["/api/v1/integrity/verify"]!["post"]!["requestBody"]!["content"]!["application/json"]!["example"]!;
        var buildBody = spec["paths"]!["/api/v1/integrity/builds/verify"]!["post"]!["requestBody"]!["content"]!["application/json"]!["example"]!;
        var urls = new List<string>();
        JsonNode? example = null;
        Wire.ITransport transport = new Script((method, url, headers, body) =>
        {
            urls.Add(method + " " + url);
            Assert.Contains("ludodb-sdk-csharp/", headers["user-agent"]);
            if (body != null) Assert.Contains("json", headers["content-type"]);
            var node = example!;
            var text = node is JsonValue value && value.GetValueKind() == System.Text.Json.JsonValueKind.String
                ? value.GetValue<string>()
                : node.ToJsonString();
            var responseHeaders = new Dictionary<string, string>();
            if (url.Contains("/api/v1/studio", StringComparison.Ordinal)) responseHeaders["x-studio-total"] = "42";
            return new Wire.Response(200, responseHeaders, text);
        });
        var client = new LudoDb(new LudoDb.Options
        {
            Transport = transport,
            CoalesceIntervalMs = 0,
            CoalesceAttempts = 1,
            Sleep = _ => { },
        });
        foreach (var full in new[] { false, true })
        {
            foreach (var item in Operations.All)
            {
                if (full && item.Query.Length == 0) continue;
                var operation = spec["paths"]![item.Path]![item.Method.ToLowerInvariant()]!;
                example = operation["responses"]!["200"]!["content"]!.AsObject().First().Value!["example"];
                var before = urls.Count;
                var result = Invoke(client, item.Name, full, PlayerSamples(playerBody), BuildSamples(buildBody));
                var sent = urls[^1];
                Assert.Equal(before + 1, urls.Count);
                Assert.StartsWith(item.Method + " ", sent);
                if (full)
                {
                    foreach (var key in item.Query) Assert.Contains(key + "=", sent);
                }
                if (item.Name == "SearchApps" && full) Assert.Contains("local=1", sent);
                if (item.Name == "Players" && full) Assert.Contains("lite=1", sent);
                if (item.Name == "AppsPlayers") Assert.Contains("ids=730", sent);
                if (item.Name == "Studio")
                {
                    var studio = (LudoDb.StudioResult)result;
                    Assert.True(JsonNode.DeepEquals(example, studio.Apps.Raw));
                    Assert.Equal(42L, studio.Total);
                }
                else if (item.Csv)
                {
                    Assert.Equal(example!.GetValue<string>(), result);
                }
                else
                {
                    var raw = result is JsonDoc doc
                        ? doc.Raw
                        : (JsonNode)result.GetType().GetProperty("Raw")!.GetValue(result)!;
                    Assert.True(JsonNode.DeepEquals(example, raw));
                }
            }
        }
        Assert.NotEmpty(Operations.All);
    }

    private static object Invoke(LudoDb client, string name, bool full, List<PlayerSample> players, List<BuildSample> builds)
    {
        Country? cc = full ? Country.US : null;
        string? from = full ? "2026-09-01" : null;
        string? to = full ? "2026-09-07" : null;
        return name switch
        {
            "Health" => client.Health(),
            "Pulse" => client.Pulse(),
            "Catalog" => client.Catalog(cc),
            "CatalogLite" => client.CatalogLite(cc),
            "CatalogCcu" => client.CatalogCcu(from, to),
            "Studio" => client.Studio(Studios.Valve, cc),
            "ChartsPlayers" => client.ChartsPlayers(),
            "ChartsGems" => client.ChartsGems(),
            "ChartsLookups" => client.ChartsLookups(),
            "ChartsSearches" => client.ChartsSearches(),
            "ChartsMovers" => client.ChartsMovers(),
            "ChartsNew" => client.ChartsNew(full ? Lookback.Days90 : null),
            "ChartsDeals" => client.ChartsDeals(cc),
            "ChartsUpcoming" => client.ChartsUpcoming(),
            "ChartsTracked" => client.ChartsTracked(),
            "ChartsTags" => client.ChartsTags(full ? TagScope.Catalog : null, full ? TagKind.User : null),
            "SceneHeatmap" => client.SceneHeatmap(full ? "Indie" : null, full ? Studios.Valve : null, full ? 730L : null),
            "Sales" => client.Sales(),
            "Deals" => client.Deals(cc),
            "Updates" => client.Updates(),
            "Policy" => client.Policy(),
            "SearchApps" => client.SearchApps(full ? "counter" : null, full ? true : null),
            "App" => client.App(730, cc),
            "AppsPlayers" => client.AppsPlayers(new object[] { 730, 570 }),
            "SimilarApps" => client.SimilarApps(730),
            "Players" => client.Players(730, full ? true : null, from, to),
            "Rank" => client.Rank(730),
            "Forecast" => client.Forecast(730, full ? Horizon.Days7 : null),
            "Prices" => client.Prices(730),
            "PriceHistory" => client.PriceHistory(730, cc, from, to),
            "Builds" => client.Builds(730, from, to),
            "News" => client.News(730),
            "Reviews" => client.Reviews(730, full ? Language.EN : null),
            "Regions" => client.Regions(730),
            "ExportAppsCsv" => client.ExportAppsCsv(),
            "ExportStudiosCsv" => client.ExportStudiosCsv(),
            "Coalesce" => client.Coalesce("a1b2c3d4e5f6g7h8i9j0"),
            "Integrity" => client.Integrity(730, from, to),
            "IntegrityForPlayers" => client.IntegrityForPlayers(730, 547351),
            "VerifyIntegrity" => client.VerifyIntegrity(players),
            "VerifyBuilds" => client.VerifyBuilds(builds),
            "FingerprintsCsv" => client.FingerprintsCsv(730, from, to),
            "BuildFingerprintsCsv" => client.BuildFingerprintsCsv(730, from, to),
            _ => throw new InvalidOperationException(name),
        };
    }

    private static List<PlayerSample> PlayerSamples(JsonNode body)
    {
        var list = new List<PlayerSample>();
        foreach (var item in body["items"]!.AsArray())
        {
            if (item is JsonValue value && value.GetValueKind() == System.Text.Json.JsonValueKind.String)
                list.Add(PlayerSample.Fingerprint(value.GetValue<string>()));
            else
            {
                var row = item!.AsObject();
                list.Add(PlayerSample.Of(row["appid"]!.GetValue<long>(), row["players"]!.GetValue<long>(), row["epochSecond"]!.GetValue<long>()));
            }
        }
        return list;
    }

    private static List<BuildSample> BuildSamples(JsonNode body)
    {
        var list = new List<BuildSample>();
        foreach (var item in body["items"]!.AsArray())
        {
            if (item is JsonValue value && value.GetValueKind() == System.Text.Json.JsonValueKind.String)
                list.Add(BuildSample.Fingerprint(value.GetValue<string>()));
            else
            {
                var row = item!.AsObject();
                list.Add(BuildSample.Of(
                    row["appid"]!.GetValue<long>(),
                    row["depot"]!.GetValue<long>(),
                    row["branch"]!.GetValue<string>(),
                    row["buildId"]!.GetValue<long>(),
                    row["manifest"]!.GetValue<string>(),
                    row["epochSecond"]!.GetValue<long>()));
            }
        }
        return list;
    }

    private sealed class Script : Wire.ITransport
    {
        private readonly Func<string, string, IReadOnlyDictionary<string, string>, string?, Wire.Response> send;
        internal Script(Func<string, string, IReadOnlyDictionary<string, string>, string?, Wire.Response> send) => this.send = send;
        public Wire.Response Send(string method, string url, IReadOnlyDictionary<string, string> headers, string? body)
            => send(method, url, headers, body);
    }
}
