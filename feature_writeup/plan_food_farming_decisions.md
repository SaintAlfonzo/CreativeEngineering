<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Food and farming: open decisions

**Type:** decisions doc for [plan_food_farming.md](plan_food_farming.md). Only questions still waiting on the owner.

Answer by id in chat ("DI1 rec, FM3 alt") or after `Answer:`; "rec" takes the recommended option. An answered item
becomes a ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes. Every recommendation is an
agent proposal.

Raspberry Pie questions (food values, diversity, the Diet Log) are in
[plan_raspberry_pie_decisions.md](plan_raspberry_pie_decisions.md).

## Answer first: rulings that disagree, or one answer that unblocks several rows

OC1, WC1, HH1 and CK1 were answered 2026-12-05 (owner); rulings in [plan_1.3.1.md](plan_1.3.1.md) section 0.1.

## Baking, dishes and ingredients

- **DI2** (`dishes/ingredients #31`): what goes into glowing sauce, and what is it for? Rec: glow berries as the second
  ingredient, used as a sauce flavor only. Alt: also a fluid with a technical use. Answer:
- **DI3** (`dishes/ingredients #37`): chopped beetroot, carrot, tomato and apple: also a chopped onion, or the prepared
  onion the pack has? Rec: use the prepared onion. Alt: a new chopped onion. Answer:
- **DI7** (`dishes/meals #20`): which feasts can be cooked in the oven? Rec: roasted and baked ones only, hoglin first;
  soups and stews stay in the pot. Alt: every feast in both. Answer:
- **DI15** (`merges/dishes #16`): which item merges should also convert items for players who run the original mods?
  Rec: none until a jar that needs it is published. Alt: every merge now. Answer:

## Ocean, pickles and drinks

- **OC3** (`dishes/ocean #10`): the shrimp trap. Rec: drop it unless you have a design in mind. Alt: a placeable trap in
  water with bait. Answer:
- **DR1** (`food/drinks #11`): fruits for the bottled soda line. Rec: cherry, lemon, orange and grape. Alt: cherry only.
  Answer:
- **DR2** (`food/drugs #1`): how should smoking tolerance work? Rec: each smoke within a day shortens the good effects
  and adds Nausea, and it resets after a day without. Alt: no tolerance, only a smoke limit. Answer:

## Farming

- **FM2** (`farming/crops #43`): storage blocks for produce. Rec: berries in sacks, other fruit and vegetables in
  crates. Alt: crates for all. Answer:
- **FM4** (`farming/crops #10`): smaller growth stages for melons and pumpkins? Rec: drop; it needs new models for
  little gain. Alt: build once you pick models. Answer:
- **FM7** (`farming/crops #26`): recolor Rich Soul Soil so it reads as a step in the soul soil chain? Rec: no. Alt: yes,
  with a palette from you. Answer:
- **FM10** (`farming/composting #7`): which cutting recipes drop peel or rind? Rec: melons and citrus only, for the
  composter, no fertilizer. Alt: every fruit, plus a watering can fertilizer. Answer:
- **FM11** (`farming/composting #8`): a compost upgrade for Sophisticated Backpacks? You asked for a check first, which
  is not done. Rec: the agent checks, then asks. Alt: drop. Answer:
- **FM14** (`wild-crops #13`): you wanted existing Nether crops to behave like wild crops. Which ones? Rec: leave this
  out and build only the pepper vine. Alt: name them. Answer:
- **FM15** (`wild-crops #12`): what is the "underground wood crop"? Rec: drop it unless you remember the idea. Alt:
  describe it. Answer:
- **FM16** (`mobs/bees #2`): design of the anchored bee hive. Rec: bees that die respawn in their hive the next day, and
  bees in a crafted hive get a random name. Alt: drop. Answer:

- **FM18** (`farming/wild-crops #1`): exact rates for the rulings in plan 4.22, as inside-biome attempts per 1000
  chunks. Rec: pumpkin 83, broccoli and cauliflower 33, garlic 10, tea 67, morel / inky cap / colonies a quarter of now,
  mint 16, the five rare trees 25, rice and corn about 6 per 1000 world-wide (inside 200 and 91), sugar cane rivers 83
  with beaches and swamps unchanged at 1000. Jungle rivers: rice and cane at 167 in the jungle biomes and
  `terralith:warm_river`; plain `minecraft:river` stays at 83. Alt: rice and corn 68 inside (4x carrot); a placement
  check for a jungle next to the river (Java) instead of the warm river. Answer:
- **FM17** (no row): [crop_yields.md](crop_yields.md) says Fortune is stripped from 77 crop tables, the boot log of run
  r1204w says 71. Rec: the agent counts the tables and fixes whichever is wrong. Alt: leave it. Answer:

## Seasoning, cans and kitchen

- **SE3** (`food/seasoning #23`): which foods take the barbecue sauces? Rec: every plain cooked meat and patty. Alt:
  skewers only, as now. Answer:
- **CK4** (`cooking/kitchen #11`): where do kitchen decorations (grinder, pots, pans, silverware) come from? Rec: pin
  until you find a mod or art. Alt: name a source. Answer:
- **CK5** (`oven #8`): build the large industrial oven (2x2 or 3x3)? Rec: pin until the normal oven's recipes are
  finished. Alt: build now. Answer:

## Hearth and Harvest, Hostile Delight, Creative Delight

- **HH2** (`largecontent/mod-additions #55`): which birds can be plucked, and how fast? Rec: every bird that drops
  feathers, at the chicken's rate. Alt: name them. Answer:
- **HH3** (`largecontent/mod-additions #57`): a water trough speeds up baby growth by about 20 %. How much should it be?
  Rec: 50 %. Alt: 100 %. Answer:
- **HH4** (`largecontent/mod-additions #60`): should villages inside meta structures get crow nests on their roofs?
  `RoofNests.java` only accepts `#minecraft:village`, so they may get none (not proven). Rec: yes. Alt: leave them out.
  Answer:
- **CD1** (`creativedelight/members #34`): Chef's Delight, Applied Cooking, KubeJS Delight and Engineer's Delight are
  still separate jars. Fold them into Creative Delight? Rec: leave them separate. Alt: fold in those whose license
  allows it. Answer:
- **CD3** (`creativedelight/framework #5`): close the question of which quality-of-life switches the config has? Rec:
  yes, the built list is final. Alt: review the list. Answer:

## Art or palettes from you

OJ3 pizza textures (`baking/baked-goods #20`); OJ4 dessert cookware, muffin textures, batter uses and non-food plates
(`baking/baked-goods #36`, `#2`, `dishes/ingredients #7`, `placeable-food #1`); OJ8 smoothie sprites (`sweets #10`).

## Asked in another doc

T-OJ1 (only the cachalot blubber drop is still unruled; owner 2026-12-05: asked as one round here). T-OJ2, T-OJ5 and
BUG-D4 were answered 2026-12-05, see [plan_1.3.1.md](plan_1.3.1.md) section 0.1.
