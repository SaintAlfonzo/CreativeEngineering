// requires: creativeframes
// SPDX-License-Identifier: GPL-3.0-only
// Creative Frames (decor-and-framed-blocks #16): every recipe of the framed blocks. Amounts are the crafting and framing_saw
// columns of feature_writeup/creative_frames_blocks.csv; tools/frame_recipes_check.py compares the two.
//
// Standard shapes are crafted from Framed Blocks (i.copycat_block), blocks with their own behavior from the framed shape and
// the real block, sibling shapes turn into each other, double blocks are made of their two pieces, and the Framing Saw makes
// every shape. FramedBlocks' own saw recipes stay where they already say what the CSV says.

ServerEvents.recipes(e => {

	const R = global.NCH.forPack('creativeframes')
	var i = global.item
	const F = i.copycat_block

	// alternatives an ingredient takes: those of absent mods left out
	var any = ids => ids.filter(id => global.has(id))
	// G5 begin: any() above drops what is absent
	const COPPER_PLATES = any([i.copper_pressure_plate, i.exposed_copper_pressure_plate, i.weathered_copper_pressure_plate,
		i.oxidized_copper_pressure_plate, i.waxed_copper_pressure_plate, i.waxed_exposed_copper_pressure_plate,
		i.waxed_weathered_copper_pressure_plate, i.waxed_oxidized_copper_pressure_plate])
	// G5 end

	// ############################## Out: the recipes of both mods ##############################

	R.remove([
		{ mod: 'framedblocks', type: 'minecraft:crafting_shaped' },
		{ mod: 'framedblocks', type: 'minecraft:crafting_shapeless' },
		{ mod: 'copycats' },
		{ id: 'create:copycat_panel_from_ingots_zinc_stonecutting' },
		{ id: 'create:copycat_step_from_ingots_zinc_stonecutting' },
		{ id: 'dramaticdoors:tall_framed_door' },
		{ id: 'dramaticdoors:tall_framed_iron_door' }
	], e)

	// ############################## Crafted from Framed Blocks ##############################

	R.bulk('shaped', [
		[Item.of(F, 4), ['PSP', 'S S', 'PSP'], { P: i.planks, S: i.stick }, e, 'framed_block'],
		[Item.of(i.copycat_slab, 6), ['FFF'], { F: F }, e, 'slab'],
		[Item.of(i.copycat_pane, 12), ['FF', 'FF'], { F: F }, e, 'pane'],
		[Item.of(i.framed_bars, 16), ['F F', 'FFF', 'F F'], { F: F }, e, 'bars'],
		[Item.of(i.copycat_stairs, 4), ['F  ', 'FF ', 'FFF'], { F: F }, e, 'stairs'],
		[Item.of(i.copycat_vertical_stairs, 4), ['FFF', 'FF ', 'F  '], { F: F }, e, 'vertical_stairs'],
		[Item.of(i.copycat_wall, 6), ['FFF', 'FFF'], { F: F }, e, 'wall'],
		[Item.of(i.copycat_fence, 3), ['FSF', 'FSF'], { F: F, S: i.stick }, e, 'fence'],
		[i.copycat_fence_gate, ['SFS', 'SFS'], { F: F, S: i.stick }, e, 'fence_gate'],
		[Item.of(i.framed_lattice_block, 3), [' F ', 'FFF', ' F '], { F: F }, e, 'lattice'],
		[Item.of(i.copycat_slope, 3), ['F ', 'FF'], { F: F }, e, 'slope'],
		[i.framed_glowing_cube, [' G ', 'GFG', ' G '], { F: F, G: i.glowstone }, e, 'glowing_cube'],
		[i.framed_bouncy_cube, [' S ', 'SFS', ' S '], { F: F, S: i.t_slimeballs }, e, 'bouncy_cube'],
		[i.framed_redstone_block, ['RRR', 'RFR', 'RRR'], { F: F, R: i.redstone }, e, 'redstone_block'],
		[i.framed_target, ['FRF', 'RHR', 'FRF'], { F: F, R: i.redstone, H: i.hay_bale }, e, 'target'],
		[Item.of(i.framed_one_way_window, 4), ['GFG', 'F F', 'GFG'], { F: F, G: i.tinted_glass }, e, 'one_way_window'],
		[Item.of(i.framed_collapsible_block, 4), ['FFF', 'FFF', 'FFF'], { F: F }, e, 'collapsible_block'],
		[i.framed_chest, ['FFF', 'F F', 'FFF'], { F: F }, e, 'chest'],
		[i.framed_secret_storage, [' F ', 'FCF', ' F '], { F: F, C: i.framed_chest }, e, 'secret_storage'],
		[Item.of(i.framed_fancy_rail, 16), ['I I', 'IFI', 'I I'], { F: F, I: i.ingot_iron }, e, 'fancy_rail'],
		[Item.of(i.framed_fancy_powered_rail, 6), ['G G', 'GFG', 'GRG'], { F: F, G: i.any_ingot_gold, R: i.redstone }, e, 'fancy_powered_rail'],
		[Item.of(i.framed_fancy_detector_rail, 6), ['IPI', 'IFI', 'IRI'], { F: F, I: i.ingot_iron, P: i.stone_pressure_plate, R: i.redstone }, e, 'fancy_detector_rail'],
		[Item.of(i.framed_fancy_activator_rail, 6), ['IFI', 'IRI', 'IFI'], { F: F, I: i.ingot_iron, R: i.redstone_torch }, e, 'fancy_activator_rail'],
		[i.framed_large_button, ['BB', 'BB'], { B: i.copycat_wooden_button }, e, 'large_button'],
		[i.framed_large_stone_button, ['BB', 'BB'], { B: i.framed_stone_button }, e, 'large_stone_button'],
		[i.framed_item_frame, ['FFF', 'FLF', 'FFF'], { F: F, L: i.t_leather }, e, 'item_frame'],
		[i.framed_lever, ['S', 'F'], { F: F, S: i.stick }, e, 'lever'],
		[Item.of(i.framed_torch, 4), ['C', 'F'], { F: F, C: i.t_coals }, e, 'torch'],
		[Item.of(i.framed_soul_torch, 4), ['C', 'F', 'S'], { F: F, C: i.t_coals, S: i.t_soul_fire_base }, e, 'soul_torch'],
		[Item.of(i.framed_redstone_torch, 4), ['R', 'F'], { F: F, R: i.redstone }, e, 'redstone_torch'],
		[Item.of(i.framed_sign, 3), ['FFF', 'FFF', ' S '], { F: F, S: i.stick }, e, 'sign'],
		[i.framed_flower_pot, ['F F', ' F '], { F: F }, e, 'flower_pot'],
		[i.framed_pressure_plate, ['FF'], { F: F }, e, 'pressure_plate'],
		// 6 Framed Blocks in this pattern are the Wall, so the Trapdoor takes 6 Slabs, as before
		[i.copycat_trapdoor, ['SSS', 'SSS'], { S: i.copycat_slab }, e, 'trapdoor'],
		[Item.of(i.copycat_door, 3), ['FF', 'FF', 'FF'], { F: F }, e, 'door'],
		[Item.of(i.tall_framed_door, 2), ['D', 'D', 'D'], { D: i.copycat_door }, e, 'tall_door'],
		[Item.of(i.tall_framed_iron_door, 2), ['D', 'D', 'D'], { D: i.framed_iron_door }, e, 'tall_iron_door'],
		[Item.of(i.copycat_ladder, 3), ['F F', 'FSF', 'F F'], { F: F, S: i.stick }, e, 'ladder'],

		[i.copycat_box, ['BB ', 'B B', ' BB'], { B: i.copycat_board }, e, 'box'],
		[i.copycat_catwalk, ['B B', ' B '], { B: i.copycat_board }, e, 'catwalk'],
		[Item.of(i.copycat_shaft, 8), ['SSS', 'SBS', 'SSS'], { S: i.shaft, B: i.copycat_beam }, e, 'shaft'],
		[Item.of(i.copycat_cogwheel, 8), ['CCC', 'CFC', 'CCC'], { C: i.cog, F: F }, e, 'cogwheel'],
		[Item.of(i.copycat_large_cogwheel, 8), ['CCC', 'CFC', 'CCC'], { C: i.large_cog, F: F }, e, 'large_cogwheel'],
		[Item.of(i.copycat_fluid_pipe, 8), ['PPP', 'PFP', 'PPP'], { P: i.cr_pipe, F: F }, e, 'fluid_pipe'],

		[i.framing_saw, [' I ', 'FFF'], { F: F, I: i.ingot_iron }, e, 'framing_saw'],
		[Item.of(i.framed_reinforcement, 16), ['OSO', 'SFS', 'OSO'], { F: F, O: i.t_obsidian, S: i.stick }, e, 'reinforcement'],
		[i.framed_key, ['SSF', 'NN '], { F: F, S: i.any_stick, N: i.nugget_iron }, e, 'key'],
		[i.framed_blueprint, [' F ', 'FPF', ' F '], { F: F, P: i.paper }, e, 'blueprint']
	])

	R.shapeless(i.copycat_wooden_button, [F], e, 'button')
	R.stonecutting(Item.of(i.short_framed_door, 2), i.copycat_door, e, 'short_framed_door')
	R.stonecutting(Item.of(i.short_framed_iron_door, 2), i.framed_iron_door, e, 'short_framed_iron_door')

	// ############################## Siblings turn into each other, 1 to 1 ##############################

	var turn = (a, b, name) => {
		R.shapeless(b, [a], e, name + '_there')
		R.shapeless(a, [b], e, name + '_back')
	}
	turn(i.copycat_step, i.copycat_vertical_step, 'step')
	turn(i.copycat_pane, i.copycat_flat_pane, 'pane')
	turn(i.copycat_layer, i.framed_horizontal_layer, 'layer')
	turn(i.copycat_slice, i.copycat_vertical_slice, 'slice')
	turn(i.copycat_stairs, i.copycat_vertical_stairs, 'stairs')
	turn(i.copycat_slope, i.copycat_vertical_slope, 'slope')
	turn(i.copycat_sliding_door, i.copycat_folding_door, 'moving_door')
	turn(i.framed_double_slope_slab, i.framed_inv_double_slope_slab, 'double_slope_slab')
	turn(i.framed_double_slope_panel, i.framed_inv_double_slope_panel, 'double_slope_panel')
	turn(i.framed_flat_double_slope_slab_corner, i.framed_flat_inv_double_slope_slab_corner, 'flat_double_slope_slab_corner')
	turn(i.framed_flat_double_slope_panel_corner, i.framed_flat_inv_double_slope_panel_corner, 'flat_double_slope_panel_corner')
	// three in a circle: Half Layer -> Vertical Half Layer -> Horizontal Half Layer -> Half Layer
	R.shapeless(i.copycat_vertical_half_layer, [i.copycat_half_layer], e, 'vertical_half_layer')
	R.shapeless(i.copycat_stacked_half_layer, [i.copycat_vertical_half_layer], e, 'horizontal_half_layer')
	R.shapeless(i.copycat_half_layer, [i.copycat_stacked_half_layer], e, 'half_layer')

	// ############################## A framed shape and the real block ##############################

	// result, framed shape, the real block or blocks, name, Framed Blocks per piece in the saw
	// G5 begin: any() drops the real blocks of absent mods, and a row left without one goes
	const WITH_REAL = [
		[i.framed_stone_button, i.copycat_wooden_button, [i.stone_button], 'stone_button', 1 / 8],
		[i.framed_iron_button, i.copycat_wooden_button, [i.iron_button], 'iron_button', 1 / 8],
		[i.framed_gold_button, i.copycat_wooden_button, [i.gold_button], 'gold_button', 1 / 8],
		[i.framed_exposed_copper_button, i.copycat_wooden_button, [i.exposed_copper_button, i.waxed_exposed_copper_button], 'exposed_copper_button', 1 / 8],
		[i.framed_weathered_copper_button, i.copycat_wooden_button, [i.weathered_copper_button, i.waxed_weathered_copper_button], 'weathered_copper_button', 1 / 8],
		[i.framed_oxidized_copper_button, i.copycat_wooden_button, [i.oxidized_copper_button, i.waxed_oxidized_copper_button], 'oxidized_copper_button', 1 / 8],

		[i.framed_stone_pressure_plate, i.framed_pressure_plate, [i.stone_pressure_plate], 'stone_pressure_plate', 1 / 4],
		[i.framed_gold_pressure_plate, i.framed_pressure_plate, [i.light_weighted_pressure_plate].concat(COPPER_PLATES), 'light_weighted_pressure_plate', 1 / 4],
		[i.framed_iron_pressure_plate, i.framed_pressure_plate, [i.iron_pressure_plate], 'heavy_weighted_pressure_plate', 1 / 4],
		[i.framed_obsidian_pressure_plate, i.framed_pressure_plate, [i.obsidian_pressure_plate], 'obsidian_pressure_plate', 1 / 4],

		[i.framed_iron_trapdoor, i.copycat_trapdoor, [i.iron_trapdoor, i.waxed_iron_trapdoor], 'iron_trapdoor', 1 / 4],
		[i.framed_exposed_iron_trapdoor, i.copycat_trapdoor, [i.exposed_iron_trapdoor, i.waxed_exposed_iron_trapdoor], 'exposed_iron_trapdoor', 1 / 4],
		[i.framed_weathered_iron_trapdoor, i.copycat_trapdoor, [i.weathered_iron_trapdoor, i.waxed_weathered_iron_trapdoor], 'weathered_iron_trapdoor', 1 / 4],
		[i.framed_rusted_iron_trapdoor, i.copycat_trapdoor, [i.rusted_iron_trapdoor, i.waxed_rusted_iron_trapdoor], 'rusted_iron_trapdoor', 1 / 4],
		[i.framed_gold_trapdoor, i.copycat_trapdoor, [i.gold_trapdoor], 'gold_trapdoor', 1 / 4],
		[i.framed_silver_trapdoor, i.copycat_trapdoor, [i.silver_trapdoor], 'silver_trapdoor', 1 / 4],
		[i.framed_lead_trapdoor, i.copycat_trapdoor, [i.lead_trapdoor], 'lead_trapdoor', 1 / 4],
		[i.framed_tooth_trapdoor, i.copycat_trapdoor, [i.tooth_trapdoor], 'tooth_trapdoor', 1 / 4],
		[i.framed_netherite_trapdoor, i.copycat_trapdoor, [i.netherite_trapdoor], 'netherite_trapdoor', 1 / 4],

		[i.framed_iron_door, i.copycat_door, [i.iron_door, i.waxed_iron_door], 'iron_door', 1 / 2],
		[i.framed_exposed_iron_door, i.copycat_door, [i.exposed_iron_door, i.waxed_exposed_iron_door], 'exposed_iron_door', 1 / 2],
		[i.framed_weathered_iron_door, i.copycat_door, [i.weathered_iron_door, i.waxed_weathered_iron_door], 'weathered_iron_door', 1 / 2],
		[i.framed_rusted_iron_door, i.copycat_door, [i.rusted_iron_door, i.waxed_rusted_iron_door], 'rusted_iron_door', 1 / 2],
		[i.framed_gold_door, i.copycat_door, [i.gold_door], 'gold_door', 1 / 2],
		[i.framed_silver_door, i.copycat_door, [i.silver_door], 'silver_door', 1 / 2],
		[i.framed_lead_door, i.copycat_door, [i.lead_door], 'lead_door', 1 / 2],
		[i.framed_tooth_door, i.copycat_door, [i.tooth_door], 'tooth_door', 1 / 2],
		[i.framed_netherite_door, i.copycat_door, [i.netherite_door], 'netherite_door', 1 / 2],

		[i.framed_iron_fence_gate, i.copycat_fence_gate, [i.iron_fence_gate, i.mf_iron_fence_gate], 'iron_fence_gate', 1 / 4]
	].map(r => [r[0], r[1], any(r[2]), r[3], r[4]]).filter(r => r[2].length > 0)
	// G5 end

	WITH_REAL.forEach(r => R.shapeless(r[0], [r[1], r[2]], e, r[3]))

	R.shapeless(i.framed_glowing_item_frame, [i.framed_item_frame, i.glow_ink], e, 'glow_item_frame')

	// a rail and a Slope; the plain rails in any place, the fancy ones above the Slope, as before
	R.bulk('shapeless', [
		[i.framed_rail_slope, [i.copycat_slope, i.rail], e, 'rail_slope'],
		[i.framed_powered_rail_slope, [i.copycat_slope, i.powered_rail], e, 'powered_rail_slope'],
		[i.framed_detector_rail_slope, [i.copycat_slope, i.detector_rail], e, 'detector_rail_slope'],
		[i.framed_activator_rail_slope, [i.copycat_slope, i.activator_rail], e, 'activator_rail_slope']
	])
	R.bulk('shaped', [
		[i.framed_fancy_rail_slope, ['R', 'S'], { R: i.framed_fancy_rail, S: i.copycat_slope }, e, 'fancy_rail_slope'],
		[i.framed_fancy_powered_rail_slope, ['R', 'S'], { R: i.framed_fancy_powered_rail, S: i.copycat_slope }, e, 'fancy_powered_rail_slope'],
		[i.framed_fancy_detector_rail_slope, ['R', 'S'], { R: i.framed_fancy_detector_rail, S: i.copycat_slope }, e, 'fancy_detector_rail_slope'],
		[i.framed_fancy_activator_rail_slope, ['R', 'S'], { R: i.framed_fancy_activator_rail, S: i.copycat_slope }, e, 'fancy_activator_rail_slope']
	])

	// ############################## Double blocks: their two pieces ##############################

	// FramedBlocks' patterns without its hammer. beside = side by side, above = the first piece on top.
	var beside = (out, a, b, name) => R.shaped(out, [a === b ? 'AA' : 'AB'], a === b ? { A: a } : { A: a, B: b }, e, name)
	var above = (out, a, b, name) => R.shaped(out, a === b ? ['A', 'A'] : ['A', 'B'], a === b ? { A: a } : { A: a, B: b }, e, name)

	beside(i.framed_double_stairs, i.copycat_stairs, i.copycat_step, 'double_stairs')
	beside(i.framed_vertical_double_stairs, i.copycat_vertical_stairs, i.copycat_vertical_step, 'vertical_double_stairs')
	beside(i.framed_divided_stairs, i.framed_half_stairs, i.framed_half_stairs, 'divided_stairs')
	above(i.framed_vertical_divided_stairs, i.framed_vertical_half_stairs, i.framed_vertical_half_stairs, 'vertical_divided_stairs')
	beside(i.framed_divided_slab, i.copycat_step, i.copycat_step, 'divided_slab')
	above(i.framed_divided_panel_horizontal, i.copycat_step, i.copycat_step, 'divided_vertical_slab_horizontal')
	beside(i.framed_divided_panel_vertical, i.copycat_vertical_step, i.copycat_vertical_step, 'divided_vertical_slab_vertical')
	beside(i.framed_double_slope, i.copycat_slope, i.copycat_slope, 'double_slope')
	beside(i.framed_divided_slope, i.framed_half_slope, i.framed_half_slope, 'divided_slope')
	above(i.framed_double_half_slope, i.framed_half_slope, i.framed_half_slope, 'double_half_slope')
	beside(i.framed_double_slope_slab, i.framed_slope_slab, i.framed_slope_slab, 'double_slope_slab')
	above(i.framed_elevated_double_slope_slab, i.framed_slope_slab, i.framed_elevated_slope_slab, 'elevated_double_slope_slab')
	above(i.framed_stacked_slope_slab, i.framed_slope_slab, i.copycat_slab, 'stacked_slope_slab')
	beside(i.framed_double_slope_panel, i.framed_slope_panel, i.framed_slope_panel, 'double_slope_panel')
	beside(i.framed_extended_double_slope_panel, i.framed_extended_slope_panel, i.framed_slope_panel, 'extended_double_slope_panel')
	beside(i.framed_stacked_slope_panel, i.copycat_slab, i.framed_slope_panel, 'stacked_slope_panel')
	beside(i.framed_double_corner, i.framed_inner_corner_slope, i.framed_corner_slope, 'double_corner')
	beside(i.framed_double_prism_corner, i.framed_inner_prism_corner, i.framed_prism_corner, 'double_prism_corner')
	beside(i.framed_double_threeway_corner, i.framed_inner_threeway_corner, i.framed_threeway_corner, 'double_threeway_corner')
	above(i.framed_double_prism, i.framed_prism, i.framed_inner_prism, 'double_prism')
	above(i.framed_double_sloped_prism, i.framed_sloped_prism, i.framed_inner_sloped_prism, 'double_sloped_prism')
	above(i.framed_flat_double_slope_slab_corner, i.framed_flat_slope_slab_corner, i.framed_flat_inner_slope_slab_corner, 'flat_double_slope_slab_corner')
	above(i.framed_flat_stacked_slope_slab_corner, i.framed_flat_slope_slab_corner, i.copycat_slab, 'flat_stacked_slope_slab_corner')
	above(i.framed_flat_stacked_inner_slope_slab_corner, i.framed_flat_inner_slope_slab_corner, i.copycat_slab, 'flat_stacked_inner_slope_slab_corner')
	above(i.framed_flat_elev_double_slope_slab_corner, i.framed_flat_inner_slope_slab_corner, i.framed_flat_elev_slope_slab_corner, 'flat_elevated_double_slope_slab_corner')
	above(i.framed_flat_elev_inner_double_slope_slab_corner, i.framed_flat_slope_slab_corner, i.framed_flat_elev_inner_slope_slab_corner, 'flat_elevated_inner_double_slope_slab_corner')
	beside(i.framed_flat_double_slope_panel_corner, i.framed_flat_inner_slope_panel_corner, i.framed_flat_slope_panel_corner, 'flat_double_slope_panel_corner')
	beside(i.framed_flat_stacked_slope_panel_corner, i.copycat_slab, i.framed_flat_slope_panel_corner, 'flat_stacked_slope_panel_corner')
	beside(i.framed_flat_stacked_inner_slope_panel_corner, i.copycat_slab, i.framed_flat_inner_slope_panel_corner, 'flat_stacked_inner_slope_panel_corner')
	beside(i.framed_flat_ext_double_slope_panel_corner, i.framed_flat_ext_slope_panel_corner, i.framed_flat_inner_slope_panel_corner, 'flat_extended_double_slope_panel_corner')
	beside(i.framed_flat_ext_inner_double_slope_panel_corner, i.framed_flat_ext_inner_slope_panel_corner, i.framed_flat_slope_panel_corner, 'flat_extended_inner_double_slope_panel_corner')

	// ############################## Framing Saw ##############################

	const SAW = 'framedblocks:framing_saw/'
	const BLOCK = R.FRAMED_BLOCK

	// The old blocks can still go in the saw at their old value, but it does not make them any more.
	const OLD = [
		[i.framed_cube, 1], [i.framed_slab, 1 / 2], [i.framed_panel, 1 / 2], [i.framed_slab_edge, 1 / 4], [i.framed_slab_corner, 1 / 8],
		[i.framed_pillar, 1 / 4], [i.framed_corner_pillar, 1 / 4], [i.framed_floor_board, 1 / 16], [i.framed_wall_board, 1 / 16],
		[i.framed_pane, 1 / 8], [i.framed_horizontal_pane, 1 / 8], [i.framed_stairs, 3 / 4], [i.framed_vertical_stairs, 3 / 4],
		[i.framed_wall, 1 / 4], [i.framed_fence, 1 / 8], [i.framed_gate, 1 / 4], [i.framed_slope, 1 / 2], [i.framed_button, 1 / 8],
		[i.framed_trapdoor, 1 / 4], [i.framed_door, 1 / 2], [i.framed_ladder, 1 / 4], [i.framed_gate_door, 1 / 4], [i.framed_iron_gate_door, 1 / 4, [[i.ingot_iron, 1]]]
	]
	OLD.forEach(o => {
		R.remove({ id: SAW + o[0].split(':')[1] }, e)
		R.framingSaw(o[0], o[1] * BLOCK, o[2], e, 'old/' + o[0].split(':')[1], true)
	})

	// The blocks made from a real block now take that block in the saw too.
	WITH_REAL.forEach(r => {
		if (r[0].startsWith('framedblocks:')) R.remove({ id: SAW + r[0].split(':')[1] }, e)
	})
	R.remove({ id: SAW + 'framed_large_stone_button' }, e)

	// Off with the saw mixin of Creative Frames: FramedBlocks alone refuses a result of another mod, so those stay out.
	const ANY_RESULT = Java.loadClass('com.SaintAlfonzo.creativeframes.saw.FrameSaw').anyResult()
	if (!ANY_RESULT) console.warn('[creativeframes] the Framing Saw only makes FramedBlocks shapes: the sawRecipe switch is off')
	var saw = (out, blocks, additives, name) => {
		if (ANY_RESULT || out.startsWith('framedblocks:') || out.startsWith('creativeframes:') && out !== i.framed_horizontal_layer)
			R.framingSaw(out, blocks * BLOCK, additives, e, name)
	}

	// G5 begin: saw() hands every row to R.framingSaw
	WITH_REAL.forEach(r => saw(r[0], r[4], [[r[2], 1]], r[3]))
	saw(i.framed_large_stone_button, 1 / 4, [[i.stone_button, 1]], 'large_stone_button')
	saw(i.short_framed_door, 1 / 4, null, 'short_framed_door')
	saw(i.short_framed_iron_door, 1 / 4, [[i.ingot_iron, 1]], 'short_framed_iron_door')

	const SHAPES = [
		[i.copycat_block, 1], [i.copycat_ghost_block, 1],
		[i.copycat_stairs, 3 / 4], [i.copycat_vertical_stairs, 3 / 4], [i.tall_framed_door, 3 / 4],
		[i.copycat_slab, 1 / 2], [i.copycat_slope, 1 / 2], [i.copycat_vertical_slope, 1 / 2],
		[i.copycat_door, 1 / 2], [i.copycat_sliding_door, 1 / 2], [i.copycat_folding_door, 1 / 2],
		[i.copycat_beam, 1 / 4], [i.copycat_step, 1 / 4], [i.copycat_vertical_step, 1 / 4], [i.copycat_panel, 1 / 4],
		[i.copycat_wall, 1 / 4], [i.copycat_fence_gate, 1 / 4], [i.copycat_trapdoor, 1 / 4], [i.copycat_ladder, 1 / 4], [i.copycat_headstock, 1 / 4],
		[i.copycat_byte, 1 / 8], [i.copycat_half_panel, 1 / 8], [i.copycat_flat_pane, 1 / 8], [i.copycat_pane, 1 / 8],
		[i.copycat_layer, 1 / 8], [i.framed_horizontal_layer, 1 / 8], [i.copycat_slope_layer, 1 / 8], [i.copycat_fence, 1 / 8],
		[i.copycat_wooden_button, 1 / 8],
		[i.copycat_byte_panel, 1 / 16], [i.copycat_half_layer, 1 / 16], [i.copycat_vertical_half_layer, 1 / 16],
		[i.copycat_stacked_half_layer, 1 / 16], [i.copycat_board, 1 / 16], [i.copycat_slice, 1 / 16], [i.copycat_vertical_slice, 1 / 16],
		[i.copycat_corner_slice, 1 / 16]
	]
	SHAPES.forEach(s => saw(s[0], s[1], null))
	saw(i.tall_framed_iron_door, 3 / 4, [[i.ingot_iron, 3]])
	saw(i.copycat_shaft, 1 / 32, [[i.shaft, 1]])
	saw(i.copycat_cogwheel, 1 / 8, [[i.cog, 1]])
	saw(i.copycat_large_cogwheel, 1 / 8, [[i.large_cog, 1]])
	saw(i.copycat_fluid_pipe, 1 / 8, [[i.cr_pipe, 1]])

	// The other headstock styles go in the saw at the same value; Steam 'n' Rails' style menu turns one into the other.
	if (ANY_RESULT) [i.copycat_headstock_buffer, i.copycat_headstock_knuckle_coupler, i.copycat_headstock_link_and_pin,
		i.copycat_headstock_link_and_pin_linkless, i.copycat_headstock_screwlink_coupler, i.copycat_headstock_split_knuckle_coupler
	].forEach(h => R.framingSaw(h, BLOCK / 4, null, e, null, true))
	// G5 end
})
