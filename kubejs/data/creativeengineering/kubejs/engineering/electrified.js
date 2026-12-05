// requires: creativeengineering
// requires: immersiveengineering
// requires: create_dd
// SPDX-License-Identifier: GPL-3.0-only
// Creative Engineering. Insulated blocks (plan_shocked_electrified R51): a metal block of any metal and shape plus
// rubber, not craftable back. Metal items by shape: tags/conductive_tags.js. Pylons: a coil block of the tier between
// rubber (agent default, plan_shocked_electrified_decisions.md).
ServerEvents.recipes(e => {
	var i = global.item
	if (!i.rubber || !Item.exists(i.insulated_block)) return // an older Creative Common or Engineering jar
	const R = global.NCH.forPack('creativeengineering')
	;['block', 'fence', 'bars', 'door', 'trapdoor', 'fence_gate'].forEach(s =>
		R.shapeless(i['insulated_' + s], ['#creativeengineering:metal_shapes/' + s, i.rubber], e))

	;[[i.pylon_lv, i.coil_block_copper], [i.pylon_mv, i.coil_block_electrum], [i.pylon_hv, i.coil_block_hv]].forEach(([out, coil]) =>
		R.shaped(Item.of(out, 3), ['RCR', 'RCR', 'RCR'], {R: i.rubber, C: coil}, e))
})
