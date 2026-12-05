// Creative Common: #creativecommon:faraday_armor, the armor whose full set blocks every electric source (effect/Shocked,
// TODO effects #30).
ServerEvents.tags('item', e => {
	var i = global.item
	if (!i.t_faraday_armor) return // a Creative Common jar without the key
	global.tags.add(e, i.t_faraday_armor, [i.armor_faraday_head, i.armor_faraday_chest, i.armor_faraday_legs, i.armor_faraday_feet])
})
