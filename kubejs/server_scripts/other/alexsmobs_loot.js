// requires: alexsmobs
// requires: creativeloot
// SPDX-License-Identifier: GPL-3.0-only
// Alex's Mobs drops the pack leaves out. Bear Dust (mod-integration #146) only ever came from a 1% roll of the grizzly
// bear; the pool is taken out through Creative Loot's drops engine (creativeloot loot/09_drops.js, L.rewrite) and the
// item is hidden (startup_scripts/removed/removed_items.js). The item stays registered, so stacks stay.

global.LOOT.rules(function (L) {
	var dust = global.item.bear_dust
	L.rewrite('alexsmobs:entities/grizzly_bear', function (pools) {
		var changed = false
		for (var p = pools.length - 1; p >= 0; p--) {
			if (!(pools[p].entries || []).some(function (entry) { return entry.name === dust })) continue
			pools.splice(p, 1)
			changed = true
		}
		if (!changed) throw new Error('[skip] bear dust')
		return true
	}, 'bear dust')
})
