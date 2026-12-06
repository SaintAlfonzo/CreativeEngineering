// requires: creativeelements
// SPDX-License-Identifier: GPL-3.0-only
// Creative Elements: temperature clothing and food tags (plan_cold_sweat.md 2.7, 2.13; rows temperature #8, #19, #28).
// The clothing table reads these through [temperature.clothing] in creativeelements-common.toml; warm clothing is
// #minecraft:freeze_immune_wearables (snow_tags.js). Foods are picked by their food dict key (global.food, grammar in
// Creative Common's food_grammar.js), so new foods of a kind join on their own.

ServerEvents.tags('item', e => {
	var i = global.item
	var t = global.tags

	// Metal: about 1 level cooler in heat (not in fire or lava), 1.5 levels colder in cold down to the freezing edge.
	// Iron, chainmail, gold, copper, compressed iron, Botania's metals, Immersive Armors' heavy, warrior and steampunk
	// sets, and Create's copper diving gear. Diamond, turtle, bone, wood, prismarine and cardboard are untagged armor.
	t.add(e, i.t_clothing_metal, [
		i.iron_helmet, i.iron_chestplate, i.iron_leggings, i.iron_boots,
		i.chainmail_helmet, i.chainmail_chestplate, i.chainmail_leggings, i.chainmail_boots,
		i.golden_helmet, i.golden_chestplate, i.golden_leggings, i.golden_boots,
		i.copper_helmet, i.copper_chestplate, i.copper_leggings, i.copper_boots,
		i.compressed_iron_helmet, i.compressed_iron_chestplate, i.compressed_iron_leggings, i.compressed_iron_boots,
		i.manasteel_helmet, i.manasteel_chestplate, i.manasteel_leggings, i.manasteel_boots,
		i.terrasteel_helmet, i.terrasteel_chestplate, i.terrasteel_leggings, i.terrasteel_boots,
		i.elementium_helmet, i.elementium_chestplate, i.elementium_leggings, i.elementium_boots,
		i.ia_heavy_helmet, i.ia_heavy_chestplate, i.ia_heavy_leggings, i.ia_heavy_boots,
		i.ia_warrior_helmet, i.ia_warrior_chestplate, i.ia_warrior_leggings, i.ia_warrior_boots,
		i.ia_steampunk_helmet, i.ia_steampunk_chestplate, i.ia_steampunk_leggings, i.ia_steampunk_boots,
		i.copper_diving_helmet, i.copper_diving_boots, i.copper_backtank,
		i.goggle_iron_helmet, i.goggle_chainmail_helmet, i.goggle_golden_helmet, i.goggle_diving_helmet,
	])
	// Netherite and echo: about 2 levels toward comfortable from both sides, never past its middle.
	t.add(e, i.t_clothing_netherite, [
		i.netherite_helmet, i.netherite_chestplate, i.netherite_leggings, i.netherite_boots,
		i.netherite_diving_helmet, i.netherite_diving_boots, i.netherite_backtank,
		i.goggle_netherite_helmet, i.goggle_netherite_diving_helmet,
		i.echo_helmet, i.echo_chestplate, i.echo_leggings, i.echo_boots,
	])
	// Felsic: as netherite; the full set is heat immune and gives Fire Resistance (EX-13).
	t.add(e, i.t_clothing_felsic, [i.felsic_helmet, i.felsic_chestplate, i.felsic_leggings, i.felsic_boots])
	// Dragon: as netherite; the full set is immune to heat and cold.
	t.add(e, i.t_clothing_dragon, [i.dragon_helmet, i.dragon_chestplate, i.upgraded_dragon_chestplate, i.dragon_leggings,
		i.dragon_boots])
	// Cool clothing (temperature #28 tooltip and JEI page; the drift's cool pieces, EX-11): everything that cools in heat.
	t.add(e, i.t_cool_clothing, [i.t_clothing_metal, i.t_clothing_netherite, i.t_clothing_felsic, i.t_clothing_dragon])

	// Food (2.13): warm foods 1 level warmer, cold foods 1 level cooler (never past comfortable), spicy 2 levels warmer
	// with no cap, each for 3 minutes. Canned food is eaten cold from the can, so cans are neither (chili stays spicy).
	var f = global.food
	var warm = [], cold = [], spicy = []
	Object.keys(f).forEach(k => {
		if (/chili|curry|ghost_pepper/.test(k)) spicy.push(f[k])
		else if (/^can_/.test(k)) return
		else if (/^soup_|^feast_serving_.*(stew|soup)$|^drink_(.*_)?(tea|coffee)$|^drink_.*hot_(chocolate|cocoa)$/.test(k)
			&& !/bubble_tea/.test(k)) warm.push(f[k])
		else if (/^ice_cream_|popsicle|shaved_ice|^dish_ice_|smoothie/.test(k)) cold.push(f[k])
	})
	t.add(e, i.t_food_warm, warm)
	t.add(e, i.t_food_cold, cold)
	t.add(e, i.t_food_spicy, spicy)
})
