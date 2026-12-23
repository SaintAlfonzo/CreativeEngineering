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

## 8. Final verdicts

Drives r1222reh (rehearsal), r1222long (step 4), r1222s2 (step 2, stopped at the owner's wrap-up); a later result
replaces an earlier one. 95 ids: PASS 64, BATCH-FAULT 19, FAIL 6, OWNER 5, LOOK 1.

| ID | Result | Evidence |
|---|---|---|
| AL-41 | BATCH-FAULT | reclassified from FAIL: r1222 runner 2026-12-22: needs owner ruling on keg ambient temperature; FermentTime 0,0,0,174,248; no line matches /193005, -60, 47304 h |
| AL-80 | BATCH-FAULT | reclassified from FAIL: r1222 runner 2026-12-22: tickwarp error a warp is running (6965 left); previous warp not stopped; timeout 300 s waiting for /verb=watch  |
| CR-76 | BATCH-FAULT | reclassified from FAIL: attached_melon_stem placed reads melon_stem[age=7] (not attached): batch setup, second fault; no line matches /\[csf\] tag=C76AW .*block |
| FO-31 | FAIL | product: salt + cooked beef no grid recipe (seasoning #39) |
| IP-55 | BATCH-FAULT | not simple: toad and ghast gone in 10 s, ghast by hypothermia |
| KT-27 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-22: cdevtest args drop double quotes, held NBT with quoted ids was a bad item nbt; no line matches /\] C3B KT27 HUNG$/; no |
| MB-97 | BATCH-FAULT | reclassified from FAIL: r1222 runner 2026-12-22: natspawn at chunk 330,-20 with no player, chunk likely unloaded; needs forceload; no line matches /verb=natspaw |
| MB-98 | BATCH-FAULT | reclassified from FAIL: r1222 runner 2026-12-22: natspawn ran in minecraft:ocean at 0,0; moss biome locate/teleport did not land; no line matches /verb=natspawn |
| MND-42 | FAIL | needs ruling: 29 pools vs doc 27; knifeless bat wings |
| POT-16 | FAIL | product: silt pot takes only the poppy (blocks/flower-pots #11); count fix queued |
| RC-70 | BATCH-FAULT | reclassified from FAIL: r1222 runner 2026-12-22: needs ruling rose gold block vs ingot; arc recipes unreadable by uses/rdetail; no line matches /verb=uses id=cr |
| RE-29 | FAIL | product: fluid tank refuses wooden water bucket (engineering-recipes #7) |
| ROLL-25 | FAIL | needs ruling: stack 16 in code, 64 in roll_delight.md:144 |
| RP-06 | BATCH-FAULT | reclassified from FAIL: rdetail prints no part=results line for the recipe (result=stick*2 only on serializer line); second fault; no line matches /verb=rdetail |
| RW-18 | BATCH-FAULT | reclassified from FAIL: r1222 runner 2026-12-22: needs ruling on how to test the river planks inventory swap (not a grid craft); no line matches /craft: recipe  |
| SQ-IP-50 | OWNER | both cubes y -60.0; 'larger one swims' has no check, needs owner rule |
| SQ-MELT-P2 | BATCH-FAULT | reclassified from HARNESS: r1222 runner 2026-12-22: MELTP2 SY= waitlog timed out, SY never captured, snow counts skipped; timeout 60 s waiting for /MELTP2 SY=\d |
| SQ-MG-16 | OWNER | server half PASS: both splashing recipes made (cardboard box, weathered box); client half open |
| SQ-NE-01 | BATCH-FAULT | reclassified from FAIL: r1222 runner 2026-12-22: use line main=empty, no emu egg held; break dropped emu_egg + oak_bark; no line matches /verb=use .*alexsmobs:e |
| SQ-NP-01 | OWNER | client-only portal walk (NP-05 travel half); text checks pass |
| SQ-OM-05 | FAIL | needs ruling: open warm wine spot reads climate 0 (VB-76) |
| SQ-OM-06 | BATCH-FAULT | reclassified from FAIL: runner agent 2026-12-22: pens at y -60, rain never reaches the superflat surface (gotchas.md precipFloorY); moved to y 69/70; count /Tes |
| SQ-TER-06 | BATCH-FAULT | fixed after r1222long (kept spots at y 34, 28, 22); rerun not run |
| ST-335 | OWNER | census 10757 dusky_myalite in 13 chunks (checks pass); base-over-void fly-over is the owner look |
| UPW-02 | OWNER | server checks pass; chat line needs a client |
| VB-93 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-22: sugar still arriving at one per 8 ticks (34 of 64), count asserted 64; no line matches /Slot: 1b, id: "minecraft:sugar |
| VD-33 | BATCH-FAULT | reclassified from FAIL: pbot.interact 'No entity was found': target selector matched no pig/chicken/parrot; no line matches /verb=pbot.interact bot=vd33 target= |
| VD-43 | BATCH-FAULT | reclassified from FAIL: regex omits {Damage:0} after wooden_sword*1; log line 126 shows block stays mature_dandelion (product OK); no line matches /verb=use mai |
| VTD-10 | BATCH-FAULT | reclassified from FAIL: r1222 runner 2026-12-22: rdetail lacks getProcessingTime, tool gap; behavior checks pass; no line matches /verb=rdetail id=creativedelig |
| VTD-35 | BATCH-FAULT | reclassified from FAIL: r1222 runner 2026-12-22: rdetail lacks getProcessingTime (TestData NUMBER_GETTERS), tool gap; no line matches /verb=rdetail id=\S*centur |
| VTD-84 | LOOK | open look 1: the recipe's container is vintagedelight:empty_mason_jar: rdetail does not print a cooking container, so read it from CD vintagedelight/recipes.js  |
| AL-77 | PASS | 5 checks passed |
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
| CR-108 | PASS | 7 checks passed |
| CR-92 | PASS | 9 checks passed |
| CR-99 | PASS | 15 checks passed |
| CSW-87 | PASS | in honey c87c=67.5, c87a=58.44 (between 50 and 67.5); out: a=b=53.125, c=f=56.875, e=d=64.375 |
| DDP-12 | PASS | 3 checks passed |
| FGD-40 | PASS | 13 checks passed |
| FO-28 | PASS | 6 checks passed |
| HNH-48 | PASS | 15 checks passed |
| IP-48 | PASS | 8 checks passed |
| JO-16 | PASS | 4 checks passed |
| JW-27 | PASS | 6 checks passed |
| KT-19 | PASS | 10 checks passed |
| KT-20 | PASS | 4 checks passed |
| MJ-10 | PASS | 7 checks passed |
| NE-14 | PASS | 9 checks passed |
| NW-21 | PASS | 11 checks passed |
| OV-38 | PASS | 2 checks passed |
| OV-42 | PASS | 8 checks passed |
| PB-22 | PASS | 6 checks passed |
| PB-23 | PASS | 2 checks passed |
| PL-09 | PASS | 3 checks passed |
| POT-08 | PASS | 15 checks passed |
| R4-11 | PASS | 7 checks passed |
| RB-14 | PASS | 5 checks passed |
| RW-03 | PASS | 4 checks passed |
| RW-16 | PASS | 4 checks passed |
| RW-17 | PASS | 4 checks passed |
| SH-44 | PASS | 9 checks passed |
| SQ-CAT-07 | PASS | 4 checks passed |
| SQ-CMP-76 | PASS | C1 changed (tunic chest clothing, chest_armor kept), C2 unchanged, H1 feet iron boots worn METAL, H2 kept leather boots: all D162 checks pass; the look applies  |
| SQ-EFB-21 | PASS | 22 checks passed |
| SQ-FGD-20 | PASS | 16 checks passed |
| SQ-GAP-08 | PASS | long lines: 0 |
| SQ-MG-24 | PASS | rdetail supplementaries:sack_2 ingredients wheat + string; makes lines present |
| SQ-NE-08 | PASS | CORNER_OK and FENCE_OK both scored, golden_egg n=1 on grass_block after the fix; the look only applies on a FAIL |
| TI-29 | PASS | 12 checks passed |
| TN-03 | PASS | 9 checks passed |
| VB-94 | PASS | 6 checks passed |
| VD-02 | PASS | 8 checks passed |
| VD-21 | PASS | 7 checks passed |
| VD-32 | PASS | 4 checks passed |
| VD-48 | PASS | 12 checks passed |
| VD-51 | PASS | 7 checks passed |
| VD-54 | PASS | 4 checks passed |
| VTD-24 | PASS | non-can uses: 3 froglights, leather (vintage_delight.md line 278), cheese curds x2 (recipes_cooking.md 559, vintage_delight.md 142) are named food rules; diet_l |
| VTD-26 | PASS | 15 checks passed |
| VTD-46 | PASS | 10 checks passed |
| VTD-48 | PASS | 10 checks passed |
| VTD-52 | PASS | 7 checks passed |
| VTD-53 | PASS | 14 checks passed |
| VTD-85 | PASS | 6 checks passed |
| WL-36 | PASS | 7 checks passed |
| WL-39 | PASS | 7 checks passed |
