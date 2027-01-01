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
 * Store region for `cc`.
 * Every ISO 3166-1 alpha-2 code, plus `EU` (euro prices) and `XK` (Kosovo).
 * The query value is lowercase (`us`).
 */
export class Country {
  private constructor(
    readonly wire: string,
    readonly label: string,
  ) {}

  /** Andorra. */
  static readonly AD = new Country("ad", "Andorra");

  /** United Arab Emirates. */
  static readonly AE = new Country("ae", "United Arab Emirates");

  /** Afghanistan. */
  static readonly AF = new Country("af", "Afghanistan");

  /** Antigua and Barbuda. */
  static readonly AG = new Country("ag", "Antigua and Barbuda");

  /** Anguilla. */
  static readonly AI = new Country("ai", "Anguilla");

  /** Albania. */
  static readonly AL = new Country("al", "Albania");

  /** Armenia. */
  static readonly AM = new Country("am", "Armenia");

  /** Angola. */
  static readonly AO = new Country("ao", "Angola");

  /** Antarctica. */
  static readonly AQ = new Country("aq", "Antarctica");

  /** Argentina. */
  static readonly AR = new Country("ar", "Argentina");

  /** American Samoa. */
  static readonly AS = new Country("as", "American Samoa");

  /** Austria. */
  static readonly AT = new Country("at", "Austria");

  /** Australia. */
  static readonly AU = new Country("au", "Australia");

  /** Aruba. */
  static readonly AW = new Country("aw", "Aruba");

  /** Åland Islands. */
  static readonly AX = new Country("ax", "Åland Islands");

  /** Azerbaijan. */
  static readonly AZ = new Country("az", "Azerbaijan");

  /** Bosnia and Herzegovina. */
  static readonly BA = new Country("ba", "Bosnia and Herzegovina");

  /** Barbados. */
  static readonly BB = new Country("bb", "Barbados");

  /** Bangladesh. */
  static readonly BD = new Country("bd", "Bangladesh");

  /** Belgium. */
  static readonly BE = new Country("be", "Belgium");

  /** Burkina Faso. */
  static readonly BF = new Country("bf", "Burkina Faso");

  /** Bulgaria. */
  static readonly BG = new Country("bg", "Bulgaria");

  /** Bahrain. */
  static readonly BH = new Country("bh", "Bahrain");

  /** Burundi. */
  static readonly BI = new Country("bi", "Burundi");

  /** Benin. */
  static readonly BJ = new Country("bj", "Benin");

  /** Saint Barthélemy. */
  static readonly BL = new Country("bl", "Saint Barthélemy");

  /** Bermuda. */
  static readonly BM = new Country("bm", "Bermuda");

  /** Brunei Darussalam. */
  static readonly BN = new Country("bn", "Brunei Darussalam");

  /** Bolivia, Plurinational State of. */
  static readonly BO = new Country("bo", "Bolivia, Plurinational State of");

  /** Bonaire, Sint Eustatius and Saba. */
  static readonly BQ = new Country("bq", "Bonaire, Sint Eustatius and Saba");

  /** Brazil. */
  static readonly BR = new Country("br", "Brazil");

  /** Bahamas. */
  static readonly BS = new Country("bs", "Bahamas");

  /** Bhutan. */
  static readonly BT = new Country("bt", "Bhutan");

  /** Bouvet Island. */
  static readonly BV = new Country("bv", "Bouvet Island");

  /** Botswana. */
  static readonly BW = new Country("bw", "Botswana");

  /** Belarus. */
  static readonly BY = new Country("by", "Belarus");

  /** Belize. */
  static readonly BZ = new Country("bz", "Belize");

  /** Canada. */
  static readonly CA = new Country("ca", "Canada");

  /** Cocos (Keeling) Islands. */
  static readonly CC = new Country("cc", "Cocos (Keeling) Islands");

  /** Congo, Democratic Republic of the. */
  static readonly CD = new Country("cd", "Congo, Democratic Republic of the");

  /** Central African Republic. */
  static readonly CF = new Country("cf", "Central African Republic");

  /** Congo. */
  static readonly CG = new Country("cg", "Congo");

  /** Switzerland. */
  static readonly CH = new Country("ch", "Switzerland");

  /** Côte d'Ivoire. */
  static readonly CI = new Country("ci", "Côte d'Ivoire");

  /** Cook Islands. */
  static readonly CK = new Country("ck", "Cook Islands");

  /** Chile. */
  static readonly CL = new Country("cl", "Chile");

  /** Cameroon. */
  static readonly CM = new Country("cm", "Cameroon");

  /** China. */
  static readonly CN = new Country("cn", "China");

  /** Colombia. */
  static readonly CO = new Country("co", "Colombia");

  /** Costa Rica. */
  static readonly CR = new Country("cr", "Costa Rica");

  /** Cuba. */
  static readonly CU = new Country("cu", "Cuba");

  /** Cabo Verde. */
  static readonly CV = new Country("cv", "Cabo Verde");

  /** Curaçao. */
  static readonly CW = new Country("cw", "Curaçao");

  /** Christmas Island. */
  static readonly CX = new Country("cx", "Christmas Island");

  /** Cyprus. */
  static readonly CY = new Country("cy", "Cyprus");

  /** Czechia. */
  static readonly CZ = new Country("cz", "Czechia");

  /** Germany. */
  static readonly DE = new Country("de", "Germany");

  /** Djibouti. */
  static readonly DJ = new Country("dj", "Djibouti");

  /** Denmark. */
  static readonly DK = new Country("dk", "Denmark");

  /** Dominica. */
  static readonly DM = new Country("dm", "Dominica");

  /** Dominican Republic. */
  static readonly DO = new Country("do", "Dominican Republic");

  /** Algeria. */
  static readonly DZ = new Country("dz", "Algeria");

  /** Ecuador. */
  static readonly EC = new Country("ec", "Ecuador");

  /** Estonia. */
  static readonly EE = new Country("ee", "Estonia");

  /** Egypt. */
  static readonly EG = new Country("eg", "Egypt");

  /** Western Sahara. */
  static readonly EH = new Country("eh", "Western Sahara");

  /** Eritrea. */
  static readonly ER = new Country("er", "Eritrea");

  /** Spain. */
  static readonly ES = new Country("es", "Spain");

  /** Ethiopia. */
  static readonly ET = new Country("et", "Ethiopia");

  /** Euro store region. */
  static readonly EU = new Country("eu", "Euro store region");

  /** Finland. */
  static readonly FI = new Country("fi", "Finland");

  /** Fiji. */
  static readonly FJ = new Country("fj", "Fiji");

  /** Falkland Islands (Malvinas). */
  static readonly FK = new Country("fk", "Falkland Islands (Malvinas)");

  /** Micronesia, Federated States of. */
  static readonly FM = new Country("fm", "Micronesia, Federated States of");

  /** Faroe Islands. */
  static readonly FO = new Country("fo", "Faroe Islands");

  /** France. */
  static readonly FR = new Country("fr", "France");

  /** Gabon. */
  static readonly GA = new Country("ga", "Gabon");

  /** United Kingdom of Great Britain and Northern Ireland. */
  static readonly GB = new Country(
    "gb",
    "United Kingdom of Great Britain and Northern Ireland",
  );

  /** Grenada. */
  static readonly GD = new Country("gd", "Grenada");

  /** Georgia. */
  static readonly GE = new Country("ge", "Georgia");

  /** French Guiana. */
  static readonly GF = new Country("gf", "French Guiana");

  /** Guernsey. */
  static readonly GG = new Country("gg", "Guernsey");

  /** Ghana. */
  static readonly GH = new Country("gh", "Ghana");

  /** Gibraltar. */
  static readonly GI = new Country("gi", "Gibraltar");

  /** Greenland. */
  static readonly GL = new Country("gl", "Greenland");

  /** Gambia. */
  static readonly GM = new Country("gm", "Gambia");

  /** Guinea. */
  static readonly GN = new Country("gn", "Guinea");

  /** Guadeloupe. */
  static readonly GP = new Country("gp", "Guadeloupe");

  /** Equatorial Guinea. */
  static readonly GQ = new Country("gq", "Equatorial Guinea");

  /** Greece. */
  static readonly GR = new Country("gr", "Greece");

  /** South Georgia and the South Sandwich Islands. */
  static readonly GS = new Country(
    "gs",
    "South Georgia and the South Sandwich Islands",
  );

  /** Guatemala. */
  static readonly GT = new Country("gt", "Guatemala");

  /** Guam. */
  static readonly GU = new Country("gu", "Guam");

  /** Guinea-Bissau. */
  static readonly GW = new Country("gw", "Guinea-Bissau");

  /** Guyana. */
  static readonly GY = new Country("gy", "Guyana");

  /** Hong Kong. */
  static readonly HK = new Country("hk", "Hong Kong");

  /** Heard Island and McDonald Islands. */
  static readonly HM = new Country("hm", "Heard Island and McDonald Islands");

  /** Honduras. */
  static readonly HN = new Country("hn", "Honduras");

  /** Croatia. */
  static readonly HR = new Country("hr", "Croatia");

  /** Haiti. */
  static readonly HT = new Country("ht", "Haiti");

  /** Hungary. */
  static readonly HU = new Country("hu", "Hungary");

  /** Indonesia. */
  static readonly ID = new Country("id", "Indonesia");

  /** Ireland. */
  static readonly IE = new Country("ie", "Ireland");

  /** Israel. */
  static readonly IL = new Country("il", "Israel");

  /** Isle of Man. */
  static readonly IM = new Country("im", "Isle of Man");

  /** India. */
  static readonly IN = new Country("in", "India");

  /** British Indian Ocean Territory. */
  static readonly IO = new Country("io", "British Indian Ocean Territory");

  /** Iraq. */
  static readonly IQ = new Country("iq", "Iraq");

  /** Iran, Islamic Republic of. */
  static readonly IR = new Country("ir", "Iran, Islamic Republic of");

  /** Iceland. */
  static readonly IS = new Country("is", "Iceland");

  /** Italy. */
  static readonly IT = new Country("it", "Italy");

  /** Jersey. */
  static readonly JE = new Country("je", "Jersey");

  /** Jamaica. */
  static readonly JM = new Country("jm", "Jamaica");

  /** Jordan. */
  static readonly JO = new Country("jo", "Jordan");

  /** Japan. */
  static readonly JP = new Country("jp", "Japan");

  /** Kenya. */
  static readonly KE = new Country("ke", "Kenya");

  /** Kyrgyzstan. */
  static readonly KG = new Country("kg", "Kyrgyzstan");

  /** Cambodia. */
  static readonly KH = new Country("kh", "Cambodia");

  /** Kiribati. */
  static readonly KI = new Country("ki", "Kiribati");

  /** Comoros. */
  static readonly KM = new Country("km", "Comoros");

  /** Saint Kitts and Nevis. */
  static readonly KN = new Country("kn", "Saint Kitts and Nevis");

  /** Korea, Democratic People's Republic of. */
  static readonly KP = new Country(
    "kp",
    "Korea, Democratic People's Republic of",
  );

  /** Korea, Republic of. */
  static readonly KR = new Country("kr", "Korea, Republic of");

  /** Kuwait. */
  static readonly KW = new Country("kw", "Kuwait");

  /** Cayman Islands. */
  static readonly KY = new Country("ky", "Cayman Islands");

  /** Kazakhstan. */
  static readonly KZ = new Country("kz", "Kazakhstan");

  /** Lao People's Democratic Republic. */
  static readonly LA = new Country("la", "Lao People's Democratic Republic");

  /** Lebanon. */
  static readonly LB = new Country("lb", "Lebanon");

  /** Saint Lucia. */
  static readonly LC = new Country("lc", "Saint Lucia");

  /** Liechtenstein. */
  static readonly LI = new Country("li", "Liechtenstein");

  /** Sri Lanka. */
  static readonly LK = new Country("lk", "Sri Lanka");

  /** Liberia. */
  static readonly LR = new Country("lr", "Liberia");

  /** Lesotho. */
  static readonly LS = new Country("ls", "Lesotho");

  /** Lithuania. */
  static readonly LT = new Country("lt", "Lithuania");

  /** Luxembourg. */
  static readonly LU = new Country("lu", "Luxembourg");

  /** Latvia. */
  static readonly LV = new Country("lv", "Latvia");

  /** Libya. */
  static readonly LY = new Country("ly", "Libya");

  /** Morocco. */
  static readonly MA = new Country("ma", "Morocco");

  /** Monaco. */
  static readonly MC = new Country("mc", "Monaco");

  /** Moldova, Republic of. */
  static readonly MD = new Country("md", "Moldova, Republic of");

  /** Montenegro. */
  static readonly ME = new Country("me", "Montenegro");

  /** Saint Martin (French part). */
  static readonly MF = new Country("mf", "Saint Martin (French part)");

  /** Madagascar. */
  static readonly MG = new Country("mg", "Madagascar");

  /** Marshall Islands. */
  static readonly MH = new Country("mh", "Marshall Islands");

  /** North Macedonia. */
  static readonly MK = new Country("mk", "North Macedonia");

  /** Mali. */
  static readonly ML = new Country("ml", "Mali");

  /** Myanmar. */
  static readonly MM = new Country("mm", "Myanmar");

  /** Mongolia. */
  static readonly MN = new Country("mn", "Mongolia");

  /** Macao. */
  static readonly MO = new Country("mo", "Macao");

  /** Northern Mariana Islands. */
  static readonly MP = new Country("mp", "Northern Mariana Islands");

  /** Martinique. */
  static readonly MQ = new Country("mq", "Martinique");

  /** Mauritania. */
  static readonly MR = new Country("mr", "Mauritania");

  /** Montserrat. */
  static readonly MS = new Country("ms", "Montserrat");

  /** Malta. */
  static readonly MT = new Country("mt", "Malta");

  /** Mauritius. */
  static readonly MU = new Country("mu", "Mauritius");

  /** Maldives. */
  static readonly MV = new Country("mv", "Maldives");

  /** Malawi. */
  static readonly MW = new Country("mw", "Malawi");

  /** Mexico. */
  static readonly MX = new Country("mx", "Mexico");

  /** Malaysia. */
  static readonly MY = new Country("my", "Malaysia");

  /** Mozambique. */
  static readonly MZ = new Country("mz", "Mozambique");

  /** Namibia. */
  static readonly NA = new Country("na", "Namibia");

  /** New Caledonia. */
  static readonly NC = new Country("nc", "New Caledonia");

  /** Niger. */
  static readonly NE = new Country("ne", "Niger");

  /** Norfolk Island. */
  static readonly NF = new Country("nf", "Norfolk Island");

  /** Nigeria. */
  static readonly NG = new Country("ng", "Nigeria");

  /** Nicaragua. */
  static readonly NI = new Country("ni", "Nicaragua");

  /** Netherlands, Kingdom of the. */
  static readonly NL = new Country("nl", "Netherlands, Kingdom of the");

  /** Norway. */
  static readonly NO = new Country("no", "Norway");

  /** Nepal. */
  static readonly NP = new Country("np", "Nepal");

  /** Nauru. */
  static readonly NR = new Country("nr", "Nauru");

  /** Niue. */
  static readonly NU = new Country("nu", "Niue");

  /** New Zealand. */
  static readonly NZ = new Country("nz", "New Zealand");

  /** Oman. */
  static readonly OM = new Country("om", "Oman");

  /** Panama. */
  static readonly PA = new Country("pa", "Panama");

  /** Peru. */
  static readonly PE = new Country("pe", "Peru");

  /** French Polynesia. */
  static readonly PF = new Country("pf", "French Polynesia");

  /** Papua New Guinea. */
  static readonly PG = new Country("pg", "Papua New Guinea");

  /** Philippines. */
  static readonly PH = new Country("ph", "Philippines");

  /** Pakistan. */
  static readonly PK = new Country("pk", "Pakistan");

  /** Poland. */
  static readonly PL = new Country("pl", "Poland");

  /** Saint Pierre and Miquelon. */
  static readonly PM = new Country("pm", "Saint Pierre and Miquelon");

  /** Pitcairn. */
  static readonly PN = new Country("pn", "Pitcairn");

  /** Puerto Rico. */
  static readonly PR = new Country("pr", "Puerto Rico");

  /** Palestine, State of. */
  static readonly PS = new Country("ps", "Palestine, State of");

  /** Portugal. */
  static readonly PT = new Country("pt", "Portugal");

  /** Palau. */
  static readonly PW = new Country("pw", "Palau");

  /** Paraguay. */
  static readonly PY = new Country("py", "Paraguay");

  /** Qatar. */
  static readonly QA = new Country("qa", "Qatar");

  /** Réunion. */
  static readonly RE = new Country("re", "Réunion");

  /** Romania. */
  static readonly RO = new Country("ro", "Romania");

  /** Serbia. */
  static readonly RS = new Country("rs", "Serbia");

  /** Russian Federation. */
  static readonly RU = new Country("ru", "Russian Federation");

  /** Rwanda. */
  static readonly RW = new Country("rw", "Rwanda");

  /** Saudi Arabia. */
  static readonly SA = new Country("sa", "Saudi Arabia");

  /** Solomon Islands. */
  static readonly SB = new Country("sb", "Solomon Islands");

  /** Seychelles. */
  static readonly SC = new Country("sc", "Seychelles");

  /** Sudan. */
  static readonly SD = new Country("sd", "Sudan");

  /** Sweden. */
  static readonly SE = new Country("se", "Sweden");

  /** Singapore. */
  static readonly SG = new Country("sg", "Singapore");

  /** Saint Helena, Ascension and Tristan da Cunha. */
  static readonly SH = new Country(
    "sh",
    "Saint Helena, Ascension and Tristan da Cunha",
  );

  /** Slovenia. */
  static readonly SI = new Country("si", "Slovenia");

  /** Svalbard and Jan Mayen. */
  static readonly SJ = new Country("sj", "Svalbard and Jan Mayen");

  /** Slovakia. */
  static readonly SK = new Country("sk", "Slovakia");

  /** Sierra Leone. */
  static readonly SL = new Country("sl", "Sierra Leone");

  /** San Marino. */
  static readonly SM = new Country("sm", "San Marino");

  /** Senegal. */
  static readonly SN = new Country("sn", "Senegal");

  /** Somalia. */
  static readonly SO = new Country("so", "Somalia");

  /** Suriname. */
  static readonly SR = new Country("sr", "Suriname");

  /** South Sudan. */
  static readonly SS = new Country("ss", "South Sudan");

  /** Sao Tome and Principe. */
  static readonly ST = new Country("st", "Sao Tome and Principe");

  /** El Salvador. */
  static readonly SV = new Country("sv", "El Salvador");

  /** Sint Maarten (Dutch part). */
  static readonly SX = new Country("sx", "Sint Maarten (Dutch part)");

  /** Syrian Arab Republic. */
  static readonly SY = new Country("sy", "Syrian Arab Republic");

  /** Eswatini. */
  static readonly SZ = new Country("sz", "Eswatini");

  /** Turks and Caicos Islands. */
  static readonly TC = new Country("tc", "Turks and Caicos Islands");

  /** Chad. */
  static readonly TD = new Country("td", "Chad");

  /** French Southern Territories. */
  static readonly TF = new Country("tf", "French Southern Territories");

  /** Togo. */
  static readonly TG = new Country("tg", "Togo");

  /** Thailand. */
  static readonly TH = new Country("th", "Thailand");

  /** Tajikistan. */
  static readonly TJ = new Country("tj", "Tajikistan");

  /** Tokelau. */
  static readonly TK = new Country("tk", "Tokelau");

  /** Timor-Leste. */
  static readonly TL = new Country("tl", "Timor-Leste");

  /** Turkmenistan. */
  static readonly TM = new Country("tm", "Turkmenistan");

  /** Tunisia. */
  static readonly TN = new Country("tn", "Tunisia");

  /** Tonga. */
  static readonly TO = new Country("to", "Tonga");

  /** Türkiye. */
  static readonly TR = new Country("tr", "Türkiye");

  /** Trinidad and Tobago. */
  static readonly TT = new Country("tt", "Trinidad and Tobago");

  /** Tuvalu. */
  static readonly TV = new Country("tv", "Tuvalu");

  /** Taiwan, Province of China. */
  static readonly TW = new Country("tw", "Taiwan, Province of China");

  /** Tanzania, United Republic of. */
  static readonly TZ = new Country("tz", "Tanzania, United Republic of");

  /** Ukraine. */
  static readonly UA = new Country("ua", "Ukraine");

  /** Uganda. */
  static readonly UG = new Country("ug", "Uganda");

  /** United States Minor Outlying Islands. */
  static readonly UM = new Country(
    "um",
    "United States Minor Outlying Islands",
  );

  /** United States of America. */
  static readonly US = new Country("us", "United States of America");

  /** Uruguay. */
  static readonly UY = new Country("uy", "Uruguay");

  /** Uzbekistan. */
  static readonly UZ = new Country("uz", "Uzbekistan");

  /** Holy See. */
  static readonly VA = new Country("va", "Holy See");

  /** Saint Vincent and the Grenadines. */
  static readonly VC = new Country("vc", "Saint Vincent and the Grenadines");

  /** Venezuela, Bolivarian Republic of. */
  static readonly VE = new Country("ve", "Venezuela, Bolivarian Republic of");

  /** Virgin Islands (British). */
  static readonly VG = new Country("vg", "Virgin Islands (British)");

  /** Virgin Islands (U.S.). */
  static readonly VI = new Country("vi", "Virgin Islands (U.S.)");

  /** Viet Nam. */
  static readonly VN = new Country("vn", "Viet Nam");

  /** Vanuatu. */
  static readonly VU = new Country("vu", "Vanuatu");

  /** Wallis and Futuna. */
  static readonly WF = new Country("wf", "Wallis and Futuna");

  /** Samoa. */
  static readonly WS = new Country("ws", "Samoa");

  /** Kosovo. */
  static readonly XK = new Country("xk", "Kosovo");

  /** Yemen. */
  static readonly YE = new Country("ye", "Yemen");

  /** Mayotte. */
  static readonly YT = new Country("yt", "Mayotte");

  /** South Africa. */
  static readonly ZA = new Country("za", "South Africa");

  /** Zambia. */
  static readonly ZM = new Country("zm", "Zambia");

  /** Zimbabwe. */
  static readonly ZW = new Country("zw", "Zimbabwe");

  /**
   * Member for a store code, or undefined.
   * Case and surrounding space are ignored.
   */
  static fromWire(code: string | null | undefined): Country | undefined {
    if (code == null) return undefined;
    const text = code.trim().toLowerCase();
    if (!text) return undefined;
    return COUNTRY_BY_WIRE.get(text);
  }
}

export const COUNTRIES = [
  Country.AD,
  Country.AE,
  Country.AF,
  Country.AG,
  Country.AI,
  Country.AL,
  Country.AM,
  Country.AO,
  Country.AQ,
  Country.AR,
  Country.AS,
  Country.AT,
  Country.AU,
  Country.AW,
  Country.AX,
  Country.AZ,
  Country.BA,
  Country.BB,
  Country.BD,
  Country.BE,
  Country.BF,
  Country.BG,
  Country.BH,
  Country.BI,
  Country.BJ,
  Country.BL,
  Country.BM,
  Country.BN,
  Country.BO,
  Country.BQ,
  Country.BR,
  Country.BS,
  Country.BT,
  Country.BV,
  Country.BW,
  Country.BY,
  Country.BZ,
  Country.CA,
  Country.CC,
  Country.CD,
  Country.CF,
  Country.CG,
  Country.CH,
  Country.CI,
  Country.CK,
  Country.CL,
  Country.CM,
  Country.CN,
  Country.CO,
  Country.CR,
  Country.CU,
  Country.CV,
  Country.CW,
  Country.CX,
  Country.CY,
  Country.CZ,
  Country.DE,
  Country.DJ,
  Country.DK,
  Country.DM,
  Country.DO,
  Country.DZ,
  Country.EC,
  Country.EE,
  Country.EG,
  Country.EH,
  Country.ER,
  Country.ES,
  Country.ET,
  Country.EU,
  Country.FI,
  Country.FJ,
  Country.FK,
  Country.FM,
  Country.FO,
  Country.FR,
  Country.GA,
  Country.GB,
  Country.GD,
  Country.GE,
  Country.GF,
  Country.GG,
  Country.GH,
  Country.GI,
  Country.GL,
  Country.GM,
  Country.GN,
  Country.GP,
  Country.GQ,
  Country.GR,
  Country.GS,
  Country.GT,
  Country.GU,
  Country.GW,
  Country.GY,
  Country.HK,
  Country.HM,
  Country.HN,
  Country.HR,
  Country.HT,
  Country.HU,
  Country.ID,
  Country.IE,
  Country.IL,
  Country.IM,
  Country.IN,
  Country.IO,
  Country.IQ,
  Country.IR,
  Country.IS,
  Country.IT,
  Country.JE,
  Country.JM,
  Country.JO,
  Country.JP,
  Country.KE,
  Country.KG,
  Country.KH,
  Country.KI,
  Country.KM,
  Country.KN,
  Country.KP,
  Country.KR,
  Country.KW,
  Country.KY,
  Country.KZ,
  Country.LA,
  Country.LB,
  Country.LC,
  Country.LI,
  Country.LK,
  Country.LR,
  Country.LS,
  Country.LT,
  Country.LU,
  Country.LV,
  Country.LY,
  Country.MA,
  Country.MC,
  Country.MD,
  Country.ME,
  Country.MF,
  Country.MG,
  Country.MH,
  Country.MK,
  Country.ML,
  Country.MM,
  Country.MN,
  Country.MO,
  Country.MP,
  Country.MQ,
  Country.MR,
  Country.MS,
  Country.MT,
  Country.MU,
  Country.MV,
  Country.MW,
  Country.MX,
  Country.MY,
  Country.MZ,
  Country.NA,
  Country.NC,
  Country.NE,
  Country.NF,
  Country.NG,
  Country.NI,
  Country.NL,
  Country.NO,
  Country.NP,
  Country.NR,
  Country.NU,
  Country.NZ,
  Country.OM,
  Country.PA,
  Country.PE,
  Country.PF,
  Country.PG,
  Country.PH,
  Country.PK,
  Country.PL,
  Country.PM,
  Country.PN,
  Country.PR,
  Country.PS,
  Country.PT,
  Country.PW,
  Country.PY,
  Country.QA,
  Country.RE,
  Country.RO,
  Country.RS,
  Country.RU,
  Country.RW,
  Country.SA,
  Country.SB,
  Country.SC,
  Country.SD,
  Country.SE,
  Country.SG,
  Country.SH,
  Country.SI,
  Country.SJ,
  Country.SK,
  Country.SL,
  Country.SM,
  Country.SN,
  Country.SO,
  Country.SR,
  Country.SS,
  Country.ST,
  Country.SV,
  Country.SX,
  Country.SY,
  Country.SZ,
  Country.TC,
  Country.TD,
  Country.TF,
  Country.TG,
  Country.TH,
  Country.TJ,
  Country.TK,
  Country.TL,
  Country.TM,
  Country.TN,
  Country.TO,
  Country.TR,
  Country.TT,
  Country.TV,
  Country.TW,
  Country.TZ,
  Country.UA,
  Country.UG,
  Country.UM,
  Country.US,
  Country.UY,
  Country.UZ,
  Country.VA,
  Country.VC,
  Country.VE,
  Country.VG,
  Country.VI,
  Country.VN,
  Country.VU,
  Country.WF,
  Country.WS,
  Country.XK,
  Country.YE,
  Country.YT,
  Country.ZA,
  Country.ZM,
  Country.ZW,
] as const;

const COUNTRY_BY_WIRE = new Map<string, Country>(
  COUNTRIES.map((country) => [country.wire, country]),
);
