// requires: creativepaths
// SPDX-License-Identifier: GPL-3.0-only
// Creative Paths: the path block tag its charting reads (mod-integration #212, design_via_romana_addon.md section 1,
// brief misc_2026-12-17 section 13 step 3). Seeded from Via Romana 1.1.3's forge:via_romana_path_block without air:
// that tag holds air, so 1.1.3 accepts any open field. The Java check leaves air out too, whatever this tag holds.

ServerEvents.tags('block', e => {
	var t = global.tags
	t.addMatching(e, 'creativepaths:path_blocks', '#forge:via_romana_path_block', {
		except: ['minecraft:air', 'minecraft:cave_air', 'minecraft:void_air'],
	})
})
