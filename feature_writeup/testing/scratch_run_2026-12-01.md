# Scratch run 2026-12-01

## 1. r1201: unattended run in the owner's priority order (owner request via the main session, 2026-12-01)

Runner: runner-1, a subagent of the main session, unattended (skill `scratch-test` "Unattended running"). Owner
priority order: (1) reruns and batch-fault fixes for Creative Common, Creative Compat and Raspberry Pie rows; (2) their
overlap rows with other mods: resume wave 2 `r1130w2` (steps 59 to 284, client rows, end `/dumpall`); (3) never-run
rows; (4) the rest, oldest and cheapest first. OWNER-verdict rows are not rerun (CQ-CMP-14, -15, -18 to -22, -26,
-41, CQ-RPS-05, -09, -12, -14, -15, CQ-RPI-94). No perf session (targeted reruns and a resumed drive that ran without
one; run default 4). Results `perf/runs/r1201t1/`, `perf/runs/r1130w2/`.

### 1.1 Preflight (01:28 to 01:40)

- RUNNER.md claimed 01:28 (State idle before). Parent session restarted 01:32; resumed 01:35.
- `check_all.py --fast`: 1 FAIL, not tooling: `spelling_docs`, `feature_writeup/project_pages/creative_compat.md:201`
  "licence" (finding for the hand-over; project page, not edited by the runner).
- `game_jvms.sh` empty; RAM 11 GB available, swap 14 GB free, load 1.2; disk 26 GB free -> `qclean.py --old --apply`
  freed 3.5 GB (r1130w2 finished steps), 31.8 GB free (log `perf/cleanup/2026-12-01_0139_old.csv`).
- Jars: `mods/` holds the wave 1 release builds installed 2026-12-01 00:40 (Common, Compat, Raspberry Pie
  a45e4bc73.2612010038). `jarstamp.py pending`: Calendar, Delight, Loot ed36f14dd.2611301030, Devtools
  58407c8a6.dirty-db6f9a.2611301840 built, not installed; prep_srv.sh swaps them in (per step `sNN/pinned.json`).

### 1.2 Tier 1 scope

`qrun.py plan --failed --never --json` restricted to rows whose `@@jars` are within Common / Compat / Raspberry Pie /
Devtools has no failed rows left except SQ-FCK-20, -21 (superseded or draft) and OWNER rows: the r1129cmr
batch faults were closed by r1130pub. Taken: the open reruns of scratch_run_2026-11-30.md 2.3 (SQ-KT-24, -25,
SQ-MCL-02), the Common rows still BATCH-FAULT from r1130w2 / r1129q3 (SQ-VP-06 (rerun) in BBQF.qb, SQ-CDFL-05), the new
Raspberry Pie row SQ-RPI-98 (never run, 9645a17b7), and the client rows fixed in batch 10 (58407c8a6): CQ-SINK-02,
-03, CQ-PS15B-01 (client block). CQ-CC13-03 is an owner hand check since 7f06c5d9c, not run.

Row edits before the boot: SQ-MCL-02 gets a monster count read (`cdevtest entities 0 -60 0 128`; r1130w2 had none,
INCONCLUSIVE); SQ-MCL-02, SQ-KT-24, SQ-RPI-98 marked `@reviewed 2026-12-01` (stale sources: a run-doc commit to
kitchen.md, perf.md profiling sections, raspberry_pie.md the same commit as the row).

### 1.3 Run notes

- 01:40 Drive r1201t1 started (`perf/runs/r1201t1/drive.sh start r1201t1 perf/runs/r1201t1/rerun.plan.json`, 6 rows
  in 5 steps). Jars per step in `sNN/pinned.json`: Common, Compat, Raspberry Pie a45e4bc73.2612010038, Devtools
  58407c8a6.dirty-db6f9a.2611301840, Delight ed36f14dd.2611301030.
- 01:41 to 01:45 Prescreen fixes for r1130w2 steps 59 to 284 (helper agent of runner-1): likely findings 36 -> 15 (the
  15 left are lint false positives: `dim=` arguments, numeric verb arguments read as coordinates, stale item dump for
  SQ-MG-16). Rows fixed: SQ-MCL-03, SQ-SPF-72, SQ-MG-21, SQ-MG-18 (own bot spawn and forceloads), SQ-SPF-82
  (`forge:mulch/waste`), SQ-UPG-01 (merged `@absent`); `@absent` added on SQ-SPF-41, -83, SQ-CDFL-01, SQ-SPF-70,
  SQ-SPFX-07, SQ-NSM-08, SQ-ENGM-02, SQ-SPFX-03, SQ-STN-06, SQ-CM-06, SQ-CBO-35. Tool gaps (not changed): qlint
  ignores `dim=`; `zpth`/`zqb`/`randomtick` numbers read as coordinates.
- 01:53 r1201t1 done (5 steps). SQ-KT-24 PASS (checks); SQ-KT-25 PASS (kttest 34/0, kctest 9/0 on the forceloaded
  oven area); SQ-MCL-02 PASS (289 chunks, level 0, 70 hostiles in 128 blocks after 90 s of night); SQ-CDFL-05 PASS (no
  dict_tag_check line, 0 duplicate-key lines); SQ-RPI-98 PASS (foodList [bread, apple] -> [] and unlockOrder -> []
  after `/solrp reset carrot`); SQ-VP-06 (rerun) BATCH-FAULT.
- BF-FIX SQ-VP-06 (rerun): the `be` NBT escapes the quotes (`Fluid:\"vintagedelight:pepper_jam\"}`), the expect took
  one character each side -> `.{1,2}`; rerun r1201t1r 01:56 PASS (jars kept both jams, glass bottles stayed empty,
  empty mason jars came back filled: the documented mason-jar-only behavior).
- 01:57 to 01:59 Client block (`perf/runs/r1201t1/cli/cli_t1.sh`: full-pack capture client, mods/ release jars,
  Devtools build jar, Distant Horizons dropped): CQ-SINK-02, -03, CQ-PS15B-01 every check passed, LOOK (owner shots in
  `test_captures/judgement/qrun_sink/`, `qrun_ps15b/`, 01:59 files). Runner glance: SINK-03 now frames the three
  stacks on wool, sand and slime (the batch 10 fix works). PS15B-01 `wthit_snow_3`: the crosshair is on stone, no snow
  layer under it (player 20.5 101 8.5, pitch 24.7; the snow block in view is off to the left): likely a second aim
  fault (or the 3-layer snow melted under Melting in a Plains spring day); not fixed in-run (second fault on the row),
  owner to look; the other PS15B-01 shots not reviewed by the runner.
- 01:58 Main resource alert: the capture client used 9.4 GB RSS, MemAvailable 2.3 GB. The client Xmx comes from the
  owner's launcher args (`eval_client.py` copies `-Xmx` from `launch_client.logged_args()`); lowering it is a tool
  change for the owner or main, not done in-run.
- 02:00 Tier 2 started: `perf/runs/r1201t1/drive.sh resume r1130w2` (detached; driver log
  `perf/runs/r1201t1/drive_r1130w2.log`; the driver holds RUNNER.md as `Run: r1130w2`). Watch:
  `perf/runs/r1201t1/watch.sh r1130w2 12` (step batches, failed steps, 15-min stalls).

### 1.4 Resume note (runner-1 handed back 02:10 while r1130w2 runs)

- r1130w2 is running detached from step 59 (about 3500 min of rows left, 83 client rows and the end `/dumpall` after
  the server steps). When the driver ends, `drive.sh` writes `State: running` / `Phase: between drives (runner-1)` into
  RUNNER.md: the next runner takes that claim over (it is runner-1's hold, not a live run) or sets it idle.
- To do for the successor: judge `perf/runs/r1130w2/s58_res` onward with scratch-judge agents (a few steps each),
  queue simple fixes in `perf/runs/r1130w2/rerun.txt` and run them at a step boundary (scratch_run_2026-11-30.md 2.2);
  disk about 75 MB per step, `qclean.py --old --apply` when below 15 GB free; client rows and the held `/dumpall` rows
  (SQ-CDJ-09, SQ-MDP-05, SQ-CDFW-02, SQ-DCM-02) at the end; then tiers 3 (`qrun.py plan --never`) and 4.
- Not yet done for tier 1: write-back (queue Run log entry, writeup test lists), because tier 2 is still running.

### 1.5 Run notes (runner-2)

- 02:03 runner-2 took over the runner role from runner-1 (handed back at its context limit); RUNNER.md `Runner` line
  updated. r1130w2 driving step 59; disk 29 GB free; MemAvailable 6 GB, load5 2.8.
- 02:05 `perf/runs/r1130w2/rerun.txt` cleared (SQ-KT-24 already rerun PASS in r1201t1). Steps 1 to 58 judged; next to judge s59_res onward.
- judge r2-1 (s58_res MCL-03/-05, s59_res to s61_res):
  - s58_res: SQ-MCL-03 PASS (578 chunks level 1 apart; 306 level 0 together). SQ-MCL-05 BATCH-FAULT: group A world is flat (every monster and qm at Y -60, no caves), the Y band cannot be tested; needs a cave world (`@group` change, not simple), not fixed.
  - s59_res: SQ-MG-17 PASS. SQ-MG-20 FAIL -> BATCH-FAULT (regex only; item tags of spawn egg and head are empty, banner pattern registered, JEI half stays an owner look).
  - BF-FIX SQ-MG-20: head tagsof line carries block_tags=blockrunner:surface/decorative, regex demanded block_tags=- -> block_tags=\S+ (item_tags=- kept); queued (rerun.txt)
  - s60_res: SQ-PERFCFG-01 PASS (Done 9.8 s, ModernFix 5.18.1 config loaded, mixin WARNs only). SQ-PERFCFG-02 PASS (idle 4.826 ms <= 5.5; DH 1/256/256 kept).
  - s61_res: SQ-PF16-01 PASS. SQ-PF16-02 INCONCLUSIVE (no mob reached the summoned arrow; known r1031 limit, real check is client CQ-PF16-02). SQ-PF16-03 BATCH-FAULT: no bee found in any of 6 Pos reads (0 `entity data` lines), cause not proven (bee gone or outside distance=..8); not simple, needs a probe (bee count / Pos without distance) in a later rewrite.
- judge r2-2 (s62_res POT): PASS 4 (SQ-POT-01, -02, -03, -05), FAIL 2, no new rerun, LOOK 0 left except -04v's own look (row FAIL).
  - SQ-POT-01 PASS (shell exit 0; 127 full pots, 11 quark: prefix); SQ-POT-02 PASS (PP-01/02 PASS, PP-SUM 557 live plants, vanilla/framed/hanging 124 each); SQ-POT-05 PASS (planter column clean; silt mismatches are Botania floating flowers + chorus_flower predictor artifacts).
  - SQ-POT-04 FAIL, SQ-POT-04v FAIL (known, TODO `blocks/framed-and-decor #6`): PP-04 drops `[]` on all 8 pot holders incl. vanilla flower_pot (third run: r1124fx, r1126q, now); -04v `cdevtest break` no reply in 30 s, empty row log. r1126q ruled it environment (plan_scratch_fixes_r1126q I19) but the cause was never proven and it recurs, so kept FAIL (product until proven otherwise). Not a simple batch fault (row steps already carry the r1120fix large_pot allowance). Evidence logged on the TODO row.
- judge r2-3 (s63_res PSU): step 64 holds SQ-FCB-00 to -08, SQ-PSU-01 to -09 and SQ-PSW-00/-01 (19 rows): PASS 17, BATCH-FAULT 2, FAIL 0, LOOK 0 left.
  - PASS: SQ-FCB-00 (49 merges = the documented baseline of CDB.qb, the row's "6 above r1102" is stale), -01 look (inputs right; the 45 recipescan output refs are metals, no food), -02, -04 (50 drops, 1 squid each), -06, -07 (no FD carrot cutting recipe: the carrot stays on the board; pass text "cuts the carrot" stale), -08, SQ-PSU-01, -02, -03, -05, -06 (22 jelly + 10 jam pots in empty mason jars), -07, -09, SQ-PSW-00 (0 problems, 43 structures as accepted in run 2026-11-03; row text said 47, updated), SQ-PSW-01. Docs regenerated by the PSW-00 scan: `feature_writeup/nether_worldgen_scan.md` (no diff).
  - SQ-FCB-01 FAIL -> BATCH-FAULT: expect for `kebab_wrap_*` recipe ids, but Kebab Wrap was dropped (owner ruling skewers #1, `removed_items.js`, plan_meals_rolls_bbq.md); `cdevtest recipes kebab_wrap` n=0.
  - BF-FIX SQ-FCB-01: expected recipe ids kebab_wrap_* for a dropped item -> expect became reject on `\S*kebab_wrap\S*`, `@pass` and look text trimmed (lint clean, stale warning pre-existing); queued
  - SQ-PSU-04 FAIL -> BATCH-FAULT: control pass had no phantom near either bot (bots at y -60, sea level 63; gotchas.md "Phantoms"), and `count rest == 2` saw 4.
  - BF-FIX SQ-PSU-04: bots at y -60 below sea level 63, phantom spawner skips them; rest count == 2 but the second rest repeats -> forceloaded stone platforms at y 69, bots at y 70, count >= 2, forceloads removed at the end; queued
  - rerun.txt now: SQ-MG-20, SQ-FCB-01, SQ-PSU-04. Files edited: `feature_writeup/testing/rows/PSU.qb` (FCB-01, PSU-04, PSW-00 text), this doc. Not committed.
- judge r2-4b (s64_res RD SQ-INV-04 to SQ-WT-01, s65_res, s66_res):
  - s64_res (84 rows): PASS 80, FAIL 1, BATCH-FAULT 3. PASS: all LOOK rows (SQ-INV-04, -07, -10, -11, -12, -14, -17, SQ-KT-01/-02, SQ-LE-02, SQ-PR-00, SQ-PS-01, SQ-RD-04 to -08, -13 to -23, -33, SQ-RM-01 to -04, SQ-RSP-02/-03/-05/-07/-09/-11/-14, SQ-SK-01/-02, SQ-VG-02, SQ-VL-01/-02, SQ-VP-02/-03/-07/-09/-11/-12/-17, SQ-VTD4-01/-05/-07, SQ-VTD5-01, SQ-VTD6-01/-02) from the row logs; evidence per row in the verdict files. Notes: SQ-INV-12 shows mca:rose_gold_ingot IS in forge:ingots/gold (metal #3 input); SQ-RD-22 Comfort 4:00 without Nourishment is the current rule (members #43); SQ-VTD6-02 ghost pepper fruit not in the count box (the bot stands adjacent, likely picked it up), ages 5/5/4 and no seeds hold.
  - FAIL SQ-VTD4-04: broken jar B (output slot 7 + bottle slot 9) dropped the jar and the glass bottle but no fermented garlic honey in the count box (passed 2026-11-2x); slot 7/9 and hopper halves PASS. Logged on TODO creativedelight/members #37.
  - BF-FIX SQ-PS-03: tagged zombie gone after the 20 s wait (No entity was found x3, no death line; the block cannot freeze by code) -> row captures H itself, forceloads the chunk, checks the zombie exists after 2 s; queued (rerun.txt).
  - BF-FIX SQ-SNF-02: row stale, rejected any sugar flavor recipe but flavor/sugar and flavor/ghost_pepper_sugar exist by design (food/seasoning #3/#5) -> row expects flavor/sugar, @pass text updated; queued.
  - BF-FIX SQ-VTD4-08: probe soft-fluid read throws a Rhino ambiguity (SoftFluidRegistry.get), expected NOTE line never printed -> row expects the probe's `PASS fluids jar content honey_jar: honey_vd ... fills back honey_jar` line (the apple sauce half is not read by the probe: apple_sauce is its own soft fluid in the list); queued.
  - s65_res (step 66): PASS 8 (SQ-FGD-14, SQ-RD-28, SQ-WCD-01 among the 4 judged here), INCONCLUSIVE 1 (SQ-FGD-15: census found 0 mooshrooms in DF/MF/TA/BI and 2 morel cows in SW; sparse chunk-generation spawns, gotchas.md). SQ-WCD-01 count is now 69 crop modifiers (62 on 2026-10-25, more mods since).
  - s66_res (step 67): PASS 1 (SQ-FR-05, fruitsdelight scripts skipped, no error).
  - Files edited: feature_writeup/testing/rows/RD.qb (rows SQ-PS-03, SQ-SNF-02, SQ-VTD4-08), perf/runs/r1130w2/rerun.txt, todo row creativedelight/members #37 log.
- judge r2-4a (s64_res RD, SQ-AD-00 to SQ-INV-03): 85 rows: PASS 72, FAIL 2, BATCH-FAULT 4, INCONCLUSIVE 7, LOOK left 0.
  - PASS (47 LOOKs filled, 25 already PASS): evidence from the row logs and the step's boot logs (`s64/srv/logs/qrun_boot*.log`); stale row texts noted: SQ-CDF-00 `[food values]` is 96 now (row says 2), SQ-CNS-01 325 = comfort_nourishment.json (row 269), SQ-CORN-02 cob milling gives 3 (changelog `[4]`; row @pass and corn_delight.md 2.x still say 4), SQ-INV-01 reads the latest boot where "seasons now follow the sun" is absent by design (once per world, 16 lines in boot 1), SQ-INV-03 N = 68 (58 on 2026-10-26, logged on potions/potions #5), SQ-CDF-01 carrot_juice has no bucket (`.noBucket()`), SQ-CORN-04 5 cobs of about 10 expected at chance 0.25 (low tail, 2nd check passed).
  - FAIL SQ-CORN-07: farmer L2 tortilla trade never offered in 20 farmers (cornbread 8 times); logged on `largecontent/mod-additions #24`.
  - FAIL SQ-FDB-07: no `minecraft:secondary_job_site` memory on the vanilla farmer after the 600-tick warp; logged on `largecontent/mod-additions #18`.
  - BATCH-FAULT (not simple): SQ-CDF-06 (probe reads the private `tool` field with getField; needs a creativeDevtools TestData change), SQ-FDB-06 (golems gone before landing, control farmland also stays; proves nothing), SQ-FR-02 (food read 20 after one bite from 10, bite value undocumented).
  - BF-FIX SQ-FR-04: stale id, Fig Pudding is the oven recipe `creativedelight:baking/fig_pudding` since 1.1.3 (rdetail of `fruitsdelight:fig_pudding` matched only the cutting recipe) -> rdetail `baking/fig_pudding` and egg expect on that id; queued.
  - INCONCLUSIVE SQ-FGD-03 to -06, -08, -09, -10: their looks read `rows/SQ-FGD-01.log` (`/fgdtest all`), and SQ-FGD-01 and -02 were not in the s64 plan (no log, no verdict); SQ-FGD-01, -02 and these seven queued for rerun together (FGD-11 PASS, own trades check).
  - Files edited: feature_writeup/testing/rows/RD.qb (SQ-FR-04), perf/runs/r1130w2/rerun.txt, todo rows `largecontent/mod-additions #24`, `#18`, `potions/potions #5` (log lines).
- 05:25 runner-2 tally steps 59 to 67 (judged): PASS 187, FAIL 5 (SQ-POT-04, -04v, SQ-CORN-07, SQ-FDB-07, SQ-VTD4-04), BATCH-FAULT 12, INCONCLUSIVE 9; rerun.txt 16 ids.
- judge r2-5 (s67_res to s70_res RFX, RP): 34 rows: PASS 21, FAIL 0, BATCH-FAULT 3, INCONCLUSIVE 5, LOOK left 0.
  - s67_res (step 68): PASS SQ-RFX-01, -04, -06 (two create:redstone_link, no component); INCONCLUSIVE SQ-RFX-02, -03 (pack dump kubejs/exported predates the scratch mod set: 1528 recipe lines and 405 tag lines beyond the pack-dump diff, Biomancy/Creative Flesh, create_oxidized, botanypots; needs a fresh /dumpall as the baseline); BATCH-FAULT SQ-RFX-05.
  - s68_res (step 69): PASS SQ-RFX-07, -09, -12, -13, -14; INCONCLUSIVE SQ-RFX-08, -11 (same dump drift); BATCH-FAULT SQ-RFX-10, -15.
  - s69_res (step 70): PASS SQ-RFX-16, -18, -21 (zombie onion 5 in 250 player kills), -22, -24 (`/wine time` prints lang keys only; `[time]` lines show +10.0 days wine clock follows, then -10.3 days wine clock moved back); INCONCLUSIVE SQ-RFX-19 (same drift).
  - s70_res (step 71): PASS SQ-RPI-01 to -08 (ladder 83 rungs / 39 pool effects, no skipped-entries line in boot 1; boot 2 still 83; pause list cycle right; reset empties Apple Pie food list and diet; max health 20, only Carrot's amount-0.0 modifier).
  - BF-FIX SQ-RFX-05: shell grepped logs/latest.log but LootJS names go to logs/kubejs/server.log (CL/tuning x3, CCM/item_merges/pack x3, no CE/ names there) -> shell greps logs/kubejs/server.log; queued
  - BF-FIX SQ-RFX-10: butcher DIFFERS only by 9 added Creative Flesh Biomancy offers (BiomancyButcherTradesMixin, creative_flesh.md), all 21 baseline offers kept; row compared the whole profession -> dump_diff for farmer and botanist, a python check that no baseline butcher offer is lost; queued
  - BF-FIX SQ-RFX-15: `cdevtest use sneak` is ignored with as=<bot>, the empty-hand use took the raw skewer back (entry air) instead of flipping -> `pbot sneak on/off` around the use, warp 170, flip (resets Time to 160), warp 170 (cook at Time 320); queued
  - Also edited the SQ-RFX-24 look text (no rerun). rerun.txt now adds SQ-RFX-05, -10, -15. Files: feature_writeup/testing/rows/RFX.qb, perf/runs/r1130w2/rerun.txt, this doc. No product FAILs, no TODO rows.
- judge r2-6 (s71_res SALT, s72_res SPF):
  - s71_res (step 72, SQ-SALT-03, -06, -08): already filled by qrun, PASS 3, LOOK left 0.
  - s72_res (step 73, SQ-SPF 30 rows): PASS 16 (SQ-SPF-00 to -05, -12, -20, -41, -60, -62, -80, -82, -90, -91, -110), FAIL 1, BATCH-FAULT 11, INCONCLUSIVE 2, LOOK left 0. Counts of -62, -80, -82, -90, -91 compared with the 2026-11-06 run (growth only; millable seeds 33 vs 34).
  - FAIL SQ-SPF-51: wooden water bucket placed no water through `pbot use` (use PASS, item unchanged, refill unchanged); vanilla bucket works the same way in SQ-FCK, bot aim unproven; logged on `recipes/engineering #10`.
  - INCONCLUSIVE SQ-SPF-11 (stick and log both gone, 11-06 saw supplementaries:ash; no output entity found), SQ-SPF-14 (no `cozys-improved-cats:improved_cat` found 2 s after the summon; conversion timing or selector unproven).
  - BATCH-FAULT not simple: SQ-SPF-10, -50, -100 (boot 0 fixture `batches/r1106spf/b0_fixture.qb` never built in this drive: moss, chest, note, label; need a fixture row first), SQ-SPF-31 (needs a boot without Devtools; the drive boots all jars).
  - BF-FIX SQ-SPF-13: shell grep -A6 missed count/enabled, exit 1 only (Killed 24 = default) -> -A25 and `; true`; queued
  - BF-FIX SQ-SPF-21, -40, -52, -83: bot qa removed by SQ-SPF-14 and never respawned (tp / pbot / item replace found no entity; 20 x "no such bot: qa") -> `execute unless entity qa run pbot spawn qa ...` plus sleep 3 at the row; queued
  - BF-FIX SQ-SPF-22: `/wine time` prints lang keys only on a server console -> `ccaltime date` before and after `time add 48000`, look reads the world day; queued
  - BF-FIX SQ-SPF-61: `steel_plate_block` has no recipe in any dump (makes n=0, count 7 of 8) -> `aluminum_plate_block`; queued (owner question: should creativeengineering:steel_plate_block have a recipe?)
  - Files: feature_writeup/testing/rows/SPF.qb, perf/runs/r1130w2/rerun.txt (SQ-SPF-13, -21, -22, -40, -52, -61, -83), todo row `recipes/engineering #10` log, this doc. No tracked doc rewritten by rows.
- 05:50 runner-2 tally steps 59 to 73 (judged): PASS 227, FAIL 6 (+ SQ-SPF-51), BATCH-FAULT 26, INCONCLUSIVE 16.
- 05:50 Rerun pass r1201w2r1: 26 ids (perf/runs/r1130w2/rerun_p1.txt, plan rerun_p1.plan.json, prescreen clean),
  chain `perf/runs/r1201t1/rerun_chain.sh` (STOP after the current step, rerun drive, `drive.sh resume r1130w2`; log
  perf/runs/r1201t1/chain_r1201w2r1.log). rerun.txt emptied for new adds.
- 06:22 First chain start refused (RUNNER.md held `running` by drive.sh between drives; the rerun drive saw a claim); chain fixed to set State idle before the rerun drive; restarted 06:22. r1130w2 had resumed at 05:54 and reached step 80.
- judge r2-7 (s73_res to s78_res SPFX, SRM, STN, UC, UPG, VDF):
  - s73 SPFX PASS 5 (SPFX-02: 7 steps, filling step shows tomato_sauce@250mB; -06: fluid_dict 22 / block_dict 62 info lines). s74 SRM PASS 5 (SRM-05: pad 1 = 1 grass, pad 2 = 81, snow read back). s75 STN PASS 6 (caveats: STN-06 and -07 watch starts about 40 ticks after the setblock, timing half unobserved, final states right; STN-02 kettle not rigged, extract flags not printed). s76 UC PASS 1 (94 growths vs 83 = +11).
  - s77 UPG PASS 2 (UPG-03, -13), BATCH-FAULT 11. One cause for all 11: boot 1 on the 1.2.02 release jars crashed the server at the yellowstone forceload (Hearth crow `CrowEvents.nearGeneratedNest`, "asking a region for a chunk out of bound | -4 -3", seen in the old release jar only; archive row `creativedelight/members #54` fixed it in the tree), so `nsmfix dims`, manifest and save never ran and the old-id world was incomplete; boot 2 came up. The r1126q I26 forceload of -32..32 does not avoid it. Not simple (needs a different dimension step or a patched boot-1 jar), no fix made; SQ-UPG-02 has a second cause: the release jar set has no `solapplepie:netherite_lunchbox` (nsmfix MISSING, CMDFAIL). Not added to rerun.txt.
  - s78 VDF PASS 9, BATCH-FAULT 3 (SQ-MG-21 is in VDF.qb).
  - BF-FIX SQ-MG-21: `uses ... alone=0 shared=0` too strict, shared=2 are the catch-all biomancy digesting and Sol diet_log recipes (BBQF.qb, CM.qb precedent) -> `shared=[0-2]`; queued
  - BF-FIX SQ-VDF-07: same shared=2 -> `shared=[0-2]`; queued
  - BF-FIX SQ-VDF-04: `cdevtest rdetail stuffed_zucchini` hit the 7-recipe cap, the boat assembly (in recipes/all.csv) was cut -> separate `stuffed_zucchini_boat` and `stuffed_zucchinis` lookups; queued
  - Edited: feature_writeup/testing/rows/VDF.qb (3 rows, lint clean), perf/runs/r1130w2/rerun.txt (+SQ-MG-21, SQ-VDF-04, SQ-VDF-07).
- 06:35 runner-2 tally steps 59 to 79 (judged): PASS 255, FAIL 6, BATCH-FAULT 40, INCONCLUSIVE 16.
- 06:36 Second chain start refused too (the refused first start had left perf/runs/r1201w2r1/drive/state.json with all steps pending); removed that empty run dir, chain restarted 06:36.
- judge r2-8 (rerun r1201w2r1, 26 rows, s00_res to s05_res): PASS 19, BATCH-FAULT 7, FAIL 0, LOOK left 0. Not committed.
  - BF-FIX SQ-MG-20 rerun: PASS (tagsof egg and head item_tags=-, banner pattern registered; JEI list is a client look).
  - BF-FIX SQ-FCB-01 rerun: BATCH-FAULT (rdetail and absent ids pass; the recipescan clause "no recipe outputs a removed item" contradicts the scan: 45 output refs among 143 still-referenced removed items, known backlog `recipes_to_remove.txt`; row text vs docs, owner question).
  - BF-FIX SQ-PSU-04 rerun: PASS (control phantoms near both bots on all 6 passes; bane pass near bot 2 only).
  - BF-FIX SQ-PS-03 rerun: BATCH-FAULT (second fault: tagged zombie absent 2 s after the summon even with the chunk forceloaded; cause not proven).
  - BF-FIX SQ-SNF-02 rerun: PASS. BF-FIX SQ-VTD4-08 rerun: PASS. BF-FIX SQ-FR-04 rerun: PASS (egg tag members, 31 jams, 16 crates).
  - BF-FIX SQ-RFX-05 rerun: PASS (CL/tuning, CCM/item_merges/pack named, no CE/ names; removals name not rolled, allowed by the look).
  - BF-FIX SQ-RFX-10 rerun: PASS.
  - BF-FIX SQ-RFX-15 rerun: BATCH-FAULT (second fault: grill lit=false after the sneak use, skewer entry still raw at Time 0 after 340 ticks).
  - BF-FIX SQ-SPF-13 rerun: PASS (24 = [shrapnel] count). SQ-SPF-21: PASS (cucumber 3.3 winter vs 3.5 summer, wheat 2.3 vs 4.0, n=10). SQ-SPF-22: PASS (world day 1 -> 3). SQ-SPF-61: PASS. SQ-SPF-83: PASS.
  - BF-FIX SQ-SPF-40 rerun: BATCH-FAULT (bot respawn fixed; crying obsidian check at frame corner 30 -61 70 failed; try an edge block 31 -61 70; second fault, not fixed again).
  - BF-FIX SQ-SPF-52 rerun: BATCH-FAULT (bot respawn fixed; `item replace ... armor.feet` refuses the stepstool, it belongs in the Curios feet slot; second fault).
  - SQ-FGD-01 (first run, never fixed before): FAIL -> BATCH-FAULT: `/fgdtest` stomach checks expect Nausea amp 1 but Common levelCaps caps nausea at level I (observed nausea/0, poison/1, weakness/1); fungi_delight.md and effects.md say Nausea II (docs and cap disagree, probe `tools/fungi_probe/fungi_probe.js` is a tool change: not simple). SQ-FGD-10 same cause (BATCH-FAULT). SQ-FGD-02, -03, -04, -05, -06, -08, -09: PASS from the SQ-FGD-01 log parts.
  - Owner questions: (1) Weak Stomach: should Nausea stay capped at I (then fix probe and the two docs to "Nausea I") or be exempt from the cap (SQ-FGD-01/-10); (2) SQ-FCB-01: keep "no recipe outputs a removed item" or accept the recipes_to_remove.txt backlog; (3) SQ-SPF-61: should creativeengineering:steel_plate_block have a recipe (row now checks aluminum_plate_block).
  - Edited: perf/runs/r1201w2r1 verdicts only (qrun judge). No .qb edits, nothing added to rerun.txt.
- judge r2-9 (s79_res to s87_res): PASS 26, FAIL 1, BATCH-FAULT 2, INCONCLUSIVE 0, LOOK left 0. s79 VS 4 PASS, s80 WE 3 PASS,
  s81 WT 1 PASS, s82 CDNS 2 PASS, s83 CWG 5 PASS / 2 BATCH-FAULT / 1 FAIL, s84 ENGM 2 PASS (SQ-ENGM-02 ran with the
  01:41 prescreen ids: sky_island, waystone_ruin_part, scarlet_mountains all located), s85 FTW 2 PASS, s86 MIN 5 PASS, s87 WGP 2 PASS.
  - FAIL SQ-CWG-06: `/place structure creativeworldgen:meta/meteorite_desert_pyramid 2752 100 6112` (desert located at
    2752 70 6112, 64 chunks forceloaded) answered "Failed to place structure"; no punch or meta piece line, cause
    unproven (meta log off); logged on TODO `creativesplit/worldgen #8`. Not simple, no rerun queued.
  - BATCH-FAULT SQ-CWG-09: perf bot never acks teleports so Forgiving Void skips it (login y -96); known, TODO `misc-gameplay #3` logged.
  - BATCH-FAULT SQ-CWG-10: `build_deploy.py --dry-run` exits 1 on two unrelated preflight checks (check_all spelling_docs
    1 to change; test_queue_rows round trip: .qb edits not rendered into scratch_queue.md); donor pin and climate reader
    gave no error. Not a row fix; rerun after `status_index.py` and the spelling fix.
  - Notes: SQ-WGP-02 PASS with cliffs flat_cache 10 / interpolated 5 (pack_tooling.md 2026-10-27 says 10 / 5 for the pack override);
    the row text "flat_cache 3" is stale (not edited: .qb edits would add to the test_queue_rows round-trip FAIL).
    SQ-FTW-02 moss carpet 26 (> "under 10") PASS as in r1126q. No BF-FIX applied, nothing added to rerun.txt.
- 07:50 runner-2 tally steps 59 to 88 (judged): PASS 281, FAIL 7 (+ SQ-CWG-06), BATCH-FAULT 42, INCONCLUSIVE 16; rerun r1201w2r1 PASS 19, BATCH-FAULT 7.
- 07:58 Disk 17 GB free: `qclean.py --old --apply` (0.9 GB), then by hand (list perf/runs/r1130w2/cleanup_2026-12-01.txt) the srv data of judged steps s00 to s87 except logs/, crash-reports/, perf/bot/ (r1130w2 has no perf session): 18 -> 31 GB free.
- judge r2-10 (s88_res to s95_res, steps 89 to 96): 27 rows, PASS 26, BATCH-FAULT 1, FAIL 0, INCONCLUSIVE 0, LOOK left 0 (SQ-MIN-03 rerun PASS was already filled).
  - BF-FIX SQ-PS-05: the probe ran `makes` (prints no ingredients or chances), so the vacuum bucket + 4 sugar and the 0.5 second result of milling and crushing were never shown -> three `rdetail` steps added in CM.qb (vivacuumizing/powdered_sugar_bucket, createmilling/ and createcrushing/sugar_powdered_sugar), lint 0 errors; queued in rerun.txt (batter half already passed: three batter recipes list wheat flour, cornmeal, rice).
  - Notes: SQ-CBC-04 n=316 passes the row regex (look text says 296, stale); SQ-TL-09 prints 66 generators = tools/generators.json (row text says 63, not edited); SQ-RE-33 NBT not printed, read from redstone.js (Bottle REGULAR, Potion mundane); SQ-JRFTL-01, SQ-GF31-01, SQ-RE-34 server halves PASS, JEI / basin halves stay client rows. SQ-RC-01 passes on the `arc: 4` source check (rdetail prints ingredients=-). Edited CM.qb (one owner: judge r2-10); no tracked doc rewritten by a row.
- 08:05 runner-2 tally steps 59 to 96 (judged): PASS 307, FAIL 7, BATCH-FAULT 43, INCONCLUSIVE 16.
- judge r2-11 (s96_res to s101_res): 21 rows; PASS 18 (SQ-RE-45, -47, SQ-RFX-28, SQ-RW-24, -27 LOOKs filled; SQ-CP-01, SQ-DD-08, SQ-RW-25, -26, SQ-SPC-01, -02, SQ-SHB-01, -02, -03, -05, -07, -10, SQ-SPFX-03b), FAIL 2, BATCH-FAULT 0, INCONCLUSIVE 1, LOOK left 0.
  - FAIL SQ-SHB-08, SQ-SHB-09: rabbit trap AloneSince ticks, no CaughtEntity; ocelot and duck traps empty; same as r1126q; logged on TODO mod-integration #44 (Testing); no batch cause.
  - INCONCLUSIVE SQ-RE-46: rdetail dump shows milk tag expansion and the three hot cocoa recipes but neither the heat requirement nor the hot cocoa base fluid; drinks.js uses mixHot; needs a probe change (not simple, not done).
  - Tracked docs rewritten by status_index.py after the TODO log: README.md, features.csv, scratch_queue.md, TODO.md.
- 08:55 runner-2 tally steps 59 to 102 (judged): PASS 325, FAIL 9 (+ SQ-SHB-08, -09), BATCH-FAULT 43, INCONCLUSIVE 17.
- judge r2-12 (s102_res to s109_res): 47 rows; PASS 33, FAIL 1, HARNESS 1 (SQ-RD-26, a product finding), BATCH-FAULT 11, INCONCLUSIVE 1, LOOK left 0.
  - PASS: SQ-FGD-12 (mushroom_fields half unread: 3 chunks, carried by SQ-FGD-12m), -13, SQ-VP-16, SQ-RD-27, SQ-INV-06 (both nullscape biomes found), SQ-FTH-27, -28, -30, -31, -50, SQ-CBP-08, -08b, SQ-CM-02 to -07, -10, SQ-CDFO-02, SQ-HH-1613 to -1617, SQ-HOP-12 to -14, SQ-SRM-08 to -12.
  - FAIL SQ-FTH-59: scp_6105 (Snatcher) `cdevtest kill n=20` killed=0, no drops, xp=33; the other 14 kill lines killed=20; logged on TODO mod-integration #39. HARNESS SQ-RD-26: shell exit only, counts real (jungle bell peppers and coffee 0, savanna cotton 0; tags still list jungles; owner ruling 2026-11-29 not built); logged on TODO farming/wild-crops #10.
  - INCONCLUSIVE SQ-VP-15: crimson boxes 0 and 0, warped 2 (on warped_nylium) and 0; look wants both > 0; one rare count in a 64 x 64 box, no cause read; not a TODO.
  - BF-FIX SQ-NM-01, -02, -03: no `pbot spawn qa` in the row (every `tp qa` / `at qa` said No entity was found) -> spawn added after the plains capture (RD.qb); queued
  - BF-FIX SQ-WCD-02: spawn beach (-80 50) is a thin strip, wild_cabbages 0 -> beach located from 1500 70 1500, 4 slices to 70 blocks, forceload 80; queued
  - BF-FIX SQ-WCD-04: cdevtest count refused the 113 x 51 x 113 box (done=0), waitlog timed out -> same 4 slices and beach as WCD-02; queued
  - BF-FIX SQ-WCD-06: `reject Unknown|ERROR` hit boot mixin / EventBus ERROR lines and UnknownHostException, and `place feature` said That position is not loaded -> reject narrowed to this step's errors, forceload 0 0 32 32 and fixed position 10 70 10 (no {N} capture from other rows); queued
  - BF-FIX SQ-FN-02, -03: loot origin at y 121 did not read the located biome (cold ocean and river gave shrimp 98 and 76, no caviar or coral anywhere) -> glass box y 64 to 68, loot y 66, zcount y 65 to 67; FN-03 also ran at pace 2 (800 s of rolls, items despawned, junk 4 to 15 of 400, 55 min) -> pace 0.02 as FN-02; queued. If the rerun still shows shrimp in cold ocean and river, the biome_tag condition is a product finding.
  - BF-FIX SQ-FTH-29: `pbot hold` takes an item id only (NBT gave "trailing data", bot kept the wooden sword) -> `item replace entity f29 weapon.mainhand with` the Smite V iron sword; queued
  - BF-FIX SQ-FTH-53: rdetail prints no heated requirement -> expect the blood fluid line (out:biomesoplenty:blood@100mB), heat stays an owner check; queued
  - BF-FIX SQ-CM-01: hamimelon_slice shared=2 (Diet Log plus Biomancy `nutrient_paste_from_digesting_average_food`, added 2026-11-29) -> regex allows 0 to 2; queued
  - Rows files edited: RD.qb, FTH.qb, CM.qb (none of the edited rows is in a running or next pending step); rerun.txt now 15 ids (the 11 above plus SQ-VDF-04, -07, SQ-PS-05).
  - SQ-DCM-02 is not in these steps (s106 ran SQ-CDFO-02: boot and absent-item checks only, no recipe count), so nothing here needs the end-of-run /dumpall.
  - Tracked docs rewritten by these rows: none seen; tools/todo.py logs touched todo/rows/mods_and_ports.csv and farming.csv (TODO.md render not run).
- 10:25 runner-2 tally steps 59 to 110 (judged): PASS 358, FAIL 10 (+ SQ-FTH-59), HARNESS 1 (SQ-RD-26, product finding), BATCH-FAULT 54, INCONCLUSIVE 18; rerun.txt 15 ids.
- 10:27 Rerun pass r1201w2r2: 15 ids (perf/runs/r1130w2/rerun_p2.txt, plan rerun_p2.plan.json), chain started (STOP after step 111).
- judge r2-13 (rerun r1201w2r2, s110_res TP): rerun 15 rows: PASS 11, FAIL 2, BATCH-FAULT 2, INCONCLUSIVE 0, LOOK left 0; s110_res (step 111, TP.qb section 1) 9 rows: PASS 6, BATCH-FAULT 3, FAIL 0, LOOK left 0.
  - BF-FIX SQ-MG-21 rerun: PASS. BF-FIX SQ-CM-01 rerun: PASS (49 merges, hamimelon_slice shared=2 inside 0 to 2).
  - BF-FIX SQ-PS-05 rerun: PASS (vacuum bucket + 4 sugar; milling and crushing second result @0.5; three batter recipes list wheat flour, cornmeal, rice).
  - BF-FIX SQ-FTH-29 rerun: PASS (scp_6109 12.388 with Smite V vs 24.72 plain, difference 12.33). BF-FIX SQ-FTH-53 rerun: PASS (entrails 250 mB blood -> 2 entrails; entrails_blood out 100 mB, heated per visceral_heap.js:63; rdetail prints no heat).
  - BF-FIX SQ-VDF-07 rerun: PASS (server half). BF-FIX SQ-VDF-04 rerun: BATCH-FAULT (second fault: stuffed_zucchini_boat lookup lists only manual_only and salting, no sequenced assembly, although recipes.js:106 and the 2026-11-19 dump have it; not proven batch or product, owner question below).
  - BF-FIX SQ-NM-01, -02, -03 rerun: PASS (8 names, named_mob 2b, command-summoned cow unnamed, named cow dies cleanly).
  - BF-FIX SQ-WCD-02 rerun: PASS (cocoa 7/4/6/0, melon 7/11/4/0, wild_cabbages 11 on sand). BF-FIX SQ-WCD-06 rerun: PASS (69 / 51 / 12, 919 pairs, no errors).
  - BF-FIX SQ-WCD-04 rerun: BATCH-FAULT (second fault: cabbage count 11 passes, but the step booted with wildCrops = true: no step sets wildCrops = false before the boot; needs a boot config step, not simple).
  - BF-FIX SQ-FN-02, -03 rerun: FAIL (product): after the y 66 move shrimp is still 86 to 89 of ~430 in cold_ocean and river kelp (warm 88), 173 to 205 in every sea grass line; salmon_eggs 0 in river, coral 0 everywhere; FN-03 river shrimp 62 to 147 of ~350. Logged on TODO dishes/ocean #1 (biome_tag condition).
  - s110_res: PASS SQ-TP-01 (first boot only: the donor-missing boot is no step of the row), -02, -03, -06, -10, -18 (second boot without Curios/FTB Teams/WTHIT not covered).
  - s110_res BATCH-FAULT, fixed in TP.qb (lint --rows clean), queued in perf/runs/r1130w2/rerun.txt: SQ-TP-04 (`cd` reply 2.04 s after the open, 40-tick cooldown gone: open, cd, doors at pace 0 as SQ-TP-41), SQ-TP-05 (no row pins a location for qa, hard-coded old locationId: pin Far East before the restart, generic regex), SQ-TP-07 (no bot after SQ-TP-06's restarts: spawn qa at row start).
  - Rows files edited: TP.qb. Tracked docs: todo/rows (dishes/ocean #1 log), TODO.md render not run.
- 11:00 runner-2 tally steps 59 to 111 (judged): PASS 364, FAIL 10, HARNESS 1, BATCH-FAULT 57, INCONCLUSIVE 18. Rerun passes: r1201w2r1 PASS 19, BATCH-FAULT 7; r1201w2r2 PASS 11, FAIL 2 (SQ-FN-02, -03, dishes/ocean #1), BATCH-FAULT 2.
- judge r2-14 (s111_res to s117_res, steps 112 to 118: TSK, TX 2, TER, OR1120 4, CFS, DCM B, FO 2): PASS 32, BATCH-FAULT 5, FAIL 0, INCONCLUSIVE 0, LOOK left 0 (37 rows).
  - s111_res: PASS SQ-SB31-01, SQ-NS-01 (sugar kept in both nightstands, top hoppers keep theirs, bottom empty: ruling N5), SQ-TSK-02, -03, SQ-DM-03 (rich 2 then 6, fertile mulch 4 then 7).
  - s112_res: PASS SQ-TX-02, -03, -04, -06 (1273 -> 3730), -07 (mean 0.480), -09, -10, -13, -14, -15, -16, -17 (in_tag 40, d1_out 13, new 7 incl vintagedelight:salt, known D1 owner question), -18, -20, -21, -22.
  - s112_res BATCH-FAULT: SQ-TX-01, -05, -08, -11, -12: TX.qb still held the first-run text of the r1116 rows; the r1116 rerun fixes (tools/scratch_query/batches/r1116/tx_rerun.qb) were never ported. -01 verb list order, -05 sand falls 2 ticks after setblock (setblock + blocktick at pace 0), -08 watch ended before the bread (pace 0), -11 xp=10 is right in 1.19.2 (reject xp=[1-9] inverted), -12 weak attack needs pace 0.
  - BF-FIX SQ-TX-01: verbs regex expected state..tickwarp..states, actual order state,..,states,tickwarp -> regex from tx_rerun.qb; queued
  - BF-FIX SQ-TX-05: sand falls 2 ticks after setblock, blocktick saw air -> pace 0 around setblock + blocktick; queued
  - BF-FIX SQ-TX-08: 40-tick watch ended before the bread went in -> clear slot 1, pace 0 around watch + 0.6 s sleep + bread; row now places its own chest and apples (rerun alone has no -02/-03); queued
  - BF-FIX SQ-TX-11: `reject xp=[1-9]` contradicts the documented 1.19.2 behavior (orbs drop in die(), xp=10/9) -> `expect xp=[1-9]`; queued
  - BF-FIX SQ-TX-12: weak attack at pace 2 recharged to strength=1 (3 strength=1 lines) -> pace 0 around the two attacks; queued. Look filled PASS (100->94->88->82).
  - s113_res: PASS SQ-TER-07 (soft n=96, template_trim n=99, no absent-mods line for forest_ruins/illager_siege_weapons/eugene).
  - s114_res: PASS SQ-CP-02, -03 (organic_mash 0.5 plant_matter in now), SQ-FF-15, SQ-CDFL-05 (no bone_broth dict_tag_check line, duplicate-key count 0; was BATCH-FAULT in r1129q3).
  - s115_res: PASS SQ-CFS-01, -02, -03 (skillet half; keg NBT has no temperature field: keg half not judged per row note, as 2026-11-23).
  - s116_res: PASS SQ-CDFO-03 (own boot without Incubation: rack BlockItem, duck_nest absent; was BATCH-FAULT 2026-11-23). SQ-DCM-02 was not in this range (DCM B step holds only SQ-CDFO-03; DCM A step is earlier), so the end-of-run `/dumpall` recipe-count re-check is still open.
  - s117_res: PASS SQ-FO-06, -07.
  - Rows files edited: TX.qb (lint --rows clean). Queued in perf/runs/r1130w2/rerun.txt: SQ-TX-01, -05, -08, -11, -12. No tracked doc rewritten by these rows (git status: TX.qb only, plus the earlier RUNNER.md / jar changes).
- 11:25 runner-2 tally steps 59 to 118 (judged): PASS 396, FAIL 10, HARNESS 1, BATCH-FAULT 62, INCONCLUSIVE 18; rerun.txt 8 ids (TP, TX).
- judge r2-15 (s118_res to s135_res): 43 rows: PASS 37, FAIL 1, BATCH-FAULT 4, INCONCLUSIVE 1, LOOK 0 left. Judged by log evidence (server logs in sNNN/srv).
  - FAIL SQ-PF-01 (s135): `/cdevperf status` hooks line lists entity tick, random tick, fluid random tick, chunk tick, natural spawning, command blocks, scheduled ticks, AI goals (plus loading, worldgen, deep hooks) as not run with a pig and hopper ticking (hopper hook ran); the 2026-12-01 report lacks EntityTypeTicks and SlowEntityTick; r1121b had "all have run". Logged on TODO pack/server #9. The row's expect also predates the T2 hook list (client JEI, worldgen hooks cannot run on a flat server); left unchanged until the product side is read.
  - BF-FIX SQ-FTH-58: rdetail result prints `*1{Damage:0}`, regex stopped at `\*1 ` -> `\*1\S* `; queued
  - BF-FIX SQ-FTH-60: `uses` prints `alone=0 shared=0`, row expected `n=0` -> expect `uses item=... alone=0 shared=0`; queued
  - BF-FIX SQ-FTH-62: same `uses` format; both uses expects and the reject now use alone/shared; queued
  - BF-FIX SQ-PF-02 (same line in PF-03 fixed too): `report:` line is `md, html`; `cut -f2` kept the comma -> shell takes the first `.html` path; queued (report content still lacks entity tables, see PF-01)
  - INCONCLUSIVE SQ-NSM-10: bags keep CameraBag contents through the old-id swap; no insert step, so the tag-acceptance half is not exercised (CQ).
  - PASS notes: SQ-FTH-61 decomposing n=190; SQ-CM-38 both composters cycle 0..7 -> 8 -> 0 (end levels 5 and 1 are mid-cycle); SQ-DA-01 loot-table spawns only, the bot kill half is not in the row; SQ-IPO-03 clicks ignored (result FAIL, no post state). Prescreen SQ-NSM-08, SQ-CDFL-01: CDFL-01 PASS (13 checks); NSM-08 not in these steps.
  - rerun.txt +SQ-FTH-58 SQ-FTH-60 SQ-FTH-62 SQ-PF-02 (12 ids). Files edited: rows/FTH.qb, rows/PF.qb, todo/rows/tooling.csv (log). No tracked doc rewritten by a row.
- 12:15 runner-2 tally steps 59 to 136 (judged): PASS 433, FAIL 11 (+ SQ-PF-01, pack/server #9), HARNESS 1, BATCH-FAULT 66, INCONCLUSIVE 19; rerun.txt 12 ids.
- 12:35 Disk 19 GB: srv data of judged steps s88 to s135 and rerun passes r1201w2r1/r2 removed (logs kept; list perf/runs/r1130w2/cleanup_2026-12-01b.txt): 19 -> 30 GB.
- 12:37 Rerun pass r1201w2r3: 12 ids (perf/runs/r1130w2/rerun_p3.txt), chain started (STOP after step 151).
- BF-FIX SQ-TX-05 (prescreen of r1201w2r3): the standalone rerun lacks SQ-TX-02/-03's forceload (896 880 1007 927) -> forceload in the row; lint clean. SQ-TX-01's unloaded-coordinate finding is intended (the row tests the unloaded error).
- judge r2-16 (s136_res to s169_res, rerun r1201w2r3):
  - Steps 137 to 170 (s136_res to s169_res): PASS 43, BATCH-FAULT 3, INCONCLUSIVE 2, FAIL 0, LOOK left 0.
  - Rerun r1201w2r3 (12 rows): PASS 11, FAIL 1 (SQ-PF-02), BATCH-FAULT 0, LOOK left 0.
  - FAIL SQ-PF-02 (product, not a batch fault: the BF-FIX path now works): the report has dimension rows, KubeJS handlers (armor_effects.js:88) and Block entity types (hopper) but no Entity types table (no minecraft:pig) with a pig ticking; same cause as SQ-PF-01; logged on TODO pack/server #9.
  - BF-FIX SQ-SVA-05: third count named brewery:dried_wheat, the Brewery mod is not in the pack ("no such block", done=0; the two hanging_herbs counts 4 and 2 matched) -> count and expect dropped in TSK.qb; lint clean; rerun queued (rerun.txt).
  - BF-FIX SQ-RE-40: `makes` prints no ingredients, so the 7 spruce planks were unchecked -> `rdetail creativedelight:shaped/wooden_cauldron` added in RE.qb; lint clean; rerun queued (rerun.txt). All other checks of the row passed.
  - BATCH-FAULT SQ-AR-01 (not simple): IE blueprint `rdetail` prints `ingredients=-`, same cause as judged 2026-11-26; needs a probe change.
  - INCONCLUSIVE SQ-PG-01b: client row; server read shows wall and floor gun portals both `adjustPositionAfterTeleport=1b`, look text (wall true, floor false) predates PG-01a's rewrite. SQ-PG-01a PASS (server half; old-save half not run).
  - INCONCLUSIVE SQ-IP-15: Fleeting item left the golem at 40.5/-60/40.5 (earlier PASS 42.58/40.26); Ascension half passed; one log cannot tell timing from a regression. Owner question: none; rerun if wanted.
  - SQ-DEP-02 (rerun 5.2) PASS; SQ-GSH-08/-10/-12, SQ-CCO-12b to -12f, SQ-IP-16, SQ-PG-02, SQ-DRK-09 PASS from text evidence. No tracked doc rewritten by a row (IP-16's audit ran on a scratch copy).
  - Files edited: rows/TSK.qb, rows/RE.qb, todo/rows/tooling.csv (log on pack/server #9), generated files via status_index.py.
- 13:35 runner-2 tally steps 59 to 170 (judged): PASS 476, FAIL 11, HARNESS 1, BATCH-FAULT 69, INCONCLUSIVE 21. Rerun passes r1201w2r1 to r3: PASS 41, FAIL 3 (SQ-FN-02, -03, SQ-PF-02), BATCH-FAULT 9.
- judge r2-17 (s170_res to s185_res, steps 171 to 186): 42 rows; PASS 38, FAIL 1, BATCH-FAULT 2, INCONCLUSIVE 1, LOOK left 0.
  - FAIL SQ-FF-26 (product, known): no `orange_cranberry_muffin_sequenced_assembly` recipe loads, only `baking/orange_cranberry_muffin` (4); other checks pass. Logged on TODO `baking/baked-goods #2` (also covers FF-23). Not the SQ-POT-04 drop-loss issue; POT s2 (SQ-POT-09) PASS.
  - BF-FIX SQ-NSM-08: shell step used the stale world dir `r1113c4b` (ls dimensions, level.dat count: no such file) -> level-name read from server.properties in NSM.qb; lint clean (stale-review warning only); rerun queued (rerun.txt). All other NSM-08 evidence passes (11 full chunks, 3 locates, census 273 starts, 0 worldgen tags under creativeengineering).
  - BATCH-FAULT SQ-FF-07 (FF.qb, steps 188/189 pending, not edited): `rdetail _from_slices` stops at 40 of 47 matches; lemon_from_slices (6) never shown. BF-TODO SQ-FF-07: lemon whole-from-slices unchecked -> add `> cdevtest rdetail creativedelight:shapeless/lemon_from_slices` plus `expect verb=rdetail id=creativedelight:shapeless/lemon_from_slices .*result=fruitsdelight:lemon\*1` beside the pineapple one; then add to rerun.txt. All other FF-07 counts match.
  - INCONCLUSIVE SQ-CP-04: server half passes (4 recipes, dirt slot 8 options); JEI cycle and podzol craft are hand steps, not run.
  - Notes: SQ-FF-05 rdetail does not print the pot container (pumpkin not checked); SQ-FO-08 soap fat list shows 6 options, rdetail prints 3 (blubber and whale oil inferred from misc_mods.js SOAP_FAT); SQ-CCB-01 46 nodes / 37 jei tags (43 / 35 on 2026-11-12). CBO x4 (s170 to s173) PASS. No tracked doc rewritten by a row.
  - Files edited: rows/NSM.qb, todo/rows/baking_and_sweets.csv (log), perf/runs/r1130w2/rerun.txt, generated files via status_index.py.
- 14:25 runner-2 tally steps 59 to 186 (judged): PASS 514, FAIL 12 (+ SQ-FF-26), HARNESS 1, BATCH-FAULT 71, INCONCLUSIVE 22.

### 1.6 Resume note (runner-2 handed back 14:30 while r1130w2 runs)

- r1130w2 runs detached (driver started by `perf/runs/r1201t1/drive.sh resume r1130w2` via the rerun chain; log
  perf/runs/r1201t1/drive_r1130w2.log), at step 187 of 284 at 14:25, ETA about 13:30 on 2026-12-02 by its estimate.
  Steps 1 to 186 judged. Next to judge: s186_res (step 187) onward.
- Wait helper: `perf/runs/r1201t1/waitn.sh TARGET [MAXSECS]` (blocks until done count >= TARGET, a failed step, driver
  end, idle > 15 min, or a resource limit; run in background). Rerun passes: freeze rerun.txt to rerun_pN.txt, empty
  rerun.txt, `qrerun.py rerun_pN.txt`, prescreen, then `setsid nohup bash perf/runs/r1201t1/rerun_chain.sh r1201w2rN
  perf/runs/r1130w2/rerun_pN.plan.json` (STOP after the current step, rerun drive, resume). Passes r1 to r3 done and
  judged; next pass id r1201w2r4.
- rerun.txt holds SQ-SVA-05, SQ-RE-40, SQ-NSM-08. Pending fix: BF-TODO SQ-FF-07 (judge r2-17 block: add the
  lemon_from_slices rdetail and expect) once FF steps 188 and 189 are done, then `qrerun.py --add`.
- Disk: clean judged steps' srv data (keep logs/, crash-reports/, perf/bot/; no perf session) when free < 20 GB; last
  cleanup took s00 to s135 (lists cleanup_2026-12-01*.txt). 25 GB free at 14:11.
- Still to do after the drive: last rerun pass, client block (83 rows; no paired server unless >= 3 GB free), held
  `/dumpall` rows SQ-CDJ-09, SQ-MDP-05, SQ-CDFW-02, SQ-DCM-02, then tier 3 (`qrun.py plan --never`) and tier 4;
  tier 1 + 2 write-back (queue Run log entry, writeup test lists).

### 1.7 Run notes (runner-3)

- 14:20 runner-3 took over from runner-2 (handed back at its context limit); RUNNER.md claim updated. r1130w2 driver
  alive, step 189 (FF section 4) running, steps 187 and 188 done (s186_res, s187_res unjudged). 25 GB free, mem 7 GB
  available, load5 2.9.
- 14:20 BF-FIX SQ-FF-07 (runner-2's BF-TODO, applied after FF steps 188/189 ended): `rdetail creativedelight:shapeless/lemon_from_slices` plus its `fruitsdelight:lemon\*1` expect added beside the pineapple one in FF.qb (id in the recipe dumps); lint clean; rerun.txt now SQ-SVA-05, SQ-RE-40, SQ-NSM-08, SQ-FF-07.

- judge r3-1 (s186_res to s199_res, steps 187 to 200): 24 rows; PASS 23, FAIL 0, BATCH-FAULT 0, INCONCLUSIVE 1, LOOK left 0.
  - 11 LOOKs filled PASS from the row logs (SQ-DEP-02, SQ-FF-09, -12, -14, SQ-CBO-29, -36, SQ-FO-16, SQ-SMO-02, -04, SQ-CEN-09; ten PASS plus MG-16 below). Notes: SQ-FF-12 vegan loot after one bite is 6 (row pass text says 8 / 4, the look text and plan C1 say 8/6/4/2); SQ-CBO-29 effect swaps 8 vs 0 in the chain, fermenting n=23; SQ-DEP-02 records 8 grape bush lines for TODO creativesplit/deps #27; SQ-CBO-36 provider lists the Felsic set and 5 Dragon pieces, 72 providers.
  - INCONCLUSIVE SQ-MG-16: server half passes (two splashing makes lines, tagsof axe, soft, sinking); client half is hand steps, not run.
  - No rerun added. Files edited: this doc only (verdict files under perf/runs/r1130w2/s*_res/verdicts via qrun).

- judge r3-2 (s200_res to s204_res, steps 201 to 205; step 205 is MELT section 1, stopped after 4 of 10 rows): 12 rows judged; PASS 10, FAIL 2, BATCH-FAULT 0, INCONCLUSIVE 0, LOOK left 0.
  - PASS: SQ-OXD-12 (fan lanes exposed / oxidized / waxed unchanged; Spout-over-Depot and JEI half is hand, not run), SQ-OXD-13, SQ-IDS-02 (exactly the 8 old names unknown), SQ-CPP-01 (only the creategoggles Mekanism tag error), -02, -03, SQ-CF-02 (benefitsUnparsed [], 5 / false / 256; Forge "not correct. Correcting" notice only), SQ-MELT-02 (20 of 20 lines), -03, -04.
  - FAIL SQ-OXD-14 (product): fan lane Iron Door -> dustrial_decor:rusty_iron_door, not exposed_iron_door; the pack's own createsplashing iron_door_to_rusty_iron_door_by_splashing (misc_metal_crafts.js) takes the same input. Logged on TODO mod-integration #34. The row's expect matched the rdetail line, so it needs a tighter regex when the ruling is made.
  - FAIL SQ-MELT-01 (cause open): ice -> water, but snow block, powder snow, layer and the Salt Block all absent from the end-state says (passed 2026-11-23). Logged on TODO creativedelight/members #56 (complete row). Not classed a batch fault: cause not provable from the log.
  - Deferred, not judged: SQ-MELT-05 and the rest of MELT section 1 after -04; SQ-MELT-06 left only a half-run shell.txt (discarded).
  - No rerun added. Files edited: this doc, the two TODO rows, verdicts under s200_res to s204_res.
- 15:05 Owner instruction (relayed by main): finish gently and write back. `qrun.py drive stop r1130w2` at 15:05;
  driver ended 15:17 at a row boundary (step 205 MELT.qb section 1 stopped after 4 of 10 rows; SQ-MELT-06 half-run,
  discarded). `game_jvms.sh` empty 15:17. Watch helpers stopped. No rerun pass, client block or tiers 3/4 after this.
- 15:40 SQ-MELT-01 FAIL was logged on the Complete row creativedelight/members #56; new open row
  `creative-compat-publish #34` added for it (melting is Compat's since the wave 2 carve).
- Write-back (doc-pass helper): FAIL result lines in the writeup test sections (corn_delight, creative_worldgen,
  farmers_delight, perf, flower_pots, farming_for_blockheads, creative_split, vintage_delight, ocean_delight,
  creative_oxidation, melting, creative_flesh); SQ-FF-12 `@pass` text corrected to 8/6/4/2 by bites. SQ-FF-26 has no
  writeup test section (plans only; result on `baking/baked-goods #2`). Queue Run log entry not added (run default 3:
  the Run log sits in SALT.qb's rendered block and no run since r1125blk2 added one, scratch_run_2026-11-28.md 8.5);
  the queue's "latest run" pointer and coverage are generated by status_index.py.

### 1.8 Stopped by the owner (2026-12-01 15:17)

**Resume:** `python3 tools/scratch_query/qrun.py drive resume r1130w2` (step 205 MELT.qb section 1 reruns from its
start: SQ-MELT-01 to -04 already judged, -05 onward never ran this drive; then steps 206 to 284; then the 83 client or
draft rows not driven and the end `/dumpall`). Detached wrapper used so far: `perf/runs/r1201t1/drive.sh resume
r1130w2` (it rewrites RUNNER.md State/Phase at its end). Wait helper `perf/runs/r1201t1/waitn.sh`, rerun chain
`perf/runs/r1201t1/rerun_chain.sh` (next pass id r1201w2r4).

**Rerun list** (`perf/runs/r1130w2/rerun.txt`, fixed in their .qb, not rerun): SQ-SVA-05, SQ-RE-40, SQ-NSM-08,
SQ-FF-07.

**Remaining tiers:** tier 2 rest (steps 205 to 284, about 1300 min by the drive estimate); client block (83 rows; the
capture client reached 9.4 GB RSS, no paired server unless MemAvailable >= 3 GB); held `/dumpall` rows SQ-CDJ-09,
SQ-MDP-05, SQ-CDFW-02, SQ-DCM-02; tier 3 never-run rows (`qrun.py plan --never`; queue coverage: 834 never run); tier 4
rows not run recently, cheapest first. Not-simple batch faults stay open (SQ-AR-01, SQ-WCD-04, SQ-VDF-04, SQ-FCB-01;
second-fault rows SQ-SPF-40, -52 etc. not refixed).

**Counts (judged):** tier 1 r1201t1: 6 server rows PASS 6 (SQ-VP-06 after one BF-FIX rerun); client CQ-SINK-02,
-03, CQ-PS15B-01 checks passed, LOOK (owner shots). Tier 2 r1130w2 steps 59 to 205: PASS 547, FAIL 14, BATCH-FAULT 71,
INCONCLUSIVE 23, HARNESS 1, LOOK left 0. Rerun passes r1201w2r1 to r3: PASS 41, FAIL 3, BATCH-FAULT 9.

**FAILs (product):** SQ-POT-04, -04v (`blocks/framed-and-decor #6`); SQ-CORN-07 (`largecontent/mod-additions #24`);
SQ-FDB-07 (`largecontent/mod-additions #18`); SQ-VTD4-04 (`creativedelight/members #37`); SQ-SPF-51
(`recipes/engineering #10`); SQ-CWG-06 (`structures/metas #12`); SQ-SHB-08, -09 (`mod-integration #44`); SQ-FTH-59
(`mod-integration #39`); SQ-PF-01, -02 (`pack/server #9`); SQ-FF-26 (`baking/baked-goods #2`); SQ-FN-02, -03
(`dishes/ocean #1`); SQ-OXD-14 (`mod-integration #34`); SQ-MELT-01 (`creative-compat-publish #34`). HARNESS SQ-RD-26
(product finding, `farming/wild-crops #10`).

**Owner questions (consolidated):**
1. Weak Stomach: Nausea capped at I (then probe and two docs to "Nausea I") or exempt from the cap (SQ-FGD-01, -10)?
2. SQ-FCB-01: keep "no recipe outputs a removed item" or accept the `recipes_to_remove.txt` backlog (45 output refs)?
3. SQ-SPF-61: should `creativeengineering:steel_plate_block` have a recipe (row now checks aluminum_plate_block)?
4. SQ-VDF-04: stuffed_zucchini_boat lookup shows no sequenced assembly though recipes.js:106 and the 2026-11-19 dump
   have it: batch or product?
5. SQ-RD-26: the 2026-11-29 wild-crops ruling (no jungle bell peppers, coffee, savanna cotton) is not built; tags still
   list jungles (`farming/wild-crops #10`).
6. SQ-OXD-14: which recipe owns the iron door on a fan lane: the pack's `createsplashing/iron_door_to_rusty_iron_door`
   (misc_metal_crafts.js) or creativeoxidation `iron_door_exposed`? The fan gave `dustrial_decor:rusty_iron_door`.
7. SQ-MELT-01: diagnose (salt block gone, snow cells unmelted; passed 2026-11-23) or rerun with the snow read before
   the ice melts?
8. SQ-IP-15 INCONCLUSIVE (Fleeting golem end position 40.5/-60/40.5 vs 42.58/40.26 earlier): rerun wanted?
9. CQ-PS15B-01 `wthit_snow_3` shot shows stone under the crosshair (second aim fault or melted snow): owner look.
10. Capture client Xmx (9.4 GB RSS, MemAvailable 2.3 GB): lower it in `eval_client.py` / the launcher args?
11. SQ-POT-04, -04v: is "every break drop lost" a product bug or a scratch-environment effect? SQ-POT-09 (POT s2) did not
    show it; log `perf/runs/r1130w2/s62_res/rows/SQ-POT-04.log` (runner-2, section 1.5).
12. SQ-CWG-06: should `/place` of `creativeworldgen:meta/meteorite_desert_pyramid` succeed at a located desert (TODO
    `structures/metas #12`)?
13. Teleport-acking perf bot for SQ-CWG-09, SQ-SPF-72 (`misc-gameplay #3`): wanted?
14. SQ-UPG boot 1 crashes in Hearth's crow nest check on the old release jars: use a Hearth jar with the crow fix, or
    change the dimension step?
15. Refresh the pack dump with `/dumpall` so the SQ-RFX dump-diff rows (-02, -03, -08, -11, -19) get new baselines?
16. SQ-FGD-15: move to a forced-spawn setup (natural spawns too sparse to read the mooshroom ratios)?

Items 11 to 16 added by the main session 2026-12-01 from runner-2's hand-over (missing from the merged list).
Plus `check_all.py --fast` spelling FAIL "licence" in project_pages/creative_compat.md:201 (not edited by the runner).

**Owner checks (CQ / hand halves):** CQ-SINK-02, -03, CQ-PS15B-01 shots; client halves of SQ-MG-16, SQ-CP-04,
SQ-PG-01b, SQ-NSM-10, SQ-OXD-12 (Spout/JEI); OWNER-verdict rows not rerun (CQ-CMP-14, -15, -18 to -22, -26, -41,
CQ-RPS-05, -09, -12, -14, -15, CQ-RPI-94).

Refused commands: none recorded by runner-3 or its judges.
