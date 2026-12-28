// requires: creativeengineering
// SPDX-License-Identifier: GPL-3.0-only
// Rose gold building blocks (metal-and-materials #4, decor/RoseGoldDecor): the recipes of Create Deco's gold set in the
// same amounts, made from the rose gold ingot, nugget, sheet, rod and block. Gold bars by stonecutting left the pack
// (metal_building.js), so rose gold bars have no stonecutting either; like gold bars they also come from rods and by
// laser cutting a block. Tags: tags/rose_gold_decor_tags.js.
ServerEvents.recipes(e => {
	var i = global.item
	var R = global.NCH.forPack('creativeengineering')
	if (!Item.exists(i.rose_gold_bars)) return // an Engineering jar older than the set

	// bars
	R.shaped(Item.of(i.rose_gold_bars, 16), ['mmm', 'mmm'], { m: i.ingot_rose_gold }, e, 'rose_gold/bars')
	R.shaped(Item.of(i.rose_gold_bars, 9), ['RRR', 'RRR'], { R: i.rod_rose_gold }, e, 'rose_gold/bars_from_rods')
	R.viLaserCutting(Item.of(i.rose_gold_bars, 64), i.block_rose_gold, e, 'rose_gold_bar_laser_cutting', 16000, 800)
	R.shaped(Item.of(i.rose_gold_support, 4), [' b ', 'b b', ' b '], { b: i.rose_gold_bars }, e, 'rose_gold/support')

	// hull, catwalks, ladder, mesh fence
	R.shaped(Item.of(i.rose_gold_hull, 2), [' m ', 'm m', ' m '], { m: i.ingot_rose_gold }, e, 'rose_gold/hull')
	R.shaped(Item.of(i.rose_gold_catwalk, 3), [' p ', 'pBp', ' p '], { p: i.plate_rose_gold, B: i.rose_gold_bars }, e, 'rose_gold/catwalk')
	R.shaped(Item.of(i.rose_gold_catwalk_stairs, 2), [' c', 'cb'], { c: i.rose_gold_catwalk, b: i.rose_gold_bars }, e,
		'rose_gold/catwalk_stairs')
	R.stonecutting(Item.of(i.rose_gold_ladder, 2), i.plate_rose_gold, e, 'rose_gold/ladder')
	R.shaped(Item.of(i.rose_gold_mesh_fence, 3), ['psp', 'psp'], { p: i.plate_rose_gold, s: i.string }, e, 'rose_gold/mesh_fence')

	// sheet metal and its shapes
	R.stonecutting(Item.of(i.rose_gold_sheet_metal, 4), i.block_rose_gold, e, 'rose_gold/sheet_metal')
	R.shaped(Item.of(i.rose_gold_sheet_slab, 6), ['XXX'], { X: i.rose_gold_sheet_metal }, e, 'rose_gold/sheet_slab')
	R.stonecutting(Item.of(i.rose_gold_sheet_slab, 2), i.rose_gold_sheet_metal, e, 'rose_gold/sheet_slab')
	R.shaped(Item.of(i.rose_gold_sheet_stairs, 4), ['X  ', 'XX ', 'XXX'], { X: i.rose_gold_sheet_metal }, e, 'rose_gold/sheet_stairs')
	R.stonecutting(Item.of(i.rose_gold_sheet_stairs, 1), i.rose_gold_sheet_metal, e, 'rose_gold/sheet_stairs')
	R.shaped(Item.of(i.rose_gold_sheet_slab_vert, 3), ['s', 's', 's'], { s: i.rose_gold_sheet_slab }, e, 'rose_gold/sheet_slab_vert')
	R.stonecutting(Item.of(i.rose_gold_sheet_slab_vert, 2), i.rose_gold_sheet_metal, e, 'rose_gold/sheet_slab_vert')

	// cage lamps: nugget, light, plate
	;[
		[i.yellow_rose_gold_lamp, i.torch],
		[i.red_rose_gold_lamp, i.redstone_torch],
		[i.green_rose_gold_lamp, i.glow_berries],
		[i.blue_rose_gold_lamp, i.soul_torch],
	].forEach(([lamp, light]) => R.shaped(lamp, ['n', 't', 'p'], { n: i.nugget_rose_gold, t: light, p: i.plate_rose_gold }, e,
		'rose_gold/' + lamp.split(':')[1]))
})
