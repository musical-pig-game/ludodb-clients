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
 * Store region for {@code cc}. Every ISO 3166-1 alpha-2 code, plus {@link #EU} and {@link #XK}.
 * {@link #wire()} is lowercase, such as {@code us}.
 */
public enum Country {
  /** Andorra. */
  AD("Andorra"),
  /** United Arab Emirates. */
  AE("United Arab Emirates"),
  /** Afghanistan. */
  AF("Afghanistan"),
  /** Antigua and Barbuda. */
  AG("Antigua and Barbuda"),
  /** Anguilla. */
  AI("Anguilla"),
  /** Albania. */
  AL("Albania"),
  /** Armenia. */
  AM("Armenia"),
  /** Angola. */
  AO("Angola"),
  /** Antarctica. */
  AQ("Antarctica"),
  /** Argentina. */
  AR("Argentina"),
  /** American Samoa. */
  AS("American Samoa"),
  /** Austria. */
  AT("Austria"),
  /** Australia. */
  AU("Australia"),
  /** Aruba. */
  AW("Aruba"),
  /** Åland Islands. */
  AX("Åland Islands"),
  /** Azerbaijan. */
  AZ("Azerbaijan"),
  /** Bosnia and Herzegovina. */
  BA("Bosnia and Herzegovina"),
  /** Barbados. */
  BB("Barbados"),
  /** Bangladesh. */
  BD("Bangladesh"),
  /** Belgium. */
  BE("Belgium"),
  /** Burkina Faso. */
  BF("Burkina Faso"),
  /** Bulgaria. */
  BG("Bulgaria"),
  /** Bahrain. */
  BH("Bahrain"),
  /** Burundi. */
  BI("Burundi"),
  /** Benin. */
  BJ("Benin"),
  /** Saint Barthélemy. */
  BL("Saint Barthélemy"),
  /** Bermuda. */
  BM("Bermuda"),
  /** Brunei Darussalam. */
  BN("Brunei Darussalam"),
  /** Bolivia, Plurinational State of. */
  BO("Bolivia, Plurinational State of"),
  /** Bonaire, Sint Eustatius and Saba. */
  BQ("Bonaire, Sint Eustatius and Saba"),
  /** Brazil. */
  BR("Brazil"),
  /** Bahamas. */
  BS("Bahamas"),
  /** Bhutan. */
  BT("Bhutan"),
  /** Bouvet Island. */
  BV("Bouvet Island"),
  /** Botswana. */
  BW("Botswana"),
  /** Belarus. */
  BY("Belarus"),
  /** Belize. */
  BZ("Belize"),
  /** Canada. */
  CA("Canada"),
  /** Cocos (Keeling) Islands. */
  CC("Cocos (Keeling) Islands"),
  /** Congo, Democratic Republic of the. */
  CD("Congo, Democratic Republic of the"),
  /** Central African Republic. */
  CF("Central African Republic"),
  /** Congo. */
  CG("Congo"),
  /** Switzerland. */
  CH("Switzerland"),
  /** Côte d'Ivoire. */
  CI("Côte d'Ivoire"),
  /** Cook Islands. */
  CK("Cook Islands"),
  /** Chile. */
  CL("Chile"),
  /** Cameroon. */
  CM("Cameroon"),
  /** China. */
  CN("China"),
  /** Colombia. */
  CO("Colombia"),
  /** Costa Rica. */
  CR("Costa Rica"),
  /** Cuba. */
  CU("Cuba"),
  /** Cabo Verde. */
  CV("Cabo Verde"),
  /** Curaçao. */
  CW("Curaçao"),
  /** Christmas Island. */
  CX("Christmas Island"),
  /** Cyprus. */
  CY("Cyprus"),
  /** Czechia. */
  CZ("Czechia"),
  /** Germany. */
  DE("Germany"),
  /** Djibouti. */
  DJ("Djibouti"),
  /** Denmark. */
  DK("Denmark"),
  /** Dominica. */
  DM("Dominica"),
  /** Dominican Republic. */
  DO("Dominican Republic"),
  /** Algeria. */
  DZ("Algeria"),
  /** Ecuador. */
  EC("Ecuador"),
  /** Estonia. */
  EE("Estonia"),
  /** Egypt. */
  EG("Egypt"),
  /** Western Sahara. */
  EH("Western Sahara"),
  /** Eritrea. */
  ER("Eritrea"),
  /** Spain. */
  ES("Spain"),
  /** Ethiopia. */
  ET("Ethiopia"),
  /** Euro store region. */
  EU("Euro store region"),
  /** Finland. */
  FI("Finland"),
  /** Fiji. */
  FJ("Fiji"),
  /** Falkland Islands (Malvinas). */
  FK("Falkland Islands (Malvinas)"),
  /** Micronesia, Federated States of. */
  FM("Micronesia, Federated States of"),
  /** Faroe Islands. */
  FO("Faroe Islands"),
  /** France. */
  FR("France"),
  /** Gabon. */
  GA("Gabon"),
  /** United Kingdom of Great Britain and Northern Ireland. */
  GB("United Kingdom of Great Britain and Northern Ireland"),
  /** Grenada. */
  GD("Grenada"),
  /** Georgia. */
  GE("Georgia"),
  /** French Guiana. */
  GF("French Guiana"),
  /** Guernsey. */
  GG("Guernsey"),
  /** Ghana. */
  GH("Ghana"),
  /** Gibraltar. */
  GI("Gibraltar"),
  /** Greenland. */
  GL("Greenland"),
  /** Gambia. */
  GM("Gambia"),
  /** Guinea. */
  GN("Guinea"),
  /** Guadeloupe. */
  GP("Guadeloupe"),
  /** Equatorial Guinea. */
  GQ("Equatorial Guinea"),
  /** Greece. */
  GR("Greece"),
  /** South Georgia and the South Sandwich Islands. */
  GS("South Georgia and the South Sandwich Islands"),
  /** Guatemala. */
  GT("Guatemala"),
  /** Guam. */
  GU("Guam"),
  /** Guinea-Bissau. */
  GW("Guinea-Bissau"),
  /** Guyana. */
  GY("Guyana"),
  /** Hong Kong. */
  HK("Hong Kong"),
  /** Heard Island and McDonald Islands. */
  HM("Heard Island and McDonald Islands"),
  /** Honduras. */
  HN("Honduras"),
  /** Croatia. */
  HR("Croatia"),
  /** Haiti. */
  HT("Haiti"),
  /** Hungary. */
  HU("Hungary"),
  /** Indonesia. */
  ID("Indonesia"),
  /** Ireland. */
  IE("Ireland"),
  /** Israel. */
  IL("Israel"),
  /** Isle of Man. */
  IM("Isle of Man"),
  /** India. */
  IN("India"),
  /** British Indian Ocean Territory. */
  IO("British Indian Ocean Territory"),
  /** Iraq. */
  IQ("Iraq"),
  /** Iran, Islamic Republic of. */
  IR("Iran, Islamic Republic of"),
  /** Iceland. */
  IS("Iceland"),
  /** Italy. */
  IT("Italy"),
  /** Jersey. */
  JE("Jersey"),
  /** Jamaica. */
  JM("Jamaica"),
  /** Jordan. */
  JO("Jordan"),
  /** Japan. */
  JP("Japan"),
  /** Kenya. */
  KE("Kenya"),
  /** Kyrgyzstan. */
  KG("Kyrgyzstan"),
  /** Cambodia. */
  KH("Cambodia"),
  /** Kiribati. */
  KI("Kiribati"),
  /** Comoros. */
  KM("Comoros"),
  /** Saint Kitts and Nevis. */
  KN("Saint Kitts and Nevis"),
  /** Korea, Democratic People's Republic of. */
  KP("Korea, Democratic People's Republic of"),
  /** Korea, Republic of. */
  KR("Korea, Republic of"),
  /** Kuwait. */
  KW("Kuwait"),
  /** Cayman Islands. */
  KY("Cayman Islands"),
  /** Kazakhstan. */
  KZ("Kazakhstan"),
  /** Lao People's Democratic Republic. */
  LA("Lao People's Democratic Republic"),
  /** Lebanon. */
  LB("Lebanon"),
  /** Saint Lucia. */
  LC("Saint Lucia"),
  /** Liechtenstein. */
  LI("Liechtenstein"),
  /** Sri Lanka. */
  LK("Sri Lanka"),
  /** Liberia. */
  LR("Liberia"),
  /** Lesotho. */
  LS("Lesotho"),
  /** Lithuania. */
  LT("Lithuania"),
  /** Luxembourg. */
  LU("Luxembourg"),
  /** Latvia. */
  LV("Latvia"),
  /** Libya. */
  LY("Libya"),
  /** Morocco. */
  MA("Morocco"),
  /** Monaco. */
  MC("Monaco"),
  /** Moldova, Republic of. */
  MD("Moldova, Republic of"),
  /** Montenegro. */
  ME("Montenegro"),
  /** Saint Martin (French part). */
  MF("Saint Martin (French part)"),
  /** Madagascar. */
  MG("Madagascar"),
  /** Marshall Islands. */
  MH("Marshall Islands"),
  /** North Macedonia. */
  MK("North Macedonia"),
  /** Mali. */
  ML("Mali"),
  /** Myanmar. */
  MM("Myanmar"),
  /** Mongolia. */
  MN("Mongolia"),
  /** Macao. */
  MO("Macao"),
  /** Northern Mariana Islands. */
  MP("Northern Mariana Islands"),
  /** Martinique. */
  MQ("Martinique"),
  /** Mauritania. */
  MR("Mauritania"),
  /** Montserrat. */
  MS("Montserrat"),
  /** Malta. */
  MT("Malta"),
  /** Mauritius. */
  MU("Mauritius"),
  /** Maldives. */
  MV("Maldives"),
  /** Malawi. */
  MW("Malawi"),
  /** Mexico. */
  MX("Mexico"),
  /** Malaysia. */
  MY("Malaysia"),
  /** Mozambique. */
  MZ("Mozambique"),
  /** Namibia. */
  NA("Namibia"),
  /** New Caledonia. */
  NC("New Caledonia"),
  /** Niger. */
  NE("Niger"),
  /** Norfolk Island. */
  NF("Norfolk Island"),
  /** Nigeria. */
  NG("Nigeria"),
  /** Nicaragua. */
  NI("Nicaragua"),
  /** Netherlands, Kingdom of the. */
  NL("Netherlands, Kingdom of the"),
  /** Norway. */
  NO("Norway"),
  /** Nepal. */
  NP("Nepal"),
  /** Nauru. */
  NR("Nauru"),
  /** Niue. */
  NU("Niue"),
  /** New Zealand. */
  NZ("New Zealand"),
  /** Oman. */
  OM("Oman"),
  /** Panama. */
  PA("Panama"),
  /** Peru. */
  PE("Peru"),
  /** French Polynesia. */
  PF("French Polynesia"),
  /** Papua New Guinea. */
  PG("Papua New Guinea"),
  /** Philippines. */
  PH("Philippines"),
  /** Pakistan. */
  PK("Pakistan"),
  /** Poland. */
  PL("Poland"),
  /** Saint Pierre and Miquelon. */
  PM("Saint Pierre and Miquelon"),
  /** Pitcairn. */
  PN("Pitcairn"),
  /** Puerto Rico. */
  PR("Puerto Rico"),
  /** Palestine, State of. */
  PS("Palestine, State of"),
  /** Portugal. */
  PT("Portugal"),
  /** Palau. */
  PW("Palau"),
  /** Paraguay. */
  PY("Paraguay"),
  /** Qatar. */
  QA("Qatar"),
  /** Réunion. */
  RE("Réunion"),
  /** Romania. */
  RO("Romania"),
  /** Serbia. */
  RS("Serbia"),
  /** Russian Federation. */
  RU("Russian Federation"),
  /** Rwanda. */
  RW("Rwanda"),
  /** Saudi Arabia. */
  SA("Saudi Arabia"),
  /** Solomon Islands. */
  SB("Solomon Islands"),
  /** Seychelles. */
  SC("Seychelles"),
  /** Sudan. */
  SD("Sudan"),
  /** Sweden. */
  SE("Sweden"),
  /** Singapore. */
  SG("Singapore"),
  /** Saint Helena, Ascension and Tristan da Cunha. */
  SH("Saint Helena, Ascension and Tristan da Cunha"),
  /** Slovenia. */
  SI("Slovenia"),
  /** Svalbard and Jan Mayen. */
  SJ("Svalbard and Jan Mayen"),
  /** Slovakia. */
  SK("Slovakia"),
  /** Sierra Leone. */
  SL("Sierra Leone"),
  /** San Marino. */
  SM("San Marino"),
  /** Senegal. */
  SN("Senegal"),
  /** Somalia. */
  SO("Somalia"),
  /** Suriname. */
  SR("Suriname"),
  /** South Sudan. */
  SS("South Sudan"),
  /** Sao Tome and Principe. */
  ST("Sao Tome and Principe"),
  /** El Salvador. */
  SV("El Salvador"),
  /** Sint Maarten (Dutch part). */
  SX("Sint Maarten (Dutch part)"),
  /** Syrian Arab Republic. */
  SY("Syrian Arab Republic"),
  /** Eswatini. */
  SZ("Eswatini"),
  /** Turks and Caicos Islands. */
  TC("Turks and Caicos Islands"),
  /** Chad. */
  TD("Chad"),
  /** French Southern Territories. */
  TF("French Southern Territories"),
  /** Togo. */
  TG("Togo"),
  /** Thailand. */
  TH("Thailand"),
  /** Tajikistan. */
  TJ("Tajikistan"),
  /** Tokelau. */
  TK("Tokelau"),
  /** Timor-Leste. */
  TL("Timor-Leste"),
  /** Turkmenistan. */
  TM("Turkmenistan"),
  /** Tunisia. */
  TN("Tunisia"),
  /** Tonga. */
  TO("Tonga"),
  /** Türkiye. */
  TR("Türkiye"),
  /** Trinidad and Tobago. */
  TT("Trinidad and Tobago"),
  /** Tuvalu. */
  TV("Tuvalu"),
  /** Taiwan, Province of China. */
  TW("Taiwan, Province of China"),
  /** Tanzania, United Republic of. */
  TZ("Tanzania, United Republic of"),
  /** Ukraine. */
  UA("Ukraine"),
  /** Uganda. */
  UG("Uganda"),
  /** United States Minor Outlying Islands. */
  UM("United States Minor Outlying Islands"),
  /** United States of America. */
  US("United States of America"),
  /** Uruguay. */
  UY("Uruguay"),
  /** Uzbekistan. */
  UZ("Uzbekistan"),
  /** Holy See. */
  VA("Holy See"),
  /** Saint Vincent and the Grenadines. */
  VC("Saint Vincent and the Grenadines"),
  /** Venezuela, Bolivarian Republic of. */
  VE("Venezuela, Bolivarian Republic of"),
  /** Virgin Islands (British). */
  VG("Virgin Islands (British)"),
  /** Virgin Islands (U.S.). */
  VI("Virgin Islands (U.S.)"),
  /** Viet Nam. */
  VN("Viet Nam"),
  /** Vanuatu. */
  VU("Vanuatu"),
  /** Wallis and Futuna. */
  WF("Wallis and Futuna"),
  /** Samoa. */
  WS("Samoa"),
  /** Kosovo. */
  XK("Kosovo"),
  /** Yemen. */
  YE("Yemen"),
  /** Mayotte. */
  YT("Mayotte"),
  /** South Africa. */
  ZA("South Africa"),
  /** Zambia. */
  ZM("Zambia"),
  /** Zimbabwe. */
  ZW("Zimbabwe");

  /** English name. */
  public final String label;

  Country(String label) {
    this.label = label;
  }

  /** Query value for {@code cc}, such as {@code us}. */
  public String wire() {
    return name().toLowerCase(Locale.ROOT);
  }

  /** Member for a store code, or null. Case and surrounding space are ignored. */
  public static Country fromWire(String code) {
    if (code == null) return null;
    String text = code.trim().toLowerCase(Locale.ROOT);
    if (text.isEmpty()) return null;
    return BY_WIRE.get(text);
  }

  private static final Map<String, Country> BY_WIRE = new HashMap<>();

  static {
    for (Country country : values()) {
      BY_WIRE.put(country.wire(), country);
    }
  }
}
