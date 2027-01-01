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

"""Public limits published with the API."""

DEFAULT_BASE_URL = "https://api.ludodb.com"

DISCLAIMER = (
    "LudoDB is an independent data catalog. It is not affiliated with, sponsored by, "
    "or endorsed by Valve Corporation, or any game developer, publisher, or rightsholder. "
    "Operator: Musical Pig LLC."
)

LIMITS = {
    "requests_per_minute": 120,
    "burst_per_10_seconds": 20,
    "distinct_titles_per_hour": 120,
    "cooldown_seconds": 10,
    "json_cache_seconds": 30,
    "csv_snapshot_minutes": 5,
    "search_max_chars": 80,
    "verify_max_items": 100,
    "apps_players_max_ids": 20,
}
