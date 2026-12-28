// SPDX-License-Identifier: GPL-3.0-only
// gear/tuning #8: shapedCustom writes vanilla shaped JSON under another mod's recipe type.
(function () {
	var fails = [], ok = 0
	function check(name, cond, detail) { if (cond) ok++; else fails.push(name + (detail ? ': ' + detail : '')) }
	global.NCH.ns = function () { return 'creativecommon' }
	var i = global.item
	__recipes = []; __errors = []
	global.NCH.shapedCustom('sophisticatedbackpacks:basic_backpack', i.sophisticatedbackpacks_backpack, ['SLS', 'SCS', 'LLL'],
		{ S: i.any_string, C: i.wooden_chest, L: i.t_leather_hardened }, __E, 'backpack')
	var r = __recipes[0]
	check('recorded', r != null, __errors.join('; '))
	if (r) {
		check('id', r.id === 'creativecommon:shaped/backpack', r.id)
		check('type', r.json.type === 'sophisticatedbackpacks:basic_backpack', r.json.type)
		check('pattern', JSON.stringify(r.json.pattern) === '["SLS","SCS","LLL"]', JSON.stringify(r.json.pattern))
		check('keys', JSON.stringify(r.json.key) === '{"S":{"tag":"forge:string"},"C":{"tag":"forge:chests/wooden"},"L":{"tag":"forge:leather/hardened"}}', JSON.stringify(r.json.key))
		check('result', JSON.stringify(r.json.result) === '{"item":"sophisticatedbackpacks:backpack"}', JSON.stringify(r.json.result))
	}
	__recipes = []; __errors = []
	global.NCH.shapedCustom('a:b', i.saddle, ['L'], { L: i.leather, X: i.string }, __E, 'bad')
	check('unused key refused', __recipes.length === 0 && __errors.length === 1, __errors.join('; '))
	return (fails.length ? 'FAIL ' + fails.join(' | ') + '\n' : '') + 'nch shapedCustom: ' + ok + ' ok, ' + fails.length + ' failed'
})()
