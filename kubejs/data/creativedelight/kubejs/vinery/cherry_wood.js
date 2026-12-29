// requires: creativedelight
// requires: vinery
// requires: quark
// Cherry ladder and bookshelf (plan_wood_kitchen.md R15; blocks: Creative Delight compat/CherryWood). They replace Every
// Compat's two, with Quark's recipes for its own woods. Saw recipes come from creativeengineering wood/wood_types.js.

ServerEvents.tags('block', e => {
	var t = global.tags
	var i = global.item
	t.add(e, [global.blocks.t_climbable, i.any_ladders], i.cherry_ladder)
	t.add(e, i.any_bookshelves, i.cherry_bookshelf)
	t.mineable(e, 'axe', null, [i.cherry_ladder, i.cherry_bookshelf])
})

ServerEvents.tags('item', e => {
	var i = global.item
	global.tags.add(e, i.any_ladders, i.cherry_ladder)
	global.tags.add(e, i.any_bookshelves, i.cherry_bookshelf)
})

ServerEvents.recipes(e => {
	var i = global.item
	var R = global.NCH.forPack('creativedelight')
	R.shaped(Item.of(i.cherry_ladder, 4), ['# #', '#W#', '# #'], { '#': i.any_stick, W: i.cherry_planks }, e, 'cherry_ladder')
	R.shaped(i.cherry_bookshelf, ['PPP', 'BBB', 'PPP'], { P: i.cherry_planks, B: i.book }, e, 'cherry_bookshelf')
})
