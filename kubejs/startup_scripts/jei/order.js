// JEI ingredient order: the pack's definition (helper and shape: Creative Compat func/jei_order.js; plan and rulings:
// feature_writeup/plan_jei_order.md; reference and tests: feature_writeup/jei_ordering.md 14). The order of every array
// below is the order in JEI. Tags made from this: Creative Compat tags/jei_order_tags.js. Sorting: Creative Compat
// PackIngredientOrder (creativecompat-common.toml [jei] packOrder). Apply a change: /kubejs reload startup_scripts,
// /kubejs reload client_scripts, then /reload (tags + JEI restart).
//
// One tree: items, multiblocks, fluids and effects sort together, in the plan's 34 sections. What no node places goes to
// its mod's home section (jei/mod_homes.js, from feature_writeup/jei_order_mod_homes.csv), after the section's own nodes.
const jeiI = global.item
const jeiF = global.fluid
const jeiE = global.effect
const jeiMb = global.multiblock
// typed('fluid', [ids]): entries that are not items. A missing dict key stays empty, so the helper warns about it
const jeiTyped = (type, ids) => ids.map(id => id == null ? null : type + ':' + id)

// Storage Delight (repackedStorage): wood by wood in the vanilla wood order, bamboo last, each wood's pieces in one fixed
// order (creativedelight/members #23). The ids are the mod's own pattern, so they are built here, not listed in the dict.
const jeiStorageWoods = ['oak', 'spruce', 'birch', 'jungle', 'acacia', 'dark_oak', 'mangrove', 'crimson', 'warped', 'bamboo']
const jeiStorageKinds = [
	w => w + '_drawer', w => w + '_drawer_with_door', w => w + '_drawer_with_books', w => 'small_' + w + '_drawers',
	w => w + '_single_door_cabinet', w => w + '_cabinet_with_glass_doors', w => 'glass_' + w + '_cabinet',
	w => w + '_cabinet_with_polished_andesite_countertop', w => w + '_cabinet_with_polished_diorite_countertop',
	w => w + '_cabinet_with_polished_deepslate_countertop', w => w + '_cabinet_with_polished_blackstone_countertop',
	w => w + '_cabinet_with_stone_bricks_countertop', w => w + '_cabinet_with_polished_tuff_countertop',
	w => w + '_bookshelf_with_door',
]
// Creative Oxidation item NBT (OxidationItemData): stage string + waxed byte, both written on every staged stack.
// The waxed ones are listed only with the member's [items] jei = ALL
const jeiOxidizedVariants = []
;[false, true].forEach(waxed => ['unaffected', 'exposed', 'weathered', 'oxidized'].forEach(stage => {
	if (stage !== 'unaffected' || waxed) jeiOxidizedVariants.push({ CreativeOxidationStage: stage, CreativeOxidationWaxed: waxed })
}))

// Copper and iron whose stages are separate items (R12): clean item -> its stages
const jeiAgedFollow = {}
;(global.copperFamilies || []).forEach(c => { jeiAgedFollow[c.stages[0]] = c.stages.slice(1).concat(c.waxed) })

// Immersive Weathering's iron: its own cut and plate iron, and the vanilla bars, door and trapdoor
;['cut_iron', 'cut_iron_stairs', 'cut_iron_slab', 'cut_iron_vertical_slab', 'plate_iron', 'plate_iron_stairs', 'plate_iron_slab',
	'plate_iron_vertical_slab', 'iron_bars', 'iron_door', 'iron_trapdoor'].forEach(id => {
	jeiAgedFollow[(id.indexOf('iron_') === 0 ? 'minecraft:' : 'immersive_weathering:') + id] = ['exposed_', 'weathered_', 'rusted_', 'waxed_', 'waxed_exposed_',
		'waxed_weathered_', 'waxed_rusted_'].map(stage => 'immersive_weathering:' + stage + id)
})

const jeiStorageList = []
// each cabinet's half cabinet right after it (storage_delight.md section 6)
jeiStorageWoods.forEach(w => jeiStorageKinds.forEach(k => {
	var id = k(w)
	jeiStorageList.push('storagedelight:' + id)
	if (id.indexOf('cabinet') >= 0) jeiStorageList.push('storagedelight:' + id.replace('cabinet', 'half_cabinet'))
}))

// The 16 colors, light to dark, then around the wheel (the scarf order)
const jeiColors = ['white', 'light_gray', 'gray', 'black', 'brown', 'red', 'orange', 'yellow', 'lime', 'green', 'cyan',
	'light_blue', 'blue', 'purple', 'magenta', 'pink']

// ---- rules ----
// `from` of the sections below is written as globs: '*' any run of characters, '{a,b}' one of (can be nested), '@mod' a whole
// mod. '*:' at the start leaves out the mods that stay together in their own home (jeiWhole); '**:' means every mod.
// jeiRules() turns each node's globs into one pattern and settles who gets an id that several nodes match, so nothing
// needs a hand-written `except`: an id in a `list` belongs to that node; then the nodes in jeiFirst (the plan's tie-breaks,
// T1 to T13), then the file's order; nodes with `rest` take what no other node wants. A deeper node of the same branch
// always wins over its parent.
const jeiWhole = ['botania', 'securitycraft', 'lightmanscurrency', 'davebuildingmod', 'createdeco', 'design_decor', 'yuushya',
	'fantasyfurniture', 'biomancy', 'ae2', 'philipsruins', 'mca', 'simplehats', 'glow_ink_plus', 'mosaic_masonry', 'bellsandwhistles',
	'displaydelight', 'kubejs', 'projectred_core', 'projectred_illumination', 'powergrid']
const jeiFirst = ['technical', 'oxidized', 'spawn_eggs', 'music_discs', 'potions', 'train_decor']
const jeiAny = names => '{' + names.join(',') + '}'

// '*:{raw_,}iron_block' -> { ns: '*', path: '(?:raw_|)iron_block' }
const jeiGlob = glob => {
	const g = glob.charAt(0) === '@' ? glob.substring(1) + ':*' : glob
	const at = g.indexOf(':')
	const rx = s => s.replace(/[.]/g, '\\.').replace(/\{/g, '(?:').replace(/\}/g, ')').replace(/,/g, '|').replace(/\*/g, '[^:]*')
	return { ns: g.substring(0, at), path: rx(g.substring(at + 1)), nsRx: rx(g.substring(0, at)) }
}
// one pattern for several globs, the namespace written once
const jeiPattern = globs => {
	const byNs = {}
	globs.forEach(g => (byNs[g.ns] = byNs[g.ns] || []).push(g))
	const out = Object.keys(byNs).map(ns => {
		const paths = '(?:' + byNs[ns].map(g => g.path).join('|') + ')'
		if (ns === '*') return '(?=[^:]*:' + paths + '$)(?!(?:' + jeiWhole.join('|') + '):).*'
		return (ns === '**' ? '[^:]*' : byNs[ns][0].nsRx) + ':' + paths
	})
	return '(?:' + out.join('|') + ')'
}
const jeiRules = tree => {
	const nodes = []
	const visit = (list, prefix) => list.forEach(node => {
		const path = prefix.concat([node.id])
		nodes.push({ node: node, path: '/' + path.join('/') + '/', section: path[0] })
		visit(node.children || [], path)
	})
	visit(tree, [])
	const typed = e => /^(fluid|effect|multiblock):/.test(e)
	const wild = g => g.ns.indexOf('*') >= 0
	// `food`: the members of food families that no list names, each at the first node that asks
	const named = {}
	nodes.forEach(n => (n.node.list || []).forEach(id => { named[String(id)] = true }))
	const listed = []
	nodes.forEach((n, at) => {
		const first = jeiFirst.indexOf(n.section)
		n.rank = n.node.rest ? 100000 + at : first >= 0 ? first * 1000 + at - 100000 : at
		n.out = (n.node.except || []).map(e => jeiGlob(String(e)))
		if (n.node.food) {
			let not = n.out.length > 0 ? new RegExp('^' + jeiPattern(n.out) + '$') : null
			n.node.list = (n.node.list || []).concat(jeiFood(n.node.food).filter(id => !named[id] && !(not && not.test(id))))
			n.node.list.forEach(id => { named[String(id)] = true })
			delete n.node.food
		}
		;(n.node.list || []).forEach(id => { if (id != null && !typed(String(id))) listed.push([String(id), n]) })
		n.globs = (n.node.from || []).map(e => String(e)).filter(e => !typed(e)).map(jeiGlob)
	})
	const apart = (a, b) => a.path.indexOf(b.path) !== 0 && b.path.indexOf(a.path) !== 0
	const claim = (n, globs) => (n.out.length > 0 ? '(?!' + jeiPattern(n.out) + '$)' : '') + jeiPattern(globs)
	const notThese = parts => parts.length > 0 ? '(?!(?:' + parts.join('|') + ')$)' : ''
	nodes.forEach(n => {
		if (!n.node.from) { delete n.node.except; return }
		const before = nodes.filter(o => o.globs.length > 0 && o.rank < n.rank && apart(o, n))
		const mine = n.node.from.map(e => String(e)).filter(typed)
		if (n.globs.length > 0) { // `let`: the game's Rhino gives a `const` in a block to the whole script
			let want = claim(n, n.globs)
			let spaces = {}
			let any = false
			n.globs.forEach(g => { if (wild(g)) any = true; else spaces[g.ns] = true })
			let taken = before.map(o => [o, o.globs.filter(g => any || wild(g) || spaces[g.ns])]).filter(o => o[1].length > 0).map(o => claim(o[0], o[1]))
			let mineRx = new RegExp('^' + want + '$')
			listed.forEach(l => { if (apart(l[1], n) && (any || spaces[l[0].substring(0, l[0].indexOf(':'))]) && mineRx.test(l[0])) taken.push(l[0]) })
			mine.push('/^(?=' + want + '$)' + notThese(taken) + '/')
		}
		n.node.from = mine
		delete n.node.except
	})
	return tree
}

// ---- names the rules share ----
const jeiWoods = jeiStorageWoods.concat(['cherry', 'azalea', 'blossom', 'driftwood', 'river', 'ancient', 'twisted', 'charred', 'rubberwood',
	'grapevine', 'livingwood', 'dreamwood', 'shimmerwood'])
const jeiW = jeiAny(jeiWoods)
const jeiC = jeiAny(jeiColors)

// Metals in the plan's order (section 3): the names mods use for each
const jeiMetals = [['copper'], ['iron'], ['gold', 'golden'], ['zinc'], ['brass'], ['rose_gold'], ['aluminum', 'aluminium', 'alu'], ['lead'],
	['nickel'], ['constantan'], ['silver'], ['electrum'], ['uranium'], ['steel'], ['compressed_iron', 'iron_compressed'], ['netherite'],
	['manasteel'], ['elementium'], ['terrasteel']]
const jeiM = jeiAny([].concat.apply([], jeiMetals))
// Built from metal only: these have no ingot of their own in the main chain
const jeiMetalsBuilt = [['cast_iron'], ['industrial_iron'], ['rusty_iron'], ['sheet_metal', 'rusty_sheet_metal']]
const jeiMB = jeiAny([].concat.apply([], jeiMetals.concat(jeiMetalsBuilt)))

// Stone families in the order of the earth sections: 'mossy_stone_brick_stairs', 'polished_cut_tuff_slab', 'andesite_pillar'
const jeiStones = names => ['*:{,{cracked,chiseled,mossy,sandy,snowy,heavy,kelpy,ochre_kelpy,polar_kelpy,thorny_kelpy,tongue_kelpy,infested}_{,mossy_,cracked_}}'
	+ '{,cut_,polished_,polished_cut_,small_,layered_,smooth_,carved_,compacted_,raked_}' + jeiAny(names)
	+ '{,_block}{,_{brick,tile,shingle,bricks,tiles,shingles,pavement,flagstone}}{,_{stairs,slab,vertical_slab,wall,fence,fence_gate,pillar,column,lattice}}']
const jeiStoneNames = {
	earth: ['dirt', 'rocky_dirt', 'mud', 'packed_mud', 'silt', 'packed_silt', 'sand', 'red_sand', 'gravel', 'clay', 'stone', 'smooth_stone', 'cobblestone', 'granite', 'diorite',
		'andesite', 'deepslate', 'cobbled_deepslate', 'tuff', 'calcite', 'dripstone', 'limestone', 'weathered_limestone', 'sandstone', 'red_sandstone',
		'prismarine', 'dark_prismarine', 'elder_prismarine', 'asurine', 'crimsite', 'ochrum', 'veridium', 'scoria', 'scorchia', 'breccia', 'dolomite', 'gabbro',
		'rhyolite', 'schist', 'bloodstone', 'jasper', 'shale', 'permafrost', 'cryosol', 'obsidian', 'amethyst', 'ice', 'packed_ice', 'snow'],
	nether: ['netherrack', 'nether_brick', 'red_nether_brick', 'blue_nether_brick', 'soul_sand', 'soul_soil', 'soul_sandstone', 'basalt', 'smooth_basalt', 'blackstone',
		'gilded_blackstone', 'polished_blackstone', 'magma', 'quartz', 'glowstone', 'crimson_nylium', 'warped_nylium'],
	end: ['end_stone', 'purpur', 'chorus', 'myalite', 'dusky_myalite', 'duskbound', 'midori'],
}
// what mines and grows: the shared members of the food families (tools/food_families.py), a family with its subfamilies
const jeiFamilies = (global.genJson('kubejs/generation_scripts/food/food_families.json') || { families: {} }).families
const jeiFood = names => {
	const out = []
	names.forEach(name => Object.keys(jeiFamilies).forEach(f => {
		if (f === name || f.indexOf(name + '/') === 0) jeiFamilies[f].forEach(id => { if (out.indexOf(id) < 0) out.push(id) })
	}))
	return out
}

global.jeiOrder.define({
	types: [['item', 'multiblock', 'fluid', 'effect']],

	modOrder: global.jeiModHomes.order,
	modHome: global.jeiModHomes.homes,
	typeHome: { effect: 'effects' },

	// read off the id; used by the wood and building_sets sections (R19, R20)
	facets: {
		wood_type: jeiWoods,
		wood_form: [
			['planks', '*_planks'], ['stairs', '*_stairs'], ['slab', '*_slab'], ['vertical_slab', '*_vertical_slab'],
			['fence', '*_fence'], ['fence_gate', '*_fence_gate'], ['door', '*_door'], ['trapdoor', '*_trapdoor'],
			['pressure_plate', '*_pressure_plate'], ['button', '*_button'], ['sign', '*_sign'],
			['sapling', '*_sapling', '*_propagule', '*_fungus'],
			['log', '*_log', '*_stem'], ['stripped_log', 'stripped_*_log', 'stripped_*_stem'],
			['wood', '*_wood', '*_hyphae'], ['stripped_wood', 'stripped_*_wood', 'stripped_*_hyphae'],
			['leaves', '*_leaves', '*_wart_block'],
			['leaf_pile', '*_leaf_pile'], ['leaf_carpet', '*_leaf_carpet'], ['hedge', '*_hedge'], ['hollow_log', '*hollow_*'], ['bark', '*_bark'],
			['post', '*_post'], ['stripped_post', '*stripped_*_post'], ['ladder', '*_ladder'], ['bookshelf', '*_bookshelf'], ['boards', '*_boards'],
			['railing', '*_railing'], ['hanging_sign', '*hanging_sign_*'], ['sign_post', '*sign_post_*'],
		],
		color: jeiColors,
		material: ['wool', 'carpet', 'terracotta', 'glazed_terracotta', 'concrete', 'concrete_powder', 'stained_glass',
			'stained_glass_pane', ['terracotta_bricks', '*_terracotta_brick*'], 'framed_glass', 'framed_glass_pane', ['shingles', '*_shingle*'],
			'packed_silt', ['silt_shingles', '*_silt_shingle*'], ['sheetmetal', '*sheetmetal_*']],
		shape: [['block', '*'], ['stairs', '*_stairs'], ['slab', '*_slab'], ['vertical_slab', '*_vertical_slab'], ['wall', '*_wall']],
		// ore to coil, then the blocks, then what is cut from them
		metal_form: [['ore', '*ore_*', '*_ore', 'ancient_debris'], ['raw', 'raw_*'], ['raw_block', 'raw_*_block', 'raw_block_*'], ['crushed', 'crushed_*'], ['dust', 'dust_*', '*_dust'],
			['grit', '*_grit'], ['scrap', '*_scrap', '*_fragment'], ['nugget', '*_nugget', 'nugget_*'], ['ingot', '*_ingot', 'ingot_*'], ['block', '*_block', 'storage_*'], ['plate', '*_plate', '*_sheet', 'plate_*'],
			['rod', '*_rod', 'stick_*'], ['wire', '*_wire', 'wire_*'], ['spool', '*_spool'], ['coil', 'coil_*'], ['spring', '*_spring'], ['small_spring', 'small_*_spring'], ['gear', '*_gear'],
			['dust_pile', '*_dust_pile'], ['crushed_pile', 'crushed_*_pile'], ['plate_block', '*_plate_block', '*_sheet_block'], ['slab', 'slab_*']],
		metal: jeiMetals.concat(jeiMetalsBuilt).map(m => [m[0]].concat(m.reduce((out, s) => out.concat([s, s + '_*', '*_' + s, '*_' + s + '_*', '*_' + s + 's_*']), m[0] === 'netherite' ? ['ancient_debris'] : []))),
		stone: jeiStoneNames.earth.concat(jeiStoneNames.nether, jeiStoneNames.end).map(s => [s, s, s + 's', s + '_*', '*_' + s, '*_' + s + 's', '*_' + s + '_*']),
		stone_cut: [['plain', '*'], ['smooth', 'smooth_*'], ['cut', 'cut_*'], ['polished_cut', 'polished_cut_*'], ['polished', 'polished_*'], ['layered', 'layered_*'], ['bricks', '*brick*'],
			['small_bricks', 'small_*'], ['tiles', '*tile*'], ['shingles', '*shingle*'], ['pillar', '*_pillar', '*_column'], ['chiseled', 'chiseled_*'], ['cracked', 'cracked_*'], ['mossy', 'mossy_*'],
			['sandy', 'sandy_*'], ['snowy', 'snowy_*'], ['kelpy', '*kelpy_*']],
		// the vanilla crops in the order of their farming level, then the mods' by kind: roots, vegetables, grains, berries, tree fruit
		crop: ['wheat', ['carrot', '*carrot*'], ['potato', '*potato*'], ['beetroot', '*beetroot*'], ['melon', '*melon*', '*cantaloupe*'], ['pumpkin', '*pumpkin*', 'jack_o_lantern'],
			['sweet_berry', '*sweet_berr*'], ['glow_berry', '*glow_berr*', '*glowberr*'], ['cocoa', '*cocoa*'], ['sugar_cane', '*sugar_cane*', 'sugar'], ['cactus', '*cactus*'], ['bamboo', '*bamboo*'],
			['nether_wart', '*nether_wart*'], ['kelp', '*kelp*'], ['mushroom', '*mushroom*', '*truffle*', '*fungus*'],
			['cabbage', '*cabbage*'], ['tomato', '*tomato*'], ['onion', '*onion*'], ['rice', '*rice*'], ['straw', '*straw', 'straw_*'],
			['corn', '*corn', '*corn_*'], ['bell_pepper', '*bell_pepper*'], ['ghost_pepper', '*ghost_pepper*'], ['garlic', '*garlic*'], ['turnip', '*turnip*'], ['sweet_potato', '*sweet_potato*'],
			['broccoli', '*broccoli*'], ['cauliflower', '*cauliflower*'], ['zucchini', '*zucchini*'], ['cucumber', '*cucumber*'], ['cave_carrot', '*cave_carrot*'], ['oat', '*oat', '*oats', '*oat_*'], ['peanut', '*peanut*'],
			['adzuki', '*adzuki*'], ['sunflower', '*sunflower*'], ['sea_grape', '*sea_grape*'], ['sea_pickle', '*sea_pickle*'], ['mint', '*mint*'], ['vanilla', '*vanilla*'], ['tea', '*tea_*'], ['coffee', '*coffee*'], ['hops', '*hops*'],
			['cotton', '*cotton*'], ['flax', '*flax*'], ['hemp', '*hemp*', 'seed'], ['tobacco', '*tobacco*'],
			['strawberry', '*strawberr*'], ['blueberry', '*blueberr*'], ['raspberry', '*raspberr*'], ['cranberry', '*cranberr*'], ['bayberry', '*bayberr*'], ['hawberry', '*hawberr*'], ['salmonberry', '*salmonberr*'], ['mulberry', '*mulberr*'],
			['red_grape', '*red_*grape*', '*grape*_red'], ['white_grape', '*white_*grape*', '*grape*_white'], ['cherry', '*cherr*'], ['apple', '*apple*'], ['pineapple', '*pineapple*'], ['banana', '*banana*'], ['lemon', '*lemon*'], ['orange', '*orange'], ['peach', '*peach*'], ['pear', '*pear', 'pear_*'],
			['fig', 'fig', 'fig_*'], ['kiwi', '*kiwi*'], ['mango', '*mango', 'mango_*'], ['mangosteen', '*mangosteen*'], ['persimmon', '*persimmon*'], ['lychee', '*lychee*'], ['durian', '*durian*'], ['hamimelon', '*hamimelon*'], ['acorn', '*acorn*'], ['chorus', '*chorus*']],
		crop_form: [['seeds', '*_seeds', '*_seed', '*_pips', '*_kernels', 'seed'], ['crop', '*'], ['wild', 'wild_*'], ['crate', '*_crate', '*_bag', '*_sack', '*_bale', '*_basket', '*_punnet', '*_block']],
		// whose drop it is; Alex's Mobs and the blocks Alex's Abnormalities makes of them
		animal: [['bald_eagle', 'falconry_*'], ['banana_slug', '*banana_slug*'], ['bear', '*bear', 'bear_*'], ['bison', '*bison*'], ['blobfish', '*blobfish*'], ['bone_serpent', '*bone_serpent*'], ['cachalot_whale', '*cachalot*', 'ambergris', 'echolocator', 'endolocator'],
			['capuchin_monkey', 'banana', 'banana_peel', 'ancient_dart'], ['catfish', '*catfish*'], ['centipede', '*centipede*'], ['cockroach', '*cockroach*', 'maraca'], ['comb_jelly', '*comb_jelly*', '*rainbow_jelly*', 'rainbow_glass'], ['cosmaw', 'chorus_on_a_stick'], ['cosmic_cod', '*cosmic_cod*'],
			['crocodile', '*crocodile*'], ['devils_hole_pupfish', '*pupfish*'], ['dropbear', '*dropbear*'], ['emu', '*emu_*'], ['enderiophage', '*enderiophage*', 'capsid', 'ender_residue'], ['farseer', '*farseer*'], ['flutter', '*flutter*'], ['fly', 'maggot'], ['flying_fish', '*flying_fish*'], ['frilled_shark', '*frilled_shark*', '*serrated_shark*'],
			['froststalker', '*froststalker*'], ['gazelle', '*gazelle*'], ['guster', '*guster*', 'gustmaker', '*sand_circle', 'pocket_sand'], ['hammerhead_shark', '*shark_tooth*'], ['hummingbird', '*hummingbird*'], ['kangaroo', '*kangaroo*'], ['komodo_dragon', '*komodo*'], ['laviathan', 'straddlite*'], ['leafcutter_ant', '*leafcutter*', 'gongylidia'], ['lobster', '*lobster*'],
			['mimic_octopus', '*mimic_octopus*'], ['mimicube', 'mimicream'], ['moose', '*moose*'], ['mosquito', '*mosquito*', 'blood_*', 'hemolymph_*', 'warped_m*'], ['mudskipper', '*mudskipper*'], ['mungus', '*mungal*'], ['murmur', 'elastic_tendon', '*unsettling*'], ['platypus', '*platypus*'], ['raccoon', '*raccoon*'], ['rattlesnake', '*rattlesnake*', 'shed_snake_skin'],
			['roadrunner', '*roadrunner*'], ['rocky_roller', 'rocky_*'], ['skelewag', '*skelewag*', 'fish_bones'], ['skreecher', '*skreecher*', 'sculk_boomer'], ['skunk', 'stink_*'], ['soul_vulture', 'soul_heart'], ['giant_squid', 'lost_tentacle', 'squid_grapple'], ['straddler', 'straddle*'], ['stradpole', '*stradpole*'], ['tarantula_hawk', '*tarantula*'],
			['terrapin', '*terrapin*'], ['alligator_snapping_turtle', '*spiked_*'], ['void_worm', '*void_worm*', 'mysterious_worm', '*dimensional_carver*']],
	},
	// the player's options: creativecompat-client.toml [jei] woodGrouping, colorGrouping; the first is the default
	groupings: {
		wood: { form: ['wood_form', 'wood_type'], wood: ['wood_type', 'wood_form'] },
		color: { color: ['color', 'material', 'shape'], material: ['material', 'color', 'shape'] },
	},

	trees: {
		main: jeiRules([
			// one-off equipment first, then the material sets from start to endgame (R9)
			{ id: 'gear', children: [
				{ id: 'vanilla', sort: ['list', 'mod', 'creative'], list: [
					jeiI.bow, jeiI.crossbow, jeiI.trident, jeiI.shield, jeiI.carrot_on_a_stick,
					jeiI.warped_fungus_on_a_stick, jeiI.flint_and_steel, jeiI.compass, jeiI.recovery_compass, jeiI.map, jeiI.filled_map, jeiI.clock,
					jeiI.spyglass, jeiI.bundle, jeiI.lead, jeiI.saddle, jeiI.elytra, jeiI.totem_of_undying,
				] },
				{ id: 'modded', sort: ['list', 'mod', 'creative'], list: [
					jeiI.hammer, jeiI.pickarang, jeiI.trowel, jeiI.abacus, jeiI.forgotten_hat, jeiI.quiver,
					jeiI.slingshot, jeiI.bomb, jeiI.blue_bomb, jeiI.spiky_bomb, jeiI.spring_launcher, jeiI.bubble_blower,
					jeiI.flute, jeiI.altimeter, jeiI.key, jeiI.sup_wrench, jeiI.custom_elytra, jeiI.elytra_wing,
					jeiI.deflection_shield, jeiI.domesticationinnovation_magnet, jeiI.ice_sickle,
				] },
				{ id: 'fishing_rods', sort: ['list', 'mod', 'creative'], list: [
					jeiI.fishing_rod, jeiI.iron_fishing_rod, jeiI.gold_fishing_rod, jeiI.diamond_fishing_rod,
					jeiI.netherite_fishing_rod, jeiI.iron_fishing_rod_upgrade, jeiI.gold_fishing_rod_upgrade,
					jeiI.diamond_fishing_rod_upgrade,
				] },
				{ id: 'backpacks', sort: ['list', 'mod', 'creative'], list: [
					jeiI.backpack, jeiI.sophisticatedbackpacks_backpack, jeiI.copper_backpack, jeiI.iron_backpack,
					jeiI.gold_backpack, jeiI.diamond_backpack, jeiI.netherite_backpack,
				] },
				{ id: 'knives', children: [
					{ id: 'overworld', sort: ['list', 'mod', 'name'],
						from: ['delightful:*_knife'], list: [
						jeiI.flint_knife, jeiI.abnormals_delight_silver_knife,
					] },
					{ id: 'nether', sort: ['list'], list: [
						jeiI.necromium_knife, jeiI.blazing_knife, jeiI.netherite_opal_knife, jeiI.gilded_netherite_knife,
					] },
					{ id: 'end', sort: ['list'], list: [
						jeiI.end_stone_knife, jeiI.purpur_knife, jeiI.dragon_tooth_knife,
						jeiI.enderite_knife, jeiI.obsidian_infused_enderite_knife,
					] },
				] },
				{ id: 'tech', sort: ['list', 'mod', 'creative'], list: [
					jeiI.wrench, jeiI.goggles, jeiI.extendo_grip, jeiI.wand_of_symmetry, jeiI.handheld_worldshaper,
					jeiI.potato_cannon, jeiI.linked_controller, jeiI.sand_paper, jeiI.red_sand_paper, jeiI.super_glue,
					jeiI.minecart_coupling, jeiI.sticky_launcher, jeiI.brass_sticky_launcher, jeiI.spout_gun, jeiI.spout_gun_water,
					jeiI.spout_gun_lava, jeiI.spout_gun_honey, jeiI.spout_gun_chocolate, jeiI.spout_gun_slime,
					jeiI.sticky_boots_boots, jeiI.portable_whistle, jeiI.netherite_portable_whistle, jeiI.deforester_saw,
					jeiI.modular_drill, jeiI.drill_crusher_head,
					jeiI.drill_enchantable_head, jeiI.drill_smelting_head, jeiI.drill_vein_head, jeiI.visor_helmet, jeiI.jetpack,
					jeiI.clockwork_crossbow, jeiI.beam_reactor_helmet, jeiI.electrum_amulet, jeiI.ie_hammer, jeiI.wirecutter,
					jeiI.screwdriver, jeiI.voltmeter, jeiI.survey_tools, jeiI.drill, jeiI.drillhead_iron, jeiI.drillhead_steel,
					jeiI.toolupgrade_drill_capacity, jeiI.toolupgrade_drill_damage, jeiI.toolupgrade_drill_fortune,
					jeiI.toolupgrade_drill_lube, jeiI.toolupgrade_drill_waterproof, jeiI.buzzsaw, jeiI.sawblade, jeiI.rockcutter,
					jeiI.toolupgrade_buzzsaw_spareblades, jeiI.immersiveengineering_shield, jeiI.toolupgrade_shield_flash,
					jeiI.toolupgrade_shield_magnet, jeiI.toolupgrade_shield_shock, jeiI.skyhook, jeiI.glider, jeiI.earmuffs,
					jeiI.powerpack, jeiI.toolupgrade_powerpack_antenna, jeiI.toolupgrade_powerpack_induction,
					jeiI.toolupgrade_powerpack_tesla, jeiI.maintenance_kit, jeiI.pneumatic_wrench, jeiI.manometer,
					jeiI.logistics_configurator, jeiI.camo_applicator, jeiI.gps_tool, jeiI.gps_area_tool, jeiI.amadron_tablet,
					jeiI.jackhammer, jeiI.drill_bit_iron, jeiI.drill_bit_compressed_iron, jeiI.drill_bit_diamond,
					jeiI.drill_bit_netherite, jeiI.air_cannon, jeiI.vortex_cannon, jeiI.elytra_upgrade, jeiI.jet_boots_upgrade_1,
					jeiI.jet_boots_upgrade_2, jeiI.jet_boots_upgrade_3, jeiI.jet_boots_upgrade_4, jeiI.jet_boots_upgrade_5,
					jeiI.certus_quartz_wrench, jeiI.nether_quartz_wrench, jeiI.network_tool, jeiI.meteorite_compass,
					jeiI.charged_staff, jeiI.matter_cannon, jeiI.stone_wand, jeiI.iron_wand, jeiI.diamond_wand, jeiI.infinity_wand,
				] },
				{ id: 'magic', sort: ['list', 'mod', 'creative'], list: [
					jeiI.twig_wand, jeiI.dreamwood_wand, jeiI.livingwood_bow, jeiI.crystal_bow, jeiI.botania_slingshot,
					jeiI.mana_gun, jeiI.light_launcher, jeiI.mana_bomb, jeiI.divining_rod, jeiI.dirt_rod, jeiI.skydirt_rod,
					jeiI.cobble_rod, jeiI.rainbow_rod, jeiI.water_rod, jeiI.fire_rod, jeiI.smelt_rod, jeiI.terraform_rod,
					jeiI.tornado_rod, jeiI.gravity_rod, jeiI.missile_rod, jeiI.exchange_rod, jeiI.magnet_ring,
					jeiI.magnet_ring_greater, jeiI.balance_cloak, jeiI.holy_cloak, jeiI.unholy_cloak, jeiI.invisibility_cloak,
					jeiI.diva_charm, jeiI.goddess_charm, jeiI.staff_of_life, jeiI.whistle,
				] },
				{ id: 'wood', sort: ['list', 'mod', 'creative'], list: [
					jeiI.wooden_sword, jeiI.wooden_pickaxe, jeiI.wooden_axe, jeiI.wooden_shovel, jeiI.wooden_hoe, jeiI.wooden_knife,
					jeiI.ia_wooden_helmet, jeiI.ia_wooden_chestplate, jeiI.ia_wooden_leggings, jeiI.ia_wooden_boots,
				] },
				{ id: 'leather', sort: ['list', 'mod', 'creative'], list: [
					jeiI.leather_helmet, jeiI.leather_chestplate, jeiI.leather_leggings, jeiI.leather_boots,
					jeiI.goggle_leather_helmet, jeiI.leather_backtank, jeiI.leather_horse_armor,
				] },
				{ id: 'stone', sort: ['list', 'mod', 'creative'], list: [
					jeiI.stone_sword, jeiI.stone_pickaxe, jeiI.stone_axe, jeiI.stone_shovel, jeiI.stone_hoe, jeiI.stone_knife,
				] },
				{ id: 'copper', sort: ['list', 'mod', 'creative'], list: [
					jeiI.copper_sword, jeiI.copper_pickaxe, jeiI.copper_axe, jeiI.copper_shovel, jeiI.copper_hoe, jeiI.copper_knife,
					jeiI.delightful_copper_knife, jeiI.copper_helmet, jeiI.copper_chestplate, jeiI.copper_leggings,
					jeiI.copper_boots, jeiI.goggle_diving_helmet, jeiI.copper_diving_helmet, jeiI.copper_backtank,
					jeiI.copper_diving_boots, jeiI.ce_copper_shield, jeiI.copper_shears, jeiI.copper_horse_armor,
				] },
				{ id: 'chainmail', sort: ['list', 'mod', 'creative'], list: [
					jeiI.chainmail_helmet, jeiI.chainmail_chestplate, jeiI.chainmail_leggings, jeiI.chainmail_boots,
					jeiI.goggle_chainmail_helmet, jeiI.chainmail_backtank,
				] },
				{ id: 'iron', sort: ['list', 'mod', 'creative'], list: [
					jeiI.iron_sword, jeiI.iron_pickaxe, jeiI.iron_axe, jeiI.iron_shovel, jeiI.iron_hoe, jeiI.iron_knife,
					jeiI.iron_machete, jeiI.iron_helmet, jeiI.iron_chestplate, jeiI.iron_leggings, jeiI.iron_boots,
					jeiI.goggle_iron_helmet, jeiI.iron_backtank, jeiI.shears, jeiI.iron_horse_armor,
				] },
				{ id: 'gold', sort: ['list', 'mod', 'creative'], list: [
					jeiI.golden_sword, jeiI.golden_pickaxe, jeiI.golden_axe, jeiI.golden_shovel, jeiI.golden_hoe, jeiI.golden_knife,
					jeiI.golden_machete, jeiI.scythe, jeiI.golden_helmet, jeiI.golden_chestplate, jeiI.golden_leggings,
					jeiI.golden_boots, jeiI.goggle_golden_helmet, jeiI.golden_backtank, jeiI.golden_horse_armor,
					jeiI.ce_gold_shield,
				] },
				{ id: 'rose_gold', sort: ['list', 'mod', 'creative'], list: [
					jeiI.rose_gold_sword, jeiI.rose_gold_pickaxe, jeiI.rose_gold_axe, jeiI.rose_gold_shovel, jeiI.rose_gold_hoe,
					jeiI.rose_gold_knife, jeiI.rose_gold_helmet, jeiI.rose_gold_chestplate, jeiI.rose_gold_leggings, jeiI.rose_gold_boots,
				] },
				{ id: 'diamond', sort: ['list', 'mod', 'creative'], list: [
					jeiI.diamond_sword, jeiI.diamond_pickaxe, jeiI.diamond_axe, jeiI.diamond_shovel, jeiI.diamond_hoe,
					jeiI.diamond_knife, jeiI.diamond_machete, jeiI.diamond_helmet, jeiI.diamond_chestplate, jeiI.diamond_leggings,
					jeiI.diamond_boots, jeiI.goggle_diamond_helmet, jeiI.diamond_backtank, jeiI.diamond_horse_armor,
					jeiI.ce_diamond_shield,
				] },
				{ id: 'netherite', sort: ['list', 'mod', 'creative'], list: [
					jeiI.netherite_sword, jeiI.netherite_pickaxe, jeiI.netherite_axe, jeiI.netherite_shovel, jeiI.netherite_hoe,
					jeiI.netherite_knife, jeiI.netherite_machete, jeiI.netherite_helmet, jeiI.netherite_chestplate,
					jeiI.netherite_leggings, jeiI.netherite_boots, jeiI.goggle_netherite_helmet,
					jeiI.goggle_netherite_diving_helmet, jeiI.netherite_diving_helmet, jeiI.netherite_backtank,
					jeiI.netherite_diving_boots, jeiI.netherite_horse_armor, jeiI.ce_netherite_shield,
				] },
				{ id: 'echo', sort: ['list', 'mod', 'creative'], list: [
					jeiI.echo_sword, jeiI.echo_pickaxe, jeiI.echo_axe, jeiI.echo_shovel, jeiI.echo_hoe, jeiI.echo_helmet,
					jeiI.echo_chestplate, jeiI.echo_leggings, jeiI.echo_boots, jeiI.ce_echo_shield,
				] },
				{ id: 'felsic', sort: ['list', 'mod', 'creative'], list: [
					jeiI.felsic_sword, jeiI.felsic_pickaxe, jeiI.felsic_axe, jeiI.felsic_shovel, jeiI.felsic_hoe,
					jeiI.felsic_helmet, jeiI.felsic_chestplate, jeiI.felsic_leggings, jeiI.felsic_boots, jeiI.ce_felsic_shield,
				] },
				{ id: 'dragon', sort: ['list', 'mod', 'creative'], list: [
					jeiI.dragon_sword, jeiI.dragon_pickaxe, jeiI.dragon_axe, jeiI.dragon_shovel, jeiI.dragon_hoe,
					jeiI.dragon_helmet, jeiI.dragon_chestplate, jeiI.upgraded_dragon_chestplate, jeiI.dragon_leggings,
					jeiI.dragon_boots, jeiI.ce_dragon_shield, jeiI.dragon_bow, jeiI.dragon_crossbow, jeiI.dragon_trident,
					jeiI.dragon_horse_armor,
				] },
				{ id: 'turtle', sort: ['list', 'mod', 'creative'], list: [
					jeiI.turtle_helmet, jeiI.goggle_turtle_helmet,
				] },
				{ id: 'shulker', sort: ['list', 'mod', 'creative'], list: [
					jeiI.shulker_shell,
				] },
				{ id: 'immersive_armors', sort: ['list', 'mod', 'creative'], list: [
					jeiI.ia_bone_helmet, jeiI.ia_bone_chestplate, jeiI.ia_bone_leggings, jeiI.ia_bone_boots, jeiI.ia_slime_helmet,
					jeiI.ia_slime_chestplate, jeiI.ia_slime_leggings, jeiI.ia_slime_boots, jeiI.ia_robe_helmet,
					jeiI.ia_robe_chestplate, jeiI.ia_robe_leggings, jeiI.ia_robe_boots, jeiI.ia_prismarine_helmet,
					jeiI.ia_prismarine_chestplate, jeiI.ia_prismarine_leggings, jeiI.ia_prismarine_boots, jeiI.ia_warrior_helmet,
					jeiI.ia_warrior_chestplate, jeiI.ia_warrior_leggings, jeiI.ia_warrior_boots, jeiI.ia_heavy_helmet,
					jeiI.ia_heavy_chestplate, jeiI.ia_heavy_leggings, jeiI.ia_heavy_boots, jeiI.ia_steampunk_helmet,
					jeiI.ia_steampunk_chestplate, jeiI.ia_steampunk_leggings, jeiI.ia_steampunk_boots, jeiI.ia_divine_helmet,
					jeiI.ia_divine_chestplate, jeiI.ia_divine_leggings, jeiI.ia_divine_boots, jeiI.ia_wither_helmet,
					jeiI.ia_wither_chestplate, jeiI.ia_wither_leggings, jeiI.ia_wither_boots,
				] },
				{ id: 'steel', sort: ['list', 'mod', 'creative'], list: [
					jeiI.sword_steel, jeiI.pickaxe_steel, jeiI.axe_steel, jeiI.shovel_steel, jeiI.hoe_steel, jeiI.steel_knife,
					jeiI.armor_steel_head, jeiI.armor_steel_chest, jeiI.armor_steel_legs, jeiI.armor_steel_feet,
				] },
				{ id: 'faraday', sort: ['list', 'mod', 'creative'], list: [
					jeiI.armor_faraday_head, jeiI.armor_faraday_chest, jeiI.armor_faraday_legs, jeiI.armor_faraday_feet,
				] },
				{ id: 'compressed_iron', sort: ['list', 'mod', 'creative'], list: [
					jeiI.compressed_iron_helmet, jeiI.compressed_iron_chestplate, jeiI.compressed_iron_leggings,
					jeiI.compressed_iron_boots, jeiI.pneumatic_helmet, jeiI.pneumatic_chestplate, jeiI.pneumatic_leggings,
					jeiI.pneumatic_boots,
				] },
				{ id: 'quartz', sort: ['list', 'mod', 'creative'], list: [
					jeiI.certus_quartz_sword, jeiI.certus_quartz_pickaxe, jeiI.certus_quartz_axe, jeiI.certus_quartz_shovel,
					jeiI.certus_quartz_hoe, jeiI.certus_quartz_cutting_knife, jeiI.nether_quartz_sword, jeiI.nether_quartz_pickaxe,
					jeiI.nether_quartz_axe, jeiI.nether_quartz_shovel, jeiI.nether_quartz_hoe, jeiI.nether_quartz_cutting_knife,
				] },
				{ id: 'fluix', sort: ['list', 'mod', 'creative'], list: [
					jeiI.fluix_sword, jeiI.fluix_pickaxe, jeiI.fluix_axe, jeiI.fluix_shovel, jeiI.fluix_hoe,
				] },
				{ id: 'botania', sort: ['list', 'mod', 'creative'], list: [
					jeiI.glass_pickaxe, jeiI.manasteel_sword, jeiI.manasteel_pick, jeiI.manasteel_axe, jeiI.manasteel_shovel,
					jeiI.manasteel_hoe, jeiI.manasteel_knife, jeiI.ender_dagger, jeiI.manasteel_helmet, jeiI.manasteel_chestplate,
					jeiI.manasteel_leggings, jeiI.manasteel_boots, jeiI.manasteel_shears, jeiI.manaweave_helmet,
					jeiI.manaweave_chestplate, jeiI.manaweave_leggings, jeiI.manaweave_boots, jeiI.elementium_sword,
					jeiI.elementium_pickaxe, jeiI.elementium_axe, jeiI.elementium_shovel, jeiI.elementium_hoe,
					jeiI.elementium_knife, jeiI.elementium_helmet, jeiI.elementium_chestplate, jeiI.elementium_leggings,
					jeiI.elementium_boots, jeiI.elementium_shears, jeiI.terra_sword, jeiI.terra_pick, jeiI.terra_axe,
					jeiI.terra_knife, jeiI.terrasteel_helmet, jeiI.terrasteel_chestplate, jeiI.terrasteel_leggings,
					jeiI.terrasteel_boots, jeiI.star_sword, jeiI.thunder_sword, jeiI.alf_knife,
				] },
				{ id: 'wardrobe', sort: ['list', 'mod', 'creative'], list: [
					jeiI.desert_helmet, jeiI.desert_chestplate, jeiI.desert_leggings, jeiI.desert_boots, jeiI.snowy_helmet,
					jeiI.snowy_chestplate, jeiI.snowy_leggings, jeiI.snowy_boots, jeiI.taiga_helmet, jeiI.taiga_chestplate,
					jeiI.taiga_leggings, jeiI.taiga_boots, jeiI.jungle_chestplate, jeiI.jungle_leggings, jeiI.jungle_boots,
					jeiI.savanna_chestplate, jeiI.savanna_leggings, jeiI.savanna_boots, jeiI.snowy_hood_covered_helmet,
					jeiI.hat_helmet, jeiI.leather_top_hat_helmet, jeiI.newsboy_cap_helmet, jeiI.farmers_hat_helmet,
					jeiI.fletchers_hat_helmet, jeiI.fox_hat_helmet, jeiI.snow_fox_hat_helmet, jeiI.cake_hat_helmet, jeiI.book_hat,
					jeiI.book_hat_2, jeiI.book_hat_3, jeiI.wool_vest_chestplate, jeiI.broken_barrel_chestplate, jeiI.chiton,
					jeiI.leather_apron, jeiI.brewing_apron, jeiI.fishing_apron, jeiI.breathing_reed, jeiI.lantern_on_a_stick,
					jeiI.soul_lantern_on_a_stick,
					jeiI.white_scarf, jeiI.light_gray_scarf, jeiI.gray_scarf, jeiI.black_scarf, jeiI.brown_scarf, jeiI.red_scarf,
					jeiI.orange_scarf, jeiI.yellow_scarf, jeiI.lime_scarf, jeiI.green_scarf, jeiI.cyan_scarf, jeiI.light_blue_scarf,
					jeiI.blue_scarf, jeiI.purple_scarf, jeiI.magenta_scarf, jeiI.pink_scarf,
				] },
				{ id: 'cardboard', sort: ['list', 'mod', 'creative'], list: [
					jeiI.cardboard_helmet, jeiI.cardboard_chestplate, jeiI.cardboard_leggings, jeiI.cardboard_boots,
				] },
				{ id: 'vinery', sort: ['list', 'mod', 'creative'], list: [
					jeiI.straw_hat, jeiI.vinemaker_apron, jeiI.vinemaker_leggings, jeiI.vinemaker_boots,
				] },
				{ id: 'floral', sort: ['list', 'mod', 'creative'], list: [
					jeiI.white_crown, jeiI.yellow_crown, jeiI.red_crown, jeiI.pink_crown, jeiI.blue_crown, jeiI.black_crown,
					jeiI.tulips_crown,
				] },
				{ id: 'alexsmobs', sort: ['list', 'mod', 'creative'], list: [
					jeiI.skelewag_sword, jeiI.tendon_whip, jeiI.ghostly_pickaxe, jeiI.froststalker_helmet, jeiI.moose_headgear,
					jeiI.frontier_cap, jeiI.fedora, jeiI.sombrero, jeiI.novelty_hat, jeiI.spiked_turtle_shell,
					jeiI.crocodile_chestplate, jeiI.rocky_chestplate, jeiI.unsettling_kimono, jeiI.tarantula_hawk_elytra,
					jeiI.centipede_leggings, jeiI.emu_leggings, jeiI.flying_fish_boots, jeiI.roadrunner_boots, jeiI.pigshoes,
					jeiI.shield_of_the_deep, jeiI.straddle_helmet, jeiI.straddle_saddle, jeiI.squid_grapple, jeiI.vine_lasso,
					jeiI.falconry_glove, jeiI.blood_sprayer, jeiI.hemolymph_blaster, jeiI.stink_ray, jeiI.pocket_sand,
					jeiI.ancient_dart, jeiI.shattered_dimensional_carver,
				] },
			] },
			{ id: 'arrows', sort: ['list', 'mod', 'name'],
				from: ['@nock_enough_arrows'], list: [
				jeiI.arrow, jeiI.spectral_arrow, jeiI.arrow_fletching, jeiI.torch_arrow, jeiI.rope_arrow,
				jeiI.shark_tooth_arrow, jeiI.balloon_arrow,
			] },
			// after the arrows: old guns, then Immersive Engineering (B31)
			{ id: 'guns', sort: ['mod', 'name'], modOrder: ['oldguns', 'immersiveengineering', 'pneumaticcraft'],
				from: ['oldguns:matchlock_*', 'oldguns:wheellock_*', 'oldguns:flintlock_*', 'oldguns:caplock_*', 'oldguns:*_musket_ball*', 'oldguns:*shot', 'oldguns:*_cannonball', 'oldguns:*_shell', 'oldguns:*_rocket', 'oldguns:*_cannon_barrel'],
				except: ['oldguns:*_mechanism', 'oldguns:*_repair_parts'], list: [
				jeiI.musketeer_hat, jeiI.horsemans_pot_helm, jeiI.powder_horn, jeiI.ram_rod, jeiI.gunners_quadrant,
				jeiI.bombard, jeiI.medium_naval_cannon, jeiI.revolver, jeiI.speedloader, jeiI.casull, jeiI.armor_piercing,
				jeiI.buckshot, jeiI.he, jeiI.dragons_breath, jeiI.silver, jeiI.immersiveengineering_potion, jeiI.flare,
				jeiI.immersiveengineering_firework, jeiI.wolfpack, jeiI.toolupgrade_revolver_bayonet,
				jeiI.toolupgrade_revolver_magazine, jeiI.toolupgrade_revolver_electro, jeiI.railgun,
				jeiI.toolupgrade_railgun_scope, jeiI.toolupgrade_railgun_capacitors, jeiI.chemthrower,
				jeiI.toolupgrade_chemthrower_focus, jeiI.toolupgrade_chemthrower_multitank, jeiI.minigun, jeiI.gun_ammo,
				jeiI.gun_ammo_ap, jeiI.gun_ammo_explosive, jeiI.gun_ammo_freezing, jeiI.gun_ammo_incendiary,
				jeiI.gun_ammo_weighted,
			] },
			// by form or by wood type (R19): planks and what is cut from them, saplings, logs, leaves, then bark, hedges, posts
			{ id: 'wood', sort: ['group:wood', 'mod', 'creative'], from: [
				'*:' + jeiW + '_{planks,stairs,slab,vertical_slab,fence,fence_gate,door,trapdoor,pressure_plate,button,sign}',
				'*:{,vertical_}*_planks{,_vertical_slab}', '*:{*_,}{sapling,propagule}', '*:*_{leaves,leaf_pile,leaf_carpet,hedge,bark}',
				'*:{,*_}{,stripped_,hollow_}' + jeiW + '_{log,stem,wood,hyphae,post}', '*:{*_,}{,stripped_}*_{log,wood}', '*:{crimson,warped}_{fungus,wart_block}',
				'*:' + jeiW + '_{ladder,bookshelf,board,boards,railing}', '*:' + jeiW + '_board_{stairs,slab,vertical_slab,wall}',
				'*:*{hanging_sign,sign_post}_' + jeiW, 'everycomp:ap/*', 'minecraft:{petrified_oak_slab,nether_wart_block,bookshelf,ladder,mangrove_roots,muddy_mangrove_roots}',
				'upgrade_aquatic:{,stripped_}driftwood', 'redeco:polished_' + jeiW + '_{planks,stairs,slab}',
			], except: ['architects_palette:{cod,salmon}_log', '*:*tea_leaves', 'neapolitan:*', 'vinery:stackable_log', 'solraspberrypie:*', '*:*_scales',
				'*:incomplete_*', 'interiors:*', 'chalk:*', 'endersdelight:*', 'immersiveengineering:*'] },
			{ id: 'resources', children: [
				// several in one chain: all buckets, then all fluids (R6)
				{ id: 'basic_fluids', sort: ['list'], list: [jeiI.water_bucket, jeiI.lava_bucket].concat(jeiTyped('fluid', [jeiF.water, jeiF.lava])) },
				{ id: 'overworld', sort: ['list', 'mod', 'creative'], from: ['twigs:{twig,pebble}', 'supplementaries:{ash,ash_brick}', 'immersive_weathering:tallow'], list: [
					jeiI.stick, jeiI.flint, jeiI.clay_ball, jeiI.brick, jeiI.bowl, jeiI.bucket, jeiI.glass_bottle,
					jeiI.paper, jeiI.book, jeiI.writable_book, jeiI.written_book, jeiI.honeycomb, jeiI.honeycomb_block,
					jeiI.snowball,
				] },
				{ id: 'dyes', sort: ['facet:color', 'mod', 'creative'], from: ['*:*_dye'], except: ['*:incomplete_*'] },
				{ id: 'glass', sort: ['list'], list: [jeiI.heat_treated_glass] },
				// above ground, then below; passive, hostile, boss (R7)
				{ id: 'mob_drops', sort: ['list', 'mod', 'creative'],
					from: ['untitledduckmod:{duck_feather,goose_foot}', 'hearthandharvest:crow_feather', 'quark:{ravager_hide,bonded_*,crab_shell}', 'upgrade_aquatic:{thrasher_tooth,guardian_spine,elder_guardian_spine,elder_eye}'],
					list: [
						jeiI.leather, jeiI.rabbit_hide, jeiI.rabbit_foot, jeiI.feather, jeiI.scute, jeiI.ink_sac,
						jeiI.glow_ink, jeiI.bone, jeiI.bonemeal, jeiI.rotten_flesh, jeiI.string, jeiI.spider_eye,
						jeiI.gunpowder, jeiI.slime, jeiI.phantom_membrane, jeiI.prismarine_shard,
						jeiI.prismarine_crystals, jeiI.nautilus_shell, jeiI.heart_of_the_sea, jeiI.echo_shard,
					] },
				// non-metal: coal, redstone, lapis, amethyst, emerald, diamond, sulfur, salt
				{ id: 'mining', sort: ['list', 'mod', 'creative'],
					from: ['*:{coal,charcoal,redstone,lapis,lapis_lazuli,amethyst,emerald,diamond}_{piece,shard,dust,grit,dust_pile}', '*:{,dust_}{sulfur,saltpeter}{,_chunk,_block}',
						'*:charcoal_block', 'quark:{*_corundum,*_corundum_cluster,clear_shard,dirty_shard,*_shard}'],
					list: [
						jeiI.coal_ore, jeiI.deepslate_coal_ore, jeiI.coal, jeiI.charcoal, jeiI.coal_block,
						jeiI.redstone_ore, jeiI.deepslate_redstone_ore, jeiI.redstone, jeiI.redstone_block,
						jeiI.lapis_ore, jeiI.deepslate_lapis_ore, jeiI.lapis, jeiI.lapis_block, jeiI.amethyst_block,
						jeiI.budding_amethyst, jeiI.small_amethyst_bud, jeiI.medium_amethyst_bud,
						jeiI.large_amethyst_bud, jeiI.amethyst_cluster, jeiI.amethyst_shard, jeiI.emerald_ore,
						jeiI.deepslate_emerald_ore, jeiI.emerald, jeiI.emerald_block, jeiI.diamond_ore,
						jeiI.deepslate_diamond_ore, jeiI.diamond, jeiI.diamond_block,
					] },
			] },
			// one full metal at a time from ore to coil, then what is built from them in the same order
			{ id: 'metal', sort: ['facet:metal', 'facet:metal_form', 'mod', 'creative'], from: [
				'*:{,deepslate_,nether_}' + jeiM + '_ore', '*:{,deepslate_}ore_' + jeiM, '*:raw_' + jeiM + '{,_block}', '*:raw_block_' + jeiM, '*:crushed_{raw_,}' + jeiM + '{,_pile}',
				'*:' + jeiM + '_{dust,grit,nugget,ingot,sheet,plate,rod,wire,spool,spring,gear,block,sheet_block,plate_block,dust_pile}',
				'*:{dust,nugget,ingot,storage,slab_storage,plate,stick,wire,coil}_' + jeiM, '*:small_' + jeiM + '_spring', 'botania:' + jeiM + '_{nugget,ingot,block}',
				'minecraft:{ancient_debris,netherite_scrap}', 'create_netherless:netherite_fragment',
			], children: [
				{ id: 'decor', sort: ['facet:metal', 'facet:shape', 'mod', 'creative'], list: [
					jeiI.iron_plate, jeiI.immersive_weathering_plate_iron,
				], from: [
					'*:{,cut_,smooth_,chiseled_,polished_,plate_,bolted_,engraved_,raw_}' + jeiMB + '{,_{brick,tile,shingle,plate,block,sheet,sheet_metal,paneling,plating,siding}}{,s}{,_{stairs,slab,vertical_slab,wall,pillar}}',
					'*:{,large_}' + jeiMB + '_{bars,bar_door,bar_trapdoor,door,trapdoor,gate,fence,fence_gate,ladder,chain,grate,button,pressure_plate,scaffolding,catwalk,catwalk_*,support,hull,mesh_fence,balustrade,billet,ingot,nugget}',
					'*:{,slab_}sheetmetal_' + jeiM, 'blocky_siege:{block_of_cast_iron*,cast_iron_*}'],
					except: ['*:raw_' + jeiM + '{,_block}', '*:' + jeiM + '_{ingot,nugget,block,sheet,plate}', '*:plate_' + jeiM] },
			] },
			{ id: 'nether_materials', sort: ['list', 'mod', 'creative'], from: ['create_dd:seething_ablaze_{rod,powder}', 'create_netherless:*'],
				list: [
					jeiI.nether_quartz_ore, jeiI.quartz, jeiI.glowstone, jeiI.nether_brick, jeiI.blaze_rod,
					jeiI.blaze_powder, jeiI.magma_cream, jeiI.ghast_tear, jeiI.nether_star,
				] },
			{ id: 'end_materials', sort: ['list', 'mod', 'creative'], from: ['dragonloot:dragon_scale', 'quark:dragon_scale', 'ends_delight:{dragon_tooth,half_dragon_egg_shell,non_hatchable_dragon_egg}',
				'endersdelight:{ender_shard,sight_fragment,enderman_sight,amberveil}', 'endercrop:*'],
				list: [
					jeiI.ender_pearl, jeiI.ender_eye, jeiI.chorus_fruit, jeiI.popped_chorus_fruit, jeiI.end_crystal,
					jeiI.dragon_breath, jeiI.dragon_egg,
				] },
			{ id: 'pets', sort: ['list', 'mod', 'creative'], from: ['farmersdelight:{dog_food,horse_feed}'], list: [
				jeiI.name_tag,
			] },
			{ id: 'music_discs', from: ['**:{,*_}music_disc{,_*}', '*:pancake_disc', '*:disc_fragment_*'], except: ['etched:*'] },
			{ id: 'exposure' },
			{ id: 'spawn_eggs', from: ['**:{,*_}spawn_egg{,_*}'] },
			{ id: 'bubbles', children: [
				{ id: 'quark', rest: true, from: ['@quark'] },
				{ id: 'supplementaries', rest: true, sort: ['mod', 'creative'], from: ['@supplementaries', '@suppsquared'] },
				// by animal, A to Z (T5)
				{ id: 'alexsmobs', sort: ['facet:animal', 'mod', 'creative'], from: ['@alexsmobs', '@alexsabnormalities'] },
				{ id: 'rails', sort: ['list', 'mod', 'creative'], from: ['*:*_rail'], except: ['create:*', 'framedblocks:*'], list: [
					jeiI.rail, jeiI.powered_rail, jeiI.detector_rail, jeiI.activator_rail,
				] },
				{ id: 'minecarts', sort: ['list', 'mod', 'creative'], from: ['*:*minecart*'], except: ['create:*', 'immersiveengineering:*'], list: [
					jeiI.minecart, jeiI.chest_minecart, jeiI.furnace_minecart, jeiI.tnt_minecart, jeiI.hopper_minecart,
				] },
				{ id: 'boats', sort: ['facet:wood_type', 'mod', 'creative'], from: ['*:{*_,}boat'] },
				{ id: 'transport', sort: ['mod', 'creative'], from: ['@boatload', '@astikorcarts', '@littlelogistics', '@littlecontraptions'] },
			] },
			{ id: 'utility', children: [
				{ id: 'workstations', sort: ['list', 'mod', 'creative'], from: ['quark:{deepslate,blackstone}_furnace', 'clayworks:kiln'], list: [
					jeiI.crafting_table, jeiI.furnace, jeiI.smoker, jeiI.blast_furnace, jeiI.campfire,
					jeiI.soul_campfire, jeiI.smithing_table, jeiI.stonecutter, jeiI.grindstone, jeiI.loom,
					jeiI.cartography_table, jeiI.fletching_table, jeiI.lectern, jeiI.anvil, jeiI.chipped_anvil,
					jeiI.damaged_anvil, jeiI.cauldron,
				] },
				{ id: 'storage', sort: ['list', 'mod', 'facet:color', 'creative'], from: ['*:{*_,}{chest,trapped_chest,shulker_box}', 'quark:crate'], except: ['*:lootr_*', 'framedblocks:*', 'dustrial_decor:*'], list: [
					jeiI.chest, jeiI.trapped_chest, jeiI.ender_chest, jeiI.barrel, jeiI.shulker_box,
				] },
				{ id: 'storage_delight', sort: ['list', 'mod', 'creative'], list: jeiStorageList },
				{ id: 'other', sort: ['list', 'mod', 'creative'], list: [
					jeiI.beacon, jeiI.conduit, jeiI.respawn_anchor, jeiI.lodestone, jeiI.bell, jeiI.goat_horn,
					jeiI.lightning_rod, jeiI.scaffolding, jeiI.firework, jeiI.firework_star, jeiI.fire_charge,
					jeiI.spawner, jeiI.end_portal_frame,
				] },
			] },
			{ id: 'engineering', children: [
				{ id: 'redstone', sort: ['list', 'mod', 'creative'],
					from: ['quark:{chute,ender_watcher,redstone_randomizer,obsidian_pressure_plate,iron_rod,magnetized_block,pipe,encased_pipe,gravisand}', 'supplementaries:{crank,cog_block,pulley_block,relayer,turn_table,speaker_block,redstone_illuminator,spring_launcher,crystal_display,wind_vane,bellows,faucet,dispenser_minecart}'],
					list: [
						jeiI.redstone_torch, jeiI.lever, jeiI.stone_button, jeiI.polished_blackstone_button,
						jeiI.stone_pressure_plate, jeiI.polished_blackstone_pressure_plate,
						jeiI.light_weighted_pressure_plate, jeiI.iron_pressure_plate, jeiI.tripwire_hook,
						jeiI.repeater, jeiI.comparator, jeiI.observer, jeiI.daylight_sensor, jeiI.sculk_sensor,
						jeiI.target, jeiI.redstone_lamp, jeiI.noteblock, jeiI.jukebox, jeiI.piston, jeiI.sticky_piston,
						jeiI.slime_block, jeiI.honey_block, jeiI.dispenser, jeiI.dropper, jeiI.hopper, jeiI.tnt,
					] },
				{ id: 'create' },
				{ id: 'immersiveengineering' },
				{ id: 'multiblocks', sort: ['list'], list: jeiTyped('multiblock', [
					jeiMb.coke_oven, jeiMb.alloy_smelter, jeiMb.blast_furnace, jeiMb.improved_blast_furnace,
					jeiMb.crusher, jeiMb.sawmill, jeiMb.metal_press, jeiMb.assembler, jeiMb.auto_workbench,
					jeiMb.bottling_machine, jeiMb.squeezer, jeiMb.fermenter, jeiMb.refinery, jeiMb.mixer,
					jeiMb.arc_furnace, jeiMb.excavator, jeiMb.bucket_wheel,
					jeiMb.diesel_generator, jeiMb.lightning_rod, jeiMb.silo, jeiMb.sheetmetal_tank,
				]) },
				{ id: 'pneumaticcraft' },
				{ id: 'computing' },
			] },
			{ id: 'farming', children: [
				{ id: 'tools', sort: ['list', 'mod', 'creative'], from: ['*:{*_,}composter', 'farmersdelight:{organic_compost,rich_soil,rich_soil_farmland,scarecrow}', 'nethersdelight:{soul_compost,rich_soul_soil}',
					'hearthandharvest:{*watering_can,*_cleaver,pitchfork,scarecrow,sprinkler,trough,tree_tapper,sap_bucket,fertilizer_bag,manure,manure_bag,nest}', 'myrtrees:{tree_tap,wooden_bucket}', 'quark:{feeding_trough,seed_pouch}',
					'supplementaries:{planter,planter_rich,fodder}'], list: [
						jeiI.composter, jeiI.farmland, jeiI.hay_bale, jeiI.bee_nest, jeiI.beehive,
					] },
				// a crop at a time: seeds, crop, wild plant, crate or bag
				{ id: 'crops', sort: ['facet:crop', 'facet:crop_form', 'mod', 'creative'],
					from: ['*:*_{seeds,seed,pips,crate,sack,bale,punnet,bag,kernels}', '*:wild_*', '*:{*_,}{straw,hops,rice_panicle,rice,raw_oats,peanut,corn_husk}', 'neapolitan:{*_basket,banana_{bunch,bundle,frond,stalk},adzuki_beans,vanilla_*,mint_*}',
						'berry_good:*_basket', 'fruitsdelight:{durian,durian_shell,hamimelon,hamimelon_slice,pineapple,blueberry_bush,lemon_tree}', 'rusticdelight:{cotton_boll,coffee_beans}', 'the_dirty_stuff:tobacco*', 'supplementaries:{flax,flax_block}', 'immersiveengineering:{seed,hemp_fiber}',
						'farmersrespite:{coffee_beans,coffee_berries,*_tea_leaves}', 'quark:{sugar_cane_block,cactus_block,chorus_fruit_block}', 'miners_delight:*cave_carrot*', 'veggiesdelight:garlic', 'vintagedelight:oat', 'delightful:{cantaloupe,mini_melon,mini_pumpkin}', 'oceanic_delight:sea_grape_fruit'], food: ['fruit/whole', 'fruit/berry', 'fruit/nut', 'veggie/raw'],
					except: ['*:canned_*', '*:duck_sack', '*:empty_duck_sack', '*:*_egg_crate', '*:cockroach*', '*:reinforced_crate', '*:gunpowder_sack', 'exposureextras:*', 'biomancy:*', 'handcrafted:*', '*:fertilizer_bag', '*:manure_bag', '*:fish_*',
						'*:*lunchbox', '*:raw_vegetarian_patty', 'rusticdelight:bell_pepper_roll_*', '*:chorus_*', '*:*armor_trim*', 'immersiveengineering:shader*', 'alexsmobs:gongylidia', 'fungidelight:cleaned_cap', '*:*golden_*_crate', '*:roasted_*', 'neapolitan:*_ice_cream_block'],
					list: [
						jeiI.wheat_seeds, jeiI.wheat, jeiI.minecraft_carrot, jeiI.minecraft_potato,
						jeiI.poisonous_potato, jeiI.beetroot_seeds, jeiI.minecraft_beetroot, jeiI.melon_seeds,
						jeiI.melon_block, jeiI.melon, jeiI.pumpkin_seeds, jeiI.pumpkin, jeiI.carved_pumpkin,
						jeiI.jack_o_lantern, jeiI.sweet_berries, jeiI.glow_berries, jeiI.cocoa_beans, jeiI.sugar_cane,
						jeiI.sugar, jeiI.cactus, jeiI.bamboo, jeiI.nether_wart, jeiI.kelp, jeiI.dried_kelp_block,
						jeiI.brown_mushroom, jeiI.red_mushroom,
					] },
			] },
			// tools, ingredients, produce, then finished food and drinks by dish type (R21), from the food families
			{ id: 'food', children: [
				// milk is an ingredient (R8)
				{ id: 'milk', sort: ['list'], list: [jeiI.minecraft_milk_bucket].concat(jeiTyped('fluid', [jeiF.milk])) },
				{ id: 'tools', sort: ['mod', 'creative'], from: ['farmersdelight:{*_,}{cutting_board,cooking_pot,skillet,stove}', 'farmersdelight:{basket,canvas,rope,safety_net,tree_bark}', 'creativedelight:{baking_dish,baking_sheet,cake_pan,muffin_tin,pie_tin,*_lunchbox}',
					'creativedelight:*_{fruit_basket,spice_rack,tool_rack}', 'farmersrespite:{kettle,*_kettle}', 'brewinandchewin:{keg,*_keg,heating_cask,ice_crate,tankard,cheese_cloth}', 'barbequesdelight:{*_grill,*basin,*_basin,tray,*_tray,grill,skewers}', 'miners_delight:{copper_pot,sticky_basket,copper_cup}',
					'vinery:{fermentation_barrel,wine_press,*stove,wine_bottle,wine_box*,basket}', 'ends_delight:end_stove', 'endersdelight:endstone_stove', 'nethersdelight:{*_stove,nether_bricks_smoker}', 'vintagedelight:{evaporator,empty_mason_jar,fermenting_jar}', 'hearthandharvest:{jug,stomping_basin}', 'supplementaries:{jar,goblet}'],
					except: ['endersdelight:endstone_stove_*'] },
				{ id: 'ingredients', sort: ['list', 'mod', 'creative'], from: ['create:{wheat_flour,dough,blaze_cake_base}', '*:{*_,}{flour,dough,batter,crust,salt,syrup,butter,cheese,cheese_wheel,cheese_wedge}', 'salt:*'], food: ['ingredient', 'dairy'],
					except: ['alexsmobs:*', '*:canned_*'], list: [
						jeiI.honey_bottle, jeiI.minecraft_egg, jeiI.turtle_egg, jeiI.fermented_spider_eye,
						// the doughs, then their blocks in the same order (baking/baked-goods #27)
						jeiI.in_dough, jeiI.oat_dough, jeiI.potato_dough, jeiI.sweet_potato_dough, jeiI.nut_dough, jeiI.cucumber_dough,
						jeiI.cookie_dough, jeiI.gingerdough, jeiI.sourdough, jeiI.nether_wart_sourdough,
						jeiI.dough_block, jeiI.oat_dough_block, jeiI.potato_dough_block, jeiI.sweet_potato_dough_block, jeiI.nut_dough_block,
						jeiI.cucumber_dough_block, jeiI.cookie_dough_block, jeiI.gingerdough_block, jeiI.sourdough_block,
						jeiI.nether_sourdough_block,
					] },
				{ id: 'meat', sort: ['list'], food: ['meat', 'fish', 'egg/cooked'] },
				{ id: 'produce', sort: ['facet:crop', 'mod', 'creative'], food: ['fruit', 'veggie', 'preserve', 'golden'] },
				{ id: 'bread', sort: ['list'], food: ['bread', 'baked'] },
				{ id: 'sandwiches', sort: ['list'], food: ['sandwich'] },
				{ id: 'soups', sort: ['list'], food: ['soup'] },
				{ id: 'meals', sort: ['list'], food: ['meal', 'salad', 'egg/dish', 'skewer', 'roll', 'stuffed', 'pizza', 'quiche', 'lasagna', 'snack'] },
				{ id: 'pies_and_cakes', sort: ['list'], food: ['pie', 'cake'] },
				{ id: 'sweets', sort: ['list'], food: ['cookie', 'dessert', 'candy', 'frozen', 'jello'] },
				{ id: 'feasts', sort: ['list'], food: ['feast'], except: ['cozys-improved-cats:*'] },
				{ id: 'hazards', sort: ['list'], food: ['hazard'] },
				{ id: 'cans', sort: ['list', 'mod', 'creative'], from: ['@canned_goods', '*:canned_*'], food: ['can'] },
				{ id: 'drinks', sort: ['list'], food: ['drink/juice', 'drink/smoothie', 'drink/lemonade', 'drink/soda', 'drink/other', 'drink/warm', 'drink/milk', 'drink/tea', 'drink/coffee', 'alcohol'] },
			] },
			// natural things that are not vegetation
			{ id: 'environment', children: [
				{ id: 'natural', sort: ['list', 'mod', 'creative'], from: ['quark:{bottled_cloud,cloud,*_crystal,bottled_*}', 'twigs:*seashell'], list: [
					jeiI.snow, jeiI.ice, jeiI.packed_ice, jeiI.blue_ice, jeiI.powder_snow_bucket, jeiI.cobweb,
					jeiI.sponge, jeiI.wet_sponge, jeiI.pointed_dripstone, jeiI.sculk, jeiI.sculk_vein,
					jeiI.sculk_catalyst, jeiI.sculk_shrieker, jeiI.ochre_froglight, jeiI.verdant_froglight,
					jeiI.pearlescent_froglight, jeiI.frogspawn, jeiI.moss, jeiI.moss_carpet, jeiI.bone_block,
					jeiI.pufferfish_bucket, jeiI.salmon_bucket, jeiI.cod_bucket, jeiI.tropical_fish_bucket,
					jeiI.axolotl_bucket, jeiI.tadpole_bucket, jeiI.shroomlight,
				] },
			] },
			{ id: 'vegetation', children: [
				{ id: 'overworld', sort: ['list', 'mod', 'creative'],
					from: ['*:{*_,}{coral,coral_fan,coral_block,coral_shower,grass,fern,flowers,flower_pile,flower,clover,mushroom,mushroom_colony,ivy,weeds}', '*:{*_,}kelp{,_block}', 'quark:glow_shroom*', 'fungidelight:{*_mushroom_block,*_mushroom_edge,*_mushroom_stem,inky_goo_veil}', 'quark:{cut_vine,glow_lichen_growth,moss_paste}', 'twigs:petrified_lichen',
						'upgrade_aquatic:{*beachgrass,*pickerelweed*,*_searocket,flowering_rush}', 'immersive_weathering:{ivy,weeds,moss_clump,golden_moss_clump,*_flower*}', 'buzzier_bees:buttercup', 'farmersdelight:sandy_shrub', 'neapolitan:*frond*'],
					except: ['*:{potted_*,*_pot}', '*:*terrarium', '*:canned_*', '*:boiled_*', 'alexsmobs:*', 'ends_delight:*', 'endersdelight:*', 'floralench:*', 'handcrafted:*'],
					list: [
						jeiI.grass, jeiI.tall_grass, jeiI.fern, jeiI.large_fern, jeiI.dead_bush, jeiI.azalea,
						jeiI.flowering_azalea, jeiI.seagrass, jeiI.sea_pickle, jeiI.lily_pad, jeiI.vine,
						jeiI.glow_lichen, jeiI.hanging_roots, jeiI.spore_blossom, jeiI.small_dripleaf,
						jeiI.big_dripleaf, jeiI.dandelion, jeiI.poppy, jeiI.blue_orchid, jeiI.allium, jeiI.azure_bluet,
						jeiI.red_tulip, jeiI.orange_tulip, jeiI.white_tulip, jeiI.pink_tulip, jeiI.oxeye_daisy,
						jeiI.cornflower, jeiI.lily_of_the_valley, jeiI.wither_rose, jeiI.sunflower, jeiI.lilac,
						jeiI.rose_bush, jeiI.peony, jeiI.brown_mushroom_block, jeiI.red_mushroom_block,
						jeiI.mushroom_stem, jeiI.tube_coral, jeiI.brain_coral, jeiI.bubble_coral, jeiI.fire_coral,
						jeiI.horn_coral, jeiI.tube_coral_fan, jeiI.brain_coral_fan, jeiI.bubble_coral_fan,
						jeiI.fire_coral_fan, jeiI.horn_coral_fan, jeiI.tube_coral_block, jeiI.brain_coral_block,
						jeiI.bubble_coral_block, jeiI.fire_coral_block, jeiI.horn_coral_block,
					] },
				{ id: 'nether', sort: ['list', 'mod', 'creative'], from: ['nethersdelight:{propelplant*,*_propelpearl}'], list: [
					jeiI.crimson_roots, jeiI.warped_roots, jeiI.nether_sprouts, jeiI.weeping_vines,
					jeiI.twisting_vines,
				] },
				{ id: 'end', sort: ['list', 'mod', 'creative'], from: ['quark:{chorus_weeds,chorus_twist}', 'ends_delight:chorus_succulent'], list: [
					jeiI.chorus_plant, jeiI.chorus_flower,
				] },
			] },
			{ id: 'earth', children: [
				{ id: 'main', sort: ['list'], list: [
					jeiI.grass_block, jeiI.podzol, jeiI.mycelium, jeiI.dirt_path, jeiI.dirt, jeiI.coarse_dirt,
					jeiI.rooted_dirt, jeiI.mud, jeiI.sand, jeiI.red_sand, jeiI.gravel, jeiI.clay, jeiI.stone,
					jeiI.cobblestone, jeiI.mossy_cobblestone, jeiI.granite, jeiI.diorite, jeiI.andesite,
					jeiI.deepslate, jeiI.deepslate_cobble, jeiI.tuff, jeiI.calcite, jeiI.dripstone, jeiI.sandstone,
					jeiI.red_sandstone, jeiI.prismarine, jeiI.obsidian, jeiI.crying_obsidian, jeiI.bedrock,
				] },
				// by stone, then by treatment, then block, stairs, slab, wall
				{ id: 'variety', sort: ['facet:stone', 'mod', 'creative'], from: ['create:{limestone,asurine,crimsite,ochrum,veridium,scoria,scorchia}', 'create_dd:{breccia,dolomite,gabbro,weathered_limestone}', 'quark:{limestone,jasper,shale,permafrost}', 'twigs:{rhyolite,schist,bloodstone,silt,packed_silt,rocky_dirt}', 'fungidelight:truffle_dirt', 'immersive_weathering:{permafrost,cryosol,fluvisol,vertisol,silt,humus,rooted_grass_block,cracked_mud,vitrified_sand}', '*:{cobbled_,}{marble,slate,travertine}', 'supplementaries:raked_gravel', '*:{*_,}coralstone'] },
				{ id: 'decor', sort: ['facet:stone', 'facet:stone_cut', 'facet:shape', 'mod', 'creative'], from: jeiStones(jeiStoneNames.earth).concat(['quark:sturdy_stone', 'minecraft:{reinforced_deepslate,infested_chiseled_stone_bricks}', '*:{*_,}coralstone_{stairs,slab,vertical_slab,wall}', 'supplementaries:stone_tile*', 'immersive_weathering:{mossy,sandy,snowy}_*', 'upgrade_aquatic:luminous_prismarine*']), except: ['immersive_weathering:mossy_brick*', '*:{stone,smooth_stone}_{fence,fence_gate}', 'immersive_weathering:*brick_wall_*', '*:incomplete_*'] },
			] },
			{ id: 'nether_earth', children: [
				{ id: 'main', sort: ['list'], list: [
					jeiI.netherrack, jeiI.crimson_nylium, jeiI.warped_nylium, jeiI.soul_sand, jeiI.soul_soil,
					jeiI.basalt, jeiI.smooth_basalt, jeiI.blackstone, jeiI.gilded_blackstone, jeiI.magma_block,
					jeiI.glowstone_block,
				] },
				// by stone, then by treatment, then block, stairs, slab, wall
				{ id: 'variety', sort: ['facet:stone', 'mod', 'creative'], from: ['quark:soul_sandstone', 'architects_palette:{esoterrack,onyx,nebulite}'] },
				{ id: 'decor', sort: ['facet:stone', 'facet:stone_cut', 'facet:shape', 'mod', 'creative'], from: jeiStones(jeiStoneNames.nether).concat(['minecraft:{,cracked_,chiseled_,red_}nether_bricks', '*:{weeping,twisting}_{,polished_}blackstone{,_*}', 'architects_palette:{polished_glowstone*,runic_glowstone}']) },
			] },
			{ id: 'end_earth', children: [
				{ id: 'main', sort: ['list'], list: [jeiI.end_stone] },
				// by stone, then by treatment, then block, stairs, slab, wall
				{ id: 'variety', sort: ['facet:stone', 'mod', 'creative'], from: ['quark:{myalite,dusky_myalite}', 'geode:smooth_end_stone'] },
				{ id: 'decor', sort: ['facet:stone', 'facet:stone_cut', 'facet:shape', 'mod', 'creative'], from: jeiStones(jeiStoneNames.end).concat(['*:choral_end_stone_bricks']) },
			] },
			// colored and crafted sets: block, stairs, slab, wall (R5), colors by color or by material (R20)
			{ id: 'building_sets', sort: ['group:color', 'mod', 'creative'],
				from: ['*:' + jeiC + '_{wool,carpet,terracotta,glazed_terracotta,concrete,concrete_powder,stained_glass,stained_glass_pane,framed_glass,framed_glass_pane,shingles,terracotta_bricks,packed_silt,silt_shingles,asphalt_block,velvet_block,blueprint_block}',
					'*:' + jeiC + '_{terracotta,terracotta_brick,shingle,shingles,silt_shingle,concrete,wool}_{stairs,slab,vertical_slab,wall}', '*:chiseled_' + jeiC + '_terracotta_bricks', 'create_dd:' + jeiC + '_{padded_*,blueprint_block}', 'immersiveengineering:{,slab_}sheetmetal_colored_*'],
				children: [
				{ id: 'crafted', sort: ['list', 'mod', 'creative'],
					from: ['*:{,cracked_,mossy_,chiseled_,mixed_}brick{,s}{,_{stairs,slab,vertical_slab,wall}}', '*:{,chiseled_}terracotta_{bricks,brick_*,stairs,slab,vertical_slab,wall}', '*:{shingles,shingle_*,framed_glass,framed_glass_pane}', 'clayworks:*', 'create_dd:{*padded_*,*blueprint_block,hazard_block,dark_metal_*}',
						'*:{,*_}{glass,glass_pane,window,window_pane}', 'create_confectionery:{*_brick*,gingerbread_*}', '*:{*_,}thatch{,_*}', '*:snow_brick{s,_*}', '*:ash_brick{s,_*}', '*:lapis_brick{s,_*}'],
					except: ['pneumaticcraft:*', 'exposure:*', 'redeco:*', 'handcrafted:*', 'quark:dirty_glass*', 'framedblocks:*', '*:*_gingerbread_man', 'create_confectionery:gingerbread_man', 'twigs:*_mat', 'fairylights:*', '*:glued_*', '*:hourglass', '*:magnifying_glass'],
					list: [
						jeiI.glass, jeiI.glass_pane, jeiI.tinted_glass, jeiI.bricks, jeiI.brick_stairs,
						jeiI.brick_slab, jeiI.brick_wall, jeiI.mud_bricks, jeiI.terracotta,
					] },
				// Creative Frames: framed and copycat blocks of all mods, the order of creative_frames_blocks.csv (jei/frames.js)
				{ id: 'frames', sort: ['list'], list: global.jeiFrames.list },
			] },
			{ id: 'decor', children: [
				{ id: 'lights', sort: ['list', 'facet:color', 'mod', 'creative'], from: ['*:{*_,}{candle,lantern,torch,lamp,candle_holder,candle_holder_*,brazier}', 'supplementaries:sconce*', 'suppsquared:gold_candle_holder*'],
					except: ['projectred_*:*', 'create_dd:*', 'vintagedelight:*', 'redeco:*', 'another_furniture:*', 'fairylights:*', 'handcrafted:*', 'alexsabnormalities:*', '*:dead_bush', 'pneumaticcraft:*', 'beautify:*', 'dustrial_decor:*', 'immersiveengineering:*', 'engineersdecor:*', 'farmersdelight:*', 'create:*'],
					list: [jeiI.torch, jeiI.soul_torch, jeiI.lantern, jeiI.soul_lantern, jeiI.end_rod, jeiI.candle] },
				{ id: 'furnishing', sort: ['list', 'facet:color', 'mod', 'creative'], from: ['*:*_{bed,banner,bedroll,seat}', '*:{*_,}banner_pattern{,_*}', '*:bannerpattern_*', '*:{*_,}{item_frame,flower_pot,flower_box}', jeiI.floral_planter, 'supplementaries:flag_*', '*:{*_,}{skull,head}', 'farmersdelight:*canvas_sign'],
					except: ['handcrafted:*', 'redeco:*', 'decorative_blocks:*', 'interiors:*', 'framedblocks:*', 'everycomp:*', '*:armor_*', 'projectred_*:*', '*:*{brass,curving,sprinkler,crusher,smelting,vein,enchantable}*_head', 'engineersdecor:*', 'creativedelight:*'],
					list: [
						jeiI.painting, jeiI.item_frame, jeiI.glow_item_frame, jeiI.armor_stand, jeiI.white_banner,
						jeiI.skeleton_head, jeiI.wither_head, jeiI.player_head, jeiI.zombie_head, jeiI.creeper_head,
						jeiI.dragon_head, jeiI.chain, jeiI.iron_bars,
					] },
			] },
			// train blocks of the decor mods first, then Bells & Whistles (R10)
			{ id: 'train_decor', sort: ['facet:color', 'mod', 'creative'], from: ['railways:{*locometal*,smokestack_*}',
				'davebuildingmod:{*boiler*,*smokebox*,*_buffer,cow_catcher_*,*_pilot,*_funnel,*steam_exhaust,thomas_*,small_thomas_face,charles_face,engine_piston,track_end}', 'create_things_and_misc:{train_*,*_sing*,*sing,redsing*}', 'createdeco:*{train,placard}*'] },
			// every aged and waxed state, by its clean item's own place (R12): Creative Oxidation's stages are NBT on the
			// clean item's id, the others are items of their own. Waxed ones are hidden (creative_oxidation.md, R84)
			{ id: 'oxidized', nbt: jeiOxidizedVariants, follow: jeiAgedFollow, sort: ['mod', 'creative'],
				from: ['*:{*_,}{waxed,exposed,weathered,oxidized,rusted}_*'],
				except: ['quark:waxed_*_corundum', 'gates:*', 'oldguns:*', 'hearthandharvest:*', '*:*weathered_limestone*', '*:weathered_cardboard_box', '*:incomplete_*'] },
			{ id: 'cosmetics', children: [
				{ id: 'hats', sort: ['list', 'mod', 'creative'], list: [
					jeiI.apprentice_witch_hat, jeiI.gold_witch_hat, jeiI.diamond_witch_hat, jeiI.amethyst_witch_hat,
					jeiI.flower_crown, jeiI.durian_helmet, jeiI.propeller_hat, jeiI.mysterious_beanie_helmet,
					jeiI.white_conductor_cap, jeiI.light_gray_conductor_cap, jeiI.gray_conductor_cap, jeiI.black_conductor_cap,
					jeiI.brown_conductor_cap, jeiI.red_conductor_cap, jeiI.orange_conductor_cap, jeiI.yellow_conductor_cap,
					jeiI.lime_conductor_cap, jeiI.green_conductor_cap, jeiI.cyan_conductor_cap, jeiI.light_blue_conductor_cap,
					jeiI.blue_conductor_cap, jeiI.purple_conductor_cap, jeiI.magenta_conductor_cap, jeiI.pink_conductor_cap,
					jeiI.cosmetic_ancient_mask, jeiI.cosmetic_black_bowtie, jeiI.cosmetic_clock_eye, jeiI.cosmetic_eerie_mask,
					jeiI.cosmetic_engineer_goggles, jeiI.cosmetic_lusitanic_shield, jeiI.cosmetic_polka_dotted_bows,
					jeiI.cosmetic_puffy_scarf, jeiI.cosmetic_tiny_potato_mask,
				] },
			] },
			{ id: 'simple_magic', children: [
				{ id: 'vanilla', sort: ['list', 'mod', 'creative'], from: ['quark:{matrix_enchanter,*_rune,diamond_heart,soul_bead}', 'create_things_and_misc:mending_rune'], list: [
					jeiI.enchanting_table, jeiI.brewing_stand, jeiI.experience_bottle,
				] },
				// each enchantment from its lowest level up
				{ id: 'books', sort: ['enchantment', 'list'], list: [jeiI.enchanted_book, jeiI.ancient_tome] },
				{ id: 'experience', sort: ['mod', 'creative'], from: ['create:experience_{nugget,block}', 'create_enchantment_industry:hyper_experience_bottle', 'create_things_and_misc:experience_sheet', 'fluid:create_enchantment_industry:experience', 'fluid:create_enchantment_industry:hyper_experience', 'fluid:sophisticatedcore:xp_still'] },
			] },
			{ id: 'magic_mods' },
			{ id: 'botania' },
			{ id: 'flesh', sort: ['mod', 'creative'], from: ['creativeengineering:prepared_flesh_block'] },
			// per effect, in the order of the effects section: drink, splash, lingering, bundle, bucket, fluid, arrow
			{ id: 'potions', sort: ['potion', 'list'], list: [
				jeiI.potion, jeiI.splash_potion, jeiI.lingering_potion, jeiI.potion_bundle, jeiI.splash_potion_bundle,
				jeiI.lingering_potion_bundle, jeiI.ce_potion_bucket, jeiI.ce_splash_potion_bucket,
				jeiI.ce_lingering_potion_bucket,
			]
				.concat(['fluid:create:potion', jeiI.tipped_arrow]) },
			{ id: 'effects', children: [
				// good for the player and without an opposite: healing and food, breathing and water, fire and cold, senses, movement, fighting, luck and trade
				{ id: 'positive', sort: ['list'], list: jeiTyped('effect', [
					jeiE.instant_health, jeiE.absorption, jeiE.health_boost, jeiE.saturation, jeiE.nourishment,
					jeiE.comfort, jeiE.antidote, jeiE.wither_immunity, jeiE.poison_resistance, jeiE.magic_resistance,
					jeiE.recovering, jeiE.digesting, jeiE.lozenge, jeiE.heal_aura, jeiE.brightening, jeiE.refreshing,
					'create_confectionery:rest', jeiE.harmony, 'brewinandchewin:sweet_heart', jeiE.soul_cross,
					jeiE.soulsteal, 'botania:bloodthirst', 'botania:emptiness', 'upgrade_aquatic:restfulness',
					jeiE.water_breathing, 'oceanic_delight:instant_breath', jeiE.conduit_power, jeiE.dolphins_grace,
					'alexsmobs:orcas_might', 'vinery:water_walker', jeiE.fire_resistance,
					'immersivepetroleum:anti_fire', jeiE.lava_vision, 'vinery:lava_walker', 'buzzier_bees:sunny',
					'creativeatmosphere:frost_immunity', 'cold_sweat:frigidness', 'cold_sweat:warmth',
					'cold_sweat:ice_resistance', 'cold_sweat:grace', jeiE.night_vision, jeiE.invisibility,
					'hearthandharvest:clarity', jeiE.slow_falling, jeiE.feather_feet, jeiE.cats_grace, jeiE.jump_boost,
					'vinery:double_jump', jeiE.climbing, 'alexsmobs:clinging', 'alexsmobs:fleet_footed',
					'alexsmobs:oiled', 'hearthandharvest:horse_boost', jeiE.caffeinated,
					'create_confectionery:stimulation', 'vinery:teleport', jeiE.phasing, 'fungidelight:burrowing',
					jeiE.shrinking, jeiE.leaf_piercing, 'vinery:magnet', jeiE.long_reach, jeiE.knockback_resistance,
					'quark:resilience', 'vinery:armor_effect', 'neapolitan:berserking', 'brewinandchewin:raging',
					'biomancy:adrenaline_rush', 'biomancy:despoil', 'alexsmobs:tigers_blessing', jeiE.alienating,
					jeiE.astringent, jeiE.appetizing, jeiE.sweetening, jeiE.cycling, 'hearthandharvest:prickly',
					'better_beacons:patrol_nullifier', jeiE.phantom_bane, 'untitledduckmod:intimidation',
					jeiE.hero_of_the_village, 'vinery:experience_effect', 'vinery:party_effect',
					'alexsmobs:bug_pheromones', 'botania:allure', jeiE.tempting, 'neapolitan:vanilla_scent',
					jeiE.suspicious_smell,
				]) },
				// good, each with an opposite in the next list, in the same order
				{ id: 'paired_positive', sort: ['list'], list: jeiTyped('effect', [
					jeiE.speed, jeiE.haste, jeiE.strength, jeiE.regeneration, jeiE.resistance, jeiE.luck,
					'creativeatmosphere:warmed', 'creativeatmosphere:chilled', 'alexsmobs:sunbird_blessing',
				]) },
				// their opposites
				{ id: 'paired_negative', sort: ['list'], list: jeiTyped('effect', [
					jeiE.slowness, jeiE.mining_fatigue, jeiE.weakness, jeiE.poison, jeiE.toxin, jeiE.wither,
					jeiE.hunger, jeiE.instant_damage, jeiE.unluck, 'creativeatmosphere:chilly',
					'creativeatmosphere:cold', 'creativeatmosphere:freezing', 'frostbittenbackport:freezing',
					'creativeatmosphere:warm', 'creativeatmosphere:hot', 'creativeatmosphere:burning',
					'alexsmobs:sunbird_curse',
				]) },
				// damage, then senses, movement and control, body
				{ id: 'negative', sort: ['list'], list: jeiTyped('effect', [
					jeiE.exsanguination, 'biomancy:bleed', 'biomancy:corrosive', 'biomancy:armor_shred',
					'biomancy:essence_anemia', 'alexsmobs:debilitating_sting', 'alexsmobs:ender_flu',
					'everythingcopper:copper_poisoning', 'hostiledelight:collapsing', 'hostiledelight:dioxide',
					jeiE.shocked, 'createaddition:shocking', jeiE.conductive, jeiE.flammable, jeiE.blindness,
					jeiE.darkness, jeiE.nausea, 'immersiveengineering:flashed', 'vinery:trippy',
					'vinery:creeper_effect', jeiE.fear, jeiE.earthquake, jeiE.levitation,
					'immersiveengineering:stunned', 'immersiveengineering:concrete_feet',
					'immersiveengineering:sticky', 'creativeatmosphere:sticky', 'immersiveengineering:slippery',
					jeiE.slipping, 'hearthandharvest:pinned', 'supplementaries:overencumbered',
					'via_romana:travellers_fatigue', 'alexsmobs:power_down', 'biomancy:adrenal_fatigue',
					'fungidelight:weak_stomach', 'fruitsdelight:disgusted', jeiE.pungent, jeiE.brain_freeze,
					'brewinandchewin:intoxication', 'upgrade_aquatic:insomnia', 'monobank:thief',
				]) },
				// neither, then the map effects
				{ id: 'other', sort: ['list'], list: jeiTyped('effect', [
					jeiE.glowing, jeiE.bad_omen, 'creativeatmosphere:spicy', 'vinery:frosty_armor',
					'neapolitan:sugar_rush', jeiE.agility, 'brewinandchewin:tipsy', 'biomancy:drowsy',
					'biomancy:libido', 'fruitsdelight:chorus', jeiE.rage_aura, 'fruitsdelight:sliding',
					'upgrade_aquatic:repellence', 'upgrade_aquatic:vibing', 'botania:clear', 'flesh_that_hates:shake',
					'xaerominimap:no_minimap', 'xaerominimap:no_minimap_harmful', 'xaerominimap:no_entity_radar',
					'xaerominimap:no_entity_radar_harmful', 'xaerominimap:no_waypoints',
					'xaerominimap:no_waypoints_harmful', 'xaerominimap:no_cave_maps',
					'xaerominimap:no_cave_maps_harmful', 'xaeroworldmap:no_world_map',
					'xaeroworldmap:no_world_map_harmful', 'xaeroworldmap:no_cave_maps',
					'xaeroworldmap:no_cave_maps_harmful',
				]) },
			] },
			// operators only, then creative players (R18). The end of the list, after anything whose mod has no home
			{ id: 'technical', atEnd: true, children: [
				{ id: 'admin', sort: ['list', 'mod', 'creative'], from: ['ae2:debug_*', '*:debug', '*:debug_stick_item', 'powergrid:debug', 'decorative_blocks:blockstate_copy_item', 'ftbquests:{barrier,stage_barrier,task_screen_configurator}', 'immersive_portals:command_stick'],
					list: [
						jeiI.na, jeiI.light, jeiI.structure_void, jeiI.structure_block, jeiI.jigsaw,
						jeiI.command_block, jeiI.chain_command_block, jeiI.repeating_command_block,
						jeiI.command_block_minecart, jeiI.debug_stick, jeiI.knowledge_book,
					] },
				{ id: 'creative', from: ['**:creative_*', 'botania:corporea_spark_creative', 'immersiveengineering:capacitor_creative'], except: ['creative*:*'] },
			] },
		]),
	},
	packHidden: {
		// dead placeholder fluids (server_scripts/tags/fluidtags.js strips their tags); fluid_jei.js skips them
		fluid: [jeiF.tmted_melon_juice, jeiF.tmted_tomato_sauce, jeiF.tmted_apple_cider, jeiF.thatch],
	},
})
