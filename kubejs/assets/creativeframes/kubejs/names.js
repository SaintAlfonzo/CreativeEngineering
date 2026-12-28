// requires: creativeframes
// SPDX-License-Identifier: GPL-3.0-only
// Creative Frames (feature_writeup/plan_creative_frames.md): framed and copycat blocks are one family, called Framed, and the
// texts other mods show for them name the tools and blocks of that family. The names come from the block list
// (_frame_text.js); the mod's own blocks have theirs in its lang file.
ClientEvents.lang('en_us', e => {
	var text = global.frameText
	if (!text) { console.error('[creativeframes] _frame_text.js did not run: no names'); return }
	text.names.forEach(n => e.add(n[0], n[1], n[2]))
	e.add('railways', 'tag.item.railways.copycat_headstocks', 'Framed Headstocks')

	var framed = {
		// Hints next to the crosshair: the tools that took over (tools/FrameTools.java)
		'msg.framedblocks.prism_offset.switch': 'Left-click with the Engineer\'s Hammer to shift the pattern',
		'msg.framedblocks.split_line.switch': 'Left-click with the Create wrench to turn the fold',
		'tooltip.framedblocks.split_line.false': 'The fold runs along the steep diagonal',
		'tooltip.framedblocks.split_line.true': 'The fold runs along the shallow diagonal',
		'tooltip.framedblocks.frame_bg.set_camo': 'Left-click with the Engineer\'s Hammer to use the block inside as background',
		'tooltip.framedblocks.frame_bg.set_leather': 'Left-click with the Engineer\'s Hammer to use leather as background',
		'tooltip.framedblocks.frame_bg.use_camo': 'The block inside is the background',
		'tooltip.framedblocks.frame_bg.use_leather': 'Leather is the background',
		'tooltip.framedblocks.is_waterloggable.false': 'Can\'t hold water',
		'tooltip.framedblocks.is_waterloggable.true': 'Can hold water',
		'tooltip.framedblocks.make_waterloggable.false': 'Left-click with the Engineer\'s Hammer: no longer holds water',
		'tooltip.framedblocks.make_waterloggable.true': 'Left-click with the Engineer\'s Hammer: can hold water',
		'tooltip.framedblocks.one_way_window.set_face': 'Left-click with the Create wrench to set the see-through side to %s',
		'tooltip.framedblocks.one_way_window.clear_face': 'Sneak and left-click with the Create wrench to clear the see-through side',
		'tooltip.framedblocks.y_slope.toggle': 'Left-click with the Create wrench to switch to %s faces',
		'tooltip.framedblocks.camo_rotation.false': 'The texture of the block inside can\'t be turned',
		'tooltip.framedblocks.camo_rotation.true': 'Right-click to turn the texture of the block inside',
		// Framed Blueprint: what it holds
		'desc.framedblocks.blueprint_block': 'Copied block: %s',
		'desc.framedblocks.blueprint_camo': 'Block inside: %s',
		'desc.framedblocks.blueprint_illuminated': 'Glowing: %s',
		'desc.framedblocks.blueprint_cant_place_fluid_camo': '[Framed Blueprint] A block with a fluid inside can\'t be copied',
	}
	Object.keys(framed).forEach(key => e.add('framedblocks', key, framed[key]))

	// The lines of Copycats+ ("Hold Shift"): _word_ is highlighted
	var line = 'tooltip.copycats.characteristics.'
	var copycats = {
		'keyinfo.copycats.fill_copycat': 'Fill all parts of a framed block',
	}
	copycats[line + 'copycat.title'] = 'Framed block'
	copycats[line + 'copycat.description'] = 'Right-click with a block to _put it inside_, again to _turn its texture_. Engineer\'s Hammer to _take it out_.'
	copycats[line + 'ct_toggle.title'] = 'Connected textures'
	copycats[line + 'ct_toggle.description'] = 'Sneak and right-click with an empty hand to _turn connected textures on or off_.'
	copycats[line + 'multi_state.title'] = 'Several blocks'
	copycats[line + 'multi_state.description'] = 'Holds _several pieces_ with different blocks inside. Hold _%s_ to fill all of them.'
	copycats[line + 'stackable.title'] = 'Stackable'
	copycats[line + 'stackable.description'] = 'Right-click with the same item to _add a layer_.'
	copycats[line + 'functional.title'] = 'Functional'
	copycats[line + 'functional.description'] = '_Works like_ the normal block.'
	copycats[line + 'pre_assembled.title'] = 'Placed as a set'
	copycats[line + 'pre_assembled.description'] = 'Each part can be _taken off_ after placing.'
	Object.keys(copycats).forEach(key => e.add('copycats', key, copycats[key]))
})
