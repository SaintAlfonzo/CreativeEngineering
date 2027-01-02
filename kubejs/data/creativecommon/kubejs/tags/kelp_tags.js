// Creative Common: every kelp in one tag (ocean-foods #6, plan_structure_placement.md 5.15). Recipes take i.t_kelp; only
// the blocks of one kelp (storage block, kelpy cobblestone and stone bricks) ask for that kelp.
ServerEvents.tags('item', e => {
	var i = global.item
	var t = global.tags
	t.add(e, i.t_kelp, i.kelp)
	if (global.has('upgrade_aquatic')) t.add(e, i.t_kelp, [i.ochre_kelp, i.polar_kelp, i.thorny_kelp, i.tongue_kelp])
})
