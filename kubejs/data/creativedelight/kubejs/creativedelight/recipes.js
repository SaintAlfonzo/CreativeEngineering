// requires: creativedelight
// The pack's own food items and food rules: the mortar and pestle, dough blocks and cornmeal grinding (burgers and
// sandwiches: sandwiches.js). Non-member file: recipe ids are creativedelight:<type>/<suffix> (global.CD.recipes).
ServerEvents.recipes(e => {
	if (!global.CD) return

	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {

		//######################### Tools #########################
		// Mortar and pestle: Old Guns' Gunsmith's Bench shape (now its Powder Pestle) in the crafting table.
		// TODO cooking/kitchen #10
		R.shaped(i.mortar_and_pestle, [' L ', 'G G', ' G '], { L: i.lever, G: i.polished_granite }, e, 'mortar_and_pestle')

		// Wooden bucket, a farm tool: water, sap, milk, honey
		R.shaped(Item.of(i.wooden_bucket, 1), ['P P', ' P '], { P: i.planks }, e, 'wooden_bucket')
		// Wooden cauldron: the vanilla cauldron shape in spruce planks (water, milks, honey; plan_wood_bucket_batch_1121 D3)
		R.shaped(Item.of(i.wooden_cauldron, 1), ['P P', 'P P', 'PPP'], { P: i.planks_spruce }, e, 'wooden_cauldron')

		//######################### Dough blocks #########################
		// Dough block for every other dough (development/creativeDelight/src/main/resources/kubejs_startup/creativedelight/baking_ingredients.js, TODO baking/baked-goods #27):
		// 9 dough <-> block, as Create Compressed's dough block (the wheat dough block is in create/recipes.js)
		// G5 begin: rows naming an absent mod's id are filtered out below (Item.of of a missing id is air)
		;[
			[i.gingerdough, i.gingerdough_block], [i.cookie_dough, i.cookie_dough_block],
			[i.sweet_potato_dough, i.sweet_potato_dough_block], [i.oat_dough, i.oat_dough_block],
			[i.cucumber_dough, i.cucumber_dough_block], [i.sourdough, i.sourdough_block],
			[i.potato_dough, i.potato_dough_block], [i.nut_dough, i.nut_dough_block],
			[i.nether_wart_sourdough, i.nether_sourdough_block],
		// G5 end
		].filter(d => !global.CD.absentIn(d)).forEach(d => {
			R.shapeless(Item.of(d[1], 1), [Item.of(d[0], 9)], e)
			R.shapeless(Item.of(d[0], 9), [Item.of(d[1], 1)], e)
		})

		//######################### Cornmeal #########################
		// creativedelight:cornmeal (development/creativeDelight/src/main/resources/kubejs_startup/creativedelight/cornmeal.js), TODO dishes/ingredients #1. Corn and kernels
		// (corn_delight:corn_seeds) crush to it; a 9-block (corn crate, kernel bag) gives the same per-item ratio.
		// The Millstone mirrors the crushing recipes below; Corn Delight's own corn and wild corn milling are removed (wild corn
		// now grinds as corn). Corn gives no straw: the knife and IE crusher recipes that did keep their kernels only
		// (corn_delight/recipes.js). IE crusher: immersiveengineering/recipes.js; PneumaticCraft: pneumaticcraft/recipes.js.
		if (Platform.isLoaded('create') && Platform.isLoaded('corn_delight')) {
			R.remove({ id: 'corn_delight:integration/create/milling/corn' }, e)
			R.remove({ id: 'corn_delight:integration/create/milling/wild_corn' }, e)
			// Crushing wheels, Millstone (same outputs) and mortar and pestle (foodGrinding; TODO cooking/kitchen #10,
			// dishes/ingredients #14). Corn and wild corn 1.5 cornmeal + 0.25 kernels, kernels 0.333, crate 13.5, kernel bag 3.
			// The mortar matches the machines' cornmeal average exactly: corn and wild corn 2 -> 3, kernels 3 -> 1. Crates and
			// bags are machine-only, as are the kernels.
			// Corn and wild corn also give a Corncob 10% of the time (corn_delight.md 2.1); a byproduct, so not from the mortar.
			// Corn Husk by chance on the machines (N23-1); on the cutting board 75 %, on harvest by config.
			var cornByproducts = [Item.of(i.corncob, 1).withChance(0.1)]
			if (global.CD.on('hearthandharvest')) cornByproducts.push(Item.of(i.corn_husk, 1).withChance(0.25))
			R.foodGrinding([i.cornmeal, Item.of(i.cornmeal, 1).withChance(0.5), Item.of(i.corn_seeds, 1).withChance(0.25)].concat(cornByproducts),
				i.t_crops_corn, e, 'corn_cornmeal', { mortar: { count: 3, inputs: 2 } })
			R.foodGrinding([i.cornmeal, Item.of(i.cornmeal, 1).withChance(0.5), Item.of(i.corn_seeds, 1).withChance(0.25),
				Item.of(i.corncob, 1).withChance(0.1)].concat(global.CD.on('hearthandharvest') ? [Item.of(i.corn_husk, 1).withChance(0.25)] : []), i.wild_corn, e, 'wild_corn_cornmeal', { mortar: { count: 3, inputs: 2 } })
			R.foodGrinding([Item.of(i.cornmeal, 13), Item.of(i.cornmeal, 1).withChance(0.5), Item.of(i.corn_seeds, 2),
				Item.of(i.corn_seeds, 1).withChance(0.25)], i.corn_crate, e, 'corn_crate_cornmeal', { mortar: false })
			R.foodGrinding([Item.of(i.cornmeal, 1).withChance(0.333)], i.t_seeds_corn, e, 'corn_kernels_cornmeal')
			R.foodGrinding([Item.of(i.cornmeal, 3)], i.corn_kernel_bag, e, 'corn_kernel_bag_cornmeal', { mortar: false })
			// Corncob: 3 kernels + 0.5 cornmeal on the machines, 3 kernels from the mortar (cutting board 2: corn_delight/recipes.js)
			// A Corn Husk counts as a cob (merges/dishes #15, S48; was 20% cornmeal)
			R.foodGrinding([Item.of(i.corn_seeds, 3), Item.of(i.cornmeal, 1).withChance(0.5)],
				i.t_corncobs, e, 'corncob_kernels',
				{ mortar: { count: 3, inputs: 1 } })
		}
	})
})
