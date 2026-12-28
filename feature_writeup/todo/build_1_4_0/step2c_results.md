<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 2c results: assembly order, wild crops, enzymes, Mite Crust, woods, starter kit

Built 2026-12-27 by the step 2c agent of [plan_1.4.0_build.md](../../plan_1.4.0_build.md). Rulings: B57, B84, B93, B113;
food plan 4.20, 4.22, 4.23. No game was started: rates are configured tries, not counted plants.

## 1. Assembly order (B113)

`python3 tools/assembly_clash.py` (check_all row `assembly_clash`) runs every pack script without the game, adds the mods'
own assemblies and compares start item, first machine and first held item or fluid, tags expanded. Before: 52 clashing
pairs. After: 0, and 1 pair that no order can split. Ingredients, counts, outputs and loops are unchanged.

| Assembly | Old order | New order |
|---|---|---|
| 8 muffins on paper (blueberry, cranberry, sweet potato, orange cranberry, lemon poppy, carrot, pumpkin, zucchini) | flour or cornmeal, egg, sweetener, fruit, second fruit, 250 mB milk | fruit, flour or cornmeal, egg, sweetener, second fruit, milk |
| Cheese Pizza | sauce, dough, 3 cheese | cheese, sauce, dough, 2 cheese |
| Meat Pizza | sauce, dough, 3 cheese, cooked meat or fish | cooked meat or fish, sauce, dough, 3 cheese |
| Tropical Pizza | sauce, dough, 3 cheese, pineapple, bacon, pineapple | pineapple, sauce, dough, 3 cheese, bacon, pineapple |
| Supreme Pizza | sauce, dough, cheese, meat, fish, mushroom, bell pepper, onion | mushroom, sauce, dough, cheese, meat, fish, bell pepper, onion |
| Vegan Pizza | sauce, dough, bell pepper, vegetable, onion | bell pepper, sauce, dough, vegetable, onion |
| Raw Vegetable Skewer | vegetable, fruit, vegetable, fruit | fruit, vegetable, fruit, vegetable |
| Raw Barbecue Skewer | onion, tomato, raw meat | tomato, onion, raw meat |
| Turnip Mutton Skewer | turnip, cooked mutton | cooked mutton, turnip |
| Crispy Skewer | chorus fruit, popped chorus fruit, mite crust | popped chorus fruit, chorus fruit, mite crust |
| Raw Crispy Skewer | 2 chorus fruit, mite crust | mite crust, 2 chorus fruit |
| Raw Cave Skewer | glow berries, spider leg, rotten flesh | spider leg, glow berries, rotten flesh |
| Roasted Mutton Rack | 3 rice, mutton rack, 2 carrots, 2 baked potatoes | mutton rack, 3 rice, 2 carrots, 2 baked potatoes |
| Repeater, Comparator, Redstone Randomizer | torch, redstone / quartz / prismarine crystals, torch | redstone / quartz / prismarine crystals, torch, torch |

Not split:

- **Steel wire coil and HV coil** (spool, steel wire first): the HV coil is steel and aluminum wire, and aluminum first would
  clash with the aluminum coil. Accepted in the check with this reason.
- **Honey Bread and Honey Roll**: one-step Spout fillings of any bread with 250 mB honey, so there is no order to change.
- Plain recipes hidden by an assembly, not changed: `creativedelight:createdeploying/empty_can` (iron plate on iron plate) by
  Power Grid's transformer core, which presses second; `powergrid:cutting/empty_circuit_slabs` by 13 narrow track assemblies.

## 2. Wild crops (`wild-crops #23`, `#24`, `#25`)

"Inside" is tries per 1000 chunks of the crop's own biomes, "world" the same per 1000 overworld chunks
(`tools/gen_crop_worldgen_table.py`). Rates that sat in mod code are data too: Creative Delight has its own placed copy of
the mod's feature. New chunks only.

| Crop | Inside before | Inside after | World before | World after | Biomes before -> after |
|---|---|---|---|---|---|
| Apple (Vinery tree) | 10 | 100 | 0.3 | 3.3 | 7 |
| Banana | 750 dense jungle, 100 other | 45.5 | 9.7 | 1 | 9 |
| Bayberry (tree) | 66.7 | 13 | 1.3 | 0.2 | 3 |
| Beetroot (Sea Beet) | 33.3 | 33.3 | 1 | 0.8 | 7 -> 5 |
| Broccoli | 4.2 | 20 | 0.5 | 2.3 | 23 |
| Cabbage | 33.3 | 66.7 coast, 8 grassland | 1 | 2.6 | 8 -> 29 |
| Cantaloupe | 15.6 + 41.7 | 43.5 | 3.7 | 2.8 | 15 |
| Cauliflower | 4.2 | 20 | 0.5 | 2.3 | 23 |
| Cherry (Vinery tree) | 10 | 100 | 0.4 | 3.6 | 16 |
| Corn | 33.3 | 125 | 2.2 | 8.4 | 12 |
| Cucumbers | 13.3 | 13.3 | 3.8 | 3.7 | 51 -> 49 |
| Durian (tree) | 5 | 13 | 0.1 | 0.2 | 3 |
| Fig (tree) | 50 | 45.5 | 4.5 | 4.1 | 11 |
| Garlic | 4.2 | 10 | 0.5 | 1.2 | 23 |
| Grapes: taiga red | 45.5 | 45.5 | 4.1 | 4.1 | 11 -> 10 |
| Grapes: taiga white | 45.5 | 45.5 | 4.1 | 4.1 | 11 -> 10 |
| Hawberry (tree) | 50 | 4 | 4.5 | 0.4 | 10 |
| Kiwi (tree) | 50 | 45.5 | 1.1 | 1 | 8 |
| Lemon | 31.2 | 100 | 0.7 | 2.1 | 8 |
| Lychee (tree) | 250 | 13 | 5.4 | 0.3 | 8 |
| Mango (tree) | 250 | 100 | 5.4 | 2.2 | 9 |
| Mangosteen (tree) | 25 | 13 | 0.5 | 0.2 | 3 |
| Melon | 166.7 | 62.5 | 5.4 | 2 | 11 |
| Mini Cantaloupe | 15.6 + 41.7 | 14.1 | 3.7 | 0.9 | 15 |
| Mini Melon | 28.6 | 20.8 | 0.9 | 0.7 | 11 |
| Mint | 250 | 16.1 | 13.1 | 0.8 | 11 |
| Oats | 10 | 62.5 | 3 | 15.1 | 57 -> 40 |
| Onion | 8.3 | 10 | 1 | 1.2 | 24 |
| Orange (tree) | 50 | 45.5 | 1.1 | 1 | 8 |
| Peach (tree) | 125 | 100 | 2.7 | 2.2 | 9 |
| Pear (tree) | 66.7 | 125 | 0.6 | 1.1 | 3 |
| Persimmon (tree) | 20 | 13 | 0.5 | 0.3 | 12 |
| Pumpkin | 3.3 | 32.3 | 0.3 | 2.9 | 10 |
| Rice | 50 | 83.3 | 1.6 | 4.5 | 11 -> 15 |
| Rubber tree | 250 | 45.5 | 5.4 | 1 | 8 |
| Sugar Cane | 1000 | 1000 beach, swamp, jungle; 83.3 river | 93.5 | 65.5 | 16 |
| Tea | 1000 | 66.7 | 75.6 | 4.7 | 19 -> 18 |
| Turnip | 33.3 | 33.3 | 1 | 0.8 | 7 -> 5 |

The rarity ruling gives corn 120; 1 in 8 chunks (125) is the nearest rate a single feature can have.

**Mushrooms.** Morel, inky cap and all four colonies run at a quarter of their rates everywhere, which brings the sum inside
a biome, caves counted, from about 400 to about 100. Rooted dirt patches in caves carry most of them, so those go from 1 in 24
to 1 in 96 chunks. Huge morel (1 in 4 and 1 in 7 before) and huge inky cap (1 in 3 and 1 in 7): 1 in 40.

**Biomes.**

- Snowy biomes keep only berries, trees and mint: cabbage, sea beet, turnip, oats, cucumbers, tea, taiga grapes, truffle
  ground and morel left them. Icy biomes and Frozen River have none. Snowy Badlands lost its cactus.
- Cabbage also in temperate grassland. Skylands Spring counts as grassland now.
- Rice also on temperate and warm coasts without cliffs, mushroom fields left out.
- Pumpkins already grew in the cold forests without snow; unchanged.
- Sugar cane in jungles (not their rivers) keeps every chunk: no ruling names it.
- Bananas are one rule for all tropical forests.

**Soils.** Melon on mud works. Gravel is in the ground test of cabbage, sea beet and turnip, but the plants themselves do
not stand on gravel yet (Java, below). Rice on sand under water already worked. Mini melon and mini cantaloupe share the
biomes of the full crop.

**Left for Java (step 6, or step 4 where named).**

- Jungle river filter for sugar cane and rice at 167 (`wild-crops #26`).
- Survival on gravel: Farmer's Delight's wild crop block for wild cabbage, sea beet and turnip; vanilla sugar cane, whose
  feature tests its survival, so it needs no data change.
- Mini pumpkin patch, 1 in 100 chunks beside the pumpkin, when the block exists (step 4, `melons-and-stems #4`).
- FM13, stone to gravel and dirt to sand under the plants (step 4): a gravel floor without the survival change would leave
  empty gravel patches.

## 3. Wood recipes (B93)

| Wood | Added |
|---|---|
| ancient, azalea, blossom, twisted, cherry | Handcrafted board from the Create saw (planks -> 4 at 10%) and cupboard (6 boards, 2 planks, chest -> 2), as Handcrafted's vanilla woods: 10 recipes |
| cherry, Create saw | log -> stripped log + bark 50%; wood -> stripped wood + bark 75%; stripped log or wood -> 6 planks; planks -> 2 slabs, stairs, fence, fence gate, door, trapdoor, ladder, button, pressure plate, sign, railing, vertical planks |
| cherry, IE sawmill | log and wood -> 6 planks + bark and sawdust; stripped -> 6 planks + sawdust; planks -> the same forms by blade |
| cherry, cutting board | log, wood and hollow log with an axe -> stripped form and bark (hollow log: bark) |
| cherry, crafting | bark + stripped log -> log; bark + stripped wood -> wood; bark + log -> wood |
| cherry doors | stonecutter: 1 door -> 2 short doors; 3 doors -> 2 tall doors |

Left: racks and fruit basket in blossom and cherry, basins in the five woods and the cherry composter need registration
(step 4); trays and cutting boards need the owner's source and palette. Driftwood was done in step 2a.
