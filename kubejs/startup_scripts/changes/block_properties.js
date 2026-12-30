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

	// Grip and jump of single blocks brought back in line (feature_writeup/todo/leftovers_1_4_0/blockrunner_outliers.md, blockrunner.md 3.5):
	// the block's own grip goes back to its look-alikes', the tier gives the speed.
	var item = global.item
	var friction = (ids, value) => ids.forEach(id => e.modify(id, block => { block.setFriction(value) }))
	// plain grip: Create: Confectionery's bricks (own 0.8), permafrost (own 1.0), rainbow glass (own 0.97)
	friction([
		item.black_chocolate_bricks, item.black_chocolate_bricks_slab, item.black_chocolate_bricks_stairs,
		item.caramel_bricks, item.caramel_bricks_slab, item.caramel_bricks_stairs,
		item.chocolate_bricks, item.chocolate_bricks_slab, item.chocolate_bricks_stairs,
		item.ruby_chocolate_bricks, item.ruby_chocolate_brick_slab, item.ruby_chocolate_brick_stairs,
		item.white_chocolate_bricks, item.white_chocolate_bricks_slab, item.white_chocolate_bricks_stairs,
		item.immersive_weathering_permafrost, item.rainbow_glass,
	], 0.6)
	// ice grip: Architects' Palette's packed ice shapes slide like Packed Ice (own 0.8), paraffin wax like ice (own 1.05)
	friction([
		item.chiseled_packed_ice, item.packed_ice_pillar, item.polished_packed_ice, item.polished_packed_ice_slab,
		item.polished_packed_ice_stairs, item.polished_packed_ice_vertical_slab, item.polished_packed_ice_wall,
		item.paraffin_wax_block,
	], 0.98)
	// D&D hazard block: normal jumps (own 0.8); its own slowdown was hidden by the tier
	e.modify(item.create_dd_hazard_block, block => {
		block.setJumpFactor(1.0)
		block.setSpeedFactor(1.0)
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
