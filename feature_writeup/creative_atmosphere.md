<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Atmosphere

**Type:** writeup of the mod (layout: [layout.md](todo/layout.md)). Written 2026-12-16 with the merge of Creative Calendar and
Creative Elements (row `creative-split #20`, ids `creative-split #5`; plan section 14 of
[plan_creative_atmosphere.md](plan_creative_atmosphere.md)). Row status stays in `todo.csv`.

## 0. At a glance

| | |
|---|---|
| Gradle project | `:creativeAtmosphere`, `development/creativeAtmosphere` |
| Mod id, package | `creativeatmosphere`, `com.SaintAlfonzo.creativeatmosphere` |
| Config | `config/creativeatmosphere-common.toml` (`CalendarConfig`'s sections, then `AtmosphereConfig`'s), `creativeatmosphere-client.toml` |
| Scripts | `kubejs/data/creativeatmosphere/kubejs/`, `kubejs/assets/creativeatmosphere/kubejs/`, startup in the jar (`global.CAL`) |
| Requires | Creative Common, Creative Compat, Serene Seasons |
| Required by | Creative Delight, Creative Brewing |
| Optional | GeckoLib (witch hats), Cold Sweat and every other mod a hook targets |

## 1. What it contains

| Part | Package | Writeup |
|---|---|---|
| Day length, seasons, season types, crop seasons, wine clock | `time/`, `seasons/`, `CalendarPart` | [creative_calendar.md](creative_calendar.md), [time.md](time.md), [weather.md](weather.md), [crops.md](crops.md) 2.12.1 |
| Temperature, rain or snow, freezing | `temperature/` | [creative_elements.md](creative_elements.md) 2, [cold_sweat.md](cold_sweat.md) |
| Walking on blocks, pass-through, layers | `surface/` | [blockrunner.md](blockrunner.md) |
| Snow! Real Magic fold-in | `compat/` | [snow_real_magic.md](snow_real_magic.md) |
| Melting, item physics, gravity, shrapnel | `melting/`, `itemphysic/`, `gravity/`, `shrapnel/` | [melting.md](melting.md), [item_physics.md](item_physics.md) |

### 1.1 Gravity in the End (`misc-gameplay #14`, CA-31, built 2026-12-17)

One number sets gravity in the End: `[gravity] end` in `creativeatmosphere-common.toml`, default 0.5 of the Overworld's
(range 0.05 to 1.0). `gravity/EndGravity` multiplies the gravity attribute of every living thing in the End by it (creative
players and bosses included), so fall acceleration and the highest fall speed follow; items, projectiles and boats take it
through `LowGravity.pullScale`. Fall damage follows through the fall distance itself (`EndFallMixin` counts a block fallen as
`end` of a block, for mobs with their own fall rule such as horses, goats and foxes, for boats and for riders too): at 0.5 the
height before damage and the height per point of damage are doubled. A standing jump reaches about 2.2 blocks, a crouching one
1.2 as in the Overworld (`crouchJump = false` turns that rule off). Two exceptions keep Overworld gravity and falls: Create's
diving boots (`#create_gravity:anti_low_gravity_boots`) and gliding on an elytra. Create: Gravity's own End value and its 7.5 %
cut of the fall distance each tick are off there (`CreateGravityEndMixin`), so the two never stack; its oxygen rule stays
([creative_engineering.md](creative_engineering.md) 7.4). Replaces the old "5 more safe blocks, half damage" rule (`endSafeBlocks`,
`endFactor`, CA-12; both config keys are gone from `[surface.falls]`). The who, falls and jumps readings are agent defaults
(2026-12-17, [decisions](plan_bug_session_1216_decisions.md)). Run 2: SQ-ATM-28 (husks 5.5, 7.5 and 13.5 blocks: 0, 1 and 4
damage; a horse 13.5 blocks: 1; a husk in copper diving boots 7.5: 4, as in the Overworld): PASS 2026-12-17.

## 2. The merge and old worlds

Both jars and every id of theirs became `creativeatmosphere`, with the ids this code still had under `creativecompat:` (tags
`passthrough/*`, `melting/*`, `physics/*`, `snow_height/*`; the entities `falling_layer` and `shrapnel`; the block
`bamboo_leaves_full`; the chunk capability `pass_counts`).

| What an old world or config holds | Read by |
|---|---|
| Registry ids (effects, items, blocks, entities, menus) and the chunk capability | swap list `data/creativeatmosphere/swaps/atmosphere_merge.json` |
| Entity data, a player's kept data | `OldKeys.onJoin`, renamed when the entity joins |
| Waterskin and fridge item keys | `OldKeys.tag`, renamed where they are read |
| Cauldron and storm snow level data, surface height of a chunk | `OldKeys.data`, `SurfaceHeights` (old key read once, then saved under the new one) |
| `creativecalendar-common.toml`, `creativeelements-common.toml`, `creativeelements-client.toml`, and the sections older jars kept elsewhere | `MovedKeys`, before the config registers; ids in values are renamed |

Kept under their old names on purpose: the level data `creativeengineering_season_clock`, the block entity keys
`CreativeElementsLayers` and `CreativeCompatPass`, `creativecompat:risen_corpse` (Creative Compat's), the `creativeengineering.` and
`creativecompat.` lang keys, and the commands `/ccaltime`, `/elementstemp`, `/cdevreload elements`.

`mods.toml` accepts no version of `creativecalendar` or `creativeelements`: with a leftover jar Forge stops at the mod list
instead of running everything twice. `installToMods` moves both out (`replaces_jars`). None of this is ever pruned.

## 3. Rooms and roofs

Built 2026-12-16 from the [rooms design](design_temperature_rooms.md) (`temperature #136`); code `temperature/Rooms`
(finding, cache, sources), `temperature/RoomRules` (numbers), config `[temperature.rooms]`. Overworld only; players, mobs
and kegs.

- **Finding.** A fill of the air from the creature's eyes, at most `maxAir` (12000) blocks. Solid faces close a room
  (slabs and stairs with the face they fill), doors and trapdoors open or shut, glass blocks and panes; leaves, bars and
  fences do not. A cell above the topmost solid block, an unloaded chunk or too much air means no room. Rooms and open
  spaces are remembered per world (nothing is saved); a block change in or around one drops it at once
  (`LevelChunkPassMixin`), an open space is looked at again after 10 s, one that is only too big after 60 s. A fill that
  meets a known open space stops there, and once a tick has filled 12000 blocks mobs and kegs wait for a later one.
- **Value.** Outside = season, biome and height at the surface, without weather, time of day, daily fluctuation and
  depth. The room pulls it 1.25 levels toward comfortable, adds its heaters and coolers, and lets 10% of the difference
  back in. A roof that is no room pulls 0.5 level (above the underground line only).
- **Heaters and coolers.** Every source block or machine of `[temperature.sources]` in or around the room adds its distance
  from comfortable (campfire 32.5, furnace 25), whole in up to 2000 blocks of air (`fullAir`), less in more; together never past the
  hottest one's own temperature. A Hearth, Boiler or Icebox adds its 2.5 levels, whole up to Cold Sweat's own volumes
  (12000, 2000, 2000; `hearthAir`, `boilerAir`, `iceboxAir`; CA-30), never past warm or chilly, and gives no Warmed or Chilled in that room.
- **Reading it.** `/elementstemp room` (operators) prints size, sources and value and draws the walls in particles; the
  hover text of the temperature icons names "a roof overhead" or "a closed room".

**Test world** (`temperature #162`): `/cdevplots temperature [x y z]` (Creative Devtools) builds plots with signs for snow,
water, magma, heated floors, glass, icicles, clothing and rooms at any place; `bash
tools/test_world/build_temperature_world.sh WORKDIR` saves them as a superflat world,
`tools/test_world/temperature_test_world.zip` (unpack into `saves/`). The plots are written by
[gen_temperature_plots.py](../tools/test_world/gen_temperature_plots.py).

## 4. Tests

- **SQ-ATM-01** Old save: a world made with the two old jars, then loaded with the merged one: season and day count the same;
  a warm player, a villager's acclimation, falling layers, full bamboo leaves, a Cold potion effect and a waterskin carry over;
  no missing-registry warning; both config files carried.
- **SQ-ATM-02** A leftover `creativeelements` jar beside the merged one is refused at the mod list.
- [ ] **ATM-01 Rooms:** on a winter night stand outside, under a roof, in a closed hut, then light a campfire in it -> each
  step is milder; open the door -> no change; take out a wall block -> cold at once. (`temperature #136`)
- [ ] **ATM-02 Hearth room:** a fueled Hearth in a closed room -> the room warms, no Warmed icon; a lever on it -> it stops
  and its fuel stays. (`temperature #136`, `#41`)
- [ ] **ATM-03 Test plots:** `/cdevplots temperature` on flat ground -> signs and plots for each mechanic; click "Mid
  winter" and "Midnight" -> season and time change. (`temperature #162`)
- **SQ-ATM-28** End gravity (see 1.1): gravity attribute 0.04 in the End and 0.08 with diving boots; fall damage counts half the height. PASS 2026-12-17 (r1217br).
- **SQ-ATM-10 to -14, -20 to -30, -40 to -42, -50 to -52, CQ-ATM-01 to -07** scratch rows of plan groups 3 to 10
  (`tools/scratch_query/batches/r1216g`).
- The parts keep their own lists: `CAL-`, `CSW-`, `BR-`, `SRM-`, `MELT-`, `IPH-`.

## 5. History

- 2026-12-17: End gravity of 50 percent as one system (`[gravity]`, 1.1); `endSafeBlocks` and `endFactor` removed (`misc-gameplay #14`).
- 2026-12-16: Creative Calendar (carved 2026-11-01) and Creative Elements (split 2026-12-06) merged.
