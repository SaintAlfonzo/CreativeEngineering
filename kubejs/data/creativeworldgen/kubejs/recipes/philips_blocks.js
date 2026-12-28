// requires: philipsruins
// SPDX-License-Identifier: GPL-3.0-only
// Philips Ruins blocks that duplicate other mods' (structure-contents #3): no recipe makes them any more. They are hidden
// (startup_scripts/removed/removed_items.js), templates place the other mods' blocks (misc_block_swaps.json byBlock) and
// loot gives bones (creativeloot 07_rules.js). Placed blocks stay and still drop themselves (D104).

ServerEvents.recipes(e => {
	const R = global.NCH.forPack('creativeworldgen')
	var i = global.item

	;[
		i.philips_sand_stone_brick, i.philips_sandstone_tiles, i.philips_red_sand_stone_brick, i.philips_red_sand_stone_tiles,
		i.philips_soul_sand_bricks, i.philips_dark_brick, i.philips_mossy_dark_brick, i.philips_sculk_bone_block,
		i.philips_sculk_bone_bricks, i.philips_sculk_bone_bricks_slab, i.philips_sculk_bone_bricks_stairs,
		i.philips_infested_sculk_bone_bricks,
	].forEach(id => R.remove({ output: id }, e))
})
