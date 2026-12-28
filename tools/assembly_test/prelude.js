// SPDX-License-Identifier: GPL-3.0-only
// Stubs for tools/assembly_clash.py (run by AsmRun.java): every mod counts as loaded, every item exists, every tag is
// filled. __E, the event object, and the game's classes are the Any objects of AsmRun.java.
var global = {};
var console = { log: function () {}, info: function () {}, warn: function () {}, error: function () {} };
var Platform = { isLoaded: function () { return true }, getMods: function () { return {} }, isClientEnvironment: function () { return false } };
var JsonIO = { parseRaw: function (text) { return JSON.parse(String(text)) }, parse: function (text) { return JSON.parse(String(text)) }, read: function () { return null }, write: function () {} };
var __pending = [], __tags = [], __recipes = [];
var __loaded = function (file) { __pending.forEach(function (p) { p.row.file = file; p.to.push(p.row) }); __pending = [];
	if (/neoCraftHelper\.js$/.test(file)) global.NCH.cfg = function (defaults) { return defaults };   // no config classes here: shipped defaults
};
var StartupEvents = { postInit: function () {}, init: function () {}, registry: function (type, cb) { if (type == 'item') cb(__E) }, modifyCreativeTab: function () {} };
var ServerEvents = {
	recipes: function (cb) { __pending.push({ to: __recipes, row: { fn: cb, type: '' } }) },
	tags: function (type, cb) { __pending.push({ to: __tags, row: { fn: cb, type: String(type) } }) },
};
['afterRecipes', 'loaded', 'unloaded', 'tick', 'highPriorityData', 'lowPriorityData', 'commandRegistry', 'command', 'blockLootTables',
	'entityLootTables', 'chestLootTables', 'genericLootTables', 'fishingLootTables', 'giftLootTables', 'customCommand', 'compostableRecipes',
	'recipeTypeRegistry', 'specialRecipeSerializers'].forEach(function (n) { ServerEvents[n] = function () {} });
var __stack = function (o) {
	Object.defineProperty(o, 'withChance', { value: function (c) { o.chance = c; return o } });
	Object.defineProperty(o, 'withCount', { value: function (c) { o.count = c; return o } });
	Object.defineProperty(o, 'getId', { value: function () { return o.id } });
	return o;
};
var Item = {
	exists: function () { return true },
	of: function (id, count, nbt) {
		if (id && typeof id === 'object') return id;
		var n = count, o = { id: String(id), count: typeof n === 'number' ? n : 1 };
		if (/^\d+x /.test(o.id)) { o.count = Number(o.id.split('x ')[0]); o.id = o.id.replace(/^\d+x /, '') }
		if (typeof count === 'string' || nbt) o.nbt = String(typeof count === 'string' ? count : nbt);
		return __stack(o);
	},
};
var Ingredient = { of: function (v) { var o = __stack({ ing: v }); Object.defineProperty(o, 'itemIds', { value: ['minecraft:stone'] }); return o } };
var Fluid = { of: function (id, amount) { return { fluid: String(id), amount: amount || 1000 } }, exists: function () { return true } };
