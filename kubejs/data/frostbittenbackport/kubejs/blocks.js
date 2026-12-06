// requires: frostbittenbackport
// SPDX-License-Identifier: GPL-3.0-only
// Minecraft 26.4's decorative ice and snow block recipes (plan_cold_sweat.md 2.8, row temperature #31), as 26.4 has
// them: snow bricks from 4 snow blocks, packed ice bricks from 4 packed ice, their slabs, stairs and walls, chiseled
// packed ice from 2 slabs, and the stonecutter set from packed ice and packed ice bricks (26.4 has none for snow
// bricks). Copied into the Frostbitten Backport jar like recipes.js. Immersive Weathering's and Architects Palette's
// versions are crafted from these in the pack (server_scripts/other/frostbitten_backport.js).

ServerEvents.recipes(e => {
	if (!global.NCH) return
	const R = global.NCH.forPack('frostbittenbackport')
	var i = global.item
	var n = (id, count) => Item.of(id, count)

	R.shaped(n(i.fb_snow_bricks, 4), ['##', '##'], { '#': i.snow_block }, e, 'snow_bricks')
	R.shaped(n(i.fb_snow_brick_slab, 6), ['###'], { '#': i.fb_snow_bricks }, e, 'snow_brick_slab')
	R.shaped(n(i.fb_snow_brick_stairs, 4), ['#  ', '## ', '###'], { '#': i.fb_snow_bricks }, e, 'snow_brick_stairs')
	R.shaped(n(i.fb_snow_brick_wall, 6), ['###', '###'], { '#': i.fb_snow_bricks }, e, 'snow_brick_wall')

	R.shaped(n(i.packed_ice_bricks, 4), ['##', '##'], { '#': i.packed_ice }, e, 'packed_ice_bricks')
	R.shaped(n(i.packed_ice_brick_slab, 6), ['###'], { '#': i.packed_ice_bricks }, e, 'packed_ice_brick_slab')
	R.shaped(n(i.packed_ice_brick_stairs, 4), ['#  ', '## ', '###'], { '#': i.packed_ice_bricks }, e, 'packed_ice_brick_stairs')
	R.shaped(n(i.packed_ice_brick_wall, 6), ['###', '###'], { '#': i.packed_ice_bricks }, e, 'packed_ice_brick_wall')
	R.shaped(i.fb_chiseled_packed_ice, ['#', '#'], { '#': i.packed_ice_brick_slab }, e, 'chiseled_packed_ice')

	var cuts = [[i.packed_ice_bricks, 1, 'packed_ice_bricks'], [i.packed_ice_brick_slab, 2, 'packed_ice_brick_slab'],
		[i.packed_ice_brick_stairs, 1, 'packed_ice_brick_stairs'], [i.packed_ice_brick_wall, 1, 'packed_ice_brick_wall'],
		[i.fb_chiseled_packed_ice, 1, 'chiseled_packed_ice']]
	cuts.forEach(c => {
		R.stonecutting(n(c[0], c[1]), i.packed_ice, e, c[2] + '_from_packed_ice')
		if (c[0] !== i.packed_ice_bricks) R.stonecutting(n(c[0], c[1]), i.packed_ice_bricks, e, c[2] + '_from_packed_ice_bricks')
	})
})
