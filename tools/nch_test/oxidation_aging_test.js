// SPDX-License-Identifier: GPL-3.0-only
// Creative Oxidation P7 (plan_creative_oxidation.md): runs the real aging script
// (kubejs/data/creativeengineering/kubejs/creativeoxidation/aging.js, evaluated before this file with a ServerEvents stub)
// against the real NCH and checks the recipe counts and the JSON of the staged route (_createNbtRoute): the
// creativeoxidation:staged input, the stage NBT result, the water ingredient. Plain recipes go through the
// e.recipes.create stub and are checked by type and id.
(function () {
	var fails = [], ok = 0
	function check(name, cond, detail) { if (cond) ok++; else fails.push(name + (detail ? ': ' + detail : '')) }
	__recipes = []; __errors = []
	__serverRecipes.forEach(function (fn) { fn(__E) })
	var byId = {}
	__recipes.forEach(function (r) { byId[r.id] = r })
	var ids = Object.keys(byId)
	var count = function (prefix) { return ids.filter(function (id) { return id.indexOf(prefix) === 0 }).length }
	check('no NCH error', __errors.length === 0, __errors.join('; '))
	check('no duplicate id', ids.length === __recipes.length, ids.length + ' ids, ' + __recipes.length + ' recipes')
	// a + b: 10 copper chains by spout (old jar) and 11 by fan (Copper Splashing), 3 steps each
	check('a: 30 copper spout recipes', ids.filter(function (id) { return /^creativeoxidation:createfilling\/[a-z_]+$/.test(id)
		&& !/(copper_coating|oxidizer)$/.test(id) }).length === 30)
	check('b: 33 copper splashing recipes', ids.filter(function (id) { return /^creativeoxidation:createsplashing\/[a-z_]+$/.test(id) }).length === 33)
	check('b: Copper Splashing names kept', !!byId['creativeoxidation:createsplashing/copper_block_exposed']
		&& !!byId['creativeoxidation:createsplashing/cut_copper_vertical_slab_oxidized'])
	// b: the 23 families of other mods (jei-ordering #12, SQ-OXD-28), one folder per namespace
	var fan = { everythingcopper: 51, metalfences: 6, twigs: 3, architects_palette: 3, dramaticdoors: 6 }
	Object.keys(fan).forEach(function (ns) {
		var n = count('creativeoxidation:createsplashing/' + ns + '/')
		check('b: ' + fan[ns] + ' ' + ns + ' washing recipes', n === fan[ns], n)
	})
	check('34 copper families', global.copperFamilies.length === 34, global.copperFamilies.length)
	check('136 waxed ids, none twice', (function () {
		var seen = {}
		global.copperFamilies.forEach(function (c) { c.waxed.concat(c.stages).forEach(function (id) { seen[id] = true }) })
		return Object.keys(seen).length === 272 && Object.keys(seen).every(function (id) { return /copper/.test(id) })
	})())
	var d2 = byId['creativeoxidation:createsplashing/dramaticdoors/tall_ec_copper_door_weathered']
	check('tall copper door exposed -> weathered', d2 && d2.out === 'dramaticdoors:tall_ec_weathered_copper_door'
		&& d2.in[0] === 'dramaticdoors:tall_ec_exposed_copper_door', JSON.stringify(d2))
	var an = byId['creativeoxidation:createsplashing/everythingcopper/chipped_copper_anvil_exposed']
	check('chipped anvil clean -> exposed', an && an.out === 'everythingcopper:chipped_exposed_copper_anvil'
		&& an.in[0] === 'everythingcopper:chipped_copper_anvil', JSON.stringify(an))
	check('12 Dreams and Desires washing recipes removed', __removed.length === 12
		&& __removed.indexOf('create_dd:splashing/exposed_copper') >= 0 && __removed.indexOf('create_dd:splashing/copper_block') >= 0, __removed.join())
	// c: 36 staged items x 3 steps x (spout + fan) (R50: no coins)
	check('c: 108 staged spout recipes', count('creativeoxidation:createfilling/staged/') === 108, count('creativeoxidation:createfilling/staged/'))
	check('c: 108 staged splashing recipes', count('creativeoxidation:createsplashing/staged/') === 108, count('creativeoxidation:createsplashing/staged/'))
	// d: 11 iron chains x 3 steps x 2
	check('d: 33 iron spout recipes', count('creativeoxidation:createfilling/iron/') === 33, count('creativeoxidation:createfilling/iron/'))
	check('d: 33 iron splashing recipes', count('creativeoxidation:createsplashing/iron/') === 33, count('creativeoxidation:createsplashing/iron/'))
	// e: 10 copper families x (4 wax off + 3 one stage back), the axe unharmed (mod-integration #222, SQ-CSIX-08)
	var axe = __recipes.filter(function (r) { return r.kind === 'create.deploying' })
	check('e: 40 wax removal and 30 deoxidizing recipes', axe.filter(function (r) { return /_from_removing_wax$/.test(r.id) }).length === 40
		&& axe.filter(function (r) { return /_from_deoxidizing$/.test(r.id) }).length === 30, axe.length)
	check('e: every one takes any axe and keeps it', axe.every(function (r) { return r.in[1] === '#forge:tools/axes' && r.keepHeldItem }))
	var sc = byId['creativeoxidation:createdeploying/copper_block_from_deoxidizing']
	check('e: exposed -> clean copper block', sc && sc.out === 'minecraft:copper_block' && sc.in[0] === 'minecraft:exposed_copper', JSON.stringify(sc))
	var wx = byId['creativeoxidation:createdeploying/weathered_copper_from_removing_wax']
	check('e: waxed weathered -> weathered', wx && wx.out === 'minecraft:weathered_copper' && wx.in[0] === 'minecraft:waxed_weathered_copper', JSON.stringify(wx))

	// f: the copper cauldron (blocks/new #16)
	var ca = byId['creativeoxidation:shaped/copper_cauldron']
	check('f: copper cauldron', ca && ca.out === 'creativeoxidation:copper_cauldron' && ca.in.join() === 'C C,C C,CCC', JSON.stringify(ca))

	// g: the sprays (mod-integration #226)
	;['copper_coating', 'oxidizer'].forEach(function (name) {
		var mix = byId['creativeoxidation:createmixing/' + name + '_mixture']
		check('g: ' + name + ' mixture', mix && mix.heated && mix.in.length === 4 && mix.out.amount === 250
			&& mix.out.fluid === 'creativeoxidation:' + name + '_mixture', JSON.stringify(mix))
		var spray = byId['creativeoxidation:createfilling/' + name]
		check('g: ' + name + ' spray', spray && spray.out === 'creativeoxidation:' + name && spray.in[0] === 'minecraft:glass_bottle'
			&& spray.in[1].fluid === 'creativeoxidation:' + name + '_mixture' && spray.in[1].amount === 250, JSON.stringify(spray))
	})

	var f = byId['creativeoxidation:createfilling/staged/create/fluid_pipe_exposed']
	var fj = f && f.json
	check('staged filling is custom JSON', fj && fj.type === 'create:filling', JSON.stringify(fj))
	if (fj) {
		var ing = fj.ingredients[0]
		check('staged input', ing.type === 'creativeoxidation:staged' && ing.item === 'create:fluid_pipe' && ing.stage === 'unaffected'
			&& ing.waxed === false && ing.count === undefined, JSON.stringify(ing))
		check('water 250 mB', fj.ingredients[1].fluid === 'minecraft:water' && fj.ingredients[1].amount === 250, JSON.stringify(fj.ingredients[1]))
		check('stage NBT result', fj.results.length === 1 && fj.results[0].item === 'create:fluid_pipe'
			&& fj.results[0].nbt === '{CreativeOxidationStage:"exposed"}', JSON.stringify(fj.results))
	}
	var s = byId['creativeoxidation:createsplashing/staged/createdeco/copper_support_oxidized']
	var sj = s && s.json
	check('staged splashing: weathered -> oxidized copper support', sj && sj.type === 'create:splashing'
		&& sj.ingredients[0].stage === 'weathered' && sj.ingredients[0].item === 'createdeco:copper_support'
		&& sj.results[0].nbt === '{CreativeOxidationStage:"oxidized"}', JSON.stringify(sj))
	var p = byId['creativeoxidation:createfilling/iron/iron_door_exposed']
	check('iron door spout stays on kubejs-create', p && p.kind === 'create.filling' && p.out === 'immersive_weathering:exposed_iron_door'
		&& p.in[0] === 'minecraft:iron_door', JSON.stringify(p))
	var c = byId['creativeoxidation:createfilling/copper_block_weathered']
	check('old-jar copper block spout', c && c.out === 'minecraft:weathered_copper' && c.in[0] === 'minecraft:exposed_copper', JSON.stringify(c))
	check('no staged recipe for a waxed input', !__recipes.some(function (r) { return r.json && r.json.ingredients
		&& r.json.ingredients.some(function (x) { return x.waxed === true }) }))
	return (fails.length ? 'FAIL ' + fails.join(' | ') + '\n' : '') + 'oxidation aging: ' + ok + ' ok, ' + fails.length + ' failed ('
		+ __recipes.length + ' recipes)'
})()
