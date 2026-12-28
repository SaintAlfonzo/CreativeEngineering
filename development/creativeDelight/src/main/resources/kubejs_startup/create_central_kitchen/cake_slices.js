// requires: create_central_kitchen
// Slices of cakes the pack does not have are hidden (TODO baking/baked-goods #5): no recipe makes one. The ids stay.
;['aloe_cake_slice', 'passionfruit_cake_slice', 'yucca_cake_slice', 'pumpkin_cake_slice', 'sweet_berry_cake_slice']
	.forEach(key => global.removedItems.push(global.item[key]))
