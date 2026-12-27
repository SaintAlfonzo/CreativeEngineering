// requires: creativedelight
// One recipe where two or more mod recipes gave the same food for the same cost and differed in one ingredient
// (TODO merges/dishes #15, owner list L6: audits/2026-12-24/recipe_variants.csv). The kept recipe takes any of the
// ingredients, the others go. Folds of the pack's own recipes are made in their own scripts (cans: canning.js). Slice &
// Dice's mixer copies follow the pot recipes.
// Kept apart by the owner: raw sausage, bell and ghost pepper (cacciatore, roasted vegetables), quiche, wild and grown
// crop processing (rice, corn, oats), doughs with water or egg, and the chocolate cake (its slices merged instead).
ServerEvents.recipes(e => {
	if (!global.CD) return

	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {
		// kept recipe, recipes that go, the ingredient replaced in the kept one, what the slot takes now
		var fold = (keep, drop, old, any) => {
			drop.forEach(id => R.remove({ id: id }, e))
			R.replaceInput({ id: keep }, old, any, e)
		}

		// Dried kelp: vanilla's kelp or any Upgrade Aquatic kelp
		if (global.has('upgrade_aquatic')) {
			var KELPS = ['ochre', 'polar', 'thorny', 'tongue']
			;[['campfire_cooking', 'campfire'], ['smelting', 'smelting'], ['smoking', 'smoking']].forEach(s =>
				fold('minecraft:dried_kelp_from_' + s[0], KELPS.map(k => 'upgrade_aquatic:' + k + '_kelp_' + s[1]), i.kelp,
					[i.kelp].concat(KELPS.map(k => i[k + '_kelp']))))
		}

		if (global.CD.on('veggiesdelight')) {
			// Creamy pastas: onion or garlic (the milk slot is cheese: cheese_for_milk.js)
			if (global.has('moredelight')) {
				;['creamy_pasta_with_chicken_cuts', 'creamy_pasta_with_ham'].forEach(p =>
					fold('moredelight:cooking/' + p, ['veggiesdelight:compat/moredelight/cooking/' + p], i.onion, [i.onion, i.t_crops_garlic]))
			}
			// Turnip cake: rice or corn. The corn one is kept: its corn slot is told from the any-grain slot beside it
			if (global.has('corn_delight'))
				fold('veggiesdelight:compat/corndelight/cooking/turnip_cake', ['veggiesdelight:cooking/turnip_cake'], i.t_crops_corn,
					[i.t_crops_corn, i.farmersdelight_rice])
			if (global.CD.on('vintagedelight')) {
				fold('vintagedelight:cooking/ghostly_chili', ['veggiesdelight:compat/vintagedelight/cooking/ghostly_chili'],
					i.minecraft_carrot, [i.minecraft_carrot, i.t_crops_garlic])
				fold('vintagedelight:cooking/pad_thai', ['veggiesdelight:compat/vintagedelight/cooking/pad_thai'],
					i.ghost_pepper, [i.ghost_pepper, i.t_crops_garlic])
			}
		}

		// Azalea flowers: the bush or its leaves
		if (global.has('twigs')) {
			fold('twigs:azalea_flowers_from_flowering_azalea', ['twigs:azalea_flowers_from_flowering_azalea_leaves'],
				i.flowering_azalea, [i.flowering_azalea, i.flowering_azalea_leaves])
		}

		// Rabbit stew: brown or red mushroom
		fold('minecraft:rabbit_stew_from_brown_mushroom', ['minecraft:rabbit_stew_from_red_mushroom'],
			i.brown_mushroom, [i.brown_mushroom, i.red_mushroom])

		// Strawberry pips: red or white strawberries
		if (global.has('neapolitan')) {
			fold('neapolitan:strawberry/strawberry_pips', ['neapolitan:strawberry/strawberry_pips_from_white_strawberries'],
				i.strawberries, [i.strawberries, i.white_strawberries])
		}
	})
})
