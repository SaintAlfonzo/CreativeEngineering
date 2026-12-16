// requires: creativeatmosphere
// requires: creativeloot
// requires: cold_sweat
// requires: nethersdelight
// SPDX-License-Identifier: GPL-3.0-only
// Creative Atmosphere: Cold Sweat hide and fur drops (plan_cold_sweat.md CS-47, row temperature #40), through Creative
// Loot's drops engine (loot/09_drops.js), queued with global.LOOT.rules:
//   - a goat drops 1 to 3 of Cold Sweat's goat fur (vanilla goats drop nothing; Wardrobe's code drop is canceled by
//     the WardrobeGoatFurDropMixin, Cold Sweat's own fur_from_goat modifier stays off)
//   - a hoglin drops 1 hoglin hide in place of its leather, plus a 50% chance of 1 more when killed with a knife.
//     The swap is conditioned on no knife (a swap needs a condition): with a knife Nether's Delight's own table already
//     drops no leather and its scavenging_hide_from_hoglin modifier adds the 1 hide, so a knife kill is 1 hide + 50%
// Shearing a goat for extra fur is Cold Sweat's own (CS-105).

global.LOOT.rules(function (L) {
	var i = global.item
	L.drop('minecraft:entities/goat', i.cs_goat_fur, { count: [1, 3] })
	L.swapDrop('minecraft:entities/hoglin', i.leather, { item: i.nethersdelight_hoglin_hide, count: 1 },
		{ knife: false })
	L.drop('minecraft:entities/hoglin', i.nethersdelight_hoglin_hide, { knife: true, chance: 0.5 })
})
