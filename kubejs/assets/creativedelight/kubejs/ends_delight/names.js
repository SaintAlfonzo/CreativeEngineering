// requires: creativedelight
// requires: ends_delight
// End's Delight display names. Ids stay. renameItem, not e.add(key, value): see hostiledelight/names.js.
ClientEvents.lang('en_us', e => {
	if (!global.CD || !global.CD.on('ends_delight')) return

	e.renameItem(global.item.non_hatchable_dragon_egg, 'Artificial Dragon Egg')  // was Non Hatchable Dragon Egg (cakes-and-pies #1)
})
