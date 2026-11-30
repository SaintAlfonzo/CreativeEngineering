// requires: creativeflesh
// Flesh Slices (plan_creative_flesh.md section 4.0, R6, TODO mod-integration #48): a Biomes O' Plenty Flesh block cuts
// into 4 Flesh Slices and a Porous Flesh block into 2, on the Farmer's Delight cutting board with a knife and with the
// Create mechanical saw. Cooking stays Flesh That Hates' own (1 slice -> 1 cooked slice: furnace, smoker, campfire;
// served by fth/FthPackResources). Food values: kubejs_startup/creativeflesh/flesh_items.js in the jar.

ServerEvents.recipes(e => {
	const R = global.NCH.forPack('creativeflesh')
	var i = global.item

	R.withNamespace('creativeflesh', () => {
		;[[i.flesh, 4, 'flesh_slices_from_flesh'], [i.porous_flesh, 2, 'flesh_slices_from_porous_flesh']].forEach(c => {
			R.fdCutting(c[0], i.any_knife, Item.of(i.flesh_slice, c[1]), e, c[2])
			R.createSaw(Item.of(i.flesh_slice, c[1]), c[0], e, c[2])
		})
	})
})
