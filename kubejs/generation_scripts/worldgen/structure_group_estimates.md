# Structure group estimates

Written by `python3 tools/gen_structure_groups.py`. Do not edit. Expected structures per area for every structure, from `structure_groups.json`, each structure's biome pool and the real biome areas in `biome_config.json`. "1 per N" means one structure per N x N chunks, averaged over the biomes it can spawn in (so a structure limited to rare biomes is still rare overall). The game itself writes `structure_tag_report.md`; this file is the offline estimate.

Compared against: **mod defaults**. Ratio = new / that; 1.00 = unchanged.

## Groups

### `settlements` -> `creativeworldgen:group/settlements`

Friendly settlements: vanilla and Towns & Towers villages, Terralith fortified villages. Meta structures join later.

Grid: spacing 48, separation 12 (members never start closer than 13 chunks = 208 blocks apart). At most 1 structure per 48 x 48 chunks anywhere.

Capped (old combined density above the group grid): 66 biome(s), 69% of the group's area. Largest: `terralith:yellowstone` 1 per 22 -> 45, `minecraft:plains` 1 per 22 -> 40, `terralith:highlands` 1 per 22 -> 40, `terralith:lush_desert` 1 per 23 -> 40, `terralith:brushland` 1 per 25 -> 40, `terralith:rocky_mountains` 1 per 22 -> 40.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `minecraft:village_desert` | 100 | 0.734547 | 28 | 88 | 0.10 |  |
| `minecraft:village_plains` | 100 | 1.0 | 32 | 126 | 0.07 |  |
| `minecraft:village_savanna` | 100 | 0.99558 | 29 | 83 | 0.12 |  |
| `minecraft:village_snowy` | 100 | 1.0 | 28 | 114 | 0.06 |  |
| `minecraft:village_taiga` | 100 | 1.0 | 30 | 130 | 0.05 |  |
| `terralith:fortified_desert_village` | 100 | 1.0 | 46 | 76 | 0.37 |  |
| `terralith:fortified_village` | 100 | 1.0 | 46 | 132 | 0.12 |  |
| `towns_and_towers:exclusives/village_classic` | 100 | 0.1623 (off) | 75 | - | 0.00 |  |
| `towns_and_towers:exclusives/village_iberian` | 100 | 1.0 | 115 | 100 | 1.30 |  |
| `towns_and_towers:exclusives/village_mediterranean` | 100 | 1.0 | 108 | 90 | 1.44 |  |
| `towns_and_towers:exclusives/village_nilotic` | 100 | 1.0 | 106 | 83 | 1.62 |  |
| `towns_and_towers:exclusives/village_rustic` | 100 | 1.0 | 128 | 125 | 1.06 |  |
| `towns_and_towers:exclusives/village_swedish` | 100 | 1.0 | 135 | 127 | 1.13 |  |
| `towns_and_towers:exclusives/village_tudor` | 100 | 1.0 | 115 | 126 | 0.83 |  |
| `towns_and_towers:village_badlands` | 100 | 1.0 | 89 | 86 | 1.07 |  |
| `towns_and_towers:village_beach` | 100 | 0.171066 | 78 | 122 | 0.41 |  |
| `towns_and_towers:village_birch_forest` | 100 | 0.361997 | 126 | 189 | 0.44 |  |
| `towns_and_towers:village_flower_forest` | 100 | 0.41542 | 128 | 180 | 0.51 |  |
| `towns_and_towers:village_forest` | 100 | 0.457061 | 122 | 166 | 0.55 |  |
| `towns_and_towers:village_grove` | 100 | 0.499402 | 135 | 180 | 0.56 |  |
| `towns_and_towers:village_jungle` | 100 | 0.897 | 96 | 77 | 1.58 |  |
| `towns_and_towers:village_meadow` | 100 | 1.0 | 130 | 126 | 1.06 |  |
| `towns_and_towers:village_mushroom_fields` | 100 | 0.1623 | 55 | 119 | 0.21 |  |
| `towns_and_towers:village_old_growth_taiga` | 100 | 0.717581 | 126 | 153 | 0.67 |  |
| `towns_and_towers:village_snowy_slopes` | 100 | 1.0 | 135 | 127 | 1.13 |  |
| `towns_and_towers:village_snowy_taiga` | 100 | 0.590369 | 135 | 166 | 0.67 |  |
| `towns_and_towers:village_sparse_jungle` | 100 | 0.9 | 96 | 76 | 1.59 |  |
| `towns_and_towers:village_sunflower_plains` | 100 | 0.544825 | 130 | 170 | 0.58 |  |
| `towns_and_towers:village_swamp` | 100 | 0.582744 | 86 | 77 | 1.26 |  |
| `creativeworldgen:meta/village_towers` | 1 | 1.0 | - | 102 | new |  |
| `creativeworldgen:meta/fortified_camps` | 1 | 1.0 | - | 215 | new |  |
| `creativeworldgen:meta/fortified_ruins` | 1 | 1.0 | - | 210 | new |  |
| `creativeworldgen:meta/town_villages` | 1 | 1.0 | - | 166 | new |  |
| `eugene:red_roof_castle` | 100 | 1.0 | 97 | 121 | 0.65 |  |
| `creativeworldgen:meta/meteorite_village` | 1 | 1.0 | - | 257 | new |  |
| `creativeworldgen:meta/village_siege_camp` | 1 | 1.0 | - | 390 | new |  |
| `creativeworldgen:meta/village_siege_ring` | 1 | 1.0 | - | 390 | new |  |

### `pillager_settlements` -> `creativeworldgen:group/pillager_settlements`

Pillager outposts: vanilla, and every Towns & Towers tower, fort and camp outpost except the ship (boats). Kept 8 chunks off settlement grid slots (4 before; structures/rates #1, owner, 2026-12-27).

Grid: spacing 32, separation 8 (members never start closer than 9 chunks = 144 blocks apart). At most 1 structure per 32 x 32 chunks anywhere. Excluded within 8 chunks of `creativeworldgen:group/settlements` grid slots.

Capped (old combined density above the group grid): 70 biome(s), 32% of the group's area. Largest: `terralith:yellowstone` 1 per 27 -> 30, `minecraft:plains` 1 per 26 -> 30, `terralith:highlands` 1 per 26 -> 30, `terralith:brushland` 1 per 30 -> 30, `terralith:lush_desert` 1 per 30 -> 30, `terralith:rocky_mountains` 1 per 26 -> 29.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `minecraft:pillager_outpost` | 100 | 1.0 | 121 | 81 | 2.25 |  |
| `towns_and_towers:exclusives/pillager_outpost_classic` | 100 | 0.2338 (off) | 156 | - | 0.00 |  |
| `towns_and_towers:exclusives/pillager_outpost_iberian` | 100 | 1.0 | 253 | 90 | 7.94 |  |
| `towns_and_towers:exclusives/pillager_outpost_mediterranean` | 100 | 1.0 | 251 | 85 | 8.72 |  |
| `towns_and_towers:exclusives/pillager_outpost_oriental` | 100 | 1.0 | 221 | 75 | 8.66 |  |
| `towns_and_towers:exclusives/pillager_outpost_rustic` | 100 | 1.0 | 279 | 138 | 4.07 |  |
| `towns_and_towers:exclusives/pillager_outpost_swedish` | 100 | 1.0 | 303 | 107 | 8.09 |  |
| `towns_and_towers:exclusives/pillager_outpost_tudor` | 100 | 1.0 | 257 | 100 | 6.59 |  |
| `towns_and_towers:pillager_outpost_badlands` | 100 | 1.0 | 205 | 99 | 4.27 |  |
| `towns_and_towers:pillager_outpost_beach` | 100 | 0.878499 | 164 | 56 | 8.39 |  |
| `towns_and_towers:pillager_outpost_birch_forest` | 100 | 0.720211 | 267 | 118 | 5.11 |  |
| `towns_and_towers:pillager_outpost_desert` | 100 | 0.995091 | 210 | 71 | 8.60 |  |
| `towns_and_towers:pillager_outpost_flower_forest` | 100 | 0.891321 | 267 | 108 | 6.14 |  |
| `towns_and_towers:pillager_outpost_forest` | 100 | 0.610697 | 256 | 122 | 4.40 |  |
| `towns_and_towers:pillager_outpost_grove` | 100 | 1.0 | 303 | 107 | 8.09 |  |
| `towns_and_towers:pillager_outpost_jungle` | 100 | 0.560666 | 191 | 83 | 5.29 |  |
| `towns_and_towers:pillager_outpost_meadow` | 100 | 1.0 | 271 | 103 | 6.98 |  |
| `towns_and_towers:pillager_outpost_mushroom_fields` | 100 | 0.237868 | 114 | 74 | 2.37 |  |
| `towns_and_towers:pillager_outpost_old_growth_taiga` | 100 | 1.0 | 287 | 109 | 6.97 |  |
| `towns_and_towers:pillager_outpost_savanna` | 100 | 1.0 | 237 | 81 | 8.57 |  |
| `towns_and_towers:pillager_outpost_snowy_beach` | 100 | 0.4394 | 312 | 157 | 3.95 |  |
| `towns_and_towers:pillager_outpost_snowy_plains` | 100 | 0.584075 | 286 | 126 | 5.19 |  |
| `towns_and_towers:pillager_outpost_snowy_slopes` | 100 | 1.0 | 303 | 107 | 8.09 |  |
| `towns_and_towers:pillager_outpost_snowy_taiga` | 100 | 1.0 | 303 | 107 | 8.09 |  |
| `towns_and_towers:pillager_outpost_sparse_jungle` | 100 | 1.0 | 191 | 62 | 9.44 |  |
| `towns_and_towers:pillager_outpost_sunflower_plains` | 100 | 1.0 | 271 | 103 | 6.98 |  |
| `towns_and_towers:pillager_outpost_swamp` | 100 | 0.915151 | 180 | 82 | 4.79 |  |
| `towns_and_towers:pillager_outpost_taiga` | 100 | 1.0 | 287 | 109 | 6.97 |  |
| `towns_and_towers:pillager_outpost_wooded_badlands` | 100 | 1.0 | 217 | 81 | 7.14 |  |
| `mysticrift_pillagers_towers_aris:acacia_pillager_tower` | 30 | 0.930863 | 190 | 143 | 1.77 |  |
| `mysticrift_pillagers_towers_aris:birch_pillager_tower` | 24 | 0.905604 | 200 | 215 | 0.86 |  |
| `mysticrift_pillagers_towers_aris:cherry_pillager_tower` | 51 | 0.856877 | 190 | 153 | 1.54 |  |
| `mysticrift_pillagers_towers_aris:desert_pillager_tower` | 3 | 0.650021 | 180 | 464 | 0.15 |  |
| `mysticrift_pillagers_towers_aris:end_pillager_tower` | 3 | 0.019706 | 188 | 244 | 0.59 |  |
| `mysticrift_pillagers_towers_aris:jungle_pillager_tower` | 30 | 0.973476 | 128 | 115 | 1.24 |  |
| `mysticrift_pillagers_towers_aris:mangrove_pillager_tower` | 100 | 0.6 | 160 | 99 | 2.62 |  |
| `mysticrift_pillagers_towers_aris:oak_wood_pillager_tower` | 15 | 0.467934 | 127 | 297 | 0.18 |  |
| `creativeworldgen:meta/pillager_camp_ruin` | 1 | 1.0 | - | 119 | new |  |
| `creativeworldgen:meta/pillager_camp_ruins` | 1 | 1.0 | - | 116 | new |  |
| `creativeworldgen:meta/pillager_camp_siege` | 1 | 1.0 | - | 188 | new |  |
| `creativeworldgen:meta/pillager_great_tower_siege` | 1 | 1.0 | - | 480 | new |  |
| `creativeworldgen:meta/pillager_stronghold_siege` | 1 | 1.0 | - | 148 | new |  |
| `creativeworldgen:meta/pillager_tower_siege` | 1 | 1.0 | - | 144 | new |  |
| `takesapillage:bastille` | 34 | 1.0 | 55 | 154 | 0.13 |  |
| `takesapillage:pillager_camp` | 87 | 1.0 | 39 | 96 | 0.17 |  |
| `eugene:fake_trader_camp` | 100 | 1.0 | 200 | 97 | 4.31 |  |
| `eugene:pillager_camp` | 100 | 1.0 | 58 | 97 | 0.36 |  |
| `creativeworldgen:meta/pillager_camp_meteorite` | 1 | 1.0 | - | 178 | new |  |

### `ruins` -> `creativeworldgen:group/ruins`

Surface land ruins: Philip's Ruins and Terralith's glacial hut. Underground ruins stay standalone.

Grid: spacing 16, separation 8 (members never start closer than 9 chunks = 144 blocks apart). At most 1 structure per 16 x 16 chunks anywhere.

Capped (old combined density above the group grid): 62 biome(s), 62% of the group's area. Largest: `terralith:yellowstone` 1 per 10 -> 15, `minecraft:forest` 1 per 10 -> 15, `minecraft:plains` 1 per 10 -> 15, `terralith:highlands` 1 per 10 -> 15, `terralith:rocky_mountains` 1 per 10 -> 15, `minecraft:taiga` 1 per 10 -> 15.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `philipsruins:ancient_ruins` | 100 | 0.860538 | 50 | 46 | 1.20 |  |
| `philipsruins:ancient_towers` | 100 | 0.862964 | 50 | 46 | 1.20 |  |
| `philipsruins:badlands_structures` | 100 | 0.266459 | 58 | 35 | 2.73 |  |
| `philipsruins:desert_structures` | 100 | 0.250975 | 44 | 35 | 1.59 |  |
| `philipsruins:field_stone_ruins` | 100 | 1.0 | 75 | 63 | 1.44 |  |
| `philipsruins:field_stone_ruins_rocks` | 100 | 0.513101 | 68 | 67 | 1.02 |  |
| `philipsruins:level_one_ruins` | 100 | 1.0 | 75 | 63 | 1.44 |  |
| `philipsruins:level_three_ruins` | 100 | 1.0 | 85 | 63 | 1.85 |  |
| `philipsruins:level_two_ruins` | 100 | 1.0 | 113 | 63 | 3.27 |  |
| `philipsruins:level_two_ruins_pool` | 100 | 1.0 | 113 | 63 | 3.27 |  |
| `philipsruins:pumpkin_ruins` | 100 | 1.0 | 50 | 55 | 0.84 |  |
| `terralith:glacial_hut` | 100 | 0.686437 | 27 | 39 | 0.47 |  |
| `forest_ruins:ruin_1` | 100 | 0.904155 | 45 | 72 | 0.39 |  |
| `forest_ruins:ruin_2` | 100 | 0.904155 | 45 | 72 | 0.39 |  |
| `forest_ruins:ruin_3` | 100 | 0.904155 | 45 | 72 | 0.39 |  |
| `forest_ruins:ruin_4` | 100 | 0.904155 | 45 | 72 | 0.39 |  |
| `forest_ruins:ruin_5` | 100 | 0.904155 | 45 | 72 | 0.39 |  |
| `forest_ruins:ruin_6` | 100 | 0.904155 | 45 | 72 | 0.39 |  |
| `forest_ruins:ruin_7` | 100 | 0.904155 | 45 | 72 | 0.39 |  |
| `forgotten_church:forgotten_church` | 100 | 1.0 | 55 | 69 | 0.64 |  |
| `watchtower_building:abandoned_watchtower` | 21 | 0.194882 | 48 | 115 | 0.17 |  |
| `creativeworldgen:meta/ruin_cluster` | 1 | 1.0 | - | 52 | new |  |
| `creativeworldgen:meta/ruin_scatter` | 1 | 1.0 | - | 40 | new |  |
| `old_illager_statue:old_illager_statue` | 26 | 1.0 | 42 | 104 | 0.16 |  |
| `oldvillagerstatue:old_villager_statue` | 26 | 1.0 | 40 | 104 | 0.15 |  |
| `small_cat_statues:cat_1` | 19 | 1.0 | 30 | 119 | 0.06 |  |
| `small_cat_statues:cat_2` | 19 | 1.0 | 30 | 119 | 0.06 |  |
| `small_cat_statues:cat_3` | 19 | 1.0 | 30 | 119 | 0.06 |  |
| `eugene:ruined_drum_tower` | 100 | 1.0 | 101 | 70 | 2.09 |  |
| `creativeworldgen:meta/waystone_ruins` | 1 | 1.0 | - | - | - | empty biome tag: never spawns unless a mod fills it at runtime |

### `surface_dungeons` -> `creativeworldgen:group/surface_dungeons`

Surface dungeons: the woodland mansion, Terralith's spire, the T&T desert mimic, Philip's badlands dungeon, the undead castle. The witch huts, desert temples and jungle temples have their own groups.

Grid: spacing 16, separation 10 (members never start closer than 11 chunks = 176 blocks apart). At most 1 structure per 16 x 16 chunks anywhere.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `minecraft:mansion` | 100 | 0.1191 | 80 | 48 | 2.75 |  |
| `philipsruins:badlands_start_dungeon` | 100 | 0.441692 | 58 | 26 | 4.95 |  |
| `terralith:spire` | 100 | 0.445566 | 36 | 24 | 2.26 |  |
| `towns_and_towers:mimic_desert` | 100 | 0.521 | 32 | 24 | 1.76 |  |
| `eugene:undead_castle` | 100 | 0.026314 | 93 | 100 | 0.87 |  |

### `witch_huts` -> `creativeworldgen:group/witch_huts`

Witch huts, swamps only (land/swamp): YUNG's witch hut and witch circle, the Villages & Pillages witch village, and the vanilla swamp hut as a replacement of YUNG's hut. Own grid (at least 144 blocks between huts), so they no longer compete with the surface dungeons.

Grid: spacing 16, separation 8 (members never start closer than 9 chunks = 144 blocks apart). At most 1 structure per 16 x 16 chunks anywhere.

Capped (old combined density above the group grid): 4 biome(s), 100% of the group's area. Largest: `minecraft:swamp` 1 per 15 -> 16, `terralith:orchid_swamp` 1 per 15 -> 16, `terralith:ice_marsh` 1 per 15 -> 16, `minecraft:mangrove_swamp` 1 per 15 -> 16.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `minecraft:swamp_hut` | 1 | 1.0 | 32 | 91 | 0.12 | replaces `betterwitchhuts:witch_hut` in 10% of its slots |
| `betterwitchhuts:witch_circle` | 100 | 0.9433 | 40 | 29 | 1.97 |  |
| `betterwitchhuts:witch_hut` | 100 | 0.935 | 30 | 30 | 0.99 |  |
| `villagesandpillages:village_witch` | 100 | 0.9374 | 24 | 29 | 0.70 |  |
| `creativeworldgen:meta/witch_coven` | 1 | 1.0 | - | 45 | new |  |

### `entrance_dungeons` -> `creativeworldgen:group/entrance_dungeons`

Surface-entrance dungeons, land only: YUNG's zombie dungeon (crypt) and spider dungeon (spider cave). Own grid (at least 272 blocks apart); the water rule's surface check keeps their entrances out of the sea.

Grid: spacing 32, separation 16 (members never start closer than 17 chunks = 272 blocks apart). At most 1 structure per 32 x 32 chunks anywhere.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `betterdungeons:spider_dungeon` | 100 | 0.9754 | 44 | 46 | 0.92 |  |
| `betterdungeons:zombie_dungeon` | 100 | 0.971 | 48 | 46 | 1.09 |  |

### `ocean_ruins` -> `creativeworldgen:group/ocean_ruins`

Ocean ruins and wrecks: vanilla, Hopo's and Philip's ocean ruins, Philip's ocean fortress, vanilla shipwrecks, the T&T wreckage.

Grid: spacing 8, separation 3 (members never start closer than 4 chunks = 64 blocks apart). At most 1 structure per 8 x 8 chunks anywhere.

Capped (old combined density above the group grid): 2 biome(s), 21% of the group's area. Largest: `minecraft:deep_lukewarm_ocean` 1 per 7 -> 8, `minecraft:lukewarm_ocean` 1 per 7 -> 9.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `hopo:underwater_ruins` | 100 | 1.0 | 22 | 20 | 1.17 |  |
| `hopo:underwater_small_ruins` | 100 | 0.6268 | 13 | 25 | 0.27 |  |
| `hopo:underwater_warm_small_ruins` | 100 | 0.9701 | 10 | 20 | 0.25 |  |
| `minecraft:ocean_ruin_cold` | 100 | 0.627 | 20 | 25 | 0.65 |  |
| `minecraft:ocean_ruin_warm` | 100 | 0.9743 | 20 | 20 | 0.99 |  |
| `philipsruins:ocean_fortress` | 100 | 0.5047 | 70 | 29 | 5.96 |  |
| `philipsruins:ocean_ruins` | 100 | 0.4946 | 50 | 28 | 3.17 |  |
| `towns_and_towers:wreckage_ocean` | 100 | 0.3243 | 32 | 34 | 0.90 |  |
| `revamped_shipwrecks:shipwreck` | 100 | 0.4 | 24 | 31 | 0.59 |  |
| `revamped_shipwrecks:shipwreck_beached` | 100 | 0.1778 | 24 | 19 | 1.60 |  |
| `creativeworldgen:meta/shipwreck_debris` | 1 | 1.0 | - | 55 | new |  |
| `creativeworldgen:meta/shipwreck_graveyard` | 1 | 1.0 | - | 84 | new |  |
| `creativeworldgen:meta/sunken_ruin_cluster` | 1 | 1.0 | - | 24 | new |  |
| `hopo:underwater_fossils` | 100 | 1.0 | 18 | 20 | 0.78 |  |
| `creativeworldgen:meta/underwater_meteorite` | 1 | 1.0 | - | 54 | new |  |

### `ocean_dungeons` -> `creativeworldgen:group/ocean_dungeons`

Ocean monuments, on the monuments' own grid (same spacing, spread and salt, so positions match vanilla). Monument meta structures join later.

Grid: spacing 32, separation 6 (members never start closer than 7 chunks = 112 blocks apart). At most 1 structure per 32 x 32 chunks anywhere.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `minecraft:monument` | 100 | 0.1 | 32 | 101 | 0.10 |  |
| `creativeworldgen:meta/struck_monument` | 1 | 1.0 | - | 202 | new |  |

### `boats` -> `creativeworldgen:group/boats`

Ships at sea: the Towns & Towers ship village and pillager ship. Meta structures join later.

Grid: spacing 48, separation 28 (members never start closer than 29 chunks = 464 blocks apart). At most 1 structure per 48 x 48 chunks anywhere.

Capped (old combined density above the group grid): 9 biome(s), 100% of the group's area. Largest: `minecraft:deep_ocean` 1 per 17 -> 44, `minecraft:deep_cold_ocean` 1 per 16 -> 44, `minecraft:deep_lukewarm_ocean` 1 per 17 -> 44, `minecraft:ocean` 1 per 17 -> 43, `minecraft:cold_ocean` 1 per 17 -> 43, `minecraft:lukewarm_ocean` 1 per 18 -> 43.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `towns_and_towers:pillager_outpost_ocean` | 100 | 0.9618 | 110 | 141 | 0.61 |  |
| `towns_and_towers:village_ocean` | 100 | 0.9588 | 53 | 141 | 0.14 |  |
| `antiquetradingship:antique_trading_ship` | 100 | 1.0 | 36 | 124 | 0.08 |  |
| `blocky_siege:pillager_ship` | 100 | 1.0 | 120 | 131 | 0.84 |  |
| `illager_viking_longship:illager_longship` | 100 | 1.0 | 45 | 116 | 0.15 |  |
| `illagerwarship:warship` | 100 | 1.0 | 36 | 124 | 0.08 |  |
| `unwrecked_ships:ship` | 100 | 1.0 | 60 | 135 | 0.20 |  |
| `villager_rafts:raft_1` | 100 | 1.0 | 50 | 135 | 0.14 |  |
| `villager_rafts:raft_2` | 100 | 1.0 | 50 | 135 | 0.14 |  |
| `villager_rafts:raft_3` | 100 | 1.0 | 50 | 135 | 0.14 |  |
| `creativeworldgen:meta/pillager_fleet` | 1 | 1.0 | - | 141 | new |  |
| `creativeworldgen:meta/raft_convoy` | 1 | 1.0 | - | 142 | new |  |

### `flotsam` -> `creativeworldgen:group/flotsam`

Floating debris at sea: the driftwood flotilla (meta structure). Its own grid, so it takes no slots from ruins or ships. Spacing 32 -> 24, about 1 per 24 x 24 chunks of sea (structures/metas #3, owner, 2026-12-27).

Grid: spacing 24, separation 8 (members never start closer than 9 chunks = 144 blocks apart). At most 1 structure per 24 x 24 chunks anywhere.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `creativeworldgen:meta/driftwood_flotilla` | 100 | 1.0 | - | 24 | new |  |

### `deadwood` -> `creativeworldgen:group/deadwood`

Patches of dead wood on land: stumps and fallen logs by wood type (meta structures). Its own grid, so it takes no slots from buildings or ruins.

Grid: spacing 16, separation 5 (members never start closer than 6 chunks = 96 blocks apart). At most 1 structure per 16 x 16 chunks anywhere.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `creativeworldgen:meta/deadwood_acacia` | 100 | 1.0 | - | 16 | new |  |
| `creativeworldgen:meta/deadwood_birch` | 100 | 1.0 | - | 20 | new |  |
| `creativeworldgen:meta/deadwood_cherry` | 100 | 1.0 | - | 16 | new |  |
| `creativeworldgen:meta/deadwood_jungle` | 100 | 1.0 | - | 16 | new |  |
| `creativeworldgen:meta/deadwood_oak` | 100 | 1.0 | - | 20 | new |  |
| `creativeworldgen:meta/deadwood_spruce` | 100 | 1.0 | - | 16 | new |  |

### `remote` -> `creativeworldgen:group/remote`

Lone camps and cabins: the T&T wandering trader camp and every single-building house mod in the Overworld. The two Farmer's Structures houses whose biomes come from mods this pack does not have (Aether, Undergarden) stay out.

Grid: spacing 24, separation 12 (members never start closer than 13 chunks = 208 blocks apart). At most 1 structure per 24 x 24 chunks anywhere.

Capped (old combined density above the group grid): 83 biome(s), 84% of the group's area. Largest: `terralith:yellowstone` 1 per 9 -> 23, `minecraft:plains` 1 per 8 -> 22, `minecraft:forest` 1 per 9 -> 24, `terralith:highlands` 1 per 8 -> 22, `terralith:rocky_mountains` 1 per 8 -> 22, `minecraft:meadow` 1 per 7 -> 22.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `farmers_structures:aquacultures_beach` | 100 | 0.0307 | 86 | 416 | 0.04 |  |
| `farmers_structures:aquacultures_common` | 100 | 1.0 | 63 | 105 | 0.37 |  |
| `farmers_structures:cooks` | 100 | 0.417675 | 53 | 154 | 0.12 |  |
| `farmers_structures:sushis` | 100 | 0.1058 | 71 | 74 | 0.94 |  |
| `greek_villager_house:greek_house` | 100 | 1.0 | 45 | 72 | 0.39 |  |
| `hobbit_house_:hobbit_house` | 100 | 1.0 | 45 | 119 | 0.14 |  |
| `minecraft:igloo` | 100 | 0.502816 | 32 | 120 | 0.07 |  |
| `old_swamp_fisherman_house:fisherman_house` | 100 | 0.147601 | 40 | 142 | 0.08 |  |
| `sawmillhouse:sawmill` | 100 | 1.0 | 33 | 118 | 0.08 |  |
| `simply_houses:forest_chapel` | 100 | 0.120438 | 171 | 322 | 0.28 |  |
| `simply_houses:forest_fort` | 100 | 0.120438 | 171 | 322 | 0.28 |  |
| `simply_houses:forest_house` | 100 | 0.1196 | 121 | 323 | 0.14 |  |
| `simply_houses:forest_stonemason` | 100 | 0.1196 | 121 | 323 | 0.14 |  |
| `simply_houses:plains_house` | 100 | 1.0 | 85 | 142 | 0.36 |  |
| `simply_houses:plains_mansion` | 100 | 1.0 | 85 | 142 | 0.36 |  |
| `simply_houses:taiga_forge` | 100 | 0.266606 | 122 | 205 | 0.36 |  |
| `simply_houses:taiga_house` | 100 | 0.266606 | 122 | 205 | 0.36 |  |
| `simply_houses:taiga_inn` | 100 | 0.266606 | 87 | 205 | 0.18 |  |
| `simply_houses:taiga_woodcutter` | 100 | 0.266606 | 87 | 205 | 0.18 |  |
| `small_viking_villager_house:small_viking_house` | 100 | 1.0 | 48 | 106 | 0.21 |  |
| `towns_and_towers:exclusives/village_wandering_trader_camp` | 100 | 0.36673 | 92 | 86 | 1.14 |  |
| `villager_butcher_house:butcher_house` | 100 | 1.0 | 43 | 135 | 0.10 |  |
| `villager_cartographer_house:villager_cartographer_house` | 100 | 1.0 | 42 | 135 | 0.10 |  |
| `villager_cleric_house:villager_cleric_house` | 100 | 1.0 | 39 | 135 | 0.08 |  |
| `villager_country_house:country_house` | 100 | 0.166203 | 50 | 177 | 0.08 |  |
| `villager_farmer_house:villager_farmer_house` | 100 | 1.0 | 47 | 135 | 0.12 |  |
| `villager_fletcher_house:villager_fletcher_house` | 100 | 1.0 | 38 | 135 | 0.08 |  |
| `villager_tannery:tannery` | 100 | 1.0 | 45 | 124 | 0.13 |  |
| `ancient_enchantment_temple:temple` | 100 | 0.1264 | 45 | 117 | 0.15 |  |
| `animal_barn:barn` | 100 | 1.0 | 45 | 142 | 0.10 |  |
| `bighorsestable:big_horse_stable` | 100 | 1.0 | 40 | 124 | 0.10 |  |
| `desert_village_temple:village_temple` | 100 | 0.293336 | 45 | 90 | 0.25 |  |
| `desert_watchtower:watchtower` | 110 | 0.342886 | 45 | 87 | 0.27 |  |
| `forest_watchtower:forest_watchtower` | 135 | 0.954795 | 40 | 95 | 0.18 |  |
| `gothic_church:church` | 100 | 1.0 | 45 | 124 | 0.13 |  |
| `llama_stable:llama_stable` | 100 | 1.0 | 45 | 83 | 0.29 |  |
| `mini_clock_tower:mini_clock_tower` | 108 | 0.740947 | 43 | 98 | 0.19 |  |
| `plains_villager_tents:big_villager_tent` | 100 | 1.0 | 45 | 142 | 0.10 |  |
| `saloon:saloon` | 100 | 0.43779 | 28 | 73 | 0.15 |  |
| `smallhorsestable:horse_stable` | 100 | 1.0 | 34 | 128 | 0.07 |  |
| `snowy_tents:snowy_tent` | 100 | 1.0 | 23 | 106 | 0.05 |  |
| `villager_archer_camp:villager_archer_camp` | 100 | 1.0 | 45 | 128 | 0.12 |  |
| `villager_circus_tent:villager_circus_tent` | 100 | 1.0 | 45 | 128 | 0.12 |  |
| `villager_fish_shop:fish_shop` | 100 | 1.0 | 45 | 73 | 0.38 |  |
| `villager_fishermans_hut:villager_fishermans_hut` | 100 | 1.0 | 42 | 135 | 0.10 |  |
| `villager_forge:villager_forge` | 100 | 1.0 | 45 | 135 | 0.11 |  |
| `villager_gold_washing_facility:villager_gold_washing_facility` | 100 | 1.0 | 50 | 48 | 1.07 |  |
| `villager_windmill:windmill` | 100 | 1.0 | 50 | 135 | 0.14 |  |
| `watchtower_building:fresh_watchtower` | 245 | 1.0 | 67 | 70 | 0.93 |  |
| `creativeworldgen:meta/farmers_camp` | 1 | 1.0 | - | 143 | new |  |
| `creativeworldgen:meta/house_camp` | 1 | 1.0 | - | 104 | new |  |
| `creativeworldgen:meta/waysign_camps` | 1 | 1.0 | - | 131 | new |  |
| `creativeworldgen:meta/waysign_house_camp` | 1 | 1.0 | - | 128 | new |  |
| `campsite_structures:armorer_campsite` | 60 | 1.0 | 32 | 166 | 0.04 |  |
| `campsite_structures:butcher_campsite` | 60 | 1.0 | 32 | 166 | 0.04 |  |
| `campsite_structures:cartographer_campsite` | 60 | 1.0 | 32 | 166 | 0.04 |  |
| `campsite_structures:cleric_campsite` | 60 | 1.0 | 32 | 166 | 0.04 |  |
| `campsite_structures:farmer_campsite` | 60 | 1.0 | 32 | 166 | 0.04 |  |
| `campsite_structures:fisher_campsite` | 15 | 1.0 | 32 | 188 | 0.03 |  |
| `eugene:camp` | 100 | 1.0 | 59 | 106 | 0.31 |  |
| `farmers_structures:aquacultures_cod` | 100 | 1.0 | 103 | 105 | 0.97 |  |
| `farmers_structures:cacaos` | 100 | 0.1561 | 86 | 105 | 0.67 |  |
| `farmers_structures:fishs_stew` | 100 | 1.0 | 48 | 85 | 0.31 |  |
| `farmers_structures:ratatouilles` | 100 | 1.0 | 58 | 55 | 1.14 |  |
| `farmers_structures:shepherd_farms` | 100 | 1.0 | 186 | 100 | 3.51 |  |
| `farmers_structures:squids` | 100 | 1.0 | 50 | 120 | 0.17 |  |
| `creativeworldgen:meta/trader_caravan` | 1 | 1.0 | - | 208 | new |  |
| `hearthandharvest:corn_maze` | 850 | 1.0 | 32 | 52 | 0.37 |  |
| `towns_and_towers:village_wooded_badlands` | 100 | 1.0 | 99 | 73 | 1.85 |  |

### `floral` -> `creativeworldgen:group/floral`

Floral houses: the five Beautify botanist houses, the moss house, the small villager greenhouse and the flower house (owner, 2026-12-31). A grid of their own, so that biome_frequency can make them more common in flower biomes (land/flower) than elsewhere. A botanist stands only where its wood grows (land/oak, land/acacia, land/spruce; the sandstone one in deserts); the two spruce houses share one weight.

Grid: spacing 28, separation 12 (members never start closer than 13 chunks = 208 blocks apart). At most 1 structure per 28 x 28 chunks anywhere. Excluded within 4 chunks of `creativeworldgen:group/remote` grid slots.

Capped (old combined density above the group grid): 86 biome(s), 100% of the group's area. Largest: `terralith:yellowstone` 1 per 14 -> 55, `minecraft:plains` 1 per 11 -> 55, `minecraft:forest` 1 per 14 -> 55, `terralith:highlands` 1 per 12 -> 55, `minecraft:beach` 1 per 12 -> 55, `minecraft:meadow` 1 per 10 -> 30.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `beautify:botanist_house_desert` | 100 | 1.0 | 20 | 55 | 0.13 |  |
| `beautify:botanist_house_plains` | 100 | 1.0 | 20 | 77 | 0.07 |  |
| `beautify:botanist_house_savanna` | 100 | 1.0 | 20 | 60 | 0.11 |  |
| `beautify:botanist_house_snowy` | 50 | 1.0 | 20 | 92 | 0.05 |  |
| `beautify:botanist_house_taiga` | 50 | 1.0 | 20 | 92 | 0.05 |  |
| `small_villager_greenhouse:small_villager_greenhouse` | 100 | 1.0 | 45 | 79 | 0.32 |  |
| `villager_flower_house:flower_house` | 100 | 1.0 | 45 | 59 | 0.59 |  |
| `farmers_structures:cooks_moss` | 100 | 1.0 | 21 | 74 | 0.08 |  |

### `sky` -> `creativeworldgen:group/sky`

Sky structures: Cloud Storage's hot air balloons and sky temples, AE2 meteorites (far rarer than the clouds since 2026-12-27). Meta structures join later; floating islands (creativeworldgen:sky_island) since 2026-11-06.

Grid: spacing 64, separation 12 (members never start closer than 13 chunks = 208 blocks apart). At most 1 structure per 64 x 64 chunks anywhere.

Capped (old combined density above the group grid): 145 biome(s), 100% of the group's area. Largest: `terralith:cave/deep_caves` 1 per 19 -> 69, `minecraft:lush_caves` 1 per 19 -> 69, `minecraft:deep_ocean` 1 per 18 -> 64, `minecraft:deep_cold_ocean` 1 per 18 -> 64, `minecraft:deep_lukewarm_ocean` 1 per 18 -> 64, `minecraft:ocean` 1 per 18 -> 64.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `ae2:meteorite` | 100 | 0.04 | 32 | 600 | 0.00 |  |
| `cloudstorage:big_balloon` | 100 | 0.985 | 32 | 126 | 0.06 |  |
| `cloudstorage:sky_temple` | 100 | 0.985 | 40 | 126 | 0.10 |  |
| `skyvillages:skyvillage` | 100 | 1.0 | 70 | 133 | 0.28 |  |
| `creativeworldgen:meta/balloon_fleet` | 1 | 1.0 | - | 229 | new |  |
| `creativeworldgen:meta/cloud_balloons` | 1 | 1.0 | - | 281 | new |  |
| `creativeworldgen:meta/cloud_cluster` | 1 | 1.0 | - | 229 | new |  |
| `creativeworldgen:meta/sky_village_islands` | 1 | 1.0 | - | 188 | new |  |
| `creativeworldgen:meta/meteor_shower` | 1 | 1.0 | - | - | - | empty biome tag: never spawns unless a mod fills it at runtime |
| `creativeworldgen:sky_island` | 33 | 0.293 | 64 | 401 | 0.03 |  |

### `nether_ruins` -> `creativeworldgen:group/nether_ruins`

Nether ruins: Twigs' bloodstone obelisk and Philip's three Nether ruins (Nether dungeon, sealed ghast statue, lava ruins). Grid from their crowding (spacing 14, separation 7). Added 2026-10-12. 2026-11-02 (structures/contents #1): Philip's lost soul dungeon, rare ruin and blackstone Nether ruin moved in from the Overworld; the dungeon and the blackstone ruin set by hand to the other Philip Nether ruins' weight and frequency (the fit to their Overworld rates gave weights 148 and 214), the rare ruin kept rare as fitted.

Grid: spacing 14, separation 7 (members never start closer than 8 chunks = 128 blocks apart). At most 1 structure per 14 x 14 chunks anywhere.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `philipsruins:nether_lava_ruins` | 100 | 0.5993 | 52 | 36 | 2.03 |  |
| `philipsruins:sealedruinedghaststatue1` | 100 | 0.5993 | 52 | 36 | 2.03 |  |
| `philipsruins:start_nether_dungeon` | 100 | 0.5993 | 52 | 36 | 2.03 |  |
| `twigs:bloodstone_obelisk` | 100 | 1.0 | 20 | 30 | 0.44 |  |
| `philipsruins:lost_soul_dungeon` | 100 | 0.5993 | 60 | 36 | 2.75 |  |
| `philipsruins:rare_ruin` | 6 | 0.3759 | 360 | 174 | 4.27 |  |
| `philipsruins:start_nether_ruin` | 100 | 0.5993 | 310 | 39 | 63.67 |  |

### `way_signs` -> `creativeworldgen:group/way_signs`

Supplementaries' way signs on a grid of their own (2026-10-12): the old set's placement (19/10, kept 8 chunks off settlement grid slots), so the rate is unchanged. Each sign points at the nearest #supplementaries:way_sign_destinations, which structure_overrides.js fills with every group/settlements member (villages, fortified villages, meta/village_towers).

Grid: spacing 19, separation 10 (members never start closer than 11 chunks = 176 blocks apart). At most 1 structure per 19 x 19 chunks anywhere. Excluded within 8 chunks of `creativeworldgen:group/settlements` grid slots.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `supplementaries:way_sign` | 100 | 1.0 | 32 | 20 | 2.52 |  |

### `vehicles` -> `creativeworldgen:group/vehicles`

Vehicles (hostile, 2026-10-14, plan 7.4.5): the 6 Illager Siege Weapons camps (moved out of pillager_settlements), the pillager loot carriage (with the villager chase and the golem prison van) and the witch wagon. Rarer than camps, more common than outposts, twice as common in harsh biomes (biome_frequency). Grid from the harsh rate (spacing 52: about 1 vehicle per 54 chunks in harsh biomes, 1 per 75 elsewhere, 2026-10-14); equal weights. Rates are hand-set (fit_base = the same values).

Grid: spacing 52, separation 16 (members never start closer than 17 chunks = 272 blocks apart). At most 1 structure per 52 x 52 chunks anywhere. Excluded within 8 chunks of `creativeworldgen:group/settlements` grid slots.

Capped (old combined density above the group grid): 75 biome(s), 95% of the group's area. Largest: `terralith:yellowstone` 1 per 20 -> 111, `minecraft:plains` 1 per 20 -> 100, `minecraft:dark_forest` 1 per 19 -> 71, `terralith:lush_desert` 1 per 20 -> 71, `terralith:brushland` 1 per 20 -> 100, `terralith:highlands` 1 per 20 -> 111.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `eugene:pillager_loot_carriage` | 100 | 1.0 | 128 | 167 | 0.59 |  |
| `eugene:witch_wagon` | 200 | 0.76 | 60 | 91 | 0.44 |  |
| `illager_siege_weapons:ballista` | 100 | 0.5 | 50 | 245 | 0.04 |  |
| `illager_siege_weapons:battering_ram` | 100 | 0.5 | 50 | 245 | 0.04 |  |
| `illager_siege_weapons:catapult` | 100 | 0.5 | 50 | 245 | 0.04 |  |
| `illager_siege_weapons:reinforced_battering_ram` | 100 | 0.5 | 50 | 245 | 0.04 |  |
| `illager_siege_weapons:siege_tower` | 100 | 0.5 | 50 | 245 | 0.04 |  |
| `illager_siege_weapons:trebuchet` | 100 | 0.5 | 50 | 245 | 0.04 |  |
| `creativeworldgen:meta/pillager_caravan` | 1 | 1.0 | - | 282 | new |  |
| `creativeworldgen:meta/witch_cart_caravan` | 1 | 1.0 | - | 166 | new |  |

### `desert_temples` -> `creativeworldgen:group/desert_temples`

Desert temples: YUNG's desert temple and the vanilla desert pyramid, which takes a share of YUNG's temple slots ("replaces" in structure_groups.json). Own grid with twice the surface dungeons' minimum distance (structures/rates-and-groups #10).

Grid: spacing 32, separation 20 (members never start closer than 21 chunks = 336 blocks apart). At most 1 structure per 32 x 32 chunks anywhere.

Capped (old combined density above the group grid): 9 biome(s), 100% of the group's area. Largest: `terralith:lush_desert` 1 per 24 -> 52, `terralith:red_oasis` 1 per 24 -> 52, `terralith:desert_canyon` 1 per 24 -> 52, `minecraft:desert` 1 per 24 -> 52, `terralith:desert_spires` 1 per 24 -> 52, `terralith:desert_oasis` 1 per 24 -> 52.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `minecraft:desert_pyramid` | 1 | 1.0 | 32 | 268 | 0.01 | replaces `betterdeserttemples:desert_temple` in 5% of its slots |
| `betterdeserttemples:desert_temple` | 100 | 0.285 | 35 | 64 | 0.29 |  |
| `creativeworldgen:meta/meteorite_desert_pyramid` | 1 | 1.0 | - | 212 | new | replaces `betterdeserttemples:desert_temple` in 8% of its slots |
| `creativeworldgen:meta/desert_temple_ruins` | 1 | 1.0 | - | 101 | new |  |

### `jungle_temples` -> `creativeworldgen:group/jungle_temples`

Jungle temples: YUNG's jungle temple and the vanilla jungle temple, which takes a share of YUNG's temple slots ("replaces" in structure_groups.json); the temple with ruins (meta/jungle_temple_ruins) takes its slots from YUNG's temple as its anchor. Own grid, about 1 temple per 45 x 45 chunks of jungle (1 per 19.5 in the surface dungeons; structures/rates-and-groups #2, owner, 2026-12-27).

Grid: spacing 32, separation 20 (members never start closer than 21 chunks = 336 blocks apart). At most 1 structure per 32 x 32 chunks anywhere.

Capped (old combined density above the group grid): 8 biome(s), 100% of the group's area. Largest: `minecraft:sparse_jungle` 1 per 19 -> 37, `minecraft:jungle` 1 per 19 -> 37, `terralith:amethyst_rainforest` 1 per 19 -> 37, `terralith:rocky_jungle` 1 per 19 -> 37, `minecraft:bamboo_jungle` 1 per 19 -> 37, `terralith:tropical_jungle` 1 per 19 -> 37.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `betterjungletemples:jungle_temple` | 100 | 0.561 | 24 | 45 | 0.28 |  |
| `minecraft:jungle_pyramid` | 1 | 1.0 | 32 | 135 | 0.06 | replaces `betterjungletemples:jungle_temple` in 10% of its slots |
| `creativeworldgen:meta/jungle_temple_ruins` | 1 | 1.0 | - | 72 | new |  |

### `underground_dungeons` -> `creativeworldgen:group/underground_dungeons`

Underground dungeons of every mod on one grid, about a third fewer than before; the rare ones keep their rate. Weights are set so that measured starts match (rates-and-groups #1, owner, 2026-12-29).

Grid: spacing 8, separation 4 (members never start closer than 5 chunks = 80 blocks apart). At most 1 structure per 8 x 8 chunks anywhere.

Capped (old combined density above the group grid): 113 biome(s), 36% of the group's area. Largest: `terralith:yellowstone` 1 per 7 -> 8, `minecraft:forest` 1 per 7 -> 8, `minecraft:plains` 1 per 7 -> 8, `minecraft:dark_forest` 1 per 7 -> 8, `terralith:lush_desert` 1 per 7 -> 8, `terralith:brushland` 1 per 7 -> 8.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `philipsruins:ancient_dungeon` | 1000 | 0.92 | 10 | 10 | 1.05 |  |
| `betterdungeons:small_dungeon` | 1600 | 1.0 | 10 | 10 | 0.91 |  |
| `philipsruins:bone_dungeon` | 20 | 1.0 | 61 | 72 | 0.72 |  |
| `betterdungeons:skeleton_dungeon` | 17 | 1.0 | 46 | 78 | 0.35 |  |
| `philipsruins:ancient_crypt` | 13 | 1.0 | 80 | 116 | 0.47 |  |
| `philipsruins:antiquus_crypta` | 8 | 1.0 | 90 | 148 | 0.37 |  |
| `philipsruins:sculk_dungeon` | 40 | 1.0 | 104 | 43 | 5.78 |  |
| `terralith:underground/frosted_dungeon` | 3600 | 1.0 | 9 | 9 | 0.96 |  |
| `underground_bunkers:underground_bunker` | 90 | 1.0 | 25 | 34 | 0.55 | under ground at y 100+, lower with chance 0.15, not counted here |

### `underground_cabins` -> `creativeworldgen:group/underground_cabins`

Underground cabins and other cave buildings of Terralith, Subterrestrial and Philip's Ruins on one grid, about a third fewer than before, far fewer in lush caves (rates-and-groups #1, owner, 2026-12-29).

Grid: spacing 6, separation 3 (members never start closer than 4 chunks = 64 blocks apart). At most 1 structure per 6 x 6 chunks anywhere.

Capped (old combined density above the group grid): 69 biome(s), 32% of the group's area. Largest: `minecraft:lush_caves` 1 per 5 -> 6, `minecraft:dripstone_caves` 1 per 6 -> 7, `minecraft:forest` 1 per 6 -> 7, `minecraft:plains` 1 per 6 -> 7, `terralith:highlands` 1 per 5 -> 6, `minecraft:dark_forest` 1 per 6 -> 7.

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `subterrestrial:deepslate_cabin` | 100 | 0.62 | 8 | 10 | 0.62 |  |
| `terralith:underground/oak_cabin` | 1000 | 1.0 | 16 | 11 | 2.07 |  |
| `terralith:underground/witch_hut` | 600 | 1.0 | 23 | 11 | 4.17 |  |
| `terralith:underground/sunken_tower` | 500 | 1.0 | 22 | 14 | 2.33 |  |
| `terralith:underground/giant_bee_hive` | 250 | 1.0 | 35 | 20 | 2.91 |  |
| `terralith:underground/mining_outpost` | 48 | 1.0 | 13 | 11 | 1.31 |  |
| `terralith:underground/old_refinery` | 22 | 1.0 | 18 | 17 | 1.11 |  |
| `subterrestrial:default_cabin` | 140 | 1.0 | 8 | 8 | 1.04 |  |
| `subterrestrial:jungle_cabin` | 800 | 1.0 | 7 | 10 | 0.47 |  |
| `subterrestrial:desert_cabin` | 300 | 1.0 | 7 | 7 | 0.98 |  |
| `subterrestrial:ice_cabin` | 1000 | 1.0 | 6 | 6 | 0.91 |  |
| `subterrestrial:taiga_cabin` | 300 | 1.0 | 7 | 7 | 1.02 |  |
| `subterrestrial:mesa_cabin` | 1000 | 1.0 | 6 | 6 | 0.94 |  |
| `subterrestrial:ocean_cabin` | 60 | 1.0 | 10 | 10 | 1.04 |  |
| `philipsruins:underground_structures` | 5 | 1.0 | 104 | 6 | 300.00 |  |

## Standalone sets (changed ones only)

| Structure | Weight | Frequency | Mod default 1 per | New 1 per | Ratio | Note |
|---|---|---|---|---|---|---|
| `farmers_structures:aethers` | 1 | 1.0 (off) | - | - | - | no biome in this pack |
| `farmers_structures:cooks_nether_1` | 1 | 1.0 | 40 | 38 | 1.07 |  |
| `farmers_structures:cooks_nether_2` | 1 | 1.0 | 49 | 47 | 1.07 |  |
| `farmers_structures:undergardens_sea` | 1 | 1.0 (off) | - | - | - | no biome in this pack |
| `hearths:crimson_tower` | 1 | 1.0 | 16 | 12 | 1.66 |  |
| `hearths:warped_tower` | 1 | 1.0 | 16 | 12 | 1.66 |  |
| `mes:starlight_voyager` | 1 | 1.0 | 31 | 27 | 1.33 |  |
| `minecraft:ancient_city` | 1 | 1.0 | 24 | 20 | 1.50 |  |
| `minecraft:buried_treasure` | 1 | 1.0 | 10 | 8 | 1.50 |  |
| `minecraft:ruined_portal` | 1 | 1.0 (off) | 40 | - | 0.00 |  |
| `minecraft:ruined_portal_desert` | 1 | 1.0 (off) | 40 | - | 0.00 |  |
| `minecraft:ruined_portal_jungle` | 1 | 1.0 (off) | 40 | - | 0.00 |  |
| `minecraft:ruined_portal_swamp` | 1 | 1.0 (off) | 40 | - | 0.00 |  |
| `minecraft:ruined_portal_mountain` | 1 | 1.0 (off) | 40 | - | 0.00 |  |
| `minecraft:ruined_portal_ocean` | 1 | 1.0 (off) | 40 | - | 0.00 |  |
| `minecraft:ruined_portal_nether` | 1 | 1.0 (off) | 40 | - | 0.00 |  |
| `minecraft:stronghold` | 1 | 1.0 | - | - | - | blocked in code |
| `nullscape:dragon_skeleton` | 1 | 1.0 | 22 | 25 | 0.75 |  |
| `philipsruins:end_ruins` | 1 | 1.0 | 49 | 35 | 2.00 |  |
| `philipsruins:end_gate_fortress` | 1 | 1.0 | 49 | 35 | 2.00 |  |
| `philipsruins:lost_soul_city` | 1 | 1.0 | 80 | 38 | 4.50 |  |
| `unwrecked_ships:nether_ship` | 1 | 1.0 (off) | 60 | - | 0.00 |  |

