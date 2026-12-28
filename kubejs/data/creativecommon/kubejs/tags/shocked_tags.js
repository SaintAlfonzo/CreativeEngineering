// Creative Common: #creativecommon:faraday_armor, the armor whose full set blocks every electric source (effect/Shocked,
// TODO effects #30), Faraday and Dragon Loot armor.
ServerEvents.tags('item', e => {
	var i = global.item
	if (!i.t_faraday_armor) return // a Creative Common jar without the key
	global.tags.add(e, i.t_faraday_armor, [i.armor_faraday_head, i.armor_faraday_chest, i.armor_faraday_legs, i.armor_faraday_feet])
	// Dragon Loot armor counts as Faraday armor: a full set, mixed with Faraday pieces too, blocks every electric source,
	// the boots and leggings stop live wire holds (plan_shocked_electrified.md R110). Not the gloves' safe hands: the
	// chestplates give those through Engineering's creativeengineering:gloved_chest.
	global.tags.add(e, i.t_faraday_armor, [i.dragon_helmet, i.dragon_chestplate, i.upgraded_dragon_chestplate, i.dragon_leggings,
		i.dragon_boots].filter(id => id))
	if (!i.t_faraday_gloves) return
	// worn, safe to mine and use live blocks (Engineering electrified/Rows); the chestplate acts as the gloves
	global.tags.add(e, i.t_faraday_gloves, Item.exists(i.faraday_glove) ? i.faraday_glove : [])
	global.tags.add(e, i.t_faraday_chestplate, i.armor_faraday_chest)
})
