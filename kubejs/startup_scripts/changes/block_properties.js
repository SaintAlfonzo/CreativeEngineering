// Block property overrides for other mods' blocks (BlockEvents.modification runs at startup).
// Walk speed belongs to BlockRunner's tiers (feature_writeup/blockrunner.md), so native movement
// tweaks that would stack on top of a tier are reset to vanilla here.

BlockEvents.modification(e => {
	// Create D&D asphalt ships friction 0.35 (vanilla 0.6): about 3.4x top walking speed on its own,
	// stacked on BlockRunner's asphalt tier. Its speedFactor 0.001 is hidden while BlockRunner tiers
	// the block, but would freeze anyone walking on it if that ever stopped. jumpFactor 1.25 is kept.
	var colors = ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray',
		'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black']
	colors.forEach(color => {
		e.modify(global.item[color + '_asphalt_block'], block => {
			block.setFriction(0.6)
			block.setSpeedFactor(1.0)
		})
	})

	// Visceral Heap porous flesh (very sticky tier): honey's jump factor 0.5, so it grips like honey
	// rather than feeling like slime. Only with Creative Flesh, which turns the Heap on (plan_creative_flesh.md A3).
	if (Platform.isLoaded('biomesoplenty') && Platform.isLoaded('creativeflesh')) {
		var porousSound = null
		e.modify(global.blocks.porous_flesh, block => {
			block.setJumpFactor(0.5)
			porousSound = block.getSoundType(block.defaultBlockState())
		})
		// Architects' Palette Entrails set = Porous Flesh (FTH plan 3.7, R11): strength 0.4, BOP flesh sounds, honey
		// jump. Map color, step slowdown and blood drip are Creative Flesh's (entrails/Entrails.java, mixin/entrails/).
		if (Platform.isLoaded('architects_palette')) {
			var i = global.item
			;[i.entrails, i.entrails_slab, i.entrails_stairs, i.entrails_vertical_slab].forEach(id => {
				e.modify(id, block => {
					block.setDestroySpeed(0.4)
					block.setExplosionResistance(0.4)
					block.setJumpFactor(0.5)
					if (porousSound) block.setSoundType(porousSound)
				})
			})
		}
	}

	// Quark monster box (vault box, feature_writeup/mob_block_tweaks.md 2.9): Quark's strength 25 with no tool
	// becomes obsidian's 50 / 1200, diamond pickaxe (tags in server_scripts/tags/blocktags.js).
	e.modify(global.blocks.monster_box, block => {
		block.setDestroySpeed(50)
		block.setExplosionResistance(1200)
		block.setRequiresTool(true)
	})
})
