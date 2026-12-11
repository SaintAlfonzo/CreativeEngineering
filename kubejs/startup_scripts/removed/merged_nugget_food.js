// SPDX-License-Identifier: GPL-3.0-only
// priority: 90
// Everything Copper's copper nugget is merged into Create's (metal-and-materials #2), which is not edible. Its food
// properties go, so recipes whose ingredient is "any edible item" stop listing it: Biomancy's poor food digesting
// (biomancy:food_nutrition) and the Raspberry Pie Diet Log (solraspberrypie:edible). The Diet Log exclude tag cannot
// hold it: the pack strips every tag of a removed item (SQ-OXD-19; plan_creative_oxidation_decisions.md D6).
// Startup script: restart to apply.

ItemEvents.modification(e => {
	var id = global.item.nugget_copper_ec
	if (!Item.exists(id)) return
	e.modify(id, item => {
		// two setFoodProperties overloads (FoodProperties, Consumer): pick the FoodProperties one by signature
		var calls = ['setFoodProperties(net.minecraft.world.food.FoodProperties)',
			'kjs$setFoodProperties(net.minecraft.world.food.FoodProperties)']
		for (var n = 0; n < calls.length; n++) {
			try {
				item[calls[n]](null)
				console.info('[merged-nugget] ' + id + ' is no longer edible')
				return
			} catch (err) {}
		}
		console.warn('[merged-nugget] could not clear the food properties of ' + id)
	})
})
