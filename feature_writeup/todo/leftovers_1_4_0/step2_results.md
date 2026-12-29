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
