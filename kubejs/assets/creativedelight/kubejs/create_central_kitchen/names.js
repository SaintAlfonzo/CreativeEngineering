// requires: creativedelight
// requires: create_central_kitchen
// Create Central Kitchen names. The truffle and cherry pie items are the pack's (CD kubejs_startup/create_central_kitchen/
// truffle_pie_item.js, cherry_pie_item.js); CCK's lang has no name for the blocks.
ClientEvents.lang('en_us', e => {
	if (!global.CD || !global.CD.on('create_central_kitchen')) return
	e.renameItem(global.item.truffle_pie, 'Truffle Pie')
	e.renameItem(global.item.cherry_pie, 'Cherry Pie')
})
