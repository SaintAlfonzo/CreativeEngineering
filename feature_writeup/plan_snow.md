<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Snow plan (2026-12-04)

**Type:** plan ([layout.md](todo/layout.md) type b). The one running record for snow: how deep snow behaves, the Snow!
Real Magic integration, and snow drifts in worldgen. Row status and row text stay in `todo.csv`.

Rows: `python3 tools/todo.py find --plan plan_snow.md --open`. Open decisions:
[plan_snow_decisions.md](plan_snow_decisions.md).

**Merged on 2026-12-04:** the snow drift plan and its design doc, the Snow! Real Magic rows of
[plan_combined_other_jars.md](old_plans_need_execute/plan_combined_other_jars.md), and the snow rules of
[plan_1.3.1.md](plan_1.3.1.md) (its section 10). Ruling and question ids are unchanged.

**Release:** steps 2 to 4 were part of 1.3.1 and still are. They build in the same jar steps as that plan.

## 1. Order

| Step | Work | Rows | Target | Waits on |
|---|---|---|---|---|
| 1 | Two failed tests (section 3.1) | `mod-integration #15`, `#23` | Creative Compat | nothing |
| 2 | Snow on ice (1.3.1 step 1) | `mod-integration #61` | Creative Common, KubeJS tags | SNOW-D3 |
| 3 | Deep snow (1.3.1 step 3), in this order | `blockrunner #26`, then `mod-integration #59`, `blockrunner #27`, `#28`, `#29`, `mod-integration #63`; any time: `blockrunner #24`, `mod-integration #60` | Creative Compat | SN-H1 to H6 before `blockrunner #26`; then SN-H7 to H13, H15, H17; SNOW-D2 for `mod-integration #60` |
| 4 | No jar needed | `blockrunner #30`, `#31`, `mod-integration #64` | KubeJS | SN-H7, H16 for `#30`; SN-H14 for `#64` |
| 5 | In-game checks still open on built rows | `mod-integration #13` to `#26` | game | owner asks for a run |
| - | Snow drifts, pinned (section 4) | `biomes #18`, `#19`, `#20` | Creative Worldgen | owner unpins; `blockrunner #26`; WD-H1 to H6 |

Code findings for `mod-integration #59` to `#61` and `blockrunner #24`:
[plan131_snow_blockrunner.md](briefs/plan131_snow_blockrunner.md). Its fixes for E1 (8 layers become a snow block) and E34
(one layer slows) are replaced by SN-1 and SN-3.

## 2. Snow rules

Ruled on 2026-12-02. They replace the full-layer rule of `creative-compat-publish #31` (8 layers stood on by anyone).

### 2.1 Terms and depth table

A **pile** is a column of snow layers; 8 layers fill one block. **Stand height** is where a player without leather boots stands: pile layers / 2, rounded down, in 2 px layers above the pile's base. **Depth** is the number used for slowdown and armor: the same halved value, capped at 16. The **sink** below the surface keeps growing to 3 blocks (48 layers).

| Pile layers | Stand height (layers) | Depth | Walk speed | Leather armor against frost |
|---|---|---|---|---|
| 1 | 0 (the ground) | 0 | 1.00x | none (no frost) |
| 2-3 | 1 | 1 | 0.95x | none |
| 4-5 | 2 | 2 | 0.91x | none |
| 6-7 | 3 | 3 | 0.86x | none |
| 8 (1 block) | 4 | 4 | 0.81x | boots |
| 16 (2 blocks) | 8 (1 block) | 8 | 0.63x | boots, leggings |
| 24 (3 blocks) | 12 | 12 | 0.44x | boots, leggings, chestplate |
| 32 (4 blocks) | 16 (2 blocks) | 16 | 0.25x | all four |
| 40 (5 blocks) | 20 (sink 2.5 blocks) | 16 | 0.25x | all four |
| 48 (6 blocks) | 24 (sink 3 blocks) | 16 | 0.25x | all four |
| over 48 | pile height minus 3 blocks | 16 | 0.25x | all four |

Walk speed is `1 - 0.75 x depth / 16` (equal steps, confirmed in SN-20).

### 2.2 Rulings

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| SN-1 | "8 layer snow blocks turn into a 'snow layer block' shown identically to a snow block in wthit/in_game" | open | Keep `minecraft:snow[layers=8]`; it looks and reads (name, WTHIT) like a snow block, drops unchanged | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-2 | "snow layers should have a real depth of about half the layer depth" (with the 1 to 32 layer examples) | clear | Table 2.1; layers between 8 and 32 interpolate the same way | 2026-12-02 | chat 2026-12-02 |
| SN-3 | "1 layer is the same as walking across the ground" | clear | One layer: stand on the ground, no slowdown (answers SNOW-D7) | 2026-12-02 | chat 2026-12-02 |
| SN-4 | Piles over 32 layers; later "a mob can fall up to 3 blocks below snow at 6+ blocks of layers" | conflict | Sink grows to half the pile, at most 3 blocks (48 layers and up); slowdown and armor still cap at 2 blocks deep (before the same day: sink stopped at 2 blocks) | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-5 | Natural piling (replaces SNOW-D1) | open | Storms pile to 32 layers | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-6 | "2 blocks sunk in snow layer blocks and powdered snow have a slowdown of .25"; later "powderred snow fall speed should be vanilla fall speed, and horizontal walk speed .25" | clear | Layer piles reach 0.25x at depth 16; powder snow walks at 0.25x horizontally at any depth and keeps the vanilla powder snow fall speed (the later message) | 2026-12-02 | chat 2026-12-02 |
| SN-7 | "the snow block layer and any layers higher than 8 apply the frost effect" | open | Full vanilla freezing, its own slowdown included (stacks on the depth slowdown) | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-8 | "4 layers deep needs boots, 8 ... leggings, 12 ... chest, 16 ... full leather" | open | Each value is a threshold: depth 4-7 boots; 8-11 boots and leggings; 12-15 adds the chestplate; 16 all four | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-9 | Armor in powder snow | open | "powdered snow is only a full block, so 1 block needs boots/leggings and 2+ blocks needs a full set": 1 block of powder snow needs boots and leggings, 2 or more blocks deep need all four | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-10 | Which armor counts | open | Any item in vanilla `freeze_immune_wearables`, counted per slot; "audit clothing/armor and add freeze immune tags" | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-11 | Mobs | open | Mobs freeze too: same sink, slowdown and frost; light mobs still stand on top; snow-adapted mobs immune | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-12 | "leather boots allow standing on top of all snow layers and powdered snow blocks, falling when crouching ... standing ... at each 0.5 block interval, and quick crouches dropping to the next half block" | clear | As quoted: hold crouch falls at the powder snow rate, a quick crouch drops to the next half block | 2026-12-02 | chat 2026-12-02 |
| SN-13 | "climbing up powdered snow at the falling rate" in layer piles | open | Same in layer piles | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-14 | Ordinary snow block | open | "stays solid, 1 layer visual sink" (2 px camera and model sink) | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-15 | "snow block now crafted from 9 snowballs"; "drop 4-8 snowballs, need 9 to craft" | clear | 9 snowballs craft a snow block (the 2x2 recipe goes); mined without silk touch it drops 4 to 8 snowballs | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-16 | "any warm shoes should allow walking on snow (check for snow shoes ...)" | clear | Any freeze-immune footwear walks on snow layers and powder snow (replaces "leather boots" in SN-12). No snowshoe item turned up in the item dumps; no new item, tag existing boots (`wardrobe:snowy_boots` and the audit's finds) | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-17 | "3 snow blocks as 'xxx' craft to 24 layers" | clear | Replaces the 3 snow blocks -> 6 layers recipe | 2026-12-02 | chat 2026-12-02 |
| SN-18 | "a layer can be crafted to a snowball" | clear | 1 snow layer -> 1 snowball | 2026-12-02 | chat 2026-12-02 |
| SN-19 | "add freezing immunity to all mobs that makes sense" | clear | Every mob that sensibly resists cold gets freeze immunity; the audit lists them | 2026-12-02 | chat 2026-12-02 |
| SN-20 | "the rest of the defaults are good" | clear | Confirmed: equal speed steps, both pieces for one block of powder snow, equal drop chances 4 to 8, WTHIT 1.00x line on one layer | 2026-12-02 | chat 2026-12-02 |

### 2.3 Rows

| Row | Covers | Jar or target |
|---|---|---|
| `mod-integration #59` | SN-1 | Creative Compat |
| `mod-integration #63` | SN-5; needs code, since Snow! Real Magic does not stack on a full 8-layer cell (snow_real_magic.md R5) | Creative Compat, SRM config |
| `blockrunner #24` | SN-3 | Creative Compat |
| `blockrunner #26` | SN-2, SN-4, SN-6 (layers), SN-11 | Creative Compat |
| `blockrunner #27` | SN-6 (powder snow) | Creative Compat |
| `blockrunner #28` | SN-12, SN-13, SN-16 | Creative Compat |
| `blockrunner #29` | SN-7 to SN-9, SN-11 | Creative Compat |
| `blockrunner #30` | SN-10, SN-16, SN-19 audit; items are tagged from the audit, the list is reported at hand-over | KubeJS tags |
| `blockrunner #31` | SN-14 | KubeJS tags |
| `mod-integration #64` | SN-15, SN-17, SN-18, with other recipes that make or unpack a snow block | KubeJS recipes and loot |
| `loot-tables #4` | Note for the loot review: cold equipment table with warm boots (not a build step here; the row stays in its own plan) | Creative Loot |

## 3. Snow! Real Magic

Built 2026-11-25. How it works, rulings R1 to R20 and the test list: [snow_real_magic.md](snow_real_magic.md). Rows:
`mod-integration #13` (umbrella) and `#14` to `#26`.

### 3.1 Failed tests

Run r1204 ([results](testing/scratch_run_2026-12-03b.md)). Neither cause is proven.

| Test | Row | Result |
|---|---|---|
| SQ-SRM-07 | `mod-integration #15` | Snow within 3 blocks of magma in 36 columns. Possible cause: storm piling is not checked for magma (snow_real_magic.md 4b) |
| SQ-SRM-13 | `mod-integration #23` | No snow layers formed in plain rain; blizzards in thunder work |

### 3.2 Older rulings the snow rules touch

| Ruling (2026-11-24) | Now |
|---|---|
| R2: full fall damage into snow | Stands until SN-H4 is answered |
| R5: 8 layers stay a layer; storms stop at 8 | First half stands (SN-1); storms now pile to 32 (SN-5) |
| R13: a blizzard skips a column that has 8 layers | That check has to follow the new cap (`mod-integration #63`) |
| R14: mobs spawn on snow up to 8 layers | Stands until SN-H12 is answered |

Tests SRM-05 (wading speeds) and SRM-11 (storm cap) check the old rules; rewrite them when `blockrunner #26` and
`mod-integration #63` are built.

## 4. Snow drifts (pinned)

Deep patches of snow layers in snowy biomes, part of Creative Worldgen. Held by the owner on 2026-12-02; not built.

### 4.1 Shapes by biome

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

### 4.2 Numbers (accepted for building; to be evaluated in game)

| Shape | Width (blocks) | Pile layers (center; the rim thins to 1) | Rate |
|---|---|---|---|
| Snowfield | 16-32 | 4-16, spots up to 24 | about 1 per 8 chunks |
| Forest small patch | 4-8 | 4-16 | about 1 per 12 chunks |
| Forest shallow ball | 6-9 | 32-48 | about 1 per 20 chunks |
| Mountain buried ball | 6-10 | 40-64 | about 1 per 8 chunks |
| Mountain mound + pocket | 5-8 | 32-56, mound 1-2 blocks above ground | about 1 per 20 chunks |

### 4.3 Open snow cross-section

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

- `layers` is the whole pile; `depth` is the value used for slowdown and armor (half the pile, section 2.1).
- The rim lies on the ground; deeper columns replace whole dirt blocks below it, so the surface never rises more than 1 block.
- The 24-layer spot sinks a player without warm boots 1.5 blocks (depth 12: boots, leggings, chestplate).
- Support under each column: cryosol up to 16 layers, permafrost over 16 (threshold: WD-H6).

### 4.4 Ground rules

- A mob can fall up to 3 blocks below the snow surface in 6 or more blocks (48 layers) of snow. Deep and shallow portions are designed around this: every deep trap has a shallow rim.
- Dirt blocks under a patch may be replaced by snow to reach depth, only in columns whose patch blocks see the sky.
- Immersive Weathering cryosol or permafrost goes under patches to support the snow, chosen by snow depth: deeper is permafrost (cryosol up to 16 layers, permafrost over 16; threshold: WD-H6). Applies to every shape.
- Placement prefers spots where the shape mostly fits (enclosed sides, no open cliff face).
- New chunks only.
- Debug config option, off by default: worldgen places glass in place of every full 8-layer snow cell, so shapes can be seen from outside (dev viewing, for the size and rarity evaluation).

To check at build: Serene Seasons melt on deep drifts, Snow! Real Magic snow gravity and plant-holding cells, and the existing Immersive Weathering permafrost and cryosol melt rules.

### 4.5 Rulings

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| SD-1 | "deep patches of snow layer blocks generating in certain snowy biomes as part of a creative worldgen plan" | clear | Section 4 | 2026-12-02 | chat 2026-12-02 |
| SD-2 | "open snowy and mountains, mountains has a higher chance and deeper snow on average" | open | Section 4.1 groups | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-3 | "common wide snowfields in open snowy, semi common deep traps and small patches in snowy forrests. common deep traps and less common 'spherical' patches" | open | Section 4.1 shapes; the last two read as mountains | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-4 | "use buried ball and small_mound + pocket in mountains. use shallow buried balls as deep traps in forests" | open | Section 4.1 shapes | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-5 | "a mob can fall up to 3 blocks below snow at 6+ blocks of layers and design deep/shallow portions accordingly" | conflict | 3 blocks at 6+ blocks (changes SN-4) | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-6 | "allow snow to replace dirts (only under patch blocks with sky access above them) to achieve depth and place permafrost/cryosol under snow patches to support snow" | clear | Section 4.4 | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-7 | "still push patches to aim for spots they can mostly fit" | clear | Section 4.4 | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-8 | "build an open snow crosssection in the design, biomes look good" | clear | Section 4.3; the section 4.1 biome groups are confirmed | 2026-12-02 | chat 2026-12-02 |
| SD-9 | "other size and rarity look good but need an eval in game (add a debug config option to swap full layer blocks to glass blocks in worldgen for dev viewing)" | clear | Section 4.2 numbers are built as written and evaluated in game; debug glass option (section 4.4) | 2026-12-02 | chat 2026-12-02 |
| SD-10 | "use cryosol or permafrost as a supporting block depending on snow depth, deeper is permafrost" | clear | Section 4.4 (replaces the agent default of permafrost in open snow and forests, cryosol in mountains) | 2026-12-02 | chat 2026-12-02 |

## 5. Related rows in other plans

Not moved, because they cover more than snow or are not about snow.

| Row | Snow part |
|---|---|
| `blockrunner #21` | Less fall damage in passable layers, snow included; SN-H4 decides the snow half |
| `tooling/scratch-1115-follow-ups #23` | Jumping, falling and boots in layers; SQ-PS15B-24 fails (a cow still climbs out of a snow trench) |
| `tooling/scratch-1115-follow-ups #20` | Melting, snow included |
| `loot-tables #4` | Warm boots in a cold equipment loot table |
| `largecontent/mod-additions #77` | Cold Sweat, SN-H17 |
| `blockrunner #22`, `#23`, `#25`, `creative-compat-publish #35` | None: honey, crops, cobwebs and the Fleet-Footed view. They share the snow brief and stay in 1.3.1 with SNOW-D4 to D6 |

## 6. Running changes

- 2026-12-04: plan written from the merged docs (owner request); rows retargeted here. Nothing built.
