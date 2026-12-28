// requires: wardrobe
// SPDX-License-Identifier: GPL-3.0-only
// Temperature recipes (plan_cold_sweat.md section 11.9). Silk is a heat insulator (1.5 levels, families doc 3d), so
// Wardrobe's 6 string -> 4 silk becomes 6 string -> 2 silk (row temperature #89); the silkworm tray and silverfish
// drops stay.
ServerEvents.recipes(e => {
	var i = global.item
	var R = global.NCH
	R.remove({ id: 'wardrobe:silk_recipe' }, e)
	R.shaped(Item.of(i.wardrobe_silk, 2), ['SSS', 'SSS'], { S: i.string }, e, 'silk_from_string')
})
