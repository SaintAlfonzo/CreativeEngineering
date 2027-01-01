<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Server world plan: seed, pregeneration and distant terrain (2026-12-30)

**Type:** plan ([layout.md](todo/layout.md) type b). How the real server gets its world, and what Distant Horizons (DH) may cost there.
Rows: `python3 tools/todo.py find --plan plan_server_world.md --open`. Open decisions:
[plan_server_world_decisions.md](plan_server_world_decisions.md). DH threads and generator plans on a client:
[plan_dh_threads.md](plan_dh_threads.md).

"Found" below means read in the code of Distant Horizons 3.4.1, Chunky 1.3.38 and Minecraft 1.19.2. Nothing here was run yet.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| SWR-1 | "dh needs a server pregen and optimization evaluation, checking how different lod/servergen/distance/curve/misc options affect player performance" | Section 2 | 2026-12-30 | chat 2026-12-30 |
| SWR-2 | "evaluate using false player data 'sinks' that the server can spend power on and send data to to test its scalability" | Section 3 | 2026-12-30 | chat 2026-12-30 |
| SWR-3 | "chunky will be used once on the real server, with a set of several dimensions generated as identical overworld terrain that chunky will run on sequentially to get a seed picking option" | Section 4 | 2026-12-30 | chat 2026-12-30 |
| SWR-4 | "then the chosen seed will be pregened until chosen world border, and chunky removed" | Section 5 | 2026-12-30 | chat 2026-12-30 |
| SWR-5 | "investigate developing a light tool to generate previews of seed biome/height generation for the packs tweaks and mods" | Section 6; built when the owner says so | 2026-12-30 | chat 2026-12-30 |
| SWR-6 | "dh will need to be patched to send terain even if not generating. players get the pregened distant terrain" | A patch in Creative Compat, section 1.1; the generator stays off (answers SWR-D1) | 2026-12-30 | chat 2026-12-30 |
| SWR-7 | "5k is a good radius" | World border 5,000 blocks from the center (answers SWR-D2) | 2026-12-30 | chat 2026-12-30 |
| SWR-8 | "16 dimensions at 2k will be generated, if the seed visualizer can find that many" | Up to 16 trial dimensions, 2,000 blocks from the center (answers SWR-D3) | 2026-12-30 | chat 2026-12-30 |
| SWR-9 | "server assume at least 100gigs will be availible for backups" | Whole-world backups stay; space in the pipeline plan, R92 (answers SWR-D4) | 2026-12-30 | chat 2026-12-30 |
| SWR-10 | "build a plan to build the tool*", "and give me a visualization" | [plan_seed_preview.md](plan_seed_preview.md), with pictures | 2026-12-30 | chat 2026-12-30 |
| SWR-11 | "10k is the border radius" | World border 10,000 blocks from the center; replaces SWR-7 (answers SWR-D5) | 2026-12-30 | chat 2026-12-30 |
| SWR-12 | "10k by 40 k, check visualizations" | World border is a 10,000 by 40,000 rectangle; replaces the square of SWR-11; axis and center wait on SWR-D6 (`performance-and-server #79`) | 2026-12-30 | AskUserQuestion 2026-12-30 |
| SWR-13 | "end gen and flesh stay pinned, as do newly build structures. overworld generation shape and structure placement/frequency/seperation/other knobs are executed" | 1.4.0 carries overworld generation shape and structure placement, frequency, separation and other settings; End generation, flesh and new structures stay later | 2026-12-30 | AskUserQuestion 2026-12-30 |
| SWR-14 | "full lengths, try 15k by 40k instead" | World border 15,000 by 40,000 blocks, full side lengths; replaces the 10,000 by 40,000 of the row above; long axis waits on SWR-D6 | 2026-12-30 | AskUserQuestion 2026-12-30 |
| SWR-15 | "decide from renders, break down the climate difference by vertical vs horizontal. if the forced ocean skirt after a radius is used, cold climates should generate in the north and warm climates in the south, with a gradient going from both extremes" | The long axis is picked from renders with a climate breakdown per orientation; with the forced ocean skirt, cold generates north and warm south, grading between | 2026-12-30 | AskUserQuestion 2026-12-30 |
| SWR-16 | "natural coasts from 1k-3k" | The ocean skirt is a natural coast that falls 1,000 to 3,000 blocks inside the border | 2026-12-30 | AskUserQuestion 2026-12-30 |
| SWR-17 | "Explored area only" | The map overlay shows explored area only | 2026-12-30 | AskUserQuestion 2026-12-30 |

## 1. Pregenerated distant terrain does not reach players with today's settings

The pack ships `serverGeneration = false` (`config/creativecompat-common.toml`), which turns DH's generator plan off on a dedicated
server, and `synchronizeOnLoad = false`. Found:

- A player's game asks for terrain it has never seen only while the server's generator plan is on
  (`DhClientLevel.shouldDoWorldGen`). With the plan off the server also refuses the request, even for terrain it has stored
  (`FullDataSourceRequestHandler.queueWorldGenForRequestMessage`).
- `synchronizeOnLoad` does not replace that: it only refreshes sections the player already has
  (`RemoteFullDataSourceProvider.get` asks only when it knows a date for the section).

So after a pregeneration with the generator put back to off, players would see distant terrain only where they have been.

### 1.1 The patch (SWR-6)

Creative Compat, dedicated servers only, active while `serverGeneration = false` (`compat/DhStoredTerrain`,
`creative-compat-publish #69`). `[distant_horizons] sendStoredTerrain` lists the dimensions whose stored terrain is sent,
as `"dimension=chunks"` (up to that far from 0, 0) or `"dimension"` (within the bounds of `DistantHorizons.toml`); a
dimension not listed sends nothing. The pack lists `["minecraft:the_end=96"]`, the Overworld is not listed. Players need
no new file: their game asks as soon as the server says that it may.

| Place in Distant Horizons | DH alone with the generator off | With the patch, in a listed dimension |
|---|---|---|
| What the server tells a player | "generator off", so the game never asks | "full chunks only", within the listed radius; a player who turned distant generation off keeps that |
| A request for a section | refused | answered from DH's database (never the generator): sent, "split it" above full detail, or refused when nothing is stored or it lies outside the area |

- "Full chunks only" makes the server split large requests into 64 x 64 block sections. A 64-chunk view is about 1,000 sections: at the shipped
  20 requests a second at least 50 seconds, longer when 200 KB/s is the tighter limit. The stand-in players of section 3 measure it.
- A player is told again when the dimension changes (looked at every 5 ticks). Sections already answered are remembered
  (`compat/AnsweredSections`), so a game does not ask for them again and again.
- Tests: CMP-116 to CMP-122, CMP-126 and CMP-127 ([creative_compat.md](creative_compat.md) 4).

## 2. Distant Horizons options

### 2.1 Server options (`[server]` in `config/DistantHorizons.toml`)

| Option | Pack | Try | What it decides |
|---|---|---|---|
| Stored terrain is sent (patch, 1.1) | no | yes | whether players get pregenerated terrain at all |
| `maxGenerationRequestDistance` | 256 chunks | 64, 128, 256 | how far out players may ask; the lower of the two sides' values counts |
| `generationRequestRateLimit` | 20 a second | 10, 20, 50 | requests per player, also how many wait in the server's queue |
| `playerBandwidthLimit` | 200 KB/s | 200, 500, 1000 | how fast a new player's view fills |
| `globalBandwidthLimit` | 0 (none) | 0, a share of the real upload | protects normal play when many players join |
| `synchronizeOnLoad` | off | off, on | whether changed terrain is refreshed at join |
| `enableRealTimeUpdates` | off | off, on | whether far builds change while a player looks |
| `numberOfThreads` | 2 | 1, 2, 4 | server processor share |

### 2.2 Player options

| Option | Pack | Try |
|---|---|---|
| `lodChunkRenderDistanceRadius` | 64 | 32, 64, 128, 256 |
| `horizontalQuality`, `verticalQuality` | LOW, LOW | LOW, MEDIUM, HIGH, one at a time |
| `earthCurveRatio` | 0 (flat) | 0, 100, 50 |
| `transparency`, `enableSsao`, `enableTexturedLods` | off | each on |
| `enableBlockModels`, `enableMultiLayerClouds`, `enableNoiseTexture` | on | each off |
| `vanillaFadeMode`, `ditherDhFade` | SINGLE_PASS, on | off |
| `lodBiomeBlending` | 1 | 0, 3 |

Method: one client start on a world whose distant terrain is already complete, so generation does not disturb the numbers. Every option
is changed through DH's own API while the game runs: 20 seconds to settle, 40 seconds of measuring from fixed viewpoints, and the pack's values
again after every third option to see drift. About 25 options in 40 minutes, where `dh_bench.py` needs a 15-minute start for each.
Values that need a new start or new terrain data (vertical quality, block models) are checked again with `dh_bench.py`.

Recorded: median and slowest-tenth frame rate, graphics memory, heap, and a picture per option for the owner to judge the look.

## 3. Stand-in players that take data ("sinks")

The pack's test players (`/pbot` in Creative Devtools, [perf_suite.md](perf_suite.md) 3.1) join and load chunks but throw packets away
unread, and do not speak DH. Two additions:

| Part | How | Measures |
|---|---|---|
| DH requests | The stand-in sends DH's own messages: its settings, then requests for the sections around it, nearest first, with the limits a real game keeps. It splits a section when told to and counts what comes back | requests answered, wait per section, KB/s per player, DH's share of the processor |
| Real sending | Instead of dropping packets, the stand-in's connection runs through Minecraft's encoder and compression into a network socket. A small receiving program counts and drops the data, on the same or on another machine | what sending to many players costs, over the real network when wanted |

Both fit the existing design: DH's message classes are public, and the stand-ins already answer other mods' messages.
What stays out: encryption, drawing, and movement physics.

Network and ping test (owner, 2026-12-30): run it during the server stress test, on the rented server. From players'
homes (Central US), record ping, jitter, packet loss and download speed, idle and while the stand-ins load the server.

Runs: 1, 5, 10, 20, 40 stand-ins, each for 3 minutes, first standing still, then flying apart (every one asks for new terrain), with DH's
server options from 2.1. A step ends the series when the average tick stays over 50 ms. The numbers of the test computer only rank the
options; the last series runs on the real server before it opens.

## 4. Picking a seed

2027-01-01: the first part is built as its own mod, Creative Preview (owner, RIV-112; [plan_rivers.md](plan_rivers.md) section 8). Each dimension has its own
seed and its own generator object, runs without Blueprint and Chunky, and generates only up to a given outline. The text below is the older
draft with Creative Devtools; still open from it: copies of the finished overworld with all mods of the pack.

Found: in 1.19.2 all dimensions share the world's seed, but the terrain, structure and decoration code asks the dimension for it
(`ServerLevel.getSeed`). So one small hook gives named dimensions their own seed. One mod needs a second one: Blueprint wraps each
dimension's biome source at server start and gives it the world's seed (`ModdedBiomeSlicesManager`). Chunky starts a task per dimension at
once and has an interface that reports the end of each, so a command can run them one after another.

| Step | What | Who |
|---|---|---|
| 1 | Preview many seeds with the tool from section 6 and choose up to 16 | owner |
| 2 | A trial world with `creativedevtools:seed_1` to `seed_n`: up to 16 copies of the finished overworld, each with a chosen seed | agent builds |
| 3 | `/cdevseed pregen 2000`: Chunky goes through them in turn; progress in the console | owner starts it |
| 4 | Fly around in them, `/execute in creativedevtools:seed_2 run tp ...`; choose | owner |

- 16 dimensions of 62,500 chunks are 1 million chunks: about 28 hours at the laptop's speed and 6 GB. The run survives a restart, and
  seeds can be judged as soon as their own dimension is done.
- All 16 are loaded worlds: only the one being generated and the one the owner is in may keep chunks loaded.
- Each copy needs its own generator object, because it remembers where strongholds go.
- The biome borders' small-scale jitter uses a second number made from the seed; the hook has to cover it, or the trial differs from the final
  world by a few blocks at biome borders. Check: the same seed as copy and as real overworld must give equal chunks.
- The trial world is thrown away. The final world is new, so no trace of the extra dimensions stays in its `level.dat`.
- The hook and the command live in Creative Devtools, which the real pack does not ship; the trial server gets that jar by hand.

## 5. Pregenerating the final world

Order: new world with `level-seed` -> world border -> Chunky to the border -> DH's own pregeneration (fills in what Chunky's run did not
store) -> Chunky out of the pack -> backup -> open. The steps are in [RUNBOOK.md](../deploy/RUNBOOK.md) section 7.

Estimates from two earlier measurements, 10 chunks a second (laptop, 2026-10-27) and 6.3 KB per chunk (4,499 chunks, r1227dh); Overworld
only, without DH's own files:

| Border, blocks from the center | Chunks | Time | World size |
|---|---|---|---|
| 1,000 | 15,600 | 26 min | 0.1 GB |
| 2,000 | 62,500 | 1.7 h | 0.4 GB |
| 5,000 | 390,600 | 11 h | 2.4 GB |
| 8,000 | 1,000,000 | 28 h | 6 GB |
| **10,000 (chosen, SWR-11)** | 1,562,500 | 43 h | 9.4 GB |

- The End to 100 chunks, measured (r1231, laptop): 17 minutes and 240 MB, Distant Horizons' files included; 5.1 KB a chunk.
- The first trial dimension gives the real server's own numbers; the table is redone with them.
- Simple Backups copies the whole world each time (`onlyModified = false`), and the launcher does so before every update. At 10,000 blocks one
  copy is about 9.4 GB plus Distant Horizons' files, so the 80 GB of R92 hold about eight copies instead of ten; the oldest go first. With one every two hours
  that is 16 hours of play. To keep more: a longer time between backups or more space, set in the launcher's settings.
- `max-tick-time=-1` during the run; the launcher's `hang` limit has to be raised for it too.

## 6. Seed preview tool

Own plan: [plan_seed_preview.md](plan_seed_preview.md). When the chosen place is not 0, 0, world spawn, border, Chunky and Distant Horizons all get its
coordinates as their center, and 0, 0 has to stay inside the border for the End (section 4.2 there). The trial dimensions are pregenerated around that place.

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `performance-and-server #68`: preview tool | agent | no | not run | the owner's go ([plan_seed_preview.md](plan_seed_preview.md)) |
| 1b | `performance-and-server #74`: Distant Horizons patch | agent | no | not run | the owner's go; the other session's use of Creative Compat |
| 2 | `performance-and-server #69`: trial dimensions, seed hook, Chunky in turn | agent | no | not run | step 1 |
| 3 | `performance-and-server #70`: stand-ins that take data | agent | no | not run | the owner's go |
| 4 | `performance-and-server #71`: DH server options with stand-ins | agent | no | not run | steps 1b and 3, free test machine |
| 5 | `performance-and-server #72`: DH player options in one start | agent, owner judges the look | no | not run | free test machine |
| 6 | `performance-and-server #69`: seeds chosen, trial on the real server | owner | no | not run | steps 1, 2 |
| 7 | `performance-and-server #73`: final world, pregeneration, Chunky removed | owner, agent | no | not run | steps 1b, 4 to 6 |

## Running changes

- 2026-12-30: plan written from the owner's message and a reading of the three mods' code; RUNBOOK section 7 points at SWR-D1.
- 2026-12-30: SWR-D1 to SWR-D4 answered (SWR-6 to SWR-9); patch designed (1.1); Blueprint's own copy of the seed found (section 4); tool moved to its own plan.
- 2026-12-30: SWR-D5 asks whether the border grows; a moved spawn moves every center (section 6).
- 2026-12-30: SWR-D5 answered: 10,000 (SWR-11).

## Scratchpad intake: world layout (2026-12-30)

| Item (owner's words) | Class | Finding | Row |
|---|---|---|---|
| rectangle world border: keeps players close in 1 axis, long distance in the other, keeps file sizes small | conflict | SWR-11 rules a 10,000 block radius; vanilla's border is square only | `performance-and-server #79` |
| forced continent: clamp continents past a distance from spawn, only low feature oceans after that, world border after ocean skirt | clear | continents are `biomes #34` ([plan_continents.md](plan_continents.md)) | `performance-and-server #79` |
| seed choice: most/all biomes and structure families present within the world border | clear | seed preview and trial rows | `performance-and-server #68`, `#69`, `#75` |
| map drawing: rivers, lakes, ponds, mountain ranges, oceans as a xaeros overlay, train drawing or via romana drawing | open | Via Romana map view is `mod-integration #246` | `performance-and-server #80` |

## Owner notes, verbatim

```text
- map drawing
    - show rivers, lakes, ponds, mountain ranges, oceans as a xaeros overlay, use train drawing or via romana drawing

- rectangle world border
    - keeps players close in 1 axis
    - allows long distance exploration in the other
    - keeps file sizes small

- seed choice
    - ensure most/all biomes and structure families are present within the world border

- forced continent
    - custom worldgen that clamps continents from generating past a distance from spawn, only generate low feature oecans after that, world border after ocean skirt
```
