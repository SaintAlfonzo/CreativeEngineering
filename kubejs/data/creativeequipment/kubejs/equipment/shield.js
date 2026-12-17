// requires: creativeequipment
// Creative Equipment. Recipe ids are creativeequipment:<type>/<suffix> (global.CEQ.recipes).

ServerEvents.recipes(e => {
global.CEQ.recipes(() => {

console.log('Hello! The shield event has started!')

const R = global.NCH.forPack('creativeequipment')
var f = global.fluid
var i = global.item;

// ============================================================
// Removals
// ============================================================
R.bulk('remove', [
	[{ id: 'minecraft:shield' }, e],
]);

// ============================================================
// Shaped Crafts
// ============================================================
R.bulk('shaped', [
	[Item.of(i.ce_copper_shield, 1), ['RWR','WPW', 'RWR'], {W: i.planks, R: i.rod_copper, P: i.plate_copper}, e],
	[Item.of(i.shield, 1), ['RWR','WPW', 'RWR'], {W: i.planks, R: i.rod_iron, P: i.plate_iron}, e],
]);
// #forge:rods/gold is filled only by Immersive Posts or Create Crafts & Additions (gear-tuning #1, BUG-D6); without a
// gold rod the gold shield comes by smithing alone
if (Ingredient.of(i.any_rod_gold).itemIds.length > 0) {
	R.shaped(Item.of(i.ce_gold_shield, 1), ['RWR','WPW', 'RWR'], {W: i.planks, R: i.any_rod_gold, P: i.any_plate_gold}, e);
}

// Everything Copper's wax and scrape recipes for the copper shield (shields #7): with honeycomb, or alone in the grid,
// as its copper tools
R.copperGearWaxScrape(i.ce_copper_shield, e);

// ============================================================
// Smithing
// ============================================================
R.bulk('smithing', [
	[Item.of(i.shield, 1), i.ce_copper_shield, i.ingot_iron, e],
	[Item.of(i.ce_gold_shield, 1), i.ce_copper_shield, i.any_ingot_gold, e],
	[Item.of(i.ce_diamond_shield, 1), i.shield, i.diamond, e],
	[Item.of(i.ce_diamond_shield, 1), i.ce_gold_shield, i.diamond, e],
	[Item.of(i.ce_netherite_shield, 1), i.ce_diamond_shield, i.ingot_netherite, e],
]);

console.log('The shield event has finished!')
})
})
