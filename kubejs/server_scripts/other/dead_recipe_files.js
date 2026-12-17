// Pack script: recipes of other jars whose item does not exist in this pack. Each fails to parse at every load ("Error
// parsing recipe" / "Failed to parse recipe ... Falling back to vanilla"), so its file is switched off before the parse
// (NCH disableRaw). Recipes that load but lead nowhere are removed in dead_recipe_removal.js instead.
// Check after a mod update: a recipe whose item came back must leave this list.
ServerEvents.highPriorityData(e => {

var R = global.NCH
var ids = []
var add = (ns, paths) => paths.forEach(p => ids.push(ns + ':' + p))

// Biomes O' Plenty registers none of these here, and the other jars still ship their variants.
;['cherry', 'dead', 'fir', 'hellbark', 'jacaranda', 'magic', 'mahogany', 'palm', 'redwood', 'umbran', 'willow'].forEach(w => {
	add('create', [w + '_log', w + '_wood', 'stripped_' + w + '_log', 'stripped_' + w + '_wood'].map(p => 'cutting/compat/biomesoplenty/' + p))
	add('dramaticdoors', ['short_bop_' + w + '_door', 'tall_bop_' + w + '_door'])
	add('railways', ['', '_narrow', '_wide'].map(g => 'sequenced_assembly/track_biomesoplenty_' + w + g))
})
add('create', ['blue_hydrangea', 'burning_blossom', 'glowflower', 'lavender', 'orange_cosmos', 'pink_daffodil', 'pink_hibiscus',
	'rose', 'violet', 'wildflower', 'wilted_lily'].map(p => 'milling/compat/biomesoplenty/' + p))

// Doors of blocks that are not here (Create casings, Biome Makeover, bamboo and blossom wood).
add('dramaticdoors', ['andesite_casing', 'brass_casing', 'copper_casing', 'fleshkin', 'stripped_bamboo'].map(p => 'tall_' + p + '_door'))
add('dramaticdoors', ['andesite_casing', 'brass_casing', 'copper_casing', 'fleshkin', 'quark_blossom', 'stripped_bamboo'].map(p => 'short_' + p + '_door'))

// Golden foods whose item is gone.
add('minecraft', ['beetroot_soup', 'honey_bottle', 'milk_bucket', 'mushroom_stew', 'rabbit_stew'].map(p => 'golden_' + p))

add('alexsdelight', ['barbecue_on_a_stick'])
add('create', ['crushing/compat/ae2/deepslate_quartz_ore', 'crushing/compat/ae2/quartz_ore'])
add('create_confectionery', ['black_chocolate_recipe_6', 'chocolate_recipe_6', 'ruby_chocolate_recipe_6', 'white_chocolate_recipe_6'])
add('create_netherless', ['soul_sand_from_sequenced_assembly'])
add('create_things_and_misc', ['copper_scaffolding_craft', 'schematic_chair'])
add('creategoggles', ['module_goggle_unit'])
add('design_decor', ['item_application/crushing_wheels/special_aluminum_cylinder', 'item_application/millstones/special_aluminum_cylinder',
	'stonecutting/metals/iron/bolt', 'stonecutting/metals/iron/screw'])
add('fulleng', ['block_requester_terminal_from_part', 'part_requester_terminal_from_block'])

R.disableRaw(ids, e)
console.log('[dead recipe files] ' + ids.length + ' recipe file(s) switched off')

})
