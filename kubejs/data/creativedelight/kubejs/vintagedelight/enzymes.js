// SPDX-License-Identifier: GPL-3.0-only
// requires: creativedelight
// requires: vintagedelight
// Enzymes (dishes/pickles-and-ferments #5): any mushroom ground by the Crushing Wheels, the Millstone or the mortar gives 1,
// a mushroom block (cap or stem) 2. Mycelium crushes into dirt with a 10% chance of one. They make vinegar (jams.js).
// Inky caps and Botania's mushrooms already mill into dye, so the Millstone and the mortar leave those to the dye recipes;
// the Crushing Wheels take every mushroom.
ServerEvents.tags('item', e => {
	if (!global.CD || !global.CD.on('vintagedelight')) return
	var t = global.tags
	var i = global.item
	t.add(e, i.t_enzyme_mushrooms, [i.brown_mushroom, i.red_mushroom, i.glow_shroom, i.morel_mushroom, i.morel_mushroom_colony,
		i.cleaned_cap, i.truffle, i.truffle_slice])
	t.add(e, i.t_mushroom_blocks, [i.brown_mushroom_block, i.red_mushroom_block, i.mushroom_stem, i.glow_shroom_block, i.glow_shroom_stem,
		i.inky_cap_mushroom_block, i.inky_cap_mushroom_stem, i.morel_mushroom_block, i.morel_mushroom_stem])
})

ServerEvents.recipes(e => {
	if (!global.CD || !global.CD.on('vintagedelight')) return
	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {
		R.foodGrinding(i.enzymes, i.mushrooms, e, 'enzymes', { milling: false, mortar: false })
		R.foodGrinding(i.enzymes, i.t_enzyme_mushrooms, e, 'enzymes', { crushing: false })
		// Create's own crushing of the two cap blocks (2 mushrooms) takes the same input
		R.remove({ id: 'create:crushing/misc/scrap_brown_mushroom_block' }, e)
		R.remove({ id: 'create:crushing/misc/scrap_red_mushroom_block' }, e)
		R.foodGrinding(Item.of(i.enzymes, 2), i.t_mushroom_blocks, e, 'enzymes_from_mushroom_block')
		R.createCrushing([i.dirt, Item.of(i.enzymes, 1).withChance(0.1)], i.mycelium, e, 'enzymes_from_mycelium')
	})
})
