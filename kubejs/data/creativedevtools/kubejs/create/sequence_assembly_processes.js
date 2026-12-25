// requires: creativedevtools
// requires: create
// JEI showcase / test recipe: every process this pack can legally use as a Create
// Sequenced Assembly step, all in one chain, nether_star -> nether_star.
//
// "Legal" here means the recipe class implements both Create's ProcessingRecipe and its
// IAssemblyRecipe interface (verified by decompiling the installed jars, not guessed) —
// that's the only real gate; SequencedRecipe.fromJson checks exactly those two things and
// otherwise throws "Not a supported recipe type". Only 3 jars in this whole modpack
// contain any IAssemblyRecipe implementer: create, createaddition and vintageimprovements.
// That's 15 processes total, all included below:
//   Create (4):          Cutting, Deploying, Pressing, Filling
//   Create Addition (1): Rolling
//   Vintage Improvements (10): Polishing, Laser Cutting, Vibrating, Turning,
//                               Vacuumizing, Pressurizing, Curving, Hammering,
//                               Coiling, Centrifugation
//
// Explicitly NOT included because they can't be, regardless of effort — confirmed by
// checking their recipe classes' superclass, not just "no helper exists":
//   Create:            Milling, Crushing, Mixing, Compacting, Mechanical Crafting,
//                       Emptying, Splashing, Haunting, Blasting, Smoking, Sand Paper
//                       Polishing, Toolbox Dyeing — none implement IAssemblyRecipe.
//   Create Addition:    Charging, Liquid Burning — ChargingRecipe implements vanilla
//                       Recipe directly, never extends ProcessingRecipe at all, so no
//                       interface could make it eligible.
//   Immersive Engineering: Metal Press, Crusher, Alloy, Arc Furnace, Squeezer, Bottling
//                       Machine, Sawmill, Blueprint — zero Create compat in the jar.
//
// The steps come from R.steps(e, inc) (neoCraftHelper.js), which has one function per process.
//
// Transitional item: this file lives in server_scripts, so it runs after the startup
// registry phase and can't call StartupEvents.registry to make its own incomplete sprite.
// It falls back to the shared generic 'kubejs:incomplete_item' (i.incomplete) instead —
// expect NCH's "no incomplete item registered" WARN in the log for this one recipe; it's
// harmless and expected for a throwaway JEI test chain.

var R = global.NCH.forPack('creativedevtools')
console.log('Hello! The sequence assembly test event has started!')

ServerEvents.recipes(e => {
	if (!global.CDV || !global.CDV.feature('testRecipes')) return
	// creativedevtools:<type>/<suffix> recipe ids (creative_devtools.md 2)
	global.CDV.recipes(() => {
	const i = global.item
	const f = global.fluid
	const s = R.steps(e, i.incomplete)

	if (!global.has('create', 'kubejs_create')) return
	var steps = [
		s.cutting(), s.deploying(i.nether_star), s.filling(Fluid.of(f.water, 250)), s.pressing(),
		s.rolling(),
		s.polishing(), s.laserCutting(), s.vibrating(), s.turning(), s.vacuumizing(), s.pressurizing(), s.curving(),
		s.hammering(), s.coiling(), s.centrifugation(),
	].filter(step => step)

	R.createSequencedAssembly(Item.of(i.nether_star, 1), i.nether_star, steps, null, e, 'seq_test_star_all_processes', 1)
})
});

console.log('Hello! The sequence assembly test event has ended!')
