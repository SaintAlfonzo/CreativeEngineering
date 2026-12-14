<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Elements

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
| Snow! Real Magic fold-in and deep snow | yes | [snow_real_magic.md](snow_real_magic.md) |
| Temperature (`temperature/`) | new | section 2 and [cold_sweat.md](cold_sweat.md) |

Stayed in Creative Compat: `HookFaults`, the JEI World tab, the Alex's Mobs fix `FleetFootedMixin`, `RareIceNoInsertMixin`.
Ids keep the `creativecompat` namespace; renaming them is open question CS-34 in
[plan_cold_sweat_decisions.md](plan_cold_sweat_decisions.md).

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

Debug command `/elementstemp` prints the world value, the body value and the contributions. Headless checks:
`tools/test_temperature.sh` (`tools/temperature_test`, ids `CSW-H01` to `CSW-H33`, `CSW-H35` to `CSW-H43`), `tools/test_brewing_heat.sh` (`CSW-H34`, keg and Vinery heat reads, Creative Brewing), `tools/test_passthrough.sh`,
`tools/test_melting.sh`. The height graph: [temperature_by_height.png](cold_sweat/temperature_by_height.png).

## 3. Related

- 26.4 backports (the Frostbitten, icicles, ice blocks, Freezing): [frostbitten_backport.md](frostbitten_backport.md).
- Snow drifts in worldgen and frozen corpses: [creative_worldgen.md](creative_worldgen.md), [creative_loot.md](creative_loot.md).
- Texture and art needs left for the owner (EX-3): row `temperature #26`.
