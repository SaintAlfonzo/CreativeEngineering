// requires: creativedelight
// requires: endersdelight
// Ender's Delight client rows (non-member; ends_delight.md 3.1): knife drop tooltips and JEI pages (1.1.4's info
// lines), and 1.1.4's Shulker Bowl message for the Stuffed Shulker feast.
// A tooltip line in a col role (global.tooltips, Creative Common's client _lib; read at event time)
var tipLine = (text, role, mods) => Text.of(global.tooltips.buildTooltipLine([text, global.tooltips.col[role], mods]))

ClientEvents.lang('en_us', e => {
	if (!global.CD) return
	// set in the endersdelight namespace, where the mod's lang sets it (client_scripts/name_fixes.js)
	e.add('endersdelight', 'endersdelight.block.stuffed_shulker.use_shulker_bowl', 'You need a Shulker Bowl to eat this')
})

ItemEvents.tooltip(e => {
	if (!global.CD) return
	var i = global.item
	e.add(i.enderman_sight, tipLine('Dropped when Enderman is killed with a knife', 'text'))
	e.add(i.mite_crust, tipLine('Dropped when Endermite is killed with a knife', 'text'))
	e.add(i.shulker_mollusk, tipLine('Dropped when Shulker is killed with a knife', 'text'))
})

if (Platform.isLoaded('jei')) {
	JEIEvents.information(e => {
		if (!global.CD.qol('jeiInfoPages')) return
		var i = global.item
		e.addItem(i.enderman_sight, [Text.of('Dropped when Enderman is killed with a knife.')])
		e.addItem(i.mite_crust, [Text.of('Dropped when Endermite is killed with a knife.')])
		e.addItem(i.shulker_mollusk, [Text.of('Dropped when Shulker is killed with a knife.')])
	})
}
