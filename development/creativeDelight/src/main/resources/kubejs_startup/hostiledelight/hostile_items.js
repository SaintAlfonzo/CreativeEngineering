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

// Rotten foods (largecontent/mod-additions #48, plan_owner_rows_1120.md R1): food type hazard like rotten flesh and the
// rotten apple (food_types.json), each with a 20% chance of Poison II for 5 s. Hunger and saturation stay.
ItemEvents.modification(e => {
	var i = global.item
	;[i.rottenham, i.cookedrottenham, i.rottenpie, i.greenpie, i.friedturtleegg, i.suspiciousbaconandaggs].forEach(id =>
		e.modify(id, item => item.setFoodProperties(fb => fb.effect(global.effect.poison, 5 * 20, 1, 0.2))))
})
