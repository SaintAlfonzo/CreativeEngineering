// requires: ends_delight
// End's Delight food values (food-tuning #1). Creative Delight startup script, loaded from the jar after the pack's
// startup_scripts. Restart to apply. An absolute row of global.foodValueCopies (creativedelight/food_value_copies.js).

// Fried Dragon Egg: Regeneration III, Strength III and Resistance III for 60 s, as the Bowl of Steamed Dragon Egg (was 240 s)
global.foodValueCopies = global.foodValueCopies || {}
global.foodValueCopies.fried_dragon_egg = { absolute: { effects: ['regeneration', 'strength', 'resistance'].map(id => ({ effect: id, ticks: 1200, amplifier: 2 })) } }
