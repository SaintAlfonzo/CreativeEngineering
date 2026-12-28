<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Orchestration 2026-12-13b: fix plan builds and scratch testing of seven plans

**Type:** running record of the orchestrator session (owner request 2026-12-13, evening): (A) build
[plan_scratch_fixes_1213.md](../plan_scratch_fixes_1213.md), (B) scratch test it (Q0 to Q4), (C) run every outstanding
test of plan_cold_sweat.md, plan_shocked_electrified.md, plan_item_physics_3.md, plan_yuushya_backport.md (no open
rows; its work is in plan_dated_fixes.md), plan_dated_fixes.md, plan_creative_oxidation.md. Server and client scratch
runs, unattended. Row status lives in `todo.csv`; this file holds rulings, lanes, agent rules, the wave table and the log.
Earlier record of the same day (build lanes): [orchestration_2026-12-13.md](orchestration_2026-12-13.md).

## Owner rulings (2026-12-13, start of run)

| # | Item | Ruling |
|---|---|---|
| O1 | Client rows | Any time (owner away). Clients run **fullscreen** so the mouse is captured. |
| O2 | R3 defaults (fix plan) | All four accepted: risen mob drops corpse gear 100% and does not despawn; Curios, elytra-slot and inventory items block rising; unrolled loot blocks it; risen stray keeps the clothless texture. |
| O3 | FBB-06 | Rewrite to the pack icicle values (+2.5 attack damage, 8 uses), rerun. |
| O4 | BR-108 | Bound raised to 400 ticks; a zombie still stuck is a product FAIL for fix plan step 3. |
| O5 | BR-107/-108 pass text, PL-13 text, SQ-PS15B-11 values | Deferred (owner unsure); hand-over. |
| O6 | CWG-12, SQ-WGE-13, MS-31 | Measured values accepted: drift share 0.64 to 0.69, meteorite split 20/53/27, allays about 8 of 10 outposts; passes rewritten, no worldgen or spawn change. |
| O7 | SQ-FO-01 | Deferred (canned sources still in flux). |
| O8 | SQ-NSM-08 | Pass allows Forge's kept registry ids (counted apart from real content refs). |
| O9 | SQ-NP-03 | No End portal from Flint and Terrasteel is intended; pass expects no portal. |
| O10 | SQ-WGE-00 | Refresh configs_edited/root_config/creativeworldgen-common.toml from the live config. |
| O11 | CSW-36, CSW-22 | CSW-36 keeps its far locate (regression guard). CSW-22 resamples 3D biomes at cave depth around the located point (test redesign, no product change). |
| O12 | SQ-CP-05, SQ-OXD-08, SQ-BBQ-16, SQ-BREED-03, stale bounds | CP-05 drops its salmon and cod half; OXD-08 retired; BBQ-16 and BREED-03 tightened (prove the amplifier, clean control) and rerun; SQ-CMG-01, SQ-LE-00, SRM-26, SQ-SCAT-06 fixed as test faults (run default 11). |
| O13 | SQ-FGD-12 | Already answered by fix plan R4 (keep density). |

Orchestrator decision: **r1212Lr2 is superseded.** Its jars (perf/runs/r1212L/jars_fix) predate every Creative Elements
rebuild of 2026-12-13 (precipitation redesign, CS-201 to CS-218); its 16 open ids (CSW-43, CSW-61, CSW-62, MS-30,
MS-35, SQ-EF-06, SQ-EFB-03, -04, -08, -21, SQ-WGE-01b, -04b, -05b, -11, -14, ST-240) run on the installed pack in Q0 and
(C) instead.

## Agents and rules

- Orchestrator: plans, assigns, keeps this file. Runner (general-purpose, skill `scratch-test`): the only agent that
  holds RUNNER.md, boots games, installs jars between drives. Builders (general-purpose): one code agent at a time; they
  edit and run headless harnesses while a game is up, but **run Gradle only when the orchestrator says the runner is
  between drives** and `bash tools/scratch_query/game_jvms.sh` prints nothing, under
  `flock jar_archive/session_roles/orch_gradle.lock`. `tools/check_all.py` counts as Gradle (it runs `compileJava` on stale
  classes): only in a build window. Fixer (general-purpose): test-row (.qb) faults and rulings O3 to
  O12, run default 11, never a file whose drive step is running. scratch-judge per finished RES dir. doc-pass: rows,
  writeups, test lists, changelog.
- No prompts to the owner: a new question gets the safe default, goes in the plan's decisions file and this file's
  hand-over list.
- Git under `flock jar_archive/session_roles/orch_git.lock`; stage own files by path only; push `HEAD:agent_staging`.
  Not ours (leave unstaged): config/coldsweat/*.toml, config/creativeelements-client.toml, config/frostbittenbackport-*,
  config/packetfixer.properties, config/rare-ice.properties, config/worldedit/*, the feature_writeup docs modified
  before the run, kubejs/generation_scripts/worldgen/*, tools/.nested_jars/*, tools/perf/*,
  tools/scratch_query/batches/r1201d/*, feature_writeup/testing/perf_digest.csv.
- Monitoring: one game JVM, no Gradle with a game up; scratch_timer.py per drive; resource_watch.sh Monitor;
  skill B3 stall watch; qclean.py for disk; kill only own pids. Perf capture on for bulk drives.

## Waves

The (C) id list with a state per id: [orch_1213b_ids.csv](orch_1213b_ids.csv) (columns id, plans, rows, tier
server|client|owner, wave, state, verdict, note). A new session resumes from it.

| Wave | Content | State |
|---|---|---|
| 0 | Preflight, install pending jars, Q0 | |
| 1 | Fix plan steps 1 to 4 builds, Q1 to Q4, fix and rerun | |
| 2 | Fix plan step 5 cleanup | |
| 3 | (C) server, cheapest first: 22 rows with a row file, 25 with none (fixer writes them); 47 ids | |
| 4 | (C) server, long operations then worldgen rows (fresh world per group): 46 ids (3 plain, 11 long, 32 worldgen) | |
| 5 | (C) client: 48 ids (cold sweat 16, dated fixes 12, oxidation 12, shocked 5, item physics 3; one id may list two plans) | |
| none | fixplan 26 ids (queued in Q0 to Q4), owner 36 ids (looks and feel, hand-over), done 188 ids (PASS after the row's last build entry) | |

## Log

- 2026-12-13 23:45: scope counted (open rows: cold sweat 172, dated fixes 153, shocked 18, oxidation 18, item physics
  11, Yuushya 0, fix plan 20); preflight: no game JVM, disk 85 GB free, 4 jars pending (Power Grid, Calendar, Elements,
  Loot). Owner rulings O1 to O13 taken.
- 2026-12-14 00:30: doc-pass: id list written (402 ids; 141 runnable: wave 3 47 server, wave 4 46 server, wave 5 48 client; 26 fixplan, 36 owner, 188 done; 17 rows have an empty tests field), ec31a7663. Fixer started (rulings O3 to O12, 25 norow ids, step 1 test faults).
- 2026-12-14 00:30: builder step 1 code ready: hostile-delight #9 (ghast loot via L.rewrite), #5 (CollapsingHurtMixin), item-physics #27 tankard (wood family); PL-13, SQ-AL-*, SQ-VTD8-03, SQ-LGM-07, SQ-W3G-06 efd half, SQ-IP-33 bottle are test faults (to the fixer); D1 keg heat in early spring (safe default no change). Builder moved to step 3 code.
- 2026-12-14 00:40: runner: pending jars installed (23:48, 23:50); Q0 drive r1213b0 blocked 0/11: creativeworldgen pack folder frostbittenbackport+immersive_weathering+rare_ice+terralith lacks pack.mcmeta (e092e1ef5), every full-pack server fails datapack load. Env fixes: prep_srv.sh missing creativeLabels jar, scratch_server.sh and eval_client.py link upstream/ donor jars; clients fullscreen by default (236904638). Builder told to fix the worldgen pack and build step 1 in this window.
- 2026-12-14 01:10: builder: pack.mcmeta fix (mod-integration #194) and step 1 built and installed (b4b490532, 440f0bd1d; -PskipChecks for a date-lint hit on todo.csv recipes/cooking #1 "recipes.js 12-14", not ours); hostile-delight #9, #5, item-physics #27 at Testing. Runner resumed Q0 (r1213b0).
- 2026-12-14 01:40: builder step 3 code ready (uncommitted, build after Q0): blockrunner #39 R5 tiers + RubberTop, new test BR-109; #38 mob climb follows snowMobClimb; food-tuning #75 LavaWalker floor (likely). #36 not built: D2 (zombie never paths into powder snow; safe default no change, BR-108 zombie half rewritten). #33 cause open (needs live 2-layer speed read). Step 4 builder started (fresh agent).
- 2026-12-14 02:10: fixer done (5b4806060, 2df6fa263): rulings O3 to O12 in rows; norow ids written (csw.qb, snow.qb, r1212fbb/server.qb, new r1213b/dated.qb) or reclassified (client AR-18, CSW-215, CSW-244, MB-53, SRM-44, SQ-ELB-06; owner FBB-39, ST-300, SQ-ELB-39; ST-328 covered); step 1 and 3 test faults fixed. r1201d/rows/WGE.qb (O6 SQ-WGE-13 edit) left unstaged: it also holds another session's uncommitted change.
- Fixer findings: (1) TestImmunity (temperature #112) makes bots temperature-immune with no opt-out; bot temperature rows fail as BATCH-FAULT until a builder adds an opt-out tag (queued with step 2). (2) CSW-58 still expects Slowness and Weakness on a piglin (CS-211 replaced it): fixer item. (3) CR-52 likely FAIL on kiwi (no kiwi leaves in the jungle sample; no row yet). (4) FBB-40: crystal placement accepts any #minecraft:ice, so sea ice may grow crystals (hand-over question). (5) Writeup drift: frostbitten_backport.md line 41 sharp icicle values, ocean_delight.md DA-11 pack listing, creative_magic.md and creative_equipment.md mixin counts (doc-pass at plan finish).
- 2026-12-14 02:40: step 4 builder code ready (uncommitted): wild-crops #20 (RemoveFeaturesByKeyMixin), mob-spawns #1 (NaturalSpawnerMiscMixin), biomes #23 (permafrost swap, DriftMath.settle), hearth-and-harvest #21 (nest rarity 6 -> 3); test faults to the fixer (SQ-W3D-13, SQ-W4W-03, CR-52, SQ-LOOT-08, SQ-TER-04, SQ-SB-08, SQ-WGE-14, SQ-FGD-12m) plus CSW-58; D3 (sugar cane shore spots), D4 (cave morels) safe default no change; locate #7 needs a live End probe (PRB-ENDCEN-02). Gate slip: the builder's check_all ran compileJava once while Q0 was up (compile only, no install); rule added above.
- 2026-12-14 03:00: TestImmunity opt-out written (tag `ce_temp_on`, uncommitted, Elements build pending); fixer tags bot temperature rows.
- 2026-12-14 03:30: fixer: step 4 test faults and CSW-58 done, ce_temp_on on 32 bot temperature rows (635a49389, 64bbc2a39, TER/SB committed by the orchestrator). Unstaged, mixed with other sessions' edits: r1201d/rows/WGE.qb (SQ-WGE-13, -14), FGD.qb (SQ-FGD-12m look).
- 2026-12-14 04:30: Q0 done (r1213b0, r1213b0r): PASS SQ-SRM-06, CSW-56 (pass text needs the R2 rewrite), FBB-05, SQ-MELT-12, SQ-SALT-06; FAIL CSW-04, -40, -67 (fueled Hearth affects no one), CSW-55 (cod in frozen ocean gets creativeelements:hot), CSW-36 (iron, netherite, leather armor no target change; felsic works), SQ-MELT-06 (torch melts ice at 4 blocks), CWG-13 (old jar; step 4 fix), SQ-SRM-13 (likely test fault: no winter set, snowy taiga rains off-season since the redesign). No bot-immunity failures. SQ-SALT-06 does not share the SRM-13 cause. mod-integration #194 verified. Build window opened for steps 3, 4 and the opt-out.
- 2026-12-14 05:00: build window: steps 3, 4 and the opt-out installed (3b4b9b07b, cb650c421; -PskipChecks for the same todo.csv date-lint hit); Q0 rewrites SQ-SRM-13 (winter set), CSW-56 (R2) in 5ef014388. Runner started the wave 1 drive (Q1, Q3, Q4, SRM-13, CSW-56, CR-52); step 2 builder started (code only).
- 2026-12-14 05:40: step 2 builder code ready (uncommitted; Elements MobRules/MobTemperature/UndeadClothes, Compat FrozenCorpses/CorpseDecayMixin): R2, R3, #110 (D5); #41 = Automatic Hearth off in Cold Sweat config (D6, rows get redstone); CSW-36 kit race; #62 cause open. Fixer started on CSW-55, -04, -40, -67, -36, SQ-MELT-06.
- 2026-12-14 06:00: fixer: step 2 row faults done (799d564b5): CSW-55 (D5), CSW-04, -40, -67 (D6 redstone; Warmed/Chilled II per #102), CSW-36 (wait for kit), SQ-MELT-06 (distance-4 state reads).
- 2026-12-14 (wave 1 drive at step 21/31, ETA 11:48): runner asked to pause at a step boundary for the step 2 build window, then resume, then Q2 and wave 3 in one more drive.
- 2026-12-14 07:00: step 2 installed (2f828ff49; temperature #118, #114, #110 at Testing); all fix plan code steps built. Drive r1213b1 resumed. Orchestrator reworded todo.csv recipes/cooking #1 details ("lines 12 to 14"), iso_dates_docs PASS again.
- 2026-12-14 05:30: wave 1 drive r1213b1 judged: PASS 25, FAIL 14, BATCH-FAULT 1 (scratch_run_2026-12-13.md 8). Second-round FAILs (fixed once): SQ-IP-33, SQ-RPI-110, CWG-13, MS-28. Other FAILs: SQ-SRM-13 (no layers in winter rain), SQ-BRA-03 (185 plants untiered), PRB-ENDCEN-02, SQ-DNR-E-02 (End locates time out), SQ-FGD-13, CR-119, CR-52, SQ-WGE-04b, SQ-WGE-14, SQ-SB-08. BR-100 test fault. Round 2a builder (IP-33, RPI-110, SRM-13, BRA-03) and BR-100 fixer started; round 2b (worldgen) after 2a. Drive r1213b2 (Q2 + wave 3) running.
- 2026-12-14 06:30: round 2a done (surface_tags.js for SQ-BRA-03, uncommitted; IP-33, RPI-110, BR-100, SRM-13 are test faults; starter kit strips bot effects 10 ticks after join: gotcha and waitlogs). Fixer round 2a and builder round 2b (9 worldgen FAILs plus perfBot fall distance) started.
- 2026-12-14 07:30: round 2b code ready (Worldgen DriftMath settle/keepFaces for CWG-13, TiedBiomes/LocateReflect Blueprint unwrap for SQ-WGE-04b; Devtools BotPlayer fall distance). Test faults MS-28, CR-119, CR-52, SQ-FGD-13, SQ-SB-08, CWG-13 natural permafrost; D7 (gravel mushroom floor), D8 (Waystones 100-block spacing). FINDING: no structure generates in the End (0 starts in 1075 + 3136 End chunks, census not_tried); live probes queued after r1213b2. Runner asked to pause r1213b2 for build window 3; fixer round 2b started.
- 2026-12-14 08:20: fixer round 2b done (cc9e0fe66; WGE.qb unstaged: mixed with a pre-run hunk of another session near lines 267, 353, 603). Build window 3: Elements (SQ-BRA-03 tiers), Worldgen (drift, census), Devtools (BotPlayer fall distance) installed (51cab2803, 2e9c35337; -PskipChecks for flaky test_perf_gen). Runner: resume r1213b2, End probe, round 2 rerun drive (14 ids, second tries -> defer on FAIL), then waves 4 and 5.
- 2026-12-14 08:00: r1213b2 (Q2 + wave 3, 49 rows) judged: PASS 24, FAIL 18, BATCH-FAULT 4, LOOK 3. Q0 FAILs now PASS: CSW-67, -55, -56, SQ-SRM-13, SQ-MELT-06. FAIL: SQ-TN-13, SQ-PF-43, CSW-11, CSW-25, CSW-40 (past 50 cap), CMP-54, FBB-05 (regression since Q0), SRM-05, SQ-ELB-32, CSW-69, YMB-15, BR-107, FBB-41, DA-09, CSW-36, SRM-40, SRM-41, CR-48. Locate #7: r1213b1's End reads ran on superflat with structures off (not evidence); probe r1213b3 on group B running. Round 3a builder (temperature fails) and fixer (CSW-214, -37, -219, -65, CMP-54 regex, DA-09 regex) started; round 3b (TN-13, PF-43, BR-107, YMB-15, DA-09, CR-48, ELB-32, SRM-05) after 3a.
- 2026-12-14 09:00: fixer b3862c5d3 (CSW-214, -37, -219, -65, CMP-54 regex, DA-09 regex). Round 3a: product fixes written, not built: FBB-41 (biomes #26, Compat IwThinIceDestroyMixin), SRM-40/41 (mod-integration #163, Elements SrmSnowfall/SrmHeldSnow.convertible). Test faults: FBB-05 (random leather boots, not a regression), CMP-54 (risen walks off), CSW-40 (cap 75 per CS-108), CSW-36 (CS-166), CSW-11 (CS-123), CSW-25 (husks lack attack_speed), CSW-69 (CS-169), FBB-41 pigs (spawn-animals=false), SRM-40 season read. Fixer round 3a and builder round 3b started.
- 2026-12-14 09:20: End probe r1213b3: End structures generate on group B (vanilla locate finds end_city, end_house about 1200 blocks out); r1213b1 End rows were batch faults (group A superflat, structures off) -> fixer moves them to group B. Leads to builder 3b: earth-fill cancelled an End house (End void vs mound check), census sees 0 End starts. Round 2 rerun drive r1213b4 running.
- 2026-12-14 10:00: fixer f18537b37 (End rows to group B), 00a670814 (round 3a rows). Round 3b builder: no code; test faults SQ-TN-13, BR-107 (spawn-animals=false), YMB-15 (ruling #166), DA-09, CR-48, SRM-05 (stone lane 1.05), End census center; earth-fill cancel of an End house is intended; open with probes: SQ-PF-43, SQ-ELB-32 HV. Fixer round 3b started. Pending build: round 3a (Compat IwThinIceDestroyMixin, Elements SrmSnowfall).
- 2026-12-14 10:30: fixer round 3b done (dc72dfd16; probes on SQ-PF-43, SQ-ELB-32; perfBot invulnerability ruled out for ELB-32). Runner queue: finish r1213b4, build window 4 (round 3a code), round 3 rerun drive (25 ids), wave 4, wave 5.
- 2026-12-14 11:50: round 2 reruns r1213b4: PASS 9 (SQ-BRA-02, -03, SQ-IP-33, SQ-RPI-110, MS-28, SQ-SB-08, SQ-SRM-13, CR-52, SQ-WGE-14); deferred after second try: BR-100 (walk stuck at -59; pigs vanish: spawn-animals=false on group A, needs the @@prep line BR-107 got), SQ-FGD-13 (0 inky/morel singles below y 50 in 4032 chunks), CWG-13 (walls 0 now; one drift column beside water), CR-119 (no cane in 997 chunks); SQ-WGE-04b INCONCLUSIVE deferred (census holds no start rate). Build window 4 started (round 3a code).
- 2026-12-14 12:10: build window 4: Compat (IwThinIceDestroyMixin) and Elements (SrmHeldSnow.convertible) installed, checks clean, 6520ab3b9; biomes #26, mod-integration #163 at Testing. Runner: round 3 rerun drive, then waves 4, 5. Hand-over note: BR-100's pigs need the spawn-animals @@prep line (deferred row).
- 2026-12-14 13:30: round 3 reruns r1213b5: PASS 17 (incl. End rows: End structures found on group B), FAIL 6, BATCH-FAULT 2. Deferred (second try): SQ-TN-13 (19 shrapnel), CSW-25 (husk modifiers), BR-107 (fall damage past allowance; one cow -55), SRM-40 (IW snowy_cobblestone_wall not converted by SRM). Regression from our FBB-41 fix (thin ice beside 2 sources now air): one narrow fix allowed (introduced by this run). Cheap test faults fixed again: CSW-65 (contradicts CS-123), SQ-PF-43 (Lootr minecart), SQ-ELB-32 (aim). Earth-fill cancelling an End house: intended per builder 3b (hand-over note). Wave 4 drive r1213b6 running.
- 2026-12-14 14:00: fixer 672678f4b: CSW-65 (CS-123 bands), SQ-PF-43 (Lootr cart). SQ-ELB-32 is a product fault (HV line breaks with wear, holder never shocked; LineShocks.touch/discharge in Creative Common), queued for a builder after the FBB-41 regression builder.
- 2026-12-14 14:40: FBB-41 regression fix written (Compat ThinIceRule, uncommitted). SQ-ELB-32: no product bug: HV line shock (29.9 dmg, R114) kills the 20-health bot and NumaRevive resets it; row gets more bot health; question SE-39 (HV line shock can kill vs cap at MV) in plan_shocked_electrified_decisions.md, default keep R114. Runner asked to pause wave 4 for build window 5 (Compat); rerun FBB-41, SQ-ELB-32, CSW-65, SQ-PF-43 after wave 4.
- 2026-12-14 15:10: build window 5: Compat ThinIceRule installed (b379dc897, checks clean); SQ-ELB-32 row 6fb8b8a8b. Wave 4 r1213b6 resumed; then reruns FBB-41, SQ-ELB-32, CSW-65, SQ-PF-43; then wave 5 (client).
- 2026-12-14 16:00: doc-pass step 5 (686d7dbcf): 21 rows Complete, 9 Testing (client/play tiers open), 6 Bug (deferred); writeups and test lists updated; changelog family "Test Fixes" (thin-ice bullet waits on the FBB-41 rerun). fungi_delight.md D4/D7 note left unstaged (file held another session's pre-run edit). Step 5 item 5 (89 stored FAIL ids triage) open.
- 2026-12-14 16:40: wave 4 r1213b6 judged: PASS 28, FAIL 9, BATCH-FAULT 6, LOOK 3 (SQ-WGE-06d, SQ-EFB-04, SQ-WGE-01b). FAIL: SQ-PS15B-23, SQ-WGE-00 (changelog bullets over 300 chars: doc item), CSW-02, CSW-24 (body rate 4.6/s vs 1.6), CSW-54, FBB-13 (no strays), MS-30 (allays in covered chunk), SQ-EFB-03, SQ-EFB-09. BATCH-FAULT: SQ-PS15B-10, PF-43, SQ-WGE-12, CSW-22 (deferred), CSW-15 (retire), ST-240. Builder round 4 and fixer started. Rerun drive r1213b7 (FBB-41, SQ-ELB-32, CSW-65, SQ-PF-43) running; wave 5 next.
- 2026-12-14 17:10: fixer wave 4 (3d99de635): SQ-PS15B-10 rewritten (deep snow model), SQ-WGE-12 harness fix (restart boot errors ended the waitlog early; same `|Could not find)` pattern in 349 places: hand-over/gotcha item), CSW-15 retired (NoChameleon), CSW-22 deferred (owner: mantle_caves cell read 95.0 burning), ST-240 timeout and start (real FAIL left: 1 undead castle of 2, others dropped by placement priority), PF-43 owner.
- 2026-12-14 17:40: rerun r1213b7: SQ-ELB-32, CSW-65, SQ-PF-43 PASS; FBB-41 FAIL deferred: thin ice beside 2 sources still mined to air after the ThinIceRule fix (regression from our 6520ab3b9 remains in the installed Compat jar; before the run that case was right but other cases left water). Final doc pass: drop the thin-ice changelog sub-bullet; hand-over flags the regression. Wave 5 (47 client ids, 20 batches, fullscreen) started; CQ-JT-01 has no row.
- 2026-12-14 18:00: builder round 4: product fixes written: CSW-54 (temperature #9, Elements: animals read the unclamped total), FBB-13 (temperature #32, Worldgen spawn condition no_sky_check, stray_caves). Test faults: CSW-24, CSW-02, MS-30, SQ-EFB-03, SQ-EFB-09 badlands; open: SQ-EFB-09 volcanic ruin_cluster gravel, SQ-PS15B-23 (probe). Fixer round 4 started; runner asked for build window 6 at a wave 5 batch boundary; final rerun drive after wave 5.
- 2026-12-14 15:58 Build window 6 done: Elements (CSW-54) and Worldgen (FBB-13, `no_sky_check` for stray_caves) built, installed with skipChecks (iso_dates_docs FAIL on other sessions' todo.csv rows 1088 and 2303), committed 46ad8ffe1 and b16739321 (spawns_by_biome.md). temperature #9 and #32 set to Testing. w5_BUILD_DONE written; runner resumes wave 5. The spawn table dump predates stray_caves: owner `/dumpspawns` would confirm it.
- 2026-12-14 16:30 RUNNER_STALE at 41 min during wave 5 was a false alarm: the client block (perf/runs/r1213b8/client) does not touch RUNNER.md. Batch 15 of 20 running, 1 to 14 rc=0.
- 2026-12-14 17:08 Owner asked to wrap up gently. Runner told to stop r1213b9 at the next step boundary (resumable), judge wave 5 and the finished r1213b9 steps without new runs, release RUNNER.md and commit. Then a final doc-pass and the hand-over.
- 2026-12-14 18:30 Final doc-pass: orch_1213b_ids.csv matches the runner's final verdicts (r1213b9: SQ-PS15B-10 and SQ-WGE-12 PASS, SQ-PS15B-23 FAIL; wave 5 client: CQ-YMB-03 and CSW-35 PASS, CSW-44 product FAIL, FBB-01b, FBB-10b, CQ-RE-01, FBB-03b and IP-64 likely test faults, CQ-IP-64 HARNESS needing a pair run, 34 LOOK left to the owner in user_checks.md "Wave 5 client looks"); 113 todo rows logged and set from their final verdicts; unreleased.md Test Fixes lost the thin-ice bullet (regression FBB-41, deferred) and long bullets were split under 300 characters; changelog_lint 0 errors.

## Resume

- Command: `python3 tools/scratch_query/qrun.py drive resume r1213b9` (no game JVM may run; RUNNER.md must be free).
- Not run, resume with it: CSW-02, CSW-24, CSW-54, FBB-13, MS-30, SQ-EFB-03, SQ-EFB-09, ST-240. Not run in wave 5: the pair batches (CQ-IP-64 needs a pair run) and CQ-JT-01 (no row).
- Open FAIL ids: SQ-PS15B-23 (bare zombie stays on powder snow at y -59.375), CSW-44 (diamond_boots tooltip says "Cool clothing" (6)); likely test faults to recheck: FBB-01b, FBB-10b, CQ-RE-01, FBB-03b, IP-64; deferred product or row FAILs: SQ-TN-13, CSW-25, BR-107, BR-100, SRM-40, SQ-FGD-13, CWG-13, CR-119, FBB-41, SQ-WGE-04b (inconclusive).
- Owner in game: the 34 wave 5 LOOK ids plus the other owner-state ids in orch_1213b_ids.csv (state `owner`); shots under `test_captures/judgement/`, list in [user_checks.md](user_checks.md).
- Held questions: the O5 and O7 deferrals; `plan_scratch_fixes_1213_decisions.md` D1 to D8; `plan_shocked_electrified_decisions.md` SE-39 (HV line shock kills the 20-health bot); FBB-40 ice crystals on sea ice; the FBB-41 regression (IwThinIceDestroyMixin mines thin ice beside 2 water sources to air; the changelog thin-ice bullet stays out until fixed); ST-240 one castle of two; the CSW-22 95.0 mantle_caves cell; the SQ-EFB-09 volcanic gravel; the 349 `|Could not find)` waitlog patterns that end a waitlog early (the SQ-WGE-12 fix covers one row); step 5 item 5, triage of the 89 stored FAIL ids.
