// requires: creativedelight
// requires: ends_delight
// End's Delight drop tooltips (ends_delight.md 3.1): the mob parts that only come from loot modifiers. Same facts as
// the JEI pages in jei_info.js; gray like the pack's other drop lines (tooltips.md).
// A tooltip line in a col role (global.tooltips, Creative Common's client _lib; read at event time)
var tipLine = (text, role, mods) => Text.of(global.tooltips.buildTooltipLine([text, global.tooltips.col[role], mods]))

ItemEvents.tooltip(e => {
	if (!global.CD.on('ends_delight')) return
	var i = global.item

	e.add(i.raw_dragon_meat, tipLine('Ender Dragon drop; more when killed with a knife or machete', 'text'))
	e.add(i.dragon_leg, tipLine('Ender Dragon drop', 'text'))
	e.add(i.dragon_tooth, tipLine('Ender Dragon drop; more when killed with a knife or machete', 'text'))
	e.add(i.shulker_meat, tipLine('Dropped when Shulker is killed with a knife or machete', 'text'))
	e.add(i.enderman_gristle, tipLine('Dropped when Enderman is killed with a knife or machete', 'text'))
	// cakes-and-pies #1: both eggs crack on a Cutting Board (vanilla's row: data/.../ends_delight/recipes.js)
	;[i.dragon_egg, i.non_hatchable_dragon_egg].forEach(id => e.add(id, tipLine('Can be cut with a Nether Star', 'text')))
})
