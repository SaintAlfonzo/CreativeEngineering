<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-13 (r1213b)

**Type:** run doc (skill `scratch-test`, part B) of the runner for the orchestrator session 2026-12-13b
([orchestration_2026-12-13b.md](orchestration_2026-12-13b.md), rulings O1 to O13). Waves: Q0 rebaseline of
[plan_scratch_fixes_1213.md](../plan_scratch_fixes_1213.md), then Q1 to Q4, then the (C) waves
([orch_1213b_ids.csv](orch_1213b_ids.csv)). Unattended: no owner prompts; behavior questions go to
[plan_scratch_fixes_1213_decisions.md](../plan_scratch_fixes_1213_decisions.md).

## 0. Performance capture

Perf session `r1213b` (`tools/perf/session/perf_session.sh`), JFR on, opened before the first Q0 boot.

## 1. Scope

- Wave 0, drive `r1213b0`: queue Q0 (13 ids): `SQ-SRM-13` `SQ-SRM-06` `CSW-04` `CSW-40` `CSW-67` `CSW-55` `CSW-56`
  `CSW-36` `FBB-05` `SQ-MELT-06` `SQ-MELT-12` `CWG-13` `SQ-SALT-06`. Id list `perf/runs/r1213b/q0_ids.txt`, plan
  `perf/runs/r1213b/q0.plan.json` (`qrerun.py`): 13 rows in 11 sections.
- r1212Lr2 is superseded (orchestration doc): its 16 open ids run in the (C) waves on the installed pack.
- O11: CSW-36 keeps its far locate; no row change before Q0.

## 2. Tools

`qrerun.py` (plan), `qprescreen.py` (0 likely, 4 risk, 11 stale), `qrun.py drive`, `scratch_timer.py`,
`resource_watch.sh` Monitor, `qrun.py judge` / `table`.

## 3. Jars

Installed 2026-12-13 23:48 (`installToMods`, rows in `jar_archive/installed.csv`): backportedPowerGrid
0.6.2-ce-19.2-20+99700424f, creativecalendar 1.0.0+99700424f, creativeelements 1.0.0+99700424f, creativeloot
1.0.0+99700424f. Then 23:51: creativecommon 1.3.0+ec31a7663 and creativecompat 1.1.0+ec31a7663 (rebuilt as
dependencies by the first install; no source change since the installed jars, Compat adds README and NOTICE). Power
Grid shows pending again at ec31a7663 (commit stamp only, `git diff 99700424f ec31a7663 -- development/` empty); not
reinstalled.

## 4. Order

| Step | Content | Estimate |
|---|---|---|
| Q0 | drive r1213b0, server then worldgen sections | about 1.5 h |

## 7. Run notes

- 2026-12-13 23:45 runner started (subagent, session role `test`); RUNNER.md claimed for r1213b.
- 2026-12-13 23:46 preflight: `game_jvms.sh` empty; disk 85 GB free; memory 11 GB available, swap 1 of 15 GB used;
  4 jars pending.
- 2026-12-13 23:48 to 23:51 installs (section 3); `check_all.py --fast` 74 run, 0 failed (WARN dirty_tree: the fixer's
  .qb edits). Perf session r1213b opened.
- 2026-12-13 23:53 drive r1213b0 started; steps 1 to 6 failed at prep within seconds: `prep_srv.sh` line 59 ran
  `ls development/creativeLabels/build/libs/creativeLabels-*.jar` under `set -euo pipefail`, and that build folder is
  gone (cleaned), so prep exited. Env fault, fixed in `tools/scratch_query/prep_srv.sh` (missing build jar now falls
  through to "swap: no build jar", as the other swaps do). Drive stopped and resumed 23:54 (failed steps rerun).
- 2026-12-13 23:55 `scratch_timer.py start r1213b0`, background wait; `resource_watch.sh` Monitor armed.
- 2026-12-13 23:58 clients fullscreen (O1): `run_captures.py` and `eval_client.py` write `fullscreen:true` unless
  `CE_CLIENT_FULLSCREEN=0`; gotchas.md line under Clients.

- 2026-12-13 23:55 steps 1 and 2 boot-failed (each waited 600 s): Creative Delight's Miner's Delight member refuses to
  load without `upstream/miners_delight-1.19.2-1.1.2.jar` in the game folder. The instance keeps its donor jars in one
  `upstream/` folder now, but `scratch_server.sh setup` still linked only the old `*_upstream` folders, so a scratch
  server had only the jars the port fetched from Downloads (the 1.19.2 jar is not there). Env fault, fixed in
  `tools/creative_labels_test/scratch_server.sh` (setup hard-links `upstream/*.jar` into `srv/upstream/`) and
  `tools/perf/eval/eval_client.py` (client setup links `upstream` like the `*_upstream` folders). Drive stopped and
  resumed 2026-12-14 00:00; step 1 boots past mod loading.

- 2026-12-14 00:03 to 00:09 steps 1 to 3 failed again, a new cause: the server stops at datapack load, "Creative
  Worldgen pack creativeworldgen:frostbittenbackport+immersive_weathering+rare_ice+terralith is broken" / "Can't find
  resource pack pack.mcmeta" (`perf/runs/r1213b0/s00/srv/logs/latest.log` line 2046), then "Failed to load datapacks,
  can't proceed with server load". **Product blocker** in the installed creativeworldgen-1.0.0.jar (installed
  2026-12-13 22:51, 1.0.0+f02fb3340): the pack folder
  `development/creativeWorldgen/src/main/resources/packs/frostbittenbackport+immersive_weathering+rare_ice+terralith/`
  (added by e092e1ef5, Lane A8, rare ice in ice caves, mod-integration #162) has no `pack.mcmeta`; the 9 sibling packs
  have one. Every full-pack server (and likely the owner's game) fails to start. Not fixed here (run default 2).
  Drive stopped 00:10 at a step boundary (3/11 failed, resumable `qrun.py drive resume r1213b0`).
- 2026-12-14 00:10 probe boot, no verdicts: in the s02 scratch folder only, the creativeworldgen jar copy got the
  sibling `frostbittenbackport+immersive_weathering+terralith/pack.mcmeta` zipped in: `Done (12.8 s)`, no other boot
  blocker. Stopped; `game_jvms.sh` empty. Q0 waits for a fixed creativeworldgen jar (builder), then `drive resume`.

- 2026-12-14 00:19 orchestrator installed creativeworldgen 1.0.0+236904638.dirty-8b5db9 (pack.mcmeta added,
  mod-integration #194), creativedelight 1.1.0 and creativeelements 1.0.0 (fix plan step 1). Q0 files lint clean with
  `--rows` at 00:20.
- 2026-12-14 00:21 resume. Runner fault: `drive status` right after the `setsid` resume said "driver not running", and
  a second `drive resume` (foreground, `timeout 60`) started a second driver; the two fought over the JVM. Both
  stopped by 00:26 (own pids), orphan s00 server stopped. The s00 boot reached `Done (`: **mod-integration #194
  verified** (no datapack error). SQ-MELT-06 got CRASH because its server was stopped under it: added to
  `perf/runs/r1213b0/rerun.txt`. Single driver resumed 00:26 (step 2). Gotcha added.
- 2026-12-14 00:27 timer wait and resource Monitor re-armed. Orchestrator note: since temperature #112 every bot is
  temperature-immune (TestImmunity); a row failing only because a bot does not get cold or hot is BATCH-FAULT "bot
  immunity".

- 2026-12-14 01:11 drive r1213b0 finished 11/11 steps; no stall, no resource alert. 01:14 to 01:26 rerun drive
  r1213b0r (SQ-MELT-06, rerun.txt). Judged by the runner (`qrun.py judge`, text evidence). No row failed only for bot
  temperature immunity: TestImmunity gates Elements level effects, damage, frost and cues only (TempEffects,
  PlayerFrost, TempCues); the failing temperature rows read `target_temperature`, Cold Sweat's own `warmth`, armor
  clothing rules and fish effects, which it does not touch.
- SQ-SRM-13 vs SQ-SALT-06: not the same cause. SALT-06 PASS with "NOTE rain cases: biome minecraft:plains, isRainingAt
  true". SRM-13 is about snow, not rain: at the located snowy taiga (y 140, season not set by the row) rain gave 0 snow
  layers and thunder 0 falling snow entities. Since the precipitation redesign, snowy taiga is a cold season type
  (snow line 192, `[temperature.precipitation] snowLineCold`, and "only where it is cold enough to snow" for Snow! Real
  Magic's falling snow), so off-season it rains at y 140. Likely a row fault (the row pins no winter season), to
  confirm in fix plan step 2.
- 2026-12-14 01:26 Q0 done; no game JVM.
- 2026-12-14 01:41 orchestrator installed creativeelements (fix plan step 3, TestImmunity opt-out tag `ce_temp_on`),
  creativeworldgen (step 4), creativedelight, creativebrewing. `jarstamp.py pending` lists Power Grid, Calendar, Common,
  Compat, Loot: stamp only (no `development/` diff since the installed stamps, clean trees); not installed.
- 2026-12-14 01:44 wave 1 drive **r1213b1**: Q1, Q3, Q4 ids plus the Q0 rewrites SQ-SRM-13, CSW-56 (5ef014388); list
  `perf/runs/r1213b/w1_ids.txt`, plan `w1.plan.json` (`qrerun.py`): 40 rows in 31 steps (server 21, worldgen 14, long
  4). SQ-BRA-02 added (it writes the fresh `surface_audit.json` that SQ-BRA-03 audits, same section). BF-FIX
  SQ-VTD8-03: header `## SQ-VTD8-03 (Vintage ...)` had no `|`, so qrerun could not select it; `|` added (CDJ.qb line
  535), lint clean. Prescreen 0 likely, 11 risk, 10 stale.
- 2026-12-14 02:40 r1213b1 steps 1 to 19 done (server block finished, worldgen started); judged as they finished
  (section 8 at the end of the drive). BR-100 BATCH-FAULT: its fall half summons iron golems, which take no fall
  damage. MS-28: the stone box chunk spawned 8712 creatures (7 villagers) with no grass and no light, so every animal
  ignores the box; cause (natspawn verb or spawn rules) open. PRB-ENDCEN-02 has no census file (PRB-ENDCEN-01 writes
  it, not in this drive).
- 2026-12-14 02:46 r1213b1 paused for the orchestrator's build window at step 21 of 31 (`drive stop`; the stop ends the
  row in flight, so SQ-FGD-13 reruns with step 21). 02:53 creativeelements and creativecompat 1.x+799d564b5 installed
  (2f828ff49); drive resumed 02:53 (one driver). Rows from step 21 on run on those jars.
- 2026-12-14 02:50 next drive planned: **r1213b2** = Q2 (13 ids) + wave 3 server ids of `orch_1213b_ids.csv` (36; CR-52
  left out, r1213b1 runs it): `perf/runs/r1213b/w2_ids.txt`, `w2.plan.json`, 49 rows in 32 steps (server 40, worldgen
  9); prescreen 0 likely, 14 risk, 20 stale.
- 2026-12-14 04:49 r1213b1 done (31/31 steps; the last three ran the long worldgen rows). Judged by the runner, table in 8.
  qrun's HARNESS on MS-28, PRB-ENDCEN-02, SQ-FGD-13, CWG-13, CR-119 and CR-52 means only that a shell check exited
  1; those shell checks are the rows' pass, so they are judged FAIL in 8 (reclassify cannot set FAIL). 04:49 drive
  **r1213b2** started (Q2 and wave 3). Pending jars at that time are stamp only (Power Grid, Calendar, Common, Loot).
- 2026-12-14 05:50 r1213b2 paused for the second build window at step 17 of 32 (16 done; step 17 cut at boot, reruns).
- 2026-12-14 05:55 **finding on locate #7 reads**: PRB-ENDCEN-01, -02 and SQ-DNR-E-02 are `@group A` rows, and group A
  is a superflat level with `generate-structures=false` (r1213b1 s17, s18 `server.properties`). With structures off no
  structure starts anywhere, so their End "not found" in r1213b1 is a test fault, not evidence. The locate #7 probe
  (`tools/scratch_query/batches/r1213b/end_probe.qb`, PRB-END7-01, -02, group B, seed 8675309) runs after r1213b2,
  with the three group A rows after it for comparison: plan `perf/runs/r1213b/end7.plan.json`. end_city slot chunk
  84 3 (block 1352 56) computed offline from the end_cities structure set (spacing 20, separation 11, salt 10387313,
  triangular).
- 2026-12-14 06:05 second build window done (creativeelements and creativecompat 1.x+b23aaa9a0, step 2 and the
  TestImmunity build); r1213b2 resumed 06:05 at step 17. Steps 1 to 16 ran on the 02:53 jars.

## 8. Final verdicts


Wave 0, Q0 (drive r1213b0 and rerun r1213b0r, installed pack 2026-12-14 00:19, results `perf/runs/r1213b0/sNN_res`,
`perf/runs/r1213b0r/s00_res`).

| ID | Result | Evidence |
|---|---|---|
| SQ-SRM-13 | FAIL | rain: 0 snow layers on the platform (`count ... n=0`), 1 falling snow entity; thunder: 0 falling snow entities. Likely row fault after the precipitation redesign (no winter season, y 140 under the cold snow line 192) |
| SQ-SRM-06 | PASS | 6 checks |
| CSW-04 | FAIL | Hearth fueled (HotFuel 990, 14 coal) but c04 has no `cold_sweat:warmth` (effects=-) after 1500 ticks |
| CSW-40 | FAIL | Hearth HotFuel 990, potion and clay refused (fine), but c40 target 16.64 = world 16.64 and c40b 66.96 = world 66.96 |
| CSW-67 | FAIL | c67 target 17.05 = world, c67b 82.05 = world; no warmth or frigidness: the Hearth changes neither bot |
| CSW-55 | FAIL | tropical fish chilly, health 3.0 (fine); the cod in the frozen-ocean tank gets `creativeelements:hot` (want no creativeelements effect) |
| CSW-56 | PASS | 7 village villagers at 20/20; heads: 6 `wardrobe:snowy_helmet`, 1 `minecraft:leather_helmet` (allowed by ruling R2; the row's "no helmet" pass is to be rewritten); moved villager freezing |
| CSW-36 | FAIL | heat: bare, iron, netherite, leather all 74.99, Felsic 50.0; cold: all 5.625, Felsic 45.0: armor clothing rules change nothing, Felsic works. Far locate ran, no hang |
| FBB-05 | PASS | 15 checks |
| SQ-MELT-06 | FAIL | rerun r1213b0r: the ice at distance 4 from the torch is no longer ice (`SQ-MELT-06-torch_ice4_ice` missing); the other five lights keep their distance-4 ice. First try CRASH (runner stopped its server, see 7) |
| SQ-MELT-12 | PASS | 10 checks |
| CWG-13 | FAIL | qrun HARNESS (shell exit), but the shell checks are the pass: drift_judge walls 23 (max 0), permafrost under 1050 shallow-drift columns and cryosol under 23 deep ones (want 0); drift share 0.651 (O6 range) |
| SQ-SALT-06 | PASS | 9 checks; rain cases isRainingAt true in plains |

Counts: PASS 5, FAIL 8 (product unless the fix plan proves a row fault; SQ-SRM-13 likely a row fault).

Wave 1, drive r1213b1 (Q1, Q3, Q4 and the Q0 rewrites; results `perf/runs/r1213b1/sNN_res`; from step 21 on the
creativeelements and creativecompat jars of 02:53). Counts: PASS 25, FAIL 14 (product 12, unclear 2), BATCH-FAULT 1.

| ID | Result | Evidence |
|---|---|---|
| SQ-BRA-02 | PASS | fresh surface dump, 14959 blocks, 0 errors; asphalt, soul sand, carpet values right |
| SQ-BRA-03 | FAIL | `--audit` exit 3: 185 plant-like blocks without collision have no pass-through tier (upgrade_aquatic 81, minecraft 43, botania 19, floralench 17 ...) |
| SQ-VTD8-03 | PASS | jars (a) 5 pickles, (b) unchanged, (c) 15 pickles (header fixed, see 7) |
| SQ-LGM-07 | PASS | 4 omurice bowls; full drops the feast block, servings=2 a bowl (plate leftover not read by the row) |
| SQ-WCD-01 | PASS | 69 / 51 / 12; 917 pairs in 70 tags; 0 rule features missing |
| SQ-SRM-05 | PASS | grass: snowed pad 1, open pad 81 |
| SQ-PS15B-24 | PASS | on cows past x 3244 at y -59, off cow stays |
| SQ-W3D-13, SQ-W3G-06, SQ-HTD-05, SQ-AL-12, -13, -16, -20, BR-108, BR-109, PL-13, SQ-W4W-03, SQ-W4W-06 | PASS | all checks |
| SQ-IP-33 | FAIL | beer in fire leaves `supplementaries:ash`, never `brewinandchewin:tankard` (at the read and 2 s later); water, milk, stew right; bottle sinks |
| BR-99 | PASS | 8 checks; speed b99b 0.10008 vs b99a 0.105 |
| BR-100 | BATCH-FAULT | fall half summons iron golems (no fall damage), stone golem stays 40; also the bot lands at y -58.0, not -59.0 (both reads) |
| SQ-RPI-110 | FAIL | Lava Walker + Fire Resistance bot standing on lava sinks to y -59.0 (want -56.x or -55.x) |
| MS-28 | FAIL | covered stone box chunk: natspawn 8712 creatures incl. 7 villagers with no grass and no light (every animal, so villager rule not isolated; natspawn verb or spawn rules); open chunk 137 villagers |
| PRB-ENDCEN-02 | FAIL | End from 1200 0: `minecraft:end_city` not found (async locate 120 s, 933 misses); census file absent (written by PRB-ENDCEN-01, not run) |
| SQ-DNR-E-02 | FAIL | `endersdelight:end_house` not found by locate (120 s, 4178 misses); chorus flame drops right |
| SQ-FGD-12m | PASS | huge inky or morel in 40 of 400 mushroom_fields chunks (R4) |
| SQ-FGD-13 | FAIL | y 49 and lower over 4032 chunks: 1 single, 11 colonies (brown 5, morel 6; no red, no inky), 0 of 11 by a dirt-like block |
| SQ-SB-08 | FAIL | swamp_hut at -2013 1140 but no `witch_huts_full` part box at the probe grid; same as r1212, cause unproven (grid or box) |
| SQ-TER-04 | PASS | region scan: 0 grass slabs around 2613 ruin blocks; cluster `Failed to place` (slope), unjudged half |
| SQ-LOOT-08 | PASS | 3 cave corpses (y -52, -33, -31), 36 ocean corpses on the sea floor |
| SQ-SRM-13 | FAIL | rewrite (mid winter): rain 0 falling snow (right), thunder 48 (right), but rain left 0 snow layers on the platform (`count n=0`) |
| CSW-56 | PASS | 7 villagers 20/20; heads snowy_helmet, snowy_hood_covered_helmet, snow_fox_hat_helmet (hats, hoods) |
| CWG-13 | FAIL | walls 23 (max 0); permafrost under 24 shallow-drift columns (was 1050); share 0.730 above the O6 range |
| CR-119 | FAIL | 4 sugar cane: 2 beach (in tag), 2 windswept_hills outside the rule tag |
| CR-52 | FAIL | jungle has no orange; mangrove_swamp no wild rice, no durian |
| SQ-HCS-03 | PASS | forest 21 of 150 chunks with a nest (0.14), all by leaves, 25 of 26 at depth 0 |
| SQ-WGE-04b | FAIL | census: 4 and 7 false negatives (prediction bug lines); tower look not judged |
| SQ-WGE-05b | PASS | 7 of 10 villages with a waystone (ruling 7 of 10) |
| SQ-WGE-14 | FAIL | 3 of 4 waystone ruins have a waystone; the one at 2576 -512 has none |

Q2 and wave 3, drive r1213b2 (results `perf/runs/r1213b2/sNN_res`; steps 1 to 16 on the 02:53 jars, 17 on on the
06:03 jars). PASS 24, FAIL 18, BATCH-FAULT 4, open LOOK 3 (owner or client). HARNESS rows whose shell check is the
real check are listed with the verdict the runner read from the log (SRM-05, BR-107, CR-48 FAIL; FBB-40 PASS).

| id | verdict | evidence |
|---|---|---|
| SQ-MELT-06 | PASS | torch ice cases as written (rerun of the Q0 CRASH and FAIL) |
| SQ-MELT-12 | PASS | automatic checks |
| SQ-SRM-08 | PASS | automatic checks |
| SQ-SRM-06 | PASS | automatic checks |
| YMB-02 | PASS | automatic checks |
| SQ-CR-41 | PASS | look read from the log |
| SQ-TN-13 | FAIL | 20 shrapnel, want 24 |
| SQ-PF-43 | FAIL | chest minecart gone from its tag right after the summon, LootTable count 0; cause unclear |
| CSW-04 | PASS | warmed, HotFuel 948 |
| CSW-11 | FAIL | a cold bot (Body 16.5) sleeps, refused=no |
| CSW-214 | BATCH-FAULT | exact world value regex; spot read 4.6 for 5.0 |
| CSW-25 | FAIL | freezing and cold husks lack the attack-speed -0.2 modifier; chilly has slowness -0.15 |
| CSW-27 | PASS | automatic checks |
| CSW-40 | FAIL | c40 target 54.14, past the 50 cap |
| CSW-10 | PASS | automatic checks |
| CSW-03 | PASS | automatic checks |
| CSW-38 | PASS | automatic checks |
| CSW-37 | BATCH-FAULT | exact world value regex; 79.9 for 80.0 |
| CSW-219 | BATCH-FAULT | exact world value regexes; 7.89, 19.91, 31.96 for 8, 20, 32.5 |
| CMP-54 | FAIL | no Frostbitten from the first corpse; strays one bare, one sword and shield (iron armor regex also misses: ForgeCaps before id) |
| LOOT-14 | PASS | automatic checks |
| FBB-05 | FAIL | regression from Q0: the moved zombie at x 16206.5 is not Frostbitten within 20 s |
| BR-103 | LOOK | owner look |
| BR-104 | LOOK | owner look |
| SRM-05 | FAIL | sprint ratios 0.884, 0.842, 0.799 for 0.953, 0.906, 0.859 (beyond 0.06) |
| SRM-42 | PASS | automatic checks |
| SRM-43 | PASS | automatic checks |
| SQ-NE-17 | PASS | golden egg placed as a block in all three reads, no item fallback |
| SQ-ELB-43 | PASS | 15 checks |
| SQ-ELB-32 | FAIL | HV line crossed the HV copper cell 20330 -59 20070 (wires=0, hook in flight), line gone at 1.5 s, no shock; MV bot Shocked II with a 0.54-block line; product or aim unclear |
| CSW-65 | BATCH-FAULT | first sleep refused TOO_FAR_AWAY (bot too far from its bed), so the cold refusal is never reached; second sleeps as wanted |
| CSW-67 | PASS | c67 world 17.05 -> target 54.55; c67b world 82.05 -> target 44.55 (Q0 FAIL fixed) |
| CSW-69 | FAIL | prismarine: bare in water and rain 18.10, full set 19.91, two pieces 18.86, dry reference 34.91 |
| YMB-15 | FAIL | TNT drops 5 yuushya:textblock (writeup: none after an explosion) |
| BR-107 | FAIL | the three cows are not within 3 blocks of any expected stop 9 s after the summon (n=0); cause unclear, like SQ-PF-43 |
| CMP-55 | LOOK | client half, user_checks.md CMP-55 |
| FBB-41 | FAIL | iced pond middle: mined block 32026 -61 is a water source, want air; fall test thin ice still cracked=0 |
| DA-09 | FAIL | 240 net uses all SUCCESS, plants stood, no item in any of the 8 cells (no kelp, no clay); the state count regexes also miss unquoted kelp plant states (row fault) |
| DA-11 | PASS | 10 checks |
| ST-303 | PASS | world load: 109 tagged, {NONE=6, SOFT=96}, 99 trimmed, 1 air-trimmed, 7 sunk starts; no ignored warning |
| SQ-SRM-13 | PASS | 7 checks (Q0 FAIL fixed) |
| CSW-36 | FAIL | heat block fine; cold block i piece 0 (want at least 10), l 22.5 (want about 15) |
| CSW-234 | PASS | 17 checks |
| CSW-55 | PASS | no creativeelements:hot on fish (Q0 FAIL fixed) |
| CSW-56 | PASS | 7 villagers: Snowy Hood 3, Snow Fox Hat 3, leather helmet 1; health 20/20; no frost damage |
| SRM-40 | FAIL | 12000 ticks of thunder in MID_WINTER: 0 snow on all posts, none after restart; the -30 offset platform also drifted into terralith:cold_shrubland |
| SRM-41 | FAIL | snowy_plains: slab and stairs 0 snow after the storm; with SRM-40, storm snow does not build |
| FBB-40 | PASS | per chunk 8.05 to 8.35, snowy_plains 0, ice cave supports packed ice, snow block, permafrost, ice; frozen ocean 21 of 55 on plain ice. Shell HARNESS was a log-flush race: row fixed (sleep 1 before the shell) |
| CR-48 | FAIL | granite_cliffs: no wild cabbage, no wild beetroot (no listed crop in 961 chunks); beach and white_cliffs pass |

No row failed only for bot immunity (TestImmunity) in r1213b2.

locate #7 End probe, drive r1213b3 (results `perf/runs/r1213b3/sNN_res`; step 1 group B, seed 8675309, structures
on; the probe census moved to -1200 0, clear of the chunks the place test generates around 1352 56).

| id | verdict | evidence |
|---|---|---|
| PRB-END7-01 | read | `place structure minecraft:end_city` at 1352 70 56 (slot chunk 84 3): Failed to place structure |
| PRB-END7-02 | read | census 16 at -1200 0: 2949 slot chunks, 0 starts, 0 misses (end_city 1 slot, predicted no: point). Census 48: 25401 slots, 0 starts; end_city 10 slots, 9 predicted no (point), known 1, built 0; end_house 15 slots, 13 predicted no (biome), known 2, built 0. Vanilla locate: end_city at -2032 864 (1199 away), end_house at -2000 944 (1237 away). earth-fill cancelled one end_house at chunk -124 -41 (9 mound columns, limit 8) |
| PRB-ENDCEN-01 | BATCH-FAULT | group A (superflat, generate-structures=false): end_house 14 slots all predicted no (biome) |
| PRB-ENDCEN-02 | BATCH-FAULT | group A: locate end_city not found (timed out, 960 misses) |
| SQ-DNR-E-02 | BATCH-FAULT | group A: no end_house locate reply; the row needs group B |

Round 2 reruns, drive r1213b4 (second tries; results `perf/runs/r1213b4/sNN_res`). PASS 9, FAIL 4 (deferred),
INCONCLUSIVE 1 (deferred).

| id | verdict | evidence |
|---|---|---|
| SQ-BRA-02 | PASS | fresh dump (14959 blocks, errors 0): asphalt tier asphalt, soul_sand no tier 0.4, white_carpet top 0.0625 |
| SQ-BRA-03 | PASS | walkable without a tier: 0 blocks |
| SQ-IP-33 | PASS | tankard read, ash 2.3 s later; water bottle sank to y -61 |
| BR-100 | FAIL, deferred | fall now right (-59.0); the walk ends stuck at -59.0 (dist 0, want -58.0 or above); the three pigs are gone at once (No entity was found), the vanish seen in BR-107 and SQ-PF-43 |
| SQ-RPI-110 | PASS | 4 checks |
| MS-28 | PASS | villager 126 of 39233 creature picks (0.32 %); covered chunk none; 128 MCA villagers after keep |
| SQ-FGD-13 | FAIL, deferred | y 49 and lower, 4032 chunks: 0 inky cap and 0 morel singles (about 3.9 rolled chunks per form); 1 morel colony |
| SQ-SB-08 | PASS | 15 checks |
| SQ-SRM-13 | PASS | 7 checks |
| CWG-13 | FAIL, deferred | walls 0 (was 23), permafrost and cryosol rules pass; one drift column beside water at 1706 62 1448 (wet 1, max 0) |
| CR-119 | FAIL, deferred | no sugar cane at all in 997 chunks (frozen_river, snowy_beach, river and beach boxes) |
| CR-52 | PASS | jungle, mangrove and orchid swamp counts all above 0 (orange 901, wild rice 381 in orchid swamp) |
| SQ-WGE-04b | INCONCLUSIVE, deferred | the census files hold built and known starts, not a start rate, so the tower ratio look cannot be read |
| SQ-WGE-14 | PASS | 4 of 4 ruins with their own waystone 19 to 22 blocks from the locate point, on ground |

Round 3 reruns, drive r1213b5 (after build window 4, 6520ab3b9: Compat IwThinIceDestroyMixin, Elements SrmSnowfall;
rows fixed in b3862c5d3, 00a670814, f18537b37, dc72dfd16; results `perf/runs/r1213b5/sNN_res`). PASS 17, FAIL 6
(deferred), BATCH-FAULT 2 (deferred).

| id | verdict | evidence |
|---|---|---|
| SQ-TN-13 | FAIL, deferred | 19 shrapnel (want 24) with obsidian under the TNT; full-circle spread, late read 0 |
| SQ-PF-43 | BATCH-FAULT, deferred | Lootr turns the summoned chest minecart into lootr:lootr_minecart, which drops the row's tag; the row must select that type |
| CSW-11 | PASS | freezing refused, cold sleeps; night skip not driven (the row wakes the bot) |
| CSW-214 | PASS | 13 checks |
| CSW-25 | FAIL, deferred | chilly still slow -0.15 (want none); warm, hot, burning lack fast and attack-damage modifiers; survival bot cold check fails |
| CSW-40 | PASS | c40 16.64 -> 54.14 (+37.5); c40b 66.96 -> 29.46 (-37.5) |
| CSW-37 | PASS | 12 checks |
| CSW-219 | PASS | 19 checks |
| CMP-54 | PASS | 15 checks; restart part owner |
| FBB-05 | PASS | 16 checks |
| SRM-05 | PASS | 12 checks (glass reference lane) |
| SQ-ELB-32 | BATCH-FAULT, deferred | HV bot alone: line 0.54 long, never crosses the row, no shock (aim); r1213b2's crossing without shock leaves a product fault possible |
| CSW-65 | FAIL, deferred | Body 19.8 cold sleeps; CSW-11 expects cold to sleep and passes: the rows disagree, the product refuses freezing only |
| CSW-69 | PASS | R 19.91; c69b 19.91, c69a 18.10, c69c 18.86 |
| YMB-15 | PASS | TNT 5 textblock, creeper 0 |
| BR-107 | FAIL, deferred | cows stay now; a -55.0 health 8.1/10, b -55.0 (want -56.0) 9.05, c -58.72 (want -59.0) 8.1: falls hurt past the 0.5 allowance, 70-block cow a block high |
| FBB-41 | FAIL, deferred | pond 2, fall and torch now air; pond 1 beside 2 sources is air too (want a water source) |
| DA-09 | PASS | kelp cells kelp and clay, sea grass cells clay, no kelp item |
| PRB-ENDCEN-01 | PASS | group B census: 15 starts; end_house built 2, 1 miss with missReasons earth_fill 1 |
| PRB-ENDCEN-02 | PASS | end_city found at -2032 864; built checks pass |
| SQ-DNR-E-02 | PASS | group B: end_house located, chorus flame read |
| CSW-36 | PASS | heat and cold reads match the rewritten rules |
| SRM-40 | FAIL, deferred | fences and gate 7 layers, kept after restart; the wall is Immersive Weathering's snowy_cobblestone_wall, which Snow! Real Magic does not convert (0) |
| SRM-41 | PASS | 14 checks |
| CR-48 | PASS | beach and white_cliffs counts above 0; granite_cliffs info only (still no crops) |

Wave 4, drive r1213b6 (46 rows, 20 steps; build window 5 paused it at step 2, 11:07 to 11:13; results
`perf/runs/r1213b6/sNN_res`). PASS 28, FAIL 9, BATCH-FAULT 6, open LOOK 3 (owner or client).

| id | verdict | evidence |
|---|---|---|
| SQ-PS15B-10 | BATCH-FAULT | stale r1116 row: 6 of 8 snow zombies turned Frostbitten; the two left read -0.047 and -0.094 against the old -0.171 and -0.257 (speed tiers rewritten 2026-12-14) |
| SQ-PS15B-23 | FAIL | adult cow and bare zombie stand on top of 5 snow layers (y -59.375), want sunk to -59.75; tiger sinks, light mobs on top |
| PF-43 | BATCH-FAULT | group ws row (old jars, census world, jar swap): no fixtures on a fresh superflat |
| SQ-CWG-06 | PASS | camp ruin meta located; meteorite pyramid Generated with its punch line; earth-fill lines |
| SQ-PSM-02 | PASS | tower_siege probe lines: part box towers 2, vehicles 4 (trebuchet) |
| SQ-PSM-03 | PASS | only illagers inside the tower; mobcap reply not logged |
| SQ-TER-01 | PASS | world load 109 tagged, 99 trimmed (95 before), 1 air-trimmed, 7 sunk |
| SQ-WGE-00 | FAIL | harness ALL PASS, JSON_OK, DIFFS_EMPTY; changelog lint warns on unreleased.md (bullets over 300 characters, lines 47, 57, 97, 120, 134): a doc fix |
| SQ-WGE-00b | PASS | 1514 swaps in 117 templates; 0 worldgen problems; waystone_ruins weight 1; 38 moobloom spawn rules |
| SQ-WGE-06a | PASS | 4 checks |
| SQ-WGE-06c | PASS | 11 checks |
| SQ-WGE-01a | PASS | shadowlands 0.75, result 14.16 %; crystal_peaks 3, void_barrens 2 |
| SQ-WGE-02a | PASS | searchTimeoutSeconds default 120 |
| SQ-WGE-02b | PASS | no timeout line; fortified camps/ruins answered |
| SQ-WGE-02c | PASS | mansion timed out after 5 s; no lag line |
| SQ-WGE-03a | PASS | undead_castle plains/taiga True, highlands False; override 24,800,400 |
| SQ-WGE-04a | PASS | 8 hand weights; weights and estimates as listed |
| SQ-WGE-05a | PASS | frequency 60, forceSpawnInVillages; 0 lone waystones over 256 chunks |
| SQ-WGE-06d | LOOK | village layouts across two restarts (owner) |
| SQ-WGE-12 | BATCH-FAULT | stale r1103w row: capture from another row, place commands in the old creativeengineering:meta namespace |
| SQ-WGE-16 | PASS | 1 check |
| CSW-29 | PASS | grace 71880, 67020, 66960 after the rejoin |
| CSW-02 | FAIL | effects cold then freezing, no chilly read (the body falls fast, see CSW-24) |
| CSW-22 | BATCH-FAULT | sampling: plains columns are cave biomes at y -60 and the lush grid held no lush_caves cell; dripstone 31 of 31 and the y32/y-16 depth reads right |
| CSW-24 | FAIL | drift factors right; bare Body falls about 4.6 a second (37.4 -> 28.1 in 2.0 s), want about 1.6 |
| CSW-28 | PASS | 8 checks |
| CSW-43 | PASS | acclimation 6.18, 6.16 after death, 2.82 after a snow day |
| CSW-61 | PASS | ice under the top 25 vs 4 by the campfire |
| CSW-62 | PASS | 7 checks |
| CSW-15 | BATCH-FAULT | stale: the chameleon is removed by design (NoChameleon, CS-116) |
| CSW-54 | FAIL | world freezing: chicken no level effect (want cold), wolves only chilly (want freezing), wild wolf not hurt |
| CWG-12 | PASS | share ok (0.723); pile histogram to 24 layers; shapes owner |
| FBB-13 | FAIL | natspawn lists no minecraft:stray (frostbitten 14, skeleton 29) |
| SRM-26 | PASS | 14 checks |
| MS-30 | FAIL | covered chunk at midnight also spawns allay (74), want none (allay_daylight); open chunk 255 |
| SQ-EF-06 | PASS | 2 of 2 undead castle lines kept |
| SQ-EFB-03 | FAIL, unclear | recount differs from logged earth-fill lines (aquacultures_cod base water 18 -> 0, witch_hut over6 5 -> 0); deepslate_cabin over6 21 kept |
| SQ-EFB-04 | LOOK | client side view (owner) |
| SQ-EFB-08 | PASS | 11 checks |
| SQ-EFB-09 | FAIL, likely sampling | badlands square 0 of 87 badlands starts; volcanic_peaks 9 of 100 |
| SQ-EFB-21 | PASS | 19 checks |
| SQ-WGE-01b | LOOK | End share sample has no verb (owner or SQ-WG30-E03) |
| SQ-WGE-09 | PASS | 4 Overworld not-found lines first, then the Nether locates answer |
| SQ-WGE-11 | PASS | 10 meta starts, 0 wrong; decides lines for the siege camp and plain meteorite |
| MS-35 | PASS | end_tower box pool pillager, vindicator, evoker, illusioner, witch |
| ST-240 | BATCH-FAULT | the undead_castle locate timed out after 120 s, placeholders unset |

Rerun drive r1213b7 (build window 5 Compat fix; rows fixed in 672678f4b; 15:33 to 15:43). PASS 3, FAIL 1 (deferred).

| id | verdict | evidence |
|---|---|---|
| FBB-41 | FAIL, deferred | pond 1 (beside 2 open water sources) still air after mining the thin ice, want a water source; the build window 5 fix did not change it |
| SQ-ELB-32 | PASS | all checks (rewritten row) |
| CSW-65 | PASS | all checks (rewritten row) |
| SQ-PF-43 | PASS | the Lootr minecart reads LootTable minecraft:chests/abandoned_mineshaft twice; profile part not driven |
- 2026-12-14 15:50 wave 5: client booted to serving (r1213b8cap) and was stopped before batch 1 for build window 6 (Elements CSW-54 fix, Worldgen FBB-13 stray condition); every wave 5 batch runs on the build window 6 jars.

Wave 5, client block r1213b8 (run_captures.py serve, fullscreen, world r1213b8cap, build window 6 jars; qclient_list
over 18 of 20 batches, 16:00 to 16:25; results `perf/runs/r1213b8/client/<batch>_res`; 131 owner shots under
`test_captures/judgement/qrun_*_res/`). PASS 2, FAIL 6, HARNESS 1, owner LOOK 33, not run 4.

- PASS: CQ-YMB-03, CSW-35.
- FAIL, likely test or setup: FBB-01b (look target is not the Frostbitten), FBB-10b (target is not the icicle), CQ-RE-01
  (`use`: no block targeted, twice), FBB-03b (the JEI search returns nothing, n 0), IP-64 (JEI shows the command blocks
  and minecraft:barrier: the capture world is creative with op, which lists operator items; the row wants them hidden).
- FAIL, product: CSW-44 (minecraft:diamond_boots tooltip reads "Cool clothing" (6)).
- HARNESS: CQ-IP-64 (srv> lines: needs a pair run).
- Owner LOOK (shots): CMP-53, CQ-CSW-50, CQ-CSW-99, CQ-ELB-01, -07, -16, -24, -45, CQ-IP-62, CQ-JC-02, -03, CQ-JW-02,
  CQ-OXD-01, -05, -10, -27, -36, -44, -46, -47, -48, -49, -50, -51, CQ-YMB-09, CSW-30, -31, -32, -33, -51, -53b,
  FBB-07b, YMB-05, YMB-14.
- Not run: the two pair batches (r1211/client_pair.qb 2 rows, r1205/C3_pair.qb 1 row; they need `qrun.py pair` with
  their own server) and CQ-JT-01 (no row in any batch).

Server rerun drive r1213b9 (build window 6 jars; rows fixed in 3d99de635 and after; 16:55 to the owner's wrap-up).
Stopped at the step 3 boundary on the owner's wrap-up request; step 4 had begun its boot, so it shows `failed` and
reruns on resume. Resume point: `qrun.py drive resume r1213b9`, steps 4 to 9 left (CSW-02, CSW-24, CSW-54, FBB-13,
MS-30, SQ-EFB-03, SQ-EFB-09, ST-240).

| id | verdict | evidence |
|---|---|---|
| SQ-PS15B-10 | PASS | all checks (rewritten row) |
| SQ-PS15B-23 | FAIL | adult cow and tiger now sink to -59.75 (right); the bare zombie turned Frostbitten and stands on top at -59.375, want -59.75 |
| SQ-WGE-12 | PASS | all checks (rewritten row) |

- 2026-12-14 run end: no game JVM up (game_jvms.sh empty); RUNNER.md released.
