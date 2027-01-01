"""Closed values the client sends or reports.

Dates, title ids, and other live catalog data stay as plain values.
The wire string lives on the member. Call sites use the member, not the string.
"""

from enum import Enum


class OnLimit(Enum):
    """What the local gate does when the next call does not fit."""

    WAIT = "wait"
    THROW = "throw"


class TicketState(Enum):
    """Coalesce ticket on this client."""

    IDLE = "idle"
    WAITING = "waiting"
    READY = "ready"
    OPEN = "open"


class Lookback(Enum):
    """Released-title lookback. ``value`` is the query number."""

    DAYS_7 = 7
    DAYS_30 = 30
    DAYS_90 = 90
    DAYS_182 = 182
    DAYS_365 = 365

    def wire(self):
        """Query value, such as ``90``."""
        return str(self.value)


class Horizon(Enum):
    """Forecast window. ``value`` is the query token."""

    HOURS_24 = "24h"
    DAYS_7 = "7d"
    DAYS_14 = "14d"
    DAYS_21 = "21d"
    DAYS_30 = "30d"


class TagScope(Enum):
    """Tag chart set. Omit it for the player ladder."""

    CATALOG = "catalog"


class TagKind(Enum):
    """Tag chart kind. Omit it for store tags."""

    USER = "user"
