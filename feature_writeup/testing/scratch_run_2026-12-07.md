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

### 1.2 Verdicts
