// SPDX-License-Identifier: GPL-3.0-only
// Player actions inside the server tick, for tools/perf/suite/plans/followup.py (feature_writeup/perf_suite.md).
// Scratch-only: the suite copies it into its scratch server's kubejs/server_scripts (group field `probes`), never into
// the pack.
//
// Why: a command sent over RCON runs between two ticks, so the tick log and its MSPT never see it. This probe runs a
// job's actions in ServerEvents.tick, which counts, and times each one itself.
//
//   /fu job NAME DELAY EVERY COUNT ACTION ARGS...   COUNT actions, one per EVERY ticks, the first after DELAY ticks
//       (NAME is one word). A name that starts with _ sets no part markers (a helper job beside the measured one). The
//       tick log gets `part:NAME` just before the first action and `part:after_NAME` after the last one.
//       Placeholders {i}, {i%16*4+2000}, {i/16*4-60} are the action number (whole-number division).
//     cmd COMMAND                     a console command
//     try COMMAND                     the same, but a command that finds nothing is counted, not a fail
//     list CMD | CMD | ...            the i-th command of the list, round and round
//     use P X Y Z                     P right-clicks the block with what it holds; an opened menu is synced and closed
//     seq P X Y Z STEP STEP ...       menu clicks, one step per action, round and round: open, close, 5L, 5R (left and
//                                     right click on menu slot 5), 5S (shift-click), b3 (menu button 3),
//                                     g5=ID*N (puts a stack in slot 5), m0 (shift-click result slot 0; empty = a fail),
//                                     clear (empties P's inventory)
//     fell P X Y Z COLS SPACING TREES HEIGHT   chops 2 x 2 trees one break per action, in rows from X Z
//     vein P X Y Z COLS SPACING       Ore Excavation on the i-th 4 x 4 x 4 ore cube in rows from X Z (its start call,
//                                     which the client's key packet makes on the server)
//     trade P TAG                     a trade with the i-th villager carrying TAG, through its merchant menu
//     pupcol                          one noise column as Alex's Mobs' pupfish search builds it
//   /fu stat                          one line per job: actions, fails, first error, mean and max microseconds, results
//   /fu asleep TAG                    how many villagers carrying TAG are loaded, and how many of them sleep
//   /fu clear                         forgets every job
//   /fu kitchen P X Y Z               item sources of the Cooking for Blockheads kitchen at X Y Z, recipes by status
;(() => {
	const $FUtil = Java.loadClass('net.minecraft.Util')
	const $FStr = Java.loadClass('com.mojang.brigadier.arguments.StringArgumentType')
	const $FPos = Java.loadClass('net.minecraft.core.BlockPos')
	const $FDir = Java.loadClass('net.minecraft.core.Direction')
	const $FVec3 = Java.loadClass('net.minecraft.world.phys.Vec3')
	const $FAABB = Java.loadClass('net.minecraft.world.phys.AABB')
	const $FHit = Java.loadClass('net.minecraft.world.phys.BlockHitResult')
	const $FHand = Java.loadClass('net.minecraft.world.InteractionHand')
	const $FClick = Java.loadClass('net.minecraft.world.inventory.ClickType')
	const $FVillager = Java.loadClass('net.minecraft.world.entity.npc.Villager')

	let jobs = []

	function player(server, name) {
		let p = server.getPlayerList().getPlayerByName(name)
		if (p == null) throw new Error('no player ' + name)
		return p
	}
	function pos(x, y, z) { return new $FPos(parseInt(x), parseInt(y), parseInt(z)) }
	function shortClass(o) { let s = String(o.getClass().getName()); return s.substring(s.lastIndexOf('.') + 1) }
	function add(map, key, n) { map[key] = (map[key] || 0) + n }
	function itemId(st) { return String(st.getItem()) }

	// "{i%16*4+2000}" -> number, usual precedence, whole-number division
	function fill(text, i) {
		return text.replace(/\{(i(?:[%*\/+-]\d+)*)\}/g, function (all, expr) {
			let ops = expr.match(/[%*\/+-]\d+/g) || []
			let sum = 0, term = i
			for (let k = 0; k < ops.length; k++) {
				let op = ops[k].charAt(0), n = parseInt(ops[k].substring(1))
				if (op == '%') term = term % n
				else if (op == '*') term = term * n
				else if (op == '/') term = Math.floor(term / n)
				else { sum += term; term = op == '-' ? -n : n }
			}
			return String(Math.round(sum + term))
		})
	}

	function run(server, line) { return server.runCommandSilent(line) }

	function open(p, x, y, z) {
		let at = pos(x, y, z)
		let hit = new $FHit(new $FVec3(at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5), $FDir.UP, at, false)
		return String(p.gameMode.useItemOn(p, p.getLevel(), p.getMainHandItem(), $FHand.MAIN_HAND, hit))
	}
	function menuOpen(p) { return shortClass(p.containerMenu) != 'InventoryMenu' }

	const ACTIONS = {
		cmd: function (server, job, a) {
			if (run(server, a) <= 0) throw new Error('command gave 0: ' + a.substring(0, 60))
		},
		try: function (server, job, a) { add(job.res, run(server, a) > 0 ? 'hit' : 'none', 1) },
		list: function (server, job, a) {
			let all = a.split(' | ')
			ACTIONS.cmd(server, job, all[job.i % all.length])
		},
		use: function (server, job, a) {
			let w = a.split(' '), p = player(server, w[0])
			let r = open(p, w[1], w[2], w[3])
			if (menuOpen(p)) {
				let menu = p.containerMenu
				menu.broadcastChanges()
				add(job.res, shortClass(menu), 1)
				let own = menu.slots.size() - 36, full = 0
				for (let k = 0; k < own; k++) if (!menu.slots.get(k).getItem().isEmpty()) full++
				add(job.res, 'filled_slots', full)
				p.doCloseContainer()
			} else {
				add(job.res, r, 1)
				if (r != 'SUCCESS' && r != 'CONSUME') throw new Error('use gave ' + r)
			}
		},
		seq: function (server, job, a) {
			let w = a.split(' '), p = player(server, w[0]), steps = w.slice(4)
			let s = steps[job.i % steps.length], menu = p.containerMenu, m
			if (s == 'open') {
				open(p, w[1], w[2], w[3])
				if (!menuOpen(p)) throw new Error('no menu opened')
				add(job.res, shortClass(p.containerMenu), 1)
			} else if (s == 'close') p.doCloseContainer()
			else if (s == 'clear') p.getInventory().clearContent()
			else if (!menuOpen(p)) throw new Error('menu closed before step ' + s)
			else if ((m = /^g(\d+)=(.+)\*(\d+)$/.exec(s))) menu.slots.get(parseInt(m[1])).set(Item.of(m[2], parseInt(m[3])))
			else if ((m = /^b(\d+)$/.exec(s))) {
				if (!menu.clickMenuButton(p, parseInt(m[1]))) throw new Error('button refused ' + s)
			} else if ((m = /^m(\d+)$/.exec(s))) {
				let out = menu.slots.get(parseInt(m[1])).getItem()
				if (out.isEmpty()) throw new Error('empty result')
				add(job.res, itemId(out), out.getCount())
				menu.clicked(parseInt(m[1]), 0, $FClick.QUICK_MOVE, p)
			} else if ((m = /^(\d+)([LRS])$/.exec(s))) {
				menu.clicked(parseInt(m[1]), m[2] == 'R' ? 1 : 0, m[2] == 'S' ? $FClick.QUICK_MOVE : $FClick.PICKUP, p)
			} else throw new Error('unknown step ' + s)
		},
		fell: function (server, job, a) {
			let w = a.split(' '), p = player(server, w[0]), level = p.getLevel()
			let y = parseInt(w[2]), cols = parseInt(w[4]), gap = parseInt(w[5]), trees = parseInt(w[6]), high = parseInt(w[7])
			let x, z
			while (true) {
				if (job.tree >= trees) { job.left = 1; return }
				x = parseInt(w[1]) + (job.tree % cols) * gap
				z = parseInt(w[3]) + Math.floor(job.tree / cols) * gap
				if (!level.getBlockState(pos(x, y + high - 1, z)).isAir()) break
				if (job.chops > 0) add(job.res, 'felled', 1)
				else add(job.res, 'missing', 1)
				job.tree++
				job.chops = 0
			}
			if (job.chops == 0) p.teleportTo(x - 1.5, y, z + 0.5)
			for (let dy = 0; dy < 4; dy++) {
				for (let k = 0; k < 4; k++) {
					let at = pos(x + (k % 2), y + dy, z + (k >> 1))
					if (level.getBlockState(at).isAir()) continue
					p.gameMode.destroyBlock(at)
					job.chops++
					add(job.res, 'chops', 1)
					if (job.chops > 200) { job.tree++; job.chops = 0; throw new Error('tree still up after 200 chops') }
					return
				}
			}
			job.tree++
			job.chops = 0
			throw new Error('trunk gone, top still there')
		},
		vein: function (server, job, a) {
			let w = a.split(' '), p = player(server, w[0]), level = p.getLevel()
			let x = parseInt(w[1]) + (job.i % parseInt(w[4])) * parseInt(w[5])
			let z = parseInt(w[3]) + Math.floor(job.i / parseInt(w[4])) * parseInt(w[5])
			let at = pos(x, w[2], z)
			p.teleportTo(x - 1.5, parseInt(w[2]), z + 0.5)
			p.getFoodData().setFoodLevel(20)
			let state = level.getBlockState(at)
			if (!p.gameMode.destroyBlock(at)) throw new Error('first block not broken')
			let agent = Java.loadClass('oreexcavation.handlers.MiningScheduler').INSTANCE
				.startMining(p, at, state, null, $FDir.UP, $FDir.NORTH)
			if (agent == null) throw new Error('excavation refused')
			add(job.res, 'started', 1)
		},
		trade: function (server, job, a) {
			let w = a.split(' '), p = player(server, w[0])
			if (!job.sellers) {
				job.sellers = []
				p.getLevel().getEntitiesOfClass($FVillager, new $FAABB(p.blockPosition()).inflate(64)).forEach(function (v) {
					if (v.getTags().contains(w[1])) job.sellers.push(v)
				})
			}
			if (job.sellers.length == 0) throw new Error('no villager with tag ' + w[1])
			let v = job.sellers[job.i % job.sellers.length]
			p.getInventory().clearContent()
			v.getInteractions().handle(p, 'trade')
			let menu = p.containerMenu
			if (shortClass(menu) != 'MerchantMenu') throw new Error('no merchant menu: ' + shortClass(menu))
			let offers = menu.getOffers(), done = false
			for (let k = 0; k < offers.size() && !done; k++) {
				let o = offers.get(k)
				if (o.isOutOfStock()) continue
				menu.setSelectionHint(k)
				menu.slots.get(0).set(o.getCostA().copy())
				menu.slots.get(1).set(o.getCostB().copy())
				let before = o.getUses()
				menu.clicked(2, 0, $FClick.QUICK_MOVE, p)
				done = o.getUses() > before
			}
			p.doCloseContainer()
			if (!done) throw new Error('no offer taken of ' + offers.size())
			add(job.res, 'trades', 1)
		},
		pupcol: function (server, job, a) {
			let level = server.overworld(), source = level.getChunkSource()
			let data = Java.loadClass('com.github.alexthe666.alexsmobs.world.AMWorldData').get(level)
			let h = data.getWaterHeight(source.getGenerator(), source.randomState(), job.i * 5003 - 20000, job.i * 7001 - 30000, level)
			add(job.res, h > level.getMinBuildHeight() ? 'water' : 'dry', 1)
		}
	}

	function act(server, job) {
		let bot = server.getPlayerList().getPlayerByName('bot1')
		if (bot != null) add(job.dims, String(bot.getLevel().dimension().location()), 1)
		let t = $FUtil.getNanos()
		try {
			ACTIONS[job.action](server, job, fill(job.args, job.i))
		} catch (err) {
			job.fails++
			if (!job.first) job.first = String(err).substring(0, 160)
		}
		let us = ($FUtil.getNanos() - t) / 1000
		job.n++
		job.sum += us
		job.max = Math.max(job.max, us)
		job.i++
		job.left--
	}

	ServerEvents.tick(event => {
		let server = event.server
		for (let k = 0; k < jobs.length; k++) {
			let job = jobs[k]
			if (job.left <= 0) continue
			job.wait--
			// a marker belongs to the tick before the piece it opens: the tick log counts the ticks after it
			if (job.wait == 0 && job.n == 0 && job.name.charAt(0) != '_') run(server, 'pbot mark part:' + job.name)
			if (job.wait >= 0) continue
			act(server, job)
			job.wait = job.every - 1
			if (job.left <= 0 && job.name.charAt(0) != '_') run(server, 'pbot mark part:after_' + job.name)
		}
	})

	function mapText(map) {
		let out = []
		for (let key in map) out.push(key + '=' + map[key])
		return out.join(',')
	}
	function statLine(job) {
		return job.name + ' ' + job.action + ' n=' + job.n + '/' + (job.n + job.left) + ' fails=' + job.fails
			+ ' mean_us=' + Math.round(job.sum / Math.max(1, job.n)) + ' max_us=' + Math.round(job.max)
			+ ' [' + mapText(job.res) + '] dims[' + mapText(job.dims) + ']' + (job.first ? ' first_fail=' + job.first : '')
	}

	function kitchen(server, w) {
		let p = player(server, w[0]), $Reg = Java.loadClass('net.blay09.mods.cookingforblockheads.registry.CookingRegistry')
		let multi = Java.loadClass('net.blay09.mods.cookingforblockheads.KitchenMultiBlock')
			.buildFromLocation(p.getLevel(), pos(w[1], w[2], w[3]))
		let sources = multi.getItemProviders(p.getInventory()), byStatus = {}, n = 0
		$Reg.getFoodRecipes().values().forEach(function (recipe) {
			add(byStatus, String($Reg.getRecipeStatus(recipe, sources, multi.hasSmeltingProvider())), 1)
			n++
		})
		return 'kitchen sources=' + sources.size() + ' recipes=' + n + ' ' + mapText(byStatus)
	}

	function asleep(server, tag) {
		let n = 0, sleeping = 0
		server.overworld().getAllEntities().forEach(function (e) {
			if (!e.getTags().contains(tag)) return
			n++
			if (e.isSleeping()) sleeping++
		})
		return 'asleep ' + tag + ' n=' + n + ' sleeping=' + sleeping
	}

	function command(server, line) {
		let w = line.split(' ')
		if (w[0] == 'job') {
			if (w.length < 6 || !ACTIONS[w[5]]) return 'error usage: job NAME DELAY EVERY COUNT ACTION ARGS'
			jobs.push({ name: w[1], wait: Math.max(1, parseInt(w[2])), every: Math.max(1, parseInt(w[3])), left: parseInt(w[4]),
				action: w[5], args: w.slice(6).join(' '), i: 0, n: 0, fails: 0, first: null, sum: 0, max: 0, res: {}, dims: {},
				tree: 0, chops: 0, sellers: null })
			return 'job ' + w[1] + ' queued'
		}
		if (w[0] == 'stat') return jobs.length ? jobs.map(statLine).join('\n') : 'no jobs'
		if (w[0] == 'clear') { jobs = []; return 'jobs cleared' }
		if (w[0] == 'asleep') return asleep(server, w[1])
		if (w[0] == 'kitchen') return kitchen(server, w.slice(1))
		return 'error unknown ' + w[0]
	}

	ServerEvents.commandRegistry(event => {
		const { commands: C } = event
		event.register(C.literal('fu').requires(s => s.hasPermission(2))
			.then(C.argument('line', $FStr.greedyString())
				.executes(ctx => {
					let reply
					try { reply = command(ctx.source.server, String($FStr.getString(ctx, 'line'))) } catch (err) { reply = 'error ' + err }
					console.info('[fu] ' + reply)
					ctx.source.sendSystemMessage(Component.of(reply))
					return 1
				})))
	})
})()
