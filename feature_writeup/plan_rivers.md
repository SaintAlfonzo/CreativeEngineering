<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Rivers and streams that follow the ground (2026-12-31)

**Type:** plan ([layout.md](todo/layout.md) type b). Streams and rivers that run downhill from high ponds and lakes, and sea level rivers that stay on
low, flat ground. It takes over the water rules of [plan_continents.md](plan_continents.md) section 7 (CNT-14 to CNT-41); land, ranges, climate and biomes stay there.
Row: `biomes #35`. Open decisions: [plan_rivers_decisions.md](plan_rivers_decisions.md).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| RIV-1 | "an eval temperate continent of a seed focused on about 1kx1k with mountains, plains, forests, cliffs etc. generate me a topo map of this area and i will tune the visual for further use" | Section 1; the look is tuned in `seed_preview/topo_style.json` | 2026-12-31 | chat 2026-12-31 |
| RIV-2 | "draw the vanilla river placement and current river plus mountain ranges placement using the current overlay settings" | Section 2 | 2026-12-31 | chat 2026-12-31 |
| RIV-3 | "integrate rivers with the different height terrain to prevent all from cutting down to sea level" | Goal of this plan | 2026-12-31 | chat 2026-12-31 |
| RIV-4 | "downward flowing streams starting from high starting ponds and merging/following terrain as they go" | Kind 1: streams | 2026-12-31 | chat 2026-12-31 |
| RIV-5 | "smoother downward flowing larger rivers from high starting lakes that merge into ponds/lakes and have streams split off" | Kind 2: large rivers | 2026-12-31 | chat 2026-12-31 |
| RIV-6 | "sea level rivers should still flow between coasts and sea level lakes, but have much higher cost to cutting through higher terrain, a high priority to follow flat ground, and a higher chance to punch underground rivers through mountains/sharp increases in terrain than cut valleys through medium terrain" | Kind 3: sea level rivers. Changes CNT-23 (open gorge up to y 110, tunnel above) | 2026-12-31 | chat 2026-12-31 |
| RIV-7 | "investigate other mods that add these features, investigate the content and changes they make and rules they apply, integration w/ existing world gen" | Section 4 | 2026-12-31 | chat 2026-12-31 |
| RIV-8 | "Mix" (answer to RIV-D1) | Most rivers cross the plains at ground level and fall to the sea near the coast. A few main rivers per continent stay at sea level from coast to coast, in a wide gentle valley or a tunnel | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-9 | "mountain lakes create flowing rivers, which will connect with the sea level rivers/lakes when possible" | Section 5 | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-10 | "flowing streams are created from mountain ponds or by splitting off above sea level rivers (flowing or still). flowing streams can flow into or out of other flowing streams and into ponds/lakes/flowing_still_rivers/sea level rivers" | Section 5 | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-11 | "streams can have 2+ arms that split off and rejoin later, and some may continue on without rejoining" | Section 5 | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-12 | "'springs' or small water sources in high places that wouldnt support a pond, coming from a rocky mount/crack with magma bubble columns buried under it should be investigated and added later" | Later, a row of its own: `biomes #38` | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-13 | "underground rivers should have a low cost to splitting off and following mountain ranges, or to create a short split off through steep terrain on a coast to connect to an ocean" | Section 5 | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-14 | "use the line look, do light coloring based on the steepness of the terrain . use a 4x4k view" | Section 1; replaces the 1,000 x 1,000 view of RIV-1 (answers RIV-D7) | 2026-12-31 | chat 2026-12-31 |
| RIV-15 | "when flowing, rivers will prefer to run north to south" | Section 5: a lower cost toward the south, for rivers and streams above sea level | 2026-12-31 | chat 2026-12-31 |
| RIV-16 | "drop the color from the topo for now, draw high line granularity so steep portions are much darker with obvious contrast between steepnesses" | Section 1; replaces the coloring of RIV-14 | 2026-12-31 | chat 2026-12-31 |
| RIV-17 | "dont include dark every 20, draw to every 2 blocks with very thin lines and only darken local peaks", "increase resolution if needed" | Section 1. Read as: the tops of hills and ranges are dark, everything else has even thin lines | 2026-12-31 | chat 2026-12-31 |
| RIV-18 | "try every 3 blocks for the render" | A line every 3 blocks instead of 2 | 2026-12-31 | chat 2026-12-31 |

## 1. The evaluation area

Seed 34, x -4,000 to 0, z -5,400 to -1,400, in the temperate band. It holds a curved range up to y 236, the basin at y 80 behind it, plains, forest, swamp, a large and three small lakes,
flat and steep coasts. Found by measuring every 1,000 x 1,000 window of seeds 34 to 36; the best one lies in its middle (x -2,700 to -1,700, z -3,500 to -2,500).

![Evaluation area](seed_preview/topo_34_eval.png)

Look: `lines`, a thin height line every 3 blocks without colors, so land gets darker only where the lines crowd. Dark lines: the last 9 blocks below a local peak (the highest
point within 220 blocks, at least 34 above the lowest land). 4,800 pixels wide; `--size 1300 --px 1560` draws a section in the same scale within seconds. `steep` (light colors by steepness), `height` and `cover` (forest, plains, swamp, rock) stay as options.

`tools/topo_map.py` draws them (`--help`). Every value of the look is in [topo_style.json](seed_preview/topo_style.json); `--set contour=5 shade=0.3` tries one without
editing. Rivers, lakes, ponds and ranges are the overlays of `tools/world_map.py`, unchanged.

The ground is the rough one: the pack's own noises, one value per 4 blocks. Trees, overhangs, caves and the last blocks of sharp peaks are missing.

## 2. Rivers today and in the current design

![Rivers around the evaluation area](seed_preview/topo_34_rivers.png)

- **Left, rivers by noise:** the vanilla rule as the pack generates it today, on the pack's ground with its beds. The land shape is the planned one of seed 34, not
  that of a world made today. Purple: where plain Minecraft's noise would put rivers for the same seed; Tectonic doubles its wave length.
- **Right, current design:** the routes, lakes and ponds of plan_continents.md section 7, as saved in the layers of seed 34. Their beds are not in the ground yet.
- Both stand at sea level everywhere. The basin at y 80 has no river that drains it: the noise cuts it open to y 59, the design tunnels through both ranges.

## 3. What the ground allows

Measured on the saved layers (one point per 20 blocks).

**The lowland is a shelf at about y 82.** Sea level is 63, so a sea level river across ordinary plains is a trench about 20 blocks deep.

| Ground under the planned routes, before the bed is cut | Seed 34 | 35 | 36 |
|---|---:|---:|---:|
| Up to y 78 (cut of 15 or less) | 16 % | 9 % | 8 % |
| 78 to 93 (cut of 15 to 30) | 51 % | 50 % | 49 % |
| 93 to 110 (gorge) | 14 % | 15 % | 14 % |
| Above 110 (tunnel) | 20 % | 26 % | 30 % |

**Water that simply runs downhill** (every cell drains to its lowest neighbor, hollows filled; temperate band, seeds 34 and 35):

| | Catchment (km2) | Water level, median | Above y 70 | Drop in steps steeper than 1 in 4 |
|---|---|---:|---:|---:|
| Streams | 0.05 to 0.5 | 82 | 93, 77 % | 50, 50 % |
| Rivers | 0.5 to 3 | 81, 82 | 82, 86 % | 39, 19 % |
| Large rivers | above 3 | 82 | 89, 97 % | 18, 28 % |

- Rivers fall to the sea close to it: at their mouths the water stands at 75 about 100 blocks upstream, 79 at 250 blocks, 81 at 550.
- So a downhill river is nearly level across the plains and needs falls or a steep last stretch near the coast.
- 14 % of the land lies in closed hollows deeper than 2 blocks, 7 % deeper than 8: natural places for ponds and lakes.

## 4. River mods

Read in source on 2026-12-31; all rules, constants and links: [river_mods.md](briefs/river_mods.md). Nothing was run.

| Mod | License, versions | What it does | For us |
|---|---|---|---|
| **Dynamic Waters** 15.1 | MPL-2.0 (9 files EUPL-1.2, 2 MIT); Forge from 1.20.1 | Fills hollows and sends water downhill on the real terrain, streams merge into rivers 2.5 to 13 blocks wide; lakes in hollows; lowland rivers at the height of the land in flat steps; vanilla water, sealed banks, currents, falls and rapids | Open and works on any terrain. The part that places and seals the water can be ported |
| **Streams Reflowing** 2.17 | All Rights Reserved; from 1.20.1 | Same idea, planned per 768 blocks; lakes, cascades | Idea only |
| **Streams** 0.4.9 (1.12) and 1.0 beta (26.2) | MIT, Scala | Old: own water blocks with a real slope. New: main rivers at sea level, side streams in steps | Idea only |
| **FreeTerraForged** | MIT; 1.21.1 | Solves a whole continent at once, no seams | Same unit as our plan; needs its own terrain |
| **TerraFirmaCraft** | EUPL-1.2 | River network with currents, sea level only | Idea only |
| **Tectonic 3** | MIT; 1.20.1 and up | Tunnel shapes for underground rivers | Shapes only |

- "Geolithic" streams: no mod of that name was found.
- **None of those read does this:** streams that leave a river and end elsewhere (water only merges); rivers from coast to coast through lakes; a tunnel that is
  chosen because it costs less than a valley. These three stay our own work.
- **With the existing generation:** Dynamic Waters replaces the function that holds the mountain rule of Tectonic (`minecraft:overworld/ridges`), which the biome list
  also reads. Our design leaves that noise alone and only keeps the old valleys out (section 7 of plan_continents.md, step 1).
- **Cost there:** new mountain chunks take about 1.5 times as long, by its author. Far terrain of Distant Horizons on Forge is not covered.
- **Why not all of it:** 64,000 lines, much of them for joining 1,024-block tiles it plans one by one. The clustered world is planned as a whole, so it has no such borders, and
  the preview has to follow the same rules as the game.

## 5. The water network (draft of the rules)

| Kind | Starts | Runs | Ends | Splits |
|---|---|---|---|---|
| Sea level river | Coast or sea level lake | Low, flat ground first; wide valley or tunnel, high price for cutting medium ground (RIV-6, RIV-8) | Coast or sea level lake | |
| Underground river | Leaves a sea level river, at a low price | Along a mountain range, or short and straight through a steep coast (RIV-13) | Sea, or another river | |
| Large river | Mountain lake (RIV-9) | Downhill, southward if it can (RIV-15); level across the plains at about y 82 | Sea level river or lake if one can be reached, otherwise the sea, a lake or a pond | Streams leave it |
| Stream | Mountain pond, or a river above sea level (RIV-10) | Downhill, southward if it can | Any other water | Two or more arms; some come back, some go on (RIV-11) |
| Spring | Rock on high ground | | | Later: RIV-12 |

Water never runs uphill: every arm that leaves a river has to end at the same height or lower. Strengths and numbers come from the trial.

## Order

| Step | What | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | Topographic map tool, evaluation area, rivers today and planned | agent | 2026-12-31 | n/a | |
| 2 | River mods: rules, licenses, what can be used | agent | 2026-12-31 | n/a | |
| 3 | First questions; the look of the map | owner | in part | n/a | RIV-D2, RIV-D3 |
| 4 | Trial of the three kinds in the preview, on the evaluation area, then seeds 34 to 36 | agent | no | n/a | step 3 |
| 5 | The generator in Creative Worldgen | agent | no | not run | step 4; `biomes #34` |

## Running changes

- 2026-12-31: plan made. Evaluation area, `tools/topo_map.py`, `noise_rivers.py`, four pictures, measurements of section 3.
- 2026-12-31: river mods read (section 4, [river_mods.md](briefs/river_mods.md)); questions RIV-D1 to RIV-D7.
- 2026-12-31: RIV-8 to RIV-15 recorded; maps redrawn at 4,000 x 4,000, steepness shown by the height lines alone (RIV-16); mod behavior side by side (river_mods.md 2a); draft of the network rules (section 5).
