// requires: biomesoplenty
// requires: creativeflesh
// Visceral Heap (feature_writeup/visceral_heap.md): BOP's own mineable tags are hidden with the rest of its data.
// Without Creative Flesh the Heap is off and its items hidden (plan_creative_flesh.md R64), so none of these apply.

ServerEvents.tags('block', e => {
	var b = global.blocks
	global.tags.add(e, b.t_mineable_axe, [b.flesh, b.flesh_tendons, b.flesh_tendons_strand, b.eyebulb])
	// climb at ladder speed (plan_flesh_recipes.md 2.1); not villager ladders, villagers keep off the Heap
	global.tags.add(e, b.t_climbable, [b.flesh_tendons, b.flesh_tendons_strand])
	// The Heap is flesh at every depth (plan_bugfix_1114.md 6.4): Nether carvers cut only this tag, so without flesh in it
	// the Heap would have no caves. Flesh stays out of minecraft:base_stone_nether, so Nether ores do not place in it.
	global.tags.add(e, b.t_nether_carver_replaceables, [b.flesh, b.porous_flesh])
	// Entrails, a Heap material with Creative Flesh (plan_flesh_that_hates.md 3.7, R11): carved like flesh, and like
	// Porous Flesh no tool (hand-breakable at 0.4; Architects' Palette tags them for the axe)
	if (global.has('architects_palette')) {
		var i = global.item
		var entrails = [i.entrails, i.entrails_slab, i.entrails_stairs, i.entrails_vertical_slab]
		global.tags.add(e, b.t_nether_carver_replaceables, [i.entrails])
		global.tags.remove(e, b.t_mineable_axe, entrails)
	}
})
