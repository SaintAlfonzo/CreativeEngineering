// requires: creativeengineering
// requires: immersiveengineering
// SPDX-License-Identifier: GPL-3.0-only
// Creative Engineering. Metal blocks of electrified rows (electrified/Conductors.java): block tag
// creativeengineering:conductive/<metal>, and creativeengineering:double_hinged (open fence gates, R102). Their items by shape, creativeengineering:metal_shapes/<shape>, are what the
// insulated blocks are crafted from (engineering/electrified.js). Insulated blocks are never in these tags. Item tag
// creativeengineering:insulated: held items that never start the live hold on a row or pylon. Item tag
// creativeengineering:gloved_chest: chestplates that give safe hands on live blocks (electrified/Rows.java).
;(() => {
	const MODS = '(?:minecraft|create|createdeco|everythingcopper|metalfences|gates|supplementaries|immersive_weathering|quark'
		+ '|immersiveengineering|immersiveposts|davebuildingmod|engineersdecor|dustrial_decor|mca|creativeengineering)'
	const WORD = '(?:(?:waxed|polished|locked|exposed|weathered|oxidized|rusted|rusty|bolted|engraved|barbed|chiseled|cut)_)'
	const PRE = WORD + '*'
	const COLOR = '(?:(?:white|orange|magenta|light_blue|yellow|lime|pink|gray|light_gray|cyan|purple|blue|brown|green|red|black)_)?'

	// shape -> regex body for a metal name
	const shapes = {
		block: m => '(?:' + PRE + m + '_(?:block|tiles|grate)|' + WORD + '+' + m + '|(?:storage|sheetmetal)_' + m + ')',
		fence: m => '(?:' + PRE + m + '_(?:mesh_)?fence|fence_' + m + ')',
		bars: m => PRE + m + '_bars',
		door: m => PRE + m + '(?:_bar)?_door',
		trapdoor: m => COLOR + PRE + m + '(?:_bar)?_trapdoor',
		fence_gate: m => PRE + m + '_(?:mesh_)?(?:fence_)?gate',
	}
	// metal -> name in block ids (default: the metal). andesite alloy: the parts are named after andesite, the block is not.
	const metals = {copper: 0, gold: 0, electrum: 0, aluminum: '(?:aluminum|alu)', iron: 0, steel: 0, zinc: 0, brass: 0, lead: 0, silver: 0,
		nickel: 0, uranium: 0, constantan: 0, netherite: 0, cast_iron: 0, industrial_iron: 0, andesite_alloy: 'andesite', rose_gold: 0}
	const name = (metal, shape) => metal === 'andesite_alloy' && shape === 'block' ? metal : metals[metal] || metal
	const re = parts => '/^' + MODS + ':(?:' + parts.join('|') + ')$/'

	ServerEvents.tags('block', e => {
		Object.keys(metals).forEach(m => global.tags.addMatching(e, 'creativeengineering:conductive/' + m,
			re(Object.keys(shapes).map(s => shapes[s](name(m, s))))))
		// open, these join neither side of a row: live only when both sides are (electrified/RowRules.java, R102). Every
		// conducting fence gate; the pack has no metal center-folding door (Create's folding doors fold to their hinge side).
		global.tags.addMatching(e, 'creativeengineering:double_hinged',
			re(Object.keys(metals).map(m => shapes.fence_gate(name(m, 'fence_gate')))))
		const has = keys => keys.map(k => global.item[k]).filter(id => id && Item.exists(id)) // false with an older jar
		global.tags.add(e, 'minecraft:mineable/pickaxe', has(['insulated_block', 'insulated_fence', 'insulated_bars', 'insulated_door',
			'insulated_trapdoor', 'insulated_fence_gate', 'pylon_lv', 'pylon_mv', 'pylon_hv']))
		global.tags.add(e, 'minecraft:fences', has(['insulated_fence']))
		global.tags.add(e, 'minecraft:fence_gates', has(['insulated_fence_gate']))
		global.tags.add(e, 'minecraft:doors', has(['insulated_door']))
		global.tags.add(e, 'minecraft:trapdoors', has(['insulated_trapdoor']))
	})
	// creativeengineering:insulated (R89, R109): the insulating materials, what the recipe scan found crafted mostly from
	// them, and the overrides; all three are CSVs in kubejs/generation_scripts/electrified/ (shipped in this jar):
	// insulated_materials.csv (entry: id, #tag or * glob), insulated_scan.csv (written by tools/gen_insulated_scan.py,
	// rerun after a mod or recipe change), insulated_overrides.csv (entry, action add|remove; a remove also drops the
	// item from a listed #tag). The entry is never the first column: genCsv and the scan skip a line that starts with
	// '#' as a comment, so a '#tag' entry there was dropped (electrified-blocks #13).
	const GEN = 'kubejs/generation_scripts/electrified/'
	const rows = file => {
		const r = global.genCsv ? global.genCsv(GEN + file) : null // null: an older Creative Common jar or no file
		if (r === null) console.warn('[insulated] no ' + GEN + file + ', the tag misses its rows')
		return r || []
	}
	ServerEvents.tags('item', e => {
		// held items that never start the live hold on an electrified row or pylon (electrified/Rows.java, R89)
		const has = keys => keys.map(k => global.item[k]).filter(id => id && Item.exists(id))
		const T = 'creativeengineering:insulated'
		global.tags.add(e, T, has(['rubber', 'faraday_glove', 'insulated_block', 'insulated_fence',
			'insulated_bars', 'insulated_door', 'insulated_trapdoor', 'insulated_fence_gate']))
		const overrides = rows('insulated_overrides.csv')
		const removed = overrides.filter(r => r.action === 'remove').map(r => r.entry)
		const entries = rows('insulated_materials.csv').map(r => r.entry)
			.concat(overrides.filter(r => r.action === 'add').map(r => r.entry))
			.filter(id => id.charAt(0) === '#' || id.indexOf('*') >= 0 || Item.exists(id))
		global.tags.addMatching(e, T, entries, {except: removed})
		global.tags.add(e, T, rows('insulated_scan.csv').map(r => r.item).filter(id => Item.exists(id) && removed.indexOf(id) < 0))
		// the Dragon Loot chestplates give the gloves' safe hands on live blocks too (R110); not in
		// creativecommon:faraday_chestplate, which also draws the Faraday gloves (Creative Equipment FaradayGlove)
		global.tags.add(e, 'creativeengineering:gloved_chest', ['#creativecommon:faraday_chestplate'].concat(
			has(['dragon_chestplate', 'upgraded_dragon_chestplate'])))
		Object.keys(shapes).forEach(s => global.tags.addMatching(e, 'creativeengineering:metal_shapes/' + s,
			re(Object.keys(metals).map(m => shapes[s](name(m, s))))))
	})
})()
