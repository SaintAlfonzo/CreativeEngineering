// requires: creativedelight
// requires: delightful
// Delightful 3.8.1 tags the backported items need (feature_writeup/delightful.md 3.2): 3.4.1 has none of them. Contents
// as 3.8.1's, limited to items in the pack.
ServerEvents.tags('item', e => {
	if (!global.CD || !global.CD.on('delightful') || !Item.exists(global.item.cantaloupe_seeds)) return
	var i = global.item
	var t = global.tags
	t.add(e, i.any_knife, [i.aluminum_knife, i.certus_quartz_knife, i.fluix_knife])
	t.add(e, i.t_seeds, [i.cantaloupe_seeds, i.mini_melon_seeds, i.mini_pumpkin_seeds])
	t.add(e, i.t_matcha, i.matcha)
	t.add(e, i.t_cooked_nuts, [i.roasted_acorn, i.roasted_peanut])
	t.add(e, i.t_nut_butter, i.nut_mash_jar)   // nut mash is the one nut butter (merges/dishes #7)
	t.add(e, i.t_crops_cactus, i.cactus_flesh)
	// 3.8.1: blaze powder and #forge:vegetables/spicy (empty here); the pack's spicy vegetable is the ghost pepper
	t.add(e, i.t_hot_spices, [i.blaze_powder, i.t_chilipepper])
})

// The Mini Pumpkin breaks with an axe or a knife, like the mini melon and mini cantaloupe (tags in Delightful's jar)
ServerEvents.tags('block', e => {
	if (!global.CD || !global.CD.on('delightful') || !Item.exists(global.item.mini_pumpkin)) return
	var b = global.blocks
	global.tags.add(e, b.t_mineable_axe, b.mini_pumpkin)
	global.tags.add(e, b.t_fd_mineable_knife, b.mini_pumpkin)
})

// Delightful items in the pack's food and cooking item tags (split by the mod owning each entry). Not behind the
// 3.8.1 backport check above.
ServerEvents.tags('item', e => {
	if (!global.CD || !global.CD.on('delightful')) return
	var i = global.item
	var t = global.tags
	// nut dough is a plain dough: bread, pasta and every recipe that takes any dough (baking/baked-goods #27)
	t.add(e, i.any_dough, i.nut_dough)
	// meals (TODO dishes/meals #1, #2): cooked veggies for heatless soups and stews (minecraft/tags.js has the rule)
	t.add(e, i.t_soup_veggie_cooked, i.cactus_steak)
	// fruit salad slices (the rest: minecraft/tags.js, fruitsdelight/tags.js)
	t.add(e, i.t_fruit_salad_slice, i.cantaloupe_slice)
	// Field salad slots: creativedelight/meal_tags.js
	// cooked meat (the other entries: minecraft, farmersdelight, alexsmobs, alexsdelight, quark tags.js). The venison
	// is a removed item; _core/removed_item_tags.js strips it again after the CD tag scripts.
	t.add(e, 'forge:cooked_meat', [
		i.venison_chops_cooked,
	])
})
