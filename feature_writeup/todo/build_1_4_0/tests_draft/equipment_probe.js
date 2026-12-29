// SPDX-License-Identifier: GPL-3.0-only
// Scratch-only probe of i_equipment_server.qb; never in the pack. The prep line of that file copies it into a scratch
// server's kubejs/server_scripts as zz_equipment_probe.js. Output: "[zeq] ..." lines in logs/latest.log.
//   /zeq spawn P X Y Z STEP N       bots P0 to P(N-1), STEP blocks apart along x, facing north (/pbot spawn)
//   /zeq arm P YAW PITCH TICKS ITEM,ITEM,...   per bot: empty, vulnerable, 1000 health, no knockback, that item in the off
//                                   hand (none = nothing), raised for TICKS, /cdevtest hurts for TICKS
//   /zeq turn P N YAW PITCH         turns the N bots
//   /zeq table P N NAME AMOUNT FRONT BACK KIND ...   every 12 ticks one KIND of hit for all N bots: a marker line
//                                   "hit NAME KIND P0 AMOUNT blocking=.." and the hit; "table NAME done" at the end. FRONT and
//                                   BACK are entity tags. Kinds: see source()
//   /zeq fx TAG|NAME LABEL          effects of a tagged mob or a player: id:amplifier:duration, by id
//   /zeq held NAME LABEL            main hand: durability left, enchanted, anvil cost; off hand: item*count
//   /zeq stat ITEM ...              durability, enchantability, rarity, horse armor points
//   /zeq grind NAME X Y Z COUNT ITEM TEXT...   empties NAME and the ground around, opens the grindstone at X Y Z
//                                   (/pbot use), puts COUNT ITEM (NBT without spaces) in the first input and types TEXT (none =
//                                   no name)
//   /zeq second NAME ITEM           puts ITEM in the second input
//   /zeq menu NAME                  the open menu: its class, inputs, result, cursor
//   /zeq name NAME TEXT...          what the grindstone's name packet does with TEXT ("-" = an empty name)
//   /zeq click NAME SLOT BUTTON TYPE    AbstractContainerMenu.clicked (PICKUP, QUICK_MOVE, SWAP, THROW, PICKUP_ALL)
//   /zeq close NAME                 closes the menu as the server does
//   /zeq total NAME ITEM R LABEL    ITEM in the inventory, the open menu's inputs, the cursor and on the ground within R
//   /zeq xp X Y Z R LABEL           experience in orbs within R
(() => {
	const $EStr = Java.loadClass('com.mojang.brigadier.arguments.StringArgumentType')
	const $EDmg = Java.loadClass('net.minecraft.world.damagesource.DamageSource')
	const $EEntDmg = Java.loadClass('net.minecraft.world.damagesource.EntityDamageSource')
	const $EClick = Java.loadClass('net.minecraft.world.inventory.ClickType')
	const $EForge = Java.loadClass('net.minecraftforge.registries.ForgeRegistries')
	const $EAABB = Java.loadClass('net.minecraft.world.phys.AABB')
	const $EItem = Java.loadClass('net.minecraft.world.entity.item.ItemEntity')
	const $EOrb = Java.loadClass('net.minecraft.world.entity.ExperienceOrb')
	const $EStack = Java.loadClass('net.minecraft.world.item.ItemStack')
	const $EParser = Java.loadClass('net.minecraft.nbt.TagParser')
	const queue = []
	function out(s) { console.info('[zeq] ' + s) }
	function player(server, name) { return server.getPlayerList().getPlayerByName(name) }
	function tagged(server, tag) {
		var hit = null
		server.overworld().getAllEntities().forEach(e => { if (hit == null && e != null && e.getTags().contains(tag)) hit = e })
		return hit
	}
	function stack(text, count) {
		var k = text.indexOf('{'), st = k < 0 ? Item.of(text).copy() : $EStack.of($EParser.parseTag('{id:"' + text.slice(0, k) + '",Count:1b,tag:' + text.slice(k) + '}'))
		if (st.isEmpty()) throw 'no item ' + text
		st.setCount(count)
		return st
	}
	function idOf(st) { return st.isEmpty() ? 'empty' : String($EForge.ITEMS.getKey(st.getItem())) }
	function show(st) {
		if (st.isEmpty()) return 'empty'
		return idOf(st) + '*' + st.getCount() + (st.hasCustomHoverName() ? '"' + st.getHoverName().getString() + '"' : '') + (st.isEnchanted() ? '+ench' : '')
	}
	function around(e, r) { return new $EAABB(e.getX() - r, e.getY() - r, e.getZ() - r, e.getX() + r, e.getY() + r, e.getZ() + r) }
	function source(kind, front, back) {
		switch (kind) {
			// physical, with an attacker
			case 'mob': return $EDmg.mobAttack(front)
			case 'mobback': return $EDmg.mobAttack(back)
			case 'shot': return new $EEntDmg('trident', front).setProjectile()
			case 'shotback': return new $EEntDmg('trident', back).setProjectile()
			// half fire, half physical
			case 'fireball': return new $EEntDmg('fireball', front).setIsFire().setProjectile()
			case 'fireballback': return new $EEntDmg('fireball', back).setIsFire().setProjectile()
			case 'firebite': return new $EEntDmg('mob', front).setIsFire()
			// fire without a direction, burning ticks
			case 'fanlava': return new $EDmg('create.fan_lava').setIsFire()
			case 'fanfire': return new $EDmg('create.fan_fire').setIsFire()
			case 'lava': return $EDmg.LAVA
			case 'onfire': return $EDmg.ON_FIRE
			case 'infire': return $EDmg.IN_FIRE
			case 'hotfloor': return $EDmg.HOT_FLOOR
			// thorn and contact ticks
			case 'cactus': return $EDmg.CACTUS
			case 'berry': return $EDmg.SWEET_BERRY_BUSH
			// magic, electric, cold, chemical
			case 'magic': return $EDmg.MAGIC
			case 'breath': return $EDmg.DRAGON_BREATH
			case 'lightning': return $EDmg.LIGHTNING_BOLT
			case 'wire': return new $EDmg('ieWireShock').bypassArmor()
			case 'freeze': return $EDmg.FREEZE
			case 'acid': return new $EDmg('acid')
			case 'ieacid': return new $EDmg('ieAcid')
			// physical without a position
			case 'anvil': return $EDmg.ANVIL
			case 'block': return $EDmg.FALLING_BLOCK
			case 'stalactite': return $EDmg.FALLING_STALACTITE
			case 'stalagmite': return $EDmg.STALAGMITE
			case 'saw': return new $EDmg('create.mechanical_saw').bypassArmor()
			case 'fall': return $EDmg.FALL
		}
		throw 'unknown kind ' + kind
	}
	function strike(server, job, kind) {
		var front = tagged(server, job.front), back = tagged(server, job.back)
		if (front == null || back == null) throw 'no attacker ' + job.front + ' or ' + job.back
		for (let i = 0; i < job.n; i++) {
			let p = player(server, job.prefix + i)
			if (p == null) throw 'no bot ' + job.prefix + i
			p.removeAllEffects()
			p.invulnerableTime = 0
			out('hit ' + job.name + ' ' + kind + ' ' + job.prefix + i + ' ' + job.amount + ' blocking=' + p.isBlocking())
			p.attack(source(kind, front, back), job.amount)
		}
	}
	function run(server, text) {
		var a = text.trim().split(/\s+/)
		var c = a[0]
		if (c == 'spawn') {
			for (let i = 0; i < a[6] * 1; i++)
				server.runCommandSilent('pbot spawn ' + a[1] + i + ' ' + (a[2] * 1 + i * a[5]) + ' ' + a[3] + ' ' + a[4] + ' minecraft:overworld survival')
			out('spawn ' + a[1] + ' ' + a[6])
		} else if (c == 'arm') {
			var items = a[5].split(',')
			items.forEach((id, i) => {
				let b = a[1] + i
				let cmds = ['clear ' + b, 'effect clear ' + b, 'pbot pickup ' + b + ' off', 'pbot vulnerable ' + b + ' on',
					'attribute ' + b + ' minecraft:generic.max_health base set 1000',
					'attribute ' + b + ' minecraft:generic.knockback_resistance base set 1',
					'effect give ' + b + ' minecraft:instant_health 1 9', 'pbot look ' + b + ' ' + a[2] + ' ' + a[3],
					'cdevtest hurts ' + b + ' ' + a[4]]
				if (id != 'none') cmds.push('item replace entity ' + b + ' weapon.offhand with ' + id + '{Unbreakable:1b}', 'pbot useitem ' + b + ' off ' + a[4])
				cmds.forEach(x => server.runCommandSilent(x))
			})
			out('arm ' + a[1] + ' ' + items.length)
		} else if (c == 'turn') {
			for (let i = 0; i < a[2] * 1; i++) server.runCommandSilent('pbot look ' + a[1] + i + ' ' + a[3] + ' ' + a[4])
			out('turn ' + a[1] + ' ' + a[3] + ' ' + a[4])
		} else if (c == 'table') {
			queue.push({ prefix: a[1], n: a[2] * 1, name: a[3], amount: a[4] * 1, front: a[5], back: a[6], kinds: a.slice(7), t: 0 })
		} else if (c == 'fx') {
			var e = player(server, a[1])
			if (e == null) e = tagged(server, a[1])
			if (e == null) { out('error no ' + a[1]); return }
			var fx = []
			e.getActiveEffects().forEach(x => fx.push($EForge.MOB_EFFECTS.getKey(x.getEffect()) + ':' + x.getAmplifier() + ':' + x.getDuration()))
			out('fx ' + a[2] + ' ' + (fx.length ? fx.sort().join(',') : '-'))
		} else if (c == 'stat') {
			a.slice(1).forEach(id => {
				let st = Item.of(id), it = st.getItem(), prot = '-'
				if (st.isEmpty()) { out('error no item ' + id); return }
				try { prot = it.getProtection() } catch (err) { }
				out('stat ' + id + ' uses=' + st.getMaxDamage() + ' ench=' + it.getEnchantmentValue(st) + ' rarity=' + st.getRarity() + ' horse=' + prot)
			})
		} else if (c == 'held') {
			var h = player(server, a[1]).getMainHandItem(), off = player(server, a[1]).getOffhandItem()
			out('held ' + a[2] + ' ' + idOf(h) + ' left=' + (h.getMaxDamage() - h.getDamageValue()) + ' ench=' + h.isEnchanted()
				+ ' cost=' + h.getBaseRepairCost() + ' off=' + idOf(off) + '*' + off.getCount())
		} else if (c == 'grind') {
			var g = player(server, a[1])
			if (g.containerMenu != g.inventoryMenu) g.doCloseContainer()
			g.getInventory().clearContent()
			server.overworld().getEntitiesOfClass($EItem, around(g, 6)).forEach(d => d.discard())
			server.runCommandSilent('pbot use ' + a.slice(1, 5).join(' '))
			if (g.containerMenu == g.inventoryMenu) { out('error grind: no menu'); return }
			g.containerMenu.getSlot(0).set(stack(a[6], a[5] * 1))
			var text2 = a.slice(7).join(' ')
			if (text2 != 'none') g.containerMenu['creativeequipment$setName'](text2)
			out('grind ' + a[1] + ' ' + a[5] + ' ' + a[6] + ' as ' + text2)
		} else if (c == 'second') {
			player(server, a[1]).containerMenu.getSlot(1).set(stack(a[2], 1))
			out('second ' + a[1] + ' ' + a[2])
		} else if (c == 'menu') {
			var m = player(server, a[1]).containerMenu
			if (m == player(server, a[1]).inventoryMenu) out('menu ' + a[1] + ' none')
			else out('menu ' + a[1] + ' slots=' + m.slots.size() + ' in0=' + show(m.getSlot(0).getItem()) + ' in1=' + show(m.getSlot(1).getItem())
				+ ' result=' + show(m.getSlot(2).getItem()) + ' cursor=' + show(m.getCarried()))
		} else if (c == 'name') {
			var typed = a.slice(2).join(' ')
			player(server, a[1]).containerMenu['creativeequipment$setName'](typed == '-' ? '' : typed)
			out('name ' + a[1] + ' ' + typed)
		} else if (c == 'click') {
			var p = player(server, a[1])
			p.containerMenu.clicked(parseInt(a[2]), parseInt(a[3]), $EClick.valueOf(a[4]), p)
			out('click ' + a.slice(1).join(' ') + ' cursor=' + show(p.containerMenu.getCarried()))
		} else if (c == 'close') {
			player(server, a[1]).doCloseContainer()
			out('close ' + a[1])
		} else if (c == 'total') {
			var q = player(server, a[1]), inv = q.getInventory(), n = [0, 0, 0, 0], menu = q.containerMenu
			for (let i = 0; i < inv.getContainerSize(); i++) if (idOf(inv.getItem(i)) == a[2]) n[0] += inv.getItem(i).getCount()
			if (menu != q.inventoryMenu) for (let i = 0; i < 2; i++) if (idOf(menu.getSlot(i).getItem()) == a[2]) n[1] += menu.getSlot(i).getItem().getCount()
			if (idOf(menu.getCarried()) == a[2]) n[2] += menu.getCarried().getCount()
			server.overworld().getEntitiesOfClass($EItem, around(q, a[3] * 1)).forEach(d => { if (idOf(d.getItem()) == a[2]) n[3] += d.getItem().getCount() })
			out('total ' + a[4] + ' ' + a[2] + ' sum=' + (n[0] + n[1] + n[2] + n[3]) + ' inventory=' + n[0] + ' inputs=' + n[1] + ' cursor=' + n[2] + ' ground=' + n[3])
		} else if (c == 'xp') {
			var x = a[1] * 1, y = a[2] * 1, z = a[3] * 1, r = a[4] * 1, sum = 0
			server.overworld().getEntitiesOfClass($EOrb, new $EAABB(x - r, y - r, z - r, x + r, y + r, z + r)).forEach(o => { sum += o.getValue() })
			out('xp ' + a[5] + ' sum=' + sum)
		} else out('error unknown ' + c)
	}
	ServerEvents.tick(event => {
		if (queue.length == 0) return
		var job = queue[0]
		if (job.t++ % 12 != 0) return
		var kind = job.kinds.shift()
		if (kind == null) { out('table ' + job.name + ' done'); queue.shift(); return }
		try { strike(event.server, job, kind) } catch (err) { out('error ' + job.name + ' ' + kind + ' ' + err) }
	})
	ServerEvents.commandRegistry(e => {
		const { commands: C } = e
		e.register(C.literal('zeq').requires(s => s.hasPermission(2))
			.then(C.argument('args', $EStr.greedyString())
				.executes(ctx => {
					try { run(ctx.source.server, String($EStr.getString(ctx, 'args'))) } catch (err) { out('error ' + err) }
					return 1
				})))
	})
})()
