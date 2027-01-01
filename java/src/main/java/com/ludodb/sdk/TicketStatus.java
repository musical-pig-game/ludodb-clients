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

/**
 * Latest coalesce ticket on one client.
 *
 * <p>{@link TicketState#IDLE} means the latest call was not ticketed. {@link TicketState#WAITING}
 * means the client is polling. {@link TicketState#READY} means the body arrived. {@link
 * TicketState#OPEN} means the ticket is yours to poll, or the poll stopped.
 */
public final class TicketStatus {
  public final boolean ticketed;

  /** Ticket id, or null when the call was not ticketed. */
  public final String ticket;

  /** Poll path, or null. The client only polls its own base URL. */
  public final String poll;

  /** Operation name, such as {@code studio}. Null before the first call. */
  public final String operation;

  /** Milliseconds spent on the ticket. While {@code waiting}, this is the time so far. */
  public final long waitingMs;

  /** How many times this ticket has been polled. */
  public final int polls;

  /**
   * {@link TicketState#IDLE}, {@link TicketState#WAITING}, {@link TicketState#READY}, or {@link
   * TicketState#OPEN}.
   */
  public final TicketState state;

  public TicketStatus(
      boolean ticketed,
      String ticket,
      String poll,
      String operation,
      long waitingMs,
      int polls,
      TicketState state) {
    this.ticketed = ticketed;
    this.ticket = ticket;
    this.poll = poll;
    this.operation = operation;
    this.waitingMs = waitingMs;
    this.polls = polls;
    this.state = state;
  }
}
