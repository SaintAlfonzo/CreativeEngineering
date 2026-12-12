// requires: frostbittenbackport
// Pack recipes joining Frostbitten Backport's 26.4 ice and snow blocks with the pack's older sets (plan_cold_sweat.md
// 2.8, row temperature #31): every 26.4 decorative block is kept, and the Immersive Weathering and Architects Palette
// versions get an alternate or a stonecutter recipe from the 26.4 set.
// Immersive Weathering's snow bricks and Architects Palette's polished packed ice used the same 4-block square as the
// 26.4 snow bricks and packed ice bricks, so those two crafting recipes go; both sets come from the 26.4 bricks in the
// stonecutter. Their other recipes (slabs, stairs, walls, pillar, chiseled, AP's packed ice stonecutting) stay.
// The 26.4 recipes themselves are JSON in the jar (row creative-split #10); only the pack's differences are here:
// 26.4 has no ice ball recipe (Frostbitten drop them), so the pack crafts one from 2 snowballs and 2 ice in an X
// (snowballs, not layers: CS-110, row mod-integration #161), and hammering one on the cutting board gives 2 ice cubes
// (FB-1, EX-14; ice gives 4). Recipe ids stay frostbittenbackport:ice_ball and
// frostbittenbackport:ice_cubes_from_ice_ball.
ServerEvents.recipes(e => {
	var i = global.item
	var R = global.NCH
	var n = (id, count) => Item.of(id, count)

	var FB = R.forPack('frostbittenbackport')
	FB.shaped(i.ice_ball, ['SI', 'IS'], { S: i.snowball, I: i.ice }, e, 'ice_ball')
	if (global.has('immersiveengineering') && global.has('neapolitan')) {
		FB.hammering(n(i.ice_cubes, 2), i.ice_ball, e, 'ice_cubes_from_ice_ball')
	}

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
