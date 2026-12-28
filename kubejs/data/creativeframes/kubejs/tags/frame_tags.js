// requires: creativeframes
// SPDX-License-Identifier: GPL-3.0-only
// Creative Frames (decor-and-framed-blocks #16, plan CF23): sneak and right-click with the Create wrench picks framed blocks
// up, as it does copycat blocks, which Create handles by itself.

ServerEvents.tags('block', e => {
	var t = global.tags
	t.addMatching(e, 'create:wrench_pickup', /^framedblocks:framed_/)
})
