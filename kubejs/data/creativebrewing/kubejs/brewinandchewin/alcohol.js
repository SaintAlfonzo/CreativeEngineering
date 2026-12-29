// requires: creativebrewing
// requires: brewinandchewin
// Brewin' and Chewin' (backport) recipe changes: feature_writeup/alcohol.md 8.6 and 8.7. Brewin' dishes are Creative
// Delight's (kubejs/data/creativedelight/kubejs/brewinandchewin/recipes.js). The Vinery rows are in
// ../vinery/alcohol.js. Recipe ids are creativebrewing:<type>/<suffix>. The port's data
// stays 4.5.0, so each change removes the upstream id and adds the pack recipe here.
ServerEvents.recipes(e => {
if (!global.CB || !global.CB.on('brewinandchewin')) return
global.CB.recipes(() => {

console.log('alcohol recipes starting')

var i = global.item
var f = global.fluid
var R = global.NCH.forPack('creativebrewing')

//######################### Pickling moves to the Pickling Jar ######################### The keg is for beer fluids, the
// cask for wine, the Vintage Pickling Jar for all pickling (vintage_delight.md S7, 3.2). Same inputs as the keg; the
// 250 mB of honey becomes a honey bottle; the jar's pickle time. Brewin's kimchi is removed (merges/dishes #9, owner):
// Vintage Delight's kimchi wins and this recipe is not carried over; Creative Delight's vintagedelight/recipes.js has
// the kimchi recipes.
R.remove({ id: 'brewinandchewin:fermenting/kimchi' }, e)
// Pickled Pickles are merged into Creative Delight's Pickled Sea Pickle (sea pickles + salt, no honey; TODO
// dishes/pickles-and-ferments #1), so the honey recipe is not rebuilt.
R.remove({ id: 'brewinandchewin:fermenting/pickled_pickles_from_honey' }, e)

//######################### Keg fermenting #########################
// Days (creative-brewing #5): drinks brewed from plain liquids 4, drinks brewed from another keg drink 2, cheese and
// other food 1 (the helper's default); the recipes that stay as the port ships them follow the same table
// Flaxen Cheese: 2.0's shape (brown mushroom x2, sugar). Both cheeses take cow or goat milk, not nut milk
// (#creativedelight:animal_milk, TODO dishes/ingredients #35; Creative Delight creativedelight/milk.js)
R.remove({ id: 'brewinandchewin:fermenting/flaxen_cheese_from_milk' }, e)
R.bncFermenting(Fluid.of(f.flaxen_cheese, 1000), [i.brown_mushroom, i.brown_mushroom, i.any_sweetener_brewing], f.t_animal_milk, e, 'flaxen_cheese_from_milk',
	{ temperature: 4, category: 'meals' })
// Scarlet Cheese: upstream's ingredients (crimson fungus, nether wart, sugar), animal milk
R.remove({ id: 'brewinandchewin:fermenting/scarlet_cheese_from_milk' }, e)
R.bncFermenting(Fluid.of(f.scarlet_cheese, 1000), [i.crimson_fungus, i.nether_wart, i.sugar], f.t_animal_milk, e, 'scarlet_cheese_from_milk',
	{ temperature: 5, category: 'meals' })

// Pale Jane: any bark, not just Farmer's Delight's. #creativecommon:bark is Immersive Weathering's barks only; without
// Immersive Weathering (the chain alone) it is empty and Farmer's Delight's tree bark stands in (creativebrewing/publish #4)
R.remove({ id: 'brewinandchewin:fermenting/pale_jane_from_rice_wine' }, e)
var paleJaneBark = Ingredient.of(i.any_bark).getStacks().isEmpty() ? i.tree_bark : i.any_bark
R.bncFermenting(Fluid.of(f.pale_jane, 1000), [i.honey_bottle, paleJaneBark, i.lily_of_the_valley, i.any_sweetener_brewing], f.rice_wine, e, 'pale_jane_from_rice_wine',
	{ temperature: 4, days: 2 })

// Grain for beer, mead and vodka: 2 hops with Hearth and Harvest (mod-additions #64), else wheat
var GRAIN = global.CD && global.CD.on('hearthandharvest') ? [i.hops, i.hops] : [i.wheat]

// Beer: dandelion in place of wheat seeds
R.remove({ id: 'brewinandchewin:fermenting/beer_from_water' }, e)
R.bncFermenting(Fluid.of(f.beer, 1000), GRAIN.concat([i.dandelion, i.brown_mushroom]), f.water, e, 'beer_from_water', { days: 4 })

// Mead: red mushroom in place of wheat seeds (the only mead now; Vinery's is gone, alcohol.md B7.6)
R.remove({ id: 'brewinandchewin:fermenting/mead_from_honey' }, e)
R.bncFermenting(Fluid.of(f.mead, 1000), GRAIN.concat([i.red_mushroom, i.sweet_berries]), f.honey, e, 'mead_from_honey', { days: 4 })

// Vodka: hops in place of wheat; without Hearth and Harvest upstream's recipe stays
if (GRAIN.length > 1) {
	R.remove({ id: 'brewinandchewin:fermenting/vodka_from_water' }, e)
	R.bncFermenting(Fluid.of(f.vodka, 1000), [i.potato].concat(GRAIN, [i.wheat_seeds]), f.water, e, 'vodka_from_water', { days: 4 })
}

// Bloody Mary: salt in place of sweet berries
R.remove({ id: 'brewinandchewin:fermenting/bloody_mary_from_vodka' }, e)
R.bncFermenting(Fluid.of(f.bloody_mary, 1000), [i.tomato, i.cabbage, i.salt], f.vodka, e, 'bloody_mary_from_vodka',
	{ temperature: 4, days: 2 })

// Rice Wine: two rice
R.remove({ id: 'brewinandchewin:fermenting/rice_wine_from_water' }, e)
R.bncFermenting(Fluid.of(f.rice_wine, 1000), [i.rice, i.rice, i.brown_mushroom], f.water, e, 'rice_wine_from_water', { days: 4 })

// Steel Toe Stout: any metal dust (iron ingot when the tag is empty) and blaze powder (its Resistance II, 90 s is in the port)
R.remove({ id: 'brewinandchewin:fermenting/steel_toe_stout_from_strongroot_ale' }, e)
// An empty #creativecommon:metal_dusts (the chain alone has no dust mod) falls back to an iron ingot
var steelToeMetal = Ingredient.of(i.t_metal_dusts).getStacks().isEmpty() ? i.ingot_iron : i.t_metal_dusts
R.bncFermenting(Fluid.of(f.steel_toe_stout, 1000), [steelToeMetal, i.crimson_fungus, i.nether_wart, i.blaze_powder], f.strongroot_ale, e,
	'steel_toe_stout_from_strongroot_ale', { temperature: 1, days: 2 })

// Dragon Brew (mod-integration #107): dragon's breath brews to Dragon Tonic, which only goes on to Dragon Brew. It takes
// Hostile Delight's Ender Cream and Create: Central Kitchen's dragon's breath fluid; keg only
if (global.CD && global.CD.on('hostiledelight') && global.has('create_central_kitchen')) {
	// the bottle is named: Quark's Effective Dragon Breath takes the craft remainder off dragon's breath
	R.bncPouring(i.dragon_breath, f.dragon_breath, e, 'dragon_breath', 250, i.glass_bottle, true)
	R.bncFermenting(Fluid.of(f.dragon_tonic, 1000), [i.chorus_fruit, i.amethyst_shard, i.magicalbutter], f.dragon_breath, e,
		'dragon_tonic_from_dragon_breath', { days: 4 })
	R.bncFermenting(Fluid.of(f.dragon_brew, 1000), [i.popped_chorus_fruit].concat(GRAIN), f.dragon_tonic, e,
		'dragon_brew_from_dragon_tonic', { days: 2 })
}

//######################### Spout and drain #########################
// A tankard holds 250 mB, as the keg pours. The cheese fluids stay keg-only (they can't be poured back in 4.5.0 either).
;[
	[i.beer, f.beer], [i.vodka, f.vodka], [i.brewinandchewin_mead, f.mead], [i.egg_grog, f.egg_grog],
	[i.strongroot_ale, f.strongroot_ale], [i.rice_wine, f.rice_wine], [i.glittering_grenadine, f.glittering_grenadine],
	[i.steel_toe_stout, f.steel_toe_stout], [i.pale_jane, f.pale_jane], [i.saccharine_rum, f.saccharine_rum],
	[i.salty_folly, f.salty_folly], [i.bloody_mary, f.bloody_mary], [i.red_rum, f.red_rum],
	[i.withering_dross, f.withering_dross], [i.kombucha, f.kombucha], [i.dread_nog, f.dread_nog],
	[i.dragon_brew, f.dragon_brew],
].forEach(([drink, fluid]) => {
	var name = drink.split(':')[1]
	R.createFilling(drink, [i.tankard, Fluid.of(fluid, 250)], e, name)
	R.createEmptying([i.tankard, Fluid.of(fluid, 250)], drink, e, name)
})

})
})
