// requires: creativedelight
// requires: hostiledelight
// Hostile Delight recipe changes (feature_writeup/hostile_delight.md). Non-member file: recipe ids are
// creativedelight:<type>/<suffix> (global.CD.recipes).
ServerEvents.recipes(e => {
	if (!global.CD) return

	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {
		var F = global.CD.food(e)

		//######################### Bread ####################
		// Their sandwiches and burger took only vanilla bread; any bread works (creativedelight/bread_tags.js)
		R.replaceInput([{ id: 'hostiledelight:gburgerrecp' }, { id: 'hostiledelight:gsandrecp' }, { id: 'hostiledelight:teggsandrecp' }],
			i.minecraft_bread, i.t_bread, e)

		//######################### Ice cubes ######################### (HTD-24) The ender and slime popsicles take ice
		// or ice cubes, as every other ice food (neapolitan/recipes.js): #forge:ice_cubes holds both.
		R.replaceInput([{ id: 'hostiledelight:enderpoprecp' }, { id: 'hostiledelight:slimepoprecp' }], i.ice, i.t_ice_cubes, e)

		//######################### Upstream bugs ######################### B2: ppicklerecp outputs
		// `preapredseapickle` (typo).
		R.remove({ id: 'hostiledelight:ppicklerecp' }, e)

		//######################### Removed items ######################### Frozen Flesh (#44)
		R.remove({ id: 'hostiledelight:ffleshrecp' }, e)

		//######################### Ghast line removed ######################### (owner ruling, hostile-delight #9)
		// The tentacle and every food made from it (startup hostile_items.js global.hostileGhastItems): no recipe makes or
		// takes one. Ghast tears keep their other uses.
		;(global.hostileGhastItems || []).forEach(id => {
			R.remove({ output: id }, e)
			R.remove({ input: id }, e)
		})

		//######################### Cooking trio ######################### Plain cooked meat and eggs are made in all three
		// of smoker, furnace and campfire (food_families.md 3.1 `meat/cooked`, `meat/cooked_cut`, `egg/cooked`). The
		// family calls (CD.FOOD values) replace Hostile's smoker and furnace recipes (1 xp) with all three.
		F.meatCook(i.rottenham, i.cookedrottenham)
		F.eggCook(i.turtle_egg, i.friedturtleegg)

		//######################### Green Eggs and Ham ######################### (largecontent/mod-additions #49, D11)
		// Suspicious Bacon and Eggs, shown as Green Eggs and Ham: a sequenced assembly like Farmer's Delight's bacon and
		// eggs (farmersdelight/recipes.js), bowl + cooked rotten ham + fried turtle egg, twice. Hostile's shapeless
		// recipe stays, as Farmer's Delight's does.
		F.assemble(i.bowl, [i.cookedrottenham, i.friedturtleegg], i.suspiciousbaconandaggs, 2)
	})
})
