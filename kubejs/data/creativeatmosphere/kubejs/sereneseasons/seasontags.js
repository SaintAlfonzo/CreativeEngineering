// requires: creativeatmosphere
// requires: sereneseasons
// Creative Atmosphere (feature_writeup/creative_calendar.md 4.4). Season types: biome tags
// creativeatmosphere:seasons/{arid,frozen,dry,tropical,temperate,cold,adaptive} and
// creativeatmosphere:seasons/permanent_{spring,summer,autumn,winter}, creativeatmosphere:seasons/fungal (seasons #4; apart
// from the other types, a biome in it may sit in no other list). Rain or snow is Creative Atmosphere's (CS-197); the
// per-biome snow seasons (creativeatmosphere:snow/no_<sub_season>) are dropped.
//
// The lists live in kubejs/generation_scripts/worldgen/season_types.json (the jar ships a copy, read when the instance
// has none; its _readme says what each type
// does); Creative Atmosphere seasons/SeasonTypes reads the tags and steers Serene Seasons and SeasonHUD with them.
// Edit the json, then /reload. Reference + tests: feature_writeup/weather.md; per-biome result:
// feature_writeup/weather_by_biome.md (python3 tools/gen_weather_table.py checks the same file offline:
// unknown ids, a biome in two lists, cold or dry biomes left out).
//
// Wrapped in an IIFE: all server scripts of a pack share one top-level scope.

(function () {

	var CONFIG_PATH = 'kubejs/generation_scripts/worldgen/season_types.json'
	var TYPES = ['arid', 'frozen', 'dry', 'tropical', 'temperate', 'cold', 'adaptive',
		'permanent_spring', 'permanent_summer', 'permanent_autumn', 'permanent_winter', 'fungal']

	ServerEvents.tags('worldgen/biome', function (event) {
		var cfg
		try {
			cfg = JSON.parse(String(global.genText(CONFIG_PATH)))
			if (cfg == null) throw 'not found (no instance file, no jar copy)'
		} catch (err) {
			console.error('[season-types] could not read ' + CONFIG_PATH + ', no season tags: ' + err)
			return
		}
		TYPES.forEach(function (type) {
			var biomes = cfg[type] || []
			if (biomes.length) global.tags.add(event, 'creativeatmosphere:seasons/' + type, biomes)
		})
	})

})()
