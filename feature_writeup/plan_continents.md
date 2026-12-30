<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Continents: size, distance and an offset for the chosen seed (2026-12-30)

**Type:** plan ([layout.md](todo/layout.md) type b). How the pack makes land and sea, how to change it, and how to bring a chosen place to 0, 0.
Row: `biomes #34`. Open decisions: [plan_continents_decisions.md](plan_continents_decisions.md). Belongs to
[plan_server_world.md](plan_server_world.md); the preview tool is [plan_seed_preview.md](plan_seed_preview.md).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| CNT-1 | "id like to adjust the continent generation. first identify all the sources and what they do to continents" | Section 1 | 2026-12-30 | chat 2026-12-30 |
| CNT-2 | "generate many previews with varying stages of continent closeness and size (2d grid) at large sizes to see the overall patterns. just use land/water for now" | Section 2 | 2026-12-30 | chat 2026-12-30 |
| CNT-3 | "what about an offset in the worldgen for a single seed?" | Section 4: possible with two data files | 2026-12-30 | chat 2026-12-30 |

## 1. What makes the continents

One number per place, "continentalness", decides land or sea. It is made in this order:

| Step | Source | File | What it does to continents |
|---|---|---|---|
| 1 | Minecraft | `minecraft:overworld/continents` | Reads the noise at a quarter of the coordinates. **This stretch sets the size** |
| 2 | Tectonic | `minecraft:noise/continentalness` | The waves themselves: about 4,000 blocks for the longest, then 2,000, 1,000, 500 and smaller. The strong middle waves make the many bays and straits. Terralith has its own version; Tectonic's wins |
| 3 | Minecraft | `minecraft:shift_x`, `shift_z` | Wobbles all climate noises by a few blocks |
| 4 | Tectonic | `tectonic:overworld/continents` | A curve that bends the number: lowers the sea and pushes land up. **It sets how much is land** |
| 5 | Tectonic | `minecraft:overworld/noise_router/continents` | Moves the coast by a hair at cliffs, by height |
| 6 | Terralith | the biome list | Sea biomes below -0.2, coasts to -0.11, inland above; rare islands (mirage isles, mushroom fields) below -1.05 |
| 7 | Tectonic | `minecraft:overworld/offset` | Ground height from the same number; `deeper_oceans` in `config/tectonic.json` deepens the sea and moves no coast |

Checked and without influence on where land is:

- `horizontal_mountain_scale` and `terrain_scale` in Tectonic's settings: mountains only.
- The pack's noise settings in `kubejs/data`: ore veins, surface and vertical detail.
- The pack's biome balancing: biome shares within land and sea.
- Biomes O' Plenty and Nullscape: Nether and End. Blueprint swaps biomes, not land.
- Rivers cut land apart too (3 % of the area) but come from the erosion and ridge noises.

**Proof:** steps 1 to 4 rebuilt outside the game with Minecraft's own noise classes give the value the game measured at all 20,000 points of the world dump (within the 0.01 of step 5). Sea
below -0.2 equals an ocean biome at 98.8 % of them.

## 2. The previews

Real noise of the pack, land and sea only, no rivers. Each picture is 80,000 x 80,000 blocks; the square is a border of 8,000.

| Sheet | Shows |
|---|---|
| [continent_grid.png](seed_preview/continent_grid.png) | 5 sizes by 6 amounts of land, seed of the measured world |
| [continent_grid_seed2.png](seed_preview/continent_grid_seed2.png) | The same with another seed |
| [continent_grid_calm.png](seed_preview/continent_grid_calm.png) | The same with calmer coasts |
| [continent_shapes.png](seed_preview/continent_shapes.png) | 4 coast shapes by 5 sizes, at 42 % land |

![Size and closeness](seed_preview/continent_grid.png)

What they show:

- **Amount of land decides whether there are continents.** Today 57 % is land and 81 % of it hangs together. At 50 % the largest piece holds 39 %, at 42 % only 16 %.
- **Size** stretches land and sea alike. Shares, and how connected the land is, change little.
- **Coast shape** is the third control. Weaker middle waves close bays and small lakes, so land gets wider at the same size.
- Less land also makes each continent smaller; more size makes up for it.

Averages of 12 seeds. "Across" is the length of a straight line over land or sea, as seen from a random spot. "Whole" counts continents of at least 60 square
kilometers that fit completely inside a border of 8,000, per 80,000 x 80,000 map:

| Setting | Land across | Sea across | Largest piece | Whole |
|---|---|---|---|---|
| **Today:** size x1, 57 % land | 4,100 | 2,800 | 81 % | 0.0 |
| Size x1, 42 % land | 3,000 | 3,900 | 16 % | 0.8 |
| Size x2, 42 % land | 5,500 | 7,500 | 31 % | 0.3 |
| Size x1.5, 34 % land, calm | 5,400 | 10,200 | 18 % | 1.6 |
| **Size x2, 42 % land, calm** | 8,000 | 10,700 | 40 % | 1.0 |
| Size x2, 34 % land, calm | 7,000 | 13,000 | 21 % | 1.5 |
| Size x3, 42 % land, calm | 11,600 | 15,200 | 53 % | 0.7 |

## 3. Changing it

Data files in `kubejs/data`, no code:

- One file, `minecraft:overworld/continents`, holds size and amount of land: the noise read at a smaller scale, then a curve that moves the coastline. All
  users of the number (Tectonic, Terralith's arches and islands, biomes) read this file, so they stay in step. The curve keeps today's mix of coast,
  inland and mountains within land, and today's rare ocean islands.
- `minecraft:noise/continentalness` holds the coast shape.

To expect:

- Existing worlds get hard edges where old and new chunks meet. For new worlds only.
- Mountains and climate zones keep their size. Larger continents hold more of them.
- More sea means more ocean structures and sea biomes, fewer land structures per map.
- The biome balancing works from `/dumpclimate` samples. After the change: a new dump, then a restart.

## 4. The offset for a chosen seed

The whole geography (land, height zones, rivers, temperature, humidity) reads its place through `shift_x` and `shift_z`. Two small data files add a fixed distance there, and the
chosen place lies at 0, 0. Tried with the measured world moved by -4,500, 10,800: land and sea are the same at 99.6 % of a million points; only the few-block wobble of coasts differs.

- **No cut-off world is needed.** New chunks outside the pregenerated area fit, as long as the two files stay in the pack. That holds for Tectonic and Terralith
  as well: taking them out breaks a world just the same.
- 0, 0 stays the center for the End, world border, Chunky, Distant Horizons and strongholds, so the limit of plan_seed_preview.md 4.2 is gone.
- Small local detail (exact hills, caves, trees) and structures are not moved but made anew at 0, 0. The preview tool reads the same files, so its pictures show the final result.
- The distance belongs to one seed. Singleplayer worlds and every other seed are shifted by it too, which nobody notices: any place is as random as 0, 0.
- With a changed size in section 3, the added distance for the continents is divided by that size.

The other way, moving finished chunks to new coordinates, would need every chunk, block entity and structure rewritten, and could never grow. Not needed.

## Order

| Step | What | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | Choose size, land and coast from the sheets; finer sheets around the choice | owner, agent | no | not run | CNT-D1 |
| 2 | Data files; the noise of a loaded game against the preview | agent | no | not run | step 1; free test machine |
| 3 | New `/dumpclimate`, biome balancing, ocean structures looked at | agent | no | not run | step 2 |
| 4 | Scan of seeds for a good continent anywhere, then the offset | agent, owner | no | not run | step 3; preview tool |

Land and sea of an 80,000 x 80,000 map take 0.15 seconds outside the game, so step 4 can go through thousands of seeds before the game measures biomes for the best ones.

## Running changes

- 2026-12-30: plan written; sheets drawn with a program outside the repo. The seed in the world dump is rounded: `7379340783510277000` is really
  `7379340783510276805` (`biomes #33`).
