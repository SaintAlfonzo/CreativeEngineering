// requires: creativeequipment
// requires: immersiveengineering
// requires: create_dd
// SPDX-License-Identifier: GPL-3.0-only
// Creative Equipment. Faraday Gloves and armor: recipes and recycling (plan_shocked_electrified R41, R53, R56).
ServerEvents.recipes(e => {
global.CEQ.recipes(() => {
	const R = global.NCH.forPack('creativeequipment')
	var i = global.item
	if (!i.faraday_glove || !Item.exists(i.faraday_glove)) return // an older Creative Common or Equipment jar

	const armor = {head: [' P ', 'PGP', 'RLR'], chest: ['PRP', 'PGP', 'FPF'], legs: ['PLP', 'PGP', 'R R'], feet: ['P P', 'PGP', 'R R']}
	const leather = {head: i.leather_helmet, chest: i.leather_chestplate, legs: i.leather_leggings, feet: i.leather_boots}
	const parts = {P: i.plate_aluminum, R: i.rubber, L: i.ersatz_leather, F: i.faraday_glove}

	R.shaped(Item.of(i.faraday_glove), [' R ', 'RPR', 'PLP'], {R: parts.R, P: parts.P, L: parts.L}, e)
	R.smelting(i.ingot_aluminum, i.faraday_glove, e)
	R.blasting(i.ingot_aluminum, i.faraday_glove, e)
	Object.keys(armor).forEach(slot => {
		const piece = i['armor_faraday_' + slot]
		const used = {G: leather[slot]}
		Object.keys(parts).forEach(k => { if (armor[slot].join('').indexOf(k) >= 0) used[k] = parts[k] })
		R.remove({output: piece, type: 'minecraft:crafting_shaped'}, e)
		R.shaped(Item.of(piece), armor[slot], used, e)
		const old = 'immersiveengineering:smelting/nugget_aluminum_recycle_faraday_' + slot
		R.remove({id: old}, e)
		R.remove({id: old + '_from_blasting'}, e)
		R.smelting(i.ingot_aluminum, piece, e)
		R.blasting(i.ingot_aluminum, piece, e)
	})
})
})
