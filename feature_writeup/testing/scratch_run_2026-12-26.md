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
| r1226k | Client: 15 rows, then 3 settings starts, then 5 rows again (3e) | all 19 rows PASS (3e) |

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

Three faults of this follow-up's own tooltip work, all fixed (Creative Brewing and Creative Atmosphere installed 01:37):

- Most drinks have no hunger now, and Quark writes no word on such food, so there was nothing to replace with
  "Intoxicating Drink". The line is now added when Quark's word is missing (CQ-AL-01, CQ-HH-107).
- Soul Sprout kept Cold Sweat's own "When Consumed" line under ours: both listeners ran at the last priority and Cold
  Sweat's came second. Ours is registered later now (CQ-CSW-251).

- The pack's own settings file for Creative Atmosphere was missing, so the old `creativeelements-client.toml` was carried over with the plus and
  minus scale: food showed "up to +15" instead of "up to 65". `config/creativeatmosphere-client.toml` added (04:33) and CQ-CSW-251,
  CSW-75 and CSW-42b run again on it.

Test faults: CQ-RSP-02 asked for a stack
of 3 water bottles, which the game refuses, so the hand was empty; the first two tries of the settings starts lost the changed key to
the launcher (it rewrites `options.txt`; `--option` and `--keep` are new) and met a copy saved by the try before.

The dump of 2026-12-27 (r1226dump, baseline `pack-2026-12-27`) gave the diversity table of ruling S31 (46 new foods, 249 changed) and
the food diary drink list; Creative Delight installed 02:33, CQ-RPI-128 PASS. Left for a look by hand: the tooltip of the Kettle's tank bar
(RSP-09), which the harness does not trigger.

## 3f. Performance: plan `followup` (runs fu1, fu1old, fu1new; 2026-12-27 02:36 to 04:30)

53 scenarios in three boots, all at 20 ticks per second except the hoe harvest (18.6). Every number:
[perf_followup_results.csv](../audits/2026-12-24/perf_followup_results.csv). An idle scene takes 11.2 to 11.5 ms. A short trial first showed
every scripted action count at 0 (a script fault in the probe, fixed); the suite now logs `PROBE WARNING` when an action did not run.

**Alex's Mobs changes, old jar against new jar** (the same Creative Compat with and without the four mob mixins; empty pens 11.48 ms):

| Mobs | Old mean | New mean | Old p95 | New p95 |
|---|---|---|---|---|
| 20 elephants, half behind a wall | 22.95 | 14.28 | 32.66 | 27.94 |
| 20 gorillas, half behind a wall | 13.65 | 11.83 | 15.75 | 13.64 |
| 20 grizzly bears | 12.50 | 11.92 | 22.13 | 13.48 |
| 40 sugar gliders | 12.17 | 12.18 | 13.01 | 12.92 |
| 40 leafcutter ants | 12.48 | 12.50 | 13.53 | 13.74 |
| giant squid and cachalot whales | 12.23 | 12.47 | 13.88 | 13.98 |
| pupfish pool search | 10.98 | 10.79 | 27.03 | 23.37 |

Elephants cost about a quarter of what they did, gorillas a sixth, and the grizzly spikes are gone. Gliders, ants, squid and the pupfish search show
no clear difference (the squid change was already in the old jar).

**What costs something:**

- Loot on the ground: about 2,000 stacks after a 64 x 64 harvest cost 40 ms per tick with nobody doing anything. Item tick samples:
  stuck-in-entity check 31%, stuck-in-block check 18%, movement 21%, water and lava checks with ItemPhysic's hooks (ours
  included) 22%, rest 8%. TODO `performance-and-server #61`.
- Opening the cooking table over 1,000 foods in counters: 76 ms, at most 164 ms, each time.
- 10 void worms: +6.7 ms (293 parts). Bone serpents: +2.6 ms. The other never measured Alex's Mobs: under 1.2 ms for ten.
- A raid on a village of 40: +7.8 ms. A dimension change: 43 ms on average, 111 ms at most.
- Cheap: 4,096 crops, soils and compost, season changes, a village at work, weathering blocks, Lootr chests, ore excavation.

**Not measured:** the iron farm (no golem ever came with the village's own villagers), Ore Excavation's packets to a client, Minecraft Comes Alive's own
buildings, fruit trees and vines among the crops.

## 4. Open after this run

- `canning #28` closed: the measured 65 / 24 / 10 is what the owner wants (2026-12-27); SQ-FO-30 now expects it.
- The Kettle's tank bar tooltip by hand (RSP-09).

Added 2026-12-27 14:20, after the perf runs ip1, ip2 ([plan_item_piles.md](../plan_item_piles.md)) and pt3, pt4
([perf_suite.md](../perf_suite.md) 5.1). Testing stopped here (owner); nothing is running or queued.

- Never tested, server: SQ-FO-27 and SQ-FO-28 (whale oil cauldron, now in Creative Delight). Loot piles: section 5.
- Never tested, client: CQ-FO-80 (whale oil looks), CQ-FF-06 (drinks tooltip), the new Pork Stew name (`dishes/meals #66`).
- Looks and play by hand: CQ-BUG-07 (Flint and Terrasteel portal, `gameplay/tnt-and-portal #38`), RSP-09, normal play of
  `alcohol/vineryport #28` and `merges/dishes #15`.
- Perf runs that need setup first: STRS-13 shrapnel, SQ-IWF-05, SQ-MCL-06, armored mobs (`pack/server #34`), Distant Horizons 3.4.1
  (`performance-and-server #49`); no working scene yet for the iron farm, Ore Excavation packets, Minecraft Comes Alive's own
  buildings, fruit trees and vines.

## 5. Loot pile behavior (runs r1227lp and r1227lp2, 2026-12-27 15:07 to 15:13)

Batch `tools/scratch_query/batches/r1227/lootpiles.qb`, probe `tools/scratch_query/lootpiles_probe.js`: 13 scenes in eight switch
states, each item's reaction timed to the tick. Pass = the same outcome as with all switches off, at most 4 ticks later. 88 of 91
comparisons pass. Longest reaction in ticks:

| Test | Scene | Switches off | Defaults | Result |
|---|---|---|---|---|
| IP-66 | block placed on 8 items: free of the block | 3 | 4 | PASS |
| IP-67 | on a boat, on a closed shulker | on top | on top | PASS |
| IP-67 | boat put on a lying item: starts to move | 1 | 4 | PASS |
| IP-67 | boat at 18 blocks a second over a lying item | moved aside | stays, the boat passes over it | FAIL with `restingChecks` on (one item, the same in all three states with it); accepted (owner, 2026-12-27) |
| IP-68 | lava reaches bread / glass bottle: gone | 1 / 0 | 4 / 3 | PASS |
| IP-68 | netherite ingot in lava | stays | stays | PASS |
| IP-68 | fire under bread: gone | 16 | 16 | PASS |
| IP-69 | stick / cobblestone in a pool | floats / sinks | floats / sinks | PASS |
| IP-69 | water reaches stick / cobblestone: carried off | 0 / 0 | 2 / 3 | PASS |
| IP-70 | keys changed in the file of the running server | - | taken up, no error | PASS |

r1227lp ran IP-70 only; its IP-66 stopped on a fault in the probe (a method call), fixed for r1227lp2.
