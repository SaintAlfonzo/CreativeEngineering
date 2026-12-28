// requires: creativedelight
// requires: hearthandharvest
// Tags of the Hearth and Harvest block machines ported into the Creative Delight member hearthandharvest
// (hearth_and_harvest.md 3.1, 3.2). Bottle Crate membership: 1.4.1's short bottles mapped to pack ids (ominous bottle and
// its own cooking oil / syrup out, Rustic's in) plus every drink that leaves a glass bottle, by food family
// (mod-additions #61). Wines, beers and spirits are left out: they go on racks (J49).
// The tall-wine entries are dropped (D10): Vinery's racks hold wines. Flat rendering for whatever has no 3D display model.
ServerEvents.tags('item', e => {
	if (!global.CD || !global.CD.on('hearthandharvest')) return
	var t = global.tags
	var i = global.item

	t.add(e, i.t_hh_bottles, [
		i.glass_bottle, i.potion, i.splash_potion, i.lingering_potion, i.dragon_breath, i.experience_bottle, i.honey_bottle,
		i.farmersdelight_milk_bottle, i.neapolitan_milk_bottle, i.cooking_oil, i.syrup, i.chocolate_milk_bottle, i.goat_milk_bottle,
		i.brine_bottle, i.blueberry_juice, i.raspberry_juice, i.cherry_juice, i.sweet_berry_juice, i.glow_berry_juice,
		i.melon_juice, i.strong_melon_juice, i.hot_cocoa, i.strong_hot_cocoa, i.gamblers_tea, i.long_gamblers_tea,
		i.strong_gamblers_tea, i.cherry_cream_soda, i.passion_aloe_nectar, i.pickerelweed_juice
	])
	// G5 begin: NO_BOTTLE only filters ids, SAUCES is filtered by mod
	// Drinks in a can, a jar, a shell or a cloud, not a glass bottle
	var NO_BOTTLE = [i.oculemonade, i.reef_cola, i.soda, i.honey_jar, i.nut_milk_jar, i.nautilus_juice, i.cloud_latte]
	t.add(e, i.t_hh_bottles, global.CD.familyFoods(['drink']).filter(id => NO_BOTTLE.indexOf(id) < 0))
	// Bottled sauces, spreads and oil
	var SAUCES = [i.fish_oil, i.nut_butter_bottle, i.fermented_garlic_honey, i.apple_sauce_bottle, i.nut_mash_bottle, i.relish_bottle,
		i.pepper_jam_bottle, i.glow_berry_jam_bottle, i.sweet_berry_jam_bottle].filter(id => typeof id === 'string' && Platform.isLoaded(id.split(':')[0]))
	t.add(e, i.t_hh_bottles, SAUCES)
	// G5 end
	// Any egg: duck, goose, emu, crocodile, terrapin and parrot eggs too
	t.add(e, i.t_hh_crateable, [i.minecraft_egg, i.turtle_egg, i.eggs])
})

ServerEvents.tags('block', e => {
	if (!global.CD || !global.CD.on('hearthandharvest')) return
	var t = global.tags
	var i = global.item

	t.add(e, global.blocks.t_mineable_pickaxe, [i.fluid_jug, i.water_trough])
	t.add(e, global.blocks.t_mineable_axe, [i.field_sprinkler, i.bottle_crate, i.stomping_basin])
	// Rugs whose fringe reaches outside the block: the crack overlay skips those quads (R4, plan_small_fixes_1116.md)
	t.add(e, i.t_clip_break_overlay, [i.straw_rug, i.hay_rug, i.canvas_rug])
})
