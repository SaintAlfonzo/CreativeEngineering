// requires: creativeatmosphere
// Creative Atmosphere. Item-physics behavior tags (Creative Atmosphere ItemPhysicSplit). Runs on /reload; dropped items pick
// up membership changes on the next tick, no restart.
//
//   creativeatmosphere:physics/floats      -> floats in water
//   creativeatmosphere:physics/skims       -> rests on the water surface (light items; implies floats)
//   creativeatmosphere:physics/sinks       -> force-sink (wins over floats and skims)
//   creativeatmosphere:physics/fireproof   -> survives open fire, still burns in lava
//   creativeatmosphere:physics/lavaproof   -> immune to BOTH open fire and lava (wins over fireproof); skims on lava,
//                                         except physics/lava_sinks (heavy lava survivors: dip, then rise and rest
//                                         on the surface; plan_item_physics_2.md P8)
//
// Every item is in exactly one material family, creativeatmosphere:physics/family/<family>. The family tags are generated
// by tools/item_physics_audit.py (/cdevgen run item_physics_audit) into kubejs/data/creativeatmosphere/tags/items/physics/
// (copied into the Creative Atmosphere jar), together with physics/lava_sinks; a family decision that differs from the
// rules goes in tools/item_physics_overrides.csv. This script maps the families to behavior
// (feature_writeup/item_physics.md 9.2, owner rulings 9.6, 9.6.1; plan_item_physics_2.md section 2). An untagged item (a mod added since the last generator
// run) sinks and burns.

console.log('item physics tags starting')

// family -> the behavior tags it joins. Families not listed (explosive, glass, fuel, heavy_wood, coral, technical,
// unclassified) keep the default: sink, burn (coral burns into its dead form in Creative Atmosphere, R31).
const PHYSICS_FAMILIES = {
	'creativeatmosphere:physics/floats': ['ice', 'wood', 'nether_wood', 'produce', 'food', 'organic', 'packed',
		'foliage', 'fiber', 'light_powder', 'lavaproof_float', 'sculk', 'ethereal'],                    // R29, R31, R41
	'creativeatmosphere:physics/skims': ['foliage', 'fiber', 'light_powder', 'ethereal'],                      // R4, R41
	'creativeatmosphere:physics/fireproof': ['metal', 'machine', 'masonry', 'earth', 'crystal', 'container', 'powder',
		'stone', 'sculk'],                                                                                // P7, R31
	'creativeatmosphere:physics/lavaproof': ['lavaproof', 'lavaproof_float', 'nether_wood', 'gem', 'ethereal'], // R1, R29, R33, P11, R41
	// burn transforms, consumed by Creative Atmosphere ItemBurnTransform (outcomes: startup script
	// creativecompat/item_physics.js): to_ash leaves supplementaries:ash (25% per item), explosive a blast of 1.0 with
	// no block damage
	'creativeatmosphere:burn/to_ash': ['wood'],                                                                // R18 (D2)
	'creativeatmosphere:burn/explosive': ['explosive'],                                                        // R19 (D3)
}

ServerEvents.tags('item', e => {
	const t = global.tags
	const i = global.item
	// the unruled warning (UnruledItems, R50) skips the purged ids: the pack strips all their tags, the exclude tag too
	Java.loadClass('com.SaintAlfonzo.creativeatmosphere.itemphysic.UnruledItems').setPurged(global.removedItems || [])
	// Creative Delight's wood composters: kept here so they float even when the generator's dump predates them
	// (item-physics #8); tools/item_physics_overrides.csv puts the same ids in the same families
	if (global.has('creativedelight')) {
		t.add(e, 'creativeatmosphere:physics/family/nether_wood', [i.composter_crimson, i.composter_warped])
		t.add(e, 'creativeatmosphere:physics/family/wood', [
			i.composter_spruce, i.composter_birch, i.composter_dark_oak, i.composter_jungle, i.composter_acacia,
			i.composter_mangrove, i.composter_twisted, i.composter_ancient, i.composter_blossom, i.composter_azalea,
			i.composter_cherry, i.composter_bamboo, i.composter_driftwood, i.composter_dreamwood,
		])
		t.add(e, 'creativeatmosphere:physics/family/heavy_wood', i.composter_treated_wood)
	}
	Object.keys(PHYSICS_FAMILIES).forEach(target => {
		t.add(e, target, PHYSICS_FAMILIES[target].map(f => '#creativeatmosphere:physics/family/' + f))
	})

	// force-sink: wins over any float source (the families, other scripts, ItemPhysic's own list). D4 keeps the heavy
	// powders here; the poisonous potato and the ender pearl and eye were owner picks before the families, the golden egg
	// is item-physics #30 (the generated organic family floats eggs).
	t.add(e, 'creativeatmosphere:physics/sinks', [
		i.gunpowder, i.redstone, i.glowstone, i.blaze_powder, i.blaze_rod,
		i.poisonous_potato, i.ender_pearl, i.ender_eye, i.golden_egg,
	])
})

console.log('item physics tags finished')
