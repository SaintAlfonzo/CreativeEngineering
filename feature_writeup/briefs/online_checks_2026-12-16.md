<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Online checks 2026-12-16

Three investigations, nothing built. Rows: `temperature #164` (CA-Q2), `biomes #31` (D71), `mod-integration #231` (D87).
Sources are Modrinth and CurseForge pages and the Modrinth API read on 2026-12-16. License text on pages was not
re-read in full; confirm before copying any art.

## 1. Snowshoe or snow-boot art (`temperature #164`, CA-Q2)

Finding: the only candidate with an open license and a 1.19.2 version is Artifacts (MIT per Modrinth; its Snowshoes
item exists). Check that the MIT grant covers the assets, not only code, before copying the texture.

| Mod | Version / MC | License | 1.19.2? | Link | Note |
|---|---|---|---|---|---|
| Artifacts | many; 1.19 to 1.21.1 | MIT (Modrinth metadata) | Yes | [Modrinth](https://modrinth.com/mod/artifacts), [source](https://github.com/ochotonida/artifacts) | Has a Snowshoes item (walk on powder snow). Best candidate; verify asset license in the repo |
| Traveler's Boots | 1.19.2 to 26.1.2 | MIT | Yes | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/travelers-boots), [source](https://github.com/IGgnom/TravelersBoots) | Boots that walk on powder snow; art is plain boots, not a snowshoe |
| Winter Essentials | 1.18.1, 1.19.2, 1.19.3 | All Rights Reserved | Yes | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/winter-essentials), [source](https://github.com/ferriarnus/WinterEssentials) | Has SnowShoe and Skates items; art not copyable without the author's permission |
| Snowshoes (thebastardio) | 1.20.1 Forge, 2023-10-26 | Custom License (CurseForge); no LICENSE file in repo | No | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/snowshoes), [source](https://github.com/BastardG/Snowshoes) | One snowshoe item; license unclear, treat as closed |
| Leathered Boots | 1.18.2, 1.19.2 to 1.21.10 | Crystal Nest Community License v1 | Yes | [Modrinth](https://modrinth.com/mod/leathered-boots) | Leathered boot variants plus a Soft Step enchantment; not a snowshoe, custom license |
| Snowstep | 1.21.1 (Fabric, NeoForge) | All Rights Reserved | No | [Modrinth](https://modrinth.com/project/pt8IXxRU) | Snowshoes upgrade for leather boots |

Next: owner picks Artifacts (needs asset-license check) or keeps CA-Q2 option a/b/c. Any copy needs a
`sources.csv` row.

## 2. Dead coral End biome (`biomes #31`, D71)

Finding: Biomes O' Plenty has it as End Reef (`biomesoplenty:end_reef`), but the BOP wiki says it was added in 1.20.4,
and the BOP 1.19.2 jar in the pack (17.1.2.544) contains no End Reef or other End biome (checked by listing the jar).
Terralith and Nullscape in the pack have no coral End biome either. No 1.19.2 mod with a dead coral End biome was found,
so D71 option a (build ours from vanilla dead coral on end stone) stays the fallback.

| Mod | 1.19.2? | License | Biome and how to confirm | In pack? |
|---|---|---|---|---|
| Biomes O' Plenty | Biome no (added 1.20.4); mod yes (17.1.2.544, Apr 2023) | All Rights Reserved (CurseForge and Modrinth) | End Reef: dead coral reef on white sand with water patches; [wiki](https://biomesoplenty.wiki.gg/wiki/End_Reef). Confirm with `/locate biome biomesoplenty:end_reef` on 1.20.4+; in the pack jar the id is absent | Yes, BiomesOPlenty-1.19.2-17.1.2.544; no End Reef inside |
| Endless Biomes (MCreator) | Forge 1.19.2 per listing | Not read (page blocked, HTTP 403) | Three End biomes, one "twisted reef" of floating coral cubes; not strictly dead coral; [page](https://mcreator.net/modification/89641/endless-biomes) | No |
| Nullscape | 1.19.3 build in pack | Not checked | Own biomes: crystal_peaks, shadowlands, void_barrens; no coral | Yes (Nullscape_1.19.3_v1.2.2) |
| Terralith | 1.19.3 build in pack | Not checked | No End coral biome in the jar (grep of biome files) | Yes (Terralith_1.19.3_v2.3.12) |

Not checked: Oh The Biomes You'll Go, Regions Unexplored, Endergetic (searches pointed only at BOP). The BOP license
rules out copying art or biome data regardless.

## 3. MCA skin and clothes addons for 1.19.2 (`mod-integration #231`, D87)

Finding: one pack has an open license and a 1.19.2-era build: MCA - Default Medieval (GPLv3, builds for 1.18.2 and
1.19.4 listed, so confirm the 1.19.2 file). Pack already ships MCA Reborn 7.5.20+1.19.2 (GPL-3.0-only upstream).
MCA Reborn itself has an in-game skin library, editor and uploader (since 7.5.0). The already found Villager Clothing
Addition (VCA, CMZ) is All Rights Reserved on both sites, 1.20.1 and 1.21.1 only.

| Pack | Does | License | Versions | Link |
|---|---|---|---|---|
| MCA - Default Medieval (DE4THR4SH) | Retextures MCA humans: skin, hair, clothes in medieval style, faces | GPLv3 (open) | 1.16 to 1.20 per text; files for 1.18.2, 1.19.4, 1.20.x | [CurseForge](https://www.curseforge.com/minecraft/texture-packs/mca-default-medieval-by-de4th4sh) |
| Storymode pack for MCA (821o4) | Story Mode style faces and hair for MCA villagers; incomplete (female villagers) | Creative Commons 4.0 (variant not stated) | 1.18.2, 1.16.5 | [CurseForge](https://www.curseforge.com/minecraft/texture-packs/storymode-pack-for-mca) |
| MCA Reborn Voice Pack | Voices only, not skins | CC-BY-4.0 | not read | [Modrinth](https://modrinth.com/mod/mca-reborn-voice-pack) |
| Tutta's MCA Texture | Retextures MCA textures and items; villager skins unclear | All Rights Reserved | 1.18 to 1.19.1 | [CurseForge](https://www.curseforge.com/minecraft/texture-packs/tuttas-mca-texture) |
| Villager Clothing Addition (VCA) | Clothes for modded traders and professions | All Rights Reserved | 1.20.1, 1.21.1 | [CurseForge](https://www.curseforge.com/minecraft/texture-packs/villager-clothing-addition-vca-for-mca-reborn), [Modrinth](https://modrinth.com/datapack/villager-clothing-addition-vca-for-mca-reborn) |
| Mca Reborn Enhanced Villager Face | Faces and eyes | All Rights Reserved | 1.20.2 to 1.20.6 | [CurseForge](https://www.curseforge.com/minecraft/texture-packs/elixir-masters-new-mca-reborn-faces) |
| MCA Reborn Eye Retexture and Palette Recolor | Eyes | not read | 1.21.10 | [CurseForge](https://www.curseforge.com/minecraft/texture-packs/mca-reborn-eye-retexture-palette-recolor) |
| MLP MCA Reborn | Figura pony models | All Rights Reserved | not read | [Modrinth](https://modrinth.com/mod/mlp-mca-reborn) |
| Humanoid Villagers (not MCA) | Player-skin villagers, inspired by MCA | Apache-2.0 | 1.21.9 and up | [Modrinth](https://modrinth.com/mod/humanoid-villagers) |

Next: owner picks D87 option a with MCA - Default Medieval (check its 1.19.2 file and that the pack's textures fit
MCA 7.5.20 layout), or option c.
