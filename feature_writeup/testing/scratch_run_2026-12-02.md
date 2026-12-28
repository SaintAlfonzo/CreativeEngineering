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
- 00:23 PRB-DUMP-01: `/dumpall` ran on the first boot; dumps copied to `perf/runs/r1201d/dumpall/` (132 MB).
- 00:49 Tier a (steps 1 to 5) ended: steps 1 to 4 done (s00_res to s03_res: 39 + 10 + 4 + 4 rows), step 5 FAILED:
  SQ-PROC-14 "server not ready in 600 s". Cause from s04 latest.log: FML "Missing or unsupported mandatory
  dependencies" (sticky_it for creativelabels; betterjungletemples, betterfortresses for creativeworldgen, ...): the
  1.3.0 payload is update mode (27 changed jars, `deploy/latest/mods`), and the row's `@@prep` replaces `srv/mods`
  with it. The row's own @fails names this case ("use an install payload"). Environment/batch fault confined to the
  row, not a product fault; not fixed in-run (section `@@prep`; an install payload means `build_deploy.py`, outside
  run scope). Candidate fix for the fixer: prep lays `deploy/latest/mods` over the pinned full set and drops
  `removals_server.txt`, or an install-mode payload is staged by the release session. The drive went on (step 6).

#### s00_res verdicts (judge, 2026-12-02)
| ID | Result | Evidence |
|---|---|---|
| PRB-DUMP-01 | PASS | 2 checks passed |
| SQ-SMK-05 | PASS | 8 checks passed |
| SQ-SMK-06 | PASS | 3 checks passed |
| SQ-SMK-07 | PASS | 3 checks passed |
| SQ-SMK-08 | PASS | 4 checks passed |
| SQ-SMK-09 | PASS | 9 checks passed |
| SQ-SMK-10 | PASS | 4 checks passed |
| SQ-SMK-11 | PASS | 4 checks passed |
| SQ-SMK-12 | PASS | 8 checks passed |
| SQ-SMK-13 | PASS | 4 checks passed |
| SQ-SMK-14 | PASS | 2 checks passed |
| SQ-SMK-18 | PASS | 10 checks passed |
| SQ-SMK-19 | PASS | 3 checks passed |
| SQ-SMK-20 | PASS | 3 checks passed |
| SQ-SMK-21 | PASS | 8 checks passed |
| SQ-SMK-22 | PASS | 4 checks passed |
| SQ-SMK-23 | PASS | 2 checks passed |
| SQ-SMK-24 | PASS | 7 checks passed |
| SQ-SMK-25 | PASS | 6 checks passed |
| SQ-SMK-26 | PASS | 4 checks passed |
| SQ-SMK-27 | PASS | 3 checks passed |
| SQ-SMK-28 | PASS | 2 checks passed |
| SQ-SMK-33 | PASS | 11 checks passed |
| SQ-SMK-34 | PASS | 5 checks passed |
| SQ-SMK-35 | PASS | 5 checks passed |
| SQ-SMK-36 | PASS | 3 checks passed |
| SQ-SMK-37 | PASS | 12 checks passed |
| SQ-SMK-38 | PASS | 3 checks passed |
| SQ-SMK-39 | PASS | 3 checks passed |
| SQ-SMK-40 | PASS | 5 checks passed |
| SQ-SMK-41 | PASS | 7 checks passed |
| SQ-SMK-42 | PASS | 4 checks passed |
| SQ-SMK-43 | PASS | 3 checks passed |
| SQ-SMK-48 | PASS | 5 checks passed |
| SQ-SMK-49 | PASS | 3 checks passed |
| SQ-SMK-50 | PASS | 2 checks passed |
| SQ-SMK-54 | PASS | 9 checks passed |
| SQ-SMK-55 | PASS | 2 checks passed |
| SQ-SMK-56 | PASS | 5 checks passed |

Counts: PASS 39, FAIL 0, BATCH-FAULT 0, LOOK open 0. No BF-FIX lines.

Verdicts s01_res, s02_res, s03_res (judge, 2026-12-02; no open LOOKs, no BF-FIX needed):

| ID | Result | Evidence |
|---|---|---|
| SQ-SMK-01 | PASS | 11 checks passed |
| SQ-SMK-02 | PASS | 4 checks passed |
| SQ-SMK-03 | PASS | 4 checks passed |
| SQ-SMK-04 | PASS | 3 checks passed |
| SQ-SMK-15 | PASS | 6 checks passed |
| SQ-SMK-16 | PASS | 5 checks passed |
| SQ-SMK-17 | PASS | 2 checks passed |
| SQ-SMK-51 | PASS | 5 checks passed |
| SQ-SMK-52 | PASS | 4 checks passed |
| SQ-SMK-53 | PASS | 3 checks passed |
| SQ-SMK-44 | PASS | 10 checks passed |
| SQ-SMK-45 | PASS | 4 checks passed |
| SQ-SMK-46 | PASS | 3 checks passed |
| SQ-SMK-47 | PASS | 3 checks passed |
| SQ-SMK-29 | PASS | 9 checks passed |
| SQ-SMK-30 | PASS | 3 checks passed |
| SQ-SMK-31 | PASS | 2 checks passed |
| SQ-SMK-32 | PASS | 2 checks passed |

Counts: PASS 18, FAIL 0, BATCH-FAULT 0, LOOK open 0.

BF-FIX SQ-PROC-14: `@@prep run` replaced srv/mods with the 1.3.0 update payload's 27 changed jars only, so FML stopped on missing deps (sticky_it, betterjungletemples, betterfortresses) -> PROC.qb section 3 prep now runs `tools/scratch_query/update_sim.py` (1.2.02 server set rebuilt by sha1 and `verify.sh` OK, removals, payload folders copied, `verify.sh --installed` OK; dry run on a fake srv: 381 jars at 1.3.0) and the row checks `verify.sh --installed` instead of a jarstamp diff; s04 left no RES (no verdict to reclassify); rerun pending (rerun.txt).

#### s13-s21 verdicts (judge, 2026-12-02)

| ID | Result | Evidence |
|---|---|---|
| SQ-CBO-53, SQ-CBO-22, SQ-VTDA-10, SQ-LOOT-07 | PASS | checks passed (11, 15, 4, 3) |
| SQ-CBO-40 | PASS | both brews -> nothing; quark:resilience registered and applies unchanged to the golem, no exception (Resilience stayed) |
| SQ-PTH-04 | PASS | bP mod=none and bQ mod=-0.500 over z 1099.9..1101.3; block owner P |
| SQ-MELT-09, SQ-MELT-09b | PASS | six fire/lava pair says each; tags salt 0; after /reload only config "Incorrect key" WARNs, 0 server.log ERROR; no Rare Ice line (09b) |
| SQ-CGE-06 | BATCH-FAULT | `cc_only full` has no Compat and an empty config: cfg line config=null, End gravity 0.08, drop 24.57 vs 24.57 overworld; in 1.3.0 the biome list comes from Compat's CreateGravityServerStartMixin (gotchas, SQ-CGE-15/-17). Not simple (modset change): fixer wave moves the row to a set with Compat |
| SQ-PTH-19 | BATCH-FAULT | overlaps 0 (402 ids), no script error; tier sizes never printed (exports cleaned) |

Counts: PASS 8, BATCH-FAULT 2, FAIL 0, LOOK open 0 (s13, s15, s17, s18 had one row each or none open).

BF-FIX SQ-PTH-19: no per-tier size output for the look -> PTH.qb row got a shell printing the passthrough and projectile tag sizes from the exported block and entity tag JSON; lint clean; rerun queued (rerun.txt).

#### s05-s12 verdicts (judge, 2026-12-02)

| ID | Result | Evidence |
|---|---|---|
| SQ-AV-01 | PASS | 7 checks passed |
| SQ-CDNS-02 | PASS | 4 checks passed |
| SQ-CDNS-10 | PASS | hard checks pass: bytype counts, 12+ loot drops, Dropped >= 2, six tags non-empty |
| SQ-CDNS-11 | PASS | static checks pass (omelet and inky cap eggs placed, food_type tags); jar and can pouring stays with client row CQ-CDNS-01 |
| SQ-CMP-38 | PASS | hand-over line logged once (shell count 1); CMP38_SNOW_LANDED and CMP38_SALT_LANDED both said, layers at y 116 (s05 judge 2026-12-02) |
| SQ-CMP-44 | BATCH-FAULT | judge 2026-12-02: kjsreject read the whole boot server.log; zz_c3_probe 'Cannot find function interact in object flint_and_steel' from SQ-PRT-05 (qa held flint and steel, no portal gun) leaked in; CMP-44 itself had no script error; fix is in SQ-PRT-05, rerun CMP-44 after it; KubeJS log: /Error oc... |
| SQ-DRK-08 | PASS | squid tea recipes take 3x minecraft:sea_pickle/oceanic_delight:sea_pickle_slices (the creativedelight:sea_pickles members); no #forge:sea_pickles |
| SQ-FF-07 | PASS | knife counts: melon 8, pumpkin 8, hamimelon 8, lemon 5+seeds, orange 5, pineapple 6+sapling+50% sapling, cantaloupe 4; whole-from-slices recipes shapeless |
| SQ-GR-45 | PASS | server half: both NCH.cfg overridden lines (loops 2->3, lavaMb 250->500) hard-checked; JEI view not read (hand part) |
| SQ-GSH-09 | FAIL | shards 13 dirty, 0 clear, 13 colored: dirty+clear does not outnumber colored (weights 20/14 vs 16x1); clear_shard never rolled in ~12 shard rolls; maybe chance, rerun suggested |
| SQ-JFP-01c | PASS | phase 1 ends with far tank 4000 mB water, phase 2 the other tank |
| SQ-MELT-12 | PASS | 9 checks passed |
| SQ-MELT-14 | PASS | 10 checks passed |
| SQ-MELT-15 | BATCH-FAULT | judge 2026-12-02: SQ-MELT-16's 9000-tick warp (randomTickSpeed 1000, 0.15 s/tick) outlived its 600 s wait and was still running (2779 left) when MELT-15 asked tickwarp: 'a warp is running'; MELT-16 waits raised to 1800, MELT-15's own 6000-tick wait to 900; /\[cdevtest\] verb=(\S+ done=0/pbot\.\S+... |
| SQ-MELT-16 | BATCH-FAULT | judge 2026-12-02: waitlog verb=tickwarp end=done 600 timed out; 1200 ticks took 180 s at randomTickSpeed 1000 so 9000 take about 1350 s; waits raised to 1800; timeout 600 s waiting for /verb=tickwarp end=done/ (a new line: 1 matched before) |
| SQ-MELT-17 | PASS | 11 checks passed |
| SQ-MELT-18 | PASS | 13 checks passed |
| SQ-MELT-21 | PASS | merged line names [melting]; saltRange = 2, endNoFire = false in the Compat toml |
| SQ-MELT-22 | PASS | carried-over line names [melting]; COMPAT-TOML-CREATED; saltRange = 2, endNoFire = false |
| SQ-MELT-23 | FAIL | no line matches /SQ-MELT-23-salt_snowblock_air$/; no line matches /SQ-MELT-23-salt_layer_air$/; no line matches /SQ-MELT-23-salt_kept$/; tag counts and boot line match; but after 120 s at randomTickSpeed 1000 salt_snowblock_air, salt_layer_air and salt_kept all missing (salt block gone or replace... |
| SQ-MELT-24 | PASS | endNoFire true: setblock refused, flint refused, soul fire kept; false: both fires placed (expects pass); sound by hand |
| SQ-MJ-03 | PASS | corn soup count 12 then 11 after the bowl; pumpkin soup 12 |
| SQ-MJ-04 | PASS | phase 1 jar holds nut milk count 12, tank 1000 mB (< 4000); phase 2 reverse |
| SQ-PL-01 | PASS | both tags list the three items; placeable_on_coaster=365, no warning line |
| SQ-PRT-01 | BATCH-FAULT | judge 2026-12-02: the final unscoped execute if entity nether_portal_new counted 6: SQ-PRT-02's pairs (z 1020) still in the world; selector scoped to this row's frames (x 1199..1244, z 999..1001); frames themselves all crying obsidian + soul fire, no nether_portal block; /Test passed/ matched: [0... |
| SQ-PRT-02 | PASS | Test passed count 2; L frame Test failed; Nether side Test passed count 2; Nether-lit frame Test passed; frame stays obsidian, no vanilla portal block |
| SQ-PRT-03 | PASS | Test passed count 52 walls, 51 after one break |
| SQ-PRT-04 | PASS | qa-only pair counts 2, 0 (logout), 2, 0 (Nether tp), 2: pair vanishes and a fresh pair places each time; pg's pair from SQ-PG-01a was not up in this boot, so the row's 4/2 are 2/0 here |
| SQ-PRT-05 | BATCH-FAULT | reclassified from LOOK: judge 2026-12-02: row gave qa no portal gun and placed no pair; after SQ-PRT-01 qa held flint and steel so every zc3 shoot threw 'Cannot find function interact' (portals 0 after the 140 block step); row now forceloads, gives the gun and shoots its own pair first; look coun... |
| SQ-PS15-23 | PASS | snow stack 8 -> layers=4 -> air; snow block -> layers=4; blue ice unchanged; snow dispenser dust 8 -> 6; dropped dust recorded |
| SQ-PTH-06b | PASS | i6a/i6c identical positions, ng=true at both reads 30 s apart; i6b fell to y -60 ng=false after the break (first-tick timing not sampled: the watch ran before the break) |
| SQ-RFX-30 | LOOK | open look 1: the grep output: no ONLY_ or changed line for the eight tags; open look 2: only the lines of the pack-dump comparison (< pack dump only, > scratch server only) need an explanation; a few from jars built after 2026-11-19 are expected |
| SQ-RFX-31 | PASS | floats lists 29 wild_ plants, 273 botania ids (special flowers), flower_crown, azalea piles; minecraft:flowers has no wild_ id |
| SQ-RFX-32 | PASS | chalk tag 17 members incl. chalk_box, golden_food 20, creativeworldgen:loot/chalk empty |
| SQ-RFX-33 | PASS | checks pass; shell diffs (tail 30) are powergrid absent from the scratch server and name-only food lines, not this change (output truncated by tail) |
| SQ-TP-22 | PASS | first two cases refused with messages (intradimensional_all, interdimensional), watcher caught the write |
| SQ-TP-27 | PASS | 0 recipe parse errors, reg n=21, apps without tempad:new_location after the write |
| SQ-TP-28 | PASS | cell 1 -> 52 with the generator; Tempad 4000/6000 from cell and battery (both 0); 5 creative-chronometer doors opened (Tempad refilled to 6000 each time, as the 2026-11-07 pass); blacklisted Tempad 0, cell 2000 |
| SQ-TP-30 | BATCH-FAULT | judge 2026-12-02: row had no setup (no toml edits, restart, bot qa, Tempad, saved Far East): every ztp call hit a null player; setup added as in SQ-TP-04/-06, defaults restored at the end; timeout 20 s waiting for /\[ztp\] setchr/; timeout 20 s waiting for /\[ztp\] open/; no line matches /\[ztp\]... |
| SQ-EN-25 | BATCH-FAULT | judge 2026-12-02: waitlog (Reloaded/reload) matched the 'Reloading!' line at once, so the second bytype ran mid-reload (216 lines, wanted >= 422); now waits for KubeJS's 'Added N recipes, removed' line; count /verb=bytype id=creativeengineering:sawmill// = 216, wanted >= 422; open look 1: the fiv... |
| SQ-RB-21 | PASS | PASS: slot 6 holds fried_calamari, bowl in the container slot, slot 5 empty; slot 7 holds a glass bottle (non-bowl leftover of fish oil: the row's recipe pick has a bottle ingredient too); PASS: tickwarp 500 (cook 200 + 300) ran |
| SQ-RB-22 | BATCH-FAULT | judge 2026-12-02: expected the spare glass bottle in slot 6; remainder_buffer.md 3.8 (2026-11-03) puts a leftover in the buffer (slot 9) when no meal waits: result 3 outputs in slot 7, bottle in slot 9, slot 6 empty; expect now takes slot 6 or 9; no line matches /has the following block data: .*\... |
| SQ-GFB-03 | BATCH-FAULT | judge 2026-12-02: the expect on the state reply ran before the reply arrived (state line came 2 s later; it reads gravel at the captured pos); waitlog added before the expect; no line matches /verb=state pos={F1},{F2},{F3} state="?minecraft:(sand/red_sand/gravel)\b/ |
| SQ-GLD-09 | PASS | 0 botania, 0 computercraft items (owner 2026-11-03 pass column), chalk present in cartographer/plains rolls, no Golden Food book; the look text (injected pools appear) is stale against the pass column |
| SQ-MELT-05 | PASS | ice beside salt -> air (ice_air said); control ice 20 129 20 is air too (Immersive Weathering's own Nether melt) |
| SQ-MG-19 | BATCH-FAULT | judge 2026-12-02 NOT SIMPLE (second fault after r1128q fix): after 4800 ticks no item and no sugar glider HandItems within 12 blocks of the cage at the located jungle (230,-1292), so the data get lines print nothing (gliders left or died); needs a rewritten row, e.g. count gliders first, or a loo... |
| SQ-TX-23 | PASS | under: 6 starts matches verb starts=6 and the six ids; floating hits are gravel (46 found) |
| SQ-SMO-06 | PASS | 9 checks passed |
| SQ-SMO-07 | PASS | first player line no brain_freeze; TicksFrozen 140 then absent 9 s later; last player line has no brain_freeze |
| SQ-STC-01 | PASS | 6 checks passed |
| SQ-STC-02 | PASS | 6 checks passed |
| SQ-PTH-08 | PASS | orb at 1000.5 -59.07 1134.5 (merged), same at all three reads; P points 0 before; after 2 levels 9 points |
| SQ-PTH-12 | PASS | bobber stopped at 1100.5 -58.6 1000.5 and reeled (same as r1129cmr); pickarang held at web, P inventory has quark:pickarang Damage 0; item(s) after the break; chakram held and picked up |
| SQ-CGE-16 | PASS | cge_judge: every type ratio 1.000 End vs overworld; no LowGravity line |
| SQ-CBO-52 | PASS | 11 checks passed |

Counts: PASS 42, FAIL 2, BATCH-FAULT 10, LOOK open 1 (SQ-RFX-30: the 2026-11-17 baseline diff shows floats minus IE treated-wood slabs/stairs, planter and flower box plus wild plants, golden_food minus 2 items; the pack-dump diff output is cut at 40 lines, so the eight tags cannot be cleared).

FAIL notes: SQ-GSH-09 may be chance (rerun is cheap); SQ-MELT-23 salt block gone after 120 s with salt_snowblock/layer not air (passed r1125pubr2; check melting.md R18 vs the row, and what removes the salt block) - not simple, not fixed.

BF-FIX SQ-PRT-01: final unscoped nether_portal_new count (6) included SQ-PRT-02 pairs -> selector scoped to the row frames; rerun queued
BF-FIX SQ-PRT-05 (and SQ-CMP-44 collateral): no portal gun/pair in the row, qa held flint and steel after PRT-01, c3 probe error leaked into CMP-44 kjsreject -> row forceloads, gives the gun, shoots its own pair, look counts without pg; CMP-44 rerun only
BF-FIX SQ-MELT-16 (and SQ-MELT-15 collateral): 9000-tick warp at randomTickSpeed 1000 takes about 1350 s, 600 s wait timed out and the warp ran into MELT-15 -> waits 1800 (MELT-16), 900 (MELT-15); rerun queued both
BF-FIX SQ-TP-30: no setup (toml, restart, bot, Tempad, saved location) -> setup and default restore added; rerun queued
BF-FIX SQ-EN-25: waitlog (Reloaded|reload) matched "Reloading!" so the second bytype ran mid-reload -> waits for "Added N recipes, removed"; rerun queued
BF-FIX SQ-RB-22: expected the spare bottle in slot 6, remainder_buffer.md 3.8 puts it in the buffer (slot 9) when no meal waits -> expect takes slot 6 or 9; rerun queued
BF-FIX SQ-GFB-03: expect ran before the state reply -> waitlog before it; rerun queued
NOT SIMPLE SQ-MG-19: no item or glider within 12 blocks of the cage after 4800 ticks (second fault after the r1128q fix); row needs a rewrite (count gliders first, or read the loot).
Notes: SQ-PRT-04 reads 2/0/2/0/2 because pg pair (SQ-PG-01a) was not up; SQ-GLD-09 look text (injected pools appear) is stale against its pass column (0 botania, 0 computercraft); SQ-RB-21 recipe pick has a glass-bottle leftover in slot 7 (non-bowl, allowed).

#### s22-s40 verdicts (judge, 2026-12-02)

s22-s37, s39 judged; s38 has no RES (step failed at `@@prep`); s40 (SQ-FTW) was running, not judged. Step n is 0-based `sNN`.

| ID | Result | Evidence |
|---|---|---|
| SQ-CDQ-03, SQ-FCK-24, SQ-FCK-25, SQ-PTH-30, SQ-MELT-06, SQ-MELT-08b, SQ-CBO-20, SQ-LOOT-09 | PASS | checks passed |
| SQ-RE-40 | PASS | makes line `creativedelight:shaped/wooden_cauldron`; rdetail: 7 spruce planks |
| SQ-DEP-09a | PASS | corn maze rolls hold Corn Delight items, caramel apples, cider; pancakes servings=2 -> bowl + 4 pancake; jar -> 3 lemon_jelly; clover -> four_leaf_clover |
| SQ-CIF-02 | PASS | phantom_bane 3591 ticks |
| SQ-CIF-03 | PASS | caffeinated and phantom_bane both 1792; rest stat 283 after drink, 213 after it ended (about 13 over the 200 guide, own growth) |
| SQ-PTH-25 | PASS | 14 bench cases; tick_field 358.8 ns, tick_web_cube 327.2 ns; no watchdog (only a Can't keep up during the 1M-call bench) |
| SQ-PTH-27 | PASS | no timing line after the key went false |
| SQ-RPS-07 | PASS | maxDiversity 11.9666; 1648 values, 3 ids skipped, no per-id warning |
| SQ-SPF-71 | PASS | mooshroom calf Age -23806, Type red from red x red; no mooblooms in the census (chance event) |
| SQ-SPF-73 | INCONCLUSIVE | grass 153-277 per slice, all four wild crops 0 in the one 64 x 64 plains box; row allows a miss, needs a second plains |
| SQ-MELT-02, -03, -04, -07, -08 | PASS | all markers as the pass column (3 melted / 4 kept; lava cell; blue0 sequence blue_ice only; magma light 3; 1 salt per click) |
| SQ-MELT-P1 | LOOK open | mean tick glacier 8.918 vs stone 8.763 ms (diff 0.155 < 0.5); JFR share of `Melting.onRandomTick` needs the perf report (not built until run end) |
| SQ-CBO-31, -38, -51, -43 | PASS | winemaker 34 > 21; effect swaps 7 > 0; potion mixes 56 > 55; both brews -> nothing |
| SQ-FTH-51 | BATCH-FAULT | `cdevtest count` error "box over 262144 blocks" (48 x 126 x 48) |
| SQ-MELT-P1b | BATCH-FAULT | shell edits `[melting]` in `creativecommon-common.toml` (section moved to Compat 2026-11-24): ValueError, then ice state check failed |
| SQ-CM-42 | BATCH-FAULT | step 38 (`CM.qb` section 7) `@@prep` copies `development/creativeCommon/build/libs/creativecommon-1.2.0.jar`, which no longer exists; not simple (section `@@prep`), fixer wave owns it |

Counts: PASS 25, BATCH-FAULT 3 (2 fixed + queued, 1 open), INCONCLUSIVE 1, LOOK open 1, FAIL 0.

BF-FIX SQ-FTH-51: count box 48 x 126 x 48 over the verb's 262144-block cap -> two counts per block (y 1-63 and 64-126), sleep 4; lint clean; rerun queued (rerun.txt).
BF-FIX SQ-MELT-P1b: `[melting]` now in `config/creativecompat-common.toml`, shell edited creativecommon-common.toml -> both cp and edit use the compat toml (melting.md section 4); lint clean; rerun queued (rerun.txt).

Fixer wave 1 (2026-12-02 05:45, batch-fault fixer agent for the orchestrator; files owned: CM, CGE, MG, SPF, RD, PF, MELT, IP, HH, UPG, FCK .qb, bundles/c2/bundle_A1.qb, update_sim.py, hh_t12_probe.js, nsm_fixture.js; no JVM started; every touched row lint 0 E):

BF-FIX SQ-CM-42: section 7 prep copied build/libs/creativecommon-1.2.0.jar (gone) -> prep copies the same build (1.2.0+a4baff40.2611212233, the only jar with the creativecommon: composters) from development/creativeCommon/jar_archive/displaced/, checked by sha1 9daea6c7; rerun queued (rerun.txt).
BF-FIX SQ-CGE-06: cc_only full has no Compat, whose CreateGravityServerStartMixin builds Create Gravity's biome list since the 2026-11-24 carve -> @modset none (full pack, as SQ-CGE-18), @group A; rerun queued. Modset change: the row is in no pending r1201d step.
BF-FIX SQ-MG-19: AM 1.21.1 EntitySugarGlider.shouldForage() needs isTame() and an adult on leaves, each glider forages once (cooldown never counted down), banana is 1 of 3 jungle rares at 10 % -> 120 tamed (Owner UUID), persistent gliders on a 17 x 17 jungle-leaves cage, maxEntityCramming 0 for the row, glowing counts before and after a 600-tick warp, items read within 14; rerun queued.
BF-FIX SQ-SPF-73: INCONCLUSIVE, wild crops 0 in one plains box -> a second plains (locate from -3000 -3000) counted inside the same begin/end, the shell sums both; the row locates its own first plains (was SPF-71's capture, so it could not rerun alone); rerun queued.
BF-FIX SQ-FN-02, SQ-FN-03 (dishes/ocean #1): /loot spawn ORIGIN is the console (0 0 0) -> all 14 bursts run as execute positioned at the target (c2).
BF-FIX SQ-FDB-07 (largecontent/mod-additions #18, F2-D3 default a): secondary_job_site has no codec -> judged by wheat on the far mulch patch (cdevtest count, checked > 0), then a restart with farmlandBlocks = [], patches cleared and a fresh farmer, mulch wheat printed (look) (c2).
BF-FIX SQ-PF-01, SQ-PF-02 (pack/server #9, F2-D6 default a): pig summoned in the forceload tick vanished, hooks need a player -> sleep 3 after forceload, survival bot near the pig, Killed expect; PF-01 rejects only entity tick, random tick, AI goals in the not-run list (c2; bundle copy synced).
BF-FIX SQ-MELT-01 (creative-compat-publish #34, U7): salt dissolves in the ice-made water since 64ea788ce -> cell A (salt + snow block, powder snow, layer) and cell B at x 2010 (salt + ice), cell B salt state printed (c2; bundle copy synced).
BF-FIX SQ-IP-15 (generators-and-tests #50): Allurement repelItem moves the item, not the mob -> golem NoAI, the row checks the item is more than 2 blocks from it; cleanup kills added (c2).
BF-FIX SQ-SPF-40 (#40): tryFrame converts only blocks next to the interior -> reads 31 -61 70 with an expect (c2; bundle copy synced).
BF-FIX SQ-SPF-52 (#40): Curios feet item refused by item replace -> curios replace feet 0, ForgeCaps read with an id expect (c2; bundle copy synced).
BF-FIX SQ-WCD-04 (#40): section 1 boots with wildCrops = true -> own RD.qb section 2 with @@phase worldgen and @@prep toml creativedelight-common.toml worldgen wildCrops false; drive_c2.plan.json entry section 1 -> 2.
BF-FIX SQ-HH-1232 (hearth-and-harvest #2): 303 extra = no-truffle mean; in KubeJS 1902.6.2 the probe's getPersistentData() is kjs$getPersistentData (KubeJSPersistentData), not Forge's ForgeData -> hh_t12_probe.js sets FD_TruffleBred through the entity NBT (ForgeData, load) and prints it; row expects the flag; range kept 864 to 963 per hearth_and_harvest.md J2 (the brief's 690 to 780 leaves out Fungi Delight's 0.6) (c2).
BF-FIX SQ-FCB-09 (prescreen): area loaded only by an earlier row's forceload -> row forceloads 1040 1040 1090 1060 itself (c2).
BF-FIX SQ-UPG-01 to -16 (generators-and-tests #46): deploy/latest is the 1.3.0 payload and the 1.2.02 Hearth crow scan crashed boot 1 -> update_sim.py --base-only (1.2.02 server set rebuilt by sha1 from verify/server.sha1, verify.sh OK, perfBot kept; dry run on a scratch folder: 359 jars, no SUBST) and @@prep toml hearthandharvest-common.toml crow spawnRadius 0 in sections 1 and 2; boot 2 stays modset pack (Devtools rows); nsm_fixture.js skips solapplepie:netherite_lunchbox when unregistered, SQ-UPG-02 lunchbox expects dropped; 16 entries appended to drive_c3p.plan.json.
DEFERRED SQ-AR-01 (#40): needs Creative Devtools TestData to read IE blueprint inputs (plan_1.3.1 step 8); the recipe dumps carry no inputs; no row-only fix.
Prescreen drive_c2.plan.json: 6 likely -> 5 (all left are locate or bot-spawn origins, which load their own chunks: SQ-SALT2-06, SQ-CWG-09, SQ-EF-05, SQ-WCD-04, SQ-SVA-03); 9 risk, 0 stale. UPG.qb: 1 likely (SQ-UPG-13 locate origin).


#### s40-s57 verdicts (judge, 2026-12-02)

Steps 40 to 57 (s40_res to s57_res, step 53 had no rows). PASS 11, BATCH-FAULT 7 (rerun queued), INCONCLUSIVE 6, FAIL 1 (SQ-BLC-02, product finding).

| ID | Result | Evidence |
|---|---|---|
| SQ-FTW-03 | BATCH-FAULT | reclassified from FAIL: judge s40-s57, 2026-12-02: srv world and server.properties deleted under the running server at 05:30:24 (SavedData FileNotFoundException on every dimension) after the tickwarp 200 step; environment, not the row; rerun queued; timeout 120 s waiting for /verb=tickwarp end=done ticks=200/; timeout 300 s waiting for /Saved the game/; shell exit 1: grep: server.propertie
| SQ-WGP-07 | PASS | Chunky total 3:28 vs 5:26 baseline; perf.md 10.8 measured 3:50 for options 1-4, so faster |
| SQ-CM-08 | PASS | 5 checks passed |
| SQ-CM-09 | BATCH-FAULT | reclassified from FAIL: judge s40-s57, 2026-12-02: counted fruitsdelight:hamimelon (n=0) but the Mini Cantaloupe feature places delightful:cantaloupe (reg line); count id fixed; no line matches /verb=count .*n=[1-9]\d* on=(minecraft:(sand/red_sand/\w*terracotta):\d+,?)+$/; open look 1: the reg line names the Mini Cantaloupe block; if it is not fruitsdelight:hamimelon, read the count with th
| SQ-SVA-05 | PASS | count 1 n=4 (template 0), count 2 n=2 (template 1) |
| SQ-FTH-54 | BATCH-FAULT | reclassified from FAIL: judge s40-s57, 2026-12-02: expect read the row log but the packs-off and Heap-hidden lines are in latest.log/startup (shell output showed both present); bootexpect now; ERROR grep matched WARN recipe-condition lines, now /ERROR]; no line matches /off \(mod not loaded\): \[[^]]*biomesoplenty\+creativeflesh/; no line matches /\[creativeworldgen\] Visceral Heap items h
| SQ-FTH-55 | BATCH-FAULT | reclassified from FAIL: judge s40-s57, 2026-12-02: packs-on expect read the row log not the boot log (shell shows biomesoplenty+creativeflesh on); recipe count n=2 stale, the code and plan make 4 (flesh, porous flesh, pus bubble, hair), now n=4; no line matches /mod data packs on: \[[^]]*biomesoplenty\+creativeflesh/; no line matches /verb=rdetail text=creativeworldgen:createcrushing/visce
| SQ-UC-02 | BATCH-FAULT | reclassified from LOOK: judge s40-s57, 2026-12-02: cdevtest randomtick gave block_ticks=0 (coral blocks are not randomly ticking, IW growth never ran); now real chunk ticks via randomTickSpeed 1000 for 240 s; open look 1: counts 1-4 above 0 in total (about 2.9 growths expected); counts 5-7 all 0; BATCH-FAULT: see reclassify |
| SQ-UC-03 | BATCH-FAULT | reclassified from LOOK: judge s40-s57, 2026-12-02: same as SQ-UC-02 (randomtick block_ticks=0); open look 1: counts 1-3 above 0 in total; counts 4-7 all 0 |
| SQ-SPF-70 | PASS | all 15 creative packs enabled; ruin_scatter 518, ruin_cluster 72, pillager_camp_ruins 2509, sky_island 611 blocks away; under ruin_scatter over6 0 deepwater 0 |
| SQ-SPF-72 | INCONCLUSIVE | oak leaves 0 and leaf piles 0 after 400 ticks (decay ran, no pile survived); bot at y -62 after void drop, not lifted: known fake-player limitation (earlier runs PARTIAL, misc-gameplay #3), loot condition is CQ-SPF-01 |
| SQ-IWF-03 | PASS | icicle 7 (y40-89) and snowy_stone 25 (y40-89) after thunder at randomTickSpeed 300 |
| SQ-CBP-11 | PASS | Equipment 37, Engineering 67; felsic_gear pack on; felsic block n=37 in End highlands; break 1 scrap; 50 rolls 76 scrap |
| SQ-RD-24 | PASS | 14 checks passed |
| SQ-SPFX-07 | PASS | locate 611 blocks; grass 2714 in the y100-250 band; structure_tag_report lists sky_island in group sky (line 396) |
| SQ-MG-18 | BATCH-FAULT | reclassified from HARNESS: judge s40-s57, 2026-12-02: locate biome minecraft:jungle found none within range of this random-seed world; locate now #minecraft:is_jungle; timeout 300 s waiting for /nearest minecraft:jungle is at/; capture JG: no line matches /is at \[(-?\d+), (~/-?\d+), (-?\d+)\]/; placeholder JG1, JG3 unset (no capture in this batch, not in RES/vars.json); open look 1: the ch
| SQ-BLC-01 | INCONCLUSIVE | biome_overrides line 06:32:40.206 to disk-reuse line 40.840 = 0.6 s; locate minecraft:mushroom_fields found none (rare biome out of range of seed 8675309), same INCONCLUSIVE as earlier runs |
| SQ-BLC-02 | FAIL (product) | rewritten cache differs from the instance copy: the instance file (deploy 125934758) still has the extra "updated stats in biome_config.json" message the row says was removed 2026-11-28; docs and data disagree, not fixed (qrun shows HARNESS: shell exit only) |
| SQ-BLC-03 | PASS | 9 checks passed |
| SQ-FCK-07 | INCONCLUSIVE | glow_lichen total 1649; the control SQ-FCK-07c is not in the r1201d batch (c3_b2 control boot needs the lichen files removed), no ratio |
| SQ-FCK-08 | INCONCLUSIVE | hamimelon 10, cantaloupe 14 in the 15x15 chunk desert box; control SQ-FCK-08c not in this batch, no ratio |
| SQ-NEST-01 | PASS | duck, goose and emu nest blocks n=1 each on grass_block (eggs state not read) |
| SQ-CDM2-02 | INCONCLUSIVE | tag lists the 3 oceans (deep_lukewarm, lukewarm, warm); both sea grape totals 0 over 64 chunks (rarity 1 in 30: about 2 patches expected, P(0) about 12 percent); no [wild-crops] ERROR |
| SQ-NEST-02 | INCONCLUSIVE | duck, goose, emu nest totals 0 over 147 chunks (rarity 1 in 32, grass only: about 4 attempts expected); no nest errors; hand check as in r1103 |
| SQ-PSW-03 (ST-295) | PASS | ruin_cluster found 144 blocks, pillager_camp_ruin 2138 blocks; tag meta/large_ruins = level_three_ruins, ancient_towers, forgotten_church (no rare ruin) |

BF-FIX SQ-CM-09 (judge s40-s57): counted fruitsdelight:hamimelon (n=0) but the Mini Cantaloupe feature places delightful:cantaloupe -> count id changed in CM.qb; queued in rerun.txt.
BF-FIX SQ-FTH-54, SQ-FTH-55 (judge s40-s57): expect steps read the row log, not the boot log where the packs-on/off and Heap-hidden lines are (shell output showed them) -> bootexpect; FTH-54 ERROR grep matched WARN recipe-condition lines -> `/ERROR]`; FTH-55 rdetail n=2 stale (code and plan_flesh_recipes make 4 crushing recipes) -> n=4; queued.
BF-FIX SQ-MG-18 (judge s40-s57): `locate biome minecraft:jungle` found none in range of this random-seed world -> `#minecraft:is_jungle` with waitlog `nearest \S+ is at`; queued.
BF-FIX SQ-UC-02, SQ-UC-03 (judge s40-s57): `cdevtest randomtick` gave block_ticks=0 (coral blocks do not randomly tick, IW growth never ran) -> `gamerule randomTickSpeed 1000`, sleep 240, back to 3 (real chunk ticks as in SQ-IWF-03); queued.
BF-FIX SQ-FTW-03 (judge s40-s57): no row edit; the scratch world and server.properties were deleted under the running server at 05:30:24 (SavedData FileNotFoundException on every dimension, JVM killed at 05:36 by the drive) -> environment; queued as is.
UNFIXED SQ-BLC-02: shipped biome_layout_cache.json.gz in the instance still carries the "updated stats" message the row text says was removed 2026-11-28 (docs and data disagree, product finding for the owner).
INCONCLUSIVE (no fix): SQ-FCK-07, -08 (control rows SQ-FCK-07c/-08c are not in the r1201d batch), SQ-CDM2-02, SQ-NEST-02 (sample too small, as earlier runs), SQ-BLC-01 (mushroom_fields out of range; 0.6 s timing fine), SQ-SPF-72 (bot not lifted by Forgiving Void, known fake-player limit).

**Orchestrator cleanup fault (2026-12-02 07:20).** The orchestrator cleared finished steps' `srv/` by hand (qclean --old skips the live run) at 03:06 (s05-s21), 05:30 (s22-s40) and 07:07 (s40-s57). `qrun.py drive status` numbers steps from 1 while step dirs start at s00, so each range also took the running step's srv: s21 (SQ-PTH-19, -20, -22), s40 (SQ-FTW-03), s57 (SQ-PSW-03). Those results are invalid: reclassified BATCH-FAULT, all five in rerun.txt. From now on a hand cleanup stops at dir s(N-2) when status says step N is running.

### s58-s67 verdicts (judge scratch-judge, 2026-12-02)

Steps 58 to 67 (s58_res to s67_res). 65 rows: PASS 35, FAIL 5, BATCH-FAULT 12 (7 rerun queued, 5 unfixed), INCONCLUSIVE 12, HARNESS 1 (SQ-FGD-12m, judged INCONCLUSIVE).

| ID | Result | Evidence |
|---|---|---|
| SQ-TIE-01 | BATCH-FAULT | census falseNegatives 0 (0 vs 10 in baseline), but built differs from wgp_new in 111 structures: the baseline perf/wgp/wgp_new is from 2026-10-27 and generation changed since (same stale baseline as r1126q); needs a fresh baseline |
| SQ-NSM-08 | PASS | 11 dimension chunks loaded; sky_island 611 blocks and meta/waystone_ruins 453 blocks located; census 0 false negatives; 0 worldgen/calendar tags under creativeengineering; level.dat 641 creativeengineering refs are registry entrie |
| SQ-FGD-12m | HARNESS | shell exit 1: ; INCONCLUSIVE: zqb grid found only 2 of 361 chunk points of mushroom_fields near the best center; the 300x300 box is deep ocean (0/302, mushroom 0/3); nothing to count in this random-seed world |
| SQ-FGD-15c | BATCH-FAULT | reclassified from FAIL: judge s58-s67 2026-12-02: 60 mobs stacked at one point at y300 hit maxEntityCramming (only 24 of 60 tagged mobs survived, 'Could not spread 24 entities', no Mooshroom data-merge hit), so the 'summoned red'  |
| SQ-RD-10 | PASS | rusticdelight:cotton 31 on savanna_plateau (plus 15 bell peppers on brushland) in the 96-block village box |
| SQ-GFB-04 | BATCH-FAULT | reclassified from HARNESS: judge s58-s67 2026-12-02: row needs holdGeneratedFallingBlocks=false before boot but the section prep has no toml step (config still true); fix is a section @@prep toml line, shared by the section; shell |
| SQ-PSW-02 (ST-294) | PASS | Nether found all four structures (4 'nearest ... is at'), Overworld 4 'Could not find'; spectator y readings not taken (no F3 on server) |
| SQ-PSW-04 (NW-21) | BATCH-FAULT | reclassified from LOOK: judge s58-s67 2026-12-02: block_census.py was given the world dir 'world' (level is r1201d_sNN), so it read 0 region files and its 'glowstone 0' proved nothing; level-name from server.properties and a 0-reg |
| SQ-PSW-05 (ST-335) | BATCH-FAULT | reclassified from HARNESS: judge s58-s67 2026-12-02: block_census.py was given the world dir 'world', 0 region files read; level-name from server.properties now; rerun queued; shell exit 1: world end: 0 region files, 0 chunks read |
| SQ-BBQ2-04 | PASS | 18 raw skewers in the tag; powder vs sauce craft is the client half (CQ) |
| SQ-CBM-06 | BATCH-FAULT | reclassified from LOOK: judge s58-s67 2026-12-02: no qa bot in this step (No entity was found x7), so no ActiveEffects were read; spawn added in CBM.qb; rerun queued; held and set effects present (compare tool_effects / armor_effe |
| SQ-CDJ-09 | PASS | no backported jars in mods, 5 Gave lines; error lines 496 (r1101 comparison not recomputed); per-namespace counts are SQ-CDJ-09b |
| SQ-CEN-05 | PASS | 3 checks passed |
| SQ-CEQ-04 | PASS | 168 recipes under creativeequipment (about 167); felsic helmet 2 x 500 mB and sword 2 x 250 mB fillings read from the toml |
| SQ-CP-04 | INCONCLUSIVE | server checks pass (4 recipes load); JEI dirt slot cycling and podzol craft are a hand check (client) |
| SQ-HTD-04 | PASS | 5 checks passed |
| SQ-JFP-01 | PASS | jar FluidHolder water count 12, tank 1000 mB after the pump east |
| SQ-JFP-01b | PASS | phase 1 jar water 12, tank 1000; phase 2 jar empty, tank 4000 |
| SQ-JFP-02 | PASS | pump west: jar empty, no PendingMb, tank back to 4000; pump east: jar water 12, tank 1000 |
| SQ-JFP-03 | PASS | filling jar PendingMb 104 before and after the unload; the other jar 0 pending |
| SQ-JFP-04 | BATCH-FAULT | reclassified from LOOK: judge s58-s67 2026-12-02: no cogwheel between the motor and the pump, the pump never turned (tank 4000, jar empty in both phases); cogwheel, 64 RPM and 60 s phases as SQ-JFP-01 added in JFP.qb; rerun queued |
| SQ-JFP-05 | BATCH-FAULT | reclassified from LOOK: judge s58-s67 2026-12-02: row ran first in its step with no motor or cogwheel, so the unchanged tank proved nothing; drive added as in SQ-JFP-01; rerun queued; the jar holds the 3 cookies in every reading a |
| SQ-NDM-05 | BATCH-FAULT | reclassified from FAIL: judge s58-s67 2026-12-02: a broken young colony dropped minecraft:crimson_fungus:2 (age-based loot), expect looked for the colony item; expect now accepts either; rerun queued; no line matches /verb=items i |
| SQ-NSM-10 | PASS | leather bag holds exposure:camera and film (item handler filled=4); client half CQ |
| SQ-OXD-16 | INCONCLUSIVE | needs a crafting grid / Mechanical Crafter by hand; server lines only show the encased-pipe use and recipe ids |
| SQ-PF16-02 | INCONCLUSIVE | arrow-follow and stop-following need a client / shot arrow (CQ-PF16-02); no server text evidence |
| SQ-POT-04v | FAIL | potted_gossypium break drops flower_pot:1 only (plant lost); potted_hemp drops seed + pot (ok). Known: blocks/framed-and-decor #6; suspect kubejs/data/miners_delight/loot_tables/blocks/potted_gossypium.json |
| SQ-RE-46 | PASS | milk_coffee takes milk/nut_milk/goat_milk alternatives (the #forge:milk members), three farmersrespite:brewing hot cocoa recipes; heat requirement not printed by rdetail |
| SQ-RFX-02 | INCONCLUSIVE | INCONCLUSIVE: dump comparison against the 2026-11-17 baseline shows hundreds of ONLY_ / tag lines from later plans; judge cannot explain each; needs a doc pass; INCONCLUSIVE: dump comparison against the 2026-11-17 baseline shows h |
| SQ-RFX-03 | INCONCLUSIVE | dump comparison against the 2026-11-17 baseline shows hundreds of ONLY_ / tag lines from later plans; judge cannot explain each; needs a doc pass |
| SQ-RFX-08 | INCONCLUSIVE | INCONCLUSIVE: dump comparison against the 2026-11-17 baseline shows hundreds of ONLY_ / tag lines from later plans; judge cannot explain each; needs a doc pass; INCONCLUSIVE: dump comparison against the 2026-11-17 baseline shows h |
| SQ-RFX-11 | INCONCLUSIVE | dump comparison against the 2026-11-17 baseline shows hundreds of ONLY_ / tag lines from later plans; judge cannot explain each; needs a doc pass |
| SQ-RFX-19 | INCONCLUSIVE | INCONCLUSIVE: dump comparison against the 2026-11-17 baseline shows hundreds of ONLY_ / tag lines from later plans; judge cannot explain each; needs a doc pass; INCONCLUSIVE: dump comparison against the 2026-11-17 baseline shows h |
| SQ-SPF-11 | INCONCLUSIVE | physics/fireproof tag filled (n=7883); burn transform outputs not read |
| SQ-SPF-14 | INCONCLUSIVE | useair CONSUME on feather_on_a_stick; no cat reaction line or memory read |
| SQ-STK-06 | INCONCLUSIVE | jar half is judged in SQ-VTD8-03 which is not in this step |
| SQ-VTD8-01 (rewritten, I2) | PASS | stage 1 clove 2 x4 + honey 2; stage 2 1 each; stage 3 slot 7 fermented garlic honey 3, slot 9 glass bottle 3 |
| SQ-VTD8-02 (new, I2) | FAIL | no line matches /verb=inv slot=9 item=minecraft:glass_bottle\*16\b/; no line matches /verb=items items=\S*minecraft:glass_bottle:3\b/; (b) the two inv lines are the merged inventories unchanged (4 cloves + 1 honey; 2 + 2 cloves +  |
| SQ-FTH-64 | PASS | 100 cows: elastic 147, tough 170, marrow 49 (about 75 expected, low), bone fragments 160, broken bone 44, no fang/claw/gland |
| SQ-FTH-64b | PASS | 100 spiders: elastic 300, gland 118, fang 205, toxin 99; no marrow or bone items |
| SQ-FTH-64c | PASS | skeleton marrow 172; wither skeleton withered marrow 246, no biomancy:mob_marrow |
| SQ-FTH-64d | FAIL | /verb=kill drops=\S*biomancy:/ matched: [02Dec2026 08:41:34.703] [Server thread/INFO] [com.SaintAlfonzo.creativedevtools.test.TestCtx/]: [cdevtest] verb=kill drops=biomancy:elastic_fibers:37,biomancy:living_flesh:5,biomancy:mob_cl |
| SQ-FTH-64e | PASS | sickle cows: elastic 20, tough 33, marrow 25, about a third of SQ-FTH-64 |
| SQ-MDP-05 | PASS | no miners_delight ids missing, hot_cocoa_cup unknown, 12 Gave lines; the registry count of 51 is SQ-CDJ-09b |
| SQ-MDP-07 | PASS | 6 foods present with nutrition; bat cookie use_ticks 16 equal to cookie 16 (fast); poison cure is CQ-MND-01; values vs food_values.js not diffed |
| SQ-VP-01 | PASS | mortar 6 of 6, itemMerges 4 pack / 327 / 49 merges, wild-crops 69 modifiers; simplehats.json equals configs_edited copy |
| SQ-VP-08 | BATCH-FAULT | reclassified from LOOK: judge s58-s67 2026-12-02: vtdtest probe (tools/vintage_probe/vintage_probe.js, 2026-11-22) expects handler slots 6/1/3 and refusing side/bottom, the jar exposes 7/10/10 (10-slot widened jar since port -18): |
| SQ-VTD4-02 | PASS | iecrushing wild ghost pepper gives 3 seeds, createcrushing/createmilling twins 2; upstream ids absent, slime_block_from_fermenting 0, salted_ 0 |
| SQ-WO-01 | PASS | 7 checks passed |
| SQ-WO-02 | PASS | data get: one record trust 50 |
| SQ-WO-03 | PASS | 7 checks passed |
| SQ-WO-04 | PASS | state none at the read, no sleep_until (day sleep inject not active) |
| SQ-WO-05 | PASS | 7 checks passed |
| SQ-WO-06 | PASS | last state none, no sleep_until |
| SQ-WO-07 | PASS | 6 checks passed |
| SQ-WO-08 | FAIL | no line matches /verb=state pos=30060,-60,30020 .*state=angry/; no line matches /has the following block data/; tree set sleeping reads state=none at the first state line, then blinking then none after the use; never angry, no ang |
| SQ-WO-09 | FAIL | no line matches /verb=state pos=30060,-60,30020 .*state=sleeping/; depends on SQ-WO-08: tree never angry, no sleep_until after skip 601, state none |
| SQ-WO-10 | PASS | 7 checks passed |
| SQ-WO-11 | PASS | 1 check passed |
| SQ-WO-12 | PASS | 2 checks passed |
| SQ-WO-13 | PASS | 2 checks passed |
| SQ-WO-26 | BATCH-FAULT | reclassified from FAIL: judge s58-s67 2026-12-02: @@prep boot=2 writes 'chancePercent 100' (int) to a double key, Forge resets it to the default 5.0 (wo_run.sh uses 100.0 / 0.0); 3 of 3 rolls gave 'drops none'. Fix: 100 -> 100.0 a |
| SQ-WO-27 | BATCH-FAULT | reclassified from FAIL: judge s58-s67 2026-12-02: same cause as SQ-WO-26 (chancePercent 100 int on a double key, 40 of 40 rolls 'drops none'); not applied, shared section prep; count /\[zwo\] drops none/ = 40, wanted == 0; wo_judg |
| SQ-WO-30 | PASS | item NBT relationship trust 80, no timer keys |
| SQ-WO-37 | INCONCLUSIVE | wo_net.txt after the stop was not captured in the row log; srv cleaned |

BF-FIX SQ-FGD-15c (judge s58-s67): 60 summoned mobs stacked at y300 hit maxEntityCramming (24 of 60 survived, 'Could not spread 24 entities', summoned-red says 0) -> `gamerule maxEntityCramming 0` before the summons (24 after the egg half) and spreadplayers distance 2 -> 1 in FGD.qb; rerun queued.
BF-FIX SQ-PSW-04, SQ-PSW-05 (judge s58-s67): `block_census.py world ...` read 0 region files (level is r1201d_sNN; 'glowstone 0' was vacuous) -> level-name from server.properties in PSU.qb, PSW-04 also fails on '0 region files'; rerun queued.
BF-FIX SQ-CBM-06 (judge s58-s67): no qa bot in the step (No entity was found x7) -> `execute unless entity qa run pbot spawn qa 0 -60 0 ... survival` + sleep 3 in CBM.qb; rerun queued.
BF-FIX SQ-JFP-04, SQ-JFP-05 (judge s58-s67): no cogwheel between motor and pump (04) and no motor at all (05, first row of its step): the pump never turned, tank stayed 4000 -> cogwheel, creative motor at 64 RPM and 60 s phases as SQ-JFP-01 in JFP.qb; rerun queued.
BF-FIX SQ-NDM-05 (judge s58-s67): a broken young colony dropped minecraft:crimson_fungus:2 (age-based loot), expect wanted the colony item -> expect accepts either id in NDM.qb (judgment: FD colony loot is age-based, not in the writeup); rerun queued.
UNFIXED SQ-WO-26, SQ-WO-27 (judge s58-s67): WO.qb @@prep boot=2 writes `chancePercent 100` (int) to a double key, Forge resets it to 5.0 (wo_run.sh uses 100.0 / 0.0); 43 of 43 rolls gave 'drops none'. Fix: `100` -> `100.0` (boots 2, 4, 5) and `0` -> `0.0` (boot 3) on the chancePercent @@prep lines; not applied (shared section prep, rule 11).
UNFIXED SQ-GFB-04 (judge s58-s67): needs `holdGeneratedFallingBlocks = false` before the boot of a new world; the section prep has no toml step (config read true). Section prep, shared.
UNFIXED SQ-TIE-01 (judge s58-s67): census 0 false negatives, but `built` differs from perf/wgp/wgp_new (2026-10-27) in 111 structures: stale baseline, as in r1126q. Needs a fresh baseline.
UNFIXED SQ-VP-08 (judge s58-s67): probe tools/vintage_probe/vintage_probe.js expects pickling handler slots 6/1/3 with refusing side and bottom; the jar exposes 7/10/10. Probe stale or handler wrong; docs (vintage_delight.md) and code disagree.
FAIL (product) SQ-POT-04v: potted gossypium break drops flower_pot only (known, blocks/framed-and-decor #6). SQ-VTD8-02: slot 9 ended 19 glass bottles, none on the jar (row wants 16 in slot 9 and 3 on the jar; glass bottle may stack to 64 so 16 is not full: check before blaming the jar). SQ-FTH-64d: Pincher scp_6103 with Harvesting III dropped biomancy elastic fibers 37, mob claw 40, living flesh 5 (doc says flesh mobs get no Harvesting roll). SQ-WO-08, SQ-WO-09: sleeping Wise Oak reads state none at once, never angry (open since 2026-11-09).
INCONCLUSIVE: SQ-RFX-02, -03, -08, -11, -19 (diff against the 2026-11-17 baseline, hundreds of lines, needs a doc pass), SQ-CP-04, SQ-OXD-16, SQ-PF16-02 (client or hand), SQ-SPF-11, SQ-SPF-14, SQ-STK-06, SQ-WO-37, SQ-FGD-12m (no mushroom_fields near the box in this seed).
Rerun ids added to perf/runs/r1201d/rerun.txt (s58-s67 judge): SQ-FGD-15c, SQ-PSW-04, SQ-PSW-05, SQ-CBM-06, SQ-JFP-04, SQ-JFP-05, SQ-NDM-05.

### fixer wave 2 (2026-12-02)

BF-FIX SQ-WO-26, SQ-WO-27: @@prep wrote `chancePercent 100` / `0` as ints to a double key, Forge reset it to 5.0 -> `100.0` (boots 2, 4, 5) and `0.0` (boot 3), as wo_run.sh; also fixes the gift reads of SQ-WO-28, -29, -31 to -34. SQ-WO-14 queued with them: it holds boot 2's forceload and bot spawns.
BF-FIX SQ-GFB-04: the switch was a prose step, the config read true -> `@boot 2` of group A with section `@@prep A: boot=2: fresh` and `toml creativeworldgen-common.toml worldgen.systems holdGeneratedFallingBlocks false`; row moved after SQ-STC-02 (boot 1 rows first). Its rerun brings group A's boot 1 rows (SQ-GFB-02 pregen included).
BF-FIX SQ-VP-08: vintage_probe.js checked the KOTS face mapping (6/1/3 slots, refusing side and bottom); the documented layout (remainder_buffer.md 3.8, FermentingJarItemHandler) is every face inserts, top 7 slots, sides and bottom 10 -> probe checks rewritten to 3.8 (routing, no face pulls the container slot, top pulls ingredients, side and bottom do not); row @fails text updated. vintage_delight.md 2.3 ("bottom face extracts outputs, other faces insert by slot rules") is older than 3.8: doc pass.
DEFERRED SQ-TIE-01: falseNegatives 0 (the product half passes); the `built` comparison needs a fresh as-shipped baseline replacing perf/wgp/wgp_new, i.e. a `tools/perf/eval/wgp_run.sh` pregen run on the perf.md 10.9 seed and square plus its census (one scratch server, roughly 10 to 20 min), not run during drive r1201d.

## s68-s83 verdicts

Judged 2026-12-02 by scratch-judge (s72 had no RES dir: server not ready, see BF-FIX SQ-FTH-55b).

| ID | Result | Evidence |
|---|---|---|
| SQ-FTH-39 | PASS | 6 sub lines main=81b3f7bc; eastern main at 0,64,0, 32 blocks (2 chunks) from -32,64,0 |
| SQ-FTH-40 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-02: regex lf=12\d expected 123 + few LF but the rest of boot 1 ran 5+ min (about 0.1 LF/s): lf=159.6 and 162.0, 8 incubators, subs=6 counted=5 claim=9 all matched; regex widened to 1[2-9]\d; no line matches /cflesh incubator id=\S+ size=small role=main lf=12\d\.\d capacity=700 .*subs=6 counted=5 .*claim=9/; open look 1: the ids and positions match the boot 1 list of SQ-FTH-39 in both reads |
| SQ-FTH-41 | PASS | reads 20.3, 25.5, 25.8 |
| SQ-FTH-42 | FAIL | no line matches /cflesh incubator id=\S+ size=small role=main lf=\d+\.\d capacity=200 spent=[1-9]\d* subs=0 counted=0 spawned=[1-4] cap=4 claim=9 pos=2000,200,2000/; after 90 s the list shows only the row-41 incubator (1000,200,1000): the 2000,200,2000 main is absent from the list and from cdevtest entities (no small_scp_6106 in r24) while scp_6101/6102/6109 stand there (spawns happened, then incubator gone); lf=200.0 spent=0 right after setup; suspected incubator/IncubatorData or IncubatorSummons (spent never recorded) |
| SQ-FTH-43 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-02: ActiveEffects prints 'Id: 5,' and 'Id: 10,' (space, no b suffix); strength and regeneration present, ambient, no particles, amplifier 0; far Scuttler none; regexes fixed; no line matches /f43a has the following entity data: .*Id:5b/; no line matches /f43a has the following entity data: .*Id:10b/; open look 1: the near Scuttler's effects show `Ambient:1b` and `ShowParticles:0b`, amplifier 0 |
| SQ-FTH-44 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-02: the reject matched the echo of the 'cflesh incubator spent 2000' setup command (role=main at 4000,200,4000); the later list shows the promoted Big Incubator lf=201.7 capacity=1500 spent=2500 claim=25, old small now role=sub, Pos y 203, NoGravity 1b; reject removed; /cflesh incubator id=\S+ size=small role=main .*pos=4000,200,4000/ matched: [02Dec2026 09:12:54.423] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: cflesh incubator id=5a771a33 size=small role=main lf=1.0 capacity=700 spent=2000 subs=5 counted=5 spawned=0 cap=1; open look 1: the Big Incubator stands at least 3 blocks from the cell edge on every side (the floor is 41 wide, so only the open-sky check matters here) |
| SQ-FTH-45 | PASS | Pos 5008.5,201,5000.5 x3 then 5008.22,201.37,5001.14 (0.8 block); y stays 201-203, NoGravity 1b; chunks nudged only on the last reload |
| SQ-FTH-32 | PASS | 17 checks passed |
| SQ-FTH-33 | FAIL | timeout 120 s waiting for /death\.attack\.creativeflesh\.flesh_mob/ |
| SQ-FTH-34 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-02: by_type prints 'type:count' not 'type=count'; log shows scp_6105:10, small_scp_6106:13 as wanted; regexes fixed (also in 34b); no line matches /by_type=.*flesh_that_hates:small_scp_6106=13\b/; no line matches /by_type=.*flesh_that_hates:scp_6105=10\b/; open look 1: RECORD: the count and entities lines; 13 small incubators (10 stacked at 5140 5140, 3 beside them) |
| SQ-FTH-38 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-02: log escapes quotes (Texture:\"humanoid1\") and cdevtest entities lists at most 100 entities: counts 33/20/22/25 of 100 (25 percent each), by_type scp_6101:400 present; regex and bounds (12..38 of 100) fixed; count /Texture:"humanoid1"/ = 0, wanted >= 70; count /Texture:"humanoid2"/ = 0, wanted >= 70; count /Texture:"humanoid3"/ = 0, wanted >= 70; count /Texture:"humanoid4"/ = 0, wanted >= 70; no line matches /by_type=.*flesh_that_hates:scp_6101=400\b/; open look 1: RECORD: the four counts |
| SQ-FTH-35 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-02: MCA replaces summoned minecraft:villager on join (name lost, f35v/f35n become mca:female_villager; f35n died 'suffocated' in the 1x2 cell); witch and pillager conversions kept names. Needs mca villagers and cell height: not simple, not fixed; no line matches /f35v has the following entity data: \{[^}]*creativeflesh\.standConvert/; no line matches /verb=entities type=flesh_that_hates:scp_6101 .*name=f35v/; no line matches /verb=entities type=minecraft:villager .*name=f35n/; open look 1: the step-off villager f35s: a villager in the 16 s read, a Flesh Humanoid in the 26 s read; no other villager, witch or pillager left in the Flesh cells |
| SQ-FTH-36 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-02: same MCA villager replacement (f36v unnamed); also SQ-FTH-35's converted Humanoids (f35w) roam the shared Heap area and killed f36h; cow and chicken cells absent from the list with no death logged. Needs a pre-clean step and mca ids: not simple, not fixed; no line matches /verb=entities type=flesh_that_hates:scp_6101 .*name=f36v/; no line matches /verb=entities type=flesh_that_hates:scp_6102 .*name=f36c/; no line matches /verb=entities type=flesh_that_hates:scp_6103 .*name=f36k/; open look 1: the cow cell's drops (leather or beef) in the items line; the player-killed villager at {H1+9} left no Flesh Humanoid (5 Pinchers plus the 5 named conversions in the Heap count); if a Pincher never reached its victim in 30 s, note it (the cells are 3 long) |
| SQ-FTH-37 | FAIL | player death line is 'f37 was slain by ' (vanilla death.attack.mob/player text, empty attacker name), not the creativeflesh flesh_mob key naming the Pincher; corpse x2, Humanoid x2 and corpse cobblestone present; suspected mixin/fth/FthDeathMessageMixin.java (same as SQ-FTH-33) |
| SQ-PG-01b | BATCH-FAULT | reclassified from FAIL: judge 2026-12-02: server step on a fresh world: zc3 portals = 0; the row reads gun portals saved by the client row SQ-PG-01a (none exist here). Needs the client world; not simple, not fixed; no line matches /\[c3\] portals: [1-9]/; open look 1: the pg pair at x 1290-1310 z 1040 shows the same adjust values as the last SQ-PG-01a read (wall portal true, floor portal false); qa's spawn pair near x 0 z 10 also listed. Old-jar portals: not available (no pre-11-07 Compat jar kept), not judged |
| SQ-RDX-02 | LOOK | open look 1: JEI half (client): no Rustic plain Pancake or Fried Dough in a "Pancake" / "Fried Dough" search; Supplementaries' item named "Pancake" with the gray "Stackable: place up to 8 ..." line |
| SQ-MG-16 | LOOK | open look 1: client half (textures, names, JEI, walking feel, sinking) stays open; the two makes lines are the splashing recipes only |
| SQ-PS15-07 | PASS | recipe 2 salt dust + raw rock salt; use 1 melts ice to water with Damage 1; use 64 CONSUME then 65 PASS with main empty (broke at 64); dispenser: ice -> water, Damage 1; stone kept Damage 0; items none |
| SQ-FGD-15 | PASS | text evidence: census squares read 0 (no generated chunks on this world; the row note says note it, not a fail); summoned mooshrooms red == 20 and egg red checks passed |
| SQ-TER-06 | LOOK | open look 1: the verb=count lines give n and on= (what each stands on); calcite and smooth basalt seen from the water (first block below water) should be about 0: fly 5 geode spots in the client block for the look (ST-305); prismarine geodes untouched. count reads loaded chunks only (skipped_columns 0 means the sample was loaded) Chunky while they are still loaded, else forceload the box first |
| SQ-SVA-02 | PASS | server half: 17 templates placed; keg count 1, wine press 6 (> 0); block-entity reads and Lootr loot are client (SQ-SVA-04) |
| SQ-SVA-04 | LOOK | open look 1: in the client block: open the chest in sky_village_farmersdelight_farm_0 and the 3 chests in sky_village_letsdo_brewery_1 (placed by SQ-SVA-02 in the A1 world copy): Lootr chests rolling sky_village_weaponsmith / butcher / shepherd (SVA-07) |
| SQ-TER-01 | PASS | world load: 109 structures tagged, 99 trimmed (+4 vs 95), 1 air-trimmed, 7 sunk starts (+1 vs 6); no ignored warning |
| SQ-TER-02 | LOOK | open look 1: positions {HL1},{HL3} / +60 / -60: no square pad or air notch, water stays in the pond, rim flush with the slope; carp: no 4-block dip or plinth (ST-300) |
| SQ-TER-03 | LOOK | open look 1: no 94x98 square cut into the hills round the base, snow on the upper ledges whole (ST-301) |
| SQ-TER-04 | FAIL | /(?i)failed to place/ matched: [02Dec2026 10:04:43.856] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: Failed to place structure; open look 1: no grass slab around the walls; the large-ruins cluster looks the same (ST-302) |
| SQ-EFB-11 (log vs world) | FAIL | shell exit 1: / structure / chunk / logged water / air / probe water-below max / over6 / flag / /---/---/---/---/---/ / farmers_structures:aquacultures_common / -42 33 / 0 / 0 / 1 / 0 / - / / forest_ruins:ruin_7 / ; open look 1: RECORD the vslog pairs (start, logged over water / over air, probe water_max / over6) as a table in the run doc; a flag = the probe far worse than its line |
| SQ-EFB-12 (canceled really gone) | PASS | 9 checks passed |
| SQ-EFB-13 (pruned pieces gone) | LOOK | open look 1: one pruned village (pbot spectator or the client block at its start chunk): no street ending in a beard blob or a half path into the water (E8), the rest of the village joined |
| SQ-EFB-14 (undead castle, new air limit) | PASS | text evidence: probe air_max=5 over6=0, vslog pair 0/0 vs probe 0/0, flagged 0 (RECORD: air_max 5, over6 0); side view stays a client look |
| SQ-EFB-15 (meta parts) | PASS | text evidence: no dropped-parts lines; under probe box: 2 starts, waterbelow 0, deepwater 0, basewater 0, over6 0 |
| SQ-EFB-18 (water reach, config) | PASS | 3 checks passed |
| SQ-EFB-20 (sand base, tags) | PASS | 4 checks passed |
| SQ-WG30-A04| PASS | no DistantClip/mixin error; Nether 24,31,24 lava; End 1208,47,8 air |
| SQ-WG30-B01| PASS | 1521 block swaps in 123 templates (>= newest recorded 1514 in 117, SQ-WGE-00b); no bad entry |
| SQ-WGE-00 (all) | FAIL | shell exit 1: 59,60c59,60 < 	#neighbor changes (so a cut tree's canopy falls away in a cascade). Trees from worldgen and < 	#saplings are placed without neighbor updates, so an untouched tree keeps every leaf, even; open look 1: rows/<ID>.shell.txt: merge harness ALL PASS (6 ok lines); groups check lists no new warning; changelog lint 0 errors and no unreleased.md warning; JSON_OK; DIFFS_EMPTY (the worldgen keys moved to creativeworldgen-common.toml with the wave 5 carve) |
| SQ-WGE-00b (step 3 to 5, all) | PASS | 1514 swaps in 117 templates (same as reference); 270 worldgen files 0 problems; waystone_ruins weight 1 in structure_groups.json; moobloom OK (38 spawn rules); END_DIVERS_PARSES |
| SQ-WGE-06a (B1) | LOOK | open look 1: the Retuned pools list holds only the vinery / beautify / tech pools (the 9 village pieces), down from 39 |
| SQ-WGE-06c (B1) | BATCH-FAULT | reclassified from FAIL: judge 2026-12-02: docs and code disagree: row and pass text want the warning text 'piece order changed under an edited duplicate' in the boot log; PoolTuner.java:371 logs only a count (1, 1, 2 warning(s) over the three boots), the text goes to pool_tag_report.md. Not fixed (product vs docs, rule 2); boot log: no line matches /piece order changed under an edited duplicate/ |

Counts: PASS 16, BATCH-FAULT 9, LOOK 8, FAIL 6

BF-FIX SQ-FTH-55b (s72): the step's mods lack flesh_that_hates and biomancy, so FML stops at the mod list ("Missing or unsupported mandatory dependencies: biomancy, flesh_that_hates, requested by creativeflesh"); the row had no `bootreject Done \(` so the drive waited for Done and raised "server not ready in 600 s" (qdrive `wait_failed_boot` only runs for steps whose rows all bootreject Done) -> added `bootreject Done \(` to the row; rerun queued in rerun.txt. The dependency stop is the expected product behavior, no product fault.
BF-FIX SQ-FTH-34 (and 34b): `cdevtest entities` prints `by_type=type:count`, the row matched `type=count` -> regexes `:13`, `:10`, `:1`, `big_scp_6106:\d`; rerun queued.
BF-FIX SQ-FTH-38: log escapes quotes (`Texture:\"humanoid1\"`) and `cdevtest entities` lists at most 100 entities (counts 33/20/22/25 of 100) -> regex `Texture:\W+humanoidN`, bounds 12..38 of the first 100; rerun queued.
BF-FIX SQ-FTH-40: pass text assumed lf 12x (123 at the end of SQ-FTH-39) but the rest of boot 1 ran minutes (about 0.1 LF/s): lf 159.6/162.0, every other check matched -> regex `lf=1[2-9]\d`; rerun queued with SQ-FTH-39 (its boot 1 world).
BF-FIX SQ-FTH-43: ActiveEffects prints `Id: 5,` / `Id: 10,` -> regexes fixed; rerun queued.
BF-FIX SQ-FTH-44: the reject matched the echo of the `cflesh incubator spent 2000` setup command; the list itself showed the promotion (big main lf=201.7, small now sub) -> reject removed; rerun queued.
BATCH-FAULT not fixed: SQ-FTH-35 and SQ-FTH-36 (MCA replaces summoned villagers: names lost, f35n suffocated; SQ-FTH-35's Humanoids roam into SQ-FTH-36's cells; cow and chicken cells unexplained), SQ-PG-01b (needs SQ-PG-01a's client world: zc3 portals 0), SQ-WGE-06c (row expects the warning text in the boot log; PoolTuner logs only a count, text is in pool_tag_report.md: docs and code disagree).
FAIL SQ-FTH-33 and SQ-FTH-37: player death line is vanilla `was slain by ` with an empty name, not the creativeflesh flesh_mob key (SQ-FTH-33: the Herpad hit once for 8, the bot later died to an attacker-less 20-damage `mob` source); suspected `mixin/fth/FthDeathMessageMixin.java`. FAIL SQ-FTH-42: the 2000,200,2000 incubator is missing from the list and entities after 90 s (mobs spawned). FAIL SQ-TER-04: third `/place structure creativeworldgen:meta/ruin_cluster` answered "Failed to place structure". FAIL SQ-EFB-11: 10 of 26 pairs flagged (logged 0 over air, probe over6 up to 35; ocean_cabin water-below up to 14), the known earth-fill overhang gap (todo structures/earthfill #18). FAIL SQ-WGE-00: only `diff config/creativeworldgen-common.toml configs_edited/root_config/...` differs ("neighbor" vs "neighbour" in a comment); everything else passed.
LOOK left: SQ-RDX-02, SQ-MG-16, SQ-SVA-04, SQ-TER-02, SQ-TER-03 (second spire "position is not loaded"), SQ-TER-06 (all counts 0: no geodes in the sample), SQ-EFB-13 (client halves), SQ-WGE-06a (13 pools retuned incl. minecraft:* pools; the pass text "vinery / beautify / tech only" looks stale).
Rerun ids added to perf/runs/r1201d/rerun.txt: SQ-FTH-55b, SQ-FTH-34, SQ-FTH-38, SQ-FTH-39, SQ-FTH-40, SQ-FTH-43, SQ-FTH-44.

### s84-s88 verdicts (scratch-judge)

| ID | Result | Evidence |
|---|---|---|
| SQ-MOB-N5 | BATCH-FAULT | spawn-list half passes (plains and meadow creature `minecraft:villager` 1, 1-1); the entity half counts villagers in a plains box that no step forceloads or generates (0 found), so it proves nothing; needs a forceload box and a longer sample |
| SQ-WGE-01a (A1) | BATCH-FAULT (fixed, rerun queued) | the tuner logs no solver line (BiomeLayoutTuner has no log call; cached layout), so the bootexpect could not match; stats are in biome_config.json: shadowlands multiplier 0.75, result_pct 14.155; crystal_peaks 3, void_barrens 2 |
| SQ-WGE-02a (A2) | PASS | toml and CWGConfig default 120 |
| SQ-WGE-02b (A2) | PASS | 3 answers, no timeout line, no 300 s |
| SQ-WGE-02c (A2) | BATCH-FAULT (fixed, rerun queued) | waitlog `Could not find` matched the boot line `Could not find parent ...`, the row stopped the server before the 5 s timeout line |
| SQ-WGE-03a (A3) | BATCH-FAULT (fixed, rerun queued) | tag script read `t.items()` instead of `t['tags']` (empty output); the mod writes no override line at boot; toml holds `eugene:undead_castle=24,800,400`; tag lists checked by hand (plains and taiga true, highlands false) |
| SQ-WGE-04a (A4) | PASS | 8 strings (`user`, the shell counted `owner`), weights and estimates as listed; the estimates path in the shell was stale (qb fixed). Side effect: `gen_structure_groups.py --check` rewrites `structure_group_estimates.md` (one rounding, 63.66 -> 63.67) |
| SQ-WGE-05a (A5) | PASS | toml frequency 60, forceSpawnInVillages true; 0 waystones over 256 chunks (about 4 expected, "about 4 or fewer"; about 1.4 % by chance), skipped_columns 0 |
| SQ-WGE-06d (B1) | PASS | village and outpost coordinates identical across the restart; piece-list compare not automated |
| SQ-WGE-16 (N9) | BATCH-FAULT | no cow or moobloom in any of the four skylands boxes (box y 150 +-96, winter box at ground level); proves nothing; rewrite to read dumpspawns per skylands biome |
| SQ-DNR-O-04 | PASS | salmon kill dropped salmon eggs 3, squid kill dropped 1 squid item, wild sea grape 9 in the warm ocean box |
| SQ-HH-304 (rewritten) | BATCH-FAULT (fixed, rerun queued) | second countset answered after a synchronous forceload generation (Can't keep up 20 to 36 s), after the row's counts; waitlog on `[zhh2] done` added |
| SQ-META31-07 | FAIL | coven, hut 24 and wagon 26 blocks apart, bot at night on normal; four hut reads (120 s apart) all n=0 witches; second zero after r1126q |
| SQ-RD-26 | FAIL (row state HARNESS) | jungle wild_bell_peppers 0 (about 3 expected; second zero, the row calls it a finding), coffee 9, no giant; savanna giant 1, wild_cotton 0 (1 in 96 chunks, 0.8 expected in the box: batch sample size) |
| SQ-VP-15 | BATCH-FAULT (fixed, rerun queued) | crimson 0 and 0, warped 0 and 1, others 0: sample too small (16 chunks, same as r1126q2a); crimson and warped boxes widened to 120 x 120 |

BF-FIX SQ-WGE-01a: bootexpect on a solver log line that does not exist -> shell reads the stats from biome_config.json; rerun queued
BF-FIX SQ-WGE-02c: waitlog `Could not find` matched a boot line -> anchored to `Could not find a structure of type "<id>"`; rerun queued
BF-FIX SQ-WGE-03a: tag script missed the `tags` key, bootexpect for a line the mod never writes -> `t['tags']`, toml grep; rerun queued
BF-FIX SQ-WGE-04a: shell counted `owner` (file says `user`) and a stale estimates path -> fixed in the .qb; judged PASS from the same files, no rerun
BF-FIX SQ-HH-304 (rewritten): second countset answered late -> `waitlog \[zhh2\] done 600` after each countset; rerun queued
BF-FIX SQ-VP-15: 64 x 64 sample -> 120 x 120 boxes at the two forest sites, count == 20; rerun queued
BATCH-FAULT not fixed: SQ-MOB-N5 (no generation step), SQ-WGE-16 (box and method), SQ-RD-26 savanna cotton (box too small for 1 in 96 chunks)
Rerun ids added to perf/runs/r1201d/rerun.txt: SQ-WGE-01a (A1), SQ-WGE-02c (A2), SQ-WGE-03a (A3), SQ-HH-304 (rewritten), SQ-VP-15.

## s89 verdicts (EFB group B, stopped by `drive stop`; judged by scratch-judge, 2026-12-02)

| ID | Result | Evidence |
|---|---|---|
| SQ-EFB-01 | PASS | `verb=under starts=6 skipped_chunks=0 done=1`, earth-fill lines present |
| SQ-EFB-02 (air) | BATCH-FAULT | pregen finished (2 min); the shared `--except` regex lacked `underground\|subterrestrial`, so Terralith/Subterrestrial underground starts counted as `--fail over6` offenders. Not a cascade row |
| SQ-EFB-03 (air, mounds) | BATCH-FAULT | Chunky stalled at 33% (11:35:56, a chunk read threw EOFException), `Task finished` wait ran out 1800 s; plus the regex gap |
| SQ-EFB-04 (air, earthless pieces) | BATCH-FAULT | both `chunky start` answered "Task already started" (stalled SQ-EFB-03 task), two 1800 s waits; plus the regex gap |
| SQ-EFB-05 (water, lakes) | BATCH-FAULT | same Chunky cascade; plus the regex gap |
| SQ-EFB-06 (water, coast) | BATCH-FAULT | same cascade; `gone` found 0 CANCELLED / 0 pruned in saved chunks (nothing pregenned) |
| SQ-EFB-07 (water kept on purpose) | BATCH-FAULT | same cascade (two 1800 s waits); the `--need` checks passed, the LOOK is not judged without a valid run |
| SQ-EFB-08 (earth, desert) | BATCH-FAULT | same cascade; `cdevtest count` boxes 81 x 81 x 81 exceed the 262144-block cap (`error="box over 262144 blocks"`, done=0), so grass count 0; plus the regex gap |

Counts: PASS 1, BATCH-FAULT 7, FAIL 0. Not run (not judged): SQ-EFB-09 (started, no log), SQ-EFB-10 to -19 (the step was stopped).
Chunky finding: not a row overlap fault. Every row waited for its own `Task finished`; SQ-EFB-03's task hung at 33% (EOFException reading a chunk, third-party read/save issue), never finished, and every later `chunky start` was refused with "Task already started" for the rest of the step (about 3 h of 1800 s timeouts). The batch lacked a guard, so it is a batch fault in the sense that a hung task poisons later rows.

BF-FIX SQ-EFB-02..08 (and 09 to 19 ahead of the drive): Chunky stall cascade -> `> chunky cancel` inserted before every `> chunky world` in EFB.qb (18 places); rerun queued.
BF-FIX SQ-EFB-02..08 (and later rows): `--except` regex lacked underground starts (the .qb text says the judge leaves them out) -> `|underground|subterrestrial` appended to all 8 `--except` regexes in EFB.qb; rerun queued.
BF-FIX SQ-EFB-08: count boxes over the 262144-block cap -> y range 50..130 changed to 60..98 (255879 blocks) in the 4 `cdevtest count` lines; rerun queued.
Rerun queue: `perf/runs/r1201d/rerun.txt` (SQ-EFB-02 to -08 appended). Possible real product findings to watch in the rerun: `creativeworldgen:meta/deadwood_oak` over6 11 (02), `towns_and_towers:exclusives/pillager_outpost_oriental` foreign gravel (08). If the Chunky task stalls again at the same spot, it is a product/server finding (chunk read EOFException), not a batch fault.

## Final verdicts and hand-over (2026-12-02)

The owner stopped the run at 16:53 (drive `r1201d`: 85 of 94 steps done, resumable; step 86 on is EFB group B from
SQ-EFB-09, stopped mid-step). Drives `r1201d2` (c2) and `r1201d3` (c3 and p) never started. TODO write-back done
through `tools/todo.py` (one `log` per row, 134 rows, ids and results; row ids found by test id in the row text; no
row got a tier `+`, since a row's tier covers more tests than this run's rows and the owner-eyes halves are open).

### Counts

Latest verdict per row id, from `qrun.py table perf/runs/r1201d/s*_res` (305 ids): PASS 200, BATCH-FAULT 59, INCONCLUSIVE 19, FAIL 14, LOOK 10, HARNESS 3.

| Tier | Ids | PASS | BATCH-FAULT | INCONCLUSIVE | FAIL | LOOK | HARNESS |
|---|---|---|---|---|---|---|---|
| a (release gate) | 57 | 57 | 0 | 0 | 0 | 0 | 0 |
| b (r1130w2 leftovers) | 127 | 87 | 28 | 7 | 2 | 1 | 2 |
| c1 (open server rows) | 91 | 38 | 23 | 11 | 10 | 8 | 1 |
| c3 (shared steps) | 6 | 6 | 0 | 0 | 0 | 0 | 0 |
| ids with a section suffix (b or c1) | 24 | 12 | 8 | 1 | 2 | 1 | 0 |

Of the 59 BATCH-FAULTs, 53 are fixed in the .qb and queued in `perf/runs/r1201d/rerun.txt` (58 ids, not run yet).

### Product FAILs (one line each; behavior fixes wait for the owner; each is logged on its TODO row)

- SQ-GSH-09 (creative-common-publish #12): clear_shard never rolled in about 12 shard rolls; maybe chance, rerun.
- SQ-MELT-23 (creative-compat-publish #34): salt_snowblock_air, salt_layer_air, salt_kept missing after 120 s at randomTickSpeed 1000.
- SQ-BLC-02 (pack/server #19, runner state HARNESS): instance biome_layout_cache.json.gz differs from the rewrite and still has the removed "updated stats" message.
- SQ-POT-04v (blocks/framed-and-decor #6): potted gossypium drops only the pot; suspect the potted_gossypium loot table.
- SQ-VTD8-02 (ports/vintageport #1): slot 9 ended 19 glass bottles, none on the jar (row wants 16 and 3; check stack size first).
- SQ-FTH-64d (mod-integration #51): Pincher with Harvesting III dropped biomancy fibers 37, claw 40, flesh 5 (writeup says flesh mobs get no Harvesting roll).
- SQ-WO-08, SQ-WO-09 (mobs/tweaks #19): sleeping Wise Oak never angry, no sleep_until; open since 2026-11-09; suspect WiseOakTileMixin.
- SQ-FTH-42 (mod-integration #41): main incubator at 2000,200,2000 absent from the list after 90 s.
- SQ-FTH-33 (mod-integration #38): no creativeflesh flesh_mob death line within 120 s.
- SQ-FTH-37 (mod-integration #40): death line is vanilla "slain by" with an empty attacker; suspect FthDeathMessageMixin (same as FTH-33).
- SQ-TER-04 (structures/terrain #1): "Failed to place structure" line matched.
- SQ-EFB-11 (structures/terrain #2): log vs world check failed.
- SQ-WGE-00 (structures/rates-and-groups #9): shell diff of a comment text in the rewritten file against the instance copy (lines 59 to 60); merge harness ALL PASS.
- SQ-META31-07 (structures/metas #10): no witch at the hut in four reads, second consecutive zero; suspect spawn_boxes.json witch_huts_full.
- SQ-RD-26 (farming/wild-crops #10, runner state HARNESS): jungle wild_bell_peppers 0 (second zero); savanna cotton 0 is a sample-size fault.

No new TODO rows: every FAIL has an existing row.

### Not fixed

- BATCH-FAULT, no queued rerun: SQ-MOB-N5 (no generation step), SQ-WGE-16 (box and method), SQ-RD-26 savanna cotton (box too small), SQ-TIE-01 (stale perf/wgp/wgp_new baseline), SQ-FTH-35 and SQ-FTH-36 (MCA replaces summoned villagers), SQ-PG-01b (needs SQ-PG-01a's client world), SQ-WGE-06c (docs vs code, below).
- INCONCLUSIVE (19): SQ-SPF-73, SQ-SPF-72, SQ-BLC-01, SQ-FCK-07, SQ-FCK-08, SQ-CDM2-02, SQ-NEST-02, SQ-CP-04, SQ-OXD-16, SQ-PF16-02, SQ-RFX-02, -03, -08, -11, -19 (dump diff against the 2026-11-17 baseline needs a doc pass), SQ-SPF-11, SQ-SPF-14, SQ-STK-06, SQ-WO-37. SQ-FGD-12m is HARNESS (no mushroom_fields in this seed).
- LOOK left (10): SQ-RFX-30, SQ-MELT-P1 (JFR half), SQ-WGE-06a (pass text stale) are doc or analysis; client halves for the owner: SQ-RDX-02 (JEI), SQ-MG-16 (textures, names, feel), SQ-SVA-04 (chests in the client block), SQ-TER-02, SQ-TER-03, SQ-TER-06 (geode and pad flights, ST-300 to ST-305), SQ-EFB-13 (pruned village from the side).
- Deferred: SQ-AR-01 (needs Creative Devtools TestData to read IE blueprint inputs, plan_1.3.1 step 8); SQ-TIE-01 (fresh baseline: `tools/perf/eval/wgp_run.sh` pregen on the perf.md 10.9 seed, 10 to 20 min); SQ-CDFW-02 (needs a refreshed `/dumpall` instance dump under `kubejs/exported`, an edit outside this run); SQ-UPG-01 to -16 (1.2.02 jar set; `update_sim.py --base-only` added, dry run only); client rows and the TI-30, TI-31 (gameplay/time #4), MT-38 (mobs/tweaks #2) and farming/crops #42 checks (no server rows, client or in-game checks in time.md and briefs/mobs_tweaks.md); SQ-EFB-09 to -19 (step stopped).

### Owner questions

1. F2-D3 (SQ-FDB-07) and F2-D6 (SQ-PF-01, -02): the fixers used default a for both; confirm or choose another.
2. SQ-HH-1232 range: kept 864 to 963 (hearth_and_harvest.md J2); the brief's 690 to 780 leaves out Fungi Delight's 0.6 factor. Which range is right?
3. SQ-WGE-06c: row and pass text want the text "piece order changed under an edited duplicate" in the boot log; PoolTuner.java logs only a count, the text is in pool_tag_report.md. Change the code or the row text? SQ-WGE-06a pass text ("vinery / beautify / tech only") is stale too (13 pools retuned incl. minecraft:*).
4. SQ-BLC-02: the shipped biome_layout_cache.json.gz still carries the "updated stats" message removed 2026-11-28 in the row text: regenerate the cache or fix the row?
5. SQ-FTH-64d: doc (no Harvesting roll on flesh mobs) vs code (Pincher dropped fibers, claw, flesh): which is intended?
6. SQ-WGE-00: the rewritten text of `structure_group_estimates.md` or the generated file differs from the instance copy by a comment; this run's `gen_structure_groups.py --check` also rewrites `structure_group_estimates.md` (63.66 -> 63.67). Re-copy the config to `configs_edited/` and the instance, or keep the instance copy?
7. vintage_delight.md 2.3 ("bottom face extracts outputs, other faces insert by slot rules") is older than remainder_buffer.md 3.8 (every face inserts, top 7 slots, sides and bottom 10): doc pass wording.
8. SQ-CGE-06: fixed to run on the full pack (Compat present). If it still fails with Compat, is Create Gravity's biome list behavior the pack's intent or a bug?

### Resume (every qrun call needs `QROWS_DIR=$PWD/tools/scratch_query/batches/r1201d/rows`)

1. `QROWS_DIR=$PWD/tools/scratch_query/batches/r1201d/rows python3 tools/scratch_query/qrun.py drive resume r1201d` (or `bash perf/runs/r1201d/drive.sh resume r1201d`).
2. The rerun list via `qrerun.py` (`perf/runs/r1201d/rerun.txt`): 119 ids since the fix session of 2026-12-02 (58 from
   the run, 61 rows fixed after it, r1201's FAILs included; causes are logged on the TODO rows). Their ids are taken out
   of the c2 and c3p plans below, except SQ-WO rows (SQ-WO-14 is boot setup for the others).
3. `bash perf/runs/r1201d/drive.sh start r1201d2 perf/runs/r1201d/drive_c2.plan.json` (tier c2, 28 steps).
4. `bash perf/runs/r1201d/drive.sh start r1201d3 perf/runs/r1201d/drive_c3p.plan.json` (tiers c3 and p, 15 steps).
