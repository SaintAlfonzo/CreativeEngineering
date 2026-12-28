// requires: creativecompat
// Creative Compat: display names.
ClientEvents.lang('en_us', e => {
	// Flower pots (feature_writeup/flower_pots.md 3.4): Supplementaries' 3-plant box; Beautify's hanging pot has rich
	// soil (recipe in creativecompat/kubejs/other/flowers.js; on the ground WTHIT names it Rich Pot, WthitPotContents)
	e.add('supplementaries', 'block.supplementaries.flower_box', 'Large Flower Box')
	e.add('beautify', 'block.beautify.hanging_pot', 'Rich Hanging Pot')
	// Redeco's jar is a terrarium (TODO ui/names #15)
	e.add('redeco', 'block.redeco.jar', 'Empty Terrarium')

	// Immersive Portals and the Portal Gun ship no names for these entities (WTHIT, /kill, death messages showed raw
	// keys; plan_portal_gun.md 1). Lang merges per namespace, so each key is filed under its own.
	e.add('portalgun', 'entity.portalgun.custom_portal', 'Portal')
	e.add('imm_ptl_core', 'entity.imm_ptl_core.mirror', 'Mirror')
	e.add('imm_ptl_core', 'entity.imm_ptl_core.breakable_mirror', 'Mirror')

	// Immersive Portals' Nether portal block shipped no name (TODO gameplay/tnt-and-portal #26; WTHIT showed the raw key)
	e.add('imm_ptl_core', 'block.imm_ptl_core.nether_portal_block', 'Nether Portal')

	// Design and Decor's tinted framed glass shared Create Framed's names (plan_portal_changes.md 4, M2)
	e.add('design_decor', 'block.design_decor.tinted_framed_glass', 'Smooth Tinted Glass')
	e.add('design_decor', 'block.design_decor.horizontal_tinted_framed_glass', 'Horizontal Smooth Tinted Glass')
	e.add('design_decor', 'block.design_decor.vertical_tinted_framed_glass', 'Vertical Smooth Tinted Glass')

	// Cozy's guarding cats tell their owner with the line of the other pets (message.creativecompat.pet.marked)
	e.add('cozys-improved-cats', 'home.cozys-improved-cats.guard_warning', '%s has marked a hostile')

	// Wardrobe's backpacks store nothing (mixin/WardrobeBackpackItemMixin)
	;['', 'Large ', 'Travel '].forEach(size => {
		var id = size.trim().toLowerCase() + (size ? '_' : '') + 'backpack'
		e.add('wardrobe', 'item.wardrobe.' + id, 'Decorative ' + size + 'Backpack')
		e.add('wardrobe', 'block.wardrobe.' + id + '_block', 'Decorative ' + size + 'Backpack')
	})

	// Slimes and magma cubes named alike, either way around ([names] slimes in creativecompat-common.toml)
	var cubes = String(Java.loadClass('com.SaintAlfonzo.creativecompat.client.SlimeNames').pair()) == 'CUBES'
	var slime = cubes ? 'Slime Cube' : 'Slime'
	var magma = cubes ? 'Magma Cube' : 'Magma Slime'
	var named = [['slime', slime], ['magma_cube', magma]]
	named.forEach(n => {
		e.add('minecraft', 'entity.minecraft.' + n[0], n[1])
		e.add('minecraft', 'item.minecraft.' + n[0] + '_spawn_egg', n[1] + ' Spawn Egg')
		e.add('minecraft', 'subtitles.entity.' + n[0] + '.death', n[1] + ' dies')
		e.add('minecraft', 'subtitles.entity.' + n[0] + '.hurt', n[1] + ' hurts')
		e.add('minecraft', 'subtitles.entity.' + n[0] + '.squish', n[1] + ' squishes')
	})
	e.add('minecraft', 'subtitles.entity.slime.attack', slime + ' attacks')
	e.add('quark', 'item.quark.slime_in_a_bucket', 'Bucket of ' + slime)
})
