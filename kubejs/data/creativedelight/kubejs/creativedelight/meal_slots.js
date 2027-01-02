// SPDX-License-Identifier: GPL-3.0-only
// requires: creativedelight
// requires: farmersdelight
// Cooking Pot meals with opened slots (dishes/meals #21, food-tuning #82; plan_food_farming.md 4.21, 4.24): any root
// vegetable, any vegetable, any raw meat, any mushroom. The mods' data recipe goes and the pack's stands in with the
// same experience, time and bowl. Not R.replaceInput: that swaps every slot that holds the old item, so a carrot would
// also open the "any vegetable" slot beside it. Pot recipes a script already makes are opened where they are written
// (duck noodles, pickle soup, Large Meals'), and so are the crafts by hand. Slice & Dice's mixer copies the pot
// recipes after this. Tags: meal_tags.js.
ServerEvents.recipes(e => {
	if (!global.CD) return
	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	var ROOT = i.t_root_vegetables
	var VEG = i.vegetables
	var MEAT = i.t_food_raw_meat
	// Beef Stew: no turnip, which with a carrot and beef is Veggies Delight's Turnip Beef Stew
	var STEW_ROOT = [i.any_potato, i.carrot, i.beetroot]
	// any bell pepper, its slices, or the ghost pepper
	var PEPPER = [i.t_vegetables_bell_pepper, i.t_chilipepper]
	var ANY_MEAT = [i.t_food_raw_meat, i.t_food_cooked_meat]

	// [output, ids that go, inputs, experience, output count, time]; a count means no bowl
	var POTS = [ // G5 begin: rows of absent mods are skipped below
		// Farmer's Delight
		[i.baked_cod_stew, ['farmersdelight:cooking/baked_cod_stew'], [i.t_raw_cod, ROOT, i.eggs, i.tomato], 1.0],
		[i.beef_stew, ['farmersdelight:cooking/beef_stew'], [i.raw_beef, STEW_ROOT, STEW_ROOT], 1.0],
		[i.chicken_soup, ['farmersdelight:cooking/chicken_soup'], [i.raw_chicken, ROOT, i.salad_ingredients, VEG], 1.0],
		[i.fried_rice, ['farmersdelight:cooking/fried_rice'], [i.rice, i.eggs, ROOT, i.onion], 1.0],
		[i.mushroom_rice, ['farmersdelight:cooking/mushroom_rice'], [i.brown_mushroom, i.red_mushroom, i.rice, ROOT], 1.0],
		[i.pumpkin_soup, ['farmersdelight:cooking/pumpkin_soup'], [i.pumpkin_slice, i.salad_ingredients, MEAT, i.milk], 1.0],
		[i.ratatouille, ['farmersdelight:cooking/ratatouille'], [i.tomato, i.onion, ROOT, VEG], 1.0],
		[i.vegetable_noodles, ['farmersdelight:cooking/vegetable_noodles'], [ROOT, i.mushrooms, i.pasta, i.salad_ingredients, VEG], 1.0],
		[i.vegetable_soup, ['farmersdelight:cooking/vegetable_soup'], [ROOT, ROOT, ROOT, i.salad_ingredients], 1.0],
		[i.rabbit_stew, ['farmersdelight:cooking/rabbit_stew'], [ROOT, ROOT, i.rabbit, [i.brown_mushroom, i.red_mushroom]], 1.0],
		// Alex's Delight, End's Delight, Delightful, Farmer's Respite
		[i.kangaroo_stew, ['alexsdelight:cooking/kangaroo_stew'], [i.t_cooked_kangaroo, ROOT, ROOT], 0.35],
		[i.ender_bamboo_rice, ['ends_delight:food/ender_bamboo_rice'],
			[i.bamboo, i.rice, i.t_raw_dragon_meat, i.chorus_succulent, ROOT, i.onion], 1.0, 2],
		[i.sinigang, ['delightful:food/cooking/sinigang_no_ginger_citrus'], [MEAT, i.raw_fish, i.rice, i.tomato, i.fruit, i.onion], 0.35],
		[i.blazing_chili, ['farmersrespite:cooking/blazing_chili'],
			[i.blaze_powder, i.blaze_powder, i.nether_wart, i.nether_wart, i.roasted_coffee_beans, MEAT], 0.35],
		// Fruits Delight, Fungi Delight, Hostile Delight
		[i.pineapple_marinated_pork, ['farmersdelight:cooking/pineapple_marinated_pork'],
			[i.raw_pork, i.pineapple_slice, i.pineapple_slice, i.pineapple_slice, i.pineapple_slice, ROOT], 0.1],
		[i.mutton_chops_with_truffle, ['fungidelight:cooking/mutton_chops_with_truffle'],
			[i.raw_mutton, i.t_mushrooms_truffle, ROOT, i.onion], 1.0],
		[i.rabbit_with_morels, ['fungidelight:cooking/rabbit_with_morels'],
			[i.rabbit, i.t_mushrooms_morel, i.t_mushrooms_morel, ROOT, i.onion], 1.0],
		[i.glowpasta, ['hostiledelight:gpastarecp'], [i.raw_fish, i.glowingsauce, i.pasta], 1.0],   // was cod only
		// Abnormals Delight's Neapolitan dishes; the curry's pumpkin slot also takes any vegetable
		[i.adzuki_curry, ['abnormals_delight:neapolitan/cooking/adzuki_curry'],
			[i.adzuki_beans, i.neapolitan_banana, ROOT, [i.pumpkin_slice, VEG]], 1.0],
		[i.adzuki_stew, ['abnormals_delight:neapolitan/cooking/adzuki_stew'],
			[i.adzuki_beans, i.adzuki_beans, ROOT, i.tomato, i.brown_mushroom], 1.0],
		// Oceanic Delight, Ocean's Delight (from slices: oceansdelight/recipes.js)
		[i.shrimp_stew, ['oceanic_delight:shrimp_stew'], [i.t_shrimps, i.raw_fish, i.tomato_sauce, ROOT, i.onion], 1.0],
		[i.steamed_beef, ['oceanic_delight:steamed_beef'], [i.raw_beef, ROOT, i.onion, i.t_kelp], 1.0, 2],
		[i.braised_sea_pickle, ['oceansdelight:cooking/braised_sea_pickle'], [i.sea_pickle, i.mushrooms, i.mushrooms], 0.35],
		// Rustic Delight
		[i.calamari_soup, ['rusticdelight:cooking/calamari_soup'], [i.t_raw_calamari, ROOT, i.onion, i.milk], 1.0],
		[i.coffee_braised_beef, ['rusticdelight:coffee_braised_beef'], [i.raw_beef, i.t_coffee_food_ingredients, ROOT, ROOT], 1.0, null, 400],
		[i.fried_mushrooms, ['rusticdelight:cooking/fried_mushrooms'], [i.t_cooking_oil, i.mushrooms, i.mushrooms, i.onion], 1.0],
		// Veggies Delight. Roasted Vegetables (food plan 4.21, one recipe for its two): 2 roots, 3 other vegetables, a pepper
		[i.turnip_beef_stew, ['veggiesdelight:cooking/turnip_beef_stew'], [i.turnip, ROOT, i.raw_beef], 1.0],
		[i.rice_and_vegetables, ['veggiesdelight:cooking/rice_and_vegetables'], [i.rice, ROOT, i.onion, VEG, VEG], 1.0],
		[i.roasted_vegetables, ['veggiesdelight:cooking/roasted_veggies', 'veggiesdelight:compat/vintagedelight/cooking/roasted_veggies'],
			[ROOT, ROOT, i.t_non_root_vegetables, i.t_non_root_vegetables, i.t_non_root_vegetables, PEPPER], 1.0],
		// Vintage Delight; Veggies Delight's compat versions are the same dishes
		[i.ghostly_chili, ['vintagedelight:cooking/ghostly_chili', 'veggiesdelight:compat/vintagedelight/cooking/ghostly_chili'],
			[i.ghost_pepper, i.ghost_pepper, [ROOT, i.t_crops_garlic], i.tomato, MEAT], 2.0],
		[i.pad_thai, ['vintagedelight:cooking/pad_thai', 'veggiesdelight:compat/vintagedelight/cooking/pad_thai'],
			[PEPPER.concat([i.t_crops_garlic]), i.pasta, ANY_MEAT, i.nut_mash_jar, i.peanut], 2.0],
	] // G5 end

	global.CD.recipes(() => {
		POTS.forEach(p => {
			if (!global.has(p[0], p[2].filter(v => !Array.isArray(v)))) return
			p[1].forEach(id => R.remove({ id: id }, e))
			var out = p[4] ? Item.of(p[0], p[4]) : p[0]
			var id = String(p[0]).split(':')[1]
			if (p[4]) R.fdCooking(p[2], out, e, id, p[3], p[5] || 200)
			else R.fdCooking(p[2], out, e, id, p[3], p[5] || 200, i.bowl)
		})
	})
})
