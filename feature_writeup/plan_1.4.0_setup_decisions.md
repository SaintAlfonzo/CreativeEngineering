<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 setup: open decisions

**Type:** decisions doc for [plan_1.4.0_setup.md](plan_1.4.0_setup.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

The planning questions are rulings S1 to S26 in the plan. The run adds its new questions here.

## Questions

**Q1. Continued growth on fruit trees (`alcohol/vineryport #28`).** The code check found nothing in Vinery or in our jars
that makes a grown tree grow again: a sapling places one whole tree, and the leaves only ripen fruit. Test SQ-VN-24
([run doc](testing/scratch_run_2026-12-24.md)) confirms it: 51 logs and 1,926 leaves before and after about 27,000 ticks. So there is no "current speed" to slow down (your
2026-12-22 answer), and continued growth would be a new feature.

- a. Close the row; trees stay the size they were placed at. (rec, and what the pack does now)
- b. Build it as your 2026-11-22 ruling describes: a switch per tree, growth speed and largest size in the config, on for
  fruit trees only, sapling drops lowered by 75%. Needs: which trees count (Vinery's apple and cherry only, or every fruit tree
  in the pack), and the days between two growth steps.
- c. It was something else you saw: name the tree and place, and it is looked at there.

Answer:

**Q2. Whale oil from a cauldron (`dairy-fats-and-batter #4`).** The shared cauldron helper is built and the sap and salt
cauldrons use it. A whale oil cauldron needs a boiling cauldron block with its own picture, and three values nobody has
set. The Cooking Pot recipe makes whale oil today.

- a. Keep the Cooking Pot as the only route and close this part. (rec)
- b. Build it: give the blubber per cauldron, the boiling time and the bottles it yields, and the picture to use.

Answer:

**Q3. Young crop speeds: keep them at this cost? (`blockrunner #23`, ruling S23.)** S23 keeps them only if the cost is within noise.
Measured twice on the server (SQ-BR-110), one tick of a mob standing in a young wheat field:

| Run | Speeds off | Speeds on | Difference |
|---|---|---|---|
| 1 | 544 ns | 612 ns | 68 ns (13%) |
| 2 | 566 ns | 653 ns | 86 ns (15%) |

The same case moves by 20 to 40 ns between two runs, so the cost is small but above that. 100 mobs in young crops at once
cost about 0.009 ms of a 50 ms tick. The feature is built and on.

- a. Keep it. (rec: the cost is far below anything a player or a tick report can show)
- b. Take it out: young crops go back to no slowdown until they are grown.

Answer:

**Q4. Refresh the food diversity table and the food diary list?** A test run of all 69 generators on 2026-12-25 found two player-visible
tables behind the recipes. Neither is changed yet.
- Diversity values (`tools/food_diversity.py`, last written 2026-12-10): 249 foods change and 46 new foods get a value. Largest moves:
  cookies 2.2 -> 1.0 (Gingerbread Man 0.7), Kebab Wrap 3.2 -> 2.3, Golden Pumpkin Pie 3.5 -> 4.6, Strawberry Scones 1.1 -> 1.8.
- Drinks left out of the Apple Pie food diary (`tools/gen_sol_drink_blacklist.py`): 19 smoothies and lemonades, Hot Cocoa and Strong Hot
  Cocoa join the other 162 entries, Ghast Brew leaves. Best answered with L1, which decides which of these drinks still feed you.
- Recommendation: take the diversity values as computed; take the drink list after L1.

Answer:

**Q5. Distant Horizons threads: 3 or 1?** `config/DistantHorizons.toml` ships `numberOfThreads = 3` since the 1.3.0 commit (2026-12-02);
[perf.md](perf.md) and the backup copy in `configs_edited/` still say 1, the value picked on 2026-10-27 for less load. Measured on an idle server
with 3 threads: 4.9 ms per tick (limit 5.5), server generation is off, so the value matters mostly for players' own machines: 3 builds the far
view faster, 1 leaves more of the processor to the game. Default until answered: 3 stays, nothing changed.

Answer:

## Lists to mark

Six lists (ruling S4: nothing is cut, built or changed until marked). Each line has the value now, a proposed value and
the reason. Answer per list: "L1 rec" takes every recommendation; "L1 rec except <ids>: <value>" changes single lines; or
fill the `mark` column in the file (an empty mark after "rec" means the recommendation).

### L1 Drinks: hunger and saturation (`brewin-port #4`)

[drinks.csv](audits/2026-12-24/drinks.csv), 201 drinks, as "hunger / saturation" (hunger 2 = one shank). Recommendation: 42 drinks keep
hunger (milkshakes, hot chocolate, milk teas and nut milk at 2 / 0.8; smoothies and hot cocoa at 1 / 0.4; honey; the two
egg nogs at 1 / 0), 87 lose it (49 alcoholic drinks, juices, teas, lemonades, sodas), 72 have none already. The file is
sorted in that order, so only the first 42 lines need a close look.
Apple Pie food variety barely changes: 86 of the 87 are already left out of the food diary (Ghast Brew is the other one).

Answer:

### L2 Block states (`performance-and-server #29`)

[block_states.csv](audits/2026-12-24/block_states.csv), 50 groups (2,268 blocks, 119,117 of the pack's 763,791 states), biggest first;
block ids per group in [block_states_ids.csv](audits/2026-12-24/block_states_ids.csv). Your marks of 2026-12-09 are built (613 blocks
gone, checked in the 2026-12-23 dump). Recommendation: cut 7 groups (168 blocks, 29,132 states): ReDeco chairs, the
Create: Dreams & Desires stone walls, the Design n' Decor castle walls, smoked wood furniture (already ruled, not built)
and the duplicates of Twigs, Architects Palette and Design n' Decor; keep the rest. The gain is small, about 0.4 s of
world join, and each jar needs its own registration code. The furniture is taste; the chairs:
[acacia chairs](renders/block_cut/another_furniture_acacia_chair.png) (left Another Furniture, right ReDeco; the magenta
middle is Handcrafted, which the icon tool cannot draw). All furniture sheets:
[block_state_cut_list.md](block_state_cut_list.md).

Answer:

### L3 Alex's Mobs tick cost (`mobs/tweaks #17`)

[alexs_mobs.csv](audits/2026-12-24/alexs_mobs.csv), 26 lines from 1,715 recordings; for scale, a cow costs 21 us a tick, a zombie 59, a
villager 214. Recommendation: six code changes (elephant, gorilla and leafcutter ant herd following, which retries a
failed path every tick; grizzly beehive search; sugar glider wall check; the pupfish pool search) and no spawn cuts.
Three mobs (hammerhead, tarantula hawk, laviathan) are measured first, and 21 mobs appear in no recording.

Answer:

### L4 Feature tests (`tooling/generators-and-tests #8`)

[feature_tests.csv](audits/2026-12-24/feature_tests.csv), 28 features. The list of 2026-10-28 was only in the chat and is in no file, so
this one is rebuilt from the code and from what the scratch rows and offline tests name today. Recommendation: build 6
(pack version check, player settings screen, wrench menu, lunchbox recipes, backpack skins, ancient corpse config), skip
or drop 22.

Answer:

### L5 Performance scenarios (`pack/server #35`)

[perf_scenarios.csv](audits/2026-12-24/perf_scenarios.csv), 47 scenarios (C01 to C28 and W01 to W28 without the vetoed ones).
Recommendation: build 15 as 10 scenarios (crops with the season flip, a villager village with trades and a raid, cooking
table opens, hoe harvest, failed pot recipes, crafting menus, tree and vein felling, Lootr opens, dimension teleports,
weathering), skip 12, drop 20 that recordings or the stress rows already answer.

Answer:

### L6 Recipe variants (`merges/dishes #15`)

[recipe_variants.csv](audits/2026-12-24/recipe_variants.csv), 50 lines; recipe ids per line in
[recipe_variants_ids.csv](audits/2026-12-24/recipe_variants_ids.csv). Recommendation: fold 42 lines, 413 recipes into 183 (282 of them
are canned food, which become 125), and keep 8 where the variants are different fluids, effects or production lines.

Answer:
