<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Cold Sweat: open decisions

**Type:** decisions doc for [plan_cold_sweat.md](plan_cold_sweat.md). Only questions still waiting on the owner.

Answer by id in chat ("CS-1 rec, CS-4 alt") or after `Answer:`; "rec" takes the recommended option. An answered item
becomes a ruling in the plan and leaves this file. The file is deleted when it is empty. Every recommendation is an agent
proposal.

## Answer first: they shape everything else

- **CS-1** (`temperature #17`): your notes end with "dont include new ice and freezing rules", but also ask for water
  that freezes under ice and roofs, and for slow freezing at icebergs. Rec: the last line means Cold Sweat's own
  freezing and ice-drop settings (both off); your freezing ideas stay in the plan. Alt: your freezing ideas are dropped
  too. Answer:
- **CS-2** (all rows): which mod holds the temperature code. Rec: Creative Compat, using Creative Calendar's season
  types; Cold Sweat's jar stays untouched. Alt: Creative Calendar; a new mod of its own. Answer:
- **CS-3** (`temperature #1`): where each level starts on the 0 to 100 scale. Rec: freezing 0 to 10, cold to 25, chilly
  to 40, comfortable to 60, warm to 75, hot to 90, burning to 100; "1 level" is 15 points. Alt: seven equal levels of
  about 14. Answer:
- **CS-4** (`temperature #1`, `#6`): what decides the level effects. Rec: body temperature, which drifts toward the
  world's, as in Cold Sweat; the HUD icon shows the world's. Alt: the world temperature at once, no drift. Answer:
- **CS-5** (`temperature #2`): how factors combine. Rec: offsets add up, so a hot biome at midnight is warm; the Nether,
  the End and cave biomes set the temperature and only fluids and heat sources change it after. Alt: the most extreme
  factor wins. Answer:

## World temperature

- **CS-6** (`temperature #4`): the two ways to decide where underground starts. Rec: 16 blocks below the surface by
  default, y48 as the config option. Alt: y48 by default. Answer:
- **CS-7** (`temperature #4`): knowing the natural surface in a chunk. Rec: save each chunk's average surface height when
  it generates; existing chunks save it on first load, player builds included. Alt: count only naturally occurring block
  types every time, which misreads dirt and stone builds. Answer:
- **CS-8** (`temperature #2`): seasons your notes leave out. Rec: temperate biomes are comfortable in spring and autumn,
  cold biomes comfortable in summer, permanent-season islands follow their season, biomes with no season type are
  comfortable. Alt: you give the values. Answer:
- **CS-9** (`temperature #4`): "warmer surface temp to middle to edge of temperate" for hot biomes, y48 to y-16. Rec: an
  even change from the surface temperature to the warm edge of comfortable. Alt: reach the middle of comfortable
  halfway down, then the warm edge. Answer:
- **CS-10** (`temperature #4`): cave biomes to investigate, judged by name only. Rec: thermal hot, fungal warm, infested
  chilly, crystal chilly, frostfire cold, deep dark chilly. Deep dark was missing from your list. Alt: all by depth.
  Answer:
- **CS-11** (`temperature #10`): waterskins in the Nether cool "only down to hot", but the Nether is already hot. Rec:
  there they only help against burning (near lava, or on fire). Alt: cool down to warm. Answer:

## What players feel and see

- **CS-12** (`temperature #6`): strengths. Rec: Slowness I and Mining Fatigue I, 25% more hunger, 25% less knockback
  dealt (Cold Sweat also lowers knockback dealt, by up to half), and 1 heart every 4 seconds at freezing and burning.
  Alt: Cold Sweat's damage, 1 heart every 2 seconds; lower the knockback you take instead. Answer:
- **CS-13** (`temperature #6`): the burning look ("burning hearts? blur overlay"). Rec: Cold Sweat's heat blur only, since
  it has no burning heart art. Alt: burning hearts too, with art you pick. Answer:
- **CS-14** (`temperature #6`, `#7`): art for the flame and snowflake icons. Rec: you pick a source icon of each and a
  palette per level; the pack's palette tool makes the rest. Alt: the same two icons for every level. Answer:
- **CS-15** (`temperature #7`): the HUD icon and acclimation. Rec: the icon is always on; the Thermometer's tooltip adds
  the exact number and your acclimation. Alt: the icon only with a Thermometer, as Cold Sweat does. Answer:

## Clothing, mobs, food

- **CS-16** (`temperature #8`): echo armor, left blank in your notes. Rec: the same as netherite. Alt: no effect; other
  values. Answer:
- **CS-17** (`temperature #9`): which mobs feel temperature. Rec: animals, villagers and pets get Slowness only, at half
  strength, and never take damage; monsters, bosses and the undead feel nothing. Alt: every mob, damage included. Answer:
- **CS-23** (`temperature #19`): which foods count as warm, cold and spicy. Rec: warm is soups, stews and hot drinks, cold
  is ice cream and iced drinks, spicy is food made with chili or hot sauce; up to 1 level each way, for 1 minute. Alt: you
  give the lists. Answer:

## Fluids, heat and freezing

- **CS-18** (`temperature #14`): working out heat. Rec: on demand around each player, up to 7 blocks, as Cold Sweat does.
  Alt: stored in the air blocks, which costs more memory and updates. Answer:
- **CS-19** (`temperature #13`): how far pipes and tanks of hot fluid give off heat. Rec: 3 blocks for pipes, 5 for
  tanks. Alt: the same 7 as other sources. Answer:
- **CS-20** (`temperature #15`): keg fermenting. Rec: keep the keg's five temperature steps and read them from the new
  scale, so recipes do not change. Alt: recipes get exact 0 to 100 values. Answer:
- **CS-21** (`temperature #16`): how far soul flames override other temperatures. Rec: 4 blocks, moving everything toward
  warm, so they heat cold places and cool hot ones. Alt: they only cool. Answer:
- **CS-22** (`blockrunner #32`): sticky after chocolate, honey or milk. Rec: Slowness I and lower jumps until you touch water, at
  most 30 seconds. Alt: until you touch water; leave it out. Answer:
- **CS-24** (`temperature #17`): I found no freezeproof blocks in icebergs in the pack's own files. Rec: you name the
  block or a place to look, then it becomes work. Alt: drop the item. Answer:

## Adding the mod (from the integration report)

- **CS-25** (`largecontent/mod-additions #77`): goat fur exists in Cold Sweat and Wardrobe. Rec: keep Wardrobe's; goats
  give it on death and when sheared. Alt: keep both. Answer:
- **CS-26** (`largecontent/mod-additions #77`): hoglin hide exists in Cold Sweat and Nether's Delight. Rec: keep
  Nether's Delight's; hoglins do not drop extra; piglins trade it rarely (weight 10, not 40). Alt: keep both. Answer:
- **CS-27** (`largecontent/mod-additions #77`): no sleeping while too hot or cold. Rec: on. Alt: off. Answer:
- **CS-28** (`largecontent/mod-additions #77`): name clashes with other mods. Rec: "Hearth Smokestack"; Boiler keeps its
  name. Alt: rename neither. Answer:
- **CS-29** (`temperature #14`): Power Grid device heat. Rec: each device gets a heat value like other machines. Alt:
  also restore the link that Power Grid's port removed, where heat follows the device's load. Answer:
