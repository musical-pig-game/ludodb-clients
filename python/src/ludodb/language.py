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

"""Review languages.

EN is English. The short code is en. The reviews query sends english.
lang=en is not a filter: the server treats it as every language.
This is every language the reviews endpoint actually filters.
"""

from enum import Enum


class Language(Enum):
    """Review language. Pass the member, not a raw code."""

    AR = ("arabic", "ar", "Arabic")
    BG = ("bulgarian", "bg", "Bulgarian")
    CS = ("czech", "cs", "Czech")
    DA = ("danish", "da", "Danish")
    DE = ("german", "de", "German")
    EL = ("greek", "el", "Greek")
    EN = ("english", "en", "English")
    ES = ("spanish", "es", "Spanish (Spain)")
    ES_419 = ("latam", "es-419", "Spanish (Latin America)")
    FI = ("finnish", "fi", "Finnish")
    FR = ("french", "fr", "French")
    HU = ("hungarian", "hu", "Hungarian")
    ID = ("indonesian", "id", "Indonesian")
    IT = ("italian", "it", "Italian")
    JA = ("japanese", "ja", "Japanese")
    KO = ("koreana", "ko", "Korean")
    MS = ("malay", "ms", "Malay")
    NL = ("dutch", "nl", "Dutch")
    NO = ("norwegian", "no", "Norwegian")
    PL = ("polish", "pl", "Polish")
    PT = ("portuguese", "pt", "Portuguese")
    PT_BR = ("brazilian", "pt-BR", "Portuguese (Brazil)")
    RO = ("romanian", "ro", "Romanian")
    RU = ("russian", "ru", "Russian")
    SV = ("swedish", "sv", "Swedish")
    TH = ("thai", "th", "Thai")
    TR = ("turkish", "tr", "Turkish")
    UK = ("ukrainian", "uk", "Ukrainian")
    VI = ("vietnamese", "vi", "Vietnamese")
    ZH_CN = ("schinese", "zh-CN", "Chinese (Simplified)")
    ZH_TW = ("tchinese", "zh-TW", "Chinese (Traditional)")

    def wire(self):
        """Query value for lang, such as english."""
        return self.value[0]

    @property
    def code(self):
        """Short code, such as en."""
        return self.value[1]

    @property
    def label(self):
        """English name."""
        return self.value[2]

    @classmethod
    def from_wire(cls, code):
        """Member for en or english. Unknown values are None."""
        if not isinstance(code, str):
            return None
        text = code.strip().lower()
        if not text:
            return None
        for item in cls:
            if item.value[0] == text or item.value[1].lower() == text:
                return item
        return None
