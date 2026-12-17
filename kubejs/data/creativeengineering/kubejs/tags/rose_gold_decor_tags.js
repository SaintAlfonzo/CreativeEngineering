// requires: creativeengineering
// SPDX-License-Identifier: GPL-3.0-only
// Rose gold building blocks (metal-and-materials #4): the block tags Create Deco's gold set has (dump of 2026-12-17), so they
// mine, connect, climb and let air through the same way. Conductive tags: conductive_tags.js; walking speed:
// creativeatmosphere tags/surface_tags.js; recipes: metal/rose_gold_decor.js.
ServerEvents.tags('block', e => {
	var t = global.tags
	var i = global.item
	if (!Item.exists(i.rose_gold_bars)) return // an Engineering jar older than the set

	var all = [i.rose_gold_sheet_metal, i.rose_gold_sheet_slab, i.rose_gold_sheet_slab_vert, i.rose_gold_sheet_stairs, i.rose_gold_bars,
		i.rose_gold_mesh_fence, i.rose_gold_hull, i.rose_gold_catwalk, i.rose_gold_catwalk_stairs, i.rose_gold_ladder, i.rose_gold_support]
	t.mineable(e, 'pickaxe', null, all)
	t.add(e, 'immersiveengineering:mineable/drill', all)
	t.add(e, 'minecraft:slabs', [i.rose_gold_sheet_slab])
	t.add(e, 'minecraft:stairs', [i.rose_gold_sheet_stairs])
	t.add(e, 'displaydelight:support_exceptions', [i.rose_gold_sheet_stairs])
	t.add(e, ['minecraft:walls', 'supplementaries:walls'], [i.rose_gold_bars])
	t.add(e, 'cold_sweat:connects_smokestack', [i.rose_gold_bars])
	t.add(e, ['minecraft:fences', 'supplementaries:posts', 'railways:semaphore_poles', 'another_furniture:can_use_shutters_through'],
		[i.rose_gold_mesh_fence])
	t.add(e, ['minecraft:climbable', 'minecraft:fall_damage_resetting', 'create:copycat_deny'], [i.rose_gold_ladder])
	t.add(e, ['create:fan_transparent', 'create_dd:industrial_fan_transparent'],
		[i.rose_gold_bars, i.rose_gold_catwalk, i.rose_gold_catwalk_stairs, i.rose_gold_mesh_fence])
})
