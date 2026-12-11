// requires: creativeelements
// requires: creativeloot
// requires: cold_sweat
// requires: nethersdelight
// SPDX-License-Identifier: GPL-3.0-only
// Creative Elements: Cold Sweat hide and fur drops (plan_cold_sweat.md CS-47, row temperature #40), through Creative
// Loot's drops engine (loot/09_drops.js), queued with global.LOOT.rules:
//   - a goat drops 1 to 3 of Cold Sweat's goat fur (vanilla goats drop nothing; Wardrobe's code drop is cancelled by
//     the WardrobeGoatFurDropMixin, Cold Sweat's own fur_from_goat modifier stays off)
//   - a hoglin drops 1 hoglin hide in place of its leather, plus a 50% chance of 1 more when killed with a knife
// Shearing a goat for extra fur is Cold Sweat's own (CS-105).

global.LOOT.rules(function (L) {
	var i = global.item
	L.drop('minecraft:entities/goat', i.cs_goat_fur, { count: [1, 3] })
	L.swapDrop('minecraft:entities/hoglin', i.leather, { item: i.nethersdelight_hoglin_hide, count: 1 })
	L.drop('minecraft:entities/hoglin', i.nethersdelight_hoglin_hide, { knife: true, chance: 0.5 })
})
