// requires: frostbittenbackport
// Pack recipes joining Frostbitten Backport's 26.4 ice and snow blocks with the pack's older sets (plan_cold_sweat.md
// 2.8, row temperature #31; owner 2026-12-05: "keep all 26.4 decorative blocks and make iw/ap versions either an
// alternate recipe if one is already defined for those and/or a stonecutter recipe from the 'vanilla' set").
// Immersive Weathering's snow bricks and Architects Palette's polished packed ice used the same 4-block square as the
// 26.4 snow bricks and packed ice bricks, so those two crafting recipes go; both sets come from the 26.4 bricks in the
// stonecutter. Their other recipes (slabs, stairs, walls, pillar, chiseled, AP's packed ice stonecutting) stay.
ServerEvents.recipes(e => {
	var i = global.item
	var R = global.NCH
	var n = (id, count) => Item.of(id, count)

	if (global.has('immersive_weathering')) {
		R.remove({ id: 'immersive_weathering:snow_bricks' }, e)
		;[[i.snow_bricks, 1], [i.snow_brick_slab, 2], [i.snow_brick_stairs, 1], [i.snow_brick_wall, 1],
			[i.snow_brick_vertical_slab, 2]].forEach(c => {
			if (global.has(c[0])) R.stonecutting(n(c[0], c[1]), i.fb_snow_bricks, e)
		})
	}
	if (global.has('architects_palette')) {
		R.remove({ id: 'architects_palette:polished_packed_ice' }, e)
		;[[i.polished_packed_ice, 1], [i.polished_packed_ice_slab, 2], [i.polished_packed_ice_stairs, 1],
			[i.polished_packed_ice_wall, 1], [i.polished_packed_ice_vertical_slab, 2], [i.packed_ice_pillar, 1],
			[i.chiseled_packed_ice, 1]].forEach(c => {
			if (global.has(c[0])) R.stonecutting(n(c[0], c[1]), i.packed_ice_bricks, e)
		})
	}
})
