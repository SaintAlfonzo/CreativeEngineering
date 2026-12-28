// requires: creativeframes
// SPDX-License-Identifier: GPL-3.0-only
// Creative Frames tooltips: the lines of every framed block and of the blocks whose behavior one copies come from the two
// block lists (_frame_text.js, written by tools/gen_frame_text.py); the tool guide on the three tools is written here and
// states what tools/ToolClicks.java and the left-click mixins of the mod do.
ItemEvents.tooltip(e => {
	var T = global.tooltips, text = global.frameText
	if (!T || !text) { console.error('[creativeframes] ' + (T ? '_frame_text.js' : 'global.tooltips') + ' missing: no tooltips'); return }
	var col = T.col, i = global.item
	var add = rows => rows.forEach(row => T.addTooltips(e, [row[0]].concat(row[1].map(line => [line, col.norm]))))
	add(text.framed)
	add(text.originals)

	T.addTooltips(e,
		[i.wrench,
			['On framed blocks:', col.norm],
			['Right-click: turns the block, sneak to pick it up', col.hint],
			['Left-click: sets the see-through side of a One-Way Window, turns the fold of a Collapsible Block, changes the texture direction of some slopes', col.hint]],
		[i.ie_hammer,
			['On framed blocks:', col.norm],
			['Right-click: takes the block inside out', col.hint],
			['Left-click: pushes in the corners of a Collapsible Block, lets a pressure plate hold water, changes the latch of a chest, the background of an item frame and the pattern of a Prism Corner', col.hint]],
		[i.screwdriver,
			['On framed blocks:', col.norm],
			['Right-click: turns the texture of the block inside', col.hint]]
	)
})
