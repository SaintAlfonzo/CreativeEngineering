// requires: creativedelight
// requires: hostiledelight
// Hostile Delight ghast and endermite loot (feature_writeup/hostile_delight.md 2.6). Hostile's jar replaces minecraft:entities/ghast
// (3 rolls x 1-3 tentacles, tears 1-2, gunpowder 1-2). Ghast tentacles and every food made from them are dropped from
// the pack (owner ruling, TODO hostile-delight #9; hostile_items.js hides them, recipes.js removes their recipes);
// the tear and gunpowder rates of Hostile's table stay. Its minecraft:entities/endermite (always 1 raw endermite) is
// emptied: a knife kill drops Ender's Delight's Mite Crust and nothing else drops meat (hostile-delight #1).
//
// Queued with global.LOOT.rules (Creative Loot's loot engine): its script pack can load after this one, so the rules run
// when the engine of the current reload exists. Creative Delight requires Creative Loot. The tentacle entries come out
// of the ghast table pre-roll through the drops engine (loot/09_drops.js, L.rewrite), with the pool they leave empty:
// L.remove only reaches the chest tables of Creative Loot's index, which has no entity tables (SQ-HTD-05, r1212Lreh:
// 60 tentacles from 10 ghasts after L.remove alone). L.remove stays for any chest that ships the tentacle.
(function () {
	// Pre-roll edit that takes every entry of one item out of a table, with the pool it leaves empty
	var without = function (item, what) {
		return function (pools) {
			var changed = false
			for (var p = pools.length - 1; p >= 0; p--) {
				var entries = pools[p].entries || []
				var kept = entries.filter(function (entry) { return entry.name !== item })
				if (kept.length === entries.length) continue
				changed = true
				if (kept.length) pools[p].entries = kept
				else pools.splice(p, 1)
			}
			if (!changed) throw new Error('[skip] ' + what)   // no such entry: the table is left as it is
			return true
		}
	}

	global.LOOT.rules(function (L) {
		if (!global.CD || !global.CD.on('hostiledelight')) return
		var tentacle = global.item.ghasttentacle
		L.remove(tentacle)
		L.rewrite('minecraft:entities/ghast', without(tentacle, 'ghast tentacle'), 'ghast tentacle')
		// Without Ender's Delight there is no crust, so the endermite keeps its raw meat
		if (global.CD.on('endersdelight')) {
			L.rewrite('minecraft:entities/endermite', without(global.item.rawendermite, 'raw endermite'), 'raw endermite')
		}
	})
})()
