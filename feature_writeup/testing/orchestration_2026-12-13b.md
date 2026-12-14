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
