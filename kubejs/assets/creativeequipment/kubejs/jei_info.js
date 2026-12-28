// requires: creativeequipment
// requires: jei
// requires: sophisticatedbackpacks
// SPDX-License-Identifier: GPL-3.0-only
// JEI information page for removing a backpack skin (TODO jei-coverage #46; backpack_skins.md 4). The clear recipe
// (creativeequipment:backpack_skin_clear, NCH.backpackSkinClear) is a special crafting recipe JEI cannot draw.
JEIEvents.information(e => {
	var i = global.item

	e.addItem([i.sophisticatedbackpacks_backpack, i.iron_backpack, i.gold_backpack, i.diamond_backpack, i.netherite_backpack], [
		Text.of('A backpack with a skin, crafted alone in a crafting grid, loses the skin. Its contents and upgrades stay; the skin block is not returned.'),
	])
})
