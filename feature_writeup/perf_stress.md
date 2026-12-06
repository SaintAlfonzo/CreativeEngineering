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

## 3. Per-mod ramps (`performance-and-server #30`, PFR-4, PFR-5)

Perf suite plan `stress` (tools/perf/suite/plans/stress.py): one flat-lab site per scene, load doubled each step and
held 2 min until a PFR-3 fault or the cap. Each step builds on fresh ground (its own site), settle 20 s, window
120 s in 30 s slices, no retry (a crash is the fault). A step faults when the server ends, the window's mean tick is
over 50 ms, two back-to-back slices are over 50 ms, or the live heap (read after a forced GC just before and just
after the window) rises by 512 MB or more (the slice heap floor follows G1's headroom and flagged cheap scenes, r1206ps);
the ramp then stops and records `ramp_stop` with the reason and the last good step (also "cap" at the top step).
Run: `PERF_DROPJARS="DistantHorizons-*" perf_suite.py run stress RUN` (Distant Horizons out until
`performance-and-server #33` is decided); dry print `perf_suite.py plan stress --check-ids`; ramp selftest
`tools/perf/suite/selftest/ramp_selftest.py`. About 80 steps, 3.7 h.

Each test: **STRS-NN:** run the ramp -> no fault below the cap, or the fault step and its cause recorded (report busy
mods from the step's JFR); a fault from one of our jars gets a TODO row (PFR-7).

| Test | Mod | Scene | Unit per step | Cap |
|---|---|---|---|---|
| STRS-10 | Creative Common | penned farm animals under Shocked, Brain Freeze, Magic Resistance, Wither Immunity | 64 mobs | 2048 |
| STRS-11 | Creative Compat | corpses (decay ticking) | 64 corpses | 2048 |
| STRS-12 | Creative Elements | floating item entities in a water pool | 128 items | 2048 |
| STRS-13 | Creative Elements | primed TNT, blasts and shrapnel in the window | 8 TNT | 512 |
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

## 4. Combinations (`performance-and-server #31`)

After section 3. Not designed yet.
