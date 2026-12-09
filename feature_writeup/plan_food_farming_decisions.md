<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Food and farming: open decisions

**Type:** decisions doc for [plan_food_farming.md](plan_food_farming.md). Only questions still waiting on the owner.

Answer by id in chat ("DI1 rec, FM3 alt") or after `Answer:`; "rec" takes the recommended option. An answered item
becomes a ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes. Every recommendation is an
agent proposal.

Raspberry Pie questions (food values, diversity, the Diet Log) are in
[plan_raspberry_pie_decisions.md](plan_raspberry_pie_decisions.md).

## Answer first: rulings that disagree, or one answer that unblocks several rows

- **DI1** (`dish-merges #1`, `merges/dishes #10`, `merges/dishes #13`): the food mods have many near-identical burgers
  and patties. You skipped this one twice and asked to have it at the end of the queue. Rec: the agent makes a sheet of
  every burger and patty with its recipe and a proposed survivor, and you mark it. Alt: keep them all. Answer:

OC1, WC1, HH1 and CK1 were answered 2026-12-05 (owner); rulings in [plan_1.3.1.md](plan_1.3.1.md) section 0.1.

## Baking, dishes and ingredients

- **BK1** (`cakes-and-pies #2`): "remove the cake recipe without berries": which cake? Rec: you meant the vanilla cake,
  whose recipe is already gone, so the row closes. Alt: name the cake. Answer:
- **BK2** (`pizza-pasta-and-pancakes #1`): craft a raw pizza by hand and smoke it, next to the existing recipes? Rec:
  no, the pizza family already has its recipe rule. Alt: add it. Answer:
- **DI2** (`dishes/ingredients #31`): what goes into glowing sauce, and what is it for? Rec: glow berries as the second
  ingredient, used as a sauce flavor only. Alt: also a fluid with a technical use. Answer:
- **DI3** (`dishes/ingredients #37`): chopped beetroot, carrot, tomato and apple: also a chopped onion, or the prepared
  onion the pack has? Rec: use the prepared onion. Alt: a new chopped onion. Answer:
- **DI4** (`dishes/ingredients #22`): where does honeycomb work as honey, beyond the sugar slots built so far? Rec: only
  the toast spread and 2 sugar per comb in heated mixing. Alt: every recipe that takes honey. Answer:
- **DI5** (`dishes/ingredients #30`): recipes and rates for gelatin. Rec: the agent proposes one table (bone meal to
  gelatin by hand and by Create) for a yes or no. Alt: you set the rates. Answer:
- **DI6** (`ingredients #45`): what does an edible fermented spider eye do? Rec: the same hunger as a spider eye, with a
  longer Poison and some Nausea. Alt: you set the values. Answer:
- **DI7** (`dishes/meals #20`): which feasts can be cooked in the oven? Rec: roasted and baked ones only, hoglin first;
  soups and stews stay in the pot. Alt: every feast in both. Answer:
- **DI8** (`dishes/meals #21`): which meals should keep one fixed meat, vegetable or fruit? Rec: the agent lists each
  meal with keep or open up, following your rule that a dish named after its ingredient keeps it. Alt: leave as is.
  Answer:
- **DI9** (`dishes/meals #29`): which uncooked crafts accept fermented garlic and onion? Rec: burgers, sandwiches and
  wraps; no salads. Alt: every uncooked craft except the field salad. Answer:
- **DI10** (`dishes/meals #14`): what is the new patty food type for? Rec: wait for DI1, then type the patties that
  remain. Alt: drop it. Answer:
- **DI11** (`dishes/meals #24`): the extra veggie omelette. Rec: the normal omelette recipe with tomato, beetroot or any
  pepper in place of its vegetable. Alt: you give the recipe. Answer:
- **DI12** (`dishes/meals #66`): stew has meat, soup does not. Rec: the agent lists every dish that would be renamed for
  your yes or no. Alt: no renames. Answer:
- **DI13** (`dishes/meals #15`): what may go into a field salad? Rec: any item the pack tags as a salad ingredient. Alt:
  you list them. Answer:
- **DI14** (`meals #68`): does the meatless loaf take carrot, cave carrot or both? Rec: both. Alt: cave carrot only.
  Answer:
- **DI15** (`merges/dishes #16`): which item merges should also convert items for players who run the original mods?
  Rec: none until a jar that needs it is published. Alt: every merge now. Answer:

## Ocean, pickles and drinks

- **OC2** (`dishes/ocean #6`): which recipes take caviar, now that it is common in rivers? Rec: sushi rolls and cold
  fish dishes, as an option beside other fish eggs; the agent lists them first. Alt: no new uses. Answer:
- **OC3** (`dishes/ocean #10`): the shrimp trap. Rec: drop it unless you have a design in mind. Alt: a placeable trap in
  water with bait. Answer:
- **PK1** (`dishes/pickles-and-ferments #5`): which mushrooms become enzymes, and in which machine? You ruled on
  2026-11-22 that mushrooms work as the vinegar enzyme. Rec: any mushroom, in the millstone, crushing wheels or mortar.
  Alt: brown mushrooms only. Answer:
- **DR1** (`food/drinks #11`): fruits for the bottled soda line. Rec: cherry, lemon, orange and grape. Alt: cherry only.
  Answer:
- **DR2** (`food/drugs #1`): how should smoking tolerance work? Rec: each smoke within a day shortens the good effects
  and adds Nausea, and it resets after a day without. Alt: no tolerance, only a smoke limit. Answer:

## Farming

- **FM1** (`farming/crops #44`): crops grow slower below Y 48. Rec: half speed, mushrooms and cave crops exempt, a grow
  light cancels it. Alt: drop it. Answer:
- **FM2** (`farming/crops #43`): storage blocks for produce. Rec: berries in sacks, other fruit and vegetables in
  crates. Alt: crates for all. Answer:
- **FM3** (`farming/crops #45`): which End crops use tilled End Stone? Rec: every End crop can grow on it, none needs it
  except the Ender Crop. Alt: all End crops need it. Answer:
- **FM4** (`farming/crops #10`): smaller growth stages for melons and pumpkins? Rec: drop; it needs new models for
  little gain. Alt: build once you pick models. Answer:
- **FM5** (`farming/crops #25`): build the mini melon? Rec: yes, a copy of the mini cantaloupe with 4 slices, once you
  pick a texture. Alt: drop. Answer:
- **FM6** (`farming/crops #14`): bone meal works on planters as on normal soil. Should a rich planter boost it? Rec: no,
  close the row. Alt: boost like Rich Soil. Answer:
- **FM7** (`farming/crops #26`): recolor Rich Soul Soil so it reads as a step in the soul soil chain? Rec: no. Alt: yes,
  with a palette from you. Answer:
- **FM8** (`farming/crops #16`): do pillager camps, ruins and remote structures also get crops that fit their biome?
  Rec: yes, with wheat where nothing fits. Alt: villages only. Answer:
- **FM9** (`farming/composting #2`): what goes into Fertile Soul Soil? Rec: keep today's ingredients. Alt: a Nether
  version of mulch. Answer:
- **FM10** (`farming/composting #7`): which cutting recipes drop peel or rind? Rec: melons and citrus only, for the
  composter, no fertilizer. Alt: every fruit, plus a watering can fertilizer. Answer:
- **FM11** (`farming/composting #8`): a compost upgrade for Sophisticated Backpacks? You asked for a check first, which
  is not done. Rec: the agent checks, then asks. Alt: drop. Answer:
- **FM12** (`farming/wild-crops #1`): how common should each wild crop be? Rec: the agent proposes a number per crop,
  with mint (far too common) and pumpkins (far too rare) first. Alt: leave as is. Answer:
- **FM13** (`farming/wild-crops #2`): some wild crops rarely fit their ground: pineapples, cabbages and sea beets on
  cliffs, sugar cane, melons. Rec: fix pineapples, accept the rest. Alt: fix all. Answer:
- **FM14** (`wild-crops #13`): you wanted existing Nether crops to behave like wild crops. Which ones? Rec: leave this
  out and build only the pepper vine. Alt: name them. Answer:
- **FM15** (`wild-crops #12`): what is the "underground wood crop"? Rec: drop it unless you remember the idea. Alt:
  describe it. Answer:
- **FM16** (`mobs/bees #2`): design of the anchored bee hive. Rec: bees that die respawn in their hive the next day, and
  bees in a crafted hive get a random name. Alt: drop. Answer:

- **FM17** (no row): [crop_yields.md](crop_yields.md) says Fortune is stripped from 77 crop tables, the boot log of run
  r1204w says 71. Rec: the agent counts the tables and fixes whichever is wrong. Alt: leave it. Answer:

## Seasoning, cans and kitchen

- **SE1** (`food/seasoning #12`): level and price for the remaining flavor trades. Rec: same as the butcher's current
  seasonings. Alt: you set them. Answer:
- **SE2** (`food/seasoning #22`): which raw meats can go on the grill? Rec: every raw meat with a cooked form; no extra
  seasoning slots. Alt: steaks and chops only. Answer:
- **SE3** (`food/seasoning #23`): which foods take the barbecue sauces? Rec: every plain cooked meat and patty. Alt:
  skewers only, as now. Answer:
- **CK2** (`cans/canning #1`): target food values for meal, pie, feast, drink and hazard cans. Rec: wait for the
  Raspberry Pie food value pass, then follow it. Alt: you set them now. Answer:
- **CK3** (`cans/canning #8`): design of automated canning. Rec: the agent proposes a Create line that fills cans from a
  depot. Alt: hand canning only. Answer:
- **CK4** (`cooking/kitchen #11`): where do kitchen decorations (grinder, pots, pans, silverware) come from? Rec: pin
  until you find a mod or art. Alt: name a source. Answer:
- **CK5** (`oven #8`): build the large industrial oven (2x2 or 3x3)? Rec: pin until the normal oven's recipes are
  finished. Alt: build now. Answer:

## Hearth and Harvest, Hostile Delight, Creative Delight

- **HH2** (`largecontent/mod-additions #55`): which birds can be plucked, and how fast? Rec: every bird that drops
  feathers, at the chicken's rate. Alt: name them. Answer:
- **HH3** (`largecontent/mod-additions #57`): a water trough speeds up baby growth by about 20 %. How much should it be?
  Rec: 50 %. Alt: 100 %. Answer:
- **HH5** (`hearth-and-harvest #8`): the row holds two things: a suspected crow item duplication (its title; not
  reproduced, SQ-HH-439 passed twice) and a crow nest rate of about 1 in 10 forest chunks against your 1 in 6. Rec:
  retitle the row to the nest rate and drop the duplication suspicion. Alt: close it and give the nest rate its own row;
  or close it and accept 1 in 10. Answer:
- **HH4** (`largecontent/mod-additions #60`): should villages inside meta structures get crow nests on their roofs?
  `RoofNests.java` only accepts `#minecraft:village`, so they may get none (not proven). Rec: yes. Alt: leave them out.
  Answer:
- **HD1** (`largecontent/mod-additions #51`): which greens can replace fern in the Candied Salad? Rec: anything the pack
  tags as a salad ingredient. Alt: cabbage leaf and dandelion only. Answer:
- **HD2** (`hostile-delight #1`): which endermite meats stay? Pick from the [sheet](endermite_foods_sheet.png) (local
  file). Rec: End's Delight's raw and dried meat. Alt: Hostile Delight's pair. Answer:
- **HD3** (`largecontent/mod-additions #6`): how much XP does Ender Cream give? You want a flat amount. Rec: the agent
  breaks down its recipe cost with a proposed amount. Alt: you name it. Answer:
- **HD4** (`largecontent/mod-additions #6`): does the Magical Butter Cookie stay? Pick from the
  [sheet](end_cookies_sheet.png) (local file). Rec: remove it. Alt: keep. Answer:
- **CD1** (`creativedelight/members #34`): Chef's Delight, Applied Cooking, KubeJS Delight and Engineer's Delight are
  still separate jars. Fold them into Creative Delight? Rec: leave them separate. Alt: fold in those whose license
  allows it. Answer:
- **CD2** (`creativedelight/members #6`): which guardian foods merge between Ocean's Delight and Oceanic Delight? Rec:
  the agent lists the pairs first. Alt: merge nothing. Answer:
- **CD3** (`creativedelight/framework #5`): close the question of which quality-of-life switches the config has? Rec:
  yes, the built list is final. Alt: review the list. Answer:

## Art or palettes from you

OJ3 pizza textures (`baking/baked-goods #20`); OJ4 dessert cookware, muffin textures, batter uses and non-food plates
(`baking/baked-goods #36`, `#2`, `dishes/ingredients #7`, `placeable-food #1`); OJ8 smoothie sprites (`sweets #10`).

## Asked in another doc

T-OJ1 (only the cachalot blubber drop is still unruled; owner 2026-12-05: asked as one round here). T-OJ2, T-OJ5 and
BUG-D4 were answered 2026-12-05, see [plan_1.3.1.md](plan_1.3.1.md) section 0.1.
