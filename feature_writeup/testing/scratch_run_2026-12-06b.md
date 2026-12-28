<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-06b: r1206ps performance stress

Owner request 2026-12-06: execute [plan_performance.md](../plan_performance.md) while a build session runs, yielding
the server when it asks (PFR-8). Rulings PFR-3 to PFR-8 there; tests in [perf_stress.md](../perf_stress.md).

## 0. Performance capture

Perf session `r1206ps` (`tools/perf/session/perf_session.sh`), JFR on; per-row segments from qrun's markers.

## 1. Scope

Taken: `performance-and-server #32` (STRS-01 to -04, worldgen) first, since it has no blocker while the ramp plan for
`#30` is being built; then `#30` (perf suite plan `stress`, STRS-10 up); then `#31` (combinations, design after #30).
Not taken: client frame stress (out of the rows' scope).

## 2. Tools

`qrun.py run` with batch `tools/scratch_query/batches/r1206ps/wg.qb`; perf suite `tools/perf/suite/perf_suite.py`
with plan `stress` (built by an agent of this session, tools only).

## 3. Jars

`NOSWAP=1`: the dev instance's installed `mods/` jars, pinned by prep_srv. Built and not installed at preflight
(`jarstamp.py pending`, 06:35): backportedPowerGrid, creativeCalendar, creativeCommon, creativeCompat,
creativeElements, creativeLoot; not used. Creative Elements is newly installed (split from Compat, `creative-split
#1`); Cold Sweat moves into `mods/` at plan_cold_sweat phase 1, so later steps may pin a different set: each step
records its `pinned.json`.

## 4. Order

| Step | Setup | Run | Estimate |
|---|---|---|---|
| 1 | group B, level strswg | wg.qb STRS-01 to -04 | 75 to 100 min |
| 2 | perf suite flat lab | plan `stress`, STRS-10 up | about 20 min per mod |
| 3 | to design | combinations (#31) | later |

## 5. Row map

| TODO row | Tests | Batch |
|---|---|---|
| `performance-and-server #32` | STRS-01 to -04 | r1206ps/wg.qb |
| `performance-and-server #30` | STRS-10 up | perf suite plan `stress` |

## 6. After the run

Write back per scratch-test B5; plan Order table and Running changes updated at milestones.

## 7. Run notes

- 2026-12-06 06:35: RUNNER claimed (session creativeengineering2-68). Free disk 25.2 GB after `qclean --old` (4.0 GB of
  parse caches). `check_all --fast`: 1 FAIL, `test_queue_rows` PROC-22b (drive plan modes; this run does not use
  them), logged for the hand-over. Build session "Cold sweat plan decisions" plans no scratch run before its plan end.
- 2026-12-06 06:40: prep `NOSWAP=1 prep_srv.sh OUT strswg B` refused `creativeelements-1.0.0.jar` (no mod_sides.md row,
  jar new from the Compat split); environment fix: row added to mod_sides.md from the jar's mods.toml (side both), build
  session told. Re-prep pinned 20 own jars, 385 jars.
- 2026-12-06 06:45: boot pid 1651530, `Done (92.535s)`. wg.qb STRS-01 to -04 started, RES `perf/runs/r1206ps/wg_res`.
- 2026-12-06 07:05: STRS-01 at 27.4 %, rate 19.5 -> 14.8 cps; `jstat -gcutil`: old gen 84 %, 0 full GC, 328
  concurrent cycles; load 13.4 (other sessions busy). Watching old gen and full GCs for PFR-3 memory growth.
- 2026-12-06 07:10: build session reports Gradle and check_all bursts every few minutes (load 18 to 20, swap about
  6.9 GB): STRS-01 to -04 chunks per second are contended, read them as lower bounds; verdicts rest on crash, OOM and
  heap. Ramp steps that fault while CONTENDED get a rerun under a "QUIET" hold from the build session.
- 2026-12-06 08:25: STRS-01's waitlog (5400 s) ran out at about 08:17 with the Overworld at about 98 % (rate fell
  19.5 -> 6 cps under load 18 to 28 from the build session's Gradle bursts); qrun went on, so STRS-02 (Nether, 3:59)
  and -03 (End, 3:30) ran while the Overworld task finished. With three Chunky tasks at once: old gen 99.99 %, 27 full
  GCs (29 s), "Can't keep up" up to 13.2 s behind (08:21 to 08:25). Batch-design fault (the waitlog should not let the
  next row start a second task): STRS-02 and -03 rates are overlap-confounded. STRS-04 (idle, save, restart) decides
  whether the heap floor recovers (load peak) or stays (growth, PFR-3).
- 2026-12-06 08:30: Overworld task finished 08:26 (63001 chunks, 1:40:08, mean 10.5 cps). After 90 s with no task
  running: heap used 5.88 of 6 GB, old gen 99.95 %, full GCs 27 -> 56 freeing nothing. Class histogram
  `perf/runs/r1206ps/evidence/histo_0830.txt`: long[] 12.3 M / 2.47 GB, LongArrayList 16 M / 385 MB, LongArrayList[]
  219 k, ScheduledTick 759 k, StructureBlockInfo 2.2 M, Rhino NativeJavaMethod 1.8 M / 129 MB. Reads as chunk data
  retained after the pregen: PFR-3 memory candidate; STRS-04's restart shows whether it frees.
- 2026-12-06 08:33: batch done (FAIL 1, LOOK 3). STRS-04: `save-all flush` saved 08:30:01; stop and restart clean,
  `Done (7.067s)`, new pid 1913617. Forced GC after the restart: live heap 2.30 GB (before the restart full GCs could
  not get under about 5.6 GB). `histo_after_restart.txt`: long[] 12.3 M -> 0.1 M, LongArrayList 16 M -> 25 k,
  LongArrayList[] 219 k -> 0, while loaded LevelChunks were only 6992 before. Reads as about 40 KB kept per generated
  chunk (219 k LongArrayList[] = about 3 per chunk of the 71451 generated) after the chunk unloads; freed only by a
  restart. It would also bias every ramp step (fresh ground each step), so PFR-7 applies. Repro started 08:34: JFR
  `leak` (profile, path-to-gc-roots) on pid 1913617, Chunky r600 at 12000 0 (about 5800 chunks), floor before 2.30 GB.
- 2026-12-06 08:45: repro with DH (pid 1913617, after the restart): r600 at 12000 0, 5929 chunks in 11:10; floor
  2.30 -> 2.70 GB (+400 MB). JFR `leak.jfr` OldObjectSample (`oldobj.txt`): 75 of 109 samples held by Distant
  Horizons `DhLightingEngine$StableLightPosStack.lightArrayCache` (DH 3.0.2-b runs on the server,
  `enableServerGeneration = true`, LOD database per dimension); 2 by Creative Worldgen `EarthFill.LOCAL`
  (StructureTemplate cache). Server stopped, logs to `perf/runs/r1206ps/wg_srv_logs/`. A/B: fresh B world without
  DH (`DROPJARS="DistantHorizons-*"`, pid 1990721, Done 75.3 s), same r600 at 12000 0, floor before and after.
- 2026-12-06 08:58: A/B without DH (pid 1990721): same r600, 5929 chunks in 6:44; floor 2.53 -> 2.64 GB (+105 MB),
  LongArrayList not in the top list. DH holds about 50 KB per generated chunk: new TODO `performance-and-server #33`
  (owner decision on DH's server config). Servers stopped; own scratch worlds deleted (6.8 GB), `qclean --old` 6.8 GB,
  free 29 GB. `PERF_DROPJARS` added to tools/perf/suite/server.py (globs removed from srv/mods, listed in the setup
  result); ramp selftest 20/20 PASS after it.
- 2026-12-06 09:01: step 2 started: `PERF_DROPJARS="DistantHorizons-*" perf_suite.py run stress st1` (DH dropped so
  #33 does not bias every ramp step on fresh ground; no verdict here covers DH).
- 2026-12-06 09:08: STRS-10@1 ok (4.6 ms mean, 87 entities, heap floor 2797 MB). Census failed: `pbot census STRS-10@1`
  stops at '@' ("Expected whitespace to end one argument"); fix in perf_suite.py (census tag `_x` for '@'), runner
  stopped by SIGTERM at 09:05 (mid STRS-10@2, discarded) and resumed (pid 2015671) with the same PERF_DROPJARS.
- 2026-12-06 09:40: STRS-10 ramp_stop at x16 (1024 mobs, 1596 entities): mean 65.7 ms, 1822 ticks over 50 ms; last
  good x8 (26.8 ms). Steps x2 to x16 CONTENDED (Gradle): rerun x8 and x16 under a QUIET hold at the end, then read the
  x16 JFR for Common's share against vanilla mob AI. STRS-11 x1 to x4: 3.7 to 6.1 ms. Watch script
  `tools/perf/suite/watch_results.py` (inline Monitor filter failed on quoting).
- 2026-12-06 10:05: STRS-11 ramp_stop at x32 (2048 corpses, the cap): two slices over 50 ms (window mean 44.8 ms),
  last good x16 (15.5 ms); CONTENDED. Heap floor rose every STRS-11 step, 2986 -> 3752 MB: watch whether it falls
  when the next ramp's site loads. QUIET rerun list: STRS-10@8, STRS-10@16, STRS-11@32.
- 2026-12-06 10:02: suite "heap floor" rose 2797 -> 4085 MB over 14 steps with chunks flat (4610); forced GC at the
  start of STRS-12@8 (settle, no window): live 3.31 GB. The floor metric tracks G1 headroom, not live data; real growth
  about 0.5 GB over 14 steps. Another forced reading at the run's end. STRS-12 x2 10.0 ms, x4 30.7 ms (512 items).
- 2026-12-06 10:15: STRS-12 ramp_stop at x16 (2048 items, the cap): mean 53.9 ms; last good x8 (23.1 ms); CONTENDED.
  Heap floor after the forced GC: 2342, 2421 MB (confirms headroom, not growth). QUIET rerun list adds STRS-12@16.
- 2026-12-06 10:35: STRS-13 TNT x2 to x16 (16 to 128 TNT): mean 3.1 to 4.2 ms, worst 113 ms; entities max 102 and
  the census shows only block drops (minecraft:item 21 to 70), no shrapnel, though shrapnel is on by default (24 per
  TNT -> about 3000 expected at x16). Scene unverified: either shrapnel does not fire from summoned TNT or it lives
  shorter than the sample; INCONCLUSIVE, needs a probe outside this run (hand-over).
- 2026-12-06 10:50: STRS-13 reached the cap (512 TNT, 5.4 ms), INCONCLUSIVE (no shrapnel seen). STRS-14 grills: census
  256 at x4 (5.1 ms). x8 (512 grills) ramp_stop on the heap rule (floor up every slice, 2510 -> 3146 MB) with the tick
  at 3.5 ms. The rule reads the suite's floor (min reading), which tracked G1 headroom earlier (10:02): rerun x8 with
  a forced GC before and after the window to separate retention from churn. Rerun list adds STRS-14@8 (heap check).
- 2026-12-06 10:45: environment fault (run default 1): STRS-15@4 sprinklers stopped on the heap rule at 3.3 ms, floor
  2850 -> 3656 MB, right after the 10:02 forced GC: the slice-floor rule flags G1 refilling its headroom as a leak and
  cuts cheap ramps short. Fix in perf_suite.py: ramp steps read the live heap after a forced GC (jcmd GC.run) just
  before the start marker and after the end marker; the heap rule uses that rise (512 MB) when both exist, else the old
  floor rule. Rule unit-checked (churn +100 MB no fault, +600 MB fault); ramp selftest 20/20. Runner stopped at 10:45
  (STRS-16@4 discarded) and resumed, pid 2256753. Rerun at the end: STRS-14@8 up and STRS-15 from x4 (stopped by the
  old rule).
- 2026-12-06 11:08: STRS-16 kegs and STRS-17 fermentation barrels reached the cap (2048 each, 3.6 and 6.9 ms; kegs
  empty, scan only). Live-heap rule working (STRS-16@4: 2235 -> 2231 MB). STRS-18@1 (fans blowing apples): SERVER CRASH
  11:07:59 in settle, ticking ItemEntity, NoClassDefFoundError creativeelements.gravity.LowGravity from
  LowGravityItemPhysicMixin (ItemPhysic updatePre -0.04 branch); evidence `perf/runs/r1206ps/evidence/strs18_crash/`.
  New TODO `performance-and-server #34`, sent to the build session (PFR-7), which confirmed it comes from the Compat ->
  Elements split and is fixing it. The rcon refusal during settle ended the runner instead of its server-death path;
  STRS-18 recorded by hand as a crash at x1 (state.json, results.jsonl) and the run resumed. Rerun STRS-18 after FIXED.
- 2026-12-06 11:20: build session found the real cause of STRS-18's crash: its Creative Elements install at 11:07:50
  overwrote the `mods/` jar in place, writing through the suite server's hard link while it ran (not module
  visibility, as first read). Fixed in tools/install_jar.py (temp file + rename), 29da74310; gotcha added. STRS-18
  rerun goes in the end pass on a fresh srv.
- 2026-12-06 11:45: STRS-19 Flesh mobs reached the cap (512, 478 present): 37.6 ms mean, 467 ticks over 50 ms, about
  0.07 to 0.09 ms per mob (twice STRS-10's animals); CONTENDED, QUIET rerun list adds STRS-19@32.
- 2026-12-06 13:10: main ramp pass st1 done 13:09. STRS-20 presses (2048, 3.8 ms, idle kinetics), STRS-21 bearing
  contraptions (1024 assembled, 19.9 ms), STRS-22 IE conveyors (2048 belts, 512 items, 14.1 ms; items present, motion
  unverified), STRS-23 furnace heaters (1024, 26.2 ms), STRS-24 pressure tubes (2048, 10.3 ms), STRS-25 heat pipes
  (2048, 4.4 ms): all to the cap, no fault. QUIET 25 asked and acknowledged by the build session; quiet rerun run
  `st1q` (--only STRS-10@8, -10@16, -11@32, -12@16, -19@32) started 13:10. Jar set differs from st1: ColdSweat-2.4.5
  now in mods/ (plan_cold_sweat phase 1) and Compat 12:59; one bot, so Cold Sweat's per-player tick is small, but
  st1q and st1 are not the same builds.
- 2026-12-06 13:46: quiet reruns st1q done (no step CONTENDED): STRS-10@8 20.1 ms; STRS-10@16 58.3 ms FAULT confirmed
  (1024 animals under Common effects); STRS-11@32 26.1 ms, cap PASS (the st1 fault was contention); STRS-12@16
  47.9 ms, 70 ticks over 50 ms, cap PASS with little margin; STRS-19@32 25.7 ms, cap PASS. DONE sent 13:45 (hold
  ran 13:11 to 13:45, extended once). st1r started 13:46: full ramps STRS-14, -15 (new heap rule), -18 (fresh srv
  after #34's fix).
- 2026-12-06 14:45: st1r done: STRS-14 cap 2048 (4.1 ms), STRS-15 cap 1024 (4.7 ms), STRS-18 cap 1024 (9.4 ms), live
  heap flat about 2.28 to 2.33 GB. STRS-10 x16 JFR (`perf/runs/r1206ps/evidence/strs10_x16.md`): Room for Two 55 %,
  new TODO `performance-and-server #35`. Perf session r1206ps closed, `perf/sessions/r1206ps/summary.md`; the strswg
  boot's JFR was lost (its scratch world was deleted for space before the report), the worldgen evidence is the
  histograms, `leak.jfr` and the A/B. All own JVMs down.

## 8. Final verdicts

| ID | Result | Evidence |
|---|---|---|
| SQ-STRS-01 | FAIL | Overworld r2000 not done in 90 min (1:40:08, 63001 chunks, mean 10.5 cps, contended: load 18 to 28); heap at 99.99 % with full GCs after it; no crash, no OOM |
| SQ-STRS-02 | PASS (rate confounded) | Nether r500 4225 chunks in 3:59, no crash or OOM; ran beside the Overworld's last ring |
| SQ-STRS-03 | PASS (rate confounded) | End r500 4225 chunks in 3:30, no crash or OOM; same overlap |
| SQ-STRS-04 | FAIL | save and restart fine (Done 7.1 s), but the heap floor before the restart was about 5.6 GB against 2.3 GB after it: memory kept per generated chunk (PFR-3 memory growth) |
| STRS-10 | FAIL (third-party) | fault x16, 1024 animals, 58.3 ms quiet (st1q); last good x8 20.1 ms; 55 % Room for Two's Entity mixin, 31 % item entities, Creative Common 7 % (`performance-and-server #35`) |
| STRS-11 | PASS | cap 2048 corpses, 26.1 ms quiet (st1 fault was contention) |
| STRS-12 | PASS (thin margin) | cap 2048 floating items, 47.9 ms quiet, 70 ticks over 50 ms |
| STRS-13 | INCONCLUSIVE | cap 512 TNT, 5.4 ms, but no shrapnel seen (scene unverified) |
| STRS-14 | PASS | cap 2048 grills, 4.1 ms (st1r; st1's stop was the old heap rule) |
| STRS-15 | PASS | cap 1024 sprinklers, 4.7 ms (st1r) |
| STRS-16 | PASS | cap 2048 kegs, 3.6 ms (empty kegs, scan only) |
| STRS-17 | PASS | cap 2048 fermentation barrels, 6.9 ms |
| STRS-18 | PASS | cap 1024 fans, 9.4 ms (st1r); st1's crash was an in-place install (`performance-and-server #34`, fixed) |
| STRS-19 | PASS | cap 512 Flesh mobs, 25.7 ms quiet |
| STRS-20 | PASS | cap 2048 presses, 3.8 ms (idle kinetics, nothing pressed) |
| STRS-21 | PASS | cap 1024 bearing contraptions (assembled), 19.9 ms |
| STRS-22 | PASS | cap 2048 IE belts with 512 items, 14.1 ms (item motion unverified) |
| STRS-23 | PASS | cap 1024 furnace heater sets, 26.2 ms |
| STRS-24 | PASS | cap 2048 pressure tubes, 10.3 ms |
| STRS-25 | PASS | cap 2048 heat pipes, 4.4 ms |
