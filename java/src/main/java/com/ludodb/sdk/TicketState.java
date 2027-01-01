package com.ludodb.sdk;

/** Coalesce ticket on this client. */
public enum TicketState {
  /** The latest call was not ticketed. */
  IDLE,

  /** The client is polling. */
  WAITING,

  /** The body arrived. */
  READY,

  /** The ticket is yours to poll, or the poll stopped. */
  OPEN
}
