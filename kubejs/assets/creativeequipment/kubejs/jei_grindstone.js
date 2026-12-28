// requires: creativeequipment
// requires: jei
// SPDX-License-Identifier: GPL-3.0-only
// JEI information page of the grindstone: click repair and the name box (gear/GrindstoneRepair, gear/GrindstoneRename).
JEIEvents.information(e => {
	e.addItem(global.item.grindstone, [
		Text.of('Sneak and right-click with a worn metal sword or axe: each click repairs 10% of its durability for free, up to 1/3.'),
		Text.of('With its ingot in the other hand, each click uses one and repairs up to 2/3.'),
		Text.of('Enchantments have to be ground off first; curses, names and dye stay. The anvil cost starts over.'),
		Text.of('A deployer using the item on the grindstone does the free repair.'),
		Text.of('In the screen, a single item or stack can be renamed for free. Renaming keeps its enchantments.'),
	])
})
