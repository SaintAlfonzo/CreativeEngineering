// requires: creativedelight
// requires: jei
// requires: alexsmobs
// Alex's Mobs JEI information page: the mantis shrimp's own fried rice is made in the world, not by a recipe (meals #10).
// Creative Delight QoL-6 (creative_delight.md 8), switch [qol] jeiInfoPages.
JEIEvents.information(e => {
	if (!global.CD || !global.CD.qol('jeiInfoPages')) return
	var i = global.item
	e.addItem(Ingredient.of([i.shrimp_fried_rice, i.rice, i.cooked_rice, i.fried_rice]), [
		Text.of('Give a tamed Mantis Shrimp Rice, Cooked Rice or Fried Rice. It fries it into Shrimp Fried Rice on a furnace or a campfire nearby.'),
		Text.of('Sneak and use the shrimp to get the dish.'),
		Text.of('Shrimp Fried Rice can also be cooked in a Cooking Pot.'),
	])
})
