// priority: -50
// requires: cozys_improved_cats
// requires: creativedelight
// Cats eat the pack's raw meat and raw fish, the poisonous and minty ones aside (plan_pet_overhaul_decisions.md D13).
// After creativedelight/food_type_tags.js, which fills the two tags read here.
// Not in the folder cozys-improved-cats beside this one: KubeJS reads no priority line in a folder with hyphens.
ServerEvents.tags('item', e => {
	if (!global.CD) return
	var i = global.item
	global.tags.addMatching(e, 'cozys-improved-cats:cat_food', [i.t_food_raw_meat, i.t_food_raw_fish],
		{ except: [i.fugu_slice, i.lionfish, i.pufferfish, i.flesh_slice, i.mint_chops] })
})
