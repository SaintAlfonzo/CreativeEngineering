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

## 3. Client and pair run (steps 4 and 5)

### 3.1 Run notes

- One client on a flat world for `r1230/k_client.qb` (14 rows) and the older single-player rows, then an own server with an own client
  for the older pair rows and `r1230/p_pair.qb` (former draft rows made runnable and CQ-RC-221). Three client launches, four pair runs, no crash. No game
  process left up.
- BF-FIX BP-10: the first PASS was hollow (no lunchbox screen had opened) -> sneak and use, and the slots are read; PASS.
- BF-FIX JO-26: `%oak` finds nothing in JEI, so the first PASS proved little -> plain `oak` and `@minecraft concrete`, order compared by
  `jo26_replies.py`; PASS. The milk check of JO-25 is its own row now, JO-27.
- BF-FIX CQ-CSW-25: the player fell from the platform of the row before -> stands on the ground first.
- BF-FIX CQ-BP-02: smithing slot numbers, and a wait for the chunks.
- BF-FIX CQ-VTD-06: stale (Nut Dough is back since 1.4.0, Kimchi has a canned form).
- BF-FIX CQ-WL-08, CQ-WL-10, SRM-24: look height; the "Save your settings on this server?" screen stayed open and blocked walking and WTHIT; a
  dead player never moved; SRM-24 rejects `moved wrongly` only, since its own teleports write `moved too quickly`.
- BF-FIX CQ-EN-26, CQ-RPI-93: a regex; a baseline health read.
- CQ-FF-04 faulted twice: BATCH-FAULT, rewritten for the next run.
- Read on the way, not findings: one Fleet-Footed fall cost 1.0 health in the third pair run and none in the fourth (12 and 20 blocks);
  snow melts in the spring plains during SRM-24.
- Not proven by the PASS rows: enchanted books by level (`jei-ordering #15`), the fried egg cooking times, and an old Nut Butter
  bottle in a chest (chest swaps are covered by MG-69).

### 3.2 Findings

| Test | TODO row | Finding |
|---|---|---|
| JO-27 | `jei-ordering #18` | The Milk fluid is missing from JEI: Neapolitan's JEI plugin removes it after the pack adds it |
| HTD-51 | `hostile-delight #10` | Hostile Delight foods show no effect line. Only Farmer's Delight's own food classes draw one; a vanilla Golden Apple shows none either |
| CQ-FO-104 | `soups-salads-and-sandwiches #1` | Mushroom and suspicious stew bottles and buckets keep "Stew" in their names |
| CQ-RC-221 | `cooking-recipes #4` | 16 recipes have an ingredient tag with no item: `#forge:shulker_meat` (5 End's Delight dishes, 4 Slice & Dice copies), `#forge:cardboard` (Power Grid Copper Coil, FE Inverter, Ceiling Tile, which have no other recipe), `#design_decor:containers` (an Item Vault stonecutting recipe), 3 placeholder recipes |

### 3.3 Not run

- About 185 draft client rows and about 138 open `C` rows with no test id: a look or hand play judges them, no text check can.
- `CQ-RPI-84`, `-85`, `-86`, `-88`, `-89`, `-90`: looks in the book and the effect screen, and a relog. `CQ-CMP-98`: needs Distant Horizons and shots.
- `CQ-FTW-01`; `FBB-36` (own launch with a bare jar set, `creative-split #15`); `SQ-TP-17` (the batch row is gone, needs two joined clients).
- `SQ-PTH-31`, `CQ-FF-04`: batch faults twice.
- Field of view rows (`CQ-RPI-94`, `CQ-RPI-76`, `food-tuning #55`): live play only.

### 3.4 For the owner

- Pictures: [owner_looks.md](../todo/open_testing_1_4/owner_looks.md), every open look of the open 1.4 rows, oldest picture first. New
  shots of this run: `CQ-WL-08`, `CQ-PET-10`, `CQ-CSW-25`, `CQ-BP-06`, `CQ-GR-59`, `CQ-PET-03`, `CSW-109`, `CQ-WL-10`.
- `hostile-delight #10`: should every food show its effects in the tooltip (vanilla and other mods too), or only Hostile Delight's?
- `cooking-recipes #4`: fill `#forge:shulker_meat` with Shulker Mollusk, or drop the dishes? What replaces cardboard in the three Power Grid
  recipes?
- Target version of the four new rows (3.2); none is set.

## 4. Verdicts, client

| ID | Result | Evidence |
|---|---|---|
| BP-10 | PASS | 13 checks passed |
| CQ-FO-103 | PASS | 17 checks passed |
| CQ-FO-104 | FAIL | mushroom and suspicious stew bottles and buckets still read "... Stew" |
| CQ-FO-105 | PASS | 15 checks passed |
| EF-69 | PASS | 23 checks passed |
| FBB-43 | PASS | 6 checks passed |
| HTD-50 | PASS | 30 checks passed |
| HTD-51 | FAIL | four effect foods show no effect line in the tooltip; the foods themselves work (HTD-50) |
| JC-38 | PASS | 16 checks passed |
| JO-25 | PASS | 8 checks passed |
| JO-26 | PASS | 18 checks passed |
| JO-27 | FAIL | the Milk fluid is not in JEI at all |
| JW-39 | PASS | 22 checks passed |
| TT-48 | PASS | 10 checks passed |
| CQ-FO-68 | PASS | JEI tabs of egg, fried egg and omelet hold campfire and smoking, no furnace or incubation; /cdevtest makes: seed oil one pot and one heated mixing recipe, fried chicken has the Slice and Dice mixing recipe; no NCH line |
| CQ-VTD-06 | PASS | rdetail: 7 kimchi pickling recipes of 4 leaves, salt and one side; nut mash 5 nuts into mason jars x3; sandwich and Pad Thai take the nut mash jar. NOT covered: an old Nut Butter bottle in a chest (it was still a bottle right after the chest was placed; swaps run on chunk load) |
| CQ-WL-08 | LOOK | text checks passed; new shots in owner_looks.md |
| CQ-BP-02 | PASS | slot reads: result has CESkin vinery:basket with contentsUuid and pickup upgrade; stone and stick give nothing; crafted alone the backpack loses only CESkin |
| CQ-PET-10 | LOOK | text checks passed; new shots in owner_looks.md |
| CQ-CSW-25 | LOOK | text checks passed; new shots in owner_looks.md |
| CQ-BP-06 | LOOK | text checks passed; new shots in owner_looks.md |
| CQ-GR-59 | LOOK | text checks passed; new shots in owner_looks.md |
| CQ-PET-03 | LOOK | text checks passed; new shots in owner_looks.md |
| CSW-109 | LOOK | text checks passed; new shots in owner_looks.md |
| CQ-RPI-83 | PASS | 11 checks passed |
| CQ-RPI-87 | PASS | 2 checks passed |
| CQ-WL-10 | LOOK | text checks passed; new shots in owner_looks.md |
| LB-22 | PASS | 33 checks passed |
| SRM-24 | PASS | three pair runs: no moved wrongly line in a walk, 10.3 to 10.8 blocks through 5 layers, 4.2 to 8.7 through the pile (the snow melts while the row runs), 101.125 on the snowy poppy |
| CQ-AV-02 | PASS | 8 checks passed |
| CQ-CC-01 | PASS | 6 checks passed |
| CQ-CDJ-01 | PASS | 6 checks passed |
| CQ-EN-26 | PASS | both Information pages read as text: sawblade: logs and wood into 6 planks with bark and sawdust, planks into 2 slabs, other shapes need a precision sawblade; precision: the 12 shapes and the Engineer's Workbench recipe |
| CQ-FF-03 | PASS | 8 checks passed |
| CQ-FF-04 | BATCH-FAULT | the reject also read the potato uses list; faulted twice, row rewritten, not rerun. The 16 barrier recipes of CQ-RC-221 hold no potato dish |
| CQ-FO-68b | PASS | helper read of CQ-FO-68 |
| CQ-GLD2-04 | PASS | 7 checks passed |
| CQ-MND-03 | PASS | 8 checks passed |
| CQ-NCR-01 | PASS | 7 checks passed |
| CQ-RPI-91 | PASS | 9 checks passed |
| CQ-RPI-93 | PASS | health 20.0 before, 20.0 after 12 blocks, 20.0 after 20 blocks with Fleet-Footed; 8 damage from 12 blocks after the clear. In r1230 pair3 the first fall cost 1.0 |
| CQ-SALT2-01 | PASS | salt recipes list one evaporation tab, creativedelight:salt_evaporation; all seven names right |
| CQ-RC-221 | FAIL | 16 recipes list a barrier (empty tag) as an ingredient, see 3.2 |

Counts: PASS 30 (29 without the helper row CQ-FO-68b), LOOK 8, FAIL 4, BATCH-FAULT 1
