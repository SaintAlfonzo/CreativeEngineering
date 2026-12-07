// SPDX-License-Identifier: GPL-3.0-only
// Scratch-only probe (never in the pack): copy into a scratch server's kubejs/server_scripts as zz_rft_probe.js.
// Room for Two fork rows (room-for-two-fork #2, #4, #5; tests SQ-RFT-02 to -07, run r1206pr 2026-12-06). Entities are
// named by scoreboard tag (overworld) or, for players and bots, by player name. Output lines start with "[zrft]".
//   zrft marry A B STATE        MCA family tree: A and B partners in STATE (ENGAGED, MARRIED_TO_VILLAGER,
//                               MARRIED_TO_PLAYER, SINGLE), both nodes
//   zrft sethome A X Y Z        HOME memory of villager A = that bed (and its bed POI taken)
//   zrft state A                sleeping, bed, slot, side, HOME, box
//   zrft home A                 SleepPlanner.home: the bed A's sleep behavior walks to now
//   zrft pickall BOT TAG        each sleeping entity with TAG: BOT stands 1.5 blocks out on the sleeper's drawn side,
//                               a ray from its eyes to the drawn point (bed center + 0.25 toward the side, as
//                               LivingEntityRendererMixin draws it) must hit the sleeper (as the client's pick); then
//                               BOT right-clicks it (Player.interactOn) and the sleeper must be awake
//   zrft couple A B             tonight's night number, where A and B sleep, and what CouplePlan expects; tallies
//   zrft couplesum              tallies of the couple lines so far
//   zrft wake A                 A stops sleeping (players and mobs)
//   zrft selftest TAG            every accessor route the probe uses, on the first entity with TAG (route= lines)
// Rhino on the server (r1206pr rft_res, 2026-12-07): Entity.getUUID is unreachable on MCA villagers (MCA's
// EntityRelationship declares its own getUUID), KubeJS getType() is the id string, level.dimension is KubeJS's
// property, Direction steps are invisible, getSlot(int) shadows getSlot(LivingEntity): see the helpers below.
(() => {
	const $RFTStr = Java.loadClass('com.mojang.brigadier.arguments.StringArgumentType')
	const $RFTTree = Java.loadClass('forge.net.mca.server.world.data.FamilyTree')
	const $RFTState = Java.loadClass('forge.net.mca.entity.ai.relationship.RelationshipState')
	const $RFTTracker = Java.loadClass('sircow.roomfortwo.util.BedOccupancyTracker')
	const $RFTBox = Java.loadClass('sircow.roomfortwo.util.SleepingHitbox')
	const $RFTPlan = Java.loadClass('sircow.roomfortwo.util.CouplePlan')
	const $RFTPlanner = Java.loadClass('sircow.roomfortwo.sleep.SleepPlanner')
	const $RFTMem = Java.loadClass('net.minecraft.world.entity.ai.memory.MemoryModuleType')
	const $RFTGlobal = Java.loadClass('net.minecraft.core.GlobalPos')
	const $RFTPos = Java.loadClass('net.minecraft.core.BlockPos')
	const $RFTVec = Java.loadClass('net.minecraft.world.phys.Vec3')
	const $RFTProj = Java.loadClass('net.minecraft.world.entity.projectile.ProjectileUtil')
	const $RFTHand = Java.loadClass('net.minecraft.world.InteractionHand')
	const $RFTLevel = Java.loadClass('net.minecraft.world.level.Level')
	const tally = { nights: 0, both: 0, shared: 0, apart: 0, match: 0, mismatch: 0, expApart: 0 }
	const routes = {}
	function out(s) { console.info('[zrft] ' + s) }
	// first route of a list that does not throw; the winning route is logged once per key
	function tryRoutes(key, fns) {
		let errs = []
		for (let i = 0; i < fns.length; i++) {
			try {
				let r = fns[i]()
				if (routes[key] !== i) { routes[key] = i; out('route ' + key + '=' + i) }
				return r
			} catch (err) { errs.push(i + ':' + err) }
		}
		throw key + ' unreachable: ' + errs.join(' | ')
	}
	// JSON.stringify is Gson-backed here and prints 30 as 30.0: write maps by hand
	function js(o) { return '{' + Object.keys(o).map(k => '"' + k + '":' + Math.round(o[k])).join(',') + '}' }
	function p3(p) { return p == null ? 'none' : p.getX() + ',' + p.getY() + ',' + p.getZ() }
	function typeOf(e) { return String(e.getType()) }
	function treeOf(server) { return $RFTTree.get(server.overworld()) }
	// UUID: MCA's FamilyTree node id (always there for an entity the tree knows; getOrCreate adds it)
	function uuidOf(server, e) {
		return tryRoutes('uuid', [
			() => treeOf(server).getOrCreate(e).id(),
			() => e.getUUID(),
			() => e.getNbt().getUUID('UUID')
		])
	}
	function sleeping(e) { return e.isSleeping() == true }
	function bedOf(e) { return sleeping(e) ? e.getSleepingPos().orElse(null) : null }
	function homeOf(e) {
		// players have a Brain without HOME ("Unregistered memory fetched"): no home
		if (!e.getBrain || typeOf(e) == 'minecraft:player') return null
		let m = e.getBrain().getMemory($RFTMem.HOME)
		return m.isPresent() ? m.get().pos() : null
	}
	function slotOf(e) {
		return tryRoutes('slot', [
			() => $RFTTracker['getSlot(net.minecraft.world.entity.LivingEntity)'](e),
			() => $RFTTracker.getSlot(e)
		])
	}
	function sideOf(slot) { return $RFTBox.sideOfSlot(slot) }
	// Direction by hand (enum methods getStepX / getClockWise are not reachable): [stepX, stepZ] of the facing's clockwise
	const CW = { north: [1, 0], east: [0, 1], south: [-1, 0], west: [0, -1] }
	function cwStep(facing) {
		let n = String(facing).toLowerCase()
		if (!CW[n]) throw 'facing ' + n
		return CW[n]
	}
	function overworldKey(server) {
		return tryRoutes('dimkey', [
			() => { let k = $RFTLevel.OVERWORLD; if (k == null) throw 'null'; return k },
			() => server.overworld().dimension()
		])
	}
	function state(e) {
		let sl = sleeping(e)
		let slot = sl ? slotOf(e) : 'na'
		let side = sl ? sideOf(slot) : 'na'
		let b = e.getBoundingBox()
		return 'state ' + e.getId() + ' type=' + typeOf(e) + ' sleeping=' + sl + ' bed=' + p3(bedOf(e)) +
			' slot=' + slot + ' side=' + side + ' home=' + p3(homeOf(e)) +
			' box=' + [b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ].map(v => Number(v).toFixed(3)).join(',')
	}
	function find(server, name) {
		let pl = server.getPlayerList().getPlayerByName(name)
		if (pl != null) return [pl]
		let found = []
		server.overworld().getAllEntities().forEach(e => { if (e.getTags().contains(name)) found.push(e) })
		return found
	}
	function one(server, name) {
		let f = find(server, name)
		if (f.length != 1) throw 'expected one entity for ' + name + ', found ' + f.length
		return f[0]
	}
	function marry(server, a, b, st) {
		let tree = treeOf(server)
		let s = $RFTState.valueOf(st)
		tree.getOrCreate(a).updatePartner(b, s)
		tree.getOrCreate(b).updatePartner(a, s)
		tree.setDirty()
		let ua = uuidOf(server, a), ub = uuidOf(server, b)
		let na = tree.getOrEmpty(ua).get()
		let nb = tree.getOrEmpty(ub).get()
		out('marry ' + a.getId() + ' ' + b.getId() + ' state=' + na.getRelationshipState() + ' b_state=' + nb.getRelationshipState() +
			' partner_ok=' + (String(na.partner()) == String(ub) && String(nb.partner()) == String(ua)))
	}
	function sethome(server, v, x, y, z) {
		let level = server.overworld()
		let pos = new $RFTPos(x, y, z)
		let gp = $RFTGlobal.of(overworldKey(server), pos)
		tryRoutes('setmem', [
			() => v.getBrain().setMemory($RFTMem.HOME, gp),
			() => v.getBrain().setMemoryWithExpiry($RFTMem.HOME, gp, 100000000)
		])
		let taken = 'skip'
		try {
			// any POI type at exactly that position (the bed); Holder.is(...) is overloaded, so no type filter
			taken = level.getPoiManager().take(h => true, (h, p) => p.equals(pos), pos, 1).isPresent()
		} catch (err) { taken = 'error ' + err }
		out('sethome ' + v.getId() + ' home=' + p3(homeOf(v)) + ' poi_taken=' + taken)
	}
	function pickall(server, botName, tag) {
		let bot = one(server, botName)
		let n = 0, hit = 0, woke = 0, slots = {}
		find(server, tag).forEach(v => {
			if (!sleeping(v)) { out('pick ' + v.getId() + ' not sleeping'); return }
			n++
			let bed = bedOf(v)
			let st = cwStep(v.getBedOrientation())
			let slot = slotOf(v)
			let side = sideOf(slot)
			slots[slot] = (slots[slot] || 0) + 1
			let s = side == 0 ? 1 : side
			let dx = bed.getX() + 0.5 + st[0] * 0.25 * side
			let dz = bed.getZ() + 0.5 + st[1] * 0.25 * side
			// the drawn body: a sleeper lies at bed y + 0.6875 (vanilla setPosToBed), its body about 0.5 thick; aim at its middle
			// (r1206pr rft_res2: the old aim, bed top + 0.1, was inside the mattress, under the body)
			let dy = bed.getY() + 0.6875 + 0.25
			// the bot stands 1.5 blocks out from the bed's center line on that side (middle sleepers: the FIRST side)
			let bx = bed.getX() + 0.5 + st[0] * 1.5 * s
			let bz = bed.getZ() + 0.5 + st[1] * 1.5 * s
			server.runCommandSilent('tp ' + botName + ' ' + bx.toFixed(3) + ' ' + bed.getY() + ' ' + bz.toFixed(3))
			let eye = bot.getEyePosition()
			let to = new $RFTVec(dx, dy, dz)
			let dir = to.subtract(eye).normalize()
			let end = eye.add(dir.scale(4.5))
			let r = $RFTProj.getEntityHitResult(bot, eye, end, bot.getBoundingBox().expandTowards(dir.scale(4.5)).inflate(1.0), e => !e.isSpectator() && e.isPickable(), 4.5 * 4.5)
			let got = r == null ? 'none' : String(r.getEntity().getId())
			let ok = r != null && r.getEntity().getId() == v.getId()
			if (ok) hit++
			let res = bot.interactOn(v, $RFTHand.MAIN_HAND)
			let awake = !sleeping(v)
			if (awake) woke++
			out('pick ' + v.getId() + ' slot=' + slot + ' side=' + side + ' aim=' + dx.toFixed(2) + ',' + dy.toFixed(2) + ',' + dz.toFixed(2) +
				' eye=' + Number(eye.x()).toFixed(2) + ',' + Number(eye.y()).toFixed(2) + ',' + Number(eye.z()).toFixed(2) +
				' hit=' + got + ' ok=' + ok + ' click=' + res + ' woke=' + awake)
		})
		out('pickall n=' + n + ' hit=' + hit + ' woke=' + woke + ' slots=' + js(slots))
	}
	function couple(server, a, b) {
		let level = server.overworld()
		let night = $RFTPlan.night(level.getDayTime())
		let ha = homeOf(a), hb = homeOf(b)
		let ba = bedOf(a), bb = bedOf(b)
		let ua = uuidOf(server, a), ub = uuidOf(server, b)
		let ea = (ha == null || hb == null) ? null : $RFTPlan.villagerBed(ua, ha, ub, hb, night)
		let eb = (ha == null || hb == null) ? null : $RFTPlan.villagerBed(ub, hb, ua, ha, night)
		let expApart = ea != null && eb != null && !ea.equals(eb)
		tally.nights++
		if (expApart) tally.expApart++
		let both = ba != null && bb != null
		let verdict = 'not-both-asleep'
		if (both) {
			tally.both++
			if (ba.equals(bb)) tally.shared++
			else tally.apart++
			let m = ea != null && eb != null && ba.equals(ea) && bb.equals(eb)
			if (m) tally.match++
			else tally.mismatch++
			verdict = m ? 'match' : 'MISMATCH'
		}
		out('couple night=' + night + ' a_bed=' + p3(ba) + ' b_bed=' + p3(bb) + ' a_exp=' + p3(ea) + ' b_exp=' + p3(eb) +
			' a_home=' + p3(ha) + ' b_home=' + p3(hb) + ' exp_apart=' + expApart + ' ' + verdict)
	}
	function wake(server, name) {
		let x = one(server, name)
		if (sleeping(x)) tryRoutes('wake', [() => x.stopSleepInBed(true, true), () => x.stopSleeping()])
		out('wake ' + x.getId() + ' sleeping=' + sleeping(x))
	}
	function selftest(server, tag) {
		let e = one(server, tag)
		let checks = {
			type: () => typeOf(e), id: () => e.getId(), sleeping: () => sleeping(e), bed: () => p3(bedOf(e)),
			home: () => p3(homeOf(e)), uuid: () => String(uuidOf(server, e)), slot: () => sleeping(e) ? slotOf(e) : 'na',
			facing: () => sleeping(e) ? cwStep(e.getBedOrientation()).join('/') : 'na', dimkey: () => String(overworldKey(server)),
			daytime: () => server.overworld().getDayTime(), night: () => $RFTPlan.night(server.overworld().getDayTime()),
			box: () => String(e.getBoundingBox().minX)
		}
		Object.keys(checks).forEach(k => { try { out('selftest ' + k + '=' + checks[k]()) } catch (err) { out('selftest ' + k + ' FAIL ' + err) } })
	}
	ServerEvents.commandRegistry(e => {
		const { commands: C } = e
		e.register(C.literal('zrft').requires(s => s.hasPermission(2)).then(C.argument('args', $RFTStr.greedyString())
			.executes(ctx => {
				let server = ctx.source.server
				let a = String($RFTStr.getString(ctx, 'args')).trim().split(/\s+/)
				try {
					let v = a[0]
					if (v == 'marry') marry(server, one(server, a[1]), one(server, a[2]), a[3])
					else if (v == 'sethome') sethome(server, one(server, a[1]), parseInt(a[2]), parseInt(a[3]), parseInt(a[4]))
					else if (v == 'state') find(server, a[1]).forEach(x => out(state(x)))
					else if (v == 'home') {
						let x = one(server, a[1])
						let r = $RFTPlanner.home(server.overworld(), x, x.getBrain().getMemory($RFTMem.HOME))
						out('home ' + x.getId() + ' own=' + p3(homeOf(x)) + ' tonight=' + (r.isPresent() ? p3(r.get().pos()) : 'none'))
					}
					else if (v == 'pickall') pickall(server, a[1], a[2])
					else if (v == 'couple') couple(server, one(server, a[1]), one(server, a[2]))
					else if (v == 'wake') wake(server, a[1])
					else if (v == 'selftest') selftest(server, a[1])
					else if (v == 'couplesum') out('couplesum ' + js(tally))
					else out('unknown verb ' + v)
				} catch (err) { out('error ' + err) }
				out('done ' + a[0])
				return 1
			})))
	})
})()
