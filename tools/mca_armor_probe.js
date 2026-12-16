// Scratch-only probe (never in the pack): /mcawear <0|1> flips the armor setting of the villagers tagged mcv the way
// MCA's armor button does (VillagerBrain.setArmorWear), without rebuilding their brain as `data merge` does.
ServerEvents.commandRegistry(e => {
	const { commands: C, arguments: A } = e
	e.register(C.literal('mcawear').requires(s => s.hasPermission(2)).then(C.argument('on', A.INTEGER.create(e)).executes(ctx => {
		let on = A.INTEGER.getResult(ctx, 'on') == 1
		let n = 0
		ctx.source.server.getEntities().forEach(v => {
			if (!v.tags.contains('mcv')) return
			v.getVillagerBrain().setArmorWear(on)
			n++
		})
		console.info('[mcawear] on=' + on + ' villagers=' + n)
		ctx.source.sendSystemMessage(Component.of('[mcawear] on=' + on + ' villagers=' + n))
		return 1
	})))
})
