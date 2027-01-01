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
