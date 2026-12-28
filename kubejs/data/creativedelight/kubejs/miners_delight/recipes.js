// requires: creativedelight
// requires: miners_delight
// Miner's Delight recipe changes (feature_writeup/miners_delight.md). Not a nested member yet: recipe ids are
// creativedelight:<type>/<suffix> (global.CD.recipes).
ServerEvents.recipes(e => {
	if (!global.CD) return

	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {
		var F = global.CD.food(e)

		//######################### Cooking trio ######################### Plain cooked meat is made in all three of smoker,
		// furnace and campfire (food_families.md 3.1 `meat/cooked`). The port ships the furnace only (0.25 xp); the family
		// call (CD.FOOD values) replaces it with all three.
		F.meatCook(i.arthropod, i.cooked_arthropod)

		//######################### Squid to calamari #########################
		// The squid chain (TODO dishes/ocean #3): a squid drops its squid item (miners_delight/loot.js) and the knife cuts
		// it to calamari and its ink. Calamari 1 + 50 % a second (Rustic's 1-2 squid drop); ink as Miner's own cut
		// (1 + 50 % two more). A glow squid gives glowing calamari and glow ink; a baked squid cooked calamari. Replaces
		// Miner's tentacle cuts.
		if (global.CD.on('rusticdelight')) {
			;[
				[i.squid, i.calamari, i.ink_sac, 'squid'],
				[i.glow_squid, i.glowing_calamari, i.glow_ink, 'glow_squid'],
				[i.baked_squid, i.cooked_calamari, null, 'baked_squid'],
			].forEach(c => {
				R.remove({ type: 'farmersdelight:cutting', input: c[0] }, e)
				var out = [Item.of(c[1]), Item.of(c[1]).withChance(0.5)]
				if (c[2]) out.push(Item.of(c[2]), Item.of(c[2], 2).withChance(0.5))
				R.fdCutting(c[0], i.any_knife, out, e, c[3] + '_to_calamari')
			})
		}

		//######################### Tentacles removed #########################
		// Miner's tentacles, baked tentacles and tentacles on a stick (dishes/ocean #4); dishes take calamari instead
		;[i.tentacles, i.baked_tentacles, i.tentacles_on_a_stick].forEach(t => {
			R.remove({ output: t }, e)
			R.remove({ input: t }, e)
		})
		// Its burgers and sandwiches, the Cave Hamburger too (the removal above took upstream's recipe):
		// creativedelight/sandwiches.js

		//######################### Wraps #########################
		// A tortilla, not bread (breads-and-dough #5). Insect Wrap: insect meat or an onion with 2 arthropods or silverfish
		// eggs, or with a crunchy bar (by hand only, one assembly a wrap).
		if (R.tagFilled(i.t_tortilla)) {
			;['insect_wrap', 'alt_insect_wrap', 'vegan_wrap'].forEach(id => R.remove({ id: 'miners_delight:' + id }, e))
			var INSECT_OR_ONION = [i.t_onion_any, i.t_raw_insect_meat, i.t_cooked_insect_meat]
			var INSECT_EXTRA = [i.arthropod, i.silverfish_eggs]
			F.wrapAssemble([INSECT_OR_ONION, INSECT_EXTRA, INSECT_EXTRA], i.insect_wrap, { first: 1 })
			F.wrapAssemble([i.crunchy_bar, INSECT_OR_ONION], i.insect_wrap, { tail: '_crunchy_bar', assembly: false })
			F.wrapAssemble([i.t_baked_cave_carrot, i.t_onion_any], i.vegan_wrap)
		}

		//######################### Veggie Meatloaf #########################
		// Miner's Fake Meatloaf, renamed (dishes/meals #68, #70): 3 baked cave carrots and an onion. The item, not Miner's
		// baked cave carrot tag, which also holds the vegan patty. Time, xp and bowl as upstream.
		R.remove({ id: 'miners_delight:cooking/fake_meatloaf' }, e)
		R.fdCooking([i.baked_cave_carrot, i.baked_cave_carrot, i.baked_cave_carrot, i.onion], i.fake_meatloaf, e, 'veggie_meatloaf', 2.0, 400, i.bowl)

		//######################### Honey #########################
		// Nutritional bar: a honeycomb for the honey bottle too (food-tuning #80)
		R.replaceInput({ id: 'miners_delight:nutritional_bar' }, i.honey_bottle, [i.honey_bottle, i.honeycomb], e)

		//######################### Disabled items #########################
		// Takoyaki (Oceanic Delight's stays), Glow Ink Pasta (Hostile Delight's Glowing Ink Pasta stays) and Moss (vanilla
		// moss stays): hidden and without a recipe, ids kept (plan_1.4.0_build.md B95; CD startup miners_delight/miners_items.js)
		;[i.takoyaki, i.glow_ink_pasta, i.miners_delight_moss].forEach(id => {
			R.remove({ output: id }, e)
			R.remove({ input: id }, e)
		})

		//######################### Heatless meals #########################
		// Heatless meal rule: farmersdelight/recipes.js "Meals" (investigations_1.4.0/miners_overlap.md 3)
		F.soupCraft([i.smoked_bat_wing, i.smoked_bat_wing, i.smoked_bat_wing], i.bat_soup)
		F.soupCraft([i.baked_cave_carrot, i.red_mushroom, i.brown_mushroom, i.brown_mushroom, i.brown_mushroom], i.cave_soup)
		F.soupCraft([i.t_cooked_insect_meat, i.t_cooked_insect_meat, i.t_cooked_insect_meat, i.t_cooked_insect_meat, i.t_cooked_insect_meat],
			i.insect_stew)
		// the baked cave carrot item: the tag's vegan patty is a patty of the Pasta with Meatballs craft too
		F.mealCraft([i.baked_cave_carrot, i.baked_cave_carrot, i.pasta, i.tomato_sauce], i.pasta_with_veggieballs)

		//######################### Pickled onion #########################
		// Vegan Steak and Potatoes cooks nothing, so a pickled onion does too (dishes/meals #29)
		R.replaceInput({ id: 'miners_delight:vegan_steak_and_potatoes' }, i.onion, i.t_onion_any, e)
	})
})
