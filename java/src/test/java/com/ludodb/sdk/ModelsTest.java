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

package com.ludodb.sdk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class ModelsTest {
  @Test
  void steamFlagReadsTheDocumentedFields() throws Exception {
    SteamFlag doc = new SteamFlag(Wire.JSON.readTree("{\"exhausted\": true, \"extra\": true}"));
    assertEquals(true, doc.exhausted());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void catalogCountsReadsTheDocumentedFields() throws Exception {
    CatalogCounts doc =
        new CatalogCounts(
            Wire.JSON.readTree("{\"titles\": 3, \"limit\": 3, \"priced\": 3, \"extra\": true}"));
    assertEquals(3L, doc.titles());
    assertEquals(3L, doc.limit());
    assertEquals(3L, doc.priced());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void pulseCardReadsTheDocumentedFields() throws Exception {
    PulseCard doc =
        new PulseCard(
            Wire.JSON.readTree(
                "{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}"));
    assertEquals(3L, doc.appid());
    assertEquals("s", doc.name());
    assertEquals(3L, doc.currentPlayers());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void seriesPointReadsTheDocumentedFields() throws Exception {
    SeriesPoint doc = new SeriesPoint(Wire.JSON.readTree("{\"t\": 3, \"v\": 3, \"extra\": true}"));
    assertEquals(3L, doc.t());
    assertEquals(3L, doc.v());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void lookupRowReadsTheDocumentedFields() throws Exception {
    LookupRow doc =
        new LookupRow(
            Wire.JSON.readTree(
                "{\"appid\": 3, \"name\": \"s\", \"headerImage\": \"s\", \"hits\": 3, \"firstAt\": \"s\", \"lastAt\": \"s\", \"hours\": 3, \"peakHourHits\": 3, \"extra\": true}"));
    assertEquals(3L, doc.appid());
    assertEquals("s", doc.name());
    assertEquals("s", doc.headerImage());
    assertEquals(3L, doc.hits());
    assertEquals("s", doc.firstAt());
    assertEquals("s", doc.lastAt());
    assertEquals(3L, doc.hours());
    assertEquals(3L, doc.peakHourHits());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void moverRowReadsTheDocumentedFields() throws Exception {
    MoverRow doc =
        new MoverRow(
            Wire.JSON.readTree(
                "{\"appid\": 3, \"name\": \"s\", \"headerImage\": \"s\", \"currentPlayers\": 3, \"expected\": 3, \"residualPct\": 1.5, \"delta24h\": 3, \"steamDeck\": \"s\", \"mature\": true, \"reviewPositive\": 3, \"reviewNegative\": 3, \"reviewDelta\": 3, \"extra\": true}"));
    assertEquals(3L, doc.appid());
    assertEquals("s", doc.name());
    assertEquals("s", doc.headerImage());
    assertEquals(3L, doc.currentPlayers());
    assertEquals(3L, doc.expected());
    assertEquals(1.5d, doc.residualPct());
    assertEquals(3L, doc.delta24h());
    assertEquals("s", doc.steamDeck());
    assertEquals(true, doc.mature());
    assertEquals(3L, doc.reviewPositive());
    assertEquals(3L, doc.reviewNegative());
    assertEquals(3L, doc.reviewDelta());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void newReleaseRowReadsTheDocumentedFields() throws Exception {
    NewReleaseRow doc =
        new NewReleaseRow(
            Wire.JSON.readTree(
                "{\"appid\": 3, \"name\": \"s\", \"releaseDate\": \"s\", \"currentPlayers\": 3, \"extra\": true}"));
    assertEquals(3L, doc.appid());
    assertEquals("s", doc.name());
    assertEquals("s", doc.releaseDate());
    assertEquals(3L, doc.currentPlayers());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void chartDealRowReadsTheDocumentedFields() throws Exception {
    ChartDealRow doc =
        new ChartDealRow(
            Wire.JSON.readTree(
                "{\"appid\": 3, \"name\": \"s\", \"priceCents\": 3, \"priceInitialCents\": 3, \"extra\": true}"));
    assertEquals(3L, doc.appid());
    assertEquals("s", doc.name());
    assertEquals(3L, doc.priceCents());
    assertEquals(3L, doc.priceInitialCents());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void upcomingRowReadsTheDocumentedFields() throws Exception {
    UpcomingRow doc =
        new UpcomingRow(
            Wire.JSON.readTree(
                "{\"appid\": 3, \"name\": \"s\", \"comingSoon\": true, \"releaseDate\": \"s\", \"extra\": true}"));
    assertEquals(3L, doc.appid());
    assertEquals("s", doc.name());
    assertEquals(true, doc.comingSoon());
    assertEquals("s", doc.releaseDate());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void trackedTitleReadsTheDocumentedFields() throws Exception {
    TrackedTitle doc =
        new TrackedTitle(
            Wire.JSON.readTree(
                "{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}"));
    assertEquals(3L, doc.appid());
    assertEquals("s", doc.name());
    assertEquals(3L, doc.currentPlayers());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void tagSegmentReadsTheDocumentedFields() throws Exception {
    TagSegment doc =
        new TagSegment(
            Wire.JSON.readTree(
                "{\"name\": \"s\", \"titles\": 3, \"share\": 1.5, \"extra\": true}"));
    assertEquals("s", doc.name());
    assertEquals(3L, doc.titles());
    assertEquals(1.5d, doc.share());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void tagRollupReadsTheDocumentedFields() throws Exception {
    TagRollup doc =
        new TagRollup(
            Wire.JSON.readTree(
                "{\"name\": \"s\", \"titles\": 3, \"share\": 1.5, \"rest\": 3, \"segments\": [{\"name\": \"s\", \"titles\": 3, \"share\": 1.5, \"extra\": true}], \"extra\": true}"));
    assertEquals("s", doc.name());
    assertEquals(3L, doc.titles());
    assertEquals(1.5d, doc.share());
    assertEquals(3L, doc.rest());
    assertEquals(1, doc.segments().size());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void heatmapDayReadsTheDocumentedFields() throws Exception {
    HeatmapDay doc =
        new HeatmapDay(
            Wire.JSON.readTree("{\"date\": \"s\", \"mean\": 3, \"peak\": 3, \"extra\": true}"));
    assertEquals("s", doc.date());
    assertEquals(3L, doc.mean());
    assertEquals(3L, doc.peak());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void saleEventReadsTheDocumentedFields() throws Exception {
    SaleEvent doc =
        new SaleEvent(
            Wire.JSON.readTree(
                "{\"name\": \"s\", \"kind\": \"s\", \"starts\": \"s\", \"ends\": \"s\", \"source\": \"s\", \"extra\": true}"));
    assertEquals("s", doc.name());
    assertEquals("s", doc.kind());
    assertEquals("s", doc.starts());
    assertEquals("s", doc.ends());
    assertEquals("s", doc.source());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void dealReadsTheDocumentedFields() throws Exception {
    Deal doc =
        new Deal(
            Wire.JSON.readTree(
                "{\"appid\": 3, \"name\": \"s\", \"cc\": \"s\", \"currency\": \"s\", \"cents\": 3, \"initialCents\": 3, \"discount\": 3, \"extra\": true}"));
    assertEquals(3L, doc.appid());
    assertEquals("s", doc.name());
    assertEquals("s", doc.cc());
    assertEquals("s", doc.currency());
    assertEquals(3L, doc.cents());
    assertEquals(3L, doc.initialCents());
    assertEquals(3L, doc.discount());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void updateRowReadsTheDocumentedFields() throws Exception {
    UpdateRow doc =
        new UpdateRow(
            Wire.JSON.readTree(
                "{\"appid\": 3, \"name\": \"s\", \"buildId\": 3, \"branch\": \"s\", \"at\": \"s\", \"extra\": true}"));
    assertEquals(3L, doc.appid());
    assertEquals("s", doc.name());
    assertEquals(3L, doc.buildId());
    assertEquals("s", doc.branch());
    assertEquals("s", doc.at());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void ingestReadsTheDocumentedFields() throws Exception {
    Ingest doc =
        new Ingest(
            Wire.JSON.readTree(
                "{\"kind\": \"s\", \"count\": 3, \"fingerprint\": \"s\", \"note\": \"s\", \"at\": \"s\", \"extra\": true}"));
    assertEquals("s", doc.kind());
    assertEquals(3L, doc.count());
    assertEquals("s", doc.fingerprint());
    assertEquals("s", doc.note());
    assertEquals("s", doc.at());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void playerSnapshotReadsTheDocumentedFields() throws Exception {
    PlayerSnapshot doc =
        new PlayerSnapshot(
            Wire.JSON.readTree(
                "{\"appid\": 3, \"current\": 3, \"sampledAt\": \"s\", \"extra\": true}"));
    assertEquals(3L, doc.appid());
    assertEquals(3L, doc.current());
    assertEquals("s", doc.sampledAt());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void gapFillReadsTheDocumentedFields() throws Exception {
    GapFill doc =
        new GapFill(
            Wire.JSON.readTree(
                "{\"active\": true, \"since\": \"s\", \"series\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"extra\": true}"));
    assertEquals(true, doc.active());
    assertEquals("s", doc.since());
    assertEquals(1, doc.series().size());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void forecastPeakReadsTheDocumentedFields() throws Exception {
    ForecastPeak doc =
        new ForecastPeak(Wire.JSON.readTree("{\"t\": 3, \"v\": 3, \"extra\": true}"));
    assertEquals(3L, doc.t());
    assertEquals(3L, doc.v());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void forecastModelReadsTheDocumentedFields() throws Exception {
    ForecastModel doc =
        new ForecastModel(
            Wire.JSON.readTree(
                "{\"now\": 3, \"daily\": 3, \"sigma\": 3, \"mapePct\": 1.5, \"season\": \"s\", \"trajectory\": \"s\", \"kind\": \"s\", \"extra\": true}"));
    assertEquals(3L, doc.now());
    assertEquals(3L, doc.daily());
    assertEquals(3L, doc.sigma());
    assertEquals(1.5d, doc.mapePct());
    assertEquals("s", doc.season());
    assertEquals("s", doc.trajectory());
    assertEquals("s", doc.kind());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void forecastLinesReadsTheDocumentedFields() throws Exception {
    ForecastLines doc =
        new ForecastLines(
            Wire.JSON.readTree(
                "{\"fit\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"low\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"likely\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"high\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"tags\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"extra\": true}"));
    assertEquals(1, doc.fit().size());
    assertEquals(1, doc.low().size());
    assertEquals(1, doc.likely().size());
    assertEquals(1, doc.high().size());
    assertEquals(1, doc.tags().size());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void reviewBucketReadsTheDocumentedFields() throws Exception {
    ReviewBucket doc =
        new ReviewBucket(
            Wire.JSON.readTree(
                "{\"desc\": \"s\", \"total\": 3, \"positive\": 3, \"negative\": 3, \"extra\": true}"));
    assertEquals("s", doc.desc());
    assertEquals(3L, doc.total());
    assertEquals(3L, doc.positive());
    assertEquals(3L, doc.negative());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void regionalPriceReadsTheDocumentedFields() throws Exception {
    RegionalPrice doc =
        new RegionalPrice(
            Wire.JSON.readTree(
                "{\"cc\": \"s\", \"currency\": \"s\", \"cents\": 3, \"initialCents\": 3, \"discount\": 3, \"sampledAt\": \"s\", \"extra\": true}"));
    assertEquals("s", doc.cc());
    assertEquals("s", doc.currency());
    assertEquals(3L, doc.cents());
    assertEquals(3L, doc.initialCents());
    assertEquals(3L, doc.discount());
    assertEquals("s", doc.sampledAt());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void buildRowReadsTheDocumentedFields() throws Exception {
    BuildRow doc =
        new BuildRow(
            Wire.JSON.readTree(
                "{\"buildId\": 3, \"branch\": \"s\", \"description\": \"s\", \"timeUpdated\": \"s\", \"depot\": 3, \"manifest\": \"s\", \"epochSecond\": 3, \"fingerprint\": \"s\", \"extra\": true}"));
    assertEquals(3L, doc.buildId());
    assertEquals("s", doc.branch());
    assertEquals("s", doc.description());
    assertEquals("s", doc.timeUpdated());
    assertEquals(3L, doc.depot());
    assertEquals("s", doc.manifest());
    assertEquals(3L, doc.epochSecond());
    assertEquals("s", doc.fingerprint());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void newsItemReadsTheDocumentedFields() throws Exception {
    NewsItem doc =
        new NewsItem(
            Wire.JSON.readTree(
                "{\"gid\": \"s\", \"title\": \"s\", \"url\": \"s\", \"at\": \"s\", \"feed\": \"s\", \"extra\": true}"));
    assertEquals("s", doc.gid());
    assertEquals("s", doc.title());
    assertEquals("s", doc.url());
    assertEquals("s", doc.at());
    assertEquals("s", doc.feed());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void regionSkuReadsTheDocumentedFields() throws Exception {
    RegionSku doc =
        new RegionSku(
            Wire.JSON.readTree(
                "{\"cc\": \"s\", \"available\": true, \"reason\": \"s\", \"extra\": true}"));
    assertEquals("s", doc.cc());
    assertEquals(true, doc.available());
    assertEquals("s", doc.reason());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void fingerprintRowReadsTheDocumentedFields() throws Exception {
    FingerprintRow doc =
        new FingerprintRow(
            Wire.JSON.readTree(
                "{\"fingerprint\": \"s\", \"appid\": 3, \"players\": 3, \"epochSecond\": 3, \"at\": \"s\", \"note\": \"s\", \"extra\": true}"));
    assertEquals("s", doc.fingerprint());
    assertEquals(3L, doc.appid());
    assertEquals(3L, doc.players());
    assertEquals(3L, doc.epochSecond());
    assertEquals("s", doc.at());
    assertEquals("s", doc.note());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void playerVerifyResultReadsTheDocumentedFields() throws Exception {
    PlayerVerifyResult doc =
        new PlayerVerifyResult(
            Wire.JSON.readTree(
                "{\"valid\": true, \"fingerprint\": \"s\", \"appid\": 3, \"players\": 3, \"epochSecond\": 3, \"at\": \"s\", \"note\": \"s\", \"extra\": true}"));
    assertEquals(true, doc.valid());
    assertEquals("s", doc.fingerprint());
    assertEquals(3L, doc.appid());
    assertEquals(3L, doc.players());
    assertEquals(3L, doc.epochSecond());
    assertEquals("s", doc.at());
    assertEquals("s", doc.note());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void buildVerifyResultReadsTheDocumentedFields() throws Exception {
    BuildVerifyResult doc =
        new BuildVerifyResult(
            Wire.JSON.readTree(
                "{\"valid\": true, \"fingerprint\": \"s\", \"appid\": 3, \"depot\": 3, \"branch\": \"s\", \"buildId\": 3, \"manifest\": \"s\", \"epochSecond\": 3, \"at\": \"s\", \"note\": \"s\", \"extra\": true}"));
    assertEquals(true, doc.valid());
    assertEquals("s", doc.fingerprint());
    assertEquals(3L, doc.appid());
    assertEquals(3L, doc.depot());
    assertEquals("s", doc.branch());
    assertEquals(3L, doc.buildId());
    assertEquals("s", doc.manifest());
    assertEquals(3L, doc.epochSecond());
    assertEquals("s", doc.at());
    assertEquals("s", doc.note());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void appCardReadsTheDocumentedFields() throws Exception {
    AppCard doc =
        new AppCard(
            Wire.JSON.readTree(
                "{\"appid\": 3, \"name\": \"s\", \"type\": \"s\", \"headerImage\": \"s\", \"developers\": \"s\", \"publishers\": \"s\", \"free\": true, \"mature\": true, \"requiredAge\": 3, \"tags\": [\"s\"], \"currentPlayers\": 3, \"peakAll\": 3, \"peak24h\": 3, \"delta24h\": 3, \"reviewPositive\": 3, \"reviewNegative\": 3, \"releaseDate\": \"s\", \"comingSoon\": true, \"shortDescription\": \"s\", \"usCents\": 3, \"usInitialCents\": 3, \"usLowCents\": 3, \"steamDeck\": \"s\", \"steamAi\": true, \"dlc\": [\"u\"], \"editions\": [\"u\"], \"extra\": true}"));
    assertEquals(3L, doc.appid());
    assertEquals("s", doc.name());
    assertEquals("s", doc.type());
    assertEquals("s", doc.headerImage());
    assertEquals("s", doc.developers());
    assertEquals("s", doc.publishers());
    assertEquals(true, doc.free());
    assertEquals(true, doc.mature());
    assertEquals(3L, doc.requiredAge());
    assertEquals(1, doc.tags().size());
    assertEquals(3L, doc.currentPlayers());
    assertEquals(3L, doc.peakAll());
    assertEquals(3L, doc.peak24h());
    assertEquals(3L, doc.delta24h());
    assertEquals(3L, doc.reviewPositive());
    assertEquals(3L, doc.reviewNegative());
    assertEquals("s", doc.releaseDate());
    assertEquals(true, doc.comingSoon());
    assertEquals("s", doc.shortDescription());
    assertEquals(3L, doc.usCents());
    assertEquals(3L, doc.usInitialCents());
    assertEquals(3L, doc.usLowCents());
    assertEquals("s", doc.steamDeck());
    assertEquals(true, doc.steamAi());
    assertEquals(1, doc.dlc().size());
    assertEquals(1, doc.editions().size());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void healthReadsTheDocumentedFields() throws Exception {
    Health doc =
        new Health(
            Wire.JSON.readTree(
                "{\"ok\": true, \"name\": \"s\", \"operator\": \"s\", \"operatorUrl\": \"s\", \"steam\": {\"exhausted\": true, \"extra\": true}, \"slow\": true, \"catalog\": {\"titles\": 3, \"limit\": 3, \"priced\": 3, \"extra\": true}, \"notices\": [\"u\"], \"extra\": true}"));
    assertEquals(true, doc.ok());
    assertEquals("s", doc.name());
    assertEquals("s", doc.operator());
    assertEquals("s", doc.operatorUrl());
    assertNotNull(doc.steam());
    assertEquals(true, doc.slow());
    assertNotNull(doc.catalog());
    assertEquals(1, doc.notices().size());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void pulseReadsTheDocumentedFields() throws Exception {
    Pulse doc =
        new Pulse(
            Wire.JSON.readTree(
                "{\"comingSoon\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"updated\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"mostPlayed\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"topRated\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"deals\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"gems\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"moving\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"week\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"extra\": true}"));
    assertEquals(1, doc.comingSoon().size());
    assertEquals(1, doc.updated().size());
    assertEquals(1, doc.mostPlayed().size());
    assertEquals(1, doc.topRated().size());
    assertEquals(1, doc.deals().size());
    assertEquals(1, doc.gems().size());
    assertEquals(1, doc.moving().size());
    assertEquals(1, doc.week().size());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void catalogCcuReadsTheDocumentedFields() throws Exception {
    CatalogCcu doc =
        new CatalogCcu(
            Wire.JSON.readTree(
                "{\"current\": 3, \"sampledAt\": \"s\", \"series\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"extra\": true}"));
    assertEquals(3L, doc.current());
    assertEquals("s", doc.sampledAt());
    assertEquals(1, doc.series().size());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void trackedChartReadsTheDocumentedFields() throws Exception {
    TrackedChart doc =
        new TrackedChart(
            Wire.JSON.readTree(
                "{\"counts\": [3], \"titles\": [{\"appid\": 3, \"name\": \"s\", \"currentPlayers\": 3, \"extra\": true}], \"extra\": true}"));
    assertEquals(1, doc.counts().size());
    assertEquals(1, doc.titles().size());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void tagChartReadsTheDocumentedFields() throws Exception {
    TagChart doc =
        new TagChart(
            Wire.JSON.readTree(
                "{\"titles\": 3, \"tags\": [{\"name\": \"s\", \"titles\": 3, \"share\": 1.5, \"rest\": 3, \"segments\": [{\"name\": \"s\", \"titles\": 3, \"share\": 1.5, \"extra\": true}], \"extra\": true}], \"extra\": true}"));
    assertEquals(3L, doc.titles());
    assertEquals(1, doc.tags().size());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void heatmapReadsTheDocumentedFields() throws Exception {
    Heatmap doc =
        new Heatmap(
            Wire.JSON.readTree(
                "{\"label\": \"s\", \"titles\": 3, \"from\": \"s\", \"to\": \"s\", \"days\": [{\"date\": \"s\", \"mean\": 3, \"peak\": 3, \"extra\": true}], \"extra\": true}"));
    assertEquals("s", doc.label());
    assertEquals(3L, doc.titles());
    assertEquals("s", doc.from());
    assertEquals("s", doc.to());
    assertEquals(1, doc.days().size());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void policyReadsTheDocumentedFields() throws Exception {
    Policy doc =
        new Policy(
            Wire.JSON.readTree(
                "{\"statement\": \"s\", \"chartsEdited\": true, \"publisherOptOut\": true, \"operator\": \"s\", \"operatorUrl\": \"s\", \"recentIngests\": [{\"kind\": \"s\", \"count\": 3, \"fingerprint\": \"s\", \"note\": \"s\", \"at\": \"s\", \"extra\": true}], \"extra\": true}"));
    assertEquals("s", doc.statement());
    assertEquals(true, doc.chartsEdited());
    assertEquals(true, doc.publisherOptOut());
    assertEquals("s", doc.operator());
    assertEquals("s", doc.operatorUrl());
    assertEquals(1, doc.recentIngests().size());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void playerSeriesReadsTheDocumentedFields() throws Exception {
    PlayerSeries doc =
        new PlayerSeries(
            Wire.JSON.readTree(
                "{\"appid\": 3, \"current\": 3, \"peak24h\": 3, \"peakAll\": 3, \"intervalMs\": 3, \"sampledAt\": \"s\", \"steam\": {\"exhausted\": true, \"extra\": true}, \"gapFill\": {\"active\": true, \"since\": \"s\", \"series\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"extra\": true}, \"onLadder\": true, \"rank\": 3, \"ladderMs\": 3, \"series\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"extra\": true}"));
    assertEquals(3L, doc.appid());
    assertEquals(3L, doc.current());
    assertEquals(3L, doc.peak24h());
    assertEquals(3L, doc.peakAll());
    assertEquals(3L, doc.intervalMs());
    assertEquals("s", doc.sampledAt());
    assertNotNull(doc.steam());
    assertNotNull(doc.gapFill());
    assertEquals(true, doc.onLadder());
    assertEquals(3L, doc.rank());
    assertEquals(3L, doc.ladderMs());
    assertEquals(1, doc.series().size());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void rankReadsTheDocumentedFields() throws Exception {
    Rank doc =
        new Rank(
            Wire.JSON.readTree(
                "{\"appid\": 3, \"rank\": 3, \"onLadder\": true, \"ladderMs\": 3, \"band\": \"s\", \"extra\": true}"));
    assertEquals(3L, doc.appid());
    assertEquals(3L, doc.rank());
    assertEquals(true, doc.onLadder());
    assertEquals(3L, doc.ladderMs());
    assertEquals("s", doc.band());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void forecastReadsTheDocumentedFields() throws Exception {
    Forecast doc =
        new Forecast(
            Wire.JSON.readTree(
                "{\"ok\": true, \"horizonHours\": 3, \"lines\": {\"fit\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"low\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"likely\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"high\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"tags\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"extra\": true}, \"mapePct\": 1.5, \"missPct\": 1.5, \"trajectory\": \"s\", \"peak\": {\"t\": 3, \"v\": 3, \"extra\": true}, \"model\": {\"now\": 3, \"daily\": 3, \"sigma\": 3, \"mapePct\": 1.5, \"season\": \"s\", \"trajectory\": \"s\", \"kind\": \"s\", \"extra\": true}, \"extra\": true}"));
    assertEquals(true, doc.ok());
    assertEquals(3L, doc.horizonHours());
    assertNotNull(doc.lines());
    assertEquals(1.5d, doc.mapePct());
    assertEquals(1.5d, doc.missPct());
    assertEquals("s", doc.trajectory());
    assertNotNull(doc.peak());
    assertNotNull(doc.model());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void priceHistoryReadsTheDocumentedFields() throws Exception {
    PriceHistory doc =
        new PriceHistory(
            Wire.JSON.readTree(
                "{\"appid\": 3, \"cc\": \"s\", \"lowCents\": 3, \"lowAt\": \"s\", \"series\": [{\"t\": 3, \"v\": 3, \"extra\": true}], \"extra\": true}"));
    assertEquals(3L, doc.appid());
    assertEquals("s", doc.cc());
    assertEquals(3L, doc.lowCents());
    assertEquals("s", doc.lowAt());
    assertEquals(1, doc.series().size());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void reviewsReadsTheDocumentedFields() throws Exception {
    Reviews doc =
        new Reviews(
            Wire.JSON.readTree(
                "{\"recent\": {\"desc\": \"s\", \"total\": 3, \"positive\": 3, \"negative\": 3, \"extra\": true}, \"language\": {\"desc\": \"s\", \"total\": 3, \"positive\": 3, \"negative\": 3, \"extra\": true}, \"languageCode\": \"s\", \"languageLabel\": \"s\", \"extra\": true}"));
    assertNotNull(doc.recent());
    assertNotNull(doc.language());
    assertEquals("s", doc.languageCode());
    assertEquals("s", doc.languageLabel());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void coalescePendingReadsTheDocumentedFields() throws Exception {
    CoalescePending doc =
        new CoalescePending(
            Wire.JSON.readTree("{\"status\": \"s\", \"ticket\": \"s\", \"extra\": true}"));
    assertEquals("s", doc.status());
    assertEquals("s", doc.ticket());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void playerVerifyResponseReadsTheDocumentedFields() throws Exception {
    PlayerVerifyResponse doc =
        new PlayerVerifyResponse(
            Wire.JSON.readTree(
                "{\"results\": [{\"valid\": true, \"fingerprint\": \"s\", \"appid\": 3, \"players\": 3, \"epochSecond\": 3, \"at\": \"s\", \"note\": \"s\", \"extra\": true}], \"extra\": true}"));
    assertEquals(1, doc.results().size());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }

  @Test
  void buildVerifyResponseReadsTheDocumentedFields() throws Exception {
    BuildVerifyResponse doc =
        new BuildVerifyResponse(
            Wire.JSON.readTree(
                "{\"results\": [{\"valid\": true, \"fingerprint\": \"s\", \"appid\": 3, \"depot\": 3, \"branch\": \"s\", \"buildId\": 3, \"manifest\": \"s\", \"epochSecond\": 3, \"at\": \"s\", \"note\": \"s\", \"extra\": true}], \"extra\": true}"));
    assertEquals(1, doc.results().size());
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }
}
