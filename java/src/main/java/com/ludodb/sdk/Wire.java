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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

final class Wire {
  static final ObjectMapper JSON = new ObjectMapper();
  private static final Pattern TICKET = Pattern.compile("^[A-Za-z0-9_-]{1,128}$");

  Wire() {}

  record Response(int status, Map<String, String> headers, String text) {}

  interface Transport {
    Response send(String method, String url, Map<String, String> headers, String body)
        throws IOException, InterruptedException;
  }

  static final class JdkTransport implements Transport {
    private final HttpClient http;

    JdkTransport() {
      this(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build());
    }

    JdkTransport(HttpClient http) {
      this.http = http;
    }

    @Override
    public Response send(String method, String url, Map<String, String> headers, String body)
        throws IOException, InterruptedException {
      HttpRequest.Builder builder =
          HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(60));
      if (body == null) builder.method(method, HttpRequest.BodyPublishers.noBody());
      else builder.method(method, HttpRequest.BodyPublishers.ofString(body));
      headers.forEach(builder::header);
      HttpResponse<String> response =
          http.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
      Map<String, String> out = new LinkedHashMap<>();
      response
          .headers()
          .map()
          .forEach((key, values) -> out.put(key.toLowerCase(), String.join(", ", values)));
      return new Response(response.statusCode(), out, response.body());
    }
  }

  static JsonNode parse(String text, int status, String path) {
    try {
      return JSON.readTree(text);
    } catch (JsonProcessingException ex) {
      throw new LudoDbException("Response was not JSON", status, "invalid_json", path, text);
    }
  }

  static boolean pending(int status, String text) {
    if (status != 200) return false;
    try {
      JsonNode value = JSON.readTree(text);
      return value.isObject() && "pending".equals(textOrNull(value.get("status")));
    } catch (JsonProcessingException ex) {
      return false;
    }
  }

  static String[] ticket(String text) {
    String ticket = "";
    String poll = "";
    try {
      JsonNode value = JSON.readTree(text);
      if (value.isObject()) {
        if (value.get("ticket") != null && value.get("ticket").isTextual())
          ticket = value.get("ticket").asText();
        if (value.get("poll") != null && value.get("poll").isTextual())
          poll = value.get("poll").asText();
      }
    } catch (JsonProcessingException ex) {
      ticket = "";
    }
    if (!TICKET.matcher(ticket).matches()) return new String[] {"", poll};
    if (poll.isEmpty()) poll = "/api/v1/coalesce/" + ticket;
    return new String[] {ticket, poll};
  }

  static LudoDbException httpError(int status, String text, String path) {
    String fallback = "HTTP " + status;
    String message = fallback;
    String trimmed = text == null ? "" : text.trim();
    try {
      JsonNode value = JSON.readTree(text == null ? "" : text);
      if (value.isObject()) {
        JsonNode error = value.get("error");
        if (error != null && error.isTextual() && !error.asText().isEmpty())
          message = error.asText();
      }
    } catch (JsonProcessingException ex) {
      message = slice(trimmed);
    }
    if (message.equals(fallback) && !trimmed.isEmpty()) message = slice(trimmed);
    if (status == 429) return new LudoDbRateLimitException(message, path, text);
    String code = message.equals(fallback) ? "http_error" : message;
    return new LudoDbException(message, status, code, path, text);
  }

  static LudoDbBusyException busy(int status, String text, String path) {
    String[] ticket = ticket(text);
    return new LudoDbBusyException(
        "The server is busy. Poll the ticket.", path, ticket[0], ticket[1], status, text);
  }

  private static String textOrNull(JsonNode node) {
    return node != null && node.isTextual() ? node.asText() : null;
  }

  private static String slice(String text) {
    return text.length() > 500 ? text.substring(0, 500) : text;
  }

  static String write(Object value) {
    try {
      return JSON.writeValueAsString(value);
    } catch (JsonProcessingException ex) {
      throw new LudoDbValidationException("could not encode JSON");
    }
  }
}
