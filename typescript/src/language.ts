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

/**
 * Review language.
 * `EN` is English. The short code is `en`. The reviews query sends `english`.
 * `lang=en` is not a filter on this API: the server treats it as every language.
 * This is every language the reviews endpoint actually filters.
 */
export class Language {
  private constructor(
    readonly wire: string,
    readonly code: string,
    readonly label: string,
  ) {}

  /** Arabic. Short code `ar`. Query value `arabic`. */
  static readonly AR = new Language("arabic", "ar", "Arabic");

  /** Bulgarian. Short code `bg`. Query value `bulgarian`. */
  static readonly BG = new Language("bulgarian", "bg", "Bulgarian");

  /** Czech. Short code `cs`. Query value `czech`. */
  static readonly CS = new Language("czech", "cs", "Czech");

  /** Danish. Short code `da`. Query value `danish`. */
  static readonly DA = new Language("danish", "da", "Danish");

  /** German. Short code `de`. Query value `german`. */
  static readonly DE = new Language("german", "de", "German");

  /** Greek. Short code `el`. Query value `greek`. */
  static readonly EL = new Language("greek", "el", "Greek");

  /** English. Short code `en`. Query value `english`. */
  static readonly EN = new Language("english", "en", "English");

  /** Spanish (Spain). Short code `es`. Query value `spanish`. */
  static readonly ES = new Language("spanish", "es", "Spanish (Spain)");

  /** Spanish (Latin America). Short code `es-419`. Query value `latam`. */
  static readonly ES_419 = new Language(
    "latam",
    "es-419",
    "Spanish (Latin America)",
  );

  /** Finnish. Short code `fi`. Query value `finnish`. */
  static readonly FI = new Language("finnish", "fi", "Finnish");

  /** French. Short code `fr`. Query value `french`. */
  static readonly FR = new Language("french", "fr", "French");

  /** Hungarian. Short code `hu`. Query value `hungarian`. */
  static readonly HU = new Language("hungarian", "hu", "Hungarian");

  /** Indonesian. Short code `id`. Query value `indonesian`. */
  static readonly ID = new Language("indonesian", "id", "Indonesian");

  /** Italian. Short code `it`. Query value `italian`. */
  static readonly IT = new Language("italian", "it", "Italian");

  /** Japanese. Short code `ja`. Query value `japanese`. */
  static readonly JA = new Language("japanese", "ja", "Japanese");

  /** Korean. Short code `ko`. Query value `koreana`. */
  static readonly KO = new Language("koreana", "ko", "Korean");

  /** Malay. Short code `ms`. Query value `malay`. */
  static readonly MS = new Language("malay", "ms", "Malay");

  /** Dutch. Short code `nl`. Query value `dutch`. */
  static readonly NL = new Language("dutch", "nl", "Dutch");

  /** Norwegian. Short code `no`. Query value `norwegian`. */
  static readonly NO = new Language("norwegian", "no", "Norwegian");

  /** Polish. Short code `pl`. Query value `polish`. */
  static readonly PL = new Language("polish", "pl", "Polish");

  /** Portuguese. Short code `pt`. Query value `portuguese`. */
  static readonly PT = new Language("portuguese", "pt", "Portuguese");

  /** Portuguese (Brazil). Short code `pt-BR`. Query value `brazilian`. */
  static readonly PT_BR = new Language(
    "brazilian",
    "pt-BR",
    "Portuguese (Brazil)",
  );

  /** Romanian. Short code `ro`. Query value `romanian`. */
  static readonly RO = new Language("romanian", "ro", "Romanian");

  /** Russian. Short code `ru`. Query value `russian`. */
  static readonly RU = new Language("russian", "ru", "Russian");

  /** Swedish. Short code `sv`. Query value `swedish`. */
  static readonly SV = new Language("swedish", "sv", "Swedish");

  /** Thai. Short code `th`. Query value `thai`. */
  static readonly TH = new Language("thai", "th", "Thai");

  /** Turkish. Short code `tr`. Query value `turkish`. */
  static readonly TR = new Language("turkish", "tr", "Turkish");

  /** Ukrainian. Short code `uk`. Query value `ukrainian`. */
  static readonly UK = new Language("ukrainian", "uk", "Ukrainian");

  /** Vietnamese. Short code `vi`. Query value `vietnamese`. */
  static readonly VI = new Language("vietnamese", "vi", "Vietnamese");

  /** Chinese (Simplified). Short code `zh-CN`. Query value `schinese`. */
  static readonly ZH_CN = new Language(
    "schinese",
    "zh-CN",
    "Chinese (Simplified)",
  );

  /** Chinese (Traditional). Short code `zh-TW`. Query value `tchinese`. */
  static readonly ZH_TW = new Language(
    "tchinese",
    "zh-TW",
    "Chinese (Traditional)",
  );

  /**
   * Member for a short code (`en`) or a review token (`english`).
   * Case and surrounding space are ignored. Unknown values are undefined.
   */
  static fromWire(code: string | null | undefined): Language | undefined {
    if (code == null) return undefined;
    const text = code.trim().toLowerCase();
    if (!text) return undefined;
    return LANGUAGE_BY_WIRE.get(text);
  }
}

export const LANGUAGES = [
  Language.AR,
  Language.BG,
  Language.CS,
  Language.DA,
  Language.DE,
  Language.EL,
  Language.EN,
  Language.ES,
  Language.ES_419,
  Language.FI,
  Language.FR,
  Language.HU,
  Language.ID,
  Language.IT,
  Language.JA,
  Language.KO,
  Language.MS,
  Language.NL,
  Language.NO,
  Language.PL,
  Language.PT,
  Language.PT_BR,
  Language.RO,
  Language.RU,
  Language.SV,
  Language.TH,
  Language.TR,
  Language.UK,
  Language.VI,
  Language.ZH_CN,
  Language.ZH_TW,
] as const;

const LANGUAGE_BY_WIRE = new Map<string, Language>();
for (const language of LANGUAGES) {
  LANGUAGE_BY_WIRE.set(language.wire, language);
  LANGUAGE_BY_WIRE.set(language.code.toLowerCase(), language);
}
