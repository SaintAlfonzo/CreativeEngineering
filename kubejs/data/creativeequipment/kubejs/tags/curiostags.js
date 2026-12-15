// requires: creativeequipment
// Creative Equipment. Curios slot membership for the slots this jar registers (IMC, compat/CuriosSlots;
// feature_writeup/curios_slots.md).
ServerEvents.tags('item', e => {
	var t = global.tags
	var i = global.item

	// Feet: the stepstools (stepstool/Stepstool reads #creativeequipment:stepstools; feature_writeup/stepstool.md).
	var colours = ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray',
		'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black']
	t.add(e, i.t_stepstools, colours.map(c => i[c + '_stepstool']))
	t.add(e, i.t_curios_feet, i.t_stepstools)

	// Belts: a worn one opens the quiver and spyglass slots and adds two charm slots (compat/PackSlots; creative-compat-publish #54).
	t.add(e, i.t_belts, [i.travel_belt, i.super_travel_belt, i.knockback_belt, i.speed_up_belt])

	// Quiver (temperature #101) and spyglass (creative-compat-publish #53): their own slot or the belt slot; the quiver also
	// back, from its own jar.
	t.add(e, i.t_curios_quiver, i.quiver)
	t.add(e, i.t_curios_spyglass, i.spyglass)
	t.add(e, i.t_curios_belt, [i.quiver, i.spyglass])

	// Compass slot (creative-compat-publish #52), shown on the HUD.
	t.add(e, i.t_curios_compass, [i.compass, i.recovery_compass, i.explorers_compass, i.natures_compass])
	if (Item.exists(i.soul_compass)) t.add(e, i.t_curios_compass, i.soul_compass)

	// Eyes: Create's goggles (creative-compat-publish #58); Create finds worn goggles in any Curios slot.
	t.add(e, i.t_curios_eyes, i.goggles)

	// Necklace (creative-compat-publish #50): Wardrobe's scarves, also head items from its own jar.
	t.add(e, i.t_curios_necklace, colours.map(c => i[c + '_scarf']))

	// Hands: the Faraday Gloves (faraday/FaradayGlove).
	if (i.faraday_glove && Item.exists(i.faraday_glove)) t.add(e, i.t_curios_hands, i.faraday_glove)
})
