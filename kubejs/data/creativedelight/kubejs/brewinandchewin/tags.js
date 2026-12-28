// requires: creativedelight
// requires: brewinandchewin
// Brewin' and Chewin' item tags for its dishes (owner: Brewin' dishes stay in Creative Delight, see recipes.js here).
// Nothing in the pack removes from these tags, so running after the pack's tag scripts gives the same contents.
ServerEvents.tags('block', e => {
	if (!global.CD) return
	var t = global.tags
	var i = global.item
	var ripe = [i.red_mushroom_cheese_wheel, i.warped_cheese_wheel]
	var unripe = [i.unripe_red_mushroom_cheese_wheel, i.unripe_warped_cheese_wheel]
	t.add(e, 'brewinandchewin:cheese_wheels/ripe', ripe)
	t.add(e, 'brewinandchewin:cheese_wheels/unripe', unripe)
	t.add(e, 'farmersdelight:mineable/knife', ripe.concat(unripe))
})

ServerEvents.tags('item', e => {
	if (!global.CD) return
	var t = global.tags
	var i = global.item

	// lasagna meats
	t.add(e, 'brewinandchewin:cooked_horror_lasagna_meats', [
		i.beef_cooked, i.mutton_cooked, i.beef_patty, i.cooked_mutton_chops,
	])

	// meals (TODO dishes/meals #1, #2)
	// cooked veggies for heatless soups and stews: the rule and the other entries are in Creative Delight
	// (minecraft/tags.js and each mod's tags.js). Brewin's kimchi is removed (merges/dishes #9) and its Pickled Pickles
	// merged into Creative Delight's Pickled Sea Pickle; both survivors are added in vintagedelight/tags.js.
	// bell peppers top a pizza (Rustic Delight 1.7.0 adds them to Brewin's tag; our Brewin port reads foods/pizza_topping)
	t.add(e, i.t_pizza_topping, i.any_bell_pepper)

	// Chalky and Cyan Cheese (red_mushroom_cheese, warped_cheese) count as Brewin's (cheeses.js; dishes/ingredients #9).
	// Their wedges have a coaster model (Creative Delight assets, brewinandchewin/coaster/)
	t.add(e, i.t_placeable_on_coaster, [i.red_mushroom_cheese_wedge, i.warped_cheese_wedge])
	t.add(e, i.t_cheese_wedge, [i.red_mushroom_cheese_wedge, i.warped_cheese_wedge])
	t.add(e, i.any_cheese, i.red_mushroom_cheese_wedge)   // as the Flaxen wedge; the Nether cheeses stay out
	t.add(e, 'brewinandchewin:cheese_wheels/ripe', [i.red_mushroom_cheese_wheel, i.warped_cheese_wheel])
	t.add(e, 'brewinandchewin:cheese_wheels/unripe', [i.unripe_red_mushroom_cheese_wheel, i.unripe_warped_cheese_wheel])
})
