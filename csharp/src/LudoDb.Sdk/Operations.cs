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

static class Operations
{
    internal sealed class Op
    {
        internal readonly string Name;
        internal readonly string Method;
        internal readonly string Path;
        internal readonly string[] Query;
        internal readonly bool Csv;
        internal readonly bool Body;

        internal Op(string name, string method, string path, string[] query, bool csv, bool body)
        {
            Name = name;
            Method = method;
            Path = path;
            Query = query;
            Csv = csv;
            Body = body;
        }
    }

    internal static readonly Op[] All =
    {
        GetOp("Health", "GET", "/api/v1/health"),
        GetOp("Pulse", "GET", "/api/v1/pulse"),
        GetOp("Catalog", "GET", "/api/v1/catalog", "cc"),
        GetOp("CatalogLite", "GET", "/api/v1/catalog/lite", "cc"),
        GetOp("CatalogCcu", "GET", "/api/v1/catalog/ccu", "from", "to"),
        GetOp("Studio", "GET", "/api/v1/studio", "name", "cc"),
        GetOp("ChartsPlayers", "GET", "/api/v1/charts/players"),
        GetOp("ChartsGems", "GET", "/api/v1/charts/gems"),
        GetOp("ChartsLookups", "GET", "/api/v1/charts/lookups"),
        GetOp("ChartsSearches", "GET", "/api/v1/charts/searches"),
        GetOp("ChartsMovers", "GET", "/api/v1/charts/movers"),
        GetOp("ChartsNew", "GET", "/api/v1/charts/new", "days"),
        GetOp("ChartsDeals", "GET", "/api/v1/charts/deals", "cc"),
        GetOp("ChartsUpcoming", "GET", "/api/v1/charts/upcoming"),
        GetOp("ChartsTracked", "GET", "/api/v1/charts/tracked"),
        GetOp("ChartsTags", "GET", "/api/v1/charts/tags", "scope", "type"),
        GetOp("SceneHeatmap", "GET", "/api/v1/scene/heatmap", "tag", "studio", "appid"),
        GetOp("Sales", "GET", "/api/v1/sales"),
        GetOp("Deals", "GET", "/api/v1/deals", "cc"),
        GetOp("Updates", "GET", "/api/v1/updates"),
        GetOp("Policy", "GET", "/api/v1/policy"),
        GetOp("SearchApps", "GET", "/api/v1/apps", "q", "local"),
        GetOp("App", "GET", "/api/v1/apps/{id}", "cc"),
        GetOp("AppsPlayers", "GET", "/api/v1/apps/players", "ids"),
        GetOp("SimilarApps", "GET", "/api/v1/apps/{id}/similar"),
        GetOp("Players", "GET", "/api/v1/apps/{id}/players", "lite", "from", "to"),
        GetOp("Rank", "GET", "/api/v1/apps/{id}/rank"),
        GetOp("Forecast", "GET", "/api/v1/apps/{id}/forecast", "horizon"),
        GetOp("Prices", "GET", "/api/v1/apps/{id}/prices"),
        GetOp("PriceHistory", "GET", "/api/v1/apps/{id}/prices/history", "cc", "from", "to"),
        GetOp("Builds", "GET", "/api/v1/apps/{id}/builds", "from", "to"),
        GetOp("News", "GET", "/api/v1/apps/{id}/news"),
        GetOp("Reviews", "GET", "/api/v1/apps/{id}/reviews", "lang"),
        GetOp("Regions", "GET", "/api/v1/apps/{id}/regions"),
        Csv("ExportAppsCsv", "/api/v1/export/apps.csv"),
        Csv("ExportStudiosCsv", "/api/v1/export/studios.csv"),
        GetOp("Coalesce", "GET", "/api/v1/coalesce/{ticket}"),
        GetOp("Integrity", "GET", "/api/v1/integrity/apps/{id}", "from", "to"),
        GetOp("IntegrityForPlayers", "GET", "/api/v1/integrity/apps/{id}/players/{players}"),
        Body("VerifyIntegrity", "POST", "/api/v1/integrity/verify"),
        Body("VerifyBuilds", "POST", "/api/v1/integrity/builds/verify"),
        Csv("FingerprintsCsv", "/api/v1/integrity/apps/{id}/fingerprints.csv", "from", "to"),
        Csv("BuildFingerprintsCsv", "/api/v1/integrity/apps/{id}/build-fingerprints.csv", "from", "to"),
    };

    internal static Op Get(string name)
    {
        foreach (var item in All)
        {
            if (item.Name == name) return item;
        }
        throw new ArgumentException("unknown operation " + name);
    }

    private static Op GetOp(string name, string method, string path, params string[] query)
    {
        return new Op(name, method, path, query, false, false);
    }

    private static Op Csv(string name, string path, params string[] query)
    {
        return new Op(name, "GET", path, query, true, false);
    }

    private static Op Body(string name, string method, string path)
    {
        return new Op(name, method, path, Array.Empty<string>(), false, true);
    }
}
