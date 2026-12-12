// requires: creativeequipment
// Creative Equipment. Curios slot membership: the feet slot (registered by IMC in Creative Common compat/CuriosSlots;
// feature_writeup/curios_slots.md) takes the stepstools.
ServerEvents.tags('item', e => {
	var t = global.tags
	var i = global.item

	// Feet: the stepstools (stepstool/Stepstool reads #creativeequipment:stepstools; feature_writeup/stepstool.md).
	var colours = ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray',
		'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black']
	t.add(e, i.t_stepstools, colours.map(c => i[c + '_stepstool']))
	t.add(e, i.t_curios_feet, i.t_stepstools)

	// Quiver (row temperature #101, CS-180): Supplementaries' quiver goes in the quiver slot (open while a belt is worn),
	// the belt slot or the back slot (back from its own jar). The keys come with Creative Common's item_dict: until that
	// jar carries them, these lines do nothing.
	if (i.t_curios_quiver && i.t_curios_belt && i.t_belts) {
		t.add(e, i.t_belts, [i.travel_belt, i.super_travel_belt, i.knockback_belt, i.speed_up_belt])
		t.add(e, i.t_curios_quiver, i.quiver)
		t.add(e, i.t_curios_belt, i.quiver)
	}

	// Hands: the Faraday Gloves (faraday/FaradayGlove).
	if (i.faraday_glove && Item.exists(i.faraday_glove)) t.add(e, i.t_curios_hands, i.faraday_glove)
})
