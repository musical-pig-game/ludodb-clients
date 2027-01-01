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
