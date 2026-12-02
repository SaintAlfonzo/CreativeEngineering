<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Combined plan: bug fixes, scratch-test faults and tooling

> **Status 2026-12-01: closed, merged into [plan_1.3.1.md](plan_1.3.1.md).** Content and open rows moved there (owner request, chat 2026-12-01); this file is kept for history.

Rows whose work is a bug, a scratch or test fault, a rule or convention fix, or tooling and process, from the closed plans below. Fixes for the three wave 1 jars that ship in pack 1.3.1 are also in [plan_wave1_update.md](plan_wave1_update.md) section 3b; the scratch run r1201 fixes (U3 to U12) stay there.

Written 2026-12-01 from the plan consolidation: every open row (Planned, In Progress, Bug, Pinned and Testing) of the closed plans below moved here by its `plan` field; the old plans carry a status note and are closed. Ledger: [plan_consolidation_2026-12-01.csv](plan_consolidation_2026-12-01.csv). Open owner decisions: [open_decisions_2026-12-01.md](open_decisions_2026-12-01.md) (section "bug fixes, scratch-test faults and tooling").

## 0. Rows (72 moved)

## 1. Rows by origin plan

### From [plan_batch_faults_perf_1129.md](plan_batch_faults_perf_1129.md)

| Id | Status | Change |
|---|---|---|
| `generators-and-tests #32` | Planned | Reruns pull in what a row depends on: captures, bots, forceloads and toml edits made by earlier rows |
| `generators-and-tests #34` | Planned | Dated test baselines refreshed from a gate boot, diffs ignore absent mods |
| `generators-and-tests #35` | Planned | Target finder for rows that need a biome or structure: located fixture coordinates per seed |
| `generators-and-tests #36` | Planned | Row lint pre-checks: ids and commands against the dumps, namespaces against the modset, looks withou |
| `generators-and-tests #37` | Planned | qrun reads a row's log across the midnight log rotation; wait-until-state verb instead of fixed tick |
| `generators-and-tests #38` | Planned | Devtools verbs for mechanics rows: real villager sleep in a bed, read trade offers |
| `generators-and-tests #39` | Planned | Capture driver: clicks on scaled screens, JEI search by API with a result count, sp.sh wait outside  |
| `hearth-and-harvest #7` | Bug | Scratch FAIL SQ-HH-1563 (r1128q step 28): judged FAIL, cause not read yet |
| `new-blocks #1` | Testing | Scratch FAIL SQ-PS15-27 (r1128q step 44): stick use on ice gives no use line; dragon armor values re |
| `performance-and-server #19` | Bug | Swap scan of new chunks: ItemMerges reads every container slot, which unpacks unopened loot chests a |
| `performance-and-server #20` | Planned | JEI start 1 to 2 s slower on the perf jars: A/B the loading hooks (JEI stages, filter parts) |
| `performance-and-server #21` | Planned | Perf hook overhead: entity and block entity hooks time every call; per-call counting; reload listene |
| `performance-and-server #23` | Planned | Creative Calendar season lookup loads chunks during random ticks |
| `performance-and-server #25` | Planned | Entity costs in Workspace: Quark glass frames, Cloud Storage balloons and every water-pathing mob (d |
| `performance-and-server #26` | Planned | Serene Seasons melt interval: A/B 4, 8, 16 |
| `seasoning #30` | Testing | Scratch FAIL SQ-PS15-07 (r1128q step 42): Salt Melt use on ice, use-count line missing (0 of 1) |

### From [plan_bugfix_r1118.md](plan_bugfix_r1118.md)

| Id | Status | Change |
|---|---|---|
| `conventions #38` | Testing | Jar loot modifiers never run: Creative Loot GLM merge mixin matches nothing |
| `creative-delight-members #1` | Testing | Stale incubation_additions in the mod_names config |
| `crops #58` | Testing | Botany Pots growth times back at mod defaults |
| `generators-and-tests #19` | Testing | cdevtest rdetail shows no ingredients for smithing and IE sawmill recipes |
| `performance-and-server #1` | Planned | Boot log noise cleanup: 91 failed third-party compat recipes for absent mods |
| `recipes/metal #3` | Testing | Rose gold in gold tags |

### From [plan_bugfix_r1118.md](plan_bugfix_r1118.md), [plan_scratch_fixes_r1126q.md](plan_scratch_fixes_r1126q.md)

| Id | Status | Change |
|---|---|---|
| `terrain-adaptation #1` | Testing | Ported structure datapacks dropped from structure tags as absent mods |

### From [plan_post_scratch_1115.md](plan_post_scratch_1115.md)

| Id | Status | Change |
|---|---|---|
| `gameplay/tnt-and-portal #38` | Pinned | Lighting a Flint and Terrasteel Nether portal kills the client |
| `tooling/scratch-1115-follow-ups #18` | Testing | Acid from rotten flesh and spider eyes in water |
| `tooling/scratch-1115-follow-ups #19` | Testing | Upgrade Aquatic guard for river tree worldgen files |
| `tooling/scratch-1115-follow-ups #20` | Testing | Melting: 5x speed, magma snow guard, snow on blue ice and permafrost, IW cryosol and permafrost melt |

### From [plan_process_overhaul.md](plan_process_overhaul.md)

| Id | Status | Change |
|---|---|---|
| `tooling/process #3` | Testing | Design intake before building |
| `tooling/process #5` | Testing | Tiered scratch queue with expiry (phase 2) |
| `tooling/process #7` | In Progress | Agent notes out of memory |
| `tooling/process #8` | Testing | Phase 3: clean-up passes, install baseline, features audit and CSV, TODO as the source of truth |

### From [plan_process_overhaul.md](plan_process_overhaul.md), [plan_scratch_fixes_r1126q.md](plan_scratch_fixes_r1126q.md)

| Id | Status | Change |
|---|---|---|
| `tooling/process #2` | Testing | Build stamps and install ledger |

### From [plan_remainder_buffer_old.md](plan_remainder_buffer_old.md)

| Id | Status | Change |
|---|---|---|
| `alcohol/brewinport #6` | Testing | Remainder buffer on the keg |
| `food/drinks #2` | In Progress | Tea cleanup |

### From [plan_rowfix_r1118.md](plan_rowfix_r1118.md)

| Id | Status | Change |
|---|---|---|
| `generators-and-tests #23` | Testing | Scratch rows: 1.2.02 upgrade section; drop pre-1.2.02 old-save and legacy-config rows; item-id rows  |
| `generators-and-tests #24` | Testing | Scratch rows: r1118 correct-answer, lost-setup and tool fixes (plan_rowfix_r1118 R1, R2, R5, R6) |
| `generators-and-tests #26` | Planned | Scratch rows the driver can not express: SQ-DEP-09b (ten boots, a Forge dependency refusal read as S |

### From [plan_rules_fixes.md](plan_rules_fixes.md)

| Id | Status | Change |
|---|---|---|
| `conventions #14` | Testing | Tilled end stone and sea pickles |
| `conventions #15` | Testing | Global loot modifiers |
| `conventions #16` | Testing | Split Creative Loot out of Creative Worldgen |
| `conventions #17` | Testing | Registration and namespace |
| `conventions #18` | Testing | Dict keys for literals and the lints |
| `conventions #20` | Testing | Test-item palette switch |
| `conventions #22` | Testing | Brewin' advancement scan |
| `conventions #23` | Testing | Member checks, remaps, helper copies |
| `conventions #24` | Testing | Small fixes (added 2026-11-16) |
| `conventions #25` | Testing | Villager trade helper |
| `conventions #26` | Testing | Delight loot through Creative Loot |
| `conventions #27` | Testing | No recipe unlocks |
| `conventions #28` | Testing | Sideways edges and what the dependencies simplify |
| `conventions #29` | Testing | patcherMod to Creative Common in text |
| `conventions #30` | Testing | Underscores in own names, touches saves |
| `conventions #32` | Testing | American spelling and arrows |
| `tooling/conventions #11` | Testing | Rules violation fixes (design_rules V-01 to V-62) |
| `tooling/design-rules #2` | Planned | History audit (low priority) |

### From [plan_scratch_fixes_r1126q.md](plan_scratch_fixes_r1126q.md)

| Id | Status | Change |
|---|---|---|
| `blocks/framed-and-decor #6` | Testing | Flower potting audit |
| `conventions #40` | Testing | configs_edited backup drift: Common levelCaps missing, no Creative Loot toml, old Compat comments |
| `conventions #41` | Testing | British spelling in Common, Creative Delight and Creative Worldgen config comments |
| `decor-and-framed-blocks #1` | Testing | Framed flower pot and Supplementaries hanging pot accept different plants than the vanilla pot |
| `food/seasoning #1` | In Progress | Salt system expansion |
| `generators-and-tests #31` | Testing | Rewrite the r1126q row faults and not-simple batch faults |
| `hearth-and-harvest #2` | Bug | Scratch FAIL repeats: SQ-HH-227, -228, -262, -448, -1232, -1273, -1292, -1300 |
| `hearth-and-harvest #3` | Testing | Carrier and goat milk buckets have no fluid capability: tanks, cauldrons and drains refuse them |
| `item-physics #11` | Testing | Rustic Delight coffees in the container family: move to food (float, burn) |
| `jars #15` | Testing | Create pump moves no fluid between a tank and a jar |
| `locate #7` | Planned | End House not locatable (/place works) |
| `meta-structures #1` | Testing | Meta structure parts skip the water check: ruin_scatter over deep water |
| `misc-gameplay #3` | Planned | Forgiving Void does not lift bot players out of the void |
| `mob-spawns #1` | Testing | Lone villagers never spawn: vanilla SpawnerData turns MISC types into a pig |
| `mod-integration #44` | Testing | Rabbit trap lures and catches nothing on a scratch server |
| `publish-readiness #8` | Testing | build_deploy dry run: 7 kubejs files without a KUBEJS_CLASSES rule, 4 jars without a mod_sides row |

### From [plan_wave1_rebuild.md](plan_wave1_rebuild.md)

| Id | Status | Change |
|---|---|---|
| `generators-and-tests #30` | Planned | Row fixes from the owner screenshot review: CQ-MELT-02 capture shows no tooltip; CQ-CMP-21 belt and  |

## 2. History

- 2026-12-01: created by the plan consolidation (owner request, chat 2026-12-01); 72 rows moved.
