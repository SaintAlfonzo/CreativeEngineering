// requires: creativedelight
// SPDX-License-Identifier: GPL-3.0-only
// Toxin food tags (TODO ocean-foods #1, #2; ruling OC1). Creative Common's Toxin rolls on them when one is eaten:
//   #creativecommon:toxin/raw     raw poisonous fish, and cans of it: 25%
//   #creativecommon:toxin/cooked  cooked, or in a dish (cans of those too): 0.5%
// Poisonous fish: pufferfish (and Ocean's Delight fugu), Upgrade Aquatic lionfish, Alex's Mobs blobfish (each raw item
// already poisons). Items of absent mods are skipped by the helper.
ServerEvents.tags('item', e => {
	if (!global.CD) return
	var t = global.tags
	var i = global.item

	t.add(e, i.t_toxin_raw, [
		i.pufferfish, i.fugu_slice, i.lionfish, i.blobfish,
		i.canned_pufferfishs, i.canned_raw_lionfish, i.canned_blobfish,
	])
	t.add(e, i.t_toxin_cooked, [
		i.cooked_lionfish, i.canned_cooked_lionfish,
		i.fugu_roll, i.pufferfish_broth, i.canned_pufferfish_broth, i.plate_of_stuffed_pufferfish,
	])
})
