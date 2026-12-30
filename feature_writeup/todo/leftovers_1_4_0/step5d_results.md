<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 5d results: Create: Gravity removed, bread cans merged (2026-12-29)

Built with `--offline`, not installed; nothing run in a game. Plan: [plan_1.4.0_leftovers.md](../../plan_1.4.0_leftovers.md).

| Ruling | Row | State | What |
|---|---|---|---|
| L44 | `misc-gameplay #20` | built, jar still in `mods/` | the End's half gravity no longer needs Create: Gravity; with both mods the game refuses to start |
| L45 | `misc-gameplay #20` | built | the four guard mixins, their two config keys and their test line are deleted |
| L46 | `dishes/jams #3` | built | eight bread cans are Canned Bread; its recipe takes nine breads, mixed |

**Before the next start:** `mods/create_gravity-1.19.2-1.2.0-all.jar` must leave `mods/` in the same step as the install. With the new
Creative Atmosphere jar beside it, neither the client nor a server starts.

## L44 and L45, Create: Gravity

- The `LowGravity*` mixins have no mod condition any more, except `LowGravityItemPhysicMixin`, which needs ItemPhysic only.
- Diving boots: `EndGravity.BOOTS` is the pack's own tag `creativeatmosphere:diving/boots`.
- Deleted: `CreateGravityFallMixin`, `CreateGravityOxygenMixin`, `CreateGravityServerStartMixin` (Creative Atmosphere),
  `CreateGravityDimensionMixin` and `perf/GravityDimensions` (Creative Common); `[perf] gravityLimitDimensions` and `gravityDimensions`;
  the two `create_gravity:` tag lines.
- **Refusal:** an optional dependency in Creative Atmosphere's `mods.toml` whose version range is a sentence and never matches. Forge
  checks it before any mixin or mod code runs, on client and server. A `ModLoadingException` would come later, after the mixins.

| Where | Text |
|---|---|
| Client, Forge's error screen | Mod creativeatmosphere only supports create_gravity not being installed: Creative Atmosphere implements these gravity rules itself and is incompatible with Create: Gravity. Currently, create_gravity is 1.2.0 |
| Log, both sides | Unsupported installed optional dependencies: Mod ID: 'create_gravity', Requested by: 'creativeatmosphere', Expected range: '[not being installed: Creative Atmosphere implements these gravity rules itself and is incompatible with Create: Gravity]', Actual version: '1.2.0' |

The words around the sentence are Forge's own and cannot be changed from `mods.toml`.

- With `[void_air] enabled = false` the End now has no air rule at all (before: Create: Gravity's oxygen rule came back).

## Places that name the jar or the mod

| Place | State |
|---|---|
| `mod_sides.md`, `development/build_jars.csv`, `tools/scratch_query/modsets/cc_only.toml`, `tools/test_void_air.sh`, `misctags.js`, configs, the `mods.toml` of Creative Common and Creative Compat | edited |
| `development/creativeCommon/libs/` (git-ignored compile copy) | moved to the session scratchpad; the same file as the jar in `mods/` |
| `mods/create_gravity-1.19.2-1.2.0-all.jar`, client and server | **runner, with the install** |
| `pack/manifest.json`, `pack/MODLIST.md` line 103 | **runner:** `tools/gen_pack_manifest.py` after the jar is out |
| Update pipeline files (`tools/player_pack/`, `tools/publish_pack.py`, its plan and design) | no mention found |
| `feature_writeup/project_pages/`: `creative_common.md` 112, 172; `creative_common_changelog_1_3_0.md` 7; `creative_compat.md` 68, 184; `creative_compat_changelog_1_0_0.md` 11; `pack_art.md` 236; `page_format.md` 49 | left: public pages, change with the next upload |
| `deploy/wave1_upload/` (the same pages) | left: what was published |
| `damage_types_findings.md` 119; Creative Common `damage_tags/armor_piercing.json` and `suffocation.json` (`out_of_oxygen`) | left: harmless without the mod, right for other packs |
| `.claude/skills/scratch-test/gotchas.md` 715 to 720, 762 to 764; `tools/scratch_query/cge2_run.sh`, `cge_probe.js`, `cge_judge.py`, `modsets/cco_sets.toml` (key `@gravity`), `fixtures/wave2_carry/`, stored batches | left: run history; the `gravity` set now holds Create only |
| `serverconfig/create_gravity-server.toml` in saved worlds | unused, harmless |

## L46, bread cans

Canned Bread: 6 loaves -> 4 servings of 10 hunger, 12 saturation, unchanged. Any mix of Bread, Banana, Cantaloupe, Cauliflower, Cornbread,
Garlic, Honey, Sourdough and Nether Sourdough. A bread of a missing mod is left out of the recipe.

| Merged can | Hunger / saturation per serving, before | Lost with it |
|---|---|---|
| Banana | 10 / 12 | Climbing 30 s |
| Cantaloupe | 18 / 12.6 | Resistance 15 s |
| Cauliflower | 12 / 14.4 | - |
| Cornbread | 8 / 8 | - |
| Garlic | 10 / 8 | - |
| Honey | 12 / 19.2 | cures Slowness and Poison; its recipe of 5 bread and a honey bottle |
| Sourdough | 14 / 28 | - |
| Nether Sourdough | 8 / 3.2 | 80 % chance of Weakness 10 s |

- Golden, Gilded, Adzuki Bun and Sweet Roll cans stay. The breads did not change.
- Swaps: 16 ids (both old namespaces of the eight cans) go straight to `canned_goods:canned_bread`; the eight older entries are gone, no chains.
- Cleaned: can types, servings, food types, families, Food Dictionary, diversity, physics, `customOrder`. No lang or JEI order line named them.
- No texture is affected: all eight cans used Canned Goods' own bread can picture.
- `gen_food_dict_order.py`, `food_diversity.py` and `item_physics_audit.py` now skip ids that a swap list replaces, so an old dump
  cannot bring the cans back.

## Files

- Creative Atmosphere: `compat/AtmosphereMixinPlugin.java`, `gravity/EndGravity.java`, `gravity/LowGravity.java`,
  `mixin/LowGravityItemPhysicMixin.java`, `mixin/LowGravityPullMixin.java`, `voidair/VoidAir.java`, `AtmosphereConfig.java`,
  `CreativeAtmosphere.java`, `mods.toml`, `creativeatmosphere.mixins.json`; three mixins deleted
- Creative Common: `CommonConfig.java`, `CreativeCommon.java`, `perf/CommonMixinPlugin.java`, `mods.toml`, `creativecommon.mixins.json`,
  `gradle.properties`, `_lib/item_dict.js`, `_lib/food_dict.js`; `mixin/CreateGravityDimensionMixin.java`, `perf/GravityDimensions.java` deleted
- Creative Compat: `CreativeCompat.java`, `compat/CompatMixinPlugin.java`, `mods.toml`
- Creative Delight: `swaps/cans.json`, `swaps/cd_namespace.json`, `solraspberrypie/diversity/creativedelight.json`;
  `kubejs_startup/*/can_types.js`, `can_servings.js` (generated; the two in `pneumaticcraft` deleted)
- `kubejs/data/`: `creativedelight/kubejs/creativedelight/canning.js`, `creativedelight/kubejs/*/food_types.js` (generated),
  `creativecompat/kubejs/tags/misctags.js`, `creativeatmosphere/tags/items/physics/family/container.json` (generated)
- `kubejs/generation_scripts/food/`: `food_diversity.json`; generated: `can_types.json`, `can_servings.json`, `food_types.json`,
  `food_dict_index.json`, `food_families.json`; `physics/item_physics_families.json`
- Config: `config/` and `configs_edited/root_config/` `creativecommon-common.toml`, `solraspberrypie-client.toml`;
  `configs_edited/root_config/creativeatmosphere-common.toml`
- `tools/`: `gen_can_types.py`, `gen_food_dict_order.py`, `food_diversity.py`, `item_physics_audit.py`, `check_all.py` (two time estimates),
  `test_void_air.sh`, `can_effects_test/.../CanActsTest.java`, `vintage_probe/vintage_probe.js`, `scratch_query/modsets/cc_only.toml`;
  new `test_gravity_conflict.sh`, `gravity_conflict_test/`, `test_bread_can.sh`, `bread_can_test/`
- `mod_sides.md`, `development/build_jars.csv`; generated: `feature_writeup/food_families.md`, `feature_writeup/item_physics_audit.md`

**Jars to install:** Creative Atmosphere, Creative Common, Creative Compat, Creative Delight, together; then a full restart.

## Tests

Headless, passed 2026-12-29: `test_gravity_conflict.sh` (26, Forge's own dependency check on the built `mods.toml`),
`test_bread_can.sh` (4971), `test_can_effects.sh`, `test_void_air.sh`, `test_food_dict.sh`, `test_food_type_labels.sh`, `test_cd_food.sh`,
`test_pack_config.sh`. `check_all.py --changed --code`: 130 run, 0 failed. **An earlier run of it had 1 failure whose name was not kept**
(output cut to its last lines); eight of the same tests ran beside it, which may be the cause, but that is not shown.
`mixin_audit.py` on the three mods with mixin changes lists 54 problems, none in a mixin changed here.

| Test | Setup | Action | Expected | Kind |
|---|---|---|---|---|
| Refusal, client | new jars and the Create: Gravity jar in `mods/` | start | Forge's error screen with the text above; no world can be opened | client look |
| Refusal, server | the same | start | stops with a crash report; the log has the line above | server |
| Without the jar | new jars only | start both; join | both start, no mixin error | server, client |
| End pull (SQ-CGE-08 method) | the End and the Overworld, same height | drop an item, sand, TNT; shoot an arrow; throw a pearl; a boat | in the End half the pull, in the Overworld normal | server |
| Falls (SQ-ATM-28) | the End, with and without diving boots | fall the same height | boots give Overworld gravity | server |
| Void air (VOID-03, VOID-05) | the End | as written | as before | server |
| Void air off (VOID-13, changed) | `[void_air] enabled = false` | stay in the End 6 min without a tank | no air loss, no damage | server |
| Mixed bread can | 6 different loaves of the nine, an empty can | can them | 1 Canned Bread, 4 servings | server |
| JEI | - | recipes of Canned Bread; search the eight old names | one recipe cycling through nine breads; no old can | client look |
| Old cans | world from before, the eight cans in a chest, an item frame and the inventory, one partly eaten | load it with the new jars | all Canned Bread; the opened one keeps its servings | server |
| Cans that stay | Golden, Gilded, Adzuki Bun, Sweet Roll | make and eat | unchanged | server |

SQ-ATM-70, SQ-CGE-16 and SQ-CCO-08 no longer apply; SQ-CCO-04 looks for `gravityLimitDimensions`, which is gone.

## Writeup lines to change

- `creative_atmosphere.md` 35 to 40, 174; `void_air.md` 13, 49, 53, 66, 90; `creative_compat.md` 188 to 190
- `creative_engineering.md` 110, 471, 611 to 645; `creative_split.md` 107, 688, 793, 836
- `perf.md` 757, 766; `agent_notes/perf-known-issues-fixes.md` 3, 7, 11
- `can_parity.md` 378 to 386, 1671 to 1679; `item_merges.md` (cans); `food_diversity_audit.csv` 50, 73, 94;
  `flesh_that_hates/bile_audit.csv` (eight can rows); `food_catalog.md` renews itself with the next dump
- Stored rows naming the old cans: `batches/r1204/w2_recipes.qb` 445 to 447, `batches/r1201d/rows/CM.qb`

## Changelog values

- `unreleased.md` 199 ("Removed: Create: Gravity's falling effect ...") becomes: the mod Create: Gravity is removed; the End's half gravity
  stays and is the pack's own.
- Canned Bread takes any 6 of Bread, Banana, Cantaloupe, Cauliflower, Cornbread, Garlic, Honey, Sourdough and Nether Sourdough Bread, mixed
  (Bread only). The eight other bread cans are removed; old ones turn into Canned Bread (old values: table above).

## Not verified

- Nothing ran in a game: the error screen, a start without the jar, End gravity without the mod, the swap of saved cans.
- The refusal text comes from Forge's own dependency check run headless on the built `mods.toml`, not from a screen.
