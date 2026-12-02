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
  PASS on the #32 fix (the no-pickup arrow drops from y -58.561 to -58.929 once the center web breaks, then rests with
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
- 08:20 Main drive stopped after step 59 (59/61, resumable; steps 60, 61 = SQ-DW-03, SQ-PSM-05 long rows). 08:20 rerun pass 2 r1130pubr2 started: 15 ids, 10 steps (Common/Compat 849d1fc07).
- 08:31 Rerun pass 2 step 1: SQ-BRA-02 PASS (surface_audit.json from this server), SQ-BRA-03 PASS (walkable untiered 0 blocks, exit 0; blockrunner #20 tiers in Compat 849d1fc07).
- 08:43 Judge (rerun pass 2 steps 2 to 4, main step 59): SQ-CGE-17, SQ-PF-10, SQ-PS15-17, -18, -19 PASS. FAIL
  SQ-PS15-21 (fixture sound, Compat 849d1fc07): stack C (blue ice, magma 2 away at 404,-61,690) snow at
  402,-60,690 is air 14 s after placement, before any warp, while A (682) and B (686) keep 8 layers and D (salt) goes
  as expected; the pass says magma's instant melt is skipped on keeps_snow ground; suspect `melting/Melting.java` /
  `MeltTicks.java`; sent to main. SQ-PSM-09 BATCH-FAULT (main step 59): after 3 x 12000 ticks in deep ocean 0 squid,
  5 glow squid, 0 dolphins: the 60+ sample never formed and `cdevperf mobcap` prints no water_creature cap; needs a
  row rewrite (forced sample or per-category caps).
- 08:47 Main: SQ-PS15-21 back to the melting fixer (r1130pubr2/s03/srv kept); SQ-PSM-09 with a row fixer; rerun when main says.
- 08:50 SQ-PS15-21 reclassified FAIL -> BATCH-FAULT (main fixer: roof placed 10 s after the snow, stack C removed whole in the gap; glass before snow in SQ-PS15-17 to -21 since 6a9f69c9e, no new build). All four queued in rerun3.txt (rerun on the new text).
- 08:56 Rerun pass 2: SQ-PS15-27b PASS (6 checks; flint kept on ice and stone). SQ-PS15B-23 (snow fixer rewrite d40b42bb4) FAIL again: no cat line; cow at 1116.5 y -59.741 (still between top and floor), wolf y -59.348 (on top), expected -60; rabbit, fox, chicken, baby cow, booted zombie at -59.375 and zombie, tiger at -60 as expected. Sent to main for the snow fixer. Log perf/runs/r1130pubr2/s05_res/rows/SQ-PS15B-23.log.
- 09:00 SQ-PS15B-23 reclassified FAIL -> BATCH-FAULT (snow fixer: Slowness from summon NBT adds no modifier in 1.19.2, the cow and wolf climbed the walls; speed base 0 via Attributes since 2ca9606b1); queued in rerun3.txt.
- 09:05 Judge (rerun pass 2 steps 7 to 9): SQ-PTH-15 PASS on the cart fix (c15 stops at x 1011.899, NoGravity
  throughout; the control still rolls; snowball unslowed). SQ-PS15B-28 BATCH-FAULT: every part behaves as documented
  (A wades at -0.600 y -60; B, C, D on top y -59; E intact, peak -59.372) but the four say lines never fire: their
  `@a[name=P,...,dy=0]` volumes only touch the bot's hitbox edge. SQ-PTH-02 BATCH-FAULT: the bot lanes read right
  (q02m, q02w end=reached at 0.196 b/t, open lane 0.218), but z02r was knocked out of the razor wire (y -58.976,
  airborne) before its read. Both sent to main (rows owned by the fixers) with the suggested fixes. SQ-PSM-09
  rewritten by main (abdecd698, new `/cdevtest natspawn` verb, Devtools build 1.0.0+abdecd698.2611300901); queued.
- 09:06 Main: SQ-PTH-02 fixed (z02r knockback_resistance 1), SQ-PS15B-28 say-line volumes fixed (79447e6b7); both added to rerun3.txt.
- 09:22 Rerun pass 2 done (10/10). 09:23 `qclean.py --old --apply` 9.1 GB (23.9 -> 33 GB). 09:23 rerun pass 3 r1130pubr3 started: 8 ids (SQ-PS15-17, -18, -19, -21, SQ-PS15B-23, -28, SQ-PTH-02, SQ-PSM-09), 5 steps.
- 09:24 Judge (rerun pass 2 step 10): SQ-PSM-03 PASS (box large_towers at 5200 73 -4816 with the documented list, 6
  pillagers in the tower, stand found at y 72). SQ-PSM-02 BATCH-FAULT (second fault): its generic reject matched the
  KubeJS GameStages plugin WARN of the row's own restart boot (`does not have required mod`), and no
  `[meta-structures] ... pillager_tower_siege` line was printed for the located start (chunk -24, 2); of about 48
  grid probes only the camp part gave a box (meta_tower_siege, documented list); no tower or vehicles part was hit.
  Needs a rewrite (reject anchored to replies, probes aimed at the printed parts); sent to main.
- 09:26 Main: SQ-PSM-02 with a row fixer (r1130pubr2/s09/srv kept).
- 09:31 Main: SQ-PSM-02 rewritten (081e46578: locate from unexplored terrain, forceload the start chunk after the log switch, probes at the logged part centers, reject narrowed to replies); queued in rerun4.txt (group B, with the long rows).
- 09:41 Rerun pass 3: SQ-PS15-17, -18, -19, -21 every check passed (LOOKs to judge). SQ-PS15B-23 (2ca9606b1) FAIL again, row causes: the cat is converted to cozys-improved-cats:improved_cat (row matches minecraft:cat; it reads y -59.58), and the tiger killed the wolf (damage-tags attacker alexsmobs:tiger victim minecraft:wolf). Sent to main.
- 09:45 SQ-PS15B-23: product part (improved_cat missing from #creativecompat:snow_layer_light; owner ruled cats light) fixed in Compat build 1.0.0+e6ec141de.2611300942; row part (tiger in its own cell, cat read as improved_cat, 10 s wait) in e6ec141de. Reclassified BATCH-FAULT with both causes; queued in rerun4.txt for the e6ec141de jar.
- 09:44 Judge (rerun pass 3 steps 1, 3): SQ-PS15-17, -18, -19, -21 PASS (glass-first text, Compat 849d1fc07; A to C keep 8 layers after ~10000 ticks, D salt air), SQ-PS15B-28 PASS (every intact line; A -0.600 at y -60; E -0.429, peak -59.372).
- 09:47 SQ-PTH-02 PASS on main's moveto rewrite (rerun pass 3 step 4): web and wire lanes 0.196 b/t vs open 0.218, z02r -0.500 alive, z02b hurt by barbed wire.
- 09:50 Rerun pass 3 done (5/5). SQ-PSM-09 (abdecd698 natspawn rewrite, Devtools abdecd698 first used in r1130pubr3 step 5) FAIL: ocean chunk -1,-3 water_creature 50000 calls -> 64 mobs (squid 36, dolphin 28, baby 0); deep ocean underground_water_creature glow squid 51558, baby 1793 (3.478 %). The squid and dolphin samples are far below the row's 1500+; sent to main (row fixer's).
- 09:50 Rerun pass 4a (r1130pubr4a): SQ-PS15B-23 alone on Compat e6ec141de (first step on that jar), before the client block.
- 09:57 SQ-PS15B-23 PASS (r1130pubr4a, Compat e6ec141de): light mobs and improved_cat -59.375, heavy mobs -60 after settling.
- 09:58 Client block: full-pack capture client (cli/cli_full.sh: Distant Horizons dropped, Common and Compat build e6ec141de copied to cli/jars and passed as --jar, Devtools driver from build/libs), pid 1215388.
- 10:03 Main memory alert: MemAvailable 1.1 GB with the capture client at 10 GB resident (swap 5.6 GB). Rows go on; a watcher reports MemAvailable below 700 MB (below 600 MB: JFR dump, close the client, tell main). Pair rows (Raspberry Pie, SQ-TSY-01) only when MemAvailable is above 3 GB, with a lower client -Xmx if the tool allows.
- 10:15 Main: SQ-PSM-09 ocean half fixed (f1a684712: the located ocean was at world spawn, no vanilla spawns within 24 blocks; locate 400 blocks east, spawn_dist 40+), needs Devtools build 1.0.0+d761b62d0.2611301002; queued in rerun4.txt.
- 10:16 Full-pack client rows done (10:00 to 10:16): BPT FAIL 1 (CQ-BPT-01 boot line), LOOK 2; CC13 LOOK 3; LT PASS 1,
  LOOK 1; JC LOOK 2; TT PASS 1, FAIL 2 (CQ-TT-04, -07 tooltip reads), LOOK 1; SINK LOOK 2; PS15B LOOK 2; CMP FAIL 9,
  LOOK 2. The Corpse rows (CQ-CMP-14, -15, -18 to -22) all fail the same way: `/kill PerfEval` replies "Killed
  PerfEval" but no corpse appears at the death spot and no death message follows; "PerfEval fell out of the world"
  comes about 30 s later and the server logs "Tries to send player pos packet to a removed player". Rerun of CQ-CMP-14
  on the same client: same. Suspect `/kill` (out-of-world damage) caught by Forgiving Void (triggerAtDistanceBelow 32)
  or Common's Forgiving Void pull; sent to main. CQ-CMP-36, -37: `trashcans:item_trash_can` target never found (Trash
  Cans jar present). Client log copied to `perf/runs/r1130pub/cli/client_full_latest.log`.
- 10:22 Client judge: PASS CQ-BPT-03, CQ-CC13-01, CQ-LTP-16, -17, CQ-TT-05; owner shots open CQ-TSL-02, CQ-CC13-02,
  -03, CQ-SINK-02, -03, CQ-PS15B-01, -04, CQ-CMP-26, -41; hand looks open CQ-JC-02, -03, CQ-TT-06. BF-FIX CQ-BPT-01
  (counts now 30 / 28 from 7 jars; regex widened) -> rerun PASS. BF-FIX CQ-TT-07 (READ lines carry color codes) ->
  rerun FAIL on the apple pie line (same cause, the first fix missed it) -> runner fix `.*Farmer's Delight` -> rerun
  PASS. BF-FIX CQ-CMP-36, -37 (the row teleported to y 102 before its platform fill; fall 151) -> rerun: every check
  passed, LOOKs with owner shots. CQ-TT-04 BATCH-FAULT: needs a client boot with `paletteDemo = true` (own launch).
  Corpse rows: main's fixer found NumaRevive downs the player on /kill; rows switch to creative around each kill since
  d3db5f151; rerun on a fresh full-pack client.
- 10:24 Full-pack client closed (JFR dump perf/runs/r1130pub/cli/client_full.jfr; channel stop). 10:25 relaunched (pid 1235868) for the Corpse rows on d3db5f151.
- 10:31 Corpse rows rerun (d3db5f151, fresh full-pack client): CQ-CMP-14, -15, -18 to -22, -26 every check passed; LOOKs open (owner shots, text halves for the owner with them). Client closed (JFR dump cli/client_corpse.jfr).
- 10:36 Config client (Delight build 1.1.0+ed36f14dd via --jar, `config/creativecommon-common.toml` paletteDemo true;
  the first launch named the config files without `config/` and wrote them to the game root, relaunched): CQ-TT-04
  PASS, CQ-PL-03 PASS (Apple, Chocolate, Sweet Berry and Pumpkin Pie show "Placeable" once; Creative Delight
  ed36f14dd), CQ-RPI-94 BATCH-FAULT (the copied instance `creativecompat-common.toml` already has `[fleet_footed]`, so
  the carry is skipped, as the row's header warns) -> relaunched 10:41 with `--file` a copy of the instance toml
  without `[fleet_footed]` (`cli/creativecompat-common_nofleet.toml`).
- 10:38 CQ-RPI-94 rerun: every check passed (carry line, Compat fov 0.5, Raspberry Pie key gone); LOOK with owner shots (sprint views). Client closed. Next: Common-alone bare client for CQ-CC13-05 (cli/cli_alone.sh).
- 10:40 CQ-CC13-05 PASS (text: Potion of Health Boost resolved on the Common-alone bare client, 5 jars). Client closed.
- 10:44 Raspberry Pie pair (cli/pair_rps.sh): server `qmodset.py build` rps only + Common, Devtools, KubeJS, Rhino,
  Architectury in `perf/runs/r1130pub/rpsA`; bare client (rps drops) with the Common build jar e6ec141de via --jar.
  Joined; CQ-RPS-05, -09, -14. Caveat (tooling finding): the modset server got the `mods/` Common
  (1.3.0+47f25970b.dirty) and Devtools (a1ec37ac8), not the build jars: the pick's +GLOB adds link the instance's
  `mods/` jars after prep_srv.sh's swaps. Raspberry Pie (the jar under test) is the same on both sides.
- 10:48 Tool fix qmodset.py: a +GLOB add now keeps the jar prep_srv.sh swapped in (the keep-list prune spares add matches, the add skips a jar already there for a pack source); qtests 26/26 passed.
- 11:00 First RPS pair done on the old-Common server: CQ-RPS-05, -09, -14 every check passed, LOOKs (owner shots). Rebuilt rpsA with the fixed qmodset (Common 1.3.0+ed36f14dd, Devtools d761b62d0 on the server; client Common ed36f14dd); rerunning CQ-RPS-05, -09, -14 on it (pair_rps2), then CQ-RPS-15 with its --config.
- 11:03 RUNNER.md re-claimed for the client block (the drives release it at their end; main noticed it idle since 09:56 while clients ran). `perf/runs/r1130pub/claim.sh PHASE ETA` claims between drives; before each drive start the claim is set idle, the drive claims it itself.
- 11:16 RPS pair on Common ed36f14dd (pair_rps2): CQ-RPS-05, -09, -14 every check passed, LOOKs (owner shots); CQ-RPS-15 (pair_rps15, dietLog extraWidth "x") every check passed, LOOK. 11:18 rpsB (same modset plus the rps12 diversity table added to the server's Raspberry Pie copy with rps_fixture.py, re-pinned) for CQ-RPS-12.
- 11:20 CQ-RPS-12 every check passed (one "Diversity table from the server" line), LOOK. Judge of the RPS pairs: all five LOOKs rest on owner shots (test_captures/judgement/qrun_pair_rps2/, qrun_pair_rps15/, qrun_pair_rps12/); text halves consistent. Client block done; SQ-TSY-01 skipped (needs a full-pack dedicated server plus a full-pack client: memory, main agreed). 11:19 rerun pass 4 r1130pubr4 started (SQ-PSM-02, -09, group B).
- 11:25 Late judge: SQ-CMP-12 PASS (step 47, long), SQ-PTH-26 PASS (step 48: pass-through off then on; z26m stuck at x 1009.96 while off). Dropped by the driver as superseded or draft since the plan: SQ-BOT-07, SQ-TN-11, -12, SQ-FCK-19, -20, -21.
- 11:28 Rerun pass 4 step 1: SQ-PSM-02 (081e46578 text) HARNESS -> BATCH-FAULT: its waitlog alternative 'Could not find' matched the restart boot's 'Could not find parent' EventSubclassTransformer lines, so the capture ran before the locate reply ([9888, ~, -9376] after 51 s; the start was logged). Runner fix: waitlog anchored to the locate reply; queued in rerun5.txt.
- 11:30 Rerun pass 4 step 2: SQ-PSM-09 PASS (natspawn rewrite f1a684712, Devtools d761b62d0): squid 2.583 % of 10763, dolphin 2.906 % of 7433, glow squid 3.491 % of 48465 (shares for baby_mobs.md BM-06).
- 11:37 Rerun pass 5: SQ-PSM-02 PASS (located start chunk [618, -586] survives; tower part box towers, trebuchet part box vehicles, the documented list; camps seen in r1130pubr2). A different start at chunk [583, -491] was logged by [meta-structures] and then dropped by placement priority (within 5 chunks of a plains village); /locate did not point at it.
- 11:39 Wave 2 pre-screen (`qprescreen.py --plan-json perf/runs/r1130pub/plan_wave2.json`, output perf/runs/r1130pub/prescreen_wave2.txt): 181 steps, 50 likely findings on 47 rows, all false positives on review (recipe, tag, structure and feature ids read as items; deliberate unloaded teleports; bot spawns that load their own chunks; grid sizes read as coordinates); 89 risk, 615 stale left to the judges. Known history: SQ-MG-18 (jungle locate timeout), SQ-FGD-12m, -15c (Chunky wait timeout) were BATCH-FAULT in r1126q.
- 11:44 Step 60 (long): SQ-DW-03 PASS (deadwood_spruce 344 blocks from the taiga hit, spruce_log 53; deadwood_oak 234 blocks from the forest hit, oak_log 251 with forest trees). Step 61 (SQ-PSM-05) running.
- 11:50 Main drive done (61/61). SQ-PSM-05 (step 61, long) BATCH-FAULT: the ship probes ran at y 300 / 297 (spreadplayers could not place the probe stand on ocean, so the captured y stayed 300) and the wagon stand was never found (server 11 s behind, 8 s sleep after forceload); swamp hut (box witch_huts_full) and Terralith hut (box witch_huts at y -30, -20) behave; the unwrecked_pillager_ships box was never exercised. Needs a row rewrite (fixed y sweep at the located x, z as the Terralith half does, longer wait for the wagon chunk); sent to main.

### 1.3 Summary

Drives: r1130pub (61 steps, 02:04 to 11:47, stopped 05:28 to 06:29 for reruns and 08:20 to 11:36 for reruns and the
client block), reruns r1130pubr28, r1130pubr, r1130pubr2, r1130pubr3, r1130pubr4a, r1130pubr4, r1130pubr5; client block
10:00 to 11:20 (full-pack capture clients with the build jars, a config client, a Common-alone bare client, Raspberry
Pie isolated pairs on `perf/runs/r1130pub/rpsA`, `rpsB`). No perf session. Latest verdict per row (177 rows: the 182
planned minus SQ-BOT-07, SQ-TN-11, -12, SQ-FCK-19, -20, -21 (superseded or draft since the plan) and SQ-TSY-01
(skipped, memory), plus CQ-PL-03 and the lower-boot rows the driver added): **PASS 149, BATCH-FAULT 1 (SQ-PSM-05,
rewrite pending), LOOK 27 (owner shots or hand looks), FAIL 0.**

Product faults found and fixed by main's fixers during the run (each rerun PASS): Compat 07f473d6d (BlockRunner tiers for
the last untiered walkable blocks, SQ-BRA-03), bb3e3268f (carts and boats took the web slowdown twice a tick,
SQ-PTH-15), 849d1fc07 (Melting took Snow! Real Magic's gravity tick as a melt tick; dim magma counted, SQ-PS15-17 to
-21), e6ec141de (Cozy's improved_cat missing from `#creativecompat:snow_layer_light`, SQ-PS15B-23); Creative Delight
ed36f14dd (Apple Pie's doubled "Placeable" line, CQ-PL-03). Row faults fixed by main's fixers: SQ-FSD-04 (Lootr
barrels), SQ-PS15-27 / -27b (Supplementaries stick), SQ-BRA-05 to -07 (perfBot fall re-read), SQ-PS15B-28 (strip
fixture, say-line volumes), SQ-PTH-02 (bot lanes), SQ-PSM-02, -09 (rewrites, natspawn verb), Corpse rows CQ-CMP-14 to
-26 (NumaRevive downs a survival player on /kill). Tool fixes by the runner: `qrerun.py` (same-id draft run-log entry),
`qmodset.py` (+GLOB adds keep prep's dev-jar swap).

Owner shots and hand looks left open: CQ-TSL-02, CQ-CC13-02, -03, CQ-SINK-02, -03, CQ-PS15B-01, -04, CQ-CMP-14, -15,
-18, -19, -20, -21, -22, -26, -36, -37, -41, CQ-RPI-94, CQ-RPS-05, -09, -12, -14, -15 (shots under
`test_captures/judgement/qrun_*`); hand: CQ-JC-02, -03, CQ-TT-06. Not run: SQ-TSY-01 (needs a full-pack dedicated
server plus a full-pack client; memory), SQ-SV-01's Myalite viaduct half (by hand).

Jars waiting to be installed (`python3 tools/jarstamp.py pending`, main installs them after RUNNER.md is released): Creative Common 1.3.0+ed36f14dd.2611301030, Creative Compat 1.0.0+ed36f14dd.2611301030 (contains e6ec141de), Creative Delight 1.1.0+ed36f14dd.2611301030, Creative Devtools 1.0.0+d761b62d0.2611301002. `mods/` still has Common 47f25970b.dirty, Compat 6945d7077, Delight 6ea2072a4, Devtools a1ec37ac8. Run steps used the build jars through prep_srv.sh swaps (per step in `sNN/pinned.json`): 6945d7077 to step 27, fa7473f6b 28 and 29, 07f473d6d 30 to 49, bb3e3268f 50 to 58, 849d1fc07 step 59, ed36f14dd steps 60 and 61; the rerun passes 849d1fc07, e6ec141de and ed36f14dd; clients took them with `--jar`.

### 1.4 Verdicts

| ID | Result | Latest RES | History |
|---|---|---|---|
| CQ-BPT-01 | PASS | r1130pub/cli/bpt_r | BATCH-FAULT, PASS |
| CQ-BPT-03 | PASS | r1130pub/cli/bpt | PASS |
| CQ-CC13-01 | PASS | r1130pub/cli/cc13 | PASS |
| CQ-CC13-02 | LOOK | r1130pub/cli/cc13 | LOOK |
| CQ-CC13-03 | LOOK | r1130pub/cli/cc13 | LOOK |
| CQ-CC13-05 | PASS | r1130pub/cli/cc13_05 | PASS |
| CQ-CMP-14 | LOOK | r1130pub/cli/cmp_corpse | FAIL, FAIL, LOOK |
| CQ-CMP-15 | LOOK | r1130pub/cli/cmp_corpse | FAIL, LOOK |
| CQ-CMP-18 | LOOK | r1130pub/cli/cmp_corpse | FAIL, LOOK |
| CQ-CMP-19 | LOOK | r1130pub/cli/cmp_corpse | FAIL, LOOK |
| CQ-CMP-20 | LOOK | r1130pub/cli/cmp_corpse | FAIL, LOOK |
| CQ-CMP-21 | LOOK | r1130pub/cli/cmp_corpse | FAIL, LOOK |
| CQ-CMP-22 | LOOK | r1130pub/cli/cmp_corpse | FAIL, LOOK |
| CQ-CMP-26 | LOOK | r1130pub/cli/cmp_corpse | LOOK, LOOK |
| CQ-CMP-36 | LOOK | r1130pub/cli/cmp_r2 | BATCH-FAULT, LOOK |
| CQ-CMP-37 | LOOK | r1130pub/cli/cmp_r2 | BATCH-FAULT, LOOK |
| CQ-CMP-41 | LOOK | r1130pub/cli/cmp | LOOK |
| CQ-JC-02 | LOOK | r1130pub/cli/jc | LOOK |
| CQ-JC-03 | LOOK | r1130pub/cli/jc | LOOK |
| CQ-LTP-16 | PASS | r1130pub/cli/lt | PASS |
| CQ-LTP-17 | PASS | r1130pub/cli/lt | PASS |
| CQ-PL-03 | PASS | r1130pub/cli/pl03 | PASS |
| CQ-PS15B-01 | LOOK | r1130pub/cli/ps15b | LOOK |
| CQ-PS15B-04 | LOOK | r1130pub/cli/ps15b | LOOK |
| CQ-RPI-94 | LOOK | r1130pub/cli/rpi94b | FAIL, LOOK |
| CQ-RPS-05 | LOOK | r1130pub/cli/pair_rps2 | LOOK, LOOK |
| CQ-RPS-09 | LOOK | r1130pub/cli/pair_rps2 | LOOK, LOOK |
| CQ-RPS-12 | LOOK | r1130pub/cli/pair_rps12 | LOOK |
| CQ-RPS-14 | LOOK | r1130pub/cli/pair_rps2 | LOOK, LOOK |
| CQ-RPS-15 | LOOK | r1130pub/cli/pair_rps15 | LOOK |
| CQ-SINK-02 | LOOK | r1130pub/cli/sink | LOOK |
| CQ-SINK-03 | LOOK | r1130pub/cli/sink | LOOK |
| CQ-TSL-02 | LOOK | r1130pub/cli/bpt | LOOK |
| CQ-TT-04 | PASS | r1130pub/cli/tt04 | BATCH-FAULT, PASS |
| CQ-TT-05 | PASS | r1130pub/cli/tt | PASS |
| CQ-TT-06 | LOOK | r1130pub/cli/tt | LOOK |
| CQ-TT-07 | PASS | r1130pub/cli/tt_r2 | BATCH-FAULT, FAIL, PASS |
| SQ-BPT-01 | PASS | r1130pub/s00_res | PASS |
| SQ-BRA-01 | PASS | r1130pub/s01_res | PASS |
| SQ-BRA-02 | PASS | r1130pubr2/s00_res | PASS, PASS |
| SQ-BRA-03 | PASS | r1130pubr2/s00_res | FAIL, BATCH-FAULT, PASS |
| SQ-BRA-04 | PASS | r1130pub/s01_res | PASS |
| SQ-BRA-05 | PASS | r1130pubr/s00_res | PASS, PASS |
| SQ-BRA-06 | PASS | r1130pubr/s01_res | BATCH-FAULT, PASS |
| SQ-BRA-07 | PASS | r1130pubr/s01_res | BATCH-FAULT, PASS |
| SQ-CC13-07 | PASS | r1130pub/s36_res | PASS |
| SQ-CC13-08 | PASS | r1130pub/s27_res | PASS |
| SQ-CC13-09 | PASS | r1130pub/s27_res | PASS |
| SQ-CC13-10 | PASS | r1130pub/s27_res | PASS |
| SQ-CDV-02 | PASS | r1130pub/s22_res | PASS |
| SQ-CDV-04 | PASS | r1130pub/s22_res | PASS |
| SQ-CGE-17 | PASS | r1130pubr2/s01_res | BATCH-FAULT, PASS |
| SQ-CGE-18 | PASS | r1130pub/s53_res | PASS |
| SQ-CMP-04 | PASS | r1130pub/s02_res | PASS |
| SQ-CMP-05 | PASS | r1130pub/s02_res | PASS |
| SQ-CMP-07 | PASS | r1130pub/s02_res | PASS |
| SQ-CMP-08 | PASS | r1130pub/s02_res | PASS |
| SQ-CMP-12 | PASS | r1130pub/s46_res | PASS |
| SQ-CMP-34 | PASS | r1130pub/s20_res | PASS |
| SQ-CMP-35 | PASS | r1130pub/s03_res | PASS |
| SQ-CMP-40 | PASS | r1130pub/s04_res | PASS |
| SQ-CMP-45 | PASS | r1130pub/s56_res | PASS |
| SQ-DB-00 | PASS | r1130pub/s08_res | PASS |
| SQ-DB-01 | PASS | r1130pub/s08_res | PASS |
| SQ-DW-02 | PASS | r1130pub/s55_res | PASS |
| SQ-DW-03 | PASS | r1130pub/s59_res | PASS |
| SQ-ENC-03 | PASS | r1130pub/s16_res | PASS |
| SQ-ENC-04 | PASS | r1130pub/s24_res | PASS |
| SQ-FSD-03 | PASS | r1130pub/s25_res | PASS |
| SQ-FSD-04 | PASS | r1130pubr/s12_res | BATCH-FAULT, PASS |
| SQ-FSD-05 | PASS | r1130pub/s25_res | PASS |
| SQ-FSD-06 | PASS | r1130pub/s25_res | PASS |
| SQ-FSD-08 | PASS | r1130pub/s25_res | PASS |
| SQ-IP-19 | PASS | r1130pub/s28_res | PASS |
| SQ-IP-20 | PASS | r1130pub/s28_res | PASS |
| SQ-IP-21 | PASS | r1130pub/s28_res | PASS |
| SQ-JC-01 | PASS | r1130pub/s06_res | PASS |
| SQ-LE-06 | PASS | r1130pub/s55_res | PASS |
| SQ-MELT-11 | PASS | r1130pub/s54_res | PASS |
| SQ-MELT-19 | PASS | r1130pub/s54_res | PASS |
| SQ-MELT-20 | PASS | r1130pub/s54_res | PASS |
| SQ-META31-04b | PASS | r1130pub/s48_res | PASS |
| SQ-MT-02 | PASS | r1130pub/s19_res | PASS |
| SQ-MT-04 | PASS | r1130pub/s51_res | PASS |
| SQ-MT-05 | PASS | r1130pub/s51_res | PASS |
| SQ-MT-06 | PASS | r1130pub/s51_res | PASS |
| SQ-NCH-02 | PASS | r1130pub/s06_res | PASS |
| SQ-PA-01 | PASS | r1130pub/s07_res | PASS |
| SQ-PA-02 | PASS | r1130pub/s07_res | PASS |
| SQ-PA-03 | PASS | r1130pub/s07_res | PASS |
| SQ-PA-04 | PASS | r1130pub/s07_res | PASS |
| SQ-PF-07 | PASS | r1130pub/s18_res | PASS |
| SQ-PF-08 | PASS | r1130pub/s18_res | PASS |
| SQ-PF-09 | PASS | r1130pub/s18_res | PASS |
| SQ-PF-10 | PASS | r1130pubr2/s02_res | BATCH-FAULT, BATCH-FAULT, PASS |
| SQ-PF-11 | PASS | r1130pubr/s02_res | BATCH-FAULT, PASS |
| SQ-PF-12 | PASS | r1130pubr/s02_res | BATCH-FAULT, PASS |
| SQ-PF-13 | PASS | r1130pub/s18_res | PASS |
| SQ-PFS-03 | PASS | r1130pub/s42_res | PASS |
| SQ-PS15-17 | PASS | r1130pubr3/s00_res | FAIL, PASS, PASS |
| SQ-PS15-18 | PASS | r1130pubr3/s00_res | BATCH-FAULT, PASS, PASS |
| SQ-PS15-19 | PASS | r1130pubr3/s00_res | FAIL, PASS, PASS |
| SQ-PS15-21 | PASS | r1130pubr3/s00_res | FAIL, BATCH-FAULT, PASS |
| SQ-PS15-27 | PASS | r1130pubr/s03_res | PASS |
| SQ-PS15-27b | PASS | r1130pubr2/s04_res | BATCH-FAULT, BATCH-FAULT, PASS |
| SQ-PS15B-01 | PASS | r1130pub/s31_res | PASS |
| SQ-PS15B-02 | PASS | r1130pub/s31_res | PASS |
| SQ-PS15B-03 | PASS | r1130pub/s31_res | PASS |
| SQ-PS15B-04 | PASS | r1130pub/s31_res | PASS |
| SQ-PS15B-05 | PASS | r1130pubr/s05_res | BATCH-FAULT, PASS |
| SQ-PS15B-06 | PASS | r1130pub/s31_res | PASS |
| SQ-PS15B-07 | PASS | r1130pub/s31_res | PASS |
| SQ-PS15B-08 | PASS | r1130pub/s31_res | PASS |
| SQ-PS15B-10 | PASS | r1130pub/s31_res | PASS |
| SQ-PS15B-11 | PASS | r1130pub/s31_res | PASS |
| SQ-PS15B-13 | PASS | r1130pub/s39_res | PASS |
| SQ-PS15B-23 | PASS | r1130pubr4a/s00_res | BATCH-FAULT, BATCH-FAULT, BATCH-FAULT, PASS |
| SQ-PS15B-26 | PASS | r1130pub/s45_res | PASS |
| SQ-PS15B-28 | PASS | r1130pubr3/s02_res | BATCH-FAULT, BATCH-FAULT, BATCH-FAULT, PASS |
| SQ-PSM-02 | PASS | r1130pubr5/s00_res | BATCH-FAULT, BATCH-FAULT, BATCH-FAULT, PASS |
| SQ-PSM-03 | PASS | r1130pubr2/s09_res | BATCH-FAULT, PASS |
| SQ-PSM-04 | PASS | r1130pub/s50_res | PASS |
| SQ-PSM-05 | BATCH-FAULT | r1130pub/s60_res | BATCH-FAULT |
| SQ-PSM-09 | PASS | r1130pubr4/s01_res | BATCH-FAULT, FAIL, PASS |
| SQ-PST-03 | PASS | r1130pub/s43_res | PASS |
| SQ-PST-11b | PASS | r1130pub/s43_res | PASS |
| SQ-PST-12 | PASS | r1130pub/s50_res | PASS |
| SQ-PTH-02 | PASS | r1130pubr3/s03_res | BATCH-FAULT, BATCH-FAULT, BATCH-FAULT, PASS |
| SQ-PTH-03 | PASS | r1130pub/s32_res | PASS |
| SQ-PTH-09 | PASS | r1130pub/s33_res | PASS |
| SQ-PTH-10 | PASS | r1130pub/s33_res | PASS |
| SQ-PTH-11 | PASS | r1130pub/s33_res | PASS |
| SQ-PTH-15 | PASS | r1130pubr2/s08_res | BATCH-FAULT, BATCH-FAULT, PASS |
| SQ-PTH-17 | PASS | r1130pub/s33_res | PASS |
| SQ-PTH-18 | PASS | r1130pub/s33_res | PASS |
| SQ-PTH-21 | PASS | r1130pub/s23_res | PASS |
| SQ-PTH-23 | PASS | r1130pubr/s08_res | BATCH-FAULT, PASS |
| SQ-PTH-24 | PASS | r1130pub/s23_res | PASS |
| SQ-PTH-26 | PASS | r1130pub/s47_res | PASS |
| SQ-PTH-29 | PASS | r1130pub/s37_res | PASS |
| SQ-RPI-09 | PASS | r1130pub/s09_res | PASS |
| SQ-RPI-14 | PASS | r1130pub/s10_res | PASS |
| SQ-RPI-92 | PASS | r1130pub/s38_res | PASS |
| SQ-RPI-96 | PASS | r1130pub/s11_res | PASS |
| SQ-RPI-97 | PASS | r1130pub/s38_res | PASS |
| SQ-RPS-11 | PASS | r1130pub/s12_res | PASS |
| SQ-RPS-16 | PASS | r1130pub/s13_res | PASS |
| SQ-SG-01 | PASS | r1130pub/s14_res | PASS |
| SQ-SG-02 | PASS | r1130pub/s14_res | PASS |
| SQ-SG-03 | PASS | r1130pub/s14_res | PASS |
| SQ-SNP-01 | PASS | r1130pub/s21_res | PASS |
| SQ-SNP-02 | PASS | r1130pub/s21_res | PASS |
| SQ-SNP-03 | PASS | r1130pub/s21_res | PASS |
| SQ-SNP-04 | PASS | r1130pub/s21_res | PASS |
| SQ-SNP-05 | PASS | r1130pub/s21_res | PASS |
| SQ-SNP-06 | PASS | r1130pub/s35_res | PASS |
| SQ-SV-01 | PASS | r1130pubr/s10_res | BATCH-FAULT, PASS |
| SQ-SY-08 | PASS | r1130pub/s08_res | PASS |
| SQ-SY-09 | PASS | r1130pubr/s09_res | BATCH-FAULT, PASS |
| SQ-SY-10 | PASS | r1130pubr/s09_res | BATCH-FAULT, PASS |
| SQ-SY-11 | PASS | r1130pubr/s09_res | BATCH-FAULT, PASS |
| SQ-SY-12 | PASS | r1130pubr/s09_res | BATCH-FAULT, PASS |
| SQ-TER-01b | PASS | r1130pub/s48_res | PASS |
| SQ-TI-00 | PASS | r1130pubr/s09_res | BATCH-FAULT, PASS |
| SQ-TL-10 | PASS | r1130pub/s06_res | PASS |
| SQ-TPF-00 | PASS | r1130pub/s15_res | PASS |
| SQ-TPF-01 | PASS | r1130pub/s15_res | PASS |
| SQ-TPF-10 | PASS | r1130pub/s15_res | PASS |
| SQ-TPF-11 | PASS | r1130pub/s15_res | PASS |
| SQ-TPF-12 | PASS | r1130pub/s15_res | PASS |
| SQ-TPF-13 | PASS | r1130pub/s15_res | PASS |
| SQ-TPF-15 | PASS | r1130pubr/s11_res | BATCH-FAULT, PASS |
| SQ-TPF-16 | PASS | r1130pub/s15_res | PASS |
| SQ-TPF-17 | PASS | r1130pub/s15_res | PASS |
| SQ-TPF-18 | PASS | r1130pub/s15_res | PASS |
| SQ-TPF-19 | PASS | r1130pub/s34_res | PASS |
| SQ-WT-02 | PASS | r1130pub/s17_res | PASS |

## 2. r1130w2: wave 2, rows naming Common, Compat or Raspberry Pie with other jars (owner request, 2026-11-30)

Owner instruction relayed by main (08:1x): after r1130pub, run `perf/runs/r1130pub/plan_wave2.json`: 1237 rows (181
steps: 1073 server, 73 worldgen, 8 long or longwait, 83 client) whose `@@jars` name Common, Compat or Raspberry Pie
alongside other jars (mostly Creative Delight, Brewing, Engineering, Worldgen), not in r1130pub's plan; owner,
superseded and draft rows left out; cheapest first. Runs until the owner stops it. Same runner, unattended; estimate
14 h to 84 h (row estimates). Results `perf/runs/r1130w2/`. No perf session. Jars: the build jars prep swaps in
(Common, Compat, Delight ed36f14dd, Devtools d761b62d0 at the start); `mods/` unchanged until main installs.

### 2.1 Run notes

- 11:39 Pre-screen: 50 likely findings, all false positives (section 1.2, 11:39). 11:50 `qclean.py --old --apply`
  2.4 GB, 30 GB free (the drive needs about 0.3 GB per step: finished, judged steps of this run get their `srv/` data
  deleted by hand as the run goes, skill "Disk space and cleanup" step 3).
- 11:50 Drive r1130w2 started: 284 steps (sections split by world group and boot), 1154 server rows, 83 client rows skipped for a later client block. RUNNER.md claimed by the drive.
- 12:00 Main: SQ-PSM-05 rewritten (334e04a61: y sweeps, say-marker waits, 8 ship locates with a crew classifier, anchored reject); queued in perf/runs/r1130w2/rerun.txt for the first wave 2 rerun pass.
- 12:03 Main: SQ-PSM-05 judging notes: no pillager-crew ship among the 8 locates (about 1 run in 10) = BATCH-FAULT, rerun once; a count failing only on the boat pool text -> quote the real line to main first.
- 12:12 Judge w2-1 (steps 1, 2: ATC, BBQF section 1, 31 rows): PASS 28, BATCH-FAULT 3, FAIL 0. BF-FIX SQ-VTDA-11
  (`shared=0` too strict: every item shares the catch-all any-food recipes biomancy:digesting/nutrient_paste_* and
  solraspberrypie:diet_log -> `shared=\d+` plus a reject on `alone=true`; queued). SQ-SALT2-06 BATCH-FAULT, not proven
  (salt block gone, snow stayed: probably Salt's Dissolving from the melt water at randomTickSpeed 1000; fix idea:
  `randomtick ... nofluids` on the ice and snow cells plus state reads). SQ-VP-06 BATCH-FAULT: docs and data disagree
  (pepper_jam / relish soft fluids list only the mason jar; the row fills a glass bottle) -> owner question, TODO
  `ports/vintageport #1`. SQ-ATC-02's pass text is stale (probe prints FAIL with 50 entries, by design since gear/tuning
  #14; the expect accepts any verdict word).
- 12:16 Main: a standing wave 2 row fixer has SQ-VP-06, SQ-SALT2-06, SQ-ATC-02; the runner keeps fixing simple batch
  faults in-run and sends the rest to main in batches.
- 12:25 Successor runner took over (previous runner out of context). Judged steps 3, 4, 6 (s02, s03, s05: CBA
  sections 1 A and B, 17 rows): PASS 17. LOOKs: SQ-CBA-16 68 mixes vs 45 (SQ-CBA-06), SQ-CBA-17 winemaker 34 vs 21
  (chain boot), SQ-CBA-18 no quark / fruitsdelight / supplementaries in the 48 absent-mods lines. Main: SQ-CBA-14 was
  a row fault (77f2cb96c, `bootreject Done`), queued in rerun.txt for pass w2r2.
- 12:26 `w2_clean.py --apply` (s00, s02, s03, s05 `srv/` data), 28 GB free.
- 12:43 Rerun pass w2r1 done (12:19 to 12:43, 4 steps), r1130w2 resumed at step 7 (CBB). Judged: PASS 5 of 5.
  SQ-ATC-02, SQ-VTDA-11, SQ-VP-06 PASS by checks; SQ-SALT2-06 LOOK PASS (creativedelight-common.toml
  `SaltBlockMeltingEnabled = false`); SQ-PSM-05 LOOK PASS (crews 7 villager, 1 pillager at -2832,10240, none unprobed;
  wagon -307 75 3478 and swamp hut -2013 81 1140 `box witch_huts_full` as parts of meta/witch_cart_caravan and
  meta/witch_coven; Terralith hut -48 -35 -48 `box witch_huts`; all 10 chunk reads loaded=true).
- 12:58 Judged steps 7 to 12 (s06 to s11: CBB, CBC section 1, 15 rows): PASS 15. LOOKs: SQ-CBB-05 (kippers n=0,
  `#forge:raw_fishes` holds `miners_delight:tentacles`), SQ-CBC-02 (9 skipped NCH lines left: pink_lemonade and
  azalea_tea inputs, vdPickling leather_from_fermenting, 2 ceBaking cake_base, the seq test; `quark` not absent because
  the chain set has Quark).
- 13:15 Judged steps 13 to 18 (s12 to s17: CBC, CBO, CBP section 1, 23 rows; judge agent for the LOOKs): PASS 23.
  Row text note for main: SQ-CBO-10 (CBO.qb, "all true except quark:resilience and restfulness") contradicts its own
  parenthetical; both potions are registered (doc-only).
- 12:43 Step 5 (SQ-CBA-14, row fixed in 77f2cb96c) rerun by the resumed drive: PASS (the failed boot is the
  expected FML dependency stop); dropped from rerun.txt.
- 13:47 Judged steps 19 to 27 (s18 to s26: CBP, CC, CC12, CCO, CDB, CDFL, CDFW, 59 rows; 2 judge agents): PASS 57,
  BATCH-FAULT 2. BF-FIX SQ-CCO-03: no bot existed (SQ-CCO-01 spawns none), so `execute at s5pb1 run fill` ran nothing
  -> the row spawns its own bot and forceloads 0 0 first (CCO.qb); queued. SQ-CBP-07 BATCH-FAULT, not simple: the
  scratch server copies the already-migrated config/, so the `[swaps] config sections` carry-over never runs (its
  end-state checks passed); siblings SQ-CAL-09, SQ-CBJ4-02 are @superseded by the 2026-11-18 owner ruling -> main.
  Stale baselines in row text (SQ-CDB-01 49 merges / 52 recipes, SQ-CDFW-01 338 servings, SQ-CC12-01/-03 say 1.2.0)
  -> main for a doc pass.
- 13:49 Main: the row fixer cuts SQ-CBP-07 to its end-state checks and fixes the stale texts (SQ-CBO-10, SQ-CDB-01,
  SQ-CDFW-01, SQ-CC12-01, -03); main sends the ids to rerun. SQ-CDFW-02: `/dumpall` on a full-pack server if a later
  step boots one anyway (copy back the server-safe dumps), otherwise at the end. CCO.qb fix committed in 1598a72c3.
- 13:50 Row fixer batch 3 (2332d06b9, row text): SQ-CBP-07, SQ-CBO-10, SQ-CDB-01, SQ-CDFW-01, SQ-CC12-01, -03 queued;
  SQ-CDFW-02 held until a `/dumpall`. Rerun pass w2r2 started (these 6 + SQ-CCO-03; list perf/runs/r1130w2/rerun2.txt,
  plan rerun2.plan.json, log perf/runs/r1130pub/chain_r1130w2r2.log); wave 2 stops after step 28 and resumes after.
- 14:17 Rerun pass w2r2 done (14:05 to 14:17), wave 2 resumed at step 29. Judged w2r2 and step 28 (s27, CDJ, 7
  rows; judge agent): PASS 14 of 14. SQ-CBP-07 end-state diff vs configs_edited: identical except a generated
  `levelCaps` default in `[effects]`. SQ-CCO-03 judged on the fill (25 blocks); `//set` needs a player. For the end
  `/dumpall`: SQ-CDJ-09 read the 2026-11-19 instance dump (miners_delight 51 items vs 69 in creative_delight.md); SQ-CDJ-09
  and -12 error baselines (r1101, r1102) are in no run doc, compared with r1120nv s10 (346 ERROR; now 379, third-party).
- 15:05 Disk (main alert, 22 GB free, about 2 GB per half hour). `w2_clean.py` hung since 12:26: `shutil.rmtree` on the
  step's `srv/in.fifo` blocks opening the FIFO, so nothing past the first step was deleted. Fixed (non-directories are
  unlinked) and rerun: s00 to s26 except s01, s18, s23 (kept or open), plus s37: 22 -> 24 GB. Then by hand (list
  perf/runs/r1130w2/cleanup_2026-11-30.txt, 1281 paths): `srv/` data except logs and crash-reports of r1130pub (written
  back) and the judged passes r1130w2r1, r1130w2r2: 24 -> 35 GB. `qclean.py --old --need 20` found nothing to take.
- 15:15 Judged steps 29 to 40 (s28 to s39 without s37: CDJ4, JSL, LEM, CEN, CEQ, CMG, CFR, CGE, CIF, CM, CMV, CSN,
  DCM, 59 rows; 2 judge agents): PASS 56, INCONCLUSIVE 2, BATCH-FAULT 1. BF-FIX SQ-CM-31: biomancy digesting and
  solraspberrypie:diet_log take any food, so each tentacle item shows `shared=2` -> `shared=\d+` plus a reject on any
  other namespace (CM.qb, same cause as SQ-VTDA-11); queued. SQ-CEN-05 INCONCLUSIVE (chest half needs the carried
  1.1.09 save, as on 2026-11-23) and SQ-CEQ-04 INCONCLUSIVE (`rdetail` prints no step fluid amounts) -> main. Main
  items: SQ-DCM-02 `[absent mods] ... slpash_milk` (milk.js replaceInput uses `slpash_milk:` but the jar's mod id is
  `splash_milk`); stale row text SQ-CEN-01 (1.1.0, mixin counts), SQ-DCM-02 @pass. Two `[fgdtest] FAIL stomach ... Weak
  Stomach` lines from zz_fungi_probe.js sit in the s36 log (their rows run in a later step).

- 15:18 Successor runner 3 took over. Judged steps 41, 42 (s40, s41: SQ-CBS-02, DEP, 8 rows; judge agent): PASS 8.
  SQ-DEP-04 note: an unknown third-party mixin loads the client class BlockEntityRendererProvider$Context on the
  server (s41 srv latest.log lines 79-80), the usual optional-class warning.
- 15:18 Row fixer batch 4 (ed08320dc, e54f2630d): SQ-DCM-02, SQ-CEQ-04, SQ-CEN-01, SQ-CEN-05 plus SQ-CM-31 -> rerun pass
  w2r3 (perf/runs/r1130w2/rerun3.txt, rerun3.plan.json, log perf/runs/r1130pub/chain_r1130w2r3.log), STOP written
  15:18, runs after step 43 (EFX). New build jars from here on: Common 1.3.0+89638bd4e.dirty-468167.2611301515 (Splash
  Milk alias in has.js), Devtools 1.0.0+89638bd4e.dirty-df1ccd.2611301515 (rdetail step fluids); built from a tree
  dirty with other sessions' work: w2r3 is the first pass on them, and wave 2 from step 44 on uses them too.
- 15:2x Row fixer batch 5 (fd9446641, Miner's Delight count 51): SQ-CDJ-09, SQ-MDP-05 added to w2r3 before it
  started (7 rows in 6 sections).
- 15:30 Judged step 43 (s42, EFX section 1, 12 rows; judge agent): PASS 12. Stale LOOK text in EFX.qb for main:
  SQ-EFX-08 (Poison duration is phase-dependent, read 5 not about 200), SQ-EFX-07 (tickwarp 620 overshoots, read is
  100 to 190 ticks after the reset), SQ-EFX-09 (Health read 5 s after the give includes 4 Poison ticks), SQ-EFX-13
  (dragon horse armor gives Regeneration, Health Boost, Resistance, not Fire Resistance).
- 15:27 Successor runner 4 took over (w2r3 at step 4 of 6). EFX row text items (15:30 line) sent to main as batch 6.
- 15:45 Pass w2r3 done (15:20 to 15:36, 6 steps), wave 2 resumed at step 44. Judged (judge agent): PASS 5, INCONCLUSIVE 2. SQ-CEQ-04 PASS: first live `rdetail fluids=` (44 step lines, e.g. `fluids=in:create:potion@500mB`; n=168). SQ-DCM-02 PASS (no slpash_milk in `[absent mods]`; 33242 recipe rows vs 32224 in the 2026-11-19 dump, re-check after the end `/dumpall`). SQ-CEN-01, -05, SQ-CM-31 PASS. SQ-CDJ-09, SQ-MDP-05 INCONCLUSIVE, held for the end `/dumpall` (miners_delight 51). Jars Common 1.3.0+89638bd4e.dirty-468167.2611301515, Devtools 1.0.0+89638bd4e.dirty-df1ccd.2611301515: nothing new failed. Main 15:4x: new row SQ-EFX-18 (ddf6d41df) queued in rerun.txt.

- 2026-11-30 16:15 Judged s43 to s47 (scratch-judge, Common 1.3.0+89638bd4e.dirty-468167.2611301515, Devtools 1.0.0+89638bd4e.dirty-df1ccd.2611301515):
  - s43 (EFX section 2): PASS 3. s44 (ENGM B): PASS 1, BATCH-FAULT 1. s45 (ENGM A): BATCH-FAULT 1. s46 (FCK 1 A): PASS 24, FAIL 1. s47 (FDI 1): PASS 5.
  - BF-FIX SQ-ENGM-04: its diff ran [surface] to end of file because Compat's toml lists [vein_undo] before [surface]; now compares [surface.speed] only (only flora and furniture added); rerun queued.
  - BF-FIX SQ-ENGM-05: the chain set has no fruit mods, so the Mixed Berry Smoothie skip line (empty blue_or_purple) is expected (smoothies.md: absent fruit mod, no recipe); the row ignores that one line; rerun queued.
  - SQ-FCK-13 passed (6 then 3 honeycomb); its row counted a debug.log string that never prints, now counts the latest.log reload line (no rerun).
  - FAIL SQ-FCB-09 (product finding, left open): breaking the cooking pot also drops loose hearthandharvest:corn_husk x2 (r1123cd: pot only); item contents unchanged; cause not found.
- 2026-11-30 16:55 Judged s48 to s50 (scratch-judge, Common 1.3.0+89638bd4e.dirty-468167.2611301515, Devtools 1.0.0+89638bd4e.dirty-df1ccd.2611301515):
  - s48 (FO 1 A): PASS 15, BATCH-FAULT 1. BF-FIX SQ-VNG-01: expect `alone=0 shared=0` too strict (the bottle shows shared=2, the generic biomancy digesting and diet_log recipes, the jar too); FO.qb now `shared=\d+`; queued in rerun.txt.
  - s49 (FO 6 A): PASS 1.
  - s50 (GLD 1 A): PASS 37, BATCH-FAULT 1. BF-FIX SQ-ENM-01: the pack grep reads logs that only a /datapack list fills; GLD.qb gets `> datapack list enabled` before it; queued in rerun.txt. Row text refreshed to the docs: SQ-ENM-03 (no Shulker Bowl back without Ender's 1.2.2, ends_delight.md 5.9), SQ-GLD-08 (23 shaped golden recipes), SQ-SLT-04 (285 floor). SQ-GLD-07 PASS with the cooldown lengths not measurable (one on-reading).

- 2026-11-30 17:10 Judged pass w2r4 (perf/runs/r1130w2r4, scratch-judge): PASS 5 (SQ-EFX-18: 7 dragon-set effects, Fire Resistance ShowIcon 0b; SQ-ENGM-04: [surface.speed] differs only by added keys flora, furniture; SQ-ENGM-05: 117 transition items, 0 failed recipes, no Compat/Delight ERROR; SQ-FCB-09: pots and kettle keep contents, copper-pot bottle drops loose, no stray husks; SQ-FCK-18: n=0 top halves, drops corn 18, seeds 36, husk 3). No faults, no reruns queued.
- 2026-11-30 judge w2-5 (s51_res to s54_res, steps 52 to 55; Common 1.3.0+89638bd4e.dirty-468167.2611301515, Devtools 1.0.0+89638bd4e.dirty-df1ccd.2611301515):
  - Step 52 (GSH): PASS 7. GSH-01 fragments now 11 files/57 entries (9/55 on 2026-11-21, Delight and Loot gained fragments), no glass_shards skip.
  - Step 53 (HH section 3 group): PASS 9, BATCH-FAULT 1 (s52_res; SPD-01 to -04 pass at 24 wheat/itemCount 6, HH-440b, FDI-03b PASS). SQ-DEP-02 (rerun) BATCH-FAULT: no @modset, boots the full pack with Creative Brewing, so the creativedelight:mods/vinery pack line is expected; needs a set without creativebrewing (modset change, not simple; rewrite pass, as 2026-11-21).
  - Step 54 (IDS): PASS 1 (s53_res; lint 0 flagged, client plugin_toggle half is CQ-IDS-01's).
  - Step 55 (IMS): PASS 2, BATCH-FAULT 1 (s54_res). BF-FIX SQ-IMS-03: mgcore and fdtest coffee 1 fail each = the any-food catch-all recipes solraspberrypie:diet_log and biomancy:digesting/nutrient_paste_from_digesting_* (every edible, not purged ids) -> both probes skip them; IMS-01/-03 text refreshed (327 pack merges, 49 CD, 4 registered); queued in rerun.txt. KubeJS recipe event 185.9 ms (IMS-02).
- 2026-11-30 judge w2-6 (r1130w2r5 and s55_res to s57_res; Common 1.3.0+89638bd4e.dirty-468167.2611301515, Devtools 1.0.0+89638bd4e.dirty-df1ccd.2611301515):
  - Pass r1130w2r5: PASS 4 (SQ-DEP-02 no-Brewing boot with the vinery bootrejects: setblock fails, omelet absent, corn maze 5 rolls give items, 8 grape bush skip WARNs for creativesplit/deps #27; SQ-VNG-01 vinegar can recipes in the uses list; SQ-ENM-01 repackedEnds-04 only, `enders_upstream_data` listed, assets pack is client-only so the old "both packs" look text was stale; SQ-IMS-03 [itemMerges] pack 327 and creativedelight 49 once each after the reload).
  - Step 56 (IWF, s55_res): PASS 3 (IWF-02: 22 leaf piles, grass 0, leaves decayed, same shape as the 2026-10-31 passes; look text corrected; IWF-04: grass_block 289, leaf piles 0).
  - Step 57 (KT, s56_res): PASS 2, BATCH-FAULT 1, FAIL 1. BF-FIX SQ-KT-24: `/item replace` refuses the rack ("not a container", Forge ItemHandler cap; same cause as 2026-11-01 KT-24b) -> `data merge block` with ItemHandler Items (KT.qb); queued in rerun.txt. FAIL SQ-KT-25: kttest 31 PASS / 3 FAIL (KT-01 oven burns oil burnTime 0/0 with the 3 oil still in the fuel slot, KT-04a, KT-04b), kctest 9 of 9; 2026-11-01 was 34 of 34; the oven never started (not the known KT-15d / KT-17 fails). Cause unproven (oven chunk not ticking with no player, or an oven regression); not fixed. Log perf/runs/r1130w2/s56_res/rows/SQ-KT-25.log.
  - Step 58 (MB, s57_res, two boots): PASS 7 (MBX-02 5 UUIDs, MBX-03 until 940 = 740 + 200 cooldown, MBX-05 both tags, MBX-06 drill Speed -16 and box intact). MBX-05 hardness is a client check (CQ-MBX-08); docs disagree (changelog 1.1.05 says 25, row pass line and mob_block_tweaks.md say obsidian 50).

### 2.2 Resume note (for a successor runner)

- Drive `r1130w2` runs detached (`qrun.py drive status r1130w2`; resume after a dead driver with `qrun.py drive resume
  r1130w2`); it claims and releases RUNNER.md itself. Driver log `perf/runs/r1130pub/drive_w2.log`.
- Judged so far: steps 1, 2 (s00_res, s01_res). Judge the next finished `perf/runs/r1130w2/sNN_res` dirs with
  scratch-judge agents (a few steps each), queue simple fixes in `perf/runs/r1130w2/rerun.txt` and run them with `perf/runs/r1130pub/w2_rerun_chain.sh RID PLAN` (pass w2r1 took SQ-PSM-05 on
  334e04a61 and SQ-VTDA-11), run it at a step boundary (`qrun.py drive stop r1130w2`, `qrerun.py
  perf/runs/r1130w2/rerun.txt`, `qrun.py drive start r1130w2rN --plan-json ...`, then `drive resume r1130w2`).
  SQ-PSM-05 judging notes: 12:03 line above.
- Disk: about 0.3 GB per step; `python3 perf/runs/r1130pub/w2_clean.py [--apply] [--keep sNN,...]` deletes `srv/` data
  (keeping logs and crash reports) of finished steps with no open LOOK; keep any folder a fixer reads.
- Client rows (83) are skipped by the drive: run them as a client block at the end (section 1.2 notes, scripts in
  `perf/runs/r1130pub/cli/`: `cli_full.sh` with `--jar` build jars, `pair_rps.sh`, `claim.sh` to hold RUNNER.md between
  drives).
- Memory: no boot below 2 GB MemAvailable; main messages on alerts.
- 12:20 Row fixer batch 1 (188ee8be9, row faults only): SQ-VP-06 (BBQF.qb copy, mason jar only per owner ruling dishes/jams #1), SQ-SALT2-06 (dry salt block away from the melt water), SQ-ATC-02 (expect tightened) queued in rerun.txt.
- 12:20 Rerun pass w2r1 (SQ-PSM-05, SQ-VTDA-11, SQ-VP-06, SQ-SALT2-06, SQ-ATC-02; list moved to perf/runs/r1130w2/rerun1.txt): `perf/runs/r1130pub/w2_rerun_chain.sh r1130w2r1 perf/runs/r1130w2/rerun.plan.json` writes drive/STOP, waits for the wave 2 driver to end after its step, runs the rerun drive, then resumes r1130w2 (log perf/runs/r1130pub/chain_r1130w2r1.log). New fixes go to perf/runs/r1130w2/rerun.txt.
- 12:22 Step 5 (SQ-CBA-14, modset port_chain chain -kubejsdelight -SereneSeasons -morejs) failed at boot: crash-2026-11-30_12.15.55-fml (creativebrewing requires morejs 0.3.0+, creativedelight requires kubejsdelight 1.1.2+, creativecalendar requires sereneseasons): the row's reduced set drops jars the current Creative jars require. BATCH-FAULT (modset, not simple); sent to main. Step 6 (CBA group B) was cut by the STOP and resumes from its first row.
- 15:20 Resume note (successor runner 2 handing back): judged through step 40 (s39) plus passes w2r1, w2r2; next to
  judge: s40 onward (step 41 up). rerun.txt holds SQ-CM-31 (next pass w2r3: copy rerun.txt to rerun3.txt, `qrerun.py`,
  then `w2_rerun_chain.sh r1130w2r3 perf/runs/r1130w2/rerun3.plan.json` detached). Held for the end `/dumpall`:
  SQ-CDFW-02, SQ-CDJ-09 item counts. Watch script perf/runs/r1130w2/runner/watch.sh RUN N (step batches, failures,
  stalls). Clean with `w2_clean.py --apply --keep s01,s18,s27` (FIFO fix in); kept s01, s18, s27 for fixers. Main
  items sent in batches 1 (13:47) and 2 (15:16).
- 15:22 Main: batch 2 items are with the row fixer (SQ-CEN-05, SQ-CEQ-04, SQ-DCM-02 slpash_milk, SQ-CEN-01 and SQ-DCM-02
  text, SQ-CDJ-09 count); main sends the rerun ids. Next runner: report the fgdtest Weak Stomach result to main when
  those rows are judged.
- 15:35 Resume note (successor runner 3 handing back): judged through step 43 (s42); next to judge: s43 onward
  (step 44 up) and pass w2r3 (perf/runs/r1130w2r3, 7 rows: SQ-CDJ-09, SQ-CEN-01, -05, SQ-CEQ-04, SQ-CM-31, SQ-DCM-02,
  SQ-MDP-05; running since 15:20, the chain resumes wave 2 after it). rerun.txt empty. Wave 2 from step 44 and w2r3 run
  on the new Common/Devtools builds (15:18 line). EFX row text items not yet sent to main.
- 15:50 Resume note (successor runner 4 handing back): judged through step 43 (s42) plus passes w2r1 to w2r3; wave 2 running at step 44 (EFX section 2), driver alive. Next to judge: s43_res onward. rerun.txt holds SQ-EFX-18 (new row, ddf6d41df; field-order miss on the first expect = BATCH-FAULT for the row fixer, look decides) for pass w2r4. Held for the end `/dumpall`: SQ-CDFW-02, SQ-CDJ-09, SQ-MDP-05 (miners_delight 51), SQ-DCM-02 recipe-count re-check. fgdtest Weak Stomach result (s36 log) still to report once its rows are judged.

### 2.3 Stopped by the owner (2026-11-30 17:39)

- The owner asked to stop testing gently and judge. `qrun.py drive stop r1130w2` at 17:38; the driver ended at a row
  boundary in step 59 (MCL section 1, 2 of 4 rows run). Resumable: `qrun.py drive resume r1130w2` (steps 59 to 284,
  83 client rows, then the end /dumpall). RUNNER.md idle, no game JVM.
- Judged: steps 1 to 59 and rerun passes w2r1 to w2r5. Latest verdict per row: PASS 350, BATCH-FAULT 4, INCONCLUSIVE
  3, FAIL 0. SQ-KT-25 reclassified BATCH-FAULT (oven chunk not ticking; row fixed 8c146c4b6). SQ-MCL-02 INCONCLUSIVE (no
  monster count line in its log).
- Rerun next run: SQ-KT-24, SQ-KT-25, SQ-MCL-02 and the two unrun MCL rows (step 59 resumes them).
- Held for the end /dumpall: SQ-CDJ-09, SQ-MDP-05 (miners_delight = 51), SQ-CDFW-02, the SQ-DCM-02 recipe count.
- Product fixes in wave 2, built and not installed: Common 1.3.0+89638bd4e.dirty-468167.2611301515 (Splash Milk recipe
  namespace alias, SQ-DCM-02 PASS), Devtools 1.0.0+89638bd4e.dirty-df1ccd.2611301515 (rdetail step fluids, SQ-CEQ-04
  PASS). Both built from a tree with other sessions' uncommitted work.
- Owner questions: none open.

### 2.4 Owner shot review (2026-11-30, after the stop)

- PASS (owner): CQ-TSL-02, CQ-CC13-02, CQ-PS15B-04, CQ-CMP-36, CQ-CMP-37.
- Test faults, to rerun after the row fixes (batch 10): CQ-SINK-02 and -03 (Nausea, night, full inventory; no items
  visible), CQ-PS15B-01 (shots out of aim: middle too far, snow shots over the void; the WTHIT lines themselves were right).
  CQ-CC13-03 INCONCLUSIVE (potion hover right; the HUD never
  shows numerals; the inventory shot needs a hover over the effect icon).
- Owner hand checks, shots dropped (verdict OWNER): CQ-CMP-14, -15, -18, -19, -20, -21, -22, -26 (Corpse) and CQ-RPS-05,
  -09, -14, -15 (Raspberry Pie, reviewed by the owner earlier). CQ-CMP-15's text-evidence PASS was withdrawn.
- Later the same day (owner, AskUserQuestion), replacing the earlier verdicts: CQ-RPI-94, CQ-RPS-12 and CQ-CMP-41 are
  owner in-game checks (verdict OWNER); CQ-CMP-41 needs no rerun. These and the hand checks above gate the wave 1 upload
  ([plan_wave1_rebuild.md](../old_plans_need_execute/plan_wave1_rebuild.md) section 8).
- Standing rule (owner): client rows that do not test effects, time or weather, or inventory start with clear-effects,
  fixed day and clear weather, and an empty inventory (gotchas.md, memory `client-rows-clean-environment`).
