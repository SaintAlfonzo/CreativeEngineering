// requires: creativeelements
// SPDX-License-Identifier: GPL-3.0-only
// Creative Elements: snow tags (plan_cold_sweat.md section 6). Tag ids keep the creativecompat namespace.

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
// layers; the rest follow Creative Calendar's season types ([snow] in creativeelements-common.toml).
ServerEvents.tags('worldgen/biome', e => {
	var b = global.blocks
	global.tags.add(e, b.t_snow_height_frozen, [b.biome_frozen_peaks, b.biome_jagged_peaks, b.biome_snowy_slopes,
		b.biome_ice_spikes, b.biome_tl_frozen_cliffs, b.biome_tl_glacial_chasm, b.biome_tl_emerald_peaks,
		b.biome_tl_scarlet_mountains, b.biome_tl_rocky_mountains, b.biome_tl_ice_marsh])
})
