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

## 1. What it will look like

| Picture | What is real in it |
|---|---|
| [real_overview.png](seed_preview/real_overview.png) | Everything: 20,000 columns the pack's own `/dumpclimate` measured in one world. One column per 280 blocks, so edges are rough |
| [comparison_sheet.png](seed_preview/comparison_sheet.png) | The biomes: the same world cut into 16 tiles of 10,000 blocks. In the tool each tile is its own seed |
| [one_seed_simulated.png](seed_preview/one_seed_simulated.png) | Biome table, colors and layout. The terrain shapes and heights are invented |

![One seed, simulated](seed_preview/one_seed_simulated.png)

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

## 3. How it works

Two parts, so pictures can be redrawn without the game.

| Part | Where | Job |
|---|---|---|
| Measuring | Creative Devtools, `seedmap/`, command `/cdevseed` | Runs in the loaded game, on a server console or in singleplayer. Writes biome and height of each point and each biome's color data to `perf/seeds/<run>/` |
| Drawing | `tools/seed_preview.py` | Picture per seed, comparison sheet, seed table (CSV), and one local web page with names under the mouse and biomes to highlight |

| Command | Does |
|---|---|
| `/cdevseed scan <count> [radius] [step]` | Random seeds, rough: 5,000 blocks, one point per 64 blocks (24,600 points) |
| `/cdevseed map <seed> [radius] [step]` | One seed, fine: one point per 16 blocks (391,900 points) |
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

`scan` measures many seeds roughly; `seed_preview.py pick` sorts them by the wishes of SPV-D1 and leaves out near-copies, so the 16 differ from each
other. The finalists are measured finely and drawn. Numbers per seed: water share inside 5,000 and 2,000 blocks, number of
biomes, share of each group, largest single biome, highest point, land at spawn.

When fewer than 16 seeds meet the wishes, the sheet shows how many missed and by which wish.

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

## Order

| Step | What | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | Measuring part and a first run: speed, checks 1 to 4 | agent | no | not run | the owner's go; free test machine |
| 2 | Drawing part; the owner looks at real pictures of 3 seeds | agent, owner | no | not run | step 1 |
| 3 | `pick`, comparison sheet, web page | agent | no | not run | step 2, SPV-D1 |
| 4 | Scan, as many seeds as one night allows; the owner chooses up to 16 | agent, owner | no | not run | step 3 |
| 5 | The list goes to the trial dimensions (`performance-and-server #69`) | agent | no | not run | step 4 |

Step 1 comes first on purpose: `/dumpclimate` took 4.5 minutes for 20,000 columns, but on one thread, with the slow exact height, five heights per column
and all dimensions. How much faster the rough height is, only a run can tell. If a fine map takes over a minute, its step goes to 32 blocks.

## Running changes

- 2026-12-30: plan and pictures made from the dump of 2026-12-01 (seed 7379340783510277000).
