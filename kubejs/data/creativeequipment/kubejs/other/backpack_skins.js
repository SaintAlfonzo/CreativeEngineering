// requires: creativeequipment
// Creative Equipment. Recipe ids are creativeequipment:<type>/<suffix> (global.CEQ.recipes). Backpack skins: smith a
// block from #creativeequipment:backpack_skins onto a Sophisticated Backpack to change its look; craft a skinned
// backpack alone to take the skin off. Code: Creative Common backpackskin/ and mixin/BackpackSkin*. Doc and tests:
// feature_writeup/backpack_skins.md. Add one block at a time, after checking its look in game (blocks drawn by their
// own renderer, such as chests, draw as nothing). The storage pot has a block model; only its contents are drawn by a
// renderer, so as a skin it is an empty pot.
const BACKPACK_SKIN_TAG = 'creativeequipment:backpack_skins'

ServerEvents.tags('item', e => {
	global.tags.add(e, BACKPACK_SKIN_TAG, [global.item.basket, global.item.storage_pot])
})

ServerEvents.recipes(e => {
global.CEQ.recipes(() => {
	var R = global.NCH.forPack('creativeequipment')
	R.backpackSkin(BACKPACK_SKIN_TAG, e)
	R.backpackSkinClear(e)
})
})
