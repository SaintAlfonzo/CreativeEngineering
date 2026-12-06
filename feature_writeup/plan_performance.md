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

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `performance-and-server #30` | agent | no | not run | none |
| 2 | `performance-and-server #31` | agent | no | not run | step 1 |
| 3 | `performance-and-server #32` | agent | no | not run | none |

## Running changes

- 2026-12-05: plan made from the scratchpad's urgent performance note (owner request). Nothing built.
- 2026-12-06: D1 and D2 ruled (PFR-3, PFR-4); decisions doc empty and kept.
