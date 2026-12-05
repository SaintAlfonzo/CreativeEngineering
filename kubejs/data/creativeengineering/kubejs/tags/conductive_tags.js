// requires: creativeengineering
// requires: immersiveengineering
// SPDX-License-Identifier: GPL-3.0-only
// Creative Engineering. Metal blocks of electrified rows (electrified/Conductors.java): block tag
// creativeengineering:conductive/<metal>. Their items by shape, creativeengineering:metal_shapes/<shape>, are what the
// insulated blocks are crafted from (engineering/electrified.js). Insulated blocks are never in these tags.
;(() => {
	const MODS = '(?:minecraft|create|createdeco|everythingcopper|metalfences|gates|supplementaries|immersive_weathering|quark'
		+ '|immersiveengineering|immersiveposts|davebuildingmod|engineersdecor|dustrial_decor|mca)'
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
		const has = keys => keys.map(k => global.item[k]).filter(id => id && Item.exists(id)) // false with an older jar
		global.tags.add(e, 'minecraft:mineable/pickaxe', has(['insulated_block', 'insulated_fence', 'insulated_bars', 'insulated_door',
			'insulated_trapdoor', 'insulated_fence_gate', 'pylon_lv', 'pylon_mv', 'pylon_hv']))
		global.tags.add(e, 'minecraft:fences', has(['insulated_fence']))
		global.tags.add(e, 'minecraft:fence_gates', has(['insulated_fence_gate']))
		global.tags.add(e, 'minecraft:doors', has(['insulated_door']))
		global.tags.add(e, 'minecraft:trapdoors', has(['insulated_trapdoor']))
	})
	ServerEvents.tags('item', e => {
		Object.keys(shapes).forEach(s => global.tags.addMatching(e, 'creativeengineering:metal_shapes/' + s,
			re(Object.keys(metals).map(m => shapes[s](name(m, s))))))
	})
})()
