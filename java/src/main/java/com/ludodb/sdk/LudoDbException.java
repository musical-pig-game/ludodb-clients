package com.ludodb.sdk;

/** Error from the LudoDB API or from this client before a request is sent. */
public class LudoDbException extends RuntimeException {
  public final int status;
  public final String code;
  public final String path;
  public final Object body;

  public LudoDbException(String message, int status, String code, String path, Object body) {
    super(message);
    this.status = status;
    this.code = code;
    this.path = path;
    this.body = body;
  }
}
