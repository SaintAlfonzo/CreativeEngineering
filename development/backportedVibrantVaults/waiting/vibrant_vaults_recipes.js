// SPDX-License-Identifier: GPL-3.0-only
// WAITING (mod-integration #201): copy to kubejs/server_scripts/other/vibrant_vaults.js once the item_dict keys
// (item_dict_block.js next to this file) are in Creative Common. /reload is enough after that.
//
// Create: Vibrant Vaults (development/backportedVibrantVaults, mod id create_vibrant_vaults): its recipes, made from
// the color list through global.NCH instead of upstream's 306 JSON files (brief misc_2026-12-17 section 12 step 3).
// Same recipes as upstream 0.2.0, ids under create_vibrant_vaults:
//   dye        any block of one shape and orientation + a dye -> that color (96; upstream: minecraft:<color>_dye,
//              here any #forge:dyes/<color>)
//   turn       a block -> the same shape and color in the other orientation, 1 to 1, shapeless (102; Create's item
//              vault <-> the undyed vertical item vault included)
//   cut        stonecutter between the three shapes of one color and orientation (102; Create's item vault is the
//              undyed lying item vault)
//   wash       Create washing: any dyed block -> the undyed one of its shape and orientation (6)

ServerEvents.recipes(e => {
	if (!global.has('create_vibrant_vaults')) return
	var i = global.item
	var R = global.NCH
	var COLORS = ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan',
		'purple', 'blue', 'brown', 'green', 'red', 'black']
	var SHAPES = ['item_vault', 'shipping_container', 'basic_shipping_container']
	// the item key of a shape, color (null = undyed) and orientation; the lying undyed item vault is Create's
	var key = (shape, color, upright) => (color ? color + '_' : '') + (upright ? 'vertical_' : '') + shape
	var id = (shape, color, upright) => i[key(shape, color, upright)]

	R.withNamespace('create_vibrant_vaults', () => {
		;[false, true].forEach(upright => {
			SHAPES.forEach(shape => {
				var family = [null].concat(COLORS).map(c => id(shape, c, upright))
				COLORS.forEach(color => {
					var target = id(shape, color, upright)
					R.shapeless(target, [Ingredient.of(family.filter(x => x !== target)), i['any_dye_' + color]], e,
						key(shape, color, upright) + '_from_dyeing')
				})
				R.createSplashing(id(shape, null, upright), Ingredient.of(family.slice(1)), e,
					key(shape, null, upright) + '_color_washing')
			})
			;[null].concat(COLORS).forEach(color => {
				SHAPES.forEach(shape => {
					var others = SHAPES.filter(s => s !== shape).map(s => id(s, color, upright))
					R.stonecutting(id(shape, color, upright), Ingredient.of(others), e,
						key(shape, color, upright) + '_from_' + (color ?? 'base') + (upright ? '_vertical' : '') + '_vaults')
					R.shapeless(id(shape, color, !upright), [id(shape, color, upright)], e,
						key(shape, color, !upright) + '_from_' + key(shape, color, upright))
				})
			})
		})
	})
})
