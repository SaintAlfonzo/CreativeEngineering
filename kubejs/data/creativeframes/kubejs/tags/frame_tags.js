// requires: creativeframes
// SPDX-License-Identifier: GPL-3.0-only
// Creative Frames (decor-and-framed-blocks #16). Sneak and right-click with the Create wrench picks framed blocks up, as it
// does copycat blocks, which Create handles by itself (plan CF23). The new blocks join the tags of their kind.

ServerEvents.tags('block', e => {
	var t = global.tags
	t.addMatching(e, 'create:wrench_pickup', ['framedblocks:framed_*', 'creativeframes:*', '/^dramaticdoors:tall_framed_(iron_)?door$/'])

	t.addMatching(e, 'minecraft:doors', '/^creativeframes:(?!short_).*_door$/')
	t.addMatching(e, 'minecraft:trapdoors', 'creativeframes:*_trapdoor')
	t.addMatching(e, 'minecraft:buttons', 'creativeframes:*_button')
	t.addMatching(e, ['minecraft:fence_gates', 'forge:fence_gates', 'minecraft:unstable_bottom_center', 'create:movable_empty_collider'],
		'creativeframes:*_fence_gate')
	t.addMatching(e, 'minecraft:mineable/axe', '/^creativeframes:short_framed_door$/')
	t.addMatching(e, 'minecraft:mineable/pickaxe', '/^creativeframes:(?!short_framed_door$)/')
})

ServerEvents.tags('item', e => {
	var t = global.tags
	t.addMatching(e, 'minecraft:doors', '/^creativeframes:(?!short_).*_door$/')
	t.addMatching(e, 'minecraft:trapdoors', 'creativeframes:*_trapdoor')
	t.addMatching(e, 'minecraft:buttons', 'creativeframes:*_button')
	t.addMatching(e, ['minecraft:fence_gates', 'forge:fence_gates'], 'creativeframes:*_fence_gate')
})
