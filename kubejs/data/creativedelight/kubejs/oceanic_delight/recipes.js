// requires: creativedelight
// requires: oceanic_delight
// Oceanic Delight recipe changes (ocean_delight.md 3). Recipe ids are creativedelight:<type>/<suffix> (global.CD.recipes).
ServerEvents.recipes(e => {
	if (!global.CD || !global.CD.on('oceanic_delight')) return

	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {
		//######################### Fish egg roll #########################
		// Salmon eggs or ancient fish eggs on top; no chicken eggs (dishes/ocean #2).
		R.replaceInput({ id: 'oceanic_delight:fish_egg_roll' }, i.caviar, [i.caviar, i.ancient_fish_eggs], e)

		//######################### Caviar #########################
		// Caviar as an option in one slot of three cold dishes (food-tuning #83; salmon and cod rolls: farmersdelight, Tobiko
		// and Salmon Maki: roll_delight)
		R.remove({ id: 'oceanic_delight:shrimp_roll' }, e)
		R.shapeless(Item.of(i.shrimp_roll, 2), [i.t_shrimps, [i.t_shrimps, i.caviar], i.cooked_rice, i.dried_kelp], e, 'shrimp_roll')
		R.replaceInput({ id: 'oceanic_delight:sea_pickle_roll' }, i.t_squid_tentacles, [i.t_squid_tentacles, i.caviar], e)
		R.replaceInput({ id: 'oceanic_delight:sea_salad' }, i.seagrass, [i.seagrass, i.caviar], e)

		//######################### Roll assemblies #########################
		// One assembly a roll on cooked rice, the grid's inputs and output, as every other roll (ocean-foods #5). The first
		// step tells the rolls apart: Create runs the first assembly whose base and first step match.
		var F = global.CD.food(e)
		F.assemble(i.cooked_rice, [i.t_shrimps, i.t_shrimps, i.dried_kelp], Item.of(i.shrimp_roll, 2))
		F.assemble(i.cooked_rice, [i.farmersdelight_fried_egg, i.farmersdelight_fried_egg, i.dried_kelp], Item.of(i.egg_roll, 2))
		F.assemble(i.cooked_rice, [[i.caviar, i.ancient_fish_eggs], i.cooked_rice, i.cooked_rice, i.dried_kelp, i.dried_kelp, i.dried_kelp],
			i.fish_egg_roll)
		F.assemble(i.cooked_rice, [i.t_sea_pickles, i.t_sea_pickles, [i.t_squid_tentacles, i.caviar], i.cooked_rice, i.dried_kelp],
			i.sea_pickle_roll)

		//######################### Heatless meals #########################
		// Heatless meal rule: farmersdelight/recipes.js "Meals". Cooked rice and tomato sauce bring the bowl; the shrimp, the
		// caviar and the eye have no plain cooked form and stay raw.
		F.soupCraft([i.pasta, i.onion, i.bamboo, i.caviar, i.caviar], i.fish_egg_noodle_soup)
		F.mealCraft([i.elder_guardian_eye, i.cabbage, i.any_sweetener, i.cooked_rice, i.cooked_rice], i.globular_rice)
		F.mealCraft([i.t_cooked_calamari, i.t_cooked_calamari, i.tomato_sauce, i.onion, i.brown_mushroom], i.glow_squid_stew)
		F.mealCraft([i.elder_guardian_eye, i.pasta, i.dried_kelp, i.dried_kelp, i.tomato_sauce], i.pasta_with_eyeball)
		F.mealCraft([i.cooked_rice, i.t_shrimps, i.t_shrimps, i.tomato_sauce, i.t_cooked_calamari, i.cooked_eggs], i.shrimp_rice)
		F.mealCraft([i.t_shrimps, i.t_shrimps, i.cooked_fish, i.tomato_sauce, i.t_heatless_root_vegetables, i.onion], i.shrimp_stew)
	})
})
