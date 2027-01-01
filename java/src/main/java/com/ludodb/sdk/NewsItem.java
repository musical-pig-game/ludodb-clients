package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;

/** NewsItem fields from the LudoDB API page. {@link #field} reads any other key. */
public final class NewsItem extends JsonDoc {
  public NewsItem(JsonNode raw) {
    super(raw, "gid", "title", "url", "at", "feed");
  }

  public String gid() {
    return JsonValues.text(node(), "gid");
  }

  public String title() {
    return JsonValues.text(node(), "title");
  }

  public String url() {
    return JsonValues.text(node(), "url");
  }

  public String at() {
    return JsonValues.text(node(), "at");
  }

  public String feed() {
    return JsonValues.text(node(), "feed");
  }
}
