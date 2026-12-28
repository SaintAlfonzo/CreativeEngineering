// Creative Delight's sequenced assembly incomplete items (the food rows). They are registered here (plan_cb_publish.md 15) so CD's
// assemblies find them without the Engineering jar (`incomplete('...') not registered` otherwise). Ids unchanged: 'kubejs:incomplete_<key>'
// whichever script registers them. Row format and texture rules: see Engineering's transition_items.js header.
//
//   const inc = R.incomplete('cod_roll')
//   R.createSequencedAssembly(out, in, [...], ['cod_roll'], e, 'any_recipe_id_you_want')

StartupEvents.registry('item', e => {
	const R = global.NCH.forPack('creativedelight')
	// G5 begin: texture paths only, handed to R.registerIncomplete (an absent mod leaves a missing texture, no error)
	const SEQUENCED_ASSEMBLIES = [
		// cooking
		['crab_bars',                'quarkdelight:items/crab_bars'],
		['cod_roll',                 'farmersdelight:item/cod_roll'],
		['salmon_roll',              'farmersdelight:item/salmon_roll'],
		['kelp_roll',                'farmersdelight:item/kelp_roll'],
		['rice_medley',              'farmersdelight:item/rice_roll_medley_block'],
		// Roll Delight port (CD roll_delight/recipes.js, roll_delight.md 4 step 8)
		['rice_roll'],
		['amazing_salmon_roll'],
		['mushroom_roll'],
		['ancient_roll'],
		['tobiko_roll',              'roll_delight:item/tobiko_roll_slice'],   // the mod's tobiko roll model uses this sprite
		['nether_roll'],
		['legendary_roll_medley'],
		['mythical_roll_medley'],
		// Large Meals port (CD largemeals/recipes.js, large_meals.md 4 step 8): the feast assemblies, keyed by the serving
		['omurice'],
		['mushroom_pot_pie'],
		['roasted_mutton_rack'],
		['bbq_stick'],
		['grilled_salmon'],
		['bacon_and_eggs'],
		['roasted_mutton_chops'],
		['enchanted_golden_apple'],
		// Golden Food: enchanted forms by the apple's assembly (CD goldenfood/golden.js, golden_food.md 3.4). Their item
		// models point at the golden form's sprite, so the texture is named.
		['enchanted_golden_carrot',                  'minecraft:item/golden_carrot'],
		['enchanted_golden_melon_slice',             'minecraft:item/glistering_melon_slice'],
		['enchanted_golden_sweet_berries',           'goldenfood:item/golden_sweet_berries'],
		['enchanted_golden_glow_berries',            'goldenfood:item/golden_glow_berries'],
		['enchanted_golden_chorus_fruit',            'goldenfood:item/golden_chorus_fruit'],
		['enchanted_golden_baked_potato',            'goldenfood:item/golden_baked_potato'],
		['enchanted_golden_beetroot',                'goldenfood:item/golden_beetroot'],
		['enchanted_golden_dried_kelp',              'goldenfood:item/golden_dried_kelp'],
		['enchanted_golden_cooked_beef',             'goldenfood:item/golden_cooked_beef'],
		['enchanted_golden_cooked_porkchop',         'goldenfood:item/golden_cooked_porkchop'],
		['enchanted_golden_cooked_mutton',           'goldenfood:item/golden_cooked_mutton'],
		['enchanted_golden_cooked_chicken',          'goldenfood:item/golden_cooked_chicken'],
		['enchanted_golden_cooked_rabbit',           'goldenfood:item/golden_cooked_rabbit'],
		['enchanted_golden_cooked_cod',              'goldenfood:item/golden_cooked_cod'],
		['enchanted_golden_cooked_salmon',           'goldenfood:item/golden_cooked_salmon'],
		['enchanted_golden_bread',                   'goldenfood:item/golden_bread'],
		['enchanted_golden_cookie',                  'goldenfood:item/golden_cookie'],
		['enchanted_golden_pumpkin_pie',             'goldenfood:item/golden_pumpkin_pie'],
		['ham_and_cheese_sandwich'],                                 // alcohol.js (alcohol.md 8.6)
		['quiche'],
		['zucchini_quiche'],                                         // CD veggiesdelight/recipes.js (food_families.md quiche/whole)
		['vegan_pizza'],                                             // CD veggiesdelight/recipes.js (creativedelight/members #30)
		['pizza',                    'brewinandchewin:item/pizza'],  // Supreme Pizza, CD brewinandchewin/recipes.js (creativedelight/members #20)
		// Rustic Delight rolls (CD rusticdelight/recipes.js, creativedelight/members #26)
		['bell_pepper_roll_green'], ['bell_pepper_roll_red'], ['bell_pepper_roll_yellow'],
		['bell_pepper_roll_orange'], ['bell_pepper_roll_white'], ['bell_pepper_roll_pink'],
		['bell_pepper_roll_blue'], ['bell_pepper_roll_purple'], ['bell_pepper_roll_black'],
		['cherry_blossom_roll'], ['calamari_roll'], ['glowing_calamari_roll'], ['rice_roll_royale'],
		// Oceanic and Ocean's Delight rolls (CD oceanic_delight and oceansdelight recipes.js, ocean-foods #5)
		['shrimp_roll'], ['egg_roll'], ['fish_egg_roll'], ['sea_pickle_roll'], ['fugu_roll'], ['elder_guardian_roll'],
		['guardianroll',             'hostiledelight:items/guardian_roll'],
		['stuffed_zucchini_boat'],
		['stuffed_zucchinis'],
		['turnip_mutton_skewer'],
		['vegetarian_burger'],
		// meals (cooking.js "Meals", TODO dishes/meals #2, #3)
		['mutton_wrap'],
		['chicken_fajitas_wrap'],                                    // Veggies Delight (veggies_delight.md 4.7)
		['vegetables_wrap'],
		['fruit_salad'],
		['hamburger'],
		['cheeseburger'],
		['deluxe_cheeseburger'],
		['simple_hamburger'],
		['hamburger_with_egg'],
		['loaded_hamburger'],                                        // merged into the Loaded Burger, kept registered for saves
		['bison_burger'],
		['kangaroo_burger'],
		['cheese_burger'],                                           // Vintage Delight (vintage_delight.md 4 step 9)
		['deluxe_burger'],
		['stuffed_burrito'],
		['shepherds_pie'],
		['roast_chicken'],                                           // feast assemblies (dishes/meals #5)
		['honey_glazed_ham'],
		['cheese_pizza'],
		['meat_pizza'],
		['tropical_pizza'],
		['popcorn_box'],
		['horror_lasagna'],
		['stuffed_potato'],
		['crispy_skewer'],
		// Raw skewers (CD barbequesdelight/skewers.js, dishes/meals #57), keyed by the raw item's id path. The ten
		// Barbeque's Delight lines use their own sprite; the eight pack raws share the raw cod skewer's, as their models do
		['raw_beef_skewer'], ['raw_chicken_skewer'], ['raw_cod_skewer'], ['raw_salmon_skewer'], ['raw_lamb_skewer'],
		['raw_mushroom_skewer'], ['raw_pork_sausage_skewer'], ['raw_potato_skewer'], ['raw_rabbit_skewer'],
		['raw_vegetable_skewer'],
		['raw_barbecue_stick',             'barbequesdelight:item/raw_cod_skewer'],
		['raw_end_barbecue_stick',         'barbequesdelight:item/raw_cod_skewer'],
		['raw_improvised_barbecue_stick',  'barbequesdelight:item/raw_cod_skewer'],
		['raw_nether_skewer',              'barbequesdelight:item/raw_cod_skewer'],
		['raw_seafood_skewer',             'barbequesdelight:item/raw_cod_skewer'],
		['raw_turnip_mutton_skewer',       'barbequesdelight:item/raw_cod_skewer'],
		['raw_crispy_skewer',              'barbequesdelight:item/raw_cod_skewer'],
		['raw_caveskewer',                 'barbequesdelight:item/raw_cod_skewer'],
		['crawling_sandwich'],
		// Every other sandwich and wrap (F.sandwich, F.wrapAssemble; breads-and-dough #4, #5). Hostile Delight's sprites are
		// in its items/ folder, so they are named.
		['bacon_sandwich'], ['chicken_sandwich'], ['egg_sandwich'], ['egg_with_bacon_sandwich'], ['porkchop_sandwich'],
		['steak_sandwich'], ['tomato_sandwich'], ['chicken_sandwich_with_egg_and_tomato'], ['syrup_sandwich'], ['pb_j'],
		['bunfungus_sandwich'], ['zucchini_sandwich'], ['squid_sandwich'], ['insect_sandwich'], ['cave_hamburger'],
		['vegan_hamburger'],
		['guardianburger',           'hostiledelight:items/guardburger'],         // kept registered for saves, hidden with its sandwich
		['guardiansandwich',         'hostiledelight:items/guardian_sandwich'],   // (hostiledelight/hostile_items.js)
		['turtleeggsandwich',        'hostiledelight:items/turtle_egg_sandwich'],
		['taco'], ['insect_wrap'], ['vegan_wrap'],
		['steak_and_potatoes'],
		['suspiciousbaconandaggs',       'hostiledelight:items/gren_bacon_and_eggs'],   // Green Eggs and Ham, CD hostiledelight/recipes.js
		// Muffins on paper (F.muffinBake, baking/baked-goods #2): the muffin's own sprite
		['blueberry_muffin',             'fruitsdelight:item/blueberry_muffin'],
		['cranberry_muffin',             'fruitsdelight:item/cranberry_muffin'],
		['sweet_potato_cupcake',         'veggiesdelight:item/sweet_potato_cupcake'],
		['orange_cranberry_muffin',      'creativedelight:item/orange_cranberry_muffin'],   // CD new_foods.js
		['lemon_poppy_muffin',           'creativedelight:item/lemon_poppy_muffin'],
		['carrot_muffin',                'creativedelight:item/carrot_muffin'],
		['zucchini_muffin',              'creativedelight:item/zucchini_muffin'],
		['pumpkin_muffin',               'creativedelight:item/pumpkin_muffin'],
		// Pies on their crust (F.pieBake, baking/baked-goods #4). Create Central Kitchen has unfinished sprites for some;
		// a pie whose item is a block shows those too
		['apple_pie',                    'create_central_kitchen:item/incomplete_apple_pie'],
		['mulberry_pie',                 'create_central_kitchen:item/incomplete_mulberry_pie'],
		['pumpkin_pie',                  'create_central_kitchen:item/incomplete_pumpkin_pie'],
		['sweet_berry_cheesecake',       'create_central_kitchen:item/incomplete_sweet_berry_cheesecake'],
		['truffle_pie',                  'create_central_kitchen:item/incomplete_truffle_pie'],
		['cherry_pie',                   'create_central_kitchen:item/incomplete_cherry_pie'],
		['blueberry_pie',                'delightful:item/blueberry_pie_slice'],
		['chocolate_pie'], ['chorus_pie'], ['chorus_fruit_pie'], ['rose_hip_pie'], ['salmonberry_pie'], ['durian_pie'],
		['pineapple_pie'], ['sweet_potato_pie'], ['raspberry_pie'], ['grape_pie'], ['peanut_butter_pie'],
	]
	// G5 end
	SEQUENCED_ASSEMBLIES.forEach(([key, texture, color]) => R.registerIncomplete(e, key, texture, color))
	console.log(`[creativedelight] transition items (${SEQUENCED_ASSEMBLIES.length})`)
})
