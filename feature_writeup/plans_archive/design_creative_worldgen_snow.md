<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Design: Creative Worldgen snow drifts (2026-12-02)

> **Closed 2026-12-04:** this design doc is merged into [plan_cold_sweat.md](../plan_cold_sweat.md) (section 6). Kept for history.

**Type:** design doc ([layout.md](../todo/layout.md) type d). Decisions before code; rows hold status.

Deep patches of snow layers in snowy biomes. Pile depth, sink, frost and warm boots rules: [plan_1.3.1.md](../plan_1.3.1.md) section 10. Execution: [plan_creative_worldgen_snow.md](plan_creative_worldgen_snow.md). Not built.

## 1. Shapes by biome

| Biome group | Biomes | Shape | How common |
|---|---|---|---|
| Open snow | `minecraft:snowy_plains`, `terralith:snowy_shield`, `terralith:snowy_badlands` | wide snowfields | common |
| Snowy forests | `minecraft:snowy_taiga`, `minecraft:grove`, `terralith:snowy_maple_forest`, `terralith:siberian_grove`, `terralith:alpine_grove` | small patches; shallow buried balls as deep traps | semi-common |
| Mountains | `minecraft:snowy_slopes`, `minecraft:jagged_peaks`, `minecraft:frozen_peaks`, `terralith:frozen_cliffs`, `terralith:alpine_highlands`, `terralith:glacial_chasm` | buried balls as deep traps (common); small mound + pocket (less common) | higher chance, deeper on average |

Shape sketches (`.` = snow layers, `#` = terrain):

```
buried ball (mountain)      shallow buried ball (forest)    small mound + pocket (mountain)
####.......####             ###.............###                  .......
###.........###             ####...........####               .............
###.........###             ######.......######             ##...........##
####.......####             ###################             ####.......####
######...######                                             ######...######
```

## 2. Numbers (accepted for building; to be evaluated in game)

| Shape | Width (blocks) | Pile layers (center; the rim thins to 1) | Rate |
|---|---|---|---|
| Snowfield | 16-32 | 4-16, spots up to 24 | about 1 per 8 chunks |
| Forest small patch | 4-8 | 4-16 | about 1 per 12 chunks |
| Forest shallow ball | 6-9 | 32-48 | about 1 per 20 chunks |
| Mountain buried ball | 6-10 | 40-64 | about 1 per 8 chunks |
| Mountain mound + pocket | 5-8 | 32-56, mound 1-2 blocks above ground | about 1 per 20 chunks |

## 2a. Open snow cross-section

An example 24-wide snowfield cut through its middle, one column of three characters per block, one text row per half block. `.` snow, `:` a thin top of 1 or 2 layers, `C` cryosol, `P` permafrost, `#` ground.

```
+0.5..1.0                 .........      .....................      ......               
+0..0.5       ::::::............................................................::::::   
ground     ------------------------------------------------------------------------
-0..0.5    ###CCCCCCCCCCCCCCCCCCCCC.................................CCCCCCCCCCCCCCCCCC###
-0.5..1.0  ########################.................................#####################
-1.0..1.5  ########################CCCCCCCCCCCCCCC......CCCCCCCCCCCC#####################
-1.5..2.0  #######################################......#################################
-2.0..2.5  #######################################PPPPPP#################################
layers        1  2  4  4  8  8  8  12 12 16 16 16 24 24 16 16 12 12 8  8  4  4  2  1  
depth         0  1  2  2  4  4  4  6  6  8  8  8  12 12 8  8  6  6  4  4  2  2  1  0  
```

- `layers` is the whole pile; `depth` is the value used for slowdown and armor (half the pile, plan_1.3.1.md 10.1).
- The rim lies on the ground; deeper columns replace whole dirt blocks below it, so the surface never rises more than 1 block.
- The 24-layer spot sinks a player without warm boots 1.5 blocks (depth 12: boots, leggings, chestplate).
- Support under each column: cryosol up to 16 layers, permafrost over 16 (threshold: agent default, unconfirmed).

## 3. Ground rules

- A mob can fall up to 3 blocks below the snow surface in 6 or more blocks (48 layers) of snow. Deep and shallow portions are designed around this: every deep trap has a shallow rim.
- Dirt blocks under a patch may be replaced by snow to reach depth, only in columns whose patch blocks see the sky.
- Immersive Weathering cryosol or permafrost goes under patches to support the snow, chosen by snow depth: deeper is permafrost (cryosol up to 16 layers, permafrost over 16; threshold agent default, unconfirmed). Applies to every shape.
- Placement prefers spots where the shape mostly fits (enclosed sides, no open cliff face).
- New chunks only.
- Debug config option, off by default: worldgen places glass in place of every full 8-layer snow cell, so shapes can be seen from outside (dev viewing, for the size and rarity evaluation).

To check at build: Serene Seasons melt on deep drifts, Snow! Real Magic snow gravity and plant-holding cells, and the existing Immersive Weathering permafrost and cryosol melt rules.

## 4. Decision log

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| SD-1 | "deep patches of snow layer blocks generating in certain snowy biomes as part of a creative worldgen plan" | clear | This design | 2026-12-02 | chat 2026-12-02 |
| SD-2 | "open snowy and mountains, mountains has a higher chance and deeper snow on average" | open | Section 1 groups | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-3 | "common wide snowfields in open snowy, semi common deep traps and small patches in snowy forrests. common deep traps and less common 'spherical' patches" | open | Section 1 shapes; the last two read as mountains | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-4 | "use buried ball and small_mound + pocket in mountains. use shallow buried balls as deep traps in forests" | open | Section 1 shapes | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-5 | "a mob can fall up to 3 blocks below snow at 6+ blocks of layers and design deep/shallow portions accordingly" | conflict | 3 blocks at 6+ blocks (changes plan_1.3.1.md SN-4) | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-6 | "allow snow to replace dirts (only under patch blocks with sky access above them) to achieve depth and place permafrost/cryosol under snow patches to support snow" | clear | Section 3 | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-7 | "still push patches to aim for spots they can mostly fit" | clear | Section 3 | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-8 | "build an open snow crosssection in the design, biomes look good" | clear | Section 2a; the section 1 biome groups are confirmed | 2026-12-02 | chat 2026-12-02 |
| SD-9 | "other size and rarity look good but need an eval in game (add a debug config option to swap full layer blocks to glass blocks in worldgen for dev viewing)" | clear | Section 2 numbers are built as written and evaluated in game; debug glass option (section 3) | 2026-12-02 | chat 2026-12-02 |
| SD-10 | "use cryosol or permafrost as a supporting block depending on snow depth, deeper is permafrost" | clear | Section 3 (replaces the agent default of permafrost in open snow and forests, cryosol in mountains) | 2026-12-02 | chat 2026-12-02 |
