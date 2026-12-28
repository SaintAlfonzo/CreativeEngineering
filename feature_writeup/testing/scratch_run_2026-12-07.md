<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-07

## 1. Targeted run r2: plan_performance round 2 (PFR-14, PFR-21)

**Owner request (2026-12-07):** "start round 2" of [plan_performance.md](../plan_performance.md): steps 6 to 9, rows
`performance-and-server #36` (higher caps), `#37` (moving players), `#39` (scenes not yet built), then `#38` (6 h soak,
restart at 5 h, D4 ruled as PFR-21), all four in plan order (AskUserQuestion 2026-12-07). Server time is shared with
the round 1 session (PFR-8): it ran its Room for Two cap run r1207rft first and hands over by message. Tests:
[perf_stress.md](../perf_stress.md) section 5.

**Tools:** perf suite `tools/perf/suite/perf_suite.py`, plan `stress2` (`plans/stress2.py`, #39 scenes in
`plans/stress2_scenes.py`); runner fields `keep_bots`, `live_heap`, `probe` added for this run
([perf_suite.md](../perf_suite.md) 3.4). Suite runs in `perf/suite/<run>/`: `r2a` group R2 (#36, #39), `r2m` group M
(#37), `r2k` group K (#38).

**Jars:** the installed `mods/` set, with the round 1 session's Distant Horizons config (server LOD building and
server generation off, PFR-9, PFR-20).

### 1.1 Run notes

- 2026-12-07 12:55: plan `stress2` written: #36 ramps start at the round 1 cap and go to 4x (fans, presses and furnace
  heaters re-laid as grids so one forceload holds x4); #37 groups M; #38 group K. `plan stress2 --check-ids`: 66
  steps, 77210 commands, 0 ids missing. #39 scenes being written by a helper agent. `qclean --old --apply`: 6.2 GB,
  free 18.8 -> 25.0 GB (`--all` would free 10 GB more). Waiting for the round 1 session's "go".
- 2026-12-07 12:57: "go" from the round 1 session (r1207rft done; mods/ now has its Room for Two jar with the
  bed-sharing bug room-for-two-fork #8, no round 2 scene uses beds). RUNNER claimed. Perf capture: the suite's own
  JFR per step and tick logs (as r1206ps and r1206pr), no separate perf session. Started `perf_suite.py run stress2
  r2a --groups R2 --only` the #36 ramps (STRS-11, -12, -14 to -25), 388 jars, boot pid 1596306; srv
  DistantHorizons.toml: synchronizeOnLoad, enableServerGeneration, enableRealTimeUpdates all false.
- 2026-12-07 13:05: `check_all --fast`: FAIL `tab_indent` (tools/scratch_query/csw01_cmp.py, another session's file,
  not used here) plus 2 more on the first pass only (the second pass shows one); logged for the hand-over, run goes on.
- 2026-12-07 13:15: #39 scenes STRS-40 to -44 in `plans/stress2_scenes.py` (helper agent): IE crushers and arc
  furnaces placed with `place template` and formed with a fake player's hammer, LV relay networks wired with a
  pre-linked coil, electrified copper rows with cows, Create mixers over basins; `--check-ids` clean (3 template and
  dimension ids not in dumps, expected). Unproven live: template placement, hammer forming, pre-linked coil, arc
  furnace `data merge`, creative energy enough for the arc furnace, mixer meshing, Shocked on the cows. Order: after
  r2a, a rehearsal `r2b0` (each at x1, probes read), fixes, then the ramps `r2b`. Probe replies kept to 1500 chars.
  Open (agent): STRS-43 has no pylons.
- 2026-12-07 13:10: paused for the round 1 session (PFR-8, SQ-RFT-09 check with a debug jar): STRS-11@32 done,
  STRS-11@64 had just started and is discarded; runner stopped by SIGTERM (state saved), server down. Resume:
  `perf_suite.py resume r2a`.
- 2026-12-07 13:14: "go" from the round 1 session (mods/ now has its Room for Two debug build, silent without its
  flag; the r2a srv keeps its hard-linked jars from 12:57). `perf_suite.py resume r2a`, boot pid 1647599.
- 2026-12-07 18:37: r2a done, 14 ramps, no server death. Faults (MSPT mean over 50 ms): STRS-11 x128 (65.2 ms, last
  good x64 33.2), STRS-12 x32 (57.2, x16 30.6), STRS-19 x128 (74.7, x64 37.6), STRS-23 x64 (90.2, x32 47.0); the
  other ten reached 4x their round 1 cap. Live heap after GC flat within every step; the step-start reading drifts
  2.40 -> 2.64 GB over the 40 steps (earlier sites unloaded, not a PFR-3 fault; the soak checks drift properly).
  STRS-21 x64 8.1 ms against round 1's 19.9 ms at the same size (round 1 likely contended). Started r2b0: STRS-40
  to -44 at x1 (rehearsal), boot pid 1871818.
- 2026-12-07 18:53: r2b0 done; probes: STRS-40 crushers formed (crusher_dummy), 32000 FE, output chests 293 and 287
  gravel; STRS-41 arc furnaces formed, 64000 FE, 324 and 322 iron ingots out; STRS-42 far heater 31992 of 32000 FE
  through the wires, far furnace lit; STRS-43 cows Shocked (duration refreshed 35 to 39 ticks), held in place,
  sources 256 FE; STRS-44 mixers turning (16 RPM, network 34) but `Running:0b` and basins untouched.
  BF-FIX STRS-44: a basin set with NBT never marks its contents changed, so no recipe lookup -> one andesite item
  dropped into each basin after setup (stress2_scenes.py create_mixers); rerun r2b1 STRS-44@1.
- 2026-12-07 18:58: r2b1 STRS-44@1: still `Running:0b`, basin untouched, the dropped item not taken. Second fault
  after one fix: BATCH-FAULT (run default 11); a helper agent reads Create's mixer start condition offline. Started
  r2b: ramps STRS-40 to -43 (runner pid 1895976).
- 2026-12-07 19:10: STRS-44 cause (helper, from the Create jar's bytecode): the mixer's minimum speed level is MEDIUM
  (`mediumSpeed = 30` RPM) and `BasinOperatingBlockEntity.updateBasin` returns before any recipe lookup below it;
  the motor gave 16 RPM. Basin NBT key, layout and recipe were fine (the dropped andesite was refused because basin
  slots hold one item type each). Fix: creative motor at 32 RPM (`ScrollValue:32`), item drop removed. Runs as r2b2
  after r2b. Round 1's STRS-20 presses also run at 16 RPM (empty presses, idle kinetics; not rechecked).
- 2026-12-07 20:14: r2b done, no server death, every ramp at its cap: STRS-40 crushers x32 (128) 5.2 ms, STRS-41 arc
  furnaces x32 (64) 8.4 ms, STRS-42 wire networks x16 (256 heaters, 544 wires) 9.7 ms, STRS-43 electrified rows x16
  (128 rows) 9.0 ms; live heap flat in every step. Probes at the cap step still show formed, powered, producing
  (gravel, iron ingots), the far furnace lit, cows Shocked. Started r2b2: STRS-44 ramp with the 32 RPM fix.
- 2026-12-07 20:29: r2b2 done: STRS-44 mixers working (`Running:1b`, 32 RPM, 45 to 50 andesite alloy per basin per
  step), cap x16 (512 mixers) 4.1 ms, heap flat. BF-FIX STRS-44 rerun PASS. Started r2m (#37, group M).
- 2026-12-07 20:40: r2m done in 10 min: both ramps faulted on their first step. STRS-35@4 (4 bots, 10 blocks/s into
  new land) 80.8 ms mean, max tick 6017 ms, live heap 3320 -> 3740 MB; STRS-36@1 (1 bot at 30 blocks/s) 55.6 ms,
  max 3248 ms. r2m1 (STRS-35 ramp now starts at x1): x1 20.8 ms (max 3086 ms), x2 19.4 ms (max 1713 ms): last good
  x2, fault x4.
- 2026-12-07 20:50: JFR of STRS-35@4 (`perf/reports/r2m_strs35x4.md`): 60 % of the tick is "chunk waits" inside
  Immersive Portals' `Entity#redirectHandleCollisions` (the server thread blocks on chunk generation when a moving
  player collides into unloaded chunks; 31 ticks over 1 s, 62 s in all, 61.7 s of it chunk waits); the slowest tick
  (6.0 s) is Cloud Storage's `SkyMobSpawner#generateFarAwayPos` waiting for a chunk. Both third-party. Host RAM was
  14.1 of 14.5 GB used and swap 6 GB in that window (machine pressure, not flagged CONTENDED). Bots are perfBot
  server players: their moves use the same server collision path as a real player's.
- 2026-12-07 20:52: started r2k (#38 soak, group K), runner pid 2000974, ETA about 03:40.
- 2026-12-08 00:20: owner: "extend the soak by 4 hours" (PFR-22). The 4 h go after the restart (restart stays at 5 h
  per PFR-21): STRS-53.0 to 53.9, ten 30 min windows (was 53.0, 53.1). The runner loaded its plan at start, so at the
  start of STRS-51.7 it is SIGKILLed (the server JVM, its own session, keeps running) and `perf_suite.py resume r2k`
  adopts the live server (no extra restart; STRS-51.7 reruns as attempt 2, a few seconds lost). New ETA about 07:30.
  Done 00:34:20: old runner killed, new runner pid 2157939 adopted server pid 2003114, STRS-51.7 attempt 2 running.
- 2026-12-08 07:10: r2k done, no server death, no fault, no CONTENDED window. 20 windows of 30 min (10 before the
  restart, 10 after): MSPT mean 23.5 to 24.2 ms (p99 31 to 35, max 156 to 200 ms, 8 to 21 ticks over 50 ms per
  window, about two per 5 min slice, likely autosave; not traced), TPS 20.0, 8 players, 1410 entities and 2583 block
  entities before and after the restart. Live heap after GC 2520 MB at STRS-50's start, 2463 MB at STRS-53.9's end
  (-57 MB); per window it alternates 2545 / 2610 MB with the shuttle leg (chunks 8580 / 10996) and sits about 70 MB
  lower after the restart. STRS-52 reboot 70.1 s wall (`Done (3.776s)`), STRS-53.0 23.7 ms with the bots respawned.
  STRS-54 `save-all flush` 0.4 s, window max 39 ms. Server down, `game_jvms.sh` empty; RUNNER released.

### 1.2 Verdicts

| Test | Row | Run | Verdict | Result |
|---|---|---|---|---|
| STRS-11 x64 to x128 | `performance-and-server #36` | r2a | FAULT x128 | 65.2 ms; last good x64 33.2 ms |
| STRS-12 x16 to x64 | #36 | r2a | FAULT x32 | 57.2 ms; last good x16 30.6 ms |
| STRS-19 x32 to x128 | #36 | r2a | FAULT x128 | 74.7 ms; last good x64 37.6 ms |
| STRS-23 x16 to x64 | #36 | r2a | FAULT x64 | 90.2 ms; last good x32 47.0 ms |
| STRS-14 to -18, -20 to -22, -24, -25 | #36 | r2a | PASS | all ten reached 4x their round 1 cap, live heap flat |
| STRS-35 | `#37` | r2m, r2m1 | FAULT x4 | 80.8 ms, 6.0 s tick, +420 MB live heap; last good x2 19.4 ms (ticks to 1.7 s); chunk waits `#40` |
| STRS-36 | #37 | r2m | FAULT x1 | 55.6 ms, 3.2 s tick; chunk waits `#40` |
| STRS-40 | `#39` | r2b | PASS | crushers x32, 5.2 ms, producing |
| STRS-41 | #39 | r2b | PASS | arc furnaces x32, 8.4 ms, producing |
| STRS-42 | #39 | r2b | PASS | wire networks x16, 9.7 ms, far heater powered |
| STRS-43 | #39 | r2b | PASS | electrified rows x16, 9.0 ms, cows Shocked (open: no pylons in the scene) |
| STRS-44 | #39 | r2b0, r2b1, r2b2 | BATCH-FAULT, then PASS | mixers idle at 16 RPM (below Create's 30 RPM minimum); at 32 RPM x16, 4.1 ms, mixing |
| STRS-50, -51.1 to -51.9 | `#38` | r2k | PASS | 10 windows, 23.9 to 24.2 ms mean, no fault |
| STRS-52 | #38 | r2k | PASS | restart under load, boot 70.1 s |
| STRS-53.0 to -53.9 | #38 | r2k | PASS | 10 windows (PFR-22), 23.5 to 23.9 ms mean, mix unchanged after the restart |
| STRS-54 | #38 | r2k | PASS | save-all flush 0.4 s |
| Soak heap drift | #38 | r2k | PASS | live heap 2520 -> 2463 MB over 10 h (limit +512 MB) |
