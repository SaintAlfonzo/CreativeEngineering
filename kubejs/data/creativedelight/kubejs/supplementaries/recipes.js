// requires: creativedelight
// requires: supplementaries
// Supplementaries food recipe changes (pancakes, sugar cube). Non-member file: recipe ids are
// creativedelight:<type>/<suffix> (global.CD.recipes).
ServerEvents.recipes(e => {
	if (!global.CD) return

	var i = global.item
	var f = global.fluid
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {

		//######################### Egg solution #########################
		// The pack's egg solution fluid: 250 mB stands in for one egg and its milk (create/recipes.js)
		if (Platform.isLoaded('create')) {
			R.createMixing(Item.of(i.pancakes, 5), [Fluid.of(f.egg_solution, 250), i.any_sweetener, [i.t_flour_or_cornmeal, i.rice]], e,
				'pancakes_egg_solution', 'heated')
		}

		//######################### Sugar #########################
		// Sugar cube recipe to reflect the sugar tag swap (minecraft/recipes.js)
		R.remove({ id: 'supplementaries:sugar_cube' }, e)
		R.shapeless(Item.of(i.sugar_cube, 1), Item.of(i.sugar, 9), e)

		// Candy: a honeycomb for the honey bottle too (food-tuning #80). Not R.replaceInput: the sweetener slot holds the
		// honey bottle as well and would change with it.
		R.remove({ id: 'supplementaries:candy' }, e)
		R.shapeless(Item.of(i.candy, 8), [i.any_sweetener, i.paper, [i.honey_bottle, i.honeycomb]], e, 'candy')

		//######################### Pancakes #########################
		//Wheat to flour (or cornmeal, or rice)
		R.remove({ id: 'supplementaries:pancake' }, e)
		R.shapeless(Item.of(i.pancakes, 3), [i.any_sweetener, i.eggs, i.milk, [i.t_flour_or_cornmeal, i.rice]], e)
		// Efficient mixing, cooking
		if (Platform.isLoaded('create')) {
			R.createMixing(Item.of(i.pancakes, 5), [R.createFluidTag(f.t_milk, 250), i.any_sweetener, i.eggs, [i.t_flour_or_cornmeal, i.rice]], e,
				'milk_250_to_5_pancake_by_mixing', 'heated')   // the id toId gave it; a fluid tag has no name for toId
		}
		// Cooking pot, from Rustic Delight's batter (merges/baking #1)
		if (global.CD.on('rusticdelight'))
			R.fdCooking([i.batter, i.batter, i.batter, i.any_sweetener, i.any_sweetener, i.eggs], Item.of(i.pancakes, 4), e, 'pancakes_from_batter', 0.35, 200)
	})
})
