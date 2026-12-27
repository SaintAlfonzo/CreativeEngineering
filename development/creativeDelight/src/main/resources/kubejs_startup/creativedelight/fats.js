// Creative Delight startup script, loaded from the jar after the pack's startup_scripts, so the dicts exist here.
// Restart to apply.
//
// Fats and oils (TODO dishes/ingredients #10, plan_food_batch_1119.md wave D, R12, R19): Blubber, Whale Oil and the
// whale oil fluid. Their textures are recolors in this jar
// (assets/creativedelight/textures; sources and authors in NOTICE-thirdparty-various.txt).
// Recipes, drop and tags: data creativedelight/kubejs/creativedelight/fats.js, behind the [fats] switches
// (global.CD.fats). The items always register, so a switch can be turned back on without a missing-item save.
var reg = global.reg.forPack('creativedelight')
StartupEvents.registry('item', e => {
	var i = global.item
	reg.item(e, i.blubber).displayName('Blubber').texture('creativedelight:item/blubber')
	reg.item(e, i.whale_oil).displayName('Whale Oil').texture('creativedelight:item/whale_oil').maxStackSize(16)
		.containerItem(i.glass_bottle)
})

StartupEvents.registry('fluid', e => {
	var f = global.fluid
	reg.fluid(e, f.whale_oil).displayName('Whale Oil').noBucket().noBlock()
		.stillTexture('creativedelight:fluid/whale_oil_still').flowingTexture('creativedelight:fluid/whale_oil_flow')
})
