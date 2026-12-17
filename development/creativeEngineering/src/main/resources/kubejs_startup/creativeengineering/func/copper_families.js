// priority: 900
// phase: helpers
// SPDX-License-Identifier: GPL-3.0-only
// global.copperFamilies: every copper family of the pack whose aged stages are separate items (Creative Oxidation's
// staged blocks, one id with the stage in the item's data, are not here). The one table behind
//   the fan washing, spout aging and deployer scraping recipes   kubejs/data/creativeengineering/kubejs/creativeoxidation/
//   the stages' place beside their parent in JEI                 kubejs/startup_scripts/jei/order.js (`follow`)
//   hiding the waxed ones in JEI                                 kubejs/client_scripts/jeichanges.js
// `phase: helpers`: loads before the pack's startup_scripts folder, whose order.js reads it at top level.
//
//   { name:   'copper_block' | '<namespace>/<clean item>',  recipe id part (the first 11 keep their old ids)
//     stages: [clean, exposed, weathered, oxidized],
//     waxed:  [the same four, waxed],
//     create: true }   the 10 vanilla and Create shapes, the only ones Create 6 spouts and scrapes
// SecurityCraft's reinforced copper is left out by ruling (R78). A family whose mod is absent is dropped.
global.copperFamilies = [];

(function () {
	var i = global.item
	var out = global.copperFamilies
	var STAGES = ['', 'exposed_', 'weathered_', 'oxidized_']

	// key(waxed, stage) -> dict key; clean: the dict key of the clean item when it breaks the pattern
	function family(name, key, clean, create) {
		var stages = STAGES.map((s, n) => n === 0 && clean ? i[clean] : i[key('', s)])
		var waxed = STAGES.map(s => i[key('waxed_', s)])
		if (stages.concat(waxed).some(id => id === undefined)) {
			console.error('[copper families] missing item_dict key in ' + (name || clean || key('', '')) + ': ' + stages.concat(waxed))
			return
		}
		if (!global.has(stages)) return
		out.push({ name: name || String(stages[0]).replace(':', '/'), stages: stages, waxed: waxed, create: !!create })
	}

	// vanilla: the clean block is copper_block, its aged stages drop the _block
	family('copper_block', (w, s) => s === '' ? w + 'copper_block' : w + s + 'copper', 'block_copper', true)
	;['copper_shingle_slab', 'copper_shingle_stairs', 'copper_shingles', 'copper_tile_slab', 'copper_tile_stairs',
		'copper_tiles', 'cut_copper', 'cut_copper_slab', 'cut_copper_stairs'
	].forEach(shape => family(shape, (w, s) => w + s + shape, null, true))
	family('cut_copper_vertical_slab', (w, s) => w + s + 'cut_copper_vertical_slab') // Quark

	// Everything Copper (17)
	;['', 'chipped_', 'damaged_'].forEach(p => family(null, (w, s) => w + p + s + 'copper_anvil'))
	family(null, (w, s) => w + s + 'chiseled_copper')
	var ecClean = { bars: 'raw_copper_bars', door: 'everythingcopper_copper_door', ladder: 'everythingcopper_copper_ladder',
		lamp: 'copper_bulb', lantern: 'everythingcopper_copper_lantern', trapdoor: 'everythingcopper_copper_trapdoor' }
	;['bars', 'button', 'chain', 'door', 'grate', 'hopper', 'ladder', 'lamp', 'lantern', 'soul_lantern', 'pressure_plate',
		'rail', 'trapdoor'].forEach(part => family(null, (w, s) => w + s + 'copper_' + part, ecClean[part]))

	// Metal Fences, Twigs, Architect's Palette
	;['copper_fence', 'copper_fence_gate', 'copper_pillar', 'copper_nub'].forEach(x => family(null, (w, s) => w + s + x))

	// Dramatic Doors' short and tall Everything Copper doors
	if (global.has('everythingcopper')) {
		;['short_ec_', 'tall_ec_'].forEach(p => family(null, (w, s) => p + w + s + 'copper_door'))
	}

	console.log('[copper families] ' + out.length + ' families')
})()
