<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-17, batch-fault repair run (r1217bf)

Owner request 2026-12-17: repair, then run, three groups of server scratch rows as one run: `bf_rewrite` (last result
BATCH-FAULT, row text not reviewed since), `bf_rerun` (last BATCH-FAULT, row rewritten after it) and `never`
(runnable, no verdict ever). Fix simple batch faults in-run (run default 11), run unattended. Results: `perf/runs/r1217bf*/`.

## 1. Scope

- Ids from one `qtriage.py --json` run (2026-12-17 22:55): `tools/scratch_query/batches/r1217bf/ids_bf_rewrite.txt`,
  `ids_bf_rerun.txt`, `ids_never.txt` (16, 11, 21); the scope list is `tools/scratch_query/batches/r1217bf/scope.txt`.
- Taken: 34 rows. bf_rewrite 14 (SQ-EF-08 and SQ-PS15B-11 left out, section 4 and run notes 23:00); bf_rerun 3 (SQ-EFB-16, SQ-IMS-03, SQ-SHB-06);
  never 17 (SQ-MELT-P2, SQ-PS15-16c, SQ-PS15B-14, -16, -18, -19, SQ-CAT-07, SQ-SCAT-06b, SQ-SHB-11, SQ-WG30-B02, -B03,
  -B04, -C02, -C04, -D02, -E01, -E02).
- Not taken: the 12 CQ-* ids in these buckets (CQ-RPI-08, -13, -25, -37, -38, -83, -85, -87 in bf_rerun; CQ-PWG-05,
  CQ-SINK-08, -09, CQ-TT-03 in never). They are `@client false` server rows, but the request leaves CQ-* ids out;
  narrowest reading taken. The jar_changed and stale backlog is not touched.
- WG30.qb row headers have no `|`, so the 2026-10-30 result text is part of each parsed id; verdicts are filed under
  those long ids, so the headers stay as they are (a short id selects nothing with `--rows`).

## 2. Jars

Built, not installed at the start (`jarstamp.py pending`, 22:57); prep_srv.sh swaps these in, so the run tests them:

| Jar | Installed | Build |
|---|---|---|
| backportedPowerGrid | 0.6.2-ce-19.2-20+a223fb58e.2612171609 | 0.6.2-ce-19.2-20+6e7e8f76b.2612172131 |
| creativeCommon | 1.3.0+5388a9fbe.2612171849 | 1.3.0+6e7e8f76b.2612172131 |
| creativeCompat | 1.1.0+e9096362e.dirty-ce4b67.2612172111 | 1.1.0+6e7e8f76b.2612172131 |
| creativeLoot | 1.0.0+cbe7e4bc7.2612170300 | 1.0.0+782f5aa91.2612171116 |

## 3. Preflight

- `check_all.py --fast`: 87 run, 0 failed (one KNOWN, texture_rows).
- Disk: `qclean.py --old --apply --need 25` freed 6.2 GB (18.8 -> 25.0 GB).
- Performance recording: skipped (targeted repair run, run default 4); session `r1213b` is still open from an earlier run and is left alone.
- Pre-screen (`qprescreen.py --plan-json`, 36 rows in 21 steps): 0 likely, 12 risk, 7 stale. Risk findings checked by
  hand: the dead ids are entity types the dumps do not list (`farmingforblockheads:courier`, `shipping_crate`), a
  Creative Atmosphere entity newer than the dump (`creativeatmosphere:falling_layer`), a feature id
  (`minecraft:amethyst_geode`) and structure ids; the cfgedit rows (SQ-MELT-P2, SQ-PS15B-14, -16, SQ-SHB-06) rely on
  Creative Common's watcher, which logs `[creativecommon] creativeatmosphere-common.toml reloaded` (23 hits in the
  r1216 rows). Stale rows read and marked `@reviewed 2026-12-17`: SQ-SHB-06 (2026-12-13 donor-folder commits only),
  SQ-SHB-11 (2026-12-05 ISO-date edit only), SQ-IMS-03 (pack merge count 4 -> 8; the row's regex takes any count),
  SQ-MELT-P2 (Elements -> Atmosphere rename; the row already uses `creativeatmosphere-common.toml [melting]`).

## 4. Phase A repair (offline)

Each bf_rewrite row: last verdict read, cause proven, steps rewritten to the documented behavior, `qrun.py lint FILE
--rows ID` clean, `@reviewed 2026-12-17`.

| ID | Outcome | Cause | Fix |
|---|---|---|---|
| SQ-EFB-14 | fixed | the forceload box 6600 blocks out generates on the server thread; a fixed `sleep 20` ended with the probe commands still queued, the server was killed at the step end (r1212Lr s13 console.log) | waits on the forceload reply (900 s), then on the `verb=under` and `verb=state` lines |
| SQ-FSD-05 | already fixed | r1216t slept 150 s, the 204-chunk box needed about 195 s ("That position is not loaded") | `sleep 330` landed in 5e0b5922d after that run; `@reviewed` only |
| SQ-FSD-02 | already fixed | r1216t ran the old warning text and the old donor folder | new warning text and `upstream/` prep landed after the run; `@reviewed` only |
| SQ-PSM-04 | already fixed | r1216t center probe read y 235, above the camp (y 223 to 232) | the row already steps down y-3 to y-12; `@reviewed` only |
| SQ-TER-06 | already fixed | r1201d sample had no geode (every count 0) | rewritten 2026-12-04 to `place feature minecraft:amethyst_geode`, never run since; `@reviewed` only |
| SQ-WG30-C01 | already fixed | r1204g1 `head -12` cut the report weights | the row anchors on the member table rows now; `@reviewed` only |
| SQ-WG30-E03 | already fixed | the solver cache hit hid the `override minecraft:the_end` line | the row deletes `biome_layout_cache.json.gz` and restarts first; `@reviewed` only |
| SQ-EF-08 | not simple, left out | no reply to the forceloads or the 4 `place structure` commands and no beach-chunk lines; the r1210ur srv logs are pruned, and this is the row's second fault (scratch_run_2026-12-10.md, 12:02: "hand-driven check needed") | none; needs a hand-driven run with the server log kept |

## 5. Run notes

- 2026-12-17 22:50 session role impl; RUNNER.md idle; no game JVM.
- 23:00 Phase A done (section 4). Also left out: SQ-PS15B-11, not simple: its numbers predate the deep-snow rework
  (blockrunner #24 to #31, 2026-12-06); bare feet on 5 layers now read -0.094 at y -59.75 (row: -0.343, y -60), sneaking
  in boots -0.141; blockrunner.md BR-99 documents 2, 8 and 16 layers only, so the 5-layer values are an owner or doc
  decision. Rows checked and set `@reviewed 2026-12-17` with no step change: SQ-ROLL-11 (fixed 2026-12-08, not rerun),
  SQ-FCK-15 (`randomTickSpeed 0` already in), SQ-VNG-01 (latest verdict PASS r1130w2r5; qtriage reads the run doc's date,
  so r1130w2's later-dated BATCH-FAULT wins: tool quirk), SQ-FGD-14 (fixed-biome `zztest` dimensions since 2026-12-12),
  SQ-TD-04 (fixed 2026-12-04), SQ-EFB-16 (structure_tuning.md changes since 2026-12-04 do not touch earth fill).
  Steps changed: SQ-MDP-17 (donor warning text and folder follow `DonorJars.java` and the one `upstream/` folder of
  2026-12-13), SQ-HT-03 (regeneration expect anchored on `"minecraft:regeneration"`), SQ-EFB-14 (section 4).
- 23:05 `qrehearse.py`: 11 short rows that never passed or last faulted go first as drive r1217bfreh (9 steps); the
  other 23 rows follow as drive r1217bf. RUNNER.md claimed 23:06; `resource_watch.sh` under Monitor; check-in timer on.
- 23:06 drive r1217bfreh started (user unit `r1217bfreh-drive`).
- 23:36 r1217bfreh finished, 9/9 steps. Judged: SQ-ROLL-11 PASS (bread 0 -> 5 control, slice +10, roll 4 -> 20 at the
  cap, eaten at full hunger), SQ-MDP-17 PASS (crash report names only Miner's Delight (Creative Delight), both donor
  lines as `DonorJars.java`), SQ-SHB-11 PASS (desert trap: roadrunner, lone plains trap: duck).
- BF-FIX SQ-PS15B-16: commands land 2 s (40 ticks) apart, so each 15-tick `zpth watch` ended before `input jump` arrived
  and every jump read 0; the judge awk read field -1 on a blank latest.log line -> jump watches 70 ticks, `NF>1` guard;
  rerun in drive r1217bf. Seen in the same trace, left as written for the rerun to judge: the full leaf pile fall moved
  0.313, 0.314, 0.263 blocks per tick (`LayerMotion.capFall` caps vy at 0.24, and the next tick adds gravity before the
  move: (0.24 + 0.08) x 0.98 = 0.3136; plan_passthrough.md 2.1 says "capped at 0.24 blocks per tick"); a bot dropped
  3 blocks onto snow 7 stood on top at y -59.125 and never went inside.
- SQ-CAT-07 FAIL (product, cause not proven within the 10-minute bound): no kitten in any of three pens of two tame,
  in-love Cozy cats; documented as breeding whatever their genders (cozy_cats.md 10.1, D12, 2026-12-17). TODO
  `mod-integration #250`.
- 23:39 drive r1217bf started (24 planned rows, 52 with the rows they lean on, 15 steps; `qrehearse.py --rest`).
- 2026-12-18 00:15 steps 1 to 6 judged. SQ-VNG-01 PASS (`vinegar_jar` used by all 81 `canned_*_vinegar` recipes of the
  dump and the 4 pickling recipes), SQ-HT-03 PASS (no Regeneration while away, back after the return), SQ-IMS-03 PASS
  (both `[itemMerges]` recipe lines once per load; they are in latest.log from the KubeJS Startup logger, not
  kubejs/server.log as the look says).
- BF-FIX SQ-MELT-P2: `@group perf` maps to world group A (superflat, no seed), so `@target minecraft:snowy_taiga` had no
  stored place and the row ended INCONCLUSIVE at once -> `@group B perf ...` (seed 8675309, snowy taiga stored at
  -64 4352); rerun list.
- BF-FIX SQ-PS15-16c: the off check expected an old `mod data packs off:` line; the line is `mod data packs on: [...];
  off (mod not loaded): [...]` and lists `immersive_weathering+upgrade_aquatic` off in the jar-out boot (boot 3) ->
  regex anchored on the off list (matches boot 3 only); rerun list.
- SQ-PS15B-16 rerun: BATCH-FAULT, not simple (second fault after the fix). (1) The row ran across midnight; log4j rolls
  latest.log at 00:00, so the judge awk saw only the last label (environment; new gotcha). On the row log: plain jump
  1.252 and leaf pile 5 1.047 (as documented). (2) `input jump` stays held about 2.2 s (`sleep 0.2` plus the 2 s command
  pace before `input none`): in snow 5, 6 and 7 the bot rises inside at about 0.118 per tick, lands on top (snow 6 at
  -59.25) and jumps again from the top, so one jump cannot be isolated with paced commands. Needs a one-tick jump input
  or a `pace 0.05` block around the jump, and the owner's answer on the fall cap (next item). Owner question (TODO
  `blockrunner #26`): plan_passthrough.md 2.1 says falling inside a leaf pile is "capped at 0.24 blocks per tick"; the
  code caps velocity, and a full pile fall moves 0.313 per tick ((0.24 + 0.08) x 0.98). A 3-block drop onto snow 7 lands
  on top and never goes inside.
- 00:38 steps 7 to 9 judged by a scratch-judge agent. SQ-EFB-14 PASS (the fix held: `eugene:undead_castle` at chunk
  306 277, 1935 columns, 0 unloaded, air_max 5, over6 0, water_max 0; ST-240 numbers for the owner). FSD section: FSD-01,
  -02, -03, -04, -06, -07, -08 PASS. FSD-02: 1 donor warning, the cook house built; its 6 "Empty or non-existent pool"
  lines (`cook_additions_1..4`, `cook_end_1`, `angler_additions_3`) come from the installed 1.0.0 jar's own templates
  (known upstream gap, `mod-additions #30`), not from 1.0.6 pieces as the row's look text says; wording left for a later
  rewrite. FSD-04 judged on container counts only (the steps read no chest or frame contents).
- BF-FIX SQ-FGD-14 (judge): the shell counted every rooted dirt block, and the 13+ deep blocks are background from other
  generation (forest 230, yosemite 321, same y bands), so the negative controls read as wrong -> only the surface blob
  (under 13 deep) counts, a negative biome allows up to 4 (forest 1, yosemite 0; dark forest 241, taiga 749, birch 767);
  follows fungi_delight.md 5.1.3 (blob plus truffle dirt in dark, cold and birch forest). Rerun list.
- SQ-FSD-05 BATCH-FAULT, not simple (second fault, same cause): `sleep 330` still left spots 2680 and 2760 "not loaded"
  (8 of 10 placed); the server was 695 ticks behind at the forceload reply, and the same spots counted
  `skipped_columns=0` 30 s later. A fixed sleep cannot cure it; a rewrite retries `place` per spot until it loads, or
  polls a `cdevtest count` for `skipped_columns=0`, or uses a smaller box.
- 01:08 steps 10 and 11 judged (scratch-judge agent). SQ-PSM-04 PASS (the y-step fix held: center probe y 224 reads
  `box meta_camps (part box camps)` with the camp pool, pillager 9, vindicator 2, witch 2, evoker 2; ruin parts `no box ->
  vanilla`). SQ-SCAT-06b PASS (qrun). SQ-SCAT-07 PASS, preview: 1328 pieces, 279 whole, 44 unmapped, 133 biome markers
  skipped, 46 entity pieces, 32 replaced, 1 placed whole. SQ-SCAT-08 PASS, build 327 s, 1651 total, 1634 placed, 17
  refused, all "did not generate on flat ground (height, water or room)" (water and Nether metas such as the shipwreck
  and underwater ones, monument, nether fossil): the documented refusal path.
- 02:08 step 12 (WG30, 8 rows) on SQ-WG30-C02: Chunky pregen r 1536 around 2144 -2592 at 5.2 chunks/s, 76 % at 02:06 (4 h cap), then the census; legitimate long operation, no stall. Later steps: EFB-16 and TER-06 (phase long), then the rerun drive.
- 03:13 steps 12 and 13 (WG30) judged (scratch-judge agent). PASS: A03 (village_plains 4 lines at limit -1, none
  canceled; 50 ancient_ruins lines at limit 0, none over water or air, so the ruin cancel path is still not exercised),
  C01 (the 9 member weights as 2026-10-30, no TEST OVERRIDES), C04 (one `TEST OVERRIDES REFUSED ... "biomes"` line),
  D02 (one island over the sea at y 78 to 127), B02 (lanterns 69, wall torches 13, no soul block), B03 (ancient city
  7 soul lanterns, bone dungeon 1: the kept exceptions).
- SQ-WG30-E01 FAIL (product; `qrun.py table` still prints HARNESS, the judge cannot move a row off HARNESS to FAIL):
  every footprint line reads `surplus limit 0.5`, the row wants 0.0. structure_tuning.md and the CWGConfig default say
  0 since 2026-10-30; both creativeworldgen tomls (config/ and configs_edited/) hold 0.5 since the Creative split commit
  f40aa3809 (2026-11-06; the old creativeengineering toml had 0.0). Not edited in-run: the same commit also changed three
  other worldgen values that may be deliberate. TODO `earth-fill #3`, owner question.
- BF-FIX SQ-WG30-B04 (judge): no soul block, 4 plain lanterns; the shell gate wanted more than 5 lights, set from
  2026-10-30's box that held other structures -> gate `> 0`; rerun list.
- BF-FIX SQ-WG30-C02 (judge): the census ran at `structureDensity` 4 left in the toml by the earth-fill rows before it
  (11,031 starts, 199,084 slot chunks, not comparable with 2026-10-30's 2,749 at density 1) -> the row's own edit
  sets density 1.0; rerun list (long: Chunky r 1536 plus the census, about 80 minutes).
- BF-FIX SQ-WG30-E02 (judge): only 2 of 3 biome `verb=state` replies; the ruin_scatter reply came after the row moved on
  (`sleep 8`, chunk load over 10 s) -> a `waitlog ... verb=state done=1 120` after each state; rerun list. Biomes read:
  farmers camp plains, house camp lush_caves; neither on a coast.
- SQ-WG30-E03 BATCH-FAULT, not simple (second fault, same cause): deleting `biome_layout_cache.json.gz` no longer
  forces a solve, because `WorldgenFiles.readGzipText` falls back to the jar copy; the boot logs only `inputs
  unchanged, reusing the last solve (disk)`. A rewrite changes the scratch `biome_config.json` instead (the cache key is
  a fingerprint of the config text); gotchas.md corrected. Locates: crystal peaks 1361 / 1620, void barrens 906 / 1330
  (2026-10-30: 1361 / 1647, 906 / 1345). The row's @pass ("each nearer than 1,064 / 1,086") and its look ("not a pass
  gate") disagree: rewrite question.
- 04:28 check-in STALL (13 min) in step 14 (EFB section, boot 1). Cause: SQ-EFB-20 sends `/reload`, and Chunky registers
  its commands only at ServerStartingEvent (ChunkyForge.onServerStarting), so every later `chunky ...` answered "Unknown
  or incomplete command" (known: gotchas "qrun's probe install ... dropped Chunky's commands"). SQ-EFB-21, a boot-1 row
  after it, sat in a 1800-pass shell loop waiting for "Task finished" (three such loops, up to 3 h). Confirmed live at
  04:29: `chunky help` unknown, `cdevtest tag` and `forge tps` answered. 04:30: latest.log copied to
  `perf/runs/r1217bf/s13_res/crash/SQ-EFB-21/`, own server pid 1778744 killed (kill -9) and the loop's shell; the
  driver ended the row and went straight on to boot 2 (fresh world) for SQ-EFB-16, so no resume was needed.
  SQ-EFB-21 is outside this run's scope (a row of the section's boot 1); batch fault for a later rewrite: a row that
  needs Chunky must not run after a `/reload` row on the same boot (move SQ-EFB-20 last in its boot, or give it its own
  boot).
- 04:39 resource watch DISK_LOW (14 GB). `qclean.py --old --apply` freed 1.0 GB (this live run is protected); then by
  hand, the srv data except logs and crash reports of this run's finished and judged steps (r1217bf s11, s12 and every
  r1217bfreh step; list `perf/runs/r1217bf/cleanup_2026-12-18.txt`): 14.9 -> 19 GB free.
- 04:40 SQ-EFB-16 BATCH-FAULT, not simple (second fault after the 2026-12-04 rewrite): with earth fill off (boot 2 logs
  no `[earth-fill]` line) the fixed square at chunk 244 -60 holds one start, `meta/village_siege_ring` 245 -62, with
  water-below max 2, base water 0, no over6; the 2026-12-04 hard cases (a lake 4 to 7 deep under the siege ring, the
  canceled drum tower) are gone, so the probe has nothing to catch. The row's own @fails says what to do: a wider
  square or the coast (pick it from a census of an earth-fill-on world). The section's other 18 boot-1 rows came along
  for it; their 8 open LOOKs are not part of this run's scope and stay open for a later EFB pass.
- 04:45 drive r1217bf finished, 15/15 steps. SQ-TER-06 FAIL, cause not proven: 4 of 5 `place feature
  minecraft:amethyst_geode` at y 34 around the deep ocean at 64 -32 answered Placed (one "Failed to place feature"), but
  `cdevtest count` (first block below the water per column) read 0 amethyst_block, 0 calcite, 0 smooth_basalt in all
  four quarters. Either y 34 buries the geodes under the floor (the row guesses the floor height: batch) or SWAP leaves
  no amethyst in the opening (product). Logged on `structures/terrain #6` with the next step (place at the measured
  floor, add a full-volume count).
- 04:49 rerun drive r1217bfr started (rows: SQ-MELT-P2, SQ-PS15-16c, SQ-FGD-14, SQ-WG30-B04, -C02, -E02; 5 steps).
- 05:38 SQ-MELT-P2 rerun (r1217bfr s00, group B now): BATCH-FAULT, not simple (second fault): (1) `capture F` read the
  log before the far `/locate` answered (frozen ocean 1946 blocks away; needs a `waitlog` first); (2) `execute
  positioned X 0 Z positioned over motion_blocking_no_leaves` is 1.19.4 syntax, so the surface marker never existed
  (`SY` unset). The row has not run past its setup since it was written on 2026-12-08. Both added to gotchas.md.
## 6. Final verdicts

Newest result of each scope row across drives r1217bfreh (rehearsal, 9 steps), r1217bf (15 steps; 52 rows with the
rows the planned ones lean on) and r1217bfr (in-run fix reruns, 5 steps); `qrun.py table` per result dir.

| Group | Rows | PASS | FAIL (product) | LOOK (owner) | BATCH-FAULT (not simple) | Left out |
|---|---|---|---|---|---|---|
| bf_rewrite | 16 | 11 | 1 | 0 | 2 | 2 |
| bf_rerun | 3 | 2 | 0 | 0 | 1 | 0 |
| never | 17 | 12 | 2 | 1 | 2 | 0 |

bf_rewrite in detail: PASS SQ-ROLL-11, SQ-MDP-17, SQ-EFB-14, SQ-FCK-15, SQ-VNG-01, SQ-FSD-02, SQ-HT-03, SQ-PSM-04,
SQ-FGD-14, SQ-TD-04, SQ-WG30-C01 (11); FAIL SQ-TER-06; BATCH-FAULT SQ-FSD-05, SQ-WG30-E03.

In-run fixes confirmed by their rerun (r1217bfr): SQ-PS15-16c, SQ-FGD-14, SQ-WG30-B04, SQ-WG30-E02 PASS; SQ-MELT-P2
faulted again (second fault, not simple). Phase A fixes confirmed in the drive: SQ-EFB-14 (twice), SQ-MDP-17, SQ-HT-03.

| ID | Result | Evidence |
|---|---|---|
| SQ-ROLL-11 | PASS | r1217bfreh/s00_res: bread 0->5 (no pack bonus); golden_roll_slice 0->10 (+10); golden_roll 4->20 (cap, consistent with +20); useair at food 20 CONSUME and finish; only effect farmersdelight:nourishment 2392t = comfort_nourishment golden rule |
| SQ-MDP-17 | PASS | r1217bfreh/s01_res: crash-2026-12-17_23.09.01-fml.txt: one Failure message, 'Miner's Delight (Creative Delight) (miners_delight) has failed to load correctly', mod file creativedelight jar's nested backportedMiners-1.4.5-ce-19.2-06; no other mod name |
| SQ-EFB-14 | PASS | r1217bf/s13_res: second run in step 14 matches step 7: eugene:undead_castle chunk 306,277, 1935 columns, 0 unloaded, air_max 5, over6 0, water_max 0, efb_judge 1 pair, 0 flagged (ST-240: air_max 5, over6 0) |
| SQ-FCK-15 | PASS | r1217bfreh/s02_res: 9 checks passed |
| SQ-VNG-01 | PASS | r1217bf/s00_res: verb=uses item=vintagedelight:vinegar_jar alone=87: all 81 creativedelight:shapeless/canned_*_vinegar recipes of the dump (81) plus the 4 creativedelight:pickling/*_from_fermenting recipes |
| SQ-FSD-05 | BATCH-FAULT | r1217bf/s08_res: reclassified from FAIL: r1217bf judge, 2026-12-18: second fault, same cause (r1216t sleep 150 -> r1217bf sleep 330): 8 of 10 spots placed, spots 2680 and 2760 answered 'That position is not loaded' (00:27:42, 00:27:52) although th |
| SQ-FSD-02 | PASS | r1217bf/s08_res: one donor warning (shell warnings: 1, bootreject clean); cooks generated at 240 -60 600; 6 'Empty or non-existent pool' lines (minecraft:cook_additions_1..4, cook_end_1, angler_additions_3) are the known upstream gap, but they nam |
| SQ-HT-03 | PASS | r1217bf/s01_res: bot in the Nether, horse chunk forceloaded: 'Found no elements matching ActiveEffects'; 10 s after the return: minecraft:regeneration Id 10 Amplifier 1 Duration 123 |
| SQ-PSM-04 | PASS | r1217bf/s09_res: center probe y224 read box meta_camps (camp_meta pool pillager 9/vindicator 2/witch 2/evoker 2); y221..212 and other ruin-part probes no box -> vanilla, no illager pool |
| SQ-FGD-14 | PASS | r1217bfr/s02_res: surface rooted dirt (under 13 deep) and truffle dirt: dark_forest 244 / 20 (20 next to rooted), taiga 665 / 18 (16), birch_forest 755 / 18 (17); none: yosemite_lowlands 2 / 0, forest 0 / 0; 235 to 251 land chunks each; wrong biome |
| SQ-TD-04 | PASS | r1217bfreh/s08_res: 3 checks passed |
| SQ-TER-06 | FAIL | r1217bf/s14_res: no line matches /verb=count block=minecraft:amethyst_block n=[1-9]/; open look 1: the verb=count lines give n and on= (what each stands on); calcite and smooth basalt seen from the water (first block below water) should be about 0 |
| SQ-WG30-C01 | PASS | r1217bf/s11_res: shell prints the 9 member rows: swamp outpost 100, flower house 100, armorer camp 60, fisher 15, witch wagon 200, cats 19, statues 26, bastille 34, pillager_camp 87; test-overrides sections: 0; bootreject TEST OVERRIDES / ERROR cl |
| SQ-WG30-E03 | BATCH-FAULT | r1217bf/s11_res: reclassified from FAIL: r1217bf judge, 2026-12-18: second fault, not simple: rm of the instance biome_layout_cache.json.gz no longer forces a solve, WorldgenFiles.readGzipText falls back to the copy inside the Creative jar, so the |
| SQ-EFB-16 | BATCH-FAULT | r1217bf/s13_res: reclassified from HARNESS: r1217bf runner, 2026-12-18, second fault (not simple): with earth fill off (boot 2 logs no [earth-fill] line) the fixed square at chunk 244 -60 holds one start, meta/village_siege_ring 245 -62, water-bel |
| SQ-IMS-03 | PASS | r1217bf/s02_res: latest.log: '[itemMerges] pack: 80 merges, 16 recipes swapped' and 'creativedelight: 49 merges, 52 recipes swapped' once at boot (23:47:30, :33) and once after /reload (23:48:07, :09), no repeat; logged by the KubeJS Startup logge |
| SQ-SHB-06 | PASS | r1217bfreh/s06_res: 10 checks passed |
| SQ-MELT-P2 | BATCH-FAULT | r1217bfr/s00_res: reclassified from HARNESS: r1217bf runner, 2026-12-18, second fault (not simple): (1) capture F read the log before the locate answered ('The nearest minecraft:frozen_ocean is at [1760, 70, 832] (1946 blocks away)' came later): ne |
| SQ-PS15-16c | PASS | r1217bfr/s01_res: 10 checks passed |
| SQ-PS15B-14 | PASS | r1217bfreh/s03_res: 7 checks passed |
| SQ-PS15B-16 | BATCH-FAULT | r1217bf/s05_res: reclassified from FAIL: r1217bf runner, 2026-12-18, second fault after one fix (not simple): (1) the row ran across midnight and log4j rolled latest.log at 00:00, so the judge awk saw only snow7off; on the row log: plain 1.252, le |
| SQ-PS15B-18 | PASS | r1217bfreh/s04_res: 4 checks passed |
| SQ-PS15B-19 | PASS | r1217bfreh/s03_res: 5 checks passed |
| SQ-CAT-07 | FAIL | r1217bfreh/s05_res: no line matches /ct7 kitten 1/; no line matches /ct7 kitten 2/; no line matches /ct7 kitten 3/ |
| SQ-SCAT-06b | PASS | r1217bf/s10_res: 3 checks passed |
| SQ-SHB-11 | PASS | r1217bfreh/s07_res: desert trap -864 201 -1376 CaughtEntity alexsmobs:roadrunner; lone plains trap -404 201 416 untitledduckmod:duck; SHB11 one_of_five, desert_catch, ocean_empty all said |
| SQ-WG30-B02 | PASS | r1217bf/s12_res: 5 checks passed |
| SQ-WG30-B03 | PASS | r1217bf/s12_res: 6 checks passed |
| SQ-WG30-B04 | PASS | r1217bfr/s03_res: 5 checks passed |
| SQ-WG30-C02 | LOOK | r1217bfr/s04_res: open look 1: ST-218: per group, members with the same biome and frequency built in about equal numbers (x0.7 to x1.4; the WG30C02 lines, e.g. the T&T villages at frequency 1.0 in plains); copy the per-member counts into structure_ |
| SQ-WG30-C04 | PASS | r1217bf/s11_res: 6 checks passed |
| SQ-WG30-E01 | FAIL (product; tool shows HARNESS) | r1217bf/s11_res: shell exit 1: [18Dec2026 02:29:37.654] [Worker-Main-10/INFO] [creativeworldgen/earth-fill/]: [earth-fill] watchtower_building:fresh_watchtower at chunk [-36, -7] (predicted): pruned 6 of 7 pieces (wet only); over t; FAIL: 1792 [ea |
| SQ-WG30-E02 | PASS | r1217bfr/s04_res: 12 checks passed |
| SQ-WG30-D02 | PASS | r1217bf/s11_res: grass at y62-77: 0 before and 0 after; y116-169 0 before; after the place: y78-127 n=43 (air 17, dirt 26), y128-170 0 -> one island at y78+ = 16+ blocks over the sea; same as 2026-10-30 qualitatively (count 43 for one island) |

## 7. Open for the owner

Behavior questions (nothing was changed for them):

1. **Earth fill water share** (`earth-fill #3`, SQ-WG30-E01): both creativeworldgen tomls hold `maxWaterSurplus = 0.5`;
   the 2026-10-30 ruling, structure_tuning.md and the code default say 0.0; the value changed in the Creative split
   commit (2026-11-06) with three other worldgen values. Restore 0.0 (two lines, config/ and configs_edited/)?
2. **Leaf pile fall cap** (`blockrunner #26`, SQ-PS15B-16): plan_passthrough.md 2.1 says falling inside is "capped at
   0.24 blocks per tick"; the code caps the velocity and the bot moves 0.313 per tick. Which is meant? Also: a 3-block
   drop onto 7 snow layers lands on top and never goes inside.
3. **5-layer snow numbers** (`blockrunner #26`, SQ-PS15B-11): which bare-feet and sneak-in-boots speed and stand height
   on 5 layers after the deep-snow rework (BR-99 documents 2, 8 and 16 layers)?
4. **Structure census evenness** (SQ-WG30-C02, LOOK): at density 1 each settlement member builds 0 or 1 time in 17
   slots (2,722 starts; 2026-10-30: 2,749), too few for the x0.7 to x1.4 check of ST-218; the accidental density 4
   census of r1217bf step 12 had 11,031 starts. Run ST-218 at density 4 instead?

Product findings with TODO rows: `mod-integration #250` (SQ-CAT-07, no kitten), `earth-fill #3` (SQ-WG30-E01),
`structures/terrain #6` log (SQ-TER-06, cause not proven: geodes placed at a guessed height).

Batch faults left for a rewrite pass (cause in the run notes): SQ-EF-08, SQ-PS15B-11 (left out), SQ-FSD-05 (retry
`place` until loaded), SQ-WG30-E03 (change the scratch `biome_config.json` to force a solve; @pass and look disagree),
SQ-EFB-16 (a wider square or the coast), SQ-MELT-P2 (`waitlog` before the locate capture; no `positioned over` in
1.19.2), SQ-PS15B-16 (jump input held 2.2 s). Outside the scope: SQ-EFB-21 (runs Chunky after SQ-EFB-20's `/reload`).

No client or hand steps are needed for this run's rows. Jars: the run used the four build jars of section 2 (built,
not installed); none is waiting on this run.
