<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Cold Sweat integration plan (2026-12-04)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record for adding Cold Sweat and replacing its
temperature rules with the pack's own. Row status and row text stay in `todo.csv`.

Rows: `python3 tools/todo.py find --plan plan_cold_sweat.md --open`. Open decisions:
[plan_cold_sweat_decisions.md](plan_cold_sweat_decisions.md). What the mod contains, its overlaps with the pack and the
steps to add the jar: [cold_sweat.md](cold_sweat.md).

## 1. Order

Nothing is built. Phases build in this order; rows inside a phase can go in any order unless noted.

| Phase | Work | Rows | Waits on |
|---|---|---|---|
| 1 | Add the jar: configs, item merges, tags, loot, potions, names (cold_sweat.md section 4) | `largecontent/mod-additions #77` | CS-25 to CS-28 |
| 2 | The scale and the world temperature, checked on the height graph before the rest is tuned | `temperature #1`, then `#2`, `#3`, `#4`; `#5` (graph) with them | CS-2 to CS-10 |
| 3 | What the player feels and sees | `temperature #6`, `#7` | phase 2; CS-12 to CS-15 |
| 4 | Clothing, food, Hearth fuel | `temperature #8`, `#18`, `#19` | phase 2; CS-16, CS-23 |
| 5 | Water, fluids, wetness, heat sources | `temperature #10` to `#16`, `blockrunner #32` | phase 2; CS-11, CS-18 to CS-22, CS-29 |
| 6 | Mobs | `temperature #9` | phases 2 and 4; CS-17 |
| 7 | Water freezing and icebergs | `temperature #17` | CS-1, CS-24 |

## 2. Rules

From the owner's notes (chat 2026-12-04), except lines marked *reading*, which are the agent's interpretation and can be
corrected at any time. A question that changes the result has an id (CS-n) in the decisions doc.

### 2.1 Scale and levels

- One 0 to 100 scale; all behavior follows it. Celsius, Fahrenheit, Kelvin and a plus/minus scale around the center
  (for example -10 to +10) only change how it is shown.
- Seven levels: freezing, cold, chilly, comfortable, warm, hot, burning. Where each starts: CS-3.
- *Reading:* "temperate" as a temperature in the notes means comfortable.

### 2.2 World temperature

Factors apply in this order; each one is an offset measured in levels (how they combine: CS-5).

| # | Factor | Rule |
|---|---|---|
| 1 | Dimension | The Nether is always hot, its flesh biome warm. The End is always cold |
| 2 | Biome and season, weather, time of day, height | Overworld at or above y48, or 16 blocks below the surface and up (config, CS-6): 2.3 and 2.4 |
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

Seasons not listed and biomes without a season type: CS-8. The season types are the pack's own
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
| Dripstone caves, deep caves | chilly |
| Ice caves | cold |
| Desert caves | hot |
| Mantle caves | burning |
| Andesite, diorite, granite, tuff caves | by depth |
| Thermal, fungal, infested, crystal, frostfire caves, deep dark | CS-10 |

Otherwise by depth, changing evenly between the heights:

| Surface biome | y48 down | Then |
|---|---|---|
| Hot-ish | to y-16: from the warmer surface temperature to the edge of comfortable (CS-9) | the shared part below |
| Temperate | to y32: from comfortable to the middle of chilly; to y-16: back to the edge of comfortable | the shared part below |
| Cold-ish | to y-16: from the colder surface temperature to the edge of comfortable | the shared part below |

Shared part: y-16 to y-32 comfortable to the edge of warm; y-32 to y-48 to the edge of hot; y-48 to y-64 to the edge of
burning.

Surface height is Cold Sweat's averaged one, but taken per chunk and counting only naturally generated blocks (CS-7).
The graph (`temperature #5`): height up the side, temperature across, several biomes, one per config option.

### 2.6 Effects on the player

Each hot and cold level is its own effect with a flame or snowflake icon and a tooltip listing everything it does. A more
extreme level also has all the effects of the milder ones on its side.

| Level | Adds |
|---|---|
| Freezing | constant frost damage, frozen hearts, ice overlay |
| Cold | Mining Fatigue, Slowness, shivering |
| Chilly | hungry faster, lower knockback |
| Comfortable | nothing |
| Warm | hungry faster, lower knockback |
| Hot | Mining Fatigue, Slowness, sweating (white drips like water) |
| Burning | constant fire damage that does not stack with fire or lava damage; burning hearts or a blur overlay (CS-13) |

A HUD icon shows the current temperature, and players can see their own acclimation (CS-14, CS-15).

### 2.7 Clothing

Each piece moves the temperature toward a point; the values are for a full set. Insulation sewn on adds or subtracts on
top. Clothing and armor also work in cosmetic slots, with a tooltip saying so.

| Set | In heat | In cold |
|---|---|---|
| Metal | about 1 level cooler, except in fire or lava | about 1.5 levels colder, not past the edge of freezing |
| Netherite | about 2 levels cooler, not past comfortable | about 2 levels warmer, not past comfortable |
| Leather, cloth, fabric | | 1 level warmer |
| Dragon | immune | immune |
| Echo | CS-16 | CS-16 |

### 2.8 Mobs

Cold, temperate, warm or no temperature, each with its own range and reduced penalties (CS-17).

### 2.9 Waterskins and drying

- A waterskin takes the temperature of the water it is filled from. A neutral skin is chilly water.
- Water cauldrons keep their temperature, to and from a waterskin; mixing averages it.
- Cooling in the Nether goes only down to hot (CS-11).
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
- Chocolate, honey and milk are warm, and leave the player sticky instead of wet (CS-22).

### 2.11 Heat sources

- Values come from heat and cold sources reaching the player through air and passable blocks, like the pack's radiant
  melting ([melting.md](melting.md)). Worked out only when needed, and only between the player and the sources (CS-18).
- Skipped when it cannot change the result: heat in the Nether, cold in cold biomes, anything in the End, or a target
  already at that temperature.
- Sources include pipes and tanks of hot fluid, Nether portals, lit furnaces, smokers and campfires, running machines,
  power blocks and accumulators, burning mobs, fueled furnace minecarts.
- Every block has one heat value. It replaces Brewin' and Chewin's own keg heat, affects keg speed, and is shown in
  WTHIT (CS-20).
- Soul flames are warm, override other temperatures around them and cool hot places; other Cold Sweat soul mechanics stay,
  with an endothermic tooltip (CS-21).

### 2.12 Freezing water

Held until CS-1 is answered, because the notes also say not to include new ice and freezing rules.

- Water below surface ice, or without sky access (rivers included, oceans not), freezes in a frozen enough biome.
- Remove artificial freezeproof blocks in icebergs; use slow freezing water instead (CS-24).

### 2.13 Hearth and food

- No potions in the Hearth. Clay is not cold fuel. More warm and cold fuels, all values audited, and a tooltip with the
  fuel amount.
- Warm foods raise the temperature and cold foods lower it, each up or down to its own cap. Spicy foods cancel warm
  penalties (CS-23).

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

## 5. Running changes

- 2026-12-04: plan, decisions doc and rows written from the owner's notes. Nothing built.
