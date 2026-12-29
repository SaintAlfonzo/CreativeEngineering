// requires: creativedelight
// requires: alexsmobs
// Alex's Mobs items in the pack's food and cooking item tags (split by the mod owning each entry).
ServerEvents.tags('item', e => {
	if (!global.CD) return
	var t = global.tags
	var i = global.item

	// cooked meat
	t.add(e, 'forge:cooked_meat', [
		i.moose_ribs_cooked,
		i.kangaroo_meat_cooked,
		i.catfish_cooked_mob,
		i.lobster_tail_cooked,
	])

	// What a tamed mantis shrimp takes and fries into Shrimp Fried Rice (dishes/meals #10, L5): rice is in the tag upstream.
	// Alex's Mobs reads the tag in two places only: the shrimp taking the item and its frying goal.
	t.add(e, i.t_shrimp_rice_fryables, [i.cooked_rice, i.fried_rice])
})
