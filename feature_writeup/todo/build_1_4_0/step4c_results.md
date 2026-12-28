# Step 4c results: food values and food effects (2026-12-28)

Built, not installed, nothing run in game. Rulings: [plan](../../plan_1.4.0_build.md); brief:
[step4_5_7_food_brief.md](step4_5_7_food_brief.md) section 4. File list per feature: [step4c_files.csv](step4c_files.csv).
Short paths: ST = `development/creativeDelight/src/main/resources/kubejs_startup/`, GEN = `kubejs/generation_scripts/food/`,
VIN = `development/creativeDelight/members/vintage/src/main/java/net/ribs/vintagedelight/`.

## 1. What was done

| Ruling | State | Main file |
|---|---|---|
| B54 soups, skewers, cultures, Suspicious Stew | built | `tools/gen_dish_values.py`, `ST/creativedelight/dish_values.js` |
| B54 golden sets | built, cakes in Java | `GEN/food_tuning.json` (`golden`), `ST/goldenfood/golden_values.js`, `GoldenCakeBlock.java` |
| B34, B41, B46 Hunger and Poison | built, same generator | `GEN/dish_values.csv` |
| B50, A6 seafood | built | `ST/creativedelight/seafood_effects.js` |
| B55, B79 Blazing Apple, Golden Melon Slice, always-eat | built | `ST/hostiledelight/hostile_items.js`, `golden_values.js` |
| B57 ghost pepper Rage Aura 10 s | built | `ST/vintagedelight/vintage_items.js` |
| B24 comfort by form | built | `tools/gen_comfort_nourishment.py` |
| Cheese values | already done in 4b: 4 / 1, as Flaxen Cheese | `CheeseRegistry.java` |
| Cherry Pie | already done: slice 3 / 0.3, Speed I 30 s | - |
| Blueberry Pie slice | built: Speed II -> Speed I | `ST/delightful/delightful_foods.js` |
| Blazing Sauce, Blazing Cookie | sauce built (Fire Resistance 180 s); cookie already done | `hostile_items.js` |
| B37, B47 dust jars | already done in 3a | [step3a_results.md](step3a_results.md) |
| B44 muffins and cheeses | already done in 2b and 4b | [step4b_results.md](step4b_results.md) |
| Meat culture pot recipes 3 -> 2 | built; the mixer still makes 3 | `kubejs/data/creativedelight/kubejs/creativedelight/cultivated_meat.js` |
| Tagged jars (runner's extra) | built, both parts | `VIN/block/custom/MixedMasonJarBlock.java` |

How it fits: `gen_dish_values.py` writes the `rows` of `food_tuning.json`; the startup script hands them to the one applier.
The value a food had before is stored once in `dish_values.csv` (`base_*` columns). **Never delete that table.**

`tools/food_values.py` is new: it runs all startup scripts without the game and lists every food that differs from the
dump. Today that is 304 foods (some from earlier steps). After a restart and a new dump it must be 0.

## 2. Values, old -> new

**Soups** (hunger only; 52 of 59 change): Acacia Blossom Soup 12 -> 6, Kangaroo Stew 10 -> 14, Sopa De Macaco 5 -> 6, Creamy Onion Soup 12 -> 14, Corn Soup 10 -> 11, Cactus Chili 10 -> 14, Cactus Soup 12 -> 9, Sinigang 12 -> 14, Amberveil Stew 4 -> 6, Chorus Stew 4 -> 6, Chorus Stew 4 -> 6, Endermite Stew 4 -> 6, Endermite Stew 4 -> 6, Dragon's Breath and Chorus Soup 16 -> 14, Enderman Gristle Stew 7 -> 9, Shulker Soup 8 -> 6, Baked Cod Stew 14 -> 7, Beef Stew 12 -> 8, Bone Broth 8 -> 6, Chicken Soup 14 -> 10, Pumpkin Soup 14 -> 13, Vegetable Soup 12 -> 11, Blazing Chili 10 -> 7, Fig Chicken Stew 12 -> 11, Creamy Morel Soup 10 -> 6, Glimmering Chowder 8 -> 6, Slime Stew 4 -> 6, Potato Soup 10 -> 9, Pufferfish Broth 8 -> 14, Red Soup 10 -> 8, Tomato Egg Soup 10 -> 6, Rabbit Stew 10 -> 11, Bat Soup 7 -> 6, Cave Soup 10 -> 6, Insect Stew 8 -> 14, Adzuki Stew 8 -> 6, Strider Moss Stew 8 -> 6, Caviar Noodle Soup 12 -> 11, Glow Squid Stew 9 -> 12, Shrimp Stew 15 -> 14, Cavern Explorer Stew 10 -> 6, Miso with Bamboo Sprouts 10 -> 8, Bell Pepper Soup 6 -> 7, Calamari Soup 10 -> 12, Broccoli Soup 13 -> 12, Cacciatore 14 -> 8, Cauliflower Soup 10 -> 14, Garlic Chicken Stew 12 -> 14, Turnip Beef Stew 14 -> 10, Ghostly Chili 12 -> 14, Oatmeal 8 -> 12, Pickle Soup 13 -> 14.
Unchanged: Fish Stew 12, Noodle Soup 14, Aurora Soup 6, Beetroot Soup 6, Mushroom Stew 6, Suspicious Stew 6, Carrot Soup 12.

**Skewers** (cooked keep saturation and effects; raw ones become edible at modifier 0.3):

| Skewer | Cooked, old | Cooked | Raw | Raw effect |
|---|---|---|---|---|
| Beef Skewer | 8 | 12 | 6 | Hunger 30 s 30 % |
| Chicken Skewer | 7 | 10 | 5 | Hunger 30 s 30 %, Poison 5 s 10 % |
| Cod Skewer | 7 | 7 | 4 | - |
| Mutton Skewer | 12 | 10 | 5 | Hunger 30 s 30 % |
| Mushroom Skewer | 6 | 6 | 3 | - |
| Pork Sausage Skewer | 8 | 14 | 7 | Hunger 30 s 30 % |
| Potato Skewer | 6 | 7 | 4 | Hunger 30 s 30 % |
| Rabbit Skewer | 10 | 12 | 6 | Hunger 30 s 30 % |
| Salmon Skewer | 7 | 7 | 4 | - |
| Vegetable Skewer | 5 | 10 | 5 | - |
| Crispy Skewer | 2 | 11 | 6 | Hunger 30 s 30 % |
| End Skewer | 10 | 16 | 8 | Hunger 30 s 30 % |
| Barbecue Skewer | 8 | 7 | 4 | Hunger 30 s 30 % |
| Cave Skewer | 6 | 14 | 7 | Hunger 30 s 30 % |
| Improvised Skewer | 7 | 5 | 3 | Hunger 30 s 30 % |
| Nether Skewer | 7 | 7 | 4 | Hunger 30 s 30 % |
| Seafood Skewer | 11 | 11 | 6 | - |
| Turnip Mutton Skewer | 7 | 5 | 3 | Hunger 30 s 30 % |

**Meat cultures**: not edible -> 2 / 0.3. Beef, pork, mutton, rabbit and poultry have Hunger 30 s 30 %, poultry also Poison
I 5 s 10 %. Cod and salmon have no effect.

**Raw meat**, now Hunger 30 s 30 % (none before; other effects stay): Bison Mince, Kangaroo Shank, Loose Moose Rib, Raw Bison, Raw Bunfungus, Raw Bunfungus Drumstick, Kangaroo Meat, Raw Moose Ribs, Bile Gland, Bone Marrow, Mite Crust, Dragon Leg, Enderman Gristle, Raw Dragon Meat, Raw Dragon Meat Cuts, Raw Endermite Meat, Raw Ender Sausage, Raw Bacon, Ham, Minced Beef, Raw Mutton Chops, Raw Sausage, Raw Endermite, Raw Rack of Mutton, Raw Beef, Raw Mutton, Raw Porkchop, Raw Rabbit, Arthropod, Bat Wing, Silverfish Eggs, Spider Leg, Raw Mint Chops, Ground Strider, Hoglin Ear, Hoglin Loin, Strider Slice, Raw Duck, Raw Goose.
Raw Chicken and Raw Chicken Cuts keep Hunger and gain Poison I 5 s 10 %.

**Raw fish**, Hunger removed: Raw Perch Slice, Raw Pike Slice, Raw Perch, Raw Pike. No other raw fish had it. Pufferfish is unchanged.

**Golden and gilded, hunger / saturation modifier** (all others keep theirs):

| Food | Old | New |
|---|---|---|
| Gilded Moss Clump | 6 / 0.8 | 4 / 0.2 |
| Golden Moss Clump | 4 / 0.6 | 2 / 0.2 |
| Golden Melon Slice (`glistering_melon_slice`) | 4 / 1.2 | 4 / 0.3 |
| Golden Nutritional Bar | 10 / 0.8 | 20 / 0.55 |
| Golden Coffee Beans | 5 / 1.2 | 4 / 0.2 |
| Golden Cake slice, Gilded Cake slice | 4 / 1.2, 8 / 8 | 4 / 0.1, 8 / 0.1 |

**Golden and gilded, effects** (replace all old ones):

| Family | Golden | Gilded |
|---|---|---|
| Fruit: apple, melon, sweet and glow berries, chorus fruit | Regeneration II 5 s, Speed II 30 s, Nourishment 30 s | Regeneration III 20 s, Speed III 60 s, Nourishment 60 s |
| Veggie: beetroot, baked potato, dried kelp, moss clump | as fruit, Jump Boost for Speed | as fruit, Jump Boost for Speed |
| Carrot | as fruit, Night Vision I 60 s for Speed | as fruit, Night Vision I 120 s for Speed |
| Cooked meat, cod, salmon | Absorption II 60 s, Resistance II 15 s, Nourishment 60 s | Absorption IV 120 s, Resistance IV 60 s, Nourishment 120 s |
| Cookie, pumpkin pie, cakes, coffee beans, bread, nutritional bar, Golden Roll and slice | Regeneration II 5 s, Speed II 15 s, Nourishment 30 s | Regeneration III 20 s, Speed III 60 s, Nourishment 60 s |

The Golden Nutritional Bar and Golden Coffee Beans can now be eaten at full hunger, like the others.

**Seafood** (level I; none had an effect in the dump except the Glowing Calamari Roll's Glowing):

| Food | Effects |
|---|---|
| Guardian Roll | regeneration 5 s, water_breathing 30 s |
| Elder Guardian Roll | regeneration 5 s, water_breathing 30 s |
| Guardian Sashimi | regeneration 5 s, water_breathing 30 s |
| Spiked Tartare | regeneration 5 s, water_breathing 30 s |
| Salmon Roll | speed 5 s |
| Cod Roll | speed 5 s |
| Salmon Maki Roll Slice | speed 5 s, water_breathing 5 s |
| Salmon Maki Roll | speed 10 s, water_breathing 10 s |
| Kelp Roll Slice | water_breathing 5 s |
| Kelp Roll | water_breathing 10 s |
| Shrimp Roll | dolphins_grace 15 s, water_breathing 5 s |
| Calamari Roll | water_breathing 15 s |
| Glowing Calamari Roll | glowing 30 s, water_breathing 15 s |
| Squid Salad | water_breathing 15 s |
| Caviar Roll Slice | regeneration 15 s, water_breathing 5 s |
| Caviar Roll | regeneration 30 s, water_breathing 10 s |
| Caviar Toast | regeneration 15 s |
| Fugu Roll | poison_resistance 60 s, water_breathing 15 s |
| Nether Roll | fire_resistance 15 s |
| Sea Pickle Roll Slice | night_vision 15 s, water_breathing 15 s |
| Sea Pickle Roll | night_vision 30 s, water_breathing 30 s |

No food loses an effect here; the Spiked Tartare had Water Breathing 30 s from step 4b, so against 4b it gains only Regeneration.
**No food gives the crab effect (Resistance)**: crab and lobster are only eaten cooked.

**Single foods**: Blazing Apple 5 / 0.6 -> 6 / 0.3, Fire Resistance 30 s -> 180 s, Absorption III 30 s kept. Blazing Sauce Fire
Resistance 30 s -> 180 s. Ghost Pepper + Rage Aura I 10 s. Blueberry Pie slice Speed II -> I, 30 s.

## 3. Comfort and Nourishment, every change (B24)

97 foods, golden ones aside (section 2):

| Before | After | Foods | Which |
|---|---|---|---|
| Comfort 120 s | none | 2 | Apple Sauce Jar, Nut Mash |
| Comfort 240 s | Comfort 30 s | 1 | Rabbit Stew |
| Comfort 240 s | none | 1 | Honey Jar |
| Comfort 300 s | Comfort 240 s | 1 | Coconut Curry |
| Comfort 300 s | Comfort 60 s | 2 | Chorus Stew, Endermite Stew |
| Comfort 60 s | none | 1 | Relish Jar |
| Nourishment 180 s | none | 1 | Vinegar Jar |
| Nourishment 300 s | Comfort 60 s | 1 | Ender Paella |
| Nourishment 300 s | Nourishment 120 s | 1 | Pearl Pasta |
| Nourishment 420 s | Nourishment 240 s | 1 | Fiery Fondue |
| Nourishment 60 s | none | 1 | Pickled Carrots |
| none | Comfort 120 s | 5 | S'more, Mango Salad, Inky Caps Salad, Caesar Salad, Potato Salad |
| none | Comfort 240 s | 2 | Nutritional Bar, Oatmeal |
| none | Comfort 30 s | 2 | Beetroot Soup, Mushroom Stew |
| none | Comfort 60 s | 57 | Sopa De Macaco, Slice of Pumpkin Cake, Amberveil Stew, Amberveiled Curry, End Chicken Curry, Chorus Stew, Ender Paella, Endermite Stew, Veil of Flames Risotto, Shulker Soup, Bone Broth, Cooked Rice, Mixed Salad, Nether Salad, Cider Donut, Hops Salad, Rice Pudding, Bat Soup, Potato Salad, Adzuki Stew, Strider Moss Stew, Sea Salad, Squid Salad, Bell Pepper Soup, Turnip Salad, the 32 jellos (all of them) |
| none | Nourishment 120 s | 11 | Pike with Beetroot, Slabdish, Potato Skewer, Pearl Pasta, Twisted Cereal, Twisted Cereal, Tamale, Weird Caviar, Cheese Pizza Slice, Meat Pizza Slice, Tropical Pizza Slice |
| none | Nourishment 240 s | 7 | Deluxe Cheeseburger, Ender Bamboo Rice, Street Corn, Insect Stew, Turnip Cake, Loaded Burger, Stuffed Burrito |

A name listed twice is the bowl and the wooden or shulker bowl of one Ender's Delight dish, or two mods' Potato Salad.

Listed as `needs_effect` for a later pass: 26 foods without a form.

## 4. Defaults taken

1. A root vegetable slot counts whole vegetables only, no slices. The step 2b recipes use that slot; with the slices every
   such stew would lose 1 to 5 more hunger. So these differ from audit E's table: Beef Stew 8 (10), Chicken Soup 10 (11),
   Vegetable Soup 11 (9), Baked Cod Stew 7 (6), Red Soup 8 (6), Pufferfish Stew 14 (11), Calamari Soup 12 (11), Turnip Beef Stew 10 (11).
2. Skewers follow audit E's table exactly. The Vegetable Skewer (10) and Mushroom Skewer (6) are fixed numbers.
3. Not raw meat for the Hunger rule: Cat Food (prepared), Ghast Tentacle (removed), Flesh Slice (keeps its 80 % Hunger).
4. Blazing Apple keeps Absorption III: no ruling names it. Blazing Sauce gets the apple's Fire Resistance time.
5. Gleaming Salad keeps Nourishment 120 s. Glowing Apple and Copper Carrot get no golden effects.
6. Foods whose Comfort or Nourishment was already ruled keep its length, also where the soup's hunger moved.
7. Hoglin plates, Dragon Leg with Sauce, Stuffed Shulker Bowl and the two Vintage berry jams keep their effect. Four Abnormals
   Delight dishes have no food type and stay as they are: Dune Platter, Passion Fruit Glazed Duck, Seared Venison, Venison with
   Bamboo Shoots.
8. Raw skewers and cultures are kept out of the food types, so no "any raw meat" recipe or can takes them.

Not decided here: audit D (`fruit #5`) also wants Rage Aura **off** the mango foods and smoothies. My task did not name it, so it
is not built.

## 5. Test lines

| Setup | Action | Expected |
|---|---|---|
| New jars in, one restart, `/dumpfood` | `python3 tools/food_values.py --check` | "0 of N foods differ", exit 0. **This one check covers all of section 2 and 3** except cakes and jars |
| Same dump | `gen_dish_values.py --check` | "would change: nothing" |
| Full hunger bar | eat a slice of placed Golden Cake, then Gilded Cake | 4 and 8 hunger; Regeneration II 5 s, Speed II 15 s, Nourishment 30 s; then III 20 s, III 60 s, 60 s; no Absorption |
| Raw Beef Skewer and Raw Nether Skewer in hand | eat both | eaten; stick and blaze rod come back |
| Cooking Pot, Beef Culture, bone meal, cooking oil | cook | 2 cultures (Create mixer: 3) |
| JEI | hover Golden Apple, Shrimp Roll, Beef Culture | tooltips show the new effects |
| Survival, 2 plain jam jars placed as one block, a salted jar of the same jam | click the block with it, then break it | 3 jars show; drops 2 plain and 1 salted; the hand lost exactly 1 |
| Same, Fruits Delight jam and a renamed Vintage jar | the same | the same; name and flavor kept |
| Renamed jar | sneak-place on the ground, in water, and beside a block | one jar placed, waterlogged in water, 1 used; broken, the name is there |
| Block with one tagged and one plain jar | take jars out with an empty hand | last placed comes out first; plain jars left alone become the normal block |
| Creative | place a tagged jar | hand keeps its count |

Headless now: `python3 tools/food_values.py --test` (in check_all as `food_values`): 20 fixed values, a second run of the
scripts changes nothing, and the generator changes nothing on a dump that already has its values.

## 6. Order for step 7

1. Family rules in `tools/food_families.py`, install, restart, `/dumpall`.
2. `python3 tools/food_values.py --check`: must be 0. If not, stop here.
3. `python3 tools/food_catalog.py` (food types; raw skewers and cultures go to `excluded`), then `tools/food_families.py`.
4. `python3 tools/gen_dish_values.py`. Look at its notes: new soups or meats of step 3 show up here.
5. `python3 tools/gen_comfort_nourishment.py`.
6. If 3 to 5 changed a file: rebuild Creative Delight, restart, dump again, repeat 2.
7. `python3 tools/gen_can_types.py` once (golden can lengths 0.333 are still to be set there), then the JEI order.

Cans still have the old values until 7: they copy their source food.

## 7. Not verified

- Nothing ran in game. The headless run uses stand-ins for the game's food classes.
- The jar change is compiled only; there is no headless test for placing blocks.
- Foods registered since the last dump (muffins, the two cheeses, whole pies) are not in the prediction.
- Two soups give no bowl back in the dump (Cavern Explorer Stew, Miso with Bamboo Sprouts), so the form rule skips them.
- The Loaded Burger row is "The Burger" of the older list: same food, renamed.
