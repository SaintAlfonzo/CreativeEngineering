<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-11b: r1211w2 (wave 2: block state cut, electrified, item physics, Creative Oxidation, Cold Sweat, reruns)

Owner request (2026-12-11, relayed by the orchestrator session "Orchestrating feature builds and scratch tests"):
scratch test everything built today, unattended. Wave 1 is [scratch_run_2026-12-11.md](scratch_run_2026-12-11.md).

## 0. Performance capture

`perf_session.sh start r1211w2` (collector pid 3768538) before the first boot.

## 1. Scope

In priority order (orchestrator brief):
1. Block state cut (Creative Common install held on these): PF-42 to PF-45, PF-120 to PF-124 ([perf.md](../perf.md)
   11.4; PF-41 and PF-120 are headless and already done).
2. Electrified: ELB-43, ELB-45, SQ-ELB-43.
3. Item physics 3: IP-64, IP-65.
4. Creative Oxidation: CQ-OXD-36, -44, -46 to -51, SQ-OXD-19, CQ-OXD-27 (door props retest).
5. Cold Sweat rows built today, FBB-05 rerun, crevasses in Terralith ice caves.
6. Reruns handed over by the scratch-fixes session.
7. Wave 1 leftovers: WE-37, CR-119.

## 2. Tools

Batches `tools/scratch_query/batches/r1211/` (new for w2: blockcut.qb). New tool
`tools/scratch_query/state_ranges_sum.py` (sums two block-state range files); `tools/block_census.py --pos` (prints the
hit positions).

## 3. Jars

Snapshot of the build jars taken 05:10 into `perf/runs/r1211w2/jars/` (build agents keep rebuilding; every server of
this run uses this snapshot, through `edit` swaps or `OVERRIDEJARS`):

| Jar | mods/ | snapshot |
|---|---|---|
| creativecommon | 1.3.0+031642f01.dirty-00551b.2612101917 | 1.3.0+f651956aa.dirty-e83722.2612110502 |
| creativeengineering | 2.0.0+a923ec06c.dirty-35c28e.2612100524 | 2.0.0+63a03835c.dirty-40f32f.2612110444 |
| creativeelements | 1.0.0+6d688dd09.dirty-d2b241.2612102341 | 1.0.0+f651956aa.dirty-400d61.2612110459 |
| creativecompat | 1.1.0+36adb3f77.dirty-eda05d.2612102251 | 1.1.0+f651956aa.2612110457 |
| creativeloot | 1.0.0+35b4cefd3.2612091901 | 1.0.0+ee3987739.dirty-5c5537.2612110253 |
| creativeworldgen | 1.0.0+35b4cefd3.dirty-dce27a.2612091954 | 1.0.0+bcf913d11.dirty-9bae80.2612110309 |
| creativecalendar | 1.0.0+35b4cefd3.2612091901 | 1.0.0+f651956aa.2612110457 |
| creativedevtools | 1.0.0+696b3d257.dirty-d201f1.2612110349 | 1.0.0+f651956aa.dirty-26a5d8.2612110500 |
| frostbittenbackport | installed | same as installed |

## 4. Order

1. Block cut server (`perf/runs/r1211w2/bc_res`): a pruned copy of `saves/Workspace` (level.dat, data without the
   Distant Horizons database, overworld region r.0.0 and r.0.-1 with entities and poi), boot 1 on the installed jars
   (old Creative Common), PF-43 swaps in the snapshot and restarts; PF-42, -44, -121 to -124 read boot 2.
2. Block cut client (PF-45, PF-122 JEI half) on that copy.
3. The other scopes in order.

## 7. Run notes

- 05:08 RUNNER.md claimed. check_all --fast: FAIL comment_dates, optional_ref_audit, tab_indent, test_rp_ladder (none
  is scratch tooling; for the hand-over).
- 05:18 block cut server booting (NOSWAP=1, installed jars, own pid 3778665, OUT scratchpad r1211w2/bc).

- 05:21 bc_res try 1 (`perf/runs/r1211w2/bc_res_try1`): batch faults only. Shell steps cannot use `$OUT` (unset
  outside `edit`); lines appended to `logs/latest.log` were overwritten by log4j's random-access appender; PF-42's
  `cdevtest reg` lists the cut ids as Forge placeholders (`GameData$BlockCallbacks$BlockDummyAir`), not real blocks;
  PF-121's `Couldn't load tag` matched a third-party tag (`mekanism:mekasuit_helmet` from Create Goggles) and its parse
  regex matched the Railways Biomes O' Plenty track recipes (22 lines on the old boot too); the cactus chest at
  54 0 -24 has no block entity in the source save. BF-FIX (row steps only): shell paths `..`, shell output sent as
  `say [qshell] ...` through `srv/in.fifo`, placeholder class excluded, the two rejects narrowed to rose ids, the
  cactus chest read by state only. 05:27 fresh copy, rerun (`bc_res`).
- 05:33 bc_res: PF-42, PF-121, PF-122 PASS. PF-44, PF-123 FAIL (product, `performance-and-server #45`): `[swaps] ...
  the survivor is not registered, left missing` for rose_drawer -> everycomp:af/vinery/cherry_drawer and rose_cabinet,
  rubberwood_cabinet -> everycomp:fd/vinery/cherry_cabinet (both survivors are one-state placeholders on the old and
  new jars, and cut rows in block_state_cut_list.csv); the cactus chest and the 50 cactus ladders keep their cut ids
  after a save (block_census). Every other swap as documented: rose chest -> Vinery cherry chest, dreamwood cabinet ->
  Quark ancient cabinet, bamboo drawer -> azalea drawer (its one stack kept), 16 dreamwood and livingwood ladders ->
  cherry ladders, all nine Handcrafted and rose items in the test chests to their survivors.
- 05:35 PF-43 and PF-124 counts on the Workspace copy are skewed by the save's registry snapshot (cut ids it names
  stay as one-state placeholders), so both were measured again on a fresh superflat world (`OUT/sc`, two boots, files
  `perf/runs/r1211w2/states_*_fresh.txt`): old 790,102 states and 15,474 blocks, new 762,293 and 14,963: **27,809 states
  and 511 blocks fewer**. Every Compat: 494 blocks and 27,487 states fewer; the old jars register only 497 of the 613
  cut ids (the 116 Domum Ornamentum cactus ids are not registered in the current pack at all); 3 stay as one-state
  placeholders (the three without a registered survivor). Rose: 16 rows and **769 states** gone, none left.
- 05:38 block cut server verdicts sent to the orchestrator. 05:39 capture client for PF-45 on the swapped copy
  (`--world-src`, snapshot jars by `--jar`).
- 05:41 first PF-45 client (pid 3859652) joined at 05:41:31 but the driver stayed in JOINING: the render thread was in
  JEI's tooltip indexing (jstack: `ItemLabels.onTooltip` under `ItemStackRenderer.getTooltip`) with no client tick for
  over 7 minutes, Distant Horizons generating on the integrated server ("Can't keep up" every 20 s), 4 GB heap. Stopped
  (own pid); relaunched with `--xmx 6G --drop 'DistantHorizons-*.jar'` (gotchas, r1206cs): served at 05:55.
- 05:57 PF-45 (pf45_res to pf45_res4): BF-FIX twice. `_rose\b` matched minecraft:wither_rose; JEI's `@` filter matches
  the mod NAME, so `@create_dd`, `@railways`, `@suppsquared`, `@immersive_weathering` found nothing even for kept
  items: now `@dreams`, `@steam`, `@squared`, `@weathering`, each with a kept-item control (smoked 13, track 88, sign
  40, shelf 19, bark 18). pf45_res4: LOOK, every JEI check passes: no Every Compat rose or river item, dreamwood and
  livingwood only their Handcrafted boards, no rose item from D&D, Steam 'n' Rails, Supplementaries, Supplementaries
  Squared or Immersive Weathering; the swapped cherry chest opens (ContainerScreen "Chest"). Shots for the owner:
  `test_captures/judgement/qrun_pf45_res4/`. Client stopped 06:00.
- 06:01 orchestrator: performance-and-server #45 fixed. Retest with creativecommon 1.3.0+1c0f741b2.dirty-66120a.2612110549
  (newer than the named 988d274bf build; it replaces the Common jar in `perf/runs/r1211w2/jars/` for the rest of the
  run, the old one is in `jars_superseded/`). PF-44 expectations follow perf.md 11.4 as fixed: rose drawer ->
  everycomp:af/quark/azalea_drawer, `[swaps] N dummied id(s) in the save handed back`. Rerun of the whole batch on a
  fresh copy (`bc_res2`).
- 06:07 bc_res2 (fixed Common): PF-42, -44, -121, -122, -123 PASS; PF-43, PF-124 BATCH-FAULT on a regex anchored right
  after `[qshell]` (the lines carry the expected values: PASS by text; regex fixed). `[swaps] 116 dummied id(s) in the
  save handed back to the swap lists`, no `survivor is not registered`, the census finds none of the 9 cut ids.
  Retest line sent to the orchestrator 06:09.
- 06:08 server drive r1211w2s (7 steps, `perf/runs/r1211w2/server_plan.json`; NOSWAP=1, COPYDEV=1, OVERRIDEJARS = the
  snapshot with the fixed Common). The drive refused while RUNNER.md said `Run: r1211w2`: it needs the drive's own run
  id first on the Run line (set to r1211w2s, then r1211w2sr).
- 06:35 r1211w2s done: CR-112 PASS (Hearth and Harvest sunflower seeds now fertile summer, dry after 2360c7e92, added
  by the orchestrator), WE-37 PASS (thunder no longer checked), SQ-ELB-45 PASS, IP-65 FAIL (569 unruled items, one WARN
  each; item-physics #26), CR-119 HARNESS again with 0 cane in the river and beach controls (tag holds river, beach,
  gravel beach, warm river): second run, new row wild-crops #19. Judge agent (scratch-judge) on s00 to s05:
  SQ-ELB-43 BATCH-FAULT (Death Knell randomizes vanilla fall messages; three mobs survived their shock) -> BF-FIX in
  r1210/elb.qb (negative lookahead for the vanilla deaths, health 4/1/1); SQ-CORN-09 (villagers picked up no corn, a
  regression against r1209ff and r1210pb) and SQ-NP-06 (1 x 2 frame lit with Terrasteel made no portal) judged
  product but unconfirmed: all three rerun in r1211w2sr.
- 06:42 r1211w2sr: SQ-CORN-09 PASS (the r1211w2s miss was a flake); SQ-NP-06 FAIL again (same: no portal in the
  Terrasteel-lit 1 x 2 frame; product, generators-and-tests #54); SQ-ELB-43 FAIL: the pylon cow now dies "was
  electrocuted", the vanilla deaths pass with the lookahead, but the IE wire zombie dies with IE's own "wasn't careful
  enough around live wiring" (product, electrified-blocks #11), and the "while fighting" cow d43k survived its shock
  again (killed by the row's cleanup, "fell out of the world"; second fault on that check: left for a rewrite).
- 06:45 perf session closed, report `perf/sessions/r1211w2/summary.md`. Wave 2 stopped here on the context budget;
  scopes 2 (client half), 3 to 7 (client and pair rows) go to wave 2b (section 9). RUNNER.md released.

## 9. Left for wave 2b

- Client capture launch (default capture world, `--xmx 6G`, snapshot jars by `--jar`): `perf/runs/r1211w2/client_list.txt`
  through `qclient_list.py` (CQ-OXD-46, -47, -48X, -51 in r1211/oxd_new.qb; the regenerated r1211/CQ-OXD-CAP.qb rows
  CQ-OXD-10 to -44, among them -27 for the #152 door props and -36; the scope 6 client reruns). CQ-ELB-45 (HV pylon
  tooltip and JEI info) has no row yet.
- SQ-OXD-19 (recipescan and JEI copper nuggets): no row yet.
- IP-64 (JEI for operators: single player with and without cheats, op/deop on a pair): no row yet.
- Pairs: CQ-CR-112 (r1211/client_pair.qb, after 2360c7e92), SQ-TSY-02 (r1201d/rows/TSY.qb), r1205/C3_pair.qb (6 rows).
- Scope 5, Cold Sweat: the plan_cold_sweat.md rows in Testing with a 2026-12-11 log entry (about 45 rows; list with
  `todo.py find "" --plan plan_cold_sweat.md`, filter the log), FBB-05 rerun (temperature #37), crevasses and ice
  crystals in Terralith ice caves (#43).
- CR-119 needs an owner or developer answer first (wild-crops #19: no wild cane anywhere).

## 8. Final verdicts

Latest verdict per id (history in the notes). Shots for the owner under `test_captures/judgement/`.

| ID | TODO row | Verdict | Run | Evidence |
|---|---|---|---|---|
| PF-42 | performance-and-server #42 | PASS | bc_res2 | `[block cuts] 613 Every Compat blocks listed as cut`; rose chest unknown, cherry chest and counter known; cut ids only as placeholders |
| PF-43 | performance-and-server #42 | PASS | bc_res2 (text) | Workspace copy: 613 Every Compat blocks and 27,606 of their states fewer, 27,928 states in all; fresh world (first jar): 27,809 |
| PF-44 | performance-and-server #42, #45 | PASS | bc_res2 | 116 dummied ids handed back; every census id swapped (cherry chests 2, cherry ladders 74, azalea drawer, ancient cabinet, azalea full drawer), filled slots kept, Handcrafted items swapped (first run FAIL: #45) |
| PF-121 | performance-and-server #44 | PASS | bc_res2 | four `[block cuts]` lines, tracks line once, `[removedWoods] 3 woods merged into oak`, `/reload` repeats both "left out" lines |
| PF-122 | performance-and-server #44 | PASS (server half) | bc_res | four rose ids unknown, smoked door and track known; smoked sliding door opens with its block entity; axed smoked log strips; mineable/axe intact |
| PF-123 | performance-and-server #44 | PASS | bc_res2 | oak planks, oak door, railways:track_oak, Supplementaries oak hanging sign, cherry counter, twisted shelf; no `survivor is not registered` (first run FAIL: #45) |
| PF-124 | performance-and-server #44 | PASS | bc_res2 (text) | rose rows 16 -> 0, 769 states |
| PF-45 | performance-and-server #42, #44 | LOOK | pf45_res4 | JEI checks pass (no cut item but Handcrafted boards; no rose item in five mods, controls found); chest opens; shots `test_captures/judgement/qrun_pf45_res4/` |
| SQ-ELB-45 | electrified-blocks #16 | PASS | r1211w2s | LV and MV take rubber on four faces; HV stays uninsulated, rubber stays in hand |
| SQ-ELB-43 | electrified-blocks #11 | FAIL | r1211w2sr | IE wire death reads IE's own message; row and pylon read the pool; vanilla deaths vanilla; "while fighting" check unproven (row fault) |
| IP-65 | item-physics #26 | FAIL | r1211w2s | `[itemphysic-unruled] 569 unruled items`, one WARN each |
| CR-112 | crops #69 | PASS | r1211w2s | 13 checks; sunflower seeds fertile summer, dry |
| WE-37 | seasons #4 | PASS | r1211w2s | 14 checks |
| CR-119 | wild-crops #18, #19 | INCONCLUSIVE | r1211w2s | 0 cane in the controls again (river, beach) |
| SQ-CORN-09 | generators-and-tests #54 | PASS | r1211w2sr | first try (r1211w2s) no corn picked up: flake |
| SQ-NP-06 | generators-and-tests #54 | FAIL | r1211w2sr | Terrasteel-lit 1 x 2 frame holds no portal (twice) |

## 10. Run r1211w2b (wave 2b)

Runner: wave 2b scratch subagent of the orchestrator session. Scope (orchestrator brief): what section 9 lists, cold
sweat first (server rows first), then the client capture launch, the rows still to write, the pairs; added 07:10 by the
orchestrator: retests after the fix agent (IP-65 81496cad0, SQ-ELB-43 a886d8f80, SQ-NP-06 6db3e6071) and the CR-119
probe (`wild-crops #19`, 5623aa1fb). Perf session `r1211w2b` (collector pid 8378).

### 10.1 Rows written this run

- `tools/scratch_query/batches/r1211/csw_new.qb`: 33 Cold Sweat and Frostbitten Backport server rows (CSW-64 to
  CSW-100, FBB-15 to -17, SQ-FBB-15b; CSW-84, CSW-89 `@draft`: fixtures and keg reads unknown).
- `tools/scratch_query/batches/r1211/csw_client.qb`: 19 capture rows (CSW-71, -72, -74, -75, -79, -90, -91, FBB-07b,
  client halves CQ-CSW-66, -76, -77, -80, -85, -88, -89, -96, -97, -99, CQ-FBB-15).
- `tools/scratch_query/batches/r1211/w2b_rows.qb`: CQ-ELB-45, SQ-OXD-19, IP-64 (own no-cheats launch), CQ-IP-64
  (pair), SQ-CR-119P (does `place feature minecraft:patch_sugar_cane` place cane on a sand bank at all; the live
  dump of minecraft:river's vegetal_decoration has no verb, not run).
- Row writer notes: the r1206cs csw.qb rows that set `temperature.climate seasonless` no longer move the superflat
  (plains is temperate since temperature #39 / #60, with a -3 region offset from y48): CSW-11, -17, -19 to -21, -40,
  -42, -47 need a rewrite before their next run.

### 10.2 Jars

Snapshot 07:14 in `perf/runs/r1211w2b/jars/` (taken under orch_gradle.lock; servers get it through
`NOSWAP=1 COPYDEV=1 OVERRIDEJARS`):

| Jar | snapshot |
|---|---|
| backportedPowerGrid | 0.6.2-ce-19.2-20+f41e9914f.2612110711 |
| creativebrewing | 1.0.0+8e3161713.dirty-0ccba9.2612110508 |
| creativecalendar | 1.0.0+86f49136f.2612110709 |
| creativecommon | 1.3.0+f41e9914f.dirty-e83722.2612110712 (has a886d8f80, f979fe992) |
| creativecompat | 1.1.0+f41e9914f.2612110711 |
| creativedevtools | 1.0.0+f651956aa.dirty-26a5d8.2612110500 |
| creativeelements | 1.0.0+86f49136f.dirty-809849.2612110710 (has 81496cad0) |
| creativeengineering | 2.0.0+63a03835c.dirty-40f32f.2612110444 |
| creativeloot | 1.0.0+8e3161713.2612110506 |
| creativemagic | 1.0.0+64c2898e4.dirty-699e0e.2612110652 (NP-06 source edited 06:52, built 06:54) |
| creativeworldgen | 1.0.0+f41e9914f.dirty-11ad6b.2612110712 |
| frostbittenbackport | 1.0.0+0a935169b.2612110650 |

### 10.3 Run notes

- 07:00 RUNNER.md claimed. check_all --fast: FAIL comment_dates (incl. tools/scratch_query/elbq_probe.js:5),
  optional_ref_audit, tab_indent, test_rp_ladder: the same four as wave 2, none blocks a run. qclean --old freed
  6.3 GB (13.7 -> 20.0 GB free).
- 07:15 server drive r1211w2bs started (`perf/runs/r1211w2b/server_plan.json`, 53 rows, 18 steps: the four retests,
  SQ-CR-119P, SQ-OXD-19, csw_new.qb, the r1206cs rows of rows logged 2026-12-11: CSW-13, -36, -39, -46, -56 to -59,
  -61, -62, FBB-05, FBB-13 (with the Terralith ice cave crystal check, temperature #43), SRM-12, -26, -36, CWG-12, -13).
  CSW-37 is `@draft` in csw.qb (left out). qprescreen: 1 likely (FBB-13 forceload in zztest:ice_caves, a false hit).
- 07:33 steps 1 to 5: CSW-13 LOOK; CSW-39 FAIL on the old row's Fire Resistance check (stale: temperature #90 dropped
  Felsic Fire Resistance; row rewrite, not product); FBB-05 FAIL again (temperature #37): the skeleton in the powder
  snow pit stays minecraft:skeleton at 20/20 health while the zombie beside it froze to 18.2 (no freeze on the
  skeleton at all); SRM-12 PASS; SQ-NP-06 PASS (Creative Magic 1.0.0+64c2898e4.dirty-699e0e, generators-and-tests #54).
- 08:05 judge (scratch-judge) on s00 to s06, 24 rows: PASS 11 (CSW-13, SRM-12, SQ-NP-06, SQ-ELB-43, CSW-100, -64,
  -65, -73, -81, -85, -95), FAIL 9 (FBB-05, CSW-67, -68, -69, -78, -86, -87, -88, -93), BATCH-FAULT 4 (CSW-39 stale
  Fire Resistance check, CSW-80 `#spicy` capture took chili powder, CSW-83 wetness count, CSW-92 snow golem died
  before its read). BF-FIX in csw_new.qb (CSW-80, -83, -92) and r1206cs/csw.qb (CSW-39); CSW-78 count and CSW-88 regex
  tightened (still FAIL). Rerun list `perf/runs/r1211w2b/rerun.txt`.
- 08:05 steps 8 to 11: IP-65 FAIL, much narrower: `[itemphysic-unruled] 6 unruled items (568 purged ids skipped)`:
  the four new Creative Elements witch hats, frostbittenbackport:parched_spawn_egg, buzzier_bees:buttercup (new items
  without a rule; item-physics #26). SQ-OXD-19 FAIL on one check: `[jeiRemove] everythingcopper:copper_nugget -> 2
  recipe(s)`: biomancy:digesting/nutrient_paste_from_digesting_poor_food and solraspberrypie:diet_log list it as an
  input (`uses ... alone=0 shared=2`, a shared tag ingredient); every other check passes (IE nugget n=0, Create's
  9 <-> 1, veridium). SQ-CR-119P PASS: `place feature minecraft:patch_sugar_cane` puts cane on a sand bank and a
  hand-set cane survives 200 random ticks, so wild-crops #19 is on the biome modifier side, not cane survival.
  csw_new section 2: FBB-16, FBB-17, CSW-76 PASS; CSW-66, -96, -97 FAIL and CSW-70, -77, FBB-15 LOOK (to judge).
- 08:55 steps 12 to 16: CSW-62 PASS; CSW-61 FAIL (no ice in the open basin; first run since temperature #84 moved
  freezing to water random ticks: to judge); CSW-56, -57 FAIL on `minecraft:slowness` checks (stale since
  temperature #78 replaced the slowness steps with level effects: to judge); CSW-59 FAIL (slime count); CSW-36, -46,
  -58 LOOK; CWG-12 LOOK, CWG-13 HARNESS (shell exit on the shallow support check). FBB-13 (Terralith ice caves,
  temperature #43): thin ice 2321, 399 beside water (crevasses place); ice crystals 0 again (FAIL; Frostbitten
  Backport 1.0.0+0a935169b, before agent 13's creative-split #8 ice cave port); `natspawn` timed out at 300 s.
- 09:10 judge (scratch-judge) on s07 to s17, 29 rows: PASS 11 (CSW-70, -76, -77, FBB-15, -16, -17, SQ-CR-119P, CSW-36,
  -46, -58, -62, CSW-94, -98), FAIL product: CSW-66 (coldsweat_loot.js:16 swapDrop leather -> hide has no condition,
  creativeLoot skips it: sword hoglins still drop leather), CSW-97 (`/give` of sharp_icicle stays sharp_icicle;
  ItemMerges has no give or pickup hook), IP-65 (6 new unruled items), SQ-OXD-19 (EC nugget in two catalog recipes),
  CSW-61 (0 ice, cause unproven), CWG-12, CWG-13 (biomes #23 drift rates, walls, permafrost; known), FBB-13 (0 ice
  crystals, temperature #43), SRM-36 (path mean 0, melt wait too short); BATCH-FAULT fixed: CSW-96, -56, -57, -59,
  SQ-FBB-15b; OWNER SRM-26 (landing size not read); INCONCLUSIVE CSW-82 (pads 1 to 2 layers after 6000 ticks).
  FBB-13 natspawn `calls=60000` was over the verb cap 50000 (fixed to 50000; not rerun: the chunky pregen is long).
- 09:16 rerun drive r1211w2bsr: 16 rows (CSW-39, -56, -57, -59, -61, -66, -78, -80, -83, -88, -92, -96, -97, SQ-FBB-15b,
  SQ-OXD-19, SRM-36), same snapshot.
- 10:10 judge (scratch-judge) on r1211w2bsr, 16 rows: PASS CSW-39, -57, -59, -80, -83, -92; FAIL product CSW-66
  (sword hoglins drop leather:7, no hide), CSW-78 (no level effect right after `gamemode survival`; back by 35 s;
  suspect TempEffects.onGameMode order), CSW-97 (`/give` sharp_icicle stays; also its `pbot attack` target finds no
  golem: row fault), SQ-FBB-15b (no Parched in 20000 desert natspawn calls with the bot in place; parched_desert.json
  weight 50), SQ-OXD-19 (EC nugget shared=2; veridium checks a row rewrite), SRM-36 (dirt path pile mean 0.00, melt
  16.47 after 26000 ticks); BATCH-FAULT second faults left per rule 11: CSW-56 (raiders keep full health; first
  reading may re-dress them in leather), CSW-88 (hand-set skin -20.0d is pack 30, use -32.5d), CSW-96 (hats work,
  0/10/25 % cuts; about 0.3 regen breaks the exact regexes); CSW-61 BATCH-FAULT fixed (open basin at 11.1 is correctly
  unfrozen below the surface ice; @target -> frozen_peaks), queued in `perf/runs/r1211w2b/rerun2.txt`.
- 10:12 capture client served (pid 374117, world r1211w2bcap, --xmx 6G, DistantHorizons dropped, every snapshot jar by
  --jar); qclient_list on `perf/runs/r1211w2b/client_list.txt` (17 lines).
- 11:10 client list done (17 lines, 103 rows, `perf/runs/r1211w2b/client/`); JFR dump `client/client1.jfr`. Judge
  (scratch-judge): PASS CQ-CSW-88, CQ-CSW-89, CQ-RPI-100; FAIL product CQ-CSW-99 (tooltips read "Potion of
  Freezing" / "Freezing (0:45)", the writeup says Frost: no rename found in lang or KubeJS; temperature #86);
  BATCH-FAULT fixed and queued: CSW-71 (`slot_item` value), CSW-75 (`[+5.6 ...]` sign), CQ-CSW-76 (tooltip line
  prefix); BATCH-FAULT not simple: CQ-CSW-66 (JEI uses screen of the hidden hide timed out), CQ-CSW-96, -97 (captured
  tooltips show an `[AttributeComponent]` placeholder, no armor or damage line), CQ-POT-11 (aim ray over the pot);
  old r1205 eat rows (CQ-FO-66, CQ-FDI-06, CQ-CN-01, CQ-CP-06, CQ-RPI-101) BATCH-FAULT: 15-tick hunger drain leaves
  the bar at 20 after a big meal (the fix is the RP.qb line 222 drain); FAIL not diagnosed: CQ-HH-101, -105, -106,
  -204, -206, -304, -601, CQ-CSN-01, FF-16, PL-10, CQ-KT-32, CQ-JC-06, CQ-ROLL-12, CQ-FO-70 (lead: fixed coordinates
  reused in the void capture world). Owner LOOKs (shots in each RES dir's `shots/`): CQ-ELB-45; CSW-72, -74, -79,
  -90, -91, CQ-CSW-77, -80, -85, FBB-07b, CQ-FBB-15, CQ-CSW-66; CQ-OXD-46, -47, -48X, -51; CQ-OXD-10 to -44 (33 rows);
  CQ-CR-07, CQ-CORN-02, CQ-ROLL-13, CQ-RPI-07, CQ-CDFL-01, CQ-RPI-102.
- 11:15 IP-64 on its own client (world copied unpatched from r1211w2bsr s01, cheats off; pid 411609, JFR
  `client/client_ip64.jfr`): FAIL. Survival without cheats: command block, barrier, creative motor, debug all hidden,
  spawn eggs 225 listed (right). Creative as a non-operator: creative motor and yuushya/powergrid debug appear, but no
  minecraft:command_block, barrier or debug_stick. After Open to LAN with Allow Cheats ON (operator) in survival:
  command_block still n=0 (writeup: they appear and stay). Row fault: loot crate regex wants ftbquests:lootcrate,
  the listed id is ftbquests:loot_crate_opener. `perf/runs/r1211w2b/client_ip64/`.
- 11:25 pair server prepped (`perf/runs/r1211w2b/pair`, group B, snapshot jars); pairs in sequence: CQ-CR-112,
  SQ-TSY-02, r1205/C3_pair.qb (all rows), CQ-IP-64.
- 11:44 pairs done (`perf/runs/r1211w2b/pair_res_*`): CQ-CR-112 PASS (19 checks, after 2360c7e92, crops #69);
  SQ-TSY-02 LOOK (the `applied` line before JEI's reload, text in the client log); r1205/C3_pair.qb ran while the
  machine swapped about 9 GB (orchestrator resource watch 11:38): CQ-VB-54 PASS; CQ-WL-20, CQ-BR-12, CQ-SRM-04,
  CQ-STL-07, CQ-FX-06 FAIL with "moved too quickly" kicks and missed targets, not judged (likely lag; rerun at
  `CE_PAIR_XMX=5G` once memory allows); CQ-IP-64 FAIL: deop hides command block, barrier, creative motor, debug
  (right); op in creative shows create:creative_motor and yuushya/powergrid debug, never minecraft:command_block,
  barrier or debug_stick (same as IP-64; jei-coverage #39).
- 11:44 CSW-61 rerun drive r1211w2bsr2 (frozen peaks target).
- 11:51 CSW-61 rerun BATCH-FAULT again (frozen peaks basin at y119 inside the mountain: `cave`, World 67.5); left
  per rule 11.
- 11:55 client rerun (`perf/runs/r1211w2b/client_rerun/`, --xmx 5G): CSW-71, CSW-75, CQ-CSW-76 now LOOK (owner shots).
- 12:00 perf session r1211w2b closed, report `perf/sessions/r1211w2b/`. New gotchas: natspawn cap and bot range, pair
  client heap, tooltip placeholders, no-cheats world for operator rows. RUNNER.md released.

### 10.4 Verdicts (latest per id)

| Result | IDs |
|---|---|
| PASS | SQ-ELB-43, SQ-NP-06, SQ-CR-119P, CQ-CR-112, CSW-13, -36, -39, -46, -57, -58, -59, -62, -64, -65, -70, -73, -76, -77, -80, -81, -83, -85, -92, -94, -95, -98, -100, FBB-15, -16, -17, SRM-12, CQ-CSW-88, -89, CQ-VB-54, CQ-RPI-100 |
| FAIL product | IP-65 (6 unruled), SQ-OXD-19 (EC nugget in 2 catalog recipes), IP-64, CQ-IP-64 (op never sees vanilla operator items), FBB-05 (skeleton never freezes), FBB-13 (0 ice crystals), CSW-66 (hoglin swapDrop skipped), CSW-67 (no Warmth or Frigidness shift), CSW-68 (powder snow drift x1.56), CSW-69 (prismarine), CSW-78 (level effect after gamemode survival), CSW-86, -87 (unsure: blended values), CSW-93 (zombie at freezing), CSW-97 (`/give` sharp icicle), SQ-FBB-15b (no Parched spawns), CWG-12, CWG-13 (biomes #23), SRM-36, CQ-CSW-99 (Frost rename) |
| BATCH-FAULT (second fault, rewrite) | CSW-56, -61, -88, -96, CQ-CSW-66, -96, -97, CQ-POT-11, r1205 eat rows (CQ-FO-66, CQ-FDI-06, CQ-CN-01, CQ-CP-06, CQ-RPI-101) |
| FAIL not diagnosed (old client rows) | CQ-HH-101, -105, -106, -204, -206, -304, -601, CQ-CSN-01, FF-16, PL-10, CQ-KT-32, CQ-JC-06, CQ-ROLL-12, CQ-FO-70; C3_pair under swap: CQ-WL-20, CQ-BR-12, CQ-SRM-04, CQ-STL-07, CQ-FX-06 |
| OWNER / LOOK | SRM-26, SQ-TSY-02, CQ-ELB-45, CSW-71, -72, -74, -75, -79, -90, -91, CQ-CSW-76, -77, -80, -85, FBB-07b, CQ-FBB-15, CQ-OXD-10 to -44, -46, -47, -48X, -51, CQ-CR-07, CQ-CORN-02, CQ-ROLL-13, CQ-RPI-07, CQ-CDFL-01, CQ-RPI-102 |
| INCONCLUSIVE | CSW-82 |
| Not run | CSW-84, CSW-89 server (`@draft`), CSW-37 (`@draft`); FBB-13 natspawn rerun (long pregen); skipped by brief: none left |

Owner shots: `test_captures/judgement/qrun_r1211_csw_client_res/`, `qrun_r1211_w2b_rows_res/`,
`qrun_r1211_oxd_new_res/`, `qrun_r1211_CQ-OXD-CAP_res/`.

## 11. Run r1211w3a (wave 3a)

Runner: wave 3a scratch subagent of the orchestrator session. Scope (orchestrator brief): non-cold-sweat reruns that
need no new build, while fix agents C and D build: (a) the rewritten eat rows CQ-FO-66, CQ-FDI-06, CQ-CN-01, CQ-CP-06,
CQ-RPI-101, CQ-POT-11 (`tools/scratch_query/batches/r1211/w3_rerun_list.md`); (b) r1205/C3_pair.qb CQ-WL-20,
CQ-BR-12, CQ-SRM-04, CQ-STL-07, CQ-FX-06 at `CE_PAIR_XMX=5G`, DistantHorizons dropped (CQ-VB-54 PASS, skipped);
(c) the 14 old client rows of section 10.4 "FAIL not diagnosed": rerun and diagnose. Not taken: Cold Sweat, IP, JEI,
oxidation, sugar cane rows (wave 3b). Short targeted run: no perf session. Jars: the wave 2b snapshot
`perf/runs/r1211w2b/jars/` (section 10.2), clients by `--jar`, pair server by `OVERRIDEJARS`. Results
`perf/runs/r1211w3a/`.

### 11.1 Run notes

- 12:09 RUNNER.md claimed. qclean --old freed 6.4 GB (8.6 -> 15.0 GB free). A `run_captures.py serve --help` started a
  client by mistake (pid 512580, no snapshot jars); killed at once, before any row.
- 12:10 scratch-judge on the 14 old client rows' r1211w2b logs (before the rerun): 12 batch faults fixed in HH.qb,
  CNS.qb, client_tail.qb, C2_kitchen.qb, C2_jei.qb, C2_roll.qb, C2_food.qb (aim at a block center overshoots thin
  blocks: potted poppy, coaster, lattice; eye y 102.6 puts the feet inside the platform; creative player picks up the
  drop beside it; `held` on a slot left by an earlier row; SolidBucket places by use on a block; `player_pos` expects
  carry a prefix the line lacks; bare `tipped_arrow` has no JEI page; "canned medley" matched the bell pepper medley).
  CQ-HH-204 (jug gone from the hand after filling) and CQ-HH-601 (no `farmersdelight` creative tab) unclear: an
  inventory read was added to HH-204.
- 12:25 check_all --fast: 5 failed (the known wave-2 set; none blocks a run). Capture client served 12:28 (pid 594454,
  world r1211w3acap, --xmx 6G, DistantHorizons dropped, every snapshot jar by --jar); qclient_list on
  `perf/runs/r1211w3a/client_list.txt` (10 lines, 20 rows).
- 12:35 CLIENT CRASH in CQ-FDI-06 (line 1): the row turned survival with no floor under the player (void capture
  world), the player died of fall damage at 12:31:37 ("hit the ground too hard"), the later eats read "nothing eaten"
  and the Food Dictionary screen threw the Spice of Life `UIElement.render` NPE on the removed player (the
  generators-and-tests #58 dead-player state). Evidence `perf/runs/r1211w3a/crash1/`. CQ-FO-70 LOOK (checks pass,
  owner shots), CQ-FO-66 FAIL (3 of 6 eats "nothing eaten").
- BF-FIX CQ-FDI-06: fall death -> own stone floor, `fallDamage false`, creative before the book, fly off after
  survival (RP.qb CQ-RPI-07 pattern). BF-FIX CQ-CN-01 (same cause, before its run): own floor. BF-FIX CQ-FO-66: a
  40-tick drain after a canned beef serving (saturation up to 20) left the bar full every second eat -> 105-tick
  drain in the loop.
- 12:41 capture client relaunched (pid 625594, world r1211w3acap2); qclient_list on `client_list2.txt` (FO-66,
  FDI-06 and lines 2 to 10).
- 12:48 client list done (19 rows, `perf/runs/r1211w3a/client2/`; client stopped 12:49, log `client2/client_latest.log`).
  Judge (scratch-judge): CQ-FO-66 PASS (6 eats, 2 crushed cans); LOOK owner with every check passed: CQ-CN-01,
  CQ-CP-06, CQ-RPI-101, PL-10, CQ-POT-11, CQ-HH-105, CQ-CSN-01, CQ-KT-32, CQ-ROLL-12, CQ-FO-70 (12:35 launch).
  FAIL product (suspected): FF-16 (sneak + use with sweet potato pancakes on the stone floor places nothing, state
  reads air; the same keys place in CQ-HH-101; placeable_catalog.md "DD: sneak + right click the top of a block"),
  CQ-HH-204 (the jug filled on a water source is gone: `use item` SUCCESS, then `data get entity @s Inventory` -> `[]`,
  tooltip Air; `JugBlockItem.use`). BATCH-FAULT second fault, left per rule 11: CQ-HH-101, -206 (taken item not in the
  inventory after the sneak take: unproven, may share HH-204's cause), CQ-HH-106 (look from z 0 misses the pie: reach),
  CQ-HH-304 (ray at z 4.03 passes the lattice), CQ-JC-06 (`jei_recipes:` takes no NBT: ResourceLocationException; same
  dead form in C1_gear.qb 162, 164 and C2_potions.qb 54; needs a driver change or a plain id), CQ-HH-601 (no creative
  tab labelled `farmersdelight`; the driver prints no tab list, so the merged label is unknown), CQ-FDI-06 (doc
  conflict: the book is "Diet Log" since raspberry_pie.md, pumpkin pie is not edible, max health 24 is the Raspberry
  Pie ladder while food_dictionary.md FDI-03 says 10 hearts).
- 12:52 pair server prepped (`perf/runs/r1211w3a/pair`, group B, snapshot jars, DistantHorizons dropped);
  `CE_PAIR_XMX=5G qrun.py pair` on C3_pair.qb CQ-WL-20, CQ-BR-12, CQ-SRM-04, CQ-STL-07, CQ-FX-06 (lint E dead-id
  on CQ-BR-12's `@code` path only).
- 13:03 pairs done (`perf/runs/r1211w3a/pair_res_c3/`): all 5 FAIL; memory fine at the start, swap peaked near 8 GB, the
  pair server ran up to 279 ticks behind. Judge (scratch-judge): all 5 BATCH-FAULT, fixed in C3_pair.qb: CQ-WL-20
  (keg target read before the lagging server ran the tp: waitlog on the teleport), CQ-BR-12 (both double slab uses hit
  the same half: hit points per half; `@@code` path moved to Creative Elements; honey "no modifier" unproven, read
  under lag), CQ-SRM-04 (the "moved too quickly" lines follow the setup tp, not the walk: reject only small deltas),
  CQ-STL-07 (`player_pos ` prefix), CQ-FX-06 (`target ` prefix).
- 13:07 pair rerun (`pair_res_c3r`), same server folder, `CE_PAIR_XMX=5G`.
- 13:16 pair rerun done (`pair_res_c3r`; server kept up: one "Can't keep up" line): CQ-FX-06 PASS; CQ-STL-07 PASS
  (text: y 102 through the wait, 101 after the hit); CQ-WL-20 LOOK (owner shots); CQ-BR-12 FAIL product (suspected):
  honey camo reads "has no modifier" again on a calm server (concrete +0.04, wool -0.012, piston -0.035 right;
  BR-15 says -0.055; blockrunner #37), and the sprint reject caught the setup tp's "moved too quickly 26.0" (the
  SRM-04 small-delta reject not applied to this row: rewrite); CQ-SRM-04 INCONCLUSIVE: the client never steps onto the
  5-layer snow strip (stops at x 71065.7, y 101), so the snowy poppy is not reached (mod-integration #16).
- 13:20 TODO write-back (generators-and-tests #57, #64, food-tuning #32, mod-integration #16, placeable-food #3; new
  hearth-and-harvest #19, blockrunner #37). All own JVMs down; RUNNER.md released.

### 11.2 Verdicts (latest per id)

| Result | IDs |
|---|---|
| PASS | CQ-FO-66, CQ-FX-06, CQ-STL-07 |
| LOOK owner (every check passed) | CQ-CN-01, CQ-CP-06, CQ-RPI-101, CQ-POT-11, CQ-FO-70, PL-10, CQ-HH-105, CQ-CSN-01, CQ-KT-32, CQ-ROLL-12, CQ-WL-20 |
| FAIL product (suspected) | FF-16 (pancakes place nothing; placeable-food #3), CQ-HH-204 (filled jug vanishes; hearth-and-harvest #19), CQ-BR-12 (honey camo no modifier; blockrunner #37) |
| BATCH-FAULT (second fault, rewrite) | CQ-HH-101, -106, -206, -304, -601, CQ-JC-06, CQ-FDI-06 (doc conflict) |
| INCONCLUSIVE | CQ-SRM-04 |

Owner shots: `test_captures/judgement/qrun_r1205_C1_gear_res/`, `qrun_r1205_C2_misc_client_res/`,
`qrun_r1208_client_tail_res/`, `qrun_r1205_C2_pots_res/`, `qrun_r1205_C2_food_res/`, `qrun_rows_HH_res/`,
`qrun_rows_CNS_res/`, `qrun_r1205_C2_kitchen_res/`, `qrun_r1205_C2_roll_res/`, `qrun_pair_res_c3r/`.

## 12. Run r1211w3b (wave 3b)

Runner: wave 3b scratch subagent of the orchestrator session. Scope (orchestrator brief): retests of fix agent C
(410025a66: CSW-66, -67, -68, -69, -78, -93, -97, SQ-FBB-15b, SRM-36, FBB-05, CQ-CSW-99; CSW-67 and FBB-05 read
diagnostics) and fix agent D (IP-65, IP-64, CQ-IP-64, SQ-OXD-19 on a fresh boot, CR-119 with the `[wild-crops]` live
feature lines), then the w3 rerun list rows wave 3a did not take (CSW-56, -61, -88, -96, plains climate rows CSW-11,
-17, -19, -20, -21, -40, -42, -47, -04, -27; CQ-CSW-66, -96, -97), and FBB-13 crystals on the newest Frostbitten
Backport jar. Short targeted run: no perf session.

### 12.1 Batches and plan

- Server plan `perf/runs/r1211w3b/server_plan.json` (qrerun.py, 28 rows, 12 sections); client lists
  `perf/runs/r1211w3b/client_list.txt` (csw_client.qb), `client_ip64.txt` (own no-cheats launch); CQ-IP-64 as a pair.
- BF-FIX IP-64: the loot crate search lists `ftbquests:loot_crate_opener` (r1211w2b); expect `ftbquests:loot_?crate`.
- qprescreen: 2 likely (FBB-13, SQ-FBB-15b forceloads in their own dimensions: false hits).

### 12.2 Jars

Snapshot 12:28 in `perf/runs/r1211w3b/jars/` (under orch_gradle.lock; `NOSWAP=1 COPYDEV=1 OVERRIDEJARS`):

| Jar | snapshot |
|---|---|
| backportedPowerGrid | 0.6.2-ce-19.2-20+b6417da57.2612111219 |
| creativebrewing | 1.0.0+8e3161713.dirty-0ccba9.2612110508 |
| creativecalendar | 1.0.0+b6417da57.2612111219 |
| creativecommon | 1.3.0+b6417da57.dirty-e83722.2612111222 |
| creativecompat | 1.1.0+b6417da57.2612111219 |
| creativedelight | 1.1.0+6f33a9954.dirty-f8aec2.2612110722 |
| creativedevtools | 1.0.0+f651956aa.dirty-26a5d8.2612110500 |
| creativeelements | 1.0.0+b6417da57.dirty-eaa831.2612111215 (fix C sources, StormSnow present) |
| creativeengineering | 2.0.0+63a03835c.dirty-40f32f.2612110444 |
| creativeloot | 1.0.0+6f33a9954.2612110720 |
| creativemagic | 1.0.0+64c2898e4.dirty-699e0e.2612110652 |
| creativeworldgen | 1.0.0+b6417da57.2612111219 |
| frostbittenbackport | 1.0.0+d1554b998.dirty-a91935.2612111211 (fix C sources; no source newer than the jar) |

### 12.3 Run notes

- 12:30 prepared while wave 3a held RUNNER.md. check_all --fast: 5 FAIL (output tailed; same non-blocking lint set as
  waves 2 and 2b), not blocking.
- 13:20 RUNNER.md claimed (wave 3a released 13:22 by its clock); MemAvailable 12.8 GB, swap free 12.8 GB, 31 GB disk.
- 13:18 server drive r1211w3bs started (12 steps, 28 rows; snapshot jars via OVERRIDEJARS, stamps checked in
  s00/srv/mods). 14:28 done.
- 14:35 judge (scratch-judge) on s00 to s11 (CSW-67, FBB-05, CR-119 read by the runner). BF-FIX CSW-68: roofed reads
  taken while the bot still burned after the lava step -> water over the lava and a 2 s wait (csw_new.qb). BF-FIX
  CSW-61: the SY capture raced the elementstemp line -> `waitlog surface y` before it (r1206cs/csw.qb). CSW-97 queued
  again (holder share 32/50 over the range, unproven).
- 14:35 capture client (pid 842184, world r1211w3bcap, --xmx 5G, DistantHorizons dropped, snapshot jars by --jar):
  CQ-CSW-66, -96, -97, -99 (`perf/runs/r1211w3b/client/`); JFR `client/client1.jfr`.
- 14:40 IP-64 on its own client (world `ip64_w3b`, a fresh unpatched copy of `perf/runs/r1211w2b/ip64_world`, cheats
  off): all 50 checks pass.
- 14:41 rerun drive r1211w3bsr (CSW-68, -97, -61): all three pass. 14:55 CQ-IP-64 pair (`perf/runs/r1211w3b/pair`,
  CE_PAIR_XMX=5G): all 25 checks pass.
- Diagnostics. CSW-67: Hearth fueled (HotFuel 990, coal 32 -> 14, InsulationLevel 1200); bot traits WORLD -0.24 <
  FREEZING_POINT 0.47, so Cold Sweat 2.4.5's smart `getInsulationFor(world, freezing, burning)` returns heating
  (bytecode read: heating when world < freezing and HotFuel > 0); yet no Warmth and no hearth modifier on the bot. The
  Icebox half is the same (WORLD 1.84 > BURNING 1.13, no Frigidness). So the bot never reaches `insulateEntity`:
  suspects are `areaContainsEntity` (paths), `canSeeSky`, the `ticksExisted` gate, or the `lit=false` state CSW-40
  saw. CSW-04 and CSW-40 show the same symptom (mod-integration #127). FBB-05: the pit skeleton has no TicksFrozen,
  StrayConversionTime -1, no armor and only `creativeelements:cold`, while the zombie in the same kind of pit froze
  (TicksFrozen 82). TicksFrozen is vanilla `LivingEntity.aiStep` (isInPowderSnow && canFreeze), outside
  SkeletonFreezeMixin, so the skeleton either never counts as in powder snow or canFreeze() is false for it. CR-119:
  `[wild-crops] live biome features checked: 0 rule features missing`; river 5 cane (first > 0), frozen river 0,
  snowy beach [2, 0, 0, 0], beach 0 (the nearest beach is a y127 patch): inconclusive. SQ-OXD-19: every boot logs
  `[merged-nugget] could not clear the food properties of everythingcopper:copper_nugget` (merged_nugget_food.js:
  both setFoodProperties calls throw and the catch hides the error).
- 15:00 TODO logs written (`perf/runs/r1211w3b/todo_writeback.py`). No perf session (short targeted run). RUNNER.md
  released.

### 12.4 Verdicts (latest per id)

| Result | IDs |
|---|---|
| PASS | CSW-11, -17, -19, -20, -27, -42, -47, -61 (rerun), -68 (rerun), -69, -78, -93, -96, -97 (rerun), IP-65, SRM-36, IP-64, CQ-IP-64, CQ-CSW-99 (text) |
| FAIL product | CSW-66 (hide swap works, 14 hides from 20 sword kills), CSW-67 (no Warmth or Frigidness; diagnostics above), FBB-05 (skeleton never freezes), SQ-OXD-19 (merged nugget still edible), CSW-04, -40 (Hearth, mod-integration #127), CSW-21 (winter snow at y112), CSW-56 (witch takes no frost damage), CSW-88 (Freezing at warm body), FBB-13 (0 ice crystals on the newest jar) |
| BATCH-FAULT | SQ-FBB-15b (zztest:desert spawns no mob of any type; shared prep) |
| INCONCLUSIVE | CR-119 (cane now generates along rivers; beach reads open) |
| OWNER / LOOK | CQ-CSW-66, -96, -97 (shots in `test_captures/judgement/qrun_r1211_csw_client_res/`) |

## 13. Run r1211w3c (wave 3c)

Runner: wave 3c scratch subagent of the orchestrator session. Scope (orchestrator brief): retests of fix agent E
(f995126d1): CQ-HH-204 (`hearth-and-harvest #19`), CQ-BR-12 pair with BR-15 (`blockrunner #37`), CQ-JC-06 (SNBT in
`jei_recipes:`, `generators-and-tests #67`), CQ-HH-101, -106, -206, -304, -601 (rewrites; HH-601 reads the new
`READ creative_tab` lines), FF-16 (sneak timing, `placeable-food #3`), and the rows with the same `jei_recipes:` NBT
form (CQ-PB-01 in r1205/C1_gear.qb lines 162, 164; CQ-PO-01 in r1205/C2_potions.qb line 54). Then, if context
remains, the oldest unrun server rows outside cold sweat, oxidation nugget and wild crops. Short targeted run: no perf
session. Results `perf/runs/r1211w3c/`.

### 13.1 Jars

Snapshot 15:06 in `perf/runs/r1211w3c/jars/` (copied under orch_gradle.lock); clients by `--jar`, pair server by
`OVERRIDEJARS`:

| Jar | snapshot |
|---|---|
| backportedPowerGrid | 0.6.2-ce-19.2-20+f4dc679ed.2612111318 |
| creativebrewing | 1.0.0+8e3161713.dirty-0ccba9.2612110508 |
| creativecalendar | 1.0.0+f4dc679ed.2612111318 |
| creativecommon | 1.3.0+f4dc679ed.dirty-e83722.2612111329 |
| creativecompat | 1.1.0+f4dc679ed.2612111318 |
| creativedelight | 1.1.0+f4dc679ed.dirty-293c01.2612111330 (fix E: jug) |
| creativedevtools | 1.0.0+f4dc679ed.dirty-68d309.2612111327 (fix E: driver SNBT, tab list, sneak) |
| creativeelements | 1.0.0+f4dc679ed.2612111318 |
| creativeengineering | 2.0.0+63a03835c.dirty-40f32f.2612110444 |
| creativeloot | 1.0.0+f4dc679ed.2612111318 |
| creativemagic | 1.0.0+64c2898e4.dirty-699e0e.2612110652 |
| creativeworldgen | 1.0.0+b6417da57.2612111219 |
| frostbittenbackport | 1.0.0+d1554b998.dirty-a91935.2612111211 |

### 13.2 Run notes

- 15:04 RUNNER.md claimed. MemAvailable 12.9 GB, swap free 12.9 GB, 28 GB disk. A `run_captures.py serve --help`
  started a capture client (pid 914244, no rows run); killed at once (the r1211w3a slip again; gotcha added).
- 15:08 lint clean on every row of the scope. check_all --fast: 4 FAIL (comment_dates, optional_ref_audit, tab_indent, test_rp_ladder; not tooling, not blocking). Capture client served (world r1211w3ccap, --xmx 5G, DistantHorizons
  dropped, snapshot jars by --jar); list `perf/runs/r1211w3c/client_list.txt` (5 lines, 10 rows).
- 15:15 client list done (`perf/runs/r1211w3c/client/`, 10 rows in 1.5 min): LOOK (checks pass) CQ-HH-204, -206,
  -304, FF-16, CQ-JC-06; FAIL CQ-HH-101, -106, -601, CQ-PB-01, CQ-PO-01. The `jei_recipes:` SNBT steps of CQ-JC-06,
  CQ-PB-01 (lines 162, 164) and CQ-PO-01 (line 54) all open now (generators-and-tests #67 PASS).
- BF-FIX CQ-HH-601: the tab list (`READ creative_tab`) has no `farmersdelight` label; the tab shown as "Farmer's
  Delight" has the label `abnormals_delight` -> `creative:abnormals_delight`; rerun LOOK (shot shows the Farmer's
  Delight tab). BF-FIX CQ-HH-106: the slice drops beside the creative player, who picks it up at once (`items` read
  `-`) -> read the pie at bites=2 and `clear @s hearthandharvest:grape_pie_slice 0` "Found 1"; rerun LOOK (both pass).
  BF-FIX CQ-PB-01: `tooltip_text` with NBT throws (only `jei_recipes:` / `jei_uses:` read SNBT) -> bucket in
  hotbar.0, `tooltip_text held`; rerun FAIL on the value: "Regeneration II (0:27)" where PB-02 says "(0:22)" (doc
  or duration change; owner/doc question). CQ-PO-01 reclassified BATCH-FAULT (not simple): `hover anchor gui` on a
  JEI category screen (no container screen, 3 steps) and `jei_recipes:fungidelight:burrowing` (an effect, JEED page).
- CQ-HH-101 FAIL (suspected product): one sneak + use hold (`walk 3`, use down 1 tick after sneak) on a 4-waffle
  stack left the block air and 4 waffles in the inventory ("Found 4 matching items"); `FoodStackBlock.use` takes one
  per call, so either another handler (placed-food pick-up on sneak + empty hand) takes the whole stack, or the use
  repeats. The stack-size shots and the syrup step pass.
- 15:20 capture client stopped. 15:21 pair server prepped (`perf/runs/r1211w3c/pair`, group B, snapshot jars,
  DistantHorizons removed by hand from srv/mods); `CE_PAIR_XMX=5G qrun.py pair` on C3_pair.qb CQ-BR-12.
- 15:29 CQ-BR-12 pair (`pair_res/`): every check but one passes; the clay frame read +0.04 (the concrete value) 1 s
  after the tp from the concrete frame. Diagnostic added to the row (camo NBT read, a second clay read). 15:31 rerun
  (`pair_res_r/`): camo `minecraft:clay` on the framed tile, clay -0.04 both reads, concrete +0.04, wool -0.012, double
  slab -0.012, piston values right; the sprint's 50 move lines never step back, the two "moved too quickly" lines are
  55 s before the sprint (setup): PASS (text). The camo reads now wait 2 s (first-run read was lag).
- 15:37 TODO write-back: hearth-and-harvest #19, placeable-food #3, generators-and-tests #67 (S+), #64,
  blockrunner #37 (S+); new rows hearth-and-harvest #20 (CQ-HH-101) and potion-buckets #6 (CQ-PB-01 0:27).
- Backlog: `qbacklog.py r1211w3cb --no-plan` (539 rows, 195 server ids in 87 steps, about 12.6 h); taken: its first 24
  ids (16 steps; none cold sweat, oxidation nugget or wild crops), plan `perf/runs/r1211w3cs/plan.json`; prescreen 0
  likely, 1 risk, 17 stale. Drive r1211w3cs on the snapshot jars (OVERRIDEJARS).
- 15:36 drive r1211w3cs started (the first `drive start` refused on this run's own RUNNER.md claim: the claim's `Run:`
  must name the drive id; resumed). Step 1 (S3_a_play): SQ-AE-01, SQ-AV-05 PASS; SQ-CB-01 FAIL on the wash check:
  the washed bag reads `{display:{}}`, as the vanilla control helmet (`{Damage:0,display:{}}`); CB-08 says "undyed".
  BF-FIX SQ-CB-01: expect the color gone, not the tag; queued in `perf/runs/r1211w3cs/rerun.txt`.
- Step 2 (FCK): SQ-FCK-14 PASS; SQ-FCK-20, -21, -23 PASS (text: randomtick 0 then 7 / 3; the vine above reads
  `ropelogged=true`).
- Steps 3 to 16: SQ-CIF-04, SQ-WGP-01, SQ-UPG-01, -11, SQ-CP-01, SQ-HH-1613, SQ-TL-09, SQ-MBX-01, SQ-MG-16 (server half),
  SQ-RDX-03, SQ-AV-01, SQ-CDV-04, SQ-CM-32, -35, SQ-CFR-05 PASS (LOOKs judged on text). SQ-RE-16 BATCH-FAULT (not
  simple): the row lists recipe ids only, no chances, and no IE crusher id shows in the shard's uses; rewrite with
  recipe output reads and the IE crusher id from the dumps. SQ-MBX-05 FAIL: no monster box at 20 -60 -20 (SQ-MBX-02
  placed it in the original run). BF-FIX SQ-MBX-05: the row places and removes its own box. SQ-RDX-02: server checks
  pass, its JEI half stays a client check.
- 16:15 drive done (16/16). 16:16 rerun drive r1211w3csr (SQ-MBX-05, SQ-CB-01): both PASS. 16:20 TODO logs for 18
  backlog rows (`perf/runs/r1211w3c/todo_writeback.py`), server tiers to S+ on 16 of them. No perf session (short
  targeted run). All own JVMs down; RUNNER.md idle.

### 13.3 Verdicts (latest per id)

| Result | IDs |
|---|---|
| PASS | CQ-BR-12 (rerun; BR-11, BR-15 clay, BR-17, BR-27), SQ-AE-01, SQ-AV-01, -05, SQ-CB-01 (rerun), SQ-FCK-14, -20, -21, -23, SQ-CIF-04, SQ-WGP-01, SQ-UPG-01, -11, SQ-CP-01, SQ-HH-1613, SQ-TL-09, SQ-MBX-01, -05 (rerun), SQ-MG-16 (server half), SQ-RDX-03, SQ-CDV-04, SQ-CM-32, -35, SQ-CFR-05 |
| LOOK owner (every check passed) | CQ-HH-204, CQ-HH-106 (rerun), CQ-HH-206, CQ-HH-304, CQ-HH-601 (rerun), FF-16, CQ-JC-06, SQ-RDX-02 (JEI half) |
| FAIL product (suspected) | CQ-HH-101 (one sneak-take empties a 4-waffle stack; hearth-and-harvest #20), CQ-PB-01 (strong regeneration lingering bucket reads 0:27, PB-02 says 0:22; potion-buckets #6) |
| BATCH-FAULT (rewrite) | CQ-PO-01 (hover anchor gui on a JEI screen; JEED effect id in jei_recipes:), SQ-RE-16 (ids only, IE crusher half unread) |

Owner shots: `test_captures/judgement/qrun_rows_HH_res/` (CQ-HH-101, -106, -204, -206, -304, -601),
`qrun_r1208_client_tail_res/FF-16_pancakes_placed.png`, `qrun_r1205_C2_jei_res/` (CQ-JC-06),
`qrun_r1205_C1_gear_res/` (CQ-PB-01), `qrun_r1205_C2_potions_res/` (CQ-PO-01).

## 14. Run r1211w3d (wave 3d)

Runner: wave 3d scratch subagent of the orchestrator session. Scope (orchestrator brief): retests of fix agent F
(68fd3b957, 84abbb231: CSW-04, -21, -40, -56, -66, -67, -88, SQ-FBB-15b, FBB-05 with Debugify MC-214147 off,
FBB-13 on the newest Creative Worldgen, SQ-TPF-13) and fix agent G (3673d249e: SQ-OXD-19 on a fresh boot, CR-119
rewritten), then the oldest unrun backlog rows wave 3c did not take. Short targeted run: no perf session. Plan
`perf/runs/r1211w3d/server_plan.json` (qrerun.py, 14 rows in 10 steps); drive r1211w3ds. qprescreen: 2 likely
(FBB-13, SQ-FBB-15b forceloads in their own dimensions: false hits, as in 12.1).

### 14.1 Jars

Snapshot 15:28 in `perf/runs/r1211w3d/jars/` (copied under orch_gradle.lock; `NOSWAP=1 COPYDEV=1 OVERRIDEJARS`).
Creative Worldgen carries F's cave-stone crystal placement (jar copy of `ice_caves/ice_crystals.json` equals the
source); `config/debugify.json` (MC-214147 false) reaches every scratch server through prep_srv.sh's config copy.

| Jar | snapshot |
|---|---|
| backportedPowerGrid | 0.6.2-ce-19.2-20+3673d249e.2612111513 |
| creativebrewing | 1.0.0+8e3161713.dirty-0ccba9.2612110508 |
| creativecalendar | 1.0.0+f4dc679ed.2612111318 |
| creativecommon | 1.3.0+3673d249e.dirty-e83722.2612111521 |
| creativecompat | 1.1.0+3673d249e.2612111513 |
| creativedelight | 1.1.0+f4dc679ed.dirty-293c01.2612111330 |
| creativedevtools | 1.0.0+f4dc679ed.dirty-68d309.2612111327 |
| creativeelements | 1.0.0+f4dc679ed.2612111318 |
| creativeengineering | 2.0.0+63a03835c.dirty-40f32f.2612110444 |
| creativeloot | 1.0.0+f4dc679ed.2612111318 |
| creativemagic | 1.0.0+64c2898e4.dirty-699e0e.2612110652 |
| creativeworldgen | 1.0.0+3673d249e.dirty-5734d8.2612111521 (fix F crystals) |
| frostbittenbackport | 1.0.0+d1554b998.dirty-a91935.2612111211 |

### 14.2 Run notes

- 15:28 prepared while wave 3c held RUNNER.md. 16:24 RUNNER.md claimed (wave 3c released 16:19); MemAvailable
  12.8 GB, swap free 12 GB, 25 GB disk. check_all --fast: 5 FAIL (comment_dates, optional_ref_audit, tab_indent,
  test_perf_hooks, test_rp_ladder; not tooling, not blocking).
- 16:25 drive r1211w3ds started (10 steps, 14 rows; snapshot jars by OVERRIDEJARS); scratch timer on.
- 17:09 drive r1211w3ds done (10/10 steps). Judged by the runner (text evidence): CSW-21, CSW-56, CSW-88 wetness,
  FBB-13 server half, CSW-04 fuel look PASS; CSW-40, CSW-67 looks FAIL. CR-119 HARNESS -> INCONCLUSIVE (cause in the
  verdict: 0 cane anywhere this boot, same seed and coordinates as r1211w3b's 7 cane).
- BF-FIX SQ-TPF-13: TPF.qb section 1 boots peaceful (no @@prep difficulty), so the summoned skeleton was removed at
  once (`[zpth] mod k13 none found` before the warp) -> the row sets `difficulty normal` and puts peaceful back;
  rerun in r1211w3db. SQ-SALT2-06 (backlog, before its run): dead @code path (melting moved to Creative Elements)
  and the bot at z 2010 outside the forceload -> forceload from z 2000.
- Hearth diagnostics (CSW-04, -40, -67): with the top placed before the bottom the Hearth still burns fuel (HotFuel
  990, coal 32 -> 14, InsulationLevel 1200) but its bottom state stays `lit=false heating=false` after 1500 ticks
  and no bot gets Warmth or Frigidness; placement order is not the cause.
- CSW-88: c88b at world and body 67.5 warm (Mid Summer, elementstemp before the drink) still gets
  `frostbittenbackport:freezing:0:170` from the supercooled skin.
- 17:14 drive r1211w3db started: SQ-TPF-13 rerun, then the backlog `qbacklog.py r1211w3db --no-plan` ids 2 to 25
  (id 1, SQ-RE-16, was wave 3c's batch fault; plan `perf/runs/r1211w3db/plan_all.json`, 11 steps, 26 rows). TODO
  logs for r1211w3ds written (`perf/runs/r1211w3d/todo_writeback.py`); S+ on temperature #3, #37, #39, #40,
  metal-and-materials #2.

### 14.3 Verdicts r1211w3ds (latest per id)

| Result | IDs |
|---|---|
| PASS | CSW-21, CSW-56, CSW-66, FBB-05, SQ-FBB-15b, SQ-OXD-19, FBB-13 (server half; lid depth owner look CS-172) |
| FAIL product | CSW-04, CSW-40, CSW-67 (Hearth lit=false, no Warmth or Frigidness), CSW-88 (Freezing when warm) |
| BATCH-FAULT | SQ-TPF-13 (peaceful boot; BF-FIX, rerun in r1211w3db) |
| INCONCLUSIVE | CR-119 (0 sugar cane anywhere this boot) |

### 14.4 Backlog drive r1211w3db (stopped for the owner's wrap-up)

- 17:20 orchestrator relayed the owner's wrap-up: `drive/STOP` written; the drive ended at the step boundary 17:25
  after 3 of 11 steps (`stopped, resumable`: `qrun.py drive resume r1211w3db`). All three steps had finished; no step
  was cut, so nothing is judged from a partial step. No JVM of this run left up.
- Not judged further (wrap-up): SQ-NP-01 FAIL (timeout 20 s waiting for bot np5 in the Nether; look open), SQ-MS-01
  FAIL (/dumpall prints no /dumpspawns and no `[dumpspawns]` export line: likely a stale row), SQ-MS-02 HARNESS
  (shell exit 1 on the MS-09 change list; look open).

| Result | IDs |
|---|---|
| PASS | SQ-TPF-13 (rerun after BF-FIX; skeleton in leather stays a skeleton with MC-214147 off) |
| FAIL (unjudged) | SQ-NP-01, SQ-MS-01 |
| HARNESS | SQ-MS-02 |

Backlog ids not run (steps 4 to 11 of `perf/runs/r1211w3db/plan_all.json`): SQ-SALT2-06 (row fixed: @code path,
forceload), SQ-CDFW-10, SQ-CDJ-05, SQ-CDJ-09, SQ-CDJ-12, SQ-DDP-07, SQ-MDP-17, SQ-VTD8-01, SQ-VTD8-02, SQ-VTD8-03,
SQ-DDP-01, SQ-DDP-02, SQ-DF-01, SQ-NW-01, SQ-NW-05, SQ-WG-01, SQ-WGE-02a, SQ-WGE-03a, SQ-WGE-05a, SQ-EF-05, SQ-EF-08.
Not taken from the backlog (after these 24): the rest of `perf/runs/r1211w3db/backlog/plan.json` (149 ids).
- 17:30 TODO logs: temperature #37, gameplay/tnt-and-portal #4, mobs/spawns #1. RUNNER.md released.
