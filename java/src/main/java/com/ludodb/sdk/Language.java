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

package com.ludodb.sdk;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Review language. {@link #EN} is English. The short code is {@code en}. The reviews query sends
 * {@code english}. {@code lang=en} is not a filter on this API. The server treats it as every
 * language. This is every language the reviews endpoint actually filters.
 */
public enum Language {
  /** Arabic. Short code {@code ar}. Query value {@code arabic}. */
  AR("arabic", "ar", "Arabic"),
  /** Bulgarian. Short code {@code bg}. Query value {@code bulgarian}. */
  BG("bulgarian", "bg", "Bulgarian"),
  /** Czech. Short code {@code cs}. Query value {@code czech}. */
  CS("czech", "cs", "Czech"),
  /** Danish. Short code {@code da}. Query value {@code danish}. */
  DA("danish", "da", "Danish"),
  /** German. Short code {@code de}. Query value {@code german}. */
  DE("german", "de", "German"),
  /** Greek. Short code {@code el}. Query value {@code greek}. */
  EL("greek", "el", "Greek"),
  /** English. Short code {@code en}. Query value {@code english}. */
  EN("english", "en", "English"),
  /** Spanish (Spain). Short code {@code es}. Query value {@code spanish}. */
  ES("spanish", "es", "Spanish (Spain)"),
  /** Spanish (Latin America). Short code {@code es-419}. Query value {@code latam}. */
  ES_419("latam", "es-419", "Spanish (Latin America)"),
  /** Finnish. Short code {@code fi}. Query value {@code finnish}. */
  FI("finnish", "fi", "Finnish"),
  /** French. Short code {@code fr}. Query value {@code french}. */
  FR("french", "fr", "French"),
  /** Hungarian. Short code {@code hu}. Query value {@code hungarian}. */
  HU("hungarian", "hu", "Hungarian"),
  /** Indonesian. Short code {@code id}. Query value {@code indonesian}. */
  ID("indonesian", "id", "Indonesian"),
  /** Italian. Short code {@code it}. Query value {@code italian}. */
  IT("italian", "it", "Italian"),
  /** Japanese. Short code {@code ja}. Query value {@code japanese}. */
  JA("japanese", "ja", "Japanese"),
  /** Korean. Short code {@code ko}. Query value {@code koreana}. */
  KO("koreana", "ko", "Korean"),
  /** Malay. Short code {@code ms}. Query value {@code malay}. */
  MS("malay", "ms", "Malay"),
  /** Dutch. Short code {@code nl}. Query value {@code dutch}. */
  NL("dutch", "nl", "Dutch"),
  /** Norwegian. Short code {@code no}. Query value {@code norwegian}. */
  NO("norwegian", "no", "Norwegian"),
  /** Polish. Short code {@code pl}. Query value {@code polish}. */
  PL("polish", "pl", "Polish"),
  /** Portuguese. Short code {@code pt}. Query value {@code portuguese}. */
  PT("portuguese", "pt", "Portuguese"),
  /** Portuguese (Brazil). Short code {@code pt-BR}. Query value {@code brazilian}. */
  PT_BR("brazilian", "pt-BR", "Portuguese (Brazil)"),
  /** Romanian. Short code {@code ro}. Query value {@code romanian}. */
  RO("romanian", "ro", "Romanian"),
  /** Russian. Short code {@code ru}. Query value {@code russian}. */
  RU("russian", "ru", "Russian"),
  /** Swedish. Short code {@code sv}. Query value {@code swedish}. */
  SV("swedish", "sv", "Swedish"),
  /** Thai. Short code {@code th}. Query value {@code thai}. */
  TH("thai", "th", "Thai"),
  /** Turkish. Short code {@code tr}. Query value {@code turkish}. */
  TR("turkish", "tr", "Turkish"),
  /** Ukrainian. Short code {@code uk}. Query value {@code ukrainian}. */
  UK("ukrainian", "uk", "Ukrainian"),
  /** Vietnamese. Short code {@code vi}. Query value {@code vietnamese}. */
  VI("vietnamese", "vi", "Vietnamese"),
  /** Chinese (Simplified). Short code {@code zh-CN}. Query value {@code schinese}. */
  ZH_CN("schinese", "zh-CN", "Chinese (Simplified)"),
  /** Chinese (Traditional). Short code {@code zh-TW}. Query value {@code tchinese}. */
  ZH_TW("tchinese", "zh-TW", "Chinese (Traditional)");

  /** Query value, such as {@code english}. */
  public final String wire;

  /** Short code, such as {@code en}. */
  public final String code;

  /** English name. */
  public final String label;

  Language(String wire, String code, String label) {
    this.wire = wire;
    this.code = code;
    this.label = label;
  }

  /** Query value for {@code lang}, such as {@code english}. */
  public String wire() {
    return wire;
  }

  /**
   * Member for a short code ({@code en}) or a review token ({@code english}). Unknown values are
   * null.
   */
  public static Language fromWire(String code) {
    if (code == null) return null;
    String text = code.trim().toLowerCase(Locale.ROOT);
    if (text.isEmpty()) return null;
    return BY_WIRE.get(text);
  }

  private static final Map<String, Language> BY_WIRE = new HashMap<>();

  static {
    for (Language language : values()) {
      BY_WIRE.put(language.wire, language);
      BY_WIRE.put(language.code.toLowerCase(Locale.ROOT), language);
    }
  }
}
