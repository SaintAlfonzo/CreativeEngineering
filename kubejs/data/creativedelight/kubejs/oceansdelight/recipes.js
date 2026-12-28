// requires: creativedelight
// requires: oceansdelight
// Ocean's Delight recipe changes (feature_writeup/ocean_delight.md). Creative Delight member script: recipe ids are
// creativedelight:<type>/<suffix> (global.CD.recipes).
ServerEvents.recipes(e => {
	if (!global.CD || !global.CD.on('oceansdelight')) return

	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {

		//######################### Bread ####################
		// Caviar toast is made on toast, not bread. Oceanic's Caesar salad merged into Veggies Delight's (TODO merges/dishes #6;
		// its recipe: veggiesdelight/cooking.js)
		R.remove({ id: 'oceanic_delight:caesar_salad' }, e)
		R.replaceInput({ id: 'oceanic_delight:caviar_toast' }, i.minecraft_bread, i.toast, e)

		//######################### Braised sea pickle #########################
		// Also from 2 Sea Pickle Slices (Oceanic's knife cut gives 2 a pickle) in place of the sea pickle
		// (dishes/pickles-and-ferments #4). Any mushroom, bowl, time and xp as Ocean's own recipe (creativedelight/meal_slots.js).
		if (global.CD.on('oceanic_delight'))
			R.fdCooking([i.sea_pickle_slices, i.sea_pickle_slices, i.mushrooms, i.mushrooms], i.braised_sea_pickle, e,
				'braised_sea_pickle_from_slices', 0.35, 200, i.bowl)

		// By hand (heatless meal rule: farmersdelight/recipes.js "Meals"): one sea pickle more than the pot
		R.shapeless(i.braised_sea_pickle, [i.sea_pickle, i.sea_pickle, i.mushrooms, i.mushrooms, i.bowl], e, 'braised_sea_pickle_cooked_manual_only')

		//######################### Guardian and fugu rolls #########################
		// 2 a craft (were 1), as the other two-slice rolls, and one assembly each on cooked rice (ocean-foods #5)
		var F = global.CD.food(e)
		;[['fugu_roll', i.fugu_slice], ['elder_guardian_roll', i.elder_guardian_slice]].forEach(r => {
			R.remove({ id: 'oceansdelight:food/' + r[0] }, e)
			R.shapeless(Item.of(i[r[0]], 2), [r[1], r[1], i.cooked_rice], e, r[0])
			F.assemble(i.cooked_rice, [r[1], r[1]], Item.of(i[r[0]], 2))
		})

		//######################### Pickled onion #########################
		// Nothing is cooked in these crafts, so a pickled onion does too (dishes/meals #29)
		// Squid and Pickles (dishes/meals #21): cooked calamari, any root vegetable, any pickled vegetable, any other vegetable
		// or onion, bowl (was cooked calamari, baked potato, a sea pickle, onion)
		if (global.CD.on('oceanic_delight')) {
			R.remove({ id: 'oceanic_delight:squid_and_pickles' }, e)
			R.shapeless(i.squid_and_pickles, [i.t_cooked_calamari, i.t_heatless_root_vegetables, i.t_pickled_veg, [i.vegetables, i.t_onion_any],
				i.bowl], e, 'squid_and_pickles')
			// Any salad leaf (dishes/meals #21; was cabbage)
			R.replaceInput({ id: 'oceanic_delight:squid_salad' }, i.cabbage, i.salad_ingredients, e)
		}
		R.replaceInput({ id: 'oceansdelight:cabbage_wrapped_elder_guardian' }, i.onion, i.t_onion_any, e)

		//######################### Seagrass salad #########################
		// 2 sea grass in place of 1 (creative_delight.md 34, creativedelight/members #24)
		R.remove({ id: 'oceansdelight:seagrass_salad' }, e)
		R.shapeless(i.seagrass_salad, [i.seagrass, i.seagrass, i.bowl], e, 'seagrass_salad')

		//######################### Guardian Shell #########################
		// dishes/ocean #11 (plan_owner_rows_1120.md R6, D12): a guardian drops the Guardian Shell (Ocean's whole guardian,
		// renamed; oceansdelight/loot.js). Cutting it gives 1 to 3 of Hostile Delight's raw guardian fillets (one sure,
		// two at 50%) and a 30% Prismarine Shard, in place of Ocean's guardian tail and bone meal. Ocean's guardian tail
		// and cooked tail merge onto Hostile's fillet and cooked fillet (swaps/merges_oceansdelight.json), so their
		// smelting, smoking and campfire recipes go: Hostile's fillet already cooks in all three.
		if (global.CD.on('hostiledelight')) {
			R.remove({ id: 'oceansdelight:cutting/guardian' }, e)
			R.fdCutting(i.guardian_shell, i.any_knife, [i.guardianfillet, Item.of(i.guardianfillet).withChance(0.5),
				Item.of(i.guardianfillet).withChance(0.5), Item.of(i.prismarine_shard).withChance(0.3)], e, 'guardianfillet_from_guardian_shell')
			;['', '_from_campfire_cooking', '_from_smoking'].forEach(s => R.remove({ id: 'oceansdelight:cooked_guardian_tail' + s }, e))

			//######################### Guardian Soup ######################### dishes/ocean #12 (D13)
			// Cooking pot: Guardian Shell, 2 fillets, tomato, onion and an Elder Guardian Eye, in a bowl -> the Guardian
			// Soup feast block (upstream: shell, onion, 2 eggs, 2 tomatoes). Without Oceanic Delight (no eye) upstream's stays.
			if (global.CD.on('oceanic_delight')) {
				R.remove({ id: 'oceansdelight:cooking/guardian_soup' }, e)
				R.fdCooking([i.guardian_shell, i.guardianfillet, i.guardianfillet, i.tomato, i.onion, i.elder_guardian_eye],
					i.guardian_soup, e, 'guardian_soup', 0.35, 200, i.bowl)
			}
		}

		//######################### Tentacles to calamari #########################
		// The tentacle items of Ocean's, Oceanic and Miner's Delight are removed (startup_scripts/_lib/removed_items.js,
		// dishes/ocean #4): their own recipes go and every dish that used one takes calamari. The three mods' cooking
		// and cutting recipes of the tentacles are removed by input and output. The calamari tags hold the plain, glowing
		// and sliced forms (raw: rusticdelight/tags.js; cooked: Rustic's cooked calamari and slice), so a slice works too.
		// Dishes that take a tentacle tag get calamari through the tag (oceansdelight/tags.js).
		var tentacles = [i.oceansdelight_tentacles, i.cut_tentacles, i.tentacle_on_a_stick, i.baked_tentacle_on_a_stick]
		if (global.CD.on('oceanic_delight'))
			tentacles = tentacles.concat([i.squid_tentacles, i.glow_squid_tentacles, i.grilled_squid_tentacles])
		R.replaceInput({ id: 'oceansdelight:cooking/squid_rings' }, i.cut_tentacles, i.t_raw_calamari, e)
		if (global.CD.on('oceanic_delight')) {
			R.replaceInput({ id: 'oceanic_delight:glow_squid_stew' }, i.glow_squid_tentacles, i.t_raw_calamari, e)
			// sea pickle roll, shrimp rice, squid salad and takoyaki take the squid tentacle tag, which is empty once the
			// tentacles are removed; raw calamari joins that tag instead (oceansdelight/tags.js), so they need no swap here.
			// (the Seafood Skewer's recipes are barbequesdelight/skewers.js, on cooked calamari already)
		}
		// After the swaps: a removal by input runs at once, so before them it took the dishes too (SQ-CM-32).
		tentacles.forEach(t => {
			R.remove({ output: t }, e)
			R.remove({ input: t }, e)
		})
	})
})
