// requires: creativeengineering
// Creative Engineering.
ServerEvents.recipes(e => {
	console.log('Dreams and Desires starting')

	const R = global.NCH.forPack('creativeengineering')
	var i = global.item

	// ── Painted Asphalt (TODO engineering/dreams-and-desires #6) ──
	// D&D's colored asphalt is painted Immersive Petroleum asphalt: 8 asphalt + 1 dye -> 8. Painted asphalt takes
	// the dye as well (repaint), and 8 painted + 1 soap washes it back to plain asphalt. Soap on placed painted
	// asphalt, or 1 painted + soap in the grid, also gives plain asphalt (Creative Compat UndyedLook, DF2). Run speed is the
	// BlockRunner asphalt tier (tags/blocktags.js).
	var colors = ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan',
		'purple', 'blue', 'brown', 'green', 'red', 'black']

	R.bulk('remove', colors.map(c => [{ id: 'create_dd:crafting/decor/' + c + '_asphalt_block' }, e]))
	colors.forEach(c => R.shaped(Item.of(i[c + '_asphalt_block'], 8), ['AAA', 'ADA', 'AAA'],
		{ A: [i.asphalt, i.t_painted_asphalt], D: i['any_dye_' + c] }, e, c + '_painted_asphalt'))
	R.shaped(Item.of(i.asphalt, 8), ['AAA', 'ASA', 'AAA'], { A: i.t_painted_asphalt, S: i.soap }, e,
		'asphalt_from_painted_asphalt_soap')

	// ── Gilded rose tools and excavation drill leave the pack (TODO item-physics #19, plan_item_physics_2.md P6) ──
	// Hidden in JEI and stripped of their tags by global.removedItems (startup_scripts/removed/removed_items.js).
	R.bulk('remove', [i.gilded_rose_sword, i.gilded_rose_pickaxe, i.gilded_rose_axe, i.gilded_rose_shovel,
		i.gilded_rose_hoe, i.excavation_drill].map(id => [{ output: id }, e]))
})
