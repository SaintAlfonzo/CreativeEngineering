// priority: -100
// Item merges, the pack's group (startup_scripts/_lib/item_merges.js, feature_writeup/item_merges.md 1.1): the
// purged item's functionality moves to its survivor. Runs late so the swap sees every recipe the other pack scripts
// added. Food merges are Creative Delight's group, run by its own server script
// (kubejs/data/creativedelight/kubejs/_core/item_merges.js); this file never swaps them.
//
//   recipes    every input and output naming a purged id now names the survivor; duplicates that leaves
//              behind are removed below
//   tags       survivors join the purged item's tags where a recipe or mob reads them (the purged id's own
//              tags are stripped by _lib/removed_item_tags.js)
//   loot       any table entry for a purged id drops the survivor (LootJS, same count)
//   inventory  a purged item that still reaches a player (mod code, old chests, old worlds) turns into the
//              survivor, same count

ServerEvents.recipes(e => {
	var i = global.item
	var R = global.NCH

	global.itemMergeRun.recipes(e, 'pack')

	// Rocky dirt. Decorative Blocks' goes into Twigs'; its 4 dirt -> 1 and 1 -> 4 dirt recipes go (the second would
	// turn Twigs' cheap rocky dirt into dirt). Dave's is renamed Pebble Dirt (namechanges.js) and the two remaining
	// recipes swap blocks: pebbles make Pebble Dirt, cobblestone makes Rocky Dirt. Coarse dirt in place of dirt
	// doubles the output.
	R.remove({ id: 'decorative_blocks:rocky_dirt' }, e)
	R.remove({ id: 'decorative_blocks:dirt_from_rocky_dirt' }, e)
	R.remove({ id: 'davebuildingmod:rec_rocky_dirt' }, e)
	R.remove({ id: 'twigs:rocky_dirt' }, e)
	R.shaped(Item.of(i.rocky_dirt, 4), ['DP', 'PD'], { D: i.dirt, P: i.twigs_pebble }, e, 'pebble_dirt')
	R.shaped(Item.of(i.rocky_dirt, 8), ['DP', 'PD'], { D: i.coarse_dirt, P: i.twigs_pebble }, e, 'pebble_dirt_from_coarse_dirt')
	R.shapeless(Item.of(i.twigs_rocky_dirt, 4), [i.dirt, i.dirt, i.cobblestone, i.cobblestone], e, 'rocky_dirt')
	R.shapeless(Item.of(i.twigs_rocky_dirt, 8), [i.coarse_dirt, i.coarse_dirt, i.cobblestone, i.cobblestone], e, 'rocky_dirt_from_coarse_dirt')

	// Permafrost. Immersive Weathering's is the only one in the world (Creative Common QuarkPermafrostStyleMixin);
	// Quark's is Froststone and gets IW's craft with stone for dirt. Its bricks, slabs, stairs and walls keep Quark's.
	R.shapeless(Item.of(i.froststone, 2), [i.packed_ice, i.packed_ice, i.stone, i.stone], e, 'froststone')

	// Cozy's Cat Bed (plan_pet_overhaul.md PET-51): its 32 color recipes would all make the white pet bed
	;['colored_cat_bed', 'recolor_cat_bed'].forEach(type => R.remove({ type: 'cozys-improved-cats:' + type }, e))

	// Hoglin hide (Cold Sweat's -> Nether's Delight's, plan_cold_sweat.md 2.14). Both ways to leather stay (CS-46):
	// Cold Sweat's 1 hide -> 2 leather craft (its ingredient swapped to Nether's Delight's hide by the
	// merge) beside Nether's Delight's knife cut (1 hide -> 4 leather).
})

// Cold Sweat merges: the survivors join the tags Cold Sweat's recipes, armor repair and Sewing Table read. Cold Sweat's
// goat fur is in #forge:furs/goat already (its own tag); Wardrobe's recipes name its fur directly (recipe swap above).
ServerEvents.tags('item', e => {
	var i = global.item
	global.tags.add(e, i.t_leather_hoglin, i.nethersdelight_hoglin_hide)
})

LootJS.modifiers(event => global.itemMergeRun.loot(event, 'pack'))

PlayerEvents.inventoryChanged(e => global.itemMergeRun.inventory(e, 'pack'))
