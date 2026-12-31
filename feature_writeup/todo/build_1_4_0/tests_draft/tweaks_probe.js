// SPDX-License-Identifier: GPL-3.0-only
// Scratch-only probe of k_tweaks_server.qb, f_world.qb section 3 and k_client.qb; never in the pack. Prep lines copy it into a scratch
// server's kubejs/server_scripts as zz_tweaks_probe.js, `run_captures.py serve --file` into a capture client's. Output: "[zct] ..." lines.
// NAME * = the first player.
//   /zct pack NAME KIND X Y Z       KIND backpack, large_backpack, travel_backpack: NAME walks a filled one through everything a player can
//                                   do with it (use, clicks, shift-click, number key, drag, take out, place, open, pick up, break) at the
//                                   free block X Y Z over a full block. One line per step: "pack KIND STEP equal=true|false menu=...";
//                                   equal = every item counted, inside backpacks, in slots, on the cursor, in the block, on the ground
//   /zct empty NAME KIND X Y Z      the same with an empty one: "empty KIND STEP menu=..."
//   /zct give NAME KIND             a filled one into NAME's main hand
//   /zct box X Y Z LABEL            "box LABEL BLOCK stacks=N items=N" of the container there, and what it holds
//   /zct insert X Y Z LABEL         "insert LABEL taken=N": a stick offered to every slot from six sides and from no side
//   /zct insertitem NAME LABEL      the same for the item in NAME's hand
//   /zct hit NAME TAG N LABEL       NAME hits the corpse TAG N times: "hit LABEL 1:player/0 2:skeleton/0 ...", the number = stacks in it
//   /zct poke TAG N LABEL           N times damage of no player and of a player's arrow
//   /zct stock TAG STACK|-          puts a stack into the corpse's first slot, - empties it
//   /zct feeder NAME X Y Z          fills the hummingbird feeder there with everything it takes and does not take
//   /zct nv NAME LABEL              "nv LABEL ticks=N particles=... icon=..." of NAME's Night Vision, 0 = none
//   /zct size TAG LABEL             hitbox and eye height
//   /zct tries DIM X Z R N FEATURE LABEL [mixed|pure]   (mixed: chunks of river and land, pure: river only) N runs of the placement rules of a placed feature (not the plant) from the chunks
//                                   within R chunks of block X Z: "tries LABEL river=N passed=N per_1000=N", chunks whose middle is a river
//   /zct vista NAME [BIOME]         moves NAME, a spectator, to the loaded spot within 36 blocks with the longest free view
//   /zct fog LABEL                  singleplayer client: "fog LABEL near=START-END far=START-END" in blocks, of the game's terrain fog and of Distant
//                                   Horizons' fog, where the camera is
//   /zct farfog on|off              [fog] netherFarTerrainFog in memory (read when the Nether is entered)
//   /zct cmds NAME CMD ...          which commands NAME may use
(() => {
	const $TStr = Java.loadClass('com.mojang.brigadier.arguments.StringArgumentType')
	const $TForge = Java.loadClass('net.minecraftforge.registries.ForgeRegistries')
	const $TCaps = Java.loadClass('net.minecraftforge.common.capabilities.ForgeCapabilities')
	const $TStack = Java.loadClass('net.minecraft.world.item.ItemStack')
	const $TNbt = Java.loadClass('net.minecraft.nbt.TagParser')
	const $TPos = Java.loadClass('net.minecraft.core.BlockPos')
	const $TDir = Java.loadClass('net.minecraft.core.Direction')
	const $TVec = Java.loadClass('net.minecraft.world.phys.Vec3')
	const $THit = Java.loadClass('net.minecraft.world.phys.BlockHitResult')
	const $THand = Java.loadClass('net.minecraft.world.InteractionHand')
	const $TClick = Java.loadClass('net.minecraft.world.inventory.ClickType')
	const $TAABB = Java.loadClass('net.minecraft.world.phys.AABB')
	const $TItemEntity = Java.loadClass('net.minecraft.world.entity.item.ItemEntity')
	const $TSource = Java.loadClass('net.minecraft.world.damagesource.DamageSource')
	const $TEffects = Java.loadClass('net.minecraft.world.effect.MobEffects')
	const SLOTS = { backpack: 9, large_backpack: 18, travel_backpack: 27 }
	const FILL = ['{id:"minecraft:cobblestone",Count:64b}', '{id:"minecraft:diamond_sword",Count:1b,tag:{Damage:5,display:{Name:\'{"text":"kept"}\'}}}',
		'{id:"minecraft:ender_pearl",Count:16b}', '{id:"minecraft:shulker_box",Count:1b,tag:{BlockEntityTag:{Items:[{Slot:0b,id:"minecraft:emerald",Count:9b}]}}}',
		'{id:"minecraft:diamond",Count:23b}', '{id:"minecraft:potion",Count:1b,tag:{Potion:"minecraft:healing"}}', '{id:"minecraft:cooked_beef",Count:7b}',
		'{id:"minecraft:wooden_hoe",Count:1b,tag:{Damage:3}}', '']
	function out(s) { console.info('[zct] ' + s) }
	function idOf(st) { return String($TForge.ITEMS.getKey(st.getItem())) }
	function make(snbt) { return $TStack.of($TNbt.parseTag(snbt)) }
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
		return hit
	}
	function handler(o, side) { return o.getCapability($TCaps.ITEM_HANDLER, side).orElse(null) }
	function isPack(st) { return idOf(st).indexOf('wardrobe:') == 0 && idOf(st).indexOf('backpack') > 0 }
	function menuOf(p) { return String(p.containerMenu).split('@')[0].split('.').pop() }

	// every item once: item + tag -> count
	function count(all, st) {
		if (st == null || st.isEmpty()) return
		var k = idOf(st) + (st.nbt == null ? '' : String(st.nbt))
		all[k] = (all[k] || 0) + st.getCount()
		if (!isPack(st)) return
		var box = handler(st, null)
		for (var i = 0; i < box.getSlots(); i++) count(all, box.getStackInSlot(i))
	}
	function everything(p, pos) {
		var all = {}, inv = p.getInventory()
		for (var i = 0; i < inv.getContainerSize(); i++) count(all, inv.getItem(i))
		count(all, p.containerMenu.getCarried())
		var be = p.level.getBlockEntity(pos), box = be == null ? null : handler(be, null)
		if (box != null) {
			for (var s = 0; s < box.getSlots(); s++) count(all, box.getStackInSlot(s))
		}
		var block = String($TForge.BLOCKS.getKey(p.level.getBlockState(pos).getBlock()))
		if (block.indexOf('wardrobe:') == 0) all[block.replace('_block', '')] = (all[block.replace('_block', '')] || 0) + 1
		p.level.getEntitiesOfClass($TItemEntity, new $TAABB(pos).inflate(8)).forEach(e => count(all, e.getItem()))
		return all
	}
	function differ(a, b, say) {
		var n = 0
		Object.keys(a).concat(Object.keys(b).filter(k => !(k in a))).forEach(k => {
			if ((a[k] || 0) == (b[k] || 0)) return
			n++
			out('diff ' + say + ' ' + k.slice(0, 120) + ' before=' + (a[k] || 0) + ' now=' + (b[k] || 0))
		})
		return n
	}
	function filled(kind) {
		var st = make('{id:"wardrobe:' + kind + '",Count:1b}'), box = handler(st, null)
		for (var i = 0; i < SLOTS[kind]; i++) if (FILL[i % 9] != '') box.setStackInSlot(i, make(FILL[i % 9]))
		return st
	}
	function inside(box) {
		var n = 0
		for (var i = 0; i < box.getSlots(); i++) n += box.getStackInSlot(i).getCount()
		return n
	}
	function use(p) { return String(p.gameMode.useItem(p, p.level, p.getMainHandItem(), $THand.MAIN_HAND)) }
	function useOn(p, pos, face) {
		var hit = new $THit(new $TVec(pos.getX() + 0.5, pos.getY() + (face == $TDir.UP ? 1 : 0.5), pos.getZ() + 0.5), face, pos, false)
		return String(p.gameMode.useItemOn(p, p.level, p.getMainHandItem(), $THand.MAIN_HAND, hit))
	}
	function hand(p, st) { p.getInventory().setItem(p.getInventory().selected, st) }

	// everything a hand can try to put into the open backpack
	function pushIn(p, n) {
		var menu = p.containerMenu, inv = p.getInventory()
		menu.setCarried(make('{id:"minecraft:gold_ingot",Count:3b}'))
		inv.setItem(9, make('{id:"minecraft:iron_ingot",Count:10b}'))
		inv.setItem(5, make('{id:"minecraft:lapis_lazuli",Count:4b}'))
		return () => {
			menu.clicked(8, 0, $TClick.PICKUP, p)
			menu.clicked(0, 0, $TClick.PICKUP, p)
			menu.clicked(-999, 0, $TClick.QUICK_CRAFT, p)
			menu.clicked(8, 1, $TClick.QUICK_CRAFT, p)
			menu.clicked(-999, 2, $TClick.QUICK_CRAFT, p)
			menu.clicked(8, 5, $TClick.SWAP, p)
			menu.clicked(n + 32, 0, $TClick.QUICK_MOVE, p)
		}
	}
	function walk(p, kind, pos) {
		var n = SLOTS[kind], floor = pos.below(), before = null
		function step(name, more) {
			out('pack ' + kind + ' ' + name + ' equal=' + (differ(before, everything(p, pos), kind + '_' + name) == 0) + ' menu=' + menuOf(p) + (more ? ' ' + more : ''))
		}
		p.closeMenu()
		p.getInventory().clearContent()
		p.setShiftKeyDown(false)
		hand(p, filled(kind))
		before = everything(p, pos)
		use(p)
		step('open')
		var box = handler(p.getMainHandItem(), null), had = inside(box), push = pushIn(p, n)
		before = everything(p, pos)
		push()
		step('push', 'put_in=' + (inside(box) - had))
		p.getInventory().setItem(12, p.containerMenu.getCarried())
		p.containerMenu.setCarried($TStack.EMPTY)
		p.containerMenu.clicked(0, 0, $TClick.QUICK_MOVE, p)
		p.containerMenu.clicked(1, 0, $TClick.PICKUP, p)
		step('take', 'taken=' + (had - inside(box)))
		p.closeMenu()
		step('close')
		for (var i = 1; i <= 3; i++) {
			useOn(p, floor, $TDir.UP)
			step('place' + i, 'block=' + String($TForge.BLOCKS.getKey(p.level.getBlockState(pos).getBlock())) + ' hand=' + idOf(p.getMainHandItem()))
			if (i == 2) {
				useOn(p, pos, $TDir.UP)
				var block = handler(p.level.getBlockEntity(pos), null), held = inside(block)
				step('open_block')
				p.getInventory().setItem(5, make('{id:"minecraft:quartz",Count:6b}'))
				before = everything(p, pos)
				p.containerMenu.clicked(8, 5, $TClick.SWAP, p)
				p.containerMenu.clicked(n + 32, 0, $TClick.QUICK_MOVE, p)
				step('push_block', 'put_in=' + (inside(block) - held))
				p.closeMenu()
			}
			if (i == 3) break
			p.setShiftKeyDown(true)
			useOn(p, pos, $TDir.UP)
			p.setShiftKeyDown(false)
			step('pick' + i, 'hand=' + idOf(p.getMainHandItem()) + ' air=' + p.level.getBlockState(pos).isAir())
		}
		p.gameMode.destroyBlock(pos)
		step('break', 'air=' + p.level.getBlockState(pos).isAir())
	}
	function walkEmpty(p, kind, pos) {
		p.closeMenu()
		p.getInventory().clearContent()
		p.setShiftKeyDown(false)
		hand(p, make('{id:"wardrobe:' + kind + '",Count:1b}'))
		use(p)
		out('empty ' + kind + ' use menu=' + menuOf(p))
		useOn(p, pos.below(), $TDir.UP)
		out('empty ' + kind + ' place block=' + String($TForge.BLOCKS.getKey(p.level.getBlockState(pos).getBlock())) + ' hand=' + idOf(p.getMainHandItem()))
		useOn(p, pos, $TDir.UP)
		out('empty ' + kind + ' open_block menu=' + menuOf(p))
		p.setShiftKeyDown(true)
		useOn(p, pos, $TDir.UP)
		p.setShiftKeyDown(false)
		out('empty ' + kind + ' pick hand=' + idOf(p.getMainHandItem()) + ' air=' + p.level.getBlockState(pos).isAir())
	}
	function offer(box) {
		var taken = 0
		if (box == null) throw 'no item handler'
		for (var i = 0; i < box.getSlots(); i++) taken += 5 - box.insertItem(i, make('{id:"minecraft:stick",Count:5b}'), false).getCount()
		return taken
	}

	function feeder(p, pos) {
		var spot = pos.getX() + ' ' + pos.getY() + ' ' + pos.getZ()
		function one(label, from, snbt, full) {
			p.getInventory().clearContent()
			if (full) for (var i = 0; i < 36; i++) p.getInventory().setItem(i, make('{id:"minecraft:cobblestone",Count:64b}'))
			hand(p, make(snbt))
			var had = p.getMainHandItem().getCount(), id = idOf(p.getMainHandItem())
			p.server.runCommandSilent('setblock ' + spot + ' minecraft:air')
			p.server.runCommandSilent('setblock ' + spot + ' alexsmobs:hummingbird_feeder[waterlogged=false,contents=' + from + ']')
			useOn(p, pos, $TDir.UP)
			var left = 0, bottles = 0, ground = 0
			for (var k = 0; k < 41; k++) {
				var st = p.getInventory().getItem(k)
				if (idOf(st) == id && !st.isEmpty()) left += st.getCount()
				if (idOf(st) == 'minecraft:glass_bottle') bottles += st.getCount()
			}
			p.level.getEntitiesOfClass($TItemEntity, new $TAABB(p.blockPosition()).inflate(6)).forEach(e => { if (idOf(e.getItem()) == 'minecraft:glass_bottle') ground += e.getItem().getCount(); e.discard() })
			out('feeder ' + label + ' from=' + from + ' to=' + (String(p.level.getBlockState(pos)).match(/contents=(\d)/) || [0, 'none'])[1] + ' used=' + (had - left) + ' bottles=' + bottles + ' ground=' + ground)
		}
		var water = '{id:"minecraft:potion",Count:1b,tag:{Potion:"minecraft:water"}}'
		one('sugar', 0, '{id:"minecraft:sugar",Count:3b}')
		one('powdered', 0, '{id:"creativedelight:powdered_sugar",Count:3b}')
		one('honey', 0, '{id:"minecraft:honey_bottle",Count:3b}')
		one('honey_on_water', 1, '{id:"minecraft:honey_bottle",Count:3b}')
		one('last_honey', 1, '{id:"minecraft:honey_bottle",Count:1b}')
		one('honey_full_inventory', 1, '{id:"minecraft:honey_bottle",Count:3b}', true)
		one('second_honey', 2, '{id:"minecraft:honey_bottle",Count:3b}')
		one('second_sugar', 3, '{id:"minecraft:sugar",Count:3b}')
		one('water', 0, water)
		one('water_on_sweet', 2, water)
		one('second_water', 1, water)
		one('healing_potion', 2, '{id:"minecraft:potion",Count:1b,tag:{Potion:"minecraft:healing"}}')
		one('feather', 1, '{id:"minecraft:feather",Count:3b}') // no stick: Supplementaries places those
		// everything the tag holds (ItemStack.is is ambiguous for Rhino)
		Ingredient.of('#creativedelight:sweeteners/drink').getItemIds().forEach(id => {
			var st = new $TStack($TForge.ITEMS.getValue(new (Java.loadClass('net.minecraft.resources.ResourceLocation'))(id)))
			out('sweetener ' + idOf(st) + ' leaves=' + (st.hasCraftingRemainingItem() ? idOf(st.getCraftingRemainingItem()) : 'nothing'))
		})
	}

	// blocks free of anything along one line from the eye, up to 100; the first 8 in single steps, so a thin wall in front counts
	function freeLine(level, x, y, z, yaw, drop) {
		var a = yaw * 0.017453292519943295 /* Math.PI is undefined in this Rhino */, sx = -Math.sin(a), sz = Math.cos(a), far = 0
		for (var d = 1; d <= 100; d += d < 8 ? 1 : 2) {
			var at = new $TPos(Math.floor(x + sx * d), Math.floor(y - drop * d), Math.floor(z + sz * d))
			if (!level.isLoaded(at) || !level.getBlockState(at).isAir()) break
			far = d
		}
		return far
	}
	function vista(p, want) {
		var level = p.level, best = null, at = p.blockPosition()
		var biome = want || String(level.getBiome(at).unwrapKey().get().location())
		for (var dx = -36; dx <= 36; dx += 12) for (var dz = -36; dz <= 36; dz += 12) for (var y = 40; y <= 100; y += 12) {
			var pos = new $TPos(at.getX() + dx, y, at.getZ() + dz)
			if (!level.isLoaded(pos) || !level.getBlockState(pos).isAir() || String(level.getBiome(pos).unwrapKey().get().location()) != biome) continue
			var ex = pos.getX() + 0.5, ey = y + 0.5, ez = pos.getZ() + 0.5
			for (var yaw = 0; yaw < 360; yaw += 30) {
				// own steps instead of level.clip: a clip called from here ran on without an end and generated chunks
				var mid = freeLine(level, ex, ey, ez, yaw, 0.04)
				if (best != null && mid * 3 <= best.sum) continue
				var sum = mid + Math.min(mid, freeLine(level, ex, ey, ez, yaw - 20, 0.04)) + Math.min(mid, freeLine(level, ex, ey, ez, yaw + 20, 0.04))
				if (best == null || sum > best.sum) best = { sum: sum, far: mid, x: ex, y: ey, z: ez, yaw: yaw }
			}
		}
		if (best == null) { out('vista none biome=' + biome); return }
		var feet = (best.y - 1.62).toFixed(2)
		p.server.runCommandSilent('execute as ' + p.getGameProfile().getName() + ' at @s run tp @s ' + best.x + ' ' + feet + ' ' + best.z + ' ' + best.yaw + ' 2')
		out('vista biome=' + biome + ' free=' + best.far.toFixed(0) + ' sum=' + best.sum.toFixed(0) + ' at=' + best.x + ',' + feet + ',' + best.z + ' yaw=' + best.yaw)
	}

	function tries(server, a) {
		var $Key = Java.loadClass('net.minecraft.resources.ResourceKey'), $Reg = Java.loadClass('net.minecraft.core.Registry'), $Rl = Java.loadClass('net.minecraft.resources.ResourceLocation')
		var $Streams = Java.loadClass('com.google.common.collect.Streams'), $Opt = Java.loadClass('java.util.Optional'), $PCtx = Java.loadClass('net.minecraft.world.level.levelgen.placement.PlacementContext')
		var level = zctLevel(server, a[1])
		if (level == null) throw 'no dimension ' + a[1]
		var placed = server.registryAccess().registryOrThrow($Reg.PLACED_FEATURE_REGISTRY).get(new $Rl(a[6]))
		if (placed == null) throw 'no placed feature ' + a[6]
		var ctx = new $PCtx(level, level.getChunkSource().getGenerator(), $Opt.of(placed)), random = level.getRandom()
		var cx = parseInt(a[2]) >> 4, cz = parseInt(a[3]) >> 4, r = parseInt(a[4]), n = parseInt(a[5]), rivers = [], rules = [], kind = a[8] || 'middle'
		for (var x = cx - r; x <= cx + r; x++) for (var z = cz - r; z <= cz + r; z++) {
			level.getChunk(x, z)
			var river = 0
			for (var q = 0; q < 16; q++) if (String(level.getNoiseBiome(x * 4 + (q & 3), 15, z * 4 + (q >> 2)).unwrapKey().get().location()) == 'minecraft:river') river++
			var mid = String(level.getNoiseBiome(x * 4 + 2, 15, z * 4 + 2).unwrapKey().get().location()) == 'minecraft:river'
			if (kind == 'mixed' ? river > 0 && river < 16 : kind == 'pure' ? river == 16 : mid) rivers.push(new $TPos(x * 16, 0, z * 16))
		}
		if (rivers.length == 0) throw 'no river chunk'
		placed.placement().forEach(rule => rules.push(rule))
		var passed = 0
		for (var i = 0; i < n; i++) {
			var spots = [rivers[i % rivers.length]]
			rules.forEach(rule => {
				var next = []
				// a stream's own methods are closed to scripts, a static helper reads it; one position is enough for pass or fail
				spots.forEach(s => { var q = $Streams.findLast(rule.getPositions(ctx, random, s)); if (q.isPresent()) next.push(q.get()) })
				spots = next
			})
			if (spots.length > 0) passed++
		}
		out('tries ' + a[7] + ' rules=' + rules.length + ' river=' + rivers.length + ' passed=' + passed + ' per_1000=' + Math.round(passed * 1000 / n))
	}

	function handle(server, text) {
		var a = text.split(/\s+/)
		function pos(i) { return new $TPos(parseInt(a[i]), parseInt(a[i + 1]), parseInt(a[i + 2])) }
		switch (a[0]) {
			case 'pack': walk(player(server, a[1]), a[2], pos(3)); return
			case 'empty': walkEmpty(player(server, a[1]), a[2], pos(3)); return
			case 'give': hand(player(server, a[1]), filled(a[2])); out('give ' + a[1] + ' ' + a[2] + ' items=' + inside(handler(player(server, a[1]).getMainHandItem(), null))); return
			case 'box': {
				var where = pos(1), state = server.overworld().getBlockState(where), be = server.overworld().getBlockEntity(where), box = be == null ? null : handler(be, null)
				if (box == null) { out('box ' + a[4] + ' no container'); return }
				var all = {}, stacks = 0
				for (var i = 0; i < box.getSlots(); i++) { count(all, box.getStackInSlot(i)); if (!box.getStackInSlot(i).isEmpty()) stacks++ }
				out('box ' + a[4] + ' ' + $TForge.BLOCKS.getKey(state.getBlock()) + ' stacks=' + stacks + ' items=' + inside(box) + ' ' + Object.keys(all).sort().map(k => k.replace(/\{.*/, '+') + '*' + all[k]).join(' '))
				return
			}
			case 'insert': {
				var target = server.overworld().getBlockEntity(pos(1)), taken = offer(handler(target, null))
				$TDir.values().forEach(side => { taken += offer(handler(target, side)) })
				out('insert ' + a[4] + ' taken=' + taken)
				return
			}
			case 'insertitem': out('insert ' + a[2] + ' taken=' + offer(handler(player(server, a[1]).getMainHandItem(), null))); return
			case 'hit': {
				var hp = player(server, a[1]), said = []
				for (var h = 1; h <= parseInt(a[3]); h++) {
					var c = tagged(server, a[2])
					if (c != null) hp.attack(c)
					c = tagged(server, a[2])
					if (c == null) { said.push(h + ':gone'); break }
					var full = 0
					c.getDeath().getAllItems().forEach(st => { if (!st.isEmpty()) full++ })
					said.push(h + ':' + (c.isSkeleton() ? 'skeleton' : 'player') + '/' + full)
				}
				out('hit ' + a[4] + ' ' + said.join(' ') + ' .')
				return
			}
			case 'poke': {
				var target2 = tagged(server, a[1]), shooter = server.getPlayerList().getPlayers().get(0)
				var arrow = new (Java.loadClass('net.minecraft.world.entity.projectile.Arrow'))(target2.level, shooter)
				for (var k = 0; k < parseInt(a[2]); k++) { target2.attack($TSource.GENERIC, 5); target2.attack($TSource.arrow(arrow, shooter), 5) }
				out('poke ' + a[3] + ' ' + (target2.isRemoved() ? 'gone' : target2.isSkeleton() ? 'skeleton' : 'player'))
				return
			}
			case 'stock': tagged(server, a[1]).getDeath().getMainInventory().set(0, a[2] == '-' ? $TStack.EMPTY : make(a.slice(2).join(' '))); out('stock ' + a[1]); return
			case 'feeder': feeder(player(server, a[1]), pos(2)); return
			case 'nv': {
				var e = player(server, a[1]).getEffect($TEffects.NIGHT_VISION)
				out('nv ' + a[2] + ' ticks=' + (e == null ? 0 : e.getDuration()) + (e == null ? '' : ' particles=' + e.isVisible() + ' icon=' + e.showIcon()))
				return
			}
			case 'size': {
				var m = tagged(server, a[1])
				if (m == null) { out('size ' + a[2] + ' gone'); return }
				var bb = m.getBoundingBox()
				out('size ' + a[2] + ' width=' + bb.getXsize().toFixed(2) + ' height=' + bb.getYsize().toFixed(2) + ' eye=' + m.getEyeHeight().toFixed(2))
				return
			}
			case 'tries': tries(server, a); return
			case 'vista': vista(player(server, a[1]), a[2]); return
			case 'fog':
				var near = Java.loadClass('com.SaintAlfonzo.creativecompat.fog.BiomeFog').span()
				var far = Java.loadClass('com.seibel.distanthorizons.api.DhApi$Delayed').configs.graphics()
				var radius = 16 * Number(far.chunkRenderDistance().getValue()), farFog = far.fog().farFog()
				out('fog ' + a[1] + ' near=' + Math.round(near.start()) + '-' + Math.round(near.end()) + ' far=' + Math.round(radius * Number(farFog.farFogStartDistance().getValue()))
					+ '-' + Math.round(radius * Number(farFog.farFogEndDistance().getValue())))
				return
			case 'farfog': Java.loadClass('com.SaintAlfonzo.creativecompat.CompatConfig').FOG.netherFarTerrainFog.set(a[1] == 'on'); out('farfog ' + a[1]); return
			case 'cmds': {
				var source = player(server, a[1]).createCommandSourceStack(), root = server.getCommands().getDispatcher().getRoot()
				out('cmds ' + a[1] + ' level2=' + source.hasPermission(2) + ' ' + a.slice(2).map(x => x + '=' + (root.getChild(x) != null && root.getChild(x).canUse(source) ? 'yes' : 'no')).join(' ') + ' .')
				return
			}
		}
		throw 'unknown ' + a[0]
	}

	ServerEvents.commandRegistry(e => {
		const { commands: C } = e
		e.register(C.literal('zct').requires(s => s.hasPermission(2))
			.then(C.argument('args', $TStr.greedyString())
				.executes(ctx => {
					try { handle(ctx.source.server, String($TStr.getString(ctx, 'args'))) } catch (err) { out('error ' + err) }
					return 1
				})))
	})
})()

/** getLevel(ResourceKey) is ambiguous for Rhino: the level with this dimension id, or null. */
function zctLevel(server, id) {
	var found = null
	server.allLevels.forEach(function (l) {
		var dim
		try { dim = String(l.dimension().location()) } catch (x) { dim = String(l.dimension) }
		if (dim == String(id)) found = l
	})
	return found
}
