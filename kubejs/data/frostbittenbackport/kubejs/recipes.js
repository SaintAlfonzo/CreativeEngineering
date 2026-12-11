// requires: frostbittenbackport
// SPDX-License-Identifier: GPL-3.0-only
// Frostbitten Backport recipes (plan_cold_sweat.md 2.8, row temperature #29). Authored in the pack folder (loads on
// /reload); the Frostbitten Backport build copies this tree into its jar at the same path (data/frostbittenbackport/kubejs/).
// 26.4 has no ice ball recipe (Frostbitten drop them); the pack crafts one from 2 snowballs and 2 ice in an X (owner,
// 2026-12-05; snowballs, not layers: CS-110, row mod-integration #161), and hammering one on the cutting board gives 2 ice cubes (FB-1, EX-14; ice gives 4).

ServerEvents.recipes(e => {
	if (!global.NCH) return
	const R = global.NCH.forPack('frostbittenbackport')
	var i = global.item

	R.shaped(i.ice_ball, ['SI', 'IS'], { S: i.snowball, I: i.ice }, e, 'ice_ball')
	if (global.has('immersiveengineering') && global.has('neapolitan')) {
		R.hammering(Item.of(i.ice_cubes, 2), i.ice_ball, e, 'ice_cubes_from_ice_ball')
	}
})
