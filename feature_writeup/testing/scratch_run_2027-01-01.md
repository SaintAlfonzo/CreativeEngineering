<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2027-01-01 (r0101): 1.4.0 unattended run

Runs steps 4 to 6 of [plan_1.4.0_run.md](../plan_1.4.0_run.md). Batches: `tools/scratch_query/batches/r0101/`. Results: `perf/runs/r0101/<boot>_res/`.
Owner request 2027-01-01 (rulings U1 to U7 in the plan): throwaway servers and clients without asking, unattended. No perf session: short targeted
boots.

## 1. Boots

| Boot | Files | What it is | Rows |
|---|---|---|---|
| B1 | `s_build.qb` | server, new superflat, installed jars only (`NOSWAP=1`), while the code writer still builds | AE-37, MS-42 |
| B2 | `s_build.qb` `s_food.qb` `s_ui.qb` | server, new superflat, installed jars of 04:05 | POT-21, HUL-01, HUL-02, SQ-CN-13, LTP-48, LTP-51, LTP-78, GR-55, FGD-44, PLU-11, PLU-12, PB-26 |

## 2. Verdicts

| ID | Result | Evidence |
|---|---|---|
| AE-37 | PASS | full Faraday set: 0 damage from 15 electric hits, 3.12 from a cactus; three pieces: 3.6 to 8.64 from every electric hit |
| MS-42 | PASS | bush tick scheduled at midnight, not at noon; 256 bushes +0.32 ms per tick over 256 poppies (limit 1 ms) |

## 3. Run notes

- 2027-01-01 03:25: `perf/` cleaned (`perf/cleanup/2027-01-01_0322_all.csv`), 14 GB free. RUNNER.md claimed by this session.
- 2027-01-01 03:26 to 03:31: boot B1 (Done after 99 s), AE-37 and MS-42 PASS at the first run, server stopped and removed.
