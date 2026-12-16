// requires: creativeatmosphere
// SPDX-License-Identifier: GPL-3.0-only
// Creative Atmosphere: heat-treated glass (plan_cold_sweat.md 3.9 CSD-1; row temperature #35). 8 glass around 1 diamond
// dust (Create Crafts & Additions' diamond grit) make 8 heat-treated glass, which lava, fire and magma never harm.

ServerEvents.recipes(e => {
	const R = global.NCH.forPack('creativeatmosphere')
	var i = global.item

	R.shaped(Item.of(i.heat_treated_glass, 8), ['GGG', 'GDG', 'GGG'], { G: i.glass, D: i.dust_diamond }, e,
		'glass/heat_treated_glass')
})
