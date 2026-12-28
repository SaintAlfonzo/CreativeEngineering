// requires: creativedelight
// requires: alexsmobs
// Alex's Mobs food tooltip (meals #10). Line helper and colors: global.tooltips (Creative Common's client _lib).
ItemEvents.tooltip(e => {
	if (!global.CD) return
	var T = global.tooltips
	if (!T) return
	T.addTooltips(e, [global.item.shrimp_fried_rice, ['You\'re telling me a shrimp fried this rice?', T.col.hint]])
})
