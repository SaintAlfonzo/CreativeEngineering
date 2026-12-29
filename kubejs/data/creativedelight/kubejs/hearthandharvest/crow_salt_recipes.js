// requires: creativedelight
// requires: hearthandharvest
// Salt lick, scarecrow and nest recipes (plan_hearth_crow_salt.md 2, 3, 5; plan_hearth_crow_swap.md N4; hearth_and_harvest.md 5.7 N23-9).
// The scarecrow takes any farmer's hat through #hearthandharvest:farmers_hats. Recipe ids are creativedelight:<type>/<suffix>.
ServerEvents.recipes(e => {
	if (!global.CD || !global.CD.on('hearthandharvest')) return

	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {
		R.shaped(i.salt_lick, ['SS', 'SS', 'WW'], {S: i.raw_rock_salt_block, W: i.slab_spruce}, e, 'salt_lick')
		R.shaped(i.scarecrow, [' f ', 'sHs', ' s '], {f: i.t_farmers_hats, H: i.hay_bale, s: i.stick}, e, 'scarecrow')
		R.shaped(i.nest, ['SSS', 'sss'], {S: i.straw, s: i.stick}, e, 'nest')
		// Crow Nest back to straw (plan_hearth_crow_swap.md N4): 2 by hand, 3 on the millstone. Generated nests are the main source.
		R.shapeless(Item.of(i.straw, 2), [i.nest], e, 'straw_from_crow_nest')
		R.createMilling(Item.of(i.straw, 3), i.nest, e, 'straw_from_crow_nest')
	})
})
