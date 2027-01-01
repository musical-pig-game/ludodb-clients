package com.ludodb.sdk;

/** What the local gate does when the next call does not fit. */
public enum OnLimit {
  /** Sleep until the call fits, then send it. */
  WAIT,

  /** Refuse before the request is sent. */
  THROW
}
