<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-26 (r1226): the 1.4.0 setup follow-up

Rows of [plan_1.4.0_setup.md](../plan_1.4.0_setup.md), rulings S27 to S49 (owner, 2026-12-26: throwaway servers and
clients, one game at a time, unattended, faults fixed in the run). New rows: `tools/scratch_query/batches/r1226/`. Distant
Horizons is off except where a row needs it.

## 1. Runs

| Run | What | Result |
|---|---|---|
| r1226 | First boot, stopped early | three merged recipes did not load (cutting board and crusher take no list of items); fixed, row SQ-RC-23 checks it |
| r1226b | 30 rows, server, 5 boots | see 3: no pack fault left, 8 faulty test rows repaired, 4 looks to read |
| r1226c | Repaired rows and 117 older rows near the changes, 16 boots | stopped at the owner's pause 2026-12-26 22:16 after 1 row; estimate 275 min, trim before the restart |

## 2. Run notes

- Jars: Creative Common, Delight, Brewing, Atmosphere, Compat and Spice of Life: Apple Pie built and installed 2026-12-26 21:35
  (`e674aa9c4`), all 66 code checks passed.
- Disk: 8.3 GB free at the start. No old run folder could go (all are named in docs). The closed session r1224 got its
  per boot reports and the raw recordings of the reported boots went (5.7 GB, list in `perf/cleanup/`).
- 22:15 r1226b done. 22:16 owner: pause at the end of the first run. r1226c had just booted and was stopped.

## 3. r1226b verdicts

PASS: FO-28, FO-31, SQ-FO-20 to -23, SQ-FO-28, SQ-FO-29, SQ-RC-20 to -23, SQ-RSP-23, SQ-VN-27, CSW-41, CSW-42, CSW-228.

| Row | Result | What |
|---|---|---|
| SQ-FO-24, SQ-FO-25, SQ-FO-26, SQ-BS-22 | LOOK | checks pass, a log look is open each |
| SQ-FO-27 | BATCH-FAULT | read before the time skip ended; the oil did boil down (level 2 after 456 ticks) |
| SQ-DRK-12 | BATCH-FAULT | 182 of 201 drinks as listed; the other 19 have no food values, which fills nothing either |
| SQ-MT-19, SQ-MT-20, SQ-MT-21 | BATCH-FAULT | `spawn-animals=false` removes the animals |
| SQ-VN-28 to SQ-VN-31 | BATCH-FAULT | replies read too early; SQ-VN-28's numbers are good (pear 7 -> 108 logs, peach 5 -> 105, apple 60 -> 159, no leaf losing its log) |

## 4. To resume

1. Rerun the repaired rows: `perf/runs/r1226c/ids.txt` (first 9 lines), then a trimmed set of the older rows in it.
2. Client: `tools/scratch_query/batches/r1226/client.qb`; settings1, settings2 and settings3 with `qrun.py pair`.
3. Rebuild and install Creative Delight (a comment changed since the installed jar).
4. `/dumpall`, `tools/food_diversity.py`, `tools/gen_sol_drink_blacklist.py`.
5. Performance, last and alone: plan `followup`; the "before" Compat jar (new jar without the four mob mixins) is
   `perf/runs/r1226/amb/creativecompat-1.1.0.jar`.
6. `check_all.py`, `check_all.py --docs`, row statuses, plan close-out.
