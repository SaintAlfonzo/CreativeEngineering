// SPDX-License-Identifier: GPL-3.0-only
// Scratch-only probe for run r1231 (tools/scratch_query/batches/r1231/a_server.qb). qrun.py copies it into a scratch
// server's kubejs/server_scripts; never into the pack.
//   /zr31 hit NAME KIND AMOUNT   damage of KIND to player NAME: drown, berry, void, or sonic and beam (a Warden's and a Guardian's magic
//                                damage) from the entity tagged zr31src
//   /zr31 fog LABEL              singleplayer client (k_client.qb, by --file): "fog LABEL START-END", the Nether fog at the camera in blocks
//   /zr31 nograce NAME           ends the new player's hour without temperature damage
// Output: "[zr31] ..." lines in logs/latest.log.
(() => {
	const $ZStr = Java.loadClass('com.mojang.brigadier.arguments.StringArgumentType')
	const $ZSource = Java.loadClass('net.minecraft.world.damagesource.DamageSource')
	function out(s) { console.info('[zr31] ' + s) }
	function tagged(server, tag) {
		var hit = null
		server.getAllLevels().forEach(level => {
			level.getAllEntities().forEach(e => { if (hit == null && e != null && !e.isRemoved() && e.getTags().contains(tag)) hit = e })
		})
		return hit
	}
	function run(server, line) {
		try {
			var a = String(line).split(' ')
			if (a[0] == 'fog') {
				var span = Java.loadClass('com.SaintAlfonzo.creativecompat.fog.BiomeFog').span()
				out('fog ' + a[1] + ' ' + Math.round(span.start()) + '-' + Math.round(span.end())); return
			}
			var p = server.getPlayerList().getPlayerByName(a[1])
			if (p == null) { out('error no player ' + a[1]); return }
			if (a[0] == 'nograce') {
				p.getPersistentData().getCompound('PlayerPersisted').putInt('creativeatmosphere:temp_grace_left', 0)
				out('nograce ' + a[1]); return
			}
			if (a[0] != 'hit') { out('error unknown verb ' + a[0]); return }
			var by = tagged(server, 'zr31src'), src = null
			if (a[2] == 'drown') src = $ZSource.DROWN
			else if (a[2] == 'berry') src = $ZSource.SWEET_BERRY_BUSH
			else if (a[2] == 'frost') src = Java.loadClass('com.SaintAlfonzo.creativeatmosphere.temperature.TempEffects').HYPOTHERMIA
			else if (a[2] == 'void') src = $ZSource.OUT_OF_WORLD
			else if (by == null) { out('error no source entity'); return }
			else if (a[2] == 'sonic') src = $ZSource.sonicBoom(by)
			else if (a[2] == 'beam') src = $ZSource.indirectMagic(by, by)
			if (src == null) { out('error unknown kind ' + a[2]); return }
			p.attack(src, parseFloat(a[3]))
			out('hit ' + a[1] + ' ' + a[2])
		} catch (err) { out('error ' + err) }
	}
	ServerEvents.commandRegistry(e => {
		const { commands: C } = e
		e.register(C.literal('zr31').then(C.argument('line', $ZStr.greedyString()).executes(ctx => {
			run(ctx.source.server, $ZStr.getString(ctx, 'line'))
			return 1
		})))
	})
})()
