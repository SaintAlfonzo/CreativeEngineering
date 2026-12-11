// priority: 80
// ============================================================
// Removed woods: a wood set merged into oak
// ============================================================
// Each set lists purged id -> oak twin, for every block, item and other mod's variant of that wood. Runs after
// item_merges.js and joins its pack group, so the merge does the rest (recipe inputs, loot, inventories; hidden in JEI,
// tags stripped). server_scripts/wood/removed_woods.js removes every recipe that makes a purged item first, so the
// merge can't turn them into duplicate oak recipes. Design and tests: feature_writeup/recipes_wood.md 2.6.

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
		[i.river_board,                       i.oak_board],
		[i.river_counter,                     i.oak_counter],
		[i.river_cupboard,                    i.oak_cupboard],
		[i.everycomp_river_drawer,            i.handcrafted_oak_drawer],
		[i.everycomp_river_shelf,             i.handcrafted_oak_shelf],
		[i.upgrade_aquatic_river_bark,        i.bark_oak],
		[i.hanging_sign_river,                i.hanging_sign_oak],
		[i.sign_post_river,                   i.sign_post_oak],
		[i.item_shelf_river,                  i.item_shelf],
	],
	// Create: Dreams & Desires rubber wood: no tree, sapling or recipe makes its logs, so the set is merged into oak (its bark too)
	rubber: [
		[i.cdd_rubber_button,                     i.button_oak],
		[i.cdd_rubber_door,                       i.door_oak],
		[i.cdd_rubber_fence,                      i.fence_oak],
		[i.cdd_rubber_fence_gate,                 i.fencegate_oak],
		[i.cdd_rubber_log,                        i.log_oak],
		[i.cdd_rubber_planks,                     i.planks_oak],
		[i.cdd_rubber_pressure_plate,             i.pressureplate_oak],
		[i.cdd_rubber_slab,                       i.slab_oak],
		[i.cdd_rubber_stairs,                     i.stairs_oak],
		[i.cdd_rubber_trapdoor,                   i.trapdoor_oak],
		[i.cdd_rubber_wood,                       i.wood_oak],
		[i.cdd_stripped_rubber_log,               i.log_oak_stripped],
		[i.cdd_stripped_rubber_wood,              i.wood_oak_stripped],
		[i.rubber_board,                          i.oak_board],
		[i.rubber_counter,                        i.oak_counter],
		[i.rubber_cupboard,                       i.oak_cupboard],
		[i.everycomp_rubber_drawer,               i.handcrafted_oak_drawer],
		[i.everycomp_rubber_shelf,                i.handcrafted_oak_shelf],
		[i.hanging_sign_rubber,                   i.hanging_sign_oak],
		[i.sign_post_rubber,                      i.sign_post_oak],
		[i.item_shelf_rubber,                     i.item_shelf],
		[i.create_dd_rubber_bark,                 i.bark_oak],
	],
	// Create: Dreams & Desires spirit wood: no tree, sapling or recipe makes its logs, so the set is merged into oak (its bark too)
	spirit: [
		[i.cdd_spirit_button,                     i.button_oak],
		[i.cdd_spirit_door,                       i.door_oak],
		[i.cdd_spirit_fence,                      i.fence_oak],
		[i.cdd_spirit_fence_gate,                 i.fencegate_oak],
		[i.cdd_spirit_log,                        i.log_oak],
		[i.cdd_spirit_planks,                     i.planks_oak],
		[i.cdd_spirit_pressure_plate,             i.pressureplate_oak],
		[i.cdd_spirit_slab,                       i.slab_oak],
		[i.cdd_spirit_stairs,                     i.stairs_oak],
		[i.cdd_spirit_trapdoor,                   i.trapdoor_oak],
		[i.cdd_spirit_wood,                       i.wood_oak],
		[i.cdd_stripped_spirit_log,               i.log_oak_stripped],
		[i.cdd_stripped_spirit_wood,              i.wood_oak_stripped],
		[i.spirit_board,                          i.oak_board],
		[i.spirit_counter,                        i.oak_counter],
		[i.spirit_cupboard,                       i.oak_cupboard],
		[i.everycomp_spirit_drawer,               i.handcrafted_oak_drawer],
		[i.everycomp_spirit_shelf,                i.handcrafted_oak_shelf],
		[i.hanging_sign_spirit,                   i.hanging_sign_oak],
		[i.sign_post_spirit,                      i.sign_post_oak],
		[i.item_shelf_spirit,                     i.item_shelf],
		[i.create_dd_spirit_bark,                 i.bark_oak],
	],
};

Object.keys(global.removedWoods).forEach(wood => global.addItemMerges('pack', global.removedWoods[wood]));

console.log(`[removedWoods] ${Object.keys(global.removedWoods).length} woods merged into oak`)

// Railways tracks of the purged D&D woods: no oak twin, so they are only hidden (their recipes are removed server side)
global.removedWoodTracks = ['track_create_dd_rubber', 'track_create_dd_rubber_narrow', 'track_create_dd_rubber_wide', 'track_incomplete_create_dd_rubber', 'track_incomplete_create_dd_rubber_narrow', 'track_incomplete_create_dd_rubber_wide', 'track_create_dd_spirit', 'track_create_dd_spirit_narrow', 'track_create_dd_spirit_wide', 'track_incomplete_create_dd_spirit', 'track_incomplete_create_dd_spirit_narrow', 'track_incomplete_create_dd_spirit_wide']
global.removedWoodTracks.forEach(k => global.removedItems.push(i[k]))
