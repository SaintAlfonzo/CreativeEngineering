<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-23b (r1224): 1.4.0 bugs and open S and C tiers

Owner request 2026-12-23: fix bugs and scratch test the 1.4.0 features ([plan_finish_off.md](../plan_finish_off.md)),
unattended, in waves of one run each (run, judge, fix, rerun, write back). Product bugs are fixed in this run (this
overrides run default 2), never while a drive is running.

## 0. Performance capture

Perf session `r1224`, JFR on.

## 1. Scope

Built by [scope.py](../../tools/scratch_query/batches/r1224/scope.py) from `todo.csv`: rows with `version` 1.4.0+, and
1.4.0 rows with status Bug, Testing or In Progress, that have an open S or C tier. 1192 rows, 1669 ids
(`perf/runs/r1224/rows.csv`, `scope.json`).

| Group | Count | What happens |
|---|---|---|
| Server ids with a current PASS | 586 | tier marks written back, no rerun |
| Server ids open (FAIL, BATCH-FAULT, never run, stale, open look) | about 60 | waves 1 to 3 |
| Rows with S open and no runnable test | 173 | tests found under another id or written, waves 3 on |
| Client ids with shots waiting for the owner | 239 | not shot again; owner looks |
| Client ids open otherwise | about 30 | client waves |
| Rows with C open and no runnable test | 450 | automated where text or JEI can prove it; else an owner look |

Not taken: Planned and Pinned rows, unbuilt parts of In Progress rows, rows with a plan key or no version (except
`engineering-recipes #6` and `performance-and-server #52`, owner, 2026-12-23), the P and T tiers.

## 2. Rulings (owner, 2026-12-23, before the first run)

| # | Item | Ruling |
|---|---|---|
| Q1 | SQ-MELT-P2, `performance-and-server #52` | Keep the melting as it is; the test's limits change: tick time does not rise, and melting is not slower than random ticks |
| Q2 | Wine and kegs beside one heat source in a cold place | Chilly places (25 and up) reach Warm too; cold and freezing places keep the pull as now |
| Q3 | Water in kegs, tanks and pipes | Stored water does nothing: it no longer cools rooms, players or kegs; lava and other hot or cold fluids still count |
| Q4 | Snow layers beside kegs (AL-41) | Layers count as cold (alcohol.md 10.13 stands); the AL-41 text is corrected |
| Q5 | `pillagers #11` | Archer, skirmisher and legioner join every pillager pool: large and large_tower pillager 4 + 1 + 1 + 1; camp_meta pillager 6 + 1 + 1 + 1; lone_camp pillager 9 + 2 + 2 + 2; boat pillager 2, archer 1, skirmisher 1; caravan + archer 1; vehicle + skirmisher 1 |
| Q6 | `engineering-recipes #6` | Version 1.4.0; build the Creative Compat mixin |
| Q7 | CSW-229 Felsic | 50, as built; writeup and test corrected |
| Q8 | `performance-and-server #8` | When a setting is shown to stop the crash, change it in the pack and report the frame rate cost |

## 3. Jars

Built, not installed at the start: `python3 tools/jarstamp.py pending` (9 jars of 3a6ba7a95 and d43b9944a).

## 4. Waves

| Wave | Content | State |
|---|---|---|
| 1 | Bug rows, known product FAILs, ruled changes, leftover batch faults | running |

## 7. Run notes

- 18:17 claimed RUNNER.md; inventory by scope.py; rulings Q1 to Q8.
- 18:19 qclean --old --apply (list in perf/runs/r1224/qclean_dry.txt): 30G free.
- 18:24 preflight `check_all --fast`: 87 run, 1 failed (tab_indent on `batches/r1201d/melt_p2_table.py`, an r1223 script; fixed with the wave's Python files).
- 18:24 old looks judged from their logs (24 server ids of earlier runs): PASS SQ-MDP-05, SQ-WG-01, CSW-226, CSW-229, SQ-EFB-09,
  SQ-FGD-12; rerun SQ-STRS-01, SQ-STRS-04 (measured before Distant Horizons' server LOD was turned off), SQ-TER-05 (needs a square with a
  village and an outpost), ROLL-25 (row corrected to stack 16); 15 stay owner looks: SQ-BBQ2-04, SQ-EF-02, SQ-EFB-03, SQ-EFB-04,
  SQ-EFB-10, SQ-IP-34, SQ-META31-04, BR-103, BR-104, CMP-55, FBB-39, LOOT-15, SQ-OV-02, UPW-02, SQ-NP-01. Owner passes of
  2026-12-23 written into the verdict files (CQ-BBQF-02, CQ-CTM-01, CQ-CUP-01, CQ-FCB-02, CQ-POT-01, CQ-STC-01, CQ-BUG-02).
- 18:29 tier write-back from old verdicts (no new run): 208 rows got S+. 83 rows whose `tests` held only ids had also been given an open
  C tier; 55 of those name only server ids and change nothing a client shows, so they are S+ and Complete; the other 28 keep C. 88 rows
  have nothing a server test could check, 55 still need a server test written (`perf/runs/r1224/part2.csv`), rows `p2_*.qb`.
- 18:31 pre-screen of the wave 1 rows that wait on no fix (20 ids, 18 steps, about 3.2 h): no likely fault; stale rows read against
  their docs, nothing they check changed. BF-FIX SQ-PTH-02: the section's prep set `[surface.passthrough]` in the Creative Compat
  config, the keys live in the Creative Atmosphere one -> prep points there.
- 18:40 client rows, world and gear group (173 TODO rows, `perf/runs/r1224/client_class_world.csv`): 58 covered by an existing row, 52
  provable on a server, 36 shot, 24 automatic, 2 not built, 1 play only. 43 client rows in `batches/r1224/client/world_*.qb`, 1 server
  row CSW-84a in `s_world.qb`; lint 0 errors, none run yet. CQ-BUG-04 is the Nether teleport crash: two launches with Distant Horizons
  kept, `fast_buffer_upload` true then false. CQ-PG-03 and CQ-PRT-01 edit the Compat config live and restore it: after a stopped run
  check `opaquePortals` = false and Nether fog `enabled` = true in the client copy.
- Docs that contradict each other, for the doc pass at the end of the run: portal mirror and fog numbers (plan_portal_changes.md against
  the shipped config); armor 36 or 40 (gear/tuning #20, gear-tuning #2); honey jump (gameplay/blockrunner #9, overruled 2026-11-29);
  follow-ups-2 #6 superseded; BR-67; CQ-PS15B-01 against BR-99; "lush" or "Rich" hanging pot (flower-pots #5); framed-and-decor #2
  against CQ-TT-06; wrong row tags of CQ-PG-01, -02, -04, CQ-PRT-04, CQ-WGE-07a in user_checks.md; gotchas.md on `press`.
- 18:48 Creative Atmosphere fixes built (2026-12-23 18:42 jar), diff reviewed by the runner: keg heat from 25 up (Q2), stored water gives
  off nothing (Q3), soul sprout over the drift, witch hats and Instant Damage, falling icicle, pits through cave biomes. Row faults
  corrected: CSW-22, -85, -93, -231 (shard), -237; SQ-MELT-P2 has the Q1 limits (the r1201d copy is superseded).
- FINDING (product, fixed): Armor Trims on a dedicated server. The r1223 client on a server logged `288 trim recipe(s), 0 template
  upgrade recipe(s)`, singleplayer logs 144 and 28. A dedicated server reads `<world>/serverconfig/armor_trims.toml`, which starts at the
  mod's defaults, so the netherite template rule (2026-10-05) and the eight trim materials (gear/tuning #18) never applied there. Now in
  `defaultconfigs/` and `configs_edited/server_config/`; no other config has this split. Tests SQ-ATC-05, CQ-ATC-05.
- Client rows: UI group 246 TODO rows (33 rows, `client/ui_*.qb`), food group 237 (43 client rows `client/food_*.qb`, 11 server rows
  `s_food.qb`); lint 0 errors, none run. The two Nether crash rows of the UI group merged into CQ-BUG-04. Rerun CQ-AL-02, CQ-AL-06 (FAIL
  in r1209ff), run CQ-PET-02 and CQ-RFX-04 (never run).
- FINDING (product, sent to the Creative Delight fixes): "Cesar Salad" shown, "Caesar Salad" documented (VD-40); CQ-MG-58.
- More docs to correct at the end: EF-15 83 or 88 providers; wthit_lines.md 2.11 and WL-37 (silk touch icon); CQ-LTP-03 tip count (213
  from 3 files now); txp.json names Power Grid -19; test ids used twice (NM-14, EF-02, -12, -20, -22, -23); recipes_cooking.md
  181-183 and dishes/meals #7 (Fish Tempura and Fries removed); RC-61 quiche; "Last 30 Meals" or 32; user_checks.md lines for removed
  content (copper cups, BBQ-13, -33, -38); CQ-VTD-06 and CQ-MG-51 expect old names.
- 18:49 Creative Devtools verbs built (18:47 jar): keg, rack, heat, multiblock, mbfill, hurts, setenergy, fishroll, schematic, pbot
  channel; no draft row left (`verbs_heat.qb`, `verbs_shock.qb`, `verbs_misc.qb`). SQ-ATM-01 still needs two boots with a jar swap by hand.
  The MV cap on lines over HV (R125) is Planned work of electrified-blocks #15 without a version, so it is out of this run.
- 18:52 perf session `r1224` open; drive r1224rep: SQ-KT-37 and SQ-CMP-77 on the installed jars (NOSWAP, only the Creative Devtools
  build on top) to reproduce kitchen #44 and engineering-recipes #6 before the retest. Expected here: both FAIL with the described fault.
- 19:02 Creative Delight fixes built (18:53 jar): knives in creative, Caesar Salad and plated sandwich names. Rows corrected without a
  product fault: SQ-RSP-21, EF-42, CQ-RPI-85, SQ-OV-02. gameplay/time #4 not reproduced (TI-31 PASS r1217b), close proposed.
- 19:02 part 2: 45 server rows in `p2_data`, `p2_blocks`, `p2_entities`, `p2_worldgen.qb`, lint 0 errors, none run; not testable on a
  server: CQ-RPI-75, VB-69, VB-72, SQ-META31-04. Likely findings to confirm: seven seeds without a milling recipe (SQ-CP-07),
  `#forge:needs_netherite_tool` empty, `minecraft:air` in curios ring and body tags.
- Questions for the hand-over: death message when the roots' Wither effect kills (drinks #23); density to judge SQ-WG30-C02 at; TN-08
  documents 64 shrapnel pieces, the shipped `maxNearby` is 32; Nether's Delight blast furnace in the Little Logistics recipes
  (recipes/engineering #1 says yes, recipes_engineering.md F1 says vanilla only).
- 19:19 r1224rep: SQ-KT-37 FAIL as expected on the installed jar (kitchen #44 reproduced: 1 knife back instead of 2 when the same knife stays
  in the hand; every other case and all 12 boards right). SQ-CMP-77 BATCH-FAULT: multiblock id is `arcfurnace`; the overlaps hit the second
  /reload four times without the crash, because the sync resets KubeJS's tag view just before IE reads it, so the crash needs the second
  tag load to start in that gap. About ten /reloads also filled the 6 GB heap (OutOfMemoryError). Row rewritten: `/cdevtest reloadrace`
  (new verb) forces that state for one sync; drive r1224rep2 on the installed Creative Compat jar.
- 19:21 built and frozen for wave 1 in `perf/runs/r1224/jars/` (nine own jars): adds McaVillagerSleepPoseMixin (mobs/tweaks #2: sleeping
  villagers lie still, the goal of briefs/mobs_tweaks.md; CQ-MT-39), the can and plated sandwich names of the pack scripts.
- 19:25 plans: wave 1 58 rows in 24 boots, wave 2 76 rows in 16 boots (`qbundle.py --props`, new: sections with the same server
  properties share a boot; 46 and 20 boots without it). SQ-EFB-16 runs alone (`s_efb16.qb`), it needs none of the 18 rows of boot 1.
- 19:33 r1224rep2: SQ-CMP-77 CRASH as expected on the installed jar (engineering-recipes #6 reproduced): `Empty array?` in the forced sync, then
  a NullPointerException in GeneratedListRecipe when the arc furnace reads the unfilled list, so delaying the calculation would crash too.
- 19:33 wave 1 drive r1224w1: 58 rows, 24 boots, frozen jars of `perf/runs/r1224/jars/` (NOSWAP, OVERRIDEJARS).
- 20:47 wave 1 after 14 of 24 steps: 26 PASS (four looks judged from the logs: SQ-MT-01, SQ-ROLL-11, SQ-SRM-19, SQ-SWP-01), 4 FAIL,
  all four batch faults, no product fault:
  - SQ-RSP-21: the "whilst fighting" death came as the bare key (a dedicated server has no text for it), without the bot's name; the
    pattern wanted the name. BF-FIX: the bare key alone counts.
  - CSW-85: 7 health lost over about 127 ticks (100 warped plus the ticks around the reads), the documented 1 a second.
    BF-FIX (after the drive, a later step reads the same file): rate from the game time of the reads.
  - CQ-SINK-07: the boot had `spawn-animals=false`, which discards every animal on its first tick. BF-FIX: section prep.
  - CSW-84a: the oven lights only over a heat source and went out. BF-FIX: hopper over magma under every block of the row.
- 20:55 FINDING (product): seven seeds have no milling recipe (farming/crops #39, SQ-CP-07). `compost_tags.js` copies the members of
  `#forge:seeds` before the Delightful, Vintage Delight and Fruits Delight tag scripts have added theirs. Fix after the drive.
- 20:57 doc pass finished (contradictions above corrected; left as questions: TN-08, the Nether's Delight blast furnace).
- 20:58 step 15 so far (`bundle_A3`), read while it runs:
  - FINDING (product) CSW-84: a running arc furnace gives no heat (n=0 with `running=true`). `[temperature.sources] machineHeat` names
    `immersiveengineering:arc_furnace` and `advanced_blast_furnace`, which are block ids; MachineHeat looks them up as block entity
    types (`arcfurnace_master`), finds none and skips them silently. Fix after the drive: block ids resolve too. The other machines,
    the lit cooking blocks and the vortex tube (hot side 643 K -> 100) read right. The row's own type pattern was wrong as well (BF-FIX).
  - SQ-ELB-39 BATCH-FAULT: `spawn-animals=false` removed the lead's cow; every hit amount before and after it is right.
  - SQ-OXD-18 BATCH-FAULT: the test verb pressed Play before the cannon had loaded the schematic, loading sets it to PAUSED / ready.
  - looks PASS: CSW-226, CSW-80, CSW-89, SQ-FP-03.
- 21:41 wave 1 after 18 of 24 steps, open rows read while it runs:
  - CSW-231 BATCH-FAULT: `spawn-animals=false` removed the froststalker that owns the ice shard; every other step of the row is right.
  - CSW-238: the y32 ledge has snow now (openSurface fix works), the y40 ledge has none in 24000 ticks. A column gets about 6 rolls, so
    chance alone is 0.3 %. Undecided: rerun with more ledges per height, in different chunks, and a temperature reading at each.
  - SQ-SB-09 HARNESS: all six shares are inside the limits, but the first pool gave 24 pillagers where the check asks for 100 -> more calls.
- 2026-12-24 00:02 wave 1 drive done, 24 of 24 steps: 58 rows, 45 PASS, 3 FAIL, 10 BATCH-FAULT.
  - FINDING (product) SQ-STRS-01 and -04: the r2000 pregen ends in 1:16:39 with a mean tick of 2.8 ms, but live heap goes 2597 -> 3463 MB,
    stays at 3455 MB after 5 idle minutes and is 2273 MB after a restart. The histograms show 336984 chunk sections (about 14000 chunks) still
    live, idle or not. Distant Horizons is not it any more: server generation and real-time updates are off in the server's config, and its
    LOD classes are gone from the histogram. SQ-STRS-01L (`strs_leak.qb`, new) samples the GC root paths after a radius 600 pregen.
  - SQ-EFB-16 BATCH-FAULT: with earth fill off other starts hold the drum tower chunks. New square at chunk 137 -171, where three chunks
    had every entry of their set canceled as too wet; runs with wave 2.
  - The STRS rows wrote their histograms over those of 2026-12-07 in `perf/runs/r1206pr/evidence/` (the numbers of that run are in its run
    doc); they now write into the run's own folder.
- 00:08 fixed and rebuilt after the drive: MachineHeat takes block ids too (temperature #91); `compost_tags.js` runs after the seed tag
  scripts (farming/crops #39); test verb `schematic play`. Creative Atmosphere, Creative Delight and Creative Devtools frozen again.
- 00:10 drive `r1224w1r`: 12 rows in 8 steps (the batch faults, CSW-84, SQ-CP-07, SQ-STRS-01L).
- 2026-12-24 00:49 `r1224w1r` steps 1 to 7: PASS SQ-CP-07 (every seed mills), CSW-84 (arc furnace beside the spot reads 90), CSW-85 (0.89 health
  a second), CSW-231, SQ-ELB-39, SQ-OXD-18, SQ-RSP-21, SQ-SB-09 (519 pillagers; archers 0.224, skirmishers 0.260, legioners 0.179 of 0.222).
  Again BATCH-FAULT: CQ-SINK-07 (the animal property was set for the wrong section), CSW-84a (the row's own magma warmed the bot past the two
  furnaces that are no full blocks: 65.0 for 45.5), CSW-238 (snow on 1 of 3 ledges at y40, 2 of 2 at y32: too few columns; two shafts
  with a full 3x3 floor now, counted every 6000 ticks). All three run with wave 2.
