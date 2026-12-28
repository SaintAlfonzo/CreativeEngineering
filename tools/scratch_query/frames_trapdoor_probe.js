// SPDX-License-Identifier: GPL-3.0-only
// Which trapdoors go into a Framed Panel (create:copycat_panel), decor-and-framed-blocks #17, test FRM-17. Scratch-only: qrun.py copies it.
//
//   /frtrap X Z    every item whose block is a TrapDoorBlock, is in #minecraft:trapdoors or has trapdoor in its id: right-clicked by a player in
//                  survival on an empty panel lying on the floor and on one standing at a wall, then the panel is broken by hand
//
// Create takes a block when it is a TrapDoorBlock with half, open and facing (CopycatSpecialCases.isTrapdoorMaterial), before its deny tag, the
// check for blocks with data and the shape check. So each refused one needs a reason here: not a TrapDoorBlock, a property is missing, or the click
// never reached the panel; Copycats+ keeps its own copycat blocks out. Lines: `[frtrap] case=ID ok= accepted= reason= data= floor= wall= back=`, `[frtrap] sum=`, `[frtrap] end=done`.
// data=true: the trapdoor keeps something in a block entity (framed ones their inner block), which a panel does not carry: it shows the plain block.
;(() => {
	const $FtStr = Java.loadClass('com.mojang.brigadier.arguments.StringArgumentType')
	const $FtPos = Java.loadClass('net.minecraft.core.BlockPos')
	const $FtVec = Java.loadClass('net.minecraft.world.phys.Vec3')
	const $FtBox = Java.loadClass('net.minecraft.world.phys.AABB')
	const $FtHit = Java.loadClass('net.minecraft.world.phys.BlockHitResult')
	const $FtDir = Java.loadClass('net.minecraft.core.Direction')
	const $FtHand = Java.loadClass('net.minecraft.world.InteractionHand')
	const $FtReg = Java.loadClass('net.minecraftforge.registries.ForgeRegistries')
	const $FtId = Java.loadClass('net.minecraft.resources.ResourceLocation')
	const $FtFake = Java.loadClass('net.minecraftforge.common.util.FakePlayerFactory')
	const $FtProfile = Java.loadClass('com.mojang.authlib.GameProfile')
	const $FtUuid = Java.loadClass('java.util.UUID')
	const $FtDrop = Java.loadClass('net.minecraft.world.entity.item.ItemEntity')
	const $FtList = Java.loadClass('java.util.ArrayList')
	const $FtBlock = Java.loadClass('net.minecraft.world.level.block.Block')
	const $FtBlocks = Java.loadClass('net.minecraft.world.level.block.Blocks')
	const $FtTrap = Java.loadClass('net.minecraft.world.level.block.TrapDoorBlock')
	const $FtEntity = Java.loadClass('net.minecraft.world.level.block.EntityBlock')
	const PANEL = 'create:copycat_panel', Y = -60

	let todo = [], level = null, X = 0, Z = 0, p = null, sum = { yes: 0, no: 0, bad: 0, data: 0 }

	function say(line) { console.info('[frtrap] ' + line) }
	function arr(list) {
		let out = []
		new $FtList(list).forEach(e => { out.push(e) })
		return out
	}
	function at(dx, dy, dz) { return new $FtPos(Math.floor(X + dx), Math.floor(Y + dy), Math.floor(Z + dz)) }
	function idOf(q) { return String($FtReg.BLOCKS.getKey(level.getBlockState(q).getBlock())) }
	function clean() {
		for (let x = -2; x <= 2; x++) for (let y = 0; y <= 3; y++) for (let z = -2; z <= 2; z++) level.setBlock(at(x, y, z), $FtBlocks.AIR.defaultBlockState(), 18)
		arr(level.getEntitiesOfClass($FtDrop, new $FtBox(at(0, 0, 0)).inflate(5))).forEach(e => e.discard())
		p.getInventory().clearContent()
	}
	/** Items the player holds or that lie around, by id. */
	function items() {
		let out = {}, add = s => { if (!s.isEmpty()) { let id = String($FtReg.ITEMS.getKey(s.getItem())); out[id] = (out[id] || 0) + s.getCount() } }
		for (let i = 0; i < p.getInventory().getContainerSize(); i++) add(p.getInventory().getItem(i))
		arr(level.getEntitiesOfClass($FtDrop, new $FtBox(at(0, 0, 0)).inflate(5))).forEach(e => add(e.getItem()))
		return out
	}
	/** One panel of this facing, one click with the trapdoor, one break. */
	function one(id, facing) {
		clean()
		let panel = $FtReg.BLOCKS.getValue(new $FtId(PANEL)), q = at(0, 1, 0), flat = facing == 'up'
		let st = arr(panel.getStateDefinition().getPossibleStates()).find(s => { let t = String(s); return t.indexOf('facing=' + facing) > 0 && t.indexOf('waterlogged=false') > 0 })
		level.setBlock(q, st, 18)
		p.setPositionAndRotation(X + 0.5, Y + 1, Z + 2.5, 180, 30)
		p.setItemInHand($FtHand.MAIN_HAND, Item.of(id, 1))
		let hit = flat ? new $FtVec(X + 0.5, Y + 1.1875, Z + 0.5) : new $FtVec(X + 0.5, Y + 1.5, Z + 0.1875)
		let res = String(p.gameMode.useItemOn(p, level, p.getMainHandItem(), $FtHand.MAIN_HAND, new $FtHit(hit, $FtDir.byName(flat ? 'up' : 'south'), q, false)))
		let be = level.getBlockEntity(q), m = be == null ? null : /Material: ?\{[^{}]*?Name: ?"([^"]+)"|Name: ?"([^"]+)"/.exec(String(be.saveWithoutMetadata())), inside = m == null ? '-' : m[1] || m[2]
		let took = p.getMainHandItem().isEmpty()
		p.gameMode.destroyBlock(q)
		let got = (items()[id] || 0) + (id == 'framedblocks:framed_trapdoor' ? items()['copycats:copycat_trapdoor'] || 0 : 0)   // a loose old one changes over at once
		// a refused one may stand beside the panel instead
		for (let x = -2; x <= 2; x++) for (let y = 0; y <= 3; y++) for (let z = -2; z <= 2; z++) if (idOf(at(x, y, z)) == id) got++
		return { inside: inside, ok: inside != 'create:copycat_base' && inside != '-', took: took, back: got, res: res }
	}
	function check(item) {
		let id = String($FtReg.ITEMS.getKey(item)), block = $FtBlock.byItem(item), t = String(block.defaultBlockState())
		let trap = block instanceof $FtTrap, props = ['half=', 'open=', 'facing='].filter(k => t.indexOf(k) < 0), copycat = id.indexOf('copycats:') == 0, want = trap && props.length == 0 && !copycat
		let floor = one(id, 'up'), wall = one(id, 'south'), both = floor.ok && wall.ok, data = block instanceof $FtEntity
		// the item is used once and comes back once, whether it went in or not
		let whole = floor.back == 1 && wall.back == 1 && (!floor.ok || floor.took) && (!wall.ok || wall.took)
		let why = both ? '-' : copycat ? 'copycat_in_copycat' : !trap ? 'no_TrapDoorBlock' : props.length ? 'lacks_' + props.join('').replace(/=/g, '_') : 'click_' + floor.res + '_' + wall.res
		let ok = whole && both == want
		if (both) sum.yes++; else sum.no++
		if (both && data) sum.data++
		if (!ok) sum.bad++
		say('case=' + id + ' ok=' + ok + ' accepted=' + both + ' reason=' + why + ' data=' + data + ' floor=' + floor.inside + ' wall=' + wall.inside + ' back=' + floor.back + '/' + wall.back)
	}

	ServerEvents.tick(event => {
		if (todo.length == 0) return
		try {
			for (let i = 0; i < 4 && todo.length > 0; i++) check(todo.shift())
			if (todo.length > 0) return
			clean()
			say('sum=trapdoors accepted=' + sum.yes + ' refused=' + sum.no + ' with_data=' + sum.data + ' bad=' + sum.bad)
			say('end=done')
		} catch (err) {
			todo = []
			say('error ' + err + ' line=' + err.lineNumber)
			say('end=error')
		}
	})

	ServerEvents.commandRegistry(event => {
		const C = event.commands
		event.register(C.literal('frtrap').requires(s => s.hasPermission(2)).then(C.argument('args', $FtStr.greedyString()).executes(ctx => {
			let a = String($FtStr.getString(ctx, 'args')).trim().split(/\s+/)
			level = ctx.source.server.overworld()
			X = Number(a[0])
			Z = Number(a[1])
			p = $FtFake.get(level, new $FtProfile($FtUuid.randomUUID(), 'FrtTrap'))
			sum = { yes: 0, no: 0, bad: 0, data: 0 }
			todo = arr($FtReg.ITEMS.getValues()).filter(i => {
				let b = $FtBlock.byItem(i)
				return b instanceof $FtTrap || b != $FtBlocks.AIR && /trapdoor/.test(String($FtReg.ITEMS.getKey(i)))
			})
			say('start items=' + todo.length)
			return 1
		})))
	})
})()
