// requires: creativeelements
// requires: creativeloot
// SPDX-License-Identifier: GPL-3.0-only
// Creative Elements: witch hats (plan_cold_sweat.md 11.4, CS-75; row temperature #81; defaults CS-148).
//   - smithing an Apprentice Witch Hat with a gold ingot, an amethyst shard or a diamond makes the master hats
//   - a witch drops the apprentice hat semi-commonly (8%, +2% per Looting level), each master hat rarely (1%, +0.5%)
//   - witch hut and witch village chests rarely hold one (apprentice 2% of a roll, each master hat 0.5%)
// Witch Mobility's crafting recipes left with the mod; the hats have no crafting recipe.

ServerEvents.recipes(e => {
	const R = global.NCH.forPack('creativeelements')
	var i = global.item
	R.smithing(i.gold_witch_hat, i.apprentice_witch_hat, i.ingot_gold, e, 'witch_hat/gold_witch_hat')
	R.smithing(i.amethyst_witch_hat, i.apprentice_witch_hat, i.amethyst_shard, e, 'witch_hat/amethyst_witch_hat')
	R.smithing(i.diamond_witch_hat, i.apprentice_witch_hat, i.diamond, e, 'witch_hat/diamond_witch_hat')
})

global.LOOT.rules(function (L) {
	var i = global.item
	var MASTERS = [i.gold_witch_hat, i.amethyst_witch_hat, i.diamond_witch_hat]
	L.drop('minecraft:entities/witch', i.apprentice_witch_hat, { chance: 0.08, looting: 0.02 })
	MASTERS.forEach(function (hat) { L.drop('minecraft:entities/witch', hat, { chance: 0.01, looting: 0.005 }) })
	// G5 begin: loot table ids, not items; a rule on the table of an absent mod never matches
	var CHESTS = ['betterwitchhuts:chests/hut_0', 'villagesandpillages:village_witch/house/attic_chest',
		'villagesandpillages:village_witch/house/personal_chest']
	// G5 end
	L.add(CHESTS, i.apprentice_witch_hat, { share: 0.02, count: 1 })
	MASTERS.forEach(function (hat) { L.add(CHESTS, hat, { share: 0.005, count: 1 }) })
})
