// requires: creativedelight
// requires: handcrafted
// Handcrafted's oven is a smoker (its OvenBlock extends SmokerBlock): renamed so that "Oven" is Creative Delight's only,
// with a note on what it cooks (B105, B108). A tooltip line in a col role (global.tooltips, Creative Common's client _lib;
// read at event time)
var tipLine = (text, role, mods) => Text.of(global.tooltips.buildTooltipLine([text, global.tooltips.col[role], mods]))

ClientEvents.lang('en_us', e => {
	if (!global.CD) return
	e.renameItem(global.item.handcrafted_oven, 'Rustic Oven')
})

ItemEvents.tooltip(e => {
	if (!global.CD) return
	e.add(global.item.handcrafted_oven, tipLine('Only smokes food, like a smoker: no smelting or baking recipes', 'text'))
})
