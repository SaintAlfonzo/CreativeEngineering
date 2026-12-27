# Audit E: Raspberry Pie screens and food values (2026-12-27, read-only)

Nothing was built, run or changed. Paths are repo-relative. `RP` = `development/solRaspberryPie/src/main/java/com/SaintAlfonzo/solraspberrypie`,
`CD` = `development/creativeDelight/src/main/resources/kubejs_startup`, `CDS` = `kubejs/data/creativedelight/kubejs`,
`AT` = the package of Creative Atmosphere under `development/creativeAtmosphere/src/main/java`, `CC` = `development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon`.
"Default" marks a choice of this audit that no owner ruling covers. Values come from the 2026-12-27 dump `kubejs/exported/food/`.

## Raspberry Pie screens (build :solRaspberryPie:)

### raspberry-pie-publish #40: not built, S
- File: `RP/client/DietLogPages.java`, `ProgressPage` constructor (stack map `stack`, `ix`, `iy`).
- Ruling RP-D1: 5 or more on one point fill a block 2 wide and 3 high from the bottom up.
- Change: first pass groups rungs per `window.indexOf`; second pass places them. 1 to 3: single column as today. 4: 2 x 2
  (default). 5, 6: 2 x 3, bottom row first. Columns at `x - ICON - 1` and `x + 1`, block clamped to x0..x1, rows
  `barY - 3 - ICON - row * (ICON + 2)`. Use the same spots for `shown`, `spots` and the `Hover` children.
  7 or more (default): the sixth cell draws "+N", its hover lists the rest.
- Data check: the pack ladder (`defaultconfigs/solraspberrypie/ladder.json`, 83 rungs) has at most 3 rungs on one point, the
  standalone one 4 (at 5). So the 5+ block needs an edited test ladder to be seen; RPI-40 must say so.

### raspberry-pie-publish #41: not built, S
- File: `development/solRaspberryPie/src/main/resources/solraspberrypie/default_ladder.json` (standalone only; the pack uses defaultconfigs).
- Thresholds: unlock Jump Boost I 8.8 -> 1; Luck I 12.8 -> 3.5; Night Vision 17.1 -> 5; Water Breathing 21.5 -> 5;
  Regeneration 5 -> 10. Flat Speed I 1 -> 8.8; Haste I 3.5 -> 12.8; Strength I 5 -> 17.1; Regeneration I 10 -> 21.5.
- Keep the array sorted by threshold. `_comment` ends with "Apple Pie's flat rungs grant them before the first slot": no longer true, reword.
- `LadderLoader` replaces unedited world copies by the `ladder.json.seeded` hash; edited copies stay. Check: `tools/test_rp_ladder.sh`.

### raspberry-pie-publish #42 and #44: not built, S together
- File: `RP/logic/SlotActions.java`, `Sim.lostLines`: one line per rung, no source.
- #42: sum HEALTH rungs into one `hearts(sum)` line, ATTRIBUTE rungs per attribute id into one line.
- #44: append the source. FLAT -> permanent (`solraspberrypie.preview.flat` exists), slot effect -> "(slot N)", the edited slot -> "(this slot)".
  New lang keys `solraspberrypie.preview.from_slot`, `.this_slot`.
- Pitfall: `slotEffects` loses the slot index and `sim.slots` is already shifted on a drop; look the index up in the original `d.slots`.
- Lines are server-built Components, so no packet change. Applies to the change and the drop preview.

### raspberry-pie-publish #45: not built, S
- File: `RP/client/EffectScreen.java`, end of `drawConfirm`: the loop stops at `top + height0 - 30` and drops the rest.
- Change: columns of `(panelW - 16) / 3`, next column at the bottom limit, up to 3; cut text with `font.plainSubstrByWidth`, full text in a hover. Keep the yellow flag.

### raspberry-pie-publish #46: done, close
- Owner RP-D6 (2026-12-26): short hover tips are enough; user check CQ-RPI-67 passed 2026-12-24. Code: `EffectScreen.addTagline`, `InventoryWidget.tooltip`.

### raspberry-pie-publish #48: not built, M
- Files: `RP/mixin/client/CarrotBookScreenMixin.java` (tracks only the `eaten_foods` page range), `RP/client/FoodDictionarySort.java` (`cycleEaten`), `RP/RpConfig.java` (`UneatenSort`, no `next`).
- Ruling D7: all not-eaten sorts. Change: track the `uneaten_foods` range too (lang key `gui.solcarrot.food_book.uneaten_foods` confirmed in
  `DecompiledMods/SoL-Carrot-1.19.2-1.14.0`), pick button state, icon and tooltip by the range of the open page; add
  `UneatenSort.next(customConfigured)` and `cycleUneaten()` (save the config, re-init, `switchToPage(page)`).
- New lang `solraspberrypie.fooddict.sort.mod_name|name|easiest|hardest`; icons are vanilla items (default: bookshelf, name tag, bread, enchanted golden apple).
- Pitfall: the uneaten order is also the tie-break of the eaten sorts.

### raspberry-pie-publish #50: not built, M
- File: `RP/client/LiquidDietLogScreen.java` (flat fills, 196 x 196, 10 x 8 grid, no overview). Data: `ClientState.state.drinks` (unique, by recency, max 256).
- Rulings: Apple Pie's book background, overview page as proposed, mirror the Food Dictionary's all/recent setup.
- Change: draw `solapplepie:textures/gui/food_book.png`, region 0,0 186 x 192 of 256 x 256, by reference (no texture file, no source row).
  Grid 8 columns of 18 px; page number at y + 156, flip buttons at y + 152 as in Apple Pie. Pages: overview ("Drinks tasted: N of M", M = items in
  `#solraspberrypie:drinks`, last drink, count per type), tasted (recent first), not yet tasted.
- Drink types come from the pack tags `creativedelight:food_family/drink/*` and `alcohol/*`: read them generically and hide the block when absent, as the jar must not depend on CD.

### raspberry-pie-publish #51: not built, M (client look first)
- Files: `RP/client/ClientSetup.java` 42-60 (hooks `InventoryScreen` only), `RP/client/InventoryWidget.java`, `RP/client/EffectFilter.java` (`inventory()`).
- The pack's creative mode opens `InventoryScreen` (Common `CreativeMenuDisableMixin`, `[creative_menu] disabled = true`), so by reading the code the widget should already
  draw there. Not seen in game: goes to user_checks.
- For the standalone jar: accept `AbstractContainerScreen`; for `CreativeModeInventoryScreen` only on the survival inventory tab; recipe-book check only for `InventoryScreen`;
  shift x by `xSize - 176` where relX >= 176 (creative is 195 x 136).
- Bug to fix with it: `EffectFilter.inventory` hides diet effects on the creative screen although no widget draws there.

### raspberry-pie-publish #54: not built, S
- Text: "And finally, a wafer-thin mint". Nothing in the repo yet.
- Taglines are generated: `tools/gen_rp_ladder.py` writes them from the `tagline` column of `kubejs/generation_scripts/food/rp_ladder.csv` into both lang files. Do not hand-edit the
  tagline block. Saturation is CSV line 63; its key is `solraspberrypie.tagline.minecraft.saturation.1`.
- Change (default): an optional second key `<tagline key>.joke`, drawn by `EffectScreen.addTagline` when `I18n.exists`; append the joke to
  `effect.minecraft.saturation.description` in `kubejs/assets/creativeengineering/lang/en_us.json:24`.

## Steady

### food-tuning #68: not built, M (jars Creative Common and Creative Atmosphere)
Steady is `fruitsdelight:astringent`. Implemented: `CC/effect/SteadyRules.java` (`isSteady`, slippery) and the mixins `SteadyBlockTriggersMixin`, `SteadyDripleafMixin`,
`SteadyWeightedPlateMixin` (`creativecommon.mixins.json:97-99`). Ruling: Steady removes every run speed slowdown, keeps speed gains, and cancels the fake camera sinking.

| Path | Where | Change |
|---|---|---|
| Block speed factor (soul sand, honey 0.4) | `LivingEntity.getBlockSpeedFactor` (`m_6041_`) | Common mixin at RETURN: below 1 and steady -> 1 |
| Slime and other `stepOn` momentum cuts (Create sticker, BOP flesh and webbing, Snow Real Magic, Supplementaries soap, Creative Flesh entrails) | `Block.stepOn` (`m_141947_`) call in `Entity.move` (`m_6478_`) | One Common mixin: keep the horizontal delta from before the call when it was reduced and steady |
| BlockRunner tiers below 1 (natural_rough .92, soft .88, dust .85, confectionery .85, tilled .80, leaves .78, snow .75, sticky .65, spongy .60, very_sticky .45) | Atmosphere `mixin/BlockRunnerBlockStateMixin`, `surface/SurfaceLayers.sunkInSnow` | Last step (after FrozenMobs): remove modifier `SPEED_MODIFIER_BLOCK_SPEED_UUID` when its amount is below 0 and steady |
| Sticky body state after honey or slime | Atmosphere `temperature/Sticky.java` `onLivingTick` | Multiplier 1 when steady |
| Fake sinking depth | Atmosphere `surface/SinkingRender.depth()` | Return 0 when steady; covers `CameraSinkMixin` and `EntitySinkRenderMixin` |

- Pitfall: BlockRunner re-evaluates only when the block below changes. On effect start remove a negative modifier; on Remove and Expired null `LivingEntity.lastPos` (`f_20956_`, accessor).
- Pitfall: a client does not know other players' effects, so their models still sink on your screen.
- Left out (default), as they are not run speed: walk-through tiers (cobweb, crops, leaf piles, snow layers), `makeStuckInBlock`, honey jump factor, the Slowness effect, sticky fluid drag.
- Texts: `kubejs/assets/creativecommon/kubejs/effects/effect_names.js:12-18`, `rp_ladder.csv:9` (then `gen_rp_ladder.py`), `effects.md:156`, `raspberry_pie.md:1107-1111`.

## Golden food

### food/types-and-tuning #3: partial, M
Built: `CD/goldenfood/golden_values.js` (INPUTS, PAIRS) with golden 2, gilded 4, cap 20 in `kubejs/generation_scripts/food/food_tuning.json`. Missing (FV1):

| Food | Now | Target | Where |
|---|---|---|---|
| Glistering Melon Slice | 4 / 1.2 | 4 / 0.3 | drop the copy in `CD/minecraft/food_values.js`, add input `melon` |
| Golden / Gilded Moss Clump | 4 / 0.6, 6 / 0.8 | 2 / 0.2, 4 / 0.2 | new pairs, moss clump is 1 / 0.2 |
| Golden Nutritional Bar | 10 / 0.8 | 20 / 0.55 | bar is 10 / 0.55 |
| Golden Coffee Beans | 5 / 1.2 | 4 / 0.2 | recipe input is the tag `i.t_coffee_ingredients` (`CDS/rusticdelight/golden.js:15`); members are coffee beans and roasted coffee beans; base is the roasted 2 / 0.2, default |
| Golden / Gilded Cake slice | 4 / 1.2, 8 / 8.0 | 4 / 0.1, 8 / 0.1 | `development/creativeDelight/members/golden/src/main/java/com/SaintAlfonzo/creativedelight/golden/content/GoldenCakeBlock.java`, enum `Slice` |

PAIRS must take gilded targets too. The Golden Roll slice is not in the ruling and keeps 10 / 0.5. Update golden_food.md 3.6.

### food/types-and-tuning #24 and food-tuning #73: not built, M
| Family | Golden | Gilded |
|---|---|---|
| Fruit | Regeneration II 5 s, Speed II 30 s, Nourishment 30 s | Regeneration III 20 s, Speed III 60 s, Nourishment 60 s |
| Veggie | as fruit, Jump Boost for Speed; golden carrot Night Vision 60 s | as fruit, Jump Boost for Speed; carrot Night Vision 120 s |
| Meat and fish | Absorption II 60 s, Resistance II 15 s, Nourishment 60 s | Absorption IV 120 s, Resistance IV 60 s, Nourishment 120 s |
| Sweets and meals | Regeneration II 5 s, Speed II 15 s, Nourishment 30 s | Regeneration III 20 s, Speed III 60 s, Nourishment 60 s |

- Members. Fruit: apple, melon slice, sweet and glow berries, chorus fruit, glistering melon. Veggie: carrot, beetroot, baked potato, dried kelp, moss clump. Meat and fish: beef,
  porkchop, mutton, chicken, rabbit, cod, salmon. Sweets: cookie, pumpkin pie, both cakes, coffee beans (ruled). Meals: bread, nutritional bar, golden roll and slice.
- Home: families and sets in `food_tuning.json`, applied in `golden_values.js` (clear effects, add the set, always edible). Amplifier is level minus 1. Cakes: `Slice` in Java.
- Pitfall: Nourishment is overwritten later (priority -100) by `CD/creativedelight/comfort_nourishment.js`. Change `GOLDEN_TYPES` in `tools/gen_comfort_nourishment.py` to seconds per
  family and the pins in `kubejs/generation_scripts/food/comfort_nourishment_pins.csv` (now 120 s and 240 s), then rerun.
- Blazing Apple, Glowing Apple and Copper Carrot get the golden family tag only (default); they have no golden effects now (Copper Carrot gives Poison I 30 s).

### mod-integration #108: partial, S
- Every golden and gilded food can be eaten at full hunger except `miners_delight:golden_nutritional_bar` and `rusticdelight:golden_coffee_beans` (then the canned bar after a
  regenerate). Set the flag in `golden_values.js`. If the family additions count as golden: Blazing and Glowing Apple already have the flag; Copper Carrot and Gleaming Salad do not.
- Docs only: `roll_delight.md` ROLL-25 says the Golden Roll is refused at full hunger; test SQ-ROLL-11 to rewrite.

## Computed values: home
Use a generator plus a small startup script, not a live script: recipes and tags are not loaded when startup `ItemEvents.modification` runs. `tools/gen_dish_values.py` (new) reuses `Values`,
`pick_recipe` and `is_slot` of `tools/gen_comfort_nourishment.py`, reads the food, recipe and tag dumps, and writes a review CSV (food, recipe, inputs, input hunger, old, new, outlier)
and a section of `food_tuning.json`. The startup script reads it with `global.genText` at priority about -60 (after food_value_copies and cheese_values, before golden -50 and comfort -100)
and sets hunger only; saturation modifier and effects stay. A new JSON file (instead of a section) must also be listed in `development/creativeDelight/build.gradle:89` and `tools/build_deploy.py`.
Pitfall: base values must be recorded once, or a rerun on a new dump computes a dish made from another changed dish twice.

### food/types-and-tuning #8: not built, M
- Ruling FV2: 1.5 x ingredient hunger, held 6 to 14. Bayberry Soup is already a drink (`fruitsdelight:bayberry_soup`, "Bayberry Juice", in `solraspberrypie:drinks`, 0 / 0); only its can
  still sits in the soup section of `tools/gen_can_types.py`.
- A tag slot has many members. "low" takes the lowest, "typical" the median. Default: typical, because low is pulled down by cut pieces. Raw eggs, mushrooms, milk and rice count 0.
- Full list with recipe and inputs per soup: `feature_writeup/todo/cooking_1_4_0/soup_out.txt`. Format there: now, input hunger, median input, new (low), med (typical).
- Outliers, now -> low (typical): Baked Cod Stew 14 -> 6 (6), Cacciatore 14 -> 8 (8), Acacia Blossom 12 -> 6 (6); Red, Tomato Egg, Cave, Creamy Morel and Cavern Explorer 10 -> 6 (6);
  Insect Stew 8 -> 14 (14), Guardian Soup 4 -> 9 (9), Cactus Chili 10 -> 14 (14), Oatmeal 8 -> 12 (12, honey counts as food).
- Large gap between the two methods: Corn 10 -> 6 (11), Calamari 10 -> 6 (11), Cauliflower 10 -> 9 (14), Pumpkin 14 -> 9 (13).
- No usable recipe: Suspicious Stew, keep 6. Several cheese soups were set by hand in `CD/creativedelight/cheese_values.js` (Broccoli Soup 13): the generator overrides them.

### food/types-and-tuning #19: not built, M
- Ruling FV4: cooked 1.2 x ingredient hunger, raw half of that (replaces mutton 9 and rabbit 8 of 2026-11-02). Inputs: `CDS/barbequesdelight/skewers.js` 29-133. The recipe dump has
  empty inputs for `barbequesdelight:skewering`, so the generator needs a counts table or must read that file.
- Use the raw ingredients: the craft from cooked food uses 5 pieces (cooked mutton 30 -> 36, over the cap of 20). Rounding half up (default).

| Skewer | Raw inputs | Now | Cooked | Raw |
|---|---|---|---|---|
| Beef | 2 beef 6, 2 cabbage 4 | 8 | 12 | 6 |
| Chicken | 2 chicken 4, 2 onion 4 | 7 | 10 | 5 |
| Cod, Salmon | 2 fish 4, 2 tomato 2 | 7 | 7 | 4 |
| Mutton | 4 mutton 8 | 12 | 10 | 5 |
| Pork | 4 pork 12 | 8 | 14 | 7 |
| Potato | 2 potato 2, 2 bacon 4 | 6 | 7 | 4 |
| Rabbit | 2 rabbit 6, 2 cabbage 4 | 10 | 12 | 6 |
| Vegetable | 2 vegetable, 2 fruit, about 8.5 | 5 | 10 | 5 |
| Mushroom | mushrooms are no food, 0 | 6 | keep 6 | 3 |
| Barbecue | onion 2, tomato 1, meat 3 | 8 | 7 | 4 |
| End | mollusk 1, dragon meat 8, chorus 4 | 10 | 16 | 8 |
| Improvised | cave carrot 3, mushroom 0, bat wing 1 | 7 | 5 | 3 |
| Nether | propelpearl 2, strider 4 | 7 | 7 | 4 |
| Seafood | shrimp 4, calamari 2, sea pickle 3 | 11 | 11 | 6 |
| Turnip Mutton | mutton 2, turnip 2 | 7 | 5 | 3 |
| Crispy | crust 1, 2 chorus 8 | 2 | 11 | 6 |
| Cave | glow berries 2, spider leg 6, rotten flesh 4 | 6 | 14 | 7 |

- Outliers: Crispy +9, Cave +8, End +6, Pork +6; Mushroom has no computable value (keep 6, default).
- The raw skewers are not edible today (`BBQItems.java` enum `Skewer`, `PackRawSkewers.java`, both under `development/creativeDelight/members/barbeques/`). `global.foodValueCopies.<key>.absolute`
  can make a non-food edible. Meat ones follow raw chicken (Hunger 30 s, 30%, `meat`), decided 2026-11-02.
- Kebab Wrap, Kebab Sandwich and Bibimbap are static 0.8 x values from the old skewers in `BBQItems.java`: leave (default) or recompute.

## Other values

### food/types-and-tuning #9: not built, S
- Cultures are plain items (`CD/creativedelight/cultures.js`). Add `global.foodValueCopies` rows for `culture_beef|pork|mutton|poultry|rabbit|cod|salmon` = `'chicken'` (2 / 0.3, Hunger 30 s 30%).
- `CDS/creativedelight/cultivated_meat.js`: the 7 `R.fdCooking` outputs 3 -> 2; `createMixing` stays 3; fix the "same 1 -> 3" comment. Docs: pack_hygiene PH-25, PH-34.

### food/types-and-tuning #20: not built, M
- `feature_writeup/todo/food_drafts/seafood_effects.csv` still has draft values. Computed from the recipes by plan 4.19 (all level I; whole roll = 2 x its slice):

| Food | Result |
|---|---|
| Salmon Roll, Cod Roll; raw and cooked salmon and cod slices | Speed 5 |
| Salmon Maki Roll Slice / Roll | Speed 5 + Water Breathing 5 / Speed 10 + Water Breathing 10 |
| Kelp Roll Slice / Roll | Water Breathing 5 / 10 |
| Shrimp Roll | Dolphin's Grace 15 + Water Breathing 5 (dried kelp) |
| Shrimp Slices, Fried Shrimp | Dolphin's Grace 15 |
| Calamari Roll, Squid Salad, Grilled Squid Tentacles, Squid Rings | Water Breathing 15 |
| Caviar | Regeneration 15 |
| Caviar Roll Slice / Roll | Regeneration 15 + Water Breathing 5 / Regeneration 30 + Water Breathing 10 |
| Elder Guardian Roll, Guardian Roll, Guardian Sashimi, Spiked Tartare | Water Breathing 30 + Regeneration 5 |
| Fugu Roll | `alexsmobs:poison_resistance` 60 + Water Breathing 15 |
| Nether Roll | Fire Resistance 15 |
| Sea Pickle Roll Slice / Roll | Night Vision 15 + Water Breathing 15 / 30 + 30 (squid 15 beats kelp 5) |
| Crab Rangoon, Cooked Crab Leg | Resistance 15 |
| Kelp Encrusted Cod | Speed 5 + Water Breathing 5 |
| Cherry Blossom Roll | none: its inputs are cherry leaves and rice; the draft's Water Breathing has no source |

- Only Salmon Maki, Kelp, Caviar and Sea Pickle rolls have a slice (cut into 3). Other rolls are single pieces.
- Not found in the recipe dump: Guardian Roll, Caviar, Grilled Squid Tentacles (values above follow the name).
- Defaults: the same effect from two ingredients keeps the longest; caviar as an alternative input gives nothing extra.
- None of the 32 listed foods has an effect today (dump).
- Foods outside the sheet that the ingredients cover: `feature_writeup/todo/cooking_1_4_0/sea_out.txt` (pattern match over ids and recipes, so check each line; known wrong matches: raw cod, raw and cooked fish showing Water
  Breathing 15, Ghast Tentacle, tropical fish and pufferfish as Speed). Default: apply to fish, roll, meal, soup, stuffed, sandwich and salad foods; skip candy, drinks, alcohol, pickles.
- Lobster is not named in 4.19; that list files it under shrimp. Leave it without an effect (default).
- Home: new CD startup rows, `global.foodValueCopies.<key> = { absolute: { keepEffects: true, effects: [...] } }`, `requireEffects` for `alexsmobs:poison_resistance`.

### food/types-and-tuning #1: partial, L (not in the prompt's scope E)
- Built: the golden section of `food_tuning.json`. Open: D6, raw meat and fish follow raw chicken's Hunger chance. Of 78 foods in the raw meat and fish families 8 have a Hunger effect today.
- Open: raw chicken alone gets an extra poison chance; no number is recorded. See Missing values.
- Conflict to watch: D6 would also put Hunger on the raw salmon and cod slices that #20 gives Speed.

### food/types-and-tuning #13: partial, M (belongs to prompt scope B and C)
- `tools/food_families.py` has families and subfamilies; `RULES` does not have the 4.15, 4.18 and 4.19 rulings; `sandwich/{burger,roll,square,toast}` become one type and wraps their own;
  apply the `your_change` column of `food_family_review.csv`.

### food-tuning #1: not built, audit only, S
Dragon foods today (hunger / modifier, effects):

| Food | Value | Effects |
|---|---|---|
| Raw Dragon Meat, Dragon Leg | 8 / 0.6 | none |
| Raw Cuts | 3 / 0.6 | none |
| Roasted Meat, Smoked Leg | 15 / 0.6 | Regeneration II 15 s |
| Roasted Cuts | 6 / 0.6 | Regeneration II 5 s |
| Roasted Steak | 18 / 0.5 | Regeneration II 25 s, Nourishment |
| Leg with Sauce | 10 / 0.7 | Absorption III 75 s, Regeneration II 15 s, Nourishment |
| Meat Stew | 10 / 0.6 | as Leg with Sauce plus Strength II 30 s |
| Steamed Egg | 12 / 0.6 | Absorption, Regeneration, Strength, Resistance III 60 s, Nourishment |
| Fried Egg | 20 / 0.5 | Regeneration, Strength, Resistance III 240 s |
| Liquid Egg | 14 / 0.5 | Regeneration, Strength, Resistance I 60 s, Blindness 20 s |
| Breath and Chorus Soup | 16 / 0.6 | Regeneration II 20 s, Strength II 60 s, Resistance I 60 s, Nourishment |
| Breath Soda | 0 / 0 | Strength II 60 s, Resistance I 60 s |
| Dragon Tonic | 0 / 0 | none in the dump |

- Outlier: the Fried Egg has the Steamed Egg's levels for 4 x the time. The meats lack the meat flag. No Dragon Egg Cake in the dump.
- No ruling on targets, so the row can only be reported.

### food-tuning #15: not built, blocked, S
- The CUSTOM sort is built and hidden while `[foodDictionary] customOrder` is empty. The owner said to wait for the JEI food family order; `jei/jei-ordering #2` "Fill the tree" is still In Progress. Leave it.
- Later: a generated id list in `config/solraspberrypie-client.toml` plus its `configs_edited/root_config` copy.

### cans/canning #1: partial, S/M, last
- Ruling CK2: meal, pie, feast and drink cans follow the food values. `tools/gen_can_types.py` SECTIONS already multiplies the source food, so a rerun after a new food dump follows.
- Change: golden `dur` 0.25 -> 0.333 (decided, D-B); remove "placeholder" and TBD comments there and in `CDS/creativedelight/canning.js` (507, 516, about 542, 564, 571, 598); move the Bayberry can to
  the drink section; update can_parity.md 3.1 and 4, cans.md.
- Order: install, restart, `/dumpfood`, `tools/food_catalog.py`, `tools/gen_can_types.py`, `tools/can_audit.py`, build CD (and Common when `item_dict` changes), restart.
- Pitfall: `kubejs/exported/food/catalog.json` is of 2026-12-24, older than the 2026-12-27 `foods.json`; regenerate it first.
