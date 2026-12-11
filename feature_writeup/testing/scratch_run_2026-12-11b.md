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
