<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Elements (part of Creative Atmosphere)

> Since 2026-12-16 this is the temperature and world physics part of [Creative Atmosphere](creative_atmosphere.md): mod id
> `creativeatmosphere`, config `creativeatmosphere-common.toml`, all ids in that namespace. Paths and ids below are the old ones.

**Type:** writeup of the mod (layout: [layout.md](todo/layout.md)). Written 2026-12-06 at the finish of
[plan_cold_sweat.md](plan_cold_sweat.md). Row status stays in `todo.csv`: the split is `creative-split #1`, temperature is
the `temperature` family (`#1` to `#19`, `#21` to `#28`, `#33` to `#36`). Where the code went and the gotchas of the move:
[creative-elements-split](agent_notes/creative-elements-split.md).

Own mod `creativeelements` (`development/creativeElements`, package `com.SaintAlfonzo.creativeelements`, config
`config/creativeelements-common.toml`, test prefix `CSW-` for temperature, plus the prefixes of the moved parts).
It holds the pack's world physics and, new in this plan, the temperature rules.

## 1. What it contains

| Part | Moved from Creative Compat | Writeup |
|---|---|---|
| Walking on blocks and pass-through (`surface/`) | yes (phase 0) | [blockrunner.md](blockrunner.md) |
| Melting (`melting/`) | yes | [melting.md](melting.md) |
| Item physics and burning (`itemphysic/`) | yes | [item_physics.md](item_physics.md) |
| Gravity, shrapnel, field of view (`gravity/`, `shrapnel/`, `mobs/FleetFootedFov`) | yes | [creative_compat.md](creative_compat.md) |
| Snow! Real Magic fold-in, deep snow, snowlogged partial blocks (`compat/`, `SrmHeldSnow`), snow on farmland (`SnowGapModels`) | yes | [snow_real_magic.md](snow_real_magic.md) |
| Temperature (`temperature/`) | new | section 2 and [cold_sweat.md](cold_sweat.md) |

Stayed in Creative Compat: `HookFaults`, the JEI World tab, the Alex's Mobs fix `FleetFootedMixin`, `RareIceNoInsertMixin`.
The ids moved to `creativeatmosphere` with the merge ([creative_atmosphere.md](creative_atmosphere.md) 2).

## 2. Temperature

Rules and numbers live in [plan_cold_sweat.md](plan_cold_sweat.md) section 2 (2.1 scale to 2.14 adding the mod); the
Cold Sweat jar, its overlaps with the pack and its test list CSW-01 to CSW-63 are in [cold_sweat.md](cold_sweat.md).
Cold Sweat stays in `mods/` for its items, blocks and visuals; its own world temperature, freezing, ice drops and Hearth
potions are off by config and it is fed the pack's value.

| Area | Package or file | Rows |
|---|---|---|
| Scale 0 to 100, levels, display units, curves | `TempScale`, `TempCurves`, `TempClientConfig` | `temperature #1` |
| World temperature: dimension, biome, season, weather, time, height snow, underground, surface heights | `WorldTemperature`, `SurfaceHeights`, `Surroundings` | `#2` to `#5` |
| Body drift, level effects, damage, grace, sleep, HUD, Thermometer hover, frost overlay | `BodyTemperature`, `EffectRules`, `LevelEffect`, `TempGrace`, `client/`, `PlayerFrost` | `#6`, `#7`, `#27`, `#33` |
| Clothing, Felsic immunity, Hearth fuel, Warmed, Chilled and Spicy food, acclimation | `ClothingRules`, `FoodTemp`, `Acclimation`, `coldsweat/` | `#8`, `#18`, `#19`, `#28` |
| Water, fluids, wetness, heat and cold sources, glass near heat, soul fire, kegs | `WaterTemp`, `FluidHeat`, `BlockHeat`, `Wetness`, `SoulFire`, `glass/` | `#10` to `#16`, `#34` to `#36` |
| Mobs (kinds and ranges from [mob_temperature.csv](cold_sweat/mob_temperature.csv)) | `MobRules`, `MobTemperature` | `#9`, `#21` to `#25` |
| Water freezing and frozen oceans | `Freezing`, `FreezeRules` | `#17` |
| Rain or snow (section 2.1) | `Precipitation`, `TempCurves.precipSnows`, `TempSync` | `temperature #117` |
| Test players immune to temperature | `TestImmunity` | `#112` |

### 2.1 Rain or snow (`Precipitation`, `temperature #117`, CS-197)

Creative Elements owns the season -> weather rule; Creative Calendar keeps time, season types, crop seasons, grass
hooks and the season rain rule (arid and fungal never, dry only in Mid Wet, tropical not in Mid Dry, a biome that
declares no precipitation dry). Calendar's snow line, y80 rule, per-biome snow seasons and height snow hook are removed.
One jar since 2026-12-16.

- **One bool.** `Precipitation` hooks the end of Serene Seasons' temperature read, so every rain-or-snow question
  (client rendering, snow layers, ice, melting, Pretty Rain, Cool Rain) gets the same answer: 0.1 or colder snows, 0.15
  or warmer rains. The rule (`TempCurves.precipSnows`) is the biome's season value (with the snow-season lowering) plus
  the time of day under cold's top edge (the 25 edge: a snow season reads 24.9, cold, in the HUD and in snow). Night
  snow and day rain at season borders are intended. Seasonal dimensions only; the Nether and the End stay vanilla.
- **Height.** Fixed snowlines per climate (temperate y320, cold y192, frozen everywhere, warm y448): above the first
  one it always snows, below it the bool decides for all ground above y48. A warm winter does not remove a snowline and
  a cold spring fills snow up to it. Height temperature cools players and mobs but never decides snow.
- **Pits and caves.** Below y48 (`decisionY`) the answer at y48 holds: rain or snow falls in open pits down to y16
  (`floorY`) and places snow layers down to y32 (`snowLayerFloorY`). Cave biomes in `[temperature.underground] caves`
  take their cave value where covered (cold snows, `depth` rains) and the surface season's answer where the column is
  open to the sky at y48; unlisted biomes keep Serene Seasons' answer. Every cave biome is listed, ice caves included;
  fungal caves read temperate.
- **Blizzard.** Snow with thunder is a blizzard in every biome and season where snow falls (CA-28, 2026-12-17) [only in winter where snow is seasonal]; the storm piling, Snow! Real
  Magic's falling snow and the blizzard temperature use `Precipitation.blizzard`. Frozen-typed biomes snow even when
  the biome declares none (Creative Worldgen biome modifier `frozen_snowfall`, data, not code).
- **Clients.** The settings arrive on join and after a config reload (`TempSync`), so the client never draws rain
  where the server snows.
- **Headless.** `tools/temperature_test/.../PrecipTable.java` runs the real rule over every biome, season and hour;
  `tools/gen_weather_table.py` builds [weather_by_biome.md](weather_by_biome.md) from it. Tests CSW-H55, CSW-H58,
  CSW-H59; live CSW-21, CSW-81, CSW-230, CSW-231, CSW-237 to CSW-242 ([cold_sweat.md](cold_sweat.md)).

### 2.2 Other parts as built

- **HUD** (`client/TempHud`): the confirmed seven-level icon set (`cold_sweat/final/`, user checks) between hearts and
  food, with Cold Sweat's heat vignette and fog; the Thermometer widget on Cold Sweat's gauge (`TempGauge`); the six
  18 px effect icons are the final set scaled with `scale_tex.py` and show only in JEI through JEED (`temperature #26`,
  `#7`, `#68`, `#69`).
- **Immunities and Spicy** (2026-12-17, `temperature #130`; [creative_atmosphere.md](creative_atmosphere.md) 3.2): Frost Immunity
  (`FrostImmunity`, replaces Cold Sweat's Ice Resistance) and Fire Resistance hold the body at mid chilly or mid warm, rising 1
  level per 2 s (`[temperature.immunity]`); Heat Immunity is removed; Spicy is a 30 s steady burn that warms to mid hot; burning
  hearts show while Spicy, burning or on fire. Rooms up to 12000 blocks and the wall Thermometer: creative_atmosphere.md 3, 3.1.
- **Cold damage cut** (`temperature #191`): chilly, cold and freezing lower only attacks, explosions, heat, impacts and
  cactus; which damage counts is in [cold_sweat.md](cold_sweat.md) ("What the player feels as built") and
  `data/creativeatmosphere/damage_tags/cold_lowers.json`.
- **TestImmunity** (`temperature #112`): Creative Devtools' perf bots and every Forge fake player (the capture player)
  get no level effects, damage, frost or body cues; real players never. Switch off in normal play.
- **SrmHeldSnow** (`compat/`): snow held by fences, gates, walls, slabs and stairs, and the path and farmland filler
  layer; rules in [snow_real_magic.md](snow_real_magic.md) 4d.
- **Heat levels** give no movement slowness; burning sprints at the normal hunger cost (CS-217).

Debug command `/elementstemp` prints the world value, the body value and the contributions. Headless checks:
`tools/test_temperature.sh` (`tools/temperature_test`, ids `CSW-H01` to `CSW-H33`, `CSW-H35` to `CSW-H65`; the list is in [cold_sweat.md](cold_sweat.md)), `tools/test_brewing_heat.sh` (`CSW-H34`, keg and Vinery heat reads, Creative Brewing), `tools/test_passthrough.sh`,
`tools/test_melting.sh`. The height graph: [temperature_by_height.png](cold_sweat/temperature_by_height.png).

## 3. Related

- 26.4 backports (the Frostbitten, icicles, ice blocks, Freezing): [frostbitten_backport.md](frostbitten_backport.md).
- Snow drifts in worldgen and frozen corpses: [creative_worldgen.md](creative_worldgen.md), [creative_loot.md](creative_loot.md).
- Texture and art needs left for the owner (EX-3): row `temperature #26`.
