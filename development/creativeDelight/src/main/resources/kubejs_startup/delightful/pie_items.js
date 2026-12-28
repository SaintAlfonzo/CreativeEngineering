// requires: delightful
// Blueberry Pie item (TODO baking/baked-goods #14): Delightful registers the placed pie with no item, because the pie would come
// from another mod. Baked from blueberries (CD creativedelight/baking.js). The item shows the placed block
// (assets/delightful/models/item/blueberry_pie.json). The Green Apple Pie waits for a green apple: no item in the pack is one.
// Restart to apply.
//
// Slices and sacks of fruit the pack does not have are hidden (they had no recipe); the ids stay.
;['crimson_berry_pie_slice', 'nightshade_berry_pie_slice', 'gloomgourd_pie_slice', 'source_berry_pie_slice',
	'crimson_berry_sack', 'nightshade_berry_sack'].forEach(key => global.removedItems.push(global.item[key]))

StartupEvents.registry('item', e => {
	var $BlockItem = Java.loadClass('net.minecraft.world.item.BlockItem')
	var $Properties = Java.loadClass('net.minecraft.world.item.Item$Properties')
	var $CreativeModeTab = Java.loadClass('net.minecraft.world.item.CreativeModeTab')
	var $ForgeRegistries = Java.loadClass('net.minecraftforge.registries.ForgeRegistries')
	var ID = new ResourceLocation(global.item.blueberry_pie)
	// No check here that the block exists: this event runs before blocks are registered, so it would always say no.
	e.createCustom(global.item.blueberry_pie, () => new $BlockItem($ForgeRegistries.BLOCKS.getValue(ID), new $Properties().tab($CreativeModeTab.TAB_FOOD)))
})
