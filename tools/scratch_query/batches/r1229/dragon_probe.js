// SPDX-License-Identifier: GPL-3.0-only
// Scratch-only probe of a_mixins.qb (EDL-33); never in the pack. qrun.py copies it into a scratch server's kubejs/server_scripts.
// Only the fight's own dragon counts for the egg, so a summoned one proves nothing: `crystals` starts a real respawn.
// Output: "[zeg] ..." lines in logs/latest.log.
//   /zeg state LABEL       the fight: exit portal, dragons alive, PreviouslyKilled, dragon eggs around the portal and as items
//   /zeg await SECS        "dragon alive" once an Ender Dragon is loaded, "dragon late" after SECS
//   /zeg crystals          an End Crystal on each side of the exit portal, 7 blocks out (YUNG's Better End Island), then the
//                          fight's own tryRespawn(); "crystals called"
//   /zeg crystals near     the same 2 blocks out (vanilla's places), if the first form starts nothing
//   /zeg slay LABEL        the living dragon's health to 0, so its real death runs (200 ticks); "dead LABEL xp=N" 2 s after it is
//                          gone, xp = the most experience lying in the End in between; "dead LABEL late" after 60 s
//   /zeg take              the egg taken: the block at the egg's place removed without a drop
(() => {
	const $EStr = Java.loadClass('com.mojang.brigadier.arguments.StringArgumentType')
	const $EForge = Java.loadClass('net.minecraftforge.registries.ForgeRegistries')
	const $EPos = Java.loadClass('net.minecraft.core.BlockPos')
	const $ETag = Java.loadClass('net.minecraft.nbt.CompoundTag')
	const EGG = 'minecraft:dragon_egg'
	var waiting = null, slain = null
	function out(s) { console.info('[zeg] ' + s) }
	function run(server, command) { server.runCommandSilent(command) }
	/** Dragons in the End, a dying one included: level.getDragons() leaves it out as soon as its health is 0, 200 ticks before the egg. */
	function dragons(level) {
		var n = 0
		level.getAllEntities().forEach(e => { if (e != null && String(e.getType()) == 'minecraft:ender_dragon') n++ })
		return n
	}
	/** getLevel(ResourceKey) is ambiguous for Rhino, so the End is looked up by name. */
	function end(server) {
		var found = null
		server.allLevels.forEach(l => {
			var dim
			try { dim = String(l.dimension().location()) } catch (x) { dim = String(l.dimension) }
			if (dim == 'minecraft:the_end') found = l
		})
		if (found == null) throw 'no End level'
		return found
	}
	function fightData(level) {
		var fight = level.dragonFight()
		if (fight == null) throw 'no dragon fight in the End'
		return fight.saveData()
	}
	function portal(level) {
		var data = fightData(level)
		if (!data.contains('ExitPortalLocation')) return null
		var p = data.getCompound('ExitPortalLocation')
		return { x: p.getInt('X'), y: p.getInt('Y'), z: p.getInt('Z') }
	}
	function blockId(level, x, y, z) { return String($EForge.BLOCKS.getKey(level.getBlockState(new $EPos(x, y, z)).getBlock())) }
	function eggs(level, p) {
		var hits = []
		if (p != null) for (var x = p.x - 6; x <= p.x + 6; x++) for (var z = p.z - 6; z <= p.z + 6; z++) for (var y = p.y - 6; y <= p.y + 12; y++)
			if (blockId(level, x, y, z) == EGG) hits.push({ x: x, y: y, z: z })
		return hits
	}
	function saved(e) { return e.saveWithoutId(new $ETag()) }
	// Clumps saves a merged orb as clumpedMap {value: count}; without it an orb is Value times Count
	function orb(t) {
		if (!t.contains('clumpedMap')) return t.getShort('Value') * Math.max(1, t.getInt('Count'))
		var map = t.getCompound('clumpedMap'), sum = 0
		map.getAllKeys().forEach(k => { sum += parseInt(String(k)) * map.getInt(k) })
		return sum
	}
	function sums(level) {
		var xp = 0, items = 0
		level.getAllEntities().forEach(e => {
			if (e == null) return
			var type = String(e.getType())
			if (type.indexOf('experience_orb') >= 0) { xp += orb(saved(e)) }
			if (type == 'minecraft:item' && String(saved(e).getCompound('Item').getString('id')) == EGG) items++
		})
		return { xp: xp, items: items }
	}
	function handle(server, text) {
		var a = text.split(/\s+/), level = end(server)
		switch (a[0]) {
			case 'state': {
				var p = portal(level), hits = eggs(level, p)
				out('state ' + a[1] + ' portal=' + (p == null ? 'none' : p.x + ',' + p.y + ',' + p.z) + ' dragons=' + dragons(level)
					+ ' previously=' + fightData(level).getBoolean('PreviouslyKilled') + ' eggs=' + hits.length + ' egg_items=' + sums(level).items
					+ ' at=' + (hits.length ? hits.map(h => h.x + ',' + h.y + ',' + h.z).join(';') : '-'))
				return
			}
			case 'await': waiting = parseInt(a[1]) * 20; return
			case 'crystals': {
				var c = portal(level)
				if (c == null) throw 'no exit portal yet'
				var far = a[1] == 'near' ? 2 : 7
				;[[far, 0], [-far, 0], [0, far], [0, -far]].forEach(d => run(server, 'execute in minecraft:the_end run summon minecraft:end_crystal '
					+ (c.x + d[0] + 0.5) + ' ' + (c.y + 1) + ' ' + (c.z + d[1] + 0.5) + ' {ShowBottom:0b}'))
				level.dragonFight().tryRespawn()
				out('crystals called ' + far + ' out from ' + c.x + ',' + c.y + ',' + c.z)
				return
			}
			case 'slay':
				if (dragons(level) != 1) throw 'dragons alive: ' + dragons(level)
				run(server, 'execute in minecraft:the_end run kill @e[type=minecraft:experience_orb,x=0,y=70,z=0,distance=..400]')
				run(server, 'data merge entity @e[type=minecraft:ender_dragon,limit=1] {Health:0f}')
				slain = { label: a[1], left: 1200, gone: 0, xp: 0 }
				out('slay ' + a[1])
				return
			case 'take': {
				var h = eggs(level, portal(level))
				h.forEach(e => run(server, 'execute in minecraft:the_end run setblock ' + e.x + ' ' + e.y + ' ' + e.z + ' minecraft:air'))
				out('take taken=' + h.length)
				return
			}
			default: throw 'unknown ' + a[0]
		}
	}
	ServerEvents.tick(event => {
		if (waiting == null && slain == null) return
		try {
			var level = end(event.server), n = dragons(level)
			if (waiting != null && (n > 0 || --waiting <= 0)) { out(n > 0 ? 'dragon alive' : 'dragon late'); waiting = null }
			if (slain != null) {
				slain.xp = Math.max(slain.xp, sums(level).xp)
				if (n == 0) slain.gone++
				if (slain.gone >= 40) { out('dead ' + slain.label + ' xp=' + slain.xp); slain = null }
				else if (--slain.left <= 0) { out('dead ' + slain.label + ' late'); slain = null }
			}
		} catch (err) { out('error ' + err); waiting = null; slain = null }
	})
	ServerEvents.commandRegistry(e => {
		const { commands: C } = e
		e.register(C.literal('zeg').requires(s => s.hasPermission(2))
			.then(C.argument('args', $EStr.greedyString())
				.executes(ctx => {
					try { handle(ctx.source.server, String($EStr.getString(ctx, 'args'))) } catch (err) { out('error ' + err) }
					return 1
				})))
	})
})()
