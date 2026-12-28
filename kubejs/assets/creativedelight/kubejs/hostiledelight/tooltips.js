// requires: creativedelight
// requires: hostiledelight
// Hostile Delight foods that do more than give an effect (largecontent/mod-additions #43): the rest show theirs as food
// effects (startup hostiledelight/hostile_items.js). The mod's own lines are gone (mixin/hostiledelight/LiteralTooltipMixin).
// A tooltip line in a col role (global.tooltips, Creative Common's client _lib; read at event time)
var hostileTip = (text, role) => Text.of(global.tooltips.buildTooltipLine([text, global.tooltips.col[role]]))

ItemEvents.tooltip(e => {
	if (!global.CD) return
	var i = global.item

	e.add(i.magicalbutter, hostileTip('Gives 55 experience', 'text'))
	e.add(i.magicbuttercookie, hostileTip('Gives 7 experience', 'text'))
	e.add(i.aurorasoup, hostileTip('Removes Bad Omen', 'text'))
	e.add(i.slimebrownie, hostileTip('Removes Slowness and Mining Fatigue', 'text'))
	e.add(i.endersubstance, hostileTip('Deals 8 damage when eaten; armor does not help', 'text'))
})
