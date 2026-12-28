// requires: creativeengineering
// requires: jei
// requires: powergrid
// SPDX-License-Identifier: GPL-3.0-only
// JEI information page for the String Light Cord pattern recipe (TODO jei-coverage #46). The pattern recipe
// (powergrid:crafting/string_light_cord_pattern, StringLightCordRecipe in development/backportedPowerGrid) is a special
// crafting recipe JEI cannot draw; the cord itself is made at a Deployer (copper cord + light bulb), which JEI shows.
JEIEvents.information(e => {
	var i = global.item

	e.addItem(i.string_light_cord, [
		Text.of('Craft the cord with any number of dyes to set its bulb colors: the dyes in grid order, left to right and top to bottom, repeat along the cord.'),
		Text.of('The cord alone clears the pattern back to plain warm bulbs.'),
	])
})
