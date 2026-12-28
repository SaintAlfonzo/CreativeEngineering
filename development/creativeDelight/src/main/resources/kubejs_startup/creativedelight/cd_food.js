// priority: 999
// Creative Delight food family crafts: global.CD.food(e) (food_families.md 3.1, creative_delight.md 30). One call per
// food builds every recipe its family's rule asks for, so a rule change here reaches every member. Built on the
// global.NCH station helpers; call it inside global.CD.recipes so the ids are creativedelight:<type>/<suffix>.
//
//   var F = global.CD.food(e)
//   F.veggieSlice(i.cabbage, i.cabbage_leaf, 3)      every call is (input, output, ...): the input first
//
// A family call is authoritative for its food: before adding, it removes the recipes of the same stations that make
// that output from that input (cooking trio, cutting board), or every other recipe of the output (cakes, pies,
// cookies; muffins their pot recipes; tarts keep theirs), so calling it on a mod's food replaces the mod's own
// version instead of adding a duplicate. Recipes the pack and CD add themselves are never removed.
//
// Families and their calls:
//   cutting board   fruitSlice, veggieSlice, meatCut, fishSlice (input, output, count): knife, FAMILY count unless given
//                   pieSlice (whole, slice, count): board cut plus slices -> whole by hand (`<whole>_from_slices`)
//                   cultureCut (culture, meat, count): a meat culture is its own family; raw meat or fish, no bone meal
//   cooking trio    breadCook, fruitCook, veggieCook, meatCook, fishCook, eggCook (input, output): furnace, smoker and campfire
//   oven            cakeBake (flavor, cake, second)  baked base + frosting + 2 flavor (or flavor + second) by hand; raw base in the oven
//                   pieBake (flavor, pie, can)       crust + 3 flavor + 2 sweet; with a filling can key also the pot
//                                                     filling and crust + full can; plus pieAssemble
//                   pieAssemble (steps, pie, loops)  the sequenced assembly on a pie crust, 1 pie
//                   cheesecakeBake (flavor, cheesecake)  crust + 3 flavor + 1 sweet + a cheese or a milk (bottle or bucket)
//                   cookieBake (flavor, cookie, second)  cookie dough + 2 flavor (or flavor + second) -> 12
//                   muffinBake (fruit, muffin, second)  oven 4 on paper; no Cooking Pot route (the mod's pot recipe goes)
//                                                     plus a sequenced assembly on paper (4); flour or cornmeal
//                   brownieBake (inputs, tray)        one tray in the cake pan; the placed tray cuts into brownies
//                   tartBake (fruit, tart)            crust + fruit + egg + sugar + milk -> 2, baking sheet
//                   handPieBake (fillings, pie)       crust + fillings -> 1, baking sheet, oven only
//   heatless grid   mealCraft (inputs, meal)          a pot meal's grid route from cooked forms (`_cooked_manual_only`)
//                   soupCraft (inputs, soup)          the same with the bone broth added (it brings the bowl)
//                   saladCraft (inputs, salad)        raw parts with the bowl added (`_manual_only`)
//   hand food       sandwich (fillings, food, opts)   every sandwich and burger: two shaped crafts on one layout, a loaf in
//                                                     the bottom center or a slice or toast in the top and bottom center,
//                                                     plus one assembly (at the function)
//                   wrapAssemble (fillings, wrap, opts) the same layout with a tortilla in the bottom center, plus one assembly
//                   skewerAssemble (pattern, keys, food, steps, base): shaped by hand (`_manual_only`) plus one assembly
//                   on base (the stick unless given)
//                   skewer ({ raw, cooked, ... }): one whole skewer line, raw to cooked (below, at the function)
//                   assemble (base, steps, food, loops, tail): the sequenced assembly alone. A step is an ingredient
//                   or an array of choices (deploy), { fill: Fluid.of(...) or R.createFluidTag(...) } (spout) or { press: true } (press)
//   golden          goldenGild (food, golden, gold)   food in a ring of 8 gold; heated mixer + 6; Arc Furnace + 5
//                   goldenEnchant (golden, gilded) assembly: gold ingot, 125 mB liquid XP, press, 8 loops
//   oven parts      F.slot(id, count), F.ware.sheet / pie / cake / muffin / dish, F.SWEET for one-off oven recipes

global.CD.FOOD = {
	// Cutting board: pieces per whole when the call gives no count
	slice: { fruit: 4, veggie: 2, meat: 2, fish: 6, pie: 4, culture: 4 },
	// Fish slices also give a bone meal (a fish culture does not)
	fishBone: true,
	// Cooking trio per family: xp, furnace / smoker / campfire ticks (vanilla's cooked food)
	cook: {
		// bread: every dough into its loaf (breads-and-dough #3), Create's own bread times
		bread: { xp: 0.35, furnace: 200, smoker: 100, campfire: 600 },
		fruit: { xp: 0.35, furnace: 200, smoker: 100, campfire: 600 },
		veggie: { xp: 0.35, furnace: 200, smoker: 100, campfire: 600 },
		meat: { xp: 0.35, furnace: 200, smoker: 100, campfire: 600 },
		fish: { xp: 0.35, furnace: 200, smoker: 100, campfire: 600 },
		// eggs: no furnace (R13, plan_small_fixes_1116.md): the smoker and the campfire (so the skillet) cook them
		egg: { xp: 0.35, furnace: 0, smoker: 100, campfire: 600 },
	},
	// Oven: xp and ticks for every baked family; output counts
	bake: { exp: 0.1, time: 200 },
	cookies: 12, muffinsOven: 4, muffinsPaper: 6, tarts: 2,
	// Golden food: gold in the heated mixer and the Arc Furnace (the grid is a ring of 8)
	gold: { mixer: 6, arc: 4 },
	// Gilded (enchanted golden) food: sequenced assembly loops, each 1 gold ingot + this much liquid XP and a press
	// (owner, food.md 3.16)
	gilded: { loops: 8, xp: 125 },
}

// Food id suffix -> output. Made here, not at the first call: an object made during a server load keeps that load in memory
global.CD._foodIds = {}

global.CD.food = function (e) {
	var R = global.NCH.forPack('creativedelight')
	var i = global.item
	var V = global.CD.FOOD
	var n = (id, count) => ({ id: id, count: count })
	var ware = {
		sheet: { exp: V.bake.exp, time: V.bake.time, tool: i.t_bakeware_baking_sheet },
		pie: { exp: V.bake.exp, time: V.bake.time, tool: i.t_bakeware_pie_tin },
		cake: { exp: V.bake.exp, time: V.bake.time, tool: i.t_bakeware_cake_pan },
		muffin: { exp: V.bake.exp, time: V.bake.time, tool: i.t_bakeware_muffin_tin, container: i.paper },
		dish: { exp: V.bake.exp, time: V.bake.time, tool: i.t_bakeware_baking_dish },   // glass baking dish (baking/baked-goods #30)
	}
	var SWEET = i.any_sweetener   // one sweet slot: any sweetener (sugar, powdered sugar, honey bottle, honeycomb)
	// Recipes the pack and CD add themselves are never swept by a family's removal
	var OURS = [{ mod: 'creativeengineering' }, { mod: 'creativedelight' }]

	var idOf = v => String(R._resolveIdCount(v).id || '').replace(/^#/, '')
	var pathOf = v => { var id = idOf(v); return id.indexOf(':') >= 0 ? id.split(':')[1] : id }
	// Id suffix from the output's path; a second food with the same path (another mod's) gets its namespace in front
	// (kept across reloads: the same path maps to the same id every time)
	var suffix = (output, tail) => {
		var id = idOf(output), s = pathOf(output) + tail
		var seen = global.CD._foodIds[s]
		if (seen && seen !== id) s = id.split(':')[0] + '_' + s
		global.CD._foodIds[s] = id
		return s
	}
	// Incomplete item key: the global.item key whose id is the output's (transition_items.js keys by it)
	var incKey = output => {
		var id = idOf(output), path = pathOf(output)
		var tries = [path, path.replace(/_block$/, '')]
		for (var t = 0; t < tries.length; t++) if (R.INCOMPLETE[tries[t]]) return tries[t]
		for (var k in R.INCOMPLETE) if (String(i[k]) === id) return k
		return path
	}

	var F = {
		slot: n, ware: ware, SWEET: SWEET, FAMILY: V,

		//######################### Cutting board #########################
		_board(family, input, output, count, extra) {
			var outs = [Item.of(output, count == null ? V.slice[family] : count)].concat(extra || [])
			R.remove({ type: 'farmersdelight:cutting', input: input, output: output }, e)
			R.fdCutting(input, i.any_knife, outs, e, suffix(output, '_from_' + pathOf(input)))
		},
		fruitSlice(input, output, count) { F._board('fruit', input, output, count) },
		veggieSlice(input, output, count) { F._board('veggie', input, output, count) },
		meatCut(input, output, count) { F._board('meat', input, output, count) },
		fishSlice(input, output, count) { F._board('fish', input, output, count, V.fishBone ? [i.bonemeal] : []) },
		cultureCut(input, output, count) { F._board('culture', input, output, count) },
		pieSlice(whole, slice, count) {
			var c = count == null ? V.slice.pie : count
			F._board('pie', whole, slice, c)
			R.remove({ type: 'minecraft:crafting_shapeless', input: slice, output: whole, not: OURS }, e)
			var slices = []
			for (var s = 0; s < c; s++) slices.push(slice)
			R.shapeless(whole, slices, e, suffix(whole, '_from_slices'))
		},

		//######################### Cooking trio #########################
		_cook(family, input, output) {
			var c = V.cook[family]
			var inputs = Array.isArray(input) ? input : [input]   // a list is one recipe that takes any of them
			;['minecraft:smelting', 'minecraft:smoking', 'minecraft:campfire_cooking'].forEach(t =>
				inputs.forEach(one => R.remove({ type: t, input: one, output: output, not: OURS }, e)))
			var s = suffix(output, Array.isArray(input) ? '' : '_from_' + pathOf(input))
			if (c.furnace) R.smelting(output, input, e, s, c.xp, c.furnace) // furnace 0 = smoker and campfire only (eggs)
			R.smoking(output, input, e, s, c.xp, c.smoker)
			R.campfireCooking(output, input, e, s, c.xp, c.campfire)
		},
		breadCook(input, output) { F._cook('bread', input, output) },
		fruitCook(input, output) { F._cook('fruit', input, output) },
		veggieCook(input, output) { F._cook('veggie', input, output) },
		meatCook(input, output) { F._cook('meat', input, output) },
		fishCook(input, output) { F._cook('fish', input, output) },
		eggCook(input, output) { F._cook('egg', input, output) },

		//######################### Oven #########################
		// Every other recipe of the output goes; slices -> whole stays
		_sweep(output) { R.remove({ output: output, not: [{ id: /_from_slices$/ }].concat(OURS) }, e) },
		cakeBake(flavour, output, second) {
			F._sweep(output)
			var s = suffix(output, '')
			R.shapeless(output, [i.cake_base_baked, i.frosting].concat(second ? [flavour, second] : [Item.of(flavour, 2)]), e,
				s + '_manual_only')
			R.ceBaking([i.cake_base, i.frosting].concat(second ? [flavour, second] : [n(flavour, 2)]), Item.of(output, 1), e, s,
				ware.cake)
		},
		// can: the filling can's global.item key (its can json's "pie"), or nothing for a pie with no can
		// steps, loops: another assembly than the oven's parts one by one (the chorus pie's)
		pieBake(flavour, output, can, steps, loops) {
			F._sweep(output)
			var s = suffix(output, '')
			R.ceBaking([i.pie_crust, n(flavour, 3), SWEET, SWEET], Item.of(output, 1), e, s, ware.pie)
			F.pieAssemble(steps || [flavour, flavour, flavour, SWEET, SWEET], output, loops)
			if (!can) return
			R.fdCooking([flavour, flavour, flavour, SWEET, SWEET], Item.of(i[can], 1), e, can + '_pot', V.bake.exp, V.bake.time, i.empty_can)
			R.ceBaking([i.pie_crust, i[can]], Item.of(output, 1), e, s + '_from_filling', ware.pie)
		},
		// The flavor goes on first: it tells the pies on one crust apart (tools/assembly_clash.py)
		pieAssemble(steps, output, loops) { F.assemble(i.pie_crust, steps, Item.of(output, 1), loops) },
		// Cheesecakes (Rustic Delight's three; owner ruling F4): a pie with a cheese wedge or slice, a milk bottle or a
		// milk bucket in one slot; one sweet so it fits the oven's 6 slots (crust, 3 flavor, sweet, cheese or milk).
		// Sweet Berry Cheesecake is the pack's Sweet Berry Pie and stays a plain pie.
		cheesecakeBake(flavour, output) {
			F._sweep(output)
			R.ceBaking([i.pie_crust, n(flavour, 3), SWEET, [i.any_cheese, i.t_cheese_wedge, i.t_milk_bottle, i.t_milk_buckets]],
				Item.of(output, 1), e, suffix(output, ''), ware.pie)
		},
		cookieBake(flavour, output, second) {
			F._sweep(output)
			var flavours = second ? [flavour, second] : [n(flavour, 2)]
			R.ceBaking([i.cookie_dough].concat(flavours), Item.of(output, V.cookies), e, suffix(output, ''), ware.sheet)
		},
		// Muffins bake in the oven only: the mod's Cooking Pot recipe goes and none replaces it (baking/baked-goods,
		// owner). Removing it also drops Slice & Dice's mixer copy, which is built from the loaded pot recipes.
		// Wheat flour or cornmeal (baking/baked-goods #2). The sequenced assembly on paper takes the oven's ingredients,
		// the milk as 250 mB of any milk, and gives 6 (owner; was the oven's 4).
		// second: a second fruit in place of the second of the two (orange cranberry, lemon poppy)
		// The assembly deploys the fruit first: Create runs the first assembly that fits the paper and the first step, so with
		// flour first only one muffin could be made (cooking-recipes #2, tools/assembly_clash.py)
		muffinBake(fruit, output, second) {
			var s = suffix(output, '')
			R.remove({ type: 'farmersdelight:cooking', output: output, not: OURS }, e)
			var fruits = second ? [fruit, second] : [n(fruit, 2)]
			R.ceBaking(fruits.concat([i.t_flour_or_cornmeal, i.t_milk_bottle, i.eggs, i.any_sweetener]), Item.of(output, V.muffinsOven), e, s, ware.muffin)
			var fl = global.fluid
			if (fl && fl.t_milk)
				F.assemble(i.paper, [fruit, i.t_flour_or_cornmeal, i.eggs, SWEET, second || fruit, { fill: R.createFluidTag(fl.t_milk, 250) }],
					Item.of(output, V.muffinsPaper))
		},
		// Brownie tray (dessert/brownie, baking/baked-goods #18): every other recipe of the tray goes; slices -> tray
		// stays. Cake pan; the placed tray is cut with a knife (board or world).
		brownieBake(inputs, output) {
			F._sweep(output)
			R.ceBaking(inputs, Item.of(output, 1), e, suffix(output, ''), ware.cake)
		},
		// A one-serving pie: every other recipe of it goes, as for whole pies. fillings: slots (F.slot for a count)
		handPieBake(fillings, output) {
			F._sweep(output)
			R.ceBaking([i.pie_crust].concat(fillings), Item.of(output, 1), e, suffix(output, ''), ware.sheet)
		},
		tartBake(fruit, output) {
			R.ceBaking([fruit, i.pie_crust, i.eggs, i.any_sweetener, i.t_milk_bottle], Item.of(output, V.tarts), e,
				suffix(output, ''), ware.sheet)
		},

		//######################### Heatless grid meals #########################
		// Heatless meal rule (farmersdelight/recipes.js "Meals"): the grid route from cooked forms, at least one more
		// main ingredient than the pot. _manual_only keeps Create's basin and mechanical crafter off it.
		// Returns the recipe, so a caller can add an ingredient action (nethersdelight/recipes.js consumes a bowl food whole).
		mealCraft(inputs, output) { return R.shapeless(output, inputs, e, suffix(output, '_cooked_manual_only')) },
		// The grid takes a Bone Broth bowl; the Create basin takes 250 mB of bone broth fluid and an empty bowl instead
		// (dishes/ingredients #36). No spout route: a soup has several ingredients.
		soupCraft(inputs, output) {
			R.shapeless(output, [i.bone_broth].concat(inputs), e, suffix(output, '_cooked_manual_only'))
			var fl = global.fluid
			if (fl.t_bone_broth && Platform.isLoaded('create'))
				R.createMixing(output, [R.createFluidTag(fl.t_bone_broth, 250), i.bowl].concat(inputs), e, suffix(output, '_bone_broth_mixing'))
		},
		saladCraft(inputs, output) { R.shapeless(output, inputs.concat([i.bowl]), e, suffix(output, '_manual_only')) },

		//######################### Hand food #########################
		// tail: goes in the id, for a food with a second assembly
		assemble(base, steps, output, loops, tail) {
			// The first step must tell the foods on one base apart (tools/assembly_clash.py): Create never looks past it
			if (!Platform.isLoaded('create')) return
			var key = incKey(output)
			var inc = R.incomplete(key)
			// A filling step for a fluid tag, as JSON: fluid tags are not bound yet on the first recipe load, so a kubejs-create
			// step with a tag reads as the empty fluid there and NCH skips the whole assembly (it came back after a /reload).
			var fillTag = fluid => JsonIO.parseRaw(JSON.stringify({
				type: 'create:filling',
				ingredients: [{ item: String(inc) }, { fluidTag: String(fluid.fluidTag), amount: Number(fluid.amount) }],
				results: [{ item: String(inc) }]
			}))
			var seq = steps.map(s => {
				// An array step is a choice of items (deploy). Test it first: arrays have Array.prototype.fill
				if (Array.isArray(s)) return e.recipes.create.deploying(inc, [inc, Ingredient.of(s)])
				if (s && s.press) return e.recipes.create.pressing(inc, inc)
				if (s && s.fill && s.fill.fluidTag) return fillTag(s.fill)
				if (s && s.fill) return e.recipes.create.filling(inc, [inc, s.fill])
				return e.recipes.create.deploying(inc, [inc, Ingredient.of(s)])
			})
			R.createSequencedAssembly(output, base, seq, [key], e, suffix(output, (tail || '') + '_sequenced_assembly'), loops || 1)
		},
		_shapedAssemble(pattern, keys, output, steps, base) {
			R.shaped(output, pattern, keys, e, suffix(output, '_manual_only'))
			F.assemble(base, steps, output)
		},
		skewerAssemble(pattern, keys, output, steps, base) { F._shapedAssemble(pattern, keys, output, steps, base || i.stick) },
		// One skewer line (skewer family, food_families.md; plan_meals_rolls_bbq.md C2), the ten Barbeque's Delight lines and
		// the eight pack skewers alike. o:
		//   raw, cooked      the raw (not edible) and cooked skewer
		//   skewering        { main, side } the Barbeque's Delight basin recipe (main / side: { id, count }, side null)
		//   rawInputs        or 1 to 3 raw ingredient groups, crafted by hand with the stick into the raw skewer
		//   grill            Grill ticks, both sides (Barbeque's Delight; skipped while its member is off)
		//   cookedInputs     1 to 3 cooked ingredient groups: the heatless craft straight to the cooked skewer
		//                    (`_from_cooked_manual_only`); none when no input has a cooked form (the raw craft would clash)
		//   steps            the cooked skewer's sequenced assembly on the stick (cooked ingredients, in order)
		//   rawSteps         the raw skewer's sequenced assembly on the stick (dishes/meals #57); default the basin's
		//                    inputs (main and side alternating, counts kept) or else rawInputs in order. false: none
		//   shape            'bbq' 5 A or 3 A + 2 B (the Barbeque's Delight lines), 'diagonal' one of each (default),
		//                    'shapeless' one of each, any layout
		//   stick            the stick item (default the stick; the Nether Skewer's is a blaze rod)
		// The furnace, smoker and campfire cook raw to cooked too (0.35 xp, the vanilla times); vanilla cooking keeps no
		// NBT, so only the Grill carries a raw skewer's seasonings over. Ids: raw path (basin, raw craft), cooked path
		// (grill), cooked path + _from_smelting / _from_smoking / _from_campfire / _from_cooked_manual_only, raw path +
		// _sequenced_assembly.
		skewer(o) {
			var stick = o.stick || i.stick
			var rawPath = pathOf(o.raw), cookedPath = pathOf(o.cooked)
			var craft = (output, inputs, id) => {
				var keys = { S: stick }, letters = ['A', 'B', 'C']
				inputs.forEach((x, n) => { keys[letters[n]] = x })
				if (o.shape === 'shapeless') return R.shapeless(output, inputs.concat([stick]), e, id)
				var pattern = o.shape === 'bbq'
					? (inputs.length === 1 ? [' AA', 'AAA', 'S  '] : [' AB', 'ABA', 'S  '])
					: (inputs.length === 1 ? ['  A', ' A ', 'S  '] : inputs.length === 2 ? ['  A', ' B ', 'S  '] : [' AB', ' C ', 'S  '])
				R.shaped(output, pattern, keys, e, id)
			}
			var bbq = global.CD.on('barbequesdelight')
			if (o.skewering && bbq) R.bbqSkewering(o.raw, o.skewering.main, o.skewering.side, e, rawPath)
			if (o.rawInputs) craft(o.raw, o.rawInputs, rawPath)
			if (o.grill && bbq) R.bbqGrilling(o.cooked, o.raw, o.grill, e, cookedPath)
			R.smelting(o.cooked, o.raw, e, cookedPath + '_from_smelting', 0.35)
			R.smoking(o.cooked, o.raw, e, cookedPath + '_from_smoking', 0.35)
			R.campfireCooking(o.cooked, o.raw, e, cookedPath + '_from_campfire', 0.35)
			if (o.cookedInputs) craft(o.cooked, o.cookedInputs, cookedPath + '_from_cooked_manual_only')
			if (o.steps) F.assemble(stick, o.steps, o.cooked)
			var rawSteps = o.rawSteps
			if (rawSteps === undefined && o.skewering) {
				var m = o.skewering.main, sd = o.skewering.side
				rawSteps = []
				for (var k = 0; k < Math.max(m.count, sd ? sd.count : 0); k++) {
					if (k < m.count) rawSteps.push(m.id)
					if (sd && k < sd.count) rawSteps.push(sd.id)
				}
			}
			if (rawSteps === undefined) rawSteps = o.rawInputs
			// Incomplete item keyed by the raw skewer's id path (cd_transition_items.js)
			if (rawSteps) F.assemble(stick, rawSteps, o.raw)
		},
		// The hand food layout (plan_food_farming.md 4.15 R6 to R10): the bread in the bottom center (and, with `top`, in the
		// top center too), the main filling in the middle, the rest in the middle row first, then the upper and the lower
		// corners. At most 7 fillings (a patty and 6). Empty outer rows and columns are left out.
		_layered(fillings, bread, top) {
			var at = [[1, 1], [1, 0], [1, 2], [0, 0], [0, 2], [2, 0], [2, 2]]
			if (fillings.length > at.length) throw new Error('hand food layout: ' + fillings.length + ' fillings, at most ' + at.length)
			var grid = [[' ', ' ', ' '], [' ', ' ', ' '], [' ', ' ', ' ']]
			var keys = { X: bread }
			grid[2][1] = 'X'
			if (top) grid[0][1] = 'X'
			fillings.forEach((filling, n) => {
				var letter = 'ABCDEFG'.charAt(n)
				keys[letter] = filling
				grid[at[n][0]][at[n][1]] = letter
			})
			var cols = [0, 1, 2].filter(c => grid.some(row => row[c] !== ' '))
			var pattern = grid.map(row => cols.map(c => row[c]).join('')).filter(line => line.trim() !== '')
			return { pattern: pattern, keys: keys }
		},
		// The fillings with number `first` (0 = the main one) in front, the rest in order
		_firstStep(fillings, first) {
			var k = first || 0
			return [fillings[k]].concat(fillings.filter((x, n) => n !== k))
		},
		// Sandwiches and burgers. fillings: the main one (patty, meat, egg) first, then the others in slot order. By hand
		// (`_manual_only`, `_slices_manual_only`): one loaf, or two slices or toast, on the same layout. One assembly. o:
		//   start   'loaf' (default) or 'slice': what the assembly starts on; from a slice it also ends on one
		//   first   number of the filling the assembly deploys first (default the main one). Create runs the first assembly
		//           whose base and first step match, so no two foods on the same start may share a first step
		//   steps   the whole filling part of the assembly, when it differs from the fillings
		//   made    the assembly's output, when it differs from the hand craft's
		//   tail    goes in the ids, for a food's second recipe set
		sandwich(fillings, output, o) {
			o = o || {}
			var tail = o.tail || ''
			var loaf = F._layered(fillings, i.t_sandwich_loaf, false)
			R.shaped(output, loaf.pattern, loaf.keys, e, suffix(output, tail + '_manual_only'))
			var sliced = R.tagFilled(i.t_bread_slices)   // More Delight's slice and toast
			if (sliced) {
				var slices = F._layered(fillings, i.t_bread_slices, true)
				R.shaped(output, slices.pattern, slices.keys, e, suffix(output, tail + '_slices_manual_only'))
			}
			var steps = o.steps || F._firstStep(fillings, o.first)
			if (o.start === 'slice' && sliced) F.assemble(i.t_bread_slices, steps.concat([i.t_bread_slices]), o.made || output, 1, tail)
			else F.assemble(i.t_sandwich_loaf, steps, o.made || output, 1, tail)
		},
		// Wraps: a tortilla only. o: first and tail as F.sandwich; assembly: false for a second hand recipe
		wrapAssemble(fillings, output, o) {
			o = o || {}
			var tail = o.tail || ''
			var wrap = F._layered(fillings, i.t_tortilla, false)
			R.shaped(output, wrap.pattern, wrap.keys, e, suffix(output, tail + '_manual_only'))
			if (o.assembly !== false) F.assemble(i.t_tortilla, F._firstStep(fillings, o.first), output, 1, tail)
		},

		//######################### Golden #########################
		// gold: the gold item or tag for this food (nuggets for a carrot, ingots for an apple)
		goldenGild(input, output, gold) {
			var s = pathOf(output)
			R.remove({ type: 'minecraft:crafting_shaped', output: output, not: OURS }, e)
			R.shaped(output, ['NNN', 'NCN', 'NNN'], { C: input, N: gold }, e, s)
			if (Platform.isLoaded('create'))
				R.createMixing(output, [input, Ingredient.of([gold]).withCount(V.gold.mixer)], e, s + '_gilding', 'heated')
			if (Platform.isLoaded('immersiveengineering')) {
				var add = []
				for (var g = 0; g < V.gold.arc; g++) add.push(gold)
				R.ieArcFurnace(output, input, e, s + '_arc_gilding', [], add)
			}
		},
		goldenEnchant(input, output) {
			if (!global.has(global.fluid.xp)) return
			F.assemble(input, [i.any_ingot_gold, { fill: Fluid.of(global.fluid.xp, V.gilded.xp) }, { press: true }], output, V.gilded.loops)
		},
	}
	// Rule G5 for the family calls (plan_cb_publish.md M2): a call naming an id whose mod is not loaded (and that no
	// other mod registers) is skipped whole and counted in NCH's per-mod summary, as an NCH call of its own would be.
	// With every mod loaded nothing is skipped. F.slot only builds a slot, so it is left as is.
	Object.keys(F).forEach(k => {
		var fn = F[k]
		if (k.charAt(0) === '_' || k === 'slot' || typeof fn !== 'function') return
		F[k] = function () {
			var ns = global.CD.absentIn(Array.prototype.slice.call(arguments))
			if (ns) {
				var counts = global.NCH._absentCounts
				counts[ns] = (counts[ns] || 0) + 1
				return undefined
			}
			return fn.apply(F, arguments)
		}
	})
	return F
}

// The first absent mod named in v (an id, an array or plain object of them, nested), or null. Absent: the id's mod is
// not loaded and the id is no registered item or fluid. Tags and strings without a colon (dict keys, patterns) never
// count; Java objects (Fluid.of, Item.of) are not looked into.
global.CD.absentIn = function (v, depth) {
	depth = depth || 0
	if (v === undefined || v === null || depth > 5) return null
	if (typeof v === 'string') {
		var colon = v.indexOf(':')
		if (colon < 0 || v.charAt(0) === '#') return null
		var ns = v.substring(0, colon)
		if (global.has.mod(ns) || Item.exists(v) || global.NCH._fluidExists(v)) return null
		return ns
	}
	var list = null
	if (Array.isArray(v)) list = v
	else if (typeof v === 'object' && typeof v.getClass !== 'function') list = Object.keys(v).map(k => v[k])
	if (!list) return null
	for (var n = 0; n < list.length; n++) {
		var hit = global.CD.absentIn(list[n], depth + 1)
		if (hit) return hit
	}
	return null
}

// Every food of the listed food families and their subfamilies, as item ids ('soup' takes soup/soup and soup/stew), from the
// generated family list (tools/food_families.py; food_families.md). Foods of a mod that is not loaded are left out.
global.CD.familyFoods = function (names) {
	var path = 'kubejs/generation_scripts/food/food_families.json', families = {}, out = {}
	try { families = JSON.parse(String(global.genText(path))).families } catch (err) {
		console.error('[food families] could not read ' + path + ': ' + err)
	}
	Object.keys(families).forEach(g => {
		if (!names.some(n => g === n || g.indexOf(n + '/') === 0)) return
		families[g].forEach(id => { if (Platform.isLoaded(String(id).split(':')[0])) out[id] = true })
	})
	return Object.keys(out)
}

// Fluid.of(id, amount), or the bare id when that fluid is absent (its mod is not loaded and no other mod registers it).
// Fluid.of of an unknown fluid gives the empty fluid, which NCH cannot tell from a real one; the bare id makes the NCH
// call it is passed to skip as absent (rule G5, plan_cb_publish.md M2). With every mod loaded it is Fluid.of.
global.CD.fluidOf = function (id, amount) {
	var s = String(id)
	var colon = s.indexOf(':')
	if (colon > 0 && s.charAt(0) !== '#' && !global.has.mod(s.substring(0, colon)) && !global.NCH._fluidExists(s)) return s
	return Fluid.of(id, amount)
}
