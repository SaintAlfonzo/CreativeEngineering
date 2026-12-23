# Scratch run 2026-12-22 (r1222): followups of the 2026-12-15 to 2026-12-22 runs

Queued, not run. Prepared 2026-12-22 by the followups session (scope A to E: code fixes, batch-fault repairs, missing
rows, doc corrections, this queue). The run starts only when the owner asks (skill `scratch-test`). Prep record:
[ledger.md](../../perf/runs/r1222/ledger.md), agent rules [agent_rules.md](../../perf/runs/r1222/agent_rules.md).

## 0. Performance capture

Bulk run: `tools/perf/session/perf_session.sh start r1222` before the first boot, JFR on, `report` without `--prune`
at the end (run default 4).

## 1. Scope

Taken: every row the prep changed or wrote.

| Part | What | Ids |
|---|---|---|
| A | product fix SQ-NE-08 (Creative Delight); six FAIL rows found to be batch faults and repaired | CSW-87, SQ-NE-08, SQ-NE-01, SQ-FGD-20, SQ-CAT-07, SQ-TER-06; pair CQ-SRM-04 |
| B | repaired batch-fault rows | PF-43, SQ-EF-08, SQ-FSD-05, SQ-WG30-E03, SQ-EFB-21, SQ-MELT-P2, SQ-IP-50, SQ-NP-01, SQ-NW-05; pair SQ-TSY-01; own launches FBB-35, CQ-FBB-35b, FBB-36, CQ-BUG-02, CQ-CPT-02 |
| C | new rows in `tools/scratch_query/batches/r1222/` (91) and rows named by a TODO `queue` or reworded in place | c1a_worldgen 6, c1b_blocks 10, c2_crops 31, c3_kitchen 25, c3b_kitchen 11, c4_ui 5, c5_server 3, c5_client 17 (CQ-WGP-01 superseded); SQ-GAP-08, SQ-MG-16, SQ-MG-24, CQ-GAP-02 |

Not taken:
- Owner rulings pending (the brief's skip list, plus SQ-PS15B-11 and SQ-PS15B-16 on `blockrunner #26`): no row
  changed for them.
- Of the 247 writeup ids r1219 listed as having no server row, about 70 already have a row under another id
  (`@from`, title or pass text; [aliases.csv](../../perf/runs/r1222/aliases.csv)). r1219's `scope.py` matched ids
  only. These rows were not changed and are not queued. The rest of the 247: stale tests, owner looks, client-only
  tests, and perf-suite steps (STRS-30, -32, -35, -36, -40). Each is named per id in the ledger.
- FBB-36 waits for a Minecraft 26.4 client jar on the machine. SQ-EFB-16 needs a new square from an earth-fill-on
  census. PF-44 needs a rewrite (the Workspace fixture is gone).

## 2. Tools

`qrun.py drive` for the server plans; `run_captures.py serve` plus `qrun.py client` for the client list; `qrun.py pair`
for the pairs. Plan builder [mkplan.py](../../tools/scratch_query/batches/r1222/mkplan.py) (a copy of r1219's).
Client launch recipes: `tools/scratch_query/batches/r1218/client_end.sh` (`dh`, `cpt02`) and the
`r1212fbb/client.qb` header (bare Frostbitten serve).

## 3. Jars

| Jar | mods/ | build/libs | Rows |
|---|---|---|---|
| creativedelight-1.1.0 | 1.1.0+307f30d8a.dirty-19bb49.2612221337 (installed 2026-12-22 13:56) | same | SQ-NE-08 and every food row |
| creativeatmosphere, creativecommon, creativecompat, creativeloot, backportedPowerGrid | installed 2026-12-17 to 2026-12-19 | rebuilt 2026-12-19 05:48 from 307f30d8a, not installed (`jarstamp.py pending`) | prep_srv.sh swaps the newer build jars in; record the stamps at preflight |

## 4. Order

Estimates: `mkplan.py` charges 4 min per boot plus each row's median earlier wall time (90 s for a row that never
ran), so the new rows count low. The agents' dry runs are added beside it.

| Step | Plan | Rows | Estimate |
|---|---|---|---|
| 1 | rehearsal `server_all.plan.rehearse.json` (short rows that never passed) | 81 | 3.5 to 4.5 h (34 boots) |
| 2 | `qrehearse.py perf/runs/r1222/server_all.plan.json --rest r1222reh`, then the rest of server_1 and server_2 | 28 at most | about 1 h |
| 3 | worldgen_1 (fresh worlds) | 10 | 1 to 2.5 h (c1a sections: 6 fresh worlds) |
| 4 | long_1 (NW-21 pregen at density 4, ST-335 End pregen, SQ-EFB-21, SQ-TER-06) | 4 | 1.5 to 2.5 h |
| 5 | client list [client_list.txt](../../perf/runs/r1222/client_list.txt) on one plain launch | 16 | 20 to 40 min |
| 6 | own launches [client_own.txt](../../perf/runs/r1222/client_own.txt) (FBB L3, L4; CQ-BUG-02; CQ-CPT-02; FBB-36 deferred) | 4 | about 40 min |
| 7 | pairs [client_pair_list.txt](../../perf/runs/r1222/client_pair_list.txt) | 3 | about 45 min |
| 8 | fix stage (owner, 2026-12-22 23:40): batch faults left after the run (second faults, not-simple ones) and simple behavior fixes (documented behavior, small change, no ruling pending), then a retest drive of every fixed row | all open non-ruling rows | 1.5 to 3 h |

Total about 10 to 13 h unattended. Prescreen of the full plan: 55 steps, 0 likely, 16 risk (live config edits with a
watcher waitlog; shared waitlog text in rows of different sections), 0 stale
([prescreen_server_all.txt](../../perf/runs/r1222/prescreen_server_all.txt)). Free disk at prep: 37 GB.

Start (when the owner asks; claim [RUNNER.md](RUNNER.md) and run the B1 preflight first):

```
python3 tools/scratch_query/qrun.py drive start r1222reh --plan-json perf/runs/r1222/server_all.plan.rehearse.json
```

## 5. Row map

TODO rows and their test ids are in the `log` lines dated 2026-12-22 ("r1222 prep") of each row; per-id outcomes in
the ledger.

## 6. After the run

Judge (scratch-judge per RES dir), write back per B5, owner looks to the owner with shot links. The doc text the prep
found stale (cold_sweat.md CSW-87 lines, fungi_delight.md 2.3, structure_tuning.md 3.30, can_parity.md CP-31, food.md
FO-30, alcohol_part_b.md VB-94, vintage_delight.md VTD-26, blockrunner.md BR-67, mob_spawns.md MS-09) is corrected
at plan finish once the run confirms it.

## 7. Run notes

- 2026-12-22 prep: queued. No boot.
- 2026-12-22 14:23 run started at owner request. RUNNER.md claimed. Preflight: `check_all.py --fast` 87 run, 0 failed
  (first pass flagged only the RUNNER.md claim as dirty_tree); `game_jvms.sh` empty; 39 GB free, `qclean.py --old
  --need 35` found nothing to delete (need met). Jars: `jarstamp.py pending` lists the 5 jars of section 3 (built
  307f30d8a 2612190548, not installed); prep_srv.sh swaps them in.
- 14:30 perf session `r1222` opened (collector pid 3761982). Rehearsal drive `r1222reh` started
  (`server_all.plan.rehearse.json`, 81 rows, 34 steps, ETA 17:51); check-in timer `scratch-check-r1222reh`
  (every 5 min, stall 10 min). The driver runs as this session's background task (not a systemd unit): if the
  session dies, `qrun.py drive resume r1222reh`.
- 15:56 r1222reh finished, 34/34 steps (85 min, under the 3.5 h estimate). Raw: PASS 41, FAIL 30, LOOK 7, HARNESS 3.
  Most FAILs are c2/c3 rows that never ran before. 16:00 four scratch-judge agents, one owner per `.qb`: (1) RD, S1_portal,
  S2_nests_golden, ip2, csw_new, c5_server; (2) c1b_blocks; (3) c2_crops; (4) c3_kitchen, c3b_kitchen. Simple fixes go
  to `perf/runs/r1222reh/rerun.txt`.
- 16:05 decision: `long_1` (step 4) runs now as drive `r1222long` (systemd user unit `r1222long-drive`, timer
  `scratch-check-r1222long`), ahead of steps 2 and 3, so judging does not idle the machine; its files (EFB, TER,
  c1a_worldgen) are not judge-owned. Step 2 waits for the judges and for this drive. 33 GB free.
- judge c1b_blocks: BF-FIX IP-48: bots started 1.2 below the lava surface and sank -> start y -60.3 as @commands say.
  BF-FIX MJ-10: regex `Slot:4,` vs byte tag `Slot:4b` -> `Slot:4b,id`. BF-FIX R4-11: log-wide `color:` count included
  pre-wash reads -> expect `leather_camera_bag*1{display:{}}`. POT-16 FAIL product (silt pot with rooted dirt takes only
  the poppy; seeds, sapling, cane, cactus refused; SiltPotSoilMixin applied) plus count fix `filled.true >= 5`. IP-55
  BATCH-FAULT not simple (warped toad and ghast gone within 10 s; ghast killed by creativeatmosphere.hypothermia; toad
  cause unproven). UPW-02 owner LOOK (client chat line). Rerun list: IP-48, MJ-10, POT-16, R4-11.
- judge RD/S1/S2/ip2/csw_new/c5_server: PASS SQ-NE-08 (product fix confirmed), CSW-87, SQ-CMP-76 (looks filled
  --text). Owner LOOK SQ-NP-01 (client portal walk), SQ-IP-50 (both cubes y -60.0; "larger one swims" has no check).
  BF-FIX SQ-CAT-07: summons with fake Owner then `data modify` re-owning made the cats' ledger inert -> summons without
  Owner (unproven; if still inert, product question on admin owner change). BF-FIX SQ-OM-06: rain never reaches y -60
  on superflat -> pens at y 69/70. SQ-OM-05 FAIL needs ruling: open warm wine spot (one magma block) reads Brewin
  climate kind 0 (want 4), rate 100 % (want 75 %, VB-76); cellar warm spot passes; suspect `BnCHeatSources.climate`
  via `BlockHeat.at` uses outdoor base. Rerun list now: SQ-CAT-07, IP-48, MJ-10, POT-16, R4-11, SQ-OM-06.
- judge c3_kitchen/c3b_kitchen: BF-FIX AL-91 (refused item on a filled coaster takes the top item off -> refusal on a
  third, empty coaster), AL-83 (honey bottle ends as glass_bottle slot 7, not slot 6), BBQ-24 (stack read lacks the
  flavor +2 -> compare the bot's sat after eating), RP-06 and RW-03 (`uses` does not list IE machine recipes -> rdetail),
  KT-27 (cdevtest drops double quotes -> single-quoted NBT), VB-93 (sugar still feeding -> count 1 to 64). FAIL product:
  FO-31 (salt + cooked beef: no grid recipe; popcorn and bread salt fine), RE-29 (wooden water bucket refused by
  create:fluid_tank, use=PASS, tank empty; basin accepts). BATCH-FAULT not simple, need rulings: AL-41 (kegs by furnace
  and bonfire never Warm, FermentTime 0; ambient keg temperature unproven), RC-70 (doc says rose gold block,
  code uses ingot; arc recipes unreadable by devtools), RW-18 (river planks swap trigger unknown).
- judge c2_crops: PASS VTD-24 (look filled). BF-FIX CR-76 (attached stem needs `facing=east,east=true`), CR-99 (samples
  at y -60 under the underground level -> y 70), VD-43 (stick control consumed -> wooden sword; cause unproven), VTD-52
  (regex wanted garlic; cheese-only per item_merges.md 2.15 ruling, vintage_delight.md:809 stale), VTD-85 (`jam|jelly`),
  VTD-84 (truncated slot `peanut|\+1`; container check made a LOOK), VTD-53 (composter level 0 always takes the first
  item -> start level 1), VD-33 (mobs gone at interact; NoAI and presence diagnostics; cause unproven), NE-14 (unpack
  ids `*_egg_from_crate`). BATCH-FAULT not simple: VTD-35, VTD-10 (rdetail has no `getProcessingTime` getter,
  TestData.java NUMBER_GETTERS: tool change; VTD-10 behavior checks pass). Needs ruling: ROLL-25 (golden roll stacks
  16 per stack_sizes.json; roll_delight.md:144 says 64), MND-42 (29 drop pools vs doc 27; bats drop wings 50 % without
  a knife per MND-30, MND-42 text says none).
- 16:45 all four judges done. Rerun list `perf/runs/r1222reh/rerun.txt`: 22 ids.
- 16:55 SQ-NP-01, SQ-IP-50, UPW-02 judged OWNER (client looks) so `qrehearse.py --rest` could run. Step 2 plan
  `perf/runs/r1222/step2.plan.json`: `server_all.plan.rest.json` (54 rows) plus `rerun_reh.plan.json` (22; 21 already in
  the rest), minus the long_1 and worldgen_1 rows = 41 rows, 25 steps; prescreen 0 likely, 7 risk. Starts as drive
  `r1222s2` when r1222long ends. Product FAILs not rerun: FO-31, IP-55, MND-42, RE-29, ROLL-25, SQ-OM-05.
- 17:09 r1222long finished 4/4 (65 min): PASS NW-21, SQ-EFB-21; owner LOOK ST-335 (End spike fly-over); FAIL SQ-TER-06
  (all three "kept" placements `Failed to place feature`, amethyst counts 0) -> scratch-judge agent.
- 17:11 drive `r1222s2` started (`step2.plan.json`, 41 rows, 25 steps, ETA 21:41; unit `r1222s2-drive`, timer
  `scratch-check-r1222s2`).
- judge r1222long: BF-FIX SQ-TER-06: 4 of 5 geode places failed (sphere hits water at fixed y 34), all three kept spots
  among them -> each kept spot placed at y 34, 28 and 22; the placed geode (104,34,-72) shows the moved half works.
  Rerun list `perf/runs/r1222long/rerun.txt` (runs with step 3). ST-335 OWNER (fly-over; positions in
  `perf/runs/r1222long/s01_res/rows/ST-335.shell.txt`).
- 17:25 step 3 plan `perf/runs/r1222/step3.plan.json`: worldgen_1 (10 rows) plus SQ-TER-06 rerun, 10 steps; prescreen
  0 likely, 5 risk. Starts as drive `r1222wg` after r1222s2.
- 18:50 owner: wrap up gently. `qrun.py drive stop r1222s2` -> stopped 18:59 after the current row (resumable:
  steps 23 to 26 unrun, DDP-13, KT-15, KT-27, VB-93, VB-98, SQ-OM-06, POT-16). Step 8 (blockcut.qb PF-43, `@@modset
  release_130`) failed its boot: Oceanic Delight, Golden Food and Tempad found no `*_upstream` donor in srv/ (crash
  `perf/runs/r1222s2/s07/srv/crash-reports/crash-2026-12-22_18.12.10-fml.txt`); environment fault, not product, PF-43
  deferred. Timers stopped, perf session r1222 closed and reported: [summary.md](../../perf/sessions/r1222/summary.md).
- 19:05 judge r1222s2 (no edits): PASS SQ-GAP-08, SQ-MG-24 (text); OWNER SQ-MG-16 (client half); second faults CR-76
  (attached stem reverts without a melon), VD-43 (regex misses `{Damage:0}`; block stayed mature, product fine), VD-33
  (selector found no mobs), RP-06 (no part=results line); batch faults SQ-MELT-P2, SQ-NE-01 (no egg held), MB-97
  (natspawn chunk unloaded), MB-98 (landed in ocean), AL-80 (tickwarp overlap); AL-41, RC-70, RW-18 wait for rulings.
- Not run: steps 3 (worldgen_1 + SQ-TER-06 rerun, `perf/runs/r1222/step3.plan.json`), 5 to 7 (client list, own
  launches, pairs), the rest of step 2. Resume: `qrun.py drive resume r1222s2`, then step 3 and the client steps.
- Write-back: one `todo.py log` on each of 52 TODO rows mapped from the tested ids; new rows seasoning #39 (FO-31),
  engineering-recipes #7 (RE-29), generators-and-tests #84 (rdetail and uses gaps); detail logs on blocks/flower-pots
  #11, alcohol/pack #2, largecontent/mod-additions #39, creativedelight/members #51, items/item-physics #7. Tier `+`
  marks not set (left for the doc pass). c3/c3b kitchen ids (AL-, KT-, BBQ-, RW-, RE-, VB-, PB-, CP-, HNH-, DDP-) have no
  TODO row: results only here. New gotchas added (release modset donors, rdetail limits, composter level 0, superflat
  rain floor, tickwarp overlap).
- 22:39 owner: continue (resume the run). Perf session `r1222b` opened (r1222 was closed). 25 GB free, `qclean --old`
  found nothing. PF-43 put in `perf/runs/r1222s2/drive/skip.txt`: the deployed 1.3.0 jars look for per-mod donor folders
  (`oceanic_upstream`, `tempad_upstream`), the pack now keeps donors in one `upstream/` folder; a qmodset change (old
  layout links for release sets) is needed first. `drive resume r1222s2` as unit `r1222s2-resume`, timer restarted.
  Then step 3 (`step3.plan.json`) and the client steps 5 to 7.
- 23:00 r1222s2 finished (resume, 4 steps): PASS DDP-13, KT-15, KT-27, VB-93, VB-98, SQ-OM-06 (reruns of the
  batch-fault fixes pass); POT-16 FAIL product again (plants not placed; the count fix holds).
- 23:01 drive `r1222wg` started (`step3.plan.json`, 11 rows, 10 steps, ETA 03:03; unit `r1222wg-drive`). Client steps
  5 to 7 written as `tools/scratch_query/batches/r1222/client_r1222.sh` (jars, list, dh, cpt02, fbb, pairs), to run
  after it.
- 23:40 owner: add a final stage after the run's tasks: batch fixes and simple behavior fixes, then retests (step 8
  in section 4). Candidates so far: batch CR-76, VD-43, VD-33, RP-06, MB-97, MB-98, SQ-MELT-P2, SQ-NE-01, AL-80, IP-55;
  tool PF-43 (release modset donor folders), rdetail processing time (VTD-10, VTD-35); behavior POT-16 (silt pot
  plants), FO-31 (salt + cooked beef), RE-29 (fluid tank + wooden bucket). Rulings stay open: SQ-OM-05, ROLL-25, MND-42,
  AL-41, RC-70, RW-18, VTD-52, AL-91, SQ-IP-50.
- 00:16 r1222wg finished 10/10 (75 min). Non-PASS: SQ-NW-05, ST-133 HARNESS; SQ-EF-08 (forceload timeout), ST-198,
  ST-320, VD-06, SQ-FSD-05, SQ-TER-06 FAIL; ST-135, CR-111 LOOK; SQ-WG30-E03 to check -> scratch-judge agent.
- 00:17 client steps started: `client_r1222.sh` as unit `r1222c-client` (output `perf/runs/r1222c.out`, results
  `perf/runs/r1222c/`); jars frozen in `perf/runs/r1222c/jars/`.
- 00:20 step 8 code work started early (session role impl): agent on POT-16, FO-31, RE-29 and rdetail processing time,
  `nice -n 19` builds, no install. Batch repairs of the second-fault rows wait for the worldgen judge (c2_crops owner).
- judge r1222wg: PASS ST-135, CR-111 (n>=1 per kind; the 3x rate is not proven by counts). BF-FIX SQ-EF-08 (289-chunk
  forceload over the 256 cap -> -120..+119), SQ-FSD-05 (house boxes past the forceload -> margin forceloads), SQ-NW-05
  (castle is the anchor of meta/fortified_ruins), ST-198 (witch hut logs no earth line by design: expect dropped),
  ST-320 (marker grid missed the ruins -> spawnbox at a logged part), ST-133 (unreachable `len(off)>=8` guard), VD-06
  (dandelions over 16 boxes, 240 x 240); queued in `perf/runs/r1222wg/rerun.txt`. SQ-TER-06 second fault (9 of 9 kept
  geodes failed to place) -> step 8 (probe-driven geode grid). SQ-WG30-E03 FAIL needs ruling: both End biomes findable
  but the solver notes them (crystal peaks aimed 10.14 % got 7.01 %, void barrens 7.43 % got 7.865 %); biome_tuning.md
  2.1 says no note.
- 00:25 PF-43 tool fix: `qmodset.py` gets `upstream = "legacy"` (the merged upstream/ plus the per-mod `NAME_upstream`
  folders of LEGACY_UPSTREAM, links to the instance's upstream/ jars); `modsets/release_130.toml` sets it. Checked by a
  `trees()` call on a scratch dir (11 folders made). PF-43 queued in `perf/runs/r1222/rerun_step8.txt`. Step 8
  batch-row repair agent started (c2_crops, c3_kitchen, c1b_blocks, MELT, C2_nests, TER). Client list at batch 9 of 16,
  no crash.
- 00:35 step 8 code: POT-16 fixed in `SiltPotSoilMixin.java` (Twigs `SiltPotBlock.use` returned CONSUME for every item
  but a flower or shovel on a filled pot -> HEAD inject passes other items on the top face); creativecompat-1.1.0.jar
  built 00:22. Devtools `TestData.java`: `getProcessingTime` in NUMBER_GETTERS, IE sawmill `secondaryOutputs` and
  `secondaryStripping` in rdetail results; creativedevtools-1.0.0.jar built 00:22. `check_all --fast --changed --code`
  0 FAIL. Not installed (prep_srv swaps build jars in). FO-31 and RE-29 are batch faults, not product: FO-31 used
  `salt:salt` (merged into vintagedelight:salt_dust, item_merges.md 2.9); RE-29 hand-filled a Create tank (Create 0.5.1
  allows that only in creative; RE-29 never names a tank) -> row changes sent to the repair agent.
- 00:50 repair agent done: 15 rows repaired or confirmed (CR-76 melon first; VD-43 `{Damage:0}`; VD-33, MB-97, MB-98,
  IP-55 lost their mobs to `spawn-animals=false` -> section prep `spawn-animals=true spawn-npcs=true`, MB rows a creative
  bot (spectator spawn refused); AL-80 warps 8001/8002 and four campfires; SQ-MELT-P2 `MID_WINTER`; SQ-NE-01 empty-hand
  use pops the egg (held egg goes into the nest); SQ-TER-06 `zfw geode 36`; FO-31 salt dust; RE-29 tank step dropped).
  Step 8 plan `perf/runs/r1222/step8.plan.json`: 24 rows, 20 steps, prescreen 0 likely. `after_client.sh` (unit
  `r1222fx-chain2`) starts drive `r1222fx` once `r1222c-client` ends; prep_srv swaps in the 00:22 compat and devtools
  builds.
- 01:05 client steps done (00:17 to 01:05): client list 16 rows on two launches (CQ-LNG-01 FAIL: no JEI recipe screen
  opened; the rest LOOK or PASS), CQ-BUG-02 (Distant Horizons) and CQ-CPT-02 LOOK (upstream link restored), pairs
  CQ-SRM-04 and CQ-FTW-01 LOOK, SQ-TSY-01 FAIL (no `[trade sync] sent` line in 180 s). FBB-35, CQ-FBB-35b not launched:
  script bug (`creativedevtools` dropped twice, the second `--drop` refused) -> fixed, they run after step 8. No client
  crash. scratch-judge agent on the client results.
- 01:05 drive `r1222fx` (step 8 retest, 24 rows, 21 steps) started by `after_client.sh`; timer started.
- 01:10 judge r1222c (client): PASS CQ-ATC-01, CQ-FCB-01, CQ-RW-28, CQ-PET-17, CQ-CPT-02; OWNER CQ-ATC-02 (empty JEI
  trim result slots for some modded armor: owner question), CQ-BBQF-02, CQ-CBW-01, CQ-CFS-01, CQ-CTM-01, CQ-CUP-01,
  CQ-FCB-02, CQ-POT-01, CQ-STC-01, CQ-BUG-02 (shots in `test_captures/judgement/`). BF-FIX CQ-LNG-01 (plain tipped
  arrow has no JEI page -> category creativebrewing:tipped_arrows), CQ-CMP-71 (hover lost before the shot -> `shot
  NAME hover=x,y`), CQ-GAP-02 (wrong JEI tab -> vinery:grape_planting), SQ-TSY-01 (sync lines logged at join, before the
  row window -> bootexpect), CQ-SRM-04 (walk 50 stopped 2.5 blocks short -> 66). CQ-FTW-01 not simple (camera in sky /
  floating chunks; needs a probe for open cave air). Client reruns and FBB launches run after r1222fx: `after_fx.sh`
  (unit `r1222c2-chain`, `client_r1222.sh fbb rerun`).
- 03:40 judge r1222fx (step 8, 24 ids): PASS 17 (POT-16 code fix confirmed, FO-31, RE-29, PF-43 boot fixed, IP-55, VTD-10, ...), BATCH-FAULT 6 (ST-320 fixed and queued; SQ-MELT-P2, MB-98, SQ-EF-08, SQ-NW-05, SQ-TER-06 second faults needing probes), OWNER 1 (MB-97: moobloom spawn data sums to 100 percent in skylands spring, mooblooms.md 4.9 says 75). PF-43 numbers to record in perf.md 11.4 (cut_woods_left 0, everycomp_states_removed 27490).
- 04:05 judge r1222c2 (client fbb + reruns): PASS 5 (CQ-FBB-35b, CQ-LNG-01, CQ-CMP-71, CQ-SRM-04, SQ-TSY-01), OWNER 2 (FBB-35 offline warning and magenta fallback look; CQ-GAP-02 seasoning hover not captured). CQ-SRM-04 @pass corrected (shape_top is the outline shape).
- 04:15 r1222fx2 (ST-320 rerun, 03:54 to 04:12): PASS (Philip's part named in the meta line; with spawnBoxes off the tower part keeps its own mod's pillager list, no box).

## 8. Final verdicts

Drives r1222reh, r1222long, r1222s2, r1222wg, r1222fx (step 8 retest), r1222fx2 and client steps r1222c and r1222c2; a later result
replaces an earlier one (CQ-R1210C-RESET housekeeping rows not counted). 132 ids, after the owner's rulings of 2026-12-23: PASS 112, BATCH-FAULT 9, FAIL 3,
OWNER 7, LOOK 1.

FBB-36 was not run (deferred: no 26.4 client jar). Open batch faults needing probes: SQ-MELT-P2, MB-98, SQ-EF-08,
SQ-NW-05 (possible product), SQ-TER-06, CQ-FTW-01. AL-41, RC-70 and RW-18 are ruled (below) and stay BATCH-FAULT until rerun.
The question and look lists below are as asked; the rulings subsection answers them.

### Owner questions

- MB-97: moobloom spawn data sums to 100 percent in `terralith:skylands_spring`, mooblooms.md 4.9 says 75. Which is right?
- CQ-ATC-02: some modded armor has empty JEI trim result slots ([coast](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-ATC-02_coast.png), [wild](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-ATC-02_wild.png), [spire](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-ATC-02_spire.png), [snout](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-ATC-02_snout.png), [netherite_upgrade](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-ATC-02_netherite_upgrade.png)). Intended?
- SQ-IP-50: both cubes rest at y -60.0; "the larger one swims" has no check. What rule should pass it?
- SQ-OM-05: open warm wine spot reads climate 0 (VB-76 wants warm).
- ROLL-25: stack 16 in code, 64 in roll_delight.md.
- MND-42: 29 drop pools vs 27 in the doc; bat wings without a knife.
- AL-41: keg ambient temperature.
- RC-70: rose gold block vs ingot.
- RW-18: how to trigger the river planks swap.
- SQ-WG30-E03: solver notes crystal peaks and void barrens, biome_tuning.md 2.1 says no note.

### Owner looks

- SQ-MG-16: client half of the splashing recipes.
- SQ-NP-01: client portal walk (NP-05 travel half).
- ST-335: End base-over-void fly-over (positions in `perf/runs/r1222long/s01_res/rows/ST-335.shell.txt`).
- UPW-02: the chat line on a client.
- CQ-BBQF-02: hotbar sparkle: [hotbar](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-BBQF-02_hotbar.png), [tooltip_cumin](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-BBQF-02_tooltip_cumin.png).
- CQ-CBW-01: board colors, facings, counter height, JEI planks: [counters](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-CBW-01_counters.png), [facings_top](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-CBW-01_facings_top.png), [jei_oak](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-CBW-01_jei_oak.png), [jei_spruce_a](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-CBW-01_jei_spruce_a.png), [jei_spruce_b](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-CBW-01_jei_spruce_b.png), [row_front](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-CBW-01_row_front.png).
- CQ-CFS-01: raised oven: [front](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-CFS-01_front.png), [held](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-CFS-01_held.png), [joint](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-CFS-01_joint.png), [outline](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-CFS-01_outline.png), [side](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-CFS-01_side.png).
- CQ-CTM-01: glass frames and barriers: [angle](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-CTM-01_angle.png), [front](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-CTM-01_front.png).
- CQ-CUP-01: bowl, water bucket only, no cup row: [beef_stew_copper_pot](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-CUP-01_beef_stew_copper_pot.png), [copper_pot_recipe](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-CUP-01_copper_pot_recipe.png), [jar_uses](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-CUP-01_jar_uses.png), [search_cup](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-CUP-01_search_cup.png).
- CQ-FCB-02: jar counts, boards, icons: [jars_close](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-FCB-02_jars_close.png), [placed](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-FCB-02_placed.png).
- CQ-POT-01: both halves drawn, large pot lilac height: [above](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-POT-01_above.png), [front](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-POT-01_front.png).
- CQ-STC-01: tint per season: [early_spring](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-STC-01_early_spring.png), [mid_autumn](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-STC-01_mid_autumn.png), [mid_summer](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-STC-01_mid_summer.png), [mid_winter](../../test_captures/judgement/qrun_r1222_c5_client_res/CQ-STC-01_mid_winter.png).
- CQ-BUG-02: sea drawn by Distant Horizons: [north](../../test_captures/judgement/qrun_r1216b_bugs_client_res/CQ-BUG-02_north.png), [south](../../test_captures/judgement/qrun_r1216b_bugs_client_res/CQ-BUG-02_south.png).
- FBB-35: offline warning and magenta fallback: [shot](../../test_captures/judgement/qrun_r1222c2/FBB-35_assets_offline.png).
- CQ-GAP-02: hover a seed for the seasoning line by hand (not captured): [seeds](../../test_captures/judgement/qrun_r1222c2/CQ-GAP-02_grape_seeds.png), [copper pot](../../test_captures/judgement/qrun_r1222c2/CQ-GAP-02_copper_pot.png), [Grape Planting](../../test_captures/judgement/qrun_r1222c2/CQ-GAP-02_jei_grape_planting.png).
- VTD-84: cooking container, read from CD `vintagedelight/recipes.js`.

### Rulings (owner, 2026-12-23)

Item images are linked in the lists above.

| Item | Ruling | Verdict | Follow-up row |
|---|---|---|---|
| MB-97 | 100 percent moobloom in skylands spring is right; the one cow seen is a product bug to investigate | OWNER (open until investigated) | `mooblooms #8` |
| CQ-ATC-02 | Empty JEI trim result slots for modded armor are a bug (trimmed preview, or hide from the page) | FAIL | `jei-coverage #35` |
| ROLL-25 | Stack 16 is right; doc fixed | PASS | `largecontent/mod-additions #39` |
| MND-42 | The game is wrong: investigate the two extra drop pools (29 vs 27), remove the knifeless bat wing drop | FAIL | `creativedelight/members #51` |
| SQ-OM-05 | Bug: an outdoor heat source must read warm sunny x0.75 | FAIL | `alcohol/pack #2` |
| AL-41 | Investigate as a bug (keg by a lit furnace or bonfire never Warm, never ferments) | BATCH-FAULT | `alcohol/brewinport #2` |
| RC-70 | Rose gold ingot is right; test line fixed | BATCH-FAULT (arc recipes unread) | `dishes/meals #9` |
| RW-18 | An agent finds the swap trigger in code and writes a scratch row | BATCH-FAULT | `recipes/wood #3` |
| SQ-WG30-E03 | The solver shares are acceptable; notes recorded in biome_tuning.md 2.1 | PASS | `worldgen/biomes #8` |
| SQ-IP-50 | All magma cubes stand on lava, none swim; IP-50 fixed | PASS | `items/item-physics #7` |
| SQ-MELT-P2, MB-98, SQ-EF-08, SQ-TER-06, CQ-FTW-01 | Probes in the next scratch run | BATCH-FAULT | `generators-and-tests #85` |
| SQ-NW-05 | Investigate | BATCH-FAULT | `biomes/netherblocks #1` |
| CQ-BBQF-02, CQ-CTM-01, CQ-CUP-01, CQ-FCB-02, CQ-POT-01, CQ-STC-01, CQ-BUG-02 | Pass | PASS | logged on each row |
| CQ-CBW-01, CQ-CFS-01 | Pass: "cutting board textures look good. counters and ovens are always facing back instead of front, but no issues seen otherwise" | PASS | `kitchen #46` (facing) |
| CQ-GAP-02 | Item searches and hovers are judged only in JEI; search and hover there next run | OWNER (next run) | `alcohol/vineryport #26` |
| FBB-35 | "burning frostbitten seems to cause magenta render": find out whether the magenta is fire on the mob or the missing texture | OWNER (open) | `creative-split #21` |
| SQ-MG-16, SQ-NP-01, ST-335, UPW-02 | Added to [user_checks.md](user_checks.md) | OWNER | `merges/materials #1`, `gameplay/tnt-and-portal #4`, `structures/contents #5`, `publish-readiness #12` |

A new request from the same session (villager armor screen) is recorded in `mob-and-block-tweaks #21`.

| ID | Result | Evidence |
|---|---|---|
| AL-41 | BATCH-FAULT | r1222 runner 2026-12-22: needs owner ruling on keg ambient temperature; FermentTime 0,0,0,174,248 |
| CQ-FTW-01 | BATCH-FAULT | server item check passed; camera shots show sky and floating chunks; needs a probe for open cave air |
| MB-98 | BATCH-FAULT | natspawn samples the world surface, so a cave biome reads ocean; needs a probe change |
| RC-70 | BATCH-FAULT | r1222 runner 2026-12-22: needs ruling rose gold block vs ingot; arc recipes unreadable by uses/rdetail |
| RW-18 | BATCH-FAULT | r1222 runner 2026-12-22: needs ruling on how to test the river planks inventory swap (not a grid craft) |
| SQ-EF-08 | BATCH-FAULT | coast spots wrong (all three built); needs probe-chosen coast spots |
| SQ-MELT-P2 | BATCH-FAULT | second fault: snowy taiga box at -64 4352 counted no snow on any layer with MID_WINTER; needs a probe of the spot |
| SQ-NW-05 | BATCH-FAULT | locate answers eugene:red_roof_castle at -442 507 but no castle start there; cause unproven, possible product, check by hand |
| SQ-TER-06 | BATCH-FAULT | stayShare 1.0 ocean geodes mostly do not place (moved half passed); needs a probe |
| MND-42 | FAIL | needs ruling: 29 pools vs doc 27; knifeless bat wings; owner ruling 2026-12-23 (above) |
| SQ-OM-05 | FAIL | needs ruling: open warm wine spot reads climate 0 (VB-76); owner ruling 2026-12-23 (above) |
| CQ-ATC-02 | FAIL | Tabs read by text (armor_trimming, item_upgrading). Check: several result slots are EMPTY for modded armor (coast row 3, wild rows 2-3, spire row 1).; owner ruling 2026-12-23 (above) |
| CQ-GAP-02 | OWNER | judge 2026-12-23: copper pot and grape seed lines once each, Grape Planting text fits its box (shots); the seasoning hover by hand is not captured |
| FBB-35 | OWNER | judge 2026-12-23: all checks pass; chat line matches lang frostbittenbackport.assets.missing (names folder, retry next launch, localJar); shot qrun_l3_res/FBB-35_assets_offline.png shows magenta ... |
| MB-97 | OWNER | moobloom spawn data sums to 100 percent in terralith:skylands_spring, mooblooms.md 4.9 says 75 |
| SQ-MG-16 | OWNER | server half PASS: both splashing recipes made (cardboard box, weathered box); client half open |
| SQ-NP-01 | OWNER | client-only portal walk (NP-05 travel half); text checks pass |
| ST-335 | OWNER | census 10757 dusky_myalite in 13 chunks (checks pass); base-over-void fly-over is the owner look |
| UPW-02 | OWNER | server checks pass; chat line needs a client |
| VTD-84 | LOOK | open look 1: the recipe's container is vintagedelight:empty_mason_jar: rdetail does not print a cooking container, so read it from CD vintagedelight/recipes.js (R.fdCooking nut_mash_jar, last ... |
| ROLL-25 | PASS | needs ruling: stack 16 in code, 64 in roll_delight.md:144; owner ruling 2026-12-23 (above) |
| SQ-WG30-E03 | PASS | needs ruling: both End biomes findable but the solver notes them (crystal peaks aimed 10.14 % got 7.01 %, void barrens 7.43 % got 7.865 %); biome_tuning.md 2.1 says no note; owner ruling 2026-12-23 (above) |
| CQ-BBQF-02 | PASS | Cumin tooltip and no missing model pass by text; look at the hotbar sparkle only (the tooltip shot shows a creative-grid item).; owner ruling 2026-12-23 (above) |
| CQ-BUG-02 | PASS | Sea drawn to the north and south in the shots; visual judgement.; owner ruling 2026-12-23 (above) |
| CQ-CBW-01 | PASS | Name check passed; look at board colors, facings, counter height, JEI planks.; owner ruling 2026-12-23 (above) |
| CQ-CFS-01 | PASS | Look at the raised oven; front/joint views are from the back of the oven (facing=south seen from the north).; owner ruling 2026-12-23 (above) |
| CQ-CTM-01 | PASS | No missing model or dependency line; look at glass frames and barriers.; owner ruling 2026-12-23 (above) |
| CQ-CUP-01 | PASS | JEI searches and tabs pass by text; look at the bowl, water bucket only, no cup row.; owner ruling 2026-12-23 (above) |
| CQ-FCB-02 | PASS | Look at jar counts (rear jars can hide in this view), boards, icons.; owner ruling 2026-12-23 (above) |
| CQ-POT-01 | PASS | Block entity and block checks pass; look at both halves drawn and how high the large pot lilac rises (F8).; owner ruling 2026-12-23 (above) |
| CQ-STC-01 | PASS | Look at tint per season.; owner ruling 2026-12-23 (above) |
| SQ-IP-50 | PASS | both cubes y -60.0; 'larger one swims' has no check, needs owner rule; owner ruling 2026-12-23 (above) |
| AL-77 | PASS | 5 checks passed |
| AL-80 | PASS | 15 checks passed |
| AL-82 | PASS | 6 checks passed |
| AL-83 | PASS | 8 checks passed |
| AL-84 | PASS | 5 checks passed |
| AL-90 | PASS | 2 checks passed |
| AL-91 | PASS | 15 checks passed |
| BBQ-20 | PASS | 4 checks passed |
| BBQ-21 | PASS | 5 checks passed |
| BBQ-24 | PASS | 7 checks passed |
| CORN-11 | PASS | 4 checks passed |
| CP-23 | PASS | 3 checks passed |
| CQ-ATC-01 | PASS | 4 checks passed |
| CQ-CMP-71 | PASS | judge 2026-12-23: chest clothes slot draws the iron chestplate washed/no outline with slot 32 empty, tooltip line shown, tunic drawn normally then faded copy back; head clothes slot holds a straw hat ... |
| CQ-CPT-02 | PASS | one chat line naming the Via Romana jar, the upstream folder and the official address |
| CQ-FBB-35b | PASS | 5 checks passed |
| CQ-FCB-01 | PASS | tooltip_text reads: Cheese: +2 saturation; Garlic: +2 saturation, Speed (0:10); Onion line matched; no seasoning./flavor. key (the tooltip shot shows a creative-grid item, not evidence) |
| CQ-LNG-01 | PASS | judge 2026-12-23: shot titles read Flavor, Canning, Using Cans, Feast Plating, Tipped Arrows; no dotted key; pet bed tooltip Large White Pet Bed |
| CQ-PET-17 | PASS | chat log: the 11 stat lines hold no Gender; lang guide.creativecompat.cats.* (the guide pages) holds no gender word, kittens reads Any two of your cats can have kittens |
| CQ-RW-28 | PASS | jei_search: rose/spirit planks, log, door, sign, track n 0; rubber finds only myrtrees:rubberwood_*; smoked planks lists create_dd:smoked_planks |
| CQ-SRM-04 | PASS | no moved-wrongly warning over 66 ticks wading 5 snow layers |
| CR-108 | PASS | 7 checks passed |
| CR-111 | PASS | n>=1 per kind in desert and badlands; the 3x patch rate is not proven by counts |
| CR-76 | PASS | 8 checks passed |
| CR-92 | PASS | 9 checks passed |
| CR-99 | PASS | 15 checks passed |
| CSW-87 | PASS | in honey c87c=67.5, c87a=58.44 (between 50 and 67.5); out: a=b=53.125, c=f=56.875, e=d=64.375 |
| DDP-12 | PASS | 3 checks passed |
| DDP-13 | PASS | 10 checks passed |
| FGD-40 | PASS | 13 checks passed |
| FO-28 | PASS | 6 checks passed |
| FO-31 | PASS | 3 checks passed |
| HNH-48 | PASS | 15 checks passed |
| IP-48 | PASS | 8 checks passed |
| IP-55 | PASS | blaze, toad, straddler at -60.5; piglin -63 on the basin floor inside lava; ghast -46 and vulture -46 stayed airborne (vulture landing not observed, writeup gives no number) |
| JO-16 | PASS | 4 checks passed |
| JW-27 | PASS | 6 checks passed |
| KT-15 | PASS | 7 checks passed |
| KT-19 | PASS | 10 checks passed |
| KT-20 | PASS | 4 checks passed |
| KT-27 | PASS | 10 checks passed |
| MJ-10 | PASS | 7 checks passed |
| NE-14 | PASS | 9 checks passed |
| NW-21 | PASS | 11 checks passed |
| OV-38 | PASS | 2 checks passed |
| OV-42 | PASS | 8 checks passed |
| PB-22 | PASS | 6 checks passed |
| PB-23 | PASS | 2 checks passed |
| PF-43 | PASS | cut_woods_left=0 (old 23524 states), everycomp_blocks_removed=497, everycomp_states_removed=27490, rose 769, states_removed=12055, only_new=267 |
| PL-09 | PASS | 3 checks passed |
| POT-08 | PASS | 15 checks passed |
| POT-16 | PASS | 8 checks passed |
| R4-11 | PASS | 7 checks passed |
| RB-14 | PASS | 5 checks passed |
| RE-29 | PASS | 10 checks passed |
| RP-06 | PASS | 4 checks passed |
| RW-03 | PASS | 4 checks passed |
| RW-16 | PASS | 4 checks passed |
| RW-17 | PASS | 4 checks passed |
| SH-44 | PASS | 9 checks passed |
| SQ-CAT-07 | PASS | 4 checks passed |
| SQ-CMP-76 | PASS | C1 changed (tunic chest clothing, chest_armor kept), C2 unchanged, H1 feet iron boots worn METAL, H2 kept leather boots: all D162 checks pass; the look applies |
| SQ-EFB-21 | PASS | 22 checks passed |
| SQ-FGD-20 | PASS | 16 checks passed |
| SQ-FSD-05 | PASS | 10 of 10 Generated; rope fences and gates counted; piles 23, 12 and cherry leaves 9, 8 as the look states |
| SQ-GAP-08 | PASS | long lines: 0 |
| SQ-MG-24 | PASS | rdetail supplementaries:sack_2 ingredients wheat + string; makes lines present |
| SQ-NE-01 | PASS | eggs=1 -> empty-hand use leaves emu_nest, emu_egg x1 dropped; break drops oak_bark 1 |
| SQ-NE-08 | PASS | CORNER_OK and FENCE_OK both scored, golden_egg n=1 on grass_block after the fix; the look only applies on a FAIL |
| SQ-OM-06 | PASS | 5 checks passed |
| SQ-TSY-01 | PASS | judge 2026-12-23: built 44 trade lists once, 688 listings, sent 44 to 1 player, no TradeSync exception, client joined; 44 matches earlier runs (profession count not dumped separately) |
| ST-133 | PASS | 16 checks passed |
| ST-135 | PASS | ST135 camps [2,2] ruins [4,4]; dist camps 83/100, ruins 58/55/57/34 (34 is chunk snapping of the part start; 'near 44 to 108'); both locates answered |
| ST-198 | PASS | castle earth 1577 = scan earth 1577; stone 2374 not counted |
| ST-320 | PASS | meta line names philipsruins:ancient_ruins at -130 104 -2 (overrides zombie/skeleton); spawnBoxes off: pillager_outpost_forest part only its own mod's pillager 1 (1-2), 0 boxed |
| TI-29 | PASS | 12 checks passed |
| TN-03 | PASS | 9 checks passed |
| VB-93 | PASS | 11 checks passed |
| VB-94 | PASS | 6 checks passed |
| VB-98 | PASS | 12 checks passed |
| VD-02 | PASS | 8 checks passed |
| VD-06 | PASS | plains mature_dandelion 2, six wild crops 0 |
| VD-21 | PASS | 7 checks passed |
| VD-32 | PASS | 4 checks passed |
| VD-33 | PASS | 7 checks passed |
| VD-43 | PASS | 7 checks passed |
| VD-48 | PASS | 12 checks passed |
| VD-51 | PASS | 7 checks passed |
| VD-54 | PASS | 4 checks passed |
| VTD-10 | PASS | hopper below has pickle*5, jar empty; second jar 3 cucumbers, top hopper empty |
| VTD-24 | PASS | non-can uses: 3 froglights, leather (vintage_delight.md line 278), cheese curds x2 (recipes_cooking.md 559, vintage_delight.md 142) are named food rules; diet_l |
| VTD-26 | PASS | 15 checks passed |
| VTD-35 | PASS | 6 checks passed |
| VTD-46 | PASS | 10 checks passed |
| VTD-48 | PASS | 10 checks passed |
| VTD-52 | PASS | 7 checks passed |
| VTD-53 | PASS | 14 checks passed |
| VTD-85 | PASS | 6 checks passed |
| WL-36 | PASS | 7 checks passed |
| WL-39 | PASS | 7 checks passed |
