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

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class Checks {
  static final String DEFAULT_BASE_URL = "https://api.ludodb.com";
  static final String DISCLAIMER =
      "LudoDB is an independent data catalog. It is not affiliated with, sponsored by, "
          + "or endorsed by Valve Corporation, or any game developer, publisher, or rightsholder. "
          + "Operator: Musical Pig LLC.";
  static final int SEARCH_MAX = 80;
  static final int VERIFY_MAX = 100;
  static final int IDS_MAX = 20;

  private static final Pattern DAY = Pattern.compile("^(\\d{4})-(\\d{2})-(\\d{2})$");
  private static final Pattern UNIX = Pattern.compile("^\\d+$");
  private static final Pattern HEX = Pattern.compile("^[0-9a-fA-F]{64}$");
  private static final Pattern TICKET = Pattern.compile("^[A-Za-z0-9_-]{1,128}$");

  Checks() {}

  static long appId(Object value, String label) {
    if (!(value instanceof Integer || value instanceof Long)) {
      throw new LudoDbValidationException(label + " must be a non-negative integer");
    }
    long number = value instanceof Integer ? ((Integer) value).longValue() : (Long) value;
    if (number < 0) throw new LudoDbValidationException(label + " must be a non-negative integer");
    return number;
  }

  static String country(Country value) {
    return value == null ? null : value.wire();
  }

  static String language(Language value) {
    return value == null ? null : value.wire();
  }

  static String token(Object value) {
    if (value == null) return null;
    if (!(value instanceof String)) throw new LudoDbValidationException("expected a string");
    String trimmed = ((String) value).trim();
    return trimmed.isEmpty() ? null : trimmed;
  }

  static String flag(Boolean value) {
    return Boolean.TRUE.equals(value) ? "1" : null;
  }

  static String optionalQuery(Object value) {
    String text = token(value);
    if (text == null) return null;
    if (text.codePointCount(0, text.length()) > SEARCH_MAX) {
      throw new LudoDbValidationException("q is at most " + SEARCH_MAX + " characters");
    }
    return text;
  }

  static Map<String, String> window(Object start, Object end) {
    if (start == null && end == null) return Map.of();
    String left = renderBound("from", start);
    String right = renderBound("to", end);
    if (left == null || right == null) {
      throw new LudoDbValidationException("from and to must be set together");
    }
    return Map.of("from", left, "to", right);
  }

  static String renderBound(String name, Object value) {
    if (value == null) return null;
    if (value instanceof String text) {
      String trimmed = text.trim();
      if (trimmed.isEmpty()) return null;
      bound(name, trimmed);
      return trimmed;
    }
    if (value instanceof LocalDate day) return day.toString();
    if (value instanceof Instant instant) return epochText(name, instant.getEpochSecond());
    if (value instanceof Date date) return epochText(name, date.toInstant().getEpochSecond());
    if (value instanceof Integer || value instanceof Long) {
      return epochText(name, ((Number) value).longValue());
    }
    throw new LudoDbValidationException(name + " must be unix seconds, YYYY-MM-DD, or a date");
  }

  private static String epochText(String name, long seconds) {
    if (seconds < 0) {
      throw new LudoDbValidationException(name + " must be unix seconds or YYYY-MM-DD");
    }
    return Long.toString(seconds);
  }

  private static void bound(String name, String value) {
    var day = DAY.matcher(value);
    if (day.matches()) {
      try {
        LocalDate.parse(value);
      } catch (DateTimeParseException ex) {
        throw new LudoDbValidationException(name + " is not a real UTC date");
      }
      return;
    }
    if (UNIX.matcher(value).matches()) return;
    throw new LudoDbValidationException(name + " must be unix seconds or YYYY-MM-DD");
  }

  static String name(Object value) {
    String text = token(value);
    if (text == null) throw new LudoDbValidationException("name is required");
    return text;
  }

  static String ticket(Object value) {
    if (!(value instanceof String) || !TICKET.matcher((String) value).matches()) {
      throw new LudoDbValidationException(
          "ticket must be 1-128 letters, digits, underscore, or hyphen");
    }
    return (String) value;
  }

  static String ids(List<?> ids) {
    if (ids == null || ids.isEmpty() || ids.size() > IDS_MAX) {
      throw new LudoDbValidationException("ids must contain 1 to " + IDS_MAX + " app ids");
    }
    List<String> parts = new ArrayList<>();
    for (Object id : ids) parts.add(Long.toString(appId(id, "id")));
    return String.join(",", parts);
  }

  static List<Object> playerItems(List<?> items) {
    List<Object> out = new ArrayList<>();
    for (Object item : limited(items)) {
      if (!(item instanceof PlayerSample sample)) {
        throw new LudoDbValidationException("verify item must be a PlayerSample");
      }
      out.add(sample.wire());
    }
    return out;
  }

  static List<Object> buildItems(List<?> items) {
    List<Object> out = new ArrayList<>();
    for (Object item : limited(items)) {
      if (!(item instanceof BuildSample sample)) {
        throw new LudoDbValidationException("verify item must be a BuildSample");
      }
      out.add(sample.wire());
    }
    return out;
  }

  private static List<?> limited(List<?> items) {
    if (items == null || items.isEmpty() || items.size() > VERIFY_MAX) {
      throw new LudoDbValidationException("items must contain 1 to " + VERIFY_MAX + " entries");
    }
    return items;
  }

  static String fingerprint(String value) {
    if (value == null || !HEX.matcher(value).matches()) {
      throw new LudoDbValidationException("fingerprint must be 64 hex characters");
    }
    return value.toLowerCase(Locale.ROOT);
  }

  static String fillPath(String template, Map<String, ?> params) {
    var matcher = Pattern.compile("\\{([^}]+)\\}").matcher(template);
    StringBuilder out = new StringBuilder();
    while (matcher.find()) {
      String key = matcher.group(1);
      Object value = params == null ? null : params.get(key);
      if (value == null) throw new LudoDbValidationException("missing path parameter " + key);
      matcher.appendReplacement(
          out,
          Matcher.quoteReplacement(
              URLEncoder.encode(String.valueOf(value), StandardCharsets.UTF_8)));
    }
    matcher.appendTail(out);
    return out.toString();
  }

  static String query(Map<String, ?> params) {
    if (params == null || params.isEmpty()) return "";
    StringBuilder out = new StringBuilder();
    for (var entry : params.entrySet()) {
      Object value = entry.getValue();
      if (value == null || "".equals(value)) continue;
      if (out.length() == 0) out.append('?');
      else out.append('&');
      out.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8));
      out.append('=');
      out.append(URLEncoder.encode(String.valueOf(value), StandardCharsets.UTF_8));
    }
    return out.toString();
  }

  static String base(String value) {
    URI uri;
    try {
      uri = URI.create(value);
    } catch (IllegalArgumentException ex) {
      throw new LudoDbValidationException("baseUrl is not a valid URL");
    }
    String scheme = uri.getScheme();
    if (scheme == null
        || (!scheme.equals("http") && !scheme.equals("https"))
        || uri.getHost() == null) {
      throw new LudoDbValidationException("baseUrl must be http or https");
    }
    if (uri.getUserInfo() != null)
      throw new LudoDbValidationException("baseUrl must not include credentials");
    String rawPath = uri.getRawPath();
    String text = uri.getScheme() + "://" + uri.getRawAuthority() + rawPath;
    while (text.endsWith("/")) text = text.substring(0, text.length() - 1);
    return text;
  }

  static Long headerInt(Map<String, String> headers, String name) {
    if (headers == null) return null;
    String raw = null;
    for (var entry : headers.entrySet()) {
      if (entry.getKey().equalsIgnoreCase(name)) raw = entry.getValue();
    }
    if (raw == null || raw.trim().isEmpty()) return null;
    String text = raw.trim();
    if (!text.chars().allMatch(Character::isDigit)) return null;
    try {
      long value = Long.parseLong(text);
      if (value > 9007199254740991L) return null;
      return value;
    } catch (NumberFormatException ex) {
      return null;
    }
  }

  static String contentSha(Map<String, String> headers) {
    if (headers == null) return null;
    String raw = null;
    for (var entry : headers.entrySet()) {
      if (entry.getKey() != null && entry.getKey().equalsIgnoreCase("x-content-sha256")) {
        raw = entry.getValue();
      }
    }
    if (raw == null) return null;
    String text = raw.trim().toLowerCase(Locale.ROOT);
    return text.matches("[0-9a-f]{64}") ? text : null;
  }
}
