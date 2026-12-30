<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Burgers and patties: what is there and what could merge (2026-12-29)

Rows `merges/dishes #10` and `#13`, [plan](../../plan_1.4.0_leftovers.md) step 7,
[brief](../../briefs/dishes_meals.md), [item_merges.md](../../item_merges.md) 5.1. Nothing was changed; the owner picks
the merges in game. Data: `kubejs/exported/food/` (2026-12-29) and the pack's one sandwich table,
`kubejs/data/creativedelight/kubejs/creativedelight/sandwiches.js`. All columns: [burger_table.csv](burger_table.csv).

**Pinned 2026-12-30** (owner, plan L50): the merges and the Cheeseburger values wait for the food additions. Nothing merges in 1.4.0.

## 1. Totals

| | Now | After the proposed merges | With the optional ones too |
|---|---|---|---|
| Burgers | 12 | 7 | 6 |
| Cooked patties (without tofu) | 4 | 3 | 2 |
| Burger-like sandwiches | 12 | 12 | 10 |

The goal (2026-11-09) is to remove about half. The audit before it counted 14 burgers. Two are gone already: the Loaded
Hamburger `moredelight:loaded_hamburger` became the Loaded Burger, and the Guardian Burger `hostiledelight:guardianburger`
was removed with its patty. Ending at 7 is half of those 14; half of today's 12 is 6, so the Bison Burger would go too.

## 2. How the table works

- Every burger is crafted in a loaf, or between two slices or toasts, or by one Create assembly line. The bread is left
  out of the fillings.
- **Patty** means any cooked patty: beef, bison, veggie or cave carrot. **Greens** means cabbage, cabbage leaf, dandelion
  leaf or chopped clover. **Onion** also takes a pickled onion.
- **Any cheese** is the Flaxen or Chalky wedge or the Goat Cheese Slice; **cheese wedge** is Flaxen, Scarlet, Chalky or Cyan.
- All of them are in the food family `sandwich`, never canned, can be salted, and stack to 64. Food Plate says whether
  the food can be set on a plate today.
- Write in `Mark`: `ok` for the proposal, `keep`, or the name of another target.

## 3. Burgers

| Mark | Name | Mod | Fillings | Hunger / saturation | Effects | Food Plate | Nearly equals | Proposal | Why |
|---|---|---|---|---|---|---|---|---|---|
| | **Hamburger** `farmersdelight:hamburger` | Farmer's Delight | patty, greens, tomato, onion | 11 / 17.6 | none | yes | Vegan Hamburger (same fillings, same values), Simple Hamburger, Bison Burger | Keep | The plain burger; villagers sell it; can go on a Food Plate |
| | **Simple Hamburger** `moredelight:simple_hamburger` | More Delight | patty | 8 / 12.8 | none | no | Hamburger without the vegetables | **Merge into Hamburger** | Only the patty in bread; its craft goes |
| | **Hamburger with Egg** `moredelight:hamburger_with_egg` | More Delight | patty, fried egg | 9 / 14.4 | none | no | Simple Hamburger plus an egg | **Merge into Hamburger** | The Loaded Burger is the burger with an egg |
| | **Cheeseburger** `delightful:cheeseburger` | Delightful | patty, cheese wedge, greens, tomato, onion | 11 / 18.7 | Strength 0:30 | yes | Cheese Burger (same fillings) | Keep | Has the Strength effect; can go on a Food Plate |
| | **Cheese Burger** `vintagedelight:cheese_burger` | Vintage Delight | patty, any cheese, greens, tomato, onion | 11 / 20.9 | none | no | Cheeseburger (same fillings) | **Merge into Cheeseburger** | Same burger, almost the same name |
| | **Loaded Burger** `vintagedelight:deluxe_burger` | Vintage Delight | patty, any cheese, bacon, fried egg, greens, tomato, onion | 15 / 28.5 | Nourishment 4:00 | no | Deluxe Cheeseburger (egg instead of the second patty) | Keep | The big burger; already replaced the Loaded Hamburger |
| | **Deluxe Cheeseburger** `delightful:deluxe_cheeseburger` | Delightful | 2 patties, cheese wedge, bacon, greens, tomato, onion | 13 / 26 | Strength 0:45, Nourishment 4:00 | yes | Loaded Burger | **Merge into Loaded Burger** | Six of seven fillings are the same |
| | **Bison Burger** `alexsdelight:bison_burger` | Alex's Delight | bison patty, greens, tomato, beetroot | 12 / 26.4 | none | yes | Hamburger (which already takes a bison patty) | Keep (optional: merge into Hamburger) | Named after its meat; the next one to go if 7 is too many |
| | **Kangaroo Burger** `alexsmobs:kangaroo_burger` | Alex's Mobs | 2 cooked kangaroo, greens, carrot | 12 / 24 | none | no | Bison Burger | Keep | Only burger for kangaroo meat, which is no patty |
| | **Vegetarian Burger** `veggiesdelight:vegetarian_burger` | Veggies Delight | veggie patty or tofu, cabbage, tomato | 12 / 19.2 | none | no | Vegan Hamburger | Keep | Would be the one meatless burger |
| | **Vegan Hamburger** `miners_delight:vegan_hamburger` | Miner's Delight | cave carrot patty, cabbage, tomato, onion | 11 / 17.6 | none | yes | Vegetarian Burger; Hamburger (same values) | **Merge into Vegetarian Burger** | Two meatless burgers |
| | **Cave Hamburger** `miners_delight:cave_hamburger` | Miner's Delight | crunchy bar or cave carrot patty, smoked bat wing, 2 of calamari or brown mushroom | 12 / 14.4 | none | yes | None | Keep | Cave food, shares no filling with the rest |

What would be left: Hamburger, Cheeseburger, Loaded Burger, Vegetarian Burger, Bison Burger, Kangaroo Burger, Cave Hamburger.

## 4. Patties

| Mark | Name | Mod | Fillings | Hunger / saturation | Effects | Food Plate | Nearly equals | Proposal | Why |
|---|---|---|---|---|---|---|---|---|---|
| | **Beef Patty** `farmersdelight:beef_patty` | Farmer's Delight | minced beef, cooked | 4 / 6.4 | none | no | Bison Patty | Keep | The plain patty |
| | **Bison Patty** `alexsdelight:bison_patty` | Alex's Delight | bison mince, cooked | 5 / 7 | none | no | Beef Patty | Keep (optional: goes with the Bison Burger) | The Bison Burger needs it |
| | **Cooked Veggie Patty** `veggiesdelight:cooked_vegetarian_patty` | Veggies Delight | raw veggie patty, cooked | 6 / 9.6 | none | no | Cave Carrot Patty, Tofu | Keep | Would be the one meatless patty |
| | **Cave Carrot Patty** `miners_delight:vegan_patty` | Miner's Delight | baked cave carrot, cut (gives 2) | 3 / 0.9 | none | no | Cooked Veggie Patty | **Merge into Cooked Veggie Patty** | A raw cave carrot already cuts into 2 raw veggie patties |
| | **Tofu** `creativedelight:tofu` | Creative Delight | 2 mushrooms, nut milk, cooked | 6 / 9.6 | none | no | Cooked Veggie Patty | Keep | An ingredient; stands in for the veggie patty only |
| | **Raw Veggie Patty** `veggiesdelight:raw_vegetarian_patty` | Veggies Delight | potato, onion, grain; or cut from a cave carrot (gives 2) | 3 / 1.8 | none | no | None | Keep | Raw step of the veggie patty |

## 5. Burger-like sandwiches (not part of the half)

| Mark | Name | Mod | Fillings | Hunger / saturation | Effects | Food Plate | Nearly equals | Proposal | Why |
|---|---|---|---|---|---|---|---|---|---|
| | **Steak Sandwich** `moredelight:steak_sandwich` | More Delight | cooked beef or beef patty, cabbage | 10 / 16 | none | no | Hamburger, when made with a patty | Keep | Steak dish; could stop taking a beef patty |
| | **Chicken Sandwich** `farmersdelight:chicken_sandwich` | Farmer's Delight | cooked chicken, greens, carrot | 10 / 16 | none | yes | Chicken Sandwich with Egg and Tomato | Keep | - |
| | **Chicken Sandwich with Egg and Tomato** `moredelight:chicken_sandwich_with_egg_and_tomato` | More Delight | cooked chicken, fried egg, tomato | 11 / 17.6 | none | no | Chicken Sandwich | Optional: merge into Chicken Sandwich | Same main filling, 1 hunger apart |
| | **Porkchop Sandwich** `moredelight:porkchop_sandwich` | More Delight | cooked porkchop, cabbage | 10 / 16 | none | no | Steak Sandwich with pork | Keep | - |
| | **Bacon Sandwich** `farmersdelight:bacon_sandwich` | Farmer's Delight | cooked bacon, greens, tomato | 10 / 16 | none | yes | Egg with Bacon Sandwich | Keep | - |
| | **Egg with Bacon Sandwich** `moredelight:egg_with_bacon_sandwich` | More Delight | fried egg, cooked bacon | 11 / 17.6 | none | no | Bacon Sandwich, Egg Sandwich | Optional: merge into Bacon Sandwich | 1 hunger apart |
| | **Ham and Cheese Sandwich** `brewinandchewin:ham_and_cheese_sandwich` | Brewin' & Chewin' | cooked pork or smoked ham, flaxen cheese wedge | 9 / 18 | none | yes | None | Keep | - |
| | **Bunfungus Sandwich** `alexsdelight:bunfungus_sandwich` | Alex's Delight | cooked bunfungus, 2 red mushroom colonies | 10 / 20 | none | yes | None | Keep | Own mob meat |
| | **Squid Sandwich** `miners_delight:squid_sandwich` | Miner's Delight | cooked squid | 10 / 9 | none | yes | None | Keep | Own mob meat |
| | **Insect Sandwich** `miners_delight:insect_sandwich` | Miner's Delight | cooked insect meat, insect meat or weird caviar (gives 2) | 10 / 11 | none | yes | None | Keep | Own mob meat |
| | **Zucchini Sandwich** `veggiesdelight:zucchini_sandwich` | Veggies Delight | zucchini, greens, tomato | 10 / 14 | none | no | None | Keep | - |
| | **Hot Dog** `hearthandharvest:hot_dog` | Hearth and Harvest | cooked sausage in wheat bread (shapeless) | 10 / 14 | none | no | None | Keep | Not on the sandwich recipe rule yet |

Left out because nothing about them is a burger: egg, tomato, syrup, nut mash and jam, turtle egg and crawling
sandwiches, all toasts and all wraps.

## 6. What each merge needs

- **Cheese Burger -> Cheeseburger:** the two take different cheeses, so the Cheeseburger must take the wedges and the Goat
  Cheese Slice. It gives Strength 0:30, but 18.7 saturation against 20.9: choose which values stay.
- **Deluxe Cheeseburger -> Loaded Burger:** Strength 0:45 and the two-patty craft go away. The Loaded Burger is the
  strongest food here (15 / 28.5) and has no Food Plate model, while the Deluxe Cheeseburger has one.
- **Simple Hamburger and Hamburger with Egg -> Hamburger:** the two cheap crafts go. Old stacks gain hunger (8 or 9 -> 11).
- **Vegan Hamburger -> Vegetarian Burger:** the Vegetarian Burger's patty slot must also take the cave carrot patty, unless
  that patty merges too. The Vegan Hamburger has a Food Plate model, the Vegetarian Burger has none.
- **Cave Carrot Patty -> Cooked Veggie Patty:** drop the cut from a baked cave carrot, or it turns a 3-hunger patty into a
  6-hunger one. The merge hands on item tags, so take the veggie patty out of `#miners_delight:baked_cave_carrot`
  again. The Cave Hamburger names the cave carrot patty and would then name the veggie patty.
- **How:** one swap list per pair of mods in Creative Delight (its `data/creativedelight/swaps/` folder), as for the Loaded Hamburger:
  old stacks turn into the item that stays, and its recipe rows leave `sandwiches.js`.
- Fewer burgers also means fewer foods for the food diversity count: five less, or six with the Bison Burger.
