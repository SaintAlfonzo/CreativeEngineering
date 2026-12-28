// priority: 500
// SPDX-License-Identifier: GPL-3.0-only
// global.foodValueCopies.absolute(key, fields): sets fields of a food's absolute row and keeps the ones other scripts set
// (rows: food_value_copies.js, which applies them). An own file that loads first: the scripts that call it, such as
// hostiledelight/hostile_items.js, come before food_value_copies.js, and a missing helper stops the whole game start.
global.foodValueCopies = global.foodValueCopies || {}
Object.defineProperty(global.foodValueCopies, 'absolute', {
	enumerable: false,
	value: (key, fields) => {
		var row = global.foodValueCopies[key]
		if (!row || typeof row !== 'object' || !row.absolute) row = global.foodValueCopies[key] = { absolute: {} }
		Object.keys(fields).forEach(f => { row.absolute[f] = fields[f] })
		return row
	},
})
