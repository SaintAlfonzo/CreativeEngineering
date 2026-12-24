// requires: creativebrewing
// requires: vinery
// Vinery item tooltips (port lines and the flower box). The helpers and palette are read through global.tooltips at
// event time.
ItemEvents.tooltip(e => {
	if (!global.CB || !global.CB.on('vinery')) return
	var T = global.tooltips
	if (!T) { console.error('[creativebrewing] global.tooltips missing: the pack\'s client_scripts/tooltips.js did not run'); return }
	var addTooltips = T.addTooltips, removeTooltipKey = T.removeTooltipKey
	var col = T.col
	var i = global.item

	// Vinery port (alcohol/vineryport #16). Wine sizes, rack and Wine Box capacity and the aging hint come from the port
	// itself (DrinkBlockItem.BottleSize), since the sizes live in its code; these are the lines it doesn't write.
	addTooltips(e,
		// Processing
		[i.grapevine_pot, ['Fill with grapes of one type, then jump on it to press juice (counts in JEI)', col.norm]],
		[i.wine_press, ['Mashes apples, then turns the mash and a wine bottle into apple juice', col.norm]],
		[i.fermentation_barrel, ['Pour in juice (one type at a time) and add the ingredients and a wine bottle', col.norm],
			['Sneak right-click with an empty hand to pour the juice out', col.norm]],
		// Growing
		[i.grapevine_stem, ['Place two high and plant grape seeds on the top one; jungle grapes need a lattice', col.norm],
			['Shears give the seed back; breaking a planted stem loses it', col.norm]],
		// Hops plant on it too (plan_bugfix_1114 3.1; the hops grape type in the port)
		[i.grapevine_lattice, [global.has.mod('hearthandharvest') ? 'Plant jungle grape seeds or hops on it' : 'Plant jungle grape seeds on it', col.norm],
			['Shears give the seed back; breaking a planted lattice loses it', col.norm]],
		// Ground grape bushes need a full solid block below (vinery.md 2.6), so farmland refuses them (farming/crops #2, Q13)
		[[i.grape_seeds_red, i.grape_seeds_white, i.grape_seeds_red_savanna, i.grape_seeds_white_savanna,
			i.grape_seeds_red_taiga, i.grape_seeds_white_taiga],
			['Grows on a full solid block such as grass or dirt, not on farmland', col.norm]],
		[i.apple_leaves, ['Some leaves grow apples; pick ripe ones with an empty hand', col.norm]],
		[i.cherry_leaves, ['Some leaves grow cherries; pick ripe ones with an empty hand', col.norm]],
		[i.apple_tree_sapling, ['Grows an apple tree', col.norm]],
		[i.cherry_sapling, ['Grows a cherry tree', col.norm]],
		// Utility
		[i.stackable_log, ['A campfire: cooks up to 4 foods and burns 10 minutes; rain can put it out', col.norm],
			['Add logs to refuel; a shovel or a water bottle puts it out', col.norm]],
		// Wines. The apple juice line was Vinery's own until the port, which has no juice lines (item_merges.md 2.5)
		[i.apple_juice, ['Used to craft Apple Wine and Hard Cider', col.norm]],
		[i.chorus_wine, ['Makes you wake up in strange places', col.strange]]
	);

	// Vinery flower box rows (feature_writeup/flower_pots.md 3.4)
	addTooltips(e,
		[i.vinery_flower_box, ['Can be placed on walls', col.norm]]
	);
	// Vinery's own "Can be placed" line on the box (the new line says it)
	removeTooltipKey(e, 'block.vinery.canbeplaced.tooltip', i.vinery_flower_box);
})
