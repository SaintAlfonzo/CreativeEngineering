// requires: creativedelight
// requires: delightful
// Recipes of the Delightful 3.8.1 items backported into the repack (feature_writeup/delightful.md 3.2). Creative
// Delight member script: recipe ids are creativedelight:<type>/<suffix> (global.CD.recipes). The 3.8.1 recipes are
// read from the donor jar and rebuilt here; only the ones whose inputs the pack has. The new items are registered
// only by the repack, so this script waits for it (the 3.4.1 jar has no cantaloupe_seeds).
ServerEvents.recipes(e => {
	if (!global.CD || !global.CD.on('delightful') || !Item.exists(global.item.cantaloupe_seeds)) return

	var i = global.item
	var R = global.NCH.forPack('creativedelight')
	var n = (id, count) => ({ id: id, count: count })
	// as cooking/baking.js
	var PIE = { exp: 0.1, time: 200, tool: i.t_bakeware_pie_tin }
	var SWEET = i.any_sweetener

	global.CD.recipes(() => {
		var F = global.CD.food(e)

		//######################### Cantaloupe #########################
		// Cantaloupe merge (item_merges.md 2.10): this Cantaloupe is the Mini Cantaloupe, its seeds the Mini Cantaloupe
		// Seeds; the slice gives Fruits Delight's seeds. This popsicle is the one popsicle (fruitsdelight/item_merges.js)
		// whole from 4 slices and the knife cut: creativedelight/fruit_cuts.js (TODO fruit #3)
		R.shapeless(i.cantaloupe_bread, [i.any_dough, i.t_fruits_cantaloupe, i.any_sweetener], e, 'cantaloupe_bread')
		// one melon or pumpkin seed turns into the mini fruit's and back, like the cantaloupe's (fruitsdelight/item_merges.js)
		R.shapeless(i.mini_melon_seeds, [i.melon_seeds], e, 'mini_melon_seeds')
		R.shapeless(i.melon_seeds, [i.mini_melon_seeds], e, 'melon_seeds_from_mini')
		R.shapeless(i.mini_pumpkin_seeds, [i.pumpkin_seeds], e, 'mini_pumpkin_seeds')
		R.shapeless(i.pumpkin_seeds, [i.mini_pumpkin_seeds], e, 'pumpkin_seeds_from_mini')
		R.shapeless(i.wrapped_cantaloupe, [i.t_fruits_cantaloupe, i.cooked_bacon], e, 'wrapped_cantaloupe')
		R.shaped(i.cantaloupe_popsicle, [' cc', 'icc', 'si '], { c: i.t_fruits_cantaloupe, i: i.t_ice_cubes, s: i.any_stick }, e, 'cantaloupe_popsicle')
		R.shaped(i.cantaloupe_popsicle, ['im', 'si'], { m: i.cantaloupe, i: i.t_ice_cubes, s: i.any_stick }, e, 'cantaloupe_popsicle_from_cantaloupe')
		// Served from a whole Cantaloupe (the pot's container slot), placed as a feast of 4
		R.fdCooking([i.rice, i.cooked_mutton, i.onion, i.t_berries, i.t_edible_seeds], i.stuffed_cantaloupe_block, e, 'stuffed_cantaloupe', 0.35, 400, i.cantaloupe)

		// Crab Rangoon took wheat dough only; any dough (breads-and-dough #2)
		R.replaceInput({ id: 'delightful:food/crab_rangoon' }, i.dough, i.any_dough, e)

		//######################### Field salad #########################
		// (TODO dishes/meals #39, food-tuning #82) Upstream: 2 salad ingredients, cactus steak, carrot, salmonberries, acorn,
		// bowl. Each slot takes a set (creativedelight/meal_tags.js): a green; something foraged (hanging roots, mushrooms,
		// vines, glow lichen, edible seeds; was a root vegetable, onion or corn); any berry; any nut. Each of the 2 salad
		// ingredient slots (cabbage, lettuce, dandelion leaves) also takes a flower (one recipe, merges/dishes #15).
		R.remove({ id: 'delightful:food/field_salad' }, e)
		var FIELD_SALAD = [i.t_greens, i.t_foraged, i.t_berries, i.t_field_salad_nut, i.bowl]
		var LEAF = [i.salad_ingredients, i.t_flowers]
		R.shapeless(i.field_salad, [LEAF, LEAF].concat(FIELD_SALAD), e, 'field_salad_manual_only')

		//######################### Gummies #########################
		// Pot: 1 each; heated mixer with a honey block: 9
		var GUMMIES = [[i.cantaloupe_gummy, i.t_fruits_cantaloupe], [i.matcha_gummy, i.t_matcha]]
		GUMMIES.forEach(g => {
			var name = g[0].split(':')[1]
			R.fdCooking([g[1], i.any_sweetener, i.honey_bottle, i.t_kelp], g[0], e, name, 1.0, 200)
			R.createMixing(Item.of(g[0], 9), [g[1], i.any_sweetener, i.honey_block, i.t_kelp], e, name, 'heated')
		})

		//######################### Cactus #########################
		// Any raw meat (dishes/meals #21; was pork). Corn comes from Corn Delight (#forge:crops/corn); without it the recipe would name a tag that does not exist
		if (global.has('corn_delight')) R.fdCooking([i.t_food_raw_meat, i.t_crops_cactus, i.tomato_sauce, i.t_hot_spices, i.t_crops_corn], i.cactus_chili, e, 'cactus_chili', 1.0, 200, i.bowl)
		// The Cactus Soup Cup is the Copper Pot's serving (cup_conversion in the repack)
		R.fdCooking([i.t_crops_cactus, i.rice, i.tomato, i.onion], i.cactus_soup, e, 'cactus_soup', 1.0, 200, i.bowl)

		//######################### Baklava #########################
		// A pie here (oven.md 2.6): pie crust + 2 roasted nuts + honey + sweet in the oven, pie tin. Upstream's grid
		// recipe (dough, nuts, honey, citrus or sugar, hot spice) is not added.
		R.ceBaking([i.pie_crust, n(i.t_cooked_nuts, 2), i.honey_bottle, SWEET], Item.of(i.baklava, 1), e, 'baklava', PIE)
		R.fdCutting(i.baklava, i.any_knife, Item.of(i.baklava_slice, 4), e, 'baklava')
		R.shapeless(i.baklava, [i.baklava_slice, i.baklava_slice, i.baklava_slice, i.baklava_slice], e, 'baklava_from_slices')

		//######################### Milkshakes #########################
		// Grid: 3 bottles + ice cream + milk -> 3. The cauldrons (milk cauldron + ice cream) are Neapolitan's way, in the repack.
		R.shapeless(Item.of(i.matcha_milkshake, 3), [i.glass_bottle, i.glass_bottle, i.glass_bottle, i.matcha_ice_cream, i.milk], e, 'matcha_milkshake')
		R.shapeless(Item.of(i.salmonberry_milkshake, 3), [i.glass_bottle, i.glass_bottle, i.glass_bottle, i.salmonberry_ice_cream, i.milk], e, 'salmonberry_milkshake')

		//######################### Nuts #########################
		// Nuts cook in the fruit family's trio (food type raw/fruit holds nuts; CD.FOOD values)
		F.fruitCook(i.t_nuts_acorn, i.roasted_acorn)
		// Nut dough (baking/baked-goods #27): Delightful's nut butter + egg -> 3 with the one nut butter, the nut mash jar
		// (its empty jar comes back). A plain dough (#forge:dough, tags.js), so it bakes into plain bread.
		R.shapeless(Item.of(i.nut_dough, 3), [i.t_nut_butter, i.eggs], e, 'nut_dough')
		F.breadCook(i.nut_dough, i.minecraft_bread)
		// Nut mash (merges/dishes #7, owner): nut butter and the Nut Butter and Jelly Sandwich merge into Vintage's nut mash jar and sandwich (swaps
		// merges_delightful.json). Their own recipes go first, so the merge does not carry them over; the nut mash and
		// sandwich recipes are in vintagedelight/recipes.js and cooking.js.
		;['delightful:food/cooking/nut_butter_bottle', 'delightful:food/nut_butter_and_jelly_sandwich',
			'delightful:food/nut_butter_and_jelly_sandwich_from_bread_slice'].forEach(id => R.remove({ id: id }, e))

		//######################### Knives #########################
		R.shaped(i.aluminum_knife, ['m', 's'], { m: i.ingot_aluminum, s: i.any_stick }, e, 'aluminum_knife')
		// certus quartz and fluix are Applied Energistics 2's
		if (global.has('ae2')) {
			R.shaped(i.certus_quartz_knife, ['m', 's'], { m: i.t_gems_certus_quartz, s: i.any_stick }, e, 'certus_quartz_knife')
			// 1.20's smithing template is not in AE2 1.19.2: 1.19.2 smithing, Certus Quartz Knife + Fluix Block
			R.smithing(i.fluix_knife, i.certus_quartz_knife, i.fluix_block, e, 'fluix_knife')
		}


		//######################### Cooked rice #########################
		// Shapeless craft rice dishes w/ cooked_rice (heatless meal rule, farmersdelight/recipes.js "Meals")
		F.mealCraft([i.cooked_rice, i.cooked_fish, i.cooked_fish, i.t_food_cooked_meat, i.tomato_sauce, i.onion, i.fruit], i.sinigang)

		//######################### Berry matcha latte #########################
		// With Farmer's Respite loaded Delightful drops its grid lattes, so the berry latte had only a grid recipe that ate
		// an extra bottle (TODO food/drinks #5). Kettle: a tier like FR's, berries on the Matcha Latte in the tank (Creative
		// Delight farmersrespite/kettle.js, needs its Kettle tank). Grid: latte + berries + ice; the latte's bottle comes back.
		R.remove({ id: 'delightful:food/berry_matcha_latte_from_matcha_latte_neapolitan' }, e)
		// Its grid recipe (Ice Berry Matcha): creativedelight/drinks.js (food/drinks #15)
	})
})
