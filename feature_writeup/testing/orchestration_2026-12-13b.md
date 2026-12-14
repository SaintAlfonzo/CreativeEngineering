<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Orchestration 2026-12-13b: fix plan builds and scratch testing of seven plans

**Type:** running record of the orchestrator session (owner request 2026-12-13, evening): (A) build
[plan_scratch_fixes_1213.md](../plan_scratch_fixes_1213.md), (B) scratch test it (Q0 to Q4), (C) run every outstanding
test of plan_cold_sweat.md, plan_shocked_electrified.md, plan_item_physics_3.md, plan_yuushya_backport.md (no open
rows; its work is in plan_dated_fixes.md), plan_dated_fixes.md, plan_creative_oxidation.md. Server and client scratch
runs, unattended. Row status lives in `todo.csv`; this file holds rulings, lanes, agent rules, the wave table and the log.
Earlier record of the same day (build lanes): [orchestration_2026-12-13.md](orchestration_2026-12-13.md).

## Owner rulings (2026-12-13, start of run)

| # | Item | Ruling |
|---|---|---|
| O1 | Client rows | Any time (owner away). Clients run **fullscreen** so the mouse is captured. |
| O2 | R3 defaults (fix plan) | All four accepted: risen mob drops corpse gear 100% and does not despawn; Curios, elytra-slot and inventory items block rising; unrolled loot blocks it; risen stray keeps the clothless texture. |
| O3 | FBB-06 | Rewrite to the pack icicle values (+2.5 attack damage, 8 uses), rerun. |
| O4 | BR-108 | Bound raised to 400 ticks; a zombie still stuck is a product FAIL for fix plan step 3. |
| O5 | BR-107/-108 pass text, PL-13 text, SQ-PS15B-11 values | Deferred (owner unsure); hand-over. |
| O6 | CWG-12, SQ-WGE-13, MS-31 | Measured values accepted: drift share 0.64 to 0.69, meteorite split 20/53/27, allays about 8 of 10 outposts; passes rewritten, no worldgen or spawn change. |
| O7 | SQ-FO-01 | Deferred (canned sources still in flux). |
| O8 | SQ-NSM-08 | Pass allows Forge's kept registry ids (counted apart from real content refs). |
| O9 | SQ-NP-03 | No End portal from Flint and Terrasteel is intended; pass expects no portal. |
| O10 | SQ-WGE-00 | Refresh configs_edited/root_config/creativeworldgen-common.toml from the live config. |
| O11 | CSW-36, CSW-22 | CSW-36 keeps its far locate (regression guard). CSW-22 resamples 3D biomes at cave depth around the located point (test redesign, no product change). |
| O12 | SQ-CP-05, SQ-OXD-08, SQ-BBQ-16, SQ-BREED-03, stale bounds | CP-05 drops its salmon and cod half; OXD-08 retired; BBQ-16 and BREED-03 tightened (prove the amplifier, clean control) and rerun; SQ-CMG-01, SQ-LE-00, SRM-26, SQ-SCAT-06 fixed as test faults (run default 11). |
| O13 | SQ-FGD-12 | Already answered by fix plan R4 (keep density). |

Orchestrator decision: **r1212Lr2 is superseded.** Its jars (perf/runs/r1212L/jars_fix) predate every Creative Elements
rebuild of 2026-12-13 (precipitation redesign, CS-201 to CS-218); its 16 open ids (CSW-43, CSW-61, CSW-62, MS-30,
MS-35, SQ-EF-06, SQ-EFB-03, -04, -08, -21, SQ-WGE-01b, -04b, -05b, -11, -14, ST-240) run on the installed pack in Q0 and
(C) instead.

## Agents and rules

- Orchestrator: plans, assigns, keeps this file. Runner (general-purpose, skill `scratch-test`): the only agent that
  holds RUNNER.md, boots games, installs jars between drives. Builders (general-purpose): one code agent at a time; they
  edit and run headless harnesses while a game is up, but **run Gradle only when the orchestrator says the runner is
  between drives** and `bash tools/scratch_query/game_jvms.sh` prints nothing, under
  `flock jar_archive/session_roles/orch_gradle.lock`. Fixer (general-purpose): test-row (.qb) faults and rulings O3 to
  O12, run default 11, never a file whose drive step is running. scratch-judge per finished RES dir. doc-pass: rows,
  writeups, test lists, changelog.
- No prompts to the owner: a new question gets the safe default, goes in the plan's decisions file and this file's
  hand-over list.
- Git under `flock jar_archive/session_roles/orch_git.lock`; stage own files by path only; push `HEAD:agent_staging`.
  Not ours (leave unstaged): config/coldsweat/*.toml, config/creativeelements-client.toml, config/frostbittenbackport-*,
  config/packetfixer.properties, config/rare-ice.properties, config/worldedit/*, the feature_writeup docs modified
  before the run, kubejs/generation_scripts/worldgen/*, tools/.nested_jars/*, tools/perf/*,
  tools/scratch_query/batches/r1201d/*, feature_writeup/testing/perf_digest.csv.
- Monitoring: one game JVM, no Gradle with a game up; scratch_timer.py per drive; resource_watch.sh Monitor;
  skill B3 stall watch; qclean.py for disk; kill only own pids. Perf capture on for bulk drives.

## Waves

The (C) id list with a state per id: [orch_1213b_ids.csv](orch_1213b_ids.csv) (columns id, plans, rows, tier
server|client|owner, wave, state, verdict, note). A new session resumes from it.

| Wave | Content | State |
|---|---|---|
| 0 | Preflight, install pending jars, Q0 | |
| 1 | Fix plan steps 1 to 4 builds, Q1 to Q4, fix and rerun | |
| 2 | Fix plan step 5 cleanup | |
| 3 | (C) server, cheapest first: 22 rows with a row file, 25 with none (fixer writes them); 47 ids | |
| 4 | (C) server, long operations then worldgen rows (fresh world per group): 46 ids (3 plain, 11 long, 32 worldgen) | |
| 5 | (C) client: 48 ids (cold sweat 16, dated fixes 12, oxidation 12, shocked 5, item physics 3; one id may list two plans) | |
| none | fixplan 26 ids (queued in Q0 to Q4), owner 36 ids (looks and feel, hand-over), done 188 ids (PASS after the row's last build entry) | |

## Log

- 2026-12-13 23:45: scope counted (open rows: cold sweat 172, dated fixes 153, shocked 18, oxidation 18, item physics
  11, Yuushya 0, fix plan 20); preflight: no game JVM, disk 85 GB free, 4 jars pending (Power Grid, Calendar, Elements,
  Loot). Owner rulings O1 to O13 taken.
