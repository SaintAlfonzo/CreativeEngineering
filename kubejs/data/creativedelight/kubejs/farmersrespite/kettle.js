// requires: creativedelight
// requires: farmersrespite
// Farmer's Respite Kettle recipes in the tank format (feature_writeup/farmers_respite.md 2.1, K8 to K10). Non-member
// file: recipe ids are creativedelight:<type>/<suffix> (global.CD.recipes). Needs Creative Delight's Kettle patch
// (mixin.farmersrespite): every brew names its base fluid, uses one 250 mB unit of it from the tank and makes one
// result. Brew time: Creative Delight [cooking] kettleBrewTicks (default 600 = 30 s; frBrewing writes no time); 2.0 read `brewingtime`, the recipes wrote
// `cookingtime`, so 2.0 also fell back to 200.
//
// 1. Every live Kettle recipe from the mods is rewritten: plain teas and juices on water; long and strong tiers on
//    the drink's fluid plus milk or honey; recipes that took milk (an ingredient or a milk-bottle container) on milk.
// 2. New Kettle drinks: Rustic Delight's coffees. The juice, tea and coffee rules (food/drinks #15) add the rest in
//    creativedelight/drinks.js.
// 3. Spout / Item Drain pairs (glass bottle <-> 250 mB) for the Kettle drinks that had none; the Kettle reads these
//    pairs to pour and bottle its tank.
ServerEvents.recipes(e => {
	if (!global.CD) return

	var i = global.item
	var f = global.fluid
	var R = global.NCH.forPack('creativedelight')
	// Any milk in the tank (plan_wood_bucket_batch_1121.md R11): cow, goat or nut milk, in one recipe (frBrewing)
	var MILKS = [f.milk, f.goat_milk, f.nut_milk]
	var kettle = (removeId, input, output, id, base, opts) => {
		if (removeId) R.remove({ id: removeId }, e)
		R.frBrewing(input, output, e, id, Object.assign({ base: base }, opts || {}))
	}

	global.CD.recipes(() => {

		//######################### 1. Farmer's Respite's own #########################
		// The three coffees are purged (item_merges.md 2.8); gambler's tea is rusticdelight/coffee_merge.js's.
		kettle('farmersrespite:brewing/black_tea', [i.black_tea_leaves, i.black_tea_leaves], i.black_tea, 'black_tea', f.water)
		kettle('farmersrespite:brewing/green_tea', [i.green_tea_leaves, i.green_tea_leaves], i.green_tea, 'green_tea', f.water)
		kettle('farmersrespite:brewing/yellow_tea', [i.yellow_tea_leaves, i.yellow_tea_leaves], i.yellow_tea, 'yellow_tea', f.water)
		kettle('farmersrespite:brewing/rose_hip_tea', [i.rose_hips, i.rose_hips], i.rose_hip_tea, 'rose_hip_tea', f.water)
		// dandelion tea and melon juice: the drink rules (creativedelight/drinks.js, food/drinks #15)
		kettle('farmersrespite:brewing/purulent_tea', [i.nether_wart, i.fermented_spider_eye], i.purulent_tea, 'purulent_tea', f.water)
		kettle('farmersrespite:brewing/apple_cider', [i.apple, i.any_sweetener_drink], i.farmersdelight_apple_cider, 'apple_cider', f.water)
		// 2.0 used a milk bottle as the container; the milk is now the base and the cocoa is bottled in glass
		kettle('farmersrespite:brewing/hot_cocoa', [i.cocoa_beans, i.any_sweetener_drink], i.hot_cocoa, 'hot_cocoa', MILKS)

		// Tiers: [tier item, base fluid] per drink. Long: + milk. Strong: + honey bottle (its bottle goes to the
		// leftover slots).
		// G5 begin: LONG, STRONG and the rows below reach NCH only (frBrewing through kettle, which checks the base fluid too)
		var LONG = [
			[i.long_black_tea, f.black_tea], [i.long_green_tea, f.green_tea], [i.long_yellow_tea, f.yellow_tea],
			[i.long_rose_hip_tea, f.rose_hip_tea], [i.long_dandelion_tea, f.dandelion_tea], [i.long_purulent_tea, f.purulent_tea],
			[i.long_gamblers_tea, f.gamblers_tea], [i.long_apple_cider, f.apple_cider],
		]
		var STRONG = [
			[i.strong_black_tea, f.black_tea], [i.strong_green_tea, f.green_tea], [i.strong_yellow_tea, f.yellow_tea],
			[i.strong_rose_hip_tea, f.rose_hip_tea], [i.strong_purulent_tea, f.purulent_tea], [i.strong_gamblers_tea, f.gamblers_tea],
			[i.strong_apple_cider, f.apple_cider], [i.strong_hot_cocoa, f.cck_hot_cocoa], [i.strong_melon_juice, f.melon_juice],
		]
		// G5 end
		LONG.forEach(t => {
			var id = t[0].split(':')[1]
			kettle('farmersrespite:brewing/' + id, [i.milk], t[0], id, t[1])
		})
		STRONG.forEach(t => {
			var id = t[0].split(':')[1]
			kettle('farmersrespite:brewing/' + id, [i.honey_bottle], t[0], id, t[1])
		})

		//######################### 1. Other mods' #########################
		// Builder's Tea, two ways as before: Central Kitchen's (tea leaves + milk on water; one bottle, as every brew: drinks #25) and Delightful's
		// (tea leaves + leaves, milk-bottle container -> milk base)
		// G5 begin: kettle rows (NCH frBrewing; the remove ids are recipe ids)
		kettle('create_central_kitchen:brewing/builders_tea', [i.t_respite_tea_leaves, i.milk], i.builders_tea, 'builders_tea', f.water)
		kettle('create:fr/tea', [i.t_tea_leaves, i.t_leaves], i.builders_tea, 'builders_tea_from_leaves', MILKS)
		// lavender tea: the drink rules (creativedelight/drinks.js)
		// matcha latte: honey is any sugar-like (food/drinks #15)
		kettle('delightful:food/kettle/matcha_latte', [i.matcha, i.any_sweetener_drink], i.matcha_latte, 'matcha_latte', MILKS)
		// the pack's berry latte (TODO food/drinks #5): berries on the Matcha Latte in the tank
		kettle(null, [i.t_fruits_berries], i.berry_matcha_latte, 'berry_matcha_latte', f.matcha_latte)
		kettle('ends_delight:brewing/chorus_flower_tea', [i.ghast_tear, i.dried_chorus_flower], i.chorus_flower_tea, 'chorus_flower_tea', f.water)
		// chorus fruit, its grain or a dried chorus flower (food/drinks #15)
		kettle('ends_delight:brewing/chorus_fruit_milk_tea', [[i.chorus_fruit, i.chorus_fruit_grain, i.dried_chorus_flower]], i.chorus_fruit_milk_tea, 'chorus_fruit_milk_tea', MILKS)
		kettle('ends_delight:brewing/bubble_tea', [i.ender_pearl_grain], i.bubble_tea, 'bubble_tea', f.chorus_fruit_milk_tea)
		// G5 end

		//######################### 2. Rustic Delight's coffees #########################
		// Coffee from roasted beans on water, the rest from the Coffee or Milk Coffee in the tank (as the grid
		// recipes build on Coffee). Rustic's pot and grid recipes stay. Upstream's 2.1-format Kettle coffee (a fluid
		// result) can't load on 2.0 and is replaced here.
		if (global.CD.on('rusticdelight')) {
			R.remove({ id: 'rusticdelight:brewing/coffee' }, e)
			kettle(null, [i.roasted_coffee_beans, i.roasted_coffee_beans], i.coffee, 'coffee', f.water)
			kettle(null, [i.milk], i.milk_coffee, 'milk_coffee', f.coffee) // G5
			kettle(null, [i.roasted_coffee_beans, i.roasted_coffee_beans], i.dark_coffee, 'dark_coffee', f.coffee) // G5
			kettle(null, [i.honey_bottle], i.honey_coffee, 'honey_coffee', f.milk_coffee)
			kettle(null, [i.t_coffee_chocolate], i.chocolate_coffee, 'chocolate_coffee', f.milk_coffee)
			kettle(null, [i.t_syrup], i.syrup_coffee, 'syrup_coffee', f.milk_coffee)
			kettle(null, [i.t_coffee_pumpkin], i.pumpkin_coffee, 'pumpkin_coffee', f.milk_coffee)
			kettle(null, [i.t_cherry_blossom], i.cherry_blossom_coffee, 'cherry_blossom_coffee', f.milk_coffee)
		}

		//######################### 2. The same file adds the flavored coffees straight from the plain coffee tank
		// (milk + additive in one brew).

		//######################### 2. Milk drinks and fruit juices that had no Kettle recipe (drinks #25) #########################
		// Smoothies, milkshakes from ice cream and sodas stay out of the Kettle (ruling B56): cold drinks.
		// Milk drinks: one flavor and a sugar-like on milk. Hot Chocolate takes a chocolate bar and Chocolate Milk cocoa
		// powder, since cocoa beans and sugar are the Hot Cocoa above.
		// G5 begin: kettle hands each row to NCH frBrewing, which skips absent mods
		if (global.has('quarkdelight')) kettle(null, [i.bottled_cloud, i.cocoa_beans], i.cloud_latte, 'cloud_latte', MILKS, { container: i.bottled_cloud })
		if (global.has('corn_delight')) kettle(null, [i.t_crops_corn, i.any_sweetener_drink], i.creamy_corn_drink, 'creamy_corn_drink', MILKS)
		if (global.has('fruitsdelight')) kettle(null, [i.t_fruits_mango, i.any_sweetener_drink], i.mango_milkshake, 'mango_milkshake', MILKS)
		if (global.has('create_confectionery')) {
			kettle(null, [i.t_bars_chocolate, i.any_sweetener_drink], i.hot_chocolate_bottle, 'hot_chocolate_bottle', MILKS)
			kettle(null, [i.marshmallow], i.soothing_hot_chocolate, 'soothing_hot_chocolate', f.hot_chocolate)
			if (global.has('hearthandharvest'))
				kettle(null, [i.cocoa_powder, i.any_sweetener_drink], i.chocolate_milk_bottle, 'chocolate_milk_bottle', MILKS)
		}
		if (global.has('vintagedelight')) kettle(null, [i.peanut, i.any_sweetener_drink], i.nut_milk_bottle, 'nut_milk_bottle', f.water)
		// Hearth and Harvest's and Vinery's juices: 2 fruit on water, the juice rule (creativedelight/drinks.js). The Apple
		// Press recipes (1 fruit) stay.
		if (global.has('hearthandharvest')) [['blueberry', i.blueberry, i.blueberry_juice], ['cherry', i.cherry, i.cherry_juice],
			['glow_berry', i.glow_berries, i.glow_berry_juice], ['raspberry', i.t_fruits_raspberries, i.raspberry_juice],
			['sweet_berry', i.sweet_berries, i.sweet_berry_juice]].forEach(j => kettle(null, [j[1], j[1]], j[2], j[0] + '_juice', f.water))
		if (global.has('vinery')) kettle(null, [i.apple, i.apple], i.apple_juice, 'apple_juice', f.water)
		// G5 end

		//######################### 3. Spout and Item Drain pairs #########################
		// G5 begin: BOTTLES only reaches R.createBottle
		var BOTTLES = [
			[i.lavender_tea, f.lavender_tea], [i.matcha_latte, f.matcha_latte], [i.berry_matcha_latte, f.berry_matcha_latte],
		]
		if (global.CD.on('rusticdelight')) {
			BOTTLES.push([i.coffee, f.coffee], [i.milk_coffee, f.milk_coffee], [i.honey_coffee, f.honey_coffee],
				[i.chocolate_coffee, f.chocolate_coffee], [i.dark_coffee, f.dark_coffee], [i.syrup_coffee, f.syrup_coffee],
				[i.pumpkin_coffee, f.pumpkin_coffee], [i.cherry_blossom_coffee, f.cherry_blossom_coffee])
		}
		// G5 end
		BOTTLES.forEach(b => R.createBottle(b[0], b[1], e, b[0].split(':')[1]))
	})
})
