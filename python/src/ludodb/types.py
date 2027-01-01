"""TypedDict shapes for the examples in the OpenAPI document.

Extra JSON fields are preserved because responses are the parsed JSON values.
"""

from typing import TypedDict

TYPE_SOURCE = "openapi-examples"


class _Json(TypedDict, total=False):
    """Marker base. Concrete shapes are documentation for callers."""


class Health(_Json, total=False):
    ok: bool
    name: str
    operator: str
    operatorUrl: str
    slow: bool
