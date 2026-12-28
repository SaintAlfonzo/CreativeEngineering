// priority: 90
// ============================================================
// Item merges: the pack's general group
// ============================================================
// Purged id -> surviving id, through Creative Common's global.addItemMerges (its item_merges.js has the mechanism and
// the group rules; design and tests: feature_writeup/item_merges.md). Server half: server_scripts/other/item_merges.js.

var i = global.item

global.addItemMerges('pack', [
	// Decorative Blocks' rocky dirt goes, Twigs' stays (Dave's is a separate block, renamed Pebble Dirt)
	[i.decorative_blocks_rocky_dirt, i.twigs_rocky_dirt],
	// Twigs' azalea flowers -> Immersive Weathering's; the placed block stays Twigs' (Creative Compat
	// IwAzaleaFlowersPlaceMixin places it from Immersive Weathering's item; item_merges.md 2.21)
	[i.azalea_flowers, i.immersive_weathering_azalea_flowers],
	// Little Logistics' wireless components -> Create's Redstone Link (their own recipes are removed in Creative
	// Engineering's transport.js)
	[i.ll_receiver_component, i.redstone_link],
	[i.ll_transmitter_component, i.redstone_link],
	// Cold Sweat (plan_cold_sweat.md 2.14): Wardrobe's goat fur -> Cold Sweat's (its shearing, armor and Sewing Table
	// use it); Cold Sweat's hoglin hide -> Nether's Delight's (Nether's Delight's hoglin table drops it)
	[i.wardrobe_goat_fur, i.cs_goat_fur],
	[i.cs_hoglin_hide, i.nethersdelight_hoglin_hide],
	// Frostbitten Backport's 26.4 icicle -> Immersive Weathering's (FB-5, temperature #31): one icicle item places
	// either type (Creative Compat IwIciclePlaceMixin); the 26.4 icicle block stays and drops the survivor
	[i.fb_icicle, i.icicle],
	// Cozy's Cat Bed -> Domestication Innovation's pet bed, which is the cat home too (plan_pet_overhaul.md PET-51;
	// Creative Compat cats/CatHomes). Cat Beds already placed stay homes until broken
	[i.cat_bed, i.pet_bed_white],
	// Design n' Decor's cardboard sheet -> Dustrial Decor's cardboard, the one cardboard item (merges/materials #1,
	// item_merges.md 5.5); the sheet's own craft is removed in misc_mods.js
	[i.cardboard_sheet, i.cardboard],
])

console.log(`[itemMerges] ${global.itemMergeGroups.pack.length} pack merges registered`)
