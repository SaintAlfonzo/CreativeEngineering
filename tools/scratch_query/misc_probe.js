// SPDX-License-Identifier: GPL-3.0-only
// Scratch server only (qrun.py copies it in; never into the pack). Server side of a Minecraft Comes Alive villager button,
// without a client (feature_writeup/briefs/misc_2026-12-17.md section 11). Used by batches/r1221a/server.qb.
//   /zmisc mca NAME TAG COMMAND   the villager with that tag handles COMMAND (inventory, armor, sethome, ...) sent by
//                                 the bot NAME, through MCA's own handler; prints the menu the bot has open after it
//   /zmisc close NAME             closes the bot's menu
//   /zmisc worn TAG               the temperature family each slot of the villager counts (head, chest, legs, feet;
//                                 Creative Atmosphere Clothing.worn: clothing, else the armor piece, R109)
//   /zmisc standin NAME           the armor piece drawn dimmed in each clothes slot of the villager menu the bot has
//                                 open (VillagerInventoryMenu.standIn, R109); '-' for none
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
		.then(Commands.literal('worn').then(Commands.argument('tag', Arguments.WORD.create(event)).executes(ctx => guard('worn', () => {
			let tag = Arguments.WORD.getResult(ctx, 'tag')
			let villager = tagged(ctx.source.server, tag)
			if (villager == null) { out(`worn ${tag} missing`); return }
			let worn = Java.loadClass('com.SaintAlfonzo.creativeatmosphere.temperature.Clothing').worn(villager)
			out(`worn ${tag} head=${worn[0]} chest=${worn[1]} legs=${worn[2]} feet=${worn[3]}`)
		}))))
		.then(Commands.literal('standin').then(Commands.argument('name', Arguments.WORD.create(event)).executes(ctx => guard('standin', () => {
			let name = Arguments.WORD.getResult(ctx, 'name')
			let player = bot(ctx, name)
			if (player == null) { out(`standin ${name} missing`); return }
			let menu = player.containerMenu
			if (menu == null || typeof menu.standIn !== 'function') { out(`standin ${name} missing menu`); return }
			let ids = [0, 1, 2, 3].map(i => {
				let stack = menu.standIn(i)
				return stack.isEmpty() ? '-' : String(Java.loadClass('net.minecraftforge.registries.ForgeRegistries').ITEMS.getKey(stack.getItem()))
			})
			out(`standin ${name} head=${ids[0]} chest=${ids[1]} legs=${ids[2]} feet=${ids[3]}`)
		}))))
	)
})
