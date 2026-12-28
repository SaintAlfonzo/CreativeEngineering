// requires: creativedelight
// requires: jei
// requires: alexsmobs
// Alex's Mobs JEI information page: the mantis shrimp's own fried rice is made in the world, not by a recipe (meals #10).
// Creative Delight QoL-6 (creative_delight.md 8), switch [qol] jeiInfoPages.
JEIEvents.information(e => {
	if (!global.CD || !global.CD.qol('jeiInfoPages')) return
	e.addItem(global.item.shrimp_fried_rice, [
		Text.of('A tamed Mantis Shrimp fries the rice it holds on a furnace. It can also be cooked in a Cooking Pot.'),
	])
})
