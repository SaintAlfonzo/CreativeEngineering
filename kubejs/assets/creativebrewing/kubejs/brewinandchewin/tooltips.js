// requires: creativebrewing
// requires: brewinandchewin
// Brewin' and Chewin' item tooltips. The helpers and palette are read through global.tooltips at event time.
ItemEvents.tooltip(e => {
	if (!global.CB || !global.CB.on('brewinandchewin')) return
	var T = global.tooltips
	if (!T) { console.error('[creativebrewing] global.tooltips missing: the pack\'s client_scripts/tooltips.js did not run'); return }
	var addTooltips = T.addTooltips, removeTooltipKey = T.removeTooltipKey
	var col = T.col
	var i = global.item

	// Brewin' and Chewin' keg temperature blocks (alcohol.md 8.3): each source within 2 blocks of a keg counts 1.
	// With Creative Atmosphere's temperature on, its heat scale reads sources up to 5 blocks away instead
	addTooltips(e,
		[i.heating_cask,
			['Keg heat source within 2 blocks (up to 5 with temperature on): on its own, one makes a keg Warm and two make it Hot', col.uncm],
			['Heats a cooking pot like a stove', col.norm],
			['Use a water bucket or bottle to vent steam', col.norm]],
		[i.ice_crate,
			['Keg cold source within 2 blocks (up to 5 with temperature on): on its own, one makes a keg Chilly and two make it Cold', col.uncm]]
	);
})
