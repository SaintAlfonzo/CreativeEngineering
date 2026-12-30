<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-29 (r1229): 1.4.0 leftovers

Step 8 of [plan_1.4.0_leftovers.md](../plan_1.4.0_leftovers.md), authorized by the owner; product bugs are fixed and rerun. Batches and boot order:
[r1229](../../tools/scratch_query/batches/r1229/README.md) and [r1229_tips](../../tools/scratch_query/batches/r1229_tips/a_live.qb). Results:
`perf/runs/r1229/<boot>_res/`. Targeted run, so no perf session.

## 1. Run notes

- 2026-12-29 22:32 claimed; `jarstamp.py pending`: 0; Create: Gravity is in neither `mods/` nor `server_mods/`; 20G free.
- 22:33 A1 up (new superflat, 382 jars), boot 8 s after load, no crash.
- Boot log: no error from our mods or scripts. 135 loot tables of Steam 'n' Rails tracks do not parse (Twilight Forest woods); the last finished run logged the same.
- BF-FIX EDL-33: the probe counted dragons with `getDragons()`, which leaves out a dying one, so "dead" came 10 s before the egg
  -> it counts entities; the row needs a fresh End, so it runs again on the next new superflat.
- **Product bug, fixed:** VOID-02, the air came back at the top after a fall out of the Overworld. Forgiving Void keeps its mark through Balm, under
  `PlayerPersisted` / `BalmData`; `VoidAir` read the top level. Lookup corrected, `test_void_air.sh` checks both keys in Balm's jar.
- BF-FIX VOID-02: Forgiving Void had already sent the bot up when the first reading came -> the readings start at the drop.
- BF-FIX VOID-03, VOID-04: hits were 1.8 and 3.8 instead of 2 and 4. The End is chilly to cold, and cold takes 5 or 10 % off all damage (temperature trade-off CS-33),
  drowning included -> both values count.
- New: `tools/crop_spawn_census.py` and row CR-132 (`wild-crops #27`), an "Inside" column in `crops_by_biome.md`.
- 22:49 A1 done: 6 PASS, VOID-01 judged PASS, VOID-02 product bug (fixed, rerun), three batch faults. b_server follows on the same server.
- BF-FIX RD-49: the share counts per roll and an ancient city chest rolls about 7 times -> 230 to 430 of 5000, a third of the old rate. BF-FIX PO-46: the tank pattern did not allow the potion's tag; the mixer gives 1000 mB Magnet.
- **Product bug, fixed:** EF-66, the Experience effect never gave more points: Clumps takes over the orb pickup at its head, so Vinery's hook did not run (the wine had the same
  fault). Now hooked into Clumps' own value event (`ClumpsCompat`); without Clumps the old hook stays.
- BF-FIX CP-13, CP-35: the bots were full, and cans that are not always edible refuse then -> hunger 10 first.
- **Product bug, fixed:** LB-29, a can with servings left vanished from a lunchbox after the first bite when it was the last of its slot (Raspberry Pie's box drops a result that is
  food). It stays in its slot now (`LunchboxOrderMixin.keepOpened`).
- BF-FIX JW-37: the leaves were placed unripe -> age 3. JW-33: a map without markers also uses a level of water. JW-34: a Milk Bottle does not pour back into a milk cauldron.
- Our End gravity replaces Create: Gravity one to one: nine object types fall at 0.500 of the Overworld pull (ATM-84), the pull at the main island is unchanged (ATM-83).
- BF-FIX ATM-85: husks freeze in the End, so cold takes 60 % off their fall damage: 0.4 and 1.6 stand for 1 and 4.
- BF-FIX LTP-23: ancient debris drops `raw_debris`, which the pattern left out; redstone's Fortune III is only 1.33 times -> limit 1.15. All ten ores multiply.
- LTP-25: pigs refuse golden carrots, so tip OT-015 is false; the row now expects that. The text waits for the owner's tip notes (`tooltips #45`), with seven other false tips of
  `tip_tests.csv`.
- **Product bug, fixed:** LTP-26, a sinister carrot (and any item, name tags too) did nothing on a zombie horse: Survivality's rideable zombie horses take the click first. The item
  goes first now (`ZombieHorseItems` in Creative Compat).
- Setup fault LTP-29: the server ran with `spawn-npcs=false` (settings of `a_mixins`), which removes villagers at once -> boots with tips rows take `spawn-npcs=true`.
- LTP-32 failed through the runner's own probe batch, whose end released all loaded chunks: never run a second `qrun.py` on a server while a batch runs.
- BF-FIX LTP-33: jelly sticks to the ground like slime -> two blocks higher; the sparking flint block is Supplementaries', not Architects Palette's. BF-FIX LTP-35: the bot stood
  12 blocks from the cows, wheat draws them from 10.
- 23:16 paused for the update pipeline session (`releases #15`), on the owner's word to that session. Server A is down; LTP-36 to LTP-59 have not run.
