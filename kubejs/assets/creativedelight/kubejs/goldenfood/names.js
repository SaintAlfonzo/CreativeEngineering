// requires: creativedelight
// Gilded food names (food.md 3.16, golden_food.md 3.7; TODO food/types-and-tuning #23, owner). The enchanted golden
// foods are called "Gilded" in language; their ids stay `enchanted_golden_*`. Covers every item_dict id with an
// `enchanted_golden_` path (Golden Food's 24, vanilla's apple, Immersive Weathering's moss clump), their generated cans
// (`canned_enchanted_golden_*`) and their sequenced assembly incomplete items (`kubejs:incomplete_enchanted_golden_*`).
// The name is "Gilded" plus the rest of the id in title case, as the old names were ("Enchanted Golden Cooked Beef" ->
// "Gilded Cooked Beef").
ClientEvents.lang('en_us', e => {
	if (!global.CD || !global.item) return
	var title = s => s.split('_').map(w => w.charAt(0).toUpperCase() + w.substring(1)).join(' ')
	// Golden Food's golden melon slice is merged into vanilla's glistering one (swaps/merges_goldenfood.json), which takes
	// the name; the enchanted slice below stays Gilded
	if (global.CD.on('goldenfood')) {
		e.renameItem(global.item.glistering_melon_slice, 'Golden Melon Slice')
		e.renameItem(global.item.canned_glistering_melon_slice, 'Canned Golden Melon Slice')
		// our own item (golden_food.md 3.2); the gilded slice is named below
		e.renameItem(global.item.golden_cake_slice, 'Golden Cake Slice')
		if (global.has(global.item.glistering_melon_crate)) e.renameItem(global.item.glistering_melon_crate, 'Golden Melon Crate')
	}
	var seen = {}
	Object.keys(global.item).forEach(key => {
		var id = global.item[key]
		if (typeof id !== 'string' || id.charAt(0) === '#' || seen[id]) return
		var m = /^([a-z0-9_.-]+):(canned_)?enchanted_golden_([a-z0-9_]+)$/.exec(id)
		if (!m) return
		seen[id] = true
		var name = 'Gilded ' + title(m[3])
		if (m[2]) {
			e.renameItem(id, 'Canned ' + name)
		} else {
			e.renameItem(id, name)
			e.renameItem('kubejs:incomplete_enchanted_golden_' + m[3], 'Incomplete ' + name)
		}
	})
})
