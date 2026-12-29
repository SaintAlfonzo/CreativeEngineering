// SPDX-License-Identifier: GPL-3.0-only
// Scratch-only probe of l_dyeing_server.qb and l_client.qb; never in the pack. Prep lines copy it into a scratch server's
// kubejs/server_scripts as zz_dye_probe.js, `run_captures.py serve --file` into a capture client's. Output: "[zdy] ..." lines.
// KIND is a line of KINDS below. X Y Z is a free block over a full one. NAME * = the first player.
//   /zdy put KIND NAME X Y Z            NAME places the plain block by hand; it is filled and what it holds is remembered:
//                                       "put KIND block=ID parts=N items=N"
//   /zdy walk STEPS KIND NAME X Y Z     one click per letter: a = lime dye, b = blue dye, s = soap. A letter twice in a row: the second
//                                       click must do nothing. "step KIND N dye|soap ok=true|false block=ID parts=N used=N items_equal=..
//                                       data_equal=.. ground=N"; ok = right block, parts, items and data as remembered, nothing on the
//                                       ground, 1 item used (0 for a repeat)
//   /zdy read KIND X Y Z LABEL          the same comparison without a click
//   /zdy brk KIND NAME X Y Z LABEL      NAME breaks it in survival: "drops LABEL n=N left=N ID*N ..."; ids without color and namespace
//   /zdy same LABEL LABEL               compares two drops lines, item by item with their data
//   /zdy click NAME ITEM X Y Z WANT LABEL   one click with 5 ITEM: "click LABEL ok=.. block=ID used=N ground=N"; WANT = a block id or =
//   /zdy open NAME X Y Z LABEL          NAME opens the block with an empty hand
//   /zdy menu NAME LABEL                "menu LABEL NAME valid=true"
//   /zdy take NAME SLOT X Y Z LABEL     NAME shift-clicks SLOT of the open screen: items in block, bag and on the ground stay the same
//   /zdy all I N NAME X Y Z             every block of the pack with number I of N: a dye click and a soap click against the color tables
//   /zdy pairs NAME X Y Z               every row of unclean_blocks.csv: soap, and the tool where it names one
//   /zdy adapt ID NAME X Y Z            a block with a color of its own: dyed by its mod, soaped twice, compared with the undyed one
//   /zdy collar NAME TAG LABEL          "collar LABEL ID color=.. owner=.."; /zdy soapmob NAME TAG LABEL  one soap click on it
//   /zdy stone X Y Z LABEL              a sharestone's or waystone's record, both halves
//   /zdy place NAME ITEM X Y Z          NAME places ITEM; /zdy name X Y Z WORD names the waystone or sharestone there
//   /zdy links COLOR LABEL              "links LABEL n=N names": the sharestones of one color in the saved list, plain = no color
//   /zdy count LABEL X Y Z ID           "count LABEL parts=N all=true|false": how many blocks ID touch X Y Z, itself counted
//   /zdy stock X Y Z LABEL              fills any other container through its item handler and remembers it for /zdy read
//   /zdy claim NAME X Z [open]          FTB: NAME's team claims the chunk; open = others may use blocks but not edit them
//   /zdy owner X Y Z NAME               SecurityCraft: NAME owns the block
(() => {
	const $DStr = Java.loadClass('com.mojang.brigadier.arguments.StringArgumentType')
	const $DForge = Java.loadClass('net.minecraftforge.registries.ForgeRegistries')
	const $DRl = Java.loadClass('net.minecraft.resources.ResourceLocation')
	const $DCaps = Java.loadClass('net.minecraftforge.common.capabilities.ForgeCapabilities')
	const $DStack = Java.loadClass('net.minecraft.world.item.ItemStack')
	const $DNbt = Java.loadClass('net.minecraft.nbt.TagParser')
	const $DPos = Java.loadClass('net.minecraft.core.BlockPos')
	const $DDir = Java.loadClass('net.minecraft.core.Direction')
	const $DVec = Java.loadClass('net.minecraft.world.phys.Vec3')
	const $DHit = Java.loadClass('net.minecraft.world.phys.BlockHitResult')
	const $DHand = Java.loadClass('net.minecraft.world.InteractionHand')
	const $DClick = Java.loadClass('net.minecraft.world.inventory.ClickType')
	const $DAABB = Java.loadClass('net.minecraft.world.phys.AABB')
	const $DItemEntity = Java.loadClass('net.minecraft.world.entity.item.ItemEntity')
	const $DColor = Java.loadClass('net.minecraft.world.item.DyeColor')
	const FILL = ['{id:"minecraft:cobblestone",Count:64b}', '{id:"minecraft:diamond_sword",Count:1b,tag:{Damage:5,display:{Name:\'{"text":"kept"}\'}}}',
		'{id:"minecraft:ender_pearl",Count:16b}', '{id:"minecraft:potion",Count:1b,tag:{Potion:"minecraft:healing"}}', '{id:"minecraft:diamond",Count:23b}']
	// put = the item placed, c = the dyed id, s = what soap gives, fill: slots, box (item handler), pot, shop, or data
	const PRESENT = '{Items:[{Slot:0b,id:"minecraft:diamond_sword",Count:1b,tag:{Damage:7}}]}'
	const NOTE = '{Items:[{Slot:0b,id:"minecraft:diamond",Count:7b}],Recipient:"Alex",Sender:"Steve",Description:"hello"}'
	const FOOD = '{CookingTimes:[I;10,20,0,0],CookingTotalTimes:[I;900000,900000,600,600],Items:[{Slot:0b,id:"minecraft:beef",Count:1b},{Slot:1b,id:"minecraft:potato",Count:1b}]}'
	const KINDS = {
		shulker: { put: 'minecraft:shulker_box', c: 'minecraft:{c}_shulker_box', fill: 'slots' },
		sack: { put: 'supplementaries:sack', c: 'suppsquared:sack_{c}', fill: 'slots' },
		present: { put: 'supplementaries:present', c: 'supplementaries:present_{c}', fill: NOTE },
		// a present with a name on it does not open
		present_plain: { put: 'supplementaries:present', c: 'supplementaries:present_{c}', fill: '{Items:[{Slot:0b,id:"minecraft:diamond",Count:7b}]}' },
		present_packed: { put: 'supplementaries:present', c: 'supplementaries:present_{c}', fill: NOTE, cycle: 'packed' },
		trapped: { put: 'supplementaries:trapped_present', c: 'supplementaries:trapped_present_{c}', fill: PRESENT },
		trapped_packed: { put: 'supplementaries:trapped_present', c: 'supplementaries:trapped_present_{c}', fill: PRESENT, cycle: 'packed' },
		toolbox: { put: 'create:brown_toolbox', c: 'create:{c}_toolbox', fill: 'box' },
		silt_pot: { put: 'twigs:silt_pot', c: 'twigs:{c}_silt_pot', fill: 'slots' },
		botany_pot: { put: 'botanypots:terracotta_botany_pot', c: 'botanypots:{c}_terracotta_botany_pot', fill: 'pot' },
		hopper_pot: { put: 'botanypots:terracotta_hopper_botany_pot', c: 'botanypots:{c}_terracotta_hopper_botany_pot', fill: 'pot' },
		placard: { put: 'create:placard', c: 'createdeco:{c}_placard', fill: '{Item:{id:"minecraft:diamond_sword",Count:1b,tag:{Damage:5}}}' },
		campfire: { put: 'minecraft:campfire', c: 'tintedcampfires:{c}_campfire', fill: FOOD, cycle: 'lit' },
		soul_campfire: { put: 'minecraft:soul_campfire', c: 'tintedcampfires:{c}_campfire', s: 'minecraft:campfire', fill: FOOD, cycle: 'lit' },
		well: { put: 'well:well', c: 'well:{c}_well', fill: '{FluidName:"minecraft:water",Amount:100000}' },
		valve: { put: 'create:copper_valve_handle', c: 'create:{c}_valve_handle' },
		door: { put: 'create:framed_glass_door', c: 'createframed:{c}_stained_framed_glass_door' },
		vending: { put: 'lightmanscurrency:vending_machine', c: 'lightmanscurrency:vending_machine_{c}', fill: 'shop' },
		vending_large: { put: 'lightmanscurrency:vending_machine_large', c: 'lightmanscurrency:vending_machine_large_{c}', fill: 'shop' },
		freezer: { put: 'lightmanscurrency:freezer', c: 'lightmanscurrency:freezer_{c}', fill: 'shop' },
		cards: { put: 'lightmanscurrency:card_display_oak', c: 'lightmanscurrency:card_display_oak_{c}', fill: 'shop' }
	}
	// these run on their own between two looks; a full well (tankCapacity of the pack) takes no more water
	const VOLATILE = ['CookingTimes', 'GrowthTime', 'growthTime', 'exportDelay', 'comparatorLevel', 'TraderBlock', 'UniqueId', 'CampfireLitTime', 'FillTick', 'NearbyWells',
		// a hopper pot's timer; a click that dyes nothing turns the valve handle
		'ExportDelay', 'TotalUseTicks', 'TargetAngle', 'Backwards', 'InUse', 'Speed', 'NeedsSpeedUpdate']
	const DYES = { a: 'lime', b: 'blue' }
	var kept = {}, drops = {}

	function out(s) { console.info('[zdy] ' + s) }
	function idOf(st) { return String($DForge.ITEMS.getKey(st.getItem())) }
	function make(snbt) { return $DStack.of($DNbt.parseTag(snbt)) }
	function some(id, n) { return make('{id:"' + id + '",Count:' + n + 'b}') }
	function blockId(level, pos) { return String($DForge.BLOCKS.getKey(level.getBlockState(pos).getBlock())) }
	function blockOf(id) {
		var key = new $DRl(id)
		if (!$DForge.BLOCKS.containsKey(key)) throw 'no block ' + id
		return $DForge.BLOCKS.getValue(key)
	}
	function player(server, name) {
		var p = name == '*' ? server.getPlayerList().getPlayers().get(0) : server.getPlayerList().getPlayerByName(name)
		if (p == null) throw 'no player ' + name
		return p
	}
	function tagged(server, tag) {
		var hit = null
		server.getAllLevels().forEach(level => {
			level.getAllEntities().forEach(e => { if (hit == null && e != null && !e.isRemoved() && e.getTags().contains(tag)) hit = e })
		})
		if (hit == null) throw 'no entity ' + tag
		return hit
	}
	function property(state, name) { return state.getBlock().getStateDefinition().getProperty(name) }

	// -- what a block holds --

	/** Every item in the data once, as id + tag -> count. */
	function scan(tag, all) {
		if (tag.contains('id', 8) && tag.contains('Count')) {
			if (String(tag.getString('id')) == 'minecraft:air' || tag.getInt('Count') <= 0) return
			var key = String(tag.getString('id')) + (tag.contains('tag', 10) ? String(tag.getCompound('tag')) : '')
			all[key] = (all[key] || 0) + tag.getInt('Count')
			return
		}
		tag.getAllKeys().forEach(k => {
			var type = tag.getTagType(k)
			if (type == 10) scan(tag.getCompound(k), all)
			if (type != 9) return
			var list = tag.getList(k, 10)
			for (var i = 0; i < list.size(); i++) scan(list.getCompound(i), all)
		})
	}
	/** The places near POS with the block of POS: its other halves. */
	function parts(level, pos) {
		var id = blockId(level, pos), found = []
		for (var y = -1; y <= 1; y++) for (var x = -1; x <= 1; x++) for (var z = -1; z <= 1; z++) {
			var at = pos.offset(x, y, z)
			if (blockId(level, at) == id) found.push(at)
		}
		return found
	}
	function look(level, pos) {
		var seen = { items: {}, data: {}, parts: 0, id: blockId(level, pos) }
		parts(level, pos).forEach(at => {
			seen.parts++
			var be = level.getBlockEntity(at)
			if (be == null) return
			var where = (at.getX() - pos.getX()) + '/' + (at.getY() - pos.getY()) + '/' + (at.getZ() - pos.getZ()) + '.'
			var tags = [be.saveWithoutMetadata()]
			if (seen.id.indexOf('lightmanscurrency:') == 0 && be.getRawTraderData) {
				var trader = be.getRawTraderData()
				if (trader == null) out('note no trader at ' + pos.toShortString())
				else tags.push(trader.save())
			}
			tags.forEach(tag => {
				scan(tag, seen.items)
				tag.getAllKeys().forEach(k => { if (VOLATILE.indexOf(String(k)) < 0) seen.data[where + k] = String(tag.get(k)) })
			})
		})
		return seen
	}
	function total(all) { return Object.keys(all).reduce((n, k) => n + all[k], 0) }
	function differ(a, b, say) {
		var n = 0
		Object.keys(a).concat(Object.keys(b).filter(k => !(k in a))).forEach(k => {
			if (String(a[k]) == String(b[k])) return
			n++
			out('diff ' + say + ' ' + k.slice(0, 120) + ' before=' + String(a[k]).slice(0, 160) + ' now=' + String(b[k]).slice(0, 160))
		})
		return n
	}
	/** A new block entity may write a key the old one had not; it may not lose one. */
	function lost(a, b, say) {
		var had = {}
		Object.keys(b).forEach(k => { if (k in a) had[k] = b[k] })
		return differ(a, had, say)
	}
	function onGround(level, pos) { return level.getEntitiesOfClass($DItemEntity, new $DAABB(pos).inflate(5)) }

	// -- hands --

	function hand(p, st) { p.getInventory().setItem(p.getInventory().selected, st) }
	function useOn(p, pos, face) {
		var hit = new $DHit(new $DVec(pos.getX() + 0.5, pos.getY() + (face == $DDir.UP ? 1 : 0.5), pos.getZ() + 0.5), face, pos, false)
		return String(p.gameMode.useItemOn(p, p.level, p.getMainHandItem(), $DHand.MAIN_HAND, hit))
	}
	/** One click with 5 of ITEM; how many were used. Sneaking, so that a click dye and soap leave alone opens nothing. */
	function click(p, item, pos, sneak) {
		hand(p, some(item, 5))
		p.setShiftKeyDown(sneak)
		useOn(p, pos, $DDir.UP)
		p.setShiftKeyDown(false)
		var left = p.getMainHandItem()
		var used = idOf(left) == item ? 5 - left.getCount() : 5
		hand(p, $DStack.EMPTY)
		return used
	}

	function fill(level, pos, k) {
		var be = level.getBlockEntity(pos), i
		if (k.cycle) {
			var state = level.getBlockState(pos), prop = property(state, k.cycle)
			if (prop == null) throw 'no property ' + k.cycle
			if (String(state.getValue(prop)) != 'true') level.setBlock(pos, state.cycle(prop), 2)
			be = level.getBlockEntity(pos)
		}
		if (!k.fill) return
		if (k.fill == 'slots') {
			for (i = 0; i < Math.min(FILL.length, be.getContainerSize()); i++) be.setItem(i, make(FILL[i]))
		} else if (k.fill == 'pot') {
			var pot = be.getInventory(), what = ['minecraft:dirt', 'minecraft:stick', 'minecraft:wheat', 'minecraft:diamond']
			for (i = 0; i < 4; i++) pot.setItem(i, some(what[i], i + 1))
		} else if (k.fill == 'box') {
			var box = be.getCapability($DCaps.ITEM_HANDLER, null).orElse(null)
			for (i = 0; i < FILL.length; i++) box.insertItem(i * 4, make(FILL[i]), false)
		} else if (k.fill == 'shop') {
			var trader = be.getRawTraderData(), money = Java.loadClass('io.github.lightman314.lightmanscurrency.api.money.value.builtin.CoinValue')
			if (trader == null) throw 'no trader, the machine was not placed by hand'
			var stock = some('minecraft:diamond', 1)
			stock.setCount(640)
			trader.getStorage().forceAddItem(stock)
			trader.getStorage().forceAddItem(make(FILL[1]))
			trader.getInternalStoredMoney().addValue(money.fromNumber('main', 12345))
			trader.getTrade(0).setItem(some('minecraft:diamond', 3), 0)
			trader.getTrade(0).setCost(money.fromNumber('main', 77))
			trader.setCustomName(null, 'Kept Shop')
		} else {
			var tag = be.saveWithoutMetadata()
			be.load(tag.merge($DNbt.parseTag(k.fill)))
		}
		be.setChanged()
	}
	function key(pos) { return pos.toShortString() }
	function compare(level, pos, say) {
		var old = kept[key(pos)], now = look(level, pos)
		if (old == null) throw 'nothing remembered at ' + key(pos)
		now.items_equal = differ(old.items, now.items, say) == 0
		now.data_equal = lost(old.data, now.data, say) == 0
		now.parts_equal = old.parts == now.parts
		now.ground = 0
		onGround(level, pos).forEach(e => { now.ground += e.getItem().getCount() })
		now.ok = now.items_equal && now.data_equal && now.parts_equal && now.ground == 0
		return now
	}
	function walk(p, steps, kind, pos) {
		var k = KINDS[kind], plain = k.s || k.put, before = ''
		for (var i = 0; i < steps.length; i++) {
			var c = steps.charAt(i), again = c == before
			var used = click(p, c == 's' ? 'supplementaries:soap' : 'minecraft:' + DYES[c] + '_dye', pos, again)
			p.closeMenu()
			var now = compare(p.level, pos, kind + '_' + (i + 1))
			var want = c == 's' ? plain : k.c.replace('{c}', DYES[c])
			var ok = now.ok && now.id == want && used == (again ? 0 : 1)
			out('step ' + kind + ' ' + (i + 1) + ' ' + (c == 's' ? 'soap' : 'dye') + (again ? '_again' : '') + ' ok=' + ok + ' block=' + now.id + ' parts=' + now.parts + ' used=' + used
				+ ' items_equal=' + now.items_equal + ' data_equal=' + now.data_equal + ' ground=' + now.ground)
			before = c
		}
	}

	/** Ids without namespace and color, so that a lime and a plain one compare. */
	function bare(name) {
		return name.replace(/UniqueId:\[I;[^\]]*\],?/g, '').replace(/\b(create|createdeco|tintedcampfires|minecraft|supplementaries|suppsquared):/g, '')
			.replace(/^(?:([a-z]+):)?(brown|lime|blue)_/, '$1:').replace(/^([a-z_:]+?)_(lime|blue)(?=\{|$)/, '$1').replace(/^(undefined)?:/, '')
			// undyed members under another name
			.replace(/^copper_valve_handle/, 'valve_handle').replace(/^createframed:stained_framed_glass_door/, 'framed_glass_door')
	}
	function breaks(p, pos, label) {
		var level = p.level, all = {}
		onGround(level, pos).forEach(e => e.discard())
		p.getInventory().clearContent()
		hand(p, some('minecraft:netherite_pickaxe', 1))
		var places = parts(level, pos), id = blockId(level, pos)
		p.gameMode.destroyBlock(pos)
		var left = places.filter(at => blockId(level, at) == id).length
		function add(st) {
			if (st.isEmpty() || idOf(st) == 'minecraft:netherite_pickaxe') return
			var name = bare(idOf(st) + (st.nbt == null ? '' : String(st.nbt)))
			all[name] = (all[name] || 0) + st.getCount()
		}
		onGround(level, pos).forEach(e => { add(e.getItem()); e.discard() })
		for (var i = 0; i < p.getInventory().getContainerSize(); i++) add(p.getInventory().getItem(i))
		p.getInventory().clearContent()
		drops[label] = all
		out('drops ' + label + ' n=' + total(all) + ' left=' + left + ' ' + Object.keys(all).sort().map(n => n.slice(0, 60) + '*' + all[n]).join(' '))
	}

	// -- the whole pack --

	function lay(level, pos, block) {
		for (var y = 2; y >= 0; y--) level.setBlock(pos.above(y), blockOf('minecraft:air').defaultBlockState(), 2 | 16 | 32)
		level.setBlock(pos, block.defaultBlockState(), 2 | 16)
		return blockId(level, pos)
	}
	function whole(p, part, of, pos) {
		var $Fam = Java.loadClass('com.SaintAlfonzo.creativecompat.dyeing.ColorFamilies'), level = p.level
		var n = 0, dyes = 0, soaps = 0, bad = 0, skipped = 0, white = 0
		$DForge.BLOCKS.getValues().forEach(block => {
			if (n++ % of != part) return
			var id = String($DForge.BLOCKS.getKey(block))
			// rows of their own: sharestones need a record, campfires are DY-18
			if (id.indexOf('waystones:') == 0 || id == 'minecraft:campfire' || id == 'minecraft:soul_campfire') return
			var to = $Fam.dyed(block, $DColor.BLUE), clean = $Fam.washed(block)
			// Supplementaries' clean_blacklist: WorldDye.wash and the JEI list skip these, washed() alone does not
			if (/glazed_terracotta/.test(id)) clean = null
			if (to == null && clean == null) return
			if (lay(level, pos, block) != id) { skipped++; return }
			if (to != null) {
				var used = click(p, 'minecraft:blue_dye', pos, true), now = blockId(level, pos), want = String($DForge.BLOCKS.getKey(to))
				if (now == want && used == 1 && now.indexOf('blue') >= 0) dyes++
				else { bad++; out('bad dye ' + id + ' want=' + want + ' now=' + now + ' used=' + used) }
				lay(level, pos, block)
			}
			if (clean != null) {
				var spent = click(p, 'supplementaries:soap', pos, true), after = blockId(level, pos), plain = String($DForge.BLOCKS.getKey(clean))
				if (after == plain && spent == 1) soaps++
				else { bad++; out('bad soap ' + id + ' want=' + plain + ' now=' + after + ' used=' + spent) }
				if (/glass/.test(id) && /white_/.test(after)) { white++; out('white glass ' + id + ' -> ' + after) }
			}
		})
		var loose = onGround(level, pos), lying = {}
		loose.forEach(e => { lying[idOf(e.getItem())] = (lying[idOf(e.getItem())] || 0) + e.getItem().getCount(); e.discard() })
		lay(level, pos, blockOf('minecraft:air'))
		out('all part=' + part + ' dyed=' + dyes + ' soaped=' + soaps + ' bad=' + bad + ' white_glass=' + white + ' not_placed=' + skipped + ' ground=' + total(lying) + ' ' + Object.keys(lying).slice(0, 12).join(' '))
	}
	function pairs(p, pos) {
		var level = p.level, good = 0, bad = 0, tools = 0, seen = {}
		function one(from, item, want, state) {
			if (lay(level, pos, blockOf(from)) != from) { out('bad pair ' + from + ' not placed'); bad++; return }
			var be = level.getBlockEntity(pos)
			if (from.indexOf('securitycraft:') == 0 && be != null) be.setOwner(String(p.getGameProfile().getId()), p.getGameProfile().getName())
			hand(p, some(item, item == 'supplementaries:soap' ? 5 : 1))
			p.setShiftKeyDown(true)
			useOn(p, pos, $DDir.UP)
			p.setShiftKeyDown(false)
			var st = p.getMainHandItem(), used = item == 'supplementaries:soap' ? 5 - st.getCount() : st.getDamageValue(), now = blockId(level, pos), ground = 0
			onGround(level, pos).forEach(e => { ground += e.getItem().getCount(); e.discard() })
			if (now == want && used == 1 && ground == 0) { good++; return }
			bad++
			out('bad pair ' + state + ' ' + from + ' ' + item + ' want=' + want + ' now=' + now + ' used=' + used + ' ground=' + ground)
		}
		Java.loadClass('com.SaintAlfonzo.creativecompat.dyeing.UncleanBlocks').pairs().forEach((block, pair) => {
			var from = String($DForge.BLOCKS.getKey(block)), to = String($DForge.BLOCKS.getKey(pair.to())), tool = String(pair.tool()), state = String(pair.state())
			seen[state] = (seen[state] || 0) + 1
			if (from.indexOf('waystones:') == 0) return
			one(from, 'supplementaries:soap', to, state)
			if (tool == '') return
			tools++
			one(from, tool == 'hoe' ? 'minecraft:iron_hoe' : 'minecraft:shears', to, state)
		})
		hand(p, $DStack.EMPTY)
		lay(level, pos, blockOf('minecraft:air'))
		out('pairs good=' + good + ' bad=' + bad + ' with_tool=' + tools + ' ' + Object.keys(seen).sort().map(k => k + '=' + seen[k]).join(' '))
	}

	/** Blocks that keep a color in themselves: their mod dyes them, soap gives the first look back. */
	function adapt(p, id, pos) {
		var level = p.level
		p.getInventory().clearContent()
		hand(p, some(id, 1))
		useOn(p, pos.below(), $DDir.UP)
		// buffers want a track in the hand's way of placing them
		if (blockId(level, pos) != id && lay(level, pos, blockOf(id)) != id) throw id + ' was not placed: ' + blockId(level, pos)
		function whole2() {
			var s = ''
			for (var y = 0; y < 2; y++) {
				var be = level.getBlockEntity(pos.above(y))
				s += String(level.getBlockState(pos.above(y))) + (be == null ? '' : String(be.saveWithoutMetadata()))
			}
			return s
		}
		var first = whole2()
		// the framed target's rings are red as placed
		click(p, id == 'framedblocks:framed_target' ? 'minecraft:blue_dye' : 'minecraft:red_dye', pos, false)
		p.closeMenu()
		var dyed = whole2(), used = click(p, 'supplementaries:soap', pos, false)
		p.closeMenu()
		var back = whole2(), again = click(p, 'supplementaries:soap', pos, true)
		p.closeMenu()
		out('adapt ' + id + ' dyed=' + (dyed != first) + ' back=' + (back == first) + ' used=' + used + ' again=' + again + ' same_block=' + (blockId(level, pos) == id))
		if (back != first) out('note ' + id + ' first=' + first.slice(0, 260) + ' back=' + back.slice(0, 260))
	}

	function stone(level, pos, label) {
		for (var y = 0; y < 2; y++) {
			var be = level.getBlockEntity(pos.above(y))
			if (be == null) { out('stone ' + label + ' half=' + y + ' none ' + blockId(level, pos.above(y))); continue }
			var w = be.getWaystone()
			out('stone ' + label + ' half=' + y + ' block=' + blockId(level, pos.above(y)) + ' valid=' + w.isValid() + ' type=' + w.getWaystoneType() + ' name=' + w.getName()
				+ ' id=' + w.getWaystoneUid() + ' owner=' + w.getOwnerUid() + ' at=' + w.getPos().toShortString().replace(/ /g, '') + ' .')
		}
	}

	function handle(server, text) {
		var a = text.split(/\s+/), level = server.overworld()
		function pos(i) { return new $DPos(parseInt(a[i]), parseInt(a[i + 1]), parseInt(a[i + 2])) }
		function kind(name) { if (!KINDS[name]) throw 'no kind ' + name; return KINDS[name] }
		switch (a[0]) {
			case 'put': {
				var k = kind(a[1]), p = player(server, a[2]), at = pos(3)
				p.getInventory().clearContent()
				hand(p, some(k.put, 1))
				useOn(p, at.below(), $DDir.UP)
				p.closeMenu()
				if (blockId(level, at) != k.put) throw a[1] + ' was not placed: ' + blockId(level, at)
				fill(level, at, k)
				kept[key(at)] = look(level, at)
				out('put ' + a[1] + ' block=' + k.put + ' parts=' + kept[key(at)].parts + ' items=' + total(kept[key(at)].items))
				return
			}
			case 'walk': kind(a[2]); walk(player(server, a[3]), a[1], a[2], pos(4)); return
			case 'read': {
				var now = compare(level, pos(2), a[5])
				out('read ' + a[5] + ' ok=' + now.ok + ' block=' + now.id + ' parts=' + now.parts + ' items_equal=' + now.items_equal + ' data_equal=' + now.data_equal + ' ground=' + now.ground)
				return
			}
			case 'brk': kind(a[1]); breaks(player(server, a[2]), pos(3), a[6]); return
			case 'same': {
				if (!drops[a[1]] || !drops[a[2]]) throw 'no drops ' + a[1] + ' ' + a[2]
				var empty = total(drops[a[1]]) == 0
				out('same ' + a[1] + ' ' + a[2] + ' equal=' + (!empty && differ(drops[a[1]], drops[a[2]], a[2]) == 0))
				return
			}
			case 'click': {
				var cp = player(server, a[1]), cat = pos(3), was = blockId(level, cat)
				onGround(level, cat).forEach(e => e.discard())
				var spent = click(cp, a[2], cat, false), is = blockId(level, cat), fell = 0
				cp.closeMenu()
				onGround(level, cat).forEach(e => { fell += e.getItem().getCount() })
				out('click ' + a[7] + ' ok=' + (a[6] == '=' ? is == was && spent == 0 : is == a[6] && spent == 1) + ' block=' + is + ' used=' + spent + ' ground=' + fell)
				return
			}
			case 'open': {
				var op = player(server, a[1])
				hand(op, $DStack.EMPTY)
				op.setShiftKeyDown(false)
				useOn(op, pos(2), $DDir.UP)
			}
			// falls through
			case 'menu': {
				var mp = player(server, a[1]), menu = mp.containerMenu
				out('menu ' + a[a.length - 1] + ' ' + String(menu).split('@')[0].split('.').pop() + ' valid=' + menu.stillValid(mp))
				return
			}
			case 'take': {
				var tp = player(server, a[1]), box = pos(3)
				var everywhere = function () { // a function inside a case is not hoisted by Rhino
					var all = {}
					scanInto(look(level, box).items, all)
					for (var i = 0; i < tp.getInventory().getContainerSize(); i++) addStack(tp.getInventory().getItem(i), all)
					onGround(level, box).forEach(e => addStack(e.getItem(), all))
					return all
				}
				var scanInto = function (from, all) { Object.keys(from).forEach(n => { all[n] = (all[n] || 0) + from[n] }) }
				var addStack = function (st, all) {
					if (st.isEmpty()) return
					var n = idOf(st) + (st.nbt == null ? '' : String(st.nbt))
					all[n] = (all[n] || 0) + st.getCount()
				}
				var before = everywhere(), had = total(look(level, box).items)
				tp.containerMenu.clicked(parseInt(a[2]), 0, $DClick.QUICK_MOVE, tp)
				out('take ' + a[6] + ' equal=' + (differ(before, everywhere(), a[6]) == 0) + ' taken=' + (had - total(look(level, box).items)))
				return
			}
			case 'all': whole(player(server, a[3]), parseInt(a[1]), parseInt(a[2]), pos(4)); return
			case 'pairs': pairs(player(server, a[1]), pos(2)); return
			case 'adapt': adapt(player(server, a[2]), a[1], pos(3)); return
			case 'collar': case 'soapmob': {
				var mob = tagged(server, a[2]), who = player(server, a[1]), n = ''
				if (a[0] == 'soapmob') {
					hand(who, some('supplementaries:soap', 5))
					who.interactOn(mob, $DHand.MAIN_HAND)
					n = ' used=' + (5 - who.getMainHandItem().getCount())
					hand(who, $DStack.EMPTY)
				}
				out('collar ' + a[3] + ' color=' + String(mob.getCollarColor ? mob.getCollarColor() : mob.getColor()) + n)
				return
			}
			case 'tame': tagged(server, a[2]).tame(player(server, a[1])); out('tame ' + a[2] + ' by ' + a[1]); return
			case 'stone': stone(level, pos(1), a[4]); return
			case 'place': {
				var lp = player(server, a[1]), lat = pos(3)
				lp.getInventory().clearContent()
				hand(lp, some(a[2], 1))
				useOn(lp, lat.below(), $DDir.UP)
				lp.closeMenu()
				out('place ' + a[2] + ' block=' + blockId(level, lat))
				return
			}
			case 'name': case 'links': {
				var list = Java.loadClass('net.blay09.mods.waystones.core.WaystoneManager').get(server)
				if (a[0] == 'name') {
					list.getWaystoneById(level.getBlockEntity(pos(1)).getWaystone().getWaystoneUid()).get().setName(a[4])
					list.setDirty()
					out('name ' + a[4])
					return
				}
				var type = Java.loadClass('net.blay09.mods.waystones.core.WaystoneTypes').getSharestone(a[1] == 'plain' ? null : $DColor.byName(a[1], null)), names = []
				list.getWaystonesByType(type).forEach(w => names.push(String(w.getName())))
				out('links ' + a[2] + ' n=' + names.length + ' ' + names.sort().join(' ') + ' .')
				return
			}
			case 'count': {
				var mid = pos(2), near = parts(level, mid)
				out('count ' + a[1] + ' parts=' + near.length + ' all=' + (blockId(level, mid) == a[5]))
				return
			}
			case 'stock': {
				var where = pos(1), store = level.getBlockEntity(where).getCapability($DCaps.ITEM_HANDLER, null).orElse(null)
				if (store == null) throw 'no item handler'
				FILL.forEach((st, i) => store.insertItem(i, make(st), false))
				kept[key(where)] = look(level, where)
				out('stock ' + a[4] + ' items=' + total(kept[key(where)].items))
				return
			}
			case 'claim': {
				var cl = player(server, a[1]), api = Java.loadClass('dev.ftb.mods.ftbchunks.data.FTBChunksAPI').getManager()
				var team = api.getData(cl), chunk = new (Java.loadClass('dev.ftb.mods.ftblibrary.math.ChunkDimPos'))(level, new $DPos(parseInt(a[2]), 0, parseInt(a[3])))
				var done = team.claim(cl.createCommandSourceStack(), chunk, false).isSuccess()
				if (a[4] == 'open') {
					var $Props = Java.loadClass('dev.ftb.mods.ftbchunks.data.FTBChunksTeamData'), $Mode = Java.loadClass('dev.ftb.mods.ftbteams.data.PrivacyMode')
					team.getTeam().setProperty($Props.BLOCK_INTERACT_MODE, $Mode.PUBLIC)
					team.getTeam().setProperty($Props.BLOCK_EDIT_AND_INTERACT_MODE, $Mode.PUBLIC)
				}
				out('claim ' + a[1] + ' done=' + done + ' open=' + (a[4] == 'open'))
				return
			}
			case 'owner': {
				var on = player(server, a[4])
				level.getBlockEntity(pos(1)).setOwner(String(on.getGameProfile().getId()), on.getGameProfile().getName())
				out('owner ' + a[4])
				return
			}
		}
		throw 'unknown ' + a[0]
	}

	ServerEvents.commandRegistry(e => {
		const { commands: C } = e
		e.register(C.literal('zdy').requires(s => s.hasPermission(2))
			.then(C.argument('args', $DStr.greedyString())
				.executes(ctx => {
					try { handle(ctx.source.server, String($DStr.getString(ctx, 'args'))) } catch (err) { out('error ' + err) }
					return 1
				})))
	})
})()
