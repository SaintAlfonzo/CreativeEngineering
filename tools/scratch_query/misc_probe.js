// SPDX-License-Identifier: GPL-3.0-only
// Scratch server only (qrun.py copies it in; never into the pack). Server side of a Minecraft Comes Alive villager button,
// without a client (feature_writeup/briefs/misc_2026-12-17.md section 11). Used by batches/r1221a/server.qb.
//   /zmisc mca NAME TAG COMMAND   the villager with that tag handles COMMAND (inventory, armor, sethome, ...) sent by
//                                 the bot NAME, through MCA's own handler; prints the menu the bot has open after it
//   /zmisc close NAME             closes the bot's menu
// Output: "[zmisc] ..." lines in logs/latest.log.
ServerEvents.commandRegistry(event => {
	const { commands: Commands, arguments: Arguments } = event
	const out = s => console.info('[zmisc] ' + s)
	const guard = (what, fn) => {
		try { fn() } catch (e) { out('error ' + what + ' ' + e) }
		return 1
	}
	const bot = (ctx, name) => ctx.source.server.getPlayerList().getPlayerByName(name)
	const tagged = (server, tag) => {
		let hit = null
		server.allLevels.forEach(level => {
			let it = level.getAllEntities().iterator()
			while (it.hasNext()) {
				let e = it.next()
				if (e.getTags().contains(tag)) hit = e
			}
		})
		return hit
	}
	event.register(Commands.literal('zmisc').requires(s => s.hasPermission(2))
		.then(Commands.literal('mca').then(Commands.argument('name', Arguments.WORD.create(event))
			.then(Commands.argument('tag', Arguments.WORD.create(event))
				.then(Commands.argument('command', Arguments.WORD.create(event)).executes(ctx => guard('mca', () => {
					let name = Arguments.WORD.getResult(ctx, 'name'), tag = Arguments.WORD.getResult(ctx, 'tag')
					let command = Arguments.WORD.getResult(ctx, 'command')
					let player = bot(ctx, name), villager = tagged(ctx.source.server, tag)
					if (player == null || villager == null) { out(`mca ${name} ${tag} ${command} missing`); return }
					villager.getInteractions().handle(player, command)
					let own = player.containerMenu == player.inventoryMenu
					out(`mca ${name} ${tag} ${command} menu=${own ? 'none' : 'open'}`)
				}))))))
		.then(Commands.literal('close').then(Commands.argument('name', Arguments.WORD.create(event)).executes(ctx => guard('close', () => {
			let name = Arguments.WORD.getResult(ctx, 'name')
			bot(ctx, name).closeContainer()
			out(`close ${name}`)
		}))))
	)
})
