// requires: creativeatmosphere
// SPDX-License-Identifier: GPL-3.0-only
// Creative Atmosphere temperature, phase 5 (plan_cold_sweat.md 2.9, 2.10; rows temperature #11, blockrunner #32):
// - a full diving set (one helmet, one backtank and one boots of these tags worn, any tier) ignores wetness
//   ([temperature.wetness] diving*Tag, temperature/Wetness)
// - chocolate, honey and milk are warm ([temperature.water] fluids) and leave the player Sticky instead of wet
//   ([temperature.wetness] stickyFluidTag)

ServerEvents.tags('item', e => {
	var i = global.item
	var t = global.tags

	t.add(e, i.t_diving_helmets, [i.copper_diving_helmet, i.netherite_diving_helmet, i.goggle_diving_helmet,
		i.goggle_netherite_diving_helmet])
	t.add(e, i.t_diving_backtanks, [i.copper_backtank, i.netherite_backtank, i.chainmail_backtank, i.diamond_backtank,
		i.golden_backtank, i.iron_backtank, i.leather_backtank])
	t.add(e, i.t_diving_boots, [i.copper_diving_boots, i.netherite_diving_boots])
})

ServerEvents.tags('fluid', e => {
	var f = global.fluid
	var t = global.tags

	t.add(e, f.t_sticky, [f.chocolate, f.t_honey, f.honey, f.t_milk])
})
