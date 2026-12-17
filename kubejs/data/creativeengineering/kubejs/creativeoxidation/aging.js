// requires: creativeengineering
// requires: creativeoxidation
// SPDX-License-Identifier: GPL-3.0-only
// Creative Oxidation (Creative Engineering member; feature_writeup/plan_creative_oxidation.md P7): copper and iron age
// by water, one stage per recipe: unaffected -> exposed -> weathered -> oxidized (iron: rusted). Waxed items never age.
// Ids creativeoxidation:<kind>/<name>. Authored here (the Creative Engineering server script tree, one folder per
// member as Creative Brewing's members), copied into the Creative Engineering jar.
//
//   a. Spout 250 mB water on vanilla and Create copper (the 30 recipes of the dropped create_oxidized 0.1.1 jar)
//   b. Fan splashing on every copper family with separate items (global.copperFamilies): vanilla, Create and Quark (Create:
//      Copper Splashing port, ids were creativecompat:createsplashing/), Everything Copper, Metal Fences, Twigs,
//      Architect's Palette and Dramatic Doors (R78, jei-ordering #12): 34 families x 3 = 102 recipes
//   c. Staged Create, Create Deco and Design n' Decor copper blocks: spout and fan splashing with the
//      creativeoxidation:staged input (R10: "unaffected" matches only an item with no stage tag) and the stage in the
//      result's NBT (CreativeOxidationStage); 36 items x 3 stages x 2 = 216 recipes
//   d. Iron rusting (I11): Immersive Weathering's chain plain -> exposed -> weathered -> rusted for cut and plate iron
//      (block, slab, stairs, vertical slab) and iron bars, door, trapdoor: spout and fan splashing, 33 x 2 = 66 recipes
//   e. Deployer holding an axe on vanilla and Create copper, as in Create 6 (mod-integration #222): wax off (40) and one
//      stage back (30); the axe takes no damage. Ids creativeoxidation:createdeploying/<result>_from_removing_wax and
//      <result>_from_deoxidizing
//   f. The copper cauldron (blocks/new #16), in the iron cauldron's shape
//   g. The two sprays (mod-integration #226): mixtures from a heated mixer, 250 mB and a glass bottle make a spray
ServerEvents.recipes(e => {
	var i = global.item
	var f = global.fluid
	var R = global.NCH.forPack('creativeoxidation')
	var water = () => Fluid.of(f.water, 250)
	var count = 0

	// a + b: copper whose stages are separate items (global.copperFamilies, Creative Engineering startup script
	// func/copper_families.js). Spout: the old jar's 10 vanilla and Create shapes. Fan: every family, one stage per wash
	// (R78; all but SecurityCraft's reinforced copper).
	var stepNames = ['exposed', 'weathered', 'oxidized']
	global.copperFamilies.filter(c => global.has(c.stages)).forEach(c => {
		for (var s = 0; s < 3; s++) {
			// b keeps the Copper Splashing ids' names (copper_block_exposed, <shape>_exposed); other mods' copper:
			// <namespace>/<clean item>_exposed
			R.createSplashing(Item.of(c.stages[s + 1]), c.stages[s], e, c.name + '_' + stepNames[s]); count++
			if (c.create) { R.createFilling(Item.of(c.stages[s + 1]), [c.stages[s], water()], e, c.name + '_' + stepNames[s]); count++ }
		}
	})
	// Create: Dreams and Desires ships the same 12 washing recipes for vanilla copper: one recipe per input
	if (global.has('create_dd')) {
		;['copper_block', 'cut_copper', 'cut_copper_slab', 'cut_copper_stairs'].forEach(shape => {
			;['', 'exposed_', 'weathered_'].forEach(stage => {
				var from = shape === 'copper_block' && stage ? stage + 'copper' : stage + shape
				R.remove({ id: 'create_dd:splashing/' + from }, e)
			})
		})
	}

	// c: staged copper blocks (the items of OxidationTargets; glass and encased fluid pipes have no item of their own)
	var stagedItems = [i.copper_casing, i.cr_pipe, i.mechanical_pump, i.smart_fluid_pipe, i.cr_fluid_valve, i.copper_valve_handle,
		i.cr_tank, i.hose_pulley, i.item_drain, i.spout, i.portable_fluid_interface, i.steam_engine, i.copper_ladder,
		i.ornate_copper_bars, i.copper_scaffolding, i.copper_door,
		i.blue_copper_lamp, i.copper_bars, i.copper_bars_overlay, i.copper_catwalk, i.copper_catwalk_stairs,
		i.copper_hull, i.copper_mesh_fence, i.copper_sheet_metal, i.copper_support, i.green_copper_lamp, i.locked_copper_door,
		i.red_copper_lamp, i.yellow_copper_lamp,
		i.design_decor_copper_boiler, i.copper_bolt, i.design_decor_copper_catwalk, i.copper_floodlight, i.copper_large_chain, i.copper_light, i.copper_cauldron]
	var stages = ['unaffected', 'exposed', 'weathered', 'oxidized']
	// [items] waterAging off (plan R51, R67): no spout or fan recipes for staged items
	// (the headless Rhino harness has no member class: on, the default)
	var waterAging = true
	try { waterAging = Java.loadClass('com.SaintAlfonzo.creativeoxidation.OxidationConfig').waterAging() } catch (err) { }
	if (waterAging) stagedItems.filter(id => global.has(id)).forEach(id => {
		// staged/<namespace>/<path>_<stage>: Create and Create Deco both have copper_bars
		var name = id.replace(':', '/')
		for (var s = 0; s < 3; s++) {
			var input = () => ({ type: 'creativeoxidation:staged', item: id, stage: stages[s], waxed: false })
			var output = () => ({ item: id, nbt: '{CreativeOxidationStage:"' + stages[s + 1] + '"}' })
			R.createFilling(output(), [input(), water()], e, 'staged/' + name + '_' + stages[s + 1]); count++
			R.createSplashing(output(), input(), e, 'staged/' + name + '_' + stages[s + 1]); count++
		}
	})

	// d: iron rusting, Immersive Weathering's ids
	var ironChains = [['cut_iron', i.cut_iron], ['plate_iron', i.immersive_weathering_plate_iron], ['iron_bars', i.iron_bars],
		['iron_door', i.iron_door], ['iron_trapdoor', i.iron_trapdoor]]
	;['cut_iron', 'plate_iron'].forEach(base => {
		['slab', 'stairs', 'vertical_slab'].forEach(part => ironChains.push([base + '_' + part, i[base + '_' + part]]))
	})
	var rustNames = ['exposed', 'weathered', 'rusted']
	ironChains.forEach(c => {
		var name = c[0]
		var chain = [c[1], i['exposed_' + name], i['weathered_' + name], i['rusted_' + name]]
		// the vertical slabs are Quark's: the dict drops them when Quark is absent
		if (!global.has(chain)) return
		for (var s = 0; s < 3; s++) {
			R.createFilling(Item.of(chain[s + 1]), [chain[s], water()], e, 'iron/' + name + '_' + rustNames[s]); count++
			R.createSplashing(Item.of(chain[s + 1]), chain[s], e, 'iron/' + name + '_' + rustNames[s]); count++
		}
	})

	// e: any axe (#minecraft:axes holds only Everything Copper's in 1.19.2)
	var scrape = (from, to, suffix) => {
		R.createDeploying(Item.of(to), [from, i.any_axe], e, String(to).split(':')[1] + suffix, null, true); count++
	}
	global.copperFamilies.filter(c => c.create && global.has(c.stages)).forEach(c => {
		for (var s = 0; s < 4; s++) {
			scrape(c.waxed[s], c.stages[s], '_from_removing_wax')
			if (s > 0) scrape(c.stages[s], c.stages[s - 1], '_from_deoxidizing')
		}
	})

	// f
	R.shaped(Item.of(i.copper_cauldron), ['C C', 'C C', 'CCC'], {C: i.ingot_copper}, e, 'copper_cauldron'); count++

	// g
	R.createMixing(Fluid.of(f.copper_coating_mixture, 250), [i.honeycomb, i.honeycomb, i.honeycomb, i.slime], e, 'copper_coating_mixture', 'heated'); count++
	R.createMixing(Fluid.of(f.oxidizer_mixture, 250), [i.spider_eye, i.spider_eye, i.spider_eye, i.ingot_copper], e, 'oxidizer_mixture', 'heated'); count++
	R.createFilling(Item.of(i.copper_coating), [i.glass_bottle, Fluid.of(f.copper_coating_mixture, 250)], e, 'copper_coating'); count++
	R.createFilling(Item.of(i.oxidizer), [i.glass_bottle, Fluid.of(f.oxidizer_mixture, 250)], e, 'oxidizer'); count++

	console.log('Creative Oxidation aging: ' + count + ' recipes')
})
