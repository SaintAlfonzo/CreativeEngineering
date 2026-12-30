<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 2 results: scripts and data (2026-12-29)

Built, not installed; nothing run in game. `rates-and-groups #1` is not in this step.

| Row | State | Main file |
|---|---|---|
| `creativedelight/members #14` | built: pale and dark seeds, share 0.03 -> 0.01 | `rusticdelight/loot.js` |
| `seasoning #40` | built: hand and dispenser rows. The block row beside them was stale too (water "only in the Nether"), corrected | `jei_world/salt/manual.json` |
| `jei-coverage #34` | built: off the removed list; the generator put it in the tag (22 -> 23) | `removed_items.js` |
| `wild-crops #28` | built, table below | see files |
| `structures/terrain #8` | built, below | `packs/villagesandpillages/` |

## Why the three were missing

"Expected" is chunks holding one, per 1000 chunks of the biome. It is an estimate: the features' code replayed on saved
chunks, river scaled to the count of the last run (1.1 found, 1.95 predicted). No dark forest or highlands chunks were on disk.

| Plant | Why missing | Old | New | Expected, old -> new |
|---|---|---|---|---|
| Mint pond | Needs flat grass at one exact height: 1 to 6 % of tries leave mint, 0 on snow blocks | 1 in 62 chunks | 1 in 4 (Neapolitan's rate) | 0.6 -> about 10 (2 to 15) |
| Driftwood, river | Only on banks: 0.8 % of spots fit | 1 try in 4 chunks | 3 per chunk | 1.1 -> about 13 |
| Driftwood, beach | The same, 0.9 % | 1 in 32 chunks | 2 per chunk | 0.2 -> about 10, plus dry-land driftwood |
| Huge Inky Cap, dark forest | No room: needs 7 x 7 free blocks 4 to 6 up, under 1 % of spots below the canopy | 1 in 40 chunks, after the trees | 1 in 40, before the trees (step `fluid_springs`) | about 0 -> 12 to 20 |

Biome tags were right in all three cases.

## Witch village

- **What carved:** the mod's structure file asks YUNG's API to carve (`yungsapi:custom`, `carves: true`, kernel 24): everything above
  the floor within 12 blocks of each piece. The floor is fixed at y 68, so a hill was cut to y 68. Bare stone is likely because
  the surface rules lay no grass that far below the original surface (read from the rules, not seen).
- **Now:** a data pack in Creative Worldgen replaces that file with adaptation `none`; all else, y 68 included, is unchanged.
- **Template air** also cut boxes. The village joins `template_trim/air`: 4,725 of 11,830 saved air blocks are no longer placed.
- **Still opened:** the columns of a path, house or tree, up to the piece's height, so beside a hill a house stands in a cut
  its own size. Dropping that air too would fill houses with earth.

## Files

- `kubejs/data/creativedelight/`: `kubejs/rusticdelight/loot.js`, `kubejs/_worldgen/wild_crops.json`, `worldgen/placed_feature/wild/mint_pond.json`
- `kubejs/assets/creativecommon/jei_world/salt/manual.json`, `kubejs/startup_scripts/removed/removed_items.js`
- `kubejs/data/creativeatmosphere/tags/items/physics/`: `jei_creative_only.json`, `unruled_exclude.json`, `family/metal.json`
- `kubejs/generation_scripts/`: `physics/item_physics_families.json`, `worldgen/mushroom_spawns.json`
- `kubejs/data/creativeworldgen/kubejs/worldgen/terrain_adaptation.js`
- `development/creativeWorldgen/src/main/`: `java/.../compat/ModDataPacks.java` (comment), `resources/packs/upgrade_aquatic/.../driftwood_river.json`, `driftwood_beach.json`, `resources/packs/villagesandpillages/` (new, 2 files)
- `tools/test_worldgen_tools.sh` (step 5b); generated: `feature_writeup/crops_by_biome.md`, `item_physics_audit.md`; this file

**Jars to install:** Creative Worldgen, Creative Delight, Creative Atmosphere (all three built).

## Doc changes for the doc agent

- `item_merges.md` 517 to 520, replace the bullet with: "Closed 2026-12-29 (`seasoning #40`): salt dust melts ice and snow one stage by
  hand and from a dispenser (Creative Delight `SaltLayerMelt`); the two world JEI rows are back."
- `rustic_delight.md` 180 and 309: share 0.01. `jei_ordering.md` 14.4: 23 creative items.
- WG-44 (`b_world.qb`, `biome_tuning.md`) asserts the old river and beach rarity and will fail: now `count` 3 and 2, 3000 and 2000 tries.
- `expected_crops.csv`: Mint in the grove 16.13 -> 250 tries (0 found is right there, snow ground).

## Tests

| Row | Setup | Action | Expected | Side |
|---|---|---|---|---|
| `members #14` | server | roll `minecraft:chests/ancient_city` and a sky village chest 5000 times | seeds at a third of the old rate | headless |
| `seasoning #40` | - | JEI uses of Salt Dust | hand and dispenser melting rows | client |
| `jei-coverage #34` | creative, then survival without cheats | search "creative energy" in JEI; open Create Additions' creative tab | in JEI in creative only; in the tab | client |
| `wild-crops #28` | new one-biome worlds, 1681 chunks: forested highlands, river, beach, dark forest | count mint, driftwood, `inky_cap_mushroom_block` | at least 4 chunks each | headless |
| `terrain #8` | new swamp chunks with ground above y 72 | `/place structure villagesandpillages:village_witch` does not carve; locate one in new chunks | hills whole up to the pieces, floor at y 68 | headless, look |

## Changelog values

Pepper seeds 1 % of chest loot [3 %]; mint ponds 1 try in 4 chunks [62]; more driftwood on rivers and beaches; Huge Inky Caps now grow in
dark forests; witch villages no longer carve hills; Creative Energy block back in creative.

## Checks

`check_all --fast --changed --code`: 30 run, 0 failed, 4 skipped as slow. `test_worldgen_tools`, `test_wild_crops`, `test_mushroom_spawns` pass.
**Not verified:** anything in game: the generated counts, trees growing around the caps, the carving, the JEI rows and the creative tab.

# Underground groups (`structures/rates-and-groups #1`, L30 and L31, 2026-12-29)

Option B of [underground_rates.md](underground_rates.md) is built as written there, except for the bunker. New chunks only.

| Group | Grid | Members | Rank |
|---|---|---|---|
| `underground_dungeons` | 8 / 4, 80 blocks apart | 9: YUNG's skeleton and small dungeons, 5 of Philip's, frosted dungeon, underground bunker | 55 |
| `underground_cabins` | 6 / 3, 64 blocks apart | 15: 6 of Terralith's, Subterrestrial's 8 cabins, Philip's buried ruins | 50 |

## Underground bunker

- **Which weight was right:** neither. The script's 20 was for a bunker that stays absent; section 3's 110 was for one that starts,
  but it comes out at 1 per 24 x 24 chunks, more often than allowed. Built: **90**, 1 per 26 x 26.
- **Why it never started:** at y -20 the biome is a cave biome and its list has surface biomes only. It joined the biome fit
  `land/any/deep` (cave biomes and all land).
- **High ground preferred** (L35, [step5c_results.md](step5c_results.md)): `surface_min` in `structure_groups.json`, read by Creative
  Worldgen (`StructureBiomeRules`). Where the ground above the middle of the first piece is at **y 100 or higher**, 37 blocks above the
  sea, a bunker starts as usual; under lower dry ground with a chance of 0.15; never under the sea floor or a river
  bed. Ground that high is 12 % of the map and 23 % of the land in the widest saved world, 19 to 37 % of the map in three smaller ones. A refused slot goes to the group's next
  pick. `/locate` reads the same height and makes the same roll.
- **Rate:** about 1 per 26 x 26 chunks under high ground, 1 per 67 x 67 under lower dry ground, none under water.

## Agent defaults

- High ground was a hard limit here; the owner changed it to a preference (L35).
- Only the first piece is tested. A bunker reaches up to 106 blocks, so its far rooms can lie under lower ground, or meet another
  dungeon of its group.
- The bunker takes slots from the ancient dungeon under high ground (about 9 % fewer there).

## Files

- `kubejs/generation_scripts/worldgen/`: `structure_groups.json`, `structure_tags.json`, `biome_fits.json`
- `kubejs/data/creativeworldgen/kubejs/worldgen/structure_overrides.js`
- `development/creativeWorldgen/src/main/java/com/SaintAlfonzo/creativeworldgen/`: `worldgen/StructureBiomeRules.java`,
  `worldgen/LocatePrediction.java`, `mixin/ChunkGeneratorStructureBiomeRulesMixin.java`
- `tools/`: `gen_structure_groups.py` (report note, readme key), `structure_tuning_sim.js`, `test_structure_groups.sh`, `test_worldgen_tools.sh`
  (step 7b), `structure_groups_test/RhinoRun.java`, `worldgen_test/.../FitTest.java`, `worldgen_test/.../SurfaceMinTest.java` (new)
- Generated: `kubejs/generation_scripts/worldgen/structure_group_estimates.md`, `feature_writeup/structures_by_biome.md`

**Jar to install:** Creative Worldgen (built). Install it before the next start: `structure_overrides.js` calls a method the old jar lacks.

## Tests

| Test | Setup | Action | Expected | Side |
|---|---|---|---|---|
| Groups load | server, new world | read the log | `20 groups`, `293 ranked structure(s)`, no error; `surface_min: underground_bunkers:underground_bunker starts under ground at y 100 or higher, under lower dry ground with chance 0.15` | headless |
| Rates (ST-214) | new world, any seed | `/cwglocate census 128` at chunk 0 0 and 250 250 | per square, about: ancient dungeon 850, deepslate cabin 790, both within 15 %; oak cabin 50, cave witch hut 90, which swing with the share of lush caves (oak 173 to 384 before); 0 false negatives | headless |
| Bunker | the same worlds | read the bunker's row; ground height (`OCEAN_FLOOR`) above the first piece of each start | some starts, about 3 of 4 under y 100 or higher, the rest under y 63 to 99, none lower; other slots `point`, `slot_taken` or `surface_check` | headless |
| Bunker, `/locate` | the same | `/locate structure underground_bunkers:underground_bunker` | answers within 120 s, mostly under a mountain or highland | headless, look |
| ST-213 | the same | `/locate` the skeleton dungeon and the bone dungeon | both answer | headless |
| Speed | jar and data before and after | pregenerate the same 500 chunks | no more than 10 % slower | headless |

Squares of the 2026-12-15 census for comparison: ancient dungeon 1291 and 1275, deepslate cabin 1050 and 1001, oak cabin 277 and 173.

## Lines to change in `structure_tuning.md`

- **2.2 table:** add the two groups above. **Paragraph "Standalone" (159 to 162):** take out the underground dungeons, Terralith's and
  Philip's underground sets and Subterrestrial's cabins; mineshafts, ancient city, strongholds and buried treasure stay.
- **3.1:** add `surface_min` (`{"structure id": {"y": 100, "lower_chance": 0.15}}`), stricter than the biome rules' `surface_check`.
- **3.22 rank table:** add 55 `underground_dungeons`, 50 `underground_cabins` (beside `sky`). Line 1524: underground dungeons do take part now.
- **3.23 (1638, 1639), 7.3.3 (3036, 3037):** the grouping and rates are done. **3.35:** add the rates of option B and the bunker.
- **7 Todo (2601 to 2611):** underground is done; Nether and End stay (`structure-rates-and-groups #2`). The lost soul city is a Nether structure now.
- **6:** `test_worldgen_tools.sh` has step 7b. Warn there that the estimates report overcounts the small dungeon and ignores `surface_min`.
- Brief facts out of date: Philip's "15.6x" (6.7x), the lost soul dungeon and city as underground members,
  and it does not say that the bunker never started.

## Changelog values

- Underground dungeons and cabins about a third fewer: ancient dungeon 1 per 9 x 9 chunks [7 x 7], deepslate cabin 9 x 9 [8 x 8].
- Lush caves: oak cabin 10 x 10 [4 x 4], witch hut 10 x 10 [6 x 6], sunken tower 13 x 13 [9 x 9], bee hive 17 x 17 [13 x 13].
- Underground bunkers now generate, rarely, mostly under high ground (never before).

## Checks

`gen_structure_groups.py` sync and `--check`, `structure_tuning_sim.js`, `test_structure_groups.sh` (node and Rhino identical, 28 Java checks),
`test_worldgen_tools.sh` and `check_all --fast --changed --code` (50 run, 0 failed, 4 skipped as slow) pass.
**Not verified:** anything in game: the counts above, the bunker's height test in a real world, and the cost of ranking the small grids
(each lower-ranked structure now predicts the dungeon slots around it).
