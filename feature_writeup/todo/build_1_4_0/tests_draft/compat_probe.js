// SPDX-License-Identifier: GPL-3.0-only
// Scratch-only probe of j_compat_server.qb; never in the pack. The prep line of that file copies it into a scratch server's
// kubejs/server_scripts as zz_compat_probe.js. Output: "[zcp] ..." lines in logs/latest.log.
//   /zcp world                      the End: dragon killed once, dragons alive, the End death switch, the real gamerule
//   /zcp await SECS                 "dragon alive" once an Ender Dragon is loaded, "dragon late" after SECS
//   /zcp rig NAME                   empties NAME (Curios, cosmetic armor too) and fills it: see rig()
//   /zcp hold NAME CURSOR GRID      stacks on the cursor and in the grid of the open menu (own inventory: slots 1 to 4, else 1
//                                   to 9): ITEM*COUNT, GRID is a comma list, - = nothing
//   /zcp full NAME ITEM             fills every free inventory slot with one stack of ITEM each
//   /zcp snap NAME LABEL            remembers all NAME has: every stack with its NBT per place, the backpack's contents, XP
//   /zcp same NAME LABEL            compares with it: "same NAME LABEL places=N total=N" (0 = equal), one line per difference.
//                                   places: each stack in the same kind of place; total: wherever it is, the ground within 24
//                                   included
//   /zcp count NAME LABEL           "count NAME LABEL stacks=N ground=N corpses=N in_corpses=N xp=N mark=true|false"
//   /zcp die NAME [NAME ...]        kills them in one tick, in that order
//   /zcp diedragon NAME             kills NAME and, in the same tick before the respawn, every Ender Dragon
//   /zcp quit NAME                  kills NAME and logs it out in the same tick, so it leaves dead
//   /zcp enddeath on|off            [end_death] keepInventory in memory
//   /zcp pet TAG LABEL              command, sitting, guard mark and post, target, distance to the post, health, ticks until its next line
//   /zcp mob TAG LABEL              health, glow, target
//   /zcp tame NAME TAG sit|stand    TamableAnimal.tame by NAME, sit = told to sit in the same tick, as a tamed wolf is
//   /zcp dig NAME X Y Z LABEL       share of the block NAME breaks per tick with the item in hand, and whether it would drop
//   /zcp cmds NAME CMD ...          which commands NAME may use: "cmds NAME CMD=yes|no ..."
//   /zcp force NAME X Z             FTB Chunks: NAME's team claims the chunk at block X Z, then force loads it
(() => {
	const $CStr = Java.loadClass('com.mojang.brigadier.arguments.StringArgumentType')
	const $CForge = Java.loadClass('net.minecraftforge.registries.ForgeRegistries')
	const $CAABB = Java.loadClass('net.minecraft.world.phys.AABB')
	const $CItem = Java.loadClass('net.minecraft.world.entity.item.ItemEntity')
	const $CPos = Java.loadClass('net.minecraft.core.BlockPos')
	const $CLevel = Java.loadClass('net.minecraft.world.level.Level')
	const $CRules = Java.loadClass('net.minecraft.world.level.GameRules')
	const $CCitadel = Java.loadClass('com.github.alexthe666.citadel.server.entity.CitadelEntityData')
	const snaps = {}
	// Bots only: pbot's respawn logs the dead player in from its save, then calls restoreFrom. A real respawn starts with an
	// empty player, so that login is emptied here; otherwise a loss in the respawn half could not show and levels always stay.
	const dying = {}
	function dies(server, name) { dying[name] = true; run(server, 'kill ' + name) }
	var waiting = null
	function out(s) { console.info('[zcp] ' + s) }
	function player(server, name) {
		var p = server.getPlayerList().getPlayerByName(name)
		if (p == null) throw 'no player ' + name
		return p
	}
	function idOf(st) { return String($CForge.ITEMS.getKey(st.getItem())) }
	function idOfEntity(e) { return String(e.getType()) } // KubeJS: the id, not the EntityType
	function key(st) { return idOf(st) + (st.nbt == null ? '' : String(st.nbt)) }
	function run(server, command) { server.runCommandSilent(command) }
	function around(e, r) { return new $CAABB(e.getX() - r, e.getY() - r, e.getZ() - r, e.getX() + r, e.getY() + r, e.getZ() + r) }
	function tagged(server, tag) {
		var hit = null
		server.getAllLevels().forEach(level => {
			level.getAllEntities().forEach(e => { if (hit == null && e != null && e.isAlive() && e.getTags().contains(tag)) hit = e })
		})
		return hit
	}
	// getPersistentData() is KubeJS's own compound in Rhino, so Forge's is read from the saved entity
	const $CTag = Java.loadClass('net.minecraft.nbt.CompoundTag')
	function forgeData(e) { return e.saveWithoutId(new $CTag()).getCompound('ForgeData') }
	function far(e, x, y, z) { return Math.sqrt((e.getX() - x) * (e.getX() - x) + (e.getY() - y) * (e.getY() - y) + (e.getZ() - z) * (e.getZ() - z)) }
	function corpses(p) {
		var list = []
		p.level.getAllEntities().forEach(e => { if (e != null && idOfEntity(e) == 'corpse:corpse' && far(e, p.getX(), p.getY(), p.getZ()) < 24) list.push(e) })
		return list
	}

	// place -> [key, count] of everything a player has
	function census(p) {
		var got = []
		function add(place, st) { if (st != null && !st.isEmpty()) got.push([place, key(st), st.getCount()]) }
		var inv = p.getInventory()
		for (var i = 0; i < inv.getContainerSize(); i++) add(i < 36 ? 'inv' : i < 40 ? 'armor' + i : 'offhand', inv.getItem(i))
		add('cursor', p.containerMenu.getCarried())
		for (var g = 1; g <= 4; g++) add('grid', p.inventoryMenu.getSlot(g).getItem())
		if (p.containerMenu != p.inventoryMenu) {
			for (var m = 1; m <= 9 && m < p.containerMenu.slots.size(); m++) add('grid', p.containerMenu.getSlot(m).getItem())
		}
		var handler = Java.loadClass('top.theillusivec4.curios.api.CuriosApi').getCuriosHelper().getCuriosHandler(p).resolve().get()
		handler.getCurios().forEach((slot, stacksHandler) => {
			var stacks = stacksHandler.getStacks()
			for (var c = 0; c < stacks.getSlots(); c++) add('curio_' + slot + c, stacks.getStackInSlot(c))
			var looks = stacksHandler.getCosmeticStacks()
			for (var d = 0; d < looks.getSlots(); d++) add('look_' + slot + d, looks.getStackInSlot(d))
		})
		var cos = Java.loadClass('lain.mods.cos.api.CosArmorAPI').getCAStacks(p.getGameProfile().getId())
		for (var k = 0; k < cos.getContainerSize(); k++) add('cosmetic' + k, cos.getItem(k))
		return got
	}
	function pack(p) {
		var inv = p.getInventory(), text = []
		for (var i = 0; i < inv.getContainerSize(); i++) {
			var st = inv.getItem(i)
			if (idOf(st).indexOf('sophisticatedbackpacks:') != 0) continue
			var box = wrapper(st).getInventoryHandler()
			for (var s = 0; s < box.getSlots(); s++) if (!box.getStackInSlot(s).isEmpty()) text.push(key(box.getStackInSlot(s)) + '*' + box.getStackInSlot(s).getCount())
		}
		return text.join(',')
	}
	function wrapper(st) {
		return st.getCapability(Java.loadClass('net.p3pp3rf1y.sophisticatedbackpacks.api.CapabilityBackpackWrapper').getCapabilityInstance()).resolve().get()
	}
	function sums(list, withPlace) {
		var all = {}
		list.forEach(x => {
			var k = withPlace ? x[0] + ' ' + x[1] : x[1]
			all[k] = (all[k] || 0) + x[2]
		})
		return all
	}
	function differ(a, b, say) {
		var n = 0
		Object.keys(a).concat(Object.keys(b).filter(k => !(k in a))).forEach(k => {
			if ((a[k] || 0) == (b[k] || 0)) return
			n++
			if (say) out('diff ' + k.slice(0, 160) + ' before=' + (a[k] || 0) + ' now=' + (b[k] || 0))
		})
		return n
	}
	function ground(p) {
		var list = []
		p.level.getEntitiesOfClass($CItem, around(p, 24)).forEach(e => { list.push(['ground', key(e.getItem()), e.getItem().getCount()]) })
		return list
	}

	function rig(server, name) {
		var p = player(server, name)
		run(server, 'clear ' + name)
		run(server, 'curios clear ' + name)
		var cos = Java.loadClass('lain.mods.cos.api.CosArmorAPI').getCAStacks(p.getGameProfile().getId())
		;['minecraft:golden_boots', 'minecraft:golden_leggings', 'minecraft:golden_chestplate', 'minecraft:golden_helmet'].forEach((id, k) => cos.setItem(k, Item.of(id)))
		;['armor.feet with minecraft:diamond_boots{Damage:7}', 'armor.legs with minecraft:diamond_leggings{Enchantments:[{id:"minecraft:protection",lvl:4s}]}',
			'armor.chest with minecraft:diamond_chestplate{Enchantments:[{id:"minecraft:vanishing_curse",lvl:1s}]}',
			'armor.head with minecraft:diamond_helmet{Enchantments:[{id:"minecraft:binding_curse",lvl:1s}]}', 'weapon.offhand with minecraft:shield{Damage:11}',
			'hotbar.0 with minecraft:diamond_sword{Enchantments:[{id:"minecraft:vanishing_curse",lvl:1s}]}', 'hotbar.1 with minecraft:cobblestone 64',
			'hotbar.2 with sophisticatedbackpacks:backpack', 'hotbar.3 with ftbquests:book', 'hotbar.4 with minecraft:cooked_beef 32',
			'hotbar.5 with minecraft:written_book{title:"zcp",author:"zcp",pages:[\'{"text":"kept"}\']}', 'hotbar.6 with minecraft:compass{LodestoneTracked:0b}',
			'inventory.0 with minecraft:shulker_box{BlockEntityTag:{Items:[{Slot:0b,id:"minecraft:emerald",Count:9b}]}}', 'inventory.26 with minecraft:ender_pearl 16'
		].forEach(line => run(server, 'item replace entity ' + name + ' ' + line))
		;['belt 0 ' + name + ' with botania:travel_belt', 'ring 0 ' + name + ' with mca:engagement_ring', 'ring 1 ' + name + ' with mca:wedding_ring',
			'head 0 ' + name + ' with simplehats:tophat', 'wallet 0 ' + name + ' with lightmanscurrency:wallet_diamond{Items:[{Slot:0b,id:"lightmanscurrency:coin_gold",Count:12b}]}'
		].forEach(line => run(server, 'curios replace ' + line))
		var box = wrapper(p.getInventory().getItem(2)).getInventoryHandler()
		box.setStackInSlot(0, Item.of('minecraft:diamond').withCount(23))
		box.setStackInSlot(5, Item.of('minecraft:iron_ingot').withCount(64))
		run(server, 'experience set ' + name + ' 30 levels')
		run(server, 'experience set ' + name + ' 17 points')
		var places = {}
		census(p).forEach(x => { places[x[0].replace(/\d+$/, '')] = (places[x[0].replace(/\d+$/, '')] || 0) + 1 })
		out('rig ' + name + ' ' + Object.keys(places).sort().map(k => k + '=' + places[k]).join(' ') + ' pack=[' + pack(p) + '] level=' + p.experienceLevel)
	}
	function stack(text) {
		var m = text.split('*')
		return Item.of(m[0]).withCount(parseInt(m[1] || '1'))
	}

	function pet(e, label) {
		var command = -1, guard = null
		try { command = e.getCommand() } catch (x) { command = -1 }
		var data = $CCitadel.getOrCreateCitadelTag(e)
		if (data.contains('creativecompat:guard')) guard = $CPos.of(data.getCompound('creativecompat:guard').getLong('Post'))
		var sits = -1
		try { sits = e.isOrderedToSit() ? 1 : 0 } catch (x) { sits = -1 }
		var target = e.getTarget()
		out('pet ' + label + ' ' + idOfEntity(e) + ' command=' + command + ' sits=' + sits + ' guard=' + (guard != null) + ' slept=' + data.contains('PetBedX')
			+ ' post=' + (guard == null ? 'none' : guard.getX() + ',' + guard.getY() + ',' + guard.getZ())
			+ ' away=' + (guard == null ? '-1' : far(e, guard.getX() + 0.5, guard.getY(), guard.getZ() + 0.5).toFixed(1))
			+ ' target=' + (target == null ? 'none' : idOfEntity(target)) + ' health=' + e.getHealth().toFixed(1)
			+ ' due=' + (forgeData(e).getLong('creativecompat:guard_line') - e.level.getLevelData().getGameTime()) + ' pos=' + e.getX().toFixed(1) + ',' + e.getY().toFixed(1) + ',' + e.getZ().toFixed(1))
	}

	function handle(server, text) {
		var a = text.split(/\s+/), end = zcpLevel(server, "minecraft:the_end")
		switch (a[0]) {
			case 'world': {
				var fight = end.dragonFight()
				var conf = Java.loadClass('com.SaintAlfonzo.creativecompat.CompatConfig').END_DEATH.keepInventory.get()
				out('world fight=' + (fight != null) + ' killed=' + (fight != null && fight.saveData().getList('Gateways', 3).size() < 20) + ' dragons=' + end.getDragons().size()
					+ ' switch=' + conf + ' gamerule=' + server.getGameRules().getBoolean($CRules.RULE_KEEPINVENTORY))
				return
			}
			case 'await': waiting = { left: parseInt(a[1]) * 20 }; return
			case 'rig': rig(server, a[1]); return
			case 'hold': {
				var p = player(server, a[1])
				if (a[2] != '-') p.containerMenu.setCarried(stack(a[2]))
				if (a[3] != '-') a[3].split(',').forEach((t, k) => p.containerMenu.getSlot(k + 1).set(stack(t)))
				out('hold ' + a[1] + ' menu=' + String(p.containerMenu).split('@')[0].split('.').pop() + ' ' + census(p).filter(x => x[0] == 'cursor' || x[0] == 'grid').map(x => x[0] + ':' + x[1] + '*' + x[2]).join(' '))
				return
			}
			case 'full': {
				var pf = player(server, a[1]), n = 0
				for (var i = 0; i < 36; i++) if (pf.getInventory().getItem(i).isEmpty()) { pf.getInventory().setItem(i, Item.of(a[2]).withCount(64)); n++ }
				out('full ' + a[1] + ' filled=' + n)
				return
			}
			case 'snap': {
				var ps = player(server, a[1])
				snaps[a[2]] = { all: census(ps), pack: pack(ps), xp: ps.experienceLevel + '/' + ps.totalExperience, ground: ground(ps) }
				out('snap ' + a[1] + ' ' + a[2] + ' stacks=' + snaps[a[2]].all.length + ' xp=' + snaps[a[2]].xp)
				return
			}
			case 'same': {
				var pn = player(server, a[1]), old = snaps[a[2]], now = census(pn)
				var places = differ(sums(old.all, true), sums(now, true), true)
				var total = differ(sums(old.all.concat(old.ground), false), sums(now.concat(ground(pn)), false), places == 0)
				out('same ' + a[1] + ' ' + a[2] + ' places=' + places + ' total=' + total + ' pack=' + (pack(pn) == old.pack) + ' xp=' + (pn.experienceLevel + '/' + pn.totalExperience == old.xp))
				return
			}
			case 'count': {
				var pc = player(server, a[1]), dead = corpses(pc), inside = 0
				dead.forEach(c => c.getDeath().getAllItems().forEach(st => { if (!st.isEmpty()) inside++ }))
				// a player who comes back with nothing is given FTB's quest book: not a kept stack
				var has = census(pc), given = has.filter(x => x[1] == 'ftbquests:book').length
				if (given != has.length) given = 0
				out('count ' + a[1] + ' ' + a[2] + ' stacks=' + (has.length - given) + ' ground=' + ground(pc).length + ' corpses=' + dead.length + ' in_corpses=' + inside
					+ ' xp=' + pc.experienceLevel + ' mark=' + forgeData(pc).getBoolean('creativecompat:end_kept'))
				return
			}
			case 'die': a.slice(1).forEach(n2 => dies(server, n2)); out('die ' + a.slice(1).join(' ')); return
			case 'diedragon':
				dies(server, a[1])
				run(server, 'execute in minecraft:the_end run kill @e[type=minecraft:ender_dragon]')
				out('diedragon ' + a[1] + ' killed=' + (end.dragonFight().saveData().getList('Gateways', 3).size() < 20))
				return
			case 'quit':
				run(server, 'kill ' + a[1])
				run(server, 'pbot remove ' + a[1])
				out('quit ' + a[1] + ' online=' + (server.getPlayerList().getPlayerByName(a[1]) != null))
				return
			case 'enddeath':
				Java.loadClass('com.SaintAlfonzo.creativecompat.CompatConfig').END_DEATH.keepInventory.set(a[1] == 'on')
				out('enddeath ' + a[1])
				return
			case 'pet': {
				var e = tagged(server, a[1])
				if (e == null) { out('pet ' + a[2] + ' gone'); return }
				pet(e, a[2])
				return
			}
			case 'mob': {
				var m = tagged(server, a[1])
				if (m == null) { out('mob ' + a[2] + ' gone'); return }
				out('mob ' + a[2] + ' ' + idOfEntity(m) + ' health=' + m.getHealth().toFixed(1) + ' glow=' + (m.hasEffect(Java.loadClass('net.minecraft.world.effect.MobEffects').GLOWING) || m.isGlowing()) + ' target=' + (m.getTarget() == null ? 'none' : idOfEntity(m.getTarget())))
				return
			}
			case 'tame': {
				var wild = tagged(server, a[2])
				wild.tame(player(server, a[1]))
				if (a[3] == 'sit') wild.setOrderedToSit(true)
				out('tame ' + a[2] + ' ' + idOfEntity(wild) + ' tame=' + wild.isTame())
				return
			}
			case 'dig': {
				var pd = player(server, a[1]), pos = new $CPos(parseInt(a[2]), parseInt(a[3]), parseInt(a[4])), state = pd.level.getBlockState(pos)
				out('dig ' + a[5] + ' ' + idOf(pd.getMainHandItem()) + ' per_tick=' + state.getDestroyProgress(pd, pd.level, pos).toFixed(5) + ' drops=' + pd.hasCorrectToolForDrops(state) + ' block_wants_tool=' + state.requiresCorrectToolForDrops())
				return
			}
			case 'cmds': {
				var source = player(server, a[1]).createCommandSourceStack(), root = server.getCommands().getDispatcher().getRoot()
				out('cmds ' + a[1] + ' level2=' + source.hasPermission(2) + ' ' + a.slice(2).map(c => c + '=' + (root.getChild(c) != null && root.getChild(c).canUse(source) ? 'yes' : 'no')).join(' ') + ' .')
				return
			}
			case 'force': {
				var pl = player(server, a[1]), api = Java.loadClass('dev.ftb.mods.ftbchunks.data.FTBChunksAPI').getManager()
				var where = new (Java.loadClass('dev.ftb.mods.ftblibrary.math.ChunkDimPos'))(pl.level, new $CPos(parseInt(a[2]), 0, parseInt(a[3])))
				var team = api.getData(pl), src = pl.createCommandSourceStack()
				var one = team.claim(src, where, false), two = team.load(src, where, false)
				out('force ' + a[1] + ' claim=' + one.isSuccess() + ' load=' + two.isSuccess() + ' limit=' + team.getMaxForceLoadChunks() + ' claims=' + team.getMaxClaimChunks())
				return
			}
		}
		throw 'unknown ' + a[0]
	}

	PlayerEvents.loggedIn(event => {
		var name = String(event.player.getGameProfile().getName())
		if (!dying[name]) return
		dying[name] = false
		event.player.getInventory().clearContent()
		event.player.setExperienceLevels(0)
		event.player.setExperiencePoints(0)
		Java.loadClass('top.theillusivec4.curios.api.CuriosApi').getCuriosHelper().getCuriosHandler(event.player).resolve().get().getCurios().forEach((slot, h) => {
			for (var c = 0; c < h.getStacks().getSlots(); c++) h.getStacks().setStackInSlot(c, Item.of('minecraft:air'))
			for (var d = 0; d < h.getCosmeticStacks().getSlots(); d++) h.getCosmeticStacks().setStackInSlot(d, Item.of('minecraft:air'))
		})
		out('login emptied ' + name)
	})
	ServerEvents.tick(event => {
		if (waiting == null || waiting.left-- % 20 != 0) return
		var n = zcpLevel(event.server, "minecraft:the_end").getDragons().size()
		if (n > 0 || waiting.left <= 0) { out(n > 0 ? 'dragon alive' : 'dragon late'); waiting = null }
	})
	ServerEvents.commandRegistry(e => {
		const { commands: C } = e
		e.register(C.literal('zcp').requires(s => s.hasPermission(2))
			.then(C.argument('args', $CStr.greedyString())
				.executes(ctx => {
					try { handle(ctx.source.server, String($CStr.getString(ctx, 'args'))) } catch (err) { out('error ' + err) }
					return 1
				})))
	})
})()

/** getLevel(ResourceKey) is ambiguous for Rhino: the level with this dimension id, or null. */
function zcpLevel(server, id) {
	var found = null
	server.allLevels.forEach(function (l) {
		var dim
		try { dim = String(l.dimension().location()) } catch (x) { dim = String(l.dimension) }
		if (dim == String(id)) found = l
	})
	return found
}
