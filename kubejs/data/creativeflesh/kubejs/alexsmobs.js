// requires: creativeflesh
// requires: alexsmobs
// Tendon swap (plan_creative_flesh.md R4 as amended by R59, R45; TODO mod-integration #49). With Creative Flesh the
// Murmur drops Elastic Fibers in place of Elastic Tendon, the Tendon Whip is made from Biomes O' Plenty Flesh Tendons
// and any claw (#biomancy:claws), and Elastic Tendon is hidden (kubejs_startup/creativeflesh/flesh_items.js and
// items/HiddenItems in the jar). Without Creative Flesh all of it stays upstream.

ServerEvents.recipes(e => {
	const R = global.NCH.forPack('creativeflesh')
	var i = global.item

	// Upstream: " CC" / "TTC" / "ST " with Dropbear Claws and Elastic Tendons; same shape, Flesh Tendons and any claw.
	R.remove({ id: 'alexsmobs:tendon_whip' }, e)
	R.withNamespace('creativeflesh', () => {
		R.shaped(i.tendon_whip, [' CC', 'TTC', 'ST '], { C: i.t_mob_claws, T: i.flesh_tendons, S: i.any_stick }, e,
			'tendon_whip')
	})
})

// The Murmur's tendon pool (0 to 2, Looting +1) gives 3 to 6 Elastic Fibers, Looting still +1 (R59). Pre-roll, through
// Creative Loot's drops engine (loot/09_drops.js, L.rewrite), queued with global.LOOT.rules.
global.LOOT.rules(function (L) {
	var i = global.item
	L.rewrite('alexsmobs:entities/murmur', function (pools) {
		var changed = false
		pools.forEach(function (pool) {
			;(pool.entries || []).forEach(function (entry) {
				if (entry.name !== i.elastic_tendon) return
				entry.name = i.elastic_fibers
				;(entry.functions || []).forEach(function (fn) {
					if (fn.function === 'set_count' || fn.function === 'minecraft:set_count') fn.count = { min: 3, max: 6 }
				})
				changed = true
			})
		})
		if (!changed) throw new Error('[skip] murmur fibers')
		return true
	}, 'murmur elastic fibers')
})
