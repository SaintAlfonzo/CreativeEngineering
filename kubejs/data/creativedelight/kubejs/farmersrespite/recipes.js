// requires: creativedelight
// requires: farmersrespite
// Farmer's Respite's nether sourdough baking, and its long and strong apple cider in Create and IE machines. Non-member file: recipe ids are
// creativedelight:<type>/<suffix> (global.CD.recipes).
ServerEvents.recipes(e => {
	if (!global.CD) return

	var i = global.item
	var f = global.fluid
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {

		//######################### Nether sourdough #########################
		// Nether Wart Sourdough is the dough (Farmer's Respite's grid recipe makes it); it bakes into its own loaf, like
		// sourdough (baking/baked-goods #27): furnace, smoker and campfire, and the oven 1 / 3 / 6 on a baking sheet. The
		// oven also takes the ingredients (creativedelight/baking.js "Breads").
		global.CD.food(e).breadCook(i.nether_wart_sourdough, i.nether_sourdough_loaf)
		;[1, 3, 6].forEach(k => {
			R.ceBaking([k > 1 ? { id: i.nether_wart_sourdough, count: k } : i.nether_wart_sourdough], Item.of(i.nether_sourdough_loaf, k), e,
				'nether_sourdough_loaf_' + k, { exp: 0.1, time: 200, tool: i.t_bakeware_baking_sheet })
		})

		//######################### Apple cider #########################
		// The cider chain and its base fluid: farmersdelight/recipes.js "Apple cider". Long (milk) and strong (honey), like
		// redstone and glowstone: Create mixer 1000 mB + 1 reagent, heated; IE Mixer 1500 mB + 1 reagent, 6400 RF/t.
		if (Platform.isLoaded('create_central_kitchen') && Platform.isLoaded('immersiveengineering')) {
			if (Platform.isLoaded('create')) {
				;[
					[f.long_apple_cider, i.t_milk_bottle, 'long_apple_cider'],
					[f.strong_apple_cider, i.honey_bottle, 'strong_apple_cider'],
				].forEach(([out, reagent, id]) => {
					R.createMixing(Fluid.of(out, 1000), [Fluid.of(f.apple_cider, 1000), reagent], e, id, 'heated')
					R.ieMixer(Fluid.of(out, 1500), reagent, f.t_apple_cider, e, id, 6400)
				})
			}
			R.ieBottling(i.long_apple_cider, f.t_long_apple_cider, i.glass_bottle, e, undefined, 250)
			R.ieBottling(i.strong_apple_cider, f.t_strong_apple_cider, i.glass_bottle, e, undefined, 250)
		}
	})
})
