# Draft test rows for 1.4.0 build step 4 (food)

Written 2026-12-28 against commit 6e4816760. Linted and dry-run only: no row has run. The rows of steps 1 to 3 are in
[README.md](README.md) and [README_step3.md](README_step3.md). The rows of later step 4 parts go into the same files, each part in
its own `@@section` and in its own section below.

## Boots and order

| Boot | File | World | Dry-run minutes, without boots |
|---|---|---|---|
| F1 | [f_food.qb](f_food.qb), 9 rows | new superflat | 4 to 17 |
| F2 | [f_world.qb](f_world.qb), 2 rows | new normal world, seed 8675309, not shared with `b_crops.qb` | five Chunky runs of up to 1700 chunks: plan an hour |
| F3 | [f_client.qb](f_client.qb), 5 rows | shared client launch, void capture world | 4 |
| F4 | [f_pair.qb](f_pair.qb), 1 row | client joined to its own superflat server | 2 |

- One game at a time. No row needs another row, so any order works; F1 first, as it finds the most for the least time.
- F1 and F2 need their `@@prep` lines: use `qrun.py prep FILE 1 --out OUT --level LEVEL`. F1's writes eight test structures
  (`zztest:f1` to `f8`), F2's writes five test dimensions and replaces the 1x2 rooms of the mansion by its wheat room. Do not
  judge anything else in the F2 world.
- F3 runs with `qrun.py client GAME f_client.qb RES`. `LB-19` runs a second time on a launch with the largest GUI scale the window
  takes (`run_captures.py serve ... --option guiScale=4`). It sets the difficulty to easy so that the player can get hungry.
- F4 runs with `qrun.py pair OUT GAME f_pair.qb RES`.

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
| LB-20 | kitchen #43, storage-and-item-loss #16 | Order button on a dedicated server; tooltip after a meal | F4 |

`LB-20` looks for a suspected bug. `LunchboxTooltip.nextLine` reads the box contents on the client. They are an item capability
without a share tag, so a box the server sends again after a meal may arrive without them, and the "Next" line would be missing
until the box is opened. This was read in the code, not seen in a game. Single player is not affected.

### Rigs that were never tried

- A filled lunchbox made by `setblock chest{...ForgeCaps...}` and `item replace ... from block` (`LB-17` to `LB-20`). `LB-17` reads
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

## Older rows that are wrong now

[rows_to_correct_step4.csv](rows_to_correct_step4.csv); `(check)` marks a suspicion. They were found by searching the batches and
writeups, not by running them.
