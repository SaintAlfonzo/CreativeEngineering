// requires: creativedelight
// requires: miners_delight
// Miner's Delight display names. Ids stay. renameItem, not e.add(key, value): see hostiledelight/names.js.
ClientEvents.lang('en_us', e => {
	if (!global.CD) return
	// Made of baked cave carrot; every cooked patty but the beef one is named after its food (dishes/meals #14)
	e.renameItem(global.item.vegan_patty, 'Cave Carrot Patty')
	// The meatloaf of baked cave carrots and onion (meals #68)
	e.renameItem(global.item.fake_meatloaf, 'Veggie Meatloaf')
	e.renameItem(global.item.plate_of_fake_meatloaf, 'Plate of Veggie Meatloaf')
	e.renameItem(global.item.canned_fake_meatloaf, 'Canned Veggie Meatloaf')
})
