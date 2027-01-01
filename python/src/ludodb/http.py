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

"""HTTP wire types and the default urllib transport."""

import json
from urllib.error import HTTPError
from urllib.request import Request, urlopen

from ludodb.errors import LudoDbBusyError, LudoDbError, LudoDbRateLimitError

_TICKET = __import__("re").compile(r"^[A-Za-z0-9_-]{1,128}$")


def urllib_transport(method, url, headers, body):
    data = None if body is None else body.encode("utf-8")
    request = Request(url, data=data, headers=dict(headers), method=method)
    try:
        with urlopen(request, timeout=60) as response:
            payload = response.read().decode("utf-8")
            return response.status, _headers(response.headers), payload
    except HTTPError as exc:
        payload = exc.read().decode("utf-8")
        return exc.code, _headers(exc.headers), payload


def _headers(raw):
    return {key.lower(): value for key, value in raw.items()}


def parse_json(text, status, path):
    try:
        return json.loads(text)
    except json.JSONDecodeError as exc:
        raise LudoDbError("Response was not JSON", status, "invalid_json", path, text) from exc


def is_pending(status, text):
    if status != 200:
        return False
    try:
        value = json.loads(text)
    except json.JSONDecodeError:
        return False
    return isinstance(value, dict) and value.get("status") == "pending"


def read_ticket(text):
    ticket = ""
    poll = ""
    try:
        value = json.loads(text)
    except json.JSONDecodeError:
        value = None
    if isinstance(value, dict):
        if isinstance(value.get("ticket"), str):
            ticket = value["ticket"]
        if isinstance(value.get("poll"), str):
            poll = value["poll"]
    if not _TICKET.fullmatch(ticket):
        return "", poll
    return ticket, poll or f"/api/v1/coalesce/{ticket}"


def http_error(status, text, path):
    fallback = f"HTTP {status}"
    message = fallback
    trimmed = text.strip()
    try:
        value = json.loads(text)
    except json.JSONDecodeError:
        if trimmed:
            message = trimmed[:500]
    else:
        if isinstance(value, dict):
            error = value.get("error")
            if isinstance(error, str) and error:
                message = error
    if message == fallback and trimmed:
        message = trimmed[:500]
    if status == 429:
        return LudoDbRateLimitError(message, path, text)
    code = "http_error" if message == fallback else message
    return LudoDbError(message, status, code, path, text)


def busy_error(status, text, path):
    ticket, poll = read_ticket(text)
    return LudoDbBusyError("The server is busy. Poll the ticket.", path, ticket, poll, status, text)
