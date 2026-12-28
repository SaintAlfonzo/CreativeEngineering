<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Distant Horizons threads and generation: test plan (2026-12-27)

**Type:** plan ([layout.md](todo/layout.md) type b). Pinned, high priority, for 1.4.0 (owner, 2026-12-27): not run, it starts when the owner asks for the
run. Listed in [plan_performance.md](plan_performance.md).
Rows: `python3 tools/todo.py find --plan plan_dh_threads.md --open`. Earlier numbers: [perf.md](perf.md) 21.1 (run r1227dh, 3 threads).

Questions: how many threads should the pack give Distant Horizons 3.4.1 (`numberOfThreads`), and which generator plan (`generatorPlan`)?

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| DHR-1 | "queue a dh testing plan for 1/2/3 threads and generation using the full pack loaded" | This plan (`performance-and-server #65`) | 2026-12-27 | chat 2026-12-27 |
| DHR-2 | "for now use 2 generator threads" | `numberOfThreads = 2` until the numbers are in (3 before) | 2026-12-27 | chat 2026-12-27 |
| DHR-3 | "also add rows for the crashes" | `performance-and-server #66` (garbage collector), `#67` (SQLite) | 2026-12-27 | chat 2026-12-27 |
| DHR-4 | "pin this plan as a high priority 1.4.0 perf item" | `#65` is Pinned until the owner asks for the run; `#65` to `#67` are high priority, version 1.4.0 | 2026-12-27 | chat 2026-12-27 |

## Setup, the same for every run

- Capture client with every jar of `mods/` (427 on 2026-12-27), the installed Distant Horizons jar and Creative Compat with all its hooks.
- `config/DistantHorizons.toml` as shipped: plant models, block models and cloud layers on, 64-chunk radius. Only the tested key changes.
- 6 GB heap, 8-chunk render distance, frame limit off, spectator, noon, fixed weather, no mob spawning.
- A fresh copy of `perf/runs/r1227dh/world_base` (seed 8675309) each time, at unexplored land. The world is generated inside the client
  (singleplayer): a dedicated server has generation off in this pack, so it is not part of this plan.
- One client at a time, nothing else running, laptop on mains power. 8 minutes of filling, then four standing views and a flight.

## Runs

Commands from the repo root; `D` is `perf/runs/<run id>`.

```
python3 tools/perf/dh_bench.py run D/<arm> --world-src perf/runs/r1227dh/world_base --toml config/DistantHorizons.toml --set <key>=<value>
```

| Order | Arm | `--set` | Test |
|---|---|---|---|
| 1, 6 | `t2a`, `t2b` | `numberOfThreads=2` | CQ-DHT-01 |
| 2, 5 | `t1a`, `t1b` | `numberOfThreads=1` | CQ-DHT-01 |
| 3, 4 | `t3a`, `t3b` | `numberOfThreads=3` | CQ-DHT-01 |
| 7 | `gnone` | `'generatorPlan="DISABLED"'` | CQ-DHT-02 |
| 8 | `gsurface` | `'generatorPlan="SURFACE_ONLY"'` | CQ-DHT-02 |
| 9 | `gchunks` | `'generatorPlan="CHUNKS_ONLY"'` | CQ-DHT-02 |

- The thread arms run twice in mirrored order, so a laptop that warms up does not favor one count.
- The generator arms use 2 threads and compare with `t2a` and `t2b` (`SURFACE_THEN_CHUNKS`). `gnone` is the frame rate without generation.
- About 15 minutes a run (r1227dh), so about 2 h 15 min for nine, plus reruns.

## What is recorded

| Number | Why | State |
|---|---|---|
| Sections in view after 1, 2, 4 and 8 min | how fast the view fills | in `summary.json` |
| Sections in full detail after 8 min | the rough pass fills the view in minutes at 3 threads; the threads should show here | **to add**: from `ColumnGenerationStep`; check it against r1227dh (about 420 in `newplain1`) |
| Frame rate while filling (median, slowest tenth) | what a player feels in new land | in `summary.json` (`cold.fps`) |
| Server tick time while filling and in flight | singleplayer shares the processor with the generator | **to add**: `forge tps` once a minute |
| Frame rate standing (4 views) and in flight | the cost of drawing, apart from generation | in `summary.json` |
| Processor time, memory, live heap | load on small machines | in `summary.json` |
| Crash log of a client that died | `#66`, `#67` | **to add**: copy `hs_err_pid*.log` into the arm's folder; the arm counts as crashed, not as measured |

## Choosing (proposal, the owner rules)

- **Threads:** the lowest count, unless one more thread gives at least 25 % more full-detail sections after 8 min and costs under 5 % of the
  slowest-tenth frame rate and under 5 ms of tick time. A difference smaller than the gap between the two runs of one count is no difference.
- **Generator plan:** `SURFACE_THEN_CHUNKS` stays unless its full-detail count or frame rate is clearly worse than `CHUNKS_ONLY`.
- The computer is a 6-core Ryzen 5 5600H; players with fewer cores feel each thread more.

## Crashes during the run

- **`#66`, garbage collector:** two of the r1227dh clients died this way. If it happens again, note the arm and time, rerun the arm once and go on.
  After the nine runs, if it came back: `t2` without the flight recording, then `t2` with generation off, to see which one stops it. That needs a
  switch in `run_captures.py` to leave the recording out. No crash in nine runs does not close the row.
- **`#67`, SQLite:** passes when all nine runs finish without it, since the benchmark now reads a copy of the database.

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `performance-and-server #65`: the three "to add" items in `tools/perf/dh_bench.py`, and an arms script | agent | no | not run | none |
| 2 | `#65`: the nine runs; watch `#66` and `#67` | agent | - | not run | the owner's go |
| 3 | `#66`: the narrowing runs, only if it came back | agent | no | not run | step 2 |
| 4 | Table in [perf.md](perf.md) 21.3, question to the owner, then set the values in `config/` and `configs_edited/` | agent, owner | no | not run | step 2 |

## Running changes

- 2026-12-27: plan written; `numberOfThreads` 3 -> 2 in `config/DistantHorizons.toml` and `configs_edited/root_config/`.
