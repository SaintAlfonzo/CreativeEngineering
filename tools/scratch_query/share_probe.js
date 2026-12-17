// SPDX-License-Identifier: GPL-3.0-only
// Scratch server only (qrun.py copies it in; never into the pack). Calls the server side of sharing in chat with a bot,
// without a client (feature_writeup/briefs/pets_2026-12-17.md section 3: class and method names are that brief's).
// Used by batches/r1220a/server.qb.
//   /zshare slot NAME CONTAINER INDEX   ShareChat.slot: hotbar 0 of the open inventory is container 0, index 36
//   /zshare mob NAME TARGET             ShareChat.mob on the loaded entity (or player) with that name
//   /zshare size NAME INDEX             length of the chat piece of that inventory slot as JSON, limit 16384
//   /zshare guide                       page count and characters of the Cat Care Guide
// Output: "[zshare] ..." lines in logs/latest.log.
ServerEvents.commandRegistry(event => {
	const { commands: Commands, arguments: Arguments } = event
	const out = s => console.info('[zshare] ' + s)
	const load = () => Java.loadClass('com.SaintAlfonzo.creativecompat.share.ShareChat')
	const bot = (ctx, name) => ctx.source.server.getPlayerList().getPlayerByName(name)
	const guard = (what, fn) => {
		try { fn() } catch (e) { out('error ' + what + ' ' + e) }
		return 1
	}
	const find = (server, name) => {
		let hit = null
		server.allLevels.forEach(level => {
			let it = level.getAllEntities().iterator()
			while (it.hasNext()) {
				let e = it.next()
				if (e.getName().getString() == name) hit = e
			}
		})
		return hit
	}
	event.register(Commands.literal('zshare').requires(s => s.hasPermission(2))
		.then(Commands.literal('slot').then(Commands.argument('name', Arguments.WORD.create(event))
			.then(Commands.argument('container', Arguments.INTEGER.create(event))
				.then(Commands.argument('index', Arguments.INTEGER.create(event)).executes(ctx => guard('slot', () => {
					let name = Arguments.WORD.getResult(ctx, 'name')
					let c = Arguments.INTEGER.getResult(ctx, 'container'), i = Arguments.INTEGER.getResult(ctx, 'index')
					out(`slot ${name} ${c} ${i} result=${load().slot(bot(ctx, name), c, i)}`)
				}))))))
		.then(Commands.literal('mob').then(Commands.argument('name', Arguments.WORD.create(event))
			.then(Commands.argument('target', Arguments.WORD.create(event)).executes(ctx => guard('mob', () => {
				let name = Arguments.WORD.getResult(ctx, 'name'), target = Arguments.WORD.getResult(ctx, 'target')
				let e = find(ctx.source.server, target)
				out(`mob ${name} ${target} result=${e == null ? 'no_entity' : load().mob(bot(ctx, name), e.getId())}`)
			})))))
		.then(Commands.literal('size').then(Commands.argument('name', Arguments.WORD.create(event))
			.then(Commands.argument('index', Arguments.INTEGER.create(event)).executes(ctx => guard('size', () => {
				let name = Arguments.WORD.getResult(ctx, 'name'), i = Arguments.INTEGER.getResult(ctx, 'index')
				const $Json = Java.loadClass('net.minecraft.network.chat.Component$Serializer')
				let piece = load().itemName(bot(ctx, name).inventoryMenu.getSlot(i).getItem(), 16384)
				let n = String($Json.toJson(piece)).length
				out(`size ${name} ${i} chars=${n} within=${n <= 16384}`)
			})))))
		.then(Commands.literal('guide').executes(ctx => guard('guide', () => {
			let pages = Java.loadClass('net.cozy.cozysimprovedcats.item.custom.CatGuidebook').content().getList('pages', 8)
			out(`guide pages=${pages.size()}`)
		}))))
})
