<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-23b (r1224): 1.4.0 bugs and open S and C tiers

Owner request 2026-12-23: fix bugs and scratch test the 1.4.0 features ([plan_finish_off.md](../plan_finish_off.md)),
unattended, in waves of one run each (run, judge, fix, rerun, write back). Product bugs are fixed in this run (this
overrides run default 2), never while a drive is running.

## 0. Performance capture

Perf session `r1224`, JFR on.

Session `r1224` was closed 2026-12-24 16:40. Its report was stopped at 16:52 because the parse caches filled the disk; the boots parsed by then have a `report.md`, there is no
`summary.md`. The recordings are kept. To finish: `perf_session.sh report r1224` with about 25 GB free, or a few boots at a time with `qclean.py --old --apply` between them.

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
| Q2 | Wine and kegs beside one heat source in a cold place | Chilly places (25 and up) reach Warm too; cold and freezing places keep the pull as now (replaced 2026-12-24, section 8.4) |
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
- 2026-12-24 11:30 Wave 3, client main list `r1224c` done (6 launches, 27 batches, 137 rows): PASS 42, LOOK 51, FAIL 33, HARNESS 11. Triage of the 44: three
  product bugs, the rest batch faults (aims, screens closed without saving, renamed config files, search words, NBT the row did not give). Launched by
  `client_chunks.py`; summary by `batches/r1224/client_results.py`.
- 2026-12-24 11:36 Product fixes, all kubejs or our jars: (1) 15 item, block and page names did not show: a two-argument `e.add` in the lang event writes
  the `minecraft` namespace, so a mod's own name could win; now `e.add('<owning mod>', key, value)`. (2) Mixed Berry Smoothie: no effect and no effect
  lines, because `getTag()` reads nothing in a script; now `.nbt`. (3) Botania brews had no "When Applied:" lines: `BotaniaBrewEffects`. From the
  shots: (4) Vinery's grass slab was tinted by Quark's Greener Grass (added to its block list); (5) mason jars said "Placeable" twice; (6) the rabbit trap's Shift
  list had "Cat" twice.
- 2026-12-24 11:40 `r1224w3s`: SQ-SMO-12 FAILed only on Brightening, which the pack never applies (`[effects] removed`, EF-44): Shrinking and Night Vision land.
  Brightening is taken off the Mixed Berry and Blueberry Lemon smoothies, whose tooltips promised it.
- 2026-12-24 11:42 to 12:07 `r1224c/rerun` (33 rows): PASS 11, LOOK 17, FAIL 5, all five batch faults (WTHIT now logs "Initializing client plugin"; a coaster set
  with a drink but `size=0`; JEI's tooltip prefix is `#`, `$` is tags, in `fixes_compat.md` too; smoothie lines carry the pack's level number;
  a held use key that did not place the marker). Confirmed: names (CQ-MG-68, CQ-NM-06, CQ-POT-14), Botania brews (CQ-RPI-124).
- 2026-12-24 12:00 About 45 test ids of open C tiers had no runnable steps: two helper agents wrote `batches/r1224/client/rest_food.qb`, `rest_world.qb`,
  `rest_server.qb` and repaired six older rows. Their code reading found two more bugs, fixed: `build_deploy.py`'s apply scripts skipped the subfolders of
  `world_serverconfig/` (`ftbchunks/`, `solraspberrypie/ladder.json`), and JEI had a Tipped Arrows page for potions without an effect (PB-21).
- 2026-12-24 12:12 CQ-WE-39 shot on the seed 8675309 copy; CQ-VH-02 found no Visceral Heap there, rewritten without the biome. 12:15 UPW-02 shot.
- 2026-12-24 12:15 `r1224w3` started: 14 server rows, 6 steps.
- 2026-12-24 13:01 `r1224w3` done. PASS: SQ-SMO-12, SQ-OM-14, SQ-OM-17, SQ-OM-18, SQ-DM-01, SQ-DM-02, SQ-DY-02, SQ-META31-08. Batch faults, fixed and queued as
  `r1224w3r`: SQ-OM-10 (Glowing is capped at I), SQ-OM-11 (a second base tick is needed before `isUnderWater` is true), CQ-FSD-01 (one beetroot serving; the
  sword stands in a glow item frame), CQ-PWG-66 (24 V turns the motor at 2 RPM, a display board needs 30: now 120 V), CQ-SCAT-09 and -11 (signs end in
  "N items"; SCAT-09's fixed check passes on the saved world: order right, 421 of 421 signs).
- 2026-12-24 13:02 to 13:19 `r1224c/rerun2` (25 rows): most are LOOKs, CQ-TT-29 PASS, CQ-PJL-09, CQ-TP-18, CQ-SMO-09 and CQ-WL-01 faulted again on the test side.
  Fixed with six more found in the shots and queued as `rerun3` (`perf/runs/r1224/rerun3_client.txt`). `nodonor`: CQ-UPW-02 LOOK.
- 2026-12-24 13:19 `r1224c/rest` started: the rows of the two helper batches; then `norevive`, `dhA`, `dhB`, `rpcarry`.
- 2026-12-24 13:49 `r1224c/rest` done (31 rows): PASS 1, LOOK 26, FAIL 4; 13:54 `norevive` (ELB-43) FAIL. Two product bugs, fixed in kubejs: apple juice had
  no "Used to craft Apple Wine and Hard Cider" line since the Vinery port (MG-13), and Fish and Chips was spelled "Fish And Chips". Batch faults, fixed and
  queued: CQ-RPI-67 (the player starved: hunger given for 60 s), CSW-109 (fell from the platform the row before had cleared), CQ-PB-01 (no step could say "no
  JEI page": new `jei_none:` in the capture mod), ELB-43 (max health 2 does not lower the health before the first shock, and the shock pushes the player off).
- 2026-12-24 13:54 to 14:17 `dhA`, `dhB` (CQ-BUG-04, Distant Horizons kept): the client dies on the first trip into the Nether with ImmediatelyFast's
  `fast_buffer_upload` on and off, so the setting is not the cause and stays on. Both dumps show a 12-byte copy from address 0 under `nglDrawElements`: a quad with
  no index buffer bound. Fix: Compat's `DhBlitVertexStateMixin` (fixes_compat.md 2.35). 14:33 `dhC` with the fix: ten trips and back, no crash; the row's two last
  checks were batch faults (each chat line counted twice, old dumps counted) and it runs once more as `dhD`.
- 2026-12-24 14:00 Judge agent on the `rest` shots: 23 of 26 look right. Two display bugs fixed: the texts of JEI's Grape Stomping page ran out of the panel, and
  the Diet Log's Milestones cut "(permanent buff)" off. CQ-VH-02 (blocks behind each other) and CQ-RPI-41 (hover on an empty cell) rewritten. 14:20 `rpcarry` LOOK.
- 2026-12-24 14:35 to 15:10 `rerun3` (21 rows) and `norevive2`: CQ-SMO-09 PASS, most LOOK; batch faults fixed and queued as `rerun4`: CQ-PRT-01 (the log line's
  text), CQ-AL-06 (the coaster was visible, the hand not empty), CSW-109 (the G key), CQ-PB-01 (one JEI tab before the other), ELB-43 (max health). CQ-MT-39: four
  sleeping villagers, adults and babies, lie straight and still, so `mobs/tweaks #2` holds. Two product bugs: 11 of the pack's WTHIT plugins had no
  name in WTHIT's plugin list (CQ-WL-01), and a beer in JEI's keg recipe listed its effects twice (CQ-AL-02).
- 2026-12-24 15:12 to 15:25 `r1224w3r`: all six rows PASS (CQ-FSD-01, CQ-PWG-66, SQ-OM-10, SQ-OM-11, CQ-SCAT-09, CQ-SCAT-11).
- 2026-12-24 15:26 Both bugs fixed: the names are in the lang files of Atmosphere, Compat, Delight, Engineering and the Vinery member; the keg page replaces the
  effect lines Creative Engineering already adds (`BoozeItem.mergeFluidEffectLines`). Capture `press` has `"own": true` for a mapping that shares its
  key (Curios and Carry Cats both use G). 15:30 `rerun4`, `norevive3` and `dhD` started.
- 2026-12-24 15:47 `rerun4`, `norevive3`, `dhD` done: PASS CQ-WL-01, ELB-43, CQ-BUG-04 (ten Nether trips with Distant Horizons, no crash); LOOK CQ-PG-03, CQ-PRT-01, CQ-AL-02
  (the beer lists its effects once), CQ-AL-06, CQ-PB-01; FAIL CSW-109, test side: Curios ignores its key while the window has no focus. Capture `press` now marks
  the window active.
- 2026-12-24 15:55 `pairs` nopwg: CQ-PWG-69 crashed the client a tick after the join (`largecontent/mod-additions #90`): "Registry entry not present: powergrid:thermometer".
  Guards added at each Power Grid client hook that runs without one of its items; retest queued.
- 2026-12-24 16:07 `pairs` full: CQ-FX-28 LOOK, CQ-ATC-05 PASS; systemd-oomd killed the unit during CQ-TPF-34 (server and client together filled RAM and swap after its
  `/reload`). The row now has its probe in before the boot, a superflat world and smaller heaps (`pairs.sh tpf`).
- 2026-12-24 16:11 SQ-ATM-01 first try: the old jars look for their donor jars in `<name>_upstream/`; `batches/r1224/atm_oldsave.sh` links them now.
- 2026-12-24 16:18 The owner stopped client testing during the retest of CQ-PWG-69. Deferred, never judged after their fixes: CQ-PWG-69 (`pairs.sh nopwg`), CSW-109
  (`client_end.sh rerun5`), CQ-TPF-34 (`pairs.sh tpf`).
- 2026-12-24 16:36 `r1224atm`, server only: SQ-ATM-01A and SQ-ATM-01 PASS, two boots on one world (`batches/r1224/atm_oldsave.sh`). BF-FIX SQ-ATM-01A: the season
  was set in the same lagging tick as the clock and went back to the clock's -> the two set apart; rerun PASS.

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

### 8.1b Server rows, wave 3

{'PASS': 14} rows 14

| ID | Result | Drive | Title |
|---|---|---|---|
| CQ-FSD-01 | PASS | r1224w3r | Farmer's Structures donor: chests, cooking pots and item frames of the placed huts hold their items (largecont |
| CQ-PWG-66 | PASS | r1224w3r | A Power Grid electric motor turns Create's display board through a cogwheel; no power, no speed (largecontent/ |
| CQ-SCAT-09 | PASS | r1224w3r | Structure Catalog: categories in the rule file's order with gaps of 20, level signs at z -8 to -2, a sign two  |
| CQ-SCAT-11 | PASS | r1224w3r | Structure Catalog: Underwater columns stay dry after 5 minutes of ticks, a village fountain keeps its water |
| SQ-DM-01 | PASS | r1224w3 | dandelions mature on Rich Soil and Fertile Soil, not on grass |
| SQ-DM-02 | PASS | r1224w3 | richSoilTicks 0: a Rich Soil dandelion stays plain |
| SQ-DY-02 | PASS | r1224w3 | Soap on a written, dyed canvas sign: record what it wipes |
| SQ-META31-08 | PASS | r1224w3 | village sieges: ring and one-side camp |
| SQ-OM-10 | PASS | r1224w3r | Glowing raiders: a pillager added to a raid wave glows, no particles, no icon (ports/featureporting #3, FP-11) |
| SQ-OM-11 | PASS | r1224w3r | Bottled air: a glass bottle under water refills air, a lava bucket in the off hand evaporates the water bottle |
| SQ-OM-14 | PASS | r1224w3 | Glowing raiders off: a raider gets no Glowing (ports/featureporting #3, FP-11) |
| SQ-OM-17 | PASS | r1224w3 | Release payload: world_serverconfig holds the full set, each file equal to its source, and both README steps n |
| SQ-OM-18 | PASS | r1224w3 | An existing world takes the pack's server configs from the release payload (pack/release #6, DP-08) |
| SQ-SMO-12 | PASS | r1224w3 | Drinking a Mixed Berry Smoothie gives the effects stored by its craft (textures/sweets #8, SMO-05) |
| SQ-ATM-01A | PASS | r1224atm | the old jars: season, effects, entity data, items, a block and the config files saved |
| SQ-ATM-01 | PASS | r1224atm | the same world with Creative Atmosphere: everything carried over |

### 8.2 Client rows

Newest verdict of each id under `perf/runs/r1224c/` (`batches/r1224/client_table.py`): 173 rows: LOOK 100, PASS 61, HARNESS 9, FAIL 3

| ID | Result | Step | Title |
|---|---|---|---|
| CQ-RPS-02 | HARNESS | r1201d_rows_RPS_res | isolated client: names, Apple Pie book and potato recipe gone, book recipes work |
| CQ-RPS-09 | HARNESS | r1201d_rows_RPS_res | isolated client: default unlocks all slottable, vanilla icons (PR-RP-11, PR-RP-15) |
| CQ-RPS-14 | HARNESS | r1201d_rows_RPS_res | drop after diversity set keeps the lower slots; respec, drop and death remove aged-out foods (#24, #26) |
| CQ-RPS-15 | HARNESS | r1201d_rows_RPS_res | Food Dictionary Hardest sort; Diet Log width default 48 (#27, #28) |
| CQ-SINK-07 | FAIL | r1201d_rows_SINK_res | fall damage on sand, ash and salt layers: the dust share of a fall on stone, the same at 4 and 8 layers |
| CQ-WL-08 | FAIL | r1205_C2_wthit_res | Sheared grass and mycelium show the Sheared line (WL-34) |
| CQ-WL-10 | HARNESS | r1205_C2_wthit_res | Barrier hidden after /deop, back after /op without a relog (WL-42) |
| CSW-109 | FAIL | rerun4 | Curios panel: all slots in columns beside the inventory, slot names, no cosmetic head slot, a belt opens slots |
| SQ-OXD-15 | HARNESS | r1201d_rows_OXD_res | a client joined to the server sees staged pipes and casings and stays connected (OXD-12) |
| SQ-TP-17 | HARNESS | r1201d_rows_TP_res |  |
| SQ-TSY-01 | HARNESS | r1201d_rows_TSY_res |  |
| SQ-TSY-02 | HARNESS | r1201d_rows_TSY_res |  |
| CQ-ATC-05 | PASS | pairs | A client on a dedicated server sees the netherite upgrades with their template |
| CQ-BR-104 | PASS | r1224_client_world_play_res | Warm boots in deep snow: crouch sinks, a held jump climbs back at 0.1176 blocks per tick (blockrunner #28) |
| CQ-BREED-03 | PASS | rerun | JEI breeding pages for the animals Just Enough Breeding lacks (mobs/tweaks #14) |
| CQ-BUG-04 | PASS | dhD | Distant Horizons: ten teleports into the Nether and back do not crash the client (performance-and-server #8) |
| CQ-CP-08 | PASS | r1224_client_food_names_res | New cans are listed by name: Pears in Rock Sugar, Creamed Corn, Dough, Sweet Berry Pie Filling; serving counts |
| CQ-CSW-104 | PASS | r1224_client_world_jei_res | Robe and Divine armor tooltips: magic and undead cuts, full set lines (temperature #92) |
| CQ-CSW-236 | PASS | r1224_client_world_jei_res | Sun hats cool in the heat only; explorer hat and fez pull toward comfortable (temperature #79) |
| CQ-DA-01 | PASS | r1224_client_food_names_res | Renamed and new ingredients: the four Caviar names, Gelatin, Corn, tobacco bundles, Glowing Calamari Crate, Sl |
| CQ-DA-02 | PASS | r1224_client_food_tooltips_res | Fishing Net tooltip: blocks, drops by biome, ocean treasure |
| CQ-DY-15 | PASS | r1224_client_world_blocks_res | Dye and glow ink on a written canvas sign: text color changes, sign and text stay (blocks/framed-and-decor #4) |
| CQ-FF-20 | PASS | r1224_client_food_names_res | Renamed baked goods: Sponge Pie, Sweet Berry Pie, Coffee Pie, Pancake, Bread with Jam; the scone line and the  |
| CQ-FF-21 | PASS | r1224_client_food_tooltips_res | "Can be eaten when full" on always-edible foods, smoothies included, not on bread |
| CQ-FF-22 | PASS | r1224_client_food_recipes_res | Oven recipes: cookies, scones, donut, pies and gingerbread are on the Baking page; oven cookies have no furnac |
| CQ-FO-77 | PASS | r1224_client_food_tooltips_res | Whale Oil Lamp shows its oil; glycerol no longer reads as a sweetener |
| CQ-FX-07 | PASS | r1224_client_world_blocks_res | Creative pick block with a full hotbar: the displaced item survives on the server (items/storage-and-item-loss |
| CQ-GR-43 | PASS | r1224_client_world_jei_res | Armor trims: the eight materials and only standard armor on the JEI trimming page (gear/tuning #14, #18) |
| CQ-JC-10 | PASS | r1224_client_ui_jei_res | Boot log of the pack's JEI pages and of the launch fixes (creativesplit/regression #20, #21, jei/jei-ordering  |
| CQ-JO-05 | PASS | r1224_client_ui_jei_res | JEI order report: rods and backpacks in their own groups after the material families, End knives after overwor |
| CQ-KT-36 | PASS | r1224_client_food_names_res | 20 wood spice racks, tool racks and fruit baskets and no Cooking for Blockheads ones; 90 half cabinets with th |
| CQ-LCA-01 | PASS | rerun |  |
| CQ-LTP-18 | PASS | r1224_client_ui_jei_res | Loading tips, splash and Diet Log texts in the loaded files (ui/loadingtips #4, #5, ui/misc #7, ui/tooltips #1 |
| CQ-MB-12 | PASS | r1205_C2_mooblooms_res | Quark restock ignores the moobloom egg (MB-72) |
| CQ-MG-54 | PASS | r1224_client_world_jei_res | JEI: rope coil craft and back, cardboard washing chain, bone processing (blocks/new #18, textures/merges #8, w |
| CQ-MG-57 | PASS | r1224_client_food_names_res | Removed foods are gone from JEI: beignet, mhadjeb, tempura, kebab combos, nut butter and nut dough, VD stuffed |
| CQ-MG-58 | PASS | rerun | Merged items list one survivor: tentacles, kimchi, salts, cantaloupe, azalea flowers, Farmer's Respite coffee, |
| CQ-MG-59 | PASS | r1224_client_food_tooltips_res | The three Apple Ciders share the name and show their Absorption tier |
| CQ-MG-68 | PASS | rerun | Renamed and merged meals: Egg Fried Rice, Gnocchi, Veggie Noodles, Cheesy Fish Pasta, the two mashed potatoes, |
| CQ-NE-02 | PASS | r1224_client_food_names_res | Nests and egg crates are listed; the Froststone rename holds |
| CQ-NM-05 | PASS | rerun | No raw lang keys on any block, item, effect, enchantment, fluid or potion of the pack's own jars (creativespli |
| CQ-NM-06 | PASS | rerun | Renamed food, plants, cows and pipes: the JEI search finds the new name and the hover shows it (ui/names #5, # |
| CQ-NM-07 | PASS | r1224_client_ui_jei_res | Renamed blocks and items: Crow Nest, Spool of String, Pebble and Rocky Dirt, Painted Asphalt, Truffle Pie, Hog |
| CQ-NM-08 | PASS | rerun | New items of the 2026-10-25 food updates are listed in JEI under their names (largecontent/mod-additions #23,  |
| CQ-NM-09 | PASS | r1224_client_ui_jei_res | Mod name line of each jar in the JEI tooltip (creativebrewing/bundle #2, creativesplit/cdcb #7, creativesplit/ |
| CQ-NM-10 | PASS | r1224_client_ui_jei_res | Entity names: Inky Cap Cow, Morel Cow, thrown Cleaver and Pitchfork (ui/names #13, largecontent/mod-additions  |
| CQ-NM-11 | PASS | r1224_client_ui_jei_res | Removed items and effects are gone from JEI (creative-brewing #1, ui/effects #6, #7, largecontent/mod-addition |
| CQ-OV-04 | PASS | r1224_client_food_tooltips_res | Oven tooltips: the Cooking for Blockheads oven and the seven Fantasy Furniture ovens say what they cook |
| CQ-OXD-60 | PASS | r1224_client_world_jei_res | Waxed copper gear: no poisoning line, oxidized unwaxed gear warns (potions/effects #21) |
| CQ-PETS-12 | PASS | r1224_client_world_jei_res | Cat Whisker and Potion of Cat's Grace: names, brewing page, effect parts (mobs/tweaks #16) |
| CQ-PG-04 | PASS | r1224_client_world_jei_res | Portal Gun dyes: tooltip names both sides, JEI dye pages (gameplay/tnt-and-portal #16) |
| CQ-PJL-08 | PASS | r1224_client_food_names_res | Jam line names: ten mason jar jams, jam and jello blocks, Nut Milk Jar; the bottled jams are gone |
| CQ-POT-05 | PASS | rerun | "Pottable" on every plant a flower pot takes, none on pots and planter boxes (blocks/flower-pots #2) |
| CQ-POT-14 | PASS | rerun | Flower pot names, wall lines and the Rich Hanging Pot recipe (blocks/flower-pots #5, #6, #8) |
| CQ-PS15-04 | PASS | rerun | "Saltable" on ice, packed ice, snow and cryosol, none on blue ice and permafrost (tooling/scratch-1115-follow- |
| CQ-PS15-05 | PASS | r1224_client_world_jei_res | Campfire tooltips: what lights it (tooling/scratch-1115-follow-ups #22) |
| CQ-RC-02 | PASS | r1224_client_food_recipes_res | New fluids and machine routes in JEI: Egg Solution, Frosting, Chorus Juice, Apple Cider upgrades, powdered sug |
| CQ-RPI-123 | PASS | r1224_client_food_names_res | Potion names Fire Immunity and Poison Immunity on potion, splash, lingering and arrow; the old names are gone |
| CQ-RPI-124 | PASS | rerun | Compound effects name their parts under "When Applied:": Emptiness and Fleet-Footed |
| CQ-SALT2-03 | PASS | r1224_client_food_tooltips_res | Salt redesign names: Rock Salt line, licked stages, chiseled salt |
| CQ-SH-44 | PASS | r1224_client_world_jei_res | Shield tooltips: effects gained on block for echo, felsic and dragon, none for netherite (gear/shields #5) |
| CQ-SMO-09 | PASS | rerun3 | Mixed Berry Smoothie lists the effects stored by its craft; an empty mix reads "No effects" |
| CQ-SPF-03 | PASS | r1224_client_ui_jei_res | One JEI category of every split jar opens with at least one page (creativesplit/regression #14) |
| CQ-ST-01 | PASS | rest | Client world load: the structure-tuning and frequency lines, no error, the [worldgen] sections in the toml (ST |
| CQ-TP-15 | PASS | r1224_client_world_jei_res | Tempad: no raw lang key in any item name or tooltip (gameplay/tnt-and-portal #9) |
| CQ-TT-06 | PASS | r1224_client_world_jei_res | Copycat Framed Block pack: framed blocks keep their Framed Blocks names (blocks/framed-and-decor #2) |
| CQ-TT-28 | PASS | r1224_client_ui_jei_res | Tooltip lines: Rustic coffees, milk bottles, Fluix Knife, Ender's knife drops, Glycerol, Bellini Cocktail (ui/ |
| CQ-TT-29 | PASS | rerun2 | JEI searches tooltip text only behind the # prefix (ui/misc #3, FX-25) |
| CQ-VB-55 | PASS | r1224_client_food_tooltips_res | Wine and rack lines: Jellie Wine's four effects, bottle sizes, rack capacities |
| CQ-WGE-07a | PASS | r1224_client_world_play_res | Cool Rain's sounds follow the season: the hook is applied (seasons #2) |
| CQ-WL-01 | PASS | rerun4 | WTHIT plugins load and the plugin list reads their names (WL-01, WL-02) |
| ELB-43 | PASS | norevive3 | A player's own death on a live row, a pylon and by lightning: the chat line is one of the five pool texts, lig |
| SN-48 | PASS | rest | A hovered bowl still stacks with fresh bowls |

| Batch | Shots | Rows that wait for a look |
|---|---|---|
| full | [folder](../../test_captures/judgement/qrun_full_res/) | CQ-FX-28 |
| r1201d_rows_DCM | [folder](../../test_captures/judgement/qrun_r1201d_rows_DCM_res/) | CQ-DCM-01 |
| r1201d_rows_RP | [folder](../../test_captures/judgement/qrun_r1201d_rows_RP_res/) | CQ-RPI-94 |
| r1201d_rows_VH | [folder](../../test_captures/judgement/qrun_r1201d_rows_VH_res/) | CQ-VH-02 |
| r1205_C1_compat | [folder](../../test_captures/judgement/qrun_r1205_C1_compat_res/) | CQ-MG-51 |
| r1205_C1_crops | [folder](../../test_captures/judgement/qrun_r1205_C1_crops_res/) | CQ-CR-05, CQ-VS-10 |
| r1205_C1_gear | [folder](../../test_captures/judgement/qrun_r1205_C1_gear_res/) | CQ-PB-01 |
| r1205_C1_vinery | [folder](../../test_captures/judgement/qrun_r1205_C1_vinery_res/) | CQ-VB-43 |
| r1205_C1_world | [folder](../../test_captures/judgement/qrun_r1205_C1_world_res/) | CQ-EF-03 |
| r1205_C2_alcohol_client | [folder](../../test_captures/judgement/qrun_r1205_C2_alcohol_client_res/) | CQ-AL-02, CQ-AL-06 |
| r1205_C2_display | [folder](../../test_captures/judgement/qrun_r1205_C2_display_res/) | CQ-DDP-03 |
| r1215p_pets_client | [folder](../../test_captures/judgement/qrun_r1215p_pets_client_res/) | CQ-PET-02 |
| r1217_client | [folder](../../test_captures/judgement/qrun_r1217_client_res/) | TI-30 |
| r1221a_client | [folder](../../test_captures/judgement/qrun_r1221a_client_res/) | CQ-VH-30 |
| r1224_client_food_effects | [folder](../../test_captures/judgement/qrun_r1224_client_food_effects_res/) | CQ-RPI-125, CQ-RPI-126, CQ-SMO-10 |
| r1224_client_food_looks | [folder](../../test_captures/judgement/qrun_r1224_client_food_looks_res/) | CQ-BOT-04, CQ-CP-09, CQ-DDP-04, CQ-FAU-03, CQ-FF-23, CQ-FO-78, CQ-FO-79, CQ-KT-37, CQ-MG-61, CQ-PJL-09, CQ-PJL-10, CQ-PSF-02, CQ-RFX-40, CQ-STD-13, CQ-VB-56, CQ-VB-57, CQ-WL-43 |
| r1224_client_food_recipes | [folder](../../test_captures/judgement/qrun_r1224_client_food_recipes_res/) | CQ-BOT-03, CQ-DA-03, CQ-MG-60 |
| r1224_client_rest_food | [folder](../../test_captures/judgement/qrun_r1224_client_rest_food_res/) | AL-78, AL-79, BBQ-14, BBQ-32, CQ-BBQ2-01, CQ-FCK-01, CQ-FO-62, CQ-JT-07, CQ-RPI-41, CQ-RPI-67, CQ-RPI-76, CQ-VTDA-01, FO-30, FO-54, MJ-12, TT-17, WL-32, WL-33 |
| r1224_client_rest_world | [folder](../../test_captures/judgement/qrun_r1224_client_rest_world_res/) | CQ-EN-19, CQ-HOP-02, RFT-08 |
| r1224_client_ui_jei | [folder](../../test_captures/judgement/qrun_r1224_client_ui_jei_res/) | CQ-EF-07, CQ-JO-06, CQ-MG-56, CQ-VTD-07 |
| r1224_client_ui_looks | [folder](../../test_captures/judgement/qrun_r1224_client_ui_looks_res/) | CQ-CL-16, CQ-EF-08, CQ-ELB-46, CQ-EN-29, CQ-SHB-05, CQ-STD-03, CQ-TT-30, CQ-VD-02, CQ-WL-21, CQ-WL-22, SRM-44 |
| r1224_client_ui_own | [folder](../../test_captures/judgement/qrun_r1224_client_ui_own_res/) | UPW-02 |
| r1224_client_world_blocks | [folder](../../test_captures/judgement/qrun_r1224_client_world_blocks_res/) | CQ-CSW-103, CQ-CSW-106, CQ-FBB-16, CQ-FX-27, CQ-LOOT-10, CQ-MG-55, CQ-NS-02, CQ-PB-23, CQ-POT-15, CQ-SVA-01, CQ-TP-18 |
| r1224_client_world_jei | [folder](../../test_captures/judgement/qrun_r1224_client_world_jei_res/) | CQ-CSW-244, CQ-PRT-04 |
| r1224_client_world_own | [folder](../../test_captures/judgement/qrun_r1224_client_world_own_res/) | CQ-WE-39 |
| r1224_client_world_play | [folder](../../test_captures/judgement/qrun_r1224_client_world_play_res/) | CQ-BR-13, CQ-CSW-233, CQ-PG-02, CQ-PG-03, CQ-PRT-01, CQ-PRT-03, CQ-PS15B-05, CQ-PS15B-06, CQ-WL-36 |
| r1224_sleep_villagers | [folder](../../test_captures/judgement/qrun_r1224_sleep_villagers_res/) | CQ-MT-39 |

The HARNESS and FAIL rows: CQ-RPS-02, -09, -14, -15, SQ-OXD-15, SQ-TP-17, SQ-TSY-01, -02 and CQ-WL-10 need a server and a client together (`qrun.py pair`) and did not run; CQ-SINK-07
passed on the server; CQ-WL-08 is replaced by CQ-WL-36; CSW-109 waits for its retest. CQ-PWG-69 and CQ-TPF-34 have no verdict after their fixes (client testing
stopped 2026-12-24 16:18).

### 8.3 Open questions for the owner

| # | Row | Question | Answer (owner, 2026-12-24) |
|---|---|---|---|
| 1 | `food/drinks #23` | A death by the Wither from Wither Roots shows the plain wither message. Should it name the roots? | Plain message is fine |
| 2 | `structures/rates-and-groups #13` | At which structure density is SQ-WG30-C02 judged? | Density 4 |
| 3 | `gameplay/tnt-and-portal #1` | TN-08 documents 64 shrapnel pieces near a player, the shipped `maxNearby` is 32. Which one holds? | Ship maxNearby 64 |
| 4 | `recipes/engineering #1` | The row says a Little Logistics recipe uses the Nether's Delight blast furnace; none does. Add it or drop the claim? | Little Logistics engines require the blackstone blast furnace |
| 5 | temperature | Should the roof heat pull reach a mob that stands on soul sand or mud in the open? | Check open air from the head; mud notes added as rows |
| 6 | temperature | Should a falling icicle of Frostbitten Backport cool the body it hits? | No: only Immersive Weathering icicles are used; Frostbitten Backport gives textures and its built behavior |
| 7 | `gameplay/time #4` | The bed clock bug was not reproduced in two runs. Close the row? | Not closed: find the clock icon mod, client test of the clock during sleep |
| 8 | `creativedelight/members #14` | Pepper seeds drop in 0.03 of loot rolls; the ruling says very rare, 95th to 99th percentile. Is 0.03 right? | 0.01 |
| 9 | `potions/effects #9` | Plain foods with an effect (banana, Pond Water) and the fixed smoothies list no effects in their tooltip; EF-26 and EF-33 expect them. Should they? | List the effects; drop Pond Water |
| 10 | `interface #24` | With JEI open the effect list never shows two columns, because JEI asks for the compact list. Keep or change? | Two columns with JEI too |
| 11 | `cooking/kitchen #32` | The Copper Pot tooltip reads "Cooks some of what a Cooking Pot can, only fits 4 ingredients"; the ruling says "Small cooking pot, unable to cook larger meals". Which text? | Keep the current text |
| 12 | `ports/featureporting #3` | Bottled Air used with lava takes the older water bottle in the highest slot. Is that the order you want (FP-13)? | Take the bottle just filled |
| 13 | `food/drinks #17` | No pickling recipe returns a container, so RB-16 has nothing to test. Drop the test? | Keep RB-16: build container returns, inactive without real recipes |
| 14 | `interface #35` | Curios' open key and Carry Cats' drop key both default to G. The game gives the press to one mapping only, by its order Curios, so Carry Cats' key does nothing. Move it to a free key? | Carry Cats key unbound |
| 15 | `raspberry-pie-publish #25` | The Fleet-Footed share of the view change is applied before the game's own 1.5 limit, so 0.5 looks like 1.0 while sprint-jumping. Limit first? That also changes the shipped 0.25 look. | Keep as built |
| 16 | `gameplay/blockrunner #16` | Bamboo leaf piles are solid (their texture has no transparent pixels), oak piles have gaps. Fine, or another texture? | Keep bamboo solid |
| 17 | `dishes/ocean #8` | The Nourishment page shows one Oceanic bowl among 14 visible slots. Enough? | Enough; the list should scroll to show all |

Notes, no answer needed: the published 1.1.01 changelog names `$` as JEI's tooltip prefix, it is `#`; It Takes a Pillage illagers do not spawn in open daylight;
Steady's hover text says "Harmful".

### 8.4 Owner notes after the hand-over (2026-12-24)

Notes only, nothing built.

- **Melting** (`performance-and-server #52`, 1.4.0+): optimization still open. No constant chunk scanning; chunks without meltables are
  short-circuited. One initial scan finds worldgen meltables; the chunk's data is updated when water freezes or a player places a
  meltable; the change from winter to spring restarts the scan.
- **Cold kegs** (`alcohol/pack #2`): a chilly place needs 2 heat sources again to reach Warm (replaces Q2). Assumed: comfortable
  places keep one source, as before this run. The built Atmosphere jar still has the one-source rule.
- **Pillagers** (`pillagers #11`): check the distribution in a world before any more spawn notes.
- **Distant Horizons crash** (`performance-and-server #8`): on a teleport into the Nether, Distant Horizons swaps its render state and
  vanilla's next screen blit draws a quad with no index buffer bound. The graphics driver reads address 0 and the client dies
  natively: an `hs_err` file, no crash report. Creative Compat's `DhBlitVertexStateMixin` binds the buffer first
  ([fixes_compat.md](../fixes_compat.md) 2.35). Not covered by a test: the older End-entry and Immersive Portals crashes with the same
  stack.
- **Related crashes to check** (`pack/server #33` End entry, `gameplay/tnt-and-portal #38` Immersive Portals): same draw call as the
  Distant Horizons crash. Check both. The fix loads only with Distant Horizons present.

### 8.5 Owner looks, first pass (2026-12-24)

All 100 LOOK ids of 8.2. Notes and new work are in the TODO rows.

- **Pass:** CQ-FX-28, CQ-DCM-01, CQ-CR-05, CQ-VS-10, CQ-PB-01, CQ-VB-43, CQ-AL-02, CQ-PET-02, CQ-VH-30, CQ-RPI-125, CQ-RPI-126,
  CQ-SMO-10, CQ-CP-09, CQ-FF-23, CQ-FO-78, CQ-KT-37, CQ-PJL-10, CQ-PSF-02, CQ-RFX-40, CQ-STD-13,
  CQ-VB-56, CQ-VB-57, CQ-DA-03 (by the ruling
  to question 17 of 8.3), CQ-WL-43, AL-78, AL-79, BBQ-14, CQ-BBQ2-01 (placeholders),
  CQ-FCK-01, CQ-FO-62 (the JEI page; powder textures are textures/food #11),
  CQ-RPI-41, CQ-RPI-67, FO-30, MJ-12 (jar readout follow-up), WL-32
  (two WTHIT follow-ups), WL-33, CQ-EN-19, CQ-HOP-02, RFT-08, CQ-JO-06, CQ-VTD-07, CQ-ELB-46, CQ-EN-29,
  CQ-SHB-05 (value row colors and mod name to fix), CQ-STD-03,
  CQ-TT-30, CQ-VD-02, CQ-WL-21, CQ-WL-22,
  UPW-02, CQ-CSW-103, CQ-CSW-106, CQ-FX-27, CQ-FBB-16, CQ-MG-55,
  CQ-NS-02 (check every sheet variant later), CQ-PB-23,
  CQ-POT-15, CQ-SVA-01, CQ-PRT-04, CQ-BR-13, CQ-PG-02,
  CQ-PG-03, CQ-PRT-01 (fog follow-up),
  CQ-PRT-03 (advanced tests are owner run), CQ-PS15B-05 (solid bamboo piles are ok at all heights), CQ-WL-36.
- **Fail:** CQ-VH-02, CQ-AL-06, CQ-BOT-04, CQ-DDP-04, CQ-FAU-03, CQ-PJL-09 (corn pipe darkened; smoothie
  sprite shape and no variation), CQ-MG-60 (two chocolate cake slices), CQ-JT-07 (page colors and centering), CQ-EF-07
  (armor listed twice), CQ-EF-08 (hotbar dimmed; two columns
  with JEI not built yet, interface #24), CQ-MT-39 (only adults seen, no baby in the shots).
- **Open:** CQ-RPI-94, TI-30 and CQ-RPI-76 (judge in live play), CQ-WE-39 (left for a player check), CQ-EF-03 (no shot, check by hand), CQ-MG-51 (retake with tooltips hovered), CQ-MG-56
  (retake showing the smithing page), CQ-TP-18 (retake the worn Tempad from
  the side).
- **Notes, no plain verdict:** CQ-DDP-03, CQ-FO-79, CQ-MG-61, CQ-BOT-03 (Botany Pots output tooltips), BBQ-32 (new input layout), CQ-VTDA-01
  (organic mash page pinned), FO-54 (seasoning icon position), TT-17
  (bread crafting shapes), CQ-CL-16 (pause menu buttons), SRM-44 (snow seam), CQ-CSW-244 (text box scrollbar, trade-off order), CQ-CSW-233 (recolor Cold Sweat's drops instead), CQ-LOOT-10 (corpse slot hovers), CQ-PS15B-06 (darker copper dust color).
