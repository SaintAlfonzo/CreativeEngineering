// requires: creativedelight
// requires: ends_delight
// End's Delight recipe changes (Creative Delight member, ends_delight.md 3.1, 3.3; TODO largecontent/mod-additions #4,
// #15, #29). Recipe ids are creativedelight:<type>/<suffix> (global.CD.recipes). Rows naming Ender's Delight items
// are in the endersdelight folder beside this one; the shared tags are in tags.js here and there.
ServerEvents.recipes(e => {
	if (!global.CD || !global.CD.on('ends_delight')) return

	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {

		//######################### Eggs #########################
		// No furnace egg dishes (R13, plan_small_fixes_1116.md): the smoker and campfire forms stay
		R.remove({ id: 'ends_delight:food_smelting/fried_dragon_egg' }, e)
		// Shulker Omelette and its mixture are out until a review (cooking-recipes #4, ingredients #48): no recipes, hidden by
		// Creative Delight's kubejs_startup/ends_delight/removed_items.js
		;[i.shulker_omelette, i.shulker_omelette_mixture].forEach(id => R.remove({ output: id }, e))
		// The dragon egg cracks like the Artificial Dragon Egg (ends_delight:crack_non_hatchable_dragon_egg; cakes-and-pies
		// #1). It comes back after every dragon kill (repackedEnds mixin.DragonEggEachKillMixin).
		R.fdCutting(i.dragon_egg, i.nether_star, [i.liquid_dragon_egg, i.half_dragon_egg_shell], e, 'crack_dragon_egg')

		//######################### Chorus Fruit Wine #########################
		// Wines are made in the Fermentation Barrel (food family rule R20): 3 chorus fruit grain on white grape juice, as the
		// fruit wines (hearthandharvest/recipes.js). Chorus fruit itself makes Vinery's Chorus Wine. The pot recipe, its Slice
		// & Dice copy and Central Kitchen's mixer recipe go; without Vinery the pot recipe stays.
		if (global.has('vinery')) {
			R.remove({ id: 'ends_delight:food/chorus_fruit_wine' }, e)
			R.remove({ id: 'create_central_kitchen:mixing/chorus_fruit_wine' }, e)
			R.vineryFermenting(i.chorus_fruit_wine, [i.chorus_fruit_grain, i.chorus_fruit_grain, i.chorus_fruit_grain],
				{ type: 'white_general', amount: 15 }, e, 'chorus_fruit_wine')
		}

		//######################### Gear #########################
		// Dragon Tooth Knife: smithed from a Netherite Knife and a Dragon Tooth, replacing End's shapeless craft. The Dragon
		// Egg Shell Knife, its base before, is out of the pack and becomes a Netherite Knife (gear/tuning #17, #22;
		// swaps/merges_ends_delight_knife.json). Its values: Creative Equipment func/tune_tools.js.
		R.remove({ id: 'ends_delight:dragon_egg_shell_knife' }, e)
		R.remove({ id: 'ends_delight:dragon_tooth_knife' }, e)
		R.smithing(i.dragon_tooth_knife, i.netherite_knife, i.dragon_tooth, e, 'dragon_tooth_knife')

		//######################### Ingredients #########################
		// Fungus options (mod-additions #15): the crimson fungus inputs take any cookable fungus (crimson, warped, Fungi
		// Delight's inky cap, morel and truffle). Ender Noodle already takes either fungus or either mushroom: unchanged.
		;['ends_delight:food/assorted_salad', 'ends_delight:food/roasted_dragon_steak', 'ends_delight:food/dragon_leg_with_sauce_block']
			.forEach(id => R.replaceInput({ id: id }, i.crimson_fungus, i.t_cookable_fungi, e))
		// Any onion, raw, cooked or sliced: all its other parts are cooked (dishes/meals #29)
		R.replaceInput({ id: 'ends_delight:food/grilled_shulker_block' }, i.onion, i.t_onion_any, e)

		// Any salad leaf in the two salads (dishes/meals #21; was cabbage)
		;['ends_delight:food/assorted_salad', 'ends_delight:food/end_mixed_salad']
			.forEach(id => R.replaceInput({ id: id }, i.cabbage, i.salad_ingredients, e))

		// Chorus crate: one unpack route for both crates (#forge:storage_blocks/chorus_fruit, endersdelight/recipes.js)
		R.remove({ id: 'ends_delight:chorus_fruit_crate_to_chorus_fruit' }, e)

		//######################### Endermite meat #########################
		// One endermite meat, Ender's Delight's Mite Crust (mod-additions #6): End's raw and dried meat merge into it
		// (swaps/merges_ends_delight.json), so drying one goes. The merge swaps the dried meat named below for the crust.
		if (global.CD.on('endersdelight')) R.remove({ output: i.dried_endermite_meat }, e)

		//######################### Meals #########################
		// Heatless meal rule (farmersdelight/recipes.js "Meals"): every End's pot meal also crafts shapeless from the
		// cooked form of each raw ingredient, with one more main ingredient than the pot. Raw shulker / dragon meat ->
		// roasted; rice -> cooked rice; potato -> baked; tomato -> tomato sauce (brings the bowl). Gristle, the liquid
		// dragon egg, dried meats and the succulent have no cooked form and stay as they are. Drinks and the chorus sauce
		// are not meals (teas: food/drinks #7).
		R.shapeless(i.shulker_soup, [i.bone_broth, i.roasted_shulker_meat, i.roasted_shulker_meat, i.dried_chorus_flower, i.chorus_succulent],
			e, 'shulker_soup_cooked_manual_only')
		R.shapeless(i.enderman_gristle_stew, [i.bone_broth, i.enderman_gristle, i.enderman_gristle, i.enderman_gristle, i.dried_chorus_flower,
			i.chorus_succulent], e, 'enderman_gristle_stew_cooked_manual_only')
		R.shapeless(i.ender_congee, [i.cooked_rice, i.cooked_rice, i.dried_endermite_meat, i.dried_endermite_meat, i.ender_pearl_grain, i.bowl],
			e, 'ender_congee_cooked_manual_only')
		R.shapeless(i.ender_noodle, [i.chorus_sauce, i.roasted_shulker_meat, i.dried_endermite_meat, i.dried_endermite_meat, i.t_cookable_fungi,
			i.pasta], e, 'ender_noodle_cooked_manual_only')
		R.shapeless(i.ender_bamboo_rice, [i.bamboo, i.cooked_rice, i.roasted_dragon_meat, i.roasted_dragon_meat, i.chorus_succulent, i.t_heatless_root_vegetables,
			i.onion], e, 'ender_bamboo_rice_cooked_manual_only')
		R.shapeless(i.stir_fried_shulker_meat, [i.tomato_sauce, i.roasted_shulker_meat, i.roasted_shulker_meat, i.chorus_fruit, i.onion],
			e, 'stir_fried_shulker_meat_cooked_manual_only')
		R.shapeless(i.dragon_breath_and_chorus_soup, [i.suspicious_stew, i.dragon_breath, i.dried_chorus_flower, i.chorus_fruit, i.chorus_fruit,
			i.chorus_fruit], e, 'dragon_breath_and_chorus_soup_cooked_manual_only')
		// feasts: the half dragon egg shell is the container, as in the pot
		R.shapeless(i.dragon_meat_stew_block, [i.half_dragon_egg_shell, i.roasted_dragon_meat, i.roasted_dragon_meat, i.chorus_fruit,
			i.chorus_succulent, i.carrot, i.t_baked_potatoes, i.tomato_sauce], e, 'dragon_meat_stew_block_cooked_manual_only')
		R.shapeless(i.steamed_dragon_egg_block, [i.half_dragon_egg_shell, i.liquid_dragon_egg, i.roasted_shulker_meat, i.roasted_shulker_meat,
			i.chorus_fruit, i.brown_mushroom, i.chorus_succulent, i.onion], e, 'steamed_dragon_egg_block_cooked_manual_only')
	})
})
