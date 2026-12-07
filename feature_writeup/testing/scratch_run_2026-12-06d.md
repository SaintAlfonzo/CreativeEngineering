<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-06d: r1206pr performance stress round 1 (targeted)

## 1. Targeted run r1206pr: Distant Horizons worldgen rerun, combination ramps, STRS-10 rerun

**Owner request (2026-12-06, main session executing [plan_performance.md](../plan_performance.md) round 1):** rerun
STRS-01 and STRS-04 with Distant Horizons in the jar set now that its server generation is off (PFR-9, TODO
`performance-and-server #32`, `#33`); build and ramp the combination scenes STRS-30 to -32 (`#31`, PFR-5, PFR-13);
then STRS-10 again once the main session installs the Room for Two fork jar (`#35`). Tests:
[perf_stress.md](../perf_stress.md); methods as r1206ps ([scratch_run_2026-12-06b.md](scratch_run_2026-12-06b.md)
sections 2 to 8). Perf session `r1206pr`, JFR on.

**Batches and tools:** `tools/scratch_query/batches/r1206pr/wg.qb` (r1206ps/wg.qb with STRS-01's waitlog 7200 s and a
forced-GC live heap reading at each checkpoint, `tools/scratch_query/live_heap.sh`); perf suite
`tools/perf/suite/perf_suite.py` plan `stress` (combination scenes added, see the notes). Results:
`perf/runs/r1206pr/` (wg RES `wg_res`, evidence `evidence/`), suite runs `perf/suite/runs/`.

**Jars:** `NOSWAP=1`, the installed `mods/` jars pinned by prep_srv (21 own jars, 387 jars), Distant Horizons
3.0.2-b in. Built and not installed at preflight (`jarstamp.py pending`, 23:21): backportedPowerGrid,
creativeCalendar, creativeCommon; not used.

**Boots:** see the notes.

### 1.1 Run notes

- 2026-12-06 23:21: RUNNER claimed. `qclean --old --apply` freed 9.9 GB (free 18.3 -> 28.2 GB). `check_all --fast`:
  first pass 1 FAIL `tab_indent` (1 file to convert, not this run's), second pass 1 FAIL `test_perf_hooks`
  (frames.txt, a canceled-call section); different FAIL each pass, neither in the tools this run uses; logged for the
  hand-over, run goes on. `game_jvms.sh` empty.
- 2026-12-06 23:25: perf session r1206pr open. Prep `NOSWAP=1 prep_srv.sh OUT strswg2 B`: 387 jars, 21 own pinned;
  `srv/config/DistantHorizons.toml` line 32 `enableServerGeneration = false` (PFR-9 reaches the scratch server).
- 2026-12-06 23:29: boot strswg2 pid 3957165, `Done (84.896s)`. wg.qb STRS-01 and -04 started (RES
  `perf/runs/r1206pr/wg_res`); the in-run check confirms the DH line false on the live server. Live heap after a
  forced GC at the start: 2606 MB. Chunky ETA about 2 h at 8 to 9 cps, load 5.9 (quieter than r1206ps's 13 to 28).
- 2026-12-06 23:35: combination scenes STRS-30 to -32 added to plan `stress` (tools/perf/suite/plans/stress.py, sites
  16 to 18): STRS-30 IE loops (2 per unit) with 8 bearings per unit hanging over them (motor -> bearing facing down
  -> 2 white sails one block over the belts; odd loops offset 2 in z so no two arms touch), ramp x1 to x8 (512
  belts); STRS-31 grills, kegs and barrels (32 per unit) on every other floor tile of a dark stone box with 8 flesh
  mobs per unit, x1 to x32 (256 mobs); STRS-32 floating items (128 per unit) with 4 encased fans per unit on motors
  along the pool's west rim, x1 to x16 (2048 items). `plan stress --check-ids`: 0 ids missing; ramp selftest 20/20.
- 2026-12-06 23:58: scope addition from the main session (Room for Two fork rows #1, #2, #4, #5 after the jar install;
  #3 to user_checks.md). Written while the pregen runs: new prefix `RFT-` (test_prefix_index.md), test list
  [room_for_two.md](../room_for_two.md) RFT-01 to -08, client check RFT-08 in user_checks.md, probe
  `tools/scratch_query/rft_probe.js` (/zrft: MCA marriage by FamilyTree.updatePartner, HOME, state, a pick ray from
  the bot's eyes to the drawn point then Player.interactOn, couple night tallies), batch
  `tools/scratch_query/batches/r1206pr/rft.qb` from `gen_rft.py` (lint clean). Pregen at 39 %, 17 cps.
- 2026-12-07 00:04: pregen at 30204 chunks (48 %), 17 cps. Live heap after a forced GC 3671 MB (boot 2606: +1065 MB,
  about 35 KB per generated chunk so far). Histogram `evidence/histo_mid.txt`: long[] 74 MB / 0.26 M at boot -> 636 MB /
  1.68 M (r1206ps at 71k chunks: 2.47 GB / 12.3 M), LongArrayList 1.39 M / 33 MB. Not settled: Chunky keeps a working
  set loaded. JFR `leak` (profile, path-to-gc-roots) started on pid 3957165 to name the holder, as in r1206ps.
- 2026-12-07 00:16: JFR `evidence/leak_mid.jfr` (00:04 to 00:14), `oldobj_mid.txt`: 60 OldObjectSamples, nearly all
  allocated by Distant Horizons' server LOD building (`FullDataSourceV2DTO.readBlobToDataSourceDataArrayV2` ->
  `ListUtil.clearAndSetSize` long[], `PooledZstdDecompressor`, `FullDataSourceV2.updateFromSameDetailLevel`) on its
  `DH-Update Propagator` and `Worker-Main` threads, 9 min old and still live. So with `enableServerGeneration = false`
  DH still builds and propagates LODs of every chunk Chunky generates (`[common.lodBuilding]`, real-time updates and
  sync-on-load stay on). Whether it is a backlog that drains or retention decides on STRS-04's idle reading.
- 2026-12-07 00:47: Overworld r2000 finished, 63001 chunks in 1:15:26 (mean 13.9 cps, load 6 to 9, 2 "Can't keep
  up"). Live heap after a forced GC: boot 2606 MB, after the pregen 3887 MB, after 5 min idle 3879 MB (no drain),
  `Saved the game` 00:51:29, restart `Done (5.006s)` 00:52:49, after the restart 2230 MB. Histograms: long[] 74 MB at
  boot, 636 MB mid, 867 MB after and before the restart, 28 MB after it. About 20 KB kept per generated chunk (r1206ps
  about 40 to 50 KB with server generation on), freed only by the restart: PFR-3 memory growth remains.
- 2026-12-07 00:54 to 01:12: A/B repro as r1206ps on the restarted server: r600 at 12000 0 (5929 chunks, 7:39) 2230 ->
  2606 MB (+376 MB; r1206ps with DH +400, without DH +105); a second r600 at 24000 0 (8:00) 2606 -> 2832 MB (+226 MB).
  The growth slows but does not stop. Cause stays Distant Horizons' server LOD building (leak_mid.jfr above), which
  `enableServerGeneration = false` does not turn off; logged on `performance-and-server #33` (owner decision: which
  DH server setting, or DH client-only). Server stopped 01:13, logs in `perf/runs/r1206pr/wg_srv_logs/`.

- 2026-12-07 01:13 to about 02:20: perf suite run pr1 (`--only STRS-30,STRS-31,STRS-32`), detached by the runner
  agent, which handed back at 01:4x; the main session took the run over. All three ramps reached their cap without a
  PFR-3 fault; heap floor flat at about 2.35 GB. The main session's wait for pr1 used `pgrep -f` on a string in its own
  command line and never returned (gotcha), so the run sat idle from about 02:20 to 09:52.
- 2026-12-07 09:57: Room for Two fork installed (`installToMods -PskipChecks`: the only check FAIL was tab_indent on
  another session's untracked tools/scratch_query/csw01_cmp.py); STRS-10 rerun started as perf suite run pr2.
- 2026-12-07 10:45: SQ-RFT first run (rft_res): boot clean 10.1 s; SQ-RFT-01 LOOK, -02 to -07 FAIL on probe names
  only (`[zrft] error TypeError`: Entity.getUUID unreachable on MCA villagers, whose EntityRelationship declares its
  own getUUID; KubeJS `getType()` is the id string, no `toShortString`; `level.dimension` is KubeJS's property).
  Environment fault, no verdict. Runner agent rewrote `rft_probe.js` (UUID from MCA's FamilyTree node id, Direction
  steps by hand, `getSlot(LivingEntity)` by signature, `Level.OVERWORLD`, bot moved by `tp`, maps written by hand
  since JSON.stringify prints 30.0, `zrft selftest`), gen_rft.py adds `zrft selftest rft2_0` and `@@reviewed
  2026-12-07`; lint clean. Second run to perf/runs/r1206pr/rft_res2.
- 2026-12-07 10:46 to 11:07 (runner agent): rft_res2. Boot 1 (10:46, Done 10.4 s): selftest shows every route
  resolving; the pick aim (bed top + 0.1) sat under the box, in the mattress, and a changed probe is not recopied by
  qrun (copied by hand, `/reload`); players' Brain has no HOME (state errored on bots). Probe fixed (aim at the drawn
  body, bed + 0.6875 + 0.25; bot `tp` with decimals, since `tp 9` centers to 9.5; no HOME read on players); earlier
  tries kept in `rft_res2/try2/`. Boot 2 (10:56, fresh prep, Done 11.5 s): full batch, PASS 3, FAIL 3, LOOK 3.
  BF-FIX SQ-RFT-07: lying down sets the bot's spawn to that bed (vanilla startSleepInBed; `data get entity rbot7
  SpawnX` = 130 after night 2) and the spouse slept on from night 1, so night 2 read its sleeping bed -> gen_rft.py
  sets `spawnpoint rbot7 70` after each lie-down and wakes the spouse with a 400-tick day; rerun PASS (night 1
  tonight=100, night 2 tonight=70, spouse asleep in each). Product FAIL SQ-RFT-02, -03: a click wakes no MCA
  villager (VillagerEntityMCA.mobInteract never calls Villager.mobInteract, where the fork's wake hook sits): new row
  `room-for-two-fork #6`. Server stopped 11:07, log in `rft_res2/server.log`; game_jvms.sh empty.

- 2026-12-07 11:40: perf session r1206pr stopped and reported: perf/sessions/r1206pr/summary.md.

- 2026-12-07 11:17: room-for-two-fork #6 fix (MCA villager interact hook) installed 11:09; rerun SQ-RFT-01 to -03 on a fresh server (rft_res3): all PASS, woke 9/9 and 6/6.

- 2026-12-07 12:51 (r1207rft): room-for-two-fork #7 (bed cap) installed 12:03; SQ-RFT-01, -09 on a fresh server (rft_res4): -09 FAIL; hand-run with a state read after each click (evidence/rft09_handrun.txt): first bot never lies down, second lies down, third's click wakes the second; finding `room-for-two-fork #8`. Server handed to the round 2 session after this.

- 2026-12-07 13:12 to 13:20 (r1207rft, server lent by the round 2 session): debug build of room-for-two-fork #8 installed; SQ-RFT-09 with its own gamerules and -Droomfortwo.debugSleep=true (rft_res5): PASS. rft_res4's FAIL was the row's missing night gamerules (test fault); #8 closed.

### 1.2 Verdicts

| ID | Result | Evidence |
|---|---|---|
| SQ-STRS-01 | FAIL (memory) | Overworld r2000 63001 chunks in 1:15:26 (within 90 min), no crash or OOM, mean tick 0.64 ms idle after; live heap 2606 -> 3887 MB, about 20 KB per chunk held by Distant Horizons' server LOD building (`performance-and-server #33`) |
| SQ-STRS-04 | FAIL (memory) | save 00:51:29, restart Done 5.0 s; live heap 3879 MB before the restart vs 2230 MB after; A/B r600: +376 MB then +226 MB per 5929 chunks |
| STRS-30 | PASS (cap) | Create contraptions over IE conveyors, x8 = cap: mean 6.81 ms, max 10.67 ms, 193 entities, heap floor 2344 MB |
| STRS-31 | PASS (cap) | Creative Delight and Creative Brewing blocks with Creative Flesh crowds, x32 = cap (256 mobs): mean 13.28 ms, single spikes to 120 ms, no minute over 50 ms |
| STRS-32 | PASS (cap), at the limit | floating items with Create fans, x16 = cap (2048 items): mean 49.22 ms, 438 ticks over 50 ms; x8 mean 23.27 ms. The cap sits at the fault line: item entities scale linearly (about 24 ms per 1000 floating items); round 2 `#36` finds the real limit |
| STRS-10 | PASS (rerun with the Room for Two fork) | perf suite pr2: x16 (1616 entities) mean 31.89 ms (r1206ps 58.3 ms, FAULT); Room for Two's getExpandedSleepingBox (34.95 ms, 54.7 %) gone from the profile; fault now at x32 (3391 entities, mean 68.83 ms: Mob AI, sheep, item entities, Immersive Portals' collision redirect 9.67 ms at x16); evidence perf/runs/r1206pr/evidence/strs10_x16_fork.md |
| SQ-RFT-01 | PASS | rft_res2: only roomForTwo-0.2.0-ce-19.2-01.jar in mods/, roomfortwo-forge count 0; `Initialising RoomForTwo`, no fork mixin error; Done 11.5 s |
| SQ-RFT-02 | FAIL (product) | pick ray hits all 9 first sleepers on their drawn side (slots -2:5, 0:3, 1:1, so face-up and both sides), click returns PASS, woke 0 of 9: MCA's mobInteract skips the fork's wake hook (`room-for-two-fork #6`) |
| SQ-RFT-03 | FAIL (product) | married pairs: each bed holds slots 0 and 1, hit 6 of 6, woke 0 of 6 (same cause, `#6`) |
| SQ-RFT-04 | PASS | rbot4 on an unrelated villager's bed: villager sleeping=false bed=none after the click, rbot4 sleeping=false |
| SQ-RFT-05 | PASS | rbot5m (married) and rbot5g (engaged) asleep in their villager's bed on slot 0, villager on slot 1, both still asleep |
| SQ-RFT-06 | PASS | 30 nights: both asleep 30, CouplePlan match 30, mismatch 0, apart 8 (27 %, plan's own expApart 8; n=30 at p 0.2: mean 6, sd 2.2) |
| SQ-RFT-07 | PASS (after BF-FIX) | night 1: rbot7 at 100 (30 from the spawn bed 70), spouse tonight=100 and asleep there; night 2: rbot7 at 130 (60 away), tonight=70 and asleep there (PFR-16) |
| SQ-RFT-02 | PASS (rerun after `room-for-two-fork #6`) | rft_res3: pickall n=9 hit=9 woke=9 |
| SQ-RFT-03 | PASS (rerun after `room-for-two-fork #6`) | rft_res3: pickall n=6 hit=6 woke=6 |
| SQ-RFT-09 | FAIL (product, `room-for-two-fork #8`) | rft_res4: rbot9a, -b not asleep, villager not refused; hand-run: third click woke the second sleeper |
| SQ-RFT-09 | PASS (rerun, rft_res5) | debug lines: rbot9a FREE slot 0, rbot9b JOIN slot 1, rbot9c FULL, villager refused; no stray wake |
