// requires: creativedelight
// requires: oceanic_delight
// Oceanic Delight fishing net tags. Only adds: running after the pack's tag scripts gives the same contents (nothing
// removes from these tags).
;(function () {
	var t = global.tags
	var i = global.item
	var b = global.blocks

	// Oceanic Delight fishing net (ocean_delight.md 5.1, 5.6; TODO dishes/ocean #1). The net (Creative Delight's
	// Oceanic rebuild, FishingNetItem) searches every block in fishing_net/kelp with the kelp table and every block in
	// fishing_net/sea_grass with the sea grass table; the tables (kubejs/data/creativedelight/loot_tables/gameplay/
	// fishing_net/, shipped in the CD jar too) pick their biome drops with creativedelight:biome_tag on the biome
	// tags below.
	ServerEvents.tags('block', e => {
		if (!global.CD || !global.CD.on('oceanic_delight')) return
		t.add(e, b.t_fishing_net_kelp, [
			i.kelp, b.kelp_plant,
			i.ochre_kelp, b.ochre_kelp_plant, i.polar_kelp, b.polar_kelp_plant,
			i.thorny_kelp, b.thorny_kelp_plant, i.tongue_kelp, b.tongue_kelp_plant,
		])
		t.add(e, b.t_fishing_net_sea_grass, [
			i.seagrass, b.tall_seagrass, i.wild_sea_grape, i.sea_grape_plant,
			i.blue_pickerelweed, i.purple_pickerelweed, b.tall_blue_pickerelweed, b.tall_purple_pickerelweed,
		])
	})

	ServerEvents.tags('item', e => {
		if (!global.CD || !global.CD.on('oceanic_delight')) return
		// every live coral and its fan (Upgrade Aquatic's per-type tags hold both); dead and prismarine corals stay out
		;['brain', 'bubble', 'fire', 'horn', 'tube', 'acan', 'branch', 'chrome', 'finger', 'moss', 'petal',
		  'pillow', 'rock', 'silk', 'star']
			.forEach(c => t.add(e, i.t_fishing_net_coral, '#upgrade_aquatic:' + c + '_fans_corals'))
		// one item each: a loot table can't name an item of an absent mod, an empty tag gives nothing
		t.add(e, i.t_fishing_net_polar_kelp, [i.polar_kelp])
		t.add(e, i.t_fishing_net_ochre_kelp, [i.ochre_kelp])
		t.add(e, i.t_fishing_net_tongue_kelp, [i.tongue_kelp])
		t.add(e, i.t_fishing_net_thorny_kelp, [i.thorny_kelp])
	})

	ServerEvents.tags('worldgen/biome', e => {
		if (!global.CD || !global.CD.on('oceanic_delight')) return
		// Terralith's deep_warm_ocean is in none of the vanilla ocean tags
		t.add(e, 'creativedelight:fishing_net/warm_ocean',
			['minecraft:warm_ocean', 'minecraft:lukewarm_ocean', 'minecraft:deep_lukewarm_ocean', 'minecraft:deep_warm_ocean'])
		t.add(e, 'creativedelight:fishing_net/shrimp_ocean',
			['#creativedelight:fishing_net/warm_ocean', 'minecraft:ocean', 'minecraft:deep_ocean'])
		t.add(e, 'creativedelight:fishing_net/ocean', ['#minecraft:is_ocean', 'minecraft:deep_warm_ocean'])
		t.add(e, 'creativedelight:fishing_net/river', ['#minecraft:is_river', 'terralith:warm_river'])

		// Kelp by climate (fishing_net/any_kelp.json; STP-236), at the plant the net searches: where each kelp grows, as far as
		// the biome tells. Deep lukewarm covers the deep sea of the warm and of the hot band: kelp and ochre. Thorny kelp has the
		// biomes its coasts belong to; every other biome gives plain kelp; nothing grows in the shallow warm ocean.
		t.add(e, 'creativedelight:fishing_net/polar_kelp',
			['minecraft:frozen_ocean', 'minecraft:deep_frozen_ocean', 'minecraft:deep_cold_ocean'])
		t.add(e, 'creativedelight:fishing_net/ochre_kelp',
			['minecraft:lukewarm_ocean', 'minecraft:deep_lukewarm_ocean', 'minecraft:deep_warm_ocean'])
		t.add(e, 'creativedelight:fishing_net/tongue_kelp', ['minecraft:lukewarm_ocean'])
		t.add(e, 'creativedelight:fishing_net/thorny_kelp',
			['terralith:volcanic_peaks', 'terralith:volcanic_crater', 'terralith:scarlet_mountains', 'terralith:emerald_peaks', 'minecraft:mangrove_swamp'])
		t.add(e, 'creativedelight:fishing_net/no_plain_kelp',
			['minecraft:frozen_ocean', 'minecraft:deep_frozen_ocean', 'minecraft:lukewarm_ocean', 'minecraft:warm_ocean',
				'minecraft:deep_warm_ocean', '#creativedelight:fishing_net/thorny_kelp'])
	})
})()
