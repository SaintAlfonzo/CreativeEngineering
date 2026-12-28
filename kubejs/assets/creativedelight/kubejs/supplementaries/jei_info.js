// requires: creativedelight
// requires: jei
// requires: supplementaries
// Supplementaries JEI information page: covering a placed pancake is a right click, not a recipe (meals #37).
// Creative Delight QoL-6 (creative_delight.md 8), switch [qol] jeiInfoPages.
JEIEvents.information(e => {
	if (!global.CD || !global.CD.qol('jeiInfoPages')) return
	e.addItem(global.item.pancakes, [
		Text.of('Place up to 8 pancakes on top of each other, then use Honey, Syrup, a chocolate bar or Sweet Berries on the stack to cover it.'),
	])
})
