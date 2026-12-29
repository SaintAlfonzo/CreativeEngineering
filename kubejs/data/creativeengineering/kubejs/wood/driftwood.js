// requires: creativeengineering
// Creative Engineering: the driftwood set (1.4.0 ruling B78). The log keeps Upgrade Aquatic's own planks recipe, every
// member of the set is craftable, and washing (Create encased fan over water) turns any other wood's item into the
// driftwood item of the same form.

// One row per form of the set: [form, dict key of the driftwood item, what washes into it]. '%' stands for a wood name and
// '@' for the mods that register the vanilla shapes of a wood; a row without a wood of its own (chest, ladder) lists the
// oak item too. Left out on purpose, because washing drops item data: storage drawers (contents), beehives (bees) and
// Lightman's Currency traders. Same-named furniture of mods without a driftwood version (Redeco, Storage Delight) stays.
// 'river' is no wood here: that set becomes oak.
var DRIFTWOOD_WOODS = 'oak|spruce|birch|jungle|acacia|dark_oak|mangrove|crimson|warped|twisted|ancient|azalea|blossom|bamboo'
	+ '|livingwood|dreamwood|shimmerwood|cherry|apple|rubberwood'
var DRIFTWOOD_BASE = 'minecraft|quark|vinery|architects_palette|create_dd|botania|myrtrees'
var driftwoodForms = (i) => [
	// blocks of the wood itself
	['log', i.log_driftwood, ['@:%_(log|stem)']],
	['wood', i.wood_driftwood, ['@:%_(wood|hyphae)', 'botania:(livingwood|dreamwood)']],
	['stripped_log', i.log_driftwood_stripped, ['@:stripped_%_(log|stem)']],
	['stripped_wood', i.wood_driftwood_stripped, ['@:stripped_%_(wood|hyphae)', 'botania:stripped_(livingwood|dreamwood)']],
	['bark', i.upgrade_aquatic_driftwood_bark, ['immersive_weathering:([a-z_]+/)?%_(bark|scales)']],
	['hollow_log', i.log_driftwood_hollow, ['quark:hollow_%_(log|stem)', 'everycomp:q/[a-z_]+/hollow_%_(log|stem)']],
	['planks', i.planks_driftwood, ['@:%_planks']],
	['vertical_planks', i.vplanks_driftwood, ['quark:vertical_%_planks', 'everycomp:q/[a-z_]+/vertical_%_planks']],
	['slab', i.slab_driftwood, ['@:%(_planks)?_slab']],
	['vertical_slab', i.vslab_driftwood, ['@:%(_planks)?_vertical_slab']],
	['stairs', i.stairs_driftwood, ['@:%(_planks)?_stairs']],
	['fence', i.fence_driftwood, ['@:%_fence']],
	['fence_gate', i.fencegate_driftwood, ['@:%_fence_gate']],
	['door', i.door_driftwood, ['@:%_door']],
	['trapdoor', i.trapdoor_driftwood, ['@:%_trapdoor']],
	['button', i.button_driftwood, ['@:%_button']],
	['pressure_plate', i.pressureplate_driftwood, ['@:%_pressure_plate']],
	['sign', i.sign_driftwood, ['@:%_sign']],
	['post', i.driftwood_post, ['quark:%_post', 'everycomp:q/[a-z_]+/%_post']],
	['stripped_post', i.stripped_driftwood_post, ['quark:stripped_%_post', 'everycomp:q/[a-z_]+/stripped_%_post']],
	['chest', i.driftwood_chest, ['minecraft:chest', 'quark:%_chest', 'everycomp:q/[a-z_]+/%_chest']],
	['trapped_chest', i.driftwood_trapped_chest, ['minecraft:trapped_chest', 'quark:%_trapped_chest', 'everycomp:q/[a-z_]+/%_trapped_chest']],
	['bookshelf', i.driftwood_bookshelf, ['minecraft:bookshelf', '(quark|creativedelight):%_bookshelf', 'everycomp:q/[a-z_]+/%_bookshelf']],
	['ladder', i.ladder_driftwood, ['minecraft:ladder', '(quark|creativedelight):%_ladder', 'everycomp:q/[a-z_]+/%_ladder']],
	// boats
	['boat', i.driftwood_boat, ['@:%_boat']],
	['chest_boat', i.driftwood_chest_boat, ['@:%_chest_boat']],
	['furnace_boat', i.driftwood_furnace_boat, ['(boatload|@):%_furnace_boat']],
	['large_boat', i.large_driftwood_boat, ['(boatload|@):large_%_boat']],
	// Architect's Palette
	['boards', i.everycomp_driftwood_boards, ['architects_palette:%_boards', 'everycomp:ap/[a-z_]+/%_boards']],
	['board_slab', i.driftwood_board_slab, ['architects_palette:%_board_slab', 'everycomp:ap/[a-z_]+/%_board_slab']],
	['board_stairs', i.driftwood_board_stairs, ['architects_palette:%_board_stairs', 'everycomp:ap/[a-z_]+/%_board_stairs']],
	['board_wall', i.driftwood_board_wall, ['architects_palette:%_board_wall', 'everycomp:ap/[a-z_]+/%_board_wall']],
	['railing', i.railing_driftwood, ['architects_palette:%_railing', 'everycomp:ap/[a-z_]+/%_railing']],
	// Decorative Blocks
	['beam', i.driftwood_beam, ['(decorative_blocks|vinery):%_beam', 'everycomp:db/[a-z_]+/%_beam']],
	['palisade', i.driftwood_palisade, ['decorative_blocks:%_palisade', 'everycomp:db/[a-z_]+/%_palisade']],
	['seat', i.driftwood_seat, ['decorative_blocks:%_seat', 'everycomp:db/[a-z_]+/%_seat']],
	['support', i.driftwood_support, ['decorative_blocks:%_support', 'everycomp:db/[a-z_]+/%_support']],
	// Create, Beautify, Twigs, Storage Drawers (the trim only), Dramatic Doors, Supplementaries
	['window', i.driftwood_window, ['create:%_window', 'everycomp:c/[a-z_]+/%_window']],
	['window_pane', i.driftwood_window_pane, ['create:%_window_pane', 'everycomp:c/[a-z_]+/%_window_pane']],
	['blinds', i.driftwood_blinds, ['beautify:%_blinds', 'everycomp:bd/[a-z_]+/%_blinds']],
	['picture_frame', i.driftwood_picture_frame, ['beautify:%_picture_frame', 'everycomp:bd/[a-z_]+/%_picture_frame']],
	['trellis', i.driftwood_trellis, ['beautify:%_trellis', 'everycomp:bd/[a-z_]+/%_trellis']],
	['twigs_table', i.tw_upgrade_aquatic_driftwood_table, ['twigs:%_table', 'everycomp:tw/[a-z_]+/%_table']],
	['drawer_trim', i.driftwood_trim, ['storagedrawers:%_trim', 'everycomp:sd/[a-z_]+/%_trim']],
	['short_door', i.short_driftwood_door, ['dramaticdoors:short_%_door', 'everycomp:dd/[a-z_]+/short_%_door']],
	['tall_door', i.tall_driftwood_door, ['dramaticdoors:tall_%_door', 'everycomp:dd/[a-z_]+/tall_%_door']],
	['hanging_sign', i.hanging_sign_driftwood, ['supplementaries:([a-z_]+/)?hanging_sign_%']],
	['sign_post', i.sign_post_driftwood, ['supplementaries:([a-z_]+/)?sign_post_%']],
	['item_shelf', i.item_shelf_driftwood, ['supplementaries:item_shelf', 'suppsquared:([a-z_]+/)?item_shelf_%']],
	// kitchen
	['cabinet', i.driftwood_cabinet, ['(farmersdelight|abnormals_delight|vinery):%_cabinet', 'everycomp:(fd|abnormals_delight)/[a-z_]+/%_cabinet']],
	['spice_rack', i.driftwood_spice_rack, ['creativedelight:%_spice_rack']],
	['tool_rack', i.driftwood_tool_rack, ['creativedelight:%_tool_rack']],
	['fruit_basket', i.driftwood_fruit_basket, ['creativedelight:%_fruit_basket']],
	['cutting_board', i.driftwood_cutting_board, ['farmersdelight:(%_)?cutting_board']],
	['tray', i.bbq_driftwood_tray, ['barbequesdelight:(%_)?tray']],
	['basin', i.bbq_driftwood_basin, ['barbequesdelight:(%_)?basin']],
	['composter', i.composter_driftwood, ['minecraft:composter', 'creativedelight:%_composter']],
	// Another Furniture
].concat(
	['bench', 'chair', 'drawer', 'planter_box', 'shelf', 'shutter', 'table'].map(f =>
		['another_' + f, i['driftwood_' + f], ['another_furniture:%_' + f, 'everycomp:af/[a-z_]+/%_' + f]]),
	// Handcrafted
	['board', 'corner_trim', 'couch', 'counter', 'cupboard', 'desk', 'dining_bench', 'fancy_bed', 'nightstand', 'pillar_trim',
		'side_table'].map(f => ['handcrafted_' + f, i['driftwood_' + f], ['handcrafted:%_' + f, 'everycomp:hc/[a-z_]+/%_' + f]]),
	['bench', 'chair', 'drawer', 'shelf', 'table'].map(f =>
		['handcrafted_' + f, i['everycomp_driftwood_' + f], ['handcrafted:%_' + f, 'everycomp:hc/[a-z_]+/%_' + f]])
)

ServerEvents.tags('item', e => {
	driftwoodForms(global.item).forEach(row => {
		global.tags.addMatching(e, 'creativeengineering:washes_to_driftwood/' + row[0], row[2].map(p =>
			'/^' + p.replace('@', '(' + DRIFTWOOD_BASE + ')').replace('%', '(' + DRIFTWOOD_WOODS + ')') + '$/'))
	})
})

ServerEvents.recipes(e => {
	const R = global.NCH.forPack('creativeengineering')
	var i = global.item

	// ── Washing: one recipe per form ──
	driftwoodForms(i).forEach(row => {
		if (!row[1]) { console.warn('driftwood: no item_dict key for the form ' + row[0]); return }
		R.createSplashing(row[1], '#creativeengineering:washes_to_driftwood/' + row[0], e, 'driftwood_' + row[0])
	})

	// ── Members without a recipe ──
	// Handcrafted boards come from a Create saw only (its own recipes cover the vanilla woods); the cupboard is made of them
	R.createSaw(Item.of(i.driftwood_board, 4).withChance(0.1), i.planks_driftwood, e, 'driftwood_board')
	R.shaped(Item.of(i.driftwood_cupboard, 2), ['BBB', 'PCP', 'BBB'], { B: i.driftwood_board, P: i.planks_driftwood, C: i.chest }, e, 'driftwood_cupboard')
	// boards, not planks: Upgrade Aquatic's planks pattern is the vanilla beehive's
	R.shaped(i.driftwood_beehive, ['BBB', 'HHH', 'BBB'], { B: i.everycomp_driftwood_boards, H: i.honeycomb }, e, 'driftwood_beehive')
	// twins of one block from two mods, only one of them craftable: 1 to 1, both ways
	;[
		[i.driftwood_boards, i.everycomp_driftwood_boards, 'boards'],
		[i.driftwood_post, i.everycomp_driftwood_post, 'post'],
		[i.stripped_driftwood_post, i.everycomp_stripped_driftwood_post, 'stripped_post'],
	].forEach(p => {
		R.shapeless(p[0], [p[1]], e, 'driftwood_' + p[2] + '_from_twin')
		R.shapeless(p[1], [p[0]], e, 'driftwood_' + p[2] + '_to_twin')
	})
})
