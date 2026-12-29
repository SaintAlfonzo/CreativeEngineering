<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Steps 7b to 7f: wood kitchen blocks, rulings on the owner lists, dough, Salt Lick, whale oil

Built, installed and dumped 2026-12-28 for [plan_1.4.0_build.md](../../plan_1.4.0_build.md) (dump `perf/runs/b140_dump3`, 0 failed recipes). Tests: rows
`n_step7bcd.qb`, `n_step7ef.qb`, `n_old_licks.qb` and `n_client.qb` in `tools/scratch_query/batches/r1228b/`, verdicts in the
[run doc](../../testing/scratch_run_2026-12-28.md), "Resumed run".

## 1. Built

| Step | Ruling or row | State | Main file |
|---|---|---|---|
| 7b | Blossom lighter, Ancient white, drawn at load; a player's pack wins | built | `creativedelight/compat/art/WoodArt.java`, `WoodRules.java` |
| 7b | Boards, trays, basins and composters of the further woods, cherry ladder and bookshelf | built, 28 new blocks | [plan_wood_kitchen.md](../../plan_wood_kitchen.md) |
| 7b | Livingwood, Rubberwood and vertical treated racks and baskets out | built, old ones become oak or treated wood | `data/creativedelight/swaps/compartments.json` |
| 7c | B136 milk and stew | built: cows 4 mB a second, stew by bucket and bottle, no jar | `farm/CowMilk.java`, `farm/Stews.java` |
| 7c | B137 no bone meal below Y 48 | built | `CropSeasons.onBonemealDeep`, key `deepBoneMeal` |
| 7c | B138 rice and cane in rivers beside a jungle | built | `BiomeNearby.java` |
| 7c | B139, B143 guards while the owner is away | built | `pets/PetGuard.java`, `GuardRules.java` |
| 7c | B124 storage pot skin shows its contents, B126 thermometer, B127 goggles, B128 coaster, B132 crop looks, B142 flavors, B144 sharestones | built | [plan](../../plan_1.4.0_build.md), rulings |
| 7d | B150 dough art, Potato, Nut and Nether Sourdough blocks, Nether Sourdough Loaf | built | [dough_art.md](dough_art.md) |
| 7d | B147 golden cakes in 7 slices, B146 and B148 | built | `members/golden` |
| 7d | B145 item frames take fluids | not built, CF87 of the `frames` update | |
| 7e | B151 to B155 Courier Spawn Point, Salt Lick with layers and tray | built, old licks become full Salt Licks | [art_7e.md](art_7e.md) |
| 7f | B156 boiling look of whale oil | built | `WhaleOilCauldronBlock` |

## 2. Bugs found by the tests and fixed

| Bug | Found by | Fix |
|---|---|---|
| Suspicious Stew by the bucket did not craft into bowls | FO-93 | `stews.js` uses the names KubeJS gives the tag methods |
| Composters burned and spread fire with the two values swapped | review | `WoodComposterBlock` |

## 3. Defaults taken

- Placed and stored licks of any stage become full Salt Licks (A31 and [art_7e.md](art_7e.md)).
- Treated planks cut into 1 basin or 1 tray; the other logs into 2 basins or 4 trays.
- A wooden bucket takes milk but no stew; a bowl on a mooshroom works as in vanilla.
- A guard's owner is "near" within 32 blocks; without the owner it attacks within 3 blocks. Both are config keys.
- Cave, mushroom, Nether and End crops and grass still take bone meal below Y 48.

## 4. Known, left as is

- Dave's Building turns each placed gilded boiler into its steel one within 3 seconds by itself; dye works on both.
- The fixed art of Every Compat cabinets and tables, Dramatic Doors and Steam 'n' Rails does not follow the new Blossom and Ancient colors.
