// Creative Delight startup script, loaded from the jar after the pack's startup_scripts, so the dicts exist here.
// Restart to apply.
//
// Baking ingredients of the baking overhaul (feature_writeup/oven.md 2.6): frosting tops every cake, cookie dough is
// the base of every cookie, powdered sugar is ground sugar. Plain items, not food (the Nether Sourdough Loaf below is one). Own textures (sources in
// textureswapper/frosting.png, textureswapper/baking/dough/, textureswapper/powdered_sugar/). Recipes:
// kubejs/data/creativedelight/kubejs/creativedelight/baking.js, kubejs/data/creativedelight/kubejs/creativedelight/powdered_sugar.js. The powdered sugar block and bucket are
// Creative Common (food/PowderedSugarRegistry.java).

var reg = global.reg.forPack('creativedelight')
StartupEvents.registry('item', e => {
	var i = global.item
	reg.item(e, i.frosting).displayName('Frosting').texture('creativedelight:item/frosting')
	reg.item(e, i.cookie_dough).displayName('Cookie Dough').texture('creativedelight:item/cookie_dough')
	reg.item(e, i.powdered_sugar).displayName('Powdered Sugar').texture('creativedelight:item/powdered_sugar')
	// The bread baked from Farmer's Respite's nether wart sourdough, which is a dough (baking/baked-goods #27). It has
	// the look and the food values that item had as a bread; the item itself has its own dough look and is a plain
	// dough's food (kubejs/assets/farmersrespite, farmersrespite/nether_sourdough.js).
	reg.item(e, i.nether_sourdough_loaf).displayName('Nether Sourdough Loaf')
		.texture(global.has('farmersrespite') ? 'farmersrespite:item/nether_wart_sourdough' : 'minecraft:item/bread')
		.food(food => { food.hunger(4); food.saturation(0.2); food.effect('minecraft:weakness', 200, 0, 0.8) })
})

// Dough blocks (TODO baking/baked-goods #27): 9-dough storage blocks with Create Compressed's dough block stats (sand,
// slime block sounds, strength 0.5 / 10). Blockstate / block model / block-item model are hand-authored under
// assets/creativedelight/ in this jar (cube_all, texture at creativedelight:block/dough_block/<id>.png, made in
// textureswapper/baking/dough/out/). textureAll sets the same texture: KubeJS's generated block model wins over the jar's. Recipes:
// kubejs/data/creativedelight/kubejs/creativedelight/recipes.js.
StartupEvents.registry('block', e => {
	var i = global.item
	var doughBlocks = [
		[i.gingerdough_block, 'Gingerdough Block'],
		[i.cookie_dough_block, 'Cookie Dough Block'],
		[i.sweet_potato_dough_block, 'Sweet Potato Dough Block'],
		[i.oat_dough_block, 'Oat Dough Block'],
		[i.cucumber_dough_block, 'Cucumber Dough Block'],
		[i.sourdough_block, 'Sourdough Block'],
		[i.potato_dough_block, 'Potato Dough Block'],
		[i.nut_dough_block, 'Nut Dough Block'],
		[i.nether_sourdough_block, 'Nether Sourdough Block'],
	]
	doughBlocks.forEach(d => {
		reg.block(e, d[0]).displayName(d[1])
			.material('sand').soundType('slime_block').hardness(0.5).resistance(10.0)
			.textureAll(d[0].replace(':', ':block/dough_block/'))
			.model(d[0].replace(':', ':block/'))
	})
})
