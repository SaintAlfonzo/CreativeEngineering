// priority: -10
// Effects of the seafood rolls and raw seafood dishes, all level I. Rows of global.foodValueCopies, applied by
// food_value_copies.js; the Glowing Calamari Roll keeps its Glowing.
// No other seafood gives an effect: not the cooked dishes, plain fish and slices, nor the rice, mushroom, egg, ancient and
// Tobiko rolls. Crab and lobster are only eaten cooked, so no food gives the crab effect (Resistance).
// Priority -10: after the files that write rows by hand. Restart to apply.
;(() => {
	var ef = global.effect
	var fx = (effect, seconds) => ({ effect: effect, ticks: seconds * 20 })
	var rows = {
		salmon_roll: [fx(ef.speed, 5)],
		cod_roll: [fx(ef.speed, 5)],
		amazing_salmon_roll_slice: [fx(ef.speed, 5), fx(ef.water_breathing, 5)],     // Salmon Maki
		amazing_salmon_roll: [fx(ef.speed, 10), fx(ef.water_breathing, 10)],
		kelp_roll_slice: [fx(ef.water_breathing, 5)],
		kelp_roll: [fx(ef.water_breathing, 10)],
		shrimp_roll: [fx(ef.dolphins_grace, 15), fx(ef.water_breathing, 5)],
		calamari_roll: [fx(ef.water_breathing, 15)],
		glowing_calamari_roll: [fx(ef.water_breathing, 15)],
		squid_salad: [fx(ef.water_breathing, 15)],
		fish_egg_roll_slice: [fx(ef.regeneration, 15), fx(ef.water_breathing, 5)],   // Caviar Roll
		fish_egg_roll: [fx(ef.regeneration, 30), fx(ef.water_breathing, 10)],
		caviar_toast: [fx(ef.regeneration, 15)],
		guardianroll: [fx(ef.water_breathing, 30), fx(ef.regeneration, 5)],
		elder_guardian_roll: [fx(ef.water_breathing, 30), fx(ef.regeneration, 5)],
		guardiansashimi: [fx(ef.water_breathing, 30), fx(ef.regeneration, 5)],
		guardiantartar: [fx(ef.water_breathing, 30), fx(ef.regeneration, 5)],        // Spiked Tartare
		fugu_roll: [fx(ef.water_breathing, 15)],
		nether_roll: [fx(ef.fire_resistance, 15)],
		sea_pickle_roll_slice: [fx(ef.night_vision, 15), fx(ef.water_breathing, 15)],
		sea_pickle_roll: [fx(ef.night_vision, 30), fx(ef.water_breathing, 30)],
	}
	if (global.has('alexsmobs')) rows.fugu_roll.push(fx(ef.poison_resistance, 60))
	Object.keys(rows).forEach(key => {
		// own effects stay (Glowing), except where a row replaces the same effect
		global.foodValueCopies.absolute(key, { keepEffects: true, dropEffects: rows[key].map(r => r.effect), effects: rows[key] })
	})
})()
