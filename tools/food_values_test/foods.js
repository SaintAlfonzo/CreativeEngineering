// SPDX-License-Identifier: GPL-3.0-only
// The game classes the food scripts use, over the foods of a foods.json (FoodRun.java). An effect added a second time with
// the same length, level and chance is one entry: the dump already has what the scripts added in the game.
var __file = '', __said = [], __modify = [];
var __say = function (text) { __said.push(String(text)) };
console.warn = function (t) { if (/food|golden|dish|comfort|effect/i.test(String(t))) __say('WARN ' + t) };
console.error = function (t) { __say('ERROR ' + t) };
var ItemEvents = {
	modification: function (fn) { __modify.push({ file: __file, fn: fn }) },
	tooltip: function () {}, rightClicked: function () {}, crafted: function () {}, foodEaten: function () {},
	toolTierRegistry: function () {}, armorTierRegistry: function () {}, entityInteracted: function () {}, dropped: function () {},
	smelted: function () {}, canPickUp: function () {}, pickedUp: function () {}, modelProperties: function () {},
};
var __effects = {}, __known = {};
JSON.parse(__effectsJson, function (k, v) { if (typeof v === 'string' && /^[a-z0-9_.-]+:[a-z0-9_\/.-]+$/.test(v)) __known[v] = true; if (/^[a-z0-9_.-]+:[a-z0-9_\/.-]+$/.test(k)) __known[k] = true; return v });
var __effect = function (id) {
	id = String(id);
	if (id.indexOf(':') < 0) id = 'minecraft:' + id;
	if (!__known[id]) return null;
	if (!__effects[id]) __effects[id] = { id: id, equals: function (o) { return !!o && o.id === id }, toString: function () { return id } };
	return __effects[id];
};
var __instance = function (effect, ticks, amplifier) {
	return { effect: effect, ticks: ticks, amplifier: amplifier || 0, getEffect: function () { return effect },
		getDuration: function () { return ticks }, getAmplifier: function () { return amplifier || 0 } };
};
var __pair = function (inst, chance) { return { inst: inst, chance: chance, getFirst: function () { return inst }, getSecond: function () { return chance } } };
var __food = function (p) {
	p.getNutrition = function () { return p.n };
	p.getSaturationModifier = function () { return p.s };
	p.isMeat = function () { return p.meat };
	p.canAlwaysEat = function () { return p.always };
	p.isFastFood = function () { return p.fast };
	p.getEffects = function () {
		var l = p.fx.slice();
		Object.defineProperty(l, 'size', { value: function () { return p.fx.length } });
		Object.defineProperty(l, 'get', { value: function (i) { return p.fx[i] } });
		return l;
	};
	return p;
};
var __fresh = function () { return { n: 0, s: 0, meat: false, always: false, fast: false, fx: [] } };
// both builders: vanilla's FoodProperties$Builder and KubeJS's FoodBuilder (starts from the item's food)
var __builder = function (p) {
	var b = {};
	b.nutrition = b.hunger = function (n) { p.n = n; return b };
	b.saturationMod = b.saturation = function (s) { p.s = s; return b };
	b.meat = function (v) { p.meat = v === undefined ? true : v; return b };
	b.alwaysEat = b.alwaysEdible = function (v) { p.always = v === undefined ? true : v; return b };
	b.fast = b.fastToEat = function (v) { p.fast = v === undefined ? true : v; return b };
	b.effect = function (e, x, amplifier, chance) {
		var pair = typeof e === 'object' && e.getDuration ? __pair(e, x) : __pair(__instance(__effect(e), x, amplifier), chance);
		if (!pair.inst.effect) { __say('ERROR unknown effect ' + e); return b }
		var same = p.fx.some(function (o) { return o.inst.effect === pair.inst.effect && o.inst.ticks === pair.inst.ticks && o.inst.amplifier === pair.inst.amplifier && Math.abs(o.chance - pair.chance) < 1e-4 });
		if (!same) p.fx.push(pair);
		return b;
	};
	b.removeEffect = function (e) { p.fx = p.fx.filter(function (o) { return !e || !e.equals(o.inst.effect) }); return b };
	b.build = function () { return __food(p) };
	return b;
};
var __items = {}, __start = {};
JSON.parse(__foodsJson).foods.forEach(function (f) {
	var p = __fresh();
	p.n = f.nutrition; p.s = f.saturationModifier; p.meat = f.meat; p.always = f.alwaysEat; p.fast = f.fast;
	(f.effects || []).forEach(function (e) { __known[e.effect] = true; p.fx.push(__pair(__instance(__effect(e.effect), Math.round(e.seconds * 20), e.amplifier), e.chance)) });
	__start[f.id] = __food(p);
});
var __item = function (id) {
	id = String(id);
	if (!__items[id]) {
		var food = __start[id] || null;
		__items[id] = {
			id: id, getId: function () { return id }, getFoodProperties: function () { return food }, isEdible: function () { return !!food },
			setCraftingRemainder: function () {}, setMaxStackSize: function () {}, setMaxDamage: function () {},
			setFoodProperties: function (v) {
				if (typeof v !== 'function') { food = v; return }
				var p = __fresh();
				if (food) { p.n = food.n; p.s = food.s; p.meat = food.meat; p.always = food.always; p.fast = food.fast; p.fx = food.fx.slice() }
				v(__builder(p));
				food = __food(p);
			},
		};
	}
	return __items[id];
};
var __event = { modify: function (ids, fn) {
	if (ids === undefined || ids === null) { __say('ERROR modify of an item that is not in item_dict'); return }
	(Array.isArray(ids) ? ids : [ids]).forEach(function (id) { if (/^[a-z0-9_.-]+:[a-z0-9_\/.-]+$/.test(String(id))) fn(__item(id)) });
} };
var __registry = { ITEMS: { getValue: function (rl) { return __item(rl) }, getKeys: function () { return Object.keys(__start) },
	containsKey: function () { return true } }, BLOCKS: { containsKey: function () { return true } }, MOB_EFFECTS: { getValue: function (rl) { return __effect(rl) } } };
var __location = function (a, b) { var s = b === undefined ? String(a) : a + ':' + b; this.toString = function () { return s } };
var ResourceLocation = __location;
JsonIO.readString = __text;
var __stackOf = Item.of;
Item.of = function (id, count, nbt) {
	var stack = __stackOf(id, count, nbt);
	if (stack && !stack.getItem) Object.defineProperty(stack, 'getItem', { value: function () { return __item(stack.id) } });
	return stack;
};
var __classes = {
	'net.minecraftforge.registries.ForgeRegistries': __registry,
	'net.minecraft.resources.ResourceLocation': __location,
	'net.minecraft.world.food.FoodProperties$Builder': function () { return __builder(__fresh()) },
	'net.minecraft.world.effect.MobEffectInstance': function (effect, ticks, amplifier) { return __instance(effect, ticks, amplifier) },
	'net.minecraft.world.food.Foods': { PUMPKIN_PIE: __food({ n: 8, s: 0.3, meat: false, always: false, fast: false, fx: [] }) },
};
var __java = Java;
Java = { loadClass: function (name) { return __classes[name] || __java.loadClass(name) } };
var __result = function () {
	var out = {};
	Object.keys(__start).concat(Object.keys(__items)).forEach(function (id) {
		var p = __item(id).getFoodProperties();
		if (p) out[id] = { n: p.n, s: p.s, meat: !!p.meat, always: !!p.always, fast: !!p.fast,
			fx: p.fx.map(function (o) { return [o.inst.effect.id, o.inst.ticks / 20, o.inst.amplifier, o.chance] }) };
	});
	return JSON.stringify(out);
};
