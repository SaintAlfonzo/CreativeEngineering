// SPDX-License-Identifier: GPL-3.0-only
// Scratch-only probe (r1210 elb rows, 2026-12-10): the live hold, immunity and Shocked level of a player, perfBot bot or
// tagged mob, read from Creative Common's public statics (effect/WireHold.held, effect/Shocked.immune, Shocked.level).
// qrun copies it into a scratch server's kubejs/server_scripts as zz_elbq_probe.js; never into the pack.
//   /elbq WHO     WHO = an online player or bot name, else an entity tag (every entity carrying it, all levels)
//   "[elbq] who=WHO held=true|false immune=true|false shocked=N health=H x=X y=Y z=Z" per match, then "[elbq] who=WHO n=N"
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
	ServerEvents.commandRegistry(e => {
		const { commands: C } = e
		e.register(C.literal('elbq').requires(s => s.hasPermission(2))
			.then(C.argument('who', $ElbqArgs.word())
				.executes(ctx => { elbqReport(ctx.source.server, String($ElbqArgs.getString(ctx, 'who'))); return 1 })))
	})
})()
