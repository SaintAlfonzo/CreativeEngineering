// requires: creativedelight
// requires: hearthandharvest
// requires: vinery
// The Stomping Basin presses Vinery's grapes in place of Vinery's Grapevine Pot, which is out of the pack
// (alcohol/vineryport #29; swaps/merges_vinery_pot.json). The pot turned 3 grapes
// of one type and an empty wine bottle into that type's juice bottle (GrapevinePotBlock GRAPES_PER_BOTTLE, takeJuice).
// The list is Vinery's GrapeTypeRegistry with a fruit and a bottle (read): red, white, savanna, taiga and jungle, red
// and white each. Hops are a lattice type with no juice and are skipped. No other Vinery stomping exists: the donor
// jars' recipes are fermenting, apple mashing (the Apple Press) and crafting. A new grape type needs a row here. Four
// ingredients, so only a 2x2 basin group holds them (a single basin has one slot).
ServerEvents.recipes(e => {
	if (!global.CD || !global.CD.on('hearthandharvest')) return

	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {
		R.remove({ id: 'vinery:grapevine_pot' }, e)
		;[
			[i.red_grape,           i.red_grapejuice_wine_bottle,      'red_grapejuice'],
			[i.white_grape,         i.white_grapejuice_wine_bottle,    'white_grapejuice'],
			[i.savanna_grapes_red,  i.savanna_red_grapejuice_bottle,   'savanna_red_grapejuice'],
			[i.savanna_grapes_white, i.savanna_white_grapejuice_bottle, 'savanna_white_grapejuice'],
			[i.taiga_grapes_red,    i.taiga_red_grapejuice_bottle,     'taiga_red_grapejuice'],
			[i.taiga_grapes_white,  i.taiga_white_grapejuice_bottle,   'taiga_white_grapejuice'],
			[i.jungle_grapes_red,   i.jungle_red_grapejuice_bottle,    'jungle_red_grapejuice'],
			[i.jungle_grapes_white, i.jungle_white_grapejuice_bottle,  'jungle_white_grapejuice']
		].forEach(g => R.hhStomping(null, [{ id: g[0], count: 3 }, i.wine_bottle], e, g[2], g[1]))
	})
})
