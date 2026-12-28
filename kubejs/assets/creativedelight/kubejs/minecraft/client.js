// requires: creativedelight
// Vanilla food tooltips. A tooltip line in a col role (global.tooltips, Creative Common's client
// _lib; read at event time)
var tipLine = (text, role, mods) => Text.of(global.tooltips.buildTooltipLine([text, global.tooltips.col[role], mods]))

ItemEvents.tooltip(e => {
	if (!global.CD) return
	e.add(global.item.poisonous_potato, tipLine('Can be fed to a baby animal for a chance to stunt their growth', 'text'))
	// Creative Delight farm/StemExtraFruit ([stem_fruit] maxFruits, default 4)
	e.add([global.item.melon_seeds, global.item.pumpkin_seeds, global.item.hamimelon_seeds].filter(s => global.has(s)),
		tipLine('Up to four fruits per stem, one on each side', 'text'))
})
