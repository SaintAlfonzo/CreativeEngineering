// SPDX-License-Identifier: GPL-3.0-only
// requires: creativeequipment
// Creative Equipment. Hardened leather uses (gear/tuning #8): the backpack, the saddle and leather horse armor take
// #forge:leather/hardened (Wardrobe's hardened leather or Immersive Engineering's ersatz leather, tags/equipmenttags.js)
// in place of plain leather. The higher backpacks are upgrades of this one, so they carry the cost.

ServerEvents.recipes(e => {
global.CEQ.recipes(() => {
	const R = global.NCH.forPack('creativeequipment')
	var i = global.item

	// neither mod: the tag is empty and the vanilla recipes stay
	if (!global.has('wardrobe') && !global.has('immersiveengineering')) return

	// The type is Sophisticated Backpacks' own: its serializer gives the backpack its default colors
	if (global.has('sophisticatedbackpacks')) {
		R.remove({ id: 'sophisticatedbackpacks:backpack' }, e)
		R.shapedCustom('sophisticatedbackpacks:basic_backpack', i.sophisticatedbackpacks_backpack, ['SLS', 'SCS', 'LLL'],
			{ S: i.any_string, C: i.wooden_chest, L: i.t_leather_hardened }, e, 'backpack')
	}

	R.shaped(Item.of(i.saddle), ['LLL', 'LTL'], { L: i.t_leather_hardened, T: i.tripwire_hook }, e, 'saddle')

	R.remove({ id: 'minecraft:leather_horse_armor' }, e)
	R.shaped(Item.of(i.leather_horse_armor), ['  L', 'LLL', 'L L'], { L: i.t_leather_hardened }, e, 'leather_horse_armor')
})
})
