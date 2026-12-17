// requires: creativeatmosphere
// requires: creativeloot
// SPDX-License-Identifier: GPL-3.0-only
// Creative Atmosphere: witch hats (plan_cold_sweat.md 11.4, CS-75; row temperature #81; defaults CS-148).
//   - smithing a Novice Witch Hat (id apprentice_witch_hat) with a gold ingot, an amethyst shard or a diamond makes the master hats
//   - all witches spawn wearing the Novice hat (MobTemperature, drop chance 5%); the witch loot table drops no hat (row temperature #94)
//   - witch hut and witch village chests rarely hold one (Novice 2% of a roll, each master hat 0.5%)
// Witch Mobility's crafting recipes left with the mod; the hats have no crafting recipe.

ServerEvents.recipes(e => {
	const R = global.NCH.forPack('creativeatmosphere')
	var i = global.item
	R.smithing(i.gold_witch_hat, i.apprentice_witch_hat, i.ingot_gold, e, 'witch_hat/gold_witch_hat')
	R.smithing(i.amethyst_witch_hat, i.apprentice_witch_hat, i.amethyst_shard, e, 'witch_hat/amethyst_witch_hat')
	R.smithing(i.diamond_witch_hat, i.apprentice_witch_hat, i.diamond, e, 'witch_hat/diamond_witch_hat')
})

global.LOOT.rules(function (L) {
	var i = global.item
	var MASTERS = [i.gold_witch_hat, i.amethyst_witch_hat, i.diamond_witch_hat]
	// G5 begin: loot table ids, not items; a rule on the table of an absent mod never matches
	var CHESTS = ['betterwitchhuts:chests/hut_0', 'villagesandpillages:village_witch/house/attic_chest',
		'villagesandpillages:village_witch/house/personal_chest']
	// G5 end
	L.add(CHESTS, i.apprentice_witch_hat, { share: 0.02, count: 1 })
	MASTERS.forEach(function (hat) { L.add(CHESTS, hat, { share: 0.005, count: 1 }) })
})
