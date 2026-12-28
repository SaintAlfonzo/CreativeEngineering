// SPDX-License-Identifier: GPL-3.0-only
// Scratch server only (copied into srv/kubejs/server_scripts/ after prep_srv.sh): /petprobe lying TAG logs how many
// loaded cats with the tag or name lie down, since a cat's pose is not in its NBT. Used by batches/r1215p/pets4.qb.
ServerEvents.commandRegistry(event => {
	const { commands: Commands, arguments: Arguments } = event
	event.register(Commands.literal('petprobe').requires(s => s.hasPermission(2))
		.then(Commands.literal('lying').then(Commands.argument('tag', Arguments.STRING.create(event)).executes(ctx => {
			const tag = Arguments.STRING.getResult(ctx, 'tag')
			let all = 0, lying = 0
			let seen = 0
			ctx.source.server.allLevels.forEach(level => {
				let it = level.getAllEntities().iterator()
				while (it.hasNext()) {
					let e = it.next()
					seen++
					if (!e.getTags().contains(tag) && e.getName().getString() != tag) continue
					all++
					if (e.isLying && e.isLying()) lying++
				}
			})
			console.info(`petprobe ${tag} lying ${lying} of ${all}, entities ${seen}`)
			return 1
		}))))
})
