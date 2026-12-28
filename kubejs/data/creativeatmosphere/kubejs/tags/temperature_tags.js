// requires: creativeatmosphere
// SPDX-License-Identifier: GPL-3.0-only
// Creative Atmosphere: temperature armor family and food tags (plan_cold_sweat.md 2.7, 2.13, section 9; rows temperature #8,
// #19, #28, #54, #64).
// The armor families are read through [temperature.clothing] in creativeatmosphere-common.toml (familyTagPrefix); warm
// clothing for snow is #minecraft:freeze_immune_wearables (snow_tags.js). Foods are picked by their food dict key (global.food, grammar in
// Creative Common's food_grammar.js), so new foods of a kind join on their own.

ServerEvents.tags('item', e => {
	var i = global.item
	var t = global.tags

	// Armor families (cold_sweat_clothing_families.md section 3; rows temperature #54, #64; CS-107). Each worn piece is
	// in one family; values are for a full set, each piece a quarter. Armor in no family has no temperature effect and
	// is listed in a warning at server start (row temperature #50). Values and ranges: [temperature.clothing].
	// Metal: 1 level cooler from mid-hot down to the freezing edge; heat source warming x0.35 for a full set.
	t.add(e, i.t_clothing_metal, [
		i.iron_helmet, i.iron_chestplate, i.iron_leggings, i.iron_boots,
		i.chainmail_helmet, i.chainmail_chestplate, i.chainmail_leggings, i.chainmail_boots,
		i.golden_helmet, i.golden_chestplate, i.golden_leggings, i.golden_boots,
		i.copper_helmet, i.copper_chestplate, i.copper_leggings, i.copper_boots,
		i.rose_gold_helmet, i.rose_gold_chestplate, i.rose_gold_leggings, i.rose_gold_boots,
		i.copper_diving_helmet, i.copper_diving_boots, i.copper_backtank, i.goggle_diving_helmet,
		i.armor_steel_head, i.armor_steel_chest, i.armor_steel_legs, i.armor_steel_feet,
		i.armor_faraday_head, i.armor_faraday_chest, i.armor_faraday_legs, i.armor_faraday_feet,
		i.compressed_iron_helmet, i.compressed_iron_chestplate, i.compressed_iron_leggings, i.compressed_iron_boots,
		i.ia_heavy_helmet, i.ia_heavy_chestplate, i.ia_heavy_leggings, i.ia_heavy_boots,
		i.ia_warrior_helmet, i.ia_warrior_chestplate, i.ia_warrior_leggings, i.ia_warrior_boots,
		i.ia_steampunk_helmet, i.ia_steampunk_chestplate, i.ia_steampunk_leggings, i.ia_steampunk_boots,
		i.visor_helmet, i.jetpack, i.beam_reactor_helmet, i.horsemans_pot_helm,
		i.goggle_iron_helmet, i.goggle_chainmail_helmet, i.goggle_golden_helmet,
		i.iron_backtank, i.chainmail_backtank, i.golden_backtank,
		i.powerpack, // CS-167: the IE powerpack is metal (the Power Grid portable battery waits, CS-184)
	])
	// Netherite: 2 levels toward comfortable from both sides, never past its middle.
	t.add(e, i.t_clothing_netherite, [
		i.netherite_helmet, i.netherite_chestplate, i.netherite_leggings, i.netherite_boots,
		i.netherite_diving_helmet, i.netherite_diving_boots, i.netherite_backtank,
		i.goggle_netherite_helmet, i.goggle_netherite_diving_helmet,
	])
	// Epic: 3 levels toward comfortable. Botania, echo, felsic, PneumaticCraft suits, Thermoweave (Cold Sweat chameleon).
	t.add(e, i.t_clothing_epic, [
		i.manasteel_helmet, i.manasteel_chestplate, i.manasteel_leggings, i.manasteel_boots,
		i.terrasteel_helmet, i.terrasteel_chestplate, i.terrasteel_leggings, i.terrasteel_boots,
		i.elementium_helmet, i.elementium_chestplate, i.elementium_leggings, i.elementium_boots,
		i.manaweave_helmet, i.manaweave_chestplate, i.manaweave_leggings, i.manaweave_boots,
		i.echo_helmet, i.echo_chestplate, i.echo_leggings, i.echo_boots,
		i.felsic_helmet, i.felsic_chestplate, i.felsic_leggings, i.felsic_boots,
		i.pneumatic_helmet, i.pneumatic_chestplate, i.pneumatic_leggings, i.pneumatic_boots,
		i.cs_chameleon_helmet, i.cs_chameleon_chestplate, i.cs_chameleon_leggings, i.cs_chameleon_boots,
	])
	// Felsic (also epic): a full set keeps the body from falling past chilly (row temperature #90).
	t.add(e, i.t_clothing_felsic, [i.felsic_helmet, i.felsic_chestplate, i.felsic_leggings, i.felsic_boots])
	// Dragon: a full set is immune to temperature; fewer pieces act as epic.
	t.add(e, i.t_clothing_dragon, [i.dragon_helmet, i.dragon_chestplate, i.upgraded_dragon_chestplate, i.dragon_leggings,
		i.dragon_boots])
	// Diamond: 2 levels cooler from mid-hot down to the freezing edge.
	t.add(e, i.t_clothing_diamond, [i.diamond_helmet, i.diamond_chestplate, i.diamond_leggings, i.diamond_boots,
		i.goggle_diamond_helmet, i.diamond_backtank, i.witch_suit])
	// Bone and shell: half a level cooler everywhere.
	t.add(e, i.t_clothing_bone, [i.ia_bone_helmet, i.ia_bone_chestplate, i.ia_bone_leggings, i.ia_bone_boots,
		i.ia_wither_helmet, i.ia_wither_chestplate, i.ia_wither_leggings, i.ia_wither_boots])
	t.add(e, i.t_clothing_shell, [i.turtle_helmet, i.goggle_turtle_helmet, i.shulker_shell, i.centipede_leggings,
		i.crocodile_chestplate, i.rocky_chestplate, i.spiked_turtle_shell])
	// Prismarine: water and rain act 25% less per piece.
	t.add(e, i.t_clothing_prismarine, [i.ia_prismarine_helmet, i.ia_prismarine_chestplate, i.ia_prismarine_leggings,
		i.ia_prismarine_boots])
	// Wooden: half a level toward comfortable below chilly and above warm.
	t.add(e, i.t_clothing_wooden, [i.ia_wooden_helmet, i.ia_wooden_chestplate, i.ia_wooden_leggings, i.ia_wooden_boots,
		i.broken_barrel_chestplate, i.durian_helmet]) // durian helmet wooden (CS-167)
	// Slime: warmer from mid-cold, more the warmer it is, never into burning.
	t.add(e, i.t_clothing_slime, [i.ia_slime_helmet, i.ia_slime_chestplate, i.ia_slime_leggings, i.ia_slime_boots,
		i.sticky_boots_boots])
	// Comfortable equipment (CS-194): toward comfortable's middle by 1 level from either side, never past it (warm and
	// cool clothing do 1.5 times that on their own side). Wardrobe's leather, brewing and fishing aprons (CS-188), Simple
	// Hats explorer hat, fez, fishing hat and bandanas (CS-186).
	t.add(e, i.t_clothing_comfortable, [i.leather_apron, i.brewing_apron, i.fishing_apron,
		i.explorerhat, i.fez, i.fishing_hat, i.bandana, i.bandanargb])
	// Warm clothing for chilly weather (temperature #106): 1.5 levels warmer, up to warm's hot edge. Leather (vanilla,
	// goggles, backtank, top hat; leather is chilly-weather clothing again, CS-194), the Vinery apron, leggings and boots
	// (CS-129), chef's hats like a leather helmet (CS-167), IA robe and divine, IE earmuffs (CS-167).
	t.add(e, i.t_clothing_warm_chilly, [i.leather_helmet, i.leather_chestplate, i.leather_leggings, i.leather_boots,
		i.goggle_leather_helmet, i.leather_backtank, i.leather_top_hat_helmet,
		i.vinemaker_apron, i.vinemaker_leggings, i.vinemaker_boots,
		i.black_chefs_hat, i.blue_chefs_hat, i.brown_chefs_hat, i.cyan_chefs_hat, i.gray_chefs_hat, i.green_chefs_hat,
		i.light_blue_chefs_hat, i.light_gray_chefs_hat, i.lime_chefs_hat, i.magenta_chefs_hat, i.orange_chefs_hat,
		i.pink_chefs_hat, i.purple_chefs_hat, i.red_chefs_hat, i.white_chefs_hat, i.yellow_chefs_hat,
		i.ia_robe_helmet, i.ia_robe_chestplate, i.ia_robe_leggings, i.ia_robe_boots,
		i.ia_divine_helmet, i.ia_divine_chestplate, i.ia_divine_leggings, i.ia_divine_boots, i.earmuffs])
	// Warm clothing for cold weather (temperature #106): 2.5 levels warmer, never into burning.
	t.add(e, i.t_clothing_warm_cold, [i.snowy_helmet, i.snowy_chestplate, i.snowy_leggings, i.snowy_boots,
		i.snowy_hood_covered_helmet, i.taiga_helmet, i.taiga_chestplate, i.taiga_leggings, i.taiga_boots,
		i.wool_vest_chestplate, i.cs_goat_fur_helmet, i.cs_goat_fur_chestplate, i.cs_goat_fur_leggings, i.cs_goat_fur_boots,
		i.froststalker_helmet, i.moose_headgear, i.snow_fox_hat_helmet, i.fox_hat_helmet, i.frontier_cap])
	// Cool clothing (temperature #106): 1.5 levels cooler (half below comfortable's middle), down to chilly's cold edge.
	t.add(e, i.t_clothing_cool, [i.desert_helmet, i.desert_chestplate, i.desert_leggings, i.desert_boots,
		i.jungle_chestplate, i.jungle_leggings, i.jungle_boots, i.savanna_chestplate, i.savanna_leggings, i.savanna_boots,
		i.unsettling_kimono, i.chiton, i.roadrunner_boots, i.flying_fish_boots, i.emu_leggings,
		i.cs_hoglin_helmet, i.cs_hoglin_chestplate, i.cs_hoglin_leggings, i.cs_hoglin_boots])
	// Sun hats (CS-43): heat protection only, as cool clothing above comfortable's middle. Farmer's hats (CS-167) and
	// the CS-186 hats (temperature #79): Wardrobe farmer's hat, Simple Hats farmer brim, sombrero, cowboy hats, palm tree.
	t.add(e, i.t_clothing_sun_hat, [i.sombrero, i.straw_hat, i.summerhat, i.farmers_hat, i.farmers_hat_helmet,
		i.farmerbrim, i.simplehats_sombrero, i.cowboy, i.cowboyrgb, i.palmtree])
	// No temperature effect (the tooltip says so): cardboard, hats with no cold or warm theme, elytra.
	t.add(e, i.t_clothing_cardboard, [i.cardboard_helmet, i.cardboard_chestplate, i.cardboard_leggings, i.cardboard_boots])
	t.add(e, i.t_clothing_hats, [i.cake_hat_helmet, i.fletchers_hat_helmet, i.hat_helmet,
		i.newsboy_cap_helmet, i.fedora, i.novelty_hat, i.propeller_hat, i.mysterious_beanie_helmet, i.musketeer_hat,
		i.forgotten_hat, i.backpack, i.diamond_witch_hat, i.gold_witch_hat, i.amethyst_witch_hat, i.apprentice_witch_hat,
		i.flower_crown, i.black_crown, i.blue_crown, i.pink_crown, i.red_crown, i.tulips_crown, i.white_crown, i.yellow_crown,
		i.black_conductor_cap, i.blue_conductor_cap, i.brown_conductor_cap, i.cyan_conductor_cap, i.gray_conductor_cap,
		i.green_conductor_cap, i.light_blue_conductor_cap, i.light_gray_conductor_cap, i.lime_conductor_cap,
		i.magenta_conductor_cap, i.orange_conductor_cap, i.pink_conductor_cap, i.purple_conductor_cap, i.red_conductor_cap,
		i.white_conductor_cap, i.yellow_conductor_cap,
		// CS-167: goggles, the tiny potato and backpacks have no effect
		i.goggles, i.botania_tiny_potato, i.sophisticatedbackpacks_backpack, i.copper_backpack, i.iron_backpack,
		i.gold_backpack, i.diamond_backpack, i.netherite_backpack])
	t.add(e, i.t_clothing_elytra, [i.elytra, i.tarantula_hawk_elytra, i.custom_elytra, i.glider]) // IE glider (CS-167)
	// Names shown on items and JEI pages (temperature #121): Warm clothing (warm_chilly, on the freeze immune tag), Very
	// warm clothing (warm_cold), Cool clothing (every family that only cools) and Temperate clothing (the families that
	// pull toward comfortable from both sides).
	t.add(e, i.t_cool_clothing, [i.t_clothing_metal, i.t_clothing_diamond, i.t_clothing_bone, i.t_clothing_shell,
		i.t_clothing_cool, i.t_clothing_sun_hat])
	t.add(e, i.t_temperate_clothing, [i.t_clothing_netherite, i.t_clothing_epic, i.t_clothing_dragon, i.t_clothing_wooden,
		i.t_clothing_comfortable])

	// Insulation kinds (temperature #55, #56; CS-133; families doc 3d): the items in creativeatmosphere:insulation/<kind>
	// sew as that kind at the sewing table; side, set bonus, own-material armor and return item stay in
	// [temperature.clothing] insulationKinds.
	// G5 begin: each list is handed to t.add below, which skips ids of absent mods
	var kinds = {
		leather: [i.leather], thermoweave: [i.cs_chameleon_molt], manaweave: [i.manaweave_cloth], canvas: [i.canvas],
		hemp_fiber: [i.hemp_fiber], dragon_scales: [i.dragon_scale],
		plastic: [i.plastic], hoglin_hide: [i.nethersdelight_hoglin_hide], silk: [i.wardrobe_silk],
		kangaroo_hide: [i.kangaroo_hide], shed_snake_skin: [i.shed_snake_skin], ocelot_skin: [i.wardrobe_ocelot_skin],
		phantom_membrane: [i.phantom_membrane], cotton_boll: [i.cotton_boll], rabbit_hide: [i.rabbit_hide],
		clouds: [i.cloudstorage_cloud], dead_bush: [i.dead_bush],
		bark: [i.any_bark, i.tree_bark], paper: [i.paper], wool: [i.any_wool], feathers: [i.any_feather, i.feather_fluff],
		fox_hide: [i.wardrobe_fox_hide], goat_fur: [i.cs_goat_fur], snow_fox_hide: [i.wardrobe_snow_fox_hide],
		bison_fur: [i.bison_fur], bear_fur: [i.bear_fur], ravager_hide: [i.ravager_hide], rubber: [i.rubber],
	}
	// G5 end
	Object.keys(kinds).forEach(k => {
		if (!i['t_insulation_' + k]) { console.error('[creativeatmosphere] no dict key t_insulation_' + k); return }
		t.add(e, i['t_insulation_' + k], kinds[k])
	})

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
