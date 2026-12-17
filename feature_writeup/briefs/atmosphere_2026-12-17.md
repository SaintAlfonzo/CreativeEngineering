<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Brief: plan 2, Creative Atmosphere

Written 2026-12-17 from a code read; nothing here was built or run in game. Rulings:
[plan_creative_atmosphere.md](../plan_creative_atmosphere.md) sections 15 to 17. Rooms:
[design_temperature_rooms.md](../design_temperature_rooms.md). Feature: [creative_atmosphere.md](../creative_atmosphere.md),
[cold_sweat.md](../cold_sweat.md). Test rows: `tools/scratch_query/batches/r1218a/` (lint clean, not run).

Java paths are relative to
`development/creativeAtmosphere/src/main/java/com/SaintAlfonzo/creativeatmosphere/`. Cold Sweat paths are relative to
`DecompiledMods/ColdSweat-2.4.5/src/com/momosoftworks/coldsweat/`. Line numbers are of 2026-12-17.

## 1. Order, size, jars

| Order | Row | Size | Jars | Main risk |
|---|---|---|---|---|
| 1 | `temperature #153` (CA-28) | S | Atmosphere | dropping the condition without a "does it snow here" check makes rain storms blizzards |
| 2 | `temperature #136` (CA-30) | S to M | Atmosphere | cost of capped fills: a cave is refilled every 10 s, up to six times more cells than today |
| 3 | `temperature #160` (CA-33, CA-34) | S | Atmosphere | the model must win over Cold Sweat's own file |
| 4 | `temperature #150` (CA-33, CA-34) | M | Atmosphere | new block that exists only with Cold Sweat; placement from another mod's item |
| 5 | `temperature #130` (CA-7, CA-14 to CA-17, CA-32) | L | Atmosphere, Creative Brewing, one KubeJS client script | Cold Sweat's ids stay registered, so the swap lists do not convert them |
| done | `temperature #165` | docs | none | none |

Rows 1 to 4 are independent. #160 goes before #150 because both draw the same two sprites. #130 goes last: it touches the
body loop, two jars and the effects everybody reads. All but the Brewing part fit in one Atmosphere build.
Creative Common needs no change if the old-potion map lives in Atmosphere (section 5.4).

## 2. `temperature #153`: every snowy thunderstorm is a blizzard (CA-28)

**Condition to drop.** `TempCurves.blizzardClimate(Climate, int)` l.359, `c.seasonalSnow() && sub >= 9`. Its only caller is
`temperature/Precipitation.blizzard(Level, BlockPos)` l.191-203.

**New rule.** Thundering, and snow is what falls on that column: `SeasonTypes.precipitationAt(level, biome, pos) == SNOW`
with the biome lookup the method already has (a cave takes the surface biome). Keep `!applies(level) -> true`.
`blizzard()` does not check today that snow falls, so "return isThundering" is not enough.

**What reads it**

| Reader | Effect of the change |
|---|---|
| `temperature/WorldTemperature.java` l.170-171 | zeroes thunder outside a blizzard; the line is then dead, delete it |
| `temperature/TempCurves.weather` l.418-428 | blizzard cooling (-30, floor 0.0) now reaches frozen climates. `warmWeather()` is asked before snow, so a warm climate that snows high up would still get the warm thunder rule: ask snow first, since CA-28 says identical in all biomes |
| `compat/SrmSnowfall.java` l.34-36, 78-88, 107-125 | storm peak height and falling piles |
| `compat/StormSnow.java` l.90, 129 | storm layers placed and melted after the storm |
| `mixin/SrmHooksMixin.java` l.121-135, `mixin/SrmWorldTickMixin.java` l.81-96 | Snow! Real Magic's own thunder branch and `doBlizzard` |
| `temperature/client/BlizzardSnow.java` l.37 | particles: `blizzardSnow` 2.0, through `PrettyRainBlizzardMixin` and `PrettyRainSnowSpeedMixin` |

Not affected: `StormSnow.onLevelTick` l.181, `SnowHeights`, WTHIT (reads nothing of it).

**Text to correct.** Comments in `Precipitation` l.39 and 185-190, `TempCurves` l.35 and 354-358, `SrmHooksMixin` l.122;
config comment `TempConfig` l.158-163; `tools/temperature_test` `TempCurvesTest` l.494-503 (CSW-H59 asserts "never a
blizzard" for frozen, extreme and permanent winter); cold_sweat.md l.378, 852-857 (CSW-241), 966; weather.md l.22, 268-270,
600 (WE-40); `tools/gen_weather_table.py` l.734-736 (writes weather_by_biome.md l.70); creative_elements.md l.69-71;
snow_real_magic.md SRM-26; user_checks.md l.49 and 1707; `unreleased.md` near l.109.

**Wrong premise.** The "no fault visible" of CQ-CSW-250 (2026-12-16) came from shots in snowy plains, a frozen biome that
could not have a blizzard. They showed plain snowfall and prove nothing. The row's bug half ("no snow piles seen falling
during snowy thunder") is explained by the old rule in frozen biomes. SQ-SRM-46 (taiga) covers the old rule's own biomes.

## 3. `temperature #136`: room sizes as Cold Sweat's (CA-30)

### 3.1 Built

`temperature/Rooms.java`: fill l.228-283, sources l.335-390, find, faces, `blockChanged`, constants `OPEN_LIFE` 200, `IDLE`
1200, `LIFE` 12000, `SWEEP` 200, `SOURCES_EVERY` 20 (ticks). `RoomRules.spread(air, full)`: 1 up to `full`, then `full / air`.
`HeatParams` l.91-101 and `HeatConfig` l.127-139, `[temperature.rooms]`: `maxAir` 2000, `fullAir` 200, `strong` 5, `roof`,
`room`, `exchange`. `temperature/coldsweat/ColdSweatBridge.roomHeat` gives a Hearth, Boiler or Icebox its worth and turns it
off on redstone. `FoodTemp.onApplicable` l.105 keeps the effect icon away in a room with a machine. `/elementstemp room`
reads a room. Tests SQ-ATM-50 to -52 passed on 2026-12-16.

### 3.2 Cold Sweat's limits

`config/coldsweat/world.toml` holds the mod's defaults (`config/spec/WorldSettingsConfig.java` l.715-794).

| Machine | Volume (paths) | Range from the source or a pipe end | Range with pipes | Warm-up | Strength | Fuel interval |
|---|---|---|---|---|---|---|
| Hearth | 12000 | 20 blocks | 96 | 1200 ticks | 10 | 40 ticks |
| Boiler | 2000 | 16 | 96 | 1200 | 5 | 40 |
| Icebox | 2000 | 16 | 96 | 1200 | 5 | 40 |

Read in `common/blockentity/HearthBlockEntity` l.173-183, `BoilerBlockEntity` l.125-136, `IceboxBlockEntity` l.149-160.
Used in `HearthBlockEntity.tickPaths` l.461-463: a cell spreads while the path count is below the volume, it is within the
range (sphere) of its origin, and within the pipe range (cube) of the machine. Cells that see the sky within 64 blocks are
dropped. `WorldHelper.isSpreadBlocked` l.258: a full side of the collision shape blocks; iron bars, leaves and Create's
encased fluid pipe let air through (config list); water blocks.

Campfires and furnaces have no air fill in Cold Sweat, only block heat within 7 blocks.

### 3.3 How ours compares

| | Cold Sweat | Ours today |
|---|---|---|
| Too big | fills up to the volume and stops; what it reached is warm | over `maxAir` there is no room at all |
| Inside the volume | full strength everywhere | full up to 200 blocks (plain heaters) or 200 x 5 = 1000 (machines), then diluted |
| A leak | spreads into the open, still works | not a room |
| Distance | 16 or 20 blocks | none, a room has one value |

**Wrong premises.** The 200 and 1000 of CA-30 are not caps. They are the volumes heated at full worth; the cap is `maxAir`
2000 (design doc D2). Replacing only those two would still refuse every room over 2000. The plan's section 17 also says
Cold Sweat's Automatic Hearth, Boiler and Icebox are false; they are true since commit 66ac03462 (2026-12-16).

### 3.4 Build

1. Full volume per machine: Hearth 12000, Boiler 2000, Icebox 2000. They replace `strong`.
2. `fullAir` for plain heaters 200 -> 2000 (CA-Q8).
3. `maxAir` 2000 -> 12000, with a higher allowed maximum in the config (CA-Q9).
4. Keep the dilution past the full volume. Do not add the 16 and 20 block ranges: a room is one value.
5. Change with it: `RoomRulesTest` (75/200 and 800/200 cases), the design doc's D2 note, creative_atmosphere.md section 3,
   config comments. `configs_edited/root_config/creativeatmosphere-common.toml` has no `[temperature.rooms]` section, so the
   new defaults apply on the first boot.

### 3.5 Cost

Synthetic benchmark of the same fill (a plain array world, 512 MB Java). Real chunk reads are slower: a lower bound.

| Air blocks | Fill, best | Fill with the cell index, mean |
|---|---|---|
| 2016 | 0.21 ms | 0.57 ms |
| 12000 | 1.47 ms | 2.38 ms |
| 32000 | 4.15 ms | 6.86 ms |
| 108000 | 15.9 ms | 37.4 ms |

A closed room is cheap: filled once, kept 10 minutes, refilled early only when a block changes one of its closed faces, dropped
after a minute unused. Three costs grow with the cap:

- **Open spaces and caves.** They fill to the cap, fail, and are refilled every 200 ticks for every player and mob cell that
  asks. Keep a "too big" result longer (1200 ticks is safe: a block placed inside the known cells drops it already; only
  sealing beyond the capped edge waits for the refresh), and limit fills to a few per tick.
- **Sources.** `sources()` walks the whole shell every 20 ticks only to collect chunks. Collect the chunk set once at fill.
- **Memory.** One index entry per air cell; the idle drop keeps it bounded.

SQ-ATM-61 measures this in game.

## 4. `temperature #160` and `#150`: the thermometer (CA-33, CA-34)

Texture picked: [thermometer_level_2.png](../cold_sweat/thermometer_level_2.png); all levels:
[thermometer_levels.png](../cold_sweat/thermometer_levels.png).

**Wrong premises.** (a) That file is only the red filling. The glass and frame are a second sprite, `thermometer.png` in the
same folder, so the build needs both. (b) The change text of #160 ("texture follows world temperature") is replaced by
CA-33. (c) The number of #160 and the two stacked icons are built already; only an option is missing.

### 4.1 Item

Today: `cold_sweat:thermometer`, model `item/generated`, layer0 the outline, layer1 `thermometer_level_N` by the predicate
`cold_sweat:temperature`. As shipped the bulb is at the top; flipped it is at the bottom.

Build: our copy of `assets/cold_sweat/models/item/thermometer.json` with the outline and level 2, no `overrides`, and a
`display` block that adds 180 to the z rotation in every context. UVs cannot be set on generated layers.

| Context | rotation | translation | scale |
|---|---|---|---|
| gui | 0, 0, 180 | | |
| ground | 0, 0, 180 | 0, 2, 0 | 0.5 |
| head | 0, 180, 180 | 0, 13, 7 | |
| thirdperson_righthand | 0, 0, 180 | 0, 3, 1 | 0.55 |
| firstperson_righthand | 0, -90, 205 | 1.13, 3.2, 1.13 | 0.68 |
| fixed | 0, 180, 180 | | |

Computed from vanilla's `item/generated`, not seen in game: CQ-ATM-08 judges them.

Where: a required built-in pack on top, as `resourcepacks/soul_fire_down` (`glass/AtmosphereGlass.java` l.35-75). A plain file
in our jar can lose to Cold Sweat's. No texture is copied, so no `sources.csv` row for the item.

### 4.2 Wall block

Nothing exists. New `creativeatmosphere:thermometer`, registered only with Cold Sweat loaded, no item of its own.

- **Model:** one thin plate with both sprites on its front, drawn upside down with swapped v (`"uv": [4, 16, 12, 0]`) or
  `"rotation": 180` on the face; cutout; the blockstate turns it for four sides.
- **Shape:** about 4, 0, 15 to 12, 16, 16 for a north-facing one; no collision; breaks without a sturdy face behind it.
- **Placement:** right-click on the side of a block with the Thermometer, after the block's own use (a `useOn` on
  `ThermometerItem` by mixin keeps that order). Top and bottom faces do nothing. A right-click in the air stays Cold Sweat's.
- **Drops:** one `cold_sweat:thermometer`, also as the pick block. A plain loot table naming that item logs an error without
  Cold Sweat: use Common's conditional loot or override `getDrops`.
- **Lang:** `block.creativeatmosphere.thermometer`.
- **Textures:** reference Cold Sweat's two sprites in the model (no copy, no row), or copy both into our `textures/block` with
  two `sources.csv` rows. CA-34 says "the sprite is an exact copy", so copy both.

### 4.3 Number and icon stack

- **Number:** `temperature/client/TempGauge.java` l.40-65 draws the surroundings' temperature beside the hotbar while a
  Thermometer is carried. Cold Sweat labels one in an item frame (`mixin/MixinItemFrameLabel`). Nothing to build.
- **Stack:** `temperature/client/TempHud.java` `icons()` l.70-83 already puts the body icon (player head) below and the world
  icon (globe) above when their levels differ. The option adds both at all times, also when equal or comfortable. New boolean
  in `temperature/TempClientConfig.java`, default false (proposed name `bothIcons`, used by CQ-ATM-10).

## 5. `temperature #130`: Frost Immunity, Fire Resistance, Spicy (CA-7, CA-14 to CA-17, CA-32)

Icon picked: [ice_resistance.png](../cold_sweat/ice_resistance.png). Burning hearts sheet:
[burning_hearts.png](../cold_sweat/burning_hearts.png).

### 5.1 Built and missing

| Part | Built | Missing |
|---|---|---|
| Frost Immunity | Cold Sweat's Ice Resistance blocks freezing and hypothermia (`TempEffects.hurt` l.283-297, `SnowFrost` l.94-106, `MobTemperature` l.613, 652-655) | own effect and potions, body limit, all readers on the new effect |
| Body limits | `ClothingRules.felsicFloor` (a floor at the 3 s drift), `BodyTemperature.soulSproutSecond` (a per-second step) | floor 32.5 for Frost Immunity, ceiling 67.5 for Fire Resistance, 15 points per 2 s toward the limit when past it |
| Heat Immunity | effect, 3 minutes from spicy food | remove |
| Spicy | effect for 600 ticks, `SPICY_BURN` source (bypasses armor, so shields too), +30 to the body's target, heat hits doubled | 1.0 damage per 3 s (5 hearts), body to 82.5 over the duration and never lowered, fire blocked, no doubling |
| Burning hearts | nothing: `FrozenHeartsMixin` says "Burning hearts wait for their art (row temperature #26)" | the art and the drawing |
| Dragon armor | unchanged by ruling | nothing |

Details to keep in mind: the drift runs every 3 s, so the 2 s rate needs the per-second step. Fire Resistance's ceiling does
not apply during Spicy (CA-15 reading). `onAttack` then cancels fire hits while Spicy runs, and Spicy's own source must not
count as fire.

### 5.2 Every place that names Heat Immunity (ours)

| Place | Where |
|---|---|
| Java | `temperature/FoodTemp` l.50-55, 124-153; `EffectRules` l.90-111; `TempParams` l.193-202; `TempConfig` l.57-59, 256-266, 416-420 (`heatImmunityTicks`, `spicyBurn`); `TempTooltips` l.160-162; comment in `SoulFire` l.41 |
| Lang | Atmosphere `en_us.json` l.93, 142, 143, 177, 178; death texts of Spicy l.179-180 stay |
| Texture | `textures/mob_effect/heat_immunity.png`; `texture_sources/sources.csv` l.443, `ledger.csv` l.293 |
| Config copy | `configs_edited/root_config/creativeatmosphere-common.toml` l.1649-1671 |
| KubeJS | `kubejs/assets/creativeatmosphere/kubejs/clothing_tooltips.js` l.71 (item info text, already out of date) |
| Docs | cold_sweat.md l.721-724 (CSW-80), 741 (CSW-85), 922 |
| Tests | `tools/temperature_test` `ClothingRulesTest` l.296-304 (CSW-H27); rows CSW-80, CSW-85, CQ-CSW-80 of batches/r1211 |

No potion, recipe or item tag names it. Tag `creativeatmosphere:food/spicy` stays.

### 5.3 Every place that names the old cold potions and the soul sprout recipe

| Place | Where |
|---|---|
| Cold Sweat | effect `ice_resistance`; potions `ice_resistance` (3600 ticks), `long_ice_resistance` (7200) in `core/init/PotionInit`; two recipes in `core/event/PotionRecipes`; enchanted golden apple gives the effect for 6000 ticks (`common/event/ApplyPotionEffects` l.31); `config/coldsweat/item.toml` l.247-249 |
| Our brewing | `development/creativeBrewing/src/main/resources/kubejs_startup/creativebrewing/potions.js` l.183-190 (`CS_POTION_MIXES`) and l.283-284 |
| Docs | cold_sweat.md l.51, 61, 62, 109, 187, 190, 217, 257, 259, 421 (CSW-13) |
| Tests | CSW-13 and CQ-CSW-13 of batches/r1206cs |

The soul sprout itself stays: food, barter loot, physics tag.

**Wrong premises.** The recipe does not go through NCH: it is a MoreJS brewing mix in potions.js. Removing it there is not
enough, because Cold Sweat registers the same recipe itself. "Fire Resistance" is shown as "Fire Immunity" in the pack
(effects.md l.91, 319), so the two names pair up. The picked icon is byte for byte the shipped `chilled.png`: Frost Immunity
and Chilled would look the same in the effect list (CA-Q10).

### 5.4 Ids and saves

| Old id | New id | How |
|---|---|---|
| `creativeatmosphere:heat_immunity` | `minecraft:fire_resistance` | `replaces` entry in `data/creativeatmosphere/swaps/atmosphere_merge.json` |
| `creativeelements:heat_immunity` | `minecraft:fire_resistance` | its own `replaces` entry: the file's namespace rule would send it to the removed id |
| `cold_sweat:ice_resistance`, `cold_sweat:long_ice_resistance` (potions) | `creativeatmosphere:frost_immunity`, `long_frost_immunity` | **swap lists cannot**: the ids stay registered, and `PotionByNameRemapMixin` returns early for a registered id. A change of `Potion.byName` in Atmosphere covers bottles, splash, lingering, tipped arrows and potion fluids |
| `cold_sweat:ice_resistance` (effect) | `creativeatmosphere:frost_immunity` | deny and replace in `FoodTemp.onApplicable` (its Warmth pattern), for every living entity; saved effects need one check when the entity joins |

Also: hide Cold Sweat's two potions in JEI, and cancel its two brewing recipes.

### 5.5 What Frost Immunity reuses

- Effect and potions: a `DeferredRegister` in Atmosphere beside `TempEffects.EFFECTS`. KubeJS registers potions too early for a
  modded effect.
- The three readers of 5.1, pointed at the new effect. `felsicFloor` for the limit, `soulSproutSecond` for the speed.
- Brewing: `mix()` in potions.js: Mundane + `global.item.mint_leaves` (`neapolitan:mint_leaves`), + redstone for the long one.
  Without Neapolitan: Fire Resistance + `global.item.fermented_spider_eye`. No other mix uses either pair.
- The icon: a copy in `textures/mob_effect/frost_immunity.png` with a `sources.csv` row.
- Burning hearts: ruled as vanilla's frozen heart recolored with the lava palette
  ([plan](../plan_creative_atmosphere.md) l.232), made with `palette_swap.py`; `EffectRules` has the `BURNING_HEARTS` feature
  already, so the burning level can draw them with the same hook. A new texture needs a `sources.csv` row.

## 6. `temperature #165`: done

Both files copied unchanged from the Cold Sweat 2.4.5 jar, linked in CA-32 and CA-33, two `sources.csv` rows. License: the
jar's `mods.toml` says "GNU General Public License v3.1"; the jar holds no license text, and no GPL 3.1 exists. Read as
GPL-3.0, as the repo does elsewhere: unchanged copies and changed versions may be shipped under GPL-3.0 with the source and
authors named. Our own work has the same license.

## 7. Defaults the build starts on

None changes a ruling. Those the owner should confirm are questions in
[plan_creative_atmosphere_decisions.md](../plan_creative_atmosphere_decisions.md) (CA-Q8 to CA-Q13); the rest are build choices.

| Row | Point | Safest default | Question |
|---|---|---|---|
| #136 | full volume of a campfire or furnace: Cold Sweat has no number | 2000, its smallest volume | CA-Q8 |
| #136 | largest room | 12000, its largest volume; config allows up to 65536 | CA-Q9 |
| #130 | Frost Immunity and Chilled share one icon | the owner's pick as ruled | CA-Q10 |
| #130 | does Spicy still cancel the heat penalties of the levels (CS-63)? CA-15 does not say | keep | CA-Q11 |
| #160 | "on while debugging" | config default off; also shown while F3 is open | CA-Q12 |
| #150 | does the wall block show a number | look-at tooltip only, nothing drawn in the world | CA-Q13 |
| #130 | length of the potions | Cold Sweat's 3:00 and 6:00 | |
| #130 | "acid" damage: the pack has no shared acid source | keep our own source, bypassing armor and shields | |
| #130 | recipe without Creative Brewing | none | |

## 8. Tests

Batch `r1218a`: 0 lint errors; the warnings are config edits during the run, followed by `/cdevreload elements` as in r1211.

| Row | Server | Client |
|---|---|---|
| #153 | SQ-ATM-65 (frozen biome, two seasons), SQ-ATM-66 (rain storm is none) | CQ-CSW-250 |
| #136 | SQ-ATM-51 (rewritten), SQ-ATM-60, SQ-ATM-61 | |
| #160 | | CQ-ATM-08, CQ-ATM-10 |
| #150 | SQ-ATM-64 | CQ-ATM-09 |
| #130 | CSW-13, CSW-80 (rewritten), SQ-ATM-62, SQ-ATM-63 | CQ-CSW-13, CQ-CSW-80 |

Run again unchanged: SQ-ATM-50 and SQ-ATM-52 (batches/r1216g), SQ-SRM-13 (batches/r1203). Not covered by a row: brewing without Neapolitan,
and the icon stack while F3 is open.
