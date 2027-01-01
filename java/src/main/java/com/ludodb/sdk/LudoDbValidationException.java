package com.ludodb.sdk;

/** The call was rejected locally. Nothing was sent. */
public final class LudoDbValidationException extends LudoDbException {
  public LudoDbValidationException(String message) {
    super(message, 0, "validation", "", null);
  }
}
