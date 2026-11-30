// SPDX-License-Identifier: GPL-3.0-only
// requires: biomesoplenty
// Visceral Heap items without Creative Flesh (plan_creative_flesh.md R64, visceral_heap.md 1): the Heap is Creative
// Flesh's switch, so without it the BOP Heap blocks and items go the pack's removed-item route (JEI hide, item tags
// stripped). The creative tabs drop them in Java (visceralheap/HeapHiddenItems). They stay registered. Restart to apply.
if (!Platform.isLoaded('creativeflesh')) {
	var i = global.item
	global.removedItems.push(i.flesh, i.porous_flesh, i.flesh_tendons, i.flesh_tendons_strand, i.pus_bubble, i.hair,
		i.eyebulb, i.blood, i.blood_bucket)
	console.info('[creativeworldgen] Visceral Heap items hidden: Creative Flesh not loaded')
}
