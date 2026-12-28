// requires: creativeengineering
// Creative Engineering.
ServerEvents.recipes(e => {

console.log('Hello! The pneumatic event has started!')

var i = global.item
var R = global.NCH.forPack('creativeengineering')

// Compressed iron to steel swap
R.remove({id: 'pneumaticcraft:compressed_iron_ingot_from_block'}, e)
R.remove({id: 'pneumaticcraft:compressed_iron_block_from_ingot'}, e)
R.remove({id: 'immersiveengineering:crafting/storage_steel_to_ingot_steel'}, e)
R.remove({id: 'immersiveengineering:crafting/ingot_steel_to_storage_steel'}, e)
R.shapeless(Item.of(i.block_steel, 1), [Item.of(i.ingot_steel, 9)], e)
R.shapeless(Item.of(i.ingot_steel, 9), [Item.of(i.block_steel, 1)], e)
R.replaceInput(
	{ id: 'immersiveengineering:crafting/storage_steel_to_slab' },
	i.ie_block_steel,
	i.block_steel, e
)
R.replaceOutput(
	{ id: 'immersiveengineering:crafting/storage_steel_from_slab' },
	i.ie_block_steel,
	i.block_steel, e
)

R.remove({id: 'pneumaticcraft:explosion_crafting/compressed_iron_ingot'}, e)
R.remove({id: 'pneumaticcraft:pressure_chamber/compressed_iron_ingot'}, e)
R.pcPressureChamber(i.ingot_steel, i.ingot_iron, 6, e)
R.remove({id: 'pneumaticcraft:explosion_crafting/compressed_iron_block'}, e)
R.remove({id: 'pneumaticcraft:pressure_chamber/compressed_iron_block'}, e)
R.pcPressureChamber(i.block_steel, i.block_iron, 6, e)

// Compressed iron armor keeps the leather piece's enchantments, name and trim (gear/tuning #4); the pneumatic pieces keep
// them in PressurizableArmorMixin
;[
	['helmet', i.compressed_iron_helmet, i.leather_helmet, ['III', 'ILI']],
	['chestplate', i.compressed_iron_chestplate, i.leather_chestplate, ['ILI', 'III', 'III']],
	['leggings', i.compressed_iron_leggings, i.leather_leggings, ['III', 'ILI', 'I I']],
	['boots', i.compressed_iron_boots, i.leather_boots, ['ILI', 'I I']],
].forEach(row => {
	R.remove({ id: 'pneumaticcraft:compressed_iron_' + row[0] }, e)
	R.shaped(row[1], row[3], { I: i.ingot_steel, L: row[2] }, e, null, null, null, row[2])
})

//Guide book
R.remove({id: 'pneumaticcraft:patchouli_book_crafting'}, e)
R.shapeless(Item.of(i.guide_book, 1, {'patchouli:book': 'pneumaticcraft:book'}), [i.book, i.ingot_steel], e)

console.log('The pneumatic event has finished!')
})
