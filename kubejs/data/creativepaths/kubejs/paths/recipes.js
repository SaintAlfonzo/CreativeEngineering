// requires: creativepaths
// SPDX-License-Identifier: GPL-3.0-only
// Creative Paths: the Charting Map, from the same four items as Via Romana 2's (mod-integration #212). The item key
// charting_map is in Creative Common's item_dict; an older Common jar without it skips the recipe with a warning.

ServerEvents.recipes(e => {
	var i = global.item
	if (!i.charting_map) {
		console.warn('[creativepaths] item_dict has no charting_map yet (Creative Common older than this jar): no Charting Map recipe')
		return
	}
	global.NCH.withNamespace('creativepaths', () => {
		global.NCH.shapeless(i.charting_map, [i.map, i.ink_sac, i.feather, i.string], e, 'charting_map')
	})
})
