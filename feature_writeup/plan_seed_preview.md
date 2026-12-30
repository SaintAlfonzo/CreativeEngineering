<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Seed preview tool: build plan (2026-12-30)

**Type:** plan ([layout.md](todo/layout.md) type b). A tool that shows biomes and heights of any seed as the pack would generate them, without generating
chunks. It finds the up to 16 seeds for the trial dimensions of [plan_server_world.md](plan_server_world.md).
Row: `performance-and-server #68`. Open decisions: [plan_seed_preview_decisions.md](plan_seed_preview_decisions.md).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| SPV-1 | "build a plan to build the tool*", "and give me a visualization" | This plan; the pictures below | 2026-12-30 | chat 2026-12-30 |
| SPV-2 | "generate biome colors based on their tint, or snow/sand if frozen/arid" | Section 2 | 2026-12-30 | chat 2026-12-30 |
| SPV-3 | "as well as stone for stone biomes" | Section 2 | 2026-12-30 | chat 2026-12-30 |
| SPV-4 | "need a 8-10k radius" | Pictures show 10,000 blocks to each side with a square at 8,000; the border is 10,000 (SWR-11) | 2026-12-30 | chat 2026-12-30 |
| SPV-5 | "a second visualization that seperates green/sand/snow/water only" | Every map in two views; section 2.1 | 2026-12-30 | chat 2026-12-30 |
| SPV-6 | "a seed that is centered on a 'continent' would be a great find, a way to find these specifically is desired if simple" | Seeds and places are ranked by the continent score, section 4.1 (answers SPV-D1) | 2026-12-30 | chat 2026-12-30 |
| SPV-7 | "world spawns can be moved", "investigate generating a huge preview of a single seed, and finding a place for a good world spawn" | Section 4.2 | 2026-12-30 | chat 2026-12-30 |
| SPV-8 | "could world coordinates also be shifted for a world seed if needed?" | Section 4.3: planned as a config list | 2026-12-30 | chat 2026-12-30 |
| SPV-9 | "villages, strongholds, major dungeons and structures should be marked in a future version" | Not in the first version (answers SPV-D2); section 6 | 2026-12-30 | chat 2026-12-30 |
| SPV-10 | "build me the new visualisations without making any tool changes yet" | Pictures and this plan only | 2026-12-30 | chat 2026-12-30 |
| SPV-11 | "what additional worldgen features can be drawn on the map, like mountain ridges, rivers/lakes/ponds, in a 'feature' mode" | Section 2.2: trial picture and list; the marks: SPV-13 | 2026-12-30 | chat 2026-12-30 |
| SPV-12 | "draw a line fir rivers thin similar to the mountain ridge, increase the image resolution (not generation)", "thin is good" | Rivers and ridges are thin, solid, smoothed lines; the picture has 4 pixels per measured point; section 2.2 | 2026-12-30 | chat 2026-12-30 |
| SPV-13 | "add plateaus, valleys, dunes to the features" | Everything of the trial plus these three (answers SPV-D3); dunes are marked once the pack has some (CNT-23) | 2026-12-30 | chat 2026-12-30 |
| SPV-14 | "dont use jpg" | Pictures are PNG | 2026-12-30 | chat 2026-12-30 |

## 1. What it will look like

| Picture | What is real in it |
|---|---|
| [real_overview.png](seed_preview/real_overview.png) | Everything: 20,000 columns the pack's own `/dumpclimate` measured in one world. One column per 280 blocks, so edges are rough |
| [comparison_sheet.png](seed_preview/comparison_sheet.png) | The biomes: the same world cut into 16 tiles of 10,000 blocks. In the tool each tile is its own seed |
| [one_seed_simulated.png](seed_preview/one_seed_simulated.png) | Biome table, colors and layout. The terrain shapes and heights are invented |
| [four_colors_world.png](seed_preview/four_colors_world.png) | Everything: the measured world in four colors, with the 6 best places for spawn |
| [spawn_places_sheet.png](seed_preview/spawn_places_sheet.png) | Everything: those 6 places at 10,000 blocks to each side, both views |
| [continent_simulated.png](seed_preview/continent_simulated.png) | Biome table and colors. The continent and the terrain are invented; it shows what a good find would look like |

![Four colors, one real world](seed_preview/four_colors_world.png)

## 2. Colors

One color per biome, made by rule from the pack's data; the first match counts. The result is a table the owner can correct,
[biome_colors.csv](seed_preview/biome_colors.csv) (170 biomes).

| Biome | Color |
|---|---|
| Ocean, river | the biome's water tint; darker for deep ocean; mixed with ice where frozen |
| Frozen (`snows` in `/dumpbiomes`) | snow, a little darker with trees |
| Arid with sandy ground (deserts, beaches, badlands) | average color of sand or red sand |
| Rocky (peaks, cliffs, spires, or stone as top block in the terrain rules) | average color of stone, or of basalt, granite, calcite or gravel where the biome is made of it |
| Forest, taiga, jungle, swamp | leaf tint on oak leaves |
| Everything else | grass tint on the grass block |

- Savannas and dry shrublands count as arid in the pack's data but have grass on top. They keep their own yellowish grass tint.
- The average colors come from vanilla's block textures; nothing is drawn or changed.
- Neighboring greens look alike on purpose. Names are on the large areas, and the page shows the name under the mouse.

### 2.1 Four-color view

Green, sand, snow and water, nothing else. The groups are those of the table above: ocean and river are water (frozen ones too), frozen land is snow, arid land
with sandy ground is sand, and all other land is green, rock included. It shows coasts and climate at a glance, and the continent score reads the same groups.

### 2.2 Feature mode (SPV-11)

A third view: land colored by height, with the features drawn on top. Trial: [feature_mode_trial.png](seed_preview/feature_mode_trial.png), seed 9 of
[seeds_16.png](seed_preview/seeds_16.png), 10,000 x 10,000 blocks, one point per 10 blocks.

![Feature mode, trial](seed_preview/feature_mode_trial.png)

| Feature | Where it comes from | State |
|---|---|---|
| Mountain ridges, summits with height, height lines, cliffs | rough height; ridges from 400 blocks length | in the trial |
| Rivers | river biome, and ground under the water line where the ridge noise is near zero; the line is where that noise is zero, the water is wider | in the trial |
| Underground rivers | Tectonic's own rule: a river line under ground above 76 | in the trial; the zone, not the exact tunnel |
| Lakes and ponds | enclosed ground under the water line | in the trial; only those that come from the terrain |
| Craters and calderas | the biomes; Terralith digs them by the same noises | in the trial |
| Plateaus | rough height: above 95, nearly level, from 0.15 square kilometers | in the trial, outlined |
| Valleys without a river | rough height: the middle line of long low strips, from 400 blocks | in the trial |
| Dunes | the two dune biomes of CNT-23 | wanted; the pack has no dunes yet |
| Arches, floating islands, lava rivers near bedrock | noises and biomes in the pack's files | possible the same way, not wanted for now |
| Cave biomes, large caves | needs the full terrain at many depths | possible, slow; for a chosen seed only |
| Small lakes, waterfalls, springs, ravines | rolled per chunk while it generates | not from noises; needs the game to generate the chunks |
| Structures | section 6 | later version (SPV-9) |

The heights are the rough ones; sharp peaks get higher in the game.

## 3. How it works

Two parts, so pictures can be redrawn without the game.

| Part | Where | Job |
|---|---|---|
| Measuring | Creative Devtools, `seedmap/`, command `/cdevseed` | Runs in the loaded game, on a server console or in singleplayer. Writes biome and height of each point and each biome's color data to `perf/seeds/<run>/` |
| Drawing | `tools/seed_preview.py` | Picture per seed, comparison sheet, seed table (CSV), and one local web page with names under the mouse and biomes to highlight |

| Command | Does |
|---|---|
| `/cdevseed scan <count> [radius] [step]` | Random seeds, rough: 14,500 blocks, one point per 128 blocks (51,300 points); see 4.2 for the size |
| `/cdevseed map <seed> [x z] [radius] [step]` | One seed, fine, around any place: 10,000 blocks, one point per 32 blocks (390,600 points) |
| `/cdevseed list <file>` | The seeds of a list, fine; for the finalists |
| `/cdevseed status`, `stop` | Progress, end |

For each seed:

1. `RandomState.create(settings, noises, seed)` with the overworld's live settings: Terralith, Tectonic and the pack's biome tuning are in them.
2. The biome source is the live one, except that Blueprint's wrapper keeps the world's seed inside and is built again with the new one.
3. Height: from the top down in steps of 8 to where the game's rough surface estimate turns solid.
4. Biome at that height, as `/dumpclimate` does it.

The points run on background threads, one fewer than the processor has; the game's own thread is never blocked. Creative Worldgen's structure census already
samples this way.

## 4. Finding the seeds

`scan` measures many seeds roughly; `seed_preview.py pick` finds the best place in each, sorts the seeds by it and leaves out near-copies, so the 16
differ from each other. The finalists are measured finely and drawn. Numbers per place: continent score, share of each of the four groups, number of biomes,
largest single biome, highest point. When fewer than 16 are good enough, the sheet shows how many missed and why.

### 4.1 The continent score

Score = share of land in the inner half of the square, minus share of land in its outer ring (from 70 % of the radius to the edge). Spawn itself has
to be land. A continent with sea around it scores high; land everywhere, or islands everywhere, scores near zero. It needs only "land or water" for each point,
so it costs nothing beyond the scan.

Searching for one connected piece of land does not work here: in the measured world almost all land hangs together (the largest piece is 850 of
1,600 square kilometers), also when narrow land bridges are ignored.

The measured world at a radius of 8,000:

| Place (x, z) | Land inside | Land in the ring | Score | 0, 0 inside the border |
|---|---|---|---|---|
| -4,500, 10,800 | 83 % | 42 % | 41 | no |
| -5,100, -4,200 | 74 % | 45 % | 29 | yes |
| 8,200, -12,000 | 78 % | 53 % | 25 | no |
| 6,550, 4,850 | 74 % | 52 % | 22 | yes |
| 2,150, -3,850 | 68 % | 49 % | 19 | yes |
| -11,550, -2,700 | 64 % | 51 % | 13 | no |
| 0, 0 for comparison | 49 % | 65 % | -16 | yes |

### 4.2 One huge map, and moving spawn

The score is worked out for every point of a map, so each map gives its best places, not only the one at 0, 0. A map of 100,000 x 100,000 blocks with one
point per 128 blocks is 610,000 points, about the work of 12 scanned seeds.

Moving spawn needs no code: `/setworldspawn`, `/worldborder center`, and the same center for Chunky and Distant Horizons (`generationCenterChunkX`, `Z`).
Found in Minecraft's code (`Level`, `MinecraftServer`): the border moves in every dimension. In the Nether its center is divided by 8, which fits the portals. In
the End the center stays the same, and the main island with the dragon is always at 0, 0.

**So 0, 0 has to stay inside the border**, or the End needs a border of its own (a small hook, not planned). With a border of 8,000, spawn may be up to about
6,500 blocks from 0, 0 on each axis, and only the inner 29,000 x 29,000 blocks of a seed matter. Many seeds at that size search as much land as one huge map,
and every find is usable. That is why `scan` measures 14,500 blocks to each side.

Strongholds do not limit the choice: the pack's come from YUNG's Better Strongholds, in every second ring around 0, 0 (1,280 to 2,816 blocks, 4,352 to 5,888,
and so on) without an outer limit.

### 4.3 Shifting the coordinates

Planned as a list of seeds and offsets in the config (CNT-4; an earlier version of this section advised against shifting). It removes the limit of 4.2: the
best place may lie anywhere and becomes 0, 0. How, what it costs and what was tried: [plan_continents.md](plan_continents.md) section 4. The scan then
searches a wide map per seed. Land and sea alone need no game (0.15 seconds for 80,000 x 80,000 blocks), so continents are searched first, and
`/cdevseed` measures biomes and heights only for the best places.

## 5. Checks

| Check | Passes when |
|---|---|
| The world's own seed against its real terrain, 1,000 random points in generated chunks | biome equal at 98 % or more; the rest within 8 blocks of a biome border |
| Height at the same points | median difference 8 blocks or less |
| Another seed: tool's result against a new world with that seed | the same limits; shows that nothing of the first world's seed is left |
| The same seed twice, and with 1 and with all threads | equal |
| Time | written down before the scan size is chosen |
| Drawing | test with a small stored measurement, in `check_all` |

Known limits: caves, trees, rivers narrower than the step, and exact cliffs are not shown.

## 6. Later version: structures

Marks for villages, strongholds, large dungeons and other major structures, each kind switchable on the page (SPV-9). The game's own prediction, as
`/cwglocate` uses it, belongs to the running world's seed; for other seeds a new one is built per seed. Only for the finalists, since it costs more than the
map. Which structures count as major is asked then. Row: `performance-and-server #75`.

## Order

| Step | What | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | Measuring part and a first run: speed, checks 1 to 4 | agent | no | not run | the owner's go; free test machine |
| 2 | Drawing part; the owner looks at real pictures of 3 seeds | agent, owner | no | not run | step 1 |
| 3 | `pick`, comparison sheet, web page | agent | no | not run | step 2 |
| 4 | Scan, as many seeds as one night allows; the owner chooses up to 16 | agent, owner | no | not run | step 3 |
| 5 | The list goes to the trial dimensions (`performance-and-server #69`) | agent | no | not run | step 4 |

Step 1 comes first on purpose: `/dumpclimate` took 4.5 minutes for 20,000 columns, but on one thread, with the slow exact height, five heights per column
and all dimensions. How much faster the rough height is, only a run can tell. If a fine map takes over a minute, its step goes to 32 blocks.

## Running changes

- 2026-12-30: plan and pictures made from the dump of 2026-12-01 (seed 7379340783510277000).
- 2026-12-30: SPV-4 to SPV-10 recorded: larger radius, four-color view, continent score, moving spawn, coordinate shift. Three pictures added.
- 2026-12-30: 4.3 rewritten: the shift is planned. Continent sheets and their plan: [plan_continents.md](plan_continents.md).
- 2026-12-30: SPV-11: feature mode (2.2). Biomes and rough heights can be worked out without the game at 98.6 % ([plan_continents.md](plan_continents.md) 2.6).
- 2026-12-30: SPV-12: thin lines at a higher picture resolution; the trial is redrawn.
- 2026-12-30: SPV-13, SPV-14: plateaus and valleys added to the trial, dunes wait for the pack to have some.
