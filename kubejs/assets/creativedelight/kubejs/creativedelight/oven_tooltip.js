// requires: creativedelight
// What the Oven cooks and what heats it (B105; oven/OvenHeat.java, tag creativedelight:oven_heat_sources). A tooltip line
// in a col role (global.tooltips, Creative Common's client _lib; read at event time)
var tipLine = (text, role, mods) => Text.of(global.tooltips.buildTooltipLine([text, global.tooltips.col[role], mods]))

ItemEvents.tooltip(e => {
	if (!global.CD) return
	e.add(global.item.oven, [
		tipLine('Only bakes: its own baking recipes, no smelting or smoking', 'text'),
		tipLine('Needs heat below: fire, a lit campfire, lava or magma', 'hint'),
	])
})
