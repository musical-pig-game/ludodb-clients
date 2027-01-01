package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** Policy fields from the LudoDB API page. {@link #field} reads any other key. */
public final class Policy extends JsonDoc {
  public Policy(JsonNode raw) {
    super(
        raw,
        "statement",
        "chartsEdited",
        "publisherOptOut",
        "operator",
        "operatorUrl",
        "recentIngests");
  }

  public String statement() {
    return JsonValues.text(node(), "statement");
  }

  public Boolean chartsEdited() {
    return JsonValues.bool(node(), "chartsEdited");
  }

  public Boolean publisherOptOut() {
    return JsonValues.bool(node(), "publisherOptOut");
  }

  public String operator() {
    return JsonValues.text(node(), "operator");
  }

  public String operatorUrl() {
    return JsonValues.text(node(), "operatorUrl");
  }

  public List<Ingest> recentIngests() {
    return JsonValues.objects(node(), "recentIngests", Ingest::new);
  }
}
