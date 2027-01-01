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
| B3 | the four rows left of B2 | server, Creative Compat of 04:16 with the corrected corner mixin, villagers on | LTP-51, POT-21, HUL-01, SQ-CN-13 |
| K1 | `k_ui.qb` (section 1) `k_build.qb` `k_food.qb` | client, full pack, capture world | all rows of the three files |

## 2. Verdicts

| ID | Result | Evidence |
|---|---|---|
| AE-37 | PASS | full Faraday set: 0 damage from 15 electric hits, 3.12 from a cactus; three pieces: 3.6 to 8.64 from every electric hit |
| MS-42 | PASS | bush tick scheduled at midnight, not at noon; 256 bushes +0.32 ms per tick over 256 poppies (limit 1 ms) |
| HUL-02 | PASS | 46 conversions one for one, 4 block recipes left (aluminum, capitalism), no metal comes back from a hull |
| HUL-01 | PASS | B3: no room at the 33 points inside hulls and boilers, corners included, room at the 35 outside; 8 structure blocks; torch stays |
| POT-21 | PASS | B3: three flowers by place, taken place refuses, one back by hand, rose bush on top, all drops |
| SQ-CN-13 | PASS | B3: sounds per bite 0 1 0 0 1 (apple, full can, same can, open can, new can) |
| LTP-51 | PASS | B3: both zombies reached their villager |
| LTP-48, LTP-78, GR-55, FGD-44 | PASS | B2, every check matched |
| PLU-11, PLU-12, PB-26 | PASS | B2, offline checks; no real key, no network |

## 3. Run notes

- 2027-01-01 03:25: `perf/` cleaned (`perf/cleanup/2027-01-01_0322_all.csv`), 14 GB free. RUNNER.md claimed by this session.
- 2027-01-01 03:26 to 03:31: boot B1 (Done after 99 s), AE-37 and MS-42 PASS at the first run, server stopped and removed.
- 2027-01-01 04:06 to 04:15: boot B2, 8 of 12 PASS. HUL-01 FAIL, product fault: `WideBlockEdgeCollisionMixin` named `m_186411_` (the chunk
  lookup) instead of `computeNext`, so sloped corners had no collision and nothing said so; fixed (1afc0a309), Compat installed again.
- BF-FIX POT-21: the log prints NBT quotes escaped -> regex. BF-FIX SQ-CN-13: the probe's line is logged twice and `count` reads the whole
  row -> sounds per bite counted from the log (0 1 0 0 1 in B2 already). BF-FIX LTP-51: only the first file's server properties apply, and
  `spawn-npcs=false` discards villagers, so the zombies had no target -> `s_ui` comes first.
- 2027-01-01 04:16 to 04:21: boot B3, 4 of 4 PASS. No server row is left open. K1 started 04:21.
