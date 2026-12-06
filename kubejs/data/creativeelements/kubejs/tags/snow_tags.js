// requires: creativeelements
// SPDX-License-Identifier: GPL-3.0-only
// Creative Elements: snow tags (plan_cold_sweat.md section 6). Tag ids keep the creativecompat namespace.

ServerEvents.tags('block', e => {
	var t = global.tags
	var b = global.blocks

	// Snow on ice (mod-integration #61, SNOW-D3): snow layers rest on ice and packed ice (and the SecurityCraft copies),
	// placed by hand and from natural snowfall. Vanilla and Snow! Real Magic both read this tag. The barrier stays.
	t.remove(e, b.t_snow_layer_cannot_survive_on, [b.ice, b.packed_ice, b.sc_reinforced_ice, b.sc_reinforced_packed_ice])
})
