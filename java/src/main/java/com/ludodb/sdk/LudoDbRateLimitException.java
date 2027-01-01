package com.ludodb.sdk;

/** HTTP 429. Further requests are refused for 10 seconds. */
public final class LudoDbRateLimitException extends LudoDbException {
  public LudoDbRateLimitException(String message, String path, Object body) {
    super(message, 429, "rate_limit", path, body);
  }
}
