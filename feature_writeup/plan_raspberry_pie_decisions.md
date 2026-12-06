<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Raspberry Pie: open decisions

**Type:** decisions doc for [plan_raspberry_pie.md](plan_raspberry_pie.md). Only questions still waiting on the owner.

Answer by id in chat ("RP-D2 rec, FV1 alt") or after `Answer:`; "rec" takes the recommended option. An answered item becomes
a ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes. Every recommendation is an agent proposal.

## Answer first

- Decision **PL-1** (`food-tuning #70` to `#72`): does Raspberry Pie 2.0.0 (XP from new foods, plan section 3) ship in pack 1.3.1? Rec:
  its own update after 1.3.1. Alt: in 1.3.1 with the other Raspberry Pie steps. Answer:

## Raspberry Pie screens (1.3.1)

- **RP-D1** (`raspberry-pie-publish #40`): how should the ladder view show 5 or more unlocks on one point? Four become a 2x2
  block. Rec: 5 and 6 fill a block 2 wide and 3 high from the bottom; from 7 on, the last cell says "+N". Alt: a third
  column; 5 as 2x2 with one above. Answer:
- **RP-D2** (`raspberry-pie-publish #41`): new diversity levels on the vanilla ladder. Rec: Jump Boost 1, Luck 3.5, Night
  Vision 5, Water Breathing 5, Speed 8.8, Haste 12.8, Strength 17.1, Regeneration 10 as an unlock and 21.5 as a permanent
  buff. Alt: you give the levels. Answer:
- **RP-D3** (`raspberry-pie-publish #43`): your note says the effect window lines up left of the inventory, and can no longer
  be moved once the inventory closes. Is that what you want, or a bug? Rec: what you want, so it gets built that way. Alt: a
  bug; the window stays where you drag it and stays movable. Answer:
- **RP-D4** (`raspberry-pie-publish #47`): bread icon for the Adjustment entry. Rec: the vanilla bread sprite, no new texture
  file. Alt: another bread. Answer:
- **RP-D5** (`raspberry-pie-publish #50`): which texture and palette for the inside of the Liquid Diet Log? No recommendation;
  candidates are Apple Pie's book background or your own art. Its overview page: rec "Drinks tasted: N of M", the last drink
  and counts per type; alt the count only. Answer:
- **RP-D6** (`raspberry-pie-publish #46`): you saw no effect hover tips in the selection screens, but the code has short ones.
  Rec: the agent looks in game first, then adds the full effect description. Alt: the short ones are enough. Answer:
- **RP-D7** (`raspberry-pie-publish #48`): which sorts on the not-eaten pages of the Food Dictionary? Rec: all the not-eaten
  sorts. Alt: only food, saturation, diversity and custom. Answer:
- **RP-D8** (`raspberry-pie-publish #51`): diet effects in the creative inventory. Rec: check the pack first, then show the
  Raspberry Pie window there too. Alt: show them in the normal effect list in creative. Answer:
- **RP-D9** (`raspberry-pie-publish #52`): permanent and timed effects in the inventory. Rec: two rows of small icons, permanent
  on top. Alt: keep the two columns, closer together; or the note meant the Raspberry Pie window. Answer:

## Effects

- **EF1** (`food-tuning #68`): Steady also stops slime from slowing you. Rec: remove that, so Steady is only about slipping.
  Alt: Steady stops every slowdown from the block under you. Answer:

## Food values

- **FV1** (`food/types-and-tuning #3`): golden foods have 2x and gilded foods 4x the hunger of their source. The two golden cakes,
  glistering melon slice, golden moss clump, nutritional bar and golden coffee beans do not follow this yet. Rec: they follow
  it. Alt: they keep their values. Answer:
- **FV2** (`food/types-and-tuning #8`): soup values. Rec: 1.5x the hunger of the ingredients, between 6 and 14; Bayberry Soup
  becomes a drink and keeps its values. Alt: another factor. Answer:
- **FV3** (`food/types-and-tuning #9`): the seven meat cultures are not edible. Rec: 1 hunger with an 80% chance of Hunger for
  30 s, and the Cooking Pot makes 2 instead of 3. Alt: they stay inedible. Answer:
- **FV4** (`food/types-and-tuning #19`): skewer values other than lamb and rabbit. Rec: cooked 1.2x the hunger of the ingredients,
  raw half of that. Alt: you set them. Answer:

## Food effects

- **FE1** (`food/types-and-tuning #18`): an extra effect on high-value meals. Rec: one mild level I effect per food family for 60 to
  120 s, such as Haste for pasta and Strength for roasts. Alt: you name the meals. Answer:
- **FE2** (`food/types-and-tuning #20`): short effects on seafood and sushi. Rec: the agent drafts a list from the original
  chopsticks effects (Water Breathing, Dolphin's Grace, Speed and others) and you mark it. Alt: you name the foods. Answer:
- **FE3** (`food/types-and-tuning #24`): your draft table of golden food effects ([golden_food.md](golden_food.md) section 9) has no
  gilded row for sweets and meals. Rec: you fill in the two rows. Alt: the agent proposes them; or drop the plan. Answer:
- **FE4** (`food/types-and-tuning #25`): pickles, sauces, jars and a few drinks have neither Comfort nor Nourishment and were to get
  another effect ([comfort_nourishment.md](comfort_nourishment.md) 11.7). Which? Rec: none, and the row closes. Alt: you name
  one per group. Answer:

## Food families and crates

- **FF1** (`food/types-and-tuning #13`): questions D1 to D4 in [food_families.md](food_families.md) 4.2: the proposed recipe rules,
  the family list, sandwich bread shapes, foods without a family. Rec: accept all as drafted. Alt: go through them one family
  at a time. Answer:
- **FF2** (`food/types-and-tuning #17`): which golden foods get a crate? Rec: beetroot, sweet berries, glow berries, melon slice,
  chorus fruit and dried kelp; the crate art comes from you. Alt: another list. Answer:

## Close these rows?

- **CL1** (`raspberry-pie-publish #34`): the ladder redesign. Your list was deleted and is gone, and the pack ladder already has
  stat increases, permanent effects and unlocks as separate sets. Rec: close. Alt: you write the list again. Answer:
- **CL2** (`food-tuning #16`): raise the diversity of certain foods. The diversity table now sets every food. Rec: close. Alt: you
  name the foods. Answer:
- **CL3** (`food-tuning #31`): golden milk left an effect behind. Golden milk was removed on 2026-11-22. Rec: close. Answer:
- **CL4** (`food-tuning #69`): the food questions left over from an earlier round. They are now here and in
  [plan_food_farming_decisions.md](plan_food_farming_decisions.md). Rec: close. Answer:
