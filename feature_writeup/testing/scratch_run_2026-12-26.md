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
| r1226d | The 9 repaired rows | 7 PASS; SQ-VN-30 and SQ-MT-19 corrected once more |
| r1226e | SQ-VN-30, SQ-MT-19 | both PASS, 22:51 |
| r1226f | SQ-BS-22 with the current salt, SQ-FO-30 (200 cans) | SQ-BS-22 PASS, SQ-FO-30 FAIL, 22:59 |
| r1226g | 47 of the older rows near the changes, 8 boots | 37 PASS, 10 BATCH-FAULT (3c) |
| r1226h | The other 70 older rows and the 10 repaired ones, 12 boots, 2026-12-26 23:55 to 2026-12-27 00:59 | 73 PASS, 7 to repair (3d) |
| r1226i | Those 7 repaired | 7 PASS, 01:15 |
| r1226k | Client: 15 rows, then 3 settings starts, then 5 rows again (3e) | 18 rows PASS; the Kettle bar tooltip (CQ-RSP-02) once more (3e) |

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
| SQ-FO-24 | PASS | 12 empty, 4 crushed, 4 nothing of 20 cans; more nothing than the expected 1, so SQ-FO-30 takes 200 cans |
| SQ-FO-25 | PASS | both servings give regeneration and absorption |
| SQ-FO-26 | PASS | flavored popcorn: same hunger as plain, 2 more saturation, paid when eaten |
| SQ-BS-22 | BATCH-FAULT | an old copy of the row used `salt:salt`, which is no salt of the recipe since 2026-12-17; the current copy ran in r1226f |

## 3b. Rerun of the faulty rows (owner, 2026-12-26: "rerun the faulty test rows now")

| Row | Result | What was wrong, what it shows now |
|---|---|---|
| SQ-DRK-12 | PASS | the list counted 19 drinks without food values; all 201 drinks as listed |
| SQ-FO-27 | PASS | read before the time skip ended; oil 2 after 480 ticks, oil 1 after 960, bottled at oil 1 |
| SQ-VN-28 | PASS | replies read too early; logs pear 6 to 109, peach 5 to 100, apple 31 to 128 |
| SQ-VN-29, SQ-VN-31 | PASS | replies read too early |
| SQ-VN-30 | PASS | 13 kinds; durian left out, its leaves never drop saplings in Fruits Delight itself |
| SQ-MT-19 | PASS | now a comparison: elephants near their leader 56 of 96 with the mob mixins, 60 of 96 without |
| SQ-MT-20, SQ-MT-21 | PASS | `spawn-animals=false` had removed the animals |
| SQ-BS-22 | PASS | popcorn in both orders and bread come out salted through `salt:salting` |
| SQ-FO-30 (new) | FAIL | 200 cans: 131 empty, 48 crushed, 21 nothing; expected 140 / 50 / 10, at most 20 nothing |

SQ-FO-30: about 1 in 900 by chance, with the two earlier 20-can samples (6 nothing of 40) about 1 in 12,000. Checked and
ruled out: the config (0.7 / 0.25), the installed `CanServings.rollReturn` bytecode, a bad item id warning, and a mod that
replaces the result in the item finish event (none of the installed jars does). The nothing results are spread over bots and
time. 131 / 48 / 21 is what the right roll plus one more 5 percent loss would give. Cause not found, nothing changed.


## 3c. r1226g: older rows

No product fault. PASS: all 47 but these ten, whose repaired copies are in `batches/r1226/older.qb` and run in r1226h:

| Row | Why it failed |
|---|---|
| SQ-AL-21, SQ-CP-05 | can recipes that differ in one slot are one recipe now (merges/dishes #15) |
| SQ-CM-20 | field salad with flowers is part of the one field salad recipe |
| SQ-DRK-03 | sea pickle tea is one Kettle recipe on either juice (dish-merges #2) |
| SQ-DRK-11 | lemonade gives no hunger (S31) |
| SQ-RE-46, SQ-RSP-02 | one Kettle recipe for any milk; 86 Kettle recipes, was 95 |
| SQ-VTDA-11 | one kimchi recipe (S38) |
| SQ-RSP-18, SQ-RSP-22 | the row put both tea leaves in one slot; the Kettle wants one in each of two (also the cause of drinks #22) |

SQ-CN-09 opened 20 more cans: 10 empty, 9 crushed, 1 nothing (canning #28).
Owner, 2026-12-26: run the remaining older rows after these, then the rest of section 4 in order.

## 3d. r1226h and r1226i: the rest of the older rows

No product fault. All rows pass, seven of them only after a repair of the row (copies in `batches/r1226/older.qb`):

| Row | What was wrong with it |
|---|---|
| SQ-CDB-10 | one gnocchi recipe takes both potato doughs now |
| SQ-CP-05 | the salt, broth and vinegar versions of every vegetable can are one recipe, not only for cactus flesh |
| SQ-RSP-18 | the second tea leaf was written by NBT, which skips the Kettle's recipe check; a hopper brings it now |
| SQ-MG-57 | rock salt set by a feature stays the natural block (`seasoning #31`); the row counted the lick block |
| CSW-84 | an oven without fuel went out between lighting and reading |
| SQ-CORN-05 | wanted the old face slot; the Cob Pipe uses the Mouth slot |
| CSW-238 | read the surface height before the reply |

Two old ids, SQ-PRI-01b and SQ-GLD-01o, are in no rows file any more. The Kettle brews in every row, which closes the
suspicion in drinks #22.

## 3e. r1226k: client rows and the settings screen

15 client rows (01:18 to 01:28), three client starts on one server for the settings a player keeps (01:44 to 01:55), then
the rows that failed or were faulty, again on the fixed jars.

Two faults of this follow-up's own tooltip work, both fixed (Creative Brewing and Creative Atmosphere installed 01:37):

- Most drinks have no hunger now, and Quark writes no word on such food, so there was nothing to replace with
  "Intoxicating Drink". The line is now added when Quark's word is missing (CQ-AL-01, CQ-HH-107).
- Soul Sprout kept Cold Sweat's own "When Consumed" line under ours: both listeners ran at the last priority and Cold
  Sweat's came second. Ours is registered later now (CQ-CSW-251).

Test faults: CSW-75 and CQ-CSW-251 expected the 0 to 100 unit where the pack shows plus and minus; CQ-RSP-02 asked for a stack
of 3 water bottles, which the game refuses, so the hand was empty; the first two tries of the settings starts lost the changed key to
the launcher (it rewrites `options.txt`; `--option` and `--keep` are new) and met a copy saved by the try before.

## 4. To resume

1. The older rows are done (3c, 3d).
2. Client, run r1226k (`batches/r1226/client_run.sh rows`, then `settings`): `tools/scratch_query/batches/r1226/client.qb` and `client_older.qb`; settings1, settings2 and settings3 with `qrun.py pair`.
3. Rebuild and install Creative Delight (a comment changed since the installed jar).
4. `/dumpall`, `tools/food_diversity.py`, `tools/gen_sol_drink_blacklist.py`.
5. Performance, last and alone: plan `followup`; the "before" Compat jar (new jar without the four mob mixins) is
   `perf/runs/r1226/amb/creativecompat-1.1.0.jar`.
6. `check_all.py`, `check_all.py --docs`, row statuses, plan close-out.
