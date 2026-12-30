<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-30 (r1230): open 1.4 testing

Runs [plan_1.4_open_testing.md](../plan_1.4_open_testing.md) (owner ruling T4). Batches: `tools/scratch_query/batches/r1230/`,
probe `tools/scratch_query/r1230_probe.js`. Results: `perf/runs/r1230/<set>_res/`. Targeted run, so no perf session.

## 1. Run notes

- Claimed as r1230. 17 GB free, `qclean.py --old` found nothing to remove. No jar waiting (`jarstamp.py pending`).
- Selection (step 1): [qopen.py](../../tools/scratch_query/qopen.py) lists the open tiers with every test id and its last verdict. 283 tiers
  (171 S, 112 C) had a recorded PASS and are ticked; 90 rows with every tier passed are Complete.
- Server A up (new superflat, 382 jars, 25 own jars pinned), no crash.
- `a_server.qb`, 21 new rows: 16 PASS at the first run, 5 batch faults fixed and rerun, all PASS.
  - BF-FIX SQ-RC-214: salting is a second recipe that names the century egg -> count 2, both named.
  - BF-FIX SQ-RC-219: the sugared cookie can takes 6 cookies, not 7.
  - BF-FIX SQ-PO-49: the pattern `dolphin|hero` also matched Bug Pheromones -> full potion names.
  - BF-FIX SQ-FO-100: the flavor's saturation is added on eating, not in the item's food values -> a bot eats both cookies; a pie slice and the
    placed Pancake block take no sugar by design -> sweet roll.
  - BF-FIX SQ-BP-09: probe fault (`getTag`).
- Older rows rerun on the same server: SQ-PS15-02 (first run ever, a forceload added), SQ-FO-30, SQ-WG30-C01 PASS; SQ-PTH-31 batch fault again.
- Console reads: `rusticdelight:fried_chicken` is the only fried chicken item (3 recipes); `minecraft:apple` is the only apple besides a hat.
- `structures/earthfill #20`: no new world booted; the new worlds of r1229 ran with `waterReach = 1` (469 fill lines, water cancels among them).

## 2. Verdicts, server

| ID | Result | Evidence |
|---|---|---|
| SQ-BP-09 | PASS | 6 checks passed |
| SQ-CD-51 | PASS | 4 checks passed |
| SQ-CMP-112 | PASS | 2 checks passed |
| SQ-CSW-251 | PASS | 11 checks passed |
| SQ-EF-68 | PASS | 5 checks passed |
| SQ-FBB-42 | PASS | 4 checks passed |
| SQ-FO-100 | PASS | 10 checks passed |
| SQ-FO-101 | PASS | 4 checks passed |
| SQ-FO-102 | PASS | 4 checks passed |
| SQ-PO-49 | PASS | 6 checks passed |
| SQ-RC-210 | PASS | 6 checks passed |
| SQ-RC-211 | PASS | 17 checks passed |
| SQ-RC-212 | PASS | 5 checks passed |
| SQ-RC-213 | PASS | 7 checks passed |
| SQ-RC-214 | PASS | 5 checks passed |
| SQ-RC-215 | PASS | 7 checks passed |
| SQ-RC-216 | PASS | 5 checks passed |
| SQ-RC-217 | PASS | 3 checks passed |
| SQ-RC-218 | PASS | 4 checks passed |
| SQ-RC-219 | PASS | 14 checks passed |
| SQ-RC-220 | PASS | 6 checks passed |
| SQ-FO-30 | PASS | 7 checks passed |
| SQ-PS15-02 | PASS | layer 1 over grass, water, ice from packed ice, snow gone, layer 4, dust 3 each; the dust dropped over air landed 3 blocks east (read at the ice step), over stone dropped |
| SQ-PTH-31 | BATCH-FAULT | reclassified from HARNESS: runner r1230 2026-12-30: one spider (barbed wire corridor) climbed under the ceiling this run; it crossed in 36 ticks in r1228b e2, and all the others crossed in 28 to 50 ticks here, open corridor 30; the 
| SQ-WG30-C01 | PASS | report: swamp outpost 100, flower house 100, armorer camp 60, fisher 15, witch wagon 200, cats 19, statues 26, bastille 34, camp 87; no Test overrides section |

Counts: PASS 24, BATCH-FAULT 1
