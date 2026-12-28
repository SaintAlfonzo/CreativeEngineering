<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Food and farming plan (2026-12-04)

**Type:** plan ([layout.md](todo/layout.md) type b). The one running record for food, cooking, farming and Creative
Delight. Row status and text stay in `todo.csv`.

Rows: `python3 tools/todo.py find --plan plan_food_farming.md --open`. Open decisions:
[plan_food_farming_decisions.md](plan_food_farming_decisions.md).

**Not in this plan:** everything Raspberry Pie (food values, diversity, the Diet Log, its publish; the Food Tuning
family): see [plan_raspberry_pie.md](plan_raspberry_pie.md). Alcohol, and the food rows that
[plan_1.3.1.md](plan_1.3.1.md) owns, stay where they are.

**Testing rows** are here only when an older plan named them; the rest are found by family. They need runs, not work.

**Ruling ids** are the old ids with a prefix per source plan: `R12` of the food batch is `FB-R12`. Rulings of the dated
fix plans not listed in section 4 are in their rows' `decisions` field.

## 1. Order

186 rows are not built or not finished. The order is an agent default.

| Step | Work | Rows | Waits on |
|---|---|---|---|
| 1 | Bugs and failed tests (section 2.1) | 5 bug rows, plus failures on built rows | nothing |
| 2 | Rows with no open question (1.1), by subject from the top | 81 | nothing |
| 3 | Rows with an open question (1.2) | 61 | the decisions doc |
| 4 | Rows waiting on art or a palette (1.3) | 20 | owner |
| - | Pinned (section 6) | 18 | owner |

### 1.1 No open question

Read the row first: some old rows are short notes.

| Subject | Rows |
|---|---|
| Baking and sweets | `baking/baked-goods #1`, `#4`, `#5`, `#6`, `#7`, `#8`, `#10`, `#13`, `#14`, `#17`, `#34`, `#38`; `baking/sweets #1`, `#2`, `#4`, `#7`; `breads-and-dough #1`, `#2`; `cakes-and-pies #1`; `dishes/jams #3`; `merges/baking #1` |
| Dishes and ingredients | `dishes/meals #6`, `#10`, `#13`, `#35`, `#37`, `#61`; `dishes/pickles-and-ferments #2`, `#9`; `meals #70`; `merges/dishes #5`, `#8`, `#15`; `pickles-and-ferments #18`, `#19` |
| Drinks and drugs | `drinks #19`; `food/drinks #7`, `#18` |
| Farming | `farming/crops #3`, `#22`, `#50`; `farming/wild-crops #4`, `#10`; `flowers #7`; `fruit #5`; `trees #8`, `#9`; `wild-flowers #2` |
| Hearth and Harvest | `largecontent/mod-additions #61`, `#64`, `#73` |
| Hostile Delight | `largecontent/mod-additions #43`, `#44`, `#45`, `#50` |
| Vintage Delight, mod updates | `ports/vintageport #6` |
| Kitchen, oven, cans | `canning #23`; `cans/canning #10`, `#19`, `#20`; `cooking/oven #6`, `#7`; `kitchen #42`, `#43` |
| Seasoning, placeable food, textures | `food/placeable #2`, `#3`, `#4`, `#7`; `food/seasoning #5`, `#19`; `placeable-food #2`, `#3`; `seasoning #29`; `textures/food #5` |
| Creative Delight | `creative-delight-members #3`; `creativedelight/framework #4`, `#6`, `#11`; `creativedelight/members #2`, `#45`, `#53` |

### 1.2 Open question

The id in brackets is the question in the decisions doc; "1.3.1" means it is asked in the 1.3.1 decisions doc.

| Subject | Rows |
|---|---|
| Baking and sweets | `cakes-and-pies #2` (BK1) |
| Dishes and ingredients | `dairy-fats-and-batter #2` (1.3.1); `dish-merges #1` (DI1); `dishes/ingredients #22` (DI4); `dishes/ingredients #30` (DI5); `dishes/ingredients #31` (DI2); `dishes/ingredients #37` (DI3); `dishes/meals #14` (DI10); `dishes/meals #15` (DI13); `dishes/meals #20` (DI7); `dishes/meals #21` (DI8); `dishes/meals #24` (DI11); `dishes/meals #29` (DI9); `dishes/meals #66` (DI12); `dishes/ocean #10` (OC3); `dishes/ocean #13` (OC1); `dishes/ocean #6` (OC2); `dishes/pickles-and-ferments #5` (PK1); `ingredients #45` (DI6); `meals #68` (DI14); `merges/dishes #10` (DI1); `merges/dishes #13` (DI1); `merges/dishes #16` (DI15); `ocean-foods #1` (OC1); `pizza-pasta-and-pancakes #1` (BK2) |
| Drinks and drugs | `food/drinks #11` (DR1); `food/drugs #1` (DR2) |
| Farming | `farming/composting #2` (FM9); `farming/composting #7` (FM10); `farming/composting #8` (FM11); `farming/crops #10` (FM4); `farming/crops #14` (FM6); `farming/crops #16` (FM8); `farming/crops #25` (FM5); `farming/crops #26` (FM7); `farming/crops #43` (FM2); `farming/crops #44` (FM1); `farming/crops #45` (FM3); `farming/crops #56` (1.3.1); `farming/wild-crops #1` (FM12); `farming/wild-crops #2` (FM13); `farming/wild-crops #3` (WC1); `mobs/bees #2` (FM16); `wild-crops #12` (FM15); `wild-crops #13` (FM14) |
| Hearth and Harvest | `largecontent/mod-additions #55` (HH2); `largecontent/mod-additions #57` (HH3); `largecontent/mod-additions #59` (HH1) |
| Hostile Delight | `largecontent/mod-additions #51` (HD1); `largecontent/mod-additions #6` (HD3, HD4) |
| Kitchen, oven, cans | `cans/canning #1` (CK2); `cans/canning #8` (CK3); `cooking/kitchen #11` (CK4); `cooking/oven #2` (CK1); `oven #8` (CK5) |
| Seasoning, placeable food, textures | `food/seasoning #12` (SE1); `food/seasoning #22` (SE2); `food/seasoning #23` (SE3) |
| Creative Delight | `creativedelight/framework #5` (CD3); `creativedelight/members #34` (CD1); `creativedelight/members #6` (CD2) |

### 1.3 Waiting on owner art or a palette

Parts of some rows can be built before the art arrives. The list of missing art is
[art_needed_2026-11-22.csv](texture_sources/art_needed_2026-11-22.csv).

| Subject | Rows |
|---|---|
| Baking and sweets | `baking/baked-goods #2`, `#12`; `sweets #10` |
| Dishes and ingredients | `dishes/ingredients #9`, `#39`; `dishes/meals #33`; `dishes/pickles-and-ferments #16` |
| Drinks and drugs | `food/drugs #2` |
| Farming | `farming/crops #33`, `#46`; `mobs/nests #3` |
| Hearth and Harvest | `hearth-and-harvest #1` |
| Kitchen, oven, cans | `textures/food #1` |
| Seasoning, placeable food, textures | `food-textures #1`; `food/seasoning #20`; `textures/food #2`, `#6`, `#9`, `#11`; `textures/merges #10` |

### 1.4 Moved from the other jars plan (2026-12-05)

From [plan_combined_other_jars.md](old_plans_need_execute/plan_combined_other_jars.md). Hearth and Harvest rulings: section 4 and
[hearth_and_harvest.md](hearth_and_harvest.md).

| Subject | Rows |
|---|---|
| Hearth and Harvest, crows | `blocks/new #19`, `#21`, `#22`; `gameplay/misc #17`; `largecontent/mod-additions #10`; `locate #6` |
| Botany Pots | `largecontent/mod-additions #35` |

## 2. Holes

### 2.1 Bugs and failed tests

| Row | Test | What is wrong |
|---|---|---|
| `cooking/kitchen #35` | none | A knife picked up from a cutting board disappears |
| `hostile-delight #4` | SQ-W4D-08 | Two roll recipes fail to load; the Guardian Roll recipe of `largecontent/mod-additions #50` replaces one |
| `hostile-delight #5` | SQ-W3G-06 | Instant Damage with Collapsing takes 9 health, 6 expected |
| `wild-crops #14` | SQ-W3D-13 | Five biomes have no wild crops and the boot warns about them (WC1 answered 2026-12-05; still failing in r1208fr) |
| `creativedelight/members #1`, `#37` | SQ-VTD8-03 | A batch gave 5 pickles, 15 wanted |
| `watering-and-soil #1` | SQ-HH-1608 | The iron watering can misses the clicked column |
| `largecontent/mod-additions #21` | RSP-02 | Wrong number of recipes (last seen 2026-11-28) |
| `largecontent/mod-additions #71` | SQ-HH-307 | Wild mums: 3 found, 8 expected |
| `mod-updates #1` | SQ-LGM-07 | Omurice drops both the block and the bowl |
| `mod-updates #5` | SQ-ROLL-11 | The game is right (MR-3: the golden roll is always edible). Correct ROLL-25 in roll_delight.md and the test |

Not product bugs: SQ-EDL-03 (`largecontent/mod-additions #28`, void pepper no longer spreads, owner 2026-11-23),
SQ-DNR-E-02 (`creativedelight/framework #3`, the search for an End House timed out) and SQ-VTD9-01 (`ports/vintageport
#14`, the test needs a rewrite).

### 2.2 Rulings that replaced each other

| Subject | Standing ruling |
|---|---|
| Guardian Soup | Removed (2026-11-25), not built as in OR-D13 |
| Cake paste | Removed (2026-11-28). Waffles keep their route: hammered or pressed dough |
| Kebab Wrap and Sandwich | Dropped (MR-4) and removed; `dishes/meals #47` and `#48` closed |
| Vinegar | 3 apple mash or apple jam, mushrooms as the enzyme (SF-R9) |
| Sushi medleys | Pinned, after "execute" the same day |
| Scythes | Pinned (2026-11-24) |

### 2.3 Rows that overlap

Build these together, or fold one into the other.

- Burgers: `dish-merges #1`, `merges/dishes #10`, `#13`.
- Watering can textures: `farming/crops #33`, `#46`.
- Butter: `dishes/ingredients #15`, `#42`.
- Cheese aging: `dishes/ingredients #9`, `pickles-and-ferments #19`.
- Fugu and Toxin: `dishes/ocean #13`, `ocean-foods #1`.

## 3. Constraints

- All food code goes into Creative Delight, in the folder of the mod it changes.
- Food values follow the food families; a dish gets its own value only by ruling. Value passes belong to Raspberry Pie.
- Textures come from the owner or human art (texture rule in CLAUDE.md).

How built features work: [creative_delight.md](creative_delight.md), [food.md](food.md),
[food_families.md](food_families.md), [oven.md](oven.md), [crops.md](crops.md), [seasonings.md](seasonings.md),
[hearth_and_harvest.md](hearth_and_harvest.md), [hostile_delight.md](hostile_delight.md).

## 4. Owner rulings

Copied from the old plans; built and unbuilt alike. Class and source columns are left out.

### 4.1 Food batch 2026-11-19

From [plan_food_batch_1119.md](old_plans_need_execute/plan_food_batch_1119.md).

- **FB-R1**: `dishes/meals #27` Tropical Pizza "needs to be added, use cheese pizza texture, pineapple slices and cooked
  bacon" -> New pizza block like Vintage's cheese pizza, textures copied from it; recipe top row pineapple slice, cooked
  bacon, pineapple slice, then 3 cheese, then dough, tomato sauce, dough (2026-11-19)
- **FB-R2**: `dishes/meals #5` "4 servings x 2 (add recraft from 8 slices too)" -> All 5 pizzas (cheese, meat, vegan,
  Supreme, Tropical): 4 bites, each bite cut gives 2 slices; knife cut and loot give 8; 8 slices in a ring recraft one;
  the 2x2 recrafts are removed (2026-11-19)
- **FB-R3**: `food/seasoning #3` "+2 saturation for now" -> The mechanic is renamed **Flavor** everywhere (player text,
  docs, code, NBT, config). Two kinds: **Seasoning** (a dust) and **Sauce**. Every flavor except Grilled gives +2
  saturation (replaces its nutrition/heal value). Grilled adds configurable flavor slots (default 2). Pairs garlic +
  onion, salt + pepper, sugar + ghost pepper give 5 saturation together (an extra 0.5 per flavor) when both are on an
  eligible food (2026-11-19)
- **FB-R4**: Flavor rename: old seasoned foods -> Dropped: no read of the old `Seasonings` NBT key; pre-rename seasoned
  foods become plain food (2026-11-19)
- **FB-R5**: Sauces from existing items -> New sauce flavors: End's Delight chorus sauce, Hostile Delight glowing sauce
  and ardent sauce, Vintage relish. The three Barbeque's Delight sauces are sauces. Tomato sauce and apple sauce are not
  (2026-11-19)
- **FB-R6**: Seasoning items -> Current items stay seasonings for now (whole onion, garlic). New milled powders: onion
  powder, garlic powder, ghost pepper powder (separate from Barbeque's chili powder). Textures: palette swap of the
  Barbeque's Delight chili powder sprite, palette from each crop's sprite, owner confirms the palettes (2026-11-19)
- **FB-R7**: Pepper powder source -> Stays trade-only (butcher) for now; sources belong to `food/seasoning #12`
  (2026-11-19)
- **FB-R8**: `baking/baked-goods #19` "double the main filling" -> Brewin' quiches (meat, fungus, greens) take 2
  filling; zucchini quiche stays at 2 cooked zucchini (counts as doubled; the oven recipe has 6 slots) (2026-11-19)
- **FB-R9**: `baking/baked-goods #21` "skip retexture for now" -> This batch: renames (Lasagna Pan -> Lasagna, Horror
  Lasagna -> Crimson Lasagna) and cheese rules only (Lasagna: milk -> any cheese except Scarlet; Crimson: Scarlet
  cheese). Recipes stay in the cooking pot; the oven move waits for the baking dish (`baking/baked-goods #30`)
  (2026-11-19)
- **FB-R10**: `dishes/meals #54` "does removed onion soup have a placed model? if not, remove this item" -> Plain onion
  soup never existed on 1.19.2 (FD 1.2.4 has none); Display Delight registers an orphan `displaydelight:onion_soup`
  block whose source food is missing. Remove the orphan block; creamy onion soup is already placeable
  (`displaydelight:bnc_creamy_onion_soup`), so the row closes after a check (2026-11-19)
- **FB-R11**: `food/drinks #14` warm drinks family -> No warm drinks family existed. New family `drink/warm`, tea-like
  values (1 hunger, 0.2, always drinkable, stack 32, bottle back), own effects kept; members hot cocoa, strong hot cocoa
  (Respite), Farmer's Delight apple cider (leaves `drink/soda`) (2026-11-19)
- **FB-R12**: `dishes/ingredients #10` scope -> All four parts this batch: blubber drop and cut to fat; whale oil item
  and fluid; animal fat cooks into cooking oil; seed oil and fish oil. Blubber drops from the Alex's Mobs cachalot whale
  only (2026-11-19)
- **FB-R13**: `dishes/meals #45` other milk-as-cheese recipes -> Also convert: Farmer's Delight sweet berry cheesecake,
  More Delight creamy pastas (chicken cuts, ham, and the Veggies compat copies), Brewin' fiery fondue pot. Mashed
  potatoes keep milk. "Adjust output food values to compensate" for the dearer input (2026-11-19)
- **FB-R14**: `dishes/pickles-and-ferments #14` pickled garlic -> A new pickled garlic item, later, on its own row;
  zucchini and cucumber "pickle into pickles, not a new item" (already true, check only) (2026-11-19)
- **FB-R15**: `dishes/ingredients #40` seed values -> 0.5 hunger = 1 nutrition point. Sunflower seeds and corn kernels:
  1 nutrition, 0.5 saturation points (modifier 0.25). Pumpkin, oat, mixed seeds: 1 nutrition, 0 saturation. Usable in
  recipes like trail mix that need a seed for an edible food (an edible-seed tag) (2026-11-19)
- **FB-R16**: `food/types-and-tuning #6` eggs -> `#forge:eggs` already holds turtle and parrot eggs. Switch Create echo
  cake base and Create Factory cake paste to any egg. Fried egg stays vanilla egg (turtle has its own); dread nog keeps
  the turtle egg (2026-11-19) **The cake paste part is moot: cake paste is removed (`breads-and-dough #1`,
  2026-11-28).**
- **FB-R17**: `dishes/ingredients #33` "veggie list for veggie pasta is good, ensure green bell pepper slice is usable"
  -> Keep `#creativedelight:veggie_noodle_veg`, add `rusticdelight:bell_pepper_slice_green`; rename Cucumber Dough (and
  its block) to Veggie Dough. Recolor texture not in this batch (2026-11-19)
- **FB-R18**: `dishes/meals #5` "eating a pizza from the block gives 2 slices as items" -> Right-click on a placed pizza
  without a knife takes a bite off and gives 2 slice items (no direct eating), for all 5 pizzas (2026-11-19)
- **FB-R19**: `dishes/ingredients #10` "any raw fish and any standard seed can be processed into oils" -> Any raw fish
  -> fish oil; any standard seed (`#forge:seeds`) -> seed oil (cooking oil) (2026-11-19)
- **FB-R20**: A2 Grilled -> Accepted as written: Grilled's flavor slots replace its +2 saturation (2026-11-19)
- **FB-R21**: A3 "compensate" -> Accepted as written: re-derive the outputs' values upward from the new ingredients
  (2026-11-19)
- **FB-R22**: A4 blubber cut -> Accepted as written: a knife cuts a blubber into 2 animal fat (2026-11-19)
- **FB-R23**: A5 Tropical Pizza id -> Accepted as written: the id is in the Vintage member's namespace
  (`vintagedelight:`) (2026-11-19)
- **FB-R24**: Wave E powder textures -> Run `textureswapper/palette_swap.py` on the Barbeque's Delight chili powder
  sprite with each crop's own sprite palette (onion, garlic, ghost pepper); no further confirm (2026-11-19)
- **FB-R25**: `baking/baked-goods #20` pizza value -> A whole pizza is worth 1.5 x its old value; slices, diversity and
  dependent values are updated to match (owner, 2026-11-22)
- **FB-R26**: Flavor leftovers and sugar pair (`food/seasoning #3`) -> Build now: sugar foods for the sugar + ghost
  pepper pair (the agent picks desserts and lists them for review); seasoning leftovers (dill, cream and onion, ice
  cubes, placeable popcorn variants); feast sequenced assemblies (roast chicken, shepherd's pie, honey glazed ham,
  pizza, popcorn; `dishes/meals #5`); cheesecakes (Rustic's three) take a cheese wedge or a milk bottle or bucket; Sweet
  Berry Pie unchanged (owner, 2026-11-22)
- **FB-R27**: R25 pizza slices, food wave report -> Pizza slices at 0.75x each (whole pizza 1.5x a 4-slice one)
  confirmed (owner, 2026-11-22)
- **FB-R28**: R26 sugar + ghost pepper foods -> Build the agent's list (waffles, sweet rolls, Beetroot Brownie) with
  every pancake, the Vegetable Pancake included. Cookies, scones and misc baked goods not yet: the owner gives
  exemptions from the full item list first (owner, 2026-11-22)
- **FB-R29**: `food/seasoning #3` cream and onion -> Build it, with any cheese or milk as the cream (owner, 2026-11-22);
  dill stays skipped. Reversed: Cream and Onion is not a popcorn flavor; the flavor, its craft, the two-ingredient
  flavor craft support and its popcorn box are removed (owner, 2026-11-23)
- **FB-R30**: `food/seasoning #3` placeable popcorn -> Build the placeable popcorn variants on the existing placeable
  popcorn textures and models (copies, no edits) (owner, 2026-11-22)
- **FB-R31**: R28 follow-up: sugar on bakes -> Every listed cookie (29), scone (9) and misc baked good (9) takes sugar
  as a flavor, not ghost pepper (owner, 2026-11-23)

### 4.2 Creative Delight

From [plan_creative_delight.md](old_plans_need_execute/plan_creative_delight.md).

- **CD-R1**: Display Delight becomes a Creative Delight member (mod id `displaydelight`, display name "Display Delight
  (Creative Delight)").
- **CD-R2**: Recipes written by Creative Delight use the recipe namespace `creativedelight`, for the new member and for
  every member row that still writes another namespace.
- **CD-R3**: Creative Delight has its own config (`creativedelight-common.toml`) and handles intra-mod changes. A
  setting that can be isolated to one mod, or that belongs to a backport or rebuild, lives in the CD config, not in the
  pack's config or the port's own file.
- **CD-R4**: A member needs framework #2 (install), #4 (dict) and #6 (move-diff harness) first.
- **CD-R5**: Hard cut, no deprecation step; old ids load through the swap lists.

### 4.3 Large Meals, rolls and skewers

From [plan_meals_rolls_bbq.md](old_plans_need_execute/plan_meals_rolls_bbq.md).

Answered: all eight pack skewers get raws; End Barbecue Stick makes 1 skewer, endermite meat dropped, shulker meat to
End's Delight's; "Barbecue Stick" names become "Skewer"; plate meals follow the pack's `meal/plate` handling; Cooked
Nether Wart can kept; Golden Dried Kelp value and effect copy dropped; kebab values static (C8); Pufferfish Broth Nausea
5 s.

Rulings of 2026-11-22. MR-2 and MR-4 replace the shulker meat and kebab parts of the answer above.

- **MR-1**: Correct: all 10 Barbeque's Delight lines join every part-C change (owner, 2026-11-22).
- **MR-2**: Only Ender's Delight's Shulker Mollusk and its filet are used as shulker meat; every End's Delight item
  whose texture shows the yellow shulker meat needs a texture tweak (owner art; listed in
  [art_needed_2026-11-22.csv](texture_sources/art_needed_2026-11-22.csv)) (owner, 2026-11-22).
- **MR-3**: Golden Roll slice is 10 / 0.5 and keeps always-edible (reverses the assumption); every always-edible food
  gets the tooltip "Can be eaten when full" (new TODO row) (owner, 2026-11-22).
- **MR-4**: The kebab combo items (Kebab Wrap, Kebab Sandwich, Bibimbap) are dropped, not rebuilt (reverses C7 and C8
  for these three) (owner, 2026-11-22).
- **MR-5**: Skewer flavor pairs (`dishes/meals #46`): every skewer, raw and grilled, takes all three pairs: garlic +
  onion, salt + pepper, sugar + ghost pepper (owner, 2026-11-22).

### 4.4 Smoothies

From [plan_smoothies.md](old_plans_need_execute/plan_smoothies.md).

- **SM-1**: "add mixed berry (red berry + blue berry + purple berry, identify color candidates)" -> Search widened to
  every item named "berry", tree fruit included ([fruit.md](fruit.md) section 4). Recipe: 2 red berries + 1 blue or
  purple berry + bottle. Effects come from the berries used, stored on the item: each berry gives its effect at half
  base length ([smoothies.md](smoothies.md) 2.1) (2026-11-18)
- **SM-2**: "the first fruit in the name is 2 input, the second is 1 in the recipe" -> Shapeless: 2 x first fruit + 1 x
  second fruit + glass bottle (the removed Neapolitan recipe's shape: 2 strawberry, 1 banana, bottle). One-fruit names:
  3 x that fruit (2026-11-17)
- **SM-3**: "pear (... gives a buff that allows eating at any hunger)" -> That effect already exists: Fruits Delight
  Appetizing ("eat and drink even when you are full", effects.md line 175), now from hawberry foods. Ruling: pear
  smoothie = 2 pear + 1 hawberry; Appetizing 5 min, Lozenge 30 s (2026-11-17)
- **SM-4**: "all smoothies should be drinkable with the honey texture at any hunger" -> "Honey" means the honey bottle
  drinking sound. Every smoothie is always edible and plays the honey drink sound (2026-11-17)
- **SM-5**: "drinking too many smoothies increases the chance of getting the powdered snow overlay and taking frost
  damage" -> Every cold food after the first within 1 min rolls: 20%, +20% per further roll in the window. Freeze length
  by the number of rolls up to and including the hit: 5, 8, 11, 14, 20 s (20 s from the 5th roll on); lengths
  configurable. History: 10 s flat (2026-11-17) -> 5/8/11/14/20 (2026-11-18)
- **SM-6**: "brain freeze, give blue text message on in world text line above hotbar, where other features hook in" ->
  The line is the vanilla overlay (action bar) message, also used by the Creative Calendar held line (time.md 3.7) and
  the jukebox "Now playing" line (raspberry_pie.md). There is no shared Creative Common hook; send it with
  `displayClientMessage(text, true)`, colored blue (2026-11-17)
- **SM-7**: "search other food families to cause brain freeze" / "add the proposals to cold food. add ice cubes if they
  are edible" -> All proposals count ([smoothies.md](smoothies.md) section 3). Ice Cubes are edible (0 hunger, always
  edible; food_catalog.md line 1569) and count (2026-11-18)
- **SM-8**: "investigate fruits delight input count to effect length ratios before deciding effect lengths" -> Findings:
  [fruit.md](fruit.md) 3.1. Ruling: first fruit (x2) = its Fruits Delight base length (jam/jello), second fruit (x1) =
  half base (juice level); amplifiers as Fruits Delight has them (Strength III stays III). Owner values (pear) win.
  History: agent default 60 s / 30 s, amp I (2026-11-17) replaced (2026-11-18)
- **SM-9**: "only slices should be used of fruits" -> A fruit with a slice item goes in as slices, same counts (2 + 1):
  lemon, orange, pineapple, melon, cantaloupe. The others have no slice and go in whole (2026-11-18)
- **SM-10**: "use the strawberry banana texture for now, mark a mass swap setup later" -> Every smoothie uses
  Neapolitan's `strawberry_banana_smoothie.png` as its sprite (copy of upstream art; sources.csv row at build). A later
  row sets up the mass swap to per-flavor sprites (2026-11-18)
- **SM-11**: Mango's Rage Aura (idle mobs within 24 blocks target you) in Orange Mango, Peach Mango, Mango Pineapple /
  "keep rage aura (mark a note to move this to a different food, maybe ghost peppers?)" -> Kept. Note to move Rage Aura
  to another food later (ghost pepper candidate), TODO `fruit` row. History: dropped (2026-11-17 draft) -> kept, agent
  default -> confirmed (2026-11-18)
- **SM-12**: Mixed berry: the same berry twice / "effects should add from 2 fruit used" -> The two red berries may
  differ; a berry used twice adds up to the full base (2 x half) (2026-11-18)
- **SM-13**: Brain freeze: does a hit reset the count / "brain freeze resets the counter" -> A hit resets the count
  (2026-11-18)

### 4.5 Rustic Delight

From [plan_rustic_fold_in.md](old_plans_need_execute/plan_rustic_fold_in.md).

- **RF-D1**: Java package -> **Decided 2026-11-10: keep `com.SaintAlfonzo.creativedelight.rustic`** (no rename)
- **RF-D2**: Display name suffix -> **Decided 2026-11-10: keep "Rustic Delight (Creative Delight)"**
- **RF-D3**: Keep the `rustic_upstream/` jar on the dev machine as the pinned source for the bake script? -> Yes, dev
  only, never deployed (upstream-jar policy)

### 4.6 Crop yields

From [plan_crop_yields_wave2.md](old_plans_need_execute/plan_crop_yields_wave2.md).

- **CY-A**: Fortune never affects crop yield -> decided: strip it from all crop drops (melons and cantaloupe left alone)
- **CY-B**: Rich Soil and Rich Farmland stay equal (+33%) -> decided
- **CY-C**: Round each crop's base to the nearest 0.5 -> decided -> farmland drops change or not (Q1)
- **CY-D**: Own picks get the soil yield (patch) -> decided -> exact hook point per crop
- **CY-E**: Tomato vines use the soil under the bottom vine -> decided
- **CY-F**: Ghost pepper own pick fixed -> decided
- **CY-G**: Seeds on full breaks of cucumber and ghost pepper -> decided
- **CY-H**: Adzuki soil, bush soils, peanut soil, mini cantaloupe -> investigate, then decide -> section 5
- **CY-I**: Nether soils boost like the overworld ones -> decided -> default nether soil (audit)
- **CY-J**: Propelplant boosts by the soil under the lowest cane -> decided
- **CY-K**: Fungus colonies follow their overworld counterparts, on shearing -> decided
- **CY-L**: Cave carrot growth soils -> investigate -> section 7
- **CY-M**: Botany Pots: +10% Rich, +20% Fertile growth speed, no yield, tooltip -> decided -> exact soil recipe ids
- **CY-N**: Stale outline (crop_yields.md section 4) -> to rewrite -> after this plan is accepted
- **CY-Q1**: Rounding changes only the size of the soil extra (plain drops untouched)? -> yes
- **CY-Q2**: Names -> DECIDED: Rich Soul Soil, Fertile Soul Soil (no rename)
- **CY-Q3**: Fortune -> DECIDED: strip Fortune from all crop drops (section 1); melon, hamimelon and cantaloupe drops
  left alone (owner, 2026-11-14)
- **CY-Q4**: Adzuki on Rich / Fertile Soil -> DECIDED: existing soils only, no new blocks; confirm replant mixin vs keep
  as is (default mixin)
- **CY-Q5**: Bushes -> DECIDED: strawberries, blueberries, cranberries, lemon, sweet berries, salmonberries (5.2)
- **CY-Q6**: Peanut soil -> PINNED for later
- **CY-Q7**: "Rooted sand" -> ANSWERED: the look of the future mini cantaloupe sand, a potential new block (5.4);
  nothing built

### 4.7 Farming and cooking batch 2026-11-07

From [plan_farming_cooking_batch.md](old_plans_need_execute/plan_farming_cooking_batch.md).

- **FC-Q1**: Weeds may also be hand-planted on Rich Farmland -> Rich Farmland is in none of IW's weed soil tags, so a
  weed cannot be placed there today. Add it to the IW placement tag (data) and confirm natural spawning stays off (the
  spawn owner block is vanilla farmland only)
- **FC-Q2**: Keep the 5 `forge:none` overrides only -> A2 startup check dropped
- **FC-Q3**: Dandelion grow times: Rich Soil 10 min, Fertile Soil 5 min -> Config `creativedelight-common.toml`
  `richSoilTicks` / `fertileSoilTicks` (was 20 / 10 min); `configs_edited/` copy; changelog bullet with old values
- **FC-Q4**: Copper pot tooltip plus bone broth cookable in the copper pot -> Tooltip line and a copper pot recipe for
  bone broth (check the 4-ingredient limit)
- **FC-Q5**: Magic peanut drop 0.05% -> 0.01 -> 0.0005
- **FC-Q6**: Glow lichen 3x spawn count, 3x patch size -> placed feature count x3, configured feature `number_of_blocks`
  x3
- **FC-Q7**: Honeycomb 6 per shear (not 9), configurable -> Mixin multiplier 2 on vanilla's 3; config key
- **FC-Q8**: Third cantaloupe patch: same biomes, most common, normal and mini -> `wild_crops.json`
- **FC-Q9**: Can all 20 missing feasts, 6 servings each -> `gen_can_types.py` rows
- **FC-Q10**: Water bucket soaks a 3x3 area; bottle single block; water consumed -> Container returned empty
- **FC-Q11, Q12**: Items already converted stay oak; 1.2.00 is live -> Restore azalea wood; unreleased changelog bullet
  "Restored azalea wood" under Azalea Wood; do not edit 1.2.00.md
- **FC-Q13**: Build G8, G9 + G13 (corn top half only), G12, G15; grapes get a tooltip saying they do not grow on
  farmland -> Flax is removed (new item F1), so no flax fix. G14 resolved by the coffee merge (C6)
- **FC-Q14**: `farming/crops #15` becomes a random-tick audit: list plants and blocks that need no random ticks but
  receive them, and stop the ticks -> Investigation first (new item F2)
- **FC-Q15 to Q17**: Botany Pots: crops 8x slower, flowers 2x slower, bone meal removed, 8x applies to base growth and
  soil modifiers stack -> One recipes pass; flower crops identified by category / tag
- **FC-Q18**: Rock, ice, gravel biomes: accept -> `farming/wild-crops #3` V19 closed
- **FC-Q19**: Jungles stay crowded (intentionally fertile); cold biomes have fewer, temperate and hot dry about equal ->
  V4 closed
- **FC-Q20**: Carrot, onion, corn shared biomes: accept -> V3 closed
- **FC-Q21**: Apples: keep Vinery's; merge Fruits Delight's apple into it -> Item merge (remap FD apple, tree and
  sapling to Vinery's); check what the FD apple tree becomes
- **FC-Q21b**: Coffee: merge Farmer's Respite coffee into Rustic Delight coffee -> FR bush removed: no Nether spawn, no
  crop eating; recipes and tags remapped
- **FC-Q22**: Moobloom rules: build the generator -> `tools/gen_moobloom_rules.py`, add to `generators.json`
- **FC-Q23**: Azalea flowers: Immersive Weathering's survives -> Twigs' remapped; Twigs placement kept
- **FC-Q24**: Lemon tree: lower half only in the pot -> Override `fruitsdelight:recipes/botanypots/lemon.json`; confirm
  in game
- **FC-Q25, Q26**: Filled FD containers do not stack, show the glint and a contents tooltip; overflow slots drop on
  break -> Item NBT plus glint mixin
- **FC-Q27**: Double fridges: connect, mirror the doors, keep separate inventories -> Model wrapper plus door mirror
  (FLIPPED); medium to large
- **FC-Q28**: Faucet: move horizontally to match the inner face of the container and down so the spout bottom meets the
  block bottom where needed; start with the Supplementaries jar -> Renderer mixin driven by the target's inner shape;
  start with the jar, then other containers and the kettle
- **FC-Q29**: Hung skillet: same item, auto on a wall click, space above clear -> New `hanging_skillet` block
- **FC-Flax**: Remove flax -> Item F1

#### New items

- **F1: Remove flax.** Supplementaries flax crop, seeds, wild flax (already off), and everything made from it, merged
  into the rope / string route of `merges/materials #2` ("Flax goes"). Needs the item list and the recipes that use
  flax; investigate before building. Drops the G9 flax half.
- **F2: Random-tick audit.** Scan the block registry for blocks that have a `randomTick` override or `isRandomlyTicking`
  true but do nothing useful (full-grown crops, decorative plants, blocks whose tick is empty), list them with their
  mod, and stop the ticks for the ones that are safe (Mixin on `isRandomlyTicking`, or the block's own flag). Output: a
  list for you to approve before any change. Effort M.
- **C6: Coffee merge.** FR coffee beans, bush, tea and coffee recipes remapped to Rustic Delight coffee; the Nether
  basalt spawn is already off. Same merge mechanism as the other item merges.

#### Owner rulings 2026-11-17

- F2: random-tick audit fixes rows 1 to 12 of [random_tick_audit.md](random_tick_audit.md) approved (owner, 2026-11-17).
  Built 2026-11-17 (lane M1b) in Creative Common: `[perf] idleRandomTicks` / `idleRandomTickRules` (35 rules, rows 1-7,
  9, 11, 12 incl. the Floral Enchantment bushes; row 8 kept; row 10 left to Creative Brewing's Vinery source), tomato
  climb kept by `+wake_above`; details in the audit's "Built" section; SQ-FCK-20 to -22.
- Supplementaries Doormat gets a recipe; Floral Enchantment flower bushes stop random-ticking (owner, 2026-11-17, pack
  defaults). Doormat built 2026-11-17 (lane F): 2 Farmer's Delight straw in a row, upstream's flax shape, in Creative
  Compat's `misc_mods.js`; SQ-FCK-19, MG-51.

### 4.8 Wooden buckets, lemonade and cutting boards

From [plan_wood_bucket_batch_1121.md](old_plans_need_execute/plan_wood_bucket_batch_1121.md).

- **WB-R1**: Bucket scope for #10 -> Wooden water bucket fills and empties vanilla water cauldrons (and the new wooden
  cauldron); dispensers place and scoop water with wooden buckets; wooden milk bucket accepted wherever a recipe takes
  `minecraft:milk_bucket` (returns the wooden bucket); "ensure the milk bucket texture is good" (2026-11-21)
- **WB-R2**: #8 -> Milk bucket already built; #8 closes after the in-game check, no new milk code (2026-11-21)
- **WB-R5**: Texture method -> Extend `textureswapper/combine_tex.py` with a mask-fill (paint-on) mode. Superseded in
  part by R8 and R9: expand it just enough, a later agent reviews and rewrites the tools; every result gets a
  `sources.csv` row (2026-11-21)
- **WB-R7**: Lemonade effects -> Plain lemonade: Haste. Blue: Haste + Night Vision. Pink: Haste + Jump Boost. (Order of
  the owner's list read as plain, blue, pink.) Refreshing and Brightening from the brief are not used (2026-11-21)
- **WB-R8**: "wood composters should be a simple palette swap" -> Composters use the existing `palette_swap.py` bulk
  mode (vanilla composter as shape, each wood's planks texture as palette); no new tool code for them. Replaces the
  paint-on idea for composters (2026-11-21)
- **WB-R9**: "stone cutting boards should have their texture painted on now" -> The paint-on tool is built now and the
  three stone cutting boards (`cooking/kitchen #25`) are redone with it: polished granite / andesite / diorite painted
  onto FD's board model texture. Replaces the ad-hoc `members/farmers/tools/stone_cutting_boards.py` output (no
  `sources.csv` row, written before the 2026-11-13 texture rule). The wooden cauldron uses the same mode with spruce
  planks. Tool is expanded just enough; a later agent reviews and rewrites the texture tools; masks are chosen by the
  agent and shown at a look-check, no owner mask work (2026-11-21)
- **WB-R10**: "wooden cauldrons can only hold water, milk, or honey, cant do salt crafting" -> Wooden cauldron holds
  water, cow milk, goat milk, nut milk or Create honey (R11); no salt crafting, so it takes no campfire evaporation or
  other salt cauldron interactions (its block is not a `CauldronBlock`) (2026-11-21)
- **WB-R11**: "ensure nut and goat milk are fluids that can go in buckets and cauldrons, as well as moved by Create and
  used in any milk mixing recipe" -> Goat milk fluid exists (`hearthandharvest:goat_milk`, bucket
  `hearthandharvest:goat_milk_bucket`, dumps `kubejs/exported/fluids.json`). Nut milk is not a fluid today, only Vintage
  Delight's `nut_milk_bottle` / `nut_milk_jar` items. Build: a nut milk fluid with a bottle pair; wooden buckets for
  goat milk and nut milk; cow, goat and nut milk in one `forge:milk` fluid tag and every recipe that takes milk fluid or
  bucket accepts that tag (2026-11-21)
- **WB-R12**: "use vanilla milk, H&H sap, create honey bucket textures" -> Filled wooden bucket textures paint each
  source bucket's fill onto the wooden bucket texture with the paint-on tool: milk from vanilla `milk_bucket`, sap from
  H&H `sap_bucket`, honey from Create's honey bucket. Goat milk from H&H `goat_milk_bucket`. Nut milk has no bucket
  anywhere: source asked in the hand-over (D8) (2026-11-21)
- **WB-R13**: Lemonade effects and "the rest of the defaults" -> R7 order and lengths confirmed; D1 to D6 confirmed
  (2026-11-21)
- **WB-D2**: Confirmed 2026-11-21 (R13): wooden cauldron in Creative Delight `farm/bucket/` beside the wooden bucket;
  composters in Creative Common (brief) -> Keeps the bucket and its container in one jar
- **WB-D3**: Confirmed 2026-11-21 (R13), fluids widened by R10: wooden cauldron recipe is the vanilla shape with 7
  spruce planks, 3 levels, one fluid at a time, no lava or powder snow; it is a block entity with a fluid handler so
  Create can fill and drain it -> Needed for more than water
- **WB-D4**: Confirmed 2026-11-21 (R13): dispensers place water with a wooden water bucket and scoop water with the
  empty one, returning the wooden bucket; other filled wooden buckets dispense as items -> Matches vanilla
- **WB-D5**: Duration of lemonade effects: lemon juice's own Haste duration scaled by the brief's 3x (30 s); pink and
  blue add the second effect at 20 s -> Brief D2 durations, owner changed the effects only
- **WB-D6**: Sack with contents stacks to 1; empty sack stack size unchanged -> Same as other keep-contents blocks
- **WB-D7**: Replaced by R12: filled bucket art is painted from the named human bucket textures -> Texture rule
- **WB-D8**: Confirmed 2026-11-21 (owner: "use the bottle color"): nut milk fluid color and bucket fill come from
  Vintage Delight's `nut_milk_bottle` texture liquid -> No nut milk bucket exists
- **WB-D9**: Wooden cauldron fills with water in rain like a vanilla cauldron, nothing else -> Rain is water; no salt
  behavior
- **WB-R14**: "the space in between the cauldron feet should be transparent" -> Already so in game: the wooden
  cauldron's model parents `minecraft:block/cauldron`, whose feet are separate elements; vanilla's side texture is
  opaque there too. No change
- **WB-R15**: "id like the polished stone textures painted on the cutting board models" -> The three stone boards use
  `farmersdelight:block/stone_cutting_board` (FD's board model with every face reading the vanilla `polished_<stone>`
  texture, UVs inside 1..15, one column-0 strip shifted). The derived PNGs and their `sources.csv` rows are removed; the
  paint mode stays for the cauldron and buckets
- **WB-R16**: "the buckets look good" -> Bucket textures approved
- **WB-R17**: "any composter should be craftable into the vanilla composter in a 1-1" -> Each of the 12 wood composters
  crafts shapeless into `minecraft:composter`
- **WB-R18**: "drop bibimbap" -> Bibimbap leaves the pack: `i.bibimbap` in `removed_items.js`, its grid recipe deleted;
  the item stays registered so saves keep it. The Cooking Pot route and bowl remainder built earlier the same day are
  reverted. `dishes/meals #48` keeps only the Kebab Sandwich (no change needed)
- **WB-R20**: "mixed wooden slabs should craft the vanilla composter, and polymorph should allow selecting between a
  wood type and vanilla (show wood type first)" -> Replaces part of R17: vanilla's `minecraft:composter` recipe on
  `#minecraft:wooden_slabs` stays; one species' slabs match both recipes and Polymorph lists the wood composter first
  (it sorts by translation key, `block.creativecommon.*` before `block.minecraft.*`)
- **WB-R22**: "put the lemonade in the same glass as the lemon juice"; "love em" -> Tints F3E99A / 8FB4E6 / F2A7B8
  approved; the three items use Fruits Delight's lemon juice glass with the tint painted into the liquid
  (`creativedelight:item/<name>`), fluids keep the same tints

### 4.9 Unblocked batch 2026-11-21

From [plan_unblocked_batch_1121.md](old_plans_need_execute/plan_unblocked_batch_1121.md).

- **UB-R1**: Skewer food type -> "Defer": left out of this plan (2026-11-21; superseded by 4.22, 2026-12-27)
- **UB-R2**: Coaster compatibility -> "a, mark other non food related plates for review and possible removal": other
  mods' items go on our coaster (tag entries plus a model file each); other mods' non-food plates are listed for review
  and possible removal (2026-11-21)
- **UB-R7**: `baking/baked-goods #22` Chorus Cookie -> Bakes like the other cookies: cookie dough + 2 chorus fruit grain
  -> 12 on the baking sheet, no Uncanny Cookie; the 8 Uncanny Cookies + grain -> 8 hand craft goes (owner, 2026-11-22;
  replaces a same-day Uncanny Cookie bake ruling)
- **UB-R8**: `baking/baked-goods #35` Adzuki Bun -> Moves to the oven: flour + roasted adzuki beans + milk on the baking
  sheet -> 2; the grid recipe goes (owner, 2026-11-22)
- **UB-R9**: `baking/baked-goods #2` muffins on paper -> The paper sequenced assembly makes 6 (was 4); the oven stays 4
  (owner, 2026-11-22)
- **UB-R10**: `baking/baked-goods #36` Strawberry Scones -> 2 per bake (was 1) (owner, 2026-11-22)
- **UB-R12**: `dishes/ingredients #15` churn -> Pinned: churn wanted later; nothing built (owner, 2026-11-22)
- **UB-R13**: `dairy-fats-and-batter #1` whale oil lamp -> The model starts from the vanilla lantern (texture copied
  as-is); the recolor waits for an owner palette (owner, 2026-11-22)
- **UB-R14**: `dishes/ingredients #9` cheese -> 4 wedges -> 1 wheel, matching the cut yield (owner, 2026-11-22)
- **UB-R15**: `dairy-fats-and-batter #3` whale oil lamp fuel -> All config values: tank 1000 mB, full when crafted;
  burns 1 mB per 24 ticks; refill with a whale oil bottle (250 mB) or bucket (1000 mB); goes out when empty; keeps its
  oil when broken (owner, 2026-11-22)
- **UB-R16**: `dishes/ingredients #7` batter -> Which recipes batter replaces, and whether it joins Rustic Delight's
  Fried Mushrooms: pinned for future review (owner, 2026-11-22)

### 4.10 Owner rows 2026-11-20

From [plan_owner_rows_1120.md](old_plans_need_execute/plan_owner_rows_1120.md).

- **OR-R1**: Rotten foods "like rotten flesh and rotten apple" -> Rotten Ham, Cooked Rotten Ham, Rotten Pie, Green Pie,
  Fried Turtle Egg and Suspicious Bacon and Eggs are all `hazard`. Each gets a 20% chance of Poison II for 5 s.
  (2026-11-20)
- **OR-R2**: "suspicious egg and ham (rename green eggs and ham)" -> `hostiledelight:suspiciousbaconandaggs` is renamed
  Green Eggs and Ham (lang only; the id stays). (2026-11-20)
- **OR-R3**: Not saltable -> Rotten Pie, Green Pie and Green Eggs and Ham leave the salt list (row #48). (2026-11-04)
- **OR-R4**: Frying eggs -> Bird eggs (chicken, duck, goose and the other bird eggs in `#forge:eggs`; parrot eggs
  excluded as too small, owner, 2026-11-22) fry into the Farmer's Delight fried egg. Parrot, turtle, crocodile and
  terrapin eggs don't, and emu keeps only its Boiled Emu Egg. (2026-11-20)
- **OR-R5**: Magma and Slime Brownies are gummies -> They are renamed Magma Gummy and Slime Gummy. A `candy/gummy`
  family is added with these two and the Glow, Salmonberry, Cantaloupe and Matcha gummies. The build writes down the
  recipe patterns the six use today and leaves them as they are; the gummy recipe pattern is applied later. (2026-11-20)
- **OR-R6**: Guardian fillet -> Hostile's `guardianfillet` is the one raw guardian fillet. Ocean's `guardian_tail`
  merges onto it, with a save swap. (2026-11-20)
- **OR-R7**: "define dirt slot" -> New tag `#creativedelight:compost_dirt`: dirt, coarse dirt, rooted dirt, podzol, moss
  block, mud, IW humus and silt. No grass block or mycelium (silk-touch only), no rich soil (an output tier).
  (2026-11-20)
- **OR-R8**: Misc baked family -> New family `baked/misc` with croissant, the raspberry and strawberry scones, adzuki
  bun, cider donut, honey bread, mulberry bread, Glow Bread, strange eclair and the H&H waffle. (2026-11-20)
- **OR-R9**: "gingerbread is dough->bread" -> Gingerbread moves to the bread family and takes a dough -> bread oven
  route. (2026-11-20)
- **OR-R10**: Bone broth -> It becomes a Forge fluid (no bucket, no block). Create fills and empties 250 mB per bowl,
  and the `soupCraft` recipes take it as a spout or basin fluid. The soft fluid stays for jars. (2026-11-20)
- **OR-R11**: Botany Pots -> Every seed, planted produce and colony grows in a pot on its correct soil. Nether crops
  grow only in the Nether, and End crops only in the End. (2026-11-20)
- **OR-R18**: Owner rows D1-D19 -> All confirmed, with one change: bird eggs exclude parrot eggs (too small) (owner,
  2026-11-22)
- **OR-R19**: Gingerbread (R9 follow-up) -> 9 gingerbread <-> 1 gingerbread block; the gingerdough block smokes or bakes
  (smoker and oven, as gingerbread does) into a gingerbread block; other recipes unchanged (owner, 2026-11-22)
- **OR-R20**: Botany Pots (R11 follow-up) -> Dimension soil gating: vanilla fungus and roots need Nether soils, Ender
  Crop needs End soil; propelplant pot drops fixed; Mixed Seeds not pottable; glow berries, hanging Nether roots and any
  vines not plantable in pots; no water plants (owner, 2026-11-22)
- **OR-R21**: Propelplant pot drops (R20 follow-up) -> The cane back at 5% (was 25%), pearls 1 to 2, confirmed (owner,
  2026-11-22)
- **OR-D3**: Tag as a recipe result -> Both dough results become `i.in_dough`. `_itemJson` warns and refuses a tag when
  `allowTag` is false, which covers every result slot. (2026-11-20)
- **OR-D7**: Gossypium loot -> Hand-written: one pool, two entries (flower pot, gossypium), each surviving explosions.
  (2026-11-20)
- **OR-D11**: Green Eggs and Ham assembly -> `F.assemble(i.bowl, [i.cookedrottenham, i.friedturtleegg], result, 2)`,
  copying FD's bacon and eggs. The upstream shapeless recipe stays, as FD's does. (2026-11-20)
- **OR-D12**: Guardian drops -> Hostile's guardian table keeps its shard and crystal counts. The fillet entry is
  replaced by 1 Guardian Shell, and Ocean's `guardian_drop` GLM is turned off so there is no double drop. Cutting the
  shell: 1-3 fillets plus a 30% Prismarine Shard. Elder guardians are untouched. (2026-11-20)
- **OR-D13**: Guardian Soup -> FD pot: Guardian Shell, 2 fillets, tomato, onion, Elder Guardian Eye, bowl -> the
  existing feast block. (2026-11-20) **Replaced: Guardian Soup is removed (`largecontent/mod-additions #44`,
  2026-11-25).**
- **OR-D14**: Mash compost recipes -> Remove the member's two organic compost recipes (rotten flesh mash, tree bark
  mash) and add organic mash to `#forge:mulch/waste` and the composter. The tree fertilizer stays. (2026-11-20)
- **OR-D15**: Plain donut -> Add now with the cider donut texture as a placeholder (owner, 2026-11-22; replaces the
  left-out default); art in [art_needed_2026-11-22.csv](texture_sources/art_needed_2026-11-22.csv)
- **OR-D17**: Harvest audit -> A separate `/dumpcropharvest` that reuses the growth dump's block walk, per the brief.
  (2026-11-20)
- **OR-D18**: Fruit audit -> A fruit x family matrix generator in `tools/food_families.py` (from recipe ingredients),
  written into `fruit.md`. (2026-11-20)
- **OR-D19**: Rustic cooked eggs -> `rusticdelight:raw_cooked_eggs` follows R4: bird eggs only. (2026-11-20)

### 4.11 Small fixes 2026-11-16 to 2026-11-23

From [plan_small_fixes_1116.md](old_plans_need_execute/plan_small_fixes_1116.md).

- **SF-R4**: straw rug overlay -> Clip the breaking overlay to the block, keep the fringe; straw, hay and canvas rugs
  (2026-11-16)
- **SF-R5**: hops -> Harvest only at age 3 (1-2 hops); every bone-meal-like item grows the vine at ages 0-2 (2026-11-16)
- **SF-R6**: jungle grapes -> Drop the trunk rule on the grapevine lattice only (age > 0, not mature); the grapevine
  stem keeps it (2026-11-16)
- **SF-R7**: dragon hoe -> Add an explicit "is bone meal" guard to the charm refund, fix the stale brief, close the row
  (2026-11-16)
- **SF-R8**: syrup / sap -> Stack size done; sap recipe stays pinned with `creativedelight/members #16` (2026-11-16)
- **SF-R9**: vinegar -> Replaced (owner, 2026-11-22): 3 apple mash or apple jam; mushrooms work as the enzyme, and
  enzymes are usable when added (crushed mushrooms more efficient, required for some crafts). Earlier ruling: any
  mushroom as the enzyme, jam route removed
- **SF-R13**: fried egg batch -> Replace Rustic's 1:1 oil recipe (and its Slice and Dice mirror) with oil + 3 eggs -> 3
  fried eggs; 4 fried eggs -> 4 omelettes in the cooking pot. Every furnace (smelting) egg recipe becomes smoking +
  campfire (so the skillet cooks it) (2026-11-16)
- **SF-R15**: banana bunch -> Knife cutting, 1 bunch -> 6 bananas (2026-11-16)
- **EF-D6**: `farming/wild-crops #9` -> Raise both chances to about half: Farmer's Delight wild carrot chance 120 -> 60
  (config, backed up to configs_edited/), and a pack copy of Neapolitan's adzuki placed feature with rarity 128 -> 64
  (`kubejs/data/neapolitan/worldgen/placed_feature/`). (owner, 2026-11-22; source AskUserQuestion 2026-11-22)
- **RN-R2**: Half cabinet textures -> Model UVs crop the existing Storage Delight full-cabinet textures; no new texture
  files
- **RN-R6**: Follow-ups to the hand-over (2026-11-23) -> Drink tags: Hot Cocoa, the coffees and Prickly Pear Juice
  already carry `food_type/drink` (the report read the 2026-11-19 dump); jam bottles are already removed or merged into
  jars (`dishes/jams #1`), nothing to drop. Ancient corpse names in Compat's lang: OK. `kubejs/assets/creative_tips` ->
  `creativetips`. Half cabinets: 90 (10 woods x 9 styles), every cabinet. Brain freeze stays an effect that milk clears;
  icon copied from Immersive Weathering's icicle (owner, 2026-11-23)

### 4.12 Hearth and Harvest: crows and salt

From [plan_hearth_crow_salt.md](old_plans_need_execute/plan_hearth_crow_salt.md).

- **HS-P3**: Home -> Creative Delight member `development/creativeDelight/members/hearth` (`backportedHearth`), packages
  `hearth.crow`, `hearth.salt`, `hearth.nest`. Goals attach through `EntityJoinLevelEvent` like `FoxBerryGoals`; AM
  mixins, if any, go in `creativeDelight/.../mixin/alexsmobs/`
- **HS-P4**: Config -> Section `[hearth.crow]` and `[hearth.salt]` in `creativedelight-common.toml`, every feature
  switchable; copy to `configs_edited/root_config/`
- **HS-P5**: Crow feather and Bad Omen brew -> **Add both** (owner, 2026-11-05): the `crow_feather` item and the Bad
  Omen potion brewed from it (C8). Reverses 5.4's "do not add the item"
- **HS-P6**: Crop pecking -> **Crows damage crops** (owner, 2026-11-05): AM's crow only animates a peck today, so C5
  adds the real age reset; default on, `mobGriefing` and the scarecrow protect
- **HS-P7**: Trust system -> **Deep dive first** (owner, 2026-11-05): see section 8. C1 / C3 / C4 are not to be built
  until it is written

**Answers of 2026-11-07 and 2026-11-08**

All six section 7 calls are answered; the details are in [hearth_and_harvest.md](hearth_and_harvest.md) 5.8.

1. **Crop pecking default: on.**
2. **Crow food: the pack's existing corn and corn kernels** (plus AM seeds); used for taming and breeding food.
3. **Stolen items:** one item, from the hotbar only; list generated by tag (tools, armor, enchanted items cut); the item
   survives without a nest. **Theft stays in** (answers the N21 open question).
4. **Dressable scarecrows (R3): pinned.** A later eval decides whether H&H's scarecrow can be dressed.
5. **Salt lick wear:** cow licks once a minute on average, 1 in 8 licks wears a stage.
6. **Salt caves: added**, then examined in game for a further eval (HNH-87 to HNH-89).

New tests: HNH-87 theft takes exactly 1 item from a stack, from the hotbar only (a main-inventory item and a ground item
are never taken); HNH-88 a crow carrying loot does not despawn, and the loot is in its NBT and drops on its death;
HNH-89 a salt cave generates, its shell is raw rock salt block, and the cave is logged for eval; HNH-90 corn and corn
kernels tempt and tame a wild crow; HNH-91 a pecking-on default: an unprotected crop is pecked, a scarecrow-covered one
is not.

Crow nests still need evaluating with the crows, so N21's total drop is on hold. The nest block (section 5) joins the
crow eval. If it is ported, nests are more common in villages (`mobs/tweaks #23`). If it is not, N24-8 theft without a
nest stands. If it is, the eval also decides whether theft deposits into nests. Tests HNH-57, HNH-60, HNH-66 (nest part)
and HNH-68 return for the eval, and HNH-96 is added in the main report.

The nest part is replaced by HC-D-5 and HC-D-6 (2026-11-10).

**Crow swap, 2026-11-10**

- **HC-D-1**: Fix the crow spawn crash that stopped scratch run r1110.
- **HC-D-2**: Drop Alex's Mobs' crow; the Hearth and Harvest crow replaces it completely.
- **HC-D-3**: AM crows already in saves are left as they are (was O1). No conversion.
- **HC-D-4**: Crows spawn near nests (replaces the open rule, section 2).
- **HC-D-5**: Nests generate on tree tops in temperate forests, and frequently on top of village houses.
- **HC-D-6**: Nests can generate holding stolen items.
- **HC-D-7**: One build; no separate hotfix (was O5). 1.2.02 worlds keep the crash until this ships.
- **HC-N1**: Numbers: flock 2 to 3, cap 3 within 24, refill every 5 min, player within 48 -> as listed
- **HC-N2**: Tree nest rate 1 in 6 chunks of temperate forest; roof chance 25 percent per house -> as listed
- **HH5** (owner, 2026-12-08): the measured tree nest rate, about 1 in 10 forest chunks, is good; no change.
  `hearth-and-harvest #8` is closed.
- **HC-N3**: Loot: two tables as 5.3, about half the nests empty -> as listed
- **HC-N4**: TODO #60 rest: rename "Nest" to "Crow Nest" (lang) and the straw recipes in this build: crafting a nest
  gives 2 `i.straw`, milling it gives 3 (recipes through `global.NCH`, one-way, no nest from straw) -> both in (owner,
  2026-11-10)

### 4.13 Shulker meat

From [plan_misc_1117.md](old_plans_need_execute/plan_misc_1117.md).

Owner (2026-11-17): Ender's Delight's Shulker Mollusk is the preferred shulker meat. Undo the 2026-11-02 merge that
preferred End's Delight's shulker meat.
- State today (item_merges.md 2.14): the 2026-11-04 partial undo left only the End Skewer on the mollusk; the stuffed
  shulker (pot and heatless) and Canned Shulker Flesh still use `ends_delight:shulker_meat` and its slice.
- Direction: the mollusk is the canonical item for every recipe (stuffed shulker, canned shulker flesh, the End Skewer
  chain from plan_meals_rolls_bbq.md C3). End's shulker meat and slice become the merged-away pair, mapped onto the
  mollusk and filet (reverse of the 2026-11-02 direction). Open for the build to check, then report, not ask: the
  stack-size and food values to keep (take the mollusk's, unless the food tuning tables say otherwise), and that Ender's
  knife drop and filet cut stay on.
- Stacks in worlds: the swap list must carry saves (End's meat items become mollusks), as with the other merges.
- Touches: CD `endersdelight/item_merges.js`, `ends_delight/recipes.js`, `endersdelight/recipes.js`, can type rows,
  `item_dict.js` keys, `food_types.js`, tags. Update item_merges.md 2.14 and ends_delight.md 5.8; changelog bullet.

### 4.14 Added 2026-11-02

From [plan_food_cooking_batch.md](old_plans_need_execute/plan_food_cooking_batch.md).

- `merges/baking #4` confirmed as the intended row (the "#5" in the request was a typo).
- `dishes/ocean #7` (Kelp Encrusted Cod), execute as written: new pack-namespace item (key in `item_dict.js`), pot
  recipe cod slice + egg + kelp through `global.NCH` (xp 0.35), 5 / 0.6 to start then food tuning, texture from the
  Ocean's Delight 1.0.4 jar (MIT). See [ocean_delight.md](ocean_delight.md) 3.1. Wave A (recipe, item key) plus the
  texture asset; C and T tiers follow.
- `dishes/meals #40` (sushi roll medleys), execute: hostile, egg roll, bell pepper rolls, and the shrimp and sea pickle
  roll. The sea pickle roll merges with the raw and sliced sea pickle (prepared sea pickles go in A11, so the roll takes
  raw or sliced sea pickle only). Related `creativedelight/members #14`. Wave B (new ids and textures).

The sushi medleys were pinned later the same day (`dishes/meals #40`).

### 4.15 Bread, sandwich and wrap family rules (owner, 2026-12-26)

Owner rulings from the walk of food_families.md 3.1 (question FF-D1, answered "walk every family group"). They replace
the matching Decision and Planned entries there; `tools/food_families.py` `RULES` is not yet updated. Rows: `todo.py
find "4.15"`, plus `dish-merges #3`.

| # | Ruling | Version |
|---|---|---|
| R1 | Family rule: dough cooks to bread in the Smoker, Furnace and Campfire | 1.4.0 |
| R2 | Family rule: breads and sandwiches are placeable, extending to small plate and coaster when possible; the display delight plan merges all food placement items for consistent logic and rendering | display_delight |
| R3 | Every dough block smokes into its bread block | 1.4.0 |
| R4 | Placed dough blocks convert to bread blocks in the path of a smoking fan or next to the path of a smelting fan, burn in the path of a smelting fan (owner wrote "smelting pan"), and convert when a nearby dough block burns | food_additions |
| R5 | Every standard loaf (all but gingerbread) is cut into slices: the plain Bread Slice now; later its own slice per loaf, each able to carry a flavor, all toasting to Toast | 1.4.0; variants food_additions |
| R6 | All sandwiches (square, long roll, burger) craft from a loaf or two slices/toast, shaped: the loaf in the bottom center, or slices in the top and bottom center; the other ingredients fill the middle row first, then the upper and lower slots. This includes the square type, which takes any bread in this layout | 1.4.0 |
| R7 | Sequenced assembly starts with a loaf, or starts and ends with a slice | 1.4.0 |
| R8 | Burgers follow the same bread rules, patty in the center, at most patty + 6 ingredients (room for two buns) | 1.4.0 |
| R9 | An open toast requires toast (crafted from toast plus topping, not a plain slice); toast and slices work in any sandwich | 1.4.0 |
| R10 | Wraps take only tortillas, in the lower center slot of the shaped recipe (narrows `baking/baked-goods #28`) | 1.4.0 |
| R11 | Sandwiches made with toast get a "toasted bun" flavor | food_additions |
| R12 | Burger bun top and bottom come later and may change the burger bread rule | food_additions |
| R13 | Bowl meals are themed bowl dishes, not meals on plates: which is which, plate meals' methods by item and the Oven use of roasted and baked dishes are reviewed later. For 1.4.0 every meal, plate meals included, keeps the Cooking Pot rule | 1.4.0; review food_additions |
| R14 | Salads are crafted from raw parts and a bowl; feast servings have no recipe (taken from the block with a bowl) and get a JEI page | 1.4.0 |
| R15 | Pie, cake, pizza, quiche and brownie slices are cut on the Cutting Board and can be taken from existing placed blocks; missing blocks (all placeable where possible) and JEI world interaction entries come later | 1.4.0; blocks and JEI food_additions |
| R16 | Jam and spread: fruit and sugar in a jar in the Cooking Pot (Mixer mirrors); jello: jam and gelatin crafted in a bowl (Spout mirrors). A craft review is pinned | 1.4.0; review food_additions |
| R17 | Pickles keep today's method; Keg recipes are added and the jar recipes reviewed later | 1.4.0; Keg food_additions |
| R18 | Every food family is placeable; per-group placement choices wait for the display delight plan | display_delight |
| R19 | Drinks: all should be brewable in the Kettle if possible (migrate every drink recipe; substitutions and other subfluids allowed); the Kettle brews 1 drink at a time at the best efficiency; Cooking Pot and so Create Mixer recipes target bulk, simpler and less efficient; a faucet above can fill the Kettle | 1.4.0 |
| R20 | Alcohol: wine in the Fermentation Barrel, brews in the Keg poured into a tankard, spirits in the Keg, mixed drinks in the Keg from other drinks | 1.4.0 |
| R21 | Taking slices from existing blocks is 1.4.0, adding missing placeable blocks is food_additions | see R15 |
| R22 | Lasagna is cooked in the Oven | 1.4.0 |
| R23 | Note: raw pizza (crust and ingredients) will need the Oven to turn into pizza | food_additions |
| R23a | A raw pizza item exists for every pizza (baked in the Oven, R23); note: a "personal pizza" made from a list of ingredients, its hunger and saturation added from them | food_additions |
| R24 | Rolls and dumplings: wrapper and filling, crafted; whole pizza: one shaped recipe and one sequenced assembly; quiche in the Oven. Stuffed vegetables get no family rule until their review (R25) | 1.4.0 |
| R25 | Note: review the stuffed vegetable recipes and whether they can move to the Oven | food_additions |
| R26 | Candy: Create Spout coatings and fillings, chocolate bars pressed in a Basin; candy can also be melted with the topping in the Cooking Pot to top it; gummies keep their recipes until unified | 1.4.0 |
| R27 | Family list: split sweet and savory pies; move as many foods as possible out of meal and review plate; redefine drink families when the drink crafts change | 1.4.0 |
| R28 | Desserts: the untopped bake is called the "baked base" (replaces "plain bake"), made in the Oven, toppings by Spout; brownie trays in the cake pan cut on the board; bowl puddings in the Cooking Pot, fig pudding in the Oven | 1.4.0 |
| R29 | FF-D3 and D4: every sandwich and the 24 foods without a family are reviewed by the owner ([sheet](food_family_review.csv)) | 1.4.0 |
| R30 | Gilded sweets and meals: Regeneration III 20 s, Speed III 60 s, Nourishment I 60 s (fruit's durations) | 1.4.0 |
| R31 | Square, long roll, burger and open toast are one family type, "sandwich"; wraps stay their own type. Recipe rules R6 to R9 are unchanged | 1.4.0 |
| R32 | Twisted Cereal is fine as it is for now; the food additions update removes the meal family | food_additions |

Also accepted: the Cutting Board cuts a loaf into slices and toast is a slice cooked in the three stations. "Cooking
additions" in the owner's answers means the `food_additions` key.

## 5. Merged from

Records only, not edited any more: the plans linked in section 4 whose first lines say "Superseded". The others are
mixed batches that still hold rows of other subjects.

## 6. Pinned

| Subject | Rows |
|---|---|
| Baking and sweets | `baking/baked-goods #20`, `#32`, `#36`; `baking/sweets #3` |
| Dishes and ingredients | `dishes/ingredients #7`, `#15`, `#42`; `dishes/meals #40`; `dishes/ocean #14` |
| Drinks and drugs | `food/drinks #13` (moved to food_additions, 2026-12-27) |
| Hostile Delight | `hostile-delight #1` |
| Kitchen, oven, cans | `cooking/kitchen #16`, `#33` |
| Seasoning, placeable food, textures | `food/placeable #5`; `food/seasoning #17`; `placeable-food #1` |
| Creative Delight | `creativedelight/framework #9`; `creativedelight/qol #3` |

## 7. Running changes

- 2026-12-04: plan made from the old food and farming plans.
- 2026-12-05: 7 rows (section 1.4), questions HH4 and FM17 and the parked art list moved here (owner, 2026-12-05).
- 2026-12-05: scratchpad intake: rows `kitchen #44`, `dairy-fats-and-batter #5`, `#6`, `tooltips #22`, `creative-brewing #3`, unordered.
- 2026-12-08: scratch run r1208fr (section 8); HH5 answered, `hearth-and-harvest #8` closed.
- 2026-12-26: bread, sandwich and wrap family rulings (section 4.15).

## 8. Test findings (r1208fr, 2026-12-08)

Run record: [scratch_run_2026-12-08.md](testing/scratch_run_2026-12-08.md). Stopped by the owner after 9 of 34 drive
steps; resume steps are in its section 8.

| What | State |
|---|---|
| SQ-W4D-08 (`hostile-delight #4`) | still FAIL: `hostiledelight:grollrecp` and `grolllrecp` do not parse (component key `ingredients`) |
| SQ-W3D-13 (`wild-crops #14`) | still FAIL: `[wild-crops] 5 overworld biomes ... match no rule` (crystal, desert and ice caves, mountain steppe, skylands) |
| SQ-ROLL-11 (`mod-updates #5`) | the test was wrong, as section 2.1 says; row corrected, rerun not run. ROLL-25 in roll_delight.md is still to correct |
| SQ-HH-1257 (`blocks/new #21`) | test fault (day zombies burned before the read); row corrected, rerun not run |
| SQ-HH-439, SQ-SWP-03, SQ-HTD-04 | PASS. Server tier closed on `hearth-and-harvest #8`, `creativedelight/swappers #3`, `largecontent/mod-additions #46` |
| SQ-MDL-01, SQ-PCK-02, SQ-HTD-01, SQ-LGM-11, SQ-ROLL-01, -10, -12, SQ-HH-309 | PASS; their rows have tests left |
| SQ-W3G-06 (`hostile-delight #5`) | not run: its server had not booted when the run stopped |
| SQ-LGM-07 (`mod-updates #1`), SQ-HH-307 (`largecontent/mod-additions #71`) | not reached |

### 4.16 Salads, soup names, can values, wild crops (owner, 2026-12-26)

- Salads use the pack's own tags. The Field Salad and the Candied Salad both take a greens tag (DI13, HD1).
- The Field Salad's nut slot is expanded and uses nuts.
- New `foraged` tag: hanging roots, mushrooms, vines, glow lichen, seeds.
- Soup and stew names (DI12): every dish that breaks "stew has meat, soup does not" is listed for approval before a rename.
- Can values (CK2): meal, pie, feast and drink cans are derived after the Raspberry Pie food value pass.
- Wild crop rarity (FM12): the agent proposes a number per crop, shown next to the values of the crops that already pass.
- The `foraged` tag replaces the Field Salad's root slot, so all three slots (foraged, nut, green) are pack tags.
- Pillager camps, ruins and remote structures get biome-fitting crops, wheat where nothing fits (FM8).
- Grill (SE2): any smokable or smeltable meat.
- Enzymes (PK1): any mushroom; a second recipe mirrors it with any mushroom block; mycelium crushes into dirt and
  enzymes with high losses.
- Flavor slots (SE2 follow-up): the default cap is 1 (was 2). Grilled adds 2 slots and 1 shank of saturation. Skewers
  and meats take the same flavors; sugar is dropped from that list. Mint is a planned flavor for food_additions.
- Butcher trades (SE1): as now for now. Every flavor gets recipes in food_additions; butcher tables are tuned then,
  and some flavors may move or expand to the cook and chef professions.
- Veggie omelette (DI11): the normal omelette recipe with tomato, beetroot or any pepper in place of its vegetable.
- Fake Meatloaf (DI14): takes baked cave carrot only.
- Flavor cap, final: Grilled's saturation is 2 points (1 shank). Salt takes a flavor slot. Grilled takes no slot and
  raises the cap from 1 to 3. Flavor pair bonuses are removed for 1.4.0; they wait for food_additions, where they may
  be crafted from 2 seasonings into 2 of a new seasoning with half the effect of each ingredient.
- Patty food type (DI10): a patty family holds the patties that survive the merge, meat and veggie, and burger recipes
  accept any of them.
- Gelatin (DI5): one Gelatin, the block-shaped item (`hostiledelight:refinedgelatin`), made in the Cooking Pot from a
  slime ball, bone meal and sugar; the Bone Gelatin bottle goes. Its texture gets a palette swap to a pale
  white-yellow (the owner picks the palette before it is run). Fruits Delight jello takes gelatin in place of the slime
  ball.
- Planters (FM6): no rich planter bone meal boost. Mini melon (FM5): build it; the owner gives the palette or art. The
  berry-less cake recipe is already gone (BK1). Fertile Soul Soil (FM9) is left for last (Nether content, low
  priority).
- Endermite meat (HD2): only Mite Crust is the meat drop and ingredient. The End food texture tweaks must account for
  the Mite Crust texture in every recipe that takes endermite meat.
- Ender Cream (HD3): 55 XP points, flat. Its cookie (HD4) is renamed Ender Cream Cookie, joins the cookie family and
  gives about 1.5x the cream's XP per bake, divided among the cookies produced.
- Wild crop ground (FM13): when spawning, cabbages and sea beets may turn stony blocks under them into gravel, and
  pineapples may turn dirt-type blocks under them into sand.
- Mite Crust (HD2 follow-up): drops only from knife kills; recipes take the plain crust, no cooked item. Fertile Soul
  Soil (FM9) is decided with the nether_soil update.
- Guardian foods (CD2): Ocean's and Oceanic Delight share no dishes; both knife-kill drops (slab and eye) stay.

### 4.17 Mini crop art (approved by the owner, 2026-12-26)

Art only; nothing is in the pack yet. Rows: melons-and-stems #1 (cantaloupe stem), farming/crops #25 (mini melon),
melons-and-stems #4 (mini pumpkin). Previews are in `textureswapper/eval/mini_melon/` and
`textureswapper/eval/mini_pumpkin/` (git-ignored, so the recipes below are the record; each was rerun and matched its
preview pixel for pixel on 2026-12-26).

All swaps are `textureswapper/palette_swap.py --mode even SOURCE PALETTE OUT`, plus the flags listed. Sources and
palettes are extracted unchanged from the installed mods, vanilla and Fancy Crops v1.2 (the enabled resource pack).
`stem_game` is the one exception: Fancy Crops `attached_pumpkin_stem` multiplied by the game's stem tint `#e0c71c`
(made by a short script; the owner picked this palette from the preview).

| Output | Source | Palette | Extra flags |
|---|---|---|---|
| Cantaloupe stem | Fancy Crops `pumpkin_stem` | Fancy Crops `attached_melon_stem` | `--hue-shift -22 --sat-shift 0 --val-shift 0.0` |
| Cantaloupe attached stem | Fancy Crops `attached_pumpkin_stem` | Fancy Crops `attached_melon_stem` | same as above |
| Mini cantaloupe leaves (paler) | Delightful `cantaloupe_plant` | Delightful `cantaloupe_side_small` | `--preserve 0.6` |
| Mini melon young fruit | Delightful `cantaloupe_medium` | vanilla `melon_side` | - |
| Mini melon seeds | Delightful `cantaloupe_seeds` | vanilla `melon_seeds` | - |
| Mini pumpkin leaves | Delightful `cantaloupe_plant` | `stem_game` | `--palette-exclude '#c1920b,#926a06,#a07d08' --palette-tol 4` |
| Mini pumpkin side (plant 3, fruit) | vanilla `melon_side` | vanilla `pumpkin_side` | - |
| Mini pumpkin top (all sizes) | vanilla `melon_top` | vanilla `pumpkin_top` | - |
| Mini pumpkin side (plant 2) | vanilla `melon_side` | vanilla `pumpkin_side` | `--palette-exclude '#8e4d0e' --palette-tol 0` |
| Mini pumpkin seeds | Delightful `cantaloupe_seeds` | vanilla `pumpkin_seeds` | - |

Model use:

- **Cantaloupe stem:** the Fancy Crops `pumpkin_stem_fruit` shape and `stem_growth0` to `7`, with the tint index
  removed.
- **Mini melon:** plant stages 0 and 1 and the leaves of stages 2 and 3 are Delightful's current
  `cantaloupe_plant`; the fruit is the existing `delightful:mini_melon`.
- **Mini pumpkin:** Delightful's four `cantaloupe_plant` stage models and its `cantaloupe` block model for the fruit.
  Plant 2 is a smaller plant 3: its 6x6x6 cube takes a 6x6 area of the plant 2 side (from pixel 5,9) and of the top
  (from pixel 5,5), by model UVs. Do not ship separate 6x6 texture files (not a power of two).

Each approved preview PNG also carries its recipe in a `recipe` text field (read with Pillow:
`Image.open(path).text`); a plain file copy keeps it, re-saving in an image editor may drop it.

When a build session adds these to the pack, each texture gets its `sources.csv` row.

### 4.18 Food family sheet, blanks (owner, 2026-12-27)

- Golden means a food with a resource added to it that gives a new effect; the resource need not be gold. Gilded is a
  golden with more resources for a better effect.
- The 29 blank rows of [food_family_review.csv](food_family_review.csv) are filled in its `your_change` column.
- Fish oil is a cooking oil (`ingredient/sauce`); it becomes a flavor in food_additions.
- Magma gelatin is a sweet; its recipe is reviewed in food_additions.
- Sweet berry meatballs are glazed meat (family `meat/cooked`, which holds glazed cuts).

### 4.19 Honey, seafood, meal and caviar drafts (owner, 2026-12-27)

Sheets: [food_drafts](todo/food_drafts/). Rows `food-tuning #80` to `#83`.

- Honey: the drafted baked and dry recipes take a honey bottle or honeycomb; glazes (glazed porkchop, maple glazed
  bacon, honey fried kelp, honey waffle) stay liquid honey.
- Seafood effects, by ingredient: salmon and cod give Speed 5 s; shrimp Dolphin's Grace 15 s; kelp Water Breathing
  5 s; guardian Water Breathing 30 s and Regeneration 5 s; caviar Regeneration 15 s; nether sushi Fire Resistance
  15 s; crab Resistance 15 s; sea pickle Night Vision 15 s; squid Water Breathing 15 s. A food with several of these
  ingredients gets each effect. Chopsticks lengthen effects 1.5x (already the built value).
- Meals are meat, fish, veggie or fruit meals, decided in that order by what the meal contains. Meals that fit none are
  marked after the move.
- Caviar: the five drafted dishes take it as an alternative. food_additions gives foods that optionally take caviar the
  "rich" flavor.
- Seafood, later answers: a whole roll gets twice its slice's time; a roll cuts into 3 slices, so slicing is the more
  efficient way. Fugu gives poison immunity (Alex's Mobs Poison Resistance) 60 s and Water Breathing 15 s.
- Meals that fit no type form a meal/other family; grilled strider is meat.
- Ender bamboo rice keeps its recipe (dragon meat stays), so it sorts as a meat meal. The other meals the draft
  opened take the meals sheet's `open_to` column (not separately confirmed).

### 4.20 Answers at the start of the 1.4.0 build run (owner, 2026-12-27)

- Burgers (`dish-merges #1`): only Loaded Hamburger -> Loaded Burger (any cheese) and the patty family now; the owner
  picks the other merges in game.
- Dragon Brew (`mod-integration #107`): the second keg step takes popped chorus fruit and 2 hops.
- Fried Dragon Egg (`food-tuning #1`): effects 60 s (was 240 s); the other dragon foods stay.
- Enzymes texture (`dishes/pickles-and-ferments #5`): picked B +30% (owner, 2026-12-27), art only, not in the pack yet.
  Preview `textureswapper/eval/enzymes_piles/out3/B_30_powdered_sugar.png` (git-ignored, so this recipe is the record).
  - Source: `development/creativeDelight/src/main/resources/assets/creativedelight/textures/item/powdered_sugar.png` (the
    ledger matches its shape to Create Confectionery `cocoao_powder`, Academic Free License 3.0: credit it).
  - Tool: `textureswapper/palette_swap.py SOURCE PALETTE OUT --mode even`.
  - Palette, one pixel per color in this order: vanilla `brown_mushroom` and `mushroom_stem` colors, the five darkest
    moved 30% toward `#b5947d`:
    `#6c5749` `#80634f` `#7d6859` `#866954` `#9c7961` `#b5947d` `#cc9978` `#c2bcac` `#c7c1b4` `#cdc6bd`
    `#d3ccc4`
  - Rejected: garlic powder shape; Immersive Petroleum paraffin wax shape (All rights reserved).
- Outside food: `misc-gameplay #5` End only; `gear/shields #3` powder snow passes shields below echo;
  `potions/potions #7` Speed II + roadrunner feather -> Fleet-Footed, Jump Boost + dried banana -> Climbing, which keeps
  Jump Boost I.

### 4.21 Meal ingredient slots and soup names (owner, 2026-12-27)

`dishes/meals #66` (built): stew has meat (fish counts), soup does not; endermite dishes are soups; Noodle Soup is Pork
Stew. `dishes/meals #21` (not built), per dish in [meal_ingredient_audit.csv](meal_ingredient_audit.csv) column
`proposal`. Ingredients a dish is named after stay fixed.

- Any meat: Cactus Chili, Blazing Chili, Ghostly Chili, Sinigang, Pumpkin Stew, Pad Thai. Any fish: Glowing Ink Pasta.
  Tea Curry, Hearty Lunch and Ender Bamboo Rice keep their meat.
- Unnamed carrot, potato, beetroot and turnip slots take any root vegetable (potato, carrot, beetroot, sweet potato,
  turnip; one new pack tag).
- Salads only: cabbage slots take any salad green (`#forge:salad_ingredients`). Other base flavors (onion, tomato,
  garlic, kelp) stay.
- Cornbread Stuffing and Grilled Salmon take any berry. Adzuki Curry keeps banana and pumpkin slice as fruit.
- Fruit Salad: 1 tree fruit, 2 sliced fruit, 2 berries, 1 vine fruit, bowl (craft and assembly). Tree: apple, pear,
  peach, persimmon, fig, mango, mangosteen, lychee, banana, whole orange and lemon. Vine: every grape, kiwi.
- Newer than the `meals.csv` `open_to` column (4.19) where they touch the same slot; its other openings stand (Pad
  Thai pepper, Adzuki Curry pumpkin to any vegetable, zucchini in Rice and Vegetables, the mushroom slots).

### 4.22 Skewer food type and wild crop rarity (owner, 2026-12-27)

Skewer food type (`dishes/meals #13`, 1.4.0; supersedes UB-R1 in 4.9):

- New food type `handheld/skewer`, nested as `sweet/pancake` is, so skewers stay in the `handheld` tag and keep its
  stack sizes.
- Members: the 18 skewers of the skewer family. Corn Dog and Classic Corn Dog stay plain `handheld`; Burnt Skewer stays
  `hazard`; raw skewers are not food.
- No recipe and no food value changes. Skewer family recipe rules are left to food_additions; values stay with
  `food/types-and-tuning #19`.
- Build notes: `food_types.json` and the classifier in `tools/food_catalog.py`; scripts that match `handheld` exactly
  (`tools/food_families.py`, `tools/gen_stack_sizes.py`) must still take the skewers; food.md 2.1 table; `/dumpall`
  before the family sheet is regenerated.

Wild crop rarity (`farming/wild-crops #1`, owner, 2026-12-27; "inside" = patch attempts per 1000 chunks of the crop's
own biomes, [wild_crop_rarity.csv](todo/wild_crop_rarity.csv)). The rulings, then the rates that meet them.
- Fruit trees, three tiers. Rarest, world-wide and inside their biomes: durian, persimmon, mangosteen, hawberry,
  bayberry, lychee. Semi-rare (rarer inside their biomes than the common trees): kiwi, orange, fig, rubber, banana.
  Common: cherry, lemon, pear, peach, mango.
- Snowy biomes: only berries, trees and mint spawn. Frozen biomes: no wild crops. Underground spawns are not affected.
- Common fruit trees a little lower; no world-wide target against wild crops, and wild crops are not raised for it.
  Rare and semi-rare trees a little higher, to make up for failed placements. Apple is a common tree.
- Pear: a higher rate in birch forests, to offset how little of the world they cover.
- Truffles and cactus stay out of snowy biomes.
- Broccoli beating cabbage inside temperate grassland is accepted.
- A rare orchard biome is wanted in Creative Worldgen (its own TODO row in Biomes), not part of this row.
- Cabbage: higher on beaches and cliffs, and a low chance in temperate grassland. Broccoli and cauliflower a little
  lower than first proposed, so cabbage is more likely to be found first (replaces "the three share their biomes").
- Pumpkin: about half of melon inside its biomes; melon halved. Pumpkins also in cold forests.
- Garlic, onion: up to the other plain crops.
- Oats lower inside its biomes, about 15 per 1000 chunks world-wide; corn about 8.
- Wild rice: warm wet ground, temperate or warmer coasts, jungle rivers; about 4x potato and carrot.
- Sugar cane: plain rivers about half vanilla, beaches and swamps higher; in jungle rivers about the vanilla rate, with
  Java requiring a jungle by the river.
- Tea: down to coffee's inside rate. Morel, inky cap and the mushroom colonies lower everywhere; huge morel and huge
  inky cap rare next to the common giant mushrooms.
- Mint ponds: about as rare as giant bell peppers.
- Nether and End wild crops wait for their biome work.

Rates (inside), accepted by the owner 2026-12-27 until the world generation check:

| Crops | Inside |
|---|---|
| Rare trees: durian, persimmon, mangosteen, bayberry, lychee (hawberry 4) | 13 |
| Semi-rare trees: kiwi, orange, fig, rubber, banana | 45 |
| Common trees: cherry, lemon, peach, mango, apple | 100 |
| Pear | 125 |
| Potato, onion, garlic, tomato, zucchini, sweet potato, peanuts, cotton, hops | 10 |
| Carrot | 17 |
| Broccoli, cauliflower | 20 |
| Cabbage: coast / temperate grassland | 67 / 8 |
| Melon / pumpkin, each with its mini | 83 / 42 |
| Oats / corn | 62 / 120 |
| Rice (jungle rivers 167) | 81 |
| Sugar cane: plain rivers / jungle rivers / beaches and swamps | 83 / 167 / 1000 |
| Tea | 67 |
| Morel, inky cap, mushroom colonies | 100 |
| Huge morel, huge inky cap | 25 |
| Mint | 16 |

Crops not listed keep their rate. Build order: `wild-crops #23` (biomes), `#24` (data rates), `#25` (code rates),
`#26` (jungle river check), `#27` (world generation check, which may retune any rate).

Built in 1.4.0: the skewer food type, `#23` to `#25` and the `#26` jungle river check (`creativedelight:biome_nearby`,
jungle within 32 blocks). How wild crops place now: [crops.md](crops.md) 2.8. `#27` is open.

### 4.23 Wild crop soil audit (2026-12-27)

`farming/wild-crops #2`: [wild_crop_soils.csv](wild_crop_soils.csv) gives each wild crop a soil family and the ground its
spawn tests, read from the feature files (Java features from crops.md 2.7.1). The owner accepted the families (2026-12-27); three grounds were not read (huge mushrooms, hops and jungle grapes,
Chorus Succulent).

- Wild cabbages and sea beets may spawn on gravel (owner, 2026-12-27). Farmer's Delight's wild crop block stands only on
  sand or dirt tags, so the build extends what it accepts, beside FM13's stone-to-gravel on spawn.
- Sugar cane may spawn on gravel, melons on mud, and turnips on gravel and sand (owner, 2026-12-27).
- Mini melons, mini cantaloupes and mini pumpkins spawn in the same locations as the full ones (owner, 2026-12-27).
  Mini pumpkin has no wild spawn yet (`melons-and-stems #4`).
- A mini takes the place of its full crop about 25% of the time (owner, 2026-12-27): the full crop's rate is the total,
  so inside rates are melon 62 + mini 21, pumpkin 32 + mini 10, cantaloupe 43 + mini 14.
- Pineapple biomes have little plain sand (FM13 covers it).
- Rice accepts sand under its water, so sandy coasts can grow it.

### 4.24 Squid and Pickles, Roasted Vegetables (owner, 2026-12-27)

`dishes/meals #21`, not built. Replaces the 4.19 `open_to` entries and 4.21 openings for these two dishes.

- Squid and Pickles: cooked calamari, any root vegetable (potato slot), any pickle (was sea pickle), any vegetable (was
  onion), bowl. Sliced forms count.
- Roasted Vegetables, pot: 2 root vegetables, 3 non-root vegetables, any bell pepper or ghost pepper. One recipe: the
  Vintage Delight ghost pepper duplicate goes.
- Roasted Vegetables, crafting: the same from cooked parts (2 cooked root, 4 cooked non-root vegetables, roasted bell pepper);
  tomato sauce is no longer needed. Sliced forms count in every slot.

## Build plan: 1.4.0 cooking, for a runner (2026-12-27)

Run through [plan_1.4.0_build.md](plan_1.4.0_build.md) (2026-12-27): it takes R2 to R7 and replaces R1, the testing
rules of R8 and the R9 prompt.

Owner, 2026-12-27: building stops; every current build plan is merged here for a runner to take over. It merges the
owner's execution prompt of 2026-12-27 (git `840e4ff15`), the 1.4.0 build run's handover and audits, and the
`dishes/meals #21` build notes. Nothing below was built, installed or tested unless it says so.

### R1. Start

1. `python3 tools/session_role.py impl` (no other session in impl). Read CLAUDE.md; sections 1, 2.1 and 4.15 to 4.22
   here with the decisions doc; [plan_raspberry_pie.md](plan_raspberry_pie.md) and its decisions doc; the sheets in
   [food_drafts](todo/food_drafts/) and [food_family_review.csv](food_family_review.csv); skill `scratch-test`.
2. No game JVM and RUNNER.md idle before any Gradle run, boot or dump; never stop another session's JVM.
3. Review wave 1 (R3).
4. Questions: the one round of the 2026-12-27 run is used up (4.20). Take the safest default, write it here or in the
   decisions doc, and go on. Never take an action that loses data.

### R2. Scope and order

A. Bugs and failed tests (2.1). B. Food rulings of 4.15 to 4.22 marked 1.4.0. C. Food drafts, `food-tuning #79` to
`#83`. D. Older food rows with no open question (1.1). E. Raspberry Pie screens and food values:
`raspberry-pie-publish #40, #41, #48, #50, #51`, `food/types-and-tuning #3, #8, #9, #19, #20, #24`,
`food-tuning #73`, then `cans/canning #1`. F. Every other version 1.4.0 row that needs no owner design, art or choice
(`python3 tools/todo.py find --version 1.4.0 --open`); where unsure, leave it and list it.

Not in scope: other version keys (food_additions, display_delight, drugs, crates_sacks, 1.4.1+), rows waiting on owner
art, `food-tuning #85` and `#86`, the older 1.4.0+ test backlog beyond rows near a change. Never draw or recolor a
texture without the palette the owner named.

Rows checked against the code on 2026-12-27 (read-only; verify each line before editing):
[audit_B](todo/cooking_1_4_0/audit_B.md) (rulings 4.15 to 4.19), [audit_D](todo/cooking_1_4_0/audit_D.md) (older food
rows), [audit_E](todo/cooking_1_4_0/audit_E.md) (Raspberry Pie, food values, cans),
[audit_F](todo/cooking_1_4_0/audit_F.md) (other 1.4.0 rows, BUILD rows grouped by jar). Paths in them that start
`<scratchpad>` were temporary helpers and are gone or going. From 2.1 only `largecontent/mod-additions #21` still
fails, and its test is stale (86 recipes, not 95; 88 once the two Kettle drinks of `food/drinks #7` are in);
`cooking/kitchen #35` is fixed and waits on the owner's play check.

### R3. Wave 1: half done, uncommitted, unchecked

Scope: the patties bug (`patties.js` swapped wide meat tags, about 41 recipes lost steak), patty family and Loaded
Hamburger -> Loaded Burger only, `breads-and-dough #1` to `#5`, the R5 sourdough knife conflict, `dishes/meals #29`,
`baking/baked-goods #1` and `#10`. Which of these are finished is unknown. The changed scripts pass `node --check`;
nothing else was checked. It is in the shared working tree only: `git status --short -- development kubejs tools`.
Untracked parts: `swaps/merges_moredelight_vintagedelight.json`, `kubejs_startup/create_factory/factory_items.js`,
`miners_delight/names.js` (KubeJS assets), `creativedelight/sandwiches.js`. Not part of it: the three cucumber dough
and noodle PNGs, `config/`, `d5_images`, `d6_images`, RUNNER.md. It added these `item_dict.js` keys, to reuse:
`t_onion_any`, `t_garlic_any`, `t_cooked_bunfungus`, `t_cooked_squid`, `t_raw_insect_meat`, `t_cooked_insect_meat`,
`t_baked_cave_carrot`, `t_sandwich_loaf`, `t_bread_slices`.

First job: review the diff against audit_B, finish what is missing, check that no two foods share a grid or an
assembly start plus first step, run `check_all --fast --changed --code`, commit by path.

### R4. Waves

One code-writing agent at a time; shared dicts and helpers first; each shared jar built once per batch.

1. Wave 1 (R3).
2. Scripts (audit_B): Lasagna in the Oven, Veggie Meatloaf (`meals #68`, `#70`), gelatin merge and jello, honeycomb
   (`#22`, `#80`), foraged / nut / greens tags and both salads, veggie omelette, meals opened (`#82`) together with
   `dishes/meals #21` (R5), caviar (`#83`, ONE slot only), candy pot recipes (`sweets #13`), cake and pie leftovers
   (R14, R20, R24, R28), skewer food type (4.22), wild crop rates (`wild-crops #23` to `#27`), Mite Crust and Ender Cream, enzymes item, recipes and vinegar (texture recipe in 4.20; needs a
   `sources.csv` row).
3. Kettle drinks (`drinks #25`, `food/drinks #7`), `drinks #19`. (`food/drinks #13` moved to food_additions, 2026-12-27.)
4. Creative Delight Java: flavor cap 1 -> 3, salt slot, Grill any meat (also `config/creativedelight-common.toml` and
   `configs_edited`); slices from placed blocks; End crops need tilled End Stone for planting and growth only; wild
   crop soil and FM13; mini melon, mini pumpkin, cantaloupe stem and eaten levels as one build (art in 4.17); village
   farms FM8; `crops #44` is in Creative Atmosphere.
5. Food values: a generator for soups (1.5x ingredients, 6 to 14) and skewers (1.2x, raw half) that records base values
   once so a rerun does not compound; cultures as raw chicken, pot yield 2; golden and gilded sets and the generated
   Comfort / Nourishment table that overwrites Nourishment later; always-eat flags (`mod-integration #108`); seafood
   effects by ingredient (4.19 values, the sheet's times are stale; all 32 foods in audit_E); Fried Dragon Egg 60 s;
   Steady (`food-tuning #68`) is in Creative Common and Creative Atmosphere.
6. Raspberry Pie jar: `#40`, `#41`, `#42` with `#44`, `#45`, `#48`, `#50`, `#51`, `#54`.
7. Older food rows (audit_D): hostile rows in the order `#50`, `#44`, then `#43`, `#45`, `mod-integration #107`.
8. `tools/food_families.py` RULES (R27, R31, both sheets), one dump, then `gen_can_types.py` once for all can rows,
   `cans/canning #1`.
9. audit_F BUILD rows, jar by jar.
10. Test rows, runs, fixes, `/dumpall`, `check_all`, `check_all --docs`, writeups, test lists, changelog, hand-over.

### R5. Notes for `dishes/meals #21`

- `R.replaceInput` swaps every slot that CONTAINS the old item (KubeJS 1902.6 ignores its exact flag): replacing
  carrot also wipes `#forge:vegetables` and soup-veggie slots. Remove the recipe by id and re-add it with
  `R.fdCooking` / `F.*` keeping time, XP, container and count. Audit_B's "replaceInput by output" for `#82` has the
  same fault wherever a broader slot holds the old item.
- Script-added recipes are changed where they are written (the dish's `i.` key under `kubejs/data/creativedelight/`),
  including assemblies and heatless crafts. Slice and Dice mixing copies follow by themselves.
- Recipe inputs, time and XP: mod jars (also nested jars and `packs/`), and `upstream/oceanic_delight-1.0.1-forge-1.19.2.jar`
  for Oceanic Delight. Final inputs: `kubejs/exported/food/recipes.json`.
- New dict keys for the root, tree fruit and vine fruit tags need a Creative Common rebuild.
- Heatless baked potato slots already take sweet potato; leave them unless `meals.csv` opens them.
- Check the new recipes against each other and the dump for two recipes with the same inputs on one station.

### R6. Rules for build agents

- Recipes only through `global.NCH`, tags through `global.tags`, ids through dict keys; extend a helper that lacks
  something. CD server scripts: `kubejs/data/creativedelight/kubejs/<mod>/`. Startup scripts and Java:
  `development/creativeDelight/src/main` (`members/` for ports). Shared dicts and helpers: `development/creativeCommon`.
- Never delete an item id without a swap entry. Build agents do not commit or edit rows, changelog or writeups; the
  runner does, per step: build, `installToMods`, log the rows, commit that step's files by path, push to
  `agent_staging`. Each build agent returns per row built / partial / not built, files, defaults taken, jars to
  rebuild and exact test lines.

### R7. Open, safest default in the audits (not ruled)

Lunchbox tiers (`items/storage-and-item-loss #14`), Comfort / Nourishment by form (`textures/food #5`), rotten flesh
list (`creative-delight-members #3`), the OWNER rows of audit_F. `food-tuning #15` stays blocked on
`jei/jei-ordering #2`.

### R8. Test and resource watch

Write rows for everything built; run them on throwaway servers only (authorized; one game JVM at a time, Distant
Horizons off unless the row needs it; no client launches). Fix every FAIL or crash and rerun it and the rows near it.
Client, screen, tooltip and JEI checks go in `testing/user_checks.md`.

- Disk: keep 8 GB free before every boot, build and dump (about 9.0 GB free 2026-12-27 13:30). Process old
  `perf/runs` folders first (write reports, then delete raw data), then delete the oldest, without asking;
  `perf/sessions/r1224` holds about 4 GB with no `summary.md`. Keep `perf/baselines`, this run's folders and anything a
  run doc links. Never delete `saves/`, `simplebackups/` or anything outside test output.
- Memory: no Gradle while a game is up; under 1.5 GB available or climbing swap, stop your own game by pid.
- Hangs: a boot or row with no log output for 10 minutes is stopped by pid, diagnosed and rerun.

End: update rows, writeups, test lists and the changelog bullets; commit and push. Hand over test ids, owner looks,
unbuilt rows and why, jars not installed, disk cleared, and whether a changelog bullet was added.

### R9. Prompt for the runner

```
Run feature_writeup/plan_food_farming.md, "Build plan: 1.4.0 cooking, for a runner". Never prompt me.
```
