// SPDX-License-Identifier: GPL-3.0-only
// Extra stubs for oxidation_aging_test.js (after prelude.js): a ServerEvents.recipes collector, Item.of / Fluid.of
// returning plain values, and an e.recipes.create stub that records kubejs-create calls next to e.custom.
var __serverRecipes = [];
var ServerEvents = { recipes: function (fn) { __serverRecipes.push(fn) } };
Item.of = function (id, nbt) { return id };
var Fluid = { of: function (id, amount) { return { fluid: id, amount: amount } } };
function __kjs(kind) {
	return function (out, input) {
		var r = { kind: kind, out: out, in: Array.isArray(input) ? input : [input], id: null };
		__recipes.push(r);
		return { id: function (s) { r.id = String(s); return this }, keepHeldItem: function () { r.keepHeldItem = true; return this },
			heated: function () { r.heated = true; return this } };
	};
}
__E.recipes = { create: { filling: __kjs('create.filling'), splashing: __kjs('create.splashing'), deploying: __kjs('create.deploying'),
	mixing: __kjs('create.mixing') } };
__E.shaped = __kjs('shaped');
// every fluid exists (NCH._fluidExists reads the Forge registry through these two classes)
Java.loadClass = function (n) {
	if (n === 'net.minecraftforge.registries.ForgeRegistries') return { FLUIDS: { containsKey: function () { return true } } };
	if (n === 'net.minecraft.resources.ResourceLocation') return { of: function (id) { return id } };
	// mod-integration #216: aging.js asks the member's waterAging setting (on -> staged item recipes)
	if (n === 'com.SaintAlfonzo.creativeoxidation.OxidationConfig') return { waterAging: function () { return true } };
	return {};
};
// aging.js removes Create: Dreams and Desires' copper washing recipes (jei-ordering #12)
var __removed = [];
__E.remove = function (filter) { __removed.push(filter && filter.id) };
__E.findRecipes = __E.findRecipes || function () { return { iterator: function () { return { hasNext: function () { return false } } } } };
