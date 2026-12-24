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
- 2026-12-24 01:08 `r1224w2` started: 80 rows, 20 steps, jars of 2026-12-24 (Atmosphere, Delight, Devtools rebuilt after wave 1).
- 2026-12-24 01:17 pregen memory (`SQ-STRS-01L`, radius 600): live heap 2743 -> 2741 MB, but loaded chunks 529 -> 1152 and chunk holders
  2209 -> 2832, so about one chunk in ten stays registered. Radius 2000: 2597 -> 3463 MB, 2273 MB after a restart. `/cdevtest tickets` (new)
  lists the holders' tickets; `SQ-STRS-01M` runs it as the last step of `r1224w2`.
- 2026-12-24 01:19 `r1224w2` step 1, faults of the rows, fixed from the docs, rerun in `r1224w2r`. BF-FIX CSW-84a: the oven stands over
  magma, so it is compared with a stove over the same magma. BF-FIX VB-71: the click hit the dead ground between the rack's four slots.
  BF-FIX SQ-SB-10: the "boxed" line comes with the first spawn attempt, not at boot. BF-FIX SQ-CMP-78: other glasses sort between the two
  named ones. BF-FIX PH-16: the pepper line of the drops engine has a new text. BF-FIX RC-63: a shaped recipe lists its empty corner first.
  BF-FIX RC-76: Frostbitten Backport's ice ball cutting recipe is a new, wanted one. BF-FIX SQ-CDM-06: `fishing_net/coral` is an item tag;
  ocean treasure is 2 % a roll, 2000 rolls now. BF-FIX SQ-EDL-31: the dishes keep a warped fungus input of their own, so crimson is read.
- 2026-12-24 01:20 `SQ-RD-34` FAIL, a product bug: the 11 sky village chests hold no pale pepper seeds. `rusticdelight/loot.js` asks
  `global.has('skyvillages')`, but Sky Villages is no mod here (its data ships in `kubejs/data/skyvillages`), so the tables are skipped.
  Fix after the drive: drop the check. The ancient city tables and the cloud balloon are right (491 dark, 452 pale seeds in 2000 chests).
  Open question: share 0.03 is per roll, so about one ancient city chest in five has a seed; the ruling says very rare, 95th to 99th percentile.
- 2026-12-24 01:22 `r1224w2` step 1 done: 25 PASS, 1 FAIL (`SQ-RD-34`), 11 BATCH-FAULT. BF-FIX SQ-IP-25: the family file holds objects, so the
  filter removed nothing. BF-FIX SQ-IP-26: the bot stood outside the item blast (power 1 reaches 2 blocks) and the lava touched it; it now
  stands beside a fire, shrapnel off, health read every second.
- 2026-12-24 01:33 `r1224w2` step 2: 6 PASS, 2 BATCH-FAULT. BF-FIX SQ-CSW-248: `/elementstemp` leaves out block heat in the open by design; the row
  reads `/cdevtest heat`. BF-FIX EN-19: the depot half is right; Create runs a loose item through a fan once and it despawned after 5 minutes,
  so the row now drops the rough part in again (the loop of EN-20).
- 2026-12-24 02:13 `r1224w2` steps 3 to 7: PASS SQ-LO-42, SQ-LO-44, SQ-CR-03. BF-FIX CQ-SINK-07: the cows lost 5 on all ten layers and 7 on
  stone, which is the dust share of 65 % (`gameplay/blockrunner #21`), newer than the row and BR-92; both now say so. BF-FIX FS-01, SQ-LO-41, CSW-238: the
  server was still catching up when the commands ran; each waits for a reply first. BF-FIX SQ-LO-43: the report's list is called `structures`.
- 2026-12-24 02:30 `r1224w2` steps 8 to 12: PASS SQ-TN-13, SQ-CMP-80, LGM-25, SQ-FBB-18b, SQ-W2E-10. BF-FIX SQ-TN-14: at speed 1.4 the pieces
  fly their 30 blocks before the first read, now 0.4. BF-FIX SQ-TN-41: natural healing hid the hits and the item blast (power 2, reach 4)
  stood 5 blocks off; healing off, 2 blocks, and the blast is compared with itself at factor 1.0. SQ-IP-26 turns shrapnel off with
  `enabled false` (`maxNearby 0` is no cap).
- 2026-12-24 03:24 `r1224w2` steps 13 to 16: PASS SQ-RPI-112, CSW-107, SQ-META31-01. **FAIL ST-234 (product, `structures/terrain #7`):** a jungle
  cabin on a coast has 79 water blocks in the 8 layers over its box; `SeabedClearance` reads only the center and four corners. Fix after the
  drive: a grid of points over the box. SQ-DY-03 leaves the run: it tests the carry-over of dyeing.md 3.2, which is not built. BF-FIX SQ-OB-09:
  229 births, the count regex stopped at 199. SQ-CSW-249: a second hit past Divine's deflect. SQ-GR-53: the tag file goes in the server's
  `kubejs/data`, raw debris counts. SQ-EN-26: capture by id. SQ-EN-27: motors at 256 rpm, walls on lane C. SQ-WC-07: all seven summer crops
  read. ST-199: camps inside `meta/fortified_camps` count, no armorer. SQ-META31-09: own section with monsters on (`r1224/s_monument.qb`).
- 2026-12-24 05:21 `r1224w2` done (20 steps). PASS SQ-LO-46 (0 false negatives), SQ-STRS-01M (no ticket or loaded chunk stays). SQ-LO-45 FAIL as in
  phase 5: 20 of 286 searches stop at the 120 s limit with both folds off and one thread, which is not the shipped setting. SQ-EFB-16
  BATCH-FAULT for the third time, deferred. **Cause of the pregen memory growth (`performance-and-server #33`):** 3056 LevelChunk objects live
  against 529 loaded; the old object samples hold them through `Level.blockEntityTickers`, which vanilla stops clearing 300 ticks after the
  last player leaves. Product fixes built and frozen into the run's jars, not installed: `IdleLevelTickerCleanupMixin` (Creative Common),
  `SeabedClearance` reads a grid of points (Creative Worldgen, ST-234), pale pepper seeds in sky village chests (Creative Delight, SQ-RD-34).
- 2026-12-24 05:21 `r1224w2r` started: 31 rows, 17 steps.
- 2026-12-24 06:27 `r1224w2r` steps 1 to 14: PASS SQ-CMP-78, SQ-SB-10, VB-71, SQ-EN-26, SQ-LO-43, PH-16, SQ-CDM-06, SQ-EDL-31, **SQ-RD-34 (fixed)**,
  CSW-84a, SQ-IP-26, CQ-SINK-07, RC-63, RC-76, SQ-CSW-249, SQ-GR-53, SQ-OB-09, EN-19. **FAIL CSW-238 (product, `temperature #117`):** snow in a pit
  through a cave biome comes and goes (y40 floor 2, 0, 1, 3 of 9): `SeasonHooks.isRainingAtHook` answers "rain" for a biome without seasons, while
  the pack's rule drops snow there, so Immersive Weathering's rain melt takes the layers off again. The rest of the row is right (troughs, ledge
  y20, both caves, 18 entries). Fix after the drive. Test faults, fixed or to fix: SQ-EN-27, SQ-IP-25, FS-01, SQ-TN-14, SQ-TN-41, SQ-CSW-248.
- 2026-12-24 06:40 Owner: bug and test fixes from this run that need no decision go at the end of the current run list. Queue `r1224w2s`
  (`perf/runs/r1224/w2s_ids.txt`), started when `r1224w2r` ends and the product fixes are built:
  - Product: CSW-238 (`SeasonHooks.isRainingAtHook` says rain where the pack's rule drops snow), any product FAIL of steps 15 to 18.
  - Test: SQ-EN-27, SQ-IP-25, FS-01, SQ-TN-14, SQ-TN-41, SQ-CSW-248, SQ-LO-41 (rows fixed), SQ-EFB-16D (new: census reasons, to find why SQ-EFB-16's starts
    stay away with earth fill off), any batch fault of steps 15 to 18.
  - After them: SQ-STRS-01 and SQ-STRS-04 again when SQ-STRS-01M passes. Not queued, needs the owner: the questions kept for the hand-over.
- 2026-12-24 07:16 `r1224w2r` done (18 steps). PASS SQ-WC-07 (four of the seven summer crops on one island), SQ-META31-09 (69 guardians, all at the monument).
  **ST-234 was judged FAIL by mistake in `r1224w2`:** the water over that cabin is a flooded cave under a beach (glow lichen, none above y 61), not
  the sea; the grid change to `SeabedClearance` is taken back, no product change. **`performance-and-server #33`:** with
  `IdleLevelTickerCleanupMixin` the 2209 live LevelChunks equal the 2209 registered holders after a radius 1000 pregen (3056 before), live heap
  2732 -> 2831 MB; the row's limit was wrong and now compares these two. ST-199: the meta camp of the butcher starts 5 chunks off, radius widened.
- 2026-12-24 07:16 CSW-238 fixed: `isRainingAtHook` answers no rain where the pack's rule drops snow (`Precipitation.snowsHere`, Creative Atmosphere; built, not
  installed). `r1224w2s` started with the queue: 14 rows, 11 steps, SQ-STRS-01 and SQ-STRS-04 included.
- 2026-12-24 09:35 `r1224w2s` steps 1 to 9 judged. PASS: SQ-EN-27, SQ-CSW-248, SQ-IP-25, SQ-TN-14 (64 pieces, 16.3 to 27.5 blocks out; the flint sprite itself is a
  client look), SQ-TN-41, SQ-LO-41, CSW-238 (fix verified: 9 of 9 floor columns keep their snow after 24000 ticks), ST-199, ST-234 (a cabin in the open sea:
  1353 columns of sea, floor at y 48 to 55, at least 20 blocks of cover over its box; its water lies in caves at y 31 to 35).
  - FS-01 again a probe fault: Rhino keeps the first value of a `const` in a loop body, so every slot was counted as the first one (486 beef). Now `var`; rerun
    queued at the end.
  - Full pregen (SQ-STRS-01: 63001 chunks in 72 min 12 s, no crash, no OutOfMemoryError): live heap 2610 -> 3015 MB (r1224w1: 2597 -> 3463), 3007 after
    5 idle minutes, 2276 after the restart. Of the 405 MB left, 192 are long arrays and 80 structure templates (a cache by template). Distant Horizons
    keeps its LOD arrays in a pool of soft references (`PhantomArrayListPool`), freed only when memory runs short. SQ-STRS-01M (step 11) now runs with
    `-XX:SoftRefLRUPolicyMSPerMB=0` to tell that pool from a real leak; the two rows are judged after it.
- 2026-12-24 10:05 `r1224w2s` done (11 steps). SQ-STRS-01M ran with soft references dropped at every collection: live heap 2482 -> 2824 MB after radius 1000,
  2209 chunks for 2209 holders. **SQ-STRS-01 and SQ-STRS-04 PASS:** the heap left grows 342 MB over 16000 chunks and 405 over 63000, and in the full
  run the lowest heap after a collection is flat at 3.4 GB from 08:40 to 09:20 (JFR), so nothing is kept per chunk. SQ-EFB-16D: `slot_taken` 332, `veto` 32:
  with earth fill off the first entry of a slot is valid, misses its frequency roll, and that closes the slot. SQ-EFB-16 rewritten on four starts that
  r1224w1 (SQ-TER-05) logged as CANCELLED and that stand with earth fill off.
- 2026-12-24 10:22 `r1224w2t` done: FS-01 PASS (all five stacks kept, none oversized). SQ-EFB-16: all four starts stand; its last check was a batch fault: the bury
  adaptation packs 9 to 10 stone blocks under the dungeon's floor, and only under that plug come 3 to 4 blocks of cave, so `/cdevtest under` reads solid
  ground. Earth fill's "72 over air after beard" is right. The check now reads the saved blocks (`batches/r1224/hanging_floor.py`); rerun `r1224w2u`.
- 2026-12-24 10:23 Wave 2 written back (66 log lines, 11 rows Complete). check_all --fast --changed: 52 run; `guard_check` (the sky village seed rule had
  no guard mark) and `test_lines` (EN-10 line) FAILed and are fixed.
- 2026-12-24 10:26 `r1224w2u` done: SQ-EFB-16 PASS (four of four starts stand, 72 of 72 floor columns of the dungeon over cave air). Wave 2 closed.

## 8. Final verdicts

### 8.1 Server rows, waves 1 and 2

Last verdict of each id over `r1224w1`, `r1224w1r`, `r1224w2`, `r1224w2r`, `r1224w2s`, `r1224w2t`, `r1224w2u` (`batches/r1224/verdict_table.py`). SQ-LO-45 is a known limit of the baseline run
(20 of 286 searches stop at the 120 s batch timeout); SQ-DY-03 tests a part that is not built (`blocks/dyeing #1`).

| ID | Result | Drive | Title |
|---|---|---|---|
| SQ-DY-03 | BATCH-FAULT | r1224w2 | Dyeing a filled shulker box, sack, present and vending machine in the world keeps the contents; soap brings ea |
| SQ-LO-45 | HARNESS | r1224w2 | Folding off baseline: /cwglocate batch all writes a row per live structure, misses recorded, no row timed out |
| BR-28 | PASS | r1224w2 | Painted (D&D) asphalt is as fast as Immersive Petroleum asphalt: +0.05 on both, the same pace |
| CQ-RPI-85 | PASS | r1224w1 | /solrp diversity set with the unique-food gate closed (food-tuning #63) |
| CQ-SINK-07 | PASS | r1224w2r | fall damage on sand, ash and salt layers: the dust share of a fall on stone, the same at 4 and 8 layers |
| CSW-103 | PASS | r1224w2 | Villager job clothes: nitwits wear a flower crown about one time in four, fletchers, farmers and butchers thei |
| CSW-107 | PASS | r1224w2 | Undead clothes: Frostbitten and Parched wear them at the zombies' rates, cosmetics drop one time in four, with |
| CSW-22 | PASS | r1224w1 | Underground: lush caves 67.5, dripstone caves 32.5 (cave); under plains in spring y32 32.5, y-16 40, y-60 abou |
| CSW-226 | PASS | r1224w1 | Comfortable equipment pulls 7.5 toward 50 from both sides, never past it; full leather warms 22.5 in the cold  |
| CSW-228 | PASS | r1224w1 | Soul sprout: no Chilled; 10 points toward warm's middle over 15 s, never at once; a second sprout adds 10 and  |
| CSW-229 | PASS | r1224w1 | Felsic per piece in the freezing cold: a full set reads 50 like the other epic sets, one piece a quarter close |
| CSW-231 | PASS | r1224w1r | Projectiles move the body: snowball 3, ice ball and ice shard 6, a stray's arrow and icicle 6 toward 17.5, a P |
| CSW-237 | PASS | r1224w1 | Rain or snow is one answer: plains snow in Mid Winter day and night, rain in a Mid Spring night; a taiga snows |
| CSW-238 | PASS | r1224w2s | Pits and caves: in a 3x3 shaft snow falls to y16 and settles down to y32 in Mid Winter, rain to y16 in Mid Sum |
| CSW-240 | PASS | r1224w1 | Rare ice comes from worldgen in the ice caves, never from freezing water |
| CSW-53 | PASS | r1224w1 | Keg on the new scale: comfortable, warm beside a lit campfire, cold in a snowy biome; keg speed 75% to 125%; a |
| CSW-80 | PASS | r1224w1 | Spicy: 30 s of acid damage, half a heart per 3 s, through armor and a raised shield; fire does not hurt meanwh |
| CSW-84 | PASS | r1224w1r | Machine heat: running IE coke oven 75, blast furnace and alloy smelter 82.5, arc furnace 90, none of them idle |
| CSW-84a | PASS | r1224w2r | Lit cooking blocks of other mods warm the player like the Farmer's Delight stove; unlit they do not (temperatu |
| CSW-85 | PASS | r1224w1r | Soul fire: never sets burning, hurts as a hot floor ("discovered the floor was lava"); Fire Resistance stops i |
| CSW-89 | PASS | r1224w1 | Kegs and Vinery between two readings: a campfire lit after the start changes a keg's step and speed at the nex |
| CSW-93 | PASS | r1224w1 | Mob level effects: a zombie gets cold, freezing, hot and burning level effects; a creeper acts chilly at cold, |
| CSW-94 | PASS | r1224w1 | Mob acclimation and clothes: desert village villagers wear Wardrobe desert clothes, take no heat damage at noo |
| CSW-96 | PASS | r1224w1 | Witch hats: four hats, smithing to the master hats, armor, 10% and 25% less magic damage, one-off or ticking |
| CSW-98 | PASS | r1224w1 | Raider gear: every listed raider gets its dyed leather or robes at the first reading, in every biome |
| EF-42 | PASS | r1224w1 | Toxin from weak mobs: a puffed pufferfish, a lionfish and a rattlesnake give Toxin I 15 s, no Poison; a cave s |
| EN-19 | PASS | r1224w2r | Rose quartz sand blasting, one pass on a depot: 64 in, exactly 64 out, about 51 rough and 13 polished; left in |
| FS-01 | PASS | r1224w2t | Quark's sort keeps every item of a 2-tall fridge that holds an oversized stack (cooking/kitchen #7) |
| KT-18 | PASS | r1224w2 | Slime block in the mixer: a dough block and green dye in a heated basin |
| LGM-25 | PASS | r1224w2 | No largemeals jar in upstream/: the server starts, all 18 items and 3 feast blocks are there, a sheep still dr |
| PH-16 | PASS | r1224w2r | Clean boot log: no script error, missing dict key, broken texture source or failed mixin; the bell pepper tabl |
| POT-08 | PASS | r1224w1 | Botanist workbench: poppy, oak sapling, fern and lilac each go in and come back; a Botania flower is refused a |
| RC-15 | PASS | r1224w2 | Cornmeal: every crusher gives it, tortillas and cornbread batter need it (dishes/ingredients #1) |
| RC-55 | PASS | r1224w2 | Heatless vegetable soup, noodles, ratatouille and corn soup from cooked ingredients (dishes/meals #1) |
| RC-56 | PASS | r1224w2 | Per-meal changes: cooked inputs, tortilla wrap, egg dishes, fruit bowls (dishes/meals #2) |
| RC-60 | PASS | r1224w2 | Ten burgers: one shaped grid recipe and one assembly each, no shapeless one (dishes/meals #2) |
| RC-63 | PASS | r1224w2r | Assemblies for six meals; shepherd's pie takes a cheese wedge; three meals are shaped only (dishes/meals #3) |
| RC-66 | PASS | r1224w2 | Eight pot meals from cooked ingredients in the grid; squid ink pasta by heated mixing (dishes/meals #4) |
| RC-68 | PASS | r1224w2 | Dog food from cooked meat in the grid, from any raw meat in the pot (dishes/meals #8) |
| RC-69 | PASS | r1224w2 | Fish and Chips from any raw fish in cooking oil; the tempuras and PneumaticCraft's fries stay gone (dishes/mea |
| RC-75 | PASS | r1224w2 | Bone broth grid routes for six soups, heatless routes for seven pastas (dishes/ingredients #4) |
| RC-76 | PASS | r1224w2r | Ice cubes: 4 by hammer, 3 in the crusher; ice foods take ice or cubes (dishes/ingredients #5) |
| ROLL-25 | PASS | r1224w1 | Golden Roll 20 / 0.6 with Nourishment 2:00, slice 10 / 0.5; both eaten at full hunger; stack 16 |
| SQ-AL-21 | PASS | r1224w2 | Brewin' leftovers: compost values, BlockRunner wood tier of the heating cask and ice crate, Canned Kimchi |
| SQ-ATC-05 | PASS | r1224w1 | A new server world starts with the template rule on and the eight trim materials |
| SQ-ATM-81 | PASS | r1224w1 | One lit furnace beside a keg gives Warm in a chilly place (32.5), not in a cold one (17.5) |
| SQ-ATM-82 | PASS | r1224w1 | Water stored in a Create tank and a keg changes nothing: a sealed room reads the same, a keg beside the tank s |
| SQ-BRA-03 | PASS | r1224w1 | blockrunner_scan.py --audit |
| SQ-CDM-06 | PASS | r1224w2r | The five fishing net tables load and roll; the net tags are filled |
| SQ-CMP-77 | PASS | r1224w1 | /reload while KubeJS shows another one's empty tags: no "Empty array?" crash, arc furnace recycling still work |
| SQ-CMP-78 | PASS | r1224w2r | Curio slot tags: MCA's five rings are rings; glasses and eyepatches eyes, lollipop mouth, scarves necklace; /d |
| SQ-CMP-79 | PASS | r1224w2 | An elytra in the back curio slot stays there over a tag reload and a rejoin |
| SQ-CMP-80 | PASS | r1224w2 | A hat in the head curio slot goes to the corpse at death and is not left on the player |
| SQ-CP-07 | PASS | r1224w1r | Every seed of #forge:seeds and #c:seeds but corn and rice mills to bone meal |
| SQ-CR-03 | PASS | r1224w2 | Crops: a pineapple sapling plants on sand, coarse dirt and farmland, not on grass |
| SQ-CS-10 | PASS | r1224w2 | Quiver slot opens with a belt and gives its quiver back; aprons and the chiton are worn in the body slot and i |
| SQ-CSW-248 | PASS | r1224w2s | Machine heat: a running IE coke oven (75) and blast furnace (82.5) and lit cooking blocks (75) warm the air be |
| SQ-CSW-249 | PASS | r1224w2r | Robe and Divine armor: defense 1/3/2/1 and 2/6/5/2, no toughness; magic damage cut 15 % and 25 % per piece, mu |
| SQ-DA-01 | PASS | r1224w1 | a guardian drops 1 Guardian Shell per fillet roll, never a second from the modifier |
| SQ-DY-04 | PASS | r1224w2 | Dye on a written canvas sign colors the text: standing and wall, the sign and the words stay; glow ink works |
| SQ-EDL-31 | PASS | r1224w2r | The three End's Delight dishes take any cookable fungus |
| SQ-EFB-16 | PASS | r1224w2u | (switch off) Starts that earth fill cancels stand with it off, and the probe sees what it caught |
| SQ-EFB-16D | PASS | r1224w2s | Earth fill off: why the starts it cancels do not come back (census reasons on the watched square) |
| SQ-ELB-06 | PASS | r1224w1 | Random item use while shocked (useItemsWhenShocked): off by default; on, the log is stripped, nothing placed o |
| SQ-ELB-39 | PASS | r1224w1r | Line damage scales with the source: LV zap, MV and HV shock with full and with tenth-full sources; a slight sh |
| SQ-EN-26 | PASS | r1224w2r | Sawmill: oak planks with the plain blade give oak slabs and sawdust |
| SQ-EN-27 | PASS | r1224w2s | Dragon Breathing in the world: thick potion to dragon's breath, sideways head does nothing, 4 damage through a |
| SQ-EN-32 | PASS | r1224w2 | A powered IE sawmill follows its blade: plain -> slabs, stairs blade -> stairs, sign blade on a log -> the def |
| SQ-FBB-18b | PASS | r1224w2 | Standalone jar contents and default config: JSON recipes, no KubeJS scripts, ice caves on |
| SQ-FCB-11 | PASS | r1224w2 | Pack jam pot recipes: 4 fruit, 1 sugar, 1 lemon slice -> 1 jar; every jam and jelly pot recipe cooks 400 ticks |
| SQ-FCK-26 | PASS | r1224w2 | Ripe corn and Industrial Hemp slow a walker to 0.50 inside a dense field, 0.75 in a lone plant |
| SQ-FGD-12m | PASS | r1224w1 | mushroom fields: 300+ chunks; huge forms (inky or morel) about 1 in 11 chunks; singles at the surface; colonie |
| SQ-FGD-15c | PASS | r1224w1 | animal census with enough animals; summoned and egg mooshrooms all red |
| SQ-FP-01 | PASS | r1224w1 | Campfire comfort: Comfort near a lit campfire, gone after leaving; none by an unlit one; Regeneration when use |
| SQ-FP-03 | PASS | r1224w1 | Book Fishing: 5000 catches without luck and 5000 with Luck of the Sea III land on the book ladder |
| SQ-GR-53 | PASS | r1224w2r | Dragon and echo pickaxes mine every level: obsidian, ancient debris and a block of #forge:needs_netherite_tool |
| SQ-HH-1618 | PASS | r1224w2 | Hops Salad is a shapeless bowl salad: food type salad, 6 / 0.6 |
| SQ-HTD-47 | PASS | r1224w2 | Rotten Ham and Cooked Rotten Ham: rotten meat tag and food type hazard, out of the meat tags |
| SQ-IP-22 | PASS | r1224w2 | Item physics: a spawn egg (technical family) sinks in water and burns in fire and lava |
| SQ-IP-23 | PASS | r1224w2 | Item physics: fireproof iron survives a campfire, not lava; netherrack, diamond and netherite survive lava |
| SQ-IP-24 | PASS | r1224w2 | Item physics: an item in both floats and sinks sinks |
| SQ-IP-25 | PASS | r1224w2s | Item physics: dropping oak planks from the wood family on /reload makes them sink |
| SQ-IP-26 | PASS | r1224w2r | Item physics: burning TNT items hurt a player on Peaceful |
| SQ-IP-35 | PASS | r1224w1 | Potion burst: a splash potion of Swiftness in fire gives the bot beside it Speed; a lingering one leaves a clo |
| SQ-KT-37 | PASS | r1224w1 | Creative: a knife taken off a cutting board always comes back: plain, damaged, named and enchanted, also with  |
| SQ-LO-41 | PASS | r1224w2s | Explorer maps and LC map trades point at real structures with folding on |
| SQ-LO-42 | PASS | r1224w2 | Locate switches: logMissesAtLeast 0 logs every search, -1 none; nonBlockingLoads false still answers |
| SQ-LO-43 | PASS | r1224w2r | /cwglocate stop during a batch labels queued and running rows `stopped`, no CancellationException |
| SQ-LO-44 | PASS | r1224w2 | Non-blocking loads: a far, miss-heavy locate does not stall the server thread |
| SQ-LO-46 | PASS | r1224w2 | Census 128 with stages A + B: no false negatives, per-set shares, miss reasons |
| SQ-MBX-05 | PASS | r1224w1 | monster box mining tags |
| SQ-MELT-P2 | PASS | r1224w1 | Scheduled melt ticks against random ticks alone: tick time does not rise, melting is not slower |
| SQ-META31-01 | PASS | r1224w2 | metas take slots, replacements, no part errors |
| SQ-META31-09 | PASS | r1224w2r | struck monument: guardians in the monument only |
| SQ-MG-68 | PASS | r1224w2 | Prepared flesh block: registered under the pack's id, places and drops itself, 9 to 1 both ways, creosote and  |
| SQ-MS-01 | PASS | r1224w1 | Mob spawns: /dumpall full runs /dumpspawns |
| SQ-MT-01 | PASS | r1224w1 | config: [golems] and [boat_friction] written with their defaults; Quark Game Nerfs on with the ruled values; b |
| SQ-NE-07 | PASS | r1224w1 | Golden egg at chance 1: the goose skips its nest and places a Golden Egg block |
| SQ-NP-03 | PASS | r1224w1 | Nether portal: Flint and Terrasteel on a frame in the End (finding F2) |
| SQ-OB-09 | PASS | r1224w2r | No killer rabbit babies: 25 pairs bred four times, about 100 births |
| SQ-OM-01 | PASS | r1224w1 | Keg remainder buffer: a honey bottle leaves its glass bottle in the leftover slot |
| SQ-OXD-18 | PASS | r1224w1r | A schematic print keeps stage and wax: a Schematicannon prints waxed exposed pipes and weathered casing (OXD-1 |
| SQ-OXD-32 | PASS | r1224w2 | Aged lamp light: the 4 Create Deco cage lamps and the Design n' Decor copper light give clean light x 15, 12,  |
| SQ-PTH-02 | PASS | r1224w1 | cobweb tier: lone web -0.5, cube center -0.65, keeps moving, barbed wire hurts (razor wire added) |
| SQ-RD-34 | PASS | r1224w2r | Pepper seed loot: dark seeds in the two ancient city tables, pale seeds in the sky village and cloud balloon t |
| SQ-RE-48 | PASS | r1224w2 | Little Logistics' locomotive and tug take the blast furnace that Quark's recipes make; Nether's Delight's is a |
| SQ-RM-16 | PASS | r1224w2 | Every Create Deco item has a recipe but the two removed ones (Zinc Sheet, Netherite Nugget) |
| SQ-ROLL-11 | PASS | r1224w1 | golden roll +20, slice +10 hunger; edible at full hunger; control eat measures any hunger offset |
| SQ-RPI-112 | PASS | r1224w2 | Fleet-Footed holds a hidden Feather Feet, gone when Fleet-Footed ends |
| SQ-RSP-21 | PASS | r1224w1r | Wither Roots death: the plain message key, and the player-attacker key after a mob hit |
| SQ-SALT-09 | PASS | r1224w2 | BlockRunner tiers: rock salt blocks natural and rough, bales and the salt dust block soft, salt layers dust |
| SQ-SB-09 | PASS | r1224w1r | Archer, skirmisher and legioner spawn in pillager structures at their pool's share |
| SQ-SB-10 | PASS | r1224w2r | Spawn box pools: evokers in large, large_tower and camp_meta, illusioners in large and large_tower |
| SQ-SPF-51 | PASS | r1224w1 | Equipment moved in: wooden water bucket place and pick up, fletching recipes |
| SQ-SPFX-06 | PASS | r1224w1 | dict validators clean |
| SQ-SRM-19 | PASS | r1224w1 | Snow: Calendar's winter grass rule still slows grass spread with Snow! Real Magic in |
| SQ-STRS-01 | PASS | r1224w2s | Overworld pregen radius 2000 at 0 0: finishes, no crash, no OOM |
| SQ-STRS-01L | PASS | r1224w1r | After a radius 600 pregen and 2 idle minutes the chunk count is back near the boot's |
| SQ-STRS-01M | PASS | r1224w2s | What keeps chunks loaded after a pregen: tickets and chunk holders before, right after and 2 idle minutes afte |
| SQ-STRS-04 | PASS | r1224w2s | after the pregen: idle 5 min, save-all flush, restart reaches Done |
| SQ-SWP-01 | PASS | r1224w1 | swap lists: merge count, live in the world, swaps toml created |
| SQ-TER-05 | PASS | r1224w1 | beard footprint calibration (W1c, beardFootprint = true) |
| SQ-TN-13 | PASS | r1224w2 | Burst: TNT lit with flint and steel throws a level ring of iron-nugget pieces that stop at about 12 blocks |
| SQ-TN-14 | PASS | r1224w2s | Config: count 64, maxDistance 30, item flint gives a denser, longer flint burst; enabled false gives none |
| SQ-TN-41 | PASS | r1224w2s | Shrapnel against a raised iron shield; TNT item in a campfire |
| SQ-VB-64 | PASS | r1224w2 | Vinery decisions D4, D5, D7, D9, D12 as built: wine effects, balance numbers, Foundation bundled, no hanging s |
| SQ-VB-65 | PASS | r1224w2 | Picking ripe cherry leaves drops a rotten cherry about 15 times in 100 (D10) |
| SQ-VP-13 | PASS | r1224w1 | goose golden egg: a block on open ground, the item in a closed pen, a goose egg at chance 0 |
| SQ-W2E-10 | PASS | r1224w2 | Items in lava and fire: fireproof gear survives, a gold block and planks burn away |
| SQ-WC-06 | PASS | r1224w2 | Season Skylands wild crop tags: each season Skylands gets exactly its list of the ruling, no other crop names  |
| SQ-WC-07 | PASS | r1224w2r | Skylands summer islands: no cactus and no glow berry vines; the summer crops grow |
| ST-199 | PASS | r1224w2s | Sunk-start camps sit flush: no plinth, no gap, none cancelled for air it has not |
| ST-234 | PASS | r1224w2s | Jungle cabins under the sea keep 8 solid blocks to the seabed: no hole over the cabin |
| VB-10 | PASS | r1224w2 | Grapevine pot: 12 red grapes, a 13th refused; 4 stomps; 4 bottles of red juice, then empty |
| VB-68 | PASS | r1224w2 | Removed duplicate Vinery blocks and old wine racks are out of the registry; the kept ones are in (also VB-71,  |
| VB-70 | PASS | r1224w2 | Jungle grapes on the grapevine lattice: red and white seeds plant, grow and harvest; loot packs give bags |
| VB-71 | PASS | r1224w2r | Wine racks: the small oak and cherry racks take a red wine and refuse a juice bottle |
