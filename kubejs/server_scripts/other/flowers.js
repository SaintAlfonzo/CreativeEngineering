// requires: creativecompat
// Pack script: moved out of Creative Compat (creative-compat-publish #13: pack tuning lives in the pack folder).
// Recipe ids keep the creativecompat namespace (forPack) so nothing already saved changes.
// Bushier Flowers bushes from loose flowers, the Rich Hanging Pot recipe, Floral Enchantment's large pot removed.
ServerEvents.recipes(e => {
	console.log('flowers starting')

	const R = global.NCH.forPack('creativecompat')
	const i = global.item

	// Bushier Flowers no longer grow from bone meal or generate (BushierFlowersDisableMixin, Creative Worldgen
	// + creativeworldgen:off biome modifiers in kubejs/data/bushierflowers); 4 loose flowers craft one bush instead.
	R.bulk('shapeless', [
		[i.grown_allium,       i.allium],
		[i.grown_azure_bluet,  i.azure_bluet],
		[i.grown_blue_orchid,  i.blue_orchid],
		[i.grown_cornflower,   i.cornflower],
		[i.grown_dandelion,    i.dandelion],
		[i.grown_lily,         i.lily_of_the_valley],
		[i.grown_orange_tulip, i.orange_tulip],
		[i.grown_oxeye_daisy,  i.oxeye_daisy],
		[i.grown_pink_tulip,   i.pink_tulip],
		[i.grown_poppy,        i.poppy],
		[i.grown_red_tulip,    i.red_tulip],
		[i.grown_white_tulip,  i.white_tulip],
		[i.grown_wither_rose,  i.wither_rose]
	].map(p => [p[0], [p[1], p[1], p[1], p[1]], e, String(p[0]).split(':')[1]]))

	console.log('flowers done')

	// Beautify's hanging pot is the Rich Hanging Pot: its soil is Farmer's Delight rich soil, so the recipe takes one
	// (feature_writeup/flower_pots.md 3.4). Was rope over a flower pot.
	R.remove({ id: 'beautify:hanging_pot' }, e)
	// Floral Enchantment's large pot is hidden (global.removedItems; flower_pots.md 3.2.9); the Floral Planter (Creative
	// Compat) takes its place: Supplementaries' flower box shape with terracotta (potions/enchanting #7)
	R.remove({ id: 'floralench:large_pot' }, e)
	if (Item.exists(i.floral_planter)) {
		R.shaped(Item.of(i.floral_planter, 2), ['TDT', 'TTT'], { T: i.terracotta, D: i.dirt }, e, 'floral_planter')
	}
	R.shaped(i.rich_hanging_pot, ['A', 'B', 'C'], { A: i.beautify_rope, B: i.flower_pot, C: i.rich_soil }, e)
})

// Buzzier Bees' "Short flower fertilizing" pops a copy of any FlowerBlock hit with bone meal; the grown bushes are
// FlowerBlocks, so bone meal on one popped a bush (MT-07, mob-and-block-tweaks #6). Grown bushes are craft-only, so
// they go on Buzzier's blacklist; loose flowers keep the feature.
ServerEvents.tags('block', e => {
	const i = global.item
	if (!global.has('buzzier_bees') || !global.has(i.grown_poppy)) return
	global.tags.add(e, 'buzzier_bees:flower_blacklist', [i.grown_allium, i.grown_azure_bluet, i.grown_blue_orchid,
		i.grown_cornflower, i.grown_dandelion, i.grown_lily, i.grown_orange_tulip, i.grown_oxeye_daisy, i.grown_pink_tulip,
		i.grown_poppy, i.grown_red_tulip, i.grown_white_tulip, i.grown_wither_rose])
})
