// requires: creativedelight
// requires: farmersdelight
// The sandwich family (plan_food_farming.md 4.15 R6 to R9 and R31, TODO breads-and-dough #4): square, long roll and
// burger alike. One row per food over every mod, because the assemblies must be checked against each other. The rule is
// F.sandwich (development/creativeDelight/src/main/resources/kubejs_startup/creativedelight/cd_food.js): two shaped
// crafts on one layout, a loaf in the bottom center or a slice or toast in the top and bottom center, and one assembly,
// which starts on a loaf, or starts and ends on a slice.
// Any cooked patty (i.t_patty, patties.js) goes in every burger that is not named after its patty. Onion slots take a
// pickled onion too (dishes/meals #29). A burger holds at most its patty and 6 more (R8).
// Open toasts are not here: they take toast alone (R9; moredelight, alexsdelight and oceansdelight recipes.js).
//
// Adding a row: no two foods may fill the same grid (the crafting table also matches it mirrored), and no two foods with
// the same `start` may share a first step (`first`, an index into the fillings; Create runs the first match).
// Non-member file: recipe ids are creativedelight:<type>/<suffix> (global.CD.recipes).
ServerEvents.recipes(e => {
	if (!global.CD) return

	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {
		var F = global.CD.food(e)
		var GREENS = i.salad_ingredients, ONION = i.t_onion_any
		var CAVE_FILLING = global.CD.on('rusticdelight') ? [i.calamari, i.brown_mushroom] : i.brown_mushroom

		// [food, fillings (the main one first), F.sandwich options, the recipes it replaces]
		// G5 begin: rows naming an absent mod's id are skipped below
		var SANDWICHES = [
			//######################### Assembled on a loaf #########################
			[i.simple_hamburger, [i.t_patty], {},
				['moredelight:simple_hamburger', 'veggiesdelight:compat/moredelight/simple_hamburger']],
			[i.hamburger, [i.t_patty, GREENS, i.tomato, ONION], { first: 3 },
				['farmersdelight:hamburger', 'create_central_kitchen:sequenced_assembly/hamburger']],
			[i.hamburger_with_egg, [i.t_patty, i.cooked_eggs], { first: 1 },
				['moredelight:hamburger_with_egg', 'veggiesdelight:compat/moredelight/hamburger_with_egg']],
			// Delightful's cheeseburgers take a cheese wedge, never milk
			[i.cheeseburger, [i.t_patty, i.t_cheese_wedge, GREENS, i.tomato, ONION], { first: 1 },
				['delightful:food/cheeseburger', 'delightful:food/cheeseburger_from_milk', 'delightful:food/cheeseburger_from_bun']],
			// Vintage Delight's takes any cheese. Its fillings are the Cheeseburger's in another order, so the grids differ; on a
			// slice because each of them is the first step of a burger on the loaf
			[i.cheese_burger, [i.t_patty, ONION, i.any_cheese, i.tomato, GREENS], { start: 'slice', first: 1 },
				['vintagedelight:cheese_burger', 'veggiesdelight:compat/vintagedelight/cheese_burger']],
			// Two patties and 5 more: one cheese wedge (was two, R8)
			[i.deluxe_cheeseburger, [i.t_patty, i.t_patty, i.t_cheese_wedge, i.cooked_bacon, GREENS, i.tomato, ONION], { first: 3 },
				['delightful:food/deluxe_cheeseburger', 'delightful:food/deluxe_cheeseburger_from_milk',
					'delightful:food/deluxe_cheeseburger_from_bun']],
			// Vintage Delight's, named Loaded Burger; any cheese. More Delight's Loaded Hamburger merges into it
			// (swaps/merges_moredelight_vintagedelight.json, merges/dishes #10)
			[i.deluxe_burger, [i.t_patty, i.any_cheese, i.cooked_bacon, i.cooked_eggs, GREENS, i.tomato, ONION], { first: 4 },
				['vintagedelight:deluxe_burger', 'veggiesdelight:compat/vintagedelight/deluxe_burger',
					'moredelight:loaded_hamburger', 'veggiesdelight:compat/moredelight/loaded_hamburger']],
			[i.bison_burger, [i.bison_patty, GREENS, i.tomato, i.beetroot], { first: 3 }, ['alexsdelight:bison_burger']],
			[i.kangaroo_burger, [i.t_cooked_kangaroo, i.t_cooked_kangaroo, GREENS, i.carrot], {}, ['alexsmobs:kangaroo_burger']],
			// Tofu counts as its patty (#creativedelight:veggie_patty, dishes/ingredients #17)
			[i.vegetarian_burger, [i.t_veggie_patty, i.cabbage, i.tomato], { first: 2 }, ['veggiesdelight:vegetarian_burger']],
			// Miner's Delight: calamari replaces its removed baked tentacles (creativedelight/members #38)
			[i.cave_hamburger, [[i.crunchy_bar, i.vegan_patty], i.smoked_bat_wing, CAVE_FILLING, CAVE_FILLING], { first: 1 },
				['miners_delight:cave_hamburger']],
			[i.chicken_sandwich, [i.cooked_chicken, GREENS, i.carrot], { first: 2 },
				['farmersdelight:chicken_sandwich', 'create_central_kitchen:sequenced_assembly/chicken_sandwich']],
			[i.chicken_sandwich_with_egg_and_tomato, [i.cooked_chicken, i.cooked_eggs, i.tomato], {},
				['moredelight:chicken_sandwich_with_egg_and_tomato']],
			[i.porkchop_sandwich, [i.porkchop_cooked, i.cabbage], {}, ['moredelight:porkchop_sandwich']],
			[i.turtleeggsandwich, [i.friedturtleegg, i.friedturtleegg], {}, ['hostiledelight:teggsandrecp']],
			[i.crawling_sandwich, [i.shulker_loot, i.mite_crust, i.chorus_fruit], {}, ['endersdelight:crawling_sandwich']],
			[[i.insect_sandwich, 2],
				[i.t_cooked_insect_meat, [i.t_cooked_insect_meat, i.weird_caviar]], {}, ['miners_delight:insect_sandwich']],
			[i.squid_sandwich, [i.t_cooked_squid], {}, ['miners_delight:squid_sandwich']],
			// Nut Mash and Jam Sandwich (merges/dishes #7): any jam; the jars come back empty
			[i.pb_j, [i.nut_mash_jar, i.t_forge_jams], {}, ['vintagedelight:pb_j']],
			[i.syrup_sandwich, [i.t_syrup, i.any_sweetener], {}, ['rusticdelight:syrup_sandwich']],

			//######################### Assembled on a slice #########################
			// Cooked beef also takes a beef patty (#forge:cooked_beef)
			[i.steak_sandwich, [i.cooked_beef, i.cabbage], { start: 'slice' }, ['moredelight:steak_sandwich']],
			[i.bacon_sandwich, [i.cooked_bacon, GREENS, i.tomato], { start: 'slice', first: 1 },
				['farmersdelight:bacon_sandwich', 'corn_delight:bacon_sandwich', 'create_central_kitchen:sequenced_assembly/bacon_sandwich']],
			[i.egg_sandwich, [i.cooked_eggs, i.cooked_eggs], { start: 'slice' },
				['farmersdelight:egg_sandwich', 'create_central_kitchen:sequenced_assembly/egg_sandwich']],
			[i.egg_with_bacon_sandwich, [i.cooked_eggs, i.cooked_bacon], { start: 'slice', first: 1 },
				['moredelight:egg_with_bacon_sandwich']],
			[i.tomato_sandwich, [i.tomato], { start: 'slice' }, ['moredelight:tomato_sandwich']],
			[i.bunfungus_sandwich, [i.t_cooked_bunfungus, i.red_mushroom_colony, i.red_mushroom_colony], { start: 'slice' },
				['alexsdelight:bunfungus_sandwich']],
			[i.zucchini_sandwich, [i.zucchini, GREENS, i.tomato], { start: 'slice' }, ['veggiesdelight:zucchini_sandwich']],
			// The Hamburger's fillings with the cave carrot patty alone, in another order so the grids differ; on a slice because
			// each of its fillings is the first step of a burger on the loaf. The patty first: the onion starts the Cheese Burger
			[i.vegan_hamburger, [i.vegan_patty, i.cabbage, ONION, i.tomato], { start: 'slice' },
				['miners_delight:vegan_hamburger']],
			// Cheese first in the assembly: #forge:cooked_pork holds cooked bacon, the bacon and egg one's first step. A smoked
			// ham cuts into two porkchops, so it gives double. The assemblies give 2 and 4.
			[i.ham_and_cheese_sandwich, [i.cooked_pork, i.flaxen_cheese_wedge], { start: 'slice', first: 1, made: [i.ham_and_cheese_sandwich, 2] },
				['brewinandchewin:ham_and_cheese_sandwich']],
			[[i.ham_and_cheese_sandwich, 2], [i.smoked_ham, i.flaxen_cheese_wedge], { start: 'slice', tail: '_smoked_ham',
				steps: [i.smoked_ham, i.flaxen_cheese_wedge, i.flaxen_cheese_wedge], made: [i.ham_and_cheese_sandwich, 4] }, []],
		]
		// G5 end

		SANDWICHES.forEach(row => {
			// [id, count] or an id; Item.of only once the mod is known to be there
			var food = Array.isArray(row[0]) ? row[0][0] : row[0]
			if (!global.CD.on(String(food).split(':')[0]) || global.CD.absentIn([food, row[1]])) return
			var o = row[2]
			if (Array.isArray(o.made)) o.made = Item.of(o.made[0], o.made[1])
			row[3].forEach(id => R.remove({ id: id }, e))
			F.sandwich(row[1], Array.isArray(row[0]) ? Item.of(food, row[0][1]) : row[0], o)
		})
	})
})
