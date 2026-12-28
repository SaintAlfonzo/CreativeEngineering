<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-16, second run (r1216s)

Owner request 2026-12-16: execute the stalest scratch runs, fix batch faults and low-investigation bugs while running,
monitor system resources. Results: `perf/runs/r1216s/`.

## 1. Scope

- Taken: every runnable server row whose newest verdict is from 2026-11-20 to 2026-11-26, 692 rows in 64 sections, 691 of them last PASS.
  With the setup rows they lean on: 731 rows in 66 steps.
- Not taken: 982 server rows without a verdict file (old one-off batches, removed features, worldgen and port sets), client rows, owner rows.
- Allowed by the request: small product bugs with a clear cause are fixed in the run. Others become TODO rows.

## 2. Jars

Installed pack, nothing pending (`jarstamp.py pending`: 0).

## 3. Preflight

- `check_all.py --fast`: 3 FAIL, one of them `item_physics_unruled` (1 untagged item).
- Disk: `qclean.py --old` freed 20.7 GB (33 -> 54 GB).
- Pre-screen: 15 likely findings on 11 rows. Fixed: SQ-CAL-04, -05, -07 (dead code path), SQ-BBQ-11 (count pattern), SQ-BBQ2-05, SQ-HH-308, -315, -316
  (missing forceload), SQ-STK-01 (count). False: SQ-CS-02, -06 (tag dump older than the Creative Atmosphere rename).
- Performance recording: session `r1213b` was still open with its collector running; left alone, this run's boots are recorded in it from the mark `r1216s start`.

## 4. Run notes

- 08:16 drive started, check-in timer on.
- Product fix: `stack_sizes.json` named the rose hanging sign, which was cut from the pack; every boot warned. Key dropped (`food/stack-sizes #1`).
- `item_physics_unruled` FAIL at preflight is a stale dump: `kubejs/exported/` still has `creativeelements:heat_treated_glass` from before the Creative Atmosphere rename; the committed tag
  is right. It needs a fresh `/dumpall`. The runner ran the audit in its writing mode by mistake, which emptied a report column; the four files were restored from git by 08:20. Step 1 was copied before the mistake, so no server loaded them.
- 08:38 steps 1 to 6 done (PASS 5, looks 18, FAIL 1), looks with a judge agent.
- BF-FIX SQ-BBQ-05 (and SQ-HH-230, -231 before their run): the rows wait for rain at y -60, and since 2026-12-13 nothing falls below the precipitation floor (`temperature #117`) -> built
  at y 70; rerun queued. Gotcha added.
- Steps 1 to 6 judged by the agent: 23 looks PASS. BF-FIX SQ-BBQS-01: the look still wanted the kebab sandwich recipe, dropped 2026-11-22 (`skewers #1`) -> the row checks it is gone; rerun queued.
  SQ-ABD-01, -04: experience values read from the scripts, not seen in the log. SQ-BBQ-03: the tray's own mineable tag is not printed by the row.
- Doc leftover: barbeques_delight.md still describes kebab wrap and sandwich as craftable.
- 09:11 steps 7 to 17 done, looks with a judge agent.
- BF-FIX SQ-CAL-01: load line reworded by the Creative Atmosphere merge -> new line; rerun queued.
- BF-FIX SQ-DNR-O-05, -E-03, -E-04: donor jars moved to one `upstream/` folder and the game downloads a missing one (2026-12-13, `releases #5`) -> the prep removes the jar there and turns the
  download off; reruns queued. Step 17 (SQ-DNR-E-04) never booted: its prep copied from the removed folder.
- Tool fix: `qmodset.py` `noupstream=` only knew the old `*_upstream` folders -> also takes jars out of `upstream/` (SQ-GLD-10 still to come, and the CBA, CBC, CDJ donor rows).
  `scratch_server.sh` no longer makes a link named `*_upstream`. Tested on dummy files only; SQ-GLD-10 is the live check.
- Steps 7 to 16 judged by the agent: 15 looks PASS, the CAL-01 and DNR failures filed as BATCH-FAULT. Passed with gaps: SQ-CAL-07 (the wine clock value is not printed on a dedicated server), SQ-CAL-02
  (the keys-moved half needs an old config file), SQ-DNR-O-02 (no step for the "You need a Bowl" message, the empty paella pan, or Instant Breath with air missing).
- 09:51 steps 18 to 28 done: 4 failures, none a pack fault, fixed and queued. BF-FIX SQ-T1-04: golden tools take gold only since R7 (2026-12-14). SQ-GAP-05: eggs float (organic family). SQ-IMS-04: the two
  uses left are any-food recipes. SQ-LGM-05: 4 racks of 20 at a 50 % chance, sample raised to 60.
- Steps 18 to 28 judged by the agent: 30 looks PASS, SQ-GAP-02 FAIL. Product fix: the generated moobloom spawn rules lagged the wild flowers; `gen_moobloom_rules.py` rerun, the diff is
  `terralith:mountain_steppe` joining the Alpine Highlands rule plus the mooblooms.md tables. Creative Worldgen ships the same file: rebuild after the drive. Rerun queued.
- Not shown in the logs of passed rows: SQ-DRK-02, -03, -05 (glass bottle, heated flag, chorus tea's juice input), SQ-T1-03 (sliced potatoes tag), SQ-HCS-07 (shiny item tag of the metal drops).
- 11:23 steps 29 to 42 done: 3 failures. BF-FIX SQ-OB-08: the Peaceful world refilled the bot's hunger -> normal difficulty for the row. BF-FIX SQ-PST-09c: no player near the pad, so no random ticks ->
  bot on the pad. Both queued.
- Product fix, SQ-OB-03: the summer hat was back in `#hearthandharvest:farmers_hats`. Removed on 2026-11-09 (owner note, `mod-additions #54`, changelog 1.3.0), put back by e1611b6f4 (2026-12-11,
  `hearth-and-harvest #18`) from a writeup table that had never been updated. Taken out of `hearthandharvest/tags.js`, the table corrected, CQ-HH-502 now expects four hats. No jar needed. Rerun queued.
- 11:25 resources: 10 GB available between servers, swap 3.9 GB, disk 47 GB free.
- Steps 29 to 42 judged: 46 of 47 open looks by the agent, SQ-PWG-82 (missed by it) by the runner: PASS. The agent's report carried an automatic warning, so its edits and all its verdict notes were read
  and the doubtful ones checked against the logs; one verdict changed: SQ-PWG-10 PASS -> BATCH-FAULT (its prep copies `powergrid-client.toml` in, so "absent" could not show). It now deletes the file and
  restarts; rerun queued. BF-FIX SQ-LOOT-06: crate pairs are printed by the `zloot` probe, not the server log; rerun queued.
- Passed with a note: SQ-PT-01 (tag counts seed 50 and vine 24, writeup says 49 and 23), SQ-PWG-41 (rotor 78 RPM, row says about 87), SQ-MXS-03 (11 Mixed Seeds from 300 grass, about 6 expected),
  SQ-PSD-02 (no hoe damage: Quark's "Harvesting Costs Durability" is off; the row title is outdated), SQ-OB-06 (wild corn crusher's side outputs not printed; look text says 75 % husk, recipe is 33 %).
- 11:49 steps 43 to 54 done and judged by the runner: 14 looks PASS. BF-FIX SQ-STD-01: the block count predates the 90 half cabinets of 2026-11-23 (`storage_delight.md` 6), 140 -> 230; rerun queued.
  SQ-CMP-39 read `creativecompat-1.0.0.jar`, now 1.1.0: checked by hand on that jar (0 lines), row fixed. Other rows still name `1.0.0` jars (CMP.qb and others): see the hand-over.
- Not shown in the logs of passed rows: SQ-BBQ-11 (bowl container), SQ-TP-41 (the settings reply prints `stack undefined`), SQ-RW-23b (4 of 7 inputs per recipe hidden).
- 11:50 step 55, SQ-GLD-10: HARNESS. The drive imports `qmodset.py` once at its start (08:16), so the 09:12 `noupstream=` fix was not in it and Golden Food's donor jar stayed in place. Rerun queued; the
  rerun drive is a new process. General rule: a fix in `qmodset.py` or `qdrive.py` only counts for a drive started after it.
- 11:55 steps 56 to 58 done: 4 rows PASS (SQ-PROC-11, -12 by comparing all 22 stamps). Step 59 (513 Hearth and Harvest rows, 2 boots) started; 10 GB available, swap 4.0 GB, disk 47 GB free.
- 12:21 step 59 at 150 of 513 rows: 1 failure. BF-FIX SQ-HH-1237: the bot 2 blocks off picked the manure up before the count (the next row cleared 1 item from it) -> bot pickup off; rerun queued, verdict to
  reclassify when the step ends. Memory 5.1 GB available with this server up (Java 6.8 GB resident, -Xmx6G), swap 4.0 GB.
- 12:50 step 59 at 222 rows, 4 more failures, all test faults. BF-FIX SQ-HH-1265, -1266, -1268: "no effects" also caught the temperature system's effects (cold; slowness and weakness on the Blaze) -> the
  `fx pf..: none` checks now test for Pinned only. BF-FIX SQ-HH-1309: the bot picked up one of the 4 slices -> pickup off. Reruns queued.
- 12:55 owner: add about 4 h of the next stalest tests. Second drive **r1216t**, after r1216s and its reruns: 228 server rows in 51 steps, estimate 240 min (rows timed at their last run, 1.8 min per
  server setup measured today). All 71 runnable rows last run 2026-11-27 to -29, then 157 of the 381 from 2026-11-30 (densest setups first). Plan `perf/runs/r1216t/plan1.plan.json`, picked by `pick.py`.
  Not counted as stale: 982 ids with no verdict on record, mostly in older batch files. Prescreen: 17 likely findings, 16 a deleted code path in CC.qb and DEP.qb (fixed), 1 a load test's bots (no fault).
  SQ-CMP-25 named `creativecompat-1.0.0.jar` (fixed).
- 15:18 step 59 done (509 verdicts): 496 PASS, 12 BATCH-FAULT, 1 FAIL; its 164 looks judged 15:25.
  - **FAIL, product bug, SQ-HH-1247**: 20 chickens killed with a cleaver dropped 58 feathers besides the meat. Creative Compat's `ChickenFeathers` (new 2026-12-16) adds feathers at LOW, after `CleaverEvents.onDrops`
    stripped the drops. Fixed in source: the cleaver's listener runs at LOWEST; build and install between the drives. The row now has a feather check (it was only a look).
  - BF-FIX: SQ-HH-435, -440 (crows flew off before the corn came: corn first, whole box), SQ-HH-235 (sprinkler below the rain floor: y 70), SQ-HH-258 (equal crates can merge: the crates are counted),
    SQ-HH-1563 (tick speed 3000 under lag: 2000 fixed random ticks), SQ-HH-1608, -1609 (farmland likely dried before the check: random ticks off, moisture printed; -1610, -1611 changed alike). Rerun list: 31 ids.
  - Passed with a gap: SQ-HH-1216 and -1594 (the verbs do not show IE fertilizer values), SQ-HH-1515 (effects not read). SQ-HH-223: a trough takes `alexsmobs:acacia_blossom`.
- 16:05 r1216s finished: 64 of 66 steps done; step 65's boot 2 failed and one planned row (SQ-DNR-E-04) waits in the rerun list. Judged 16:17.
  - BF-FIX SQ-VH-12 (step 65 boot 2): the row takes Biomes O' Plenty out, but Creative Flesh needs it, so the server stopped at load. The prep takes `creativeflesh` out too.
  - BF-FIX SQ-VH-07: its error grep matched Devtools lines naming `FleshTendonsBlock`. BF-FIX SQ-HH-312: one of two random clover patches found no spot; four patches now.
  - SQ-VH-06c FAIL, known (design question `worldgen/biomes #16`): Heap flesh in bordering crimson (761 blocks) and warped forest (2136); none in the other three biomes.
  - SQ-WO-35 census: 158 Wise Oaks, 3 of them single trees in border cells outside the tag.
- 16:10 build trap: `:backportedVintage:jar` had lost its refmap (agent note root-gradle-build); `:backportedVintage:compileJava --rerun` restored it.
- 16:16 installed between the drives: `creativedelight-1.1.0.jar` (cleaver order, summer hat tag) and `creativeworldgen-1.0.0.jar` (Mooblooms on the Mountain Steppe).
- 16:17 rerun drive **r1216sr** started: 34 rows (plus setup rows) in 19 steps.
- 17:30 r1216sr finished, 19 of 19 steps, judged: PASS 38, BATCH-FAULT 5, FAIL 1 (SQ-VH-06c, known, `worldgen/biomes #16`), setup rows included. The fixed bugs pass: SQ-HH-1247 (cleaver, no feathers),
  SQ-GAP-02 (Mooblooms), SQ-OB-03 (summer hat). SQ-VH-12 boots without Biomes O' Plenty and Creative Flesh.
  - BF-FIX, second round: SQ-BBQ-05 (natural rain put the grill out before the check: clear weather first), SQ-HH-1608, -1609 (my moisture print lacked `prop=`; all three checks passed),
    SQ-HH-435 (the crow ate before the watch began: judged by health and the gone corn), SQ-HH-440 (both tame crows landed on the owner's shoulders: the owner stands outside the glass box now).
  - Passed with a gap: SQ-GAP-05 (the lava egg is not read).
- 17:31 drive **r1216t** started (owner: more of the oldest tests, about 4 hours): 230 rows in 51 steps. Its rerun list starts with the five rows above.
- 18:44 r1216t steps 1 to 21 judged, 75 minutes in.
  - **Findings, reduced jar sets only** (regressions since 2026-11-30, the full pack is not affected): SQ-CBP-01 and SQ-CBO-17 (17 pet bed loot tables of `mod-integration #138` fail to parse without
    Domestication Innovation), SQ-CBO-11 (Cat's Grace mix warns: the whisker exists with Domestication Innovation only), SQ-CBB-03 (five cat gift biome tags name `minecraft:deep_warm_ocean`, which no
    vanilla 1.19.2 data has). Fixed in source (`gen_mount_beds.py`, `gen_cat_gifts.py` and their output, Creative Brewing `potions.js`); build, install and rerun after the drive.
  - BF-FIX: SQ-CDFW-01 (336 cans since 2026-12-10, also `food.md`), SQ-CMP-23 (11 mixin switches since the split), SQ-DEP-05 (below the rain floor: y 70).
  - BATCH-FAULT, not rerun: PF-IDS (`prefilter.qb` is a client batch and needs the capture driver; left out of server picks).
- 20:27 r1216t steps 22 to 39 judged (step 40 running). No product fault; 13 rows were older than the pack and are fixed and queued:
  - Changed on purpose since the row was written: SQ-FCK-01 (a right-click breaks weeds, CR-108), SQ-FCK-09 (17 feast cans), SQ-MG-23 (8 pack merges, also `item_merges.md`), SQ-LE-04 (no Luck + glowstone, DF7),
    SQ-IP-17 (30 families), SQ-PTH-01 and -15 (pass-through keys and tags moved to Creative Atmosphere), SQ-PS15B-12 (snow follows its depth, SN-20; the row uses a leaf pile now).
  - Test setup: SQ-PF-14, -15 (peaceful server without monster spawns, so no zombies: both set for the row), SQ-FCK-15, -16 (`pbot use` goes on to the item now), SQ-MDP-10 (`zcount` refused its arguments: `cdevtest state`).
  - Finding: the config comments of `snowMaxSlow` and `minLayers` still describe snow, which follows its depth only. Comment text, no behavior.
- 21:51 r1216t finished, 51 of 51 steps; steps 40 to 51 judged by 21:58. Totals: 230 rows, PASS 203, BATCH-FAULT 23, HARNESS 3 and FAIL 1 (these four are the reduced jar set findings above). No new product fault.
  - Fixed and queued: SQ-SALT2-12 (the dropped salt despawned before the read), SQ-TXQ-01 (linted a removed folder), SQ-WT-04 (the jar set switch kept the row's own config edits),
    SQ-FSD-02 (the donor jar lives in `upstream/` now, new warning text), SQ-FSD-05 (load wait too short for the last two spots), SQ-PSM-04 (probe above the camp: y 235, camp pieces y 223 to 232).
  - Gaps in passes: SQ-EF-03 (no teleport to the pyramids), SQ-FSD-04 (chest contents not read), SQ-SALT2-13 (heat not read). SQ-PF-18: its pass text puts the `full` status on the server thread, the report shows Worker-Main.
- 21:59 first install refused: `test_perf_gen` failed on a time comparison under load; it then passed 4 of 4 runs alone and in the second install (32 checks, 0 failed). 22:01 Creative Compat and Creative Brewing installed.
- **Clock source `hpet`**: this machine offers only `hpet` and `acpi_pm`, no `tsc`. One clock read pair costs 2.7 to 2.8 us (perf report), so deep perf windows measure largely their own timers. Compare perf numbers
  from this boot only with each other. A reboot may bring `tsc` back (not tried).
- 22:01 drive **r1216tr** started: the 31 rows of `rerun.txt`, 20 steps.
- 23:15 r1216tr stopped at the owner's wrap-up, 18 of 20 steps, resumable (`qrun.py drive resume r1216tr`). Judged: PASS 30, BATCH-FAULT 1 (SQ-FCK-15: the dry farmland beside the watered block turned to dirt on a random tick;
  the row stops random ticks now, not rerun). All three reduced jar set fixes hold: SQ-CBB-03, SQ-CBO-11, SQ-CBO-17, SQ-CBP-01 pass.

## 5. Result

| Drive | Steps | PASS | BATCH-FAULT | HARNESS | FAIL |
|---|---|---|---|---|---|
| r1216s | 64 of 66 | 690 | 28 | 1 | 4 |
| r1216sr (rerun) | 19 of 19 | 38 | 5 | 0 | 1 |
| r1216t | 51 of 51 | 203 | 23 | 3 | 1 |
| r1216tr (rerun) | 18 of 20 | 30 | 1 | 0 | 0 |

The counts include setup rows and, in the reruns, rows that ran before.

**Not confirmed** (fixed rows, no rerun): SQ-FCK-15, SQ-FSD-02, SQ-FSD-05, SQ-PSM-04. Known open fail: SQ-VH-06c (`worldgen/biomes #16`). PF-IDS needs a client.

**Clock**: perf numbers of this run were taken on the `hpet` clock (section 4).

## 6. Open for the owner

All five answered 2026-12-17 (owner):

1. SQ-BBQ2-05: CUT. The row is removed from `tools/scratch_query/batches/r1201d/rows/BBQ2.qb`.
2. Golden egg: sinks like metal. Row `item-physics #30`.
3. `barbeques_delight.md` corrected (kebab wrap and sandwich exist only in old saves). The released 1.2.02 changelog file is not edited; a future `unreleased.md` bullet may say the wrap and sandwich are gone from the pack, old ones stay in saves.
4. Regenerate all stack sizes, hats and buckets too. Row `stack-sizes #4`.
5. `plantable.md` counts updated (seeds 50, vines 24, from the `latest.log` reload line).

Row texts that still name a fixed jar version, not touched: CBJ4, CC12, CDJ, CM, CMV, FGD, FO, GLD, HH, MXS, RD, RFX, SALT.
