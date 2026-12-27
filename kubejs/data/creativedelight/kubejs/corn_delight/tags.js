// requires: creativedelight
// requires: corn_delight
// Corn Delight items in the pack's food and cooking item tags (split by the mod owning each entry).
ServerEvents.tags('item', e => {
	if (!global.CD) return
	var t = global.tags
	var i = global.item

	// meals (TODO dishes/meals #1, #2): cooked veggies for heatless soups and stews (minecraft/tags.js has the rule)
	t.add(e, i.t_soup_veggie_cooked, [i.boiled_corn, i.grilled_corn])

	// Cob Pipe in Curios (corn_delight.md 2.3, curios_slots.md): the pack's Mouth slot and head. A right click tries Mouth,
	// the head slot, then a Curios head slot (Creative Delight compat/CornDelightCompat).
	t.add(e, i.t_curios_mouth, i.cob_pipe)
	t.add(e, i.t_curios_head, i.cob_pipe)

	// Corn Husk is processed as a cob: cutting board, millstone, crusher (merges/dishes #15)
	t.add(e, i.t_corncobs, [i.corncob].concat(global.CD.on('hearthandharvest') ? [i.corn_husk] : []))
})

ServerEvents.tags('block', e => {
	if (!global.CD) return
	var b = global.blocks

	// Quark right-click on the top half of ripe corn harvests the lower half (crops.md G13, CD mixin/quark/QuarkTopHalfHarvestMixin)
	global.tags.add(e, b.t_harvest_from_bottom, b.corn_crop)
})
