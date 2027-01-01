#!/usr/bin/env python3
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

"""Generate response wrappers from the public API page on feat/api-docs-accuracy.

The page prints a TypeScript type beside each example (`exampleType` / `responseType`
in src/lib/catalog/api-examples.ts). These classes read those fields. `field` and
`missed` return keys that type does not name. CSV stays a string.
"""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

# type tags: s b l d u  obj:Name  [s] [l] [u] [Name]
# l = integral number, d = fractional number, u = unknown[]

FIELDS = {
    "SteamFlag": [("exhausted", "b")],
    "CatalogCounts": [("titles", "l"), ("limit", "l"), ("priced", "l")],
    "PulseCard": [("appid", "l"), ("name", "s"), ("currentPlayers", "l")],
    "SeriesPoint": [("t", "l"), ("v", "l")],
    "LookupRow": [
        ("appid", "l"),
        ("name", "s"),
        ("headerImage", "s"),
        ("hits", "l"),
        ("firstAt", "s"),
        ("lastAt", "s"),
        ("hours", "l"),
        ("peakHourHits", "l"),
    ],
    "MoverRow": [
        ("appid", "l"),
        ("name", "s"),
        ("headerImage", "s"),
        ("currentPlayers", "l"),
        ("expected", "l"),
        ("residualPct", "d"),
        ("delta24h", "l"),
        ("steamDeck", "s"),
        ("mature", "b"),
        ("reviewPositive", "l"),
        ("reviewNegative", "l"),
        ("reviewDelta", "l"),
    ],
    "NewReleaseRow": [("appid", "l"), ("name", "s"), ("releaseDate", "s"), ("currentPlayers", "l")],
    "ChartDealRow": [("appid", "l"), ("name", "s"), ("priceCents", "l"), ("priceInitialCents", "l")],
    "UpcomingRow": [("appid", "l"), ("name", "s"), ("comingSoon", "b"), ("releaseDate", "s")],
    "TrackedTitle": [("appid", "l"), ("name", "s"), ("currentPlayers", "l")],
    "TagSegment": [("name", "s"), ("titles", "l"), ("share", "d")],
    "TagRollup": [("name", "s"), ("titles", "l"), ("share", "d"), ("rest", "l"), ("segments", "[TagSegment]")],
    "HeatmapDay": [("date", "s"), ("mean", "l"), ("peak", "l")],
    "SaleEvent": [("name", "s"), ("kind", "s"), ("starts", "s"), ("ends", "s"), ("source", "s")],
    "Deal": [
        ("appid", "l"),
        ("name", "s"),
        ("cc", "s"),
        ("currency", "s"),
        ("cents", "l"),
        ("initialCents", "l"),
        ("discount", "l"),
    ],
    "UpdateRow": [("appid", "l"), ("name", "s"), ("buildId", "l"), ("branch", "s"), ("at", "s")],
    "Ingest": [("kind", "s"), ("count", "l"), ("fingerprint", "s"), ("note", "s"), ("at", "s")],
    "PlayerSnapshot": [("appid", "l"), ("current", "l"), ("sampledAt", "s")],
    "GapFill": [("active", "b"), ("since", "s"), ("series", "[SeriesPoint]")],
    "ForecastPeak": [("t", "l"), ("v", "l")],
    "ForecastModel": [
        ("now", "l"),
        ("daily", "l"),
        ("sigma", "l"),
        ("mapePct", "d"),
        ("season", "s"),
        ("trajectory", "s"),
        ("kind", "s"),
    ],
    "ForecastLines": [
        ("fit", "[SeriesPoint]"),
        ("low", "[SeriesPoint]"),
        ("likely", "[SeriesPoint]"),
        ("high", "[SeriesPoint]"),
        ("tags", "[SeriesPoint]"),
    ],
    "ReviewBucket": [("desc", "s"), ("total", "l"), ("positive", "l"), ("negative", "l")],
    "RegionalPrice": [
        ("cc", "s"),
        ("currency", "s"),
        ("cents", "l"),
        ("initialCents", "l"),
        ("discount", "l"),
        ("sampledAt", "s"),
    ],
    "BuildRow": [
        ("buildId", "l"),
        ("branch", "s"),
        ("description", "s"),
        ("timeUpdated", "s"),
        ("depot", "l"),
        ("manifest", "s"),
        ("epochSecond", "l"),
        ("fingerprint", "s"),
    ],
    "NewsItem": [("gid", "s"), ("title", "s"), ("url", "s"), ("at", "s"), ("feed", "s")],
    "RegionSku": [("cc", "s"), ("available", "b"), ("reason", "s")],
    "FingerprintRow": [
        ("fingerprint", "s"),
        ("appid", "l"),
        ("players", "l"),
        ("epochSecond", "l"),
        ("at", "s"),
        ("note", "s"),
    ],
    "PlayerVerifyResult": [
        ("valid", "b"),
        ("fingerprint", "s"),
        ("appid", "l"),
        ("players", "l"),
        ("epochSecond", "l"),
        ("at", "s"),
        ("note", "s"),
    ],
    "BuildVerifyResult": [
        ("valid", "b"),
        ("fingerprint", "s"),
        ("appid", "l"),
        ("depot", "l"),
        ("branch", "s"),
        ("buildId", "l"),
        ("manifest", "s"),
        ("epochSecond", "l"),
        ("at", "s"),
        ("note", "s"),
    ],
}

# App card is the catalog example, plus dlc and editions from catalog lite.
FIELDS["AppCard"] = [
    ("appid", "l"),
    ("name", "s"),
    ("type", "s"),
    ("headerImage", "s"),
    ("developers", "s"),
    ("publishers", "s"),
    ("free", "b"),
    ("mature", "b"),
    ("requiredAge", "l"),
    ("tags", "[s]"),
    ("currentPlayers", "l"),
    ("peakAll", "l"),
    ("peak24h", "l"),
    ("delta24h", "l"),
    ("reviewPositive", "l"),
    ("reviewNegative", "l"),
    ("releaseDate", "s"),
    ("comingSoon", "b"),
    ("shortDescription", "s"),
    ("usCents", "l"),
    ("usInitialCents", "l"),
    ("usLowCents", "l"),
    ("steamDeck", "s"),
    ("steamAi", "b"),
    ("dlc", "[u]"),
    ("editions", "[u]"),
]

OBJECTS = {
    "Health": [
        ("ok", "b"),
        ("name", "s"),
        ("operator", "s"),
        ("operatorUrl", "s"),
        ("steam", "obj:SteamFlag"),
        ("slow", "b"),
        ("catalog", "obj:CatalogCounts"),
        ("notices", "[u]"),
    ],
    "Pulse": [
        ("comingSoon", "[PulseCard]"),
        ("updated", "[PulseCard]"),
        ("mostPlayed", "[PulseCard]"),
        ("topRated", "[PulseCard]"),
        ("deals", "[PulseCard]"),
        ("gems", "[PulseCard]"),
        ("moving", "[PulseCard]"),
        ("week", "[PulseCard]"),
    ],
    "CatalogCcu": [("current", "l"), ("sampledAt", "s"), ("series", "[SeriesPoint]")],
    "TrackedChart": [("counts", "[l]"), ("titles", "[TrackedTitle]")],
    "TagChart": [("titles", "l"), ("tags", "[TagRollup]")],
    "Heatmap": [
        ("label", "s"),
        ("titles", "l"),
        ("from", "s"),
        ("to", "s"),
        ("days", "[HeatmapDay]"),
    ],
    "Policy": [
        ("statement", "s"),
        ("chartsEdited", "b"),
        ("publisherOptOut", "b"),
        ("operator", "s"),
        ("operatorUrl", "s"),
        ("recentIngests", "[Ingest]"),
    ],
    "PlayerSeries": [
        ("appid", "l"),
        ("current", "l"),
        ("peak24h", "l"),
        ("peakAll", "l"),
        ("intervalMs", "l"),
        ("sampledAt", "s"),
        ("steam", "obj:SteamFlag"),
        ("gapFill", "obj:GapFill"),
        ("onLadder", "b"),
        ("rank", "l"),
        ("ladderMs", "l"),
        ("series", "[SeriesPoint]"),
    ],
    "Rank": [("appid", "l"), ("rank", "l"), ("onLadder", "b"), ("ladderMs", "l"), ("band", "s")],
    "Forecast": [
        ("ok", "b"),
        ("horizonHours", "l"),
        ("lines", "obj:ForecastLines"),
        ("mapePct", "d"),
        ("missPct", "d"),
        ("trajectory", "s"),
        ("peak", "obj:ForecastPeak"),
        ("model", "obj:ForecastModel"),
    ],
    "PriceHistory": [
        ("appid", "l"),
        ("cc", "s"),
        ("lowCents", "l"),
        ("lowAt", "s"),
        ("series", "[SeriesPoint]"),
    ],
    "Reviews": [
        ("recent", "obj:ReviewBucket"),
        ("language", "obj:ReviewBucket"),
        ("languageCode", "s"),
        ("languageLabel", "s"),
    ],
    "CoalescePending": [("status", "s"), ("ticket", "s")],
    "PlayerVerifyResponse": [("results", "[PlayerVerifyResult]")],
    "BuildVerifyResponse": [("results", "[BuildVerifyResult]")],
}

ARRAYS = {
    "AppCard": "AppCard",
    "PulseCard": "PulseCard",
    "LookupRow": "LookupRow",
    "MoverRow": "MoverRow",
    "NewReleaseRow": "NewReleaseRow",
    "ChartDealRow": "ChartDealRow",
    "UpcomingRow": "UpcomingRow",
    "SaleEvent": "SaleEvent",
    "Deal": "Deal",
    "UpdateRow": "UpdateRow",
    "PlayerSnapshot": "PlayerSnapshot",
    "RegionalPrice": "RegionalPrice",
    "BuildRow": "BuildRow",
    "NewsItem": "NewsItem",
    "RegionSku": "RegionSku",
    "FingerprintRow": "FingerprintRow",
}

ORDER = list(FIELDS) + list(OBJECTS)


def snake(name):
    out = []
    for ch in name:
        if ch.isupper() and out:
            out.append("_")
        out.append(ch.lower())
    return "".join(out)


def py_name(name):
    text = snake(name)
    if text in {"from", "type", "class", "in", "is"}:
        return text + "_"
    return text


def pascal(name):
    return name[0].upper() + name[1:]


def keys(fields):
    return [name for name, _ in fields]


def sample(kind):
    if kind == "s":
        return "s"
    if kind == "b":
        return True
    if kind == "l":
        return 3
    if kind == "d":
        return 1.5
    if kind == "[s]":
        return ["s"]
    if kind == "[l]":
        return [3]
    if kind == "[u]":
        return ["u"]
    if kind.startswith("[") and kind.endswith("]"):
        return [sample_obj(kind[1:-1])]
    if kind.startswith("obj:"):
        return sample_obj(kind[4:])
    raise SystemExit(kind)


def sample_obj(name):
    fields = FIELDS.get(name) or OBJECTS[name]
    body = {key: sample(kind) for key, kind in fields}
    body["extra"] = True
    return body


def java_type(kind):
    return {
        "s": "String",
        "b": "Boolean",
        "l": "Long",
        "d": "Double",
        "[s]": "List<String>",
        "[l]": "List<Long>",
        "[u]": "List<JsonNode>",
    }.get(kind) or (
        f"List<{kind[1:-1]}>" if kind.startswith("[") else kind.split(":", 1)[1]
    )


def java_call(kind, key):
    if kind == "s":
        return f'return JsonValues.text(node(), "{key}");'
    if kind == "b":
        return f'return JsonValues.bool(node(), "{key}");'
    if kind == "l":
        return f'return JsonValues.lng(node(), "{key}");'
    if kind == "d":
        return f'return JsonValues.dbl(node(), "{key}");'
    if kind == "[s]":
        return f'return JsonValues.strings(node(), "{key}");'
    if kind == "[l]":
        return f'return JsonValues.longs(node(), "{key}");'
    if kind == "[u]":
        return f'return JsonValues.unknown(node(), "{key}");'
    if kind.startswith("obj:"):
        name = kind.split(":", 1)[1]
        return f'return JsonValues.obj(node(), "{key}", {name}::new);'
    name = kind[1:-1]
    return f'return JsonValues.objects(node(), "{key}", {name}::new);'


def emit_java():
    folder = ROOT / "java/src/main/java/com/ludodb/sdk"
    for name in ORDER:
        fields = FIELDS.get(name) or OBJECTS[name]
        known = ", ".join(f'"{key}"' for key in keys(fields))
        methods = []
        needs_list = False
        needs_node = True
        for key, kind in fields:
            if kind.startswith("[") or kind == "[u]":
                needs_list = True
            methods.append(
                f"  public {java_type(kind)} {key}() {{\n    {java_call(kind, key)}\n  }}\n"
            )
        imports = ["import com.fasterxml.jackson.databind.JsonNode;"]
        if needs_list:
            imports.append("import java.util.List;")
        text = (
            "package com.ludodb.sdk;\n\n"
            + "\n".join(imports)
            + "\n\n"
            + f"/** {name} fields from the LudoDB API page. {{@link #field}} reads any other key. */\n"
            + f"public final class {name} extends JsonDoc {{\n"
            + f"  public {name}(JsonNode raw) {{\n    super(raw, {known});\n  }}\n\n"
            + "\n".join(methods)
            + "}\n"
        )
        if not needs_node:
            pass
        (folder / f"{name}.java").write_text(text)


def cs_type(kind):
    return {
        "s": "string?",
        "b": "bool?",
        "l": "long?",
        "d": "double?",
        "[s]": "IReadOnlyList<string>",
        "[l]": "IReadOnlyList<long>",
        "[u]": "IReadOnlyList<JsonNode>",
    }.get(kind) or (
        f"IReadOnlyList<{kind[1:-1]}>" if kind.startswith("[") else f"{kind.split(':', 1)[1]}?"
    )


def cs_call(kind, key):
    if kind == "s":
        return f'return JsonValues.Text(Node, "{key}");'
    if kind == "b":
        return f'return JsonValues.Bool(Node, "{key}");'
    if kind == "l":
        return f'return JsonValues.Lng(Node, "{key}");'
    if kind == "d":
        return f'return JsonValues.Dbl(Node, "{key}");'
    if kind == "[s]":
        return f'return JsonValues.Strings(Node, "{key}");'
    if kind == "[l]":
        return f'return JsonValues.Longs(Node, "{key}");'
    if kind == "[u]":
        return f'return JsonValues.Unknown(Node, "{key}");'
    if kind.startswith("obj:"):
        name = kind.split(":", 1)[1]
        return f'return JsonValues.Obj(Node, "{key}", node => new {name}(node));'
    name = kind[1:-1]
    return f'return JsonValues.Objects(Node, "{key}", node => new {name}(node));'


def emit_csharp():
    parts = [
        "using System.Text.Json.Nodes;\n\n#pragma warning disable CS1591\n\nnamespace LudoDb.Sdk;\n",
        "/// <summary>Response fields published on the LudoDB API page. Field and Missed read any other key.</summary>",
    ]
    for name in ORDER:
        fields = FIELDS.get(name) or OBJECTS[name]
        known = ", ".join(f'"{key}"' for key in keys(fields))
        methods = []
        for key, kind in fields:
            methods.append(
                f"    public {cs_type(kind)} {pascal(key)} => {cs_call(kind, key).replace('return ', '').rstrip(';')};\n"
            )
        # cs_call returns 'return ...;' and I stripped poorly for expression-bodied. Rebuild.
        methods = []
        for key, kind in fields:
            expr = cs_call(kind, key).removeprefix("return ").removesuffix(";")
            methods.append(f"    public {cs_type(kind)} {pascal(key)} => {expr};\n")
        class_name = "AppRank" if name == "Rank" else name
        parts.append(
            f"public sealed class {class_name} : JsonDoc\n{{\n"
            f"    public {class_name}(JsonNode? raw) : base(raw, {known}) {{ }}\n\n"
            + "\n".join(methods)
            + "}\n"
        )
    path = ROOT / "csharp/src/LudoDb.Sdk/Models.cs"
    path.write_text("\n".join(parts) + "\n")


def py_type_comment(kind):
    return kind


def py_call(kind, key):
    if kind == "s":
        return f'return _text(self.raw, "{key}")'
    if kind == "b":
        return f'return _bool(self.raw, "{key}")'
    if kind in {"l", "d"}:
        return f'return _num(self.raw, "{key}")'
    if kind == "[s]":
        return f'return _strings(self.raw, "{key}")'
    if kind == "[l]":
        return f'return _nums(self.raw, "{key}")'
    if kind == "[u]":
        return f'return _unknown(self.raw, "{key}")'
    if kind.startswith("obj:"):
        name = kind.split(":", 1)[1]
        return f'return _obj(self.raw, "{key}", {name})'
    name = kind[1:-1]
    return f'return _objects(self.raw, "{key}", {name})'


def emit_python():
    lines = [
        '"""Response fields published on the LudoDB API page.',
        "",
        "field() and missed() return keys that page does not name.",
        '"""',
        "",
        "",
        "class JsonDoc:",
        "    def __init__(self, raw, known):",
        "        self.raw = raw",
        "        self._known = set(known)",
        "        self.sha = None",
        "",
        "    def field(self, name):",
        '        """The JSON value at name, including a key the documented type omits."""',
        "        if not isinstance(self.raw, dict):",
        "            return None",
        "        return self.raw.get(name)",
        "",
        "    def missed(self):",
        '        """Keys present on this object that the documented type does not name."""',
        "        if not isinstance(self.raw, dict):",
        "            return {}",
        "        return {key: value for key, value in self.raw.items() if key not in self._known}",
        "",
        "",
        "class DocList:",
        "    def __init__(self, raw, item):",
        "        self.raw = raw",
        "        rows = raw if isinstance(raw, list) else []",
        "        self.items = [item(row) for row in rows if isinstance(row, dict)]",
        "        self.sha = None",
        "",
        "    def __iter__(self):",
        "        return iter(self.items)",
        "",
        "    def __getitem__(self, index):",
        "        return self.items[index]",
        "",
        "    def __len__(self):",
        "        return len(self.items)",
        "",
        "",
        "def _child(raw, name):",
        "    if not isinstance(raw, dict) or name not in raw:",
        "        return None",
        "    return raw[name]",
        "",
        "",
        "def _text(raw, name):",
        "    value = _child(raw, name)",
        "    if not isinstance(value, str):",
        "        return None",
        "    return value",
        "",
        "",
        "def _bool(raw, name):",
        "    value = _child(raw, name)",
        "    if not isinstance(value, bool):",
        "        return None",
        "    return value",
        "",
        "",
        "def _num(raw, name):",
        "    value = _child(raw, name)",
        "    if isinstance(value, bool) or not isinstance(value, (int, float)):",
        "        return None",
        "    return value",
        "",
        "",
        "def _strings(raw, name):",
        "    value = _child(raw, name)",
        "    if not isinstance(value, list):",
        "        return []",
        "    return [item for item in value if isinstance(item, str)]",
        "",
        "",
        "def _nums(raw, name):",
        "    value = _child(raw, name)",
        "    if not isinstance(value, list):",
        "        return []",
        "    return [item for item in value if isinstance(item, (int, float)) and not isinstance(item, bool)]",
        "",
        "",
        "def _unknown(raw, name):",
        "    value = _child(raw, name)",
        "    if not isinstance(value, list):",
        "        return []",
        "    return list(value)",
        "",
        "",
        "def _obj(raw, name, cls):",
        "    value = _child(raw, name)",
        "    if not isinstance(value, dict):",
        "        return None",
        "    return cls(value)",
        "",
        "",
        "def _objects(raw, name, cls):",
        "    value = _child(raw, name)",
        "    if not isinstance(value, list):",
        "        return []",
        "    return [cls(item) for item in value if isinstance(item, dict)]",
        "",
    ]
    for name in ORDER:
        fields = FIELDS.get(name) or OBJECTS[name]
        known = ", ".join(repr(key) for key in keys(fields))
        lines.append("")
        lines.append(f"class {name}(JsonDoc):")
        lines.append(f"    def __init__(self, raw):")
        lines.append(f"        super().__init__(raw, ({known},))")
        for key, kind in fields:
            lines.append("")
            lines.append("    @property")
            lines.append(f"    def {py_name(key)}(self):")
            lines.append(f"        {py_call(kind, key)}")
        lines.append("")
    lines.append("")
    lines.append("class StudioResult:")
    lines.append("    def __init__(self, apps, total):")
    lines.append("        self.apps = apps")
    lines.append("        self.total = total")
    lines.append("        self.sha = None")
    lines.append("")
    (ROOT / "python/src/ludodb/models.py").write_text("\n".join(lines))


def ts_type(kind):
    return {
        "s": "string | null",
        "b": "boolean | null",
        "l": "number | null",
        "d": "number | null",
        "[s]": "string[]",
        "[l]": "number[]",
        "[u]": "unknown[]",
    }.get(kind) or (
        f"{kind[1:-1]}[]" if kind.startswith("[") else f"{kind.split(':', 1)[1]} | null"
    )


def ts_call(kind, key):
    if kind == "s":
        return f'return text(this.raw, "{key}");'
    if kind == "b":
        return f'return bool(this.raw, "{key}");'
    if kind in {"l", "d"}:
        return f'return num(this.raw, "{key}");'
    if kind == "[s]":
        return f'return strings(this.raw, "{key}");'
    if kind == "[l]":
        return f'return nums(this.raw, "{key}");'
    if kind == "[u]":
        return f'return unknowns(this.raw, "{key}");'
    if kind.startswith("obj:"):
        name = kind.split(":", 1)[1]
        return f'return obj(this.raw, "{key}", (node) => new {name}(node));'
    name = kind[1:-1]
    return f'return objects(this.raw, "{key}", (node) => new {name}(node));'


def emit_ts():
    lines = [
        "/** Response fields published on the LudoDB API page. field() reads any other key. */",
        'export const TYPE_SOURCE = "api-docs";',
        "",
        "export class JsonDoc {",
        "  readonly #known: ReadonlySet<string>;",
        "",
        "  constructor(",
        "    readonly raw: unknown,",
        "    known: readonly string[],",
        "  ) {",
        "    this.#known = new Set(known);",
        "    this.sha = null;",
        "  }",
        "",
        "  /** X-Content-SHA256 for this response, or null when the endpoint did not send it. */",
        "  sha: string | null;",
        "",
        "  field(name: string): unknown {",
        "    if (!isRecord(this.raw)) return undefined;",
        "    return this.raw[name];",
        "  }",
        "",
        "  missed(): Record<string, unknown> {",
        "    if (!isRecord(this.raw)) return {};",
        "    const extra: Record<string, unknown> = {};",
        "    for (const [key, value] of Object.entries(this.raw)) {",
        "      if (!this.#known.has(key)) extra[key] = value;",
        "    }",
        "    return extra;",
        "  }",
        "}",
        "",
        "export class DocList<T> {",
        "  readonly items: T[];",
        "",
        "  constructor(",
        "    readonly raw: unknown,",
        "    item: new (raw: unknown) => T,",
        "  ) {",
        "    const rows = Array.isArray(raw) ? raw : [];",
        "    this.items = rows.filter(isRecord).map((row) => new item(row));",
        "    this.sha = null;",
        "  }",
        "",
        "  /** X-Content-SHA256 for this response, or null when the endpoint did not send it. */",
        "  sha: string | null;",
        "",
        "  get size(): number {",
        "    return this.items.length;",
        "  }",
        "",
        "  get(index: number): T {",
        "    return this.items[index];",
        "  }",
        "}",
        "",
        "function isRecord(value: unknown): value is Record<string, unknown> {",
        '  return value != null && typeof value === "object" && !Array.isArray(value);',
        "}",
        "",
        "function child(raw: unknown, name: string): unknown {",
        "  if (!isRecord(raw) || !Object.prototype.hasOwnProperty.call(raw, name))",
        "    return undefined;",
        "  return raw[name];",
        "}",
        "",
        "function text(raw: unknown, name: string): string | null {",
        "  const value = child(raw, name);",
        '  return typeof value === "string" ? value : null;',
        "}",
        "",
        "function bool(raw: unknown, name: string): boolean | null {",
        "  const value = child(raw, name);",
        '  return typeof value === "boolean" ? value : null;',
        "}",
        "",
        "function num(raw: unknown, name: string): number | null {",
        "  const value = child(raw, name);",
        '  return typeof value === "number" ? value : null;',
        "}",
        "",
        "function strings(raw: unknown, name: string): string[] {",
        "  const value = child(raw, name);",
        "  if (!Array.isArray(value)) return [];",
        '  return value.filter((item): item is string => typeof item === "string");',
        "}",
        "",
        "function nums(raw: unknown, name: string): number[] {",
        "  const value = child(raw, name);",
        "  if (!Array.isArray(value)) return [];",
        '  return value.filter((item): item is number => typeof item === "number");',
        "}",
        "",
        "function unknowns(raw: unknown, name: string): unknown[] {",
        "  const value = child(raw, name);",
        "  return Array.isArray(value) ? value : [];",
        "}",
        "",
        "function obj<T>(",
        "  raw: unknown,",
        "  name: string,",
        "  make: (node: unknown) => T,",
        "): T | null {",
        "  const value = child(raw, name);",
        "  return isRecord(value) ? make(value) : null;",
        "}",
        "",
        "function objects<T>(",
        "  raw: unknown,",
        "  name: string,",
        "  make: (node: unknown) => T,",
        "): T[] {",
        "  const value = child(raw, name);",
        "  if (!Array.isArray(value)) return [];",
        "  return value.filter(isRecord).map((item) => make(item));",
        "}",
        "",
    ]
    for name in ORDER:
        fields = FIELDS.get(name) or OBJECTS[name]
        known = ", ".join(f'"{key}"' for key in keys(fields))
        lines.append(f"export class {name} extends JsonDoc {{")
        lines.append("  constructor(raw: unknown) {")
        lines.append(f"    super(raw, [{known}]);")
        lines.append("  }")
        for key, kind in fields:
            lines.append("")
            lines.append(f"  get {key}(): {ts_type(kind)} {{")
            lines.append(f"    {ts_call(kind, key)}")
            lines.append("  }")
        lines.append("}")
        lines.append("")
    lines.append("export class StudioResult {")
    lines.append("  constructor(")
    lines.append("    readonly apps: DocList<AppCard>,")
    lines.append("    readonly total: number | null,")
    lines.append("  ) {")
    lines.append("    this.sha = null;")
    lines.append("  }")
    lines.append("")
    lines.append(
        "  /** X-Content-SHA256 for this response, or null when the endpoint did not send it. */"
    )
    lines.append("  sha: string | null;")
    lines.append("}")
    lines.append("")
    (ROOT / "typescript/src/models.ts").write_text("\n".join(lines))


def emit_java_base():
    (ROOT / "java/src/main/java/com/ludodb/sdk/JsonDoc.java").write_text(
        """package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.NullNode;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** A JSON object plus the field names the API page documents for that object. */
public abstract class JsonDoc {
  private final JsonNode raw;
  private final Set<String> known;

  protected JsonDoc(JsonNode raw, String... known) {
    this.raw = raw == null ? NullNode.getInstance() : raw;
    this.known = Set.of(known);
  }

  /** The JSON value this wrapper was built from. */
  public final JsonNode raw() {
    return raw;
  }

  protected final JsonNode node() {
    return raw;
  }

  /** The value at name, including a key the documented type does not name. Null when absent. */
  public final JsonNode field(String name) {
    if (name == null || !raw.isObject()) return null;
    return raw.get(name);
  }

  /** Keys present on this object that the documented type does not name. */
  public final Map<String, JsonNode> missed() {
    Map<String, JsonNode> extra = new LinkedHashMap<>();
    if (!raw.isObject()) return extra;
    raw.fields()
        .forEachRemaining(
            entry -> {
              if (!known.contains(entry.getKey())) extra.put(entry.getKey(), entry.getValue());
            });
    return extra;
  }

  private String sha;

  /** {@code X-Content-SHA256} for this response, or null when the endpoint did not send it. */
  public final String sha() {
    return sha;
  }

  final void sha(String value) {
    this.sha = value;
  }
}
"""
    )
    (ROOT / "java/src/main/java/com/ludodb/sdk/JsonValues.java").write_text(
        """package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Reads one documented field. A missing or wrong-typed value is null or an empty list. */
final class JsonValues {
  private JsonValues() {}

  static String text(JsonNode raw, String name) {
    JsonNode value = child(raw, name);
    if (value == null || !value.isTextual()) return null;
    return value.asText();
  }

  static Boolean bool(JsonNode raw, String name) {
    JsonNode value = child(raw, name);
    if (value == null || !value.isBoolean()) return null;
    return value.booleanValue();
  }

  static Long lng(JsonNode raw, String name) {
    JsonNode value = child(raw, name);
    if (value == null || !value.isIntegralNumber()) return null;
    return value.longValue();
  }

  static Double dbl(JsonNode raw, String name) {
    JsonNode value = child(raw, name);
    if (value == null || !value.isNumber()) return null;
    return value.doubleValue();
  }

  static List<String> strings(JsonNode raw, String name) {
    JsonNode value = child(raw, name);
    List<String> items = new ArrayList<>();
    if (value == null || !value.isArray()) return items;
    for (JsonNode item : value) if (item.isTextual()) items.add(item.asText());
    return items;
  }

  static List<Long> longs(JsonNode raw, String name) {
    JsonNode value = child(raw, name);
    List<Long> items = new ArrayList<>();
    if (value == null || !value.isArray()) return items;
    for (JsonNode item : value) if (item.isIntegralNumber()) items.add(item.longValue());
    return items;
  }

  static List<JsonNode> unknown(JsonNode raw, String name) {
    JsonNode value = child(raw, name);
    List<JsonNode> items = new ArrayList<>();
    if (value == null || !value.isArray()) return items;
    value.forEach(items::add);
    return items;
  }

  static <T> T obj(JsonNode raw, String name, Function<JsonNode, T> map) {
    JsonNode value = child(raw, name);
    if (value == null || !value.isObject()) return null;
    return map.apply(value);
  }

  static <T> List<T> objects(JsonNode raw, String name, Function<JsonNode, T> map) {
    JsonNode value = child(raw, name);
    List<T> items = new ArrayList<>();
    if (value == null || !value.isArray()) return items;
    for (JsonNode item : value) if (item.isObject()) items.add(map.apply(item));
    return items;
  }

  private static JsonNode child(JsonNode raw, String name) {
    if (raw == null || !raw.isObject()) return null;
    return raw.get(name);
  }
}
"""
    )
    (ROOT / "java/src/main/java/com/ludodb/sdk/DocList.java").write_text(
        """package com.ludodb.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.NullNode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** A JSON array of documented objects. Non-objects in the array are skipped. */
public final class DocList<T> {
  private final JsonNode raw;
  private final List<T> items;

  private DocList(JsonNode raw, List<T> items) {
    this.raw = raw == null ? NullNode.getInstance() : raw;
    this.items = items;
  }

  public static <T extends JsonDoc> DocList<T> of(JsonNode raw, Function<JsonNode, T> map) {
    List<T> items = new ArrayList<>();
    if (raw != null && raw.isArray()) {
      for (JsonNode item : raw) if (item.isObject()) items.add(map.apply(item));
    }
    return new DocList<>(raw, items);
  }

  public JsonNode raw() {
    return raw;
  }

  public List<T> items() {
    return items;
  }

  public int size() {
    return items.size();
  }

  public T get(int index) {
    return items.get(index);
  }

  private String sha;

  /** {@code X-Content-SHA256} for this response, or null when the endpoint did not send it. */
  public String sha() {
    return sha;
  }

  void sha(String value) {
    this.sha = value;
  }
}
"""
    )


def emit_csharp_base():
    (ROOT / "csharp/src/LudoDb.Sdk/JsonDoc.cs").write_text(
        """using System.Text.Json.Nodes;

namespace LudoDb.Sdk;

/// <summary>A JSON object plus the field names the API page documents for that object.</summary>
public abstract class JsonDoc
{
    private readonly HashSet<string> known;

    protected JsonDoc(JsonNode? raw, params string[] known)
    {
        Raw = raw ?? JsonNode.Parse("null")!;
        this.known = new HashSet<string>(known);
    }

    /// <summary>The JSON value this wrapper was built from.</summary>
    public JsonNode Raw { get; }

    protected JsonNode Node => Raw;

    /// <summary>The value at name, including a key the documented type does not name. Null when absent.</summary>
    public JsonNode? Field(string? name)
    {
        if (name == null || Raw is not JsonObject obj) return null;
        return obj[name];
    }

    /// <summary>Keys present on this object that the documented type does not name.</summary>
    public IReadOnlyDictionary<string, JsonNode?> Missed()
    {
        var extra = new Dictionary<string, JsonNode?>();
        if (Raw is not JsonObject obj) return extra;
        foreach (var entry in obj)
        {
            if (!known.Contains(entry.Key)) extra[entry.Key] = entry.Value;
        }
        return extra;
    }

    /// <summary>X-Content-SHA256 for this response, or null when the endpoint did not send it.</summary>
    public string? Sha { get; internal set; }
}
"""
    )
    (ROOT / "csharp/src/LudoDb.Sdk/JsonValues.cs").write_text(
        """using System.Text.Json.Nodes;

namespace LudoDb.Sdk;

internal static class JsonValues
{
    internal static string? Text(JsonNode raw, string name)
    {
        var value = Child(raw, name);
        return value is JsonValue text && text.TryGetValue<string>(out var word) ? word : null;
    }

    internal static bool? Bool(JsonNode raw, string name)
    {
        var value = Child(raw, name);
        return value is JsonValue bit && bit.TryGetValue<bool>(out var flag) ? flag : null;
    }

    internal static long? Lng(JsonNode? raw, string name)
    {
        var value = Child(raw, name);
        return value is JsonValue number && Integral(number, out var whole) ? whole : null;
    }

    internal static double? Dbl(JsonNode raw, string name)
    {
        var value = Child(raw, name);
        if (value is not JsonValue number) return null;
        if (number.TryGetValue<double>(out var wide)) return wide;
        if (number.TryGetValue<long>(out var whole)) return whole;
        if (number.TryGetValue<int>(out var small)) return small;
        return null;
    }

    internal static IReadOnlyList<string> Strings(JsonNode raw, string name)
    {
        var items = new List<string>();
        if (Child(raw, name) is not JsonArray array) return items;
        foreach (var item in array)
        {
            if (item is JsonValue text && text.TryGetValue<string>(out var word)) items.Add(word);
        }
        return items;
    }

    internal static IReadOnlyList<long> Longs(JsonNode? raw, string name)
    {
        var items = new List<long>();
        if (Child(raw, name) is not JsonArray array) return items;
        foreach (var item in array)
        {
            if (item is JsonValue number && Integral(number, out var whole)) items.Add(whole);
        }
        return items;
    }

    internal static IReadOnlyList<JsonNode> Unknown(JsonNode raw, string name)
    {
        var items = new List<JsonNode>();
        if (Child(raw, name) is not JsonArray array) return items;
        foreach (var item in array)
        {
            if (item != null) items.Add(item);
        }
        return items;
    }

    internal static T? Obj<T>(JsonNode raw, string name, Func<JsonNode, T> map) where T : class
    {
        return Child(raw, name) is JsonObject obj ? map(obj) : null;
    }

    internal static IReadOnlyList<T> Objects<T>(JsonNode raw, string name, Func<JsonNode, T> map)
    {
        var items = new List<T>();
        if (Child(raw, name) is not JsonArray array) return items;
        foreach (var item in array)
        {
            if (item is JsonObject obj) items.Add(map(obj));
        }
        return items;
    }

    private static bool Integral(JsonValue number, out long whole)
    {
        return long.TryParse(number.ToJsonString(), out whole);
    }

    private static JsonNode? Child(JsonNode? raw, string name)
    {
        return raw is JsonObject obj ? obj[name] : null;
    }
}
"""
    )
    (ROOT / "csharp/src/LudoDb.Sdk/DocList.cs").write_text(
        """using System.Text.Json.Nodes;

namespace LudoDb.Sdk;

/// <summary>A JSON array of documented objects. Non-objects in the array are skipped.</summary>
public sealed class DocList<T> where T : JsonDoc
{
    private readonly List<T> items;

    private DocList(JsonNode? raw, List<T> items)
    {
        Raw = raw ?? new JsonArray();
        this.items = items;
    }

    public JsonNode Raw { get; }

    public IReadOnlyList<T> Items => items;

    public int Size => items.Count;

    public T this[int index] => items[index];

    /// <summary>X-Content-SHA256 for this response, or null when the endpoint did not send it.</summary>
    public string? Sha { get; internal set; }

    public static DocList<T> Of(JsonNode? raw, Func<JsonNode, T> map)
    {
        var items = new List<T>();
        if (raw is JsonArray array)
        {
            foreach (var item in array)
            {
                if (item is JsonObject obj) items.Add(map(obj));
            }
        }
        return new DocList<T>(raw, items);
    }
}
"""
    )


def java_assert(key, kind, expr):
    if kind == "s":
        return f'assertEquals("s", {expr}.{key}());'
    if kind == "b":
        return f'assertEquals(true, {expr}.{key}());'
    if kind == "l":
        return f'assertEquals(3L, {expr}.{key}());'
    if kind == "d":
        return f'assertEquals(1.5d, {expr}.{key}());'
    if kind in {"[s]", "[l]", "[u]"} or kind.startswith("["):
        return f'assertEquals(1, {expr}.{key}().size());'
    return f'assertNotNull({expr}.{key}());'


def emit_java_test():
    blocks = []
    for name in ORDER:
        fields = FIELDS.get(name) or OBJECTS[name]
        body = sample_obj(name)
        import json as js
        payload = js.dumps(body)
        checks = "\n    ".join(java_assert(key, kind, "doc") for key, kind in fields)
        blocks.append(
            f"""  @Test
  void {name[:1].lower() + name[1:]}ReadsTheDocumentedFields() throws Exception {{
    {name} doc = new {name}(Wire.JSON.readTree({js.dumps(payload)}));
    {checks}
    assertEquals(true, doc.field("extra").asBoolean());
    assertNull(doc.field("absent"));
    assertEquals(java.util.Set.of("extra"), doc.missed().keySet());
  }}
"""
        )
    text = """package com.ludodb.sdk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class ModelsTest {
""" + "\n".join(blocks) + "}\n"
    (ROOT / "java/src/test/java/com/ludodb/sdk/ModelsTest.java").write_text(text)


def emit_py_test():
    lines = [
        "import json",
        "",
        "from ludodb.models import DocList, JsonDoc",
    ]
    lines.append("from ludodb.models import (")
    for name in ORDER:
        lines.append(f"    {name},")
    lines.append(")")
    lines.append("")
    lines.append("SAMPLES = json.loads(")
    import json as js
    samples = {name: sample_obj(name) for name in ORDER}
    lines.append(repr(js.dumps(samples)))
    lines.append(")")
    lines.append("")
    lines.append("def test_helpers_cover_missing_and_wrong_types():")
    lines.append("    doc = JsonDoc(None, ())")
    lines.append("    assert doc.field('a') is None")
    lines.append("    assert doc.missed() == {}")
    lines.append("    doc = JsonDoc({'a': 1, 'b': 's'}, ('a',))")
    lines.append("    assert doc.field('a') == 1")
    lines.append("    assert doc.missed() == {'b': 's'}")
    lines.append("    listed = DocList([{'a': 1}, 5, 'x'], lambda raw: raw)")
    lines.append("    assert listed.raw == [{'a': 1}, 5, 'x']")
    lines.append("    assert list(listed) == [{'a': 1}]")
    lines.append("    assert listed[0] == {'a': 1}")
    lines.append("    assert len(listed) == 1")
    lines.append("    assert len(DocList(None, dict)) == 0")
    lines.append("    blank = JsonDoc({}, ())")
    lines.append("    from ludodb import models")
    lines.append("    assert models._text({}, 'a') is None")
    lines.append("    assert models._text({'a': 1}, 'a') is None")
    lines.append("    assert models._text({'a': 's'}, 'a') == 's'")
    lines.append("    assert models._bool({'a': None}, 'a') is None")
    lines.append("    assert models._bool({'a': 1}, 'a') is None")
    lines.append("    assert models._bool({'a': False}, 'a') is False")
    lines.append("    assert models._num({'a': True}, 'a') is None")
    lines.append("    assert models._num({'a': 's'}, 'a') is None")
    lines.append("    assert models._num({'a': 1.5}, 'a') == 1.5")
    lines.append("    assert models._strings({'a': 's'}, 'a') == []")
    lines.append("    assert models._strings({'a': ['s', 1]}, 'a') == ['s']")
    lines.append("    assert models._nums({'a': [1, True, 's', 1.5]}, 'a') == [1, 1.5]")
    lines.append("    assert models._unknown({'a': 1}, 'a') == []")
    lines.append("    assert models._unknown({'a': [1, 's']}, 'a') == [1, 's']")
    lines.append("    assert models._obj({'a': []}, 'a', dict) is None")
    lines.append("    assert models._obj({'a': {'k': 1}}, 'a', dict) == {'k': 1}")
    lines.append("    assert models._objects({'a': [1, {'k': 1}]}, 'a', dict) == [{'k': 1}]")
    lines.append("")
    for name in ORDER:
        fields = FIELDS.get(name) or OBJECTS[name]
        lines.append(f"def test_{snake(name)}():")
        lines.append(f"    doc = {name}(SAMPLES[{name!r}])")
        lines.append("    assert doc.field('extra') is True")
        lines.append("    assert doc.field('absent') is None")
        lines.append("    assert doc.missed() == {'extra': True}")
        for key, kind in fields:
            attr = py_name(key)
            if kind == "s":
                lines.append(f"    assert doc.{attr} == 's'")
            elif kind == "b":
                lines.append(f"    assert doc.{attr} is True")
            elif kind == "l":
                lines.append(f"    assert doc.{attr} == 3")
            elif kind == "d":
                lines.append(f"    assert doc.{attr} == 1.5")
            elif kind.startswith("obj:"):
                lines.append(f"    assert doc.{attr} is not None")
            else:
                lines.append(f"    assert len(doc.{attr}) == 1")
        lines.append("")
    (ROOT / "python/tests/test_models.py").write_text("\n".join(lines))


def emit_ts_test():
    lines = [
        'import { readFileSync } from "node:fs";',
        "import { describe, expect, it } from \"vitest\";",
        "import { DocList, JsonDoc,",
    ]
    # avoid unused readFileSync - don't import it
    lines = [
        'import { describe, expect, it } from "vitest";',
        "import {",
        "  DocList,",
        "  JsonDoc,",
    ]
    for name in ORDER:
        lines.append(f"  {name},")
    lines.append('} from "../src/models.js";')
    lines.append("")
    import json as js
    samples = {name: sample_obj(name) for name in ORDER}
    lines.append(f"const samples = {js.dumps(samples)} as Record<string, unknown>;")
    lines.append("")
    lines.append("describe('response models', () => {")
    lines.append("  it('keeps keys the documented type does not name', () => {")
    lines.append("    const blank = new JsonDoc(null, []);")
    lines.append("    expect(blank.field('a')).toBeUndefined();")
    lines.append("    expect(blank.missed()).toEqual({});")
    lines.append("    const doc = new JsonDoc({ a: 1, b: 's' }, ['a']);")
    lines.append("    expect(doc.field('a')).toBe(1);")
    lines.append("    expect(doc.missed()).toEqual({ b: 's' });")
    lines.append("    const listed = new DocList([{ a: 1 }, 5], Health);")
    lines.append("    expect(listed.raw).toEqual([{ a: 1 }, 5]);")
    lines.append("    expect(listed.size).toBe(1);")
    lines.append("    expect(listed.get(0).field('a')).toBe(1);")
    lines.append("    expect(new DocList(null, Health).size).toBe(0);")
    lines.append("  });")
    for name in ORDER:
        fields = FIELDS.get(name) or OBJECTS[name]
        lines.append(f"  it('reads {name}', () => {{")
        lines.append(f"    const doc = new {name}(samples.{name});")
        lines.append("    expect(doc.field('extra')).toBe(true);")
        lines.append("    expect(doc.field('absent')).toBeUndefined();")
        lines.append("    expect(doc.missed()).toEqual({ extra: true });")
        for key, kind in fields:
            if kind == "s":
                lines.append(f"    expect(doc.{key}).toBe('s');")
            elif kind == "b":
                lines.append(f"    expect(doc.{key}).toBe(true);")
            elif kind == "l":
                lines.append(f"    expect(doc.{key}).toBe(3);")
            elif kind == "d":
                lines.append(f"    expect(doc.{key}).toBe(1.5);")
            elif kind.startswith("obj:"):
                lines.append(f"    expect(doc.{key}).not.toBeNull();")
            else:
                lines.append(f"    expect(doc.{key}).toHaveLength(1);")
        lines.append("  });")
    lines.append("});")
    lines.append("")
    (ROOT / "typescript/test/models.test.ts").write_text("\n".join(lines))


def stamp(path: Path) -> None:
    """Keep the Apache 2.0 notice on files this generator rewrites."""
    text = path.read_text(encoding="utf-8")
    if "SPDX-License-Identifier: Apache-2.0" in text[:800]:
        return
    mark = "#" if path.suffix == ".py" else "//"
    lines = [
        f"{mark} SPDX-License-Identifier: Apache-2.0",
        f"{mark}",
        f"{mark} Copyright 2027 Musical Pig LLC",
        f"{mark}",
        f'{mark} Licensed under the Apache License, Version 2.0 (the "License");',
        f"{mark} you may not use this file except in compliance with the License.",
        f"{mark} You may obtain a copy of the License at",
        f"{mark}",
        f"{mark}     http://www.apache.org/licenses/LICENSE-2.0",
        f"{mark}",
        f"{mark} Unless required by applicable law or agreed to in writing, software",
        f'{mark} distributed under the License is distributed on an "AS IS" BASIS,',
        f"{mark} WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.",
        f"{mark} See the License for the specific language governing permissions and",
        f"{mark} limitations under the License.",
        "",
    ]
    owned = "\n".join(lines)
    if text.startswith("#!"):
        line, rest = text.split("\n", 1)
        text = line + "\n" + owned + rest
    else:
        text = owned + text
    path.write_text(text, encoding="utf-8")


def stamp_generated() -> None:
    paths = [
        ROOT / "java/src/main/java/com/ludodb/sdk",
        ROOT / "java/src/test/java/com/ludodb/sdk/ModelsTest.java",
        ROOT / "csharp/src/LudoDb.Sdk/Models.cs",
        ROOT / "csharp/src/LudoDb.Sdk/JsonDoc.cs",
        ROOT / "csharp/src/LudoDb.Sdk/JsonValues.cs",
        ROOT / "csharp/src/LudoDb.Sdk/DocList.cs",
        ROOT / "python/src/ludodb/models.py",
        ROOT / "python/tests/test_models.py",
        ROOT / "typescript/src/models.ts",
        ROOT / "typescript/test/models.test.ts",
    ]
    for path in paths:
        if path.is_dir():
            for child in sorted(path.glob("*.java")):
                stamp(child)
        else:
            stamp(path)


if __name__ == "__main__":
    emit_java_base()
    emit_csharp_base()
    emit_java()
    emit_csharp()
    emit_python()
    emit_ts()
    emit_java_test()
    emit_py_test()
    emit_ts_test()
    stamp_generated()
    print("generated", len(ORDER), "types")

