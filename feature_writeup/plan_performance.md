<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Performance stress plan (2026-12-05)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record for stress and performance testing (owner marked
it urgent). Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_performance.md --open`. Open decisions:
[plan_performance_decisions.md](plan_performance_decisions.md). Earlier perf work and tools: [perf.md](perf.md),
`pack/server #32` (resource pack stress).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| PFR-1 | "dev instance and scratch testing, scratch isolation tests with performance pushed to extremes to find faults. then combinations of mods pushed to extremes" | Order: isolation per mod first, then combinations, then world generation stress | 2026-12-05 | scratchpad 2026-12-05 |
| PFR-2 | "generating worlds in dev instance to stress test certain loading/performance/generation" | World generation stress runs in the dev instance | 2026-12-05 | scratchpad 2026-12-05 |
| PFR-3 (D1) | what counts as a fault | A crash, a hang, average server tick over 50 ms for a minute, or memory that keeps growing; each run records tick time, memory and log errors | 2026-12-06 | AskUserQuestion 2026-12-06 |
| PFR-4 (D2) | which mods first | Pack jars first (Common, Compat, Delight, Brewing, Engineering, Flesh), then Create, Immersive Engineering, PneumaticCraft, worldgen mods | 2026-12-06 | AskUserQuestion 2026-12-06 |
| PFR-5 | how hard per mod | Ramp to fault: load doubles each step (machines, entities, contraptions, bots), each step held 2 min, until a PFR-3 fault or a cap; about 20 min per mod | 2026-12-06 | AskUserQuestion 2026-12-06 |
| PFR-6 | world generation stress | Headless server from the dev instance's mods and config; Chunky pregen radius 2000 in the Overworld, 500 in the Nether and End; records chunks per second, tick, memory | 2026-12-06 | AskUserQuestion 2026-12-06 |
| PFR-7 | a product fault found | Evidence plus a TODO row, run goes on; a fault that hides or confounds later faults goes to the build agent to fix | 2026-12-06 | AskUserQuestion 2026-12-06 |
| PFR-8 | sharing the scratch server | Runs alongside the build session ("Cold sweat plan decisions"); it messages this session to reserve the server, this session stops at a row boundary and releases RUNNER.md, then reclaims it when told | 2026-12-06 | AskUserQuestion 2026-12-06 |

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `performance-and-server #30` | agent | ramp plan built (perf suite plan `stress`) | run 2026-12-06: 14 PASS, 1 FAIL (third-party), 1 INCONCLUSIVE | `performance-and-server #35` (owner decision on Room for Two); STRS-13 shrapnel probe |
| 2 | `performance-and-server #31` | agent | no | not run | design (owner) |
| 3 | `performance-and-server #32` | agent | batch r1206ps/wg.qb | run 2026-12-06: 2 PASS, 2 FAIL | `performance-and-server #33` (owner decision on Distant Horizons' server config), then rerun STRS-01, -04 |

## Running changes

- 2026-12-05: plan made from the scratchpad's urgent performance note (owner request). Nothing built.
- 2026-12-06: D1 and D2 ruled (PFR-3, PFR-4); decisions doc empty and kept.
- 2026-12-06: rulings PFR-5 to PFR-8; tests STRS- in [perf_stress.md](perf_stress.md); worldgen run r1206ps found Distant
  Horizons' server generation keeping heap per generated chunk (`performance-and-server #33`); ramps started without it.
- 2026-12-06: per-mod ramps STRS-10 to -25 run (r1206ps, perf suite st1, st1q quiet, st1r): results in
  [scratch_run_2026-12-06b.md](testing/scratch_run_2026-12-06b.md) 8; findings `performance-and-server #34` (install
  wrote through a running server's jar, fixed by the build session) and `#35` (Room for Two in crowds).
