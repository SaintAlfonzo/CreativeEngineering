// requires: creativeatmosphere
// SPDX-License-Identifier: GPL-3.0-only
// Creative Atmosphere: snow recipes (plan_cold_sweat.md 6.2, rulings SN-15, SN-17, SN-18, SN-H14; row
// mod-integration #64). A snow layer and a snowball are worth the same and craft into each other; a snow block takes 9
// snowballs (mined without Silk Touch it gives 4 to 8, snow_loot.js); 3 snow blocks in a row make 24 layers. Machine
// recipes that make a layer worth more than a snowball are fixed (audit in plan_cold_sweat_decisions.md CS-44).

ServerEvents.recipes(e => {
	const R = global.NCH.forPack('creativeatmosphere')
	var i = global.item

	// Vanilla: 4 snowballs in a 2x2 make a snow block; 3 snow blocks in a row make 6 layers
	R.remove({ id: 'minecraft:snow_block' }, e)
	R.remove({ id: 'minecraft:snow' }, e)

	R.shaped(i.snow_block, ['SSS', 'SSS', 'SSS'], { S: i.snowball }, e, 'snow/snow_block')
	R.shaped(Item.of(i.snow, 24), ['BBB'], { B: i.snow_block }, e, 'snow/snow_layers')
	R.shapeless(i.snowball, [i.snow], e, 'snow/snowball_from_layer')
	R.shapeless(i.snow, [i.snowball], e, 'snow/layer_from_snowball')

	// Vintage Improvements' vibrating table shook a layer into 2 snowballs; now 1 (its snow block -> 4 stays)
	if (global.has('vintageimprovements')) {
		R.remove({ id: 'vintageimprovements:vibrating/snow' }, e)
		R.viVibrating(i.snowball, i.snow, e, 'snow/snowball_from_layer')
	}

	// Create: Dreams & Desires' freezing fan froze 1 layer into a whole snow block and a snowball into a layer; both
	// are dropped, and the fan freezes 8 snowballs into about 1 block: a fan recipe takes one item at a time, so 1 in 8
	// per snowball (CS-44, CS-157, row mod-integration #165)
	if (global.has('create_dd')) {
		R.remove({ id: 'create_dd:freezing/snow' }, e)
		R.remove({ id: 'create_dd:freezing/snowball' }, e)
		R.ddFreezing(Item.of(i.snow_block).withChance(0.125), i.snowball, e, 'snow/snow_block_from_snowball')
	}
})
