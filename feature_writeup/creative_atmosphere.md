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
diving boots (`#creativeatmosphere:diving/boots`) and gliding on an elytra. Outside the End, items, projectiles and boats
follow vanilla gravity; this End rule is the only fall rule, and the End's air is [void_air.md](void_air.md). The mod
Create: Gravity is not part of the pack: an optional dependency in `mods.toml` whose version range never matches makes
Forge refuse to start client and server when it is installed (L44, L45). Replaces the old "5 more safe blocks, half
damage" rule (`endSafeBlocks`, `endFactor`, CA-12; both config keys are gone from `[surface.falls]`). The who, falls and jumps readings are agent defaults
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
  from comfortable (campfire 32.5, furnace 25), whole in up to 1000 blocks of air (`fullAir`; CA-36, 2026-12-18), less in more; together never past the
  hottest one's own temperature. A Hearth, Boiler or Icebox adds its 2.5 levels, whole up to Cold Sweat's own volumes
  (12000, 2000, 2000; `hearthAir`, `boilerAir`, `iceboxAir`; CA-30), never past warm or chilly, and gives no Warmed or Chilled in that room.
- **Reading it.** `/elementstemp room` (operators) prints size, sources and value and draws the walls in particles; the
  hover text of the temperature icons names "a roof overhead" or "a closed room".
- **Sizes (CA-30, 2026-12-17; CA-36, 2026-12-18).** `[temperature.rooms]` `maxAir` 12000 [2000] (up to 65536), `fullAir` 1000 [2000],
  `hearthAir` 12000, `boilerAir` 2000, `iceboxAir` 2000; `strong` is gone. Over `maxAir` there is no room. Cold Sweat's own
  limits and the cost of a big fill: [design_temperature_rooms.md](design_temperature_rooms.md) D8.

### 3.1 Thermometer and the two icons (`temperature #160`, `#150`, CA-33, CA-34; built 2026-12-17)

- **Item.** Cold Sweat's Thermometer is drawn upside down with its outline and the level 2 fill, the same at every
  temperature (built-in pack `resourcepacks/thermometer`, model `cold_sweat:item/thermometer`). The number beside the hotbar
  gauge is the surroundings' temperature.
- **Wall block.** `creativeatmosphere:thermometer` exists only with Cold Sweat: right-click the side of a block with the
  Thermometer to hang it flat on the wall (top and bottom faces do nothing; waterloggable). Breaking it, or the wall
  behind it, gives the Thermometer back.
- **Gauge (`temperature #168`, CA-38, CA-42; built 2026-12-18).** The wall block is a gauge in Create's gauge art
  (Create 0.5.1 `gauge.png`, MIT, copied unchanged): a needle on a half dial, Create's stressometer face above the hub
  and its speedometer face mirrored below. It reads the temperature where it hangs every 2 s (the keg's reading: rooms
  and heat sources count). The needle is horizontal at comfortable's middle, rises to straight up at the top of the
  scale and drops to straight down at the bottom (90 degrees each way, as Create's gauges sweep), turning smoothly.
  Looking at it shows "Temperature: level (number)" in WTHIT and, with Create, Create's hover box by the crosshair with
  the temperature and the comfort level, goggles or not (WTHIT's block heat and mob temperature lines, by contrast,
  need a thermometer worn or carried since 1.4.0, ruling B126; [wthit_lines.md](wthit_lines.md) 2.14). Numbers follow the hotbar gauge's unit and mode. A wall
  Thermometer hung before this build reads nothing until it is hung again.
- **Both icons.** Client option `bothIcons` in `creativeatmosphere-client.toml` (off): the body icon sits under the
  surroundings icon at all times, also when they match or both are comfortable. The stack also shows while F3 is open.

### 3.2 Frost Immunity, Fire Resistance, Spicy (`temperature #130`, CA-7, CA-14 to CA-17, CA-32; built 2026-12-17)

- **Frost Immunity** (`creativeatmosphere:frost_immunity`, Cold Sweat's Ice Resistance icon; Chilled uses the same picture,
  CA-Q10) replaces Cold Sweat's Ice Resistance: 3:00, 6:00 with redstone; brewed from a Mundane Potion + mint leaves (with
  redstone for the long one; without Neapolitan from Fire Resistance + a fermented spider eye). It blocks freezing and frost
  damage and keeps the body at mid chilly (32.5) or warmer; a body below it rises 1 level every 2 s
  (`[temperature.immunity] secondsPerLevel`). Old Ice Resistance bottles, effects and the enchanted golden apple give it.
- **Fire Resistance** (shown as Fire Immunity) keeps the body at mid warm (67.5) or cooler, with the same speed [no limit];
  the limit does not apply during Spicy.
- **Spicy** (spicy food, 30 s, `spicyTicks` 600): half a heart every 3 s (`spicyDamage` 1.0, `spicyDamageTicks` 60) through
  armor and shields; fire, lava and heat do no damage meanwhile and heat levels bring no penalties; the body warms to mid
  hot by its end and is never lowered [heat damage doubled for 30 s, then Heat Immunity for 3 minutes]. **Heat Immunity is
  removed**: running ones load as Fire Resistance.
- **Burning hearts** replace the health hearts during Spicy, at the burning level and while on fire without Fire
  Resistance; poison and wither hearts stay.

**Test world** (`temperature #162`): `/cdevplots temperature [x y z]` (Creative Devtools) builds plots with signs for snow,
water, magma, heated floors, glass, icicles, clothing and rooms at any place; `bash
tools/test_world/build_temperature_world.sh WORKDIR` saves them as a superflat world,
`tools/test_world/temperature_test_world.zip` (unpack into `saves/`). The plots are written by
[gen_temperature_plots.py](../tools/test_world/gen_temperature_plots.py).

### 3.3 Villager temperature from the clothes slots (`mob-and-block-tweaks #11`, D156, D159; built 2026-12-17; R109 not built, row `mob-and-block-tweaks #20`)

An MCA villager has four clothes slots next to its armor slots ([design_mca_villager_inventory.md](design_mca_villager_inventory.md) 7).
`temperature/VillagerOutfit` reads the clothes slots when MCA and Creative Compat are loaded, else the armor slots: temperature comes only
from the clothes slots, the armor slot never counts, an empty clothes slot counts nothing; sewn insulation and Felsic pieces follow, and so does
`MobTemperature.dressVillager`, which puts clothing into the clothes slots instead of the armor slots (Creative Compat's `McaArmorKeepsClothesMixin` is cut down to the armor moves). The
villager screen's level reads the same value. Players and villagers without clothes slots keep their rule (armor counts, a cosmetic slot
overrides); an MCA zombie villager follows the villager rule (agent default, 2026-12-17). The warm-feet check (`SnowLayers`) and the freeze
immune check (`SnowFrost`) count the clothes slots as well as the armor slots (D159). **R109 (2026-12-17) revises this:** armor in the armor
slots will apply temperature effects like clothing; code to follow. Tests: CMP-74 in [creative_compat.md](creative_compat.md).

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
- Run r1218a, [run doc](testing/scratch_run_2026-12-17.md) 8 and 9 (`tools/scratch_query/batches/r1218a`, plan 2 of 2026-12-17): **SQ-ATM-51** room values (rewritten) and
  **SQ-ATM-60, -61** Hearth, Boiler and Icebox volumes and the cost of big fills (`temperature #136`); **SQ-ATM-62, -63**
  carry-over of old potions and effects, the body limits (`#130`); **SQ-ATM-64** wall Thermometer (`#150`); **SQ-ATM-65,
  -66** blizzards in frozen biomes, rain storm is none (`#153`); **CQ-ATM-08** Thermometer item, **CQ-ATM-09** wall block,
  **CQ-ATM-10** gauge number and both icons (`#160`, `#150`). Reruns unchanged: SQ-ATM-50, -52, SQ-SRM-13. Server rows PASS 2026-12-17; the client rows CQ-ATM-08, -09, -10 are owner looks; CQ-CSW-250 is running again.
- [ ] **ATM-04 Wall Thermometer:** right-click the side of a stone block with a Thermometer -> it hangs flat, upside down
  like the item; top face -> nothing; look at it -> the surroundings' level and number; break it -> the Thermometer drops.
  SQ-ATM-64 PASS 2026-12-17; the look CQ-ATM-09 is the owner's (r1218a). (`temperature #150`)
- [ ] **ATM-06 Gauge (`temperature #168`):** hang a Thermometer outside on a winter night and one in a heated hut -> the
  outside needle points down, the hut one near horizontal or up; light a campfire by the outside one -> its needle
  turns up within a few seconds; WTHIT reads "Temperature: level (number)"; with Create the hover box by the crosshair
  shows the temperature and the comfort level without goggles. Server half: SQ-ATM-68 (batches r1218).
- **SQ-ATM-67** heater volume 1000 (`temperature #166`); **SQ-ATM-68** the gauge's reading (`#168`); **SQ-ATM-69** a fish
  bucket carries the spawn water (`#110`); **SQ-ATM-70** (no longer applies: Create: Gravity is removed): batches/r1218/atmosphere_build.qb. CSW-54 (`#132`) and CSW-55 (`#110`) rewritten 2026-12-18 in
  batches/r1206cs/csw.qb.
- [ ] **ATM-05 Both icons:** `bothIcons = true` in `creativeatmosphere-client.toml`, comfortable weather -> two icons
  (body under the surroundings); off -> none; off with F3 open -> both. Owner look CQ-ATM-10 (r1218a: off, no icons; on, both icons, body below). (`temperature #160`)
- The parts keep their own lists: `CAL-`, `CSW-`, `BR-`, `SRM-`, `MELT-`, `IPH-`.

### Owner looks on client captures (2026-12-28)

- CQ-ATM-08 (Thermometer item) passed. CQ-ATM-10 (both icons) passed for the case with both icons forced and comfortable weather shown;
  the separate "show when comfortable" option is `temperature #187`, not built.
- CQ-ATM-09 shots were not judged: they show the wall block from before the gauge (CQ-ATM-11 covers the gauge).

### 1.4.0 leftovers tests (open)

Rows of scratch run r1229 ([README](../tools/scratch_query/batches/r1229/README.md): boots and setup). Each line names its batch.

- [x] **ATM-83:** ([c_book_cans.qb](../tools/scratch_query/batches/r1229/c_book_cans.qb)) The server starts without Create: Gravity: no mixin error, no trace of the mod. Expected: no Create: Gravity jar, no refusal line, no mixin error of the End gravity. *2026-12-29 scratch server PASSED (r1229).*
- [x] **ATM-84:** ([c_book_cans.qb](../tools/scratch_query/batches/r1229/c_book_cans.qb)) Nine kinds of falling things take half the pull in the End, all of it in the Overworld, without Create: Gravity. Expected: `end = 0.5`; 9 entities each; every type 0.45 to 0.55 of its Overworld drop. *2026-12-29 scratch server PASSED (r1229).*
- [x] **ATM-85:** ([c_book_cans.qb](../tools/scratch_query/batches/r1229/c_book_cans.qb)) Falls in the End count half for husks and a horse; diving boots keep Overworld falls, without Create: Gravity. Expected: attribute 0.04 on husk and horse, 0.08 with the boots; damage: husks 0, 1 and 4 (half the height counts: ceil(distance / 2 - 3)), the horse 1 (its own rule, ceil(6.75 / 2 - 3)), the husk with boots 4 (an Overworld fall: vanilla leaves out the landing tick, so 6.57 of the 7.5 blocks count); no mixin error naming EndFallMixin or CreateGravityFallMixin (CA-35, 2026-12-18: Create: Gravity's own End cut is off, so only the 50% rule counts). *2026-12-30 scratch server PASSED (r1229).*

### 1.4.0 follow-up tests (open)

- [x] **ATM-86:** ([fu_client.qb](../tools/scratch_query/batches/r0102/fu_client.qb)) Fleet-Footed widens the view by an eighth of its own speed bonus on fast ground too. Expected: view factor 1.125 on smooth stone (block speed 1.25) with the bonus on, the same as on ground of speed 1.0. Before the fix it was 1.176 on smooth stone. (TODO `food-tuning #94`) *2027-01-02 scratch client PASSED (r0102): 1.1250 on dirt and on smooth stone.*

## 5. History

- 2026-12-19: the client JEI scripts (`kubejs/assets/creativeatmosphere/kubejs/clothing_tooltips.js`, `jei_hidden_technical.js`) wrap their `JEIEvents` call in `Platform.isLoaded('jei')` (JEI is optional; `creative-split #23`, CQ-CCB-03, r1219); the generator `tools/item_physics_audit.py` writes the guard too.
- 2026-12-17: villager temperature from the clothes slots (3.3, `mob-and-block-tweaks #11`, D156); R109 revises it.
- 2026-12-17: plan 2 built, tested 2026-12-17 (r1218a, owner looks open): blizzards everywhere it snows (`temperature #153`), rooms to 12000 blocks
  (`#136`), wall Thermometer, upside-down item and `bothIcons` (`#150`, `#160`), Frost Immunity, body limits, Spicy as a
  steady burn, burning hearts, Heat Immunity removed (`#130`); sections 3 to 3.2.
- 2026-12-17: End gravity of 50 percent as one system (`[gravity]`, 1.1); `endSafeBlocks` and `endFactor` removed (`misc-gameplay #14`).
- 2026-12-16: Creative Calendar (carved 2026-11-01) and Creative Elements (split 2026-12-06) merged.
