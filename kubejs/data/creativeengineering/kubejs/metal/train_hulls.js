// requires: creativeengineering
// SPDX-License-Identifier: GPL-3.0-only
// Train hulls and boilers are one family (decor-and-framed-blocks #9; owner, 2027-01-01): Create Deco's hull recipe
// (4 ingots in a ring make 2 hulls) is the one crafting recipe, and the stonecutter turns a metal's hull, boiler and
// large boiler into each other one for one. Design n' Decor cut boilers out of metal blocks; those recipes go for every
// metal that has a hull. Aluminium and capitalism have no hull, so they keep them. Steam 'n' Rails' and Dave's Building's
// boilers are not part of the family. Rose gold and netherite have only the hull.
ServerEvents.recipes(e => {
	if (!global.has('design_decor')) return
	var i = global.item
	var R = global.NCH.forPack('creativeengineering')

	// metal: [hull (null = none), boiler, large boiler]
	var families = {
		andesite: [i.andesite_hull, i.andesite_boiler, i.andesite_boiler_large],
		brass: [i.brass_hull, i.design_decor_brass_boiler, i.brass_boiler_large],
		copper: [i.copper_hull, i.design_decor_copper_boiler, i.copper_boiler_large],
		zinc: [i.zinc_hull, i.design_decor_zinc_boiler, i.zinc_boiler_large],
		gold: [i.gold_hull, i.gold_boiler, i.gold_boiler_large],
		cast_iron: [i.cast_iron_hull, i.cast_iron_boiler, i.cast_iron_boiler_large],
		industrial_iron: [i.iron_hull, i.industrial_iron_boiler, i.industrial_iron_boiler_large],
		aluminium: [null, i.aluminium_boiler, i.aluminium_boiler_large],
		capitalism: [null, i.capitalism_boiler, i.capitalism_boiler_large],
	}
	var kinds = ['hull', 'boiler', 'large_boiler']
	var hulls = global.has('createdeco')

	Object.keys(families).forEach(metal => {
		var members = families[metal]
		if (members[0] && hulls) {
			R.remove({ id: 'design_decor:stonecutting/cyllinder/' + metal + '_cyllinder' }, e)
			R.remove({ id: 'design_decor:stonecutting/cyllinder/' + metal + '_boiler_large' }, e)
		}
		members.forEach((from, f) => members.forEach((to, t) => {
			if (f == t || !from || !to || (!hulls && (f == 0 || t == 0))) return
			R.stonecutting(to, from, e, 'train_hull/' + metal + '_' + kinds[t] + '_from_' + kinds[f])
		}))
	})
})
