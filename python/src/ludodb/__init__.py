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

"""Client for the LudoDB public API. Not affiliated with Valve Corporation."""

from ludodb.client import LudoDb
from ludodb.country import Country
from ludodb.errors import LudoDbBusyError, LudoDbError, LudoDbRateLimitError, LudoDbValidationError
from ludodb.fingerprint import build_fingerprint, player_fingerprint
from ludodb.http import urllib_transport
from ludodb.language import Language
from ludodb.limits import DEFAULT_BASE_URL, DISCLAIMER, LIMITS
from ludodb.models import (
    AppCard,
    BuildRow,
    BuildVerifyResponse,
    BuildVerifyResult,
    CatalogCcu,
    CatalogCounts,
    ChartDealRow,
    CoalescePending,
    Deal,
    DocList,
    FingerprintRow,
    Forecast,
    ForecastLines,
    ForecastModel,
    ForecastPeak,
    GapFill,
    Health,
    Heatmap,
    HeatmapDay,
    Ingest,
    JsonDoc,
    LookupRow,
    MoverRow,
    NewReleaseRow,
    NewsItem,
    PlayerSeries,
    PlayerSnapshot,
    PlayerVerifyResponse,
    PlayerVerifyResult,
    Policy,
    PriceHistory,
    Pulse,
    PulseCard,
    Rank,
    RegionalPrice,
    RegionSku,
    ReviewBucket,
    Reviews,
    SaleEvent,
    SeriesPoint,
    SteamFlag,
    StudioResult,
    TagChart,
    TagRollup,
    TagSegment,
    TrackedChart,
    TrackedTitle,
    UpcomingRow,
    UpdateRow,
)
from ludodb.operations import OPERATIONS
from ludodb.samples import BuildSample, PlayerSample
from ludodb.studios import Studios
from ludodb.types import TYPE_SOURCE
from ludodb.version import VERSION
from ludodb.vocab import Horizon, Lookback, OnLimit, TagKind, TagScope, TicketState

__all__ = [
    "BuildSample",
    "Country",
    "DEFAULT_BASE_URL",
    "DISCLAIMER",
    "Horizon",
    "LIMITS",
    "Language",
    "Lookback",
    "OnLimit",
    "OPERATIONS",
    "PlayerSample",
    "TYPE_SOURCE",
    "DocList",
    "JsonDoc",
    "StudioResult",
    "SteamFlag",
    "CatalogCounts",
    "PulseCard",
    "SeriesPoint",
    "LookupRow",
    "MoverRow",
    "NewReleaseRow",
    "ChartDealRow",
    "UpcomingRow",
    "TrackedTitle",
    "TagSegment",
    "TagRollup",
    "HeatmapDay",
    "SaleEvent",
    "Deal",
    "UpdateRow",
    "Ingest",
    "PlayerSnapshot",
    "GapFill",
    "ForecastPeak",
    "ForecastModel",
    "ForecastLines",
    "ReviewBucket",
    "RegionalPrice",
    "BuildRow",
    "NewsItem",
    "RegionSku",
    "FingerprintRow",
    "PlayerVerifyResult",
    "BuildVerifyResult",
    "AppCard",
    "Health",
    "Pulse",
    "CatalogCcu",
    "TrackedChart",
    "TagChart",
    "Heatmap",
    "Policy",
    "PlayerSeries",
    "Rank",
    "Forecast",
    "PriceHistory",
    "Reviews",
    "CoalescePending",
    "PlayerVerifyResponse",
    "BuildVerifyResponse",
    "Studios",
    "TagKind",
    "TagScope",
    "TicketState",
    "VERSION",
    "LudoDb",
    "LudoDbBusyError",
    "LudoDbError",
    "LudoDbRateLimitError",
    "LudoDbValidationError",
    "build_fingerprint",
    "player_fingerprint",
    "urllib_transport",
]
