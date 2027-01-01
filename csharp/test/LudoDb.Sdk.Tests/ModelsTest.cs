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
using Xunit;

namespace LudoDb.Sdk.Tests;

public class ModelsTest
{
    [Fact]
    public void SteamFlagReadsTheDocumentedFields()
    {
        var doc = new SteamFlag(JsonNode.Parse("{\"exhausted\": true, \"extra\": true}"));
        Assert.Equal(true, doc.Exhausted);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void CatalogCountsReadsTheDocumentedFields()
    {
        var doc = new CatalogCounts(JsonNode.Parse("{\"titles\": 3, \"limit\": 3, \"priced\": 3, \"extra\": true}"));
        Assert.Equal(3L, doc.Titles);
        Assert.Equal(3L, doc.Limit);
        Assert.Equal(3L, doc.Priced);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void PulseCardReadsTheDocumentedFields()
    {
        var doc = new PulseCard(JsonNode.Parse("{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}"));
        Assert.Equal(3L, doc.Appid);
        Assert.Equal("s", doc.Name);
        Assert.Equal(3L, doc.CurrentPlayers);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void SeriesPointReadsTheDocumentedFields()
    {
        var doc = new SeriesPoint(JsonNode.Parse("{\"t\": 3, \"v\": 3, \"extra\": true}"));
        Assert.Equal(3L, doc.T);
        Assert.Equal(3L, doc.V);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void LookupRowReadsTheDocumentedFields()
    {
        var doc = new LookupRow(JsonNode.Parse("{\"appid\": 3, \"name\": \"s\", \"headerImage\": \"s\", \"hits\": 3, \"firstAt\": \"s\", \"lastAt\": \"s\", \"hours\": 3, \"peakHourHits\": 3, \"extra\": true}"));
        Assert.Equal(3L, doc.Appid);
        Assert.Equal("s", doc.Name);
        Assert.Equal("s", doc.HeaderImage);
        Assert.Equal(3L, doc.Hits);
        Assert.Equal("s", doc.FirstAt);
        Assert.Equal("s", doc.LastAt);
        Assert.Equal(3L, doc.Hours);
        Assert.Equal(3L, doc.PeakHourHits);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void MoverRowReadsTheDocumentedFields()
    {
        var doc = new MoverRow(JsonNode.Parse("{\"appid\": 3, \"name\": \"s\", \"headerImage\": \"s\", \"currentPlayers\": 3, \"expected\": 3, \"residualPct\": 1.5, \"delta24h\": 3, \"steamDeck\": \"s\", \"mature\": true, \"reviewPositive\": 3, \"reviewNegative\": 3, \"reviewDelta\": 3, \"extra\": true}"));
        Assert.Equal(3L, doc.Appid);
        Assert.Equal("s", doc.Name);
        Assert.Equal("s", doc.HeaderImage);
        Assert.Equal(3L, doc.CurrentPlayers);
        Assert.Equal(3L, doc.Expected);
        Assert.Equal(1.5, doc.ResidualPct);
        Assert.Equal(3L, doc.Delta24h);
        Assert.Equal("s", doc.SteamDeck);
        Assert.Equal(true, doc.Mature);
        Assert.Equal(3L, doc.ReviewPositive);
        Assert.Equal(3L, doc.ReviewNegative);
        Assert.Equal(3L, doc.ReviewDelta);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void NewReleaseRowReadsTheDocumentedFields()
    {
        var doc = new NewReleaseRow(JsonNode.Parse("{\"appid\": 3, \"name\": \"s\", \"releaseDate\": \"s\", \"currentPlayers\": 3, \"extra\": true}"));
        Assert.Equal(3L, doc.Appid);
        Assert.Equal("s", doc.Name);
        Assert.Equal("s", doc.ReleaseDate);
        Assert.Equal(3L, doc.CurrentPlayers);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void ChartDealRowReadsTheDocumentedFields()
    {
        var doc = new ChartDealRow(JsonNode.Parse("{\"appid\": 3, \"name\": \"s\", \"priceCents\": 3, \"priceInitialCents\": 3, \"extra\": true}"));
        Assert.Equal(3L, doc.Appid);
        Assert.Equal("s", doc.Name);
        Assert.Equal(3L, doc.PriceCents);
        Assert.Equal(3L, doc.PriceInitialCents);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void UpcomingRowReadsTheDocumentedFields()
    {
        var doc = new UpcomingRow(JsonNode.Parse("{\"appid\": 3, \"name\": \"s\", \"comingSoon\": true, \"releaseDate\": \"s\", \"extra\": true}"));
        Assert.Equal(3L, doc.Appid);
        Assert.Equal("s", doc.Name);
        Assert.Equal(true, doc.ComingSoon);
        Assert.Equal("s", doc.ReleaseDate);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void TrackedTitleReadsTheDocumentedFields()
    {
        var doc = new TrackedTitle(JsonNode.Parse("{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}"));
        Assert.Equal(3L, doc.Appid);
        Assert.Equal("s", doc.Name);
        Assert.Equal(3L, doc.CurrentPlayers);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void TagSegmentReadsTheDocumentedFields()
    {
        var doc = new TagSegment(JsonNode.Parse("{\"name\": \"s\", \"titles\": 3, \"share\": 1.5, \"extra\": true}"));
        Assert.Equal("s", doc.Name);
        Assert.Equal(3L, doc.Titles);
        Assert.Equal(1.5, doc.Share);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void TagRollupReadsTheDocumentedFields()
    {
        var doc = new TagRollup(JsonNode.Parse("{\"name\": \"s\", \"titles\": 3, \"share\": 1.5, \"rest\": 3, \"segments\": [{\"name\": \"s\", \"titles\": 3, \"share\": 1.5, \"extra\": true}], \"extra\": true}"));
        Assert.Equal("s", doc.Name);
        Assert.Equal(3L, doc.Titles);
        Assert.Equal(1.5, doc.Share);
        Assert.Equal(3L, doc.Rest);
        Assert.Single(doc.Segments);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void HeatmapDayReadsTheDocumentedFields()
    {
        var doc = new HeatmapDay(JsonNode.Parse("{\"date\": \"s\", \"mean\": 3, \"peak\": 3, \"extra\": true}"));
        Assert.Equal("s", doc.Date);
        Assert.Equal(3L, doc.Mean);
        Assert.Equal(3L, doc.Peak);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void SaleEventReadsTheDocumentedFields()
    {
        var doc = new SaleEvent(JsonNode.Parse("{\"name\": \"s\", \"kind\": \"s\", \"starts\": \"s\", \"ends\": \"s\", \"source\": \"s\", \"extra\": true}"));
        Assert.Equal("s", doc.Name);
        Assert.Equal("s", doc.Kind);
        Assert.Equal("s", doc.Starts);
        Assert.Equal("s", doc.Ends);
        Assert.Equal("s", doc.Source);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void DealReadsTheDocumentedFields()
    {
        var doc = new Deal(JsonNode.Parse("{\"appid\": 3, \"name\": \"s\", \"cc\": \"s\", \"currency\": \"s\", \"cents\": 3, \"initialCents\": 3, \"discount\": 3, \"extra\": true}"));
        Assert.Equal(3L, doc.Appid);
        Assert.Equal("s", doc.Name);
        Assert.Equal("s", doc.Cc);
        Assert.Equal("s", doc.Currency);
        Assert.Equal(3L, doc.Cents);
        Assert.Equal(3L, doc.InitialCents);
        Assert.Equal(3L, doc.Discount);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void UpdateRowReadsTheDocumentedFields()
    {
        var doc = new UpdateRow(JsonNode.Parse("{\"appid\": 3, \"name\": \"s\", \"buildId\": 3, \"branch\": \"s\", \"at\": \"s\", \"extra\": true}"));
        Assert.Equal(3L, doc.Appid);
        Assert.Equal("s", doc.Name);
        Assert.Equal(3L, doc.BuildId);
        Assert.Equal("s", doc.Branch);
        Assert.Equal("s", doc.At);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void IngestReadsTheDocumentedFields()
    {
        var doc = new Ingest(JsonNode.Parse("{\"kind\": \"s\", \"count\": 3, \"fingerprint\": \"s\", \"note\": \"s\", \"at\": \"s\", \"extra\": true}"));
        Assert.Equal("s", doc.Kind);
        Assert.Equal(3L, doc.Count);
        Assert.Equal("s", doc.Fingerprint);
        Assert.Equal("s", doc.Note);
        Assert.Equal("s", doc.At);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void PlayerSnapshotReadsTheDocumentedFields()
    {
        var doc = new PlayerSnapshot(JsonNode.Parse("{\"appid\": 3, \"current\": 3, \"sampledAt\": \"s\", \"extra\": true}"));
        Assert.Equal(3L, doc.Appid);
        Assert.Equal(3L, doc.Current);
        Assert.Equal("s", doc.SampledAt);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void GapFillReadsTheDocumentedFields()
    {
        var doc = new GapFill(JsonNode.Parse("{\"active\": true, \"since\": \"s\", \"series\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"extra\": true}"));
        Assert.Equal(true, doc.Active);
        Assert.Equal("s", doc.Since);
        Assert.Single(doc.Series);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void ForecastPeakReadsTheDocumentedFields()
    {
        var doc = new ForecastPeak(JsonNode.Parse("{\"t\": 3, \"v\": 3, \"extra\": true}"));
        Assert.Equal(3L, doc.T);
        Assert.Equal(3L, doc.V);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void ForecastModelReadsTheDocumentedFields()
    {
        var doc = new ForecastModel(JsonNode.Parse("{\"now\": 3, \"daily\": 3, \"sigma\": 3, \"mapePct\": 1.5, \"season\": \"s\", \"trajectory\": \"s\", \"kind\": \"s\", \"extra\": true}"));
        Assert.Equal(3L, doc.Now);
        Assert.Equal(3L, doc.Daily);
        Assert.Equal(3L, doc.Sigma);
        Assert.Equal(1.5, doc.MapePct);
        Assert.Equal("s", doc.Season);
        Assert.Equal("s", doc.Trajectory);
        Assert.Equal("s", doc.Kind);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void ForecastLinesReadsTheDocumentedFields()
    {
        var doc = new ForecastLines(JsonNode.Parse("{\"fit\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"low\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"likely\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"high\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"tags\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"extra\": true}"));
        Assert.Single(doc.Fit);
        Assert.Single(doc.Low);
        Assert.Single(doc.Likely);
        Assert.Single(doc.High);
        Assert.Single(doc.Tags);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void ReviewBucketReadsTheDocumentedFields()
    {
        var doc = new ReviewBucket(JsonNode.Parse("{\"desc\": \"s\", \"total\": 3, \"positive\": 3, \"negative\": 3, \"extra\": true}"));
        Assert.Equal("s", doc.Desc);
        Assert.Equal(3L, doc.Total);
        Assert.Equal(3L, doc.Positive);
        Assert.Equal(3L, doc.Negative);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void RegionalPriceReadsTheDocumentedFields()
    {
        var doc = new RegionalPrice(JsonNode.Parse("{\"cc\": \"s\", \"currency\": \"s\", \"cents\": 3, \"initialCents\": 3, \"discount\": 3, \"sampledAt\": \"s\", \"extra\": true}"));
        Assert.Equal("s", doc.Cc);
        Assert.Equal("s", doc.Currency);
        Assert.Equal(3L, doc.Cents);
        Assert.Equal(3L, doc.InitialCents);
        Assert.Equal(3L, doc.Discount);
        Assert.Equal("s", doc.SampledAt);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void BuildRowReadsTheDocumentedFields()
    {
        var doc = new BuildRow(JsonNode.Parse("{\"buildId\": 3, \"branch\": \"s\", \"description\": \"s\", \"timeUpdated\": \"s\", \"depot\": 3, \"manifest\": \"s\", \"epochSecond\": 3, \"fingerprint\": \"s\", \"extra\": true}"));
        Assert.Equal(3L, doc.BuildId);
        Assert.Equal("s", doc.Branch);
        Assert.Equal("s", doc.Description);
        Assert.Equal("s", doc.TimeUpdated);
        Assert.Equal(3L, doc.Depot);
        Assert.Equal("s", doc.Manifest);
        Assert.Equal(3L, doc.EpochSecond);
        Assert.Equal("s", doc.Fingerprint);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void NewsItemReadsTheDocumentedFields()
    {
        var doc = new NewsItem(JsonNode.Parse("{\"gid\": \"s\", \"title\": \"s\", \"url\": \"s\", \"at\": \"s\", \"feed\": \"s\", \"extra\": true}"));
        Assert.Equal("s", doc.Gid);
        Assert.Equal("s", doc.Title);
        Assert.Equal("s", doc.Url);
        Assert.Equal("s", doc.At);
        Assert.Equal("s", doc.Feed);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void RegionSkuReadsTheDocumentedFields()
    {
        var doc = new RegionSku(JsonNode.Parse("{\"cc\": \"s\", \"available\": true, \"reason\": \"s\", \"extra\": true}"));
        Assert.Equal("s", doc.Cc);
        Assert.Equal(true, doc.Available);
        Assert.Equal("s", doc.Reason);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void FingerprintRowReadsTheDocumentedFields()
    {
        var doc = new FingerprintRow(JsonNode.Parse("{\"fingerprint\": \"s\", \"appid\": 3, \"players\": 3, \"epochSecond\": 3, \"at\": \"s\", \"note\": \"s\", \"extra\": true}"));
        Assert.Equal("s", doc.Fingerprint);
        Assert.Equal(3L, doc.Appid);
        Assert.Equal(3L, doc.Players);
        Assert.Equal(3L, doc.EpochSecond);
        Assert.Equal("s", doc.At);
        Assert.Equal("s", doc.Note);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void PlayerVerifyResultReadsTheDocumentedFields()
    {
        var doc = new PlayerVerifyResult(JsonNode.Parse("{\"valid\": true, \"fingerprint\": \"s\", \"appid\": 3, \"players\": 3, \"epochSecond\": 3, \"at\": \"s\", \"note\": \"s\", \"extra\": true}"));
        Assert.Equal(true, doc.Valid);
        Assert.Equal("s", doc.Fingerprint);
        Assert.Equal(3L, doc.Appid);
        Assert.Equal(3L, doc.Players);
        Assert.Equal(3L, doc.EpochSecond);
        Assert.Equal("s", doc.At);
        Assert.Equal("s", doc.Note);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void BuildVerifyResultReadsTheDocumentedFields()
    {
        var doc = new BuildVerifyResult(JsonNode.Parse("{\"valid\": true, \"fingerprint\": \"s\", \"appid\": 3, \"depot\": 3, \"branch\": \"s\", \"buildId\": 3, \"manifest\": \"s\", \"epochSecond\": 3, \"at\": \"s\", \"note\": \"s\", \"extra\": true}"));
        Assert.Equal(true, doc.Valid);
        Assert.Equal("s", doc.Fingerprint);
        Assert.Equal(3L, doc.Appid);
        Assert.Equal(3L, doc.Depot);
        Assert.Equal("s", doc.Branch);
        Assert.Equal(3L, doc.BuildId);
        Assert.Equal("s", doc.Manifest);
        Assert.Equal(3L, doc.EpochSecond);
        Assert.Equal("s", doc.At);
        Assert.Equal("s", doc.Note);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void AppCardReadsTheDocumentedFields()
    {
        var doc = new AppCard(JsonNode.Parse("{\"appid\": 3, \"name\": \"s\", \"type\": \"s\", \"headerImage\": \"s\", \"developers\": \"s\", \"publishers\": \"s\", \"free\": true, \"mature\": true, \"requiredAge\": 3, \"tags\": [\"s\"], \"currentPlayers\": 3, \"peakAll\": 3, \"peak24h\": 3, \"delta24h\": 3, \"reviewPositive\": 3, \"reviewNegative\": 3, \"releaseDate\": \"s\", \"comingSoon\": true, \"shortDescription\": \"s\", \"usCents\": 3, \"usInitialCents\": 3, \"usLowCents\": 3, \"steamDeck\": \"s\", \"steamAi\": true, \"dlc\": [\"u\"], \"editions\": [\"u\"], \"extra\": true}"));
        Assert.Equal(3L, doc.Appid);
        Assert.Equal("s", doc.Name);
        Assert.Equal("s", doc.Type);
        Assert.Equal("s", doc.HeaderImage);
        Assert.Equal("s", doc.Developers);
        Assert.Equal("s", doc.Publishers);
        Assert.Equal(true, doc.Free);
        Assert.Equal(true, doc.Mature);
        Assert.Equal(3L, doc.RequiredAge);
        Assert.Single(doc.Tags);
        Assert.Equal(3L, doc.CurrentPlayers);
        Assert.Equal(3L, doc.PeakAll);
        Assert.Equal(3L, doc.Peak24h);
        Assert.Equal(3L, doc.Delta24h);
        Assert.Equal(3L, doc.ReviewPositive);
        Assert.Equal(3L, doc.ReviewNegative);
        Assert.Equal("s", doc.ReleaseDate);
        Assert.Equal(true, doc.ComingSoon);
        Assert.Equal("s", doc.ShortDescription);
        Assert.Equal(3L, doc.UsCents);
        Assert.Equal(3L, doc.UsInitialCents);
        Assert.Equal(3L, doc.UsLowCents);
        Assert.Equal("s", doc.SteamDeck);
        Assert.Equal(true, doc.SteamAi);
        Assert.Single(doc.Dlc);
        Assert.Single(doc.Editions);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void HealthReadsTheDocumentedFields()
    {
        var doc = new Health(JsonNode.Parse("{\"ok\": true, \"name\": \"s\", \"operator\": \"s\", \"operatorUrl\": \"s\", \"steam\": {\"exhausted\": true, \"extra\": true}, \"slow\": true, \"catalog\": {\"titles\": 3, \"limit\": 3, \"priced\": 3, \"extra\": true}, \"notices\": [\"u\"], \"extra\": true}"));
        Assert.Equal(true, doc.Ok);
        Assert.Equal("s", doc.Name);
        Assert.Equal("s", doc.Operator);
        Assert.Equal("s", doc.OperatorUrl);
        Assert.NotNull(doc.Steam);
        Assert.Equal(true, doc.Slow);
        Assert.NotNull(doc.Catalog);
        Assert.Single(doc.Notices);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void PulseReadsTheDocumentedFields()
    {
        var doc = new Pulse(JsonNode.Parse("{\"comingSoon\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"updated\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"mostPlayed\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"topRated\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"deals\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"gems\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"moving\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"week\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"extra\": true}"));
        Assert.Single(doc.ComingSoon);
        Assert.Single(doc.Updated);
        Assert.Single(doc.MostPlayed);
        Assert.Single(doc.TopRated);
        Assert.Single(doc.Deals);
        Assert.Single(doc.Gems);
        Assert.Single(doc.Moving);
        Assert.Single(doc.Week);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void CatalogCcuReadsTheDocumentedFields()
    {
        var doc = new CatalogCcu(JsonNode.Parse("{\"current\": 3, \"sampledAt\": \"s\", \"series\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"extra\": true}"));
        Assert.Equal(3L, doc.Current);
        Assert.Equal("s", doc.SampledAt);
        Assert.Single(doc.Series);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void TrackedChartReadsTheDocumentedFields()
    {
        var doc = new TrackedChart(JsonNode.Parse("{\"counts\": [3], \"titles\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"extra\": true}"));
        Assert.Single(doc.Counts);
        Assert.Single(doc.Titles);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void TagChartReadsTheDocumentedFields()
    {
        var doc = new TagChart(JsonNode.Parse("{\"titles\": 3, \"tags\": [{\"name\": \"s\", \"titles\": 3, \"share\": 1.5, \"rest\": 3, \"segments\": [{\"name\": \"s\", \"titles\": 3, \"share\": 1.5, \"extra\": true}], \"extra\": true}], \"extra\": true}"));
        Assert.Equal(3L, doc.Titles);
        Assert.Single(doc.Tags);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void HeatmapReadsTheDocumentedFields()
    {
        var doc = new Heatmap(JsonNode.Parse("{\"label\": \"s\", \"titles\": 3, \"from\": \"s\", \"to\": \"s\", \"days\": [{\"date\": \"s\", \"mean\": 3, \"peak\": 3, \"extra\": true}], \"extra\": true}"));
        Assert.Equal("s", doc.Label);
        Assert.Equal(3L, doc.Titles);
        Assert.Equal("s", doc.From);
        Assert.Equal("s", doc.To);
        Assert.Single(doc.Days);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void PolicyReadsTheDocumentedFields()
    {
        var doc = new Policy(JsonNode.Parse("{\"statement\": \"s\", \"chartsEdited\": true, \"publisherOptOut\": true, \"operator\": \"s\", \"operatorUrl\": \"s\", \"recentIngests\": [{\"kind\": \"s\", \"count\": 3, \"fingerprint\": \"s\", \"note\": \"s\", \"at\": \"s\", \"extra\": true}], \"extra\": true}"));
        Assert.Equal("s", doc.Statement);
        Assert.Equal(true, doc.ChartsEdited);
        Assert.Equal(true, doc.PublisherOptOut);
        Assert.Equal("s", doc.Operator);
        Assert.Equal("s", doc.OperatorUrl);
        Assert.Single(doc.RecentIngests);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void PlayerSeriesReadsTheDocumentedFields()
    {
        var doc = new PlayerSeries(JsonNode.Parse("{\"appid\": 3, \"current\": 3, \"peak24h\": 3, \"peakAll\": 3, \"intervalMs\": 3, \"sampledAt\": \"s\", \"steam\": {\"exhausted\": true, \"extra\": true}, \"gapFill\": {\"active\": true, \"since\": \"s\", \"series\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"extra\": true}, \"onLadder\": true, \"rank\": 3, \"ladderMs\": 3, \"series\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"extra\": true}"));
        Assert.Equal(3L, doc.Appid);
        Assert.Equal(3L, doc.Current);
        Assert.Equal(3L, doc.Peak24h);
        Assert.Equal(3L, doc.PeakAll);
        Assert.Equal(3L, doc.IntervalMs);
        Assert.Equal("s", doc.SampledAt);
        Assert.NotNull(doc.Steam);
        Assert.NotNull(doc.GapFill);
        Assert.Equal(true, doc.OnLadder);
        Assert.Equal(3L, doc.Rank);
        Assert.Equal(3L, doc.LadderMs);
        Assert.Single(doc.Series);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void RankReadsTheDocumentedFields()
    {
        var doc = new AppRank(JsonNode.Parse("{\"appid\": 3, \"rank\": 3, \"onLadder\": true, \"ladderMs\": 3, \"band\": \"s\", \"extra\": true}"));
        Assert.Equal(3L, doc.Appid);
        Assert.Equal(3L, doc.Rank);
        Assert.Equal(true, doc.OnLadder);
        Assert.Equal(3L, doc.LadderMs);
        Assert.Equal("s", doc.Band);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void ForecastReadsTheDocumentedFields()
    {
        var doc = new Forecast(JsonNode.Parse("{\"ok\": true, \"horizonHours\": 3, \"lines\": {\"fit\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"low\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"likely\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"high\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"tags\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"extra\": true}, \"mapePct\": 1.5, \"missPct\": 1.5, \"trajectory\": \"s\", \"peak\": {\"t\": 3, \"v\": 3, \"extra\": true}, \"model\": {\"now\": 3, \"daily\": 3, \"sigma\": 3, \"mapePct\": 1.5, \"season\": \"s\", \"trajectory\": \"s\", \"kind\": \"s\", \"extra\": true}, \"extra\": true}"));
        Assert.Equal(true, doc.Ok);
        Assert.Equal(3L, doc.HorizonHours);
        Assert.NotNull(doc.Lines);
        Assert.Equal(1.5, doc.MapePct);
        Assert.Equal(1.5, doc.MissPct);
        Assert.Equal("s", doc.Trajectory);
        Assert.NotNull(doc.Peak);
        Assert.NotNull(doc.Model);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void PriceHistoryReadsTheDocumentedFields()
    {
        var doc = new PriceHistory(JsonNode.Parse("{\"appid\": 3, \"cc\": \"s\", \"lowCents\": 3, \"lowAt\": \"s\", \"series\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"extra\": true}"));
        Assert.Equal(3L, doc.Appid);
        Assert.Equal("s", doc.Cc);
        Assert.Equal(3L, doc.LowCents);
        Assert.Equal("s", doc.LowAt);
        Assert.Single(doc.Series);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void ReviewsReadsTheDocumentedFields()
    {
        var doc = new Reviews(JsonNode.Parse("{\"recent\": {\"desc\": \"s\", \"total\": 3, \"positive\": 3, \"negative\": 3, \"extra\": true}, \"language\": {\"desc\": \"s\", \"total\": 3, \"positive\": 3, \"negative\": 3, \"extra\": true}, \"languageCode\": \"s\", \"languageLabel\": \"s\", \"extra\": true}"));
        Assert.NotNull(doc.Recent);
        Assert.NotNull(doc.Language);
        Assert.Equal("s", doc.LanguageCode);
        Assert.Equal("s", doc.LanguageLabel);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void CoalescePendingReadsTheDocumentedFields()
    {
        var doc = new CoalescePending(JsonNode.Parse("{\"status\": \"s\", \"ticket\": \"s\", \"extra\": true}"));
        Assert.Equal("s", doc.Status);
        Assert.Equal("s", doc.Ticket);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void PlayerVerifyResponseReadsTheDocumentedFields()
    {
        var doc = new PlayerVerifyResponse(JsonNode.Parse("{\"results\": [{\"valid\": true, \"fingerprint\": \"s\", \"appid\": 3, \"players\": 3, \"epochSecond\": 3, \"at\": \"s\", \"note\": \"s\", \"extra\": true}], \"extra\": true}"));
        Assert.Single(doc.Results);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

    [Fact]
    public void BuildVerifyResponseReadsTheDocumentedFields()
    {
        var doc = new BuildVerifyResponse(JsonNode.Parse("{\"results\": [{\"valid\": true, \"fingerprint\": \"s\", \"appid\": 3, \"depot\": 3, \"branch\": \"s\", \"buildId\": 3, \"manifest\": \"s\", \"epochSecond\": 3, \"at\": \"s\", \"note\": \"s\", \"extra\": true}], \"extra\": true}"));
        Assert.Single(doc.Results);
        Assert.True(doc.Field("extra")!.GetValue<bool>());
        Assert.Null(doc.Field("absent"));
        Assert.Equal(new[] { "extra" }, doc.Missed().Keys);
    }

}
