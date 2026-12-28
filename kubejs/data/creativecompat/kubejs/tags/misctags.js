// requires: creativecompat
// Creative Compat: item tags for the flower box, planter box, chalk and microblock tweaks.

ServerEvents.tags('item', e => {
	var t = global.tags
	var i = global.item

	// Flower boxes (feature_writeup/flower_pots.md 3.2). Azalea bushes, melons, pumpkins and moss go in no box; Another Furniture's planter box
	// also takes these plants, drawn with Supplementaries' flower box models (PlantBoxModels).
	// Whole blocks a box took as a plant (R12, plan_small_fixes_1116.md; the Flower Test world already left them out)
	t.add(e, 'creativecompat:not_in_flower_boxes', [i.azalea, i.flowering_azalea, i.melon_block, i.pumpkin, i.carved_pumpkin,
		i.jack_o_lantern, i.moss, i.moss_carpet])
	t.add(e, 'another_furniture:planter_box_banned', i.t_not_in_flower_boxes)
	t.add(e, 'another_furniture:planter_box_placeables', [
		i.beetroot_seeds, i.cactus, i.minecraft_carrot, i.chorus_flower, i.cocoa_beans, i.crimson_roots, i.warped_roots,
		i.dead_bush, i.grass, i.fern, i.lilac, i.melon_seeds, i.peony, i.minecraft_potato, i.pumpkin_seeds, i.rose_bush, i.sunflower,
		i.nether_sprouts, i.nether_wart, i.glow_berries, i.glow_lichen,
	])
	// The Vinery flower box takes the planter box list (backportedVinery LegacyFlowerBoxBlock)
	t.addMatching(e, 'creativecompat:flower_box_plants', i.t_planter_box_placeables,
		{ except: i.t_not_in_flower_boxes })

	// Remove dye tags from chalk (no accidental crafts)
	;['red','orange','yellow','green','lime','blue','light_blue','cyan','purple',
	  'magenta','pink','brown','white','light_gray','gray','black'].forEach(c =>
		t.removeTags(e, `forge:dyes/${c}`, i['chalk_' + c], { parents: true }))

	// Only white chalk used for blackboard
	t.remove(e, 'supplementaries:blackboard_white', [i.dye_white, i.quartz])

	// Remove cbmicroblock tags
	t.clearAll(e, [
		i.microblock_stone_rod, i.microblock_stone_saw,
		i.microblock_iron_saw, i.microblock_diamond_saw,
	])

	// Create: Gravity air supply in low-oxygen biomes (the End): its tags list only Create's copper and netherite pieces.
	// Every backtank Create itself accepts as an air source (Create Goggles' five) and the goggle diving helmets count.
	t.add(e, 'create_gravity:backtanks', '#create:pressurized_air_sources')
	t.add(e, 'create_gravity:diving_helmets', [i.goggle_diving_helmet, i.goggle_netherite_diving_helmet])

	// Dusts fill a Supplementaries jar like a fluid, 3 per layer (compat/JarMixing, mixed_jars.md); the glowing ones
	// light the jar a little
	if (global.has('supplementaries')) {
		t.add(e, i.t_jar_dusts, [i.t_dusts, i.gunpowder])
		t.add(e, i.t_jar_glowing, [i.redstone, i.glowstone, i.gunpowder])
		t.add(e, i.t_jar_cookies, i.t_jar_dusts)
	}

	// What calms a cat a player hit by accident (cats/CatCare; cozy_cats.md 10).
	// Cats play only with creativecompat:cat_toys (cats/CatItemPlayGoal, PET-61, row mob-and-block-tweaks #17): the jar
	// holds wool, string, the glass bottle, earth, sticks, saplings and flowers; more items go in here. The pack's pebbles
	// and twigs join. creativecompat:cat_ignored (empty here) takes items out again.
	if (global.has('twigs')) t.add(e, 'creativecompat:cat_toys', [i.twigs_pebble, i.twig])
	if (global.has('botania')) t.add(e, 'creativecompat:cat_toys', [i.pebble, i.livingwood_twig, i.dreamwood_twig])
	if (global.has('cozys_improved_cats')) {
		t.add(e, 'creativecompat:cat_peace', [i.wheat, i.feather, i.feather_on_a_stick, '#cozys-improved-cats:cat_food'])
	}
})
