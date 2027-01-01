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

"""Local checks. These match the limits published with the API."""

import re
from datetime import date, datetime, timezone
from urllib.parse import quote, urlencode

from ludodb.country import Country
from ludodb.errors import LudoDbValidationError
from ludodb.language import Language
from ludodb.limits import LIMITS
from ludodb.vocab import Horizon, Lookback, TagKind, TagScope

_DAY = re.compile(r"^(\d{4})-(\d{2})-(\d{2})$")
_UNIX = re.compile(r"^\d+$")
_HEX_64 = re.compile(r"^[0-9a-fA-F]{64}$")
_TICKET = re.compile(r"^[A-Za-z0-9_-]{1,128}$")


def require_app_id(value, label="id"):
    if isinstance(value, bool) or not isinstance(value, int) or value < 0:
        raise LudoDbValidationError(f"{label} must be a non-negative integer")
    return value


def require_epoch(value):
    return require_app_id(value, "epochSecond")


def token(value):
    if value is None:
        return None
    if not isinstance(value, str):
        raise LudoDbValidationError("expected a string")
    trimmed = value.strip()
    return trimmed or None


def flag(value):
    """True is sent as ``1``. False and omitted are not sent."""
    if value is True:
        return "1"
    if value is False or value is None:
        return None
    raise LudoDbValidationError("expected a boolean")


def optional_query(value):
    text = token(value)
    if text is None:
        return None
    if len(text) > LIMITS["search_max_chars"]:
        raise LudoDbValidationError(f"q is at most {LIMITS['search_max_chars']} characters")
    return text


def _member(value, kind, label):
    if value is None:
        return None
    if not isinstance(value, kind):
        raise LudoDbValidationError(f"{label} must be a {kind.__name__} value")
    return value.value


def optional_country(value):
    """``cc`` query value. Pass a :class:`Country` member, such as ``Country.US``."""
    if value is None:
        return None
    if not isinstance(value, Country):
        raise LudoDbValidationError("cc must be a Country value")
    return value.wire()


def optional_language(value):
    """``lang`` query value. ``Language.EN`` is sent as ``english``, not ``en``."""
    if value is None:
        return None
    if not isinstance(value, Language):
        raise LudoDbValidationError("lang must be a Language value")
    return value.wire()


def optional_days(days):
    if days is None:
        return None
    if not isinstance(days, Lookback):
        raise LudoDbValidationError("days must be a Lookback value")
    return days.wire()


def optional_horizon(horizon):
    text = _member(horizon, Horizon, "horizon")
    return None if text is None else text


def optional_scope(scope):
    return _member(scope, TagScope, "scope")


def optional_kind(kind):
    return _member(kind, TagKind, "type")


def optional_window(start, end):
    if start is None and end is None:
        return {}
    left = render_bound("from", start)
    right = render_bound("to", end)
    if not left or not right:
        raise LudoDbValidationError("from and to must be set together")
    return {"from": left, "to": right}


def render_bound(name, value):
    """A window end: ``YYYY-MM-DD``, unix seconds, ``date``, or ``datetime``."""
    if value is None:
        return None
    if isinstance(value, str):
        text = value.strip()
        if not text:
            return None
        _check_bound(name, text)
        return text
    if isinstance(value, bool):
        raise LudoDbValidationError(f"{name} must be unix seconds, YYYY-MM-DD, or a date")
    if isinstance(value, int):
        if value < 0:
            raise LudoDbValidationError(f"{name} must be unix seconds or YYYY-MM-DD")
        return str(value)
    if isinstance(value, datetime):
        when = value.astimezone(timezone.utc) if value.tzinfo else value.replace(tzinfo=timezone.utc)
        seconds = int(when.timestamp())
        if seconds < 0:
            raise LudoDbValidationError(f"{name} must be unix seconds or YYYY-MM-DD")
        return str(seconds)
    if isinstance(value, date):
        return value.isoformat()
    raise LudoDbValidationError(f"{name} must be unix seconds, YYYY-MM-DD, or a date")


def as_epoch(value):
    """Unix seconds for a sample. A ``date`` is midnight UTC. A ``datetime`` is that instant."""
    if isinstance(value, bool):
        raise LudoDbValidationError("epochSecond must be a non-negative integer or a date")
    if isinstance(value, int):
        return require_epoch(value)
    if isinstance(value, datetime):
        when = value.astimezone(timezone.utc) if value.tzinfo else value.replace(tzinfo=timezone.utc)
        return require_epoch(int(when.timestamp()))
    if isinstance(value, date):
        when = datetime(value.year, value.month, value.day, tzinfo=timezone.utc)
        return require_epoch(int(when.timestamp()))
    raise LudoDbValidationError("epochSecond must be a non-negative integer or a date")


def _check_bound(name, value):
    day = _DAY.fullmatch(value)
    if day:
        try:
            date(int(day.group(1)), int(day.group(2)), int(day.group(3)))
        except ValueError as exc:
            raise LudoDbValidationError(f"{name} is not a real UTC date") from exc
        return
    if _UNIX.fullmatch(value):
        return
    raise LudoDbValidationError(f"{name} must be unix seconds or YYYY-MM-DD")


def require_name(name):
    text = token(name)
    if not text:
        raise LudoDbValidationError("name is required")
    return text


def require_ticket(ticket):
    if not isinstance(ticket, str) or not _TICKET.fullmatch(ticket):
        raise LudoDbValidationError("ticket must be 1-128 letters, digits, underscore, or hyphen")
    return ticket


def normalize_ids(ids):
    if not isinstance(ids, (list, tuple)) or not 1 <= len(ids) <= LIMITS["apps_players_max_ids"]:
        raise LudoDbValidationError(f"ids must contain 1 to {LIMITS['apps_players_max_ids']} app ids")
    return ",".join(str(require_app_id(item)) for item in ids)


def fingerprint_hex(value):
    if not isinstance(value, str) or not _HEX_64.fullmatch(value):
        raise LudoDbValidationError("fingerprint must be 64 hex characters")
    return value.lower()


def fill_path(template, params):
    def replacer(match):
        key = match.group(1)
        if key not in params or params[key] is None:
            raise LudoDbValidationError(f"missing path parameter {key}")
        return quote(str(params[key]), safe="")

    return re.sub(r"\{([^}]+)\}", replacer, template)


def build_query(query):
    if not query:
        return ""
    pairs = []
    for key, value in query.items():
        if value is None or value == "":
            continue
        pairs.append((key, str(value)))
    if not pairs:
        return ""
    return "?" + urlencode(pairs)


def normalize_base(value):
    from urllib.parse import urlsplit, urlunsplit

    try:
        parts = urlsplit(value)
    except ValueError as exc:
        raise LudoDbValidationError("baseUrl is not a valid URL") from exc
    if parts.scheme not in ("http", "https") or not parts.netloc:
        raise LudoDbValidationError("baseUrl must be http or https")
    if parts.username or parts.password:
        raise LudoDbValidationError("baseUrl must not include credentials")
    text = urlunsplit((parts.scheme, parts.netloc, parts.path, "", ""))
    return text[:-1] if text.endswith("/") else text


def header_int(headers, name):
    raw = headers.get(name.lower())
    if raw is None or str(raw).strip() == "":
        return None
    text = str(raw).strip()
    if not text.isdigit():
        return None
    value = int(text)
    if value > 2**53 - 1:
        return None
    return value


def content_sha(headers):
    if not headers:
        return None
    raw = None
    for key, value in headers.items():
        if str(key).lower() == "x-content-sha256":
            raw = value
    if raw is None:
        return None
    text = str(raw).strip().lower()
    if len(text) != 64 or any(ch not in "0123456789abcdef" for ch in text):
        return None
    return text
