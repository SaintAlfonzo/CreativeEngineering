// requires: creativecompat
// Creative Compat: block tags for the mod tweaks.

ServerEvents.tags('block', e => {
	var t = global.tags
	var b = global.blocks
	var i = global.item

	// Floral Planter (compat/FloralPlanter, flower_pots.md 3.2.9): soil like Supplementaries' planters
	if (global.has('supplementaries', 'floralench')) {
		t.add(e, ['minecraft:mineable/pickaxe', 'supplementaries:planters', 'supplementaries:prevents_offset_above'], i.floral_planter)
	}

	// Monster box (mob_block_tweaks.md 2.9): mined like obsidian; a contraption must not carry the vault off.
	t.mineable(e, 'pickaxe', 'diamond', b.monster_box, { exclusive: true })
	t.add(e, b.t_create_non_movable, b.monster_box)

	// Waystones and sharestones: a lesser pickaxe neither breaks nor loses them (compat/WaystoneBreaking.java)
	var colours = ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan',
		'purple', 'blue', 'brown', 'green', 'red', 'black']
	t.mineable(e, 'pickaxe', 'diamond', [i.waystone, i.mossy_waystone, i.sandy_waystone, i.sharestone]
		.concat(colours.map(c => i[c + '_sharestone'])))

	// Fans blow through a wet sponge (soapy air, compat/SoapyAir.java, dyeing #10), as Supplementaries' bellows do
	t.add(e, b.t_create_fan_transparent, i.wet_sponge)
	t.add(e, b.t_create_dd_industrial_fan_transparent, i.wet_sponge)

	// Rubidium blends the vanilla grass block's tint per vertex across neighbors (biome blend > 0) but colors
	// modded blocks flat per block, so Vinery's grass slab came out a shade off next to grass. This tag opts it in.
	t.add(e, b.t_blendable_blocks, i.grass_slab)

	// Campfire rain (campfire/CampfireRain.java, config [campfire]). Unlit Campfire burns campfires forever; rain puts
	// out the ones in rain_douses unless the block below is in rain_proof_fuel.
	// Soul campfires stay out of rain_douses; Tinted Campfires aren't CampfireBlocks, so never ticked.
	t.add(e, b.t_campfire_rain_douses, b.campfire)
	t.add(e, b.t_campfire_rain_proof_fuel, [b.coal_block, b.quark_charcoal_block, b.architects_palette_charcoal_block,
		// bale-like and packed fuels (1.4.0 ruling B68; tooltips.js names each); not rice or oat bales, not log piles
		i.hay_bale, i.straw_bale, i.thatch, i.bamboo_thatch, i.frond_thatch, i.beachgrass_thatch, i.coke, i.petcoke_block,
		i.biomass_pellet_block, i.dried_kelp_block, i.kelp_block, i.ochre_kelp_block, i.polar_kelp_block, i.thorny_kelp_block,
		i.tongue_kelp_block])

	// Dye and soap on placed blocks (Creative Compat's dyeing package, dyeing.md 3).
	// Neither changes Botania's flowers, mushrooms and petal blocks: Moonlight sees color sets, so one flower turned
	// into another. Colored water takes no dye; soap still gives the plain water cauldron.
	const botaniaColors = ['botania:*_mystical_flower', 'botania:*_double_flower', 'botania:*_shiny_flower',
		'botania:*_floating_flower', 'botania:*_mushroom', 'botania:*_buried_petals', 'botania:*_petal_block']
	t.addMatching(e, b.t_no_world_dye, botaniaColors.concat(['colored_water:*', b.water_cauldron,
		// dye on a canvas sign colors its text
		'farmersdelight:*canvas_sign', 'farmersdelight:*canvas_wall_sign']))
	t.addMatching(e, b.t_no_soap_wash, botaniaColors)
	// Blocks with a block entity change only when they are listed here: how each is removed, saved and loaded was read,
	// and its contents stay (dyeing/BlockSwap). Not listed: vibrant vaults and shipping containers (multiblocks that
	// spill), beds, bedrolls and hammocks, sharestones (dyed as items only; owner).
	t.addMatching(e, b.t_world_dye_keeps_data, ['minecraft:*shulker_box', 'minecraft:*_banner', 'minecraft:*campfire',
		'supplementaries:ceiling_banner_*', 'supplementaries:flag_*', 'supplementaries:sack', 'supplementaries:present',
		'supplementaries:present_*', 'supplementaries:trapped_present', 'supplementaries:trapped_present_*', 'suppsquared:sack_*',
		'well:*well', 'twigs:*silt_pot', 'botanypots:*botany_pot', 'tintedcampfires:*_campfire',
		'projectred_illumination:*_illumar_lamp', 'domesticationinnovation:pet_bed_*', 'creativecompat:large_pet_bed_*',
		'createframed:*_stained_framed_glass_door', 'create:framed_glass_door', 'create:*_toolbox', 'create:*_valve_handle',
		'create:placard', 'createdeco:*_placard', 'farmersdelight:*canvas_sign', 'farmersdelight:*canvas_wall_sign',
		'lightmanscurrency:vending_machine*', 'lightmanscurrency:freezer*', 'lightmanscurrency:card_display*'])

	// Immersive Portals mirrors (plan_portal_changes.md 4, IPMirrorGlassMixin): IP takes only GlassBlock, stained glass
	// and IronBarsBlock panes, so these glass blocks and panes are added. Frosty glass: sneak + flint and steel (plain use
	// melts the frost).
	t.add(e, b.t_mirror_glass, [i.tinted_glass, i.reinforced_tinted_glass,
		i.tinted_framed_glass, i.horizontal_tinted_framed_glass, i.vertical_tinted_framed_glass,
		i.createframed_tinted_framed_glass, i.createframed_horizontal_tinted_framed_glass,
		i.createframed_vertical_tinted_framed_glass, i.createframed_tinted_tiled_glass,
		i.quark_framed_glass, i.dirty_glass, i.frosty_glass, i.rainbow_glass]
		.concat(colours.map(c => i[c + '_framed_glass'])))
	// Framed Blocks' panes and bars extend IronBarsBlock, which Immersive Portals accepts; camouflage blocks are never mirrors
	t.add(e, b.t_not_mirror_glass, [i.framed_pane, i.framed_bars])
	t.add(e, b.t_mirror_glass_panes, [i.createframed_tinted_framed_glass_pane,
		i.createframed_horizontal_tinted_framed_glass_pane, i.createframed_vertical_tinted_framed_glass_pane,
		i.createframed_tinted_tiled_glass_pane, i.framed_glass_pane, i.dirty_glass_pane, i.frosty_glass_pane]
		.concat(colours.map(c => i[c + '_framed_glass_pane'])))

	// Filled by the jar itself, so a standalone install has them too (creative-compat-publish #27, owner ruling N3;
	// moved from the pack's server_scripts/tags/blocktags.js). Ids of absent mods add nothing.
	var item = i

	// Ore Excavation undo (excavation/VeinUndo.java, config [vein_undo]). An undo whose vein mine broke
	// any of these is refused; blocks with a block entity are refused in code (a restored chest rerolls its loot).
	t.add(e, b.t_vein_undo_denied, [b.t_ores, b.t_storage_blocks, item.ore_netherite, item.spawner])
	t.addMatching(e, b.t_vein_undo_denied, '*:budding_*')

	// minecraft:concrete isn't a vanilla tag in 1.19.2 — the 16 solid concretes (not powder)
	t.addMatching(e, 'forge:concrete', 'minecraft:*_concrete')
	t.addMatching(e, 'forge:bricks', [item.bricks, 'minecraft:brick_*'])
	t.addMatching(e, 'forge:stone_bricks', [item.stone_bricks, 'minecraft:stone_brick_*'])

	// Walking on blocks (dust particles, the BlockRunner tiers and their hooks): Creative Atmosphere'
	// tags/surface_tags.js (creative-split #1)
})
