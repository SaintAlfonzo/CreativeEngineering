// requires: vintagedelight
// Vintage Delight item changes (TODO ports/vintageport). Creative Delight startup script, loaded from the jar after the
// pack's startup_scripts, so global.item and global.removedItems exist here. Restart to apply.

// Salted cod and salmon are out (vintageport #11): hidden in JEI, tags stripped; their crafts are removed in
// data/creativedelight/kubejs/vintagedelight/recipes.js. Surstromming stays.
global.removedItems.push(global.item.salted_cod, global.item.salted_salmon)

// Vintage's cheese is out (dairy-fats-and-batter #13): wheel, slice, mold and curds are hidden in JEI, tags stripped, ids
// kept; their recipes are removed in data/creativedelight/kubejs/vintagedelight/recipes.js. Dishes take any cheese
// (#forge:cheese).
global.removedItems.push(global.item.cheese_wheel, global.item.cheese_slice, global.item.cheese_mold, global.item.cheese_curds)

// One kimchi (merges/dishes #9, owner): Vintage's kimchi wins. Brewin's kimchi is removed, not merged: hidden in JEI,
// tags stripped, its recipes not carried over (Creative Brewing's alcohol.js drops the pack's jar recipe). The new
// kimchi recipes are in data/creativedelight/kubejs/vintagedelight/recipes.js; the id is in Creative Brewing's
// swaps/removed.json.
if (global.has('brewinandchewin')) global.removedItems.push(global.item.kimchi)

// One nut butter (merges/dishes #7, owner): Vintage's nut mash jar is the only one. The nut mash bottle,
// Delightful's nut butter and its Nut Butter and Jelly Sandwich merge (swaps merges_vintagedelight.json,
// merges_delightful.json); Delightful's nut dough is removed with its recipe (delightful/recipes.js).
if (global.has('delightful')) global.removedItems.push(global.item.nut_dough)

// Ghost charcoal is edible (vintageport #13): no hunger, eaten at any time, Wither I 5 s and Fire Resistance 3 min.
// Still a furnace fuel.
// An absolute row of global.foodValueCopies (applied by creativedelight/food_value_copies.js).
global.foodValueCopies = global.foodValueCopies || {}
global.foodValueCopies.ghost_charcoal = { absolute: { nutrition: 0, saturationMod: 0, alwaysEat: true,
	effects: [{ effect: 'wither', ticks: 100 }, { effect: 'fire_resistance', ticks: 3600 }] } }

// A raw ghost pepper gives Rage Aura I for 10 s; hunger and saturation stay
global.foodValueCopies.ghost_pepper = { absolute: { keepEffects: true, dropEffects: ['rage_aura'],
	effects: [{ effect: 'rage_aura', ticks: 200 }] } }

// Pickled Sea Pickle (TODO dishes/pickles-and-ferments #1): sea pickles from the Pickling Jar, no honey (recipe in
// data/creativedelight/kubejs/vintagedelight/recipes.js). It replaces Brewin' and Chewin's Pickled Pickles, which merge
// into it (the pair is in item_merges.js here; recipes, loot and inventories swap). Values: the Pickled
// Pickles' 4 hunger, modifier 0.3, eaten fast like a Pickle. Art: Vintage's pickle (GPL) in the sea pickle's colors
// (textureswapper/palette_swap.py), kubejs/assets/creativeengineering/textures/item/pickled_sea_pickle.png (the owner's pick).
var reg = global.reg.forPack('creativedelight')
StartupEvents.registry('item', e => {
	reg.item(e, global.item.pickled_sea_pickle).displayName('Pickled Sea Pickle').food(f => {
		f.hunger(4).saturation(0.3).fastToEat(true)
	})
	// Enzymes (dishes/pickles-and-ferments #5): ground mushrooms, the better starter for vinegar (recipes: enzymes.js and
	// jams.js in data/creativedelight/kubejs/vintagedelight/). Not food.
	reg.item(e, global.item.enzymes).displayName('Enzymes').texture('creativedelight:item/enzymes')
})

// One salt (TODO food/seasoning #6): Vintage's pink salt dust is the pack's salt, so The Salt's salt merges into it;
// The Salt's Salt Block stays (its shape in Vintage's colors, textureswapper/salt/make_salt.py) and Vintage's merges
// into it. The salt bucket is gone (no water bucket -> salt bucket smelt). The pairs: item_merges.js here; server
// half: data/creativedelight/kubejs/vintagedelight/recipes.js.
global.removedItems.push(global.item.salt_bucket)

// Jams are mason jars only (TODO dishes/jams #1, #3, owner): the jam and relish bottles are out, and Vintage's sweet
// berry and glow berry jams go too (Fruits Delight has both). Hidden in JEI, tags stripped; their recipes are removed
// in data/creativedelight/kubejs/vintagedelight/jams.js. The pepper jam jar and the relish jar stay; the relish jar is
// an ingredient, not a jam. The grape and cherry jam jars are pack additions to the Vintage port.
global.removedItems.push(global.item.sweet_berry_jam_bottle, global.item.glow_berry_jam_bottle, global.item.pepper_jam_bottle,
	global.item.relish_bottle, global.item.sweet_berry_jam_jar, global.item.glow_berry_jam_jar)

// Mason jars only (decided TODO dishes/jams #1, items/jars #9): the vinegar and apple sauce bottles go too; their jars
// stay with their own food values. The bottles merge into the jars (item_merges.js here: recipes, loot and inventories
// swap; the merge also lists them as removed items); their bottle <-> jar crafts are removed in
// data/creativedelight/kubejs/vintagedelight/jams.js.

// Bottle jams become mason jar jams (dishes/jams #1): Fruits Delight's 22 jams and Upgrade Aquatic's mulberry jam leave
// an empty mason jar, eaten (Fruits Delight's FDFoodItem returns its crafting remainder) or used in a craft. Upgrade
// Aquatic's eat-return is hard-coded: CD mixin upgrade_aquatic/MulberryJamMasonJarMixin. Their recipes take the jar
// instead of the glass bottle (jams.js). The Fruits Delight jam ids come from the item dict (every fruitsdelight:*_jelly).
ItemEvents.modification(e => {
	var i = global.item
	var jar = Item.of(i.empty_mason_jar).getItem()
	var jams = Object.keys(i).filter(k => /_jelly$/.test(k) && String(i[k]).indexOf('fruitsdelight:') === 0).map(k => i[k])
	if (Platform.isLoaded('upgrade_aquatic')) jams.push(i.mulberry_jam_bottle)
	jams.forEach(id => {
		if (!Platform.isLoaded(String(id).split(':')[0])) return
		e.modify(id, item => item.setCraftingRemainder(jar))
	})
})

// Vinegar (plan_scratch_bugfix_1103 5.5, owner): drinking the vinegar jar gives Nausea 10 s. Its Nourishment is removed
// by the comfort rule (comfort_nourishment.json `vinegar_jar: none`, which touches only Comfort / Nourishment, so this
// effect stays). Vinegar used as an ingredient or can additive adds nothing to the dish; no Foul Taste effect.
ItemEvents.modification(e => {
	e.modify(global.item.vinegar_jar, item => item.setFoodProperties(fb => fb.effect(global.effect.nausea, 200, 0, 1.0)))
})
