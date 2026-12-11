// requires: creativedelight
// requires: hostiledelight
// Hostile Delight ghast loot (feature_writeup/hostile_delight.md 2.6). Hostile's jar replaces minecraft:entities/ghast
// (3 rolls x 1-3 tentacles, tears 1-2, gunpowder 1-2). Ghast tentacles and every food made from them are dropped from
// the pack (owner ruling, TODO hostile-delight #9; hostile_items.js hides them, recipes.js removes their recipes);
// the tear and gunpowder rates of Hostile's table stay.
//
// Queued with global.LOOT.rules (Creative Loot's loot engine, loot/05_tuning.js): its script pack can load after this
// one, so the rules run when the engine of the current reload exists. Creative Delight requires Creative Loot.
global.LOOT.rules(function (L) {
	L.remove(global.item.ghasttentacle)
})
