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

"""Rewrite package versions to 1.0.<BUILD_VERSION> before packing artifacts.

Source stays 1.0.0 in git. CI sets BUILD_VERSION to the GitHub run number
after tests pass. With BUILD_VERSION unset, the files are reset to VERSION.
"""

from __future__ import annotations

import os
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def version() -> str:
    base = (ROOT / "VERSION").read_text(encoding="utf-8").strip()
    parts = base.split(".")
    if len(parts) != 3 or not all(part.isdigit() for part in parts):
        raise SystemExit(f"VERSION must be major.minor.patch, got {base}")
    build = os.environ.get("BUILD_VERSION", "").strip()
    if not build:
        return base
    if not build.isdigit():
        raise SystemExit(f"BUILD_VERSION must be an integer, got {build}")
    return f"{parts[0]}.{parts[1]}.{build}"


def sub(path: Path, pattern: str, replacement: str) -> None:
    text = path.read_text(encoding="utf-8")
    updated, count = re.subn(pattern, replacement, text, count=1, flags=re.M)
    if count != 1:
        raise SystemExit(f"version pattern did not match once in {path}")
    path.write_text(updated, encoding="utf-8")


def main() -> None:
    chosen = version()
    sub(ROOT / "typescript" / "package.json", r'("version": ")[^"]+(")', rf"\g<1>{chosen}\2")
    sub(ROOT / "typescript" / "src" / "version.ts", r'(export const VERSION = ")[^"]+(")', rf"\g<1>{chosen}\2")
    sub(ROOT / "python" / "pyproject.toml", r'(^version = ")[^"]+(")', rf"\g<1>{chosen}\2")
    sub(ROOT / "python" / "src" / "ludodb" / "version.py", r'(^VERSION = ")[^"]+(")', rf"\g<1>{chosen}\2")
    sub(
        ROOT / "java" / "pom.xml",
        r"(<artifactId>ludodb-sdk</artifactId>\s*<version>)[^<]+(</version>)",
        rf"\g<1>{chosen}\2",
    )
    sub(ROOT / "csharp" / "src" / "LudoDb.Sdk" / "LudoDb.Sdk.csproj", r"(<Version>)[^<]+(</Version>)", rf"\g<1>{chosen}\2")
    sub(
        ROOT / "csharp" / "src" / "LudoDb.Sdk" / "LudoDb.cs",
        r'(public const string Version = ")[^"]+(";)',
        rf"\g<1>{chosen}\2",
    )
    print(chosen)


if __name__ == "__main__":
    sys.exit(main())
