# SPDX-License-Identifier: Apache-2.0
#
# Copyright 2027 Musical Pig LLC
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.

"""Errors from the LudoDB API or from this client before a request is sent."""


class LudoDbError(Exception):
    def __init__(self, message, status, code, path, body=None):
        super().__init__(message)
        self.status = status
        self.code = code
        self.path = path
        self.body = body


class LudoDbRateLimitError(LudoDbError):
    """HTTP 429. Further requests are refused for 10 seconds."""

    def __init__(self, message, path, body=None):
        super().__init__(message, 429, "rate_limit", path, body)


class LudoDbBusyError(LudoDbError):
    """HTTP 202, or a coalesce poll that did not finish."""

    def __init__(self, message, path, ticket, poll, status=202, body=None):
        super().__init__(message, status, "busy", path, body)
        self.ticket = ticket
        self.poll = poll


class LudoDbValidationError(LudoDbError):
    """The call was rejected locally. Nothing was sent."""

    def __init__(self, message):
        super().__init__(message, 0, "validation", "")
