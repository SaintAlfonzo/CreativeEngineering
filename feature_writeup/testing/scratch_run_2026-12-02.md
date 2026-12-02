# Scratch run 2026-12-02

## 1. r1201d: pack 1.3.0 deploy scratch tests (owner request via orchestrator session creativeengineering2-42, 2026-12-01)

Runner: runner subagent of the orchestrator, unattended (skill `scratch-test` "Unattended running"). Owner goal: scratch
tests focused on the 1.3.0 deploy ([plan_1.3.0.md](../plan_1.3.0.md) B1 to B7 done, payload in `deploy/latest/`,
commit 8d786f669), ordered by rows per minute of boot and step time, widening scope from there; batch faults fixed
in-run by fixer subagents, rows likely to FAIL for other reasons after the fix wave. Phase 1 (offline prep, no JVM)
2026-12-01 23:30 to 2026-12-02 00:10; phase 2 (the drive) starts on the orchestrator's GO. Results `perf/runs/r1201d/`.

### 1.1 Rows source (queue removed)

The scratch queue (`feature_writeup/testing/rows/*.qb`) was removed in 819129056 (process slim-down session 3), after
r1130w2 stopped: its drive state still names those files, so `qrun.py drive resume r1130w2` cannot run. The runner
tools still work on a `.qb` a run writes (slimdown_report_3.md), so the 207 row files plus `_accepted.csv` and
`_lint_baseline.csv` were restored unedited from `819129056^` into `tools/scratch_query/batches/r1201d/rows/` (part A:
a run's batch). Every planner, prescreen and drive call of this run sets
`QROWS_DIR=$PWD/tools/scratch_query/batches/r1201d/rows` (also on `drive resume`). r1130w2 stays stopped; its pending
steps run inside r1201d (tier b), so do not resume r1130w2.

### 1.2 Scope and order (narrowest reading)

Plan builder `tools/scratch_query/batches/r1201d/mkplan.py` (tiers in its docstring) from `release.json` (`qrun.py plan
--release --json`) and `failed_never.json` (`qrun.py plan --check --failed --never --json`), both saved beside it.
Output `perf/runs/r1201d/plan.json` (511 rows) and `perf/runs/r1201d/steps.csv` (225 drive steps: tier, file, section,
rows, estimate, rows per minute). Inside a tier: run-phase order (server, longwait, worldgen, long), then steps by
rows per estimated minute, highest first.

| Tier | Scope | Steps | Rows | Estimate |
|---|---|---|---|---|
| a | Release gate: T3 and T1 rows of every own jar (16 SMK smoke sections, SQ-PROC-14) | 17 | 57 | 82 min |
| b | r1130w2 leftovers: pending and stopped steps (205 onward) plus `rerun.txt` (SQ-SVA-05, SQ-RE-40, SQ-NSM-08, SQ-FF-07) | 83 | 140 | 1328 min |
| c1 | Other open server-side rows: never run, LOOK, INCONCLUSIVE, HARNESS | 53 | 145 | 1038 min |
| c2 | Last verdict BATCH-FAULT (r1130w2's 71 + 9 among them): after the batch-fix wave | 40 | 76 | 798 min |
| c3 | Last verdict product FAIL (likely to fail again) | 25 | 72 | 328 min |
| p | Postponed known likely fails and held `/dumpall` rows | 7 | 21 | 65 min |

Not taken: drafts (230), client rows (4 release-tier clients plus the 83 r1130w2 client or draft rows; client block
after the server tiers, owner-eyes rows deferred), OWNER-verdict rows, the 1379 jar-changed passed rows (every own jar
was rebuilt in B2; `plan --check` puts them at about 1000 to 2600 min: the next widening step after tier c).

Postponed (tier p): SQ-UPG-01 to -16 (boot 1 crashes in Hearth and Harvest's crow nest check on the old release jars,
TODO generators-and-tests #46), SQ-VDF-04 (zucchini boat sequenced assembly, #49, maybe a stale dump), SQ-DCM-02
(Splash Milk alias rerun, creativecommon/publish #5), SQ-CDJ-09, SQ-MDP-05, SQ-CDFW-02 (held for a `/dumpall`; run
default 5: `/dumpall` on the first boot of phase 2, server-safe dumps copied back, before tier p).

### 1.3 Preflight (phase 1, offline)

- Skill gotchas.md has no "Before the first boot" section (SKILL.md line 11 names one); read the topic sections instead.
- `game_jvms.sh` empty; `jarstamp.py pending`: 0 built, not installed (mods/ = the staged 1.3.0 jars).
- Prescreen `qprescreen.py --plan-json perf/runs/r1201d/plan.json` (`prescreen.txt`, `prescreen.json`): 151 steps,
  first pass 38 likely on 38 rows. Fixed: the 2 `likely var` rows (SQ-CS2-03 reads {H1} from SQ-CS2-01, SQ-VH-07 from
  SQ-VH-04 and -06): the capture rows now run in the same step (mkplan.py `CAPTURES`; plan change, no `.qb` edit).
  Left: 36 `likely unloaded` (WO 10, FTH 4, TER 3, WGE 3, WG30 2, UC 2, FGD 2, and one each BBQ2, DNR, EF, IP, MELT,
  PTH, SHB, SPF, SVA, UPG): coordinates reached by `tp`, bots, `locate` or `/place`; SQ-WO-01, -10, -31, -32, SQ-UC-03,
  SQ-SPF-71, SQ-PTH-12, SQ-MELT-24, SQ-PRT-05 passed before with the same steps, and the BATCH-FAULT histories of
  SQ-EF-05, SQ-FGD-12m, -15c, SQ-SVA-03, SQ-UC-02 name other causes, so none is a proven simple fix (run default 11);
  the judge checks them if they fault. Tier a has no likely finding; 8 are in tier b. 52 risk findings.
- Disk: 22 GB free before; `qclean.py --old --apply --need 79` freed 4.0 GB (r1130w2 finished steps' srv,
  `perf/cleanup/2026-12-01_2357_old.csv`): 26 GB free (95 %). The 0.35 GB per step rule gives 79 GB for 225 steps,
  but r1130w2's finished `srv/` dirs averaged under 0.1 GB, so about 22 GB plus the 10 GB margin; `qclean.py --all`
  (dry run 19 GB: perf recordings 8.4, srv 8.4, parse cache 2.3) not applied in phase 1; clean at step boundaries in
  phase 2 when free < 20 GB.
- `check_all.py --fast`: 53 run, 0 failed (WARN dirty_tree: `feature_writeup/todo/scratchpad.md` changed by another
  session during the run).
- RUNNER.md not claimed (phase 1); State idle.

### 1.4 Phase 2 start (on GO)

1. Claim RUNNER.md; `game_jvms.sh` empty; `df -h /`.
2. `bash tools/perf/session/perf_session.sh start r1201d` (run default 4, bulk run).
3. `QROWS_DIR=$PWD/tools/scratch_query/batches/r1201d/rows python3 tools/scratch_query/qrun.py drive start r1201d
   --plan-json perf/runs/r1201d/plan.json`; `/dumpall` on the first boot (run default 5).
4. Batch-fix wave before tier c2: judges and fixers on tier b's and c1's BATCH-FAULT rows, `qrerun.py --add`.

### 1.5 Run notes

- 2026-12-02 00:10 phase 1 done (runner); waiting for GO.

### 1.6 Phase 2 changes (orchestrator GO, 2026-12-02 00:10)

- Coordinator input (plan_1.3.1.md sections 11, 12): SQ-JFP-01 to -05, -01b, SQ-PS15-07, SQ-RFX-02, -03, -08, -11,
  -19, SQ-POT-04v moved to c1 (rerun or look). farming/crops #42, gameplay/time #4 (TI-30, TI-31) and mobs/tweaks #2
  (MT-38) have no server rows (client or in-game checks in time.md and briefs/mobs_tweaks.md): not planned. Row-text
  fixes first, moved to c2 for the fixer wave: SQ-FN-02, -03 (dishes/ocean #1), SQ-FDB-07 (largecontent/mod-additions
  #18), SQ-PF-01, -02 (pack/server #9), SQ-MELT-01 (creative-compat-publish #34), SQ-IP-15 (generators-and-tests #50),
  SQ-AR-01, SQ-WCD-04, SQ-SPF-40, -52 (#40), SQ-HH-1232 (hearth-and-harvest #2).
- SQ-UPG-01 to -16 deferred, not planned: boot 1 needs the frozen 1.2.02 jar set; `deploy/latest` is 1.3.0 now,
  `deploy/history/1.2.02.json` lists names only (no hashes), git at 40ed32be tracks no payload jars, and
  `jar_archive/` has no 1.2.02 own builds (no `creativecommon-1.1.0.jar`). The crow `spawnRadius 0` prep is also open.
- Held rows: SQ-CDJ-09 and SQ-MDP-05 read only their own boot, so they moved to c1. SQ-CDFW-02 compares the server's
  tags with the instance dump in `kubejs/exported` (2026-11-19); refreshing that dump is an edit under `kubejs/`
  (run default 2) and owner question 15, so it stays in tier p. First-boot `/dumpall`: row PRB-DUMP-01
  (`tools/scratch_query/batches/r1201d/dump.qb`) at the head of the first boot, dumps copied to
  `perf/runs/r1201d/dumpall/`, not into the instance.
- Boots shared: each tier's plan bundled with `qbundle.py --chunk 40` (`tools/scratch_query/batches/r1201d/bundles/<tier>/`).
  Steps of one rows file and section merge across tiers in one drive, so the tiers run as three drives:
  `r1201d` = tiers a, b, c1 (`perf/runs/r1201d/drive_ab_c1.plan.json`, 94 steps, 345 rows, about 37 h; tier a is
  steps 1 to 5, about 42 min), then `r1201d2` = c2 after the fixer wave (`drive_c2.plan.json`, 28 steps, 84 rows, about
  13 h), then `r1201d3` = c3 and p (`drive_c3p.plan.json`, 15 steps, 67 rows, about 4 h). Boot-dependency stubs and
  repeats dropped (the drive brings lower `@boot` rows along itself). Prescreen of the first drive: 25 likely, all
  `unloaded` of the kinds in 1.3, 29 risk (`prescreen_ab_c1.txt`).
- Perf session r1128g (open, collector dead since r1128g) closed; perf session r1201d started 00:20.
- Drive wrapper `perf/runs/r1201d/drive.sh start|resume RUN [PLAN]` (sets QROWS_DIR, log `drive_RUN.log`); judging is
  the orchestrator's (scratch-judge agents).

### 1.7 Run notes (phase 2)

- 00:21 drive r1201d started (setsid, wrapper above); RUNNER.md claimed by qdrive, Runner line set. Disk 22 GB free.
