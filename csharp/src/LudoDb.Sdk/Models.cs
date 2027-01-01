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

#pragma warning disable CS1591

namespace LudoDb.Sdk;

/// <summary>Response fields published on the LudoDB API page. Field and Missed read any other key.</summary>
public sealed class SteamFlag : JsonDoc
{
    public SteamFlag(JsonNode? raw) : base(raw, "exhausted") { }

    public bool? Exhausted => JsonValues.Bool(Node, "exhausted");
}

public sealed class CatalogCounts : JsonDoc
{
    public CatalogCounts(JsonNode? raw) : base(raw, "titles", "limit", "priced") { }

    public long? Titles => JsonValues.Lng(Node, "titles");

    public long? Limit => JsonValues.Lng(Node, "limit");

    public long? Priced => JsonValues.Lng(Node, "priced");
}

public sealed class PulseCard : JsonDoc
{
    public PulseCard(JsonNode? raw) : base(raw, "appid", "name", "currentPlayers") { }

    public long? Appid => JsonValues.Lng(Node, "appid");

    public string? Name => JsonValues.Text(Node, "name");

    public long? CurrentPlayers => JsonValues.Lng(Node, "currentPlayers");
}

public sealed class SeriesPoint : JsonDoc
{
    public SeriesPoint(JsonNode? raw) : base(raw, "t", "v") { }

    public long? T => JsonValues.Lng(Node, "t");

    public long? V => JsonValues.Lng(Node, "v");
}

public sealed class LookupRow : JsonDoc
{
    public LookupRow(JsonNode? raw) : base(raw, "appid", "name", "headerImage", "hits", "firstAt", "lastAt", "hours", "peakHourHits") { }

    public long? Appid => JsonValues.Lng(Node, "appid");

    public string? Name => JsonValues.Text(Node, "name");

    public string? HeaderImage => JsonValues.Text(Node, "headerImage");

    public long? Hits => JsonValues.Lng(Node, "hits");

    public string? FirstAt => JsonValues.Text(Node, "firstAt");

    public string? LastAt => JsonValues.Text(Node, "lastAt");

    public long? Hours => JsonValues.Lng(Node, "hours");

    public long? PeakHourHits => JsonValues.Lng(Node, "peakHourHits");
}

public sealed class MoverRow : JsonDoc
{
    public MoverRow(JsonNode? raw) : base(raw, "appid", "name", "headerImage", "currentPlayers", "expected", "residualPct", "delta24h", "steamDeck", "mature", "reviewPositive", "reviewNegative", "reviewDelta") { }

    public long? Appid => JsonValues.Lng(Node, "appid");

    public string? Name => JsonValues.Text(Node, "name");

    public string? HeaderImage => JsonValues.Text(Node, "headerImage");

    public long? CurrentPlayers => JsonValues.Lng(Node, "currentPlayers");

    public long? Expected => JsonValues.Lng(Node, "expected");

    public double? ResidualPct => JsonValues.Dbl(Node, "residualPct");

    public long? Delta24h => JsonValues.Lng(Node, "delta24h");

    public string? SteamDeck => JsonValues.Text(Node, "steamDeck");

    public bool? Mature => JsonValues.Bool(Node, "mature");

    public long? ReviewPositive => JsonValues.Lng(Node, "reviewPositive");

    public long? ReviewNegative => JsonValues.Lng(Node, "reviewNegative");

    public long? ReviewDelta => JsonValues.Lng(Node, "reviewDelta");
}

public sealed class NewReleaseRow : JsonDoc
{
    public NewReleaseRow(JsonNode? raw) : base(raw, "appid", "name", "releaseDate", "currentPlayers") { }

    public long? Appid => JsonValues.Lng(Node, "appid");

    public string? Name => JsonValues.Text(Node, "name");

    public string? ReleaseDate => JsonValues.Text(Node, "releaseDate");

    public long? CurrentPlayers => JsonValues.Lng(Node, "currentPlayers");
}

public sealed class ChartDealRow : JsonDoc
{
    public ChartDealRow(JsonNode? raw) : base(raw, "appid", "name", "priceCents", "priceInitialCents") { }

    public long? Appid => JsonValues.Lng(Node, "appid");

    public string? Name => JsonValues.Text(Node, "name");

    public long? PriceCents => JsonValues.Lng(Node, "priceCents");

    public long? PriceInitialCents => JsonValues.Lng(Node, "priceInitialCents");
}

public sealed class UpcomingRow : JsonDoc
{
    public UpcomingRow(JsonNode? raw) : base(raw, "appid", "name", "comingSoon", "releaseDate") { }

    public long? Appid => JsonValues.Lng(Node, "appid");

    public string? Name => JsonValues.Text(Node, "name");

    public bool? ComingSoon => JsonValues.Bool(Node, "comingSoon");

    public string? ReleaseDate => JsonValues.Text(Node, "releaseDate");
}

public sealed class TrackedTitle : JsonDoc
{
    public TrackedTitle(JsonNode? raw) : base(raw, "appid", "name", "currentPlayers") { }

    public long? Appid => JsonValues.Lng(Node, "appid");

    public string? Name => JsonValues.Text(Node, "name");

    public long? CurrentPlayers => JsonValues.Lng(Node, "currentPlayers");
}

public sealed class TagSegment : JsonDoc
{
    public TagSegment(JsonNode? raw) : base(raw, "name", "titles", "share") { }

    public string? Name => JsonValues.Text(Node, "name");

    public long? Titles => JsonValues.Lng(Node, "titles");

    public double? Share => JsonValues.Dbl(Node, "share");
}

public sealed class TagRollup : JsonDoc
{
    public TagRollup(JsonNode? raw) : base(raw, "name", "titles", "share", "rest", "segments") { }

    public string? Name => JsonValues.Text(Node, "name");

    public long? Titles => JsonValues.Lng(Node, "titles");

    public double? Share => JsonValues.Dbl(Node, "share");

    public long? Rest => JsonValues.Lng(Node, "rest");

    public IReadOnlyList<TagSegment> Segments => JsonValues.Objects(Node, "segments", node => new TagSegment(node));
}

public sealed class HeatmapDay : JsonDoc
{
    public HeatmapDay(JsonNode? raw) : base(raw, "date", "mean", "peak") { }

    public string? Date => JsonValues.Text(Node, "date");

    public long? Mean => JsonValues.Lng(Node, "mean");

    public long? Peak => JsonValues.Lng(Node, "peak");
}

public sealed class SaleEvent : JsonDoc
{
    public SaleEvent(JsonNode? raw) : base(raw, "name", "kind", "starts", "ends", "source") { }

    public string? Name => JsonValues.Text(Node, "name");

    public string? Kind => JsonValues.Text(Node, "kind");

    public string? Starts => JsonValues.Text(Node, "starts");

    public string? Ends => JsonValues.Text(Node, "ends");

    public string? Source => JsonValues.Text(Node, "source");
}

public sealed class Deal : JsonDoc
{
    public Deal(JsonNode? raw) : base(raw, "appid", "name", "cc", "currency", "cents", "initialCents", "discount") { }

    public long? Appid => JsonValues.Lng(Node, "appid");

    public string? Name => JsonValues.Text(Node, "name");

    public string? Cc => JsonValues.Text(Node, "cc");

    public string? Currency => JsonValues.Text(Node, "currency");

    public long? Cents => JsonValues.Lng(Node, "cents");

    public long? InitialCents => JsonValues.Lng(Node, "initialCents");

    public long? Discount => JsonValues.Lng(Node, "discount");
}

public sealed class UpdateRow : JsonDoc
{
    public UpdateRow(JsonNode? raw) : base(raw, "appid", "name", "buildId", "branch", "at") { }

    public long? Appid => JsonValues.Lng(Node, "appid");

    public string? Name => JsonValues.Text(Node, "name");

    public long? BuildId => JsonValues.Lng(Node, "buildId");

    public string? Branch => JsonValues.Text(Node, "branch");

    public string? At => JsonValues.Text(Node, "at");
}

public sealed class Ingest : JsonDoc
{
    public Ingest(JsonNode? raw) : base(raw, "kind", "count", "fingerprint", "note", "at") { }

    public string? Kind => JsonValues.Text(Node, "kind");

    public long? Count => JsonValues.Lng(Node, "count");

    public string? Fingerprint => JsonValues.Text(Node, "fingerprint");

    public string? Note => JsonValues.Text(Node, "note");

    public string? At => JsonValues.Text(Node, "at");
}

public sealed class PlayerSnapshot : JsonDoc
{
    public PlayerSnapshot(JsonNode? raw) : base(raw, "appid", "current", "sampledAt") { }

    public long? Appid => JsonValues.Lng(Node, "appid");

    public long? Current => JsonValues.Lng(Node, "current");

    public string? SampledAt => JsonValues.Text(Node, "sampledAt");
}

public sealed class GapFill : JsonDoc
{
    public GapFill(JsonNode? raw) : base(raw, "active", "since", "series") { }

    public bool? Active => JsonValues.Bool(Node, "active");

    public string? Since => JsonValues.Text(Node, "since");

    public IReadOnlyList<SeriesPoint> Series => JsonValues.Objects(Node, "series", node => new SeriesPoint(node));
}

public sealed class ForecastPeak : JsonDoc
{
    public ForecastPeak(JsonNode? raw) : base(raw, "t", "v") { }

    public long? T => JsonValues.Lng(Node, "t");

    public long? V => JsonValues.Lng(Node, "v");
}

public sealed class ForecastModel : JsonDoc
{
    public ForecastModel(JsonNode? raw) : base(raw, "now", "daily", "sigma", "mapePct", "season", "trajectory", "kind") { }

    public long? Now => JsonValues.Lng(Node, "now");

    public long? Daily => JsonValues.Lng(Node, "daily");

    public long? Sigma => JsonValues.Lng(Node, "sigma");

    public double? MapePct => JsonValues.Dbl(Node, "mapePct");

    public string? Season => JsonValues.Text(Node, "season");

    public string? Trajectory => JsonValues.Text(Node, "trajectory");

    public string? Kind => JsonValues.Text(Node, "kind");
}

public sealed class ForecastLines : JsonDoc
{
    public ForecastLines(JsonNode? raw) : base(raw, "fit", "low", "likely", "high", "tags") { }

    public IReadOnlyList<SeriesPoint> Fit => JsonValues.Objects(Node, "fit", node => new SeriesPoint(node));

    public IReadOnlyList<SeriesPoint> Low => JsonValues.Objects(Node, "low", node => new SeriesPoint(node));

    public IReadOnlyList<SeriesPoint> Likely => JsonValues.Objects(Node, "likely", node => new SeriesPoint(node));

    public IReadOnlyList<SeriesPoint> High => JsonValues.Objects(Node, "high", node => new SeriesPoint(node));

    public IReadOnlyList<SeriesPoint> Tags => JsonValues.Objects(Node, "tags", node => new SeriesPoint(node));
}

public sealed class ReviewBucket : JsonDoc
{
    public ReviewBucket(JsonNode? raw) : base(raw, "desc", "total", "positive", "negative") { }

    public string? Desc => JsonValues.Text(Node, "desc");

    public long? Total => JsonValues.Lng(Node, "total");

    public long? Positive => JsonValues.Lng(Node, "positive");

    public long? Negative => JsonValues.Lng(Node, "negative");
}

public sealed class RegionalPrice : JsonDoc
{
    public RegionalPrice(JsonNode? raw) : base(raw, "cc", "currency", "cents", "initialCents", "discount", "sampledAt") { }

    public string? Cc => JsonValues.Text(Node, "cc");

    public string? Currency => JsonValues.Text(Node, "currency");

    public long? Cents => JsonValues.Lng(Node, "cents");

    public long? InitialCents => JsonValues.Lng(Node, "initialCents");

    public long? Discount => JsonValues.Lng(Node, "discount");

    public string? SampledAt => JsonValues.Text(Node, "sampledAt");
}

public sealed class BuildRow : JsonDoc
{
    public BuildRow(JsonNode? raw) : base(raw, "buildId", "branch", "description", "timeUpdated", "depot", "manifest", "epochSecond", "fingerprint") { }

    public long? BuildId => JsonValues.Lng(Node, "buildId");

    public string? Branch => JsonValues.Text(Node, "branch");

    public string? Description => JsonValues.Text(Node, "description");

    public string? TimeUpdated => JsonValues.Text(Node, "timeUpdated");

    public long? Depot => JsonValues.Lng(Node, "depot");

    public string? Manifest => JsonValues.Text(Node, "manifest");

    public long? EpochSecond => JsonValues.Lng(Node, "epochSecond");

    public string? Fingerprint => JsonValues.Text(Node, "fingerprint");
}

public sealed class NewsItem : JsonDoc
{
    public NewsItem(JsonNode? raw) : base(raw, "gid", "title", "url", "at", "feed") { }

    public string? Gid => JsonValues.Text(Node, "gid");

    public string? Title => JsonValues.Text(Node, "title");

    public string? Url => JsonValues.Text(Node, "url");

    public string? At => JsonValues.Text(Node, "at");

    public string? Feed => JsonValues.Text(Node, "feed");
}

public sealed class RegionSku : JsonDoc
{
    public RegionSku(JsonNode? raw) : base(raw, "cc", "available", "reason") { }

    public string? Cc => JsonValues.Text(Node, "cc");

    public bool? Available => JsonValues.Bool(Node, "available");

    public string? Reason => JsonValues.Text(Node, "reason");
}

public sealed class FingerprintRow : JsonDoc
{
    public FingerprintRow(JsonNode? raw) : base(raw, "fingerprint", "appid", "players", "epochSecond", "at", "note") { }

    public string? Fingerprint => JsonValues.Text(Node, "fingerprint");

    public long? Appid => JsonValues.Lng(Node, "appid");

    public long? Players => JsonValues.Lng(Node, "players");

    public long? EpochSecond => JsonValues.Lng(Node, "epochSecond");

    public string? At => JsonValues.Text(Node, "at");

    public string? Note => JsonValues.Text(Node, "note");
}

public sealed class PlayerVerifyResult : JsonDoc
{
    public PlayerVerifyResult(JsonNode? raw) : base(raw, "valid", "fingerprint", "appid", "players", "epochSecond", "at", "note") { }

    public bool? Valid => JsonValues.Bool(Node, "valid");

    public string? Fingerprint => JsonValues.Text(Node, "fingerprint");

    public long? Appid => JsonValues.Lng(Node, "appid");

    public long? Players => JsonValues.Lng(Node, "players");

    public long? EpochSecond => JsonValues.Lng(Node, "epochSecond");

    public string? At => JsonValues.Text(Node, "at");

    public string? Note => JsonValues.Text(Node, "note");
}

public sealed class BuildVerifyResult : JsonDoc
{
    public BuildVerifyResult(JsonNode? raw) : base(raw, "valid", "fingerprint", "appid", "depot", "branch", "buildId", "manifest", "epochSecond", "at", "note") { }

    public bool? Valid => JsonValues.Bool(Node, "valid");

    public string? Fingerprint => JsonValues.Text(Node, "fingerprint");

    public long? Appid => JsonValues.Lng(Node, "appid");

    public long? Depot => JsonValues.Lng(Node, "depot");

    public string? Branch => JsonValues.Text(Node, "branch");

    public long? BuildId => JsonValues.Lng(Node, "buildId");

    public string? Manifest => JsonValues.Text(Node, "manifest");

    public long? EpochSecond => JsonValues.Lng(Node, "epochSecond");

    public string? At => JsonValues.Text(Node, "at");

    public string? Note => JsonValues.Text(Node, "note");
}

public sealed class AppCard : JsonDoc
{
    public AppCard(JsonNode? raw) : base(raw, "appid", "name", "type", "headerImage", "developers", "publishers", "free", "mature", "requiredAge", "tags", "currentPlayers", "peakAll", "peak24h", "delta24h", "reviewPositive", "reviewNegative", "releaseDate", "comingSoon", "shortDescription", "usCents", "usInitialCents", "usLowCents", "steamDeck", "steamAi", "dlc", "editions") { }

    public long? Appid => JsonValues.Lng(Node, "appid");

    public string? Name => JsonValues.Text(Node, "name");

    public string? Type => JsonValues.Text(Node, "type");

    public string? HeaderImage => JsonValues.Text(Node, "headerImage");

    public string? Developers => JsonValues.Text(Node, "developers");

    public string? Publishers => JsonValues.Text(Node, "publishers");

    public bool? Free => JsonValues.Bool(Node, "free");

    public bool? Mature => JsonValues.Bool(Node, "mature");

    public long? RequiredAge => JsonValues.Lng(Node, "requiredAge");

    public IReadOnlyList<string> Tags => JsonValues.Strings(Node, "tags");

    public long? CurrentPlayers => JsonValues.Lng(Node, "currentPlayers");

    public long? PeakAll => JsonValues.Lng(Node, "peakAll");

    public long? Peak24h => JsonValues.Lng(Node, "peak24h");

    public long? Delta24h => JsonValues.Lng(Node, "delta24h");

    public long? ReviewPositive => JsonValues.Lng(Node, "reviewPositive");

    public long? ReviewNegative => JsonValues.Lng(Node, "reviewNegative");

    public string? ReleaseDate => JsonValues.Text(Node, "releaseDate");

    public bool? ComingSoon => JsonValues.Bool(Node, "comingSoon");

    public string? ShortDescription => JsonValues.Text(Node, "shortDescription");

    public long? UsCents => JsonValues.Lng(Node, "usCents");

    public long? UsInitialCents => JsonValues.Lng(Node, "usInitialCents");

    public long? UsLowCents => JsonValues.Lng(Node, "usLowCents");

    public string? SteamDeck => JsonValues.Text(Node, "steamDeck");

    public bool? SteamAi => JsonValues.Bool(Node, "steamAi");

    public IReadOnlyList<JsonNode> Dlc => JsonValues.Unknown(Node, "dlc");

    public IReadOnlyList<JsonNode> Editions => JsonValues.Unknown(Node, "editions");
}

public sealed class Health : JsonDoc
{
    public Health(JsonNode? raw) : base(raw, "ok", "name", "operator", "operatorUrl", "steam", "slow", "catalog", "notices") { }

    public bool? Ok => JsonValues.Bool(Node, "ok");

    public string? Name => JsonValues.Text(Node, "name");

    public string? Operator => JsonValues.Text(Node, "operator");

    public string? OperatorUrl => JsonValues.Text(Node, "operatorUrl");

    public SteamFlag? Steam => JsonValues.Obj(Node, "steam", node => new SteamFlag(node));

    public bool? Slow => JsonValues.Bool(Node, "slow");

    public CatalogCounts? Catalog => JsonValues.Obj(Node, "catalog", node => new CatalogCounts(node));

    public IReadOnlyList<JsonNode> Notices => JsonValues.Unknown(Node, "notices");
}

public sealed class Pulse : JsonDoc
{
    public Pulse(JsonNode? raw) : base(raw, "comingSoon", "updated", "mostPlayed", "topRated", "deals", "gems", "moving", "week") { }

    public IReadOnlyList<PulseCard> ComingSoon => JsonValues.Objects(Node, "comingSoon", node => new PulseCard(node));

    public IReadOnlyList<PulseCard> Updated => JsonValues.Objects(Node, "updated", node => new PulseCard(node));

    public IReadOnlyList<PulseCard> MostPlayed => JsonValues.Objects(Node, "mostPlayed", node => new PulseCard(node));

    public IReadOnlyList<PulseCard> TopRated => JsonValues.Objects(Node, "topRated", node => new PulseCard(node));

    public IReadOnlyList<PulseCard> Deals => JsonValues.Objects(Node, "deals", node => new PulseCard(node));

    public IReadOnlyList<PulseCard> Gems => JsonValues.Objects(Node, "gems", node => new PulseCard(node));

    public IReadOnlyList<PulseCard> Moving => JsonValues.Objects(Node, "moving", node => new PulseCard(node));

    public IReadOnlyList<PulseCard> Week => JsonValues.Objects(Node, "week", node => new PulseCard(node));
}

public sealed class CatalogCcu : JsonDoc
{
    public CatalogCcu(JsonNode? raw) : base(raw, "current", "sampledAt", "series") { }

    public long? Current => JsonValues.Lng(Node, "current");

    public string? SampledAt => JsonValues.Text(Node, "sampledAt");

    public IReadOnlyList<SeriesPoint> Series => JsonValues.Objects(Node, "series", node => new SeriesPoint(node));
}

public sealed class TrackedChart : JsonDoc
{
    public TrackedChart(JsonNode? raw) : base(raw, "counts", "titles") { }

    public IReadOnlyList<long> Counts => JsonValues.Longs(Node, "counts");

    public IReadOnlyList<TrackedTitle> Titles => JsonValues.Objects(Node, "titles", node => new TrackedTitle(node));
}

public sealed class TagChart : JsonDoc
{
    public TagChart(JsonNode? raw) : base(raw, "titles", "tags") { }

    public long? Titles => JsonValues.Lng(Node, "titles");

    public IReadOnlyList<TagRollup> Tags => JsonValues.Objects(Node, "tags", node => new TagRollup(node));
}

public sealed class Heatmap : JsonDoc
{
    public Heatmap(JsonNode? raw) : base(raw, "label", "titles", "from", "to", "days") { }

    public string? Label => JsonValues.Text(Node, "label");

    public long? Titles => JsonValues.Lng(Node, "titles");

    public string? From => JsonValues.Text(Node, "from");

    public string? To => JsonValues.Text(Node, "to");

    public IReadOnlyList<HeatmapDay> Days => JsonValues.Objects(Node, "days", node => new HeatmapDay(node));
}

public sealed class Policy : JsonDoc
{
    public Policy(JsonNode? raw) : base(raw, "statement", "chartsEdited", "publisherOptOut", "operator", "operatorUrl", "recentIngests") { }

    public string? Statement => JsonValues.Text(Node, "statement");

    public bool? ChartsEdited => JsonValues.Bool(Node, "chartsEdited");

    public bool? PublisherOptOut => JsonValues.Bool(Node, "publisherOptOut");

    public string? Operator => JsonValues.Text(Node, "operator");

    public string? OperatorUrl => JsonValues.Text(Node, "operatorUrl");

    public IReadOnlyList<Ingest> RecentIngests => JsonValues.Objects(Node, "recentIngests", node => new Ingest(node));
}

public sealed class PlayerSeries : JsonDoc
{
    public PlayerSeries(JsonNode? raw) : base(raw, "appid", "current", "peak24h", "peakAll", "intervalMs", "sampledAt", "steam", "gapFill", "onLadder", "rank", "ladderMs", "series") { }

    public long? Appid => JsonValues.Lng(Node, "appid");

    public long? Current => JsonValues.Lng(Node, "current");

    public long? Peak24h => JsonValues.Lng(Node, "peak24h");

    public long? PeakAll => JsonValues.Lng(Node, "peakAll");

    public long? IntervalMs => JsonValues.Lng(Node, "intervalMs");

    public string? SampledAt => JsonValues.Text(Node, "sampledAt");

    public SteamFlag? Steam => JsonValues.Obj(Node, "steam", node => new SteamFlag(node));

    public GapFill? GapFill => JsonValues.Obj(Node, "gapFill", node => new GapFill(node));

    public bool? OnLadder => JsonValues.Bool(Node, "onLadder");

    public long? Rank => JsonValues.Lng(Node, "rank");

    public long? LadderMs => JsonValues.Lng(Node, "ladderMs");

    public IReadOnlyList<SeriesPoint> Series => JsonValues.Objects(Node, "series", node => new SeriesPoint(node));
}

public sealed class AppRank : JsonDoc
{
    public AppRank(JsonNode? raw) : base(raw, "appid", "rank", "onLadder", "ladderMs", "band") { }

    public long? Appid => JsonValues.Lng(Node, "appid");

    public long? Rank => JsonValues.Lng(Node, "rank");

    public bool? OnLadder => JsonValues.Bool(Node, "onLadder");

    public long? LadderMs => JsonValues.Lng(Node, "ladderMs");

    public string? Band => JsonValues.Text(Node, "band");
}

public sealed class Forecast : JsonDoc
{
    public Forecast(JsonNode? raw) : base(raw, "ok", "horizonHours", "lines", "mapePct", "missPct", "trajectory", "peak", "model") { }

    public bool? Ok => JsonValues.Bool(Node, "ok");

    public long? HorizonHours => JsonValues.Lng(Node, "horizonHours");

    public ForecastLines? Lines => JsonValues.Obj(Node, "lines", node => new ForecastLines(node));

    public double? MapePct => JsonValues.Dbl(Node, "mapePct");

    public double? MissPct => JsonValues.Dbl(Node, "missPct");

    public string? Trajectory => JsonValues.Text(Node, "trajectory");

    public ForecastPeak? Peak => JsonValues.Obj(Node, "peak", node => new ForecastPeak(node));

    public ForecastModel? Model => JsonValues.Obj(Node, "model", node => new ForecastModel(node));
}

public sealed class PriceHistory : JsonDoc
{
    public PriceHistory(JsonNode? raw) : base(raw, "appid", "cc", "lowCents", "lowAt", "series") { }

    public long? Appid => JsonValues.Lng(Node, "appid");

    public string? Cc => JsonValues.Text(Node, "cc");

    public long? LowCents => JsonValues.Lng(Node, "lowCents");

    public string? LowAt => JsonValues.Text(Node, "lowAt");

    public IReadOnlyList<SeriesPoint> Series => JsonValues.Objects(Node, "series", node => new SeriesPoint(node));
}

public sealed class Reviews : JsonDoc
{
    public Reviews(JsonNode? raw) : base(raw, "recent", "language", "languageCode", "languageLabel") { }

    public ReviewBucket? Recent => JsonValues.Obj(Node, "recent", node => new ReviewBucket(node));

    public ReviewBucket? Language => JsonValues.Obj(Node, "language", node => new ReviewBucket(node));

    public string? LanguageCode => JsonValues.Text(Node, "languageCode");

    public string? LanguageLabel => JsonValues.Text(Node, "languageLabel");
}

public sealed class CoalescePending : JsonDoc
{
    public CoalescePending(JsonNode? raw) : base(raw, "status", "ticket") { }

    public string? Status => JsonValues.Text(Node, "status");

    public string? Ticket => JsonValues.Text(Node, "ticket");
}

public sealed class PlayerVerifyResponse : JsonDoc
{
    public PlayerVerifyResponse(JsonNode? raw) : base(raw, "results") { }

    public IReadOnlyList<PlayerVerifyResult> Results => JsonValues.Objects(Node, "results", node => new PlayerVerifyResult(node));
}

public sealed class BuildVerifyResponse : JsonDoc
{
    public BuildVerifyResponse(JsonNode? raw) : base(raw, "results") { }

    public IReadOnlyList<BuildVerifyResult> Results => JsonValues.Objects(Node, "results", node => new BuildVerifyResult(node));
}

