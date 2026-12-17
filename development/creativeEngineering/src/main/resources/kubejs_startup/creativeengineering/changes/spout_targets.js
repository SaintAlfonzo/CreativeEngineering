// SPDX-License-Identifier: GPL-3.0-only
// Creative Engineering. Blocks a Create spout fills or wets, as in Create 6 (mod-integration #221; feature_writeup/create_6.md).
// The spout asks every handler for the block two below it, first as a test (simulate), then for real 15 ticks later.
//
// Row: { block:  the target,
//        fluid:  the fluid it takes,
//        amount: mB for one step,
//        next:   properties => [new block, its properties], or null when the target is full }
// blocks/new #16: the copper cauldron gets a row of its own here (250 mB of water a level, up to its stage's capacity).

(function () {
	if (!global.has('create', 'kubejs_create')) return
	var b = global.blocks
	var f = global.fluid

	var rows = [
		{ block: b.farmland, fluid: f.water, amount: 100, next: p => wetter(p.moisture) },
		{ block: b.cauldron, fluid: f.water, amount: 250, next: () => [b.water_cauldron, { level: '1' }] },
		{ block: b.water_cauldron, fluid: f.water, amount: 250, next: p => Number(p.level) < 3 ? [b.water_cauldron, { level: step(p.level) }] : null },
		{ block: b.cauldron, fluid: f.lava, amount: 1000, next: () => [b.lava_cauldron, {}] },
	]
	;[b.dirt, b.coarse_dirt, b.rooted_dirt].forEach(dirt => rows.push({ block: dirt, fluid: f.water, amount: 250, next: () => [b.mud, {}] }))

	// block properties are text, and a Rhino number would arrive as "2.0"
	function step(value) { return String((Number(value) + 1) | 0) }
	function wetter(moisture) { return Number(moisture) < 7 ? [b.farmland, { moisture: step(moisture) }] : null }

	CreateEvents.spoutHandler(e => {
		rows.forEach(row => {
			var id = 'creativeengineering:' + String(row.block).split(':')[1] + '_' + String(row.fluid).split(':')[1]
			e.add(id, row.block, (block, fluid, simulate) => {
				if (String(fluid.id) !== String(row.fluid) || fluid.amount < row.amount) return 0
				var next = row.next(block.properties)
				if (!next) return 0
				if (!simulate) block.set(next[0], next[1])
				return row.amount
			})
		})
		console.log('[spout targets] ' + rows.length + ' rows')
	})
})()
