<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch fixes plan 2026-11-28 (r1126q findings)

Source: scratch run r1126q ([scratch_run_2026-11-26.md](testing/scratch_run_2026-11-26.md) 7.3 judge notes 2a1 to 2a7,
8 and 8.2; latest verdict per id in `perf/runs/r1126q/final_table.md`: FAIL 57, INCONCLUSIVE 16, HARNESS 13) and the
owner's chat request 2026-11-28 ("build a plan to fix the errors found ... update the todo lines and writeups").
Premise checks 2026-11-28 by three read-only agents (food, worldgen, tech and tooling); code facts below were read
then, re-read before editing. Session role for the build: `impl` (one code session at a time).

## 0. Intake

<!-- generated:status_index begin open_work sha1=9e3ffe86485f -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 28 open TODO rows (Bug 3, Planned 3, In Progress 1, Testing 21), 0 Complete.

| Id | Status | Tests | Change |
|---|---|---|---|
| `decor-and-framed-blocks #3` | Bug | SQ-NS-01 | Nightstand storage: a hopper below an oak nightstand fed by a hopper above held nothing after 4 s (SQ-NS-01 'a hopper below pulls it') |
| `hearth-and-harvest #2` | Bug | S | Scratch FAIL repeats: SQ-HH-227, -228, -262, -448, -1232, -1273, -1292, -1300 |
| `jars #15` | Bug | SQ-JFP-01 SQ-JFP-02 SQ-JFP-03 SQ-JFP-04 SQ-JFP-05 | Create pump moves no fluid between a tank and a jar |
| `largecontent/mod-additions #80` | Planned | S C P | Packet Fixer and Debugify Reforged: open vanilla 1.19.2 bug fixes |
| `locate #7` | Planned | SQ-DNR-E-02 | End House not locatable (/place works) |
| `misc-gameplay #3` | Planned | SQ-CWG-09 SQ-SPF-72 | Forgiving Void does not lift bot players out of the void |
| `food/seasoning #1` | In Progress | S P T | Salt system expansion |
| `blocks/framed-and-decor #6` | Testing | S~ C P | Flower potting audit |
| `conventions #40` | Testing | SQ-CBP-07 SQ-CCO-16 | configs_edited backup drift: Common levelCaps missing, no Creative Loot toml, old Compat comments |
| `conventions #41` | Testing | SQ-RFX-28 | British spelling in Common, Creative Delight and Creative Worldgen config comments |
| `decor-and-framed-blocks #1` | Testing | S | Framed flower pot and Supplementaries hanging pot accept different plants than the vanilla pot |
| `dishes/ingredients #36` | Testing | S C P | Bone broth as a fluid |
| `engineering-recipes #1` | Testing | S C P | Goat milk and nut milk in wooden buckets and cauldrons |
| `generators-and-tests #31` | Testing | S | Rewrite the r1126q row faults and not-simple batch faults |
| `hearth-and-harvest #3` | Testing | SQ-RE-40 SQ-HH-1307 | Carrier and goat milk buckets have no fluid capability: tanks, cauldrons and drains refuse them |
| `item-physics #11` | Testing | SQ-RDB-02 | Rustic Delight coffees in the container family: move to food (float, burn) |
| `largecontent/mod-additions #30` | Testing | S | Farmer's Structures cook house pool names |
| `largecontent/mod-additions #71` | Testing | S | Mums missing from the small flowers item tag; wild hops never generate |
| `meta-structures #1` | Testing | SQ-SPF-70 | Meta structure parts skip the water check: ruin_scatter over deep water |
| `mob-spawns #1` | Testing | SQ-MOB-N5 | Lone villagers never spawn: vanilla SpawnerData turns MISC types into a pig |
| `mod-integration #26` | Testing | S C | Snow! Real Magic: config and first-boot steps |
| `mod-integration #44` | Testing | S | Rabbit trap lures and catches nothing on a scratch server |
| `pack/server #19` | Testing | S+ P | Biome tuner solve on every launch |
| `pack/server #25` | Testing | S~ P | Generated falling blocks fall on first tick |
| `placeable-food #4` | Testing | SQ-CDNS-11 | Brewin' vegetable omelet places Display Delight's bnc_vegetable_omelet, not Creative Delight's placed_vegetable_omelet |
| `publish-readiness #8` | Testing | S | build_deploy dry run: 7 kubejs files without a KUBEJS_CLASSES rule, 4 jars without a mod_sides row |
| `terrain-adaptation #1` | Testing | SQ-CBA-18 SQ-CBC-04 | Ported structure datapacks dropped from structure tags as absent mods |
| `tooling/process #2` | Testing | S | Build stamps and install ledger |
<!-- generated:status_index end open_work -->

| # | Item (run finding) | Class | Finding |
|---|---|---|---|
| I1 | Snow! Real Magic melts placed snow (SQ-PS15-17, -18, -19, -21, SQ-SRM-05) | premise, false | No `config/snowrealmagic-common.toml` in the pack or in `configs_edited/`; SRM writes `snowNeverMelt = false`, `snowNaturalMelt = true` on boot. `mod-integration #26` logs the values as shipped but neither file exists. SRM-05's Calendar suspicion does not hold (`GrassSeasonHook.java:31-34` only refuses spread) |
| I2 | Goat milk bucket does not pour into the wooden cauldron (SQ-RE-40); sap bucket into a Create tank (SQ-HH-1307) | premise, confirmed | `GoatMilkBucketItem.java:17` and `CarrierBucketItem.java:16` extend `BucketItem` without `initCapabilities`; Forge attaches `FluidBucketWrapper` only when `getClass() == BucketItem.class`. HH-1307 is also a row fault: Create 0.5.1 `FluidTankBlock.use` passes for a survival player |
| I3 | Lone villagers never spawn (SQ-MOB-N5) | premise, confirmed | Vanilla `SpawnerData` swaps a MISC-category type for a pig; `SpawnTuning.java:264` adds the villager, plains and meadow get `minecraft:pig` w1 1-1 |
| I4 | Rabbit trap catches no chicken, ocelot or duck (SQ-SHB-08, -09) | premise, lead | `RabbitTrapBlockEntity.java:107` touch box `inflate(0.25)`, but the path stops at the next block's center (`:116`), leaving a 0.3 gap for a 0.2 half-width mob. From reading, not a test |
| I5 | ruin_scatter part over deep water (SQ-SPF-70) | premise, confirmed | `MetaStructure.java:330-345` places structure parts with their own generate; only feature parts get the water check (`:418-421`) |
| I6 | Structure tags lack forest_ruins ids (SQ-TER-07) | premise, fix not effective | Installed Common holds the B2 fix of plan_bugfix_r1118.md (`tag_helper.js:89` `has.datapack`), but `[absent mods] skipped 63 ... forest_ruins` still logs. Either `DataNamespaces.capture` (`DataNamespaces.java:22`) misses KubeJS folder namespaces or `_isWorldgen` (`tag_helper.js:100-106`) is false for structure tag events |
| I7 | British spelling in config comments (SQ-RFX-28) | premise, confirmed | `CommonConfig.java:113` "behaviour", `CDConfig.java:464` "colour", `CWGConfig.java:359` "behaviour"; javadoc only: `CWGConfig.java:117`, `BlockRunnerFovMixin.java:17`. Compat part (`conventions #39`) fixed in source; `configs_edited` still holds the old Compat comments |
| I8 | Salting runs with `members.salt = false` (SALT2-12 observation) | premise, confirmed | `create_salting.js:1-3,10-11` guarded only by `requires: salt`, not `global.CD.on('salt')` |
| I9 | Build_deploy dry run: 4 preflight errors (SQ-CWG-10) | premise, confirmed (repeat of `publish-readiness #8`) | 4 jars without a `mod_sides.md` row (chestbubblesrevived, kleeslabs, numarevive, prettybeaches); 7 generation_scripts files without a `KUBEJS_CLASSES` rule; test_prefix_lint 29; PROC-20 round trip. Changelog over 300 chars now at `unreleased.md:76`, `:114` |
| I10 | Jar stamp check reports 45 third-party jars (SQ-PROC-01, -14) | premise, confirmed | `jarstamp.py:39` MANIFEST regex `\S*\+\S+` takes third-party `+` versions as own stamps; PROC.qb section 3 has no `@@modset` |
| I11 | Shipped biome layout cache "stale" (SQ-BLC-02) | premise, false | Same key in both; the shipped file only carries an extra run note in its messages, so `cmp` fails |
| I12 | configs_edited drift (SQ-CBP-07, SQ-CCO-16) | premise, confirmed | `[effects] levelCaps` (`config/creativecommon-common.toml:144`) not in the backup; no `creativeloot-common.toml` in `config/` or the backup |
| I13 | Display Delight omelet shadows the Brewin' omelet (SQ-CDNS-11, `placeable-food #4`) | open -> ruled | `DisplayFoods.java:142` claims it; R3 |
| I14 | Framed and hanging pots accept other plants (SQ-POT-02, `decor-and-framed-blocks #1`) | open -> ruled | R4 |
| I15 | Wandering trader 31 / 7 offers (SQ-WT-04) | open -> ruled | One Quark Pathfinder's Quill per trader (`quark-common.toml:338` Pathfinder Maps), added after the pools; R2 |
| I16 | Winter grass spread 0.15 of spring (SQ-PST-11b) | open -> ruled | `grassOffPenalty = 0.5` per try compounds; R5 |
| I17 | `#solraspberrypie:no_diet` empty (SQ-RPI-12) | open -> ruled | `no_diet.js:8-10` adds only the removed chocolate coins; the drinks tag holds `rusticdelight:coffee` (Respite coffee merged); R6 |
| I18 | Rustic Delight tag diff (SQ-RDB-02) | open -> ruled | Crates in `burn/to_ash` (12), coffees in `physics/family/container` (3), `diet_log_foods` -6 (plan_ready_now_1123.md:79); R7, R8 |
| I19 | Pots return nothing on break (SQ-POT-04, -04v) and SQ-MND-18 | premise, environment | On server s27 every break lost its drops, vanilla `flower_pot` included (`zz_pot_probe.js:154-155`); MND-18 ran elsewhere and lost only the pot item (row breaks on a 1-block pillar; drops fall out of the count box) |
| I20 | Jar pump moves nothing (SQ-JFP-01 to -04, `jars #15`) | known, cause unknown | `JarFluidPipes.java:57-62,136-167` reads right; the diagnostic rows SQ-JFP-01b, -01c (`JFP.qb:200,238`) were never run |
| I21 | Forgiving Void does not lift bots (SQ-CWG-09, SQ-SPF-72) | unknown | Bots tick `Player.tick` (`BotPlayer.java:27-30`); Forgiving Void 7.0.0 gate not read |
| I22 | End House not locatable (SQ-DNR-E-02) | unknown | `/place` works; locate misses 10828 candidates. Translated to `minecraft:jigsaw` (`EndersTranslator.java:101-111`): start height may sit over void |
| I23 | Crows (SQ-HH-448), tempting cow (SQ-HH-1300), trough (SQ-HH-228) | unknown | Passed in r1111 / r1108hh; suspects `CrowEntity.java:105-107` (EatCrops and Wander both priority 5, MOVE). HH-228 missing from `hearth-and-harvest #2` |
| I24 | Falling blocks after the warp 119 (SQ-GFB-02), lightning drops (SQ-TPF-10), mushroom_fields locate (SQ-BLC-01), mums 3 of 8 (SQ-HH-307), nightstand (SQ-NS-01), bone_broth duplicate key | unknown | Cause hunts; existing rows below |
| I25 | Cook house pool gaps (SQ-FSD-05) | known | Un-namespaced upstream pools; `largecontent/mod-additions #30` |
| I26 | Row faults (premise checks show the product is right) | clear | SQ-HH-323 (Lootr swaps the chests), SQ-HH-1603 (farmland dries before the click), SQ-MIN-04 (recipes live in `PotionMixingRecipes.ALL`, not the recipe manager; `DragonBreathBrewing.java:95-112`), SQ-FN-02, -03 (upstream loot ids; pack ids `creativedelight:gameplay/fishing_net/*`), SQ-MELT-11, -17, -18, -20 (random-tick odds too low for the waits), SQ-RPI-11 (position-weighted window), SQ-SALT2-11 (layers need a full top face), SQ-VTD9-01 (no `/time`, wrong z), SQ-PSD-06, SQ-HCS-03 (box mostly not forest), SQ-ROLL-11 (stale doc, rerun queued), SQ-PWG-18, SQ-PS-01, SQ-ENC-03, SQ-JFP-05, SQ-PS15-18 |
| I27 | Known, no new work | clear | SQ-BRA-03, -07 (`blockrunner #20`, `#19`), SQ-LGM-07 (`mod-updates #1`), SQ-FF-23, -26 (`baking/baked-goods #2`, not built yet), SQ-HH-227, -262, -1232, -1273 (`hearth-and-harvest #2`), SQ-VH-06c (`tooling/scratch-1115-follow-ups #16`), SQ-PS15-14 (ran jar -19; -20 installed, rerun) |
| I28 | Doc drift | clear | food.md 3.10 (golden roll values stale vs golden_food.md 3.6); roll_delight.md ROLL-25 (Nourishment 2:00 expected); hearth_and_harvest.md :596, :643 (-03 jar, now -04); snow_real_magic.md 4b (claims the toml exists); `CarrierBucketItem` javadoc; mob_spawns notes (lone_villagers "Creature category"); salt.md 8 |

## 1. Owner rulings

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| R1 | I3 lone villagers | open | Mixin skip: a Creative Worldgen mixin skips the MISC -> pig swap only for whitelisted types (villager) | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R2 | I15 trader quill | open | Keep Quark's quill as a bonus offer; the row expects 31 / 7, the trader writeup counts it | 2026-11-28 | AskUserQuestion 2026-11-28 (after a breakdown of the note) |
| R3 | I13 placed omelet | open | Creative Delight's `placed_vegetable_omelet` wins; Display Delight's member stops claiming the Brewin' omelet | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R4 | I14 pots | open | Both pots accept exactly the vanilla flower-pot map (code fix in Compat) | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R5 | I16 grass spread | open | Keep `grassOffPenalty = 0.5`; fix the row (single-step conversions or a compounding band) | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R6 | I17 no_diet | open | Keep `no_diet.js` as a hook for later; the row marks the coin check vacuous and expects `rusticdelight:coffee` in drinks | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R7 | I18 crates | open | "id like crates to burn": Rustic crates stay in `burn/to_ash`; allowlisted in the row | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R8 | I18 coffees | open | The three Rustic coffees go in the food family (float, burn), not container: override in `tools/item_physics_overrides.csv` | 2026-11-28 | AskUserQuestion 2026-11-28 |

No `agent default, unconfirmed` rows.

## 2. Rows

| Phase | Row | New / existing |
|---|---|---|
| A1 | `mod-integration #26` | existing (log) |
| A2 | `food/seasoning #1` | existing (log) |
| A3 | `conventions` (configs_edited refresh) | new |
| A4 | `item-physics` (Rustic coffees to food) | new |
| A5 | `publish-readiness #8` | existing (log) |
| A6 | `pack/server #19` | existing (log) |
| B1 | `engineering-recipes #1`, `hearth and harvest` (sap / carrier bucket) | existing (log) + new |
| B2 | `mod-integration #44` | existing (log) |
| B3 | `mob spawns` (lone villagers) | new |
| B4 | `meta structures` (structure parts over deep water) | new |
| B5 | `conventions` (British spelling, Common / CD / CWG) | new |
| B6 | `placeable-food #4` | existing (decision) |
| B7 | `decor-and-framed-blocks #1` | existing (decision) |
| B8 | `tooling/process #2` | existing (log) |
| B9 | `largecontent/mod-additions #30` | existing |
| C1 | `terrain-adaptation #1` | existing (status Bug, log) |
| C2 | `jars #15` | existing (log) |
| C3 | `blocks/framed-and-decor #6` | existing (log) |
| C4 | `misc gameplay` (Forgiving Void and bots) | new |
| C5 | `locate` (End House) | new |
| C6 | `hearth-and-harvest #2` | existing (log, add 228, 448, 1300) |
| C7 | `pack/server #25`, `largecontent/mod-additions #80`, `pack/server #19`, `largecontent/mod-additions #71`, `decor-and-framed-blocks #3`, `dishes/ingredients #36` | existing (log) |
| D | `generators-and-tests` (r1126q row rewrites) | new |
| E | `generators-and-tests` row above covers the run doc; writeup fixes ride on each phase's row | - |

## 3. Phase A: config, scripts and data (no Java)

| Phase | Row | Fix | Jar / reload | Tests | Changelog |
|---|---|---|---|---|---|
| A1 | `mod-integration #26` | Ship `config/snowrealmagic-common.toml` with snow_real_magic.md 4b values (`snowNeverMelt = true`, `snowFullBecomesBlock = false`, `thinnerBoundingBox = false`, `snowReduceFallDamage = false`, `snowGravity = true`; re-read 4b first) and copy it to `configs_edited/root_config/config/`. Check `build_deploy.py` ships it | restart | SQ-PS15-17 to -27, SQ-SRM-05 | yes: placed snow no longer melts (fixed) |
| A2 | `food/seasoning #1` | `create_salting.js`: `if (!global.CD.on('salt')) return` (pattern of `delightful/tags.js:6`) | /reload | SQ-SALT2-12 | no (salt member is on in the pack) |
| A3 | new `conventions` | Boot once, then recopy into `configs_edited/root_config/`: `creativecommon-common.toml` (levelCaps), new `creativeloot-common.toml`, `creativecompat-common.toml` (American comments). Add a check_all lint idea to the row: backup keys vs live keys | none | SQ-CBP-07, SQ-CCO-16 | no |
| A4 | new `item-physics` | R8: `rusticdelight:coffee`, `cherry_blossom_coffee`, `chocolate_coffee` -> food in `tools/item_physics_overrides.csv`; `/cdevgen run item_physics_audit`; generated output in its own commit | Compat rebuild (tags copied into the jar) | SQ-RDB-02, an item-physics float row | yes: Rustic coffees float and burn when dropped |
| A5 | `publish-readiness #8` | 4 `mod_sides.md` rows (skill `add-mod` sides step); `KUBEJS_CLASSES` rules for the 7 files in `build_deploy.py` (~316); fix the 29 test_prefix_lint failures; regenerate the queue (PROC-20); split `unreleased.md:76`, `:114` | none | SQ-CWG-10 | no |
| A6 | `pack/server #19` | Reseed `biome_layout_cache.json.gz` from a clean solve (no run note in messages), or drop run-specific notes when the cache is written (Common) | none, or Common | SQ-BLC-02 | no |

## 4. Phase B: Java fixes

| Phase | Row | Fix | Jar | Tests | Changelog |
|---|---|---|---|---|---|
| B1 | `engineering-recipes #1` + new H&H row | Override `initCapabilities(stack, nbt)` -> `new FluidBucketWrapper(stack)` in `GoatMilkBucketItem` and `CarrierBucketItem`; grep `extends BucketItem` in every in-tree mod for the same gap. Fix the `CarrierBucketItem` javadoc | CD (hearth member) | SQ-RE-40, SQ-HH-1307 (after its row fix) | yes: goat milk, sap and other carrier buckets pour into cauldrons, tanks and drains |
| B2 | `mod-integration #44` | Confirm first (chicken placed next to the trap). Then grow the touch box to at least 0.5, or test distance to the block center, or path to an adjacent open block | CD | SQ-SHB-08, -09 | yes: rabbit trap catches chickens, ocelots and ducks |
| B3 | new `mob spawns` | R1: mixin on `MobSpawnSettings.SpawnerData` (or its codec) keeping a whitelisted MISC type (villager) instead of the pig; whitelist from `mob_spawns.json` `lone_villagers`. Read the 1.19.2 constructor first; mixin package rules in agent note mixin-package-helpers.md | CWG | SQ-MOB-N5, MCA conversion MS-27, MS-28 | yes: lone villagers spawn in plains and meadow; the stray pig entry is gone |
| B4 | new `meta structures` | `MetaStructure.placeStructures`: give structure parts the feature parts' water check (water depth <= 2, air gap <= 6) before accepting a spot | CWG | SQ-SPF-70 | yes: ruin scatter no longer over deep water |
| B5 | new `conventions` | American spelling: `CommonConfig.java:113`, `CDConfig.java:464`, `CWGConfig.java:117,359`, `BlockRunnerFovMixin.java:17` (keep the `neighbourStride` key) | Common, CD, CWG (ride on other rebuilds) | SQ-RFX-28 | no (config comments) |
| B6 | `placeable-food #4` | R3: Display Delight member drops its claim on the Brewin' omelet (`DisplayFoods.java:142`, `displaydelight_dishes.json`); CD `placed_vegetable_omelet` places | CD | SQ-CDNS-11 (row back to the omelet) | yes: the vegetable omelet places as its own block |
| B7 | `decor-and-framed-blocks #1` | R4: framed and hanging pots read the vanilla flower-pot map only | Compat | SQ-POT-02 | yes: framed and hanging pots take the same plants as the flower pot |
| B8 | `tooling/process #2` | `jarstamp.py:39`: match only the CE stamp shape (or ce-build.json); PROC.qb section 3 gets `@@modset` / a payload prep step | none | SQ-PROC-01, -14 | no |
| B9 | `largecontent/mod-additions #30` | Namespace the cook house pools in `FarmersTranslator` | CWG | SQ-FSD-05 | yes: cook houses generate their extra rooms |

## 5. Phase C: cause hunts (diagnose before code)

| Phase | Row | First step | Then |
|---|---|---|---|
| C1 | `terrain-adaptation #1` | Log `DataNamespaces.count()`, `has('forest_ruins')` and the tag event type once per tag event | Missing namespaces: read KubeJS's `kubejs/data` folder; `_isWorldgen` false: fix the type test. Common rebuild; SQ-TER-07 |
| C2 | `jars #15` | Run SQ-JFP-01b (pipe) and -01c (tank to tank control) | Control fails too: layout fault (tank controller, pump placement); control passes: check moonlight `ItemDisplayTile.getCapability` skipping attached caps |
| C3 | `blocks/framed-and-decor #6` | POT section with a vanilla control (plain flower pot + dandelion, `doTileDrops` read); SQ-MND-18 broken on the ground, wider box, plus `/loot spawn ... miners_delight:blocks/potted_gossypium` | Real drop loss: cause hunt on the s27 setup |
| C4 | new `misc gameplay` | Read the Forgiving Void 7.0.0 player-tick gate and Balm's Forge tick hook | Fake-player only: row note; real players too: product fix |
| C5 | new `locate` | Read the translated `end_house.json` (start_height, project_start_to_heightmap) and `[locate]` miss reasons | Fix start height in `EndersTranslator` (CD) |
| C6 | `hearth-and-harvest #2` | Rerun SQ-HH-228, -448, -1300 with the reads listed in I23 | HH-448: EatCrops priority 4 (above Wander); HH-228: `ManureDrops.onServerTick` under tickwarp |
| C7 | existing rows | SQ-GFB-02: census by block state (`pack/server #25`); SQ-TPF-10: check `mc206922.ItemEntityMixin` applied, ItemPhysic burn (`largecontent/mod-additions #80`); SQ-BLC-01: locate from several far points (`pack/server #19`); SQ-HH-307: chunks per biome in the box, mums patch tries (`largecontent/mod-additions #71`); SQ-NS-01: Compat nightstand `extractItem` for DOWN (`decor-and-framed-blocks #3`); bone_broth: grep every jar and nested jar for `soft_fluids/bone_broth` (`dishes/ingredients #36`) | Fix rows each |

## 6. Phase D: rows (doc-pass agent, `.qb` lint)

One row, `generators-and-tests` (r1126q rewrites). Each item cites I26 or the ruling:

- SQ-WT-04 31 / 7 (R2); SQ-PST-11b single-step or compounding band (R5); SQ-RPI-12 coin check vacuous, coffee
  `rusticdelight:coffee` (R6); SQ-RDB-02 allowlist crates, `diet_log_foods`, and coffees under the food family (R7, R8).
- SQ-HH-323 count `lootr:lootr_chest`; SQ-HH-1603 `randomTickSpeed 0`; SQ-HH-1307 creative bot or item drain;
  SQ-MIN-04 boot line `[CE] registered N dragon-breath`; SQ-FN-02, -03 pack loot ids; SQ-MELT-11, -17, -18, -20
  `cdevtest randomtick` (MELT-17 reads the wall's pre-melt sides); SQ-RPI-11 small drop allowed; SQ-SALT2-11 full lick;
  SQ-VTD9-01 `/time set noon`, z fixed; SQ-PSD-06, SQ-HCS-03 judge per forest / own pass; SQ-BLC-02 pass text;
  SQ-SRM-05 winter and a snow readback; SQ-PS15-18 guard; SQ-PWG-18, SQ-PS-01 (4 sugar), SQ-ENC-03 (at least 5),
  SQ-JFP-05 (3 cookies), SQ-MND-18, SQ-FSD-05 (count matches), SQ-PROC-14 (B8).
- The judges' not-simple batch faults (run doc 7.3): SQ-SLT-04, SQ-LOOT-01, -03, SQ-MG-19, SQ-OXD-01, -06, -07, -08,
  SQ-HH-301, SQ-FO-01, SQ-GLD-11, SQ-SLT-03, SQ-FDB-07, SQ-MDP-14, SQ-FGD-15, SQ-RFX-33, SQ-SALT2-14, SQ-TSY-01,
  SQ-UPG-01, -06, -09, -10, -11, -14, SQ-LE-06 (structure set, not tag); SQ-MDP-10 @commands text.
- The INCONCLUSIVE and HARNESS rows of `final_table.md` not named above (SQ-FSD-03, -04, -08, SQ-META31-05, -07,
  SQ-MT-06, SQ-PSM-02, -05, -09, SQ-FGD-12, SQ-VP-16, SQ-EF-02, SQ-CDFO-03, SQ-BOT-08, SQ-FCK-09, SQ-RB-22,
  SQ-DNR-O-04, SQ-PSD-07, SQ-SPF-70 shell, SQ-MOB-N5 shell, SQ-HH-439, SQ-RPI-11): each gets the read it lacked.
- Writer pre-check idea for the row lint: rows naming removed items, merged ids, chests under Lootr, or Create tank
  clicks by a survival bot (the I26 pattern).

## 7. Phase E: docs (with each phase's row)

food.md 3.10 -> point to golden_food.md 3.6; roll_delight.md ROLL-25 (Nourishment 2:00); hearth_and_harvest.md :596,
:643 (-04 jar), corn maze chests are Lootr chests, carrier buckets (after B1); snow_real_magic.md 4b (after A1);
mob_spawns notes for lone_villagers (after B3); flower_pots.md (after B7); the trader writeup counts Quark's quill (R2);
salt.md 8 (layers need a full top face); crops.md Grasses (R5, compounding); mixed_jars.md 10 (after C2).

## 8. Order and commits

A1, A2, A3 first (config and scripts, no jar). Then one CD rebuild for B1, B2, B6 (+ B5 CD part), one CWG rebuild for
B3, B4, B9 (+ B5 CWG part), one Compat rebuild for B7 and A4, one Common rebuild for C1 and B5 Common part. A5, A6, B8
in tools any time. C2 to C7 diagnose in the rerun drive. D rides in parallel (doc-pass agent, rows only). Commit per
phase; generated output in its own commit; push to `agent_staging`.

## 9. Tests after the build

Rerun drive: `perf/runs/r1126q/rerun2.txt` (98 ids, BF fixes from the run) plus every test id in sections 3 to 6, then
R2b (`perf/runs/r1126q/start_r2b.sh`, 318 rows, after the hunger-row pre-screen fixes in the run doc 7.3 last bullet).
Client checks: none new.
