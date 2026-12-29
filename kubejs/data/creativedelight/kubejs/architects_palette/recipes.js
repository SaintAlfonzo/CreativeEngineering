// requires: creativedelight
// requires: architects_palette
// Architect's Palette bread blocks from the dough blocks, and what they are cut into. Non-member file: recipe ids are
// creativedelight:<type>/<suffix> (global.CD.recipes).
ServerEvents.recipes(e => {
	if (!global.CD) return

	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {

		//######################### Bread #########################
		//Add bread block recipes
		R.remove({ id: 'architects_palette:bread_block' }, e)
		R.remove({ id: 'architects_palette:bread_slab' }, e)
		R.remove({ id: 'architects_palette:stonecutting/bread_nub' }, e)
		// Every dough block smokes into its bread block (breads-and-dough #3). Sourdough and nether sourdough have no bread
		// block of their own, so they take the plain one like the doughs that cook into plain bread. Gingerdough: creativedelight/baking.js; cookie
		// dough is no bread.
		if (Platform.isLoaded('create_compressed')) {
			R.smoking(i.bread_block, i.dough_block, e, 'bread_block_from_dough_block')
		}
		;[i.oat_dough_block, i.sweet_potato_dough_block, i.cucumber_dough_block, i.sourdough_block, i.potato_dough_block,
			i.nut_dough_block, i.nether_sourdough_block].forEach(block => {
			if (Item.exists(block)) R.smoking(i.bread_block, block, e, 'bread_block_from_' + block.split(':')[1])
		})
		// The saw cuts it into 16 bread; the knife takes the crust off (baking/baked-goods #10; was 16 bread too, and the
		// crustless block came from the stonecutter)
		if (Platform.isLoaded('create')) {
			R.createSaw(Item.of(i.minecraft_bread, 16), i.bread_block, e)
		}
		R.fdCutting(i.bread_block, i.any_knife, i.crustless_bread_block, e, 'crustless_bread_block')
		R.shaped(Item.of(i.bread_slab, 6), ['BBB'], { B: i.bread_block }, e, 'bread_slab')
		R.stonecutting(i.bread_slab, i.bread_block, e)
		R.stonecutting(i.bread_nub, i.bread_slab, e)
	})
})
