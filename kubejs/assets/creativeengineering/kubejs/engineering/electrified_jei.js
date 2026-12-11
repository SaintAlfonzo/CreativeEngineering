// requires: creativeengineering
// requires: jei
// requires: immersiveengineering
// SPDX-License-Identifier: GPL-3.0-only
// JEI information page on electrified metal rows and pylons (plan_shocked_electrified R49; electrified/ in the Engineering jar).
JEIEvents.information(e => {
	var i = global.item
	const rows = [
		Text.of('Electrified metal: put two connectors of the same tier at the ends of a straight row of one metal, then use the Engineer\'s Hammer on one of them. Any shapes of that metal can be mixed.'),
		Text.of('Copper, gold, electrum and aluminum carry 32 blocks, other metals 16.'),
		Text.of('With power at one end the sides and the bottom shock. With power at both ends the top does too.'),
		Text.of('An open door, trapdoor or fence gate interrupts the row.'),
		Text.of('Faraday Gloves make it safe to mine and use live blocks. The full Faraday armor set blocks every shock.'),
	]
	e.addItem([i.connector_lv, i.connector_mv, i.connector_hv], rows)

	const pylons = [i.pylon_lv, i.pylon_mv, i.pylon_hv].filter(id => id && Item.exists(id))
	if (pylons.length) e.addItem(pylons, [
		Text.of('Stacked pylons act as one pylon. A connector of the same tier on the top or bottom powers it, and every side without rubber powers a metal row that ends at another pylon or connector.'),
		Text.of('Each pylon needs its own wire. A connector on a side takes power out.'),
		Text.of('Use rubber on a side of an LV or MV pylon to insulate it, an axe to scrape it off. HV pylons cannot be insulated.'),
	])
})
