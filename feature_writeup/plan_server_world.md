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
| SW-1 | "dh needs a server pregen and optimization evaluation, checking how different lod/servergen/distance/curve/misc options affect player performance" | Section 2 | 2026-12-30 | chat 2026-12-30 |
| SW-2 | "evaluate using false player data 'sinks' that the server can spend power on and send data to to test its scalability" | Section 3 | 2026-12-30 | chat 2026-12-30 |
| SW-3 | "chunky will be used once on the real server, with a set of several dimensions generated as identical overworld terrain that chunky will run on sequentially to get a seed picking option" | Section 4 | 2026-12-30 | chat 2026-12-30 |
| SW-4 | "then the chosen seed will be pregened until chosen world border, and chunky removed" | Section 5 | 2026-12-30 | chat 2026-12-30 |
| SW-5 | "investigate developing a light tool to generate previews of seed biome/height generation for the packs tweaks and mods" | Section 6; built when the owner says so | 2026-12-30 | chat 2026-12-30 |

## 1. Pregenerated distant terrain does not reach players with today's settings

The pack ships `serverGeneration = false` (`config/creativecompat-common.toml`), which turns DH's generator plan off on a dedicated
server, and `synchronizeOnLoad = false`. Found:

- A player's game asks for terrain it has never seen only while the server's generator plan is on
  (`DhClientLevel.shouldDoWorldGen`). With the plan off the server also refuses the request, even for terrain it has stored
  (`FullDataSourceRequestHandler.queueWorldGenForRequestMessage`).
- `synchronizeOnLoad` does not replace that: it only refreshes sections the player already has
  (`RemoteFullDataSourceProvider.get` asks only when it knows a date for the section).

So after a pregeneration with the generator put back to off, as [RUNBOOK.md](../deploy/RUNBOOK.md) section 7 said, players would see
distant terrain only where they have been. What fits instead: leave the generator on and limit it to the pregenerated area with
`generationCenterChunkX`, `generationCenterChunkZ` and `generationMaxChunkRadius`. The server then answers from its store, refuses everything
outside, and has nothing left to generate. That changes an earlier ruling (generator off), so it is SW-D1.

## 2. Distant Horizons options

### 2.1 Server options (`[server]` in `config/DistantHorizons.toml`)

| Option | Pack | Try | What it decides |
|---|---|---|---|
| Generator on, limited to the border | off | on | whether players get pregenerated terrain at all (section 1) |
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

Runs: 1, 5, 10, 20, 40 stand-ins, each for 3 minutes, first standing still, then flying apart (every one asks for new terrain), with DH's
server options from 2.1. A step ends the series when the average tick stays over 50 ms. The numbers of the test computer only rank the
options; the last series runs on the real server before it opens.

## 4. Picking a seed

Found: in 1.19.2 all dimensions share the world's seed, but the terrain, structure and decoration code asks the dimension for it
(`ServerLevel.getSeed`). So one small hook that gives named dimensions their own seed is enough. Chunky starts a task per dimension at
once and has an interface that reports the end of each, so a command can run them one after another.

| Step | What | Who |
|---|---|---|
| 1 | Preview many seeds with the tool from section 6 and choose a few | owner |
| 2 | A trial world with `creativedevtools:seed_1` to `seed_n`: copies of the finished overworld, each with a chosen seed | agent builds |
| 3 | `/cdevseed pregen <radius>`: Chunky goes through them in turn; progress in the console | owner starts it |
| 4 | Fly around in them, `/execute in creativedevtools:seed_2 run tp ...`; choose | owner |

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
| 10,000 | 1,562,500 | 43 h | 9.4 GB |

- The first trial dimension gives the real server's own numbers; the table is redone with them.
- Simple Backups copies the whole world each time (`onlyModified = false`), and the launcher does so before every update. At 10,000
  blocks two copies already fill most of the 25 GB limit. SW-D4.
- `max-tick-time=-1` during the run; the launcher's `hang` limit has to be raised for it too.

## 6. Seed preview tool

**Possible, and small.** For any seed the running game can build the terrain functions without making a world
(`RandomState.create(settings, noises, seed)`) and ask them for biome and height at single points. The pack's biome tuning, Terralith,
Tectonic, Biomes O' Plenty and our own biomes are all in the biome source by then, so the map shows what the pack would generate.

| | |
|---|---|
| Where | Creative Devtools, `/cdevseed map <seed> [radius] [step]` and `/cdevseed scan <count> [radius]`; on a server console or in singleplayer |
| Result | One picture per seed: biome colors shaded by height, sea, spawn point, scale. `scan` adds a contact sheet and a CSV: share of each biome, ocean share, height range, distance to chosen biomes |
| Work | On background threads, without generating a chunk |
| Height | The game's rough surface estimate (`initialDensityWithoutJaggedness`), checked against the exact column height at sample points |
| Structures | Villages and the like can be marked later: Creative Worldgen's `/cwglocate` prediction already takes a seed |
| Not shown | Caves, trees, exact cliffs |

Speed is unknown until a first build. For comparison, `/dumpclimate` needs about 4.5 minutes for 20,000 columns, but reads every height
level on one thread. The map needs one level: 8,000 x 8,000 blocks at one point per 16 blocks is 250,000 points. Target: under 20 seconds a seed. If it
misses that, `scan` uses one point per 64 blocks.

Check: the map's biome and height against a real generated area of the same seed, at 1,000 random points.

An outside tool (Chunkbase, Cubiomes) does not work: they know vanilla's biomes only.

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `performance-and-server #68`: preview tool | agent | no | not run | the owner's go; the other session's use of the shared jars |
| 2 | `performance-and-server #69`: trial dimensions, seed hook, Chunky in turn | agent | no | not run | step 1 |
| 3 | `performance-and-server #70`: stand-ins that take data | agent | no | not run | the owner's go |
| 4 | `performance-and-server #71`: DH server options with stand-ins | agent | no | not run | step 3, SW-D1, free test machine |
| 5 | `performance-and-server #72`: DH player options in one start | agent, owner judges the look | no | not run | free test machine |
| 6 | `performance-and-server #69`: seeds chosen, trial on the real server | owner | no | not run | steps 1, 2 |
| 7 | `performance-and-server #73`: final world, pregeneration, Chunky removed | owner, agent | no | not run | steps 4 to 6, SW-D1 to SW-D4 |

## Running changes

- 2026-12-30: plan written from the owner's message and a reading of the three mods' code; RUNBOOK section 7 points at SW-D1.
