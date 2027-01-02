// Runs the kelp script's recipe half: the two Biomancy recipes keep their other fields and take the tag, a recipe with
// another item stays, and the crafting recipes go through replaceInput.
(function () {
	var out = [];
	function check(name, got, want) { out.push((got === want ? 'ok   ' : 'FAIL ') + name + (got === want ? '' : ': got ' + got + ', want ' + want)) }
	function recipe(id, json) { return { id: id, json: __JsonParser.parseString(json), changed: false } }
	var recipes = [
		recipe('biomancy:decomposing/kelp_decomposing', '{"type":"biomancy:decomposing","ingredient":{"count":2,"item":"minecraft:kelp"},"nutrientsCost":1}'),
		recipe('biomancy:digesting/nutrient_paste_from_digesting_kelp', '{"type":"biomancy:digesting","ingredient":{"item":"minecraft:kelp"}}')
	];
	var swaps = [];
	var e = {
		forEachRecipe: function (filter, f) { recipes.forEach(function (r) { if (r.id === filter.id) f(r) }) },
		replaceInput: function (filter, a, b) { swaps.push(filter.id + ' ' + a + ' ' + b) }
	};
	global.NCH._pruneEmptyIeOutputs = function () {};
	global.NCH._absentInFilter = function () {};
	__handlers.recipes(e);
	check('decomposing keeps its count', String(recipes[0].json), '{"type":"biomancy:decomposing","ingredient":{"count":2,"tag":"creativecommon:kelp"},"nutrientsCost":1}');
	check('digesting', String(recipes[1].json), '{"type":"biomancy:digesting","ingredient":{"tag":"creativecommon:kelp"}}');
	check('both marked changed', recipes[0].changed && recipes[1].changed, true);
	check('crafting recipes', swaps.length, 12);
	check('swap', swaps[0], 'alexsmobs:shark_tooth_arrow minecraft:kelp #creativecommon:kelp');
	check('another item stays', global.NCH.setRecipeIngredient({ id: recipes[0].id }, 'ingredient', global.item.kelp, global.item.t_kelp, e), 0);
	check('no errors', __errors.join('; '), '');
	return out.join('\n');
})()
