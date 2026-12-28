// requires: creativedelight
// requires: alexsdelight
// requires: alexsmobs
// Alex's Delight recipe changes: bone broth and pasta grid routes, catfish slicing. Non-member file: recipe ids are
// creativedelight:<type>/<suffix> (global.CD.recipes).
ServerEvents.recipes(e => {
	if (!global.CD) return

	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {
		var F = global.CD.food(e)

		//######################### Meals #########################
		// Heatless meal rule: farmersdelight/recipes.js "Meals". Bone broth routes (TODO dishes/ingredients #4), same rule.
		F.soupCraft([i.onion, i.pasta, i.acacia_blossom, i.acacia_blossom], i.acacia_blossom_soup)
		F.soupCraft([i.t_cooked_kangaroo, i.t_cooked_kangaroo, i.t_heatless_root_vegetables, i.t_heatless_root_vegetables], i.kangaroo_stew)
		// Pastas take no broth: the pot's bowl (tomato sauce brings its own)
		F.mealCraft([i.t_cooked_kangaroo, i.t_cooked_kangaroo, i.pasta, i.tomato_sauce], i.kangaroo_pasta)
		F.mealCraft([i.lobster_tail_cooked, i.lobster_tail_cooked, i.pasta, i.tomato_sauce], i.lobster_pasta)

		//######################### Bruschetta #########################
		// An open toast takes toast, not any bread (breads-and-dough #4, R9). Removed and re-added, as the pack-wide any-bread
		// swap (creativedelight/bread_recipes.js) would widen the mod's recipe.
		if (global.has('moredelight')) {
			R.remove({ id: 'alexsdelight:gongylidia_bruschetta' }, e)
			R.shapeless(Item.of(i.gongylidia_bruschetta, 2), [i.toast, i.salad_ingredients, i.tomato, i.gongylidia, i.fish_oil], e,
				'gongylidia_bruschetta')
		}

		//######################### Salad #########################
		// Nothing is cooked, so a pickled onion does too (dishes/meals #29)
		R.replaceInput({ id: 'alexsdelight:maggot_salad_recipe' }, i.onion, i.t_onion_any, e)
		// Any salad leaf and any raw root vegetable (dishes/meals #21; was cabbage, beetroot)
		R.replaceInput({ id: 'alexsdelight:maggot_salad_recipe' }, i.cabbage, i.salad_ingredients, e)
		R.replaceInput({ id: 'alexsdelight:maggot_salad_recipe' }, i.minecraft_beetroot, i.t_root_vegetables, e)

		//######################### Protein #########################
		//Fish
		// Fish slice family (CD.FOOD: 6 slices and a bone meal; Alex's Delight: 2), replacing the mod's cut
		F.fishSlice(i.catfish, i.raw_catfish_slice)
	})
})
