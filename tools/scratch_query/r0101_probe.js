// SPDX-License-Identifier: GPL-3.0-only
// Scratch-only probe for run r0101 (tools/scratch_query/batches/r0101/s_build.qb). qrun.py copies it into a scratch server's
// kubejs/server_scripts; never into the pack.
//   /zr01 shock NAME KIND AMOUNT   one hit on player NAME: KIND is a damage id (ieRazorShock, tesla_coil, zap, cactus, ...) as a plain
//                                  source, or ietesla_low, ietesla_high (Immersive Engineering's own Tesla Coil sources, which ask the
//                                  worn armor first). Health is set to full and the hit cooldown cleared before each hit.
//   /zr01 pending X Y Z              is a block tick scheduled for the block there (a firefly bush keeps one at night)
//   /zr01 free NAME X1 Y1 Z1 X2 Y2 Z2   can a box that size be there, asked as the game asks for a moving player (collision shapes)
// Output: "[zr01] shock NAME KIND took=N" (health and absorption lost) in logs/latest.log.
(() => {
	const $Z1Str = Java.loadClass('com.mojang.brigadier.arguments.StringArgumentType')
	const $Z1Source = Java.loadClass('net.minecraft.world.damagesource.DamageSource')
	const $Z1Ie = Java.loadClass('blusunrize.immersiveengineering.common.util.IEDamageSources')
	const $Z1Box = Java.loadClass('net.minecraft.world.phys.AABB')
	const $Z1Pos = Java.loadClass('net.minecraft.core.BlockPos')
	function out(s) { console.info('[zr01] ' + s) }
	ServerEvents.commandRegistry(e => {
		const { commands: C } = e
		e.register(C.literal('zr01').then(C.argument('line', $Z1Str.greedyString()).executes(ctx => {
			try {
				var a = String($Z1Str.getString(ctx, 'line')).split(' ')
				if (a[0] == 'pending') {
					var lv = ctx.source.server.overworld(), at = new $Z1Pos(parseInt(a[1]), parseInt(a[2]), parseInt(a[3]))
					var b = lv.getBlockState(at).getBlock()
					out('pending ' + a.slice(1).join(' ') + ' block=' + b.getDescriptionId() + ' day=' + lv.isDay() + ' scheduled=' +
						(lv.getBlockTicks().hasScheduledTick(at, b) || lv.getBlockTicks().willTickThisTick(at, b)))
					return 1
				}
				if (a[0] == 'free') {
					var c = a.slice(2).map(parseFloat)
					out('free ' + a[1] + ' ' + ctx.source.server.overworld().noCollision(new $Z1Box(c[0], c[1], c[2], c[3], c[4], c[5])))
					return 1
				}
				var p = ctx.source.server.getPlayerList().getPlayerByName(a[1])
				if (a[0] != 'shock' || p == null) { out('error bad call ' + a.join(' ')); return 0 }
				var amount = parseFloat(a[3])
				p.setHealth(p.getMaxHealth())
				p.invulnerableTime = 0
				var before = p.getHealth() + p.getAbsorptionAmount()
				if (a[2] == 'ietesla_low') $Z1Ie.causeTeslaDamage(amount, true).apply(p)
				else if (a[2] == 'ietesla_high') $Z1Ie.causeTeslaDamage(amount, false).apply(p)
				else p.attack(new $Z1Source(a[2]), amount)
				out('shock ' + a[1] + ' ' + a[2] + ' took=' + (Math.round((before - p.getHealth() - p.getAbsorptionAmount()) * 100) / 100))
			} catch (err) { out('error ' + err) }
			return 1
		})))
	})
})()
