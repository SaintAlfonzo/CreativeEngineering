// requires: creativeatmosphere
// requires: creativeloot
// SPDX-License-Identifier: GPL-3.0-only
// Creative Atmosphere: snow drops (plan_cold_sweat.md 6.2, rulings SN-15, SN-H14; row mod-integration #64), through
// Creative Loot's drops engine (loot/09_drops.js, L.rewrite), queued with global.LOOT.rules:
//   - a snow block mined without Silk Touch drops 4 to 8 snowballs (was 4; 9 craft one, snow_recipes.js)
//   - a full snow layer (8 layers) mined with Silk Touch drops 8 snow layers (was a snow block)

global.LOOT.rules(function (L) {
	var i = global.item

	// every item entry of a table, children of alternatives and groups included
	var eachItem = function (pools, fn) {
		var walk = function (entries) {
			;(entries || []).forEach(function (entry) {
				if (entry.children) walk(entry.children)
				else if (entry.name) fn(entry)
			})
		}
		pools.forEach(function (pool) { walk(pool.entries) })
	}
	var isCount = fn => fn.function === 'set_count' || fn.function === 'minecraft:set_count'

	L.rewrite('minecraft:blocks/snow_block', function (pools) {
		var changed = false
		eachItem(pools, function (entry) {
			if (entry.name !== i.snowball) return
			;(entry.functions || []).forEach(function (fn) {
				if (isCount(fn)) { fn.count = { type: 'minecraft:uniform', min: 4, max: 8 }; changed = true }
			})
		})
		if (!changed) throw new Error('[skip] snow block snowballs')
		return true
	}, 'snow block 4 to 8 snowballs')

	L.rewrite('minecraft:blocks/snow', function (pools) {
		var changed = false
		eachItem(pools, function (entry) {
			if (entry.name !== i.snow_block) return
			entry.name = i.snow
			entry.functions = (entry.functions || []).filter(fn => !isCount(fn))
			entry.functions.push({ function: 'minecraft:set_count', count: 8, add: false })
			changed = true
		})
		if (!changed) throw new Error('[skip] snow layer silk touch')
		return true
	}, 'silk touched full snow layer drops 8 layers')
})
