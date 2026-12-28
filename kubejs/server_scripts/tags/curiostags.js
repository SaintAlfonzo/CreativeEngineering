// Curios slot membership for the pack's own slots (registered by IMC in Creative Equipment compat/CuriosSlots; feature_writeup/curios_slots.md).
// Curios takes an item into a slot when it is in the item tag curios:<slot>.

ServerEvents.tags('item', e => {
	var t = global.tags
	var i = global.item

	// Hands (Falconry Glove), MCA's rings and the Simple Hats rows: Creative Compat (creativecompat/kubejs/tags/curiostags.js).

	// Eyes: Botania's cosmetic masks, glasses and eyepatches. The Cob Pipe's mouth tag is Creative Delight's (corn_delight/tags.js).
	t.add(e, i.t_curios_eyes, [
		i.cosmetic_ancient_mask, i.cosmetic_eerie_mask, i.cosmetic_tiny_potato_mask,
		i.cosmetic_anaglyph_glasses, i.cosmetic_groucho_glasses, i.cosmetic_orange_shades, i.cosmetic_red_glasses,
		i.cosmetic_eyepatch, i.cosmetic_wicked_eyepatch, i.cosmetic_googly_eyes, i.cosmetic_engineer_goggles,
	])

	// Feet: the stepstools: Creative Equipment (creativeequipment/kubejs/tags/curiostags.js).
})
