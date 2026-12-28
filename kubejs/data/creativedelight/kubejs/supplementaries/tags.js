// requires: creativedelight
// requires: supplementaries
// What a placed pancake takes as syrup (merges/baking #1). Supplementaries' tag names Autumnity's and Malum's syrups only,
// so it is empty in this pack; Rustic Delight's syrup fills it. Honey, chocolate and sweet berries are built in.
ServerEvents.tags('item', e => {
	if (!global.CD || !global.CD.on('rusticdelight')) return
	global.tags.add(e, global.item.t_pancake_syrup, global.item.syrup)
})
