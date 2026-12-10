// SPDX-License-Identifier: GPL-3.0-only
// Scratch-only probe (r1210 elb rows, 2026-12-10): the live hold, immunity and Shocked level of a player, perfBot bot or
// tagged mob, read from Creative Common's public statics (effect/WireHold.held, effect/Shocked.immune, Shocked.level).
// qrun copies it into a scratch server's kubejs/server_scripts as zz_elbq_probe.js; never into the pack.
//   /elbq WHO     WHO = an online player or bot name, else an entity tag (every entity carrying it, all levels)
//   "[elbq] who=WHO held=true|false immune=true|false shocked=N health=H x=X y=Y z=Z" per match, then "[elbq] who=WHO n=N"
//   /elbq line WHO   WHO = an online player or bot name (r1210 fix round, 2026-12-10, rows elb_lines.qb): the player's
//   lines as LineShocks sees them (electrified_blocks.md section 2 "Lines"): one line per rod hook (player.fishing) and
//   per mob leashed to WHO (all levels), then a count:
//   "[elbq] line who=WHO kind=rod|lead end=NAME ex=X ey=Y ez=Z ground=true|false nograv=true|false from=X,Y,Z to=X,Y,Z
//    len=L cells=N cross=X,Y,Z=BLOCK;... wires=W|na"   then   "[elbq] line who=WHO lines=N"
//   from = hand (x, eyeY - 0.45, z), to = hook position or the mob's middle (y + height / 2), cut at the kind's reach
//   (rod 33, lead 11), as LineShocks.Line.from/to and LineRules.clamp. cells = blocks the straight segment passes through
//   (sampled every 0.02 blocks); cross = the non-air ones with their block id; wires = Immersive Engineering wire
//   collision entries in those cells (na when unreadable). nograv=true on a hook = LineShocks holds it stuck on a power
//   line (Line.hold). Live row tier is package-private in Creative Engineering: read the row with elb_rows.py.
// Not run live before r1210: the runner rehearses one call first (gotchas: a new probe command gets one live call).
(() => {
	const $ElbqArgs = Java.loadClass('com.mojang.brigadier.arguments.StringArgumentType')
	const $ElbqHold = Java.loadClass('com.SaintAlfonzo.creativecommon.effect.WireHold')
	const $ElbqShocked = Java.loadClass('com.SaintAlfonzo.creativecommon.effect.Shocked')
	let elbqOut = function (s) { console.info('[elbq] ' + s) }
	let elbqFix = function (v) { return Number(v).toFixed(2) }
	let elbqLine = function (who, e) {
		let held = 'error', immune = 'error', level = 'error'
		try { held = String($ElbqHold.held(e)) } catch (err) { held = 'error:' + err }
		try { immune = String($ElbqShocked.immune(e)) } catch (err) { immune = 'error:' + err }
		try { level = String($ElbqShocked.level(e)) } catch (err) { level = 'error:' + err }
		elbqOut('who=' + who + ' held=' + held + ' immune=' + immune + ' shocked=' + level + ' health=' +
			(Math.round(Number(e.getHealth()) * 10) / 10) + ' x=' + elbqFix(e.getX()) + ' y=' + elbqFix(e.getY()) + ' z=' + elbqFix(e.getZ()))
	}
	let elbqReport = function (server, who) {
		let n = 0
		try {
			let p = server.getPlayerList().getPlayerByName(who)
			if (p != null) {
				elbqLine(who, p)
				n = 1
			} else {
				let levels = server.getAllLevels().iterator()
				while (levels.hasNext()) {
					let level = levels.next()
					let all = level.getAllEntities().iterator()
					while (all.hasNext()) {
						let e = all.next()
						if (e.getTags().contains(who) && e.getHealth !== undefined) {
							elbqLine(who, e)
							n++
						}
					}
				}
			}
		} catch (err) { elbqOut('who=' + who + ' error=' + err) }
		elbqOut('who=' + who + ' n=' + n)
	}
	const $ElbqPos = Java.loadClass('net.minecraft.core.BlockPos')
	let elbqWires = null
	let elbqWireCount = function (level, bp) {
		try {
			if (elbqWires == null) elbqWires = Java.loadClass('blusunrize.immersiveengineering.api.wires.GlobalWireNetwork')
			return Number(elbqWires.getNetwork(level).getCollisionData().getCollisionInfo(bp).size())
		} catch (err) { return -1 }
	}
	let elbqBlockId = function (state) {
		try { return String(state.getBlock().getId()) } catch (err) { return String(state) }
	}
	let elbqSegment = function (level, who, kind, endName, end, from, to, reach) {
		let dx = to[0] - from[0], dy = to[1] - from[1], dz = to[2] - from[2]
		let len = Math.sqrt(dx * dx + dy * dy + dz * dz)
		if (len > reach && len > 0) {
			let f = reach / len
			to = [from[0] + dx * f, from[1] + dy * f, from[2] + dz * f]
			dx = to[0] - from[0]; dy = to[1] - from[1]; dz = to[2] - from[2]
			len = reach
		}
		let steps = Math.max(1, Math.ceil(len / 0.02))
		let seen = {}, order = []
		for (let i = 0; i <= steps; i++) {
			let t = i / steps
			let cx = Math.floor(from[0] + dx * t), cy = Math.floor(from[1] + dy * t), cz = Math.floor(from[2] + dz * t)
			let key = cx + ',' + cy + ',' + cz
			if (!seen[key]) { seen[key] = true; order.push([cx, cy, cz]) }
		}
		let cross = [], wires = 0, wiresOk = true
		for (let j = 0; j < order.length; j++) {
			let c = order[j]
			let bp = new $ElbqPos(c[0], c[1], c[2])
			let st = level.getBlockState(bp)
			if (!st.isAir()) cross.push(c[0] + ',' + c[1] + ',' + c[2] + '=' + elbqBlockId(st))
			let w = elbqWireCount(level, bp)
			if (w < 0) wiresOk = false
			else wires += w
		}
		let ground = 'na', nograv = 'na'
		try { ground = String(end.isOnGround()) } catch (err) { ground = 'na' }
		try { nograv = String(end.isNoGravity()) } catch (err) { nograv = 'na' }
		elbqOut('line who=' + who + ' kind=' + kind + ' end=' + endName + ' ex=' + elbqFix(end.getX()) + ' ey=' + elbqFix(end.getY()) +
			' ez=' + elbqFix(end.getZ()) + ' ground=' + ground + ' nograv=' + nograv +
			' from=' + elbqFix(from[0]) + ',' + elbqFix(from[1]) + ',' + elbqFix(from[2]) +
			' to=' + elbqFix(to[0]) + ',' + elbqFix(to[1]) + ',' + elbqFix(to[2]) + ' len=' + elbqFix(len) +
			' cells=' + order.length + ' cross=' + (cross.length ? cross.join(';') : '-') + ' wires=' + (wiresOk ? wires : 'na'))
	}
	let elbqLines = function (server, who) {
		let n = 0
		try {
			let p = server.getPlayerList().getPlayerByName(who)
			if (p == null) {
				elbqOut('line who=' + who + ' player=none')
			} else {
				let level = p.getLevel()
				let from = [Number(p.getX()), Number(p.getEyeY()) - 0.45, Number(p.getZ())]
				let hook = null
				try { hook = p.fishing } catch (err) { hook = null }
				if (hook != null) {
					elbqSegment(level, who, 'rod', 'hook', hook, from, [Number(hook.getX()), Number(hook.getY()), Number(hook.getZ())], 33)
					n++
				}
				let levels = server.getAllLevels().iterator()
				while (levels.hasNext()) {
					let lv = levels.next()
					let all = lv.getAllEntities().iterator()
					while (all.hasNext()) {
						let e = all.next()
						if (e.getLeashHolder === undefined) continue
						let h = null
						try { h = e.getLeashHolder() } catch (err) { h = null }
						if (h == null || Number(h.getId()) != Number(p.getId())) continue
						let mid = Number(e.getY()) + 0.5 * Number(e.getBbHeight())
						elbqSegment(lv, who, 'lead', String(e.getName().getString()), e, from, [Number(e.getX()), mid, Number(e.getZ())], 11)
						n++
					}
				}
			}
		} catch (err) { elbqOut('line who=' + who + ' error=' + err) }
		elbqOut('line who=' + who + ' lines=' + n)
	}
	ServerEvents.commandRegistry(e => {
		const { commands: C } = e
		e.register(C.literal('elbq').requires(s => s.hasPermission(2))
			.then(C.literal('line').then(C.argument('who', $ElbqArgs.word())
				.executes(ctx => { elbqLines(ctx.source.server, String($ElbqArgs.getString(ctx, 'who'))); return 1 })))
			.then(C.argument('who', $ElbqArgs.word())
				.executes(ctx => { elbqReport(ctx.source.server, String($ElbqArgs.getString(ctx, 'who'))); return 1 })))
	})
})()
