// SPDX-License-Identifier: GPL-3.0-only
// requires: creativedelight
// Vegetable, fruit and salad tags of the pot and grid meals (dishes/meals #21, food-tuning #82; plan_food_farming.md
// 4.17, 4.21, 4.24). One file, because each tag is one list over many mods; entries of absent mods are skipped.
// Raw tags go in the pots, cooked ones in the crafts by hand (heatless meal rule: farmersdelight/recipes.js "Meals").
ServerEvents.tags('item', e => {
	if (!global.CD) return
	var i = global.item
	var t = global.tags
	// item ids of loaded mods, and every tag
	var fill = (tag, list) => t.add(e, tag, list.filter(id => id && (id.charAt(0) === '#' || global.has(id))))
	var colors = ['green', 'red', 'yellow', 'orange', 'white', 'pink', 'blue', 'purple', 'black']

	// G5 begin: every row goes through fill, which drops the ids of mods that are not loaded
	//######################### Vegetables #########################
	// Roots and their slices. The cave carrot is in neither raw tag: it is Miner's Delight's own ingredient.
	fill(i.t_root_vegetables, [i.minecraft_potato, i.potato_slices, i.sweet_potato, i.sliced_sweet_potato, i.minecraft_carrot,
		i.minecraft_beetroot, i.turnip])
	fill(i.t_non_root_vegetables, [i.onion, i.tomato, i.corn, i.garlic, i.garlic_clove, i.broccoli, i.cauliflower,
		i.cauliflower_floret, i.zucchini, i.zucchini_slice, i.cucumber, i.ghost_pepper, i.t_vegetables_bell_pepper])
	fill(i.t_cooked_root_vegetables, [i.baked_potato, i.baked_potato_slices, i.baked_sweet_potato])
	fill(i.t_cooked_non_root_vegetables, [i.boiled_corn, i.grilled_corn, i.cactus_steak, i.t_roasted_bell_pepper,
		i.t_roasted_bell_pepper_slice, i.boiled_blue_pickerelweed, i.boiled_purple_pickerelweed, i.roasted_zucchini,
		i.roasted_cauliflower_floret, i.roasted_garlic_clove])
	// Root slot of a craft by hand: carrot, beetroot and turnip have no cooked form and stay raw
	fill(i.t_heatless_root_vegetables, [i.t_cooked_root_vegetables, i.minecraft_carrot, i.minecraft_beetroot, i.turnip])

	//######################### Fruit #########################
	fill(i.t_tree_fruit, [i.apple, i.t_fruits_pear, i.t_fruits_peach, i.t_fruits_persimmon, i.t_fruits_fig, i.t_fruits_mango,
		i.t_fruits_mangosteen, i.t_fruits_lychee, i.t_fruits_banana, i.t_fruits_orange, i.t_fruits_lemon])
	fill(i.t_vine_fruit, [i.t_red_grapes, i.t_white_grapes, i.t_fruits_kiwi])

	//######################### Salads #########################
	fill(i.t_foraged, [i.hanging_roots, i.mushrooms, i.vine, i.glow_lichen, i.twisting_vines, i.weeping_vines, i.t_edible_seeds])
	fill(i.t_field_salad_nut, [i.t_nuts, i.t_nuts_acorn, i.peanut])
	// Leaves and green vegetables: Field Salad and Hostile Delight's Chlorophyll Salad
	fill(i.t_greens, [i.salad_ingredients, i.cabbage_leaf, i.dandelion_leaf, i.cactus_steak, i.broccoli, i.cauliflower,
		i.cauliflower_floret, i.zucchini, i.zucchini_slice, i.cucumber, i.bell_pepper_green])

	//######################### Fish and insects #########################
	// Raw fish food type without the fish eggs: Fish and Chips, Cabbage Rolls (investigations_1.4.0/ocean_merges_left.md)
	var ROE = ['caviar', 'ancient_fish_eggs']
	var types = global.CD.genMerge('food_types').types || {}
	var fish = []
	Object.keys(types).forEach(type => {
		if (type !== 'raw/fish' && type.indexOf('raw/fish/') !== 0) return
		types[type].forEach(key => { if (ROE.indexOf(key) < 0) fish.push(i[key]) })
	})
	fill(i.t_raw_fish_no_roe, fish)
	// Alex's Mobs' catfish and flying fish count as fish in every recipe that names the Forge tags (not the blobfish)
	fill(i.raw_fish, [i.catfish, i.raw_catfish_slice, i.flying_fish])
	fill(i.cooked_fish, [i.catfish_cooked_mob, i.catfish_slice_cooked])
	// Insect meat takes the maggot and the mite crust (investigations_1.4.0/miners_overlap.md)
	if (global.has('miners_delight')) fill(i.t_raw_insect_meat, [i.maggot, i.mite_crust])
	// G5 end
})
