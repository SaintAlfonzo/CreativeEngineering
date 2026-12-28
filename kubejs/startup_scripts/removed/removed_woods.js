// priority: 80
// ============================================================
// Removed woods: a wood set merged into oak
// ============================================================
// Each set lists purged id -> oak twin, for every block, item and other mod's variant of that wood. Runs after
// item_merges.js and joins its pack group, so the merge does the rest (recipe inputs, loot, inventories; hidden in JEI,
// tags stripped). server_scripts/wood/removed_woods.js removes every recipe that makes a purged item first, so the
// merge can't turn them into duplicate oak recipes. Design and tests: feature_writeup/recipes_wood.md 2.6.
// Woods that never register (Create: Dreams & Desires' four, other mods' river signs, shelf, bark and board) are cut in
// Creative Common instead (compat/BlockCuts, creativecommon/mod_block_cuts.csv) and have no entry here.

var i = global.item;

global.removedWoods = {
	// Upgrade Aquatic's river wood (recipes/wood #3). Its tree is the Mulberry tree now: oak trunk, mulberry leaves
	// and vines (kubejs/data/upgrade_aquatic/worldgen/configured_feature/river_tree.json, Creative Common
	// MulberrySapling). Leaves, sapling, leaf pile, carpet and hedge stay.
	river: [
		[i.large_river_boat,                  i.large_oak_boat],
		[i.river_beehive,                     i.beehive],
		[i.river_boards,                      i.oak_boards],
		[i.river_boat,                        i.oak_boat],
		[i.river_bookshelf,                   i.bookshelf],
		[i.river_button,                      i.button_oak],
		[i.river_chest,                       i.chest],
		[i.river_chest_boat,                  i.oak_chest_boat],
		[i.river_door,                        i.door_oak],
		[i.river_fence,                       i.fence_oak],
		[i.river_fence_gate,                  i.fencegate_oak],
		[i.river_furnace_boat,                i.oak_furnace_boat],
		[i.river_ladder,                      i.ladder_oak],
		[i.river_log,                         i.log_oak],
		[i.river_planks,                      i.planks_oak],
		[i.river_post,                        i.oak_post],
		[i.river_pressure_plate,              i.pressureplate_oak],
		[i.river_sign,                        i.sign_oak],
		[i.river_slab,                        i.slab_oak],
		[i.river_stairs,                      i.stairs_oak],
		[i.river_trapdoor,                    i.trapdoor_oak],
		[i.river_trapped_chest,               i.trapped_chest],
		[i.river_vertical_slab,               i.vslab_oak],
		[i.river_wood,                        i.wood_oak],
		[i.stripped_river_log,                i.log_oak_stripped],
		[i.stripped_river_post,               i.stripped_oak_post],
		[i.stripped_river_wood,               i.wood_oak_stripped],
		[i.vertical_river_planks,             i.vplanks_oak],
		[i.river_cabinet,                     i.oak_cabinet],
		[i.short_river_door,                  i.short_oak_door],
		[i.tall_river_door,                   i.tall_oak_door],
	],
};

Object.keys(global.removedWoods).forEach(wood => global.addItemMerges('pack', global.removedWoods[wood]));

console.log(`[removedWoods] ${Object.keys(global.removedWoods).length} woods merged into oak`)
