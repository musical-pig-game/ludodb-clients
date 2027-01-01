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

namespace LudoDb.Sdk;

/// <summary>
/// Review language.
/// <see cref="EN"/> is English. The short code is <c>en</c>. The reviews query sends <c>english</c>.
/// <c>lang=en</c> is not a filter on this API. The server treats it as every language.
/// This is every language the reviews endpoint actually filters.
/// </summary>
public enum Language
{
    /// <summary>Arabic. Short code <c>ar</c>. Query value <c>arabic</c>.</summary>
    AR,
    /// <summary>Bulgarian. Short code <c>bg</c>. Query value <c>bulgarian</c>.</summary>
    BG,
    /// <summary>Czech. Short code <c>cs</c>. Query value <c>czech</c>.</summary>
    CS,
    /// <summary>Danish. Short code <c>da</c>. Query value <c>danish</c>.</summary>
    DA,
    /// <summary>German. Short code <c>de</c>. Query value <c>german</c>.</summary>
    DE,
    /// <summary>Greek. Short code <c>el</c>. Query value <c>greek</c>.</summary>
    EL,
    /// <summary>English. Short code <c>en</c>. Query value <c>english</c>.</summary>
    EN,
    /// <summary>Spanish (Spain). Short code <c>es</c>. Query value <c>spanish</c>.</summary>
    ES,
    /// <summary>Spanish (Latin America). Short code <c>es-419</c>. Query value <c>latam</c>.</summary>
    ES_419,
    /// <summary>Finnish. Short code <c>fi</c>. Query value <c>finnish</c>.</summary>
    FI,
    /// <summary>French. Short code <c>fr</c>. Query value <c>french</c>.</summary>
    FR,
    /// <summary>Hungarian. Short code <c>hu</c>. Query value <c>hungarian</c>.</summary>
    HU,
    /// <summary>Indonesian. Short code <c>id</c>. Query value <c>indonesian</c>.</summary>
    ID,
    /// <summary>Italian. Short code <c>it</c>. Query value <c>italian</c>.</summary>
    IT,
    /// <summary>Japanese. Short code <c>ja</c>. Query value <c>japanese</c>.</summary>
    JA,
    /// <summary>Korean. Short code <c>ko</c>. Query value <c>koreana</c>.</summary>
    KO,
    /// <summary>Malay. Short code <c>ms</c>. Query value <c>malay</c>.</summary>
    MS,
    /// <summary>Dutch. Short code <c>nl</c>. Query value <c>dutch</c>.</summary>
    NL,
    /// <summary>Norwegian. Short code <c>no</c>. Query value <c>norwegian</c>.</summary>
    NO,
    /// <summary>Polish. Short code <c>pl</c>. Query value <c>polish</c>.</summary>
    PL,
    /// <summary>Portuguese. Short code <c>pt</c>. Query value <c>portuguese</c>.</summary>
    PT,
    /// <summary>Portuguese (Brazil). Short code <c>pt-BR</c>. Query value <c>brazilian</c>.</summary>
    PT_BR,
    /// <summary>Romanian. Short code <c>ro</c>. Query value <c>romanian</c>.</summary>
    RO,
    /// <summary>Russian. Short code <c>ru</c>. Query value <c>russian</c>.</summary>
    RU,
    /// <summary>Swedish. Short code <c>sv</c>. Query value <c>swedish</c>.</summary>
    SV,
    /// <summary>Thai. Short code <c>th</c>. Query value <c>thai</c>.</summary>
    TH,
    /// <summary>Turkish. Short code <c>tr</c>. Query value <c>turkish</c>.</summary>
    TR,
    /// <summary>Ukrainian. Short code <c>uk</c>. Query value <c>ukrainian</c>.</summary>
    UK,
    /// <summary>Vietnamese. Short code <c>vi</c>. Query value <c>vietnamese</c>.</summary>
    VI,
    /// <summary>Chinese (Simplified). Short code <c>zh-CN</c>. Query value <c>schinese</c>.</summary>
    ZH_CN,
    /// <summary>Chinese (Traditional). Short code <c>zh-TW</c>. Query value <c>tchinese</c>.</summary>
    ZH_TW,
}

/// <summary>Query values and lookup for <see cref="Language"/>.</summary>
public static class LanguageWire
{
    private static readonly string[] Wires =
    [
        "arabic", "bulgarian", "czech", "danish", "german", "greek", "english", "spanish", "latam", "finnish", "french", "hungarian", "indonesian", "italian", "japanese", "koreana", "malay", "dutch", "norwegian", "polish", "portuguese", "brazilian", "romanian", "russian", "swedish", "thai", "turkish", "ukrainian", "vietnamese", "schinese", "tchinese",
    ];

    private static readonly string[] Codes =
    [
        "ar", "bg", "cs", "da", "de", "el", "en", "es", "es-419", "fi", "fr", "hu", "id", "it", "ja", "ko", "ms", "nl", "no", "pl", "pt", "pt-BR", "ro", "ru", "sv", "th", "tr", "uk", "vi", "zh-CN", "zh-TW",
    ];

    /// <summary>Query value for <c>lang</c>, such as <c>english</c>.</summary>
    public static string Value(this Language language) => Wires[(int)language];

    /// <summary>Short code, such as <c>en</c>.</summary>
    public static string Code(this Language language) => Codes[(int)language];

    /// <summary>
    /// Member for a short code (<c>en</c>) or a review token (<c>english</c>).
    /// Unknown values are null.
    /// </summary>
    public static Language? FromWire(string? code)
    {
        if (string.IsNullOrWhiteSpace(code)) return null;
        return ByWire.TryGetValue(code.Trim().ToLowerInvariant(), out var language) ? language : null;
    }

    private static readonly Dictionary<string, Language> ByWire = Build();

    private static Dictionary<string, Language> Build()
    {
        var map = new Dictionary<string, Language>(StringComparer.Ordinal);
        foreach (Language language in Enum.GetValues<Language>())
        {
            map[language.Value()] = language;
            map[language.Code().ToLowerInvariant()] = language;
        }
        return map;
    }
}
