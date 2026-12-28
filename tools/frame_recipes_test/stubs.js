// SPDX-License-Identifier: GPL-3.0-only
// Stubs for running Creative Frames' real recipe script outside the game (tools/frame_recipes_check.py), after
// tools/nch_test/prelude.js. The check writes __ITEMS (item ids that exist), __TAGS (tags with items) and __ANY_RESULT (the
// saw mixin) before this file; every recipe ends up in __out, every removal in __removed, an unknown item as an error.
var __out = [], __removed = [], __fns = [];
var ServerEvents = { recipes: function (fn) { __fns.push(fn) } };
Item.exists = function (id) { return __ITEMS[id] === 1 };
Item.of = function (id, count) { return { item: id, count: count === undefined ? 1 : count } };
Ingredient.of = function (v) { return { itemIds: __TAGS[String(v).substring(1)] === 1 ? ['x:y'] : [] } };
Java.loadClass = function (n) {
	if (n === 'com.SaintAlfonzo.creativeframes.saw.FrameSaw') return { anyResult: function () { return __ANY_RESULT } };
	return {};
};
function __stack(v) { return typeof v === 'string' ? { item: v, count: 1 } : { item: v.item, count: v.count } }
function __rec(r) { __out.push(r); return { id: function (s) { r.id = String(s); return this } } }
__E.custom = function (json) { return __rec({ type: json.type, json: json }) };
__E.shaped = function (out, pattern, keys) { return __rec({ type: 'shaped', out: __stack(out), pattern: pattern, keys: keys }) };
__E.shapeless = function (out, input) { return __rec({ type: 'shapeless', out: __stack(out), input: input }) };
__E.stonecutting = function (out, input) { return __rec({ type: 'stonecutting', out: __stack(out), input: [input] }) };
__E.remove = function (f) { __removed.push(f) };
__E.findRecipes = function () { return { iterator: function () { return { hasNext: function () { return false } } } } };
