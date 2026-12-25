// requires: creativedelight
// requires: veggiesdelight
// Veggies Delight recipe rows (Creative Delight members #2, creative_delight.md 27). Recipe ids are
// creativedelight:<type>/<suffix> (global.CD.recipes). Grid-meal moves and heatless routes are QoL-5 (cooking.js beside
// this file).
ServerEvents.recipes(e => {
	if (!global.CD || !global.CD.on('veggiesdelight')) return

	var i = global.item
	// Food items by their food dict key (creative_delight.md 13; Veggies pilot, framework #4): fd is global.food
	var fd = global.food
	var f = global.fluid
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {

		//######################### Bread ####################
		// #forge:bread takes every bread, slice and toast (creativedelight/bread_tags.js). Garlic bread and the slicing
		// recipe turn a bread into more bread, so they stay on the plain loaves (4 garlic bread from a garlic bread, or 4
		// slices from a slice, would copy items).
		R.replaceInput({ id: 'veggiesdelight:garlic_bread' }, i.t_bread, i.t_bread_loaf, e)
		R.replaceInput({ id: 'veggiesdelight:compat/moredelight/cutting/bread_slice' }, i.t_bread, i.t_bread_loaf, e)

		//######################### Garlic cloves #########################
		// A bulb gives 2 cloves by hand and 5 on the cutting board or in the mixer; 6 cloves craft back into a bulb, so no
		// route makes garlic (dishes/ingredients #34).
		R.remove({ id: 'veggiesdelight:cloves_from_garlic' }, e)
		R.remove({ id: 'veggiesdelight:cutting/garlic_clove_from_cutting' }, e)
		R.remove({ id: 'sliceanddice:cutting/veggiesdelight/cutting/garlic_clove_from_cutting' }, e)
		R.remove({ id: 'veggiesdelight:integration/create/mixing/garlic_clove_from_mixing' }, e)
		R.shapeless(Item.of(fd.veggie_garlic_clove, 2), [i.garlic], e, 'cloves_from_garlic')
		R.fdCutting(i.garlic, i.any_knife, Item.of(fd.veggie_garlic_clove, 5), e, 'garlic_clove_from_cutting')
		R.createMixing(Item.of(fd.veggie_garlic_clove, 5), [i.garlic], e, 'garlic_clove_from_mixing')
		R.shapeless(i.garlic, [Item.of(fd.veggie_garlic_clove, 6)], e, 'garlic_from_cloves')

		//######################### Juices #########################
		// Fluids like chorus juice (development/creativeDelight/src/main/resources/kubejs_startup/creativedelight/fluids.js; feature_writeup/veggies_delight.md 4.9). Pot: Veggies
		// Delight's pot recipes removed: pot and Kettle follow the drink rules (creativedelight/drinks.js, food/drinks #15).
		// Create mixer, heated: Veggies Delight's pot inputs + 250 mB water -> 250 mB; spout, drain and IE Bottling Machine at
		// 250 mB.
		;[
			['carrot_juice', [fd.veggie_carrot, fd.veggie_carrot, i.any_sweetener_drink]],
			['dandelion_juice', [fd.veggie_dandelion_leaf, fd.veggie_dandelion_leaf, i.sugar_cane]],
			['turnip_water', [fd.veggie_turnip, fd.veggie_turnip, i.any_sweetener_drink]],
		].forEach(j => {
			var item = i[j[0]], fluid = f[j[0]]
			R.remove({ id: 'veggiesdelight:cooking/' + j[0] }, e)
			R.createMixing(Fluid.of(fluid, 250), j[1].concat([Fluid.of(f.water, 250)]), e, j[0], 'heated')
			R.createFilling(item, [i.glass_bottle, Fluid.of(fluid, 250)], e, j[0])
			R.createEmptying([i.glass_bottle, Fluid.of(fluid, 250)], item, e, j[0])
			R.ieBottling(item, f['t_' + j[0]], i.glass_bottle, e, undefined, 250)
		})

		//######################### Cauliflower bread (oven, baking sheet) #########################
		// Dough baked with the cauliflower, not raw wheat crafted into bread (veggies_delight.md 4.7). Its garlic bread
		// starts from baked bread and keeps its grid recipe. Slot counts and bakeware as the pack's baking.js.
		var n = (id, count) => ({ id: id, count: count })
		var SHEET = { exp: 0.1, time: 200, tool: i.t_bakeware_baking_sheet }
		R.remove({ id: 'veggiesdelight:cauliflower_bread' }, e)
		R.ceBaking([i.any_dough, n(fd.veggie_cauliflower, 2)], Item.of(fd.grain_cauliflower_bread, 1), e, 'cauliflower_bread', SHEET)

		//######################### Mhadjeb removed #########################
		// Both items are in removed_items.js (TODO dishes/meals #32); their recipes, the Vintage cheese variant included.
		R.remove({ output: i.uncooked_mhadjeb }, e)
		R.remove({ output: i.mhadjeb }, e)

		//######################### Gnocchi #########################
		// Potato noodle is Gnocchi and potato noodles are Creamy Gnocchi (namechanges.js; TODO dishes/meals #33). Gnocchi:
		// the potato pot recipe as before, or 2 from sweet potato dough or potato dough on the board.
		// Creamy Gnocchi: milk, 2 gnocchi and onion, garlic or pickled onion; Vintage's cheese variant stays.
		R.fdCutting(fd.dough_sweet_potato, i.any_knife, Item.of(fd.grain_potato_noodle, 2), e, 'gnocchi_from_sweet_potato_dough')
		// Potato Dough (TODO dishes/ingredients #27; item: CD startup creativedelight/produce.js): the sweet potato dough's
		// two grid recipes with potatoes (2 potatoes + wheat flour + egg or water bucket -> 3), cut into 2 gnocchi
		R.shapeless(Item.of(fd.dough_potato, 3), [i.potato, i.potato, i.flour, i.eggs], e, 'potato_dough_from_eggs')
		R.shapeless(Item.of(fd.dough_potato, 3), [i.potato, i.potato, i.flour, R.tagFilled(i.t_buckets_water) ? i.t_buckets_water : i.water_bucket], e, 'potato_dough_from_water')
		R.fdCutting(fd.dough_potato, i.any_knife, Item.of(fd.grain_potato_noodle, 2), e, 'gnocchi_from_potato_dough')
		R.remove({ id: 'veggiesdelight:cooking/potato_noodles' }, e)
		R.fdCooking([i.milk, fd.grain_potato_noodle, fd.grain_potato_noodle, [i.onion, i.t_crops_garlic, fd.veggie_pickled_onion]], fd.dish_potato_noodles, e,
			'creamy_gnocchi', 1.0, 200, i.bowl)

		var F = global.CD.food(e)
		var VD_COOKED_MEAT = [i.cooked_beef, i.cooked_chicken, i.cooked_mutton]

		//######################### Zucchini quiche ######################### Quiche (merges/dishes #8, owner): baking type,
		// oven only with a pie tin, no plating, as Brewin's quiche (brewinandchewin/recipes.js): pie crust + cheese wedge +
		// milk + egg + 2 roasted zucchini. VD's two recipes go. Was: 3 roasted zucchini + a cooked meat + milk or any cheese
		// on a crust in the grid, or the assembly.
		R.remove({ id: 'veggiesdelight:zucchini_quiche' }, e)
		R.remove({ id: 'veggiesdelight:compat/vintagedelight/zucchini_quiche' }, e)
		R.ceBaking([fd.dough_pie_crust, i.t_cheese_wedge, i.milk, i.eggs, n(fd.veggie_cooked_zucchini, 2)], fd.dish_zucchini_quiche, e,
			'zucchini_quiche', { exp: 0.1, time: 200, tool: i.t_bakeware_pie_tin })

		//######################### Vegan pizza ######################### Pizza family rule (food_families.md
		// `pizza/whole`; owner, creativedelight/members #20, #30 R5): base row any dough, tomato sauce, any dough;
		// toppings above (VD's own: bell pepper, a vegetable, onion). One shaped recipe (manual only) plus one assembly
		// on the dough.
		R.remove({ id: 'veggiesdelight:vegan_pizza' }, e)
		R.shaped(fd.dish_vegan_pizza, ['abc', 'xOx'], { a: i.any_bell_pepper, b: i.vegetables, c: i.onion, x: i.any_dough, O: fd.sauce_tomato },
			e, 'vegan_pizza_manual_only')
		F.assemble(i.any_dough, [fd.sauce_tomato, i.any_dough, i.any_bell_pepper, i.vegetables, i.onion], fd.dish_vegan_pizza)

		//######################### Stuffed zucchini #########################
		// Stuffed family rule (food_families.md `stuffed`; creativedelight/members #30 R6): both VD stuffed zucchinis are one
		// family, crafting (cooking.js, heatless) plus one assembly on the roasted zucchini, as the Stuffed Potato. The boat:
		// meat, then milk (as the stuffed potato). The bowl: 2 more roasted zucchini, meat, tomato sauce (its bowl is the dish's).
		F.assemble(fd.veggie_cooked_zucchini, [VD_COOKED_MEAT, { fill: R.createFluidTag(f.t_milk, 250) }], fd.dish_stuffed_zucchini_boat)
		F.assemble(fd.veggie_cooked_zucchini, [fd.veggie_cooked_zucchini, fd.veggie_cooked_zucchini, VD_COOKED_MEAT, fd.sauce_tomato], fd.dish_stuffed_zucchinis)

		//######################### Veggie patty #########################
		// Patty family (creativedelight/members #30 R11): the raw patty cooks by the cooking trio like any cooked cut piece
		// (VD's own furnace, smoker and campfire recipes are replaced by the family's).
		F.veggieCook(fd.veggie_vegetarian_patty, fd.veggie_cooked_vegetarian_patty)
		// Miner's Delight's cave carrot (dishes/ingredients #43): cut for 2 raw patties, the baked one for 2 cooked ones
		if (global.CD.on('miners_delight')) {
			R.fdCutting(i.cave_carrot, i.any_knife, Item.of(fd.veggie_vegetarian_patty, 2), e, 'raw_veggie_patty_from_cave_carrot')
			R.fdCutting(i.baked_cave_carrot, i.any_knife, Item.of(fd.veggie_cooked_vegetarian_patty, 2), e, 'cooked_veggie_patty_from_baked_cave_carrot')
		}
		// Burger rule (creativedelight/recipes.js): shaped, toppings on top, patty in the middle, bread at the bottom,
		// plus one assembly. Started on the patty, as the egg burger: assemblies on bread need a first step of their own.
		R.remove({ id: 'veggiesdelight:vegetarian_burger' }, e)
		// The patty slot takes tofu too (#creativedelight:veggie_patty, TODO dishes/ingredients #17; creativedelight/patties.js)
		F.burgerAssemble(['C T', ' P ', ' B '], { C: i.cabbage, T: i.tomato, P: i.t_veggie_patty, B: i.t_bread },
			fd.sandwich_burger_vegetarian, [i.cabbage, i.tomato, i.t_bread], i.t_veggie_patty)
		// VD's shapeless More Delight burgers on its patty go; the patty is in their shaped recipes and assemblies instead
		;['simple_hamburger', 'hamburger_with_egg', 'loaded_hamburger'].forEach(b =>
			R.remove({ id: 'veggiesdelight:compat/moredelight/' + b }, e))

		//######################### Turnip mutton skewer #########################
		// Raw skewer, cooking, heatless craft and assembly: barbequesdelight/skewers.js (F.skewer, plan_meals_rolls_bbq.md C4)

		//######################### Stuffed Bell Peppers removed #########################
		// The feast and its serving are in removedItems (veggies_items.js; TODO merges/dishes #3, M3); Rustic's stay.
		R.remove({ output: fd.feast_stuffed_bellpeppers }, e)
		R.remove({ output: i.stuffed_bellpepper }, e)

		//######################### Sweet potato dough ######################### Dough-for-bread rule (owner, TODO
		// baking/baked-goods #17, #31): like every plain dough it bakes into bread only in the oven on a baking sheet
		// (#forge:dough, farmersdelight/recipes.js); VD's furnace, smoker and campfire bread go.
		;['smelting', 'smoking', 'campfire_cooking'].forEach(t => R.remove({ id: 'veggiesdelight:bread_from_' + t }, e))

		//######################### Mashed Sweet Potatoes #########################
		// Mashed family (TODO merges/dishes #2, M2): Veggies Delight's is Mashed Sweet Potatoes (client.js) and takes only
		// sweet potatoes or their slices; More Delight's Mashed Potatoes the potatoes (moredelight/recipes.js). One set:
		// Cooking Pot 2 of the type + milk, in a bowl; by hand 3 baked of the type + milk + bowl (cooking.js). VD's pot recipe
		// (sweet potato + potato + milk) and its Vintage cheese version go.
		R.remove({ id: 'veggiesdelight:cooking/mashed_potatoes' }, e)
		R.remove({ id: 'veggiesdelight:compat/vintagedelight/cooking/mashed_potatoes' }, e)
		var sweetMash = [fd.veggie_sweet_potato, fd.veggie_slice_sweet_potato]
		R.fdCooking([sweetMash, sweetMash, i.milk], fd.dish_mashed_potatoes_veggiesdelight, e, 'mashed_sweet_potatoes', 1.0, 200, i.bowl)

		//######################### Sliced sweet potato #########################
		// A sweet potato cuts into 3 (TODO dishes/ingredients #26; the item: kubejs_startup/veggiesdelight/veggies_items.js),
		// as a potato into 3 Rustic Delight potato slices (rusticdelight/recipes.js). Slice & Dice's slicer copies the
		// cutting board recipe.
		R.fdCutting(fd.veggie_sweet_potato, i.any_knife, Item.of(fd.veggie_slice_sweet_potato, 3), e, 'sliced_sweet_potato')
	})
})
