// SPDX-License-Identifier: GPL-3.0-only
// Loot pile behavior (feature_writeup/item_physics.md 11, tests IP-66 to IP-69): dropped items react to a block, a boat,
// lava, fire and water, timed to the tick, with the [perf.loot_piles] switches off and in each other state.
// Scratch-only: qrun.py copies it into the scratch server, never into the pack.
//
//   /lptest run X Z     flat world, floor top at y -60; needs X..X+119, Z..Z+319 force-loaded. Eight states, 40 blocks of
//                       z each, 13 s a state. One line per scene and state, then one verdict line per scene:
//                       `[lptest] verdict scene=.. state=.. ok=true|false`, and `[lptest] end=done`.
//
// Delay = ticks from the cause at the item (block placed, lava or water in the item's block) to the item's reaction. A
// state passes when every item ends as with all switches off, and its longest delay is at most 4 ticks (checkTicks)
// over the longest delay with all switches off.
;(() => {
	const $LStr = Java.loadClass('com.mojang.brigadier.arguments.IntegerArgumentType')
	const $LPos = Java.loadClass('net.minecraft.core.BlockPos')
	const $LItem = Java.loadClass('net.minecraft.world.entity.item.ItemEntity')
	const $LVec3 = Java.loadClass('net.minecraft.world.phys.Vec3')
	const $LBoat = Java.loadClass('net.minecraft.world.entity.vehicle.Boat')

	const Y = -60, REST = 60, END = 260
	const STATES = [['off', []], ['collidableOnly', ['collidableOnly']], ['restingChecks', ['restingChecks']],
		['restingFluids', ['restingFluids']], ['cachedRules', ['cachedRules']],
		['defaults', ['collidableOnly', 'restingChecks', 'restingFluids']], ['all', ['all']], ['off2', []]]

	let job = null

	function run(server, line) { return server.runCommandSilent(line) }
	function say(line) { console.info('[lptest] ' + line) }
	function at(x, y, z) { return new $LPos(Math.floor(x), Math.floor(y), Math.floor(z)) }
	function block(level, x, y, z) { return String(level.getBlockState(at(x, y, z)).getBlock().getDescriptionId()) }

	function drop(level, scene, id, x, y, z) {
		let e = new $LItem(level, x, y, z, Item.of(id))
		e.setDeltaMovement(new $LVec3(0, 0, 0))
		e.setPickUpDelay(32767)
		level.addFreshEntity(e)
		let r = { scene: scene, id: id, e: e, bx: Math.floor(x), bz: Math.floor(z), x: x, y: y, z: z, cause: -1, react: -1, gone: -1 }
		job.items.push(r)
		return r
	}
	function boat(level, x, y, z) {
		let b = new $LBoat(level, x, y, z)
		level.addFreshEntity(b)
		return b
	}

	function build(server, level) {
		let x = job.x, z = job.z + 40 * job.s, c = function (line) { run(server, line) }
		run(server, 'cdevbench lootpiles all false')
		STATES[job.s][1].forEach(function (k) { run(server, 'cdevbench lootpiles ' + k + ' true') })
		job.items = []
		job.boats = []
		// lava lanes: an item two blocks from where the source goes; fire on netherrack
		c('fill ' + x + ' -61 ' + (z + 22) + ' ' + (x + 40) + ' -61 ' + (z + 22) + ' minecraft:netherrack')
		// pool, 3 deep
		c('fill ' + (x + 4) + ' -63 ' + (z + 26) + ' ' + (x + 28) + ' -61 ' + (z + 29) + ' minecraft:water')
		// eight channels, 10 long, walled
		c('fill ' + x + ' -60 ' + (z + 33) + ' ' + (x + 100) + ' -60 ' + (z + 35) + ' minecraft:stone')
		for (let i = 0; i < 8; i++) c('fill ' + (x + 1 + 12 * i) + ' -60 ' + (z + 34) + ' ' + (x + 10 + 12 * i) + ' -60 ' + (z + 34) + ' minecraft:air')
		c('fill ' + (x + 84) + ' -61 ' + (z + 1) + ' ' + (x + 112) + ' -61 ' + (z + 3) + ' minecraft:packed_ice')

		for (let i = 0; i < 8; i++) drop(level, 'buried', 'minecraft:cobblestone', x + 2.5 + 4 * i, Y, z + 2.5)
		for (let i = 0; i < 4; i++) {
			job.boats.push(boat(level, x + 40.5 + 6 * i, Y, z + 2.5))
			drop(level, 'on_boat', 'minecraft:cobblestone', x + 40.5 + 6 * i, Y + 1.5, z + 2.5)
			c('summon minecraft:shulker ' + (x + 40.5 + 6 * i) + ' -60 ' + (z + 6.5) + ' {NoAI:1b,Peek:0b,PersistenceRequired:1b,Tags:["lpt"]}')
			drop(level, 'on_shulker', 'minecraft:cobblestone', x + 40.5 + 6 * i, Y + 1.5, z + 6.5)
			drop(level, 'boat_put_on', 'minecraft:cobblestone', x + 66.5 + 4 * i, Y, z + 6.5)
		}
		drop(level, 'boat_driven', 'minecraft:cobblestone', x + 90.5, Y, z + 2.5)
		let three = ['minecraft:bread', 'minecraft:glass_bottle', 'minecraft:netherite_ingot']
		for (let i = 0; i < 12; i++) drop(level, 'lava_' + three[i % 3].substring(10), three[i % 3], x + 4.5 + 8 * i, Y, z + 15.5)
		for (let i = 0; i < 8; i++) drop(level, 'fire_bread', 'minecraft:bread', x + 2.5 + 4 * i, Y, z + 22.5)
		for (let i = 0; i < 8; i++) drop(level, i % 2 ? 'pool_cobblestone' : 'pool_stick', i % 2 ? 'minecraft:cobblestone' : 'minecraft:stick',
			x + 5.5 + 3 * i, Y + 1, z + 28)
		for (let i = 0; i < 8; i++) drop(level, i % 2 ? 'flow_cobblestone' : 'flow_stick', i % 2 ? 'minecraft:cobblestone' : 'minecraft:stick',
			x + 4.5 + 12 * i, Y, z + 34.5)
	}

	// the causes, all in one tick
	function trigger(server, level) {
		let x = job.x, z = job.z + 40 * job.s
		job.items.forEach(function (r) {
			r.x = r.e.getX(); r.y = r.e.getY(); r.z = r.e.getZ()
			r.startGone = r.e.isRemoved()
			if (r.scene == 'buried') { run(server, 'setblock ' + r.bx + ' -60 ' + r.bz + ' minecraft:stone'); r.cause = job.t }
			if (r.scene == 'fire_bread') { run(server, 'setblock ' + r.bx + ' -60 ' + r.bz + ' minecraft:fire'); r.cause = job.t }
			if (r.scene == 'boat_put_on') { job.boats.push(boat(level, r.x + 0.4, Y, r.z)); r.cause = job.t }
			if (r.scene == 'boat_driven') {
				let b = boat(level, r.x - 5, Y, r.z)
				b.setDeltaMovement(new $LVec3(0.9, 0, 0))
				job.driven = b
				r.cause = job.t
			}
		})
		for (let i = 0; i < 12; i++) run(server, 'setblock ' + (x + 4 + 8 * i) + ' -60 ' + (z + 13) + ' minecraft:lava')
		for (let i = 0; i < 8; i++) run(server, 'setblock ' + (x + 1 + 12 * i) + ' -60 ' + (z + 34) + ' minecraft:water')
	}

	function watch(level) {
		job.items.forEach(function (r) {
			let lava = r.scene.indexOf('lava_') == 0, flow = r.scene.indexOf('flow_') == 0
			if (r.cause < 0 && (lava || flow) && block(level, r.bx, Y, r.bz) == (lava ? 'block.minecraft.lava' : 'block.minecraft.water')) r.cause = job.t
			if (r.gone < 0 && r.e.isRemoved()) r.gone = job.t
			if (r.gone >= 0) {
				if (r.react < 0) r.react = job.t
				return
			}
			let dx = r.e.getX() - r.x, dy = r.e.getY() - r.y, dz = r.e.getZ() - r.z
			let moved = Math.sqrt(dx * dx + dy * dy + dz * dz)
			// burning scenes react by going; the others by moving
			if (r.react < 0 && !lava && r.scene != 'fire_bread' && moved > 0.005) r.react = job.t
			if (r.out == null && r.scene == 'buried' && block(level, r.e.getX(), r.e.getY() + 0.1, r.e.getZ()) != 'block.minecraft.stone') r.out = job.t - r.cause
		})
	}

	function outcome(r) {
		if (r.startGone) return 'gone_early'
		if (r.gone >= 0) return 'gone'
		let y = r.e.getY(), far = Math.sqrt(Math.pow(r.e.getX() - r.x, 2) + Math.pow(r.e.getZ() - r.z, 2))
		if (r.scene == 'buried') return r.out != null ? 'out' : 'stuck'
		if (r.scene == 'on_boat') return y > Y + 0.4 ? 'on_top' : 'fell'
		if (r.scene == 'on_shulker') return y > Y + 0.9 ? 'on_top' : 'fell'
		if (r.scene.indexOf('pool_') == 0) return y > -61.6 ? 'floats' : y < -62.4 ? 'sunk' : 'between'
		if (r.scene.indexOf('flow_') == 0) return far > 1 ? 'carried' : 'stayed'
		if (r.scene.indexOf('boat_') == 0) return far > 0.3 ? 'moved' : 'stayed'
		return 'stays'
	}

	function report() {
		let name = STATES[job.s][0], by = {}
		job.items.forEach(function (r) {
			let g = by[r.scene] || (by[r.scene] = { delays: [], outs: {}, far: [], pop: [] })
			let o = outcome(r)
			g.outs[o] = (g.outs[o] || 0) + 1
			if (r.cause >= 0 && r.react >= 0) g.delays.push(r.react - r.cause)
			if (r.out != null) g.pop.push(r.out)
			if (!r.e.isRemoved()) g.far.push((r.e.getX() - r.x).toFixed(2) + '/' + r.e.getY().toFixed(2))
		})
		Object.keys(by).forEach(function (k) {
			let g = by[k], outs = Object.keys(g.outs).sort().map(function (o) { return o + ':' + g.outs[o] }).join(',')
			let max = g.delays.length ? Math.max.apply(null, g.delays) : -1
			say('scene=' + k + ' state=' + name + ' outcome=' + outs + ' delays=' + g.delays.join(',') + ' max=' + max
				+ (g.pop.length ? ' out_after=' + g.pop.join(',') : '') + ' dx/y=' + g.far.join(','))
			let r = job.res[k] || (job.res[k] = {})
			r[name] = { outs: outs, max: max, pop: g.pop.length ? Math.max.apply(null, g.pop) : -1 }
		})
		if (job.driven != null) say('driven boat state=' + name + ' x=' + (job.driven.getX() - job.x).toFixed(2))
	}

	function verdicts() {
		Object.keys(job.res).forEach(function (k) {
			let off = job.res[k].off
			STATES.forEach(function (s) {
				let r = job.res[k][s[0]]
				if (s[0] == 'off') return
				say('verdict scene=' + k + ' state=' + s[0] + ' ok=' + (r.outs == off.outs && r.max <= off.max + 4) + ' outcome=' + r.outs
					+ ' off=' + off.outs + ' max=' + r.max + ' off_max=' + off.max + ' out_max=' + r.pop + ' off_out_max=' + off.pop)
			})
		})
	}

	function clean(server) {
		job.items.forEach(function (r) { if (!r.e.isRemoved()) r.e.discard() })
		job.boats.forEach(function (b) { b.discard() })
		if (job.driven != null) job.driven.discard()
		job.driven = null
		run(server, 'kill @e[type=minecraft:shulker,tag=lpt]')
	}

	ServerEvents.tick(function (event) {
		if (job == null) return
		let server = event.server, level = server.overworld()
		try {
			if (job.t == 0) build(server, level)
			if (job.t == REST) trigger(server, level)
			else if (job.t > REST) watch(level)
			job.t++
			if (job.t < END) return
			report()
			clean(server)
			job.t = 0
			job.s++
			if (job.s < STATES.length) return
			verdicts()
			job = null
			say('end=done')
		} catch (err) {
			job = null
			say('end=error ' + err + ' line=' + err.lineNumber)
		}
	})

	ServerEvents.commandRegistry(function (event) {
		const C = event.commands
		event.register(C.literal('lptest').requires(function (s) { return s.hasPermission(2) })
			.then(C.literal('run').then(C.argument('x', $LStr.integer()).then(C.argument('z', $LStr.integer()).executes(function (ctx) {
				job = { x: $LStr.getInteger(ctx, 'x'), z: $LStr.getInteger(ctx, 'z'), s: 0, t: 0, items: [], boats: [], driven: null, res: {} }
				say('start')
				return 1
			})))))
	})
})()
