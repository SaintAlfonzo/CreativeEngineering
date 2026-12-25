// requires: creativecompat
// requires: vintageimprovements
// Pack script: moved out of Creative Compat (Compat publishes compatibility fixes only; publish_readiness.md
// D1, PR-CP-01 to -03). Recipe ids keep the creativecompat namespace (forPack) so nothing already saved changes.
ServerEvents.recipes(e => {

console.log('dead recipe removal starting')

var i = global.item
var f = global.fluid
var R = global.NCH.forPack('creativecompat')

R.bulk('remove', [
	[{ id: 'vintageimprovements:craft/vanadium_nuggets_to_ingot' }, e],
	[{ id: 'vintageimprovements:craft/vanadium_block_to_ingots' }, e],
	[{ id: 'vintageimprovements:craft/vanadium_ingot_to_nuggets' }, e],
	[{ id: 'vintageimprovements:craft/vanadium_ingots_to_block' }, e],
	[{ id: 'vintageimprovements:rolling/vanadium_plate' }, e],
	[{ id: 'vintageimprovements:pressing/vanadium_ingot' }, e],
	[{ id: 'vintageimprovements:rolling/vanadium_ingot' }, e],
	[{ id: 'vintageimprovements:coiling/vanadium_wire' }, e],
	[{ id: 'vintageimprovements:coiling/vanadium_rod' }, e],
	[{ id: 'vintageimprovements:coiling/shadow_steel_rod' }, e],
	[{ id: 'vintageimprovements:coiling/shadow_steel_wire' }, e],
	[{ id: 'vintageimprovements:coiling/uranium_wire' }, e],
	[{ id: 'vintageimprovements:coiling/netherite_wire' }, e],
	[{ id: 'vintageimprovements:coiling/netherite_rod' }, e],
	[{ id: 'vintageimprovements:coiling/refined_radiance_rod' }, e],
	[{ id: 'vintageimprovements:coiling/refined_radiance_wire' }, e],
	[{ id: 'vintageimprovements:coiling/andesite_wire' }, e],
	[{ id: 'vintageimprovements:coiling/andesite_rod' }, e],
	[{ id: 'vintageimprovements:coiling/cast_iron_wire' }, e],
	[{ id: 'vintageimprovements:coiling/cast_iron_rod' }, e],
	[{ id: 'vintageimprovements:pressurizing/sulfur_trioxide' }, e],
	// Create: Dreams & Desires' visor helmet is a removed item (CS-131, mod-integration #168)
	[{ id: 'create_dd:crafting/equipment/visor_helmet' }, e],
	// output is a removed item (/recipescan, SQ-FCB-01)
	[{ id: 'create_compressed:crushed_raw_osmium_pile' }, e],
	[{ id: 'create_compressed:crushed_raw_platinum_pile' }, e],
	[{ id: 'create_compressed:crushed_raw_quicksilver_pile' }, e],
	[{ id: 'create_compressed:crushed_raw_tin_pile' }, e],
	[{ id: 'create_things_and_misc:brass_knife_craft' }, e],
	[{ id: 'davebuildingmod:rec_steel_block' }, e],
	[{ id: 'davebuildingmod:rec_steel_ingot' }, e],
	[{ id: 'cb_microblock:microblock' }, e],
	// netherite sheets come only from Vintage Improvements' hammering (three blows)
	[{ id: 'minecraft:pressing/netherite_sheet' }, e],
]);

console.log('dead recipe removal finished')
})
