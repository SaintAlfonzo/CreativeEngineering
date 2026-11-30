# Scratch run 2026-11-30

## 1. r1130pub: Creative Common, Creative Compat and Raspberry Pie publish rows (owner request, 2026-11-30)

Owner request in the main session "Compat, common, rp scratch tests": get Creative Common, Creative Compat and
Raspberry Pie ready to publish. Runner: a subagent of the main session, unattended (skill `scratch-test` "Unattended
running"). Plan `perf/runs/r1130pub/plan_all.json`: 182 rows (125 server, 16 worldgen, 4 long, 37 client) whose
`@@jars` are a subset of creativecommon / creativecompat / solraspberrypie / creativedevtools and that are jar-changed,
code-changed, stale, failed or never-run, plus their T1 and T3 rows; owner-only, superseded and draft rows left out.
Estimate 3.6 h to 15.3 h (sum of row estimates). Results `perf/runs/r1130pub/`. No perf session (targeted publish
run, run default 4; memory is tight, about 4 GB free). Product FAILs go to the main session for fixers; reruns on
their jars.

### 1.1 Jars

| Jar | `mods/` | Build used | Note |
|---|---|---|---|
| creativecommon-1.3.0 | 1.3.0+47f25970b.dirty-f76642.2611300005 | 1.3.0+6945d7077.2611300145 (build/libs, swapped in by prep_srv.sh) | built, not installed |
| creativecompat-1.0.0 | 1.0.0+6945d7077.2611300145 | same | installed 01:46 (snow layer, #30, #32 fixes) |

### 1.2 Run notes

- 01:50 Waiting for RUNNER.md (held by the snow fixer session, r1129cmr3). `session_role.py test`.
  `check_all.py --fast`: 54 run, FAIL comment_dates, spelling_code, spelling_docs, tab_indent (doc and code lints,
  not scratch tooling; other sessions' uncommitted work) and test_perf_hooks (chunk layer part timing assertion,
  15.4 ms). Logged, run goes on. `df -h /` 33 GB free, MemAvailable 5.5 GB.
- 01:55 Pre-screen (`qprescreen.py --plan-json`): 62 steps, 12 likely findings on 10 rows, 10 risk, 103 stale. The
  likely ones are false positives or already fixed: SQ-PF-11, -12, SQ-PTH-24, -26 passed with the same steps in
  r1129pf / r1129cmrr (markers and the awk `{exit}`); SQ-SV-01 and SQ-META31-04b were rewritten after their last
  fault (reviewed 2026-11-26 and 2026-11-30); SQ-PFS-03, SQ-PTH-11 coordinates are loaded by a bot or the row's own
  forceload; SQ-PS15B-02 belongs to the snow fixer session (PS15B.qb owner until its release); CQ-CMP-41 is a client
  row (owner judged its shots all good 2026-11-29).
- 02:03 RUNNER.md idle (snow fixer r1129cmr3 released). `qclean.py --old --apply`: 0.4 GB, 35 GB free. MemAvailable
  10.8 GB. Common build 1.3.0+6945d7077.2611300145 (prep swap), Compat 1.0.0+6945d7077.2611300145 in `mods/`.
- 02:04 Drive started (`qrun.py drive start r1130pub --plan-json perf/runs/r1130pub/plan_all.json`): 61 steps,
  145 server rows (driver adds lower-boot rows), 37 client rows skipped for the client block. ETA 14:57.
- 02:20 Judge 1 (steps 1 to 6, BPT, BRA, CMP sections 1, 7, 9; FCK step had no rows: SQ-BOT-07 superseded): PASS 11,
  FAIL 1. FAIL SQ-BRA-03: `blockrunner_scan.py --audit` 400 walkable untiered blocks in 12 mods (Dramatic Doors 155,
  Create Framed 85, ...); known, TODO `blockrunner #20`, owner decision pending (failed the same way 2026-11-11, -24,
  -26). Shell `perf/runs/r1130pub/s01_res/rows/SQ-BRA-03.shell.txt`.
- 02:40 Judge 2 (steps 7 to 13: OR1120, PA, RD, RP sections 3, 5, 7, RPS section 6): PASS 14, BATCH-FAULT 5, FAIL 0.
  BF-FIX SQ-SY-09 to -12 (and -13 ahead): area x 1008 to 1044, z 1020 never forceloaded ("That position is not loaded")
  -> row forceload; SQ-SY-08, -10, -11 counts and yields to crop_yields.md (35 crops, carrots 3.71 / 4.87 / 6.02,
  tobacco 6.71 / 8.86 / 11.00). BF-FIX SQ-TI-00: bootreject matched GeckoLib's `GeoItemRenderer`
  ClassNotFoundException on a dedicated server (not ours) -> negative lookahead. All five queued in rerun.txt.
- 03:05 Judge 3 (steps 14 to 18: RPS section 10, SG, TPF section 1, ENC, WT): PASS 16, BATCH-FAULT 1, FAIL 0.
  SQ-TPF-18 recorded "not reproduced" (no p2025-out in 12 cycles). BF-FIX SQ-TPF-15: the row had lost the `pace 0`
  around its 150 strider summons (r1115 original had it; at pace 2 they died off over 5 min) -> `pace 0` / `pace 2`
  and a forceload around the pen; queued.
- 03:35 Judge 4 (steps 19 to 23: PF section 2, MT, CMP section 34, SNP, CDV): PASS 13, BATCH-FAULT 3, FAIL 0. Cause
  of all three: the group A server is peaceful with spawn-animals and spawn-monsters off (r1129pf ran these rows on a
  hand-prepped normal-difficulty server). BF-FIX SQ-PF-10, -11: `difficulty normal` in the row (again after its
  restart), peaceful at the end. BF-FIX SQ-PF-12 (runner): the trader llama is an Animal, discarded with
  spawn-animals=false -> in-row `edit` of server.properties to spawn-animals=true plus `restart`, restored the same way
  at the row's end (no section `@@prep` change). All three queued. SQ-PF-08's look rests on r1129pf's recording (no
  perf recording in this run; nothing under `kubejs/data/eugene` changed since).
- 03:40 Main: SQ-BRA-03 has an owner decision (TODO blockrunner #20, 2026-11-29); a fixer builds it; SQ-BRA-03 added to rerun.txt for the new jar (main asks for a step-boundary stop for the install).
- 03:55 Jars: prep swapped in Common and Compat build 1.0.0 / 1.3.0+fa7473f6b.2611300307 from step 28 (s27, pinned
  03:44; another session's rebuild, no Common or Compat source change since 6945d7077: the commits between are docs and
  tooling). Main: Compat and Common build 07f473d6d.2611300348 (TODO blockrunner #20 tiers, tags only) is newer than
  `mods/`; prep swaps it in from the next boot; main installs it after this run releases RUNNER.md. SQ-BRA-03 reruns on it.
- 03:58 Judge 5 (steps 24 to 28: PTH section 4, ENC group B, FSD section 1 group B, TN (no rows), CC13 section 2):
  PASS 9, FAIL 1, BATCH-FAULT 1. FAIL SQ-FSD-04: shepherd_farms placed with its 2 chests but 0 barrels in all four y
  slices; the donor template `shepherd_farm.nbt` (farmers_upstream FarmersStructures 1.0.6) holds 4 barrels; the
  other four structures match their template containers; suspect the Common donor conversion or Lootr; no TODO row
  yet; log `perf/runs/r1130pub/s25_res/rows/SQ-FSD-04.log`. BF-FIX SQ-PTH-23: 8 wire pushes at 2 hp killed the 16 hp
  spider -> 3 pushes and an hp read after them; queued.
- 04:05 SQ-FSD-04 reclassified FAIL -> BATCH-FAULT (main's fixer: Lootr turned 3 barrels into lootr:lootr_barrel, the 4th at z 2190 outside the box; row fixed in 4b9ff0c78, no jar change); queued.
- 04:30 Judge 6 (steps 29 to 32: IP section 3, PS15 section 4, PS15B section 1; s29 empty): PASS 13, FAIL 1,
  BATCH-FAULT 1. Snow rows SQ-PS15B-10, -11 PASS on the respread values. FAIL SQ-PS15-27b: Rare Ice's insert cancel
  works (ice stays ice with `allowInsertingItemsToIce=true`), but the bot's stick is consumed on ice (use CONSUME,
  main=empty) sneaking and not; same symptom as r1128q SQ-PS15-27; consumer unknown; TODO `new-blocks #1` (cause
  open); log `perf/runs/r1130pub/s30_res/rows/SQ-PS15-27b.log`. BF-FIX SQ-PS15B-05: `counts=0 >= 3` stricter than the
  row's "near 0" (windows 2, 5, 1, 1, 5, 1, 3) -> single-digit counts; queued.
- 04:35 Main: a fixer investigates SQ-PS15-27b and reads perf/runs/r1130pub/s30/srv (keep it); row on rerun.txt.
- 04:40 SQ-PS15-27b reclassified FAIL -> BATCH-FAULT (main's fixer: Supplementaries placed the stick as a supplementaries:stick block on the ice; SQ-PS15-27, -27b probe with flint since 80e8782b4, no jar change); both queued.
- 04:55 Judge 7 (steps 33 to 37: PTH sections 1, 2, TPF group B, SNP section 3, CC13): PASS 9, BATCH-FAULT 2. SQ-PTH-10
  PASS on the #32 fix (the no-pickup arrow drops from y -58.561 to -58.929 once the centre web breaks, then rests with
  its box edge in the front web; main to confirm "falls" before closing TODO creative-compat-publish #32). BF-FIX
  SQ-PTH-15: `zpth motion` clears NoGravity, both carts fell and stopped at x 1012.2 -> `data merge` Motion with
  NoGravity; queued. SQ-PTH-02 third fault: z02m and z02w never got a target (the one golem at z 1082.5 was out of
  sight through the wall from both lanes). Runner rewrite (stale-row rule, test setup only): one NoAI golem straight
  down each lane; queued; a fourth fault leaves it for a rewrite pass.
- 05:00 Judge 8 (steps 38 to 41: PTH section 7, RP section 7, PS15B section 2, BRA section 2): PASS 4, FAIL 1,
  BATCH-FAULT 1. SQ-PS15B-13 PASS (full snow layer holds falling layers). FAIL SQ-BRA-07 (third time): copper fence
  and gate +0.025, mosaic_masonry common_bond and english_bond "no modifier" (TODO `blockrunner #19`). SQ-BRA-06
  BATCH-FAULT (vacuous PASS, no checks): soft five -0.012 and cake -0.015 as listed, every full-height block "no
  modifier" on the server-side bot (same as r1129ccr; SQ-BRA-05 likely the same); not simple (needs a client row or
  a cause); sent to main with BRA-07.
- 05:05 Main: SQ-PTH-10 PASS stands (plan_passthrough.md 5.3 own-cell rule; owner may confirm); TODO creative-compat-publish #32 stays Testing, log entry added. SQ-BRA-05, -06, -07 held while a fixer checks whether the full-block modifier is client-only; s40/srv kept.
- 05:12 SQ-BRA-07 reclassified FAIL -> BATCH-FAULT (main's fixer: the perfBot sends no client move packet, so doCheckFallDamage never runs and nothing re-reads the block after a fall onto a full block; rows spawn the bot on top of each block since 64684b6c9, no jar change). SQ-BRA-05, -06, -07 queued. Bot limit added to gotchas.md (Bots).
- 05:25 Judge 9 (steps 42 to 46: SV, PB, PST, PS15B sections 6, 4): PASS 5, FAIL 1, BATCH-FAULT 1. BF-FIX SQ-SV-01:
  the row's `kill @e[tag=sv01]` after the tp to 300016 found nothing (unloaded chunk) and tripped `reject No entity
  was found` -> kill dropped; the tp half PASS (reply at once, no lag line, no region file); the Myalite viaduct half
  is not run (by hand). FAIL SQ-PS15B-28 part A: bot P walked from the 4-layer strip into the 8-layer strip and ended
  on top (y -59.0) with only the BlockRunner -0.025 modifier, no wade at -0.600; parts B to E pass. PASSED in
  r1129cmr3 on 6945d7077; 07f473d6d changes only blocktags.js (no snow entry), so a bot onGround artifact or a timing
  flake is as likely as a product fault (`SnowLayers.entersFull` needs `isOnGround()`). Sent to main; queued once as a
  repeat check. Log `perf/runs/r1130pub/s44_res/rows/SQ-PS15B-28.log`, world `perf/runs/r1130pub/s44/srv`.
- 05:28 Main drive stopped at a row boundary (step 49, SSP section 1 group B, stopped in its boot; resumable) to rerun SQ-PS15B-28 first (main's request); 05:29 rerun drive r1130pubr28 started.
- 05:34 Rerun r1130pubr28 (SQ-PS15B-28 alone, same jars): part A now PASS (a1386f64 -0.600, y -60.0) but part E
  FAIL (the jump watch cycles y -59.879 to -58.751 every 12 ticks, full hops; first run peaked -59.372). The two runs
  fail different parts on the same jar: nondeterministic, judged FAIL and sent to main for the snow fixer session (row
  and snow code are theirs; row not changed). Logs `perf/runs/r1130pub/s44_res/rows/SQ-PS15B-28.log` and
  `perf/runs/r1130pubr28/s00_res/rows/SQ-PS15B-28.log`; worlds `perf/runs/r1130pub/s44/srv`, `perf/runs/r1130pubr28/s00/srv` kept.
- 05:36 Rerun pass 1 r1130pubr started: 21 ids, 13 steps (qrerun.py fix: a draft run-log entry in SALT.qb with the id SQ-SV-01 hid the real row; index now prefers the runnable non-draft row).
- 05:38 SQ-PS15B-28 waiting on a fix (snow fixer session, via main); both worlds kept until main says. `qclean.py --old --apply`: 9.2 GB of older runs' srv data, free 23.8 -> 33 GB.
- 05:45 SQ-PS15B-28 reclassified FAIL -> BATCH-FAULT in both runs (snow fixer: strips lost layers mid-row to random ticks and weather, the dy volume matched a bot on top; row fixed in 9aa158a7e with intact checks, no jar change); queued in rerun2.txt. A missing "intact" line on rerun = fixture fault; a FAIL with every intact line = product (to main).
- 05:55 Rerun r1130pubr step 1: SQ-BRA-05 PASS (4 checks), SQ-BRA-06 PASS (15), SQ-BRA-07 PASS (4) on the bot-on-top rows. SQ-BRA-03 BATCH-FAULT (runner's plan fault): rerun without SQ-BRA-02, so it audited the instance's surface_audit.json copy (dump 2026-11-20); -02 and -03 queued together in rerun2.txt.
- 06:10 Judge of rerun r1130pubr steps 2 to 7: PASS 6 (SQ-BRA-06, -07, SQ-PF-11, -12, SQ-PS15-27, SQ-PS15B-05),
  BATCH-FAULT 3, FAIL 0. SQ-PS15-27b: the `expect allowInsertingItemsToIce=true` read the server log but the grep
  output goes to the shell file -> shell exit is the check; the first ice read water at use time -> randomTickSpeed 0
  around the row; queued (a recurrence is a product question: flint sneak-use on ice). SQ-PF-10 second fault: the
  skeleton_horse steed is an Animal (spawn-animals=false) and the restart read difficulty=peaceful -> runner fix as
  SQ-PF-12 (both set in server.properties for the row, restored at its end); queued. SQ-PTH-02 fourth fault: z02m and
  z02w at difficulty normal at night never target the NoAI golems straight down their lanes (mod=none, drift west);
  cause unproven; left BATCH-FAULT for a rewrite pass (no fifth try).
- 06:29 Rerun pass 1 done (13/13 steps). 06:30 main drive resumed at step 49 (13 steps left: SSP, worldgen and long rows).
- 06:31 Judge of rerun r1130pubr steps 8 to 13: PASS 9 (SQ-PTH-23, SQ-SY-09 to -12, SQ-TI-00, SQ-SV-01 tp half,
  SQ-TPF-15, SQ-FSD-04: shepherd_farms 2 chests + 4 lootr:lootr_barrel), BATCH-FAULT 1. SQ-PTH-15 third fault: the
  NoGravity cart c15 enters the web at x 1011.51 and stops at 1011.715 (mot 0.326, 0.074, 0.004, 0 per 2 ticks), the
  free control reaches 1015+; the row expects the cart still moving at x 1012. Left BATCH-FAULT, but asked main whether
  a cart stopping within 0.2 blocks matches the documented `slow` treatment (plan_passthrough.md deviation 2) or is
  vanilla-stuck-like (product).
- 06:35 Main: SQ-PTH-15 and SQ-PTH-02 with a fixer (minecart slow vs the docs; a walk that does not rely on mob AI); keep perf/runs/r1130pubr/s07/srv; main adds them to the rerun list when fixed.
- 06:42 Main: SQ-PTH-15 product bug (carts and boats took the web slowdown twice a tick), fixed in Compat build 1.0.0+bb3e3268f.2611300638 (prep picks it up from the next boot); row now expects a stop near x 1011.90; SQ-PTH-02 rewritten by main (bot Q walks the lanes with pbot moveto). Both queued in rerun2.txt; PTH-15 must run on bb3e3268f.
- 06:44 First step on Common and Compat bb3e3268f.2611300638: main drive step 50 (s49, PS15 section 2).
- 06:55 Judge 10 (steps 49, 50): SQ-META31-04b PASS (every line desert_pyramid 1/1, one placed with ae2:meteorite,
  11 "no satellite fitted"), SQ-TER-01b PASS on the load line (crypt sink look goes to the client tour). PS15 section
  2 (snow near heat, Compat bb3e3268f): FAIL SQ-PS15-17 (402,-60,502 stays at 7 layers for 2400 ticks, melt chain
  stops), SQ-PS15-19 (distance-3 snow at 8 layers is air 11 s after placement, before the row's random ticks; magma
  instant range is 2), SQ-PS15-21 (stacks A to C, `keeps_snow`, all air after 800-tick warps; no earlier read);
  SQ-PS15-18 BATCH-FAULT (guard snow already air, capture unset). Cause unproven (fixture open sky with Serene Seasons
  / Snow! Real Magic, or the Compat melt chain); sent to main. Logs `perf/runs/r1130pub/s49_res/rows/`, world
  `perf/runs/r1130pub/s49/srv` kept.
- 07:00 Main: SQ-PS15-17, -18, -19, -21 with a fixer; s49/srv kept; not queued until main says.
- 07:02 Order (skill run default 6): the drive ends after step 59 (longwait SQ-PSM-09; a watcher writes drive/STOP when step 59 starts); then rerun pass 2 and the client block; the two long steps (SQ-DW-03, SQ-PSM-05) after the clients (drive resume).
- 07:17 Judge 11 (step 51, PSU section 1 group B): SQ-PST-12, SQ-PSM-04 PASS; SQ-PSM-03 BATCH-FAULT (birch tower
  located 7180 blocks out after 115 s; the server ran 13.8 s behind, so forceload and summon ran in the same ms, the
  stand was not found and the probe ran at y 301 -> `sleep 40` after the forceload; queued); SQ-PSM-02 BATCH-FAULT
  (no `[meta-structures]` part lines: the log switch is off by default and not in group B's prep -> runner BF-FIX: the
  row turns it on with an in-row toml `edit` + `restart` as SQ-META31-04b; queued).
- 07:18 Main: PS15 snow rows resolved: product fix in Compat build 1.0.0+849d1fc07.2611300717 (Melting took Snow! Real
  Magic's 2-tick gravity tick as a melt tick; the scheduled path counted dim magma), rows rewritten (glass roofs, ice
  spot moved, randomTickSpeed 0, reads right after placement; 849d1fc07, 817d946ba). SQ-PS15-17, -18, -19, -21 queued
  for rerun pass 2 on 849d1fc07 with SQ-PTH-15, -02.
- 07:35 Judge 12 (steps 52 to 54: MT section 2 group B, CGE section 3 twice): SQ-MT-04, -05, -06, SQ-CGE-18 PASS;
  SQ-CGE-17 BATCH-FAULT (its set has no Compat, and since the wave 2 carve Create Gravity's dedicated-server biome
  list is built only by Compat's CreateGravityServerStartMixin, empty until a reload; same cause as SQ-CCO-08 in
  r1129g) -> `reload` and its waitlog before the spawns, as SQ-CCO-08; queued.
- 07:53 Step 55 (MELT section 3): SQ-MELT-11, -19, -20 PASS (all checks).
- 08:12 Judge 13 (steps 56 to 58): SQ-LE-06, SQ-DW-02, SQ-CMP-45 PASS. SQ-PS15B-23 BATCH-FAULT (second fault after
  r1128q's fix): mobs keep AI and are summoned 2 s apart (about 25 s before the read); the cat left its box (n=0); the
  wolf hopped onto the 5-layer top (y -59.357); the other eight matched (light mobs -59.375, heavy -60). Needs a
  rewrite (all summons in one tick, short fixed wait); PS15B.qb belongs to the snow fixer; sent to main.
- 08:08 drive/STOP written as step 59 (SQ-PSM-09, longwait) started; the drive ends after it.
- 08:15 Main relays owner rulings: SQ-PTH-10 behavior confirmed (TODO creative-compat-publish #32 set Complete);
  SQ-PST-12's 0.6 to 1.6 band confirmed; Biomancy stays decorative 1.00; perf bots get no landing check. After
  r1130pub (drive, reruns, clients, long rows, write-back and commit), wave 2 runs as drive r1130w2 from
  `perf/runs/r1130pub/plan_wave2.json` (1237 rows) until the owner stops it. SQ-PS15B-23 rewritten by the snow fixer
  (d40b42bb4: Slowness 127, Jump Boost -10); added to rerun pass 2.
