<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Performance stress plan (2026-12-05)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record for stress and performance testing (owner marked
it urgent). Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_performance.md --open`. Open decisions:
[plan_performance_decisions.md](plan_performance_decisions.md). Earlier perf work and tools: [perf.md](perf.md),
`pack/server #32` (resource pack stress).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| PFR-1 | "dev instance and scratch testing, scratch isolation tests with performance pushed to extremes to find faults. then combinations of mods pushed to extremes" | Order: isolation per mod first, then combinations, then world generation stress | 2026-12-05 | scratchpad 2026-12-05 |
| PFR-2 | "generating worlds in dev instance to stress test certain loading/performance/generation" | World generation stress runs in the dev instance | 2026-12-05 | scratchpad 2026-12-05 |
| PFR-3 (D1) | what counts as a fault | A crash, a hang, average server tick over 50 ms for a minute, or memory that keeps growing; each run records tick time, memory and log errors | 2026-12-06 | AskUserQuestion 2026-12-06 |
| PFR-4 (D2) | which mods first | Pack jars first (Common, Compat, Delight, Brewing, Engineering, Flesh), then Create, Immersive Engineering, PneumaticCraft, worldgen mods | 2026-12-06 | AskUserQuestion 2026-12-06 |
| PFR-5 | how hard per mod | Ramp to fault: load doubles each step (machines, entities, contraptions, bots), each step held 2 min, until a PFR-3 fault or a cap; about 20 min per mod | 2026-12-06 | AskUserQuestion 2026-12-06 |
| PFR-6 | world generation stress | Headless server from the dev instance's mods and config; Chunky pregen radius 2000 in the Overworld, 500 in the Nether and End; records chunks per second, tick, memory | 2026-12-06 | AskUserQuestion 2026-12-06 |
| PFR-7 | a product fault found | Evidence plus a TODO row, run goes on; a fault that hides or confounds later faults goes to the build agent to fix | 2026-12-06 | AskUserQuestion 2026-12-06 |
| PFR-8 | sharing the scratch server | Runs alongside the build session ("Cold sweat plan decisions"); it messages this session to reserve the server, this session stops at a row boundary and releases RUNNER.md, then reclaims it when told | 2026-12-06 | AskUserQuestion 2026-12-06 |
| PFR-9 | "distant horizions server generation will be off in this pack" | Distant Horizons `enableServerGeneration = false` in the pack config; real-time updates unchanged | 2026-12-06 | chat 2026-12-06 |
| PFR-10 | "build/configure a fix for roomfortwo that removed the collision check when not needed" | In-tree fork of Room for Two (MIT); the sleeping-hitbox change runs for villagers only, other entities pay nothing | 2026-12-06 | chat, AskUserQuestion 2026-12-06 |
| PFR-11 | "sleeping in a bed as the first occupant randomly choses left side, right side, or facing up" | First sleeper random left, right or face-up; the second takes the side nearer where they clicked, a face-up sleeper rolls to the other side and stays there when the second leaves; players and villagers alike | 2026-12-06 | chat, AskUserQuestion 2026-12-06 |
| PFR-12 | "a villager wont get in bed with a player unless they have a relationship through mca" | Players and villagers share a bed only when married or engaged (MCA), both ways; a player trying an unrelated villager's bed kicks the villager out. A spouse sleeps in the player's spawn bed by default and joins the player in another bed nearby; villager couples each keep a bed and pick one of the two a night, with a chance to sleep apart (D3) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| PFR-13 | "the combinations look good" | Combinations: Create contraptions with IE conveyors; Creative Delight and Creative Brewing blocks with crowded Creative Flesh mobs; floating items with Create fans | 2026-12-06 | chat 2026-12-06 |
| PFR-14 | "expand it for a round 2 with further stress testing" | Round 2: higher caps (4x), moving bots, a long soak, and the scenes round 1 could not build | 2026-12-06 | AskUserQuestion 2026-12-06 |
| PFR-15 (D3) | couples' chance to sleep apart | 20 % a night, villager couples only; a player's spouse always follows the player's bed rule | 2026-12-06 | AskUserQuestion 2026-12-06 |
| PFR-16 | "joins the player in another bed nearby" | Nearby = within 48 blocks of the spouse's spawn-bed; farther, the spouse stays in the spawn bed | 2026-12-06 | AskUserQuestion 2026-12-06 |
| PFR-17 | session scope | Session of 2026-12-06 runs round 1 only (steps 1 to 5); round 2 waits for a later session; soak length pinned (D4) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| PFR-18 (D5, D6, D7, D10) | "the rest of the defaults are good" | As built: the second sleeper's clickable box on its drawn side; couples never share beds over 48 blocks apart and never use a spawn bed over 128 blocks from the spouse's own bed; a second sleeper who clicks the taken side gets the free side; the spawn bed is wherever the spawn is now | 2026-12-07 | chat 2026-12-07 |
| PFR-19 (D8) | "limit sleepers to 2" | A bed holds at most two sleepers; a third is refused | 2026-12-07 | chat 2026-12-07 |
| PFR-20 (D9) | "disable the server side detail building for dh" | Distant Horizons' server-side LOD building is off in the pack config as well (with server generation, PFR-9); STRS-01 and -04 rerun | 2026-12-07 | chat 2026-12-07 |
| PFR-21 (D4) | soak length | 6 h of mixed load, restart under load at 5 h; round 2 runs all four steps in plan order this session | 2026-12-07 | AskUserQuestion 2026-12-07 |
| PFR-22 | "extend the soak by 4 hours" | The soak runs 10 h: the restart stays at 5 h, followed by ten 30 min windows (5 h, was 1 h); the running r2k picks them up through a runner resume that adopts the live server (no extra restart) | 2026-12-08 | chat 2026-12-08 |

## Order

Round 1 (isolation, combinations, worldgen):

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `performance-and-server #30` | agent | ramp plan built (perf suite plan `stress`) | run 2026-12-06: 14 PASS, 1 FAIL (third-party), 1 INCONCLUSIVE; STRS-10 rerun PASS 2026-12-07 (r1206pr) | STRS-13 shrapnel probe |
| 2 | `performance-and-server #31` | agent | scenes in perf suite plan `stress` | run 2026-12-07 (r1206pr): STRS-30 to -32 PASS at cap; STRS-32 at the fault line | none |
| 3 | `performance-and-server #32`, `#33` | agent | batch r1206pr/wg.qb; config changed (PFR-9) | rerun 2026-12-07 (r1206pr): STRS-01, -04 FAIL (heap, about 20 KB per chunk, Distant Horizons server LOD building) | D9 |
| 4 | `room-for-two-fork #1`, `#2`, `#6`, then `performance-and-server #35` | agent | yes, installed 2026-12-07 | SQ-RFT-01 to -03 PASS; STRS-10 PASS, `#35` closed | D5 |
| 5 | `room-for-two-fork #3`, `#4`, `#5` | agent | yes, installed 2026-12-07 | SQ-RFT-04 to -07 PASS; RFT-08 (#3 client look) in user_checks.md | D6, D7, D8, D10 |

Round 2 (PFR-14), after round 1 steps 1 to 4:

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 6 | `performance-and-server #36` | agent | perf suite plan `stress2` group R2 | run 2026-12-07 (r2a): 4 ramps fault before 4x (STRS-11, -12, -19, -23), 10 reach 4x | none |
| 7 | `performance-and-server #37` | agent | plan `stress2` group M | run 2026-12-07 (r2m, r2m1): STRS-35 fault at 4 bots, STRS-36 at 1; chunk waits, `performance-and-server #40` | #40 |
| 8 | `performance-and-server #39` | agent | plan `stress2` STRS-40 to -44 | run 2026-12-07 (r2b, r2b2): all five at cap, probes show them working | none |
| 9 | `performance-and-server #38` | agent | plan `stress2` group K | run 2026-12-07 to -08 (r2k, 10 h, PFR-22): PASS, no fault in 20 windows, live heap flat, restart and save clean | none |

## Running changes

- 2026-12-05: plan made from the scratchpad's urgent performance note (owner request). Nothing built.
- 2026-12-06: D1 and D2 ruled (PFR-3, PFR-4); decisions doc empty and kept.
- 2026-12-06: rulings PFR-5 to PFR-8; tests STRS- in [perf_stress.md](perf_stress.md); worldgen run r1206ps found Distant
  Horizons' server generation keeping heap per generated chunk (`performance-and-server #33`); ramps started without it.
- 2026-12-06: per-mod ramps STRS-10 to -25 run (r1206ps, perf suite st1, st1q quiet, st1r): results in
  [scratch_run_2026-12-06b.md](testing/scratch_run_2026-12-06b.md) 8; findings `performance-and-server #34` (install
  wrote through a running server's jar, fixed by the build session) and `#35` (Room for Two in crowds).
- 2026-12-06: rulings PFR-9 to PFR-14 (chat and AskUserQuestion): Distant Horizons server generation off, Room for Two
  fork with sleep positions and MCA couples (family `room-for-two-fork`), combinations designed, round 2 added; D3 open.
- 2026-12-06: D3 ruled (PFR-15), spouse radius (PFR-16), round 1 only this session (PFR-17); D4 soak length opened, pinned for a later session.
- 2026-12-07: round 1 run r1206pr ([scratch_run_2026-12-06d.md](testing/scratch_run_2026-12-06d.md) 1): Room for Two fork built and installed (`room-for-two-fork #1` to `#6`), STRS-10 fixed, combinations pass, Distant Horizons heap still grows (D9); decisions D5 to D10 open. Round 1 done except the owner's decisions and RFT-08; no changelog bullet until the plan finishes.
- 2026-12-07: D5 to D10 ruled (PFR-18 to PFR-20): bed capped at two, Distant Horizons server LOD building off; D4 still pinned.
- 2026-12-07: round 2 started: D4 ruled (PFR-21); runs after the round 1 session's Room for Two cap run (PFR-8 order).
- 2026-12-08: soak extended to 10 h (PFR-22); round 2 run r2 done ([scratch_run_2026-12-07.md](testing/scratch_run_2026-12-07.md) 1): steps 6 to 9 run, rows `#36` to `#39` in Testing; `#40` (chunk waits) open.
- 2026-12-08: findings and next open items written up (sections below); decisions D11 and D12 opened.
- 2026-12-24: D11 and D12 closed as settled by later work (plan_1.4.0_setup A5, agent record, not an owner ruling). D11, option A: the fix
  mixins of `performance-and-server #40` took STRS-35 at 4 players from 74.8 to 19.2 ms mean tick (Complete 2026-12-17). D12, option A:
  SQ-STRS-01 and SQ-STRS-04 PASS in r1224w2s after `performance-and-server #33`; the four early ramp faults stay recorded ceilings.

## Findings (2026-12-08)

Rounds 1 and 2 are run. Detail and numbers: [scratch_run_2026-12-06d.md](testing/scratch_run_2026-12-06d.md) 1 (round
1), [scratch_run_2026-12-07.md](testing/scratch_run_2026-12-07.md) 1 (round 2), [perf_stress.md](perf_stress.md).

**Round 1**

- Room for Two was the one product fault of the isolation ramps (STRS-10): its `Entity.getBoundingBox` hook took 34.95 ms
  (54.7 %) of the tick at x16. The in-tree fork (`room-for-two-fork`) overrides the hitbox on villagers only: x16 is now
  31.89 ms (was 58.3) and the fault moves to x32. `performance-and-server #35` closed.
- Fork behavior as built (PFR-11 to -16, -18, -19): first sleeper random side, second takes the clicked side, only
  married or engaged pairs share, villager couples apart 20 % of nights, at most two per bed. SQ-RFT-01 to -09 PASS on
  the server tier. Two fork bugs found and fixed on the way: right-clicking a sleeping MCA villager did not wake it
  (`room-for-two-fork #6`), and a third sleeper test that failed because the row lacked night gamerules (`#8`, a test
  fault, no product change).
- Combinations (`#31`): STRS-30 and -31 PASS at cap (6.81 and 13.28 ms); STRS-32 PASS at cap but on the fault line
  (49.22 ms, 2048 floating items).
- World generation (`#32`, `#33`): Distant Horizons server generation off (PFR-9) still leaves about 20 KB of heap per
  generated chunk (STRS-01 and -04 FAIL on heap); JFR old-object samples point at its server LOD building. PFR-20 turned
  that off in `config/DistantHorizons.toml` and `configs_edited/`; **not yet re-measured** (owner canceled the rerun
  on 2026-12-07 to give round 2 the server).
- Install wrote through a running server's jar and crashed it (`#34`), fixed by the build session.

**Round 2** (r2, 2026-12-07 to -08)

- Higher caps (`#36`): ten ramps reach 4x their round 1 cap with flat live heap. Four fault first: STRS-11 corpses (Creative
  Compat) at x128 (65.2 ms, last good x64 33.2), STRS-12 floating items in water (Creative Elements) at x32 (57.2, x16
  30.6), STRS-19 infected mobs (Creative Flesh) at x128 (74.7, x64 37.6), STRS-23 furnace heaters (Immersive Engineering)
  at x64 (90.2, x32 47.0). These are ceilings, not bugs; no row opened (PFR-7 asks for one only where a fix is wanted, see D12).
- Moving bots (`#37`): STRS-35 faults at 4 bots (80.8 ms, a 6.0 s tick, +420 MB live heap; last good x2), STRS-36 at 1 bot
  at elytra speed (55.6 ms, 3.2 s tick). JFR: 60 % of the tick is the server thread waiting on chunk generation, inside
  Immersive Portals' collision redirect and Cloud Storage's sky mob spawner. Row `performance-and-server #40` (Bug).
- New scenes (`#39`): STRS-40 to -44 all reach cap and produce (crushers x32, arc furnaces x32, wire networks x16,
  electrified rows x16, mixers x16 at 32 RPM; 16 RPM is under Create's mixer minimum, a scene fault fixed in the batch).
- Soak (`#38`, 10 h by PFR-22): PASS. 20 windows at 23.5 to 24.2 ms, live heap 2520 -> 2463 MB (flat), restart under
  load at 5 h clean (boot 70.1 s), `save-all flush` 0.4 s.

## Next open items

| # | Item | Owner of next step | Needs |
|---|---|---|---|
| 1 | Chunk waits on player movement (`performance-and-server #40`, third-party mixins) | owner | D11 |
| 2 | Done 2026-12-24 (r1224w2s): STRS-01 and -04 rerun, both PASS (`performance-and-server #32`, `#33`) | none | none |
| 3 | RFT-08: sleep positions seen in a client ([user_checks.md](testing/user_checks.md)) | owner | in game |
| 4 | Room for Two fork rows `#1` to `#5`, `#7` in Testing; close when RFT-08 passes | agent | item 3 |
| 5 | STRS-13 shrapnel probe (round 1 INCONCLUSIVE) and STRS-43 pylons (scene has none) | agent | none |
| 6 | Four ramps that fault before 4x (STRS-11, -12, -19, -23): decide whether any is worth a fix | owner | D12 |
| 7 | Plan finish: writeups, test lists, one changelog bullet, rows `#30` to `#39` to Complete | agent | items 1 to 4 |
| 8 | Pinned 2026-12-27, needs a scene or a jar first: TNT shrapnel (STRS-13, item 5), leaf growth gain (SQ-IWF-05), mob cap gain (SQ-MCL-06), armored mobs (`pack/server #34`). Distant Horizons 3.4.1 left this list 2026-12-27 (`performance-and-server #49`) | agent | setup |
| 9 | Pinned 2026-12-27, no working scene yet: iron farm, Ore Excavation packets to a client, Minecraft Comes Alive's own buildings, fruit trees and vines | agent | scenes |
| 10 | Pinned 2026-12-27, high priority for 1.4.0: Distant Horizons threads and generator plans, full pack, nine client runs of about 15 min ([plan_dh_threads.md](plan_dh_threads.md), `performance-and-server #65` to `#67`) | agent | the owner's go |

Not in this plan: the round 1 third-party FAIL (step 1) is recorded in the run doc; the swap-scan stall is `performance-and-server #19`.
