<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 build brief: food (Order steps 2, 4, 5, 7)

Written 2026-12-27 by a read-only premise check for [the build plan](../../plan_1.4.0_build.md). Rulings (B, A) win over
the audits; an audit line not mentioned here stands. Audits: [B](../cooking_1_4_0/audit_B.md),
[D](../cooking_1_4_0/audit_D.md), [E](../cooking_1_4_0/audit_E.md), [F](../cooking_1_4_0/audit_F.md); food plan:
[plan_food_farming.md](../../plan_food_farming.md) (FP). Recipe and food facts: the dump of 2026-12-27 02:08.
`catalog.json` is from 2026-12-24: regenerate it before use. Nothing here was built or run in game.

Short paths: `LIB/` = `development/creativeCommon/src/main/resources/kubejs_startup/creativecommon/_lib/`,
`K/` = `kubejs/data/creativedelight/kubejs/`, `CD/` = `development/creativeDelight/`,
`ST/` = `CD/src/main/resources/kubejs_startup/`, `SW/` = `CD/src/main/resources/data/creativedelight/swaps/`.

## 0. Read first

### Order corrections: work listed in steps 4 and 5 that lives in another jar

| Ruling | Order says | Real owner | Do it in |
|---|---|---|---|
| B37, B47 jars of dust and candy | 4 | Creative Common (`mixin/SupplementariesJarTileMixin`, `compat/JarMixing`, the jar renderer and tooltip mixins, `compat/WthitHolderContents`); only tags in `K/creativedelight/jar_tags.js` | 3 |
| B30 effect columns | 5 | Creative Common `mixin/EffectColumnsMixin.java` (`CC_COLUMN = 120`) | 3 |
| B59 Steady | 4 | Creative Common and Creative Atmosphere, no CD code | 3, 6 |
| B38, B49 keg | 4 | Java in `development/creativeBrewing/members/brewin` (`KegBlockEntity`); times are server scripts | 6 (times with it) |
| B62 feeder | 4 | Alex's Mobs `BlockHummingbirdFeeder`, Creative Compat ([audit F line 130](../cooking_1_4_0/audit_F.md#L121)) | 6 |
| B70, B71 knife stats | 4 | Creative Equipment `func/tune_tools.js`; recipe, swap and tags are CD | 6 (stats), 4 (rest) |
| B40 cave carrot | 4 | Creative Worldgen data `kubejs/generation_scripts/worldgen/mushroom_spawns.json:102` | 2, if a number is given |
| B40 bear dust | 6 | correct (Alex's Mobs) | 6 |

### Rows to close without a build

| Rows | Evidence |
|---|---|
| `raspberry-pie-publish #46`, `items/storage-and-item-loss #14`, `food-tuning #86`, `farming/wild-crops #3`, `wild-crops #22` | already Complete in todo.csv |
| `meals #72`, `seasoning #40`, `trees #9`, `farming/wild-crops #10`, `cooking/oven #2`, `items/jars #11`, `dishes/meals #13`, `food/seasoning #12` | built, see audits B and D |
| `dairy-fats-and-batter #2`, `largecontent/mod-additions #59` | built; Testing (owner look, docs) |
| `dishes/meals #33`, `baking/baked-goods #17` | built, only art left |
| `merges/dishes #8`, audit D section 0 | patty tag bug fixed by wave 1 |
| `mod-additions #14` | B53: medleys unchanged (overrides [audit D 123](../cooking_1_4_0/audit_D.md#L123)) |
| `raspberry-pie-publish #54` | B58: no joke line (overrides FP R4 wave 6 and [audit E 66](../cooking_1_4_0/audit_E.md#L66)) |
| `cans/canning #19` | B57: canned salads take vinegar, as today; drop audit D's sugar override |

Out of this run, though audits still describe them: `food/drinks #13`, `sweets #10`, `food/types-and-tuning #18`, `#25`
(food_additions), `creative-delight-members #3`, `pizza-pasta-and-pancakes #1` (B35), `food-tuning #15` (blocked).

### Build once, listed twice

`item-physics #30` and `ports/vintageport #6` are in audit D and in audit F BUILD 1. Build in step 2, F's way.

### Traps

- `R.replaceInput` swaps every slot that contains the item (FP R5): remove by id and re-add.
- `ItemMerges` needs both items registered. A merge target that comes from another jar must exist when the entry applies.
- "Never delete an item id without a swap entry": hiding (`global.removedItems`) keeps the id registered and the stacks
  safe. The ghast line was done that way; use it as the default for removals.
- The comfort generator reads output hunger: order is values -> dump -> comfort table -> can types.

## 1. P0: dict keys and Common helpers (step 3 build, before the rest)

**Keys** in `LIB/item_dict.js` (check first: wave 1 added `t_onion_any` and others): root vegetable, tree fruit and vine
fruit tags, `t_foraged`, `t_greens`, enzymes, cherry pie, mini melon and mini pumpkin ids (block, seeds, stems), orange
cranberry / lemon poppy / carrot / zucchini / pumpkin muffins, red mushroom and warped cheese (unripe, ripe, wedge), new
sequenced-assembly incomplete items, Dragon Brew item and fluid, `i.t_jar_family_*` for B37. Delete the chunkwich and
kebab keys last, after their users are gone.

**B37, B47** (`items/jars #2`; brief `feature_writeup/briefs/items_jars.md`)
- Contents: `#forge:dusts` plus gunpowder; candy mixes; diamond, emerald, coal, charcoal at their own item texture.
- 36 dusts per jar, drawn as a fluid with the dust's own item texture; level rises every 3 dusts (12 levels). The jar's
  capacity is 12 today, so dusts need their own cap of 36. `jars #1` (cap 60) is not in this run.
- Redstone, glowstone, gunpowder glow slightly. No red or black accents. No new texture.
- Headless: harness test of the cap and level math (0, 1, 3, 35, 36, 37 dusts).

**B30** (`raspberry-pie-publish #52`): both columns already touch (120 px step = full box width, gap 0). Default: size
the first column's boxes to its longest line and start the second 2 px after it. Screenshot for the owner.

**B59** Steady: [audit E 75](../cooking_1_4_0/audit_E.md#L75) table **and** its left-out list: walk-through slowdowns
(cobweb, crops, leaf piles, snow layers, `makeStuckInBlock`), honey jump factor, sticky fluid drag. Only the Slowness
effect stays.

## 2. P1: scripts (step 2)

No jar rebuild except where P0 keys are needed. Audit sections give the exact files.

| Work | Rows | Source | Changed by a ruling or found here |
|---|---|---|---|
| Lasagna in the Oven | `pizza-pasta-and-pancakes #2` | [B 193](../cooking_1_4_0/audit_B.md#L193) | - |
| Veggie Meatloaf | `meals #68`, `#70` | [B 198](../cooking_1_4_0/audit_B.md#L198) | - |
| Gelatin merge, jello | `dishes/ingredients #30`, `sweeteners-and-syrups #2` | [B 205](../cooking_1_4_0/audit_B.md#L205) | texture B2 approved |
| Honeycomb | `dishes/ingredients #22`, `food-tuning #80` | [B 253](../cooking_1_4_0/audit_B.md#L253) | - |
| Foraged, nut, greens tags; salads | `dishes/meals #15`, `mod-additions #51` | [B 258](../cooking_1_4_0/audit_B.md#L258) | - |
| Veggie omelette | `dishes/meals #24` | [B 278](../cooking_1_4_0/audit_B.md#L278) | - |
| Meals opened | `dishes/meals #21`, `food-tuning #82` | [meal_ingredient_audit.csv](../../meal_ingredient_audit.csv) column `proposal`, FP 4.21 and 4.24 | newer than `meals.csv`; FP R5 traps |
| Caviar (B43) | `food-tuning #83` | FP 4.19 | only `sea_pickle_roll`, `salmon_roll`, `cod_roll`, `shrimp_roll`, `sea_salad`; one slot each; `i.caviar`. Not the three open choices in the [report](../../investigations_1.4.0/caviar_recipes.md) |
| Candy pot, cake and pie leftovers | `sweets #13`, `breads-and-dough #1`, `cakes-and-pies #3` | [B 22](../cooking_1_4_0/audit_B.md#L22), [B 181](../cooking_1_4_0/audit_B.md#L181) | - |
| Skewer food type, wild crop rates | FP 4.22, `wild-crops #23` to `#27` | FP 4.22, 4.23 | minis take 25 % of their parent's rate (below) |
| Mite Crust, Ender Cream scripts | `hostile-delight #1` | [B 267](../cooking_1_4_0/audit_B.md#L267) | swaps: Hostile raw and cooked endermite, End's raw and dried endermite meat -> `endersdelight:mite_crust` |
| Enzymes, vinegar | `dishes/pickles-and-ferments #5` | [B 310](../cooking_1_4_0/audit_B.md#L310) | **B57: 6 vinegar per craft** (audit: 2). `R.vdPickling(Item.of(i.vinegar_jar, 6), ...)` at `K/vintagedelight/jams.js:121`; the helper passes an output count |
| Kettle drinks | `drinks #25`, `food/drinks #7`, `drinks #19` | [B 243](../cooking_1_4_0/audit_B.md#L243) | **B56:** no smoothie or soda rows (Dragon Breath Soda, Hostile soda, cherry cream soda, root beer). None for drinks that `mod-additions #44` removes |
| Prickly pear and older script rows | audit D "no rebuild" rows | [D 23](../cooking_1_4_0/audit_D.md#L23) | - |
| Fried Dragon Egg | `food-tuning #1` | FP 4.20 | effects 60 s |

**B39, B48 names** (`kubejs/assets/creativedelight/kubejs/creativedelight/names.js:70-95`).
`dishes/meals #66` already renamed Chicken, Noodle, Pumpkin, Corn, Bat, Shulker, Guardian, Calamari, Caviar Noodle to
stew, and Mushroom, Suspicious, Adzuki, Cavern Explorer, Chorus, Amberveil, Slime, Endermite to soup. Left:
`largemeals:pufferfish_broth` -> "Pufferfish Stew" (and its can, if any). Bone Broth and endermite soups stay. Guardian
Soup item: see P2 removals.

**Cave carrot (B40):** built and measured (`wild-crops #22`). No document holds a new number. Question 2 below.

**Checks:** `python3 tools/check_all.py --fast --changed`, `python3 tools/recipe_clash.py` on every station touched,
then the food dump.

## 3. P2: Creative Delight (step 4), one feature at a time, one build

### 3.1 Flavor cap, salt, Grill, burnt food (B51; `food/seasoning #3`, `#22`)

Source: [B 296](../cooking_1_4_0/audit_B.md#L296), FP 4.16.
- `CDConfig.java` `maxFlavors` 2 -> 1 and its getter fallback; same key in `config/creativedelight-common.toml` and
  `configs_edited/root_config/creativedelight-common.toml`. `grilledFlavorSlots` stays 2, so a grilled food holds 3.
- Salt counts as a slot: `Flavors.counted`, `canAdd`, and a refusal in Salt's own craft.
- Grilled gives +2 saturation. Skewers and cooked meats share flavors; sugar leaves the skewer list. Any meat grills.
- **Changed:** pair bonuses stay (B51 beats FP 4.16 and the audit's `flavorPairs = []`). `combines` stays as is: drop the
  audit's "skip the combine check on grilled food". Pair crafts in `K/creativedelight/flavor.js` that add two flavors at
  once can no longer match a plain food; generate them only where the cap allows.
- Burnt meat = `barbequesdelight:burnt_skewer`, renamed "Burnt Food". It already composts at 0.25
  (`ST/barbequesdelight/compost.js:19`): no change needed. Burnt meat must not hand back a stick.
- Headless: harness cases for plain, salted, grilled, grilled and salted foods against the cap.

### 3.2 Farming (B52)

Sources: [B 315](../cooking_1_4_0/audit_B.md#L315) to [B 344](../cooking_1_4_0/audit_B.md#L344), FP 4.17, 4.23.
- **Planted** melon, pumpkin and cantaloupe (full and mini): farmland only. Replaces the audit's "dirt or farmland" and
  today's sand-beside-water planting in `CantaloupePlantBlock.mayPlaceOn`. **Wild** ones keep their ground, so
  `canSurvive` must still accept it; restrict seed placement, not survival.
- Slices, 4 each way: mini cantaloupe already 4 (cutting and craft; `delightful:cantaloupe_slice` by hand gives 3: remove
  or 4); mini melon board 6 -> 4, hand 3 -> 4 or remove, add 4 slices -> mini melon; mini pumpkin both ways with
  `farmersdelight:pumpkin_slice`. No clash: full fruit takes 9 slices.
- Minis spawn wild at 25 % of the parent (FP 4.23): melon 62 + 21, pumpkin 32 + 10, cantaloupe 43 + 14. Replaces the
  audit's "keep".
- Also: cantaloupe stem and eaten levels, End crops on tilled End Stone (planting and growth only), wild soil FM13,
  village farms FM8 (`crops #16`). `crops #44` and `trees #8` are Creative Atmosphere (step 6).
- Headless: placement and survival harness per plant (farmland, dirt, sand, wild ground).

### 3.3 Lunchbox and kitchen (B16; `storage-and-item-loss #16`, `kitchen #43`)

[D 170](../cooking_1_4_0/audit_D.md#L170), but the default is **loop order** (audit: best slot). The box remembers its last
slot in NBT and continues from the next filled one. Button on the box screen for random and for today's best-slot pick.
Slot choice is a mixin on Apple Pie's `FoodContainerItem`. Tooltip: loop shows effective diversity, random a worst to
best range. Harness: wrap-around, empty slots, removed food.

### 3.4 Hostile Delight, in this order

1. `mod-additions #50` ([D 137](../cooking_1_4_0/audit_D.md#L137)): Guardian Roll recipes; Spiked Tartare takes 2 fillets.
2. `mod-additions #44` ([D 129](../cooking_1_4_0/audit_D.md#L129)). Frozen Flesh, prepared sea pickle and the ghast line are
   done. **Wave 1 conflict:** `K/creativedelight/sandwiches.js` still builds `guardianburger` and `guardiansandwich`;
   drop both rows.
3. `mod-additions #43` (tooltips), `#45` (Blazing line; [D 135](../cooking_1_4_0/audit_D.md#L135)).
4. `mod-integration #107` Dragon Brew is Creative Brewing Java: step 6, after 2.

Removed-item defaults (no ruling names targets):

| Item (`hostiledelight:`) | Default |
|---|---|
| `guardianpatty` | merge -> `hostiledelight:guardianfillet` |
| `guardiansoup` | merge -> `oceansdelight:bowl_of_guardian_soup` (B39: only the feast stays); soft fluid `guardiansoup.json` and its swap |
| `bonegelatin` | merge -> `hostiledelight:refinedgelatin` (gelatin work, P1) |
| `mitecookie` | merge -> `endersdelight:uncanny_cookies` |
| `dragontonic` | merge -> Dragon Brew, added in step 6 when the target exists; hidden until then |
| `guardianburger`, `guardiansandwich`, `guardiancookie`, `magmacookie`, `pearlcookie`, `magmajelly`, `soda`, `blazingale`, `marinecocktale`, `sunsetade` | hide like the ghast items: no recipe, id and stacks stay |

### 3.5 Removals where stacks become nothing (B33, B54)

- **Chunkwich.** `delightful:chunkwich` is registered by upstream Delightful 3.4.1 (`DelightfulItems` static init, call
  `registerCompatFood("chunkwich", ...)`), repacked by `CD/members/delightful`. Hiding is not enough. Mixin on
  `registerCompatFood` beside `DelightfulInitMixin` that returns an unregistered `RegistryObject` for this name; id in
  `SW/removed.json`. Only Delightful's datagen class reads the field elsewhere. `delightful:chunk_nugget` is not ruled:
  keep. No recipe exists. Clean: `K/delightful/food_types.js:53`, `ST/delightful/delightful_foods.js:19`,
  `LIB/food_dict.js:924`, `LIB/item_dict.js:12123`, `tools/food_families.py:191,195,436`, `tools/food_catalog.py:185`,
  generated lists by their generators.
- **Kebab wrap, kebab sandwich, bibimbap.** Own code: `BBQItems.java:106-114` (and `BBQSandwichItem` if unused), models,
  lang; ids and their `kubejs:incomplete_*` items in `SW/removed.json`; `cd_transition_items.js:109-110`,
  `compost.js:20-22`, `removed_items.js:400-405`, `K/barbequesdelight/food_types.js`, `tools/food_families.py:200`,
  `tools/food_catalog.py`, `tools/item_physics_audit.py`. Already hidden, no recipes. Overrides audit E's "leave".
- Headless: `check_all.py --fast --changed`; grep for each id returns only `removed.json` and history docs.

### 3.6 Muffins and cheeses with copied art (B44)

- Orange cranberry: Regeneration 10 s, Shrinking 40 s. Lemon poppy: Haste 10 s, Refreshing 10 s. Carrot, zucchini and
  pumpkin muffins: no effect (not ruled). `F.muffinBake` takes `i.t_flour_or_cornmeal`; sequenced assembly on paper.
- Red mushroom and warped fungus cheese: copy the flaxen set (unripe and ripe wheel, wedge, 4 wedges -> wheel), keg
  recipe like flaxen and scarlet with the fungus.
- Art: straight copies. Fruits Delight muffin sprites (`cranberry_muffin`, `blueberry_muffin`); flaxen cheese for red
  mushroom, scarlet for warped. One `sources.csv` row each, and one new 1.4.0 TODO row for the real art.

### 3.7 Knives, CD part (B70, B71, A7)

- `K/ends_delight/recipes.js:23`: base `i.dragon_egg_shell_knife` -> `i.netherite_knife`; fix its comment. Remove the
  egg shell knife's recipe, hide it (`kubejs/startup_scripts/jei/order.js:118`, `LIB/tool_dict.js:33`).
- Swap: merge `ends_delight:dragon_egg_shell_knife` -> `farmersdelight:netherite_knife` (stays registered).

### 3.8 Other Creative Delight rows

- Slices from placed blocks and honey cake: [B 86](../cooking_1_4_0/audit_B.md#L86), [B 92](../cooking_1_4_0/audit_B.md#L92).
- Pies `baked-goods #13`, `#14`; `baked-goods #4`, `#5`; oven `#6`, `#7`; jars `#14`, `#16`; `dairy-fats-and-batter #6`;
  `farming/crops #50`; `kitchen #42`: audit D sections. Skip any part that needs art (section 8).
- Opening a full can: `SoundEvents.ITEM_BREAK` (B57; audit D's trapdoor sound is out).
- Deluxe cheeseburger (B33, first half) is done in wave 1.
- [Audit F BUILD 7](../cooking_1_4_0/audit_F.md#L113): Oiled off fish oil, the potion recipe crash guard, Kettle JEI click area.

## 4. P3: food values (end of step 4, one generator)

New `tools/gen_dish_values.py`, extending `food_tuning.json`; records base values once so a rerun does not compound.

**B54:** the tables of [audit E 134](../cooking_1_4_0/audit_E.md#L134) (soups 1.5x, 6 to 14),
[E 144](../cooking_1_4_0/audit_E.md#L144) (skewers 1.2x, raw half) and [E 107](../cooking_1_4_0/audit_E.md#L107) (golden sets)
are the defaults. Mushroom skewer 6, raw 3. Suspicious Stew 6. Cultures 2 / 0.3.

**B34, B41, B46 Hunger**

| Food | Effect |
|---|---|
| raw meat, whole and cut (`meat/raw`, `meat/raw_cut`), raw meat skewers | Hunger 30 s, 30 % |
| raw chicken; default also its cuts and the poultry culture | also Poison I 5 s, 10 % |
| raw fish, whole and cut; fish and seafood skewers | none |
| pufferfish | vanilla |
| cod and salmon culture | 2 / 0.3, **no Hunger** (audit E types them as chicken; B34 wins) |

**B50, A6 seafood effects** (level I; replaces audit E's 32-food list and audit B's "every food"). New
`ST/creativedelight/seafood_effects.js` through `global.foodValueCopies`. None of these foods has an effect today.

| Food | Effects (seconds) |
|---|---|
| Salmon Roll, Cod Roll | Speed 5 |
| Salmon Maki | slice Speed 5, Water Breathing 5; whole 10, 10 |
| Kelp Roll | slice Water Breathing 5; whole 10 |
| Shrimp Roll | Dolphin's Grace 15, Water Breathing 5 |
| Calamari Roll, Glowing Calamari Roll, Squid Salad | Water Breathing 15 |
| Caviar Roll | slice Regeneration 15, Water Breathing 5; whole 30, 10 |
| Caviar Toast | Regeneration 15 |
| Guardian Roll, Elder Guardian Roll, Guardian Sashimi, Spiked Tartare | Water Breathing 30, Regeneration 5 |
| Fugu Roll | Poison Resistance 60, Water Breathing 15 |
| Nether Roll | Fire Resistance 15 |
| Sea Pickle Roll | slice Night Vision 15, Water Breathing 15; whole 30, 30 |

- On audit E's list, now without: raw and cooked salmon and cod slices, Shrimp Slices, Fried Shrimp, Grilled Squid
  Tentacles, Squid Rings, Caviar, Crab Rangoon, Cooked Crab Leg, Kelp Encrusted Cod, Cherry Blossom Roll.
- No effect: Rice, Mushroom, Egg, Ancient and Tobiko rolls, Sea Salad, medleys.
- Every crab and lobster dish is cooked, so **no food gives the crab effect (Resistance)**. Put this in the hand-over.

**B55 golden**
- Family tag `golden` only on Blazing Apple, Glowing Apple, Copper Carrot.
- Blazing Apple 6 / 0.3 (apple is 4 / 0.3; now 5 / 0.6), Fire Resistance 180 s.
- Glistering slice 4 / 0.3 (now 4 / 1.2) with the golden fruit set. Names: question 1.
- Always-eat ([D 148](../cooking_1_4_0/audit_D.md#L148), [E 122](../cooking_1_4_0/audit_E.md#L122)): golden nutritional bar and golden
  coffee beans. The audits disagree on Gleaming Salad: leave it.
- Ghost pepper: Rage Aura 10 s (B57).

**B24 comfort by form** ([comfort_nourishment.md](../../comfort_nourishment.md) section 11). Extend `decide()` and `build()`
in `tools/gen_comfort_nourishment.py`; run after the value dump, before cans. Scope: bowl forms, and foods that already
carry one of the two effects. Proposed changes, to be re-listed from the real run:

| Foods | Change |
|---|---|
| vanilla Mushroom, Beetroot, Rabbit stew, their cans and cups | Comfort 30 s |
| Vintage relish bottle and jar | effect dropped |
| 22 sweet bowls and jars, 14 soups, 10 meatless rice dishes and stews, 5 salads | Comfort |
| 4 meals and pastas | Nourishment |
| 1 meat rice dish | hunger 9 or less Comfort, 10 or more Nourishment |
| 7 ingredient jars | none |
| 21 of the 63 foods above have no recipe | decided by food type alone |
| handheld foods that carry an effect | Nourishment |
| bars and sweet slices that carry an effect | Comfort |
| pickles, Century Egg, tomato and chorus sauce, batter, ingredient jars, Pale Jane, Rice Wine, moss, dog food | none, marked |

Conflict: section 11 gives golden foods Nourishment 120 / 240 s; the newer golden sets (`food-tuning #73`,
[E 107](../cooking_1_4_0/audit_E.md#L107)) give 30 / 60 s, meat 60 / 120 s. Use the newer; `GOLDEN_TYPES` (line 68) changes.

**Checks:** rerun each generator twice, no diff the second time; compare the dump with the tables.

## 5. P4: Raspberry Pie (step 5)

Build [audit E 8 to 66](../cooking_1_4_0/audit_E.md#L8) as written: `#40` (ladder cell icons, B58), `#41`, `#42` with `#44`,
`#45`, `#48`, `#50`, `#51` (client look first). Not `#46` (done), `#54` (no joke), `#52` (P0). No textures, no swaps. The
lunchbox tooltip of 3.3 reads this mod's diversity: agree on its API before either is built.

## 6. P5: food parts of step 6

**Keg (B38, B49; `creative-brewing #5`).** Ferments while unloaded: store standard rate, temperature rate, time left and
last check, and catch up on load. Temperature is read 8 times a day (config). Use the vinery member's `VintageClock`.
Now 9600 ticks, second stage 4800; wine takes 1 month of 8 days per level. Proposed times (1 day = 24000; warmth still
applies). Scripts: `kubejs/data/creativebrewing/kubejs/brewinandchewin/alcohol.js`,
`K/hearthandharvest/recipes.js:41,145,146,181`.

| Brew | Days | Ticks |
|---|---|---|
| beer, mead, rice wine, vodka, egg grog, glittering grenadine, kombucha, moonshine, bellini | 2 | 48000 |
| strongroot ale, pale jane, saccharine rum, salty folly, bloody mary, Dragon Tonic | 3 | 72000 |
| steel toe stout, red rum, withering dross, dread nog, Dragon Brew | 4 | 96000 |
| root beer, cheeses (all), jerky | 1 | 24000 |
| cocoa fudge | 0.5 | 12000 |
| brine bottle | - | 9600, unchanged |

A keg loses 20 ticks of progress per tick when its input stops matching: over days that wipes a brew in minutes. Default:
pause instead of losing. Kegs already brewing keep their saved time. Harness: loaded and unloaded paths give equal time.

**Dragon Brew** (`mod-integration #107`): step 1 dragon breath with chorus fruit, amethyst shard, Ender Cream; step 2
popped chorus fruit and 2 hops (FP 4.20). Stack 32.

**Knives** (`tune_tools.js`, More Delight knives block)
- End stone knife = stone, purpur = flint: every stat already equals; only durability changes, 200 -> 131.
- Dragon tooth (now 5.5 / 1561): `tune(i.dragon_tooth_knife, { damage: 6.5, attackSpeed: 2.0, miningSpeed: 12, durability: 3350, enchantability: 25, miningLevel: 4, rarity: 'epic', fireproof: true })`.
  Magic damage needs Java; no ready hook found.

**Feeder (B62):** accept `i.any_sugar` and honey bottles (glass bottle returned). Overrides audit F's "no honey".

**Bear dust (B40):** Alex's Mobs grizzly loot, recipes, `LIB/item_dict.js`, `func/has.js`, `physics/family/powder.json`.

## 7. P6: families and cans (step 7)

1. `tools/food_families.py` RULES: R27, R31, both review sheets ([food_family_review.csv](../../food_family_review.csv)
   column `your_change`), [B 234](../cooking_1_4_0/audit_B.md#L234). B56 drinks: juice, smoothie, tea, coffee, milk, warm,
   soda, other, plus **lemonade**.
2. One dump; `gen_comfort_nourishment.py`; dump again if effects moved.
3. `gen_can_types.py` once for all can rows: `canning #20`, `#23`, `#27`, `cans/canning #1`, `baked-goods #13`,
   `jams #3`, `fruit #5`, `mod-integration #108`. Golden can durations 0.333. Bayberry is a drink.
4. JEI order fill (B69) follows.

## 8. Textures

| Texture | Source and palette | State |
|---|---|---|
| Mini melon, mini pumpkin, cantaloupe stem | FP 4.17 table | approved |
| Enzymes | FP 4.20 recipe (`powdered_sugar.png`; Academic Free License credit) | approved |
| Refined gelatin | `textureswapper/eval/gelatin/refined_gelatin_B2.png`, recipe in audit B 205 | approved |
| Dragon Brew | `feature_writeup/renders/dragon_brew/out/dragon_brew_beer_rank.png` | approved |
| Muffins, two cheeses | straight copies (B44) | allowed |
| Dust jars | the dust's own item texture | none needed |

**Blocked, no source or palette named** (build the code part only, never a placeholder):

| Texture | Row | Default without art |
|---|---|---|
| sourdough bread block | `breads-and-dough #3` | sourdough block smokes to the plain bread block |
| potato dough block, potato noodle sprites | `dishes/meals #33` | as now |
| rock candies (quartz, amethyst, echo), new gummies | `baking/sweets #1`, `#2` | not built |
| dragon egg cake | audit D | not built |
| lemon and fig pie sprites; whole cherry, blueberry, green apple pies | `baked-goods #13`, `#14` | placed-block model if one exists, else not built |
| hops paler lattice, odd bottles | `mod-additions #64`, `#61` | not built |
| golden crates | `cans/canning #20` area | not built |

## 9. Questions for the start round

1. **Two "Gilded Melon Slice" items (B55).** Renaming `goldenfood:golden_melon_slice` to Gilded collides with
   `goldenfood:enchanted_golden_melon_slice`, which already has that name (8 hunger). The vanilla slice and the golden
   slice also share one crafting grid. (a) Safest default: do both renames, call the third "Enchanted Golden Melon
   Slice", change no stacks. (b) Merge the golden slice into the enchanted one; the vanilla slice takes its recipes and
   cans; old stacks become the stronger food, not reversible.
2. **Cave carrot rates (B40).** Measured 5.2 % of cave floors against 1.1 % for the others; no new number is written
   anywhere. (a) Safest default: keep the rates. (b) Give a target share.

Optional, default "not built": the choices left open in [caviar_recipes.md](../../investigations_1.4.0/caviar_recipes.md),
[miners_overlap.md](../../investigations_1.4.0/miners_overlap.md) and
[ocean_merges_left.md](../../investigations_1.4.0/ocean_merges_left.md). The plan's "Investigation results" is still empty.

## 10. Not verified

- Supplementaries' jar fluid renderer with an item texture (B37).
- A hook for the dragon tooth knife's magic damage (B71).
- A faucet filling the Kettle; the point where Salt's craft can be refused (audit B inferred both).
- Raspberry Pie code: taken from audit E, not re-read. Audit Java line numbers: spot-checked only.
- Soup and skewer numbers: not recomputed. Village farm structure list: taken from the audit.
- Counts in the B24 table: read from comfort_nourishment.md and the 2026-12-24 catalog, not from a generator run.
