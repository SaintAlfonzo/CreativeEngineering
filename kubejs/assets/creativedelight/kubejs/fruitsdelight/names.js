// requires: creativedelight
// requires: fruitsdelight
// Fruits Delight names. The mangosteen cake is a plate of fruit in bowls, not a cake cut into slices (baking/baked-goods #5).
ClientEvents.lang('en_us', e => {
	if (!global.CD || !global.CD.on('fruitsdelight')) return
	e.renameItem(global.item.mangosteen_cake, 'Mangosteen Platter')
})
