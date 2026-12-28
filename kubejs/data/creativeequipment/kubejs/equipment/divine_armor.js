// requires: creativeequipment
// requires: immersive_armors
// SPDX-License-Identifier: GPL-3.0-only
// Creative Equipment. The Divine set is made from the robe pieces (row temperature #100; owner, 2026-12-15) in place of
// Immersive Armors' emerald recipes. Dyeing already comes from Immersive Armors.
ServerEvents.recipes(e => {
	const i = global.item
	const R = global.NCH.forPack('creativeequipment')
	const keys = { t: i.totem_of_undying, e: i.ender_eye, a: i.amethyst_shard, g: i.any_plate_gold, p: i.phantom_membrane, o: i.obsidian }
	;[
		['helmet', ['aea', 'grg']],
		['chestplate', ['ata', 'grg', 'gpg']],
		['leggings', ['gpg', 'grg', 'p p']],
		['boots', ['grg', 'o o']],
	].forEach(([piece, shape]) => {
		const out = i['ia_divine_' + piece]
		R.remove({ output: out }, e)
		const used = { r: i['ia_robe_' + piece] }
		Object.keys(keys).forEach(k => { if (shape.join('').indexOf(k) >= 0) used[k] = keys[k] })
		R.shaped(Item.of(out), shape, used, e)
	})
})
