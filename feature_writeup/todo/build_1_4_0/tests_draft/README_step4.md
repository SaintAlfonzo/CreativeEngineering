# Draft test rows for 1.4.0 build step 4 (food)

Written 2026-12-28: step 4a against commit 6e4816760, step 4b against fce985464 and 7f27633db, step 4c against 99143430d, step 4d against ac8881e43 and rulings B119 and B121 as built in step 6 part 1. Linted and dry-run only: no row has run. The rows of steps 1 to 3 are in
[README.md](README.md) and [README_step3.md](README_step3.md). The rows of later step 4 parts go into the same files, each part in
its own `@@section` and in its own section below.

## Boots and order

| Boot | File | World | Dry-run minutes, without boots |
|---|---|---|---|
| F1 | [f_food.qb](f_food.qb), 25 rows (9 + 10 + 4 + 2) | new superflat; restarts once, in the last row of section 2 | 12 to 75, plus the restart |
| F2 | [f_world.qb](f_world.qb), 4 rows (2 + 2 of step 6, `WG-42` and `WG-45`) | new normal world, seed 8675309, not shared with `b_crops.qb` | five Chunky runs of up to 1700 chunks: plan an hour |
| F3 | [f_client.qb](f_client.qb), 9 rows (5 + 3 + 1) | shared client launch, void capture world | 5 |
| F4 | [f_pair.qb](f_pair.qb), 6 rows (1 + 5) | client joined to its own superflat server; section 2 first | 9 to 12 |
| D1 | [f_old_before.qb](f_old_before.qb), 4 rows (2 + 2 of step 6) | the before boot of the wood world, before `d_wood_before.qb` | 1 |
| D2 | [f_old_after.qb](f_old_after.qb), 5 rows (3 + 2 of step 6) | the after boot of the wood world, after `d_wood_after.qb` | 1 |

- One game at a time. F4 first (lunchbox on a dedicated server), then F1. In F1 `FO-84` stays the last row of section 2; D1 comes before D2; the
  other rows need no other row.
- F1 and F2 need their `@@prep` lines: use `qrun.py prep FILE 1 --out OUT --level LEVEL`. F1 is prepared once for all sections: run
  the prep of section 1, then those of sections 2, 3 and 4 on the same OUT. Cows need `spawn-animals=true`, which all set. F1's writes eight test structures
  (`zztest:f1` to `f8`), F2's writes five test dimensions and replaces the 1x2 rooms of the mansion by its wheat room. Do not
  judge anything else in the F2 world.
- F3 runs with `qrun.py client GAME f_client.qb RES`. `LB-19` runs a second time on a launch with the largest GUI scale the window
  takes (`run_captures.py serve ... --option guiScale=4`). It sets the difficulty to easy so that the player can get hungry.
- F4 runs with `qrun.py pair OUT GAME f_pair.qb RES --config config/creativecommon-common.toml:creative_menu:disabled=false`. Only
  `LB-25` needs that switch, as it opens the creative menu; without it that row is a batch fault.

## Step 4a

| Test id | TODO row | What it proves | Boot |
|---|---|---|---|
| FO-81 | food/seasoning #3, #22 | Plain food holds one flavor or salt, Grilled food three with salt; old two-flavor food keeps both | F1 |
| BBQ-55 | food/seasoning #22 | Raw beef and cod on the Grill become Grilled food, forgotten beef burns, a potato is refused | F1 |
| DF-12 | farming/crops #25, melons-and-stems #4 | Mini fruit recipes: 4 slices each way, seed swaps, Botany Pots, old recipes gone | F1 |
| DF-13 | farming/crops #25, melons-and-stems #2, #4 | Mini fruits planted on farmland only, picked by click, cut into 4 slices with a knife | F1 |
| EDL-32 | farming/crops #45 | End crops planted and growing on tilled end stone only; standing plants stay on end stone | F1 |
| CR-123 | farming/wild-crops #2 | Sugar cane, wild cabbages, sea beets, wild turnips stand on gravel | F1 |
| ST-340 | farming/crops #16 | The 8 farm templates outside villages become one crop of the biome | F1 |
| LB-17 | kitchen #43, storage-and-item-loss #16 | Slot by slot: slots 2, 5, 9, 2; an empty box forgets its place | F1 |
| LB-18 | kitchen #43, storage-and-item-loss #16 | Random slot and best for diversity | F1 |
| CR-124 | farming/wild-crops #2, melons-and-stems #4 | Wild mini pumpkins and pineapples, coast crops on gravel, sand under jungle pineapples | F2 |
| ST-341 | farming/crops #16 | Mansion farm rooms grow a biome crop | F2 |
| DF-14 | farming/crops #25, melons-and-stems #4 | Looks of the three plants and the fruits | F3 |
| CR-125 | melons-and-stems #1 | Looks of the cantaloupe stem with 0 to 4 fruits | F3 |
| LB-19 | kitchen #43, storage-and-item-loss #16 | Order button and tooltip, main and off hand; button place | F3, twice |
| BBQ-56 | food/seasoning #22 | JEI Grilling pages, the name Burnt Food | F3 |
| OV-43 | oven #11 | Names and tooltip lines of the ten ovens | F3 |
| LB-20 | kitchen #43, storage-and-item-loss #16 | Order button on a dedicated server, main and off hand | F4 |

The bug `LB-20` first looked for (no "Next" line on a dedicated server) was real and is fixed (ruling B118). `LB-18`, `LB-19` and
`LB-20` are rewritten for the fix: random order names one food too, and `CELunchboxSeed` picks it.

### Rigs that were never tried

- A filled lunchbox made by `setblock chest{...ForgeCaps...}` and `item replace ... from block` (all `LB` rows). `LB-17` reads
  the box before the first meal: a wrong first read is a rig fault.
- `place structure` of a one-piece test structure for each farm template (`ST-340`), and the swapped mansion rooms (`ST-341`).
  Both rows print the crop counts; no farmland or fewer than eight placed structures is a rig fault.
- Three spaced clicks on Grill slots while the grill clock runs (`BBQ-55`): it needs `pace 0.1`, which the row sets.

### Only a person can judge

- Random order in play: no flicker of the hand, no double bite. The plant and fruit art; the button over other mods' screens.
- How often farms outside villages show each crop: the rows place one piece per template.

### Not covered

- The chance of village farms (share 0.35) is unchanged and has its own older rows.
- Ender Crop's tilled end stone drying out over a long time; the rows keep the soil out of the random ticks.
- Compost chances of Burnt Food (25 %) and the mini pumpkin (65 %): read them from the next `/dumpcompost`.
- No stick back from Burnt Food when it is used up: no row, a gap to close by hand or with a later part.

## Step 4b

"Line" is the test line of [step4b_results.md](../step4b_results.md) section 4.

| Test id | Line | What it proves | Boot |
|---|---|---|---|
| LB-21 | 1, 2 | Slot by slot: the closed box names its next food after a relog, after each meal, and nothing after the last | F4 |
| LB-22 | 3, 6 | Random: five times the named food is the eaten one; one food eaten leaves no seed | F4 |
| LB-23 | 4 | Best: food eaten outside the box changes the name; the meal takes the named food | F4 |
| LB-24 | 5 | Foods swapped, taken out, order changed: right without opening the box again | F4 |
| LB-25 | section 3 | A filled box moved in the creative menu: kept, lost or doubled | F4 |
| MJ-26 | 11 to 14 | Mixed jars: add, take out, fifth jar, break, TNT; nothing lost or doubled | F1 |
| VTD-91 | 20 | Pickling Jar contents once: pick up, place, break in survival and creative, TNT | F1 |
| FO-82 | 18, 19 | Cow milk by hand, wooden bucket, mooshroom, goat, Deployer | F1 |
| HNH-103 | 21, 22 | Stomping Basin in heavy armor; a placed Grapevine Pot works and gives its grapes back | F1 |
| KT-38 | 8 to 10 | Racks, baskets, cherry composter, five basins: recipes, placing, drops, skewering | F1 |
| OV-44 | 23 | The Oven smokes a food alone, not with a second food or a baking sheet | F1 |
| FO-83 | 25 | Chalky and Cyan Cheese from Keg to wedges and back; the Keg moves by `/time add 48000` since step 6 part 1 | F1 |
| MG-70 | 16, 22 | The 6 merges of step 4b in chest, ground, inventory and ender chest | F1 |
| RC-202 | 15, 17, 24 | Removed ids, 16 foods without a recipe, golden melon, knife, breads, pie assemblies | F1 |
| FO-84 | 14 | Jars, Pickling Jar, pot and cow after `/reload` and a restart | F1, last |
| KT-39 | 7, 9, 10, 25 | Looks of the kitchen blocks, basins and cheeses; no missing model or texture | F3 |
| MJ-27 | 11, 18 | Looks of mixed jars, WTHIT lines, the cow's milk line and refusal | F3 |
| CQ-FO-85 | 15, 23, 24 | JEI: chopsticks, Oven beside the Smoker, chorus pie loops, names, removed foods | F3 |
| SWP-22 | 16, 22, 26 | Old world, before: the fixture | D1 |
| SWP-23 | 16, 22, 26 | Old world, after: merged by itself, removed foods gone, nothing else | D2 |
| SWP-24 | 22 | Old world, after: placed pots, Pickling Jar and jam jars keep what they held | D2 |

Line 22 is inexact: a Grapevine Pot item becomes a Stomping Basin; a placed pot stays a pot. The rows test that.

### Old world

The two files join the wood world of step 3c, because its before boot already runs the old jars of `jar_archive/pre_3c`. They have no
prep of their own and use x 291000 to 291031, z 30000 to 30031, which `wood_world.py` does not read.

1. Boot D1 as for `d_wood_before.qb`. Run `f_old_before.qb` first, then `d_wood_before.qb`: its last row `PF-128` copies the world.
2. Boot D2 as for `d_wood_after.qb`. Run that file, then `f_old_after.qb`.

If D1 already ran without `f_old_before.qb`, repeat D1. The old jars are those before step 3c, so step 4a's changes are in the after boot too.

### Expected finding

Runner, 2026-12-28: a loss in `LB-25` is a known limit from before 1.4.0 (the pack turns the creative menu off), not a FAIL to fix; only
doubled food is.

So `LB-25` should show a loss. Forge writes the creative slot packet with the stack's full tag, not the share tag (read in the bytecode of
Forge 43.3.9), so `LunchboxSync` never adds the food and the server gets an empty box. In the pack only players who turn the creative
menu on, or put the box in a slot another way through that packet, can hit it.

### Rigs that were never tried in step 4b

- The relog in `LB-21`: Disconnect in the pause menu, Direct Connection, port 25599. If a button has another name the row stops there.
- Judges [lb_random.py](lb_random.py) and [lb_named.py](lb_named.py): tried on made-up lines only. A food the pack renamed shows as BAD in
  `lb_named.py`.
- Two Deployers over cows (`FO-82`), armor stands as stompers and a bot falling into a pot (`HNH-103`, `SWP-24`), a Keg beside a campfire
  (`FO-83`), TNT beside jars (`MJ-26`, `VTD-91`).

### Only a person can judge in step 4b

- The can opening sound; the feel of adding a jar while holding a jam; how long a cow takes to refill in play.

### Not covered in step 4b

- Food values and effects (step 4c below), the new dumps (step 7), Dragon Tonic's merge (step 6).
- Live Deployer and Spout lines of the four pies: only their recipes are read; `CQ-FO-85` shows the two loops of the chorus pie.
- Middle click and pick block of a filled lunchbox in creative.

## Step 4c

"Line" is the line of the table in [step4c_results.md](../step4c_results.md) section 5.

| Test id | Line | What it proves | Boot |
|---|---|---|---|
| FO-86 | 1, 2 | Every food has the scripts' hunger, saturation and effects; the generator changes nothing | F1 |
| GLD-18 | 3 | Golden and Gilded Cake slices (4 and 8 hunger, effects), golden food at full hunger | F1 |
| FO-87 | 4, 5 | Hunger chance on raw meat and none on raw fish; stick and blaze rod back; 2 cultures from the Cooking Pot | F1 |
| MJ-28 | 7 to 11 | Salted and renamed jars keep their tag: added, sneak-placed, in water, taken out, broken, creative | F1 |

- `FO-86` prints "skipped:" when a jar or dump is missing; the row then fails as a batch fault. `food_values.py` compares with the scripts
  in the repo, so the installed Creative Delight jar must be built from the same state. `gen_dish_values.py` reads recipes and tags
  from the live instance's last dump, not from the test server.
- The 30 % and 10 % chances are read from the food, not from bites.

### Rigs that were never tried in step 4c

- An item with NBT in `cdevtest use held=...{...}*N`, a sneaking bot placing jars, a Cooking Pot filled with `setblock`.

### Not covered in step 4c

- JEI tooltips (line 6): `FO-86` reads the same effects; how the lines look is a user check.
- Cans keep the old values until step 7. Rage Aura on the mango foods (audit D) is not built.

## Step 4d

"Line" is the line of the table in [step4d_results.md](../step4d_results.md) section 5. The rows are written for the final state of
B119 (Cheese Mold and Cheese Curds hidden too) and B121 (names Chalky Cheese and Cyan Cheese, ids `red_mushroom_cheese` and
`warped_cheese`; Cyan Cheese on sugar). They need a Creative Delight jar that holds step 6 part 1; on an older jar `RC-203` and
`CQ-FO-86` fail. `FO-83` and `KT-39` carry the new names in their titles; their checks go by id.

| Test id | Line | What it proves | Boot |
|---|---|---|---|
| RC-203 | 1, 4 to 6 | Hidden cheese has no recipe and no cheese tag; both cheeseburgers by grid; two burger assemblies; cans; Cyan Cheese on sugar | F1 |
| FO-88 | 7, 8 | Mango foods and smoothies without Rage Aura; raw ghost pepper with 10 s | F1 |
| CQ-FO-86 | 2 | JEI: hidden cheese gone, the new names, pages of the two burgers | F3 |
| SWP-25 | 3 | Old world, before: a placed wheel and mold, a chest with all four items | D1 |
| SWP-26 | 3 | Old world, after: all still there; slice eaten, wheel bitten, mold finished | D2, last |

- The Chalky wedge is an input of Canned Cheese Slices until step 7 gives it its own can (B122); `RC-203` takes either.
- `SWP-26` expects the wheel to drop its last two slices when broken: a wheel or a mold in an old world still gives hidden slices.

### Not covered in step 4d

- A live Deployer line for the two burgers: only the recipes are read. Canned Mango Salad (step 7). The Keg fluid colors and coaster
  wedges of B122.

## Older rows that are wrong now

[rows_to_correct_step4.csv](rows_to_correct_step4.csv); `(check)` marks a suspicion. They were found by searching the batches and
writeups, not by running them.
