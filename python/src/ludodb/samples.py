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

"""Verify payloads. Build these instead of a dict."""

from ludodb.errors import LudoDbValidationError
from ludodb.validate import as_epoch, fingerprint_hex, require_app_id

_MAKE = object()


class PlayerSample:
    """One item for ``verify_integrity``.

    ``fingerprint`` is a stored hash. ``of`` is the app id, player count, and sample time.
    Do not call the constructor. It is private.
    """

    def __init__(self, fingerprint, appid, players, epoch, token):
        if token is not _MAKE:
            raise LudoDbValidationError("use PlayerSample.fingerprint or PlayerSample.of")
        self._fingerprint = fingerprint
        self._appid = appid
        self._players = players
        self._epoch = epoch

    @classmethod
    def fingerprint(cls, value):
        """A stored fingerprint. 64 hex characters."""
        return cls(fingerprint_hex(value), None, None, None, _MAKE)

    @classmethod
    def of(cls, appid, players, when):
        """App id, player count, and unix seconds, ``date``, or ``datetime``."""
        return cls(
            None,
            require_app_id(appid),
            require_app_id(players, "players"),
            as_epoch(when),
            _MAKE,
        )

    def wire(self):
        if self._fingerprint is not None:
            return self._fingerprint
        return {"appid": self._appid, "players": self._players, "epochSecond": self._epoch}


class BuildSample:
    """One item for ``verify_builds``.

    ``fingerprint`` is a stored hash. ``of`` is the stored build fields.
    Do not call the constructor. It is private.
    """

    def __init__(self, fingerprint, appid, depot, branch, build_id, manifest, epoch, token):
        if token is not _MAKE:
            raise LudoDbValidationError("use BuildSample.fingerprint or BuildSample.of")
        self._fingerprint = fingerprint
        self._appid = appid
        self._depot = depot
        self._branch = branch
        self._build_id = build_id
        self._manifest = manifest
        self._epoch = epoch

    @classmethod
    def fingerprint(cls, value):
        """A stored fingerprint. 64 hex characters."""
        return cls(fingerprint_hex(value), None, None, None, None, None, None, _MAKE)

    @classmethod
    def of(cls, appid, depot, branch, build_id, manifest, when):
        """Stored build fields. ``when`` is unix seconds, ``date``, or ``datetime``."""
        if not isinstance(branch, str) or not isinstance(manifest, str):
            raise LudoDbValidationError("branch and manifest must be strings")
        return cls(
            None,
            require_app_id(appid),
            require_app_id(depot, "depot"),
            branch,
            require_app_id(build_id, "buildId"),
            manifest,
            as_epoch(when),
            _MAKE,
        )

    def wire(self):
        if self._fingerprint is not None:
            return self._fingerprint
        return {
            "appid": self._appid,
            "depot": self._depot,
            "branch": self._branch,
            "buildId": self._build_id,
            "manifest": self._manifest,
            "epochSecond": self._epoch,
        }


def normalize_player_items(items):
    return [_as_player(item) for item in _listed(items)]


def normalize_build_items(items):
    return [_as_build(item) for item in _listed(items)]


def _listed(items):
    if not isinstance(items, (list, tuple)) or not 1 <= len(items) <= 100:
        raise LudoDbValidationError("items must contain 1 to 100 entries")
    return items


def _as_player(item):
    if not isinstance(item, PlayerSample):
        raise LudoDbValidationError("verify item must be a PlayerSample")
    return item.wire()


def _as_build(item):
    if not isinstance(item, BuildSample):
        raise LudoDbValidationError("verify item must be a BuildSample")
    return item.wire()
