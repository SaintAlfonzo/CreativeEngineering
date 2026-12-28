<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Performance stress tests (STRS-)

**Type:** writeup and test list for [plan_performance.md](plan_performance.md) (rows `performance-and-server #30`,
`#31`, `#32`). How the stress runs work and what they check; results go in the run docs and the TODO rows.

## 1. What counts as a fault (PFR-3)

A crash, a hang, average server tick over 50 ms for a minute, or memory that keeps growing. Every run records tick
time, memory (JFR, perf session) and log errors.

## 2. World generation stress (`performance-and-server #32`, PFR-6)

Headless scratch server from the dev instance's installed jars and config (`NOSWAP=1`: the jars in `mods/`, no build
swaps), normal world (group B, seed 8675309), no player. Chunky pregenerates radius 2000 in the Overworld and 500 in
the Nether and End, one dimension per row; the perf session marks each row, so its report gives tick and heap per
dimension. Batch: `tools/scratch_query/batches/r1206ps/wg.qb`.

- [ ] **STRS-01 Overworld pregen r2000:** Chunky radius 2000 at 0 0 -> `Task finished for minecraft:overworld`
  within 90 min, no crash, no `OutOfMemoryError`, no exception in the server tick loop; record chunks per second, mean
  and worst tick, heap floor at start and end.
- [ ] **STRS-02 Nether pregen r500:** same in `minecraft:the_nether`.
- [ ] **STRS-03 End pregen r500:** same in `minecraft:the_end`.
- [ ] **STRS-04 after the pregen:** 5 min idle, `save-all flush`, then a restart of the same world -> the save
  finishes, the restart reaches `Done`, and the heap floor after the restart is back near the boot's.

Run r1224 (2026-12-24, frozen build jars, STRS-01 and STRS-04): 63001 chunks in 72 min 12 s, no crash, no `OutOfMemoryError`; live heap 2610 MB
at boot, 3015 after the pregeneration, 3007 after 5 idle minutes, 2276 after the restart; the lowest heap after a collection stays at 3.4 GB for the
last 40 minutes. Before the fix the same run ended at 3463 MB: with no player online a level does not tick its block entities, so the ticker list
kept every unloaded chunk that held one. Creative Common's `IdleLevelTickerCleanupMixin` drops removed tickers every 100 ticks in a level without
players (`#33`). What is left does not grow per chunk (342 MB after a radius 1000 pregeneration, 405 after radius 2000): structure templates and
Distant Horizons' array pool, which holds soft references.

## 3. Per-mod ramps (`performance-and-server #30`, PFR-4, PFR-5)

Perf suite plan `stress` (tools/perf/suite/plans/stress.py): one flat-lab site per scene, load doubled each step and
held 2 min until a PFR-3 fault or the cap. Each step builds on fresh ground (its own site), settle 20 s, window
120 s in 30 s slices, no retry (a crash is the fault). A step faults when the server ends, the window's mean tick is
over 50 ms, two back-to-back slices are over 50 ms, or the live heap (read after a forced GC just before and just
after the window) rises by 512 MB or more (the slice heap floor follows G1's headroom and flagged cheap scenes, r1206ps);
the ramp then stops and records `ramp_stop` with the reason and the last good step (also "cap" at the top step).
Run: `perf_suite.py run stress RUN` (round 1 dropped Distant Horizons with `PERF_DROPJARS="DistantHorizons-*"`; since
`performance-and-server #33` its server generation is off and it stays in); dry print `perf_suite.py plan stress --check-ids`; ramp selftest
`tools/perf/suite/selftest/ramp_selftest.py`. About 80 steps, 3.7 h.

Each test: **STRS-NN:** run the ramp -> no fault below the cap, or the fault step and its cause recorded (report busy
mods from the step's JFR); a fault from one of our jars gets a TODO row (PFR-7).

| Test | Mod | Scene | Unit per step | Cap |
|---|---|---|---|---|
| STRS-10 | Creative Common | penned farm animals under Shocked, Brain Freeze, Magic Resistance, Wither Immunity | 64 mobs | 2048 |
| STRS-11 | Creative Compat | corpses (decay ticking) | 64 corpses | 2048 |
| STRS-12 | Creative Atmosphere | floating item entities in a water pool | 128 items | 2048 |
| STRS-13 | Creative Atmosphere | primed TNT, blasts and shrapnel in the window | 8 TNT | 512 |
| STRS-14 | Creative Delight | lit grills cooking | 64 grills | 2048 |
| STRS-15 | Creative Delight | sprinklers over wheat | 16 sprinklers | 1024 |
| STRS-16 | Creative Brewing | kegs (temperature scan) | 64 kegs | 2048 |
| STRS-17 | Creative Brewing | fermentation barrels | 64 barrels | 2048 |
| STRS-18 | Creative Engineering | fans through dragon heads over apples | 16 fans | 1024 |
| STRS-19 | Creative Flesh | infected mobs in a dark box | 16 mobs | 512 |
| STRS-20 | Create | mechanical presses on creative motors | 128 presses | 2048 |
| STRS-21 | Create | bearing contraptions | 16 contraptions | 1024 |
| STRS-22 | Immersive Engineering | conveyor loops with riding items | 128 belts | 2048 belts |
| STRS-23 | Immersive Engineering | furnace heaters on furnaces | 64 sets | 1024 |
| STRS-24 | PneumaticCraft | pressure tube plane on creative compressors | 256 tubes | 2048 |
| STRS-25 | PneumaticCraft | heat pipe plane over lava | 256 pipes | 2048 |

Not built (no command route): IE crusher and arc furnace multiblocks, IE wires, Creative Engineering's electrified
rows, Create mixers and basins.

## 4. Combinations (`performance-and-server #31`, PFR-13)

Two mods that touch the same entities or blocks, ramped together as in section 3 (both loads doubled each step, same
fault rule, JFR per step).

- [ ] **STRS-30 Create contraptions with IE conveyors:** bearing contraptions sweeping over conveyor loops with riding
  items; unit 8 contraptions and 64 belts, cap 512 belts.
- [ ] **STRS-31 Creative Delight and Creative Brewing blocks with Creative Flesh crowds:** lit grills, kegs and
  barrels inside a dark box of infected mobs; unit 32 blocks and 8 mobs, cap 256 mobs.
- [ ] **STRS-32 floating items with Create fans:** item entities floating in a water pool blown by encased fans;
  unit 128 items and 4 fans, cap 2048 items.

## 5. Round 2 (PFR-14)

Rows `performance-and-server #36` to `#39`; perf suite plan `stress2` (`tools/perf/suite/plans/stress2.py`), groups R2
(flat lab), M (normal world), K (soak). Fault rule as section 3 (PFR-3).

- [ ] **Higher caps (`#36`), STRS-11, -12, -14 to -25 again:** each ramp starts at its round 1 cap and doubles to 4x
  it (three steps); the fans, presses and furnace heater scenes are laid out as grids at these sizes (same units) so
  one forceload holds them -> each ramp's fault step and cause, or the new cap reached.
- [ ] **STRS-35 bots flying apart at horse speed:** 4 to 64 bots (doubling) start on a ring of radius 64 and fly
  straight out at 10 blocks/s into ungenerated normal-world land for the 2 min window; each step on fresh land
  20000 blocks east -> the bot count where the server faults, with chunk count, MSPT and heap per step.
- [ ] **STRS-36 bots flying apart at elytra speed:** the same at 30 blocks/s, 1 to 16 bots.
- [ ] **STRS-40 to -44 scenes new in round 2 (`#39`):** IE crushers, IE arc furnaces, IE wire networks, Creative
  Engineering electrified blocks, Create mixers over basins, ramped as section 3; each step's probe replies show the
  scene really runs (formed, powered, processing) -> fault step or cap; a probe that shows an idle scene makes the
  step INCONCLUSIVE.
- [ ] **STRS-50 to -54 soak (`#38`, PFR-21, PFR-22):** one site holds the mix (Common effects on 256 animals, 512 floating
  items, 512 grills, 512 kegs, 128 flesh mobs, 256 bearing contraptions, 512 conveyor belts, 512 pressure tubes, 256
  corpses), 4 bots parked over it and 4 shuttling 2000 blocks out and back each 30 min window; ten windows (5 h), a
  restart of the world under load (STRS-52), bots respawned and ten more windows (5 h; 1 h before PFR-22), then a
  timed `save-all flush` (STRS-54) -> no PFR-3 fault in any window, live heap after GC at the last window's end within 512 MB of the
  first window's start, the restart boots and the mix still runs after it, autosave spikes (MSPT max per 5 min
  slice) recorded.
