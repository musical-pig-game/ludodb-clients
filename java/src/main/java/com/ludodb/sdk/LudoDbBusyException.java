package com.ludodb.sdk;

/** HTTP 202, or a coalesce poll that did not finish. */
public final class LudoDbBusyException extends LudoDbException {
  public final String ticket;
  public final String poll;

  public LudoDbBusyException(
      String message, String path, String ticket, String poll, int status, Object body) {
    super(message, status, "busy", path, body);
    this.ticket = ticket;
    this.poll = poll;
  }
}
