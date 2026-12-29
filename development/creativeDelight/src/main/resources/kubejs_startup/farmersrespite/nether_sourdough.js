// requires: farmersrespite
// Creative Delight startup script, loaded from the jar after the pack's startup_scripts, so the dicts exist here.
// Restart to apply.
//
// Nether Wart Sourdough is a dough (baking/baked-goods #27): it bakes into the Nether Sourdough Loaf
// (creativedelight/baking_ingredients.js), which took its old values (4 hunger, 0.2, Weakness). It stays edible, with
// the hunger and saturation of the plain doughs and no effects. An absolute row of global.foodValueCopies (applied by
// creativedelight/food_value_copies.js).
global.foodValueCopies = global.foodValueCopies || {}
global.foodValueCopies.nether_wart_sourdough = { absolute: { nutrition: 3, saturationMod: 0.2, effects: [] } }
