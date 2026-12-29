// requires: creativedelight
// Any bread in any bread recipe (TODO baking/baked-goods #28). Every loaded recipe slot that takes vanilla bread or a
// bread slice (minecraft:bread, #forge:bread/wheat, #forge:bread_slices, the slice item) takes any bread
// (#forge:bread: the loaves, the flavored breads, bread slice and toast; creativedelight/bread_tags.js). No burger,
// bun or square-slice restrictions. A slot that names toast alone (food with toast in its name) does not hold the
// slice, so it stays toast. Skipped, so the wider tag cannot copy items: recipes that make a bread or a slice (slicing,
// toasting, garlic bread, the dough bakes), bread blocks, cans (a can opens back into its bread), and Honey Bread,
// whose grid takes plain loaves only (buzzier_bees/recipes.js).
// Creative Delight runs after every pack script, so this walks the loaded data recipes of every mod; the pack's own
// script-added bread recipes are written with i.t_bread where they are made.
ServerEvents.recipes(e => {
	if (!global.CD) return

	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {
		// Slicing (dish-merges #3, S49): any loaf in #creativedelight:sliceable_bread -> 4 Bread Slice, one recipe in place of
		// More Delight's (wheat bread) and Veggies Delight's (its bread tag). Never a slice, toast or garlic bread
		// (bread_tags.js), which would copy items.
		if (global.has('moredelight')) {
			R.remove({ id: 'moredelight:cutting/bread_slice' }, e)
			R.remove({ id: 'veggiesdelight:compat/moredelight/cutting/bread_slice' }, e)
			R.fdCutting(i.t_sliceable_bread, i.any_knife, Item.of(i.bread_slice, 4), e, 'bread_slice')
		}

		var keep = [ // G5 begin (R.replaceInput filters)
			{ output: i.t_bread }, { output: i.t_bread_loaf }, { output: i.bread_slice }, { output: i.toast },
			{ output: i.bread_block }, { output: i.crustless_bread_block }, { output: i.bread_slab }, { output: i.bread_nub },
			{ output: i.t_cans }, { id: 'buzzier_bees:honey/honey_bread' },
		] // G5 end
		;[i.minecraft_bread, i.bread_slice].forEach(old => { // G5
			R.replaceInput({ input: old, not: keep }, old, i.t_bread, e)
		})
	})
})
