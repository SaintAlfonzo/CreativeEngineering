// requires: creativeworldgen
// Mushroom spawns: where wild brown, red, inky cap and morel mushrooms, their colonies and the huge Fungi Delight
// mushrooms generate, at the surface and in caves (feature_writeup/fungi_delight.md section 5.1.1).
//
// Edit kubejs/generation_scripts/worldgen/mushroom_spawns.json, then rejoin the world (biome modifiers are read
// at world load, not on /reload). Only chunks generated afterwards change. Resolved lists:
// feature_writeup/crops_by_biome.md (python3 tools/gen_crop_worldgen_table.py evaluates the same rules offline).
//
// Same machinery as Creative Delight's wild crops (_biome_rules.js, global.biomeRules) and the same biome words:
// biome_traits.json. Per rule key: biome tag creativeworldgen:mushroom_spawns/<key>, one forge:add_features
// modifier creativeworldgen:mushroom_spawns/<key>, the mods' own modifiers in disable_modifiers replaced by
// creativeworldgen:off. Each rule has a mode:
//   - surface: vegetal_decoration; biomes marked ocean or cave never match (as in the wild crop rules);
//   - cave: underground_decoration; every biome can match (the placed features search a cave floor below sea level,
//     at least 13 blocks under the surface, so they stay out of the light). A rule's own "step" wins: what grows on the
//     moss of lush caves runs in vegetal_decoration, where that moss is placed.
// Rarity lives in the placed features (development/creativeWorldgen packs/<modid>/data/creativeworldgen/worldgen/placed_feature/wild/mushrooms/).
// Vanilla's own brown and red patches and huge mushrooms are not touched.
//
// creativeworldgen-common.toml [worldgen.systems] mushroomSpawns = false: nothing here runs. Farmer's Delight colonies come back on
// mycelium only; Fungi Delight (the pack's port ships no biome modifiers) then generates no mushrooms at all.
//
// Wrapped in an IIFE: all server scripts share one top-level scope.

(function () {

	var sys = null

	// built on first use, so the load order against _biome_rules.js does not matter
	function S() {
		return sys || (sys = global.biomeRules.system({
			name: 'mushroom-spawns',
			configPath: 'kubejs/generation_scripts/worldgen/mushroom_spawns.json',
			biomesPath: 'kubejs/generation_scripts/worldgen/biome_traits.json',
			rulesKey: 'rules',
			ruleWord: 'mushroom',
			tagPrefix: 'creativeworldgen:mushroom_spawns/',
			modifierPrefix: 'creativeworldgen:forge/biome_modifier/mushroom_spawns/',
			offMessage: 'off in creativeworldgen-common.toml [worldgen.systems] mushroomSpawns: mushrooms spawn where their mods put them',
			enabled: enabled,
			never: function (rule) { return rule.mode === 'cave' ? {} : { ocean: true, cave: true } },
			step: function (rule) { return rule.step ? rule.step : rule.mode === 'cave' ? 'underground_decoration' : 'vegetal_decoration' },
			reportUnclassified: false,   // CD's wild crop script reports the biome table
		}))
	}

	function enabled() {
		return global.NCH.cfgClass('creativeworldgen', 'worldgen.WorldgenConfig').mushroomSpawnsEnabled() == true
	}

	ServerEvents.tags('worldgen/biome', function (event) { S().tags(event) })
	ServerEvents.highPriorityData(function (event) { S().data(event) })
	ServerEvents.loaded(function (event) { S().loaded(event) })
})()
