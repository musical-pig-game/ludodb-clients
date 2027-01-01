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

namespace LudoDb.Sdk;

/// <summary>
/// Client for the LudoDB public API.
/// No API key. Do not send more than 120 requests a minute, 20 of those in any 10 seconds,
/// or 120 distinct titles an hour. A 429 refuses further requests for 10 seconds.
/// Set <see cref="Options.RateLimit"/> to <see cref="RateLimit.Paced"/> to wait for that budget.
/// <see cref="TicketStatus"/> reports whether the latest call was ticketed and how long it waited.
/// Not affiliated with, sponsored by, or endorsed by Valve Corporation. Operator: Musical Pig LLC.
/// </summary>
public sealed class LudoDb
{
    /// <summary>Package version packed into the default User-Agent.</summary>
    public const string Version = "1.0.0";

    /// <summary>Not affiliated with, sponsored by, or endorsed by Valve Corporation. Operator: Musical Pig LLC.</summary>
    public const string Disclaimer = Checks.Disclaimer;

    private const string DefaultAgent = "ludodb-sdk-csharp/" + Version + " (+https://www.ludodb.com/api)";

    /// <summary>Titles for one studio, plus the uncapped X-Studio-Total when the header is an integer.</summary>
    public sealed class StudioResult
    {
        /// <summary>Capped title list.</summary>
        public readonly DocList<AppCard> Apps;

        /// <summary>Uncapped total from X-Studio-Total, or null when the header is missing.</summary>
        public readonly long? Total;

        /// <summary>Apps are the capped list. Total is the header, or null when it is missing.</summary>
        public StudioResult(DocList<AppCard> apps, long? total)
        {
            Apps = apps;
            Total = total;
        }

        /// <summary>X-Content-SHA256 for this response, or null when the endpoint did not send it.</summary>
        public string? Sha { get; internal set; }
    }

    /// <summary>Settings for one client. Null fields keep the defaults.</summary>
    public sealed class Options
    {
        /// <summary>API origin. Default <c>https://api.ludodb.com</c>.</summary>
        public string? BaseUrl;

        /// <summary>Replaces the default User-Agent. Null keeps the default.</summary>
        public string? UserAgent;

        /// <summary>When true, the User-Agent header is omitted.</summary>
        public bool OmitUserAgent;

        internal Wire.ITransport? Transport;

        /// <summary>When true, HTTP 202 is polled on this client's base URL until the body is ready.</summary>
        public bool FollowCoalesce;

        /// <summary>Milliseconds between coalesce polls. Default 250. Must be at least 0.</summary>
        public int CoalesceIntervalMs = 250;

        /// <summary>Poll attempts, from 1 to 100. Default 8.</summary>
        public int CoalesceAttempts = 8;

        /// <summary>Sleep used by the rate-limit gate and by coalesce polls. Default sleeps the calling thread.</summary>
        public Action<int>? Sleep;

        /// <summary>
        /// Local budget. Null sends immediately. <see cref="Sdk.RateLimit.Paced"/> waits inside the published limits.
        /// </summary>
        public RateLimit? RateLimit;

        internal Func<long>? Now;
    }

    /// <summary>Normalized API origin, without a trailing slash.</summary>
    public readonly string BaseUrl;
    private readonly string? userAgent;
    private readonly Wire.ITransport transport;
    private readonly bool follow;
    private readonly int intervalMs;
    private readonly int attempts;
    private readonly Action<int> sleep;
    private readonly Gate gate;

    /// <summary>X-Content-SHA256 from the latest successful response, or null when it sent none.</summary>
    public string? Sha { get; private set; }

    /// <summary>Client for https://api.ludodb.com. The gate is off and busy tickets are not followed.</summary>
    public LudoDb()
        : this(null)
    {
    }

    /// <summary>Client from <paramref name="options"/>. Null uses the defaults.</summary>
    public LudoDb(Options? options)
    {
        options ??= new Options();
        BaseUrl = Checks.Base(options.BaseUrl ?? Checks.DefaultBaseUrl);
        if (options.OmitUserAgent) userAgent = null;
        else if (options.UserAgent == null) userAgent = DefaultAgent;
        else userAgent = Clean(options.UserAgent);
        transport = options.Transport ?? new Wire.HttpTransport();
        follow = options.FollowCoalesce;
        if (options.CoalesceIntervalMs < 0)
            throw new LudoDbValidationException("coalesce interval must be >= 0");
        if (options.CoalesceAttempts < 1 || options.CoalesceAttempts > 100)
            throw new LudoDbValidationException("coalesce attempts must be an integer from 1 to 100");
        intervalMs = options.CoalesceIntervalMs;
        attempts = options.CoalesceAttempts;
        sleep = options.Sleep ?? Thread.Sleep;
        gate = new Gate(options.RateLimit, sleep, options.Now);
    }

    /// <summary>Whether the latest call was ticketed, the ticket id, and how long it has waited. This is the latest call on this client.</summary>
    /// <example><code>var status = db.TicketStatus()</code></example>
    public TicketStatus TicketStatus() => gate.Ticket();

    /// <summary>How full the local rate-limit windows are.</summary>
    /// <example><code>var budget = db.RateLimitStatus()</code></example>
    public RateLimitStatus RateLimitStatus() => gate.Status();

    /// <summary>Service health.</summary>
    /// <example><code>db.Health()</code></example>
    public Health Health() => Stamp(new Health(Json("Health", null, null, null)));

    /// <summary>Homepage rails. Each key is a list of app cards.</summary>
    /// <example><code>db.Pulse()</code></example>
    public Pulse Pulse() => Stamp(new Pulse(Json("Pulse", null, null, null)));

    /// <summary>Full sampled catalog. <paramref name="cc"/> is a <see cref="Country"/>, such as <see cref="Country.US"/>.</summary>
    /// <example><code>db.Catalog(Country.US)</code></example>
    public DocList<AppCard> Catalog(Country? cc) => Stamp(DocList<AppCard>.Of(Json("Catalog", null, One("cc", Nullable(cc?.Value())), null), node => new AppCard(node)));

    /// <summary>Slim catalog cards for list pages.</summary>
    /// <example><code>db.CatalogLite(Country.US)</code></example>
    public DocList<AppCard> CatalogLite(Country? cc) => Stamp(DocList<AppCard>.Of(Json("CatalogLite", null, One("cc", Nullable(cc?.Value())), null), node => new AppCard(node)));

    /// <summary>Summed in-game count over time. <paramref name="from"/> and <paramref name="to"/> are a pair: a date string, unix seconds, <see cref="DateOnly"/>, <see cref="DateTime"/>, or <see cref="DateTimeOffset"/>.</summary>
    /// <example><code>db.CatalogCcu(new DateOnly(2026, 9, 1), new DateOnly(2026, 9, 7))</code></example>
    public CatalogCcu CatalogCcu(object? from, object? to) => Stamp(new CatalogCcu(Json("CatalogCcu", null, Checks.Window(from, to), null)));

    /// <summary>Titles for one developer or publisher. <see cref="StudioResult.Total"/> is the X-Studio-Total header.</summary>
    /// <example><code>db.Studio(Studios.MusicalPig, Country.US)</code></example>
    public StudioResult Studio(string name, Country? cc)
    {
        var response = Call("Studio", null, Pair("name", Checks.Name(name), "cc", cc?.Value()), null, false);
        var data = FinishJson(response, "/api/v1/studio");
        return Stamp(new StudioResult(DocList<AppCard>.Of(data, node => new AppCard(node)), Checks.HeaderInt(response.Headers, "x-studio-total")));
    }

    /// <summary>Most played (top 100).</summary>
    /// <example><code>db.ChartsPlayers()</code></example>
    public DocList<AppCard> ChartsPlayers() => Stamp(DocList<AppCard>.Of(Json("ChartsPlayers", null, null, null), node => new AppCard(node)));

    /// <summary>Hidden gems filter.</summary>
    /// <example><code>db.ChartsGems()</code></example>
    public DocList<AppCard> ChartsGems() => Stamp(DocList<AppCard>.Of(Json("ChartsGems", null, null, null), node => new AppCard(node)));

    /// <summary>Most opened titles. Query text and IPs are not stored.</summary>
    /// <example><code>db.ChartsLookups()</code></example>
    public DocList<LookupRow> ChartsLookups() => Stamp(DocList<LookupRow>.Of(Json("ChartsLookups", null, null, null), node => new LookupRow(node)));

    /// <summary>Titles that appeared in search. The search string is not stored.</summary>
    /// <example><code>db.ChartsSearches()</code></example>
    public DocList<LookupRow> ChartsSearches() => Stamp(DocList<LookupRow>.Of(Json("ChartsSearches", null, null, null), node => new LookupRow(node)));

    /// <summary>Unusual in-game counts versus that title's typical hour of week.</summary>
    /// <example><code>db.ChartsMovers()</code></example>
    public DocList<MoverRow> ChartsMovers() => Stamp(DocList<MoverRow>.Of(Json("ChartsMovers", null, null, null), node => new MoverRow(node)));

    /// <summary>Released titles. <paramref name="days"/> is a <see cref="Lookback"/> member.</summary>
    /// <example><code>db.ChartsNew(Lookback.Days90)</code></example>
    public DocList<NewReleaseRow> ChartsNew(Lookback? days) => Stamp(DocList<NewReleaseRow>.Of(Json("ChartsNew", null, One("days", days == null ? null : days.Value.Value()), null), node => new NewReleaseRow(node)));

    /// <summary>Current chart discounts for a region.</summary>
    /// <example><code>db.ChartsDeals(Country.US)</code></example>
    public DocList<ChartDealRow> ChartsDeals(Country? cc) => Stamp(DocList<ChartDealRow>.Of(Json("ChartsDeals", null, One("cc", Nullable(cc?.Value())), null), node => new ChartDealRow(node)));

    /// <summary>Upcoming releases.</summary>
    /// <example><code>db.ChartsUpcoming()</code></example>
    public DocList<UpcomingRow> ChartsUpcoming() => Stamp(DocList<UpcomingRow>.Of(Json("ChartsUpcoming", null, null, null), node => new UpcomingRow(node)));

    /// <summary>Player-poll bands and the tracked in-game ladder.</summary>
    /// <example><code>db.ChartsTracked()</code></example>
    public TrackedChart ChartsTracked() => Stamp(new TrackedChart(Json("ChartsTracked", null, null, null)));

    /// <summary>Tag breakdown. <see cref="TagScope.Catalog"/> and <see cref="TagKind.User"/> are the documented filters.</summary>
    /// <example><code>db.ChartsTags(TagScope.Catalog, TagKind.User)</code></example>
    public TagChart ChartsTags(TagScope? scope, TagKind? type)
    {
        return Stamp(new TagChart(Json("ChartsTags", null, Pair("scope", scope == null ? null : scope.Value.Value(), "type", type == null ? null : type.Value.Value()), null)));
    }

    /// <summary>Daily mean concurrent players, last 12 months. When more than one filter is set, appid wins.</summary>
    /// <example><code>db.SceneHeatmap(null, Studios.Valve, null)</code></example>
    public Heatmap SceneHeatmap(string? tag, string? studio, long? appid)
    {
        return Stamp(new Heatmap(Json(
            "SceneHeatmap",
            null,
            Triple(
                "tag",
                Checks.Token(tag),
                "studio",
                Checks.Token(studio),
                "appid",
                appid == null ? null : Checks.AppId(appid.Value, "appid")),
            null)));
    }

    /// <summary>Sale calendar.</summary>
    /// <example><code>db.Sales()</code></example>
    public DocList<SaleEvent> Sales() => Stamp(DocList<SaleEvent>.Of(Json("Sales", null, null, null), node => new SaleEvent(node)));

    /// <summary>Current discounts for a region.</summary>
    /// <example><code>db.Deals(Country.US)</code></example>
    public DocList<Deal> Deals(Country? cc) => Stamp(DocList<Deal>.Of(Json("Deals", null, One("cc", Nullable(cc?.Value())), null), node => new Deal(node)));

    /// <summary>Recent depot build IDs.</summary>
    /// <example><code>db.Updates()</code></example>
    public DocList<UpdateRow> Updates() => Stamp(DocList<UpdateRow>.Of(Json("Updates", null, null, null), node => new UpdateRow(node)));

    /// <summary>No-edit statement.</summary>
    /// <example><code>db.Policy()</code></example>
    public Policy Policy() => Stamp(new Policy(Json("Policy", null, null, null)));

    /// <summary>Title search. <paramref name="q"/> is at most 80 characters. <paramref name="local"/> skips the store fallback.</summary>
    /// <example><code>db.SearchApps("counter", true)</code></example>
    public DocList<AppCard> SearchApps(string? q, bool? local)
    {
        return Stamp(DocList<AppCard>.Of(Json("SearchApps", null, Pair("q", Checks.OptionalQuery(q), "local", Checks.Flag(local)), null), node => new AppCard(node)));
    }

    /// <summary>App card. <paramref name="cc"/> adds regional price fields. Pass <see cref="Country.US"/>, not a raw code.</summary>
    /// <example><code>db.App(730, Country.US)</code></example>
    public AppCard App(long id, Country? cc)
    {
        return Stamp(new AppCard(Json("App", One("id", Checks.AppId(id, "id")), One("cc", Nullable(cc?.Value())), null)));
    }

    /// <summary>Current players for 1 to 20 titles. Unknown ids are omitted by the server.</summary>
    /// <example><code>db.AppsPlayers(new object[] { 730L, 570L })</code></example>
    public DocList<PlayerSnapshot> AppsPlayers(IReadOnlyList<object> ids)
    {
        return Stamp(DocList<PlayerSnapshot>.Of(Json("AppsPlayers", null, One("ids", Checks.Ids(ids)), null), node => new PlayerSnapshot(node)));
    }

    /// <summary>Same tags, similar review volume.</summary>
    /// <example><code>db.SimilarApps(730)</code></example>
    public DocList<AppCard> SimilarApps(long id) => Stamp(DocList<AppCard>.Of(Json("SimilarApps", One("id", Checks.AppId(id, "id")), null, null), node => new AppCard(node)));

    /// <summary>Player series. <paramref name="lite"/> asks for the short shape. <paramref name="from"/> and <paramref name="to"/> are a pair, at most 7 days.</summary>
    /// <example><code>db.Players(730, true, new DateOnly(2026, 9, 1), new DateOnly(2026, 9, 7))</code></example>
    public PlayerSeries Players(long id, bool? lite, object? from, object? to)
    {
        var query = new Dictionary<string, object?> { ["lite"] = Checks.Flag(lite) };
        foreach (var pair in Checks.Window(from, to)) query[pair.Key] = pair.Value;
        return Stamp(new PlayerSeries(Json("Players", One("id", Checks.AppId(id, "id")), query, null)));
    }

    /// <summary>CCU rank and the chart update timer (5m, 15m, 1h, 4h).</summary>
    /// <example><code>db.Rank(730)</code></example>
    public AppRank Rank(long id) => Stamp(new AppRank(Json("Rank", One("id", Checks.AppId(id, "id")), null, null)));

    /// <summary>Player estimates. <paramref name="horizon"/> is a <see cref="Horizon"/> member.</summary>
    /// <example><code>db.Forecast(730, Horizon.Days7)</code></example>
    public Forecast Forecast(long id, Horizon? horizon)
    {
        return Stamp(new Forecast(Json(
            "Forecast",
            One("id", Checks.AppId(id, "id")),
            One("horizon", horizon == null ? null : horizon.Value.Value()),
            null)));
    }

    /// <summary>Regional prices.</summary>
    /// <example><code>db.Prices(730)</code></example>
    public DocList<RegionalPrice> Prices(long id) => Stamp(DocList<RegionalPrice>.Of(Json("Prices", One("id", Checks.AppId(id, "id")), null, null), node => new RegionalPrice(node)));

    /// <summary>Price history and historical low. <paramref name="cc"/> is a <see cref="Country"/>.</summary>
    /// <example><code>db.PriceHistory(730, Country.US, new DateOnly(2026, 9, 1), new DateOnly(2026, 9, 7))</code></example>
    public PriceHistory PriceHistory(long id, Country? cc, object? from, object? to)
    {
        var query = new Dictionary<string, object?> { ["cc"] = cc?.Value() };
        foreach (var pair in Checks.Window(from, to)) query[pair.Key] = pair.Value;
        return Stamp(new PriceHistory(Json("PriceHistory", One("id", Checks.AppId(id, "id")), query, null)));
    }

    /// <summary>Depot build history. <paramref name="from"/> and <paramref name="to"/> are optional and inclusive.</summary>
    /// <example><code>db.Builds(730, new DateOnly(2026, 9, 1), new DateOnly(2026, 9, 7))</code></example>
    public DocList<BuildRow> Builds(long id, object? from, object? to)
    {
        return Stamp(DocList<BuildRow>.Of(Json("Builds", One("id", Checks.AppId(id, "id")), Checks.Window(from, to), null), node => new BuildRow(node)));
    }

    /// <summary>Public Steam news.</summary>
    /// <example><code>db.News(730)</code></example>
    public DocList<NewsItem> News(long id) => Stamp(DocList<NewsItem>.Of(Json("News", One("id", Checks.AppId(id, "id")), null, null), node => new NewsItem(node)));

    /// <summary>Review summary. <paramref name="lang"/> is a <see cref="Language"/>. <see cref="Language.EN"/> is sent as <c>english</c>.</summary>
    /// <example><code>db.Reviews(730, Language.EN)</code></example>
    public Reviews Reviews(long id, Language? lang)
    {
        return Stamp(new Reviews(Json("Reviews", One("id", Checks.AppId(id, "id")), One("lang", Nullable(lang?.Value())), null)));
    }

    /// <summary>Region-locked SKUs.</summary>
    /// <example><code>db.Regions(730)</code></example>
    public DocList<RegionSku> Regions(long id) => Stamp(DocList<RegionSku>.Of(Json("Regions", One("id", Checks.AppId(id, "id")), null, null), node => new RegionSku(node)));

    /// <summary>CSV dump. A 5-minute snapshot, not JSON.</summary>
    /// <example><code>db.ExportAppsCsv()</code></example>
    public string ExportAppsCsv() => Text("ExportAppsCsv", null, null);

    /// <summary>Studio names and title counts. The name column is the value for <c>studio</c>.</summary>
    /// <example><code>db.ExportStudiosCsv()</code></example>
    public string ExportStudiosCsv() => Text("ExportStudiosCsv", null, null);

    /// <summary>Poll a busy-request ticket once. This does not loop. Prefer <see cref="Options.FollowCoalesce"/>, then read <see cref="TicketStatus()"/>.</summary>
    /// <example><code>db.Coalesce(status.Ticket)</code></example>
    public CoalescePending Coalesce(string ticket)
    {
        return Stamp(new CoalescePending(Json("Coalesce", One("ticket", Checks.Ticket(ticket)), null, null)));
    }

    /// <summary>Fingerprints for one title. Omit both ends for the last 7 days. The window is at most 7 days.</summary>
    /// <example><code>db.Integrity(730, new DateOnly(2026, 9, 1), new DateOnly(2026, 9, 7))</code></example>
    public DocList<FingerprintRow> Integrity(long id, object? from, object? to)
    {
        return Stamp(DocList<FingerprintRow>.Of(Json("Integrity", One("id", Checks.AppId(id, "id")), Checks.Window(from, to), null), node => new FingerprintRow(node)));
    }

    /// <summary>Fingerprints for one player count. Newest first, at most 100.</summary>
    /// <example><code>db.IntegrityForPlayers(730, 1000)</code></example>
    public DocList<FingerprintRow> IntegrityForPlayers(long id, long players)
    {
        return Stamp(DocList<FingerprintRow>.Of(Json(
            "IntegrityForPlayers",
            Pair("id", Checks.AppId(id, "id"), "players", Checks.AppId(players, "players")),
            null,
            null), node => new FingerprintRow(node)));
    }

    /// <summary>Check player samples. Pass <see cref="PlayerSample"/> values. At most 100.</summary>
    /// <example><code>db.VerifyIntegrity(new[] { PlayerSample.Fingerprint(fp), PlayerSample.Of(730, 1000, DateTimeOffset.Parse("2023-11-14T22:13:20Z")) })</code></example>
    public PlayerVerifyResponse VerifyIntegrity(IReadOnlyList<PlayerSample> items)
    {
        return Stamp(new PlayerVerifyResponse(Json("VerifyIntegrity", null, null, new Dictionary<string, object> { ["items"] = Checks.PlayerItems(items) })));
    }

    /// <summary>Check build fingerprints. Pass <see cref="BuildSample"/> values. At most 100.</summary>
    /// <example><code>db.VerifyBuilds(new[] { BuildSample.Fingerprint(fp), BuildSample.Of(730, 731, "public", 1, fp, DateTimeOffset.Parse("2023-11-14T22:13:20Z")) })</code></example>
    public BuildVerifyResponse VerifyBuilds(IReadOnlyList<BuildSample> items)
    {
        return Stamp(new BuildVerifyResponse(Json("VerifyBuilds", null, null, new Dictionary<string, object> { ["items"] = Checks.BuildItems(items) })));
    }

    /// <summary>CSV of fingerprints for the player series this API returns.</summary>
    /// <example><code>db.FingerprintsCsv(730, new DateOnly(2026, 9, 1), new DateOnly(2026, 9, 7))</code></example>
    public string FingerprintsCsv(long id, object? from, object? to)
    {
        return Text("FingerprintsCsv", One("id", Checks.AppId(id, "id")), Checks.Window(from, to));
    }

    /// <summary>CSV of fingerprints for the build history this API returns.</summary>
    /// <example><code>db.BuildFingerprintsCsv(730, new DateOnly(2026, 9, 1), new DateOnly(2026, 9, 7))</code></example>
    public string BuildFingerprintsCsv(long id, object? from, object? to)
    {
        return Text("BuildFingerprintsCsv", One("id", Checks.AppId(id, "id")), Checks.Window(from, to));
    }

    private JsonNode Json(string name, Dictionary<string, object?>? path, IReadOnlyDictionary<string, object?>? query, object? body)
    {
        var spec = Operations.Get(name);
        var rendered = Checks.FillPath(spec.Path, path);
        return FinishJson(Call(name, path, query, body, spec.Csv), rendered);
    }

    private JsonNode FinishJson(Wire.Response response, string path)
    {
        if (response.Status == 202) throw Wire.Busy(response.Status, response.Text, path);
        if (response.Status < 200 || response.Status >= 300)
            throw Wire.HttpError(response.Status, response.Text, path);
        Remember(response.Headers);
        return Wire.Parse(response.Text, response.Status, path);
    }

    private string Text(string name, Dictionary<string, object?>? path, IReadOnlyDictionary<string, object?>? query)
    {
        var spec = Operations.Get(name);
        var rendered = Checks.FillPath(spec.Path, path);
        var response = Call(name, path, query, null, true);
        if (response.Status == 202) throw Wire.Busy(response.Status, response.Text, rendered);
        if (response.Status < 200 || response.Status >= 300)
            throw Wire.HttpError(response.Status, response.Text, rendered);
        Remember(response.Headers);
        return response.Text;
    }

    private void Remember(IReadOnlyDictionary<string, string>? headers)
    {
        Sha = Checks.ContentSha(headers);
    }

    private T Stamp<T>(T doc) where T : JsonDoc
    {
        doc.Sha = Sha;
        return doc;
    }

    private DocList<T> Stamp<T>(DocList<T> list) where T : JsonDoc
    {
        list.Sha = Sha;
        return list;
    }

    private StudioResult Stamp(StudioResult result)
    {
        result.Sha = Sha;
        return result;
    }

    private Wire.Response Call(
        string name,
        Dictionary<string, object?>? path,
        IReadOnlyDictionary<string, object?>? query,
        object? body,
        bool csv)
    {
        var spec = Operations.Get(name);
        var rendered = Checks.FillPath(spec.Path, path);
        gate.Begin(name);
        var response = Request(spec.Method, rendered, query, body, csv);
        if (response.Status == 202 && follow)
        {
            var ticket = Wire.ReadTicket(response.Text);
            if (ticket.Ticket.Length == 0) throw Wire.Busy(response.Status, response.Text, rendered);
            gate.Wait(ticket.Ticket, ticket.Poll);
            return Poll(ticket.Ticket);
        }
        if (response.Status == 202)
        {
            var ticket = Wire.ReadTicket(response.Text);
            if (ticket.Ticket.Length > 0) gate.Hand(ticket.Ticket, ticket.Poll);
        }
        return response;
    }

    private Wire.Response Poll(string ticket)
    {
        var path = "/api/v1/coalesce/" + Checks.Ticket(ticket);
        Wire.Response? last = null;
        try
        {
            for (var attempt = 1; attempt <= attempts; attempt++)
            {
                if (attempt > 1) Pause(path);
                gate.Polled();
                var response = Request("GET", path, null, null, false);
                last = response;
                if (response.Status == 202 || Wire.Pending(response.Status, response.Text)) continue;
                if (response.Status < 200 || response.Status >= 300)
                {
                    gate.Open();
                    throw Wire.HttpError(response.Status, response.Text, path);
                }
                gate.Ready();
                return response;
            }
            gate.Open();
            throw Wire.Busy(last!.Status, last.Text, path);
        }
        catch (Exception)
        {
            if (gate.Ticket().State == TicketState.Waiting) gate.Open();
            throw;
        }
    }

    private void Pause(string path)
    {
        try
        {
            gate.Sleep(intervalMs);
        }
        catch (Exception)
        {
            throw new LudoDbException("interrupted", 0, "interrupted", path, null);
        }
    }

    private void Acquire(string path, IReadOnlyDictionary<string, object?>? query)
    {
        try
        {
            gate.Before(path, query);
        }
        catch (LudoDbException)
        {
            throw;
        }
        catch (Exception)
        {
            throw new LudoDbException("interrupted", 0, "interrupted", path, null);
        }
    }

    private Wire.Response Request(
        string method,
        string path,
        IReadOnlyDictionary<string, object?>? query,
        object? body,
        bool csv)
    {
        Acquire(path, query);
        var headers = new Dictionary<string, string> { ["accept"] = csv ? "text/csv, application/json" : "application/json" };
        if (userAgent != null) headers["user-agent"] = userAgent;
        string? payload = null;
        if (body != null)
        {
            headers["content-type"] = "application/json";
            payload = Wire.Write(body);
        }
        var url = BaseUrl + path + Checks.Query(query);
        try
        {
            var response = transport.Send(method, url, headers, payload);
            gate.After(response.Status);
            return response;
        }
        catch (Exception ex)
        {
            var message = string.IsNullOrWhiteSpace(ex.Message) ? "request failed" : ex.Message;
            throw new LudoDbException(message, 0, "transport", path, null, ex);
        }
    }

    private static string Clean(string userAgent)
    {
        var trimmed = userAgent.Trim();
        if (trimmed.Length == 0) throw new LudoDbValidationException("userAgent is empty");
        return trimmed;
    }

    private static string Nullable(string? value)
    {
        return value ?? "";
    }

    private static Dictionary<string, object?> One(string key, object? value)
    {
        return new Dictionary<string, object?> { [key] = value };
    }

    private static Dictionary<string, object?> Pair(string key, object? value, string key2, object? value2)
    {
        return new Dictionary<string, object?> { [key] = value, [key2] = value2 };
    }

    private static Dictionary<string, object?> Triple(
        string key,
        object? value,
        string key2,
        object? value2,
        string key3,
        object? value3)
    {
        var map = Pair(key, value, key2, value2);
        map[key3] = value3;
        return map;
    }
}
