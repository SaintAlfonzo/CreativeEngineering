// requires: creativecompat
// Pack script: moved out of Creative Compat (Compat publishes compatibility fixes only; publish_readiness.md
// D1, PR-CP-01 to -03). Recipe ids keep the creativecompat namespace (forPack) so nothing already saved changes.
ServerEvents.recipes(e => {

console.log('misc mods starting')

var i = global.item
var f = global.fluid
var R = global.NCH.forPack('creativecompat')

// ============================================================
// Supplementaries
// ============================================================

//Remove pulley
R.remove({id: 'supplementaries:pulley'}, e)

// Soap
// Replace pork with animal fat. Creative Delight's Blubber and Whale Oil count too, while its [fats] switches are on
// (TODO dishes/ingredients #10); unloaded mods' fats drop out of the list.
// Delightful's Animal Oil Bottle is merged into Rustic Delight's Cooking Oil when both are loaded (CD swaps
// merges_delightful_oil.json). A merge runs replaceInput over every recipe, and KubeJS swaps the WHOLE ingredient that
// holds the merged item, so naming the bottle here collapsed the soap fats to Cooking Oil alone (r1120nv SQ-FO-08,
// TODO mod-integration #1). Name Cooking Oil in its place while the merge applies.
var oilMerged = Platform.isLoaded('delightful') && Platform.isLoaded('rusticdelight')
var SOAP_FAT = [i.animal_fat, oilMerged ? i.cooking_oil : i.animal_oil_bottle, i.fish_oil, i.tallow] // G5 (filtered by global.has below)
if (global.CD && global.CD.fats) {
	if (global.CD.fats('blubber')) SOAP_FAT.push(i.blubber)
	if (global.CD.fats('whaleOil')) SOAP_FAT.push(i.whale_oil)
}
SOAP_FAT = SOAP_FAT.filter(id => id && global.has(id)).map(id => Item.of(id, 1))
R.replaceInput({ id: 'supplementaries:soap' }, i.porkchop, SOAP_FAT, e)
//Efficient heating
if (global.has(i.soap, i.ash) && SOAP_FAT.length) R.createMixing(Item.of(i.soap, 9), [SOAP_FAT, Item.of(i.ash, 3), Fluid.of(f.water, 500)], e, 'soap_heated_mixing', 'heated')
if (global.has(i.soap, i.ash, f.plantoil)) R.createMixing(Item.of(i.soap, 2), [Item.of(i.ash, 2), Fluid.of(f.water, 250), Fluid.of(f.plantoil, 250)], e, 'soap_vegan_heated_mixing', 'heated')

// Flax is removed (F1, merges/materials #2; item_merges.md 2.22). Flax is off in supplementaries-common.toml, so
// Supplementaries' own flag recipes switch: rope from 3 string, sack from wheat and string, no flax to string, no
// flax doormat. These recipes have no flax flag and still name flax:
R.remove({id: 'supplementaries:flax_block'}, e)
R.remove({id: 'supplementaries:flax_block_uncrafting'}, e)
R.remove({id: 'supplementaries:botany_flax'}, e)
R.remove({id: 'botanypots:supplementaries/crop/flax'}, e)
R.remove({id: 'create:milling/compat/supplementaries/flax'}, e)
// Doormat (owner ruling, plan_farming_cooking_batch.md): upstream's flax shape, two Farmer's Delight straw in a row
R.shaped(i.doormat, ['SS'], { S: i.straw }, e, 'doormat_from_straw')
// Rope Netting (Supplementaries' rope, renamed in namechanges.js; merges/materials #2, item_merges.md 5.5): three
// Farmer's Delight ropes in a column, in place of the 3 string recipe
R.remove({id: 'supplementaries:rope_2'}, e)
R.shaped(Item.of(i.supplementaries_rope, 3), ['R', 'R', 'R'], { R: i.fd_rope }, e, 'rope_netting_from_rope')

// ============================================================
// Immersive Weathering
// ============================================================

// Sand and red sand layers: 1 block <-> 9 layers, lossless with the 9th layer that turns a full pile of 8 into the
// block (surface/SurfaceLayers; upstream 3 sand -> 6 layers, 4 layers -> 1 sand)
if (Platform.isLoaded('immersive_weathering')) {
	R.remove({id: 'immersive_weathering:sand_layer_block'}, e)
	R.remove({id: 'immersive_weathering:sand_from_sand_layer'}, e)
	R.remove({id: 'immersive_weathering:red_sand_layer_block'}, e)
	R.remove({id: 'immersive_weathering:red_sand_from_red_sand_layer'}, e)
	R.shapeless(Item.of(i.sand_layer_block, 9), [i.sand], e, 'sand_layers_from_sand')
	R.shaped(i.sand, ['LLL', 'LLL', 'LLL'], { L: i.sand_layer_block }, e, 'sand_from_sand_layers')
	R.shapeless(Item.of(i.red_sand_layer_block, 9), [i.red_sand], e, 'red_sand_layers_from_red_sand')
	R.shaped(i.red_sand, ['LLL', 'LLL', 'LLL'], { L: i.red_sand_layer_block }, e, 'red_sand_from_red_sand_layers')
}

// Fodder
//Replace flax bale w/ rice and straw bale
R.replaceInput({ id: 'supplementaries:fodder' },
	i.flax_block, [Item.of(i.rice_bale, 1), Item.of(i.straw_bale, 1)], e)

//Remove supplementaries crank
R.remove({id: 'supplementaries:crank'}, e)

// ============================================================
// Quark
// ============================================================

//Bamboo
//Remove quark bamboo mats
R.remove({id: 'quark:building/crafting/bamboo_mat'}, e)
R.remove({id: 'quark:building/crafting/bamboo_mat_carpet'}, e)
R.remove({id: 'quarkdelight:cutting/knife/bamboo_mat'}, e)
R.remove({id: 'quarkdelight:cutting/knife/bamboo_mat_carpet'}, e)

//Create tree fertilizer dead recipe, missing tag input but doesnt want to remove
R.remove({id: 'create:crafting/tree_fertilizer'}, e)

// Glass in machines (item-physics #17, plan_item_physics_2.md P23, P24). Furnace and blast furnace (the same list):
// every glass, pane and shard form -> 1 dirty shard (Creative Atmosphere raises the Create fan blasting count). The
// Clayworks kiln only (no smoker; fan smoking runs kiln recipes): glass -> dirty glass, pane -> dirty pane, shard ->
// dirty shard. No machine makes clear or colored shards. Cleaning: Create washing, and Supplementaries soap (kept).
R.remove({id: 'quark:tweaks/smelting/clean_glass'}, e)
R.remove({id: 'clayworks:quark/clean_glass_from_baking'}, e)
var GLASS_COLORS = ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan',
	'purple', 'blue', 'brown', 'green', 'red', 'black']
var GLASS_BLOCKS = [i.glass].concat(GLASS_COLORS.map(c => i[c + '_stained_glass']))
var GLASS_PANES = [i.glass_pane].concat(GLASS_COLORS.map(c => i[c + '_stained_glass_pane']))
var GLASS_SHARDS = [i.clear_shard].concat(GLASS_COLORS.map(c => i[c + '_shard']))
;[[GLASS_BLOCKS.concat([i.dirty_glass]), 'glass'], [GLASS_PANES.concat([i.dirty_glass_pane]), 'pane'],
	[GLASS_SHARDS, 'shard']].forEach(([inputs, kind]) => {
	R.smelting(i.dirty_shard, inputs, e, 'dirty_shard_from_' + kind, 0.1)
	R.blasting(i.dirty_shard, inputs, e, 'dirty_shard_from_' + kind, 0.1)
})
R.kilnBaking(i.dirty_glass, GLASS_BLOCKS, e, 'dirty_glass_from_glass', 0.1)
R.kilnBaking(i.dirty_glass_pane, GLASS_PANES, e, 'dirty_glass_pane_from_pane', 0.1)
R.kilnBaking(i.dirty_shard, GLASS_SHARDS, e, 'dirty_shard_from_shard', 0.1)
R.createSplashing(i.glass, i.dirty_glass, e, 'glass_from_dirty_glass')
R.createSplashing(i.glass_pane, i.dirty_glass_pane, e, 'glass_pane_from_dirty_glass_pane')
R.createSplashing(i.clear_shard, i.dirty_shard, e, 'clear_shard_from_dirty_shard')

// ============================================================
// Upgrade Aquatic
// ============================================================

// Bedrolls: removed items (gameplay/misc #10), craft and every dye recipe
R.bulk('remove', [i.bedroll, i.white_bedroll, i.orange_bedroll, i.magenta_bedroll, i.light_blue_bedroll, i.yellow_bedroll, i.lime_bedroll, i.pink_bedroll, i.gray_bedroll, i.light_gray_bedroll, i.cyan_bedroll, i.purple_bedroll, i.blue_bedroll, i.brown_bedroll, i.green_bedroll, i.red_bedroll, i.black_bedroll].map(id => [{ output: id }, e]))

// ============================================================
// Design Decor
// ============================================================

// Enchanted golden apple mechanical craft (blocks/framed-and-decor #9)
R.remove({ id: 'design_decor:mechanical_crafting/enchanted_golden_apple' }, e)

// Red, Green and Blue Container leave the pack (mod-integration #244, R108/D132 in plan_scratchpad_1214.md): hidden in
// JEI and stripped of their tags by global.removedItems (startup_scripts/removed/removed_items.js); their stonecutting
// from an Item Vault is removed here. A broken placed one drops an Item Vault
// (kubejs/data/design_decor/loot_tables/blocks/<color>_container.json); its contents spill as before.
R.bulk('remove', [i.red_container, i.green_container, i.blue_container].map(id => [{ output: id }, e]))

// Cardboard merge: Old and Weathered Cardboard Box are only made by washing, Dustrial box -> Old -> Weathered
R.remove({ output: i.cardboard_box }, e)
R.remove({ output: i.weathered_cardboard_box }, e)
R.createSplashing(i.cardboard_box, i.dustrial_decor_cardboard_box, e)
R.createSplashing(i.weathered_cardboard_box, i.cardboard_box, e)
// The cardboard sheet is merged into Dustrial Decor's cardboard (startup_scripts/removed/item_merges.js,
// merges/materials #1): its own craft goes, recipes that took it take the cardboard
R.remove({id: 'design_decor:crafting/cardboard_sheet'}, e)
// Recipes that name the cardboard take the tag (tags/misctags.js; cooking-recipes #4)
R.replaceInput({ input: i.cardboard }, i.cardboard, i.t_cardboard, e)

// Leftovers with an ingredient no item fills (cooking-recipes #4): the Item Vault from a container (the containers left the
// pack, above) and Vintage Improvements' armor trim placeholder, which only fills a JEI page
R.remove({ id: 'design_decor:stonecutting/vault_from_container' }, e)
R.remove({ id: 'vintageimprovements:hammering/auto_smithing' }, e)

// ============================================================
// Incubation
// ============================================================

// Nests, same U shape as Incubation's own hay nest (5 wheat).
// Twig nest: stock Incubation only has it from worldgen
R.shaped(i.twig_nest, ['T T', 'TTT'], { T: [i.twig, i.any_stick] }, e, 'twig_nest')
// Emu, duck and goose nests and the duck/goose egg crates: recipes ship in Incubation Additions
// (development/incubationAdditions, packs/<mod id>/data), loaded only with their bird's mod

// ============================================================
// 2x2 pet beds for mounts (Creative Compat pets/MountBedBlock, PET-52)
// ============================================================

if (Platform.isLoaded('domesticationinnovation')) {
	['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan', 'purple', 'blue',
		'brown', 'green', 'red', 'black'].forEach(color => {
		R.shaped(i['large_pet_bed_' + color], ['BB', 'BB'], { B: i['pet_bed_' + color] }, e, 'large_pet_bed_' + color)
	})
	R.shaped(i.hay_bed, ['HHH', 'PPP'], { H: i.hay_bale, P: i.planks }, e, 'hay_bed')
}

// ============================================================
// Any water bucket, any leaves, any grass (1.4.0 rulings B14 and B13)
// ============================================================

// The wooden water bucket works where the water bucket does and comes back empty. Left on the metal bucket: recipes that
// turn the bucket itself into something (Colored Water's dyed buckets, redstone acid, D&D's freezing), where a wooden
// one would come back as metal.
;[
	{ mod: 'davebuildingmod', input: i.water_bucket },
	{ id: 'create:crafting/appliances/dough' },
	{ id: 'supplementaries:soap' },
	{ id: /^lightmanscurrency:traders\/(large_)?vending_machine\/washing$/ },
	{ id: 'biomancy:clay_ball_from_stone_powder' },
	{ id: 'create_dd:crafting/fan_catalyst/splashing_sail' },
	{ id: 'redeco:dripleaf_terrarium' },
	{ id: 'cookingforblockheads:sink' },
	{ id: 'engineersdecor:independent/small_freezer_recipe' },
	{ id: 'miners_delight:copper_pot' },
	{ id: 'vintagedelight:fermenting_jar' },
	{ id: 'vintagedelight:oat_dough_from_water' },
].forEach(filter => { R.replaceInput(filter, i.water_bucket, i.t_buckets_water, e) })

R.replaceInput({ id: 'yuushya:sprouting_dirt' }, i.oak_leaves, i.t_leaves, e)
R.replaceInput({ id: 'yuushya:sprouting_dirt' }, i.birch_leaves, i.t_leaves, e)
R.replaceInput({ id: 'botania:redstone_root' }, i.fern, [i.t_grass_like, i.t_tall_grass_like], e)

// ============================================================
// Book of Tips (tooltips #29): the loading screen tips as a Patchouli book (tools/gen_tip_book.py)
// ============================================================

// 2x2: diamond and lapis over lapis and book
if (Platform.isLoaded('patchouli')) {
	R.shaped(Item.of(i.guide_book, 1, { 'patchouli:book': 'creativecompat:book_of_tips' }), ['DL', 'LB'],
		{ L: i.lapis, D: i.diamond, B: i.book }, e, 'book_of_tips')
}

console.log('misc mods finished')
})
