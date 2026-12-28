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

		// Its Turtle Egg Sandwich: creativedelight/sandwiches.js

		//######################### Gelatin #########################
		// One Gelatin (dishes/ingredients #30, sweeteners-and-syrups #2), from the Cooking Pot: slime ball, bone meal, sugar.
		// The Bone Gelatin bottle merges into it (swaps/merges_hostiledelight.json), so its craft and the smoking of it go.
		// Jello takes it in place of the slime ball: vintagedelight/jams.js, fruitsdelight/recipes.js.
		R.remove({ id: 'hostiledelight:bonegrecp' }, e)
		R.remove({ id: 'hostiledelight:refinedgrecp' }, e)
		R.fdCooking([i.slime, i.bonemeal, i.any_sugar], i.refinedgelatin, e, 'gelatin', 0.35, 200)

		//######################### Slime Syrup #########################
		// The pot gives 2 from the craft's ingredients (mod-additions #51); the craft stays at 1
		R.fdCooking([i.candiedslime, i.candiedslime, i.honey_bottle], Item.of(i.silmesyrup, 2), e, 'slime_syrup', 0.35, 200)

		//######################### Candied Salad, Spiked Tartare #########################
		// Any green in place of the ferns (dishes/meals #15)
		R.replaceInput({ id: 'hostiledelight:csaladrecp' }, i.fern, i.t_greens, e)
		// Cactus flesh or steak in place of the cactus block, and the fillet in place of the ground guardian
		R.remove({ id: 'hostiledelight:gtartarerecp' }, e)
		R.shapeless(i.guardiantartar, [i.guardianfillet, i.guardianfillet, global.has('delightful') ? [i.t_crops_cactus, i.cactus_steak] : i.cactus,
			i.bowl], e, 'spiked_tartare')

		//######################### Guardian Roll ######################### (mod-additions #50) Hostile's two roll recipes
		// do not parse (shapeless with a pattern's keys): 2 from the craft and the assembly, as the other
		// two-slice rolls
		R.shapeless(Item.of(i.guardianroll, 2), [i.guardianfillet, i.guardianfillet, i.cooked_rice], e, 'guardianroll')
		F.assemble(i.cooked_rice, [i.guardianfillet, i.guardianfillet], Item.of(i.guardianroll, 2))

		//######################### Blazing Sauce ######################### (mod-additions #45) Apple sauce and blaze powder
		// in a bowl; the pot gives the jar back. Without Vintage Delight upstream's blaze powder recipe stays.
		if (global.CD.on('vintagedelight')) {
			R.remove({ id: 'hostiledelight:ardentsaucerecp' }, e)
			R.fdCooking([i.apple_sauce_jar, i.blaze_powder, i.blaze_powder], i.ardentsauce, e, 'blazing_sauce', 0.35, 200, i.bowl)
		}

		//######################### Ice cubes ######################### (HTD-24) The ender and slime popsicles take ice
		// or ice cubes, as every other ice food (neapolitan/recipes.js): #forge:ice_cubes holds both.
		R.replaceInput([{ id: 'hostiledelight:enderpoprecp' }, { id: 'hostiledelight:slimepoprecp' }], i.ice, i.t_ice_cubes, e)

		//######################### Endermites, Ender Cream #########################
		// One endermite meat, Ender's Delight's Mite Crust (hostile-delight #1): the raw and cooked endermite merge into it
		// (swaps/merges_hostiledelight_endermite.json), so cooking one goes and the merge swaps the meat in Aurora Soup,
		// Glimmering Chowder, Mitey Meal, Ender Cream, Carrotmite and Ender Substance. The Crawling Cookie would then bake as
		// the Uncanny Cookie does (creativedelight/baking.js) and merges into it, so its craft goes too.
		if (global.CD.on('endersdelight')) {
			R.remove({ output: i.cookendermite }, e)
			R.remove({ output: i.mitecookie }, e)
		} else {
			F.cookieBake(i.rawendermite, i.mitecookie)
		}
		// Ender Substance takes the dragon's breath itself, not the Dragon Tonic brewed from it
		R.replaceInput({ id: 'hostiledelight:esubsrecp' }, i.dragontonic, i.dragon_breath, e)

		//######################### Upstream bugs ######################### B2: ppicklerecp outputs
		// `preapredseapickle` (typo).
		R.remove({ id: 'hostiledelight:ppicklerecp' }, e)

		//######################### Removed items ######################### Frozen Flesh (#44)
		R.remove({ id: 'hostiledelight:ffleshrecp' }, e)
		// The burger, sandwich, cookies, jelly and drinks (#44; startup hostile_items.js global.hostileRemovedItems), and the
		// crafts of the merged Guardian Ratty and Guardian Soup
		;(global.hostileRemovedItems || []).forEach(id => R.remove({ output: id }, e))
		R.remove({ id: 'hostiledelight:gpattyrecp' }, e)
		// The Dragon Tonic merges into the Dragon Brew, which only the keg makes (creativebrewing brewinandchewin/alcohol.js)
		R.remove({ id: 'hostiledelight:dtonicrecp' }, e)
		R.remove({ id: 'hostiledelight:gsouprecp' }, e)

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
