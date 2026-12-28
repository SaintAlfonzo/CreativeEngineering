// tooling/conventions #4: NCH.steps gives a bare recipe for each of the 15 sequence processes, on the incomplete item both
// ways, and null for a process whose mod is absent.
(function () {
	var fails = [], ok = 0
	function check(name, cond, detail) { if (cond) ok++; else fails.push(name + (detail ? ': ' + detail : '')) }
	var bare = kind => function () { return { kind: kind, args: Array.prototype.slice.call(arguments) } }
	var e = { recipes: { create: { cutting: bare('cutting'), pressing: bare('pressing'), deploying: bare('deploying'), filling: bare('filling') } },
			  custom: json => ({ kind: String(json.type), json: json }) }
	var had = global.has, inc = 'kubejs:incomplete_item'
	global.has = function () { return true }
	var s = global.NCH.steps(e, inc)
	var names = Object.keys(s)
	check('15 processes', names.length === 15, names.join(','))
	names.forEach(n => { var r = s[n]('minecraft:redstone'); check(n + ' returns a recipe', !!(r && r.kind), String(r)) })
	check('deployer item', String(s.deploying('minecraft:redstone').args[1][1]) === 'minecraft:redstone')
	check('hammer blows', s.hammering(3).json.hammerBlows === 3 && s.hammering().json.hammerBlows === 1)
	check('in and out are the incomplete item', s.turning().json.ingredients[0].item === inc && s.turning().json.results[0].item === inc)
	global.has = function (m) { return m === 'create' }
	check('absent mod gives null', global.NCH.steps(e, inc).coiling() === null && global.NCH.steps(e, inc).pressing() !== null)
	global.has = had

	// a registered incomplete item is a dictionary key, and a mod's own key is not replaced
	var ev = { create: function () { var b = {}; ['texture', 'color', 'displayName', 'parentModel', 'textureJson'].forEach(k => { b[k] = () => b }); return b } }
	var own = global.item.incomplete_apple_pie
	global.NCH.registerIncomplete(ev, 'component_steel', 'minecraft:item/x')
	global.NCH.registerIncomplete(ev, 'apple_pie', 'minecraft:item/x')
	check('dictionary key', String(global.item.incomplete_component_steel) === 'kubejs:incomplete_component_steel')
	check('mod key kept', global.item.incomplete_apple_pie === own)
	return (fails.length ? 'FAIL ' + fails.join(' | ') + '\n' : '') + 'nch steps: ' + ok + ' ok, ' + fails.length + ' failed'
})()
