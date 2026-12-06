// requires: creativeelements
// SPDX-License-Identifier: GPL-3.0-only
// Creative Elements: the "Warm clothing" tooltip line and JEI page (plan_cold_sweat.md 6.2, ruling SN-H16, row
// blockrunner #30) for every item in #minecraft:freeze_immune_wearables, which the server script
// kubejs/data/creativeelements/kubejs/tags/snow_tags.js fills. Cool clothing gets the same later (temperature #28).
// Tags sync from the server on join, so the tooltip checks the tag per tooltip (addAdvancedToAll), as Creative
// Delight's placeable_tooltip.js does. Helpers and palette: global.tooltips (Creative Common), read at event time.

ItemEvents.tooltip(e => {
	var T = global.tooltips
	if (!T) { console.error('[creativeelements] global.tooltips missing: Creative Common\'s client scripts did not run'); return }
	var WARM = String(global.item.t_freeze_immune_wearables).replace(/^#/, '')
	var line = Text.of(T.buildTooltipLine(['Warm clothing', T.col.gold]))
	e.addAdvancedToAll((item, advanced, text) => {
		if (item.hasTag(WARM)) text.add(line)
	})
})

JEIEvents.information(e => {
	e.addItem(global.item.t_freeze_immune_wearables, [
		Text.of('Warm clothing: wearing any piece keeps you from freezing in powder snow.'),
		Text.of('Warm boots stand on top of deep snow and powder snow. Crouch to sink, jump to climb back up; letting go of crouch stops at the next half block.'),
		Text.of('Without them you sink into deep snow up to half its height and wade slowly.'),
	])
})
