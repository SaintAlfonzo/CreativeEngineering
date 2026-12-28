// requires: creativedelight
// requires: vintagedelight
// Vintage Delight grid-meal moves and heatless routes: Creative Delight QoL-5 (creative_delight.md 8). Recipe ids are
// creativedelight:<type>/<suffix> (global.CD.recipes). Switch [qol] manualOnlyRoutes: off skips this file, so the mod's
// own recipes stay. Rules and helper recipes (bone broth, cooked forms) stay in the pack. Writeup:
// feature_writeup/vintage_delight.md 4 step 9.
ServerEvents.recipes(e => {
	if (!global.CD || !global.CD.on('vintagedelight') || !global.CD.qol('manualOnlyRoutes')) return

	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {

		// Vintage Delight (feature_writeup/vintage_delight.md 4 step 9), by the pack's rules (farmersdelight/recipes.js "Meals"). Grid meals re-id'd manual only;
		// the stuffed burrito is a wrap on a tortilla (any patty; its ghost pepper, or a roasted bell pepper as Veggies
		// Delight's compat version). Heatless routes for its pot meals: cheese pasta, pad thai, pickle
		// soup. Not given one: oatmeal (oats have no cooked form), ghostly chili (Nether, as blazing chili), the jams, curds
		// and nut milk (cooked preserves and a drink). Burgers and the pb_j are in creativedelight/sandwiches.js; the oatmeal cookie bakes (baking.js).
		;['vintagedelight:cucumber_salad', 'vintagedelight:stuffed_burrito',
			'veggiesdelight:compat/vintagedelight/stuffed_burrito'].forEach(id => R.remove({ id: id }, e))
		// Cucumber salad: each pickled slot also takes a pickle (TODO dishes/meals #60); the raw cucumber stays
		R.shapeless(i.cucumber_salad, [i.salad_ingredients, [i.pickled_beetroot, i.pickle], [i.pickled_onion, i.pickle], i.cucumber, i.bowl], e, 'cucumber_salad_manual_only')
		if (R.tagFilled(i.t_tortilla)) {
			var VTD_BURRITO_PEPPER = [i.ghost_pepper, i.t_roasted_bell_pepper]
			// Cheese first in the assembly: the taco starts on its onion or roasted bell pepper
			global.CD.food(e).wrapAssemble([i.t_patty, i.salad_ingredients, i.tomato, i.any_cheese, VTD_BURRITO_PEPPER],
				i.stuffed_burrito, { first: 3 })
		}
		R.shapeless(i.cheese_pasta, [i.pasta, i.any_cheese, i.any_cheese, i.any_cheese, i.bowl], e, 'cheese_pasta_cooked_manual_only')
		// Pad Thai: any cooked meat, a ghost pepper or a roasted bell pepper (dishes/meals #21; was cooked chicken cuts, ghost pepper)
		R.shapeless(i.pad_thai, [i.pasta, [i.ghost_pepper, i.t_roasted_bell_pepper, i.t_roasted_bell_pepper_slice], i.t_food_cooked_meat, i.t_food_cooked_meat, i.nut_mash_jar, i.roasted_peanut, i.bowl], e,
			'pad_thai_cooked_manual_only')
		// Heatless: the same pickled veggie slot (twice, as the 2 pickles) and any 2 vegetables as the pot recipe (vintagedelight/recipes.js)
		R.shapeless(i.pickle_soup, [i.bone_broth, i.t_pickled_veg, i.t_pickled_veg, i.vegetables, i.vegetables, i.t_heatless_root_vegetables, i.salad_ingredients], e,
			'pickle_soup_cooked_manual_only')
	})
})
