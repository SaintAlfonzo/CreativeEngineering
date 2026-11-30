// SPDX-License-Identifier: GPL-3.0-only
// Creative Flesh startup script (plan_creative_flesh.md D3, creative_flesh.md 7), loaded from the jar by Creative Common
// after the pack's startup_scripts, so global.item and global.removedItems exist here. Restart to apply.

// Hidden (the pack's removed-item route: JEI hide and item tags stripped; the creative tabs drop them in Java,
// items/HiddenItems). Flesh Bits and Sinew are merged into Flesh Slice and Elastic Fibers (R21, R23; recipes in
// pack/BiomancyPackResources); Elastic Tendon is replaced by Elastic Fibers from the Murmur and Flesh Tendons in the
// Tendon Whip (R4, R59; data/creativeflesh/kubejs/alexsmobs.js).
global.removedItems.push(global.item.flesh_bits, global.item.mob_sinew)
if (Platform.isLoaded('alexsmobs')) global.removedItems.push(global.item.elastic_tendon)

// Food values (section 4.0, A4, R58), applied by Creative Delight's food_value_copies.js. Flesh Slice: Rotten Flesh's
// numbers and its Hunger effect (80 %, 30 s). Cooked Flesh Slice: 4 hunger, saturation modifier 0.1, no effect.
global.foodValueCopies = global.foodValueCopies || {}
global.foodValueCopies.flesh_slice = { absolute: { nutrition: 4, saturationMod: 0.1, meat: true, keepEffects: false,
	effects: [{ effect: 'hunger', ticks: 30 * 20, chance: 0.8 }] } }
global.foodValueCopies.cooked_flesh_slice = { absolute: { nutrition: 4, saturationMod: 0.1, meat: true, keepEffects: false,
	effects: [] } }
