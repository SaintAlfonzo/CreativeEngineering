<!-- SPDX-License-Identifier: GPL-3.0-only -->
# temperature-notes

Mechanics and gotchas of the temperature plan ([plan_cold_sweat.md](../plan_cold_sweat.md), finished 2026-12-13). How
the features work: [cold_sweat.md](../cold_sweat.md), [weather.md](../weather.md), [creative_elements.md](../creative_elements.md).

- **Precipitation rule.** Creative Atmosphere `Precipitation` decides rain or snow as one bool from the biome's season
  value and the time of day, fixed height snowlines, cave values and the 25 edge; height temperature never decides it.
  The harness `tools/temperature_test/.../PrecipTable.java` calls `TempCurves.precipSnows` (the method `Precipitation`
  uses) and `tools/gen_weather_table.py` runs it to write `weather_by_biome.md`; compile `:creativeAtmosphere:compileJava`
  first or the table shows the old rule ([weather-by-biome](weather-by-biome.md)). `tools/test_temperature.sh` checks it.
- **Calendar and Elements boundary.** Calendar keeps time, season types, crop seasons and the Serene Seasons melt mixins;
  the snow line, y80 rule, per-biome snow seasons and height snow hook live in Elements. Calendar calls an Elements
  method that older Elements jars lack, so the two jars install together (an older Elements crashes at load).
- **Ice cave lining test.** `bash tools/test_ice_cave_lining.sh` runs `IceCaveMathTest` (Worldgen
  `worldgen/icecave/IceCaveMath`: packed ice inside, permafrost shell, floor); CWG-H01.
- **Comfortable clothing family.** Equipment that pulls toward comfortable at 1.0 from either side (Wardrobe aprons and
  the Simple Hats, CS-194); distinct from leather, which is chilly-weather clothing (+1.5 warmer). Family and insulation
  kinds are item tags keyed in Creative Common's dicts, so a new family key needs a Common rebuild.
- **Per-fluid sticky overlay.** The dripping overlay is one texture per sticky fluid (chocolate, honey, milk, slime),
  each made with `textureswapper/palette_swap.py` from the wet-droplet texture and that fluid's still texture as palette
  (sources.csv rows; preview in `cold_sweat/cs164/`). The pack draws it; Cold Sweat's own WetnessRenderer follows its
  wetness only.
- **Test-bot immunity.** `TestImmunity` makes Creative Devtools' perf bots and every Forge fake player (the capture
  player) immune to temperature, so scratch runs and screenshots do not freeze or burn them.
