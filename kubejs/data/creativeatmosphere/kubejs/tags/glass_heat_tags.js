// requires: creativeatmosphere
// SPDX-License-Identifier: GPL-3.0-only
// Creative Atmosphere: glass near heat (glass/GlassHeat.java, plan_cold_sweat.md 3.9 CSD-1; rows temperature #34, #35).
// Glass is #forge:glass and #forge:glass_panes; lava within 2 blocks shatters it, a glass soot source on one of its
// faces turns it into dirty glass. Heat-proof glass is exempt from both: tinted glass (there is no tinted shard or
// dirty tinted glass) and heat-treated glass.

ServerEvents.tags('block', e => {
	var i = global.item
	var b = global.blocks
	var t = global.tags

	// Fire (soul fire and modded fires included) and magma; lava is read from the fluid, not a tag
	t.add(e, b.t_glass_soot_sources, [b.t_fire, b.magma_block])

	// Heat-treated glass counts as glass (shard rules, glass checks of other mods) but never melts
	t.add(e, b.t_glass, i.heat_treated_glass)
	t.add(e, b.t_heat_proof_glass, [i.heat_treated_glass, b.t_glass_tinted, b.t_glass_panes_tinted, i.tinted_glass])
	// Tinted glass of other mods that is not in the forge tinted tags (ids of absent mods add nothing)
	t.add(e, b.t_heat_proof_glass, [i.reinforced_tinted_glass,
		i.tinted_framed_glass, i.horizontal_tinted_framed_glass, i.vertical_tinted_framed_glass,
		i.createframed_tinted_framed_glass, i.createframed_horizontal_tinted_framed_glass,
		i.createframed_vertical_tinted_framed_glass, i.createframed_tinted_tiled_glass,
		i.createframed_tinted_framed_glass_pane, i.createframed_horizontal_tinted_framed_glass_pane,
		i.createframed_vertical_tinted_framed_glass_pane, i.createframed_tinted_tiled_glass_pane])
})
