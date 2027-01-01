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
 * Common studio names for `studio` and `sceneHeatmap`.
 * Each value is the exact catalog token, not a substring.
 * Any other name from the studios CSV is still a plain string.
 * `MusicalPig` is the forthcoming Musical Pig catalog name.
 */
export const Studios = {
  MusicalPig: "Musical Pig",
  Valve: "Valve",
  Ubisoft: "Ubisoft",
  ElectronicArts: "Electronic Arts",
  TwoK: "2K",
  Activision: "Activision",
  Blizzard: "Blizzard Entertainment",
  Bethesda: "Bethesda Softworks",
  BethesdaGameStudios: "Bethesda Game Studios",
  Rockstar: "Rockstar Games",
  Capcom: "CAPCOM",
  Sega: "SEGA",
  SquareEnix: "Square Enix",
  BandaiNamco: "Bandai Namco Entertainment",
  KoeiTecmo: "KOEI TECMO GAMES",
  Paradox: "Paradox Interactive",
  ThqNordic: "THQ Nordic",
  XboxGameStudios: "Xbox Game Studios",
  PlayStationPublishing: "PlayStation Publishing",
  Devolver: "Devolver Digital",
  FocusEntertainment: "Focus Entertainment",
  Team17: "Team17",
  CreativeAssembly: "CREATIVE ASSEMBLY",
  WarnerBros: "Warner Bros. Interactive Entertainment",
  CdProjektRed: "CD PROJEKT RED",
  FromSoftware: "FromSoftware",
  Larian: "Larian Studios",
  Obsidian: "Obsidian Entertainment",
  BioWare: "BioWare",
  Firaxis: "Firaxis Games",
  IdSoftware: "id Software",
  Mojang: "Mojang Studios",
  EpicGames: "Epic Games",
  CoffeeStain: "Coffee Stain Publishing",
  HoodedHorse: "Hooded Horse",
  RawFury: "Raw Fury",
  TinyBuild: "tinyBuild",
  Daedalic: "Daedalic Entertainment",
  DeepSilver: "Deep Silver",
  Annapurna: "Annapurna Interactive",
  Klei: "Klei Entertainment",
  Arrowhead: "Arrowhead Game Studios",
  Relic: "Relic Entertainment",
  Fatshark: "Fatshark",
  HelloGames: "Hello Games",
  Facepunch: "Facepunch Studios",
  Supergiant: "Supergiant Games",
  NihonFalcom: "Nihon Falcom",
  ArcSystemWorks: "Arc System Works",
  Rebellion: "Rebellion",
  NewBlood: "New Blood Interactive",
} as const;

/** A common studio name, or any other exact catalog token. */
export type StudioName = (typeof Studios)[keyof typeof Studios];
