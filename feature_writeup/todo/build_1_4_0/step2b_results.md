<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 2b: food recipe scripts (2026-12-27)

Built from section 2 "P1" of [step4_5_7_food_brief.md](step4_5_7_food_brief.md) and rulings B94 to B96 of
[plan_1.4.0_build.md](../../plan_1.4.0_build.md). Written from the recorded recipe calls of all Creative Delight server
scripts before and after the change, with the old state of mod recipes from `kubejs/exported/food/recipes.json`.
Not run in game yet.

How to read the table: `#name` is a tag (`forge`, `minecraft` and `creativedelight` tags without their namespace),
"slot" rows change one ingredient of a recipe that otherwise stays, `-` means there was no such recipe, `-> 2` is the
result count when it is more than one. Slice & Dice's mixer copies follow the pot recipes and are not listed. Grid recipes
of cooked dishes stay `_manual_only`.

## Recipes

| Dish | Station | Old inputs | New inputs |
|---|---|---|---|
| Adzuki Curry | Grid | roasted_adzuki_beans + dried_banana + #crops/carrot + pumpkin_slice + bowl | roasted_adzuki_beans + dried_banana + #heatless_root_vegetables + any of (pumpkin_slice, #vegetables) + bowl |
| Adzuki Curry | Pot | adzuki_beans + banana + carrot + pumpkin_slice | adzuki_beans + banana + #root_vegetables + any of (pumpkin_slice, #vegetables) |
| Adzuki Stew | Pot | 2 adzuki_beans + beetroot + #crops/tomato + brown_mushroom | 2 adzuki_beans + #root_vegetables + #crops/tomato + brown_mushroom |
| Apple Juice | Kettle | - | 2 apple on water |
| Assorted Salad | Grid | slot #crops/cabbage | slot #salad_ingredients |
| Baked Cod Stew | Pot | #raw_fishes/cod + #vegetables/potato + #eggs + #crops/tomato | #raw_fishes/cod + #root_vegetables + #eggs + #crops/tomato |
| Bat Soup | Grid | - | bone_broth + 3 smoked_bat_wing |
| Bat Soup | Mixer | - | 250 mB #forge:fluid/bone_broth + bowl + 3 smoked_bat_wing |
| Beef Stew | Grid | bone_broth + #cooked_beef + #crops/carrot + #baked_potatoes | bone_broth + #cooked_beef + #heatless_root_vegetables + #baked_potatoes |
| Beef Stew | Mixer | 250 mB #forge:fluid/bone_broth + bowl + #cooked_beef + #crops/carrot + #baked_potatoes | 250 mB #forge:fluid/bone_broth + bowl + #cooked_beef + #heatless_root_vegetables + #baked_potatoes |
| Beef Stew | Pot | #raw_beef + carrot + #vegetables/potato | #raw_beef + 2 any of (#vegetables/potato, #crops/carrot, #crops/beetroot) |
| Beer | Keg | wheat + dandelion + brown_mushroom on water | 2 hops + dandelion + brown_mushroom on water |
| Bellini Cocktail | Keg pouring | - | 250 mB bellini_cocktail |
| Bellini Cocktail | Keg | - | 2 #fruits/peach + #sweeteners/brewing + #ice_cubes on rice_wine |
| Bellini Cocktail | Pot | #sweeteners/drink + #ice_cubes + 2 #fruits/peach | removed |
| Blazing Chili | Pot | 2 blaze_powder + 2 nether_wart + roasted_coffee_beans + #raw_beef | 2 blaze_powder + 2 nether_wart + roasted_coffee_beans + #food_type/raw/meat |
| Blueberry Juice | Kettle | - | 2 blueberry on water |
| Bone Gelatin | Grid | bone + slime_ball + glass_bottle | removed |
| Braised Sea Pickle | Grid | - | 2 sea_pickle + 2 #mushrooms + bowl |
| Braised Sea Pickle | Pot | 2 sea_pickle_slices + 2 brown_mushroom | 2 sea_pickle_slices + 2 #mushrooms |
| Braised Sea Pickle | Pot | sea_pickle + 2 brown_mushroom | sea_pickle + 2 #mushrooms |
| Cactus Chili | Pot | #raw_pork + #crops/cactus + tomato_sauce + #delightful:hot_spices + #crops/corn | #food_type/raw/meat + #crops/cactus + tomato_sauce + #delightful:hot_spices + #crops/corn |
| Caesar Salad | Grid | #crops/cabbage + #crops/tomato + #cheese + #bread + bowl | #salad_ingredients + #crops/tomato + #cheese + #bread + bowl |
| Calamari Soup | Grid | bone_broth + 2 #cooked_fishes/calamari + #baked_potatoes + #crops/onion + #milk | bone_broth + 2 #cooked_fishes/calamari + #heatless_root_vegetables + #crops/onion + #milk |
| Calamari Soup | Mixer | 250 mB #forge:fluid/bone_broth + bowl + 2 #cooked_fishes/calamari + #baked_potatoes + #crops/onion + #milk | 250 mB #forge:fluid/bone_broth + bowl + 2 #cooked_fishes/calamari + #heatless_root_vegetables + #crops/onion + #milk |
| Calamari Soup | Pot | #raw_fishes/calamari + #vegetables/potato + #vegetables/onion + #milk | #raw_fishes/calamari + #root_vegetables + #crops/onion + #milk |
| Candied Salad | Grid | slot fern | slot #greens |
| Candy | Grid | #sweeteners + paper + honey_bottle | #sweeteners + paper + any of (honey_bottle, honeycomb) -> 8 |
| Cave Soup | Grid | - | bone_broth + baked_cave_carrot + red_mushroom + 3 brown_mushroom |
| Cave Soup | Mixer | - | 250 mB #forge:fluid/bone_broth + bowl + baked_cave_carrot + red_mushroom + 3 brown_mushroom |
| Caviar Noodle Soup | Grid | - | bone_broth + #pasta + #crops/onion + bamboo + 2 salmon_eggs |
| Caviar Noodle Soup | Mixer | - | 250 mB #forge:fluid/bone_broth + bowl + #pasta + #crops/onion + bamboo + 2 salmon_eggs |
| Caviar Roll | Assembly | - | cooked_rice: any of (salmon_eggs, ancient_fish_eggs), cooked_rice, cooked_rice, dried_kelp, dried_kelp, dried_kelp |
| Century Egg | Pickling jar | #eggs + coal + #salt | pickled_egg + coal |
| Cheesy Fish Pasta | Grid | flaxen_cheese_wedge + #pasta + tomato_sauce + 2 #cooked_fishes | bone_broth + flaxen_cheese_wedge + #pasta + tomato_sauce + 2 #cooked_fishes |
| Cherry Juice | Kettle | - | 2 cherry on water |
| Chicken Soup | Pot | #raw_chicken + carrot + #salad_ingredients + #vegetables | #raw_chicken + #root_vegetables + #salad_ingredients + #vegetables |
| Chocolate Milk Bottle | Kettle | - | cocoa_powder + #sweeteners/drink on milk |
| Chocolate Night Berries | Pot | - | 2 spider_eye + 3 bar_of_chocolate -> 2 |
| Chocolate Nut Granola Bar | Grid | slot honey_bottle | slot any of (honey_bottle, honeycomb) |
| Chocolate Strawberries | Pot | - | 2 #fruits/strawberry + 3 bar_of_chocolate -> 2 |
| Chorus Fruit Wine | Barrel | - | 3 chorus_fruit_grain on white grape juice |
| Chorus Fruit Wine | Pot | #sweeteners/drink + 2 any of (chorus_fruit, chorus_fruit_grain) | removed |
| Cloud Latte | Kettle | - | bottled_cloud + cocoa_beans on milk |
| Cod Deluxe | Grid | 2 #cooked_fishes/cod + #crops/beetroot + cooked_rice + tomato_sauce + bowl | 2 #cooked_fishes/cod + #heatless_root_vegetables + cooked_rice + tomato_sauce + bowl |
| Cod Deluxe | Pot | #raw_fishes/cod + #crops/beetroot + #crops/rice + #crops/tomato | #raw_fishes/cod + #root_vegetables + #crops/rice + #crops/tomato |
| Cod Roll | Grid | 2 cod_slice + cooked_rice | cod_slice + any of (cod_slice, salmon_eggs) + cooked_rice -> 2 |
| Coffee-Braised Beef | Grid | 2 #cooked_beef + #rusticdelight:coffee_food_ingredients + #crops/carrot + #baked_potatoes + bowl | 2 #cooked_beef + #rusticdelight:coffee_food_ingredients + 2 #heatless_root_vegetables + bowl |
| Coffee-Braised Beef | Pot | #raw_beef + #rusticdelight:coffee_food_ingredients + #vegetables/carrot + #vegetables/potato | #raw_beef + #rusticdelight:coffee_food_ingredients + 2 #root_vegetables |
| Coleslaw | Grid | zucchini + #vegetables/potato + #crops/carrot + #crops/cabbage + bowl | zucchini + 2 #root_vegetables + #salad_ingredients + bowl |
| Cooked Veggie Patty | Cutting board | baked_cave_carrot | removed |
| Cornbread Stuffing | Pot | cornbread + #vegetables + any of (baked_potato, baked_sweet_potato) + sweet_berries | cornbread + #vegetables + any of (baked_potato, baked_sweet_potato) + #berries |
| Creamy Corn Drink | Kettle | - | #crops/corn + #sweeteners/drink on milk |
| create_central_kitchen:mixing/chorus_fruit_wine | Mixer | #sweeteners + 2 chorus_fruit + 250 mB water | removed |
| Crimson Lasagna | Oven | - | 2 scarlet_cheese_wedge + #crops/beetroot + tomato_sauce + #pasta |
| Crimson Lasagna | Pot | 2 scarlet_cheese_wedge + #crops/beetroot + tomato_sauce + #pasta | removed |
| Deluxe Granola Bar | Grid | slot honey_bottle | slot any of (honey_bottle, honeycomb) |
| Duck Noodles | Grid | 2 #cooked_duck + #pasta + #crops/carrot + #soup_veggie_cooked + bowl | 2 #cooked_duck + #pasta + #heatless_root_vegetables + #soup_veggie_cooked + bowl |
| Duck Noodles | Pot | #raw_duck + #pasta + #crops/carrot + #vegetables | #raw_duck + #pasta + #root_vegetables + #vegetables |
| Egg Fried Rice | Grid | cooked_rice + 2 #cooked_eggs + #crops/carrot + #crops/onion | cooked_rice + 2 #cooked_eggs + #heatless_root_vegetables + #crops/onion |
| Egg Fried Rice | Pot | #crops/rice + #eggs + carrot + #crops/onion | #crops/rice + #eggs + #root_vegetables + #crops/onion |
| Egg Roll | Assembly | - | cooked_rice: fried_egg, fried_egg, dried_kelp -> 2 |
| Elder Guardian Roll | Assembly | - | cooked_rice: elder_guardian_slice, elder_guardian_slice -> 2 |
| Elder Guardian Roll | Grid | 2 elder_guardian_slice + cooked_rice | 2 elder_guardian_slice + cooked_rice -> 2 |
| End Mixed Salad | Grid | slot #crops/cabbage | slot #salad_ingredients |
| Ender Bamboo Rice | Grid | bamboo + cooked_rice + 2 roasted_dragon_meat + chorus_succulent + #crops/carrot + #crops/onion | bamboo + cooked_rice + 2 roasted_dragon_meat + chorus_succulent + #heatless_root_vegetables + #crops/onion |
| Ender Bamboo Rice | Pot | bamboo + #crops/rice + #raw_dragon_meat + chorus_succulent + carrot + #crops/onion | bamboo + #crops/rice + #raw_dragon_meat + chorus_succulent + #root_vegetables + #crops/onion -> 2 |
| Field Salad | Grid | 2 any of (#salad_ingredients, #flowers) + #field_salad/green + #field_salad/root + #berries + #field_salad/nut + bowl | 2 any of (#salad_ingredients, #flowers) + #greens + #foraged + #berries + #field_salad/nut + bowl |
| Fish and Chips | Pot | #rusticdelight:cooking_oil + #food_type/raw/fish + 2 #sliced_potato | #rusticdelight:cooking_oil + #raw_fish_no_roe + 2 #sliced_potato |
| Fried Mushrooms | Pot | #rusticdelight:cooking_oil + brown_mushroom + red_mushroom + #vegetables/onion | #rusticdelight:cooking_oil + 2 #mushrooms + #crops/onion |
| Fruit Salad | Assembly | bowl: apple, #fruit_salad_slice, #fruit_salad_slice, #berries, #berries, pumpkin_slice | bowl: #tree_fruit, any of (#fruit_salad_slice, pumpkin_slice), any of (#fruit_salad_slice, pumpkin_slice), #berries, #berries, #vine_fruit -> 2 |
| Fruit Salad | Grid | apple + 2 #fruit_salad_slice + 2 #berries + pumpkin_slice + bowl | #tree_fruit + 2 any of (#fruit_salad_slice, pumpkin_slice) + 2 #berries + #vine_fruit + bowl |
| fruitsdelight:mixing/flowing_bellini_cocktail | Mixer | #sweeteners/drink + #ice_cubes + 2 #fruits/peach | removed |
| Fruity Granola Bar | Grid | slot honey_bottle | slot any of (honey_bottle, honeycomb) |
| Fugu Roll | Assembly | - | cooked_rice: fugu_slice, fugu_slice -> 2 |
| Fugu Roll | Grid | 2 fugu_slice + cooked_rice | 2 fugu_slice + cooked_rice -> 2 |
| Gelatin | Pot | - | slime_ball + bone_meal + #sugar |
| Gelatin | Smoking | bonegelatin | removed |
| Ghostly Chili | Pot | 2 ghost_pepper + any of (carrot, #crops/garlic) + tomato + minced_beef | 2 ghost_pepper + any of (#root_vegetables, #crops/garlic) + #crops/tomato + #food_type/raw/meat |
| Globular Rice | Grid | - | elder_guardian_eye + #crops/cabbage + #sweeteners + 2 cooked_rice |
| Glow Berry Juice | Kettle | - | 2 glow_berries on water |
| Glow Squid Stew | Grid | - | 2 #cooked_fishes/calamari + tomato_sauce + #crops/onion + brown_mushroom |
| Glowing Ink Pasta | Pot | cod + glowingsauce + #pasta | #raw_fishes + glowingsauce + #pasta |
| Grilled Salmon | Assembly | bowl: #onion_any, #crops/cabbage, sweet_berries, #cooked_fishes/salmon | bowl: #onion_any, #crops/cabbage, #berries, #cooked_fishes/salmon |
| Grilled Salmon | Grid | slot sweet_berries | slot #berries |
| Hearty Lunch | Grid | 3 cooked_bacon + cooked_rice + #crops/cabbage + #crops/carrot + #crops/onion + bowl | 3 cooked_bacon + cooked_rice + #crops/cabbage + #heatless_root_vegetables + #crops/onion + bowl |
| Hearty Lunch | Pot | 2 #raw_bacon + #crops/rice + #crops/cabbage + #crops/carrot + #crops/onion | 2 #raw_bacon + #crops/rice + #crops/cabbage + #root_vegetables + #crops/onion |
| Honey Bread | Grid | slot #bread | slot #bread_loaves |
| Honey Bread | Grid | slot honey_bottle | slot any of (honey_bottle, honeycomb) |
| Honey Bread | Pot | 2 #bread + 3 honey_bottle | 2 #bread + 3 honeycomb -> 2 |
| Honey Cookie | Oven | cookie_dough + 2 honey_bottle | cookie_dough + 2 any of (honey_bottle, honeycomb) -> 12 |
| Honey Roasted Peanut | Grid | slot honey_bottle | slot any of (honey_bottle, honeycomb) |
| Hot Chocolate | Kettle | - | #bars/chocolate + #sweeteners/drink on milk |
| Insect Stew | Grid | - | bone_broth + 5 #miners_delight:cooked_insect_meat |
| Insect Stew | Mixer | - | 250 mB #forge:fluid/bone_broth + bowl + 5 #miners_delight:cooked_insect_meat |
| Kangaroo Stew | Grid | bone_broth + 2 #alexsdelight:cooked_kangaroo + #crops/carrot + #crops/beetroot | bone_broth + 2 #alexsdelight:cooked_kangaroo + 2 #heatless_root_vegetables |
| Kangaroo Stew | Mixer | 250 mB #forge:fluid/bone_broth + bowl + 2 #alexsdelight:cooked_kangaroo + #crops/carrot + #crops/beetroot | 250 mB #forge:fluid/bone_broth + bowl + 2 #alexsdelight:cooked_kangaroo + 2 #heatless_root_vegetables |
| Kangaroo Stew | Pot | #alexsdelight:cooked_kangaroo + carrot + beetroot | #alexsdelight:cooked_kangaroo + 2 #root_vegetables |
| Lasagna Pan | Oven | - | 2 #dough + tomato_sauce + #cheese + any of (#raw_bacon, #raw_beef, #raw_chicken, #raw_mutton, #raw_pork) + any of (#crops/bell_pepper, #crops/carrot, #crops/onion, zucchini) |
| Lasagna Pan | Pot | 2 #dough + tomato_sauce + #cheese + any of (#raw_bacon, #raw_beef, #raw_chicken, #raw_mutton, #raw_pork) + any of (#crops/bell_pepper, #crops/carrot, #crops/onion, #crops/zucchini) | removed |
| Maggot Salad | Grid | slot #crops/cabbage | slot #salad_ingredients |
| Maggot Salad | Grid | slot beetroot | slot #root_vegetables |
| Mango Milkshake | Kettle | - | #fruits/mango + #sweeteners/drink on milk |
| Maple Cookie | Oven | cookie_dough + syrup + honey_bottle | cookie_dough + syrup + any of (honey_bottle, honeycomb) -> 12 |
| Mead | Keg | wheat + red_mushroom + sweet_berries on honey | 2 hops + red_mushroom + sweet_berries on honey |
| Mint Chocolate | Pot | - | 2 mint_leaves + 3 bar_of_chocolate -> 2 |
| Mixed Salad | Grid | slot beetroot | slot #root_vegetables |
| Mushroom Rice | Pot | brown_mushroom + red_mushroom + #crops/rice + #vegetables/potato | brown_mushroom + red_mushroom + #crops/rice + #root_vegetables |
| Mutton Chops with Truffle | Grid | 2 #cooked_mutton + truffle + #baked_potatoes + #crops/onion + bowl | 2 #cooked_mutton + truffle + #heatless_root_vegetables + #crops/onion + bowl |
| Mutton Chops with Truffle | Pot | #raw_mutton + #mushrooms/truffle + #vegetables/potato + #crops/onion | #raw_mutton + #mushrooms/truffle + #root_vegetables + #crops/onion |
| Nut Milk Bottle | Kettle | - | peanut + #sweeteners/drink on water |
| Nutritional Bar | Grid | slot honey_bottle | slot any of (honey_bottle, honeycomb) |
| Pad Thai | Grid | #pasta + ghost_pepper + 2 cooked_chicken_cuts + nut_mash_jar + roasted_peanut + bowl | #pasta + any of (ghost_pepper, #roasted_bell_pepper, #roasted_bell_pepper_slice) + 2 #food_type/cooked/meat + nut_mash_jar + roasted_peanut + bowl |
| Pad Thai | Pot | any of (ghost_pepper, #crops/garlic) + #pasta + cooked_chicken_cuts + nut_mash_jar + peanut | any of (#vegetables/bell_pepper, #chilipepper, #crops/garlic) + #pasta + any of (#food_type/raw/meat, #food_type/cooked/meat) + nut_mash_jar + peanut |
| Pancake | Pot | - | 3 batter + 2 #sweeteners + #eggs -> 4 |
| Pasta with Eyeball | Grid | - | elder_guardian_eye + #pasta + 2 dried_kelp + tomato_sauce |
| Pasta with Veggieballs | Grid | - | 2 baked_cave_carrot + #pasta + tomato_sauce |
| Pickle Soup | Grid | bone_broth + 2 #pickled_veg + 2 #vegetables + #crops/beetroot + #salad_ingredients | bone_broth + 2 #pickled_veg + 2 #vegetables + #heatless_root_vegetables + #salad_ingredients |
| Pickle Soup | Pot | #pickled_veg + 2 #vegetables + #crops/beetroot + #salad_ingredients | #pickled_veg + 2 #vegetables + #root_vegetables + #salad_ingredients |
| Pickle Soup | Pot | pickle + carrot + #vegetables/potato + any of (#crops/turnip, beetroot) + #salad_ingredients | removed |
| Pineapple Marinated Pork | Pot | #raw_pork + 4 pineapple_slice + carrot | #raw_pork + 4 pineapple_slice + #root_vegetables |
| Potato Salad | Mixer | 2 any of (#vegetables/potato, #vegetables/sweet_potato) + any of (#onion_any, #garlic_any) + bowl + 250 mB egg_solution | removed |
| Potato Salad | Pot | 2 any of (#vegetables/potato, #vegetables/sweet_potato) + #eggs + #milk + any of (#crops/onion, #crops/garlic) | removed |
| Prickly Pear Juice | Kettle | - | 2 #ecologics:cooked_prickly_pear on water |
| Prickly Pear Juice | Pot | - | 4 #ecologics:cooked_prickly_pear + #sweeteners/drink |
| Pufferfish Stew | Grid | bone_broth + pufferfish + 2 #baked_potatoes + #crops/beetroot + #crops/onion + #milk | bone_broth + pufferfish + 3 #heatless_root_vegetables + #crops/onion + #milk |
| Pufferfish Stew | Mixer | 250 mB #forge:fluid/bone_broth + bowl + pufferfish + 2 #baked_potatoes + #crops/beetroot + #crops/onion + #milk | 250 mB #forge:fluid/bone_broth + bowl + pufferfish + 3 #heatless_root_vegetables + #crops/onion + #milk |
| Pufferfish Stew | Pot | pufferfish + #vegetables/potato + #crops/beetroot + #crops/onion + #milk | pufferfish + 2 #root_vegetables + #crops/onion + #milk |
| Pumpkin Soup | Grid | bone_broth + 2 pumpkin_slice + #salad_ingredients + #cooked_pork + #milk | bone_broth + 2 pumpkin_slice + #salad_ingredients + #food_type/cooked/meat + #milk |
| Pumpkin Soup | Mixer | 250 mB #forge:fluid/bone_broth + bowl + 2 pumpkin_slice + #salad_ingredients + #cooked_pork + #milk | 250 mB #forge:fluid/bone_broth + bowl + 2 pumpkin_slice + #salad_ingredients + #food_type/cooked/meat + #milk |
| Pumpkin Soup | Pot | pumpkin_slice + #salad_ingredients + #raw_pork + #milk | pumpkin_slice + #salad_ingredients + #food_type/raw/meat + #milk |
| Rabbit Stew | Grid | slot carrot | slot #heatless_root_vegetables |
| Rabbit Stew | Pot | #vegetables/potato + rabbit + carrot + any of (brown_mushroom, red_mushroom) | 2 #root_vegetables + rabbit + any of (brown_mushroom, red_mushroom) |
| Rabbit with Morels | Grid | 2 cooked_rabbit + 2 morel_mushroom + #crops/carrot + #crops/onion + bowl | 2 cooked_rabbit + 2 morel_mushroom + #heatless_root_vegetables + #crops/onion + bowl |
| Rabbit with Morels | Pot | rabbit + 2 #mushrooms/morel + #vegetables/carrot + #crops/onion | rabbit + 2 #mushrooms/morel + #root_vegetables + #crops/onion |
| Raspberry Juice | Kettle | - | 2 #fruits/raspberries on water |
| Ratatouille | Grid | tomato_sauce + #crops/onion + #crops/beetroot + 2 #soup_veggie_cooked | tomato_sauce + #crops/onion + #heatless_root_vegetables + 2 #soup_veggie_cooked |
| Ratatouille | Pot | #crops/tomato + #crops/onion + beetroot + #vegetables | #crops/tomato + #crops/onion + #root_vegetables + #vegetables |
| Red Soup | Grid | bone_broth + 2 tomato_sauce + #crops/beetroot + #crops/onion | bone_broth + 2 tomato_sauce + #heatless_root_vegetables + #crops/onion |
| Red Soup | Mixer | 250 mB #forge:fluid/bone_broth + bowl + 2 tomato_sauce + #crops/beetroot + #crops/onion | 250 mB #forge:fluid/bone_broth + bowl + 2 tomato_sauce + #heatless_root_vegetables + #crops/onion |
| Red Soup | Pot | #crops/tomato + #crops/beetroot + #crops/onion | #crops/tomato + #root_vegetables + #crops/onion |
| Rice and Vegetables | Grid | cooked_rice + #crops/carrot + #crops/onion + roasted_zucchini + 2 #soup_veggie_cooked | cooked_rice + #heatless_root_vegetables + #crops/onion + 3 #soup_veggie_cooked |
| Rice and Vegetables | Pot | #grain/rice + #crops/carrot + #crops/onion + #crops/zucchini + #vegetables | #crops/rice + #root_vegetables + #crops/onion + 2 #vegetables |
| Roasted Mutton Chops | Assembly | bowl: #crops/tomato, #crops/beetroot, cooked_rice, cooked_mutton_chops | bowl: #crops/tomato, #heatless_root_vegetables, cooked_rice, cooked_mutton_chops |
| Roasted Mutton Chops | Grid | slot beetroot | slot #heatless_root_vegetables |
| Roasted Vegetables | Grid | baked_potato + #crops/carrot + #crops/onion + tomato_sauce + 2 #soup_veggie_cooked + #roasted_bell_pepper | 2 #cooked_root_vegetables + 4 #cooked_non_root_vegetables + any of (#roasted_bell_pepper, #roasted_bell_pepper_slice) + bowl |
| Roasted Vegetables | Pot | #vegetables/potato + carrot + #crops/onion + #crops/tomato + #vegetables + #crops/bell_pepper | 2 #root_vegetables + 3 #non_root_vegetables + any of (#vegetables/bell_pepper, #chilipepper) |
| Roasted Vegetables | Pot | #vegetables/potato + carrot + #crops/onion + #crops/tomato + #vegetables + ghost_pepper | removed |
| Salmon Maki Roll | Assembly | cooked_rice: salmon_slice, salmon_slice, salmon_slice, salmon_slice, cooked_rice, dried_kelp, dried_kelp, dried_kelp | cooked_rice: dried_kelp, dried_kelp, dried_kelp, salmon_slice, salmon_slice, salmon_slice, salmon_slice, cooked_rice |
| Salmon Maki Roll | Grid | 4 salmon_slice + 2 cooked_rice + 3 dried_kelp | 3 salmon_slice + 2 cooked_rice + any of (salmon_slice, salmon_eggs) + 3 dried_kelp |
| Salmon Roll | Grid | 2 salmon_slice + cooked_rice | salmon_slice + any of (salmon_slice, salmon_eggs) + cooked_rice -> 2 |
| Scarlet Pierogi | Grid | - | scarlet_cheese_wedge + 2 #baked_potatoes + #dough + #crops/beetroot + #crops/cabbage + bowl |
| Sea Pickle Roll | Assembly | - | cooked_rice: #sea_pickles, #sea_pickles, any of (#squid_tentacles, salmon_eggs), cooked_rice, dried_kelp |
| Sea Pickle Roll | Grid | slot #squid_tentacles | slot any of (#squid_tentacles, salmon_eggs) |
| Sea Salad | Grid | slot seagrass | slot any of (seagrass, salmon_eggs) |
| Shrimp Rice | Grid | - | cooked_rice + 2 #shrimps + tomato_sauce + #cooked_fishes/calamari + #cooked_eggs |
| Shrimp Roll | Assembly | - | cooked_rice: #shrimps, #shrimps, dried_kelp -> 2 |
| Shrimp Roll | Grid | 2 #shrimps + cooked_rice + dried_kelp | #shrimps + any of (#shrimps, salmon_eggs) + cooked_rice + dried_kelp -> 2 |
| Shrimp Stew | Grid | - | 2 #shrimps + #cooked_fishes + tomato_sauce + #heatless_root_vegetables + #crops/onion |
| Shrimp Stew | Pot | #shrimps + #raw_fishes + tomato_sauce + potato + #crops/onion | #shrimps + #raw_fishes + tomato_sauce + #root_vegetables + #crops/onion |
| Silme Syrup | Pot | - | 2 candiedslime + honey_bottle -> 2 |
| Sinigang | Grid | cooked_rice + 2 #cooked_fishes + #cooked_pork + tomato_sauce + #crops/onion + #fruits | cooked_rice + 2 #cooked_fishes + #food_type/cooked/meat + tomato_sauce + #crops/onion + #fruits |
| Sinigang | Pot | #raw_pork + #raw_fishes + #crops/rice + #crops/tomato + #fruits + #crops/onion | #food_type/raw/meat + #raw_fishes + #crops/rice + #crops/tomato + #fruits + #crops/onion |
| Slice of Truffle Pie | Cutting board | - | truffle_pie -> 4 |
| Soothing Hot Chocolate | Kettle | - | marshmallow on hot_chocolate |
| Spiked Tartare | Grid | bowl + 2 guardianpatty + cactus | 2 guardianfillet + any of (#crops/cactus, cactus_steak) + bowl |
| Spring Rolls | Grid | - | #rusticdelight:cooking_oil + #dough + #salad_ingredients + 2 any of (#food_type/cooked/meat, #cooked_eggs, #roasted_bell_pepper) |
| Squid and Pickles | Grid | #cooked_fishes/calamari + baked_potato + #sea_pickles + #crops/onion + bowl | #cooked_fishes/calamari + #heatless_root_vegetables + #pickled_veg + any of (#vegetables, #onion_any) + bowl |
| Squid Salad | Grid | slot #crops/cabbage | slot #salad_ingredients |
| Steak and Broccoli | Grid | #cooked_beef + broccoli + cooked_rice | #cooked_beef + broccoli + any of (cooked_rice, mashed_potatoes, mashed_potatoes) |
| Steak and Broccoli | Grid | - | #cooked_beef + broccoli + any of (#baked_potatoes, #cooked_root_vegetables, #cooked_non_root_vegetables) + bowl |
| Steamed Beef | Pot | #raw_beef + potato + #crops/onion + kelp | #raw_beef + #root_vegetables + #crops/onion + kelp -> 2 |
| Sugar | Mixer | - | honeycomb -> 2 |
| Sweet Berry Juice | Kettle | - | 2 sweet_berries on water |
| Toast with Honey | Grid | slot honey_bottle | slot any of (honey_bottle, honeycomb) |
| Tobiko Roll | Assembly | rice_roll_slice: rice_roll_slice, rice_roll_slice, frogspawn | rice_roll_slice: rice_roll_slice, rice_roll_slice, any of (frogspawn, salmon_eggs) -> 3 |
| Tobiko Roll | Grid | frogspawn + 3 rice_roll_slice | any of (frogspawn, salmon_eggs) + 3 rice_roll_slice -> 3 |
| Truffle Pie | Grid | - | 4 truffle_pie_slice |
| Turnip Beef Stew | Grid | bone_broth + 2 turnip + #crops/carrot + #cooked_beef | bone_broth + 2 turnip + #heatless_root_vegetables + #cooked_beef |
| Turnip Beef Stew | Pot | #crops/turnip + carrot + #raw_beef | turnip + #root_vegetables + #raw_beef |
| Vanilla Chocolate Fingers | Pot | - | 2 dried_vanilla_pods + 3 bar_of_chocolate -> 2 |
| Vanilla Pudding | Pot | - | #eggs + dried_vanilla_pods + #milk + #sweeteners |
| Vegetable Noodles | Grid | #crops/carrot + brown_mushroom + #pasta + #salad_ingredients + 2 #soup_veggie_cooked + bowl | #heatless_root_vegetables + #mushrooms + #pasta + #salad_ingredients + 2 #soup_veggie_cooked + bowl |
| Vegetable Noodles | Pot | carrot + #mushrooms + #pasta + #salad_ingredients + #vegetables | #root_vegetables + #mushrooms + #pasta + #salad_ingredients + #vegetables |
| Vegetable Omelet | Grid | 2 omelette + #brewinandchewin:foods/cheese_wedge + #crops/onion + #crops/carrot + bowl | 2 omelette + #brewinandchewin:foods/cheese_wedge + #crops/onion + any of (#crops/carrot, #crops/tomato, #crops/beetroot, #vegetables/bell_pepper, #chilipepper) + bowl |
| Vegetable Omelet | Mixer | #brewinandchewin:foods/cheese_wedge + #crops/onion + #crops/carrot + bowl + 500 mB egg_solution | #brewinandchewin:foods/cheese_wedge + #crops/onion + any of (#crops/carrot, #crops/tomato, #crops/beetroot, #vegetables/bell_pepper, #chilipepper) + bowl + 500 mB egg_solution |
| Vegetable Omelet | Pot | slot #crops/carrot | slot any of (#crops/carrot, #crops/tomato, #crops/beetroot, #vegetables/bell_pepper, #chilipepper) |
| Vegetable Soup | Grid | bone_broth + #crops/carrot + #baked_potatoes + #crops/beetroot + #salad_ingredients + #soup_veggie_cooked | bone_broth + 3 #heatless_root_vegetables + #salad_ingredients + #soup_veggie_cooked |
| Vegetable Soup | Mixer | 250 mB #forge:fluid/bone_broth + bowl + #crops/carrot + #baked_potatoes + #crops/beetroot + #salad_ingredients + #soup_veggie_cooked | 250 mB #forge:fluid/bone_broth + bowl + 3 #heatless_root_vegetables + #salad_ingredients + #soup_veggie_cooked |
| Vegetable Soup | Pot | carrot + #vegetables/potato + beetroot + #salad_ingredients | 3 #root_vegetables + #salad_ingredients |
| Veggie Meatloaf | Pot | 2 #miners_delight:baked_cave_carrot + any of (baked_cave_carrot, carrot) + #crops/onion | 3 baked_cave_carrot + #crops/onion |
| Vodka | Keg | #crops/potato + wheat + wheat_seeds on water | #crops/potato + 2 hops + wheat_seeds on water |
| Waffle | Oven | - | uncooked_waffle |

Jellos: the mixer recipe of the 10 pack jellos and the 22 Fruits Delight jellos takes 1 gelatin where it took 1 slime ball
(125 mB jam as before), and each of the 32 has a new grid recipe: its jam or jelly + gelatin + bowl.

Removed with their items, which are hidden and keep their ids (B95): every recipe that makes Miner's Delight's Takoyaki,
Glow Ink Pasta and Moss, or takes them.

## Tags

| Tag | Change |
|---|---|
| `creativedelight:root_vegetables` | potato, carrot, beetroot, turnip, sweet potato, and the potato and sweet potato slices |
| `creativedelight:non_root_vegetables` | onion, tomato, corn, garlic, garlic clove, broccoli, cauliflower and floret, zucchini and slice, cucumber, ghost pepper, bell peppers |
| `creativedelight:cooked_root_vegetables` | baked potato, baked potato slices, baked sweet potato |
| `creativedelight:cooked_non_root_vegetables` | boiled and grilled corn, cactus steak, roasted peppers and slices, boiled pickerelweed, roasted zucchini, cauliflower floret and garlic clove |
| `creativedelight:heatless_root_vegetables` | the cooked roots, plus carrot, beetroot and turnip, which have no cooked form |
| `creativedelight:greens` | salad ingredients, cabbage leaf, dandelion leaf, cactus steak, broccoli, cauliflower and floret, zucchini and slice, cucumber, green bell pepper (was `field_salad/green`) |
| `creativedelight:foraged` | hanging roots, mushrooms, vines, glow lichen, twisting and weeping vines, edible seeds (replaces `field_salad/root`) |
| `creativedelight:field_salad/nut` | plus every `#forge:nuts` |
| `creativedelight:tree_fruit`, `creativedelight:vine_fruit` | new: Fruit Salad |
| `creativedelight:raw_fish_no_roe` | new: the raw fish food type without caviar and ancient fish eggs |
| `farmersdelight:cabbage_roll_ingredients` | raw fish without fish eggs (was every raw fish food) |
| `forge:raw_fishes`, `forge:cooked_fishes` | plus catfish, catfish slice, flying fish; cooked catfish and slice |
| `miners_delight:raw_insect_meat` | plus maggot, mite crust |
| `salt:can_be_salted` | plus every savory dish by food family (vegetable dishes, soups, stews, pasta, plates, rolls, salads, slices) |
| `hearthandharvest:bottles` | plus every drink that leaves a glass bottle and nine bottled sauces |
| `hearthandharvest:crateable_items` | plus `#forge:eggs` |
| `supplementaries:pancake_syrup` | Rustic Delight's syrup (was empty) |

## Clash check

Method of [step1_wave1.md](step1_wave1.md), on the grid, pot, oven, kettle, cutting board, mixer, keg, pickling jar and
Fermentation Barrel, tags expanded: no changed or new recipe shares its inputs with another one, and no new assembly shares
its start and first step with another. Fixed on the way:

- Honey Bread by hand took toast too, the inputs of Toast with Honey. It takes plain loaves only.
- Honey Bread and Honey Roll had the same pot recipe (2 bread + 3 honey bottles). Honey Bread takes 3 honeycombs there.
- Salmon Maki shared cooked rice, then salmon slice with the Salmon Roll assembly. It starts with dried kelp.
- Chocolate Milk in the Kettle would have been Hot Cocoa's inputs. It takes cocoa powder.

Older clashes, not touched: the five pizzas, the muffins and cupcakes, several skewers, Omurice and the Roasted Mutton Rack
(assemblies); Honey Bread and Honey Roll under the Spout (bread + 250 mB honey). The Creative Brewing keg rows were
compared by hand.

## Left for step 4

- Honey cake sliced with a knife, and jello made in a cauldron: Java (`JamCauldrons.java`, the Fruits Delight cauldron mixin).
- Guardian Soup and the Guardian foods: their removal is step 4, so their recipes keep the old inputs.
- Glow Ink Pasta and Miner's Takoyaki are hidden without recipe (B95), so they got no craft by hand.
