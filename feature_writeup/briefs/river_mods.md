# River and stream generation mods: what they do, by source

Researched 2026-12-31. Research only: nothing was built or run, so nothing here is tested on 1.19.2.
Marks: **[src]** read in source, **[doc]** author's docs or mod page, **[issue]** user report, **[guess]** inference.
Downloads are Modrinth (MR) and CurseForge (CF) totals on that day; "-" = not looked up.

## 1. Overview

| Mod | Author | Latest | MC and loaders | License | Downloads | Fit for Forge 1.19.2 |
|---|---|---|---|---|---|---|
| Dynamic Waters | AdamNew | 15.1.0 (2026-12-30) | 1.20.1 Forge, Fabric; 1.21.1, 1.21.11, 26.1.2, 26.2 NeoForge, Fabric | MPL-2.0; 9 files EUPL-1.2, 2 MIT | 64k MR, 297k CF | **Port** (or take parts) |
| Streams Reflowing | nice.john | 2.17.5; 3.0.0-pre380 (2026-12-30) | 1.20.1 Forge, Fabric; up to 26.3 | All Rights Reserved, source not public | 1.1M MR, 2.0M CF | Idea only |
| Streams (old) | delvr | 0.4.9 | 1.12.x Forge (older: 1.7.10) | MIT (Scala, needs Farseek) | 17M CF | Idea only |
| Streams 1.0 (new) | delvr | 1.0.0-beta.0 (2026-09-10) | 26.2 NeoForge | MIT (Scala 3, needs Farseek) | 1.5k MR | Idea only |
| FreeTerraForged | psiber (ETcodehome) | 1.0.0097 | 1.21.1 Fabric, NeoForge | MIT | 14k MR | Idea, or single algorithms |
| TerraFirmaCraft | TFC team | active | 1.12.2 to 1.21.1 Forge, NeoForge | EUPL-1.2 | 790k MR | Idea only (parts are in Dynamic Waters) |
| Outflow | k8bus | 0.1.2 | 1.21.1, 26.x Fabric, NeoForge | All Rights Reserved, source visible | 2k MR | Idea only |
| Tectonic 3.x | Apollo | 3.1.0 | 1.20.1 and up | MIT | 19M MR | Not needed for rivers |
| Underground Rivers | Apollo | 2026-07-10 | 1.20.1 to 26.2 | MIT on Modrinth (the LICENSE file was deleted from the repo) | 138k MR, 4.4M CF | Idea: tunnel shape |
| ReTerraForged / TerraForged | raccoonman / dags | 2024 / 2022 | not checked | MIT | - | Idea only |
| Downhill Rivers | Tugs | 2026-07-02 | 1.21.1 NeoForge, on Lithostitched | All Rights Reserved | 2k MR | No |
| Confluence | ReiMeyer | 2026-08-15 | 1.21.x Fabric, own world type | All Rights Reserved | 1k MR | No |
| ShanHe | Linsan1 | 2026-03-26 | 1.16.5 to 1.20.1 Forge, Fabric | All Rights Reserved | 1k MR | No |
| Lithosphere, Larion, River Redux, Climate Rivers, Navigable Rivers, Ithildor | various | active | various | ARR, Apache-2.0, LGPL-3.0, MPL-2.0, ARR, CC-BY-NC-SA | up to 2.4M MR | No downhill water |

**Names asked about.** "Streams Reflowing" exists. Its page says it is not derived from delvr's Streams. No mod named "Geolithic" that places streams was found
(Modrinth API, CurseForge search, web search); on CurseForge "Geolithic" is the author name of an unrelated planet mod. The nearest match to "Lithostitched plus
streams" is Downhill Rivers. "Geophilic" and "Lithosphere" are similar names; neither adds streams.

## 2. Water above sea level and closed banks

Flat temperate land at y 78 to 90 with the sea at 63 needs water that stands 12 to 24 blocks above the sea.

| Mod | How the water stands above the sea | How a level drop looks | How the banks are closed |
|---|---|---|---|
| Dynamic Waters | Flat runs of vanilla source water, each at its own whole-block level. Mountain rivers: source on top, falling water (level 8) below it | Waterfall, or rapids one block at a time | Water level is 3 below the lowest ground across the channel; then air beside river water is filled, and again across chunk borders |
| Streams Reflowing | Ordinary `minecraft:water`, a planned surface height per column [doc] | Cascades: water may flow over source blocks [doc] | "Containment berm" where a stream crosses a slope [doc] |
| Streams 0.4.9 | Own fixed-flow blocks with vanilla levels: 7 height units per block, so the surface truly slopes | Units run down, then a fall | Non-solid neighbors are turned to rock while the chunk is populated |
| Streams 1.0 | Vanilla water; the main river is always at sea level, tributaries are flat per 16 x 16 chunk | Falls of at least 3 blocks | Bank columns with a set slope; an 8-block floor is laid in all noise caves at sea level [doc] |
| FreeTerraForged | Vanilla source water at a whole-block level per column | Drops of up to 3: a flowing-water column. Higher: still water up to the edge | "Gasket" feature: fills air below, and 3 to 7 blocks sideways |
| TerraFirmaCraft | Not at all: sea level only. Own `river_water` fluid, always a source, with 16 flow directions | None | Not needed |
| Outflow | Lakes at any height | Rivers off by default | Seals caves under lakes [doc] |

Of the mods read in source, only Streams 0.4.9 has a partial-height surface. The current ones use whole-block steps, and hide them with falls, rapids and a flowing texture.

## 2a. Behavior side by side

Added 2026-12-31 for the choice of water drops and base. Dynamic Waters: its code and the comments in its `Config.java` [src]. Streams Reflowing: its page, changelogs and guides [doc].

**How water goes down**

| Mod | Gentle slope | Steep slope | Cliff | Current |
|---|---|---|---|---|
| Dynamic Waters, lowland | Level runs of 96 blocks or more, then one drop | Rapids for 45 % of the drops up to 12: one block down every 6 to 10 | One waterfall, now and then at the head of a canyon of 60 to 220 blocks | Faster in the middle, outside of bends and narrows; pushes players, boats, items; turns Create water wheels |
| Dynamic Waters, mountain | Level pools | Pool, fall, pool: a fall every 20 to 40 blocks (settings: only at cliffs, to every few blocks) | From 20 blocks and a river over 8 wide: one fall up to 50, cut back into the mountain. Narrower: tiers of up to 12 | Faster where steeper |
| Streams Reflowing | A planned height per column | Cascades: it lifts the vanilla rule that source blocks stop flowing water, so water runs over the steps | Falls with a pool under them from 10 blocks (from 6 on large rivers) | Yes; one toward the sea in vanilla rivers too |
| Streams 0.4.9 (1.12) | A true slope: own blocks, 7 heights per block | The same, steeper | Fall | In the block itself; real push |
| Streams 1.0 | Level per chunk of 16 x 16 | Falls of 3 or more | The same | Stored in invisible air blocks above the water |
| FreeTerraForged | Whole-block levels | Drops of up to 3 as a column of flowing water | Fall | Not found |
| TerraFirmaCraft | Sea level only | None | None | 16 directions |

**Where water starts, joins, splits and ends**

| | Dynamic Waters | Streams Reflowing | Streams 0.4.9 | Streams 1.0 |
|---|---|---|---|---|
| Starts | Where enough rain gathers; a lake at the head of some lowland rivers; rivers run through mountain lakes | Headwater springs above the sea, lakes at any height | At the shore, grown uphill to several sources | Two springs per 128 x 128 basin |
| Joins | Yes, a tree | Yes | Yes | Yes, into one main river |
| Splits and comes back | Lowland: 2 or 3 arms around islands, braided gravel beds. Mountain: islands on wide level stretches | Braids over sand | No | No |
| Splits and goes elsewhere | Only the arms of a delta | Not mentioned | No | No |
| Ends | Sea, lowland river, or a lake without outlet | River, sea, swamp; with an addon a dead end sinks and comes out lower as a spring | Sea level water | Main river at sea level |
| Underground | Off by default: mountain streams dive into slopes, lowland rivers tunnel through hills | Needs the addon Caves Reflowing (its own page was not found) | Tunnels with 8 blocks of room | Tunnels, 16 and 8 high |
| Favors a direction | No | No | No | Main rivers always east to west |

Nobody has: streams that leave a river for another one, underground rivers that follow a mountain range, or springs with magma and bubble columns. Tectonic's underground rivers follow
its ridge noise, which is not where the ranges of the clustered world are.

## 2b. Beds, banks and the land around

Added 2027-01-01. Dynamic Waters: `shore/` and the valley functions of `HydrologyManager.java` [src]. Streams Reflowing: its page and changelogs [doc].

| | Dynamic Waters | Streams Reflowing |
|---|---|---|
| Bands | Deep bed, bed (3 blocks), edge (1), shore (1 to 2.6, by noise), bank top (5 blocks, up to 4 high) | Rings: bed, waterline, bank, a second bank if wanted; they grow with the stream |
| Mix | Weighted lists in patches of 4 to 6 blocks; "keep" leaves the land's own block (3 to 7 parts of about 9) | Several blocks per ring in patches, size can be set; ragged outer edge |
| Chosen by | 8 kinds of land, and about 80 palette files for biomes and biome tags, 13 of them for Terralith; separate mixes for rapids, silt, shore, bars, flats | Biome or tag; changes where the stream is steep, fast, bending, near its mouth or long and flat |
| Examples | Forest shore: podzol, coarse dirt, rooted dirt, grass. Grassland bed: 80 % gravel, 20 % clay. Lush: mud, moss, clay | Gravel bed and grassy bank; sand in deserts; rock in mountains; granite bed in jungle |
| Bank shape | Flat strip (at least 4 blocks, or half the river's width, changing by half), a bank up to 3 high, then a slope of 0.15 that steepens slowly, up to 200 blocks out. Shifted by noise of 6 blocks, 1 block of roughness | Steep on the outside of bends, bars on the inside, slopes back to the land "instead of ending in a wall" |
| Waterline | On wide rivers ragged: tufts of ground in the water and puddles in the bank | Shore band steps in and out; wider around large lakes |
| Plants | By kind of land: share of blocks with plants, cane, water plants | Thin out with distance; the biome's own plants are run again near the water |

**What Streams Reflowing changed after user feedback** [doc]: bank materials first reached too far and ended in a hard line; now at most a tenth of the stream's width, with only rare patches higher up. Walls where a bank met the valley, one-block pits and ridges, lone
pillars and steps along chunk borders were each fixed later. Sand and gravel over caves drained the stream. Width, depth and style now change gradually along the way.

**License:** the palette files and shore code of Dynamic Waters are MPL-2.0 and may be used with their notice. Streams Reflowing: ideas only.

## 3. Dynamic Waters 15.1.0

Code paths are at commit `ce4263b`, under `src/main/java/com/AdamNew/dynamicwaters/`:
https://github.com/AdamNewGames/dynamicwaters-public/tree/ce4263b598474ddc3c674d27d550908603c10847/src/main/java/com/AdamNew/dynamicwaters

Two systems: mountain rivers (drainage) and lowland rivers (network from the coast), joined at real confluences.

### 3.1 Mountain rivers and streams [src]

`terrain/BasinTile.java`, `terrain/CoarseHeightField.java`, `terrain/Brooks.java`, `WatershedPath.java`

- **Ground:** the real density functions are scanned for the surface every 8 blocks, before any chunk exists. It follows whatever the terrain mods make.
- **Region:** tiles of 1,024 blocks with a 512-block margin on each side. Results are kept per 256-block region and saved in the world folder [doc].
- **Rules:** fill all hollows (priority flood), send each cell's water to one of 8 neighbors, add up the water, start a stream where enough has gathered. The amount
  depends on humidity and a slow noise (1,700 blocks): 3.6 in wet land, 30 in dry (the unit was not traced).
- **Merging:** a tree by construction, so no loops and no crossings.
- **Width:** 0.6 x water^0.35, held between 2.5 and 13 blocks. Rivers taper in from the head.
- **Shortest system:** 128 blocks. About three in five systems are kept by default [doc].
- **Falls:** a drop of 3 or more is a sheer fall. Steep ground becomes pools and falls; tall falls are 20 to 50 blocks.
- **Lakes:** a hollow at least 3 deep and 24 cells large (about 1,500 square blocks), at most 16 deep and 3,600 cells, at least 4 above the sea.
- **Narrow streams:** 2 to 3 blocks wide, at least 48 long. They join the mountain rivers and never make falls; where it is too steep there is none.
- **Borders:** neighboring tiles exchange the rivers that cross their edge, with extra rules against two tiles draining into each other.

### 3.2 Lowland rivers [src]

`river/RiverNetworkBuilder.java`, `river/RiverLevels.java`, `river/LongRivers.java`, `LowlandTunnels.java`, `terrain/LowlandCut.java`

- **Region:** 2,048 blocks, sampled every 64 blocks, margin 256 to 2,560 by the length setting.
- **Route:** a priority flood from the sea upward. Every cell runs to the sea over the lowest way, with 10 blocks of noise for bends. A river needs the water of 12 cells of
  64 x 64 blocks, goes on up to where 4 cells gather, and needs a course of at least 700 blocks.
- **Highest ground:** ends 67 blocks above the sea by default (settings 25, 45, 67, 100, 140). Above that the mountain rivers take over. It does not cross ranges.
- **Width:** 3 at the source, growing with the square root of the river length above it.
- **Long rivers:** at most one per 8,192 blocks, by Dijkstra on 128-block cells. A cell costs 1 + (height above sea - 40) / 15, plus up to 2.5 for standing above the valley
  floor, plus noise, and more within 5 cells of the coast. At least 3,000 blocks long, head 25 to 110 above the sea.
- **Water level** (`lowlandRiverLevels`):
  - `TERRACED` (default): the river runs at the height of the land it crosses. Level = lowest ground across the channel - 3. First rise at least 6, later steps at least 3, flat
    runs of at least 96 blocks. Drops of up to 12 may be rapids (45 %), one block every 6 to 10 blocks; otherwise a fall. Now and then a canyon of 60 to 220 blocks with the
    fall at its head.
  - `SEA`: everything at sea level, higher land is cut.
- **Tunnels**, off by default: `lowlandRiverTunnels = NEW` makes caves through hills deep enough, at least 45 blocks long, with a cave mouth and ledges.
  `lowlandRiverValley = VALLEY_GORGE_TUNNEL` (experimental) makes a valley under y 100, a gorge between, a tunnel over y 150. Both numbers are settings; it can also go by biome.

### 3.3 In the chunk pipeline [src]

`mixin/NoiseChunkGeneratorMixin.java`, `mixin/ChunkGeneratorMixin.java`, `mixin/FlowingFluidMixin.java`

- Planning starts at `fillFromNoise`. Carving and water come at the head of `buildSurface`, a repair after `applyCarvers`, and a last seal across chunk borders in a chunk
  generator hook that has the neighbors loaded.
- Blocks: vanilla water and biome blocks. A `river_water` fluid is registered, but world generation places `Blocks.WATER`.
- Current: `FlowingFluid.getFlow` is answered from the plan. The water does not need to tick to flow.
- Structures: a protection map keeps their blocks, and structure pieces are kept out of rivers. Biomes: river biome in the channel.

### 3.4 With this pack

- **Tectonic 2.3.5a:** the mod has a small built-in pack for Tectonic 2.1 and up [src]. It lifts Tectonic's folded ridges to at least 0.15, so the old valleys go. The Terralith
  variant inside our Tectonic jar has the changed function under the same name, so it should be reached [guess].
- It also replaces `minecraft:overworld/ridges` with plain ridge noise pushed out of the band -0.15 to 0.15. Tectonic's own version of that file, with its jump in the
  mountains, would be lost. What else reads it must be checked, the biome layout first.
- By default it turns off Tectonic's underground rivers by editing `config/tectonic.json` (setting `disableTectonicUndergroundRivers`).
- **Terralith and Biomes O' Plenty:** listed as supported [doc]. Terralith has its own bank palettes and water colors.
- **Distant Horizons:** support for the rough far terrain is compiled out on Forge (`//? !forge` in `mixin/DhRoughSurfaceMixin.java`) [src]. Far terrain that runs the normal
  chunk steps should show the rivers [guess].

### 3.5 Known problems

- New terrain in the mountains takes about 1.5 times as long [doc].
- `/locate` froze servers for 15 minutes and more, fixed in 15.1 [issue 8]. Map mods slowed by the water color, closed [issue 6].
- One lake with two outlets, open [issue 1].
- Width, level and style are fixed when a world is made. Updates move rivers in new chunks.
- Large and fast moving: 64,000 lines, begun in 2025, now version 15. Many public source files carry no comments.

### 3.6 Effort and license of a port

- One code base for all versions, with a real Forge 1.20.1 target. 32 files use the 1.19.3+ registry classes and 28 the 1.20 `GuiGraphics`. The generator hooks have about the
  same form in 1.19.2 [guess, not compiled].
- MPL-2.0 may be combined into a GPL-3.0 work; the source files do not carry the "Incompatible With Secondary Licenses" notice [src]. EUPL-1.2 names GPL v3 as compatible.
  The files keep their own notices.

## 4. Streams Reflowing

The source is not public; `nice-john/SR-Public` holds docs and issues only. All [doc].

- Reads the terrain height and plans one stream system per 768 blocks (`watershedSize`). Presets from Potato to Max set the accuracy.
- Streams at least 75 blocks long. Half-width 0.4 at the source, at most 16. Depth 0.24 of the width. They end in river, ocean or swamp biomes.
- Lakes in natural hollows, lower or dry in dry climates.
- Vanilla and terrain-mod rivers get one current toward the sea.
- The API lets another mod hand over its own river courses (points, water height, half-width), and the core carves them. That is close to our route design, but starts at 1.20.1.
- Issues: slow Distant Horizons far terrain (20), flying structures cut above a stream (29), pregeneration stalls with C2ME (27), broken 1.20.1 Forge beta jar (30), worlds kept in
  memory (32).
- All Rights Reserved: no port and no copying. No 1.19.2 version. The page allows use in modpacks.

## 5. Streams by delvr

**0.4.9, Minecraft 1.12** [src] `RiverUpstreamComponent.scala`, `RiverComponent.scala`, `RiverStructure.scala`, `BlockRiver.scala`

- At most one river per 256 x 256 blocks, starting at a sea-level shore and growing uphill in pieces of 18 x 18 blocks, from hand-made 8 x 8 flow patterns: straight, curved, source.
- Each piece looks at 4 candidates (straight or curved, mirrored or not), takes the highest first, and may add a second branch. That is how rivers merge.
- Valid with at least 10 pieces and nearly full width. Width 2 to 12, depth up to half of that, tunnels with 8 blocks of headroom under higher ground.
- Once there are more than 6 blocks left to climb, the least water level rises by a sixth of the rest per piece.
- No link between the 256-block zones, so rivers stay short [guess].

**1.0 beta, Minecraft 26.2** [src] `StreamsGenerator.scala`, `TributaryBasin.scala`, `TributaryNode.scala`

- Main rivers: all at sea level, all running from east to west, in rows 512 blocks apart. The author calls this a lasting trade-off.
- Tributaries: one 128 x 128 basin each. Two springs at the highest edge chunks, Dijkstra by height difference on 16-block nodes, down to the main river.
- Falls of at least 3 blocks; tunnels 16 high on the main river, 8 on tributaries.
- Flow is stored in an invisible air block above vanilla water: speed, height, 16 directions.
- Vanilla rivers are switched off. The author says not to use it with existing worlds.

## 6. FreeTerraForged

[src] `world/worldgen/cell/rivermap/voronoi/*`, `surface/RiverSurfacePlacer.java`, `feature/RiverGasketFeature.java`

- Fork of ReTerraForged with new rivers. It solves a whole continent at once: a jittered triangle mesh of 96 to 216 blocks, refined by 3 along valleys and lakes, with a priority flood.
- Rivers belong to one continent and stop at its border, so there are no seams. This is the same unit as our plan (one landmass).
- Has lakes with islands, flood plains, oxbows and deltas, and tests for floating water and for rivers running downhill.
- Needs its own terrain generator: it reads its own height cells, not density functions. Not usable under Terralith and Tectonic.

## 7. TerraFirmaCraft

[src] `world/region/AddRiversAndLakes.java`, `world/river/*`, `common/fluids/RiverWaterFluid.java`

- Regions on a 128-block grid. Rivers start at the shore and grow inland as a random tree: steps of about 345 blocks, at most 17 deep, no step nearer to the ocean than the last. Lakes
  at a third of the sources.
- Width 8 to 24, growing by 2 per step. Curves by halving each step with random offsets.
- All water at sea level. Biomes choose the valley shape: banks, flood plain, wide, canyon, terraces, talus or cave (a real tunnel).
- Its own terrain, so terrain and river are blended in one height function.

## 8. Others

- **Outflow** [doc, ARCHITECTURE.md]: hollows filled by priority flood, four region sizes from 64 to 65,536 blocks with fixed crossing points on the borders, so each region is solved
  alone. Rivers are off by default. The best written answer to border problems; the license forbids copying.
- **Tectonic 3** [changelog]: new since 2.3.5: rewritten underground rivers with changing size and shape, tunnel entrances moved away from the mountain foot, badlands canyons, ponds in
  flat forest. No downhill water is mentioned.
- **Underground Rivers** [src]: a tunnel along the ridge line where the erosion noise says mountain. Data files only.
- **ReTerraForged** [src]: straight lines bent by noise, forks 0.44 times as long as the parent and not under 300 blocks, three levels deep.
- **Lithosphere, Larion** [doc]: long rivers with valleys through mountains; Larion now and then tunnels.
- **River Redux** [doc]: river biomes only. **Climate Rivers:** by its name and page, looks only [guess]. **Navigable Rivers** [doc]: clears terrain out of river paths; village parts can end up floating.
- **ShanHe** [doc]: uplift and erosion simulation, about 4 minutes per world and a pause near every 4,096 blocks.
- **Water Erosion Continued** (GPL-3.0) [doc]: flowing water wears the land away over time.
- **Terra packs:** not checked.

## 9. What no mod does

Among the mods read:

- **Streams that split off a river and end elsewhere.** The networks are trees: water only merges. Splits exist only around islands, in braids and in deltas.
- **Rivers from coast to coast** through lakes at sea level. They go from one coast inland.
- **A tunnel chosen because it is cheaper than a cut.** Dynamic Waters picks the route first, then valley, gorge or tunnel by height. None puts the tunnel price into the route.
- **A smooth sloping surface** on a current version.

## 10. Best base

Dynamic Waters, for the downhill parts: the only one that is open, works on any noise terrain, has a Forge build close to 1.19.2, and handles land at y 78 to 90 with terraced water and
sealed banks. Our own route plan (`feature_writeup/plan_continents.md` section 7) stays the better fit for sea-level rivers, with a tunnel price added to its costs.

| Way | Gives | Cost |
|---|---|---|
| A. Port all | Everything in section 3 | 64,000 lines to carry; its lowland rivers compete with our routes |
| B. Port the mountain half, water sealing, currents and falls; feed it our routes as the lowland rivers | All three goals | Work at the joint: it expects lowland rivers as `RiverGraphEdge` objects |
| C. Write our own from the rules above | Small and fitted | Border rules, falls and sealing take up much of its code |

Suggested: look at its rivers on 1.20.1 with the same terrain mods first, then decide between A and B.

## 11. Uncertain

- Whether a 1.19.2 build compiles without deeper changes.
- How its ridge replacement acts on Terralith biomes under Tectonic 2.3.5a and on the pack's own continent changes.
- Generation time with the pack's density functions: a 1,024-block tile with its margin needs 65,536 surface scans, shared with its neighbors.
- Distant Horizons 3.4.1 on Forge.

## Links

- https://modrinth.com/mod/dynamic-waters-realistic-flowing-rivers
- https://github.com/AdamNewGames/dynamicwaters-public
- https://modrinth.com/mod/streams-reflowing
- https://github.com/nice-john/SR-Public
- https://github.com/delvr/Streams
- https://github.com/delvr/Farseek-Mods
- https://github.com/ETcodehome/FreeTerraForged
- https://github.com/TerraFirmaCraft/TerraFirmaCraft
- https://github.com/K8bus/Outflow
- https://github.com/Apollounknowndev/tectonic
- https://github.com/Apollounknowndev/underground-rivers
- https://github.com/racoonman2/ReTerraForged
- https://modrinth.com/mod/downhill-rivers
- https://modrinth.com/mod/confluence-reimeyer
- https://modrinth.com/mod/shanhe
