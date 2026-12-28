// requires: hostiledelight
// Hostile Delight item changes. Creative Delight startup script, loaded from the jar after the pack's startup_scripts,
// so global.item and global.removedItems exist here. Restart to apply.

// Prepared Sea Pickle is out (TODO dishes/pickles-and-ferments #12): hidden in JEI, tags stripped. Its recipes
// (upstream's broken one and the pack's cutting board one) are removed in
// data/creativedelight/kubejs/hostiledelight/recipes.js.
global.removedItems.push(global.item.preparedseapickle)

// Frozen Flesh is out (TODO largecontent/mod-additions #44): same handling; its snowball and rotten
// flesh recipe is removed in the same recipes.js.
global.removedItems.push(global.item.frozen_flesh)

// Ghast tentacles and all their uses are out (owner ruling, TODO hostile-delight #9): the tentacle, Grilled Ghast,
// Ghast Blood, Ghast Brew, Ghast Pudding, Ghastly Ice Cream, Ghast Roll and Swelling Cookie. Same handling; the
// tentacle leaves the ghast's drops (data creativedelight/kubejs/hostiledelight/loot.js), the recipes go in recipes.js.
global.hostileGhastItems = ['ghasttentacle', 'grilledghast', 'ghastblood', 'ghastbrew', 'ghastpudding',
	'ghastbloodicecream', 'ghastroll', 'ghastcookie'].map(k => global.item[k])
global.hostileGhastItems.forEach(id => global.removedItems.push(id))

// The rest of the removal list (largecontent/mod-additions #44): the burger and sandwich on ground guardian, three
// cookies, the jelly and the drinks. Ids and stacks stay. Its Guardian Ratty, Guardian Soup, Bone Gelatin and Crawling
// Cookie are merged instead (swaps/merges_hostiledelight*.json). The Dragon Tonic merges into
// Creative Brewing's Dragon Brew (swaps/merges_hostiledelight_dragon_brew.json) and is hidden here without that mod.
global.hostileRemovedItems = ['guardianburger', 'guardiansandwich', 'guardiancookie', 'magmacookie', 'pearlcookie',
	'magmajelly', 'hostiledelight_soda', 'blazingale', 'marinecocktale', 'sunsetade']
	.concat(global.has('brewinandchewin') ? [] : ['dragontonic']).map(k => global.item[k])
global.hostileRemovedItems.forEach(id => global.removedItems.push(id))
global.removedItems.push('kubejs:incomplete_guardianburger', 'kubejs:incomplete_guardiansandwich')

// Rotten foods (largecontent/mod-additions #48, plan_owner_rows_1120.md R1): food type hazard like rotten flesh and the
// rotten apple (food_types.json), each with a 20% chance of Poison II for 5 s. Hunger and saturation stay.
// Eaten effects (largecontent/mod-additions #43): upstream gives them in code when the food is finished, so no tooltip,
// JEED page or can knew them. They are food properties here and mixin/hostiledelight/PlainEffectProceduresMixin.java stops
// the code of the same foods. Times as upstream, except the Blazing Apple and the Blazing Sauce
// (Fire Resistance 3 min); the Spiked Tartare's effects are in creativedelight/seafood_effects.js. Glowing, Fire Resistance, Water Breathing, Night Vision, Nausea and
// Dioxide are level I, since level II of them does nothing more. Aurora Soup, Slime Gummy, Ender Cream and its cookie
// keep their code (they remove effects or give experience); Ender Substance keeps its 8 damage and shows its Resistance
// here: kubejs/assets/creativedelight/kubejs/hostiledelight/tooltips.js. Applied by creativedelight/food_value_copies.js.
global.foodValueCopies = global.foodValueCopies || {}
;(() => {
	var ef = global.effect
	var poison = { effect: ef.poison, ticks: 100, amplifier: 1, chance: 0.2 }
	var rows = {
		rottenham: [{ effect: ef.hunger, ticks: 300, amplifier: 1 }, poison],
		cookedrottenham: [poison], rottenpie: [poison], friedturtleegg: [poison], suspiciousbaconandaggs: [poison],
		greenpie: [{ effect: ef.nausea, ticks: 600 }, poison],
		blazecookie: [{ effect: ef.strength, ticks: 360, amplifier: 2 }],
		blazingapple: [{ effect: ef.fire_resistance, ticks: 3600 }, { effect: ef.absorption, ticks: 600, amplifier: 2 }],
		ardentsauce: [{ effect: ef.fire_resistance, ticks: 3600 }],
		caveskewer: [{ effect: ef.glowing, ticks: 60 }, { effect: ef.hunger, ticks: 60, amplifier: 7 }],
		endersubstance: [{ effect: ef.resistance, ticks: 600, amplifier: 3 }],
		glimmeringchowder: [{ effect: ef.regeneration, ticks: 120, amplifier: 3 }],
		glowapple: [{ effect: ef.glowing, ticks: 300 }, { effect: ef.haste, ticks: 300, amplifier: 3 }],
		glowbread: [{ effect: ef.glowing, ticks: 60 }],
		glowgummy: [{ effect: ef.glowing, ticks: 12000 }],
		glowingsauce: [{ effect: ef.glowing, ticks: 180 }],
		glowpasta: [{ effect: ef.glowing, ticks: 1800 }, { effect: ef.night_vision, ticks: 1800 }],
		glowwaxshuffle: [{ effect: ef.glowing, ticks: 600 }, { effect: ef.haste, ticks: 600, amplifier: 2 },
			{ effect: ef.absorption, ticks: 600, amplifier: 3 }],
		guardianfillet: [{ effect: 'hostiledelight:dioxide', ticks: 600 }],
		magmabrownie: [{ effect: ef.absorption, ticks: 600, amplifier: 2 }, { effect: ef.fire_resistance, ticks: 1200 }],
		popsiclime: [{ effect: ef.jump_boost, ticks: 120, amplifier: 3 }],
		seacucumbertea: [{ effect: ef.water_breathing, ticks: 1800 }],
		silmesyrup: [{ effect: ef.slowness, ticks: 600, amplifier: 2 }, { effect: ef.jump_boost, ticks: 600, amplifier: 4 }],
		slimestew: [{ effect: ef.jump_boost, ticks: 1000, amplifier: 1 }],
	}
	Object.keys(rows).forEach(k => global.foodValueCopies.absolute(k, { effects: rows[k] }))
	// The Blazing Apple is an apple with more: its saturation modifier, 6 hunger. The sauce has the same Fire Resistance
	global.foodValueCopies.absolute('blazingapple', { nutrition: 6, saturationMod: 0.3 })
})()
