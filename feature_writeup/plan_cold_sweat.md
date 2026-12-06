<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Cold Sweat integration plan (2026-12-04)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record for adding Cold Sweat and replacing its
temperature rules with the pack's own. Row status and row text stay in `todo.csv`.

Rows: `python3 tools/todo.py find --plan plan_cold_sweat.md --open`. No open decisions (the decisions doc was
deleted 2026-12-05 when its last items were answered). What the mod contains, its overlaps with the pack and the
steps to add the jar: [cold_sweat.md](cold_sweat.md).

## 1. Order

Nothing is built. Phases build in this order; rows inside a phase can go in any order unless noted.

| Phase | Work | Rows | Waits on |
|---|---|---|---|
| 0 | New mod Creative Elements; the parts listed in section 5 move into it first | `creative-split #1` | nothing |
| 1 | Add the jar: configs, item merges, tags, loot, potions, names (cold_sweat.md section 4) | `largecontent/mod-additions #77` | nothing |
| 2 | The scale and the world temperature, checked on the height graph before the rest is tuned | `temperature #1`, then `#2`, `#3`, `#4`; `#5` (graph) with them | phase 0 |
| 3 | What the player feels and sees | `temperature #6`, `#7`; art `#26` | phase 2; art confirmed (2.6), textures still to build |
| 4 | Clothing, food, Hearth fuel | `temperature #8`, `#18`, `#19` | phase 2 |
| 5 | Water, fluids, wetness, heat sources | `temperature #10` to `#16`, `blockrunner #32` | phase 2 |
| 6 | Mobs | `temperature #9`, `#20` to `#25` | phases 2 and 4 |
| 7 | Water freezing and frozen oceans | `temperature #17` | phase 2 |

## 2. Rules

From the owner's notes (chat 2026-12-04), except lines marked *reading*, which are the agent's interpretation and can be
corrected at any time. A question that changes the result has an id (CS-n) in the decisions doc.

### 2.1 Scale and levels

- One 0 to 100 scale; all behavior follows it. Celsius, Fahrenheit, Kelvin and a plus/minus scale around the center
  (for example -10 to +10) only change how it is shown.
- Seven levels: freezing 0 to 10, cold to 25, chilly to 40, comfortable to 60, warm to 75, hot to 90, burning to 100.
  "1 level" is 15 points.
- Effects follow body temperature, which drifts toward the surroundings.
- *Reading:* "temperate" as a temperature in the notes means comfortable.

### 2.2 World temperature

Factors apply in this order; each one is an offset measured in levels, and offsets add up (a hot biome at midnight is
warm). The Nether, the End and cave biomes set the temperature; only fluids and heat sources change it after that.

| # | Factor | Rule |
|---|---|---|
| 1 | Dimension | The Nether is always hot, its flesh biome warm. The End is always cold |
| 2 | Biome and season, weather, time of day, height | Overworld from 16 blocks below the surface up (default), or from y48 up (config): 2.3 and 2.4 |
| 3 | Underground | Overworld below that line: 2.5 |
| 4 | Fluid the player is in | 2.10 |
| 5 | Heat and cold sources | 2.11. Smallest effect, applied last |

### 2.3 Biome, season, weather, time

| Biome | Temperature |
|---|---|
| Arid | hot all year |
| Tropical | hot; warm in the dry season |
| Dry | warm; hot in the wet season |
| Temperate, snows only in winter | chilly in winter, warm in summer |
| Cold, snows late autumn to early spring | cold in winter, chilly in the rest of autumn and spring |
| Snows all year | cold; freezing all year in cold mountains, ice spikes and other extreme ice and snow biomes |

Temperate biomes are comfortable in spring and autumn, cold biomes in summer. Permanent-season islands follow their own
season; biomes without a season type are comfortable. The season types are the pack's own
([weather.md](weather.md), [weather_by_biome.md](weather_by_biome.md)).

| Weather (only with sky access) | Effect | Cannot go below |
|---|---|---|
| Rain where it actually falls | about 1 level colder | cold |
| Snow | about 1 level colder | freezing |
| Thunder in temperate and colder biomes | about 2 levels colder | cold |
| Blizzard | about 2 levels colder | freezing |
| Thunder, even without rain, in warm, arid, dry and tropical biomes | about 1 level colder | |

Time of day, the same in every biome: a quarter of the day around noon is comfortable (no change), a quarter around
midnight is chilly (1 level colder), with a smooth curve over the two quarters between. Not in the Nether or the End, not
below y48, not without sky access.

### 2.4 Height

Replaces the current snow line ([weather.md](weather.md) 3.4): where height makes it cold or colder, precipitation is
snow. The build limit is y320.

| Biome | Chilly at | Cold at | Freezing at |
|---|---|---|---|
| Cold | | | y192 |
| Chilly | | y192 | above the build limit |
| Temperate | y192 | build limit | build limit + 64 |
| Arid, dry, tropical, seasonless | build limit | build limit + 128 | build limit + 256 |

*Reading:* the notes put the last row's steps at 128 blocks above each other.

### 2.5 Underground

A cave biome sets the temperature and overrides depth:

| Cave biome | Temperature |
|---|---|
| Lush caves, underground jungle | warm |
| Dripstone caves, deep caves, deep dark | chilly |
| Ice caves, frostfire caves | cold |
| Desert caves, thermal caves | hot |
| Mantle caves | burning |
| Andesite, diorite, granite, tuff, fungal, infested caves | by depth |

Otherwise by depth, changing evenly between the heights:

| Surface biome | y48 down | Then |
|---|---|---|
| Hot-ish | to y-16: from the warmer surface temperature to the warm edge of comfortable | the shared part below |
| Temperate | to y32: from comfortable to the middle of chilly; to y-16: back to the edge of comfortable | the shared part below |
| Cold-ish | to y-16: from the colder surface temperature to the edge of comfortable | the shared part below |

Shared part: y-16 to y-32 comfortable to the edge of warm; y-32 to y-48 to the edge of hot; y-48 to y-64 to the edge of
burning.

Surface height is averaged per chunk and saved when the chunk generates, before structures, trees and other features.
Existing chunks save it on first load.
The graph (`temperature #5`): height up the side, temperature across, several biomes, one per config option.

### 2.6 Effects on the player

Each hot and cold level is its own effect with a flame or snowflake icon and a tooltip listing everything it does. A more
extreme level also has all the effects of the milder ones on its side.

| Level | Adds |
|---|---|
| Freezing | no sprinting, frozen hearts, ice overlay, 1 heart of frost damage every 3 seconds |
| Cold | Mining Fatigue, Slowness, shivering, slower attacks (20%), lower jumps |
| Chilly | hungry faster, slower bow draw (20%), visible breath |
| Comfortable | nothing |
| Warm | hungry faster, costly sprinting and jumping (50% more hunger), minor sweating (white drips like water) |
| Hot | Mining Fatigue, Slowness, sweating, view sway, weaker attacks (15%) |
| Burning | no sprinting, heat blur, burning hearts, 1 heart of fire damage every 3 seconds that does not stack with fire or lava damage |

- HUD (owner, 2026-12-05): the icon is on whenever the temperature is not comfortable and shows body and
  surroundings when they differ. The temperate icon shows only when the two temperatures differ and one of them is
  temperate; when both are temperate nothing is shown. The Thermometer (a curio) gives more
  detail: hovering over the icon in the inventory then shows exact numbers and acclimation. Power Grid's Thermometer
  block is renamed "Wire Thermometer".

Art (`temperature #26`; tools of `texture-tooling #2` built). Picked sheets:
[levels_picked.png](cold_sweat/levels_picked.png) and [level_marks.png](cold_sweat/level_marks.png) (the owner's own-skin
sheet is not kept in the repo). Earlier option sheets: [temp_icon_options.png](cold_sweat/temp_icon_options.png),
[base_cold.png](cold_sweat/base_cold.png), [base_hot.png](cold_sweat/base_hot.png),
[round_outline_cold.png](cold_sweat/round_outline_cold.png), [art_candidates.png](cold_sweat/art_candidates.png),
[thermometer_levels.png](cold_sweat/thermometer_levels.png), [burning_hearts.png](cold_sweat/burning_hearts.png).

- Level icons (owner, 2026-12-05): the vanilla round advancement frame recolored with one block or item palette per
  level, with a 1 px outline around the frame in a darkened copy of the palette. Freezing lapis lazuli, cold blue ice,
  chilly permafrost (snowflake from Cold Sweat's Ice Resistance icon, doubled); warm blaze rod and hot pumpkin (the Buzzier
  Bees Sunny icon, as is), burning red nether bricks (the flame from vanilla's Fire Resistance icon, doubled). Made at
  4x (112 px) from the 28 px frame, each icon with a 1 px outline: freezing the background's 2nd color from the center,
  cold and chilly that color darkened to 70%, warm, hot and burning 82% of the background's average color.
- HUD marks (owner, 2026-12-05): a globe for the environment temperature (the Supplementaries globe without its gold
  stand, 50 px on the 112 px icon) and the player's skin head plus its hat layer for the player's temperature (40 px),
  at the bottom right, pushed 8 px past the icon corner. When the two differ the icon is shown with the mark of each;
  otherwise the blank icon is shown. When the player's skin cannot be loaded the Steve head is used. Chestplate marks
  are dropped. The chosen marks sheet (owner, 2026-12-05: globe, own-skin head, Steve head) shows the owner's skin, so it
  is not kept in the repo; [level_marks.png](cold_sweat/level_marks.png) is the same with Steve. The jar draws the player
  head icon itself from the loaded skin (face plus hat layer, 40 px at this scale) instead of shipping a texture.
- Comfortable (temperate) level icon (owner, 2026-12-05): the sun on a round frame recolored with the cactus palette, the
  icon outline 82% of the background average like the hot levels. The seven-level set with it is the icon set going
  forward. Options considered: [temperate_options.png](cold_sweat/temperate_options.png). Hot has the flame, like
  burning, not the sun (owner, 2026-12-05, [level_tweaks.png](cold_sweat/level_tweaks.png) tweak A); chilly keeps the
  snowflake. Freezing gets the vanilla frozen heart and burning the heart recolored with the lava palette as a badge at the
  top left, 36 px on the 112 px icon, 4 px in from the corner (owner, 2026-12-05; options in
  [extreme_overlays.png](cold_sweat/extreme_overlays.png)). Final preview:
  [final_preview.png](cold_sweat/final_preview.png). **The seven level icons with these marks and badges are
  confirmed (owner, 2026-12-05).** Left: build the textures and the player-head drawing, with `sources.csv` rows.
- Trade-offs (owner note, 2026-12-05): hotter levels give speed and colder levels give resistance, as a trade-off for
  their penalties. Amounts and which levels are open, in [plan_cold_sweat_decisions.md](plan_cold_sweat_decisions.md)
  (CS-33, `temperature #27`).
- Thermometer level textures: drawn by the owner (the 8 Cold Sweat states do not fit 7 levels).
- Hearts: vanilla's frozen heart for every cold use (Cold Sweat's frozen heart art is not used). Burning hearts: vanilla's
  frozen heart recolored with the lava palette.

### 2.7 Clothing

Each piece moves the temperature toward a point; the values are for a full set. Insulation sewn on adds or subtracts on
top. Clothing and armor also work in cosmetic slots, with a tooltip saying so.

| Set | In heat | In cold |
|---|---|---|
| Metal | about 1 level cooler, except in fire or lava | about 1.5 levels colder, not past the edge of freezing |
| Netherite, echo | about 2 levels cooler, not past comfortable | about 2 levels warmer, not past comfortable |
| Leather, cloth, fabric | | 1 level warmer |
| Felsic | immune (*reading* of "warm immune") | as netherite |
| Dragon, full set | immune | immune |

### 2.8 Mobs

"+n" is how many levels a mob is outside its own comfortable range.

- **Animals** (`temperature #9`): feel fewer factors (no time of day, no height) and get a flat 1 level pull toward the
  middle of their range. Small animals (chicken, rabbit, fox, bees): +1 no breeding, +2 slowed, +3 1 heart every 10 s.
  Large animals (cow, pig, sheep, horse): +1 nothing, +2 no breeding and slowed, +3 slowed. Pets follow their size and
  never take damage. Neutral animals (wolves, bears, llamas) follow the animal rules.
- **Water mobs**: feel only the water they are in; +2 and +3 slowed, no breeding; never damaged.
- **Villagers, pillagers, witches** (`temperature #22`): +1 nothing, +2 slowed (villagers stop breeding), +3 1 heart
  every 10 s. In cold biomes they spawn in leather: boots 90%, then chestplate, leggings or both about 38/38/25%, no
  helmets. The armor is drawn only when MCA is installed (vanilla villagers have no armor layer).
- **Skeletons** (`temperature #21`): cold ones get Slowness and worse aim; a 5% chance a minute to turn into a stray
  when cold, and they turn after 30 s freezing. Warm ones are unaffected.
- **Zombies** (`temperature #21`): cold ones get Slowness and Weakness; 5% a minute to turn Frostbitten when cold, and
  they turn after 30 s freezing. Hot ones get Slowness and Weakness; 5% a minute to turn into a husk when hot, and they
  turn after 30 s burning, which puts them out.
- **Frostbitten** (`temperature #20`): Minecraft 26.4's Frostbite, ported and renamed. Ice ball item and projectile,
  freezing hits, walks on powder snow, own spawns in cold biomes and ice caves. Sometimes spawns holding an icicle that
  hits like a stone or copper knife, has 4 durability, and never breaks while a Frostbitten holds it.
- **Creepers** (`temperature #25`): same damage, knockback scaled from 0.25x (freezing) to 3x (burning).
- **Bugs** (`temperature #25`; spiders, silverfish, cave spiders, centipedes, cockroaches, flies, bees): ignore time of
  day, height and depth. Chilly: Slowness I, Weakness I; cold: Slowness III, Weakness II; freezing: barely move or bite;
  burning: Slowness I; otherwise heat does nothing.
- **Slimes** (`temperature #24`): comfortable at comfortable. Jumps 25% lower at chilly, 50% lower at cold, none at
  freezing; 10%, 25%, 50% higher at warm, hot, burning. Hot slimes split into smaller ones (10% a minute hot, 30%
  burning) down to the smallest, with no death animation or particles.
- **Magma cubes** (`temperature #24`): comfortable at hot. 25% higher jumps at burning, 25% lower at warm, 50% lower at
  comfortable, none at cold or colder; any but the smallest take damage when freezing.
- **Nether mobs** (`temperature #23`):

| Level | Fire family (blaze, strider, ghast, wither skeleton, bone serpent, foxhound, laviathan) | Heat family (piglins, hoglins, warped toad, crimson mosquito, straddler, dropbear) |
|---|---|---|
| Burning | fine | 1 heart every 10 s |
| Hot | fine | fine |
| Warm | slowed | fine |
| Comfortable | slowed, weak | slowed |
| Chilly | very slow, weak | slowed, weak |
| Cold | 1 heart every 10 s | very slow, weak |
| Freezing | 1 heart every 5 s | 1 heart every 10 s |

- **Flesh mobs**: burn in fire but not from burning heat; growing Slowness and Weakness at comfortable and colder; frost
  damage when freezing.
- **Immune**: endermen and every End mob, phantoms, golems and other constructs, bosses.

### 2.9 Waterskins and drying

- A waterskin takes the temperature of the water it is filled from. A neutral skin is chilly water.
- Water cauldrons keep their temperature, to and from a waterskin; mixing averages it.
- In the Nether they only help against burning, bringing you back to hot.
- Drying starts once there is no water or rain; after that only temperature sets the speed. Faster in the Nether, never in
  the End. A sponge or burning removes wetness. Any full diving set ignores wetness, even without air.

### 2.10 Water and other fluids

Water keeps a constant temperature, changing only with the season (instantly).

| Where | Water |
|---|---|
| Warm oceans, desert and arid biomes | warm |
| Tropical, dry and other warm biomes | comfortable |
| Temperate biomes | chilly |
| Chilly biomes | cold |
| Cold biomes | freezing |

- Cauldrons and waterlogged blocks have water temperature. A placed bucket takes the biome's current temperature.
- Create washing wets the player at the water's temperature.
- Heat sources near water warm it; sources up to 5 blocks under it, through blocks, count 3 times as much.
- Lava: hot at once, burning after 1 second; it gives off heat.
- Other fluids apply their temperature only to someone in them. All fluids in pipes and tanks give theirs off, including
  fluids without a block (those get a set value). In large tanks the heat follows the fluid level, so one lava bucket does
  not heat a whole tank; in Create tanks, every block full of fluid gives off heat.
- Chocolate, honey and milk are warm, and leave the player sticky instead of wet: Slowness I and lower jumps until
  water touches you or 30 seconds pass (`blockrunner #32`).

### 2.11 Heat sources

- Sources reach 5 blocks by default: fluid pipes and tanks, lava, campfires, running furnaces and machines. Power Grid
  devices give off heat in step with their own heat value.
- Values come from heat and cold sources reaching the player through air and passable blocks, like the pack's radiant
  melting ([melting.md](melting.md)). Worked out only when needed, and only between the player and the sources,
  with walls weakening the heat. Nothing is saved in the air.
- Skipped when it cannot change the result: heat in the Nether, cold in cold biomes, anything in the End, or a target
  already at that temperature.
- Sources include pipes and tanks of hot fluid, Nether portals, lit furnaces, smokers and campfires, running machines,
  power blocks and accumulators, burning mobs, fueled furnace minecarts.
- Every block has one heat value. It replaces Brewin' and Chewin's own keg heat, affects keg speed, and is shown in
  WTHIT. Kegs keep their five temperature steps, read from the new scale, so no recipe changes.
- Soul flames pull everything within 5 blocks toward warm, heating cold places and cooling hot ones; other Cold Sweat
  soul mechanics stay, with an endothermic tooltip.

### 2.12 Freezing water

Cold Sweat's own freezing and ice-drop settings are off. The pack's rules:

- Water below surface ice, or without sky access (rivers included, oceans not), freezes in a frozen enough biome.
- Frozen oceans: vanilla's warmer patches (temperature modifier `frozen`, 0.2) that keep icebergs from freezing into
  one flat sheet are replaced by slow freezing water (*reading* of the owner's note).

### 2.13 Hearth and food

- No potions in the Hearth. Clay is not cold fuel. More warm and cold fuels, all values audited, and a tooltip with the
  fuel amount.
- Warm foods raise the temperature 1 level and cold foods lower it 1 level, for 3 minutes.
- Spicy foods add 2 levels of heat with no cap and cancel every heat penalty except damage. If that reaches burning, its
  damage stacks with the burning damage and ticks 3 times as often.
- No sleeping while body temperature is hot, burning, cold or freezing.

### 2.14 Adding the mod

- Goat fur: Cold Sweat's item stays; Wardrobe's merges into it. Hoglin hide: Nether's Delight's stays; Cold Sweat's
  merges into it.
- Renamed: "Hearth Smokestack", "Heating Boiler".

## 3. What Cold Sweat already provides

Read in the decompiled 2.4.5 source; not run.

| Need | In the mod |
|---|---|
| Replace the world temperature | Every factor is a separate modifier (biome, elevation, shade, cave biome, blocks, seasons). `DefaultTempModifiersEvent` and `Disabled Temperature Modifiers` in `main.toml` swap them for the pack's. No fork looks needed |
| Scale | Body temperature runs -100 to 100, world temperature in Minecraft units. The 0 to 100 scale needs a conversion in pack code. Units shown: Fahrenheit and Celsius only |
| Acclimation | Built in: shifts the player's freezing and burning points over time. Nothing shows it to the player |
| Effects | Shivering, frozen hearts, ice overlay, slower movement and mining, weaker knockback, heat blur, fog and sway exist. They follow body temperature smoothly, not levels |
| Surface height | Averages 49 points around the player. Counts player builds |
| Wetness and drying | Drying speed already follows temperature; burning dries the player; `Drying Items` lists the sponge |
| Waterskin | Fills from water blocks, cauldrons and tanks |
| Block heat | Scans a cube 7 blocks around each player, with walls weakening the heat |
| Fuel and potions | `item.toml` lists all fuels (clay ball 37, clay 333 as cold fuel) and has `Allow Potions in Hearth` |
| Mobs | `Enable Entity Climates`, off by default |

## 4. Related rows and rulings

| Row or doc | Relation |
|---|---|
| [plan_snow.md](plan_snow.md), `blockrunner #29`, `#30` | Deep snow frost and the warm clothing audit. Both need the clothing table (`temperature #8`); SN-H17 asks which comes first |
| [weather.md](weather.md) 3.4 | Snow line at the build limit (owner, 2026-10-11), replaced by 2.4 |
| `alcohol/brewinport #2` | The current keg heat and cold tags, replaced by 2.11 |
| `tooling/scratch-1115-follow-ups #20` | Melting. Not changed by this plan |
| `gear/tuning #11` | Diving gear for every tier; all of it counts for drying |

## 5. Creative Elements (new mod)

Owner, 2026-12-04: temperature and the pack's world physics move out of Creative Compat into a new mod, Creative
Elements (id `creativeelements`), row `creative-split #1`. Move list from a read of the code on 2026-12-04 (counts are
Java classes):

| Part | From Creative Compat | Config and data |
|---|---|---|
| Temperature (new) | none, built here | own `[temperature]` sections |
| BlockRunner and pass-through | `surface/` (56), mixins `BlockRunner*`, `*Pass*`, `*Sink*`, `LayerJump`, `SnowLayer*`, `Srm*`, `Iw*Layer*`, `IwLeafPileReplace`, `LeafPilePath`, `McaLeafPilePath`, `BambooLeafDrop`, `BoatIceFriction`, `FramedDoubleCamoOrder`, `SuppFodderFall`, `IeSawdustFall`, `FallingBlockWaterSplash`, `SnowMob`, `SnowPath`; `mobs/FleetFootedFov` | `[surface]`, `[boat_friction]`, `[fleet_footed]`, `passthrough_tags.js`, `blocktags.js` rows |
| Melting | `melting/` (4), mixins `MeltingBlockState`, `BiomeMelt`, `VanillaLightMelt`, `EndFire`, `IwSnowMeltSrm` | `[melting]`, `melting_tags.js` |
| Item physics and burning | `itemphysic/` (5), mixins `ItemPhysicServer`, `CampfireItemBurn` | `[item_physics]`, `item_physics_tags.js`, `kubejs_startup/creativecompat/item_physics.js`, tags `physics/*` |
| Gravity | `gravity/LowGravity`, mixins `LowGravity*`, `CreateGravity*` | its config section |
| Explosions | `shrapnel/` (4) | `[shrapnel]` |

- Rare Ice leaves melting: worldgen and a basic loot table go to Creative Worldgen, its loot tables to Creative Loot
  (mixins `RareIceNoInsert`, `RareIceLightMelt`).
- Hooks Creative Common offers to these parts (`BurnBursts`, `StuckInBlock.register`, the JEI burning rows) stay where
  they are or move with their reader; checked when the move is built.
- Creative Calendar keeps the seasons; Creative Elements reads them. The snow line code (`SeasonTypes.applySnowRules`)
  is replaced by the height rule (2.4).
- Not listed by the owner, left for the move session to raise: electrified blocks and Shocked (Creative Common
  `effect/Shock*`, being built in another session), Create fan processing (Creative Engineering).
- Config moves need `MovedKeys`-style carry-over so players keep their settings, and ids that change need swap lists.

## 6. Running changes

- 2026-12-04: plan, decisions doc and rows written from the owner's notes. Nothing built.
- 2026-12-05: owner rulings from the question rounds of 2026-12-04 and 2026-12-05 written into section 2; rows
  `temperature #20` to `#26`, `texture-tooling #2`, `creative-split #1` added; art sheets in
  [cold_sweat/](cold_sweat/).
- 2026-12-05: `texture-tooling #2` built (cut and keep-only selection, keep and cut mask modes, scale-down, crop);
  level icons, backgrounds and corner marks made with it in
  [temp_icon_options.png](cold_sweat/temp_icon_options.png); CS-30 to CS-32 restated on that sheet.
- 2026-12-05: art rulings (level icons, outlines, marks) written into 2.6; the decisions doc is empty and deleted.
- 2026-12-05: temperate icon rule, speed and resistance trade-off note written into 2.6; the decisions doc is back with CS-33.
