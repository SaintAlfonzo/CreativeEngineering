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
