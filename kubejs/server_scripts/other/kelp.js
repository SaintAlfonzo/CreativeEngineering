// SPDX-License-Identifier: GPL-3.0-only
// Any kelp in the recipes of other mods (ocean-foods #6, plan_structure_placement.md 5.15). The pack's own recipes name
// i.t_kelp themselves; the tag is filled in Creative Common (tags/kelp_tags.js). Recipes of one kelp's blocks are not here.
ServerEvents.recipes(e => {
	var i = global.item
	var R = global.NCH

	var ids = []
	if (global.has('alexsmobs')) ids.push('alexsmobs:shark_tooth_arrow')
	if (global.has('architects_palette')) ids.push('architects_palette:algal_blend', 'architects_palette:overgrown_algal_bricks')
	if (global.has('delightful')) ids.push('delightful:gummy/salmonberries', 'delightful:mixing/salmonberry_gummy')
	if (global.has('hostiledelight')) ids.push('hostiledelight:csaladrecp', 'hostiledelight:grossrecp')
	if (global.has('oceansdelight')) ids.push('oceansdelight:stuffed_cod')
	if (global.has('yuushya')) ids.push('yuushya:itemblock', 'yuushya:primitive_31', 'yuushya:showblock', 'yuushya:textblock')
	ids.forEach(id => R.replaceInput({ id: id }, i.kelp, i.t_kelp, e))

	// KubeJS has no handler for Biomancy's two machines
	if (global.has('biomancy')) {
		;['biomancy:decomposing/kelp_decomposing', 'biomancy:digesting/nutrient_paste_from_digesting_kelp'].forEach(id => {
			if (!R.setRecipeIngredient({ id: id }, 'ingredient', i.kelp, i.t_kelp, e)) console.warn('[kelp] ' + id + ' not changed')
		})
	}
})

// The other lists that held vanilla kelp only
ServerEvents.tags('item', e => {
	var i = global.item
	var t = global.tags
	if (global.has('createaddition')) t.add(e, 'createaddition:plants', i.t_kelp)
	if (global.has('quark')) t.add(e, 'quark:seed_pouch_holdable', i.t_kelp)
	if (global.has('creativecompat')) t.add(e, 'creativecompat:jei/farming/crops', i.t_kelp)
	if (global.has('another_furniture')) t.add(e, i.t_planter_box_placeables, i.t_kelp)
})
