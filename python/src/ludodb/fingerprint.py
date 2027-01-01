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

"""SHA-256 fingerprints documented by the public API."""

import hashlib


def player_fingerprint(appid, players, epoch_second):
    """SHA-256 hex of the UTF-8 string ``appid:players:epochSecond``."""
    return _sha256(f"{appid}:{players}:{epoch_second}")


def build_fingerprint(appid, depot, branch, build_id, manifest, epoch_second):
    """SHA-256 hex of ``appid:depot:branch:buildId:manifest:epochSecond``.

    ``manifest`` may be empty.
    """
    return _sha256(f"{appid}:{depot}:{branch}:{build_id}:{manifest}:{epoch_second}")


def _sha256(text):
    return hashlib.sha256(text.encode("utf-8")).hexdigest()
