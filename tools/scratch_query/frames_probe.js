// SPDX-License-Identifier: GPL-3.0-only
// Creative Frames server checks (feature_writeup/plan_creative_frames.md step 5b, tests FRM-*). Scratch-only: qrun.py copies it into the
// scratch server, never into the pack. Superflat, floor top at y -61; every scene needs its area force-loaded (r1228/frames_server.qb).
//
//   /frt old build X Z        every state of every old block, filled in turn; chests, carts and dropped stacks of old items; a template,
//                             a schematic and a contraption (conversion off)
//   /frt old check X Z T      the same places after the world was loaded again with conversion on; T = first | again
//   /frt old sample NAME X Z  the printed copy of the old sample
//   /frt life X Z [FROM TO]   each block of the table: place, fill, reinforce, glow, wrench, screwdriver, hammer, fill, break; items counted
//   /frt parts X Z            reinforced layers, boards and slabs taken off piece by piece
//   /frt doors X Z            the 16 metal doors and trapdoors, short doors, iron fence gate, buttons: hand, signal, ticks, key
//   /frt stack X Z            two states of each double block, from either piece, by a click
//   /frt rows X Z             each block with a row: two more clicks go on with it
//   /frt slopes X Z           slope height, plants on filled blocks, fire and explosion rules
//   /frt panel X Z            every trapdoor of the pack in a Framed Panel (decor-and-framed-blocks #17)
//   /frt print build|check|overbuild|overcheck X Z    special blocks through the Schematicannon with exactly the items Create asks for
//   /frt broken X Z           filled doors broken by a player, TNT and a removed floor
//   /frt others X Z           what other jars of the pack do with these blocks: plant in an empty pot, sounds, walk speed tag
//   /frt recipes              a recipe for each shown item, none for an old one
//   /frt gallery X Z          all blocks, empty and filled, for the client shots
//
// Lines: `[frt] <scene> case=<id> ok=true|false <facts>`, `[frt] sum=<scene> n= bad=`, `[frt] end=<scene>`, `[frt] error ...`.
;(() => {
	const $FrStr = Java.loadClass('com.mojang.brigadier.arguments.StringArgumentType')
	const $FrPos = Java.loadClass('net.minecraft.core.BlockPos')
	const $FrVec = Java.loadClass('net.minecraft.world.phys.Vec3')
	const $FrVec3i = Java.loadClass('net.minecraft.core.Vec3i')
	const $FrBox = Java.loadClass('net.minecraft.world.phys.AABB')
	const $FrHit = Java.loadClass('net.minecraft.world.phys.BlockHitResult')
	const $FrDir = Java.loadClass('net.minecraft.core.Direction')
	const $FrHand = Java.loadClass('net.minecraft.world.InteractionHand')
	const $FrReg = Java.loadClass('net.minecraftforge.registries.ForgeRegistries')
	const $FrId = Java.loadClass('net.minecraft.resources.ResourceLocation')
	const $FrFake = Java.loadClass('net.minecraftforge.common.util.FakePlayerFactory')
	const $FrProfile = Java.loadClass('com.mojang.authlib.GameProfile')
	const $FrUuid = Java.loadClass('java.util.UUID')
	const $FrDrop = Java.loadClass('net.minecraft.world.entity.item.ItemEntity')
	const $FrStand = Java.loadClass('net.minecraft.world.entity.decoration.ArmorStand')
	const $FrTagKey = Java.loadClass('net.minecraft.tags.TagKey')
	const $FrRegistry = Java.loadClass('net.minecraft.core.Registry')
	const $FrTags = Java.loadClass('net.minecraft.nbt.TagParser')
	const $FrTag = Java.loadClass('net.minecraft.nbt.CompoundTag')
	const $FrList = Java.loadClass('java.util.ArrayList')
	const $FrMap = Java.loadClass('java.util.LinkedHashMap')
	const $FrBlock = Java.loadClass('net.minecraft.world.level.block.Block')
	const $FrBlocks = Java.loadClass('net.minecraft.world.level.block.Blocks')
	const $FrTrap = Java.loadClass('net.minecraft.world.level.block.TrapDoorBlock')
	const $FrGlue = Java.loadClass('com.simibubi.create.content.contraptions.glue.SuperGlueEntity')
	const $FrNeed = Java.loadClass('com.simibubi.create.content.schematics.requirement.ItemRequirement')
	const $FrTable = Java.loadClass('com.SaintAlfonzo.creativeframes.table.FrameTable')
	const $FrDoubles = Java.loadClass('com.SaintAlfonzo.creativeframes.stack.Doubles')
	const $FrStacking = Java.loadClass('com.SaintAlfonzo.creativeframes.stack.Stacking')
	const $FrLines = Java.loadClass('com.SaintAlfonzo.creativeframes.stack.Lines')

	const Y = -60
	const STONE = 'minecraft:polished_andesite'
	const STRONG = 'framedblocks:framed_reinforcement'
	const INNER = [null, [STONE, ''], ['minecraft:oak_planks', ''], ['minecraft:spruce_log', ',Properties:{axis:"x"}'], ['minecraft:white_concrete', '']]
	const DIRS = ['up', 'down', 'north', 'south', 'east', 'west']
	const STEP = { up: [0, 1, 0], down: [0, -1, 0], north: [0, 0, -1], south: [0, 0, 1], east: [1, 0, 0], west: [-1, 0, 0] }

	let queue = [], waiting = 0, watchers = [], tick = 0, bad = 0, total = 0

	// ---------------------------------------------------------------- small tools

	function say(line) { console.info('[frt] ' + line) }
	function verdict(scene, id, ok, facts) {
		total++
		if (!ok) bad++
		say(scene + ' case=' + id + ' ok=' + ok + (facts ? ' ' + facts : ''))
	}
	function pos(x, y, z) { return new $FrPos(Math.floor(x), Math.floor(y), Math.floor(z)) }
	function run(server, line) { return server.runCommandSilent(line) }
	function arr(list) {
		let out = []
		new $FrList(list).forEach(e => { out.push(e) })
		return out
	}
	function strings(map) {
		let out = {}, m = new $FrMap(map)
		new $FrList(m.keySet()).forEach(k => { out[String(k)] = String(m.get(k)) })
		return out
	}
	function converts() { return strings($FrTable.get().converts()) }
	function blockOf(id) { return $FrReg.BLOCKS.getValue(new $FrId(id)) }
	function hasBlock(id) { return $FrReg.BLOCKS.containsKey(new $FrId(id)) }
	function hasItem(id) { return $FrReg.ITEMS.containsKey(new $FrId(id)) }
	function itemId(stack) { return String($FrReg.ITEMS.getKey(stack.getItem())) }

	/** {id, p: {property: value}} of a state, read from its text "Block{ns:id}[a=b,...]". */
	function read(state) {
		let t = String(state), id = t.substring(t.indexOf('{') + 1, t.indexOf('}')), p = {}, a = t.indexOf('[')
		if (a >= 0) t.substring(a + 1, t.lastIndexOf(']')).split(',').forEach(kv => { p[kv.split('=')[0]] = kv.split('=')[1] })
		return { id: id, p: p }
	}
	function at_(level, q) { return read(level.getBlockState(q)) }
	const LISTS = {}
	function statesOf(id) {
		if (!LISTS[id]) LISTS[id] = arr(blockOf(id).getStateDefinition().getPossibleStates()).map(s => ({ s: s, p: read(s).p }))
		return LISTS[id]
	}
	/** The state of a block with these values; the others as in its default state. */
	function stateOf(id, want) {
		let base = read(blockOf(id).defaultBlockState()).p
		Object.keys(want).forEach(k => { if (k in base) base[k] = want[k] })
		let hit = statesOf(id).find(e => Object.keys(base).every(k => e.p[k] == base[k]))
		if (hit == null) throw 'no state ' + id + ' ' + JSON.stringify(want)
		return hit.s
	}
	function set(level, at, state, nbt) {
		level.setBlock(at, state, 18)
		if (nbt == null) return
		let be = level.getBlockEntity(at)
		if (be == null) return
		be.load($FrTags.parseTag(nbt))
		be.setChanged()
	}
	function air(level, at) { level.setBlock(at, $FrBlocks.AIR.defaultBlockState(), 18) }
	function clear(level, at, up) { for (let i = up || 0; i >= 0; i--) air(level, at.above(i)) }
	function data(level, at) {
		let be = level.getBlockEntity(at)
		return be == null ? '' : String(be.saveWithFullMetadata())
	}
	/** Names of the inner blocks in a saved block entity; empty copycat parts are not counted. */
	function inner(text) {
		let out = [], re = /Name: ?"([^"]+)"/g, m
		while ((m = re.exec(text)) != null) if (m[1] != 'create:copycat_base' && m[1] != 'minecraft:air') out.push(m[1])
		return out.sort()
	}
	/** The items copycat parts would give back. */
	function given(text) {
		let out = [], re = /(?:consumedItem|Item): ?\{[^{}]*?id: ?"([^"]+)"/g, m
		while ((m = re.exec(text)) != null) if (m[1] != 'minecraft:air') out.push(m[1])
		return out.sort()
	}
	function on(text, key) { return new RegExp('\\b' + key + ': ?1b').test(text) }
	/** Item counts by id in saved text; stacks without a tag only. */
	function saved(text) {
		let out = {}
		;(text.match(/\{[^{}]*\}/g) || []).forEach(s => {
			let id = /\bid: ?"([^"]+)"/.exec(s), n = /\bCount: ?(-?\d+)b/.exec(s)
			if (id != null && n != null) out[id[1]] = (out[id[1]] || 0) + Number(n[1])
		})
		return out
	}

	function drops(level, at, r) {
		let out = {}
		arr(level.getEntitiesOfClass($FrDrop, new $FrBox(at).inflate(r || 3))).forEach(e => {
			let id = itemId(e.getItem())
			out[id] = (out[id] || 0) + e.getItem().getCount()
			e.discard()
		})
		return out
	}
	function held(p) {
		let out = {}, inv = p.getInventory()
		for (let i = 0; i < inv.getContainerSize(); i++) {
			let s = inv.getItem(i)
			if (!s.isEmpty()) out[itemId(s)] = (out[itemId(s)] || 0) + s.getCount()
		}
		return out
	}
	function plus(a, b) {
		let out = {}
		Object.keys(a).forEach(k => { out[k] = a[k] })
		Object.keys(b).forEach(k => { out[k] = (out[k] || 0) + b[k] })
		return out
	}
	function show(m) { return Object.keys(m).sort().map(k => k + '*' + m[k]).join(',') || '-' }

	const FAKES = {}
	function fake(level, name) {
		if (!FAKES[name]) FAKES[name] = $FrFake.get(level, new $FrProfile($FrUuid.randomUUID(), name))
		let p = FAKES[name]
		p.getInventory().clearContent()
		p.setShiftKeyDown(false)
		return p
	}
	const YAW = { south: 0, west: 90, north: 180, east: 270 }
	/** The player stands two blocks behind `at` and looks in this direction. */
	function stand(p, at, look, pitch) {
		let s = STEP[look || 'north']
		p.setPositionAndRotation(at.getX() + 0.5 - 2 * s[0], at.getY(), at.getZ() + 0.5 - 2 * s[2], YAW[look || 'north'], pitch || 30)
	}
	function hold(p, stack) { p.setItemInHand($FrHand.MAIN_HAND, stack == null ? Item.empty : stack) }
	function hitAt(at, f) { return new $FrHit(new $FrVec(at.getX() + f.x, at.getY() + f.y, at.getZ() + f.z), $FrDir.byName(f.d), at, false) }
	function click(p, level, at, f) { return String(p.gameMode.useItemOn(p, level, p.getMainHandItem(), $FrHand.MAIN_HAND, hitAt(at, f))) }
	/** Breaks a block by hand; a pickaxe, since some of them need one to drop. */
	function dig(p, at) {
		hold(p, Item.of('minecraft:netherite_pickaxe'))
		p.gameMode.destroyBlock(at)
		hold(p, null)
	}

	/** Spots on the faces of a block's shape, the middle of each box face first, then a grid of n x n. */
	function spots(level, at, n) {
		let boxes = arr(level.getBlockState(at).getShape(level, at).toAabbs()), out = [], mids = []
		boxes.forEach(b => DIRS.forEach(d => {
			let list = []
			for (let i = 1; i <= n; i++) for (let j = 1; j <= n; j++) list.push([i / (n + 1), j / (n + 1)])
			list.sort((a, c) => (Math.abs(a[0] - 0.5) + Math.abs(a[1] - 0.5)) - (Math.abs(c[0] - 0.5) + Math.abs(c[1] - 0.5)))
			list.forEach((uv, k) => {
				let side = d == 'east' || d == 'west'
				let f = { d: d, x: b.minX + uv[0] * (b.maxX - b.minX), y: b.minY + uv[1] * (b.maxY - b.minY), z: b.minZ + (side ? uv[0] : uv[1]) * (b.maxZ - b.minZ) }
				if (d == 'up') f.y = b.maxY
				if (d == 'down') f.y = b.minY
				if (d == 'north') f.z = b.minZ
				if (d == 'south') f.z = b.maxZ
				if (d == 'west') f.x = b.minX
				if (d == 'east') f.x = b.maxX
				;(k == 0 ? mids : out).push(f)
			})
		}))
		return mids.concat(out)
	}

	// steps run one after another, a number waits that many ticks
	function step(fn) { queue.push(fn) }
	function wait(n) { queue.push(n) }
	function begin(scene) { step(() => { bad = 0; total = 0; say('start=' + scene) }) }
	function end(scene) { step(() => { say('sum=' + scene + ' n=' + total + ' bad=' + bad); say('end=' + scene) }) }
	function fail(err) {
		say('error ' + err + (err.lineNumber ? ' line=' + err.lineNumber : ''))
		queue = []
		watchers = []
		waiting = 0
		say('end=error')
	}

	ServerEvents.tick(event => {
		tick++
		try {
			watchers.forEach(w => w())
			if (waiting > 0) { waiting--; return }
			let t0 = Date.now()
			while (queue.length > 0 && Date.now() - t0 < 40) {
				let s = queue.shift()
				if (typeof s == 'number') { waiting = s - 1; return }
				s()
			}
		} catch (err) {
			fail(err)
		}
	})

	// ---------------------------------------------------------------- old blocks

	const LOOSE = ['solid', 'glowing']
	const TWICE = /framed_double_(slab|panel)$/

	function camo(n) { return n == null ? '{type:"framedblocks:empty"}' : '{type:"framedblocks:block",state:{Name:"' + n[0] + '"' + n[1] + '}}' }
	/** The data of one copycat block with this inner block. */
	function copycat(n, extra) {
		return n == null ? '{Material:{Name:"create:copycat_base"},EnableCT:1b' + (extra || '') + '}'
			: '{Material:{Name:"' + n[0] + '"' + n[1] + '},Item:{id:"' + n[0] + '",Count:1b},EnableCT:1b' + (extra || '') + '}'
	}
	function oldData(id, a, b, extra) {
		if (id.indexOf('copycats:') == 0) return copycat(a)
		return '{camo:' + camo(a) + (id.indexOf('_double_') > 0 ? ',camo_two:' + camo(b) : '') + (extra ? ',' + extra + ':1b' : '') + ',updated:2b}'
	}

	/** Every old block in every state that matters, in a fixed order, so a later boot finds the same places again. */
	function oldCases(X, Z) {
		let out = [], c = converts(), n = 0
		Object.keys(c).forEach(id => {
			if (!hasBlock(id) || !hasBlock(c[id])) return
			let k = 0
			statesOf(id).forEach(e => {
				let p = e.p
				if (LOOSE.some(l => p[l] == 'true')) return
				if (p.waterlogged == 'true' && k++ % 5 != 0) return
				let door = id == 'framedblocks:framed_door' || id == 'copycats:copycat_iron_door'
				if (door && p.half != 'lower') return
				let extra = id.indexOf('framedblocks:') != 0 ? null : n % 7 == 1 ? 'reinforced' : n % 7 == 3 ? 'glowing' : null
				let pressed = p.powered == 'true' || p.power != null && p.power != '0'
				let stays = id == 'framedblocks:framed_vertical_stairs' && p.type != 'vertical' || id == 'framedblocks:framed_slope' && p.yslope == 'true'
					|| /button|plate/.test(id) && pressed
				let to = id == 'framedblocks:framed_slope' && p.type == 'horizontal' ? 'copycats:copycat_vertical_slope' : c[id]
				out.push({ id: id, to: to, s: e.s, p: p, a: INNER[n % 5], b: INNER[(n + 1) % 5], extra: extra, door: door, stays: stays, n: n,
					at: pos(X + 2 * (n % 60), Y, Z + 2 * Math.floor(n / 60)), two: id.indexOf('_double_') > 0 })
				n++
			})
		})
		return out
	}
	function upper(c) {
		let want = {}
		Object.keys(c.p).forEach(k => { want[k] = c.p[k] })
		want.half = 'upper'
		return stateOf(c.id, want)
	}
	function wanted(c) {
		let out = []
		if (c.a != null) out.push(c.a[0])
		if ((c.two || c.door) && c.b != null) out.push(c.b[0])
		return out.sort()
	}
	/** Blocks with something special inside. `to` = must become it, null = must stay, '?' = either, the inner block kept. */
	function oddCases(X, Z) {
		let B = 'framedblocks:framed_', C = 'copycats:copycat_', item = '"minecraft:oak_planks"'
		return [
			['fluid', B + 'cube', {}, '{camo:{type:"framedblocks:fluid",fluid:{Name:"minecraft:water"}}}', null],
			['old_key', B + 'cube', {}, '{camo_state:{Name:' + item + '}}', C + 'block'],
			['all_values', B + 'cube', {}, '{camo:' + camo(INNER[2]) + ',reinforced:1b,glowing:1b,intangible:1b,updated:2b}', C + 'block'],
			['glass', B + 'cube', {}, '{camo:' + camo(['minecraft:glass', '']) + ',updated:2b}', '?'],
			['grass', B + 'slab', { top: 'true' }, '{camo:' + camo(['minecraft:grass_block', ',Properties:{snowy:"false"}']) + ',updated:2b}', C + 'slab'],
			['ice', B + 'stairs', {}, '{camo:' + camo(['minecraft:ice', '']) + ',updated:2b}', '?'],
			['glazed', B + 'cube', {}, '{camo:' + camo(['minecraft:red_glazed_terracotta', ',Properties:{facing:"east"}']) + ',updated:2b}', C + 'block'],
			['item_with_name', C + 'iron_trapdoor', {}, '{Material:{Name:' + item + '},Item:{id:' + item + ',Count:1b,tag:{display:{Name:\'{"text":"frt"}\'}}},EnableCT:1b}', null],
			['no_ct', C + 'iron_trapdoor', {}, '{Material:{Name:' + item + '},Item:{id:' + item + ',Count:1b},EnableCT:0b}', null]
		].map((o, i) => ({ name: o[0], id: o[1], want: o[2], nbt: o[3], to: o[4], at: pos(X + 3 * i, Y, Z) }))
	}

	const LOTS = { plain: 16, filled: 3 }
	const FILLED = '{camo:{type:"framedblocks:block",state:{Name:"minecraft:oak_planks"}}}'

	function chests(X, Z) {
		let ids = Object.keys(converts()).filter(hasItem), out = []
		for (let i = 0; i < ids.length; i += 9) out.push({ at: pos(X + 3 * (i / 9), Y, Z), ids: ids.slice(i, i + 9) })
		return out
	}
	function count(level, at) {
		let out = {}, be = level.getBlockEntity(at), filled = {}
		if (be == null) return null
		for (let i = 0; i < 27; i++) {
			let s = be.getItem(i)
			if (s.isEmpty()) continue
			let id = itemId(s), t = String(s.save(new $FrTag())), has = t.indexOf('BlockEntityTag') >= 0, m = has ? filled : out
			m[id] = (m[id] || 0) + s.getCount()
			if (has && inner(t).indexOf('minecraft:oak_planks') < 0) m['lost_inner_of_' + id] = 1
		}
		return { plain: out, filled: filled }
	}

	/** Double slabs outside of chests: [name, entity, slots to fill, count per slot, has to stay old]. A double slab becomes two slabs. */
	const DOUBLE = 'framedblocks:framed_double_slab'
	const LOOSE_STACKS = [
		['dropped_64', 'minecraft:item', 1, 64, true], ['dropped_20', 'minecraft:item', 1, 20, false],
		['cart_full', 'minecraft:chest_minecart', 27, 64, true], ['cart_with_room', 'minecraft:chest_minecart', 5, 64, false]
	]
	function looseBuild(server, X, Z) {
		LOOSE_STACKS.forEach((l, i) => {
			let one = '{id:"' + DOUBLE + '",Count:' + l[3] + 'b', where = (X + 6 * i) + '.5 ' + Y + ' ' + Z + '.5', items = []
			for (let k = 0; k < l[2]; k++) items.push(one + ',Slot:' + k + 'b}')
			run(server, 'summon ' + l[1] + ' ' + where + (l[1] == 'minecraft:item' ? ' {Item:' + one + '},Age:-32768s,PickupDelay:32767s,Tags:["frt_' + l[0] + '"]}'
				: ' {Items:[' + items.join(',') + '],Tags:["frt_' + l[0] + '"]}'))
		})
	}
	function looseCheck(level, scene, built) {
		LOOSE_STACKS.forEach(l => {
			let found = 0, got = {}
			arr(level.getAllEntities()).forEach(e => {
				let t = String(e.saveWithoutId(new $FrTag()))
				if (t.indexOf('"frt_' + l[0] + '"') < 0) return
				found++
				got = plus(got, saved(t))
			})
			let old = got[DOUBLE] || 0, now = got['copycats:copycat_slab'] || 0, want = l[2] * l[3], stay = built || l[4]
			verdict(scene, l[0], found == 1 && old * 2 + now == want * 2 && (stay ? now == 0 : old == 0), 'entities=' + found + ' old=' + old + ' new=' + now + ' slabs=' + (old * 2 + now) + ' want=' + want * 2)
		})
	}

	/** The template, schematic and contraption sample: six old blocks, seven inner blocks. */
	function sample(level, X, y, Z) {
		let B = 'framedblocks:framed_'
		set(level, pos(X, y, Z), stateOf(B + 'cube', {}), oldData(B + 'cube', INNER[1]))
		set(level, pos(X + 1, y, Z), stateOf(B + 'double_slab', {}), oldData(B + 'double_slab', INNER[1], INNER[2]))
		set(level, pos(X + 2, y, Z), stateOf(B + 'stairs', { facing: 'east' }), oldData(B + 'stairs', INNER[2]))
		set(level, pos(X, y, Z + 1), stateOf(B + 'panel', { facing: 'south' }), oldData(B + 'panel', INNER[3]))
		set(level, pos(X + 1, y, Z + 1), stateOf(B + 'slope', { type: 'bottom' }), oldData(B + 'slope', INNER[4]))
		set(level, pos(X + 2, y, Z + 1), stateOf('copycats:copycat_iron_trapdoor', {}), oldData('copycats:copycat_iron_trapdoor', INNER[1]))
	}
	const SAMPLE_NEW = ['copycats:copycat_block', 'copycats:copycat_slab', 'copycats:copycat_stairs', 'copycats:copycat_slab', 'copycats:copycat_slope', 'framedblocks:framed_iron_trapdoor']
	const SAMPLE_INNER = [STONE, STONE, 'minecraft:oak_planks', 'minecraft:oak_planks', 'minecraft:spruce_log', 'minecraft:white_concrete', STONE].sort().join()

	function readSample(level, name, X, y, Z, r) {
		let ids = [], names = [], old = 0, c = converts()
		for (let x = X - r; x <= X + 2 + r; x++) for (let yy = y; yy <= y + 1; yy++) for (let z = Z - r; z <= Z + 1 + r; z++) {
			let id = at_(level, pos(x, yy, z)).id
			if (c[id]) old++
			if (SAMPLE_NEW.indexOf(id) < 0) continue
			ids.push(id)
			names = names.concat(inner(data(level, pos(x, yy, z))))
		}
		verdict('old', name, old == 0 && ids.slice().sort().join() == SAMPLE_NEW.slice().sort().join() && names.sort().join() == SAMPLE_INNER,
			'old_left=' + old + ' blocks=' + ids.length + ' inner=' + names.join())
	}
	function contraptions(level) {
		return arr(level.getAllEntities()).filter(e => String(e.getEncodeId()).indexOf('_contraption') > 0).map(e => String(e.saveWithoutId(new $FrTag())))
	}
	const SAMPLE_NAMES = SAMPLE_INNER.split(',')
	function sampleNames(text) { return inner(text).filter(x => SAMPLE_NAMES.indexOf(x) >= 0).join() }

	function oldBuild(server, level, X, Z) {
		begin('oldbuild')
		let blocks = 0, names = 0
		if (oldCases(X, Z).length > 2640) throw 'the grid of old states runs into the odd cases'
		oldCases(X, Z).forEach(c => step(() => {
			set(level, c.at, c.s, oldData(c.id, c.a, c.b, c.extra))
			if (c.door) set(level, c.at.above(), upper(c), oldData(c.id, c.b, null, null))
			let got = inner(data(level, c.at)).concat(c.door ? inner(data(level, c.at.above())) : []).sort().join(), id = at_(level, c.at).id
			blocks++
			names += wanted(c).length
			total++
			if (id != c.id || got != wanted(c).join()) verdict('oldbuild', c.id + '#' + c.n, false, 'is=' + id + ' inner=' + got + ' want=' + wanted(c).join())
		}))
		oddCases(X, Z + 90).forEach(o => step(() => {
			set(level, o.at, stateOf(o.id, o.want), o.nbt)
			say('oldbuild odd=' + o.name + ' data=' + data(level, o.at).replace(/\s+/g, ''))
		}))
		step(() => {
			chests(X, Z + 95).forEach(c => {
				let items = []
				c.ids.forEach(id => {
					items.push('{Slot:' + items.length + 'b,id:"' + id + '",Count:' + LOTS.plain + 'b}')
					items.push('{Slot:' + items.length + 'b,id:"' + id + '",Count:' + LOTS.filled + 'b,tag:{BlockEntityTag:' + (id.indexOf('copycats:') == 0 ? copycat(INNER[2]) : FILLED) + '}}')
				})
				run(server, 'setblock ' + c.at.getX() + ' ' + Y + ' ' + c.at.getZ() + ' minecraft:chest{Items:[' + items.join(',') + ']}')
				verdict('oldbuild', 'chest_' + c.ids[0], Object.keys(count(level, c.at).plain).length == c.ids.length, show(count(level, c.at).plain))
			})
			looseBuild(server, X + 40, Z + 95)
		})
		step(() => {
			sample(level, X, Y, Z + 100)
			let man = server.getStructureManager(), name = new $FrId('frt:old'), t = man.getOrCreate(name)
			t.fillFromWorld(level, pos(X, Y, Z + 100), new $FrVec3i(3, 1, 2), false, $FrBlocks.STRUCTURE_VOID)
			verdict('oldbuild', 'template', man.save(name), '')
			// contraption: motor, bearing, the sample glued together on top
			sample(level, X + 20, Y + 2, Z + 100)
			level.addFreshEntity(new $FrGlue(level, new $FrBox(X + 20, Y + 2, Z + 100, X + 23, Y + 3, Z + 102)))   // /summon would reset its box
			run(server, 'setblock ' + (X + 21) + ' ' + (Y + 1) + ' ' + (Z + 100) + ' create:mechanical_bearing[facing=up]')
			run(server, 'setblock ' + (X + 21) + ' ' + Y + ' ' + (Z + 100) + ' create:creative_motor[facing=up]')
		})
		wait(60)
		step(() => {
			let c = contraptions(level)
			verdict('oldbuild', 'contraption', c.length == 1 && sampleNames(c[0]) == SAMPLE_INNER, 'entities=' + c.length + ' inner=' + (c.length ? sampleNames(c[0]) : '-'))
			looseCheck(level, 'oldbuild', true)
			say('oldcount blocks=' + blocks + ' inner=' + names)
		})
		end('oldbuild')
	}

	const SAMPLED = {}
	/** Share of a 6 x 6 x 6 grid that is in one shape and not in the other. */
	function shapeOff(level, at, from, to) {
		let key = String(from) + String(to)
		if (key in SAMPLED) return SAMPLED[key]
		let boxes = s => arr(s.getShape(level, at).toAabbs()).map(b => [b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ])
		let A = boxes(from), B = boxes(to), off = 0, any = 0
		let has = (l, x, y, z) => l.some(b => x > b[0] && y > b[1] && z > b[2] && x < b[3] && y < b[4] && z < b[5])
		for (let i = 0; i < 6; i++) for (let j = 0; j < 6; j++) for (let k = 0; k < 6; k++) {
			let x = (i + 0.51) / 6, y = (j + 0.51) / 6, z = (k + 0.51) / 6, a = has(A, x, y, z), b = has(B, x, y, z)
			if (a || b) any++
			if (a != b) off++
		}
		SAMPLED[key] = any == 0 ? 0 : off / any
		return SAMPLED[key]
	}

	function oldCheck(server, level, X, Z, T) {
		begin('old')
		let c0 = { blocks: 0, inner: 0, wantInner: 0, stayed: 0, lost: 0 }, worst = {}
		oldCases(X, Z).forEach(c => step(() => {
			let now = at_(level, c.at), t = data(level, c.at), t2 = c.door ? data(level, c.at.above()) : '', want = wanted(c)
			let got = inner(t).concat(inner(t2)).sort(), back = given(t).concat(given(t2)).sort()
			c0.blocks++
			c0.inner += got.length
			c0.wantInner += want.length
			let to = c.stays ? c.id : c.to, why = []
			if (now.id == c.id) c0.stayed++
			if (now.id != to) why.push('is=' + now.id + ' want=' + to)
			if (got.join() != want.join()) { why.push('inner=' + got.join('+') + ' want=' + want.join('+')); c0.lost++ }
			if (!c.stays && /^(copycats|create):/.test(to) && back.join() != want.join()) why.push('gives=' + back.join('+'))
			if (c.extra && !on(t, c.extra)) why.push('lost ' + c.extra)
			if (!c.stays && c.p.locked == 'true' && !on(t, 'locked') && now.p.locked != 'true') why.push('lost lock')
			if (!c.stays && 'waterlogged' in now.p && 'waterlogged' in c.p && now.p.waterlogged != c.p.waterlogged) why.push('water')
			if (c.door && at_(level, c.at.above()).id != to) why.push('upper=' + at_(level, c.at.above()).id)
			if (why.length == 0 && !c.stays) {
				let off = shapeOff(level, c.at, c.s, level.getBlockState(c.at))
				if (!(worst[c.id] && worst[c.id][0] >= off)) worst[c.id] = [off, c.n, String(c.s)]
			}
			if (why.length) verdict('old', c.id + '#' + c.n, false, why.join(' ') + ' from=' + String(c.s))
			else total++
		}))
		step(() => {
			say('oldcount blocks=' + c0.blocks + ' inner=' + c0.inner + ' want=' + c0.wantInner + ' stayed=' + c0.stayed + ' lost=' + c0.lost)
			// slopes may differ by a little (steps), the rest must match
			Object.keys(worst).forEach(id => say('oldshape case=' + id + ' ok=' + (worst[id][0] <= (/slope/.test(id) ? 0.3 : 0.12)) + ' off=' + worst[id][0].toFixed(2) + ' at=' + worst[id][1] + ' ' + worst[id][2]))
		})
		oddCases(X, Z + 90).forEach(o => step(() => {
			let id = at_(level, o.at).id, t = data(level, o.at), want = o.to == null ? o.id : o.to, names = inner(o.nbt).join(), got = inner(t).join()
			let ok = (want == '?' || id == want) && names == got
			if (o.name == 'all_values') ok = ok && ['reinforced', 'glowing', 'intangible'].every(k => on(t, k))
			if (o.name == 'item_with_name') ok = ok && t.indexOf('frt') > 0
			verdict('old', 'odd_' + o.name, ok, 'is=' + id + ' want=' + want + ' inner=' + got)
		}))
		step(() => {
			let c = converts()
			chests(X, Z + 95).forEach(ch => {
				let got = count(level, ch.at)
				if (got == null) { verdict('old', 'chest', false, 'gone'); return }
				// a new id can come from several old ones: compare sums, a double counts twice
				let sum = 0, want = 0, old = [], lost = [], n = 0
				ch.ids.forEach(id => { want += LOTS.plain * (TWICE.test(id) ? 2 : 1) })
				Object.keys(got.plain).forEach(id => { sum += got.plain[id] * (TWICE.test(id) ? 2 : 1); if (c[id]) old.push(id) })
				Object.keys(got.filled).forEach(id => { if (id.indexOf('lost_') == 0) lost.push(id); else n += got.filled[id] })
				verdict('old', 'chest_' + ch.ids[0], sum == want && old.length == 0 && lost.length == 0 && n >= LOTS.filled * ch.ids.length,
					'plain=' + sum + ' want=' + want + ' old_plain=' + old.join('+') + ' filled=' + show(got.filled))
			})
			looseCheck(level, 'old', false)
			readSample(level, 'placed_sample', X, Y, Z + 100, 0)
			if (T != 'first') return
			run(server, 'place template frt:old ' + (X + 10) + ' ' + Y + ' ' + (Z + 100))
			readSample(level, 'template', X + 10, Y, Z + 100, 0)
			let a = contraptions(level), left = a.length == 0 ? '?' : Object.keys(c).filter(i => a[0].indexOf('"' + i + '"') >= 0).join('+')
			verdict('old', 'contraption', a.length == 1 && left == '' && sampleNames(a[0]) == SAMPLE_INNER, 'entities=' + a.length + ' old=' + left + ' inner=' + (a.length ? sampleNames(a[0]) : '-'))
			// without its motor the bearing keeps the contraption; a broken bearing puts it down
			run(server, 'setblock ' + (X + 21) + ' ' + Y + ' ' + (Z + 100) + ' minecraft:stone')
			level.destroyBlock(pos(X + 21, Y + 1, Z + 100), false)
		})
		wait(60)
		step(() => { if (T == 'first') readSample(level, 'contraption_down', X + 20, Y + 2, Z + 100, 1) })
		end('old')
	}

	// ---------------------------------------------------------------- one block's life

	const FLOOR = { d: 'up', x: 0.5, y: 1, z: 0.5 }

	/** Items that put down several boards at once: [boards]. They have no block of their own. */
	const BOARDS = { 'copycats:copycat_box': 6, 'copycats:copycat_catwalk': 3 }
	const BOARD = 'copycats:copycat_board'

	function shown() {
		let block = r => String(r.id()) in BOARDS ? BOARD : String(r.block())
		return arr($FrTable.get().rows()).filter(r => r.shown() && r.block() != null && hasItem(String(r.id())) && hasBlock(block(r)))
			.map(r => ({ id: String(r.id()), block: block(r), all: [block(r)].concat(arr(r.also()).map(String), arr(r.siblings()).map(String)), kind: String(r.kind()), line: r.line() }))
	}
	/** Puts an item down as a player: on the floor, else at the wall behind. */
	function put(p, level, at, id, n) {
		hold(p, Item.of(id, n))
		stand(p, at, 'north')
		click(p, level, at.below(), FLOOR)
		if (at_(level, at).id != 'minecraft:air') return true
		click(p, level, at.north(), { d: 'south', x: 0.5, y: 0.5, z: 1 })
		return at_(level, at).id != 'minecraft:air'
	}
	const around = (at, fn) => { for (let x = -1; x <= 1; x++) for (let y = 0; y <= 3; y++) for (let z = -1; z <= 1; z++) fn(pos(at.getX() + x, at.getY() + y, at.getZ() + z), z == -1 && y < 2) }
	/** Air with a stone wall behind. */
	function room(level, at) { around(at, (q, wall) => level.setBlock(q, (wall ? $FrBlocks.STONE : $FrBlocks.AIR).defaultBlockState(), 18)) }
	/** All parts of the block at `at`: doors are up to three high. */
	function parts(level, at, ids) { return [0, 1, 2].map(i => at.above(i)).filter(q => ids.indexOf(at_(level, q).id) >= 0) }
	function fill(p, level, at, ids, n, most) {
		hold(p, Item.of(STONE, n))
		parts(level, at, ids).forEach(q => {
			let tries = 0
			spots(level, q, 1).forEach(f => {
				if (inner(data(level, q)).length >= most || tries++ > 60 || p.getMainHandItem().isEmpty()) return
				click(p, level, q, f)
				// a click that does not go into the block can place one beside it: back into the hand
				around(at, (s, wall) => {
					if (at_(level, s).id != STONE) return
					level.setBlock(s, (wall ? $FrBlocks.STONE : $FrBlocks.AIR).defaultBlockState(), 18)
					if (p.getMainHandItem().isEmpty()) hold(p, Item.of(STONE, 1))
					else p.getMainHandItem().grow(1)
				})
			})
		})
		let used = n - p.getMainHandItem().getCount()
		hold(p, null)
		return used
	}

	function life(server, level, X, Z, from, to) {
		begin('life')
		shown().slice(from, to).forEach((r, i) => step(() => {
			let at = pos(X + 5 * (i % 20), Y, Z + 6 * Math.floor(i / 20)), p = fake(level, 'FrtLife'), why = [], notes = [], ids = r.all
			let most = r.kind == 'double' || /slab|board|byte|half_layer/.test(r.id) ? 2 : 1   // a cogwheel's second part takes the same block for free
			room(level, at)
			drops(level, at, 4)
			if (!put(p, level, at, r.id, 2) || ids.indexOf(at_(level, at).id) < 0) {
				verdict('life', r.id, false, 'not placed, is=' + at_(level, at).id)
				room(level, at)
				return
			}
			if (p.getMainHandItem().getCount() != 1) why.push('placing took ' + (2 - p.getMainHandItem().getCount()))
			if (/pipe/.test(r.id)) level.getBlockEntity(at).tick()   // Create sets a pipe up in its first tick; no player clicks before it
			hold(p, null)
			if (r.id in BOARDS) {
				let st = at_(level, at).p, n = DIRS.filter(d => st[d] == 'true').length
				if (n != BOARDS[r.id]) why.push('boards=' + n + ' want=' + BOARDS[r.id])
			}
			let texts = () => parts(level, at, ids).map(q => data(level, q)), names = () => { let l = []; texts().forEach(t => { l = l.concat(inner(t)) }); return l }
			let count0 = parts(level, at, ids).length, used = fill(p, level, at, ids, 16, most), n = names().length, strong = 0
			if (n == 0) notes.push('takes_no_inner')
			if (n != used) why.push('inner=' + n + ' but used=' + used)
			let tool = (id, k) => {
				hold(p, Item.of(id, k))
				click(p, level, at, spots(level, at, 1)[0])
				let left = p.getMainHandItem().getCount()
				hold(p, null)
				return k - left
			}
			let alive = what => {
				if (parts(level, at, ids).length != count0) why.push(what + ' left ' + parts(level, at, ids).length + ' of ' + count0 + ' parts')
				else if (names().length != n) why.push(what + ' inner ' + names().length + ' of ' + n)
			}
			if (texts()[0] != '') {
				strong = tool(STRONG, 2)
				if (strong != 1 || !texts().some(t => on(t, 'reinforced'))) why.push('reinforcement used=' + strong)
				alive('reinforcement')
				let g = tool('minecraft:glowstone_dust', 2)
				if (g != 1 || !texts().some(t => on(t, 'glowing'))) notes.push('no_glow')
				else if (/torch/.test(r.id)) notes.push('own_light=' + level.getBlockState(at).getLightEmission(level, at))   // a torch keeps its own
				else if (level.getBlockState(at).getLightEmission(level, at) != 15) why.push('light=' + level.getBlockState(at).getLightEmission(level, at))
				alive('glow')
				let old = String(level.getBlockState(at))
				tool('create:wrench', 1)
				notes.push(String(level.getBlockState(at)) == old ? 'wrench_same' : 'wrench_turns')
				alive('wrench')
				tool('immersiveengineering:screwdriver', 1)
				alive('screwdriver')
			}
			// hammer: every inner block comes back
			if (n > 0) {
				parts(level, at, ids).forEach(q => spots(level, q, 1).forEach(f => {
					if (inner(data(level, q)).length == 0) return
					hold(p, Item.of('immersiveengineering:hammer'))
					click(p, level, q, f)
					hold(p, null)
				}))
				let back = plus(held(p), drops(level, at, 4))[STONE] || 0
				p.getInventory().clearContent()
				if (names().length != 0 || back != n) why.push('hammer gave ' + back + ' of ' + n + ', left ' + names().length)
				if (parts(level, at, ids).length != count0) why.push('hammer broke it')
				fill(p, level, at, ids, 16, most)
				n = names().length
			}
			p.getInventory().clearContent()
			drops(level, at, 4)
			dig(p, at)
			let d = plus(drops(level, at, 4), held(p)), own = r.id == 'creativeframes:horizontal_layer' ? 'copycats:copycat_layer' : r.id in BOARDS ? BOARD : r.id, times = BOARDS[r.id] || 1
			if (parts(level, at, ids).length != 0) why.push('still there')
			if (d[own] != times) why.push('dropped ' + (d[own] || 0) + ' of ' + times + ' ' + own)
			if ((d[STONE] || 0) != n) why.push('dropped ' + (d[STONE] || 0) + ' of ' + n + ' inner')
			if ((d[STRONG] || 0) != strong) why.push('dropped ' + (d[STRONG] || 0) + ' of ' + strong + ' reinforcement')
			verdict('life', r.id, why.length == 0, (why.length ? 'why="' + why.join('; ') + '" ' : '') + 'parts=' + count0 + ' inner=' + n + ' drops=' + show(d) + ' notes=' + notes.join('+'))
			room(level, at)
			drops(level, at, 4)
		}))
		end('life')
	}

	/** Copycats+ gives one part back per sneak-click with the wrench: the reinforcement comes with the last one only. */
	function pieces(level, X, Z) {
		begin('parts')
		let EXTRA = ',ForgeData:{creativeframes:{reinforced:1b}}', slot = '{material:{Name:"' + STONE + '"},consumedItem:{id:"' + STONE + '",Count:1b},enableCT:1b}'
		let multi = names => '{material_data:{' + names.map(k => k + ':' + slot).join(',') + '}' + EXTRA + '}'
		;[['copycats:copycat_layer', { layers: '8', facing: 'up' }, copycat(INNER[1], EXTRA), 8, 1],
			['copycats:copycat_slab', { axis: 'y', type: 'double' }, multi(['bottom', 'top']), 2, 2],
			['copycats:copycat_board', { up: 'true', down: 'true', north: 'true', south: 'true', east: 'true', west: 'true' }, multi(DIRS), 6, 6]
		].forEach((c, i) => step(() => {
			let at = pos(X + 6 * i, Y + 2, Z), p = fake(level, 'FrtPart'), log = [], got = {}, early = 0, guard = 0
			clear(level, at, 1)
			set(level, at, stateOf(c[0], c[1]), c[2])
			let ready = at_(level, at).id == c[0] && on(data(level, at), 'reinforced') && inner(data(level, at)).length == c[4]
			while (at_(level, at).id == c[0] && guard++ < 12) {
				let old = String(level.getBlockState(at))
				spots(level, at, 1).forEach(f => {
					if (String(level.getBlockState(at)) != old) return
					hold(p, Item.of('create:wrench'))
					stand(p, at, 'north')
					p.setShiftKeyDown(true)
					click(p, level, at, f)
					p.setShiftKeyDown(false)
					hold(p, null)
				})
				let now = plus(held(p), drops(level, at, 4))
				p.getInventory().clearContent()
				got = plus(got, now)
				log.push((now[c[0]] || 0) + '/' + (now[STRONG] || 0))
				if (at_(level, at).id == c[0]) {
					early += now[STRONG] || 0
					if (!on(data(level, at), 'reinforced')) log.push('reinforcement_gone')
				}
				if (String(level.getBlockState(at)) == old) break
			}
			verdict('parts', c[0], ready && early == 0 && got[STRONG] == 1 && got[c[0]] == c[3] && got[STONE] == c[4] && log.indexOf('reinforcement_gone') < 0 && at_(level, at).id == 'minecraft:air',
				'ready=' + ready + ' clicks=' + log.join(' ') + ' early=' + early + ' all=' + show(got))
		}))
		end('parts')
	}

	// ---------------------------------------------------------------- doors, gates, buttons

	const METALS = ['exposed_iron', 'weathered_iron', 'rusted_iron', 'gold', 'silver', 'lead', 'tooth', 'netherite']

	function doors(server, level, X, Z) {
		begin('doors')
		let units = [], F = 'creativeframes:'
		METALS.forEach(m => { units.push({ id: F + m + '_door', m: m }); units.push({ id: F + m + '_trapdoor', m: m }) })
		units.push({ id: F + 'short_framed_door', m: 'wood' }, { id: F + 'short_framed_iron_door', m: 'iron' }, { id: F + 'iron_fence_gate', m: 'iron' },
			{ id: 'framedblocks:framed_iron_door', m: 'iron' }, { id: 'copycats:copycat_door', m: 'wood' })
		units.forEach((u, i) => { u.at = pos(X + 5 * (i % 12), Y, Z + 6 * Math.floor(i / 12)); u.log = {}; u.why = [] })
		let open = u => at_(level, u.at).p.open == 'true'
		let use = u => { let p = fake(level, 'FrtDoor'); stand(p, u.at, 'north'); hold(p, null); return click(p, level, u.at, spots(level, u.at, 1)[0]) }
		let need = (u, what, want, got) => { u.log[what] = got; if (String(want) != String(got)) u.why.push(what + ' want=' + want + ' got=' + got) }
		let near = (u, what, want, got) => { u.log[what] = got; if (Math.abs(want - got) > 1) u.why.push(what + ' want=' + want + ' got=' + got) }
		let power = (u, yes) => run(server, 'setblock ' + u.at.getX() + ' ' + Y + ' ' + (u.at.getZ() + 1) + ' ' + (yes ? 'minecraft:redstone_block' : 'minecraft:air'))
		/** Ticks until it is shut, -1 when that does not happen in 40 ticks. */
		let time = (u, key) => { u.t = { key: key, from: tick }; u.log[key] = open(u) ? -1 : 0 }
		step(() => {
			watchers.push(() => units.forEach(u => { if (u.t && u.log[u.t.key] < 0 && tick - u.t.from <= 40 && !open(u)) u.log[u.t.key] = tick - u.t.from }))
			units.forEach(u => {
				let p = fake(level, 'FrtDoor')
				around(u.at, q => air(level, q))
				hold(p, Item.of(u.id, 1))
				stand(p, u.at, 'north')
				click(p, level, u.at.below(), FLOOR)
				need(u, 'placed', u.id, at_(level, u.at).id)
				need(u, 'open_when_placed', false, open(u))
			})
		})
		// by hand, no signal
		step(() => units.forEach(u => {
			use(u)
			need(u, 'by_hand', ['gold', 'tooth', 'netherite', 'wood'].indexOf(u.m) >= 0, open(u))
			if (u.m == 'tooth') time(u, 'shuts_itself')
			if (u.m == 'lead') { use(u); need(u, 'after_two_clicks', false, open(u)) }
		}))
		wait(30)
		step(() => units.forEach(u => {
			if (u.m == 'tooth') near(u, 'shuts_itself', 20, u.log.shuts_itself)
			if (u.m == 'lead') {   // the two old clicks are forgotten
				use(u)
				need(u, 'late_third_click', false, open(u))
				use(u)
				use(u)
				need(u, 'three_clicks', true, open(u))
				use(u)
				use(u)
				need(u, 'two_clicks_shut', true, open(u))
				use(u)
			} else if (open(u)) use(u)
			need(u, 'open_again', false, open(u))
		}))
		wait(25)
		// a signal
		step(() => units.forEach(u => power(u, true)))
		wait(10)
		step(() => units.forEach(u => {
			let was = open(u)
			need(u, 'open_by_signal', ['exposed_iron', 'weathered_iron', 'rusted_iron', 'tooth', 'wood', 'iron'].indexOf(u.m) >= 0, was)
			use(u)
			let moved = open(u) != was
			// a tooth door may be shut by hand under a signal: noted, not judged
			if (u.m == 'tooth') u.log.hand_under_signal = moved
			else need(u, 'hand_under_signal', ['silver', 'netherite', 'wood'].indexOf(u.m) >= 0, moved)
			if (moved) use(u)
			need(u, 'as_before', was, open(u))
			power(u, false)
			time(u, 'signal_end_shuts')
		}))
		wait(45)
		step(() => units.forEach(u => {
			let t = u.log.signal_end_shuts
			if (u.m == 'exposed_iron') near(u, 'signal_end_shuts', 10, t)
			if (u.m == 'weathered_iron') near(u, 'signal_end_shuts', 20, t)
			if (u.m == 'tooth' && (t < 0 || t > 21)) u.why.push('signal_end_shuts got=' + t)
			if (u.m == 'iron' || u.m == 'wood') near(u, 'signal_end_shuts', 0, t)
			if (u.m == 'rusted_iron') need(u, 'stays_open', true, open(u))
			power(u, true)
		}))
		wait(5)
		step(() => units.forEach(u => {
			if (u.m == 'rusted_iron') need(u, 'open_after_second_signal', false, open(u))
			power(u, false)
		}))
		// a signal that returns before the delay ends keeps a late one open
		wait(4)
		step(() => units.forEach(u => power(u, true)))
		wait(30)
		step(() => units.forEach(u => {
			if (/exposed|weathered/.test(u.m)) need(u, 'open_after_short_gap', true, open(u))
			power(u, false)
		}))
		wait(30)
		// the lock
		step(() => units.filter(u => u.m == 'netherite').forEach(u => {
			if (open(u)) use(u)
			let moves = (name, key, sneak) => {
				let p = fake(level, name), was = open(u)
				stand(p, u.at, 'north')
				hold(p, key == null ? null : Item.of('supplementaries:key', '{display:{Name:\'{"text":"' + key + '"}\'}}'))
				p.setShiftKeyDown(sneak == true)
				click(p, level, u.at, spots(level, u.at, 1)[0])
				p.setShiftKeyDown(false)
				return open(u) != was
			}
			let locked = () => data(level, u.at).indexOf('frtkey') > 0
			need(u, 'setting_the_key_moves', false, moves('FrtOwner', 'frtkey'))
			need(u, 'locked', true, locked())
			need(u, 'no_key_moves', false, moves('FrtThief', null))
			need(u, 'wrong_key_moves', false, moves('FrtThief', 'other'))
			need(u, 'right_key_opens', true, moves('FrtOwner', 'frtkey'))
			need(u, 'right_key_shuts', true, moves('FrtOwner', 'frtkey'))
			moves('FrtThief', 'other', true)
			need(u, 'locked_after_wrong_key', true, locked())
			moves('FrtOwner', 'frtkey', true)
			need(u, 'locked_after_clearing', false, locked())
			need(u, 'open_to_all_again', true, moves('FrtThief', null))
		}))
		step(() => {
			watchers = []
			units.forEach(u => verdict('doors', u.id, u.why.length == 0, (u.why.length ? 'why="' + u.why.join('; ') + '" ' : '') + Object.keys(u.log).map(k => k + '=' + u.log[k]).join(' ')))
		})
		// a pair of short doors, and one in water
		step(() => {
			let at = pos(X, Y, Z + 20), p = fake(level, 'FrtDoor'), id = F + 'short_framed_door', isOpen = q => at_(level, q).p.open == 'true'
			for (let x = -1; x <= 8; x++) clear(level, pos(X + x, Y, Z + 20), 1)
			;[at, at.east()].forEach(q => { hold(p, Item.of(id, 1)); stand(p, q, 'north'); click(p, level, q.below(), FLOOR) })
			let hinges = [at, at.east()].map(q => at_(level, q).p.hinge).join('/')
			hold(p, null)
			click(p, level, at, spots(level, at, 1)[0])
			verdict('doors', 'short_pair', isOpen(at) && isOpen(at.east()), 'hinges=' + hinges + ' open=' + isOpen(at) + '/' + isOpen(at.east()))
			let w = pos(X + 5, Y, Z + 20)
			level.setBlock(w, $FrBlocks.WATER.defaultBlockState(), 18)
			hold(p, Item.of(id, 1))
			stand(p, w, 'north')
			click(p, level, w.below(), FLOOR)
			verdict('doors', 'short_in_water', at_(level, w).p.waterlogged == 'true', String(level.getBlockState(w)))
		})
		// buttons: ticks they stay pressed
		let BUTTONS = { 'creativeframes:iron_button': 100, 'creativeframes:gold_button': 4, 'creativeframes:exposed_copper_button': 35, 'creativeframes:weathered_copper_button': 40,
			'creativeframes:oxidized_copper_button': 45, 'framedblocks:framed_stone_button': 20, 'copycats:copycat_wooden_button': 30 }
		let bs = Object.keys(BUTTONS).map((id, i) => ({ id: id, at: pos(X + 4 * i, Y, Z + 26), ticks: 0, on: false }))
		step(() => {
			bs.forEach(b => {
				let p = fake(level, 'FrtDoor')
				clear(level, b.at, 1)
				hold(p, Item.of(b.id, 1))
				stand(p, b.at, 'north')
				click(p, level, b.at.below(), FLOOR)
				hold(p, null)
				b.placed = at_(level, b.at).id
				click(p, level, b.at, spots(level, b.at, 1)[0])
				b.on = at_(level, b.at).p.powered == 'true'
				b.signal = level.hasNeighborSignal(b.at.below().south()) || level.hasNeighborSignal(b.at.below())
			})
			watchers.push(() => bs.forEach(b => { if (at_(level, b.at).p.powered == 'true') b.ticks++ }))
		})
		wait(110)
		step(() => {
			watchers = []
			bs.forEach(b => verdict('doors', b.id, b.placed == b.id && b.on && b.signal && Math.abs(b.ticks - BUTTONS[b.id]) <= 1, 'placed=' + b.placed + ' pressed=' + b.on + ' signal=' + b.signal + ' ticks=' + b.ticks + ' want=' + BUTTONS[b.id]))
		})
		end('doors')
	}

	// ---------------------------------------------------------------- second pieces and rows

	function filledData(id, n) { return /^framedblocks:|^dramaticdoors:|^creativeframes:(?!iron_fence_gate)/.test(id) ? '{camo:' + camo(n) + ',updated:2b}' : copycat(n) }
	function stack(level, X, Z) {
		begin('stack')
		let seen = {}, todo = []
		arr($FrDoubles.get().entries()).forEach(e => {
			let id = read(e.state()).id
			seen[id] = (seen[id] || 0) + 1
			if (seen[id] == 1 || seen[id] == 6) { todo.push([e, true, id]); todo.push([e, false, id]) }
		})
		todo.forEach((t, i) => step(() => {
			let at = pos(X + 5 * (i % 20), Y + 1, Z + 5 * Math.floor(i / 20)), first = t[1] ? t[0].firstNow() : t[0].secondNow(), second = t[1] ? t[0].secondNow() : t[0].firstNow()
			let id = String(first.id()), add = String(second.id()), p = fake(level, 'FrtStack'), hit = null, look = null, name = t[2] + (t[1] ? '_from_1st' : '_from_2nd') + '#' + i
			room(level, at)
			set(level, at, stateOf(id, strings(first.values())), /copycat_(slab|board|byte)/.test(id) ? null : filledData(id, INNER[2]))
			hold(p, Item.of(String($FrReg.ITEMS.getKey(blockOf(add).asItem())), 1))
			let had = inner(data(level, at)).length
			;['north', 'south', 'east', 'west'].forEach(l => {
				if (hit != null) return
				stand(p, at, l)
				spots(level, at, 3).forEach(f => {
					if (hit != null) return
					let target = $FrStacking.target(level, p, $FrHand.MAIN_HAND, p.getMainHandItem(), hitAt(at, f))
					if (target != null && read(target.state()).id == t[2]) { hit = f; look = l }
				})
			})
			if (hit == null) { verdict('stack', name, false, 'no click makes it: ' + id + ' + ' + add); room(level, at); return }
			stand(p, at, look)
			let res = click(p, level, at, hit), now = at_(level, at).id, got = inner(data(level, at)).length, left = p.getMainHandItem().getCount()
			p.getInventory().clearContent()
			drops(level, at, 4)
			dig(p, at)
			let d = plus(drops(level, at, 4), held(p))
			verdict('stack', name, now == t[2] && got == had && left == 0 && (d['minecraft:oak_planks'] || 0) == had,
				id + ' + ' + add + ' is=' + now + ' result=' + res + ' inner=' + got + ' of ' + had + ' left=' + left + ' drops=' + show(d))
			room(level, at)
		}))
		end('stack')
	}

	function rows(level, X, Z) {
		begin('rows')
		let OWN = ['solid', 'glowing', 'waterlogged', 'locked'], same = (a, b) => a.id == b.id && Object.keys(a.p).every(k => OWN.indexOf(k) >= 0 || a.p[k] == b.p[k])
		shown().filter(r => r.line || /copycat_(stairs|vertical_stairs|slope|vertical_slope|beam|step|slab|panel|vertical_step)$/.test(r.id)).forEach((r, i) => step(() => {
			let at = pos(X + 9 * (i % 12), Y + 4, Z + 9 * Math.floor(i / 12)), p = fake(level, 'FrtRow'), joins = /bars|lattice/.test(r.id), st = blockOf(r.block).defaultBlockState()
			for (let x = -3; x <= 3; x++) for (let y = -3; y <= 3; y++) for (let z = -3; z <= 3; z++) air(level, pos(at.getX() + x, at.getY() + y, at.getZ() + z))
			if (/bars/.test(r.id)) st = stateOf(r.block, { north: 'true', south: 'true' })
			if (/lattice/.test(r.id)) st = stateOf(r.block, { x_axis: 'true' })
			set(level, at, st, null)
			let base = at_(level, at), axes = r.line ? arr($FrLines.axes(level.getBlockState(at))).map(String) : null, made = null, tries = 0
			spots(level, at, 3).forEach(f => {
				if (made != null || tries > 150) return
				tries++
				hold(p, Item.of(r.id, 4))
				stand(p, at, 'north')
				if ($FrStacking.target(level, p, $FrHand.MAIN_HAND, p.getMainHandItem(), hitAt(at, f)) != null) return
				click(p, level, at, f)
				DIRS.forEach(d => {
					let q = pos(at.getX() + STEP[d][0], at.getY() + STEP[d][1], at.getZ() + STEP[d][2]), n = at_(level, q)
					if (n.id == 'minecraft:air') return
					let axis = /up|down/.test(d) ? 'y' : /east|west/.test(d) ? 'x' : 'z', onRow = axes == null || axes.indexOf(axis) >= 0
					if (made == null && onRow && (same(base, n) || joins && n.id == base.id)) made = { d: d, f: f, took: 4 - p.getMainHandItem().getCount() }
					else air(level, q)
				})
				if (made == null) { air(level, at); set(level, at, st, null) }
			})
			if (made == null) { verdict('rows', r.id, false, 'no click goes on with it, axes=' + (axes || '?') + ' from=' + String(st)); return }
			click(p, level, at, made.f)
			if (/copycat_(slab|panel)$/.test(r.id)) {   // these go on in a plane: the next click takes the next free side
				let n = DIRS.filter(d => at_(level, pos(at.getX() + STEP[d][0], at.getY() + STEP[d][1], at.getZ() + STEP[d][2])).id == base.id).length
				verdict('rows', r.id, made.took == 1 && n == 2 && p.getMainHandItem().getCount() == 2, 'plane, neighbors=' + n + ' tries=' + tries)
				return
			}
			let s = STEP[made.d], far = at_(level, pos(at.getX() + 2 * s[0], at.getY() + 2 * s[1], at.getZ() + 2 * s[2]))
			verdict('rows', r.id, made.took == 1 && far.id == base.id, 'axes=' + (axes || '-') + ' went=' + made.d + ' took=' + made.took + ' second=' + far.id + ' tries=' + tries)
		}))
		end('rows')
	}

	// ---------------------------------------------------------------- slopes, plants, fire, explosions

	const GRASS = ['minecraft:grass_block', ',Properties:{snowy:"false"}']

	function slopes(server, level, X, Z) {
		begin('slopes')
		let at = pos(X, Y, Z)
		;['copycats:copycat_slope', 'copycats:copycat_vertical_slope'].forEach(id => statesOf(id).filter(e => e.p.waterlogged != 'true').forEach(e => step(() => {
			level.setBlock(at, e.s, 18)
			let b = arr(e.s.getCollisionShape(level, at).toAabbs()), v = 0, hi = 0, lo = 1, N = 12
			b.forEach(q => { hi = Math.max(hi, q.maxY); lo = Math.min(lo, q.minY) })
			for (let i = 0; i < N; i++) for (let j = 0; j < N; j++) for (let k = 0; k < N; k++) {
				let x = (i + 0.51) / N, y = (j + 0.51) / N, z = (k + 0.51) / N
				if (b.some(q => x > q.minX && x < q.maxX && y > q.minY && y < q.maxY && z > q.minZ && z < q.maxZ)) v++
			}
			v /= N * N * N
			verdict('slopes', String(e.s).replace(/ /g, ''), hi > 0.99 && lo < 0.01 && v > 0.42 && v < 0.62, 'low=' + lo.toFixed(2) + ' high=' + hi.toFixed(2) + ' volume=' + v.toFixed(2))
		})))
		step(() => {
			air(level, at)
			for (let i = 0; i < 4; i++) {
				run(server, 'setblock ' + (X + 4 + 3 * i) + ' ' + Y + ' ' + Z + ' copycats:copycat_slope[facing=south,half=bottom]')
				run(server, 'summon minecraft:armor_stand ' + (X + 4 + 3 * i) + '.5 ' + (Y + 2) + ' ' + (Z + 0.05 + 0.3 * i).toFixed(2))
			}
		})
		wait(40)
		step(() => {
			let ys = []
			for (let i = 0; i < 4; i++) arr(level.getEntitiesOfClass($FrStand, new $FrBox(pos(X + 4 + 3 * i, Y, Z)).inflate(1.2))).forEach(e => { ys.push(e.getY() - Y); e.discard() })
			verdict('slopes', 'stands_on_it', ys.length == 4 && Math.max.apply(null, ys) > 0.85 && Math.max.apply(null, ys) <= 1.01, 'heights=' + ys.map(y => y.toFixed(2)).join('/'))
		})
		// plants on a filled block: [name, block, state, data, stands]
		let slot = '{material:{Name:"' + GRASS[0] + '"' + GRASS[1] + '},consumedItem:{id:"minecraft:grass_block",Count:1b},enableCT:1b}'
		let beds = [['block_grass', 'copycats:copycat_block', {}, copycat(GRASS), true], ['block_stone', 'copycats:copycat_block', {}, copycat(['minecraft:stone', '']), false],
			['block_empty', 'copycats:copycat_block', {}, null, false], ['top_slab_grass', 'copycats:copycat_slab', { axis: 'y', type: 'top' }, '{material_data:{top:' + slot + '}}', true],
			['bouncy_grass', 'framedblocks:framed_bouncy_cube', {}, '{camo:' + camo(GRASS) + ',updated:2b}', true]]
		step(() => beds.forEach((c, i) => {
			let q = pos(X + 3 * i, Y, Z + 5), p = fake(level, 'FrtSlope')
			clear(level, q, 1)
			set(level, q, stateOf(c[1], c[2]), c[3])
			hold(p, Item.of('minecraft:poppy', 1))
			stand(p, q, 'north')
			click(p, level, q, FLOOR)
			run(server, 'setblock ' + (q.getX() + 1) + ' ' + (Y + 1) + ' ' + q.getZ() + ' minecraft:stone')   // a neighbor changes: a plant without support would pop
		}))
		wait(5)
		step(() => beds.forEach((c, i) => {
			let up = at_(level, pos(X + 3 * i, Y + 1, Z + 5)).id == 'minecraft:poppy'
			verdict('slopes', 'plant_' + c[0], up == c[4], 'stands=' + up)
		}))
		// fire and explosions: planks inside, with and without reinforcement
		let kinds = ['copycats:copycat_block', 'copycats:copycat_slab', 'create:copycat_step', 'framedblocks:framed_mini_cube', 'creativeframes:gold_trapdoor'], spot = (i, j) => pos(X + 12 * i, Y, Z + 14 + 12 * j)
		let nbt = (id, strong) => {
			let ex = strong ? ',ForgeData:{creativeframes:{reinforced:1b}}' : ''
			if (/slab/.test(id)) return '{material_data:{bottom:{material:{Name:"minecraft:oak_planks"},consumedItem:{id:"minecraft:oak_planks",Count:1b},enableCT:1b}}' + ex + '}'
			if (/^framed|^creativeframes/.test(id)) return '{camo:' + camo(INNER[2]) + ',updated:2b' + (strong ? ',reinforced:1b' : '') + '}'
			return copycat(INNER[2], ex)
		}
		step(() => kinds.forEach((id, i) => [false, true].forEach((strong, j) => {
			let q = spot(i, j)
			set(level, q, stateOf(id, id == 'copycats:copycat_slab' ? { axis: 'y', type: 'bottom' } : {}), nbt(id, strong))
			let burns = level.getBlockState(q).isFlammable(level, q, $FrDir.UP), rate = level.getBlockState(q).getFlammability(level, q, $FrDir.UP)
			verdict('slopes', 'burns_' + id + (strong ? '_reinforced' : ''), burns == !strong, 'burns=' + burns + ' rate=' + rate)
			run(server, 'summon minecraft:tnt ' + (q.getX() + 1) + '.5 ' + Y + ' ' + q.getZ() + '.5 {Fuse:2}')
		})))
		wait(20)
		step(() => kinds.forEach((id, i) => [false, true].forEach((strong, j) => {
			let q = spot(i, j), there = at_(level, q).id == id
			verdict('slopes', 'blast_' + id + (strong ? '_reinforced' : ''), there == strong && (!strong || inner(data(level, q)).length == 1), 'there=' + there)
			drops(level, q, 5)
		})))
		end('slopes')
	}

	// ---------------------------------------------------------------- doors broken in every way

	/** Each filled part of a door, broken by a player at each part, by TNT and by a removed floor: one door and every inner block come out. */
	function broken(server, level, X, Z) {
		begin('broken')
		let kinds = [['dramaticdoors:tall_framed_door', 'third', ['lower', 'middle', 'upper']], ['dramaticdoors:tall_framed_iron_door', 'third', ['lower', 'middle', 'upper']],
			['framedblocks:framed_iron_door', 'half', ['lower', 'upper']], ['creativeframes:gold_door', 'half', ['lower', 'upper']], ['copycats:copycat_door', 'half', ['lower', 'upper']], ['creativeframes:short_framed_door', null, [null]]]
		let cases = []
		kinds.forEach(k => k[2].map((part, i) => [i]).concat([k[2].map((part, i) => i)]).forEach(full => {
			k[2].forEach((part, i) => cases.push({ k: k, full: full, how: 'player_' + (part || 'only'), i: i }))
			cases.push({ k: k, full: full, how: 'floor', i: 0 }, { k: k, full: full, how: 'tnt', i: 0 })
		}))
		cases.forEach(c => {
			let at = pos(X, Y + 1, Z), p = null, name = c.k[0] + '_filled_' + c.full.map(i => c.k[2][i] || 'only').join('+') + '_' + c.how, thrown = ''
			step(() => {
				p = fake(level, 'FrtBreak')
				for (let x = -3; x <= 3; x++) for (let z = -3; z <= 3; z++) for (let y = 0; y <= 5; y++) level.setBlock(pos(X + x, Y + y, Z + z), (y == 0 ? $FrBlocks.OBSIDIAN : $FrBlocks.AIR).defaultBlockState(), 18)
				drops(level, at, 8)
				c.k[2].forEach((part, i) => {
					let want = { facing: 'north' }
					if (c.k[1] != null) want[c.k[1]] = part
					set(level, at.above(i), stateOf(c.k[0], want), c.full.indexOf(i) >= 0 ? filledData(c.k[0], INNER[2 + i]) : null)
				})
				c.want = c.full.map(i => INNER[2 + i][0])
				c.ready = c.k[2].map((part, i) => inner(data(level, at.above(i)))).reduce((a, b) => a.concat(b), []).length == c.full.length
				try {
					if (c.how == 'floor') level.destroyBlock(at.below(), false)
					else if (c.how == 'tnt') run(server, 'summon minecraft:tnt ' + X + '.5 ' + (Y + 1) + ' ' + (Z + 1) + '.5 {Fuse:1}')
					else dig(p, at.above(c.i))
				} catch (err) { thrown = ' thrown=' + err }
			})
			wait(4)
			step(() => {
				let d = plus(drops(level, at, 8), held(p)), left = c.k[2].filter((part, i) => at_(level, at.above(i)).id == c.k[0]).length, ok = c.ready && thrown == '' && left == 0 && d[c.k[0]] == 1
				if (c.how == 'floor' && c.k[1] == null) {   // Dramatic Doors' short doors need no floor
					verdict('broken', name, c.ready && left == 1 && show(d) == show({}), 'stays, left=' + left + ' drops=' + show(d) + thrown)
					return
				}
				c.want.forEach(n => { if (d[n] != 1) ok = false })
				if (INNER.some(n => n != null && c.want.indexOf(n[0]) < 0 && d[n[0]])) ok = false
				verdict('broken', name, ok, 'ready=' + c.ready + ' left=' + left + ' drops=' + show(d) + thrown)
			})
		})
		end('broken')
	}

	// ---------------------------------------------------------------- trapdoors in a panel, recipes

	function panel(level, X, Z) {
		begin('panel')
		let yes = {}, no = []
		arr($FrReg.ITEMS.getValues()).filter(i => $FrBlock.byItem(i) instanceof $FrTrap).forEach(item => step(() => {
			let at = pos(X, Y, Z), p = fake(level, 'FrtPanel'), id = String($FrReg.ITEMS.getKey(item)), ns = id.split(':')[0]
			clear(level, at, 1)
			level.setBlock(at, stateOf('create:copycat_panel', { facing: 'up' }), 18)
			hold(p, Item.of(id, 1))
			stand(p, at, 'north')
			click(p, level, at, spots(level, at, 1).filter(f => f.d == 'up')[0])
			let got = inner(data(level, at)).join(), took = p.getMainHandItem().isEmpty()
			total++
			if (got != '' && took) yes[ns] = (yes[ns] || 0) + 1
			else no.push(id)
			// a refused trapdoor may be placed beside the panel; only a lost one is a fault
			if (got == '' && took && !DIRS.some(d => at_(level, pos(X + STEP[d][0], Y + STEP[d][1], Z + STEP[d][2])).id != 'minecraft:air' && d != 'down')) verdict('panel', id, false, 'item gone, nothing inside')
			DIRS.forEach(d => { if (d != 'down') air(level, pos(X + STEP[d][0], Y + STEP[d][1], Z + STEP[d][2])) })
			drops(level, at, 4)
		}))
		step(() => {
			say('panel accepted ' + show(yes))
			for (let i = 0; i < no.length; i += 8) say('panel refused ' + no.slice(i, i + 8).join(' '))
			verdict('panel', 'vanilla', (yes.minecraft || 0) >= 9, 'accepted=' + (yes.minecraft || 0) + ' refused=' + no.length)
		})
		end('panel')
	}

	function recipes(server) {
		begin('recipes')
		step(() => {
			let makes = {}, saw = {}, values = {}, skipped = 0
			arr(server.getRecipeManager().getRecipes()).forEach(r => {
				let out = null
				try { out = r.getResultItem() } catch (err) { skipped++ }
				if (out == null || out.isEmpty()) return
				let id = itemId(out), sawn = String($FrReg.RECIPE_SERIALIZERS.getKey(r.getSerializer())) == 'framedblocks:frame'
				if (sawn && r.isDisabled()) { values[id] = true; return }   // only says what the item is worth in the saw
				makes[id] = (makes[id] || 0) + 1
				if (sawn) saw[id] = (saw[id] || 0) + 1
			})
			shown().forEach(r => { total++; if (!makes[r.id]) verdict('recipes', r.id, false, 'no recipe makes it') })
			Object.keys(converts()).forEach(id => { total++; if (makes[id]) verdict('recipes', id, false, 'old item, ' + makes[id] + ' recipes make it') })
			say('recipes framing_saw_results=' + Object.keys(saw).length + ' other_mods=' + Object.keys(saw).filter(k => k.indexOf('framedblocks:') != 0).length + ' value_rows=' + Object.keys(values).length + ' unread=' + skipped)
		})
		end('recipes')
	}

	/** What other jars of the pack do with framed and copycat blocks. */
	function others(level, X, Z) {
		begin('others')
		step(() => {
			let at = pos(X, Y, Z), p = fake(level, 'FrtOther')
			clear(level, at, 1)
			level.setBlock(at, stateOf('framedblocks:framed_flower_pot', {}), 18)
			hold(p, Item.of('minecraft:poppy', 1))
			stand(p, at, 'north')
			click(p, level, at, spots(level, at, 1)[0])
			verdict('others', 'pot_takes_a_plant_first', /flower: ?"minecraft:poppy"/.test(data(level, at)) && p.getMainHandItem().isEmpty(), data(level, at).replace(/\s+/g, ''))
			let wool = blockOf('minecraft:white_wool').defaultBlockState(), sound = q => String(level.getBlockState(q).getSoundType(level, q, p))
			;['copycats:copycat_block', 'create:copycat_step', 'creativeframes:short_framed_door', 'creativeframes:gold_door', 'creativeframes:iron_fence_gate'].forEach((id, i) => {
				let q = pos(X + 3 + 2 * i, Y, Z)
				set(level, q, stateOf(id, {}), filledData(id, ['minecraft:white_wool', '']))
				verdict('others', 'sound_' + id, sound(q) == String(wool.getSoundType(level, q, p)), '')
				clear(level, q, 1)
			})
			let tag = {}, no = []
			arr($FrReg.BLOCKS.tags().getTag($FrTagKey.create($FrRegistry.BLOCK_REGISTRY, new $FrId('creativeatmosphere:camo_speed'))).stream().toList()).forEach(b => { tag[String($FrReg.BLOCKS.getKey(b))] = true })
			shown().forEach(r => { if (!tag[r.block]) no.push(r.block) })
			for (let i = 0; i < no.length; i += 8) say('others no_camo_speed ' + no.slice(i, i + 8).join(' '))
			clear(level, at, 1)
		})
		end('others')
	}

	// ---------------------------------------------------------------- Schematicannon

	/** Each block with [id, values, data] from the bottom up and the items it must cost. */
	function printed() {
		let F = 'framedblocks:framed_', C = 'creativeframes:', c = n => camo(INNER[n]), S = STONE, O = 'minecraft:oak_planks', L = 'minecraft:spruce_log', W = 'minecraft:white_concrete', DUST = 'minecraft:glowstone_dust'
		let BOTH = ',ForgeData:{creativeframes:{reinforced:1b,glowing:1b}}'
		let part = n => '{material:{Name:"' + INNER[n][0] + '"' + INNER[n][1] + '},consumedItem:{id:"' + INNER[n][0] + '",Count:1b},enableCT:1b}'
		let cost = list => { let m = {}; list.forEach(k => { m[k] = (m[k] || 0) + 1 }); return m }
		let door = (id, a, b) => [[id, { half: 'lower' }, a], [id, { half: 'upper' }, b]]
		return [
			['copycat_door', door('copycats:copycat_door', copycat(INNER[1], BOTH), copycat(INNER[2])), ['copycats:copycat_door', S, O, STRONG, DUST]],
			['iron_door', door(F + 'iron_door', '{camo:' + c(1) + '}', '{camo:' + c(3) + '}'), [F + 'iron_door', S, L]],
			['gold_door', door(C + 'gold_door', '{camo:' + c(2) + '}', '{camo:' + c(4) + '}'), [C + 'gold_door', O, W]],
			['tall_door', [['dramaticdoors:tall_framed_door', { third: 'lower' }, '{camo:' + c(1) + '}'], ['dramaticdoors:tall_framed_door', { third: 'middle' }, '{camo:' + c(2) + '}'],
				['dramaticdoors:tall_framed_door', { third: 'upper' }, '{camo:' + c(3) + '}']], ['dramaticdoors:tall_framed_door', S, O, L]],
			['sign', [[F + 'sign', {}, '{camo:' + c(2) + ',text0:\'{"text":"frt"}\',text1:\'{"text":""}\',text2:\'{"text":""}\',text3:\'{"text":""}\',color:"red",glowingText:1b}']], [F + 'sign', O]],
			['pot', [[F + 'flower_pot', {}, '{camo:' + c(1) + ',flower:"minecraft:poppy"}']], [F + 'flower_pot', S, 'minecraft:poppy']],
			['item_frame', [[F + 'item_frame', { facing: 'down' }, '{camo:' + c(1) + ',item:{id:"minecraft:clock",Count:1b},rotation:3b}']], [F + 'item_frame', S, 'minecraft:clock']],
			['target', [[F + 'target', {}, '{camo:' + c(4) + ',overlay_color:5}']], [F + 'target', W]],
			['collapsible', [[F + 'collapsible_block', { face: 'up' }, '{camo:' + c(1) + ',face:1,offsets:' + (4 | 4 << 5 | 8 << 10 | 8 << 15) + '}']], [F + 'collapsible_block', S]],
			['glow_and_reinforced', [['copycats:copycat_block', {}, copycat(INNER[2], BOTH)]], ['copycats:copycat_block', O, STRONG, DUST]],
			['two_slabs', [['copycats:copycat_slab', { axis: 'y', type: 'double' }, '{material_data:{bottom:' + part(1) + ',top:' + part(2) + '}}']], ['copycats:copycat_slab', 'copycats:copycat_slab', S, O]],
			['double_stairs', [[F + 'double_stairs', {}, '{camo:' + c(3) + ',camo_two:' + c(4) + '}']], [F + 'double_stairs', L, W]],
			['trapdoor', [[C + 'tooth_trapdoor', {}, '{camo:' + c(3) + '}']], [C + 'tooth_trapdoor', L]],
			['short_door', [[C + 'short_framed_door', {}, '{camo:' + c(1) + '}']], [C + 'short_framed_door', S]],
			['iron_gate', [[C + 'iron_fence_gate', {}, copycat(INNER[1])]], [C + 'iron_fence_gate', S]],
			['iron_button', [[C + 'iron_button', { face: 'floor' }, '{camo:' + c(1) + '}']], [C + 'iron_button', S]]
		].filter(e => hasBlock(e[1][0][0])).map((e, i) => ({ name: e[0], parts: e[1], cost: cost(e[2]), x: 2 * (i % 6), z: 2 * Math.floor(i / 6) }))
	}
	/** What must survive a print, out of the saved data. */
	function kept(text) {
		let keys = ['text0', 'color', 'glowingText', 'flower', 'rotation', 'overlay_color', 'offsets', 'face', 'reinforced', 'glowing'], out = inner(text)
		keys.forEach(k => {
			let m = new RegExp('\\b' + k + ': ?(\'[^\']*\'|"[^"]*"|-?[0-9]+b?)').exec(text)
			if (m != null && m[1] != '0b') out.push(k + '=' + m[1])
		})
		if (text.indexOf('minecraft:clock') > 0) out.push('clock')
		return out.sort().join(' ')
	}
	function barrel(server, x, z, need, from) {
		let items = Object.keys(need).slice(from, from + 27).map((id, i) => '{Slot:' + i + 'b,id:"' + id + '",Count:' + need[id] + 'b}')
		run(server, 'setblock ' + x + ' ' + Y + ' ' + z + ' minecraft:barrel{Items:[' + items.join(',') + ']}')
	}
	/** The copy against its source, part by part. */
	function compare(level, name, e, from, to) {
		let why = []
		e.parts.forEach((q, i) => {
			let a = from.above(i), b = to.above(i)
			if (at_(level, a).id != q[0]) why.push('part ' + i + ' source is=' + at_(level, a).id)
			else if (at_(level, b).id != q[0]) why.push('part ' + i + ' is=' + at_(level, b).id)
			else if (kept(data(level, a)) != kept(data(level, b))) why.push('part ' + i + ' has "' + kept(data(level, b)) + '" want "' + kept(data(level, a)) + '"')
		})
		verdict('print', name, why.length == 0, why.join('; ') || e.parts.map((q, i) => kept(data(level, to.above(i)))).join(' | '))
	}
	function left(level, xs, z) {
		let out = {}
		xs.forEach(x => { let b = count(level, pos(x, Y, z)); if (b != null) out = plus(out, plus(b.plain, b.filled)) })
		return out
	}

	/** Source at X Z, cannon at X-4 Z+8 between two barrels, copy at X Z+12. */
	function print(server, level, what, X, Z) {
		let list = printed(), only = list[0]
		begin('print' + what)
		if (what == 'build') step(() => {
			let need = {}
			run(server, 'fill ' + (X - 6) + ' ' + Y + ' ' + (Z - 2) + ' ' + (X + 14) + ' ' + (Y + 4) + ' ' + (Z + 20) + ' minecraft:air')
			list.forEach(e => {
				let at = pos(X + e.x, Y, Z + e.z), asks = {}
				e.parts.forEach((q, i) => set(level, at.above(i), stateOf(q[0], q[1]), q[2]))
				// a framed door is printed by its lowest part, a copycat door half by half
				;(e.name == 'copycat_door' ? [0, 1] : [0]).forEach(i => arr($FrNeed.of(level.getBlockState(at.above(i)), level.getBlockEntity(at.above(i))).getRequiredItems())
					.forEach(r => { asks[itemId(r.stack)] = (asks[itemId(r.stack)] || 0) + r.stack.getCount() }))
				verdict('print', 'cost_' + e.name, show(asks) == show(e.cost), 'asks=' + show(asks) + ' want=' + show(e.cost))
				need = plus(need, e.cost)
			})
			barrel(server, X - 5, Z + 8, need, 0)
			barrel(server, X - 3, Z + 8, need, 27)
			run(server, 'setblock ' + (X - 4) + ' ' + Y + ' ' + (Z + 8) + ' create:schematicannon')
			run(server, 'cdevtest schematic save frtnew ' + X + ' ' + Y + ' ' + Z + ' ' + (X + 10) + ' ' + (Y + 2) + ' ' + (Z + 4))
			say('print items=' + show(need))
		})
		if (what == 'check') step(() => {
			list.forEach(e => compare(level, e.name, e, pos(X + e.x, Y, Z + e.z), pos(X + e.x, Y, Z + 12 + e.z)))
			let l = left(level, [X - 5, X - 3], Z + 8)
			verdict('print', 'nothing_left_over', Object.keys(l).length == 0, 'left=' + show(l))
		})
		// the copycat door once more, onto a standing empty one; the cannon may replace block entities
		if (what == 'overbuild') step(() => {
			run(server, 'fill ' + (X - 6) + ' ' + Y + ' ' + (Z - 2) + ' ' + (X + 14) + ' ' + (Y + 4) + ' ' + (Z + 20) + ' minecraft:air')
			only.parts.forEach((q, i) => {
				set(level, pos(X, Y + i, Z), stateOf(q[0], q[1]), q[2])
				set(level, pos(X, Y + i, Z + 12), stateOf(q[0], q[1]), copycat(null))
			})
			barrel(server, X - 5, Z + 8, only.cost, 0)
			run(server, 'setblock ' + (X - 4) + ' ' + Y + ' ' + (Z + 8) + ' create:schematicannon{Options:{ReplaceMode:2,SkipMissing:0b,ReplaceTileEntities:1b}}')
			run(server, 'cdevtest schematic save frtover ' + X + ' ' + Y + ' ' + Z + ' ' + X + ' ' + (Y + 1) + ' ' + Z)
		})
		if (what == 'overcheck') step(() => {
			compare(level, 'over_standing_door', only, pos(X, Y, Z), pos(X, Y, Z + 12))
			let l = left(level, [X - 5], Z + 8), d = drops(level, pos(X, Y, Z + 12), 4)
			verdict('print', 'over_cost', Object.keys(l).length == 0, 'left=' + show(l) + ' dropped=' + show(d))
		})
		end('print' + what)
	}

	// ---------------------------------------------------------------- gallery for the client

	function gallery(server, level, X, Z) {
		begin('gallery')
		let list = shown(), per = 14, lines = Math.ceil(list.length / per), PLANKS = 'minecraft:oak_planks'
		;[false, true].forEach((full, part) => {
			let z0 = Z + part * (3 * lines + 8)
			step(() => run(server, 'fill ' + (X - 2) + ' ' + (Y - 1) + ' ' + (z0 - 2) + ' ' + (X + 3 * per) + ' ' + (Y - 1) + ' ' + (z0 + 3 * lines) + ' minecraft:white_concrete'))
			list.forEach((r, i) => step(() => {
				let at = pos(X + 3 * (i % per), Y, z0 + 3 * Math.floor(i / per)), p = fake(level, 'FrtShow'), n = 0
				clear(level, at, 2)
				hold(p, Item.of(r.id, 1))
				stand(p, at, 'north')
				click(p, level, at.below(), FLOOR)
				if (r.all.indexOf(at_(level, at).id) < 0) {
					level.setBlock(at.north(), $FrBlocks.WHITE_CONCRETE.defaultBlockState(), 18)
					hold(p, Item.of(r.id, 1))
					click(p, level, at.north(), { d: 'south', x: 0.5, y: 0.5, z: 1 })
				}
				let ok = r.all.indexOf(at_(level, at).id) >= 0
				if (ok && full) {
					hold(p, Item.of(PLANKS, 16))
					parts(level, at, r.all).forEach(q => spots(level, q, 1).forEach(f => {
						if (inner(data(level, q)).length >= (r.kind == 'double' ? 2 : 1)) return
						click(p, level, q, f)
						DIRS.forEach(d => { let s = pos(q.getX() + STEP[d][0], q.getY() + STEP[d][1], q.getZ() + STEP[d][2]); if (at_(level, s).id == PLANKS) air(level, s) })
					}))
					parts(level, at, r.all).forEach(q => { n += inner(data(level, q)).length })
				}
				verdict('gallery', r.id + (full ? '_filled' : '_empty'), ok, 'line=' + Math.floor(i / per) + ' at=' + at.getX() + ',' + at.getZ() + ' inner=' + n)
			}))
		})
		end('gallery')
	}

	// ---------------------------------------------------------------- command

	ServerEvents.commandRegistry(event => {
		const C = event.commands
		event.register(C.literal('frt').requires(s => s.hasPermission(2)).then(C.argument('args', $FrStr.greedyString()).executes(ctx => {
			let a = String($FrStr.getString(ctx, 'args')).trim().split(/\s+/), server = ctx.source.server, level = server.overworld(), x = Number(a[1]), z = Number(a[2])
			if (queue.length > 0) { say('error busy'); return 0 }
			try {
				if (a[0] == 'old' && a[1] == 'build') oldBuild(server, level, Number(a[2]), Number(a[3]))
				else if (a[0] == 'old' && a[1] == 'check') oldCheck(server, level, Number(a[2]), Number(a[3]), a[4])
				else if (a[0] == 'old' && a[1] == 'sample') { begin('sample'); step(() => readSample(level, a[2], Number(a[3]), Y, Number(a[4]), 0)); end('sample') }
				else if (a[0] == 'life') life(server, level, x, z, Number(a[3] || 0), Number(a[4] || 999))
				else if (a[0] == 'parts') pieces(level, x, z)
				else if (a[0] == 'doors') doors(server, level, x, z)
				else if (a[0] == 'stack') stack(level, x, z)
				else if (a[0] == 'rows') rows(level, x, z)
				else if (a[0] == 'slopes') slopes(server, level, x, z)
				else if (a[0] == 'panel') panel(level, x, z)
				else if (a[0] == 'recipes') recipes(server)
				else if (a[0] == 'broken') broken(server, level, x, z)
				else if (a[0] == 'others') others(level, x, z)
				else if (a[0] == 'print') print(server, level, a[1], Number(a[2]), Number(a[3]))
				else if (a[0] == 'gallery') gallery(server, level, x, z)
				else { say('error unknown: ' + a.join(' ')); return 0 }
			} catch (err) {
				fail(err)
			}
			return 1
		})))
	})
})()
