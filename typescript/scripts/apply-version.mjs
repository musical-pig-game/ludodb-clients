// SPDX-License-Identifier: Apache-2.0
//
// Copyright 2027 Musical Pig LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

import { readFileSync, writeFileSync } from "node:fs";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";

const here = dirname(fileURLToPath(import.meta.url));
const base = readFileSync(join(here, "..", "..", "VERSION"), "utf8").trim();
const build = process.env.BUILD_VERSION?.trim();
const [major, minor] = base.split(".");
if (!major || !minor || base.split(".").length !== 3) {
  throw new Error(`VERSION must be major.minor.patch, got ${base}`);
}
const version = build ? `${major}.${minor}.${build}` : base;

const pkgPath = join(here, "..", "package.json");
const pkg = JSON.parse(readFileSync(pkgPath, "utf8"));
pkg.version = version;
writeFileSync(pkgPath, `${JSON.stringify(pkg, null, 2)}\n`);

const versionPath = join(here, "..", "src", "version.ts");
writeFileSync(
  versionPath,
  `/** Package version. CI rewrites this to \`1.0.<run>\` before it packs the artifact. */\nexport const VERSION = "${version}";\n`,
);
console.log(version);
