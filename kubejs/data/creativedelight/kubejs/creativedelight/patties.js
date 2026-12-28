// requires: creativedelight
// requires: farmersdelight
// Patty family (TODO dishes/meals #14, #55): #creativedelight:patty holds every cooked patty (Farmer's Delight's beef,
// Alex's Delight's bison, Veggies Delight's veggie, Miner's Delight's cave carrot). A recipe that means "a patty" names
// the tag itself (i.t_patty: the burgers in sandwiches.js, the burrito, pasta with meatballs). There is no pack-wide swap
// of the beef patty any more: KubeJS replaceInput matches every slot that accepts the item, so it also turned the wide
// #forge:cooked_beef and cooked meat slots of about 41 recipes into the patty tag, and steak stopped working there.
ServerEvents.tags('item', e => {
	if (!global.CD) return
	var t = global.tags
	var i = global.item

	t.add(e, i.t_patty, i.beef_patty)
	if (global.CD.on('alexsdelight')) t.add(e, i.t_patty, i.bison_patty)
	if (global.CD.on('veggiesdelight')) t.add(e, i.t_patty, i.cooked_vegetarian_patty)
	if (global.CD.on('miners_delight')) t.add(e, i.t_patty, i.vegan_patty)
	// Tofu (TODO dishes/ingredients #17, owner): stands in for the cooked vegetarian patty only, not the beef patty:
	// #creativedelight:veggie_patty holds both; the Vegetarian Burger names it (sandwiches.js)
	if (global.CD.on('veggiesdelight')) t.add(e, i.t_veggie_patty, [i.cooked_vegetarian_patty, i.tofu])
	// The Horror Lasagna's meat tag named the beef patty
	if (global.has('brewinandchewin')) t.add(e, 'brewinandchewin:cooked_horror_lasagna_meats', i.t_patty)
})

ServerEvents.recipes(e => {
	if (!global.CD) return
	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	// Tofu: Cooking Pot, any 2 overworld mushrooms + nut milk (bottle or jar) -> 1 (as the nut milk pot recipe)
	if (!global.CD.on('veggiesdelight') || !global.CD.on('vintagedelight')) return
	global.CD.recipes(() => {
		var MUSHROOM = [i.brown_mushroom, i.red_mushroom, i.t_mushrooms_inky_cap, i.t_mushrooms_morel, i.t_mushrooms_truffle]
		R.fdCooking([MUSHROOM, MUSHROOM, [i.nut_milk_bottle, i.nut_milk_jar]], i.tofu, e, 'tofu', 0.35, 200)
	})
})
