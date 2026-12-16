// requires: creativeequipment
// Rose gold armor, weapons and tools (gear-tuning #9): the vanilla shapes with rose gold ingots. The golden gear recipes
// need gold itself (creativeengineering metal/rose_gold_interchange.js).
ServerEvents.recipes(e => {
	const i = global.item
	const R = global.NCH.forPack('creativeequipment')
	const G = i.ingot_rose_gold
	const S = i.stick
	;[
		['sword', ['G', 'G', 'S']],
		['pickaxe', ['GGG', ' S ', ' S ']],
		['axe', ['GG', 'GS', ' S']],
		['shovel', ['G', 'S', 'S']],
		['hoe', ['GG', ' S', ' S']],
		['helmet', ['GGG', 'G G']],
		['chestplate', ['G G', 'GGG', 'GGG']],
		['leggings', ['GGG', 'G G', 'G G']],
		['boots', ['G G', 'G G']],
	].forEach(([piece, shape]) => {
		const keys = shape.join('').indexOf('S') < 0 ? { G: G } : { G: G, S: S }
		R.shaped(Item.of(i['rose_gold_' + piece]), shape, keys, e)
	})
})

ServerEvents.tags('item', e => {
	const i = global.item
	const t = global.tags
	const armor = [i.rose_gold_helmet, i.rose_gold_chestplate, i.rose_gold_leggings, i.rose_gold_boots]
	const tools = { swords: i.rose_gold_sword, pickaxes: i.rose_gold_pickaxe, axes: i.rose_gold_axe, shovels: i.rose_gold_shovel,
		hoes: i.rose_gold_hoe }
	Object.keys(tools).forEach(k => t.add(e, 'forge:tools/' + k, [tools[k]]))
	;['helmets', 'chestplates', 'leggings', 'boots'].forEach((k, n) => t.add(e, 'forge:armors/' + k, [armor[n]]))
	// piglins pick it up and look at it like gold
	t.add(e, 'minecraft:piglin_loved', armor.concat(Object.keys(tools).map(k => tools[k])))
})
