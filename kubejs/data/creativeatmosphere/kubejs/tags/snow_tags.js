// requires: creativeatmosphere
// SPDX-License-Identifier: GPL-3.0-only
// Creative Atmosphere: snow tags (plan_cold_sweat.md section 6). Tag ids keep the creativecompat namespace.

ServerEvents.tags('block', e => {
	var t = global.tags
	var b = global.blocks

	// Snow on ice (mod-integration #61, SNOW-D3): snow layers rest on ice and packed ice (and the SecurityCraft copies),
	// placed by hand and from natural snowfall. Vanilla and Snow! Real Magic both read this tag. The barrier stays.
	t.remove(e, b.t_snow_layer_cannot_survive_on, [b.ice, b.packed_ice, b.sc_reinforced_ice, b.sc_reinforced_packed_ice])

	// No drip sides on snow under a snow layer (mod-integration #60, SNOW-D2): snow blocks and powder snow, plus any
	// snow-like block added to the tag later.
	t.add(e, b.t_no_snow_drip, b.t_snow)

	// Snow block stays solid with a 1 layer (2 px) visual sink under feet (blockrunner #31, SN-14).
	t.add(e, b.t_sinking, b.snow_block)
})

// Natural snow height (mod-integration #63, plan_cold_sweat.md 6.2): the extreme ice and snow biomes build up to 12-18
// layers; the rest follow Creative Atmosphere's season types ([snow] in creativeatmosphere-common.toml).
ServerEvents.tags('worldgen/biome', e => {
	var b = global.blocks
	global.tags.add(e, b.t_snow_height_frozen, [b.biome_frozen_peaks, b.biome_jagged_peaks, b.biome_snowy_slopes,
		b.biome_ice_spikes, b.biome_tl_frozen_cliffs, b.biome_tl_glacial_chasm, b.biome_tl_emerald_peaks,
		b.biome_tl_scarlet_mountains, b.biome_tl_rocky_mountains])
	// Terralith ice marsh is cold season type with the cold group's natural height, 3 to 6 layers (CS-119, temperature #63)
})

// Warm clothing audit (blockrunner #30, SN-10, SN-16, SN-H16; list in plan_cold_sweat_decisions.md CS-43): fur, wool,
// leather and cloth wear joins the vanilla freeze immune tag (leather armor, Wardrobe's snowy and taiga sets,
// Pneumaticcraft's armor and Botania's ice pendant are in it already). Worn, it stops powder snow freezing; as boots
// it stands on deep snow. Sun hats, straw, wood and decorative caps stay out.
ServerEvents.tags('item', e => {
	var i = global.item
	global.tags.add(e, i.t_freeze_immune_wearables, [
		i.froststalker_helmet, i.moose_headgear, i.frontier_cap,
		i.fox_hat_helmet, i.snow_fox_hat_helmet, i.wool_vest_chestplate, i.leather_top_hat_helmet,
		// Vinemaker apron counts as leather; Canned Goods' beanie and Create Goggles' goggle helmets, leather goggles and
		// leather backtank are out (CS-43, row temperature #64)
		i.vinemaker_apron,
		i.ia_robe_helmet, i.ia_robe_chestplate, i.ia_robe_leggings, i.ia_robe_boots,
		// Cold Sweat's goat fur set (its own data tags it too; kept here so the warm list is in one place). Its hoglin
		// set is heat wear and its chameleon set adapts, so neither is warm clothing.
		i.cs_goat_fur_helmet, i.cs_goat_fur_chestplate, i.cs_goat_fur_leggings, i.cs_goat_fur_boots,
	])
	// Cold Sweat's tag also lists the raw leather and goat fur items, which are not worn; out, so they get no "Warm
	// clothing" line (clothing_tooltips.js)
	global.tags.remove(e, i.t_freeze_immune_wearables, [i.leather, i.cs_goat_fur, i.mysterious_beanie_helmet,
		i.goggle_leather_helmet, i.leather_backtank, i.goggle_iron_helmet, i.goggle_chainmail_helmet, i.goggle_golden_helmet,
		i.goggle_diamond_helmet, i.goggle_netherite_helmet, i.goggle_turtle_helmet])
})

// Cold-adapted mobs (blockrunner #30, SN-11, SN-19; CS-43): no freezing, and they stand on deep snow and may spawn on
// it (SnowPileSpawns). Polar bears, strays, snow golems, wolves and Alex's Mobs' cold animals are in the tag already.
// Cold Sweat adds no cold mob (its chameleon lives in jungles; goats are listed here).
ServerEvents.tags('entity_type', e => {
	var en = global.entity
	global.tags.add(e, en.t_freeze_immune_entity_types, [en.goat, en.llama, en.trader_llama, en.sheep, en.fox,
		en.grizzly_bear, en.seal, en.orca, en.cachalot_whale])
})
