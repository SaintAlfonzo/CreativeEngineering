// requires: creativeengineering
// Rose gold counts as gold (TODO recipes/metal #3, owner; #7 closed as a decision plan_bugfix_1114.md 4.2). The ingot,
// nugget, dust, block and rod are already in the forge gold item tags (MCA's own tags, tags/metaltags.js); the plate and
// wire join them there, and the block is in the gold block tag too (tags/storageblocktags.js). Here every recipe that still names a literal gold item takes the gold tag instead, so rose gold
// fits all of them except golden tools and armor (below) and the recipes that make the raw gold forms themselves (gold or rose gold ore, raw, crushed,
// dust, nugget, ingot, block, bars, plate, rod, wire and their storage blocks and coils), which would turn one metal
// into the other. Everything else takes either: golden food, components, equipment, shields and magic.
// Pack scripts that name a literal gold item are edited where they are (components, redstone, process); script-added
// recipes are not reached by the swap below, so their gold-only cases (gilded blackstone, gold bars, crushed and dust
// gold blocks) keep the literal block on purpose (audit: plan_bugfix_r1118.md section 4, B8).
// Stonecutting a gold block into a gold shape (Create Deco gold sheet metal) makes gold itself, so that output is
// gold-only too. So is the gold train hull: rose gold ingots in the same ring make the rose gold hull, and the gold
// boilers are cut from the gold hull only (train_hulls.js).
ServerEvents.recipes(e => {
	var i = global.item
	var R = global.NCH.forPack('creativeengineering')

	var goldOnly = []
	var forms = ['ore', 'ds_ore', 'raw', 'raw_block', 'crushed', 'crushed_block', 'dust', 'dust_block', 'nugget', 'ingot',
		'block', 'plate', 'plate_block', 'rod', 'wire', 'wire_coil', 'coil_block']
	var keys = ['gold_bars', 'ornate_gold_bars', 'gold_sheet_metal', 'gold_hull']
	forms.forEach(f => { keys.push(f + '_gold'); keys.push(f + '_rose_gold') })
	keys.forEach(key => {
		var id = i[key]
		if (typeof id !== 'string' || id == i.na || id == i.none || !/^[a-z0-9_.-]+:[a-z0-9_./-]+$/.test(id)) return
		if (goldOnly.indexOf(id) < 0) goldOnly.push(id)
	})

	// Golden tools and armor need gold: rose gold has its own set (creativeequipment equipment/rose_gold_gear.js,
	// gear-tuning #9, plan_scratchpad_1214.md R7, R63). Golden food keeps taking either.
	var gear = ['sword', 'pickaxe', 'axe', 'shovel', 'hoe', 'knife', 'helmet', 'chestplate', 'leggings', 'boots']
		.filter(p => global.has('farmersdelight') || p != 'knife').map(p => i['golden_' + p])
	if (global.has('nethersdelight')) gear.push(i.golden_machete)
	gear.forEach(id => goldOnly.push(id))
	// Forge's own versions of these recipes already ask for the gold ingot tag, which rose gold is in
	R.replaceInput({ output: gear }, i.any_ingot_gold, i.ingot_gold, e)

	;[
		[i.ingot_gold, i.any_ingot_gold],
		[i.nugget_gold, i.any_nugget_gold],
		[i.block_gold, i.any_block_gold],
		[i.dust_gold, i.any_dust_gold],
		[i.plate_gold, i.any_plate_gold],
		[i.wire_gold, '#forge:wires/gold'],
		[i.rod_gold, i.any_rod_gold],
	].forEach(p => {
		R.replaceInput({ input: p[0], not: { output: goldOnly } }, p[0], p[1], e)
	})
})
