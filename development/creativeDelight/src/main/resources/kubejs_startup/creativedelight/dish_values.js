// priority: -20
// Food values that follow from ingredients or from a food's family: soups, skewers (raw ones are edible), meat cultures,
// and the Hunger and Poison of raw meat and fish (feature_writeup/food.md 3.5). The rows are the `rows` section of
// kubejs/generation_scripts/food/food_tuning.json, written by tools/gen_dish_values.py; the rules are there. Applied by
// food_value_copies.js. Priority -20: after the files that write rows by hand, whose other fields stay. Restart to apply.
;(() => {
	var path = 'kubejs/generation_scripts/food/food_tuning.json'
	// The instance file, else the copy shipped in the Creative Delight jar (global.genText).
	var raw = global.genText(path)
	var rows = null
	try { rows = raw == null ? null : JSON.parse(String(raw)).rows } catch (err) {
		console.error('[dish values] could not read ' + path + ': ' + err)
		return
	}
	if (!rows) { console.warn('[dish values] ' + path + ' has no rows - soups, skewers and raw foods left as they are'); return }
	Object.keys(rows).forEach(key => {
		var had = global.foodValueCopies[key]
		if (typeof had === 'string' || (had && !had.absolute)) {
			console.error('[dish values] ' + key + ' is also a copy row of global.foodValueCopies; the generated row is left out')
			return
		}
		var fields = rows[key]
		// effects set by hand on the same food stay, the generated ones come after them
		if (fields.effects && had && had.absolute.effects) {
			fields.effects = had.absolute.effects.concat(fields.effects)
		}
		global.foodValueCopies.absolute(key, fields)
	})
	console.log('[dish values] ' + Object.keys(rows).length + ' rows read')
})()
