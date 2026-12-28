// requires: create_central_kitchen
// Cherry Pie item (TODO baking/baked-goods #13), as truffle_pie_item.js: Create Central Kitchen registers the block with no
// item, because the placeable pie would come from Environmental. Baked from cherries (CD creativedelight/baking.js), eaten and
// cut by the slice as every placed pie. The item shows the placed block (assets/create_central_kitchen/models/item/
// cherry_pie.json); Restart to apply.
StartupEvents.registry('item', e => {
	var $BlockItem = Java.loadClass('net.minecraft.world.item.BlockItem')
	var $Properties = Java.loadClass('net.minecraft.world.item.Item$Properties')
	var $CreativeModeTab = Java.loadClass('net.minecraft.world.item.CreativeModeTab')
	var $ForgeRegistries = Java.loadClass('net.minecraftforge.registries.ForgeRegistries')
	var ID = new ResourceLocation(global.item.cherry_pie)
	// No check here that the block exists: this event runs before blocks are registered, so it would always say no.
	e.createCustom(global.item.cherry_pie, () => new $BlockItem($ForgeRegistries.BLOCKS.getValue(ID), new $Properties().tab($CreativeModeTab.TAB_FOOD)))
})
