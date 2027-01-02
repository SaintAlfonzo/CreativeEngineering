// requires: creativeloot
// Chest loot — RULES.  Script-side calls into the pre-roll loot framework (05_tuning.js, global.lootTuning).
//
// Per-item knobs stay in loot_config.json; this file is for named groups and anything that needs
// code. Everything here edits the loot table JSON before the roll (exact odds, the slot is refilled
// from the pool) unless the item only exists after the roll; /loottuning and the log list those.
// /reload applies it.
//
//   L.frequency(target, f, { except, tables })   f: 0 remove, < 1 rarer, > 1 boost, per roll
//   L.remove(target, { except, tables })          never (in those tables)
//   L.ban(target, { name, why, modLootOn, ownTables })  remove + LOUD warning if it ever shows up again
//   L.pack(packed, loose, { rate, max })          split packed food out of the loose item's entry
//   L.packRate(r)  L.packBoost(tables, mult)  L.packExclude(tables)
//   L.companion(item, anchors, { rate, count, nbt, tables })   item beside every anchor entry
//   L.add(tables, item, { share | weight, count, pool, nbt, except })
//   L.addPool(tables, poolJson)  L.restoreInjection(tables, poolJson, { mod })
//   L.useVanilla(tables, { winner })  L.alias(missingTable, sourceTable | [poolJson])
//   L.drop(tables, item, { count, chance, looting, knife, burning, cooked, tool })  L.dropShare(table, item, share)
//                                                 mob, block and fishing tables (09_drops.js)
// target: 'ns:id' | '@modid' | '/regex/' | '#ns:tag' (a global.item key), or a list of those.
// tables: 'ns:table' | '@mod' | '/regex/' | a JS regex | a list.
//
// Wrapped in an IIFE: all server scripts share one top-level scope.

(function () {

	var L = global.lootTuning
	var i = global.item

	// ── bans: the mod's own loot switch is off; these catch anything that slips past ─────────

	L.ban('@pneumaticcraft', {
		name: 'PneumaticCraft',
		why: 'PneumaticCraft chest loot is off: enable_dungeon_loot = false in config/pneumaticcraft-common.toml',
		modLootOn: function () {
			var PNC = Java.loadClass('me.desht.pneumaticcraft.common.config.ConfigHelper')
			return String(PNC.common().general.enableDungeonLoot.get()) === 'true'
		},
	})

	L.ban('/^lightmanscurrency:coin(pile|block)?_(chocolate_)?(copper|iron|gold|emerald|diamond|netherite)$/', {
		name: 'Lightman\'s coins',
		why: 'Lightman\'s coin loot is off: [loot.chests] and [loot.entities] enabled=false in config/lightmanscurrency-common.lcconfig',
		ownTables: '@lightmanscurrency',
		mod: 'lightmanscurrency',
		modLootOn: function () {
			var LC = Java.loadClass('io.github.lightman314.lightmanscurrency.LCConfig').COMMON
			return String(LC.enableChestLoot.get()) === 'true' || String(LC.enableEntityDrops.get()) === 'true'
		},
	})

	// ── groups ────────────────────────────────────────────────────────────────────────────────

	// chalk sticks + chalk box (tags/loottags.js), half as often in every chest
	L.frequency(i.t_loot_chalk, 0.5)

	// ── packed food: crates / sacks split out of their loose contents' entry ──────────────────
	// rate = the share of the loose item's entry that becomes crates. The entry keeps its chance per
	// roll; a low roll within it still gives the loose food, a high one gives crates, the highest
	// the most crates (up to 2 for a 1-7 stack). No other entry in the pool changes.

	L.packRate(0.1)
	L.packBoost(/village/, 3)                 // villages: compressed food 3x as common (rate 0.3)
	L.packExclude(/^wares:agreement\//)       // Wares trade agreements: a crate would change the deal

	L.pack(i.farmersdelight_carrot_crate,   i.minecraft_carrot)
	L.pack(i.farmersdelight_potato_crate,   i.minecraft_potato)
	L.pack(i.farmersdelight_beetroot_crate, i.minecraft_beetroot)
	L.pack(i.cabbage_crate,                 i.farmersdelight_cabbage)
	L.pack(i.tomato_crate,                  i.farmersdelight_tomato)
	L.pack(i.onion_crate,                   i.onion_farmersdelight)
	L.pack(i.rice_bag,                      i.farmersdelight_rice)
	L.pack(i.apple_bag,                     i.apple)
	L.pack(i.cherry_bag,                    i.cherry)
	L.pack(i.red_grape_bag,                 i.red_grape)
	L.pack(i.white_grape_bag,               i.white_grape)
	L.pack(i.berry_sack,                    i.sweet_berries)
	L.pack(i.glowberry_sack,                i.glow_berries)
	L.pack(i.cocoa_beans_sack,              i.cocoa_beans)
	L.pack(i.chorus_crate,                  i.chorus_fruit)
	L.pack(i.ancient_fruit_crate,           i.ancient_fruit)
	// Veggies Delight's crates and chest entries: Creative Delight members #2 (kubejs/data/creativedelight/kubejs/veggiesdelight/loot.js)

	// ── Golden Food: its village overrides out, its loot folded into golden food pools ───────
	// goldenfood ships copies of all 16 vanilla village chest tables that only add its enchanted book.
	// Because they replace the vanilla files, Forge stops running other mods' injections into them
	// (Chalk, Botania, CC:Tweaked). So: vanilla's own pools back (no book), Chalk's injection
	// restored (Botania and CC:Tweaked left out), and golden food made twice as common.

	L.useVanilla(/^minecraft:chests\/village\//, { winner: /goldenfood/ })

	// The pool Chalk adds in code, from its bytecode (LootTableModification). Only re-added where the
	// vanilla table is overridden.
	L.restoreInjection([
		'minecraft:chests/village/village_cartographer', 'minecraft:chests/village/village_mason',
		'minecraft:chests/village/village_plains_house', 'minecraft:chests/village/village_savanna_house',
	], {
		rolls: 1,
		entries: [{ type: 'minecraft:loot_table', name: 'chalk:chests/village_chalk_loot' }],
	}, { mod: 'chalk' })
	// Botania (botania:inject/village_chest: temple, toolsmith, weaponsmith) and CC:Tweaked (computercraft:treasure_disk:
	// cartographer) are not restored: owner keeps them out of village chests (plan_scratch_bugfix_1103 7.3).
	// Forge injects them natively, so they are removed after the roll in 10_removals.js.

	// The Golden Food enchantment book is not placed in any loot table (goldenfood's copies are reverted
	// above, which is what removed it from villages).
	L.frequency(i.t_loot_golden_food, 2)                                     // golden food twice as common

	// ── glass shards in mid-tier chests (publish_readiness.md PR-CC-03, ruling P1) ─────────
	// One extra pool, 30% per chest: 1 to 3 shards, mostly dirty or clear, about one roll in three a random color.
	// Mid tier = the vanilla structure chests between village houses and the treasure rooms (agent pick, glass_shards.md).
	if (Item.exists(i.dirty_shard)) {
		var shardEntries = [
			{ type: 'minecraft:item', name: i.dirty_shard, weight: 20 },
			{ type: 'minecraft:item', name: i.clear_shard, weight: 14 },
		]
		;['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan', 'purple',
			'blue', 'brown', 'green', 'red', 'black'].forEach(function (c) {
			shardEntries.push({ type: 'minecraft:item', name: i[c + '_shard'], weight: 1 })
		})
		L.addPool([
			'minecraft:chests/simple_dungeon', 'minecraft:chests/abandoned_mineshaft', 'minecraft:chests/desert_pyramid',
			'minecraft:chests/jungle_temple', 'minecraft:chests/pillager_outpost', 'minecraft:chests/ruined_portal',
			'minecraft:chests/shipwreck_supply', 'minecraft:chests/underwater_ruin_big', 'minecraft:chests/igloo_chest',
			'minecraft:chests/woodland_mansion', 'minecraft:chests/stronghold_corridor', 'minecraft:chests/stronghold_crossing',
		], {
			rolls: 1,
			conditions: [{ condition: 'minecraft:random_chance', chance: 0.3 }],
			entries: shardEntries,
			functions: [{ function: 'minecraft:set_count', count: { type: 'minecraft:uniform', min: 1, max: 3 } }],
		}, { name: 'glass shards' })
	}

	// ── Fortune horseshoe: the reagent that brews Luck into strong Luck (plan_serious_fixes.md DF7) ──
	// One extra pool per chest: a Hearth and Harvest horseshoe with Fortune I to III (enchant_randomly over a fixed list
	// picks any level). Rare; stables and barns most, village smiths next, ruins least (agent pick).
	if (Item.exists(i.horseshoe)) {
		var fortuneHorseshoe = function (chance) {
			return {
				rolls: 1,
				conditions: [{ condition: 'minecraft:random_chance', chance: chance }],
				entries: [{ type: 'minecraft:item', name: i.horseshoe,
					functions: [{ function: 'minecraft:enchant_randomly', enchantments: ['minecraft:fortune'] }] }],
			}
		}
		L.addPool(/^(bighorsestable|smallhorsestable|llama_stable|animal_barn):chests\/fixed\//,
			fortuneHorseshoe(0.10), { name: 'fortune horseshoe (stables)' })
		L.addPool([
			'minecraft:chests/village/village_weaponsmith', 'minecraft:chests/village/village_toolsmith',
			/^terralith:village\/desert\/smith/,
		], fortuneHorseshoe(0.04), { name: 'fortune horseshoe (smiths)' })
		L.addPool([
			'philipsruins:chest/ruin_loot', 'philipsruins:chest/level_one_ruins_loot', /^forest_ruins:chests\/fixed\//,
		], fortuneHorseshoe(0.03), { name: 'fortune horseshoe (ruins)' })
	}

	// ── Book of Tips (tooltips #29, ruling L33) ───────────────────────────────────────────────
	// One extra pool per chest: often in libraries and librarians' houses (few of those have a chest), rarely in dungeons.
	if (Platform.isLoaded('patchouli')) {
		var tipBook = function (chance) {
			return {
				rolls: 1,
				conditions: [{ condition: 'minecraft:random_chance', chance: chance }],
				entries: [{ type: 'minecraft:item', name: i.guide_book,
					functions: [{ function: 'minecraft:set_nbt', tag: '{"patchouli:book":"creativecompat:book_of_tips"}' }] }],
			}
		}
		L.addPool([
			'minecraft:chests/stronghold_library', 'betterstrongholds:chests/grand_library', 'betterstrongholds:chests/library_md',
			'betterdeserttemples:chests/library',
		], tipBook(0.2), { name: 'book of tips (libraries)' })
		L.addPool([
			'terralith:village/desert/library', 'terralith:village/fortified/library', 'mes:houses_books',
		], tipBook(0.3), { name: 'book of tips (librarian houses)' })
		L.addPool([
			'minecraft:chests/simple_dungeon', /^betterdungeons:/, /^philipsruins:chest\/.*dungeon/,
			'minecraft:chests/stronghold_corridor', 'minecraft:chests/stronghold_crossing', 'betterstrongholds:chests/common',
		], tipBook(0.02), { name: 'book of tips (dungeons)' })
	}

	// ── clothing by biome temperature (plan_cold_sweat.md CS-101, CS-111, CS-160; row loot-tables #6) ──
	// One extra pool per chest of a cold or hot structure. Cold: one roll of the cold equipment table (a warm piece and
	// cold supplies, the frozen corpse's table). Hot: one warm-weather clothing piece or sun hat, worn. Base chance by
	// structure: village and inn chests least, ruins, camps and igloos more, temples and pyramids most. Scaled by world
	// difficulty at roll time with a multiplier fixed in code (CS-160, CS-187: peaceful x1.5, easy x1, normal x0.75,
	// hard x0.5; condition creativeloot:difficulty_chance, DifficultyChanceCondition in this jar).
	var tagName = function (t) { return t.charAt(0) === '#' ? t.substring(1) : t }
	var coldPool = function (chance) {
		return {
			rolls: 1,
			conditions: [{ condition: 'creativeloot:difficulty_chance', chance: chance }],
			entries: [{ type: 'minecraft:loot_table', name: 'creativeloot:chests/cold_equipment' }],
		}
	}
	var worn = [{ function: 'minecraft:set_damage', damage: { type: 'minecraft:uniform', min: 0.3, max: 0.9 } }]
	var hotPool = function (chance) {
		return {
			rolls: 1,
			conditions: [{ condition: 'creativeloot:difficulty_chance', chance: chance }],
			entries: [
				{ type: 'minecraft:tag', name: tagName(i.t_clothing_cool), expand: true, weight: 3, functions: worn },
				{ type: 'minecraft:tag', name: tagName(i.t_clothing_sun_hat), expand: true, weight: 2, functions: worn },
			],
		}
	}
	L.addPool([
		'minecraft:chests/village/village_snowy_house', 'minecraft:chests/village/village_taiga_house',
		'simply_houses:chests/taiga_house/taiga_house_normal', 'simply_houses:chests/taiga_inn/taiga_inn_normal',
		'simply_houses:chests/taiga_woodcutter/taiga_woodcutter_normal',
		'simply_houses:chests/taiga_forge/taiga_forge_normal',
	], coldPool(0.15), { name: 'cold clothing (villages)' })
	L.addPool([
		'minecraft:chests/igloo_chest', /^snowy_tents:chests\/fixed\//,
		'simply_houses:chests/taiga_woodcutter/taiga_woodcutter_treasure',
	], coldPool(0.3), { name: 'cold clothing (ruins and camps)' })
	if (Platform.isLoaded('creativeatmosphere')) {
		L.addPool([
			'minecraft:chests/village/village_desert_house', 'minecraft:chests/village/village_savanna_house',
			'terralith:village/desert/generic',
		], hotPool(0.15), { name: 'hot clothing (villages)' })
		L.addPool([
			'minecraft:chests/desert_pyramid', 'minecraft:chests/jungle_temple', 'betterdeserttemples:chests/storage',
			'betterjungletemples:chests/campsite', 'philipsruins:chest/desert_pyramid_loot',
		], hotPool(0.3), { name: 'hot clothing (temples)' })
		L.addPool(['betterdeserttemples:chests/wardrobe'], hotPool(0.6), { name: 'hot clothing (wardrobe)' })
	}

	// Philips Ruins' sculk dungeon (structure-contents #3): its sculk bone items are hidden, so the chest gives the plain
	// ones instead, at the same weights in the same pool (the two brick entries become one).
	if (Platform.isLoaded('philipsruins')) {
		var sculk = 'philipsruins:chest/sculk_dungeon_loot'
		L.remove([i.philips_sculk_bone, i.philips_sculk_bone_meal, i.philips_sculk_bone_block, i.philips_sculk_bone_bricks,
			i.philips_infested_sculk_bone_bricks], { tables: sculk })
		L.add(sculk, i.bone, { weight: 14, pool: 0 })
		L.add(sculk, i.bonemeal, { weight: 14, pool: 0 })
		L.add(sculk, i.bone_block, { weight: 14, pool: 0 })
		L.add(sculk, i.philips_bone_bricks, { weight: 28, pool: 0 })
	}

	// ── containers that name a table nobody ships (always empty): one roll of a sibling ───────
	L.alias('kaisyn:village/village_birch_forest_house',                    'minecraft:chests/village/village_plains_house')
	L.alias('kaisyn:village/village_forest_ruins/forest_ruins_butcher',     'minecraft:chests/village/village_butcher')
	L.alias('kaisyn:village/village_forest_ruins/forest_ruins_library',     'terralith:village/fortified/library')
	L.alias('kaisyn:village/village_forest_ruins/forest_ruins_temple',      'minecraft:chests/village/village_temple')
	L.alias('wythers:chests/village/forest_ruins_big_house',                'minecraft:chests/village/village_plains_house')
	L.alias('luna_structures:chests/taiga_inn/taiga_inn_barrels',           'simply_houses:chests/taiga_inn/taiga_inn_barrels')
	L.alias('minecraft:chests/village/village_leatherworker',               'minecraft:chests/village/village_tannery')
	L.alias('terralith:village/desert/fisherman',                           'minecraft:chests/village/village_fisher')
	L.alias('terralith:village/desert/leatherworker',                       'minecraft:chests/village/village_tannery')
	L.alias('terralith:village/desert/shepherd',                            'minecraft:chests/village/village_shepherd')
	L.alias('terralith:underground/giant_bee_hive', [{
		rolls: { type: 'minecraft:uniform', min: 2, max: 4 },
		entries: [
			{ type: 'minecraft:item', name: i.honeycomb, weight: 10,
			  functions: [{ function: 'minecraft:set_count', count: { type: 'minecraft:uniform', min: 1, max: 3 } }] },
			{ type: 'minecraft:item', name: i.honey_bottle, weight: 6 },
			{ type: 'minecraft:item', name: i.glass_bottle, weight: 3 },
		],
	}])

	// ── buried treasure: three times the yield ───────────────────────────────────────────────
	// The way to one is long in the new worlds (STP-245). For now only more of the same; its own loot, and poorer chests
	// with the next map in them, are loot-tables #13.

	L.times('minecraft:chests/buried_treasure', 3)

})()
