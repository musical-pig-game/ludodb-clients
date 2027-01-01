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

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongSupplier;

/**
 * Client for the LudoDB public API.
 *
 * <p>No API key. Do not send more than 120 requests a minute, 20 of those in any 10 seconds, or 120
 * distinct titles an hour. A 429 refuses further requests for 10 seconds. {@link RateLimit#paced()}
 * waits for that budget. Pass {@code follow = true} to poll a busy ticket. {@link #ticketStatus()}
 * reports the ticket and the wait.
 *
 * <p>Not affiliated with, sponsored by, or endorsed by Valve Corporation. Operator: Musical Pig
 * LLC.
 */
public final class LudoDb {
  public static final String VERSION = "1.0.0";
  public static final String DISCLAIMER = Checks.DISCLAIMER;
  private static final String USER_AGENT =
      "ludodb-sdk-java/" + VERSION + " (+https://www.ludodb.com/api)";

  /** Sleep between coalesce polls. Tests replace this. */
  public interface Sleeper {
    void sleep(long millis) throws InterruptedException;
  }

  /**
   * Titles for one studio, plus the uncapped {@code X-Studio-Total} when the header is an integer.
   */
  public static final class StudioResult {
    public final DocList<AppCard> apps;
    public final Long total;

    /** Apps are the capped list. total is the header, or null when it is missing. */
    public StudioResult(DocList<AppCard> apps, Long total) {
      this.apps = apps;
      this.total = total;
    }

    private String sha;

    /** {@code X-Content-SHA256} for this response, or null when the endpoint did not send it. */
    public String sha() {
      return sha;
    }

    void sha(String value) {
      this.sha = value;
    }
  }

  public final String baseUrl;
  private final String userAgent;
  private final Wire.Transport transport;
  private final boolean follow;
  private final long intervalMs;
  private final int attempts;
  private final Sleeper sleeper;
  private final Gate gate;
  private String contentSha;

  /** {@code X-Content-SHA256} from the latest successful response, or null when it sent none. */
  public String sha() {
    return contentSha;
  }

  private void remember(Map<String, String> headers) {
    contentSha = Checks.contentSha(headers);
  }

  private <T extends JsonDoc> T stamp(T doc) {
    doc.sha(contentSha);
    return doc;
  }

  private <T extends JsonDoc> DocList<T> stamp(DocList<T> list) {
    list.sha(contentSha);
    return list;
  }

  private StudioResult stamp(StudioResult result) {
    result.sha(contentSha);
    return result;
  }

  /** Client for https://api.ludodb.com. The rate-limit gate is off until you pass a RateLimit. */
  public LudoDb() {
    this(null, null, false, null, false, 250L, 8, null, null);
  }

  /**
   * Client that uses {@code rateLimit}. {@link RateLimit#paced()} waits inside the published
   * budget.
   */
  public LudoDb(RateLimit rateLimit) {
    this(null, null, false, null, false, 250L, 8, null, rateLimit);
  }

  /**
   * Full client. Null {@code baseUrl}, {@code userAgent}, {@code transport}, and {@code sleeper}
   * keep the defaults. {@code follow} polls a busy ticket on this base URL. The gate stays off.
   */
  public LudoDb(
      String baseUrl,
      String userAgent,
      boolean omitUserAgent,
      Wire.Transport transport,
      boolean follow,
      long intervalMs,
      int attempts,
      Sleeper sleeper) {
    this(baseUrl, userAgent, omitUserAgent, transport, follow, intervalMs, attempts, sleeper, null);
  }

  /** Same as the eight-argument constructor, plus a {@link RateLimit}. Null leaves the gate off. */
  public LudoDb(
      String baseUrl,
      String userAgent,
      boolean omitUserAgent,
      Wire.Transport transport,
      boolean follow,
      long intervalMs,
      int attempts,
      Sleeper sleeper,
      RateLimit rateLimit) {
    this(
        baseUrl,
        userAgent,
        omitUserAgent,
        transport,
        follow,
        intervalMs,
        attempts,
        sleeper,
        rateLimit,
        null);
  }

  LudoDb(
      String baseUrl,
      String userAgent,
      boolean omitUserAgent,
      Wire.Transport transport,
      boolean follow,
      long intervalMs,
      int attempts,
      Sleeper sleeper,
      RateLimit rateLimit,
      LongSupplier now) {
    this.baseUrl = Checks.base(baseUrl == null ? Checks.DEFAULT_BASE_URL : baseUrl);
    this.userAgent = omitUserAgent ? null : userAgent == null ? USER_AGENT : cleanAgent(userAgent);
    this.transport = transport == null ? new Wire.JdkTransport() : transport;
    this.follow = follow;
    if (intervalMs < 0) throw new LudoDbValidationException("coalesce interval must be >= 0");
    if (attempts < 1 || attempts > 100) {
      throw new LudoDbValidationException("coalesce attempts must be an integer from 1 to 100");
    }
    this.intervalMs = intervalMs;
    this.attempts = attempts;
    this.sleeper = sleeper == null ? Thread::sleep : sleeper;
    this.gate = new Gate(rateLimit, this.sleeper, now);
  }

  /**
   * Whether the latest call was ticketed, the ticket id, and how long it has waited. This is the
   * latest call on this client. Example: {@code var status = db.ticketStatus()}.
   */
  public TicketStatus ticketStatus() {
    return gate.ticketStatus();
  }

  /**
   * How full the local rate-limit windows are. Example: {@code var budget = db.rateLimitStatus()}.
   */
  public RateLimitStatus rateLimitStatus() {
    return gate.status();
  }

  /** Service health. Example: {@code db.health()}. */
  public Health health() {
    return stamp(new Health(json("health", null, null, null)));
  }

  /** Homepage rails. Each key is a list of app cards. Example: {@code db.pulse()}. */
  public Pulse pulse() {
    return stamp(new Pulse(json("pulse", null, null, null)));
  }

  /**
   * Full sampled catalog. cc is a {@link Country}, such as {@link Country#US}. Example: {@code
   * db.catalog(Country.US)}.
   */
  public DocList<AppCard> catalog(Country cc) {
    return stamp(
        DocList.of(
            json("catalog", null, Map.of("cc", nullable(Checks.country(cc))), null), AppCard::new));
  }

  /** Slim catalog cards for list pages. Example: {@code db.catalogLite(Country.US)}. */
  public DocList<AppCard> catalogLite(Country cc) {
    return stamp(
        DocList.of(
            json("catalogLite", null, Map.of("cc", nullable(Checks.country(cc))), null),
            AppCard::new));
  }

  /**
   * Summed in-game count over time. from and to are a pair: a date string, unix seconds, LocalDate,
   * Instant, or Date. Example: {@code db.catalogCcu(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9,
   * 7))}.
   */
  public CatalogCcu catalogCcu(Object from, Object to) {
    return stamp(new CatalogCcu(json("catalogCcu", null, Checks.window(from, to), null)));
  }

  /**
   * Titles for one developer or publisher. total is the X-Studio-Total header. Example: {@code
   * db.studio(Studios.MUSICAL_PIG, Country.US)}.
   */
  public StudioResult studio(String name, Country cc) {
    Wire.Response response =
        call("studio", null, map("name", Checks.name(name), "cc", Checks.country(cc)), null, false);
    JsonNode data = finishJson(response, "/api/v1/studio");
    return stamp(
        new StudioResult(
            DocList.of(data, AppCard::new),
            Checks.headerInt(response.headers(), "x-studio-total")));
  }

  /** Most played (top 100). Example: {@code db.chartsPlayers()}. */
  public DocList<AppCard> chartsPlayers() {
    return stamp(DocList.of(json("chartsPlayers", null, null, null), AppCard::new));
  }

  /** Hidden gems filter. Example: {@code db.chartsGems()}. */
  public DocList<AppCard> chartsGems() {
    return stamp(DocList.of(json("chartsGems", null, null, null), AppCard::new));
  }

  /** Most opened titles. Query text and IPs are not stored. Example: {@code db.chartsLookups()}. */
  public DocList<LookupRow> chartsLookups() {
    return stamp(DocList.of(json("chartsLookups", null, null, null), LookupRow::new));
  }

  /**
   * Titles that appeared in search. The search string is not stored. Example: {@code
   * db.chartsSearches()}.
   */
  public DocList<LookupRow> chartsSearches() {
    return stamp(DocList.of(json("chartsSearches", null, null, null), LookupRow::new));
  }

  /**
   * Unusual in-game counts versus that title's typical hour of week. Example: {@code
   * db.chartsMovers()}.
   */
  public DocList<MoverRow> chartsMovers() {
    return stamp(DocList.of(json("chartsMovers", null, null, null), MoverRow::new));
  }

  /**
   * Released titles in a lookback. Pass a {@link Lookback} member, not a raw day count. Example:
   * {@code db.chartsNew(Lookback.DAYS_90)}.
   */
  public DocList<NewReleaseRow> chartsNew(Lookback days) {
    return stamp(
        DocList.of(
            json(
                "chartsNew",
                null,
                Map.of("days", nullable(days == null ? null : days.wire())),
                null),
            NewReleaseRow::new));
  }

  /** Current chart discounts for a region. Example: {@code db.chartsDeals(Country.US)}. */
  public DocList<ChartDealRow> chartsDeals(Country cc) {
    return stamp(
        DocList.of(
            json("chartsDeals", null, Map.of("cc", nullable(Checks.country(cc))), null),
            ChartDealRow::new));
  }

  /** Upcoming releases. Example: {@code db.chartsUpcoming()}. */
  public DocList<UpcomingRow> chartsUpcoming() {
    return stamp(DocList.of(json("chartsUpcoming", null, null, null), UpcomingRow::new));
  }

  /** Player-poll bands and the tracked in-game ladder. Example: {@code db.chartsTracked()}. */
  public TrackedChart chartsTracked() {
    return stamp(new TrackedChart(json("chartsTracked", null, null, null)));
  }

  /**
   * Tag breakdown. {@link TagScope#CATALOG} is the full catalog. {@link TagKind#USER} is user tags.
   * Null keeps that filter off. Example: {@code db.chartsTags(TagScope.CATALOG, TagKind.USER)}.
   */
  public TagChart chartsTags(TagScope scope, TagKind type) {
    return stamp(
        new TagChart(
            json(
                "chartsTags",
                null,
                map(
                    "scope",
                    scope == null ? null : scope.wire,
                    "type",
                    type == null ? null : type.wire),
                null)));
  }

  /**
   * Daily mean concurrent players, last 12 months. When more than one filter is set, appid wins.
   * Example: {@code db.sceneHeatmap(null, Studios.VALVE, null)}.
   */
  public Heatmap sceneHeatmap(String tag, String studio, Long appid) {
    return stamp(
        new Heatmap(
            json(
                "sceneHeatmap",
                null,
                map(
                    "tag",
                    Checks.token(tag),
                    "studio",
                    Checks.token(studio),
                    "appid",
                    appid == null ? null : Checks.appId(appid, "appid")),
                null)));
  }

  /** Sale calendar. Example: {@code db.sales()}. */
  public DocList<SaleEvent> sales() {
    return stamp(DocList.of(json("sales", null, null, null), SaleEvent::new));
  }

  /** Current discounts for a region. Example: {@code db.deals(Country.US)}. */
  public DocList<Deal> deals(Country cc) {
    return stamp(
        DocList.of(
            json("deals", null, Map.of("cc", nullable(Checks.country(cc))), null), Deal::new));
  }

  /** Recent depot build IDs. Example: {@code db.updates()}. */
  public DocList<UpdateRow> updates() {
    return stamp(DocList.of(json("updates", null, null, null), UpdateRow::new));
  }

  /** No-edit statement. Example: {@code db.policy()}. */
  public Policy policy() {
    return stamp(new Policy(json("policy", null, null, null)));
  }

  /**
   * Title search. q is at most 80 characters. local skips the store fallback. Example: {@code
   * db.searchApps("counter", true)}.
   */
  public DocList<AppCard> searchApps(String q, Boolean local) {
    return stamp(
        DocList.of(
            json(
                "searchApps",
                null,
                map("q", Checks.optionalQuery(q), "local", Checks.flag(local)),
                null),
            AppCard::new));
  }

  /**
   * App card. cc adds regional price fields. Pass {@link Country#US}, not a raw code. Example:
   * {@code db.app(730L, Country.US)}.
   */
  public AppCard app(long id, Country cc) {
    return stamp(
        new AppCard(
            json(
                "app",
                Map.of("id", Checks.appId(id, "id")),
                Map.of("cc", nullable(Checks.country(cc))),
                null)));
  }

  /**
   * Current players for 1 to 20 titles. Unknown ids are omitted by the server. Example: {@code
   * db.appsPlayers(List.of(730L, 570L))}.
   */
  public DocList<PlayerSnapshot> appsPlayers(List<?> ids) {
    return stamp(
        DocList.of(
            json("appsPlayers", null, Map.of("ids", Checks.ids(ids)), null), PlayerSnapshot::new));
  }

  /** Same tags, similar review volume. Example: {@code db.similarApps(730L)}. */
  public DocList<AppCard> similarApps(long id) {
    return stamp(
        DocList.of(
            json("similarApps", Map.of("id", Checks.appId(id, "id")), null, null), AppCard::new));
  }

  /**
   * Player series. lite asks for the short shape. from and to are a pair, at most 7 days. Example:
   * {@code db.players(730L, true, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 7))}.
   */
  public PlayerSeries players(long id, Boolean lite, Object from, Object to) {
    Map<String, Object> query = new LinkedHashMap<>();
    query.put("lite", Checks.flag(lite));
    query.putAll(Checks.window(from, to));
    return stamp(
        new PlayerSeries(json("players", Map.of("id", Checks.appId(id, "id")), query, null)));
  }

  /** CCU rank and the chart update timer (5m, 15m, 1h, 4h). Example: {@code db.rank(730L)}. */
  public Rank rank(long id) {
    return stamp(new Rank(json("rank", Map.of("id", Checks.appId(id, "id")), null, null)));
  }

  /**
   * Player estimates. Pass a {@link Horizon} member, not a raw token. Example: {@code
   * db.forecast(730L, Horizon.DAYS_7)}.
   */
  public Forecast forecast(long id, Horizon horizon) {
    return stamp(
        new Forecast(
            json(
                "forecast",
                Map.of("id", Checks.appId(id, "id")),
                Map.of("horizon", nullable(horizon == null ? null : horizon.wire)),
                null)));
  }

  /** Regional prices. Example: {@code db.prices(730L)}. */
  public DocList<RegionalPrice> prices(long id) {
    return stamp(
        DocList.of(
            json("prices", Map.of("id", Checks.appId(id, "id")), null, null), RegionalPrice::new));
  }

  /**
   * Price history and historical low. cc is a {@link Country}. Example: {@code
   * db.priceHistory(730L, Country.US, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 7))}.
   */
  public PriceHistory priceHistory(long id, Country cc, Object from, Object to) {
    Map<String, Object> query = new LinkedHashMap<>();
    query.put("cc", Checks.country(cc));
    query.putAll(Checks.window(from, to));
    return stamp(
        new PriceHistory(json("priceHistory", Map.of("id", Checks.appId(id, "id")), query, null)));
  }

  /**
   * Depot build history. from and to are optional and inclusive. Example: {@code db.builds(730L,
   * LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 7))}.
   */
  public DocList<BuildRow> builds(long id, Object from, Object to) {
    return stamp(
        DocList.of(
            json("builds", Map.of("id", Checks.appId(id, "id")), Checks.window(from, to), null),
            BuildRow::new));
  }

  /** Public Steam news. Example: {@code db.news(730L)}. */
  public DocList<NewsItem> news(long id) {
    return stamp(
        DocList.of(json("news", Map.of("id", Checks.appId(id, "id")), null, null), NewsItem::new));
  }

  /**
   * Review summary. lang is a {@link Language}. {@link Language#EN} is English and is sent as
   * {@code english}. Example: {@code db.reviews(730L, Language.EN)}.
   */
  public Reviews reviews(long id, Language lang) {
    return stamp(
        new Reviews(
            json(
                "reviews",
                Map.of("id", Checks.appId(id, "id")),
                Map.of("lang", nullable(Checks.language(lang))),
                null)));
  }

  /** Region-locked SKUs. Example: {@code db.regions(730L)}. */
  public DocList<RegionSku> regions(long id) {
    return stamp(
        DocList.of(
            json("regions", Map.of("id", Checks.appId(id, "id")), null, null), RegionSku::new));
  }

  /** CSV dump. A 5-minute snapshot, not JSON. Example: {@code db.exportAppsCsv()}. */
  public String exportAppsCsv() {
    return text("exportAppsCsv", null, null);
  }

  /**
   * Studio names and title counts. The name column is the value for studio. Example: {@code
   * db.exportStudiosCsv()}.
   */
  public String exportStudiosCsv() {
    return text("exportStudiosCsv", null, null);
  }

  /**
   * Poll a busy-request ticket once. This does not loop. Prefer follow so ticketStatus can report
   * the wait. Example: {@code db.coalesce(status.ticket)}.
   */
  public CoalescePending coalesce(String ticket) {
    return stamp(
        new CoalescePending(json("coalesce", Map.of("ticket", Checks.ticket(ticket)), null, null)));
  }

  /**
   * Fingerprints for one title. Omit both ends for the last 7 days. Example: {@code
   * db.integrity(730L, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 7))}.
   */
  public DocList<FingerprintRow> integrity(long id, Object from, Object to) {
    return stamp(
        DocList.of(
            json("integrity", Map.of("id", Checks.appId(id, "id")), Checks.window(from, to), null),
            FingerprintRow::new));
  }

  /**
   * Fingerprints for one player count. Newest first, at most 100. Example: {@code
   * db.integrityForPlayers(730L, 1000L)}.
   */
  public DocList<FingerprintRow> integrityForPlayers(long id, long players) {
    return stamp(
        DocList.of(
            json(
                "integrityForPlayers",
                Map.of("id", Checks.appId(id, "id"), "players", Checks.appId(players, "players")),
                null,
                null),
            FingerprintRow::new));
  }

  /**
   * Check fingerprints or player samples. Pass {@link PlayerSample} values. At most 100. Example:
   * {@code db.verifyIntegrity(List.of(PlayerSample.fingerprint(fp), PlayerSample.of(730L, 1000L,
   * Instant.parse("2023-11-14T22:13:20Z"))))}.
   */
  public PlayerVerifyResponse verifyIntegrity(List<PlayerSample> items) {
    return stamp(
        new PlayerVerifyResponse(
            json("verifyIntegrity", null, null, Map.of("items", Checks.playerItems(items)))));
  }

  /**
   * Check build fingerprints. Pass {@link BuildSample} values. At most 100. Example: {@code
   * db.verifyBuilds(List.of(BuildSample.fingerprint(fp), BuildSample.of(730L, 731L, "public", 1L,
   * fp, Instant.parse("2023-11-14T22:13:20Z"))))}.
   */
  public BuildVerifyResponse verifyBuilds(List<BuildSample> items) {
    return stamp(
        new BuildVerifyResponse(
            json("verifyBuilds", null, null, Map.of("items", Checks.buildItems(items)))));
  }

  /**
   * CSV of fingerprints for the player series this API returns. Example: {@code
   * db.fingerprintsCsv(730L, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 7))}.
   */
  public String fingerprintsCsv(long id, Object from, Object to) {
    return text("fingerprintsCsv", Map.of("id", Checks.appId(id, "id")), Checks.window(from, to));
  }

  /**
   * CSV of fingerprints for the build history this API returns. Example: {@code
   * db.buildFingerprintsCsv(730L, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 7))}.
   */
  public String buildFingerprintsCsv(long id, Object from, Object to) {
    return text(
        "buildFingerprintsCsv", Map.of("id", Checks.appId(id, "id")), Checks.window(from, to));
  }

  private JsonNode json(String name, Map<String, ?> path, Map<String, ?> query, Object body) {
    Operations.Op spec = Operations.get(name);
    String rendered = Checks.fillPath(spec.path(), path);
    return finishJson(call(name, path, query, body, spec.csv()), rendered);
  }

  private JsonNode finishJson(Wire.Response response, String path) {
    if (response.status() == 202) throw Wire.busy(response.status(), response.text(), path);
    if (response.status() < 200 || response.status() >= 300) {
      throw Wire.httpError(response.status(), response.text(), path);
    }
    remember(response.headers());
    return Wire.parse(response.text(), response.status(), path);
  }

  private String text(String name, Map<String, ?> path, Map<String, ?> query) {
    Operations.Op spec = Operations.get(name);
    String rendered = Checks.fillPath(spec.path(), path);
    Wire.Response response = call(name, path, query, null, true);
    if (response.status() == 202) throw Wire.busy(response.status(), response.text(), rendered);
    if (response.status() < 200 || response.status() >= 300) {
      throw Wire.httpError(response.status(), response.text(), rendered);
    }
    remember(response.headers());
    return response.text();
  }

  private Wire.Response call(
      String name, Map<String, ?> path, Map<String, ?> query, Object body, boolean csv) {
    Operations.Op spec = Operations.get(name);
    String rendered = Checks.fillPath(spec.path(), path);
    gate.begin(name);
    Wire.Response response = request(spec.method(), rendered, query, body, csv);
    if (response.status() == 202 && follow) {
      String[] ticket = Wire.ticket(response.text());
      if (ticket[0].isEmpty()) throw Wire.busy(response.status(), response.text(), rendered);
      gate.waitFor(ticket[0], ticket[1]);
      return poll(ticket[0]);
    }
    if (response.status() == 202) {
      String[] ticket = Wire.ticket(response.text());
      if (!ticket[0].isEmpty()) gate.hand(ticket[0], ticket[1]);
    }
    return response;
  }

  private Wire.Response poll(String ticket) {
    String path = "/api/v1/coalesce/" + Checks.ticket(ticket);
    Wire.Response last = null;
    try {
      for (int attempt = 1; attempt <= attempts; attempt++) {
        if (attempt > 1) pause(path);
        gate.polled();
        Wire.Response response = request("GET", path, null, null, false);
        last = response;
        if (response.status() == 202 || Wire.pending(response.status(), response.text())) continue;
        if (response.status() < 200 || response.status() >= 300) {
          gate.open();
          throw Wire.httpError(response.status(), response.text(), path);
        }
        gate.ready();
        return response;
      }
      gate.open();
      throw Wire.busy(last.status(), last.text(), path);
    } catch (RuntimeException ex) {
      if (gate.ticketStatus().state == TicketState.WAITING) gate.open();
      throw ex;
    }
  }

  private void pause(String path) {
    try {
      gate.sleep(intervalMs);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      throw new LudoDbException("interrupted", 0, "interrupted", path, null);
    }
  }

  private void acquire(String path, Map<String, ?> query) {
    try {
      gate.before(path, query);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      throw new LudoDbException("interrupted", 0, "interrupted", path, null);
    }
  }

  private Wire.Response request(
      String method, String path, Map<String, ?> query, Object body, boolean csv) {
    acquire(path, query);
    Map<String, String> headers = new LinkedHashMap<>();
    headers.put("accept", csv ? "text/csv, application/json" : "application/json");
    if (userAgent != null) headers.put("user-agent", userAgent);
    String payload = null;
    if (body != null) {
      headers.put("content-type", "application/json");
      payload = Wire.write(body);
    }
    String url = baseUrl + path + Checks.query(query);
    try {
      Wire.Response response = transport.send(method, url, headers, payload);
      gate.after(response.status());
      return response;
    } catch (IOException ex) {
      String message = ex.getMessage();
      if (message == null || message.isBlank()) message = "request failed";
      throw new LudoDbException(message, 0, "transport", path, null);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      throw new LudoDbException("interrupted", 0, "interrupted", path, null);
    }
  }

  private static String cleanAgent(String userAgent) {
    String trimmed = userAgent.trim();
    if (trimmed.isEmpty()) throw new LudoDbValidationException("userAgent is empty");
    return trimmed;
  }

  private static String nullable(String value) {
    return value == null ? "" : value;
  }

  private static Map<String, Object> map(String k1, Object v1, String k2, Object v2) {
    Map<String, Object> out = new LinkedHashMap<>();
    out.put(k1, v1);
    out.put(k2, v2);
    return out;
  }

  private static Map<String, Object> map(
      String k1, Object v1, String k2, Object v2, String k3, Object v3) {
    Map<String, Object> out = map(k1, v1, k2, v2);
    out.put(k3, v3);
    return out;
  }
}
