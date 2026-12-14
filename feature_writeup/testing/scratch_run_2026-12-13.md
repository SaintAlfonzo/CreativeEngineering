<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-13 (r1213b)

**Type:** run doc (skill `scratch-test`, part B) of the runner for the orchestrator session 2026-12-13b
([orchestration_2026-12-13b.md](orchestration_2026-12-13b.md), rulings O1 to O13). Waves: Q0 rebaseline of
[plan_scratch_fixes_1213.md](../plan_scratch_fixes_1213.md), then Q1 to Q4, then the (C) waves
([orch_1213b_ids.csv](orch_1213b_ids.csv)). Unattended: no owner prompts; behavior questions go to
[plan_scratch_fixes_1213_decisions.md](../plan_scratch_fixes_1213_decisions.md).

## 0. Performance capture

Perf session `r1213b` (`tools/perf/session/perf_session.sh`), JFR on, opened before the first Q0 boot.

## 1. Scope

- Wave 0, drive `r1213b0`: queue Q0 (13 ids): `SQ-SRM-13` `SQ-SRM-06` `CSW-04` `CSW-40` `CSW-67` `CSW-55` `CSW-56`
  `CSW-36` `FBB-05` `SQ-MELT-06` `SQ-MELT-12` `CWG-13` `SQ-SALT-06`. Id list `perf/runs/r1213b/q0_ids.txt`, plan
  `perf/runs/r1213b/q0.plan.json` (`qrerun.py`): 13 rows in 11 sections.
- r1212Lr2 is superseded (orchestration doc): its 16 open ids run in the (C) waves on the installed pack.
- O11: CSW-36 keeps its far locate; no row change before Q0.

## 2. Tools

`qrerun.py` (plan), `qprescreen.py` (0 likely, 4 risk, 11 stale), `qrun.py drive`, `scratch_timer.py`,
`resource_watch.sh` Monitor, `qrun.py judge` / `table`.

## 3. Jars

Installed 2026-12-13 23:48 (`installToMods`, rows in `jar_archive/installed.csv`): backportedPowerGrid
0.6.2-ce-19.2-20+99700424f, creativecalendar 1.0.0+99700424f, creativeelements 1.0.0+99700424f, creativeloot
1.0.0+99700424f. Then 23:51: creativecommon 1.3.0+ec31a7663 and creativecompat 1.1.0+ec31a7663 (rebuilt as
dependencies by the first install; no source change since the installed jars, Compat adds README and NOTICE). Power
Grid shows pending again at ec31a7663 (commit stamp only, `git diff 99700424f ec31a7663 -- development/` empty); not
reinstalled.

## 4. Order

| Step | Content | Estimate |
|---|---|---|
| Q0 | drive r1213b0, server then worldgen sections | about 1.5 h |

## 7. Run notes

- 2026-12-13 23:45 runner started (subagent, session role `test`); RUNNER.md claimed for r1213b.
- 2026-12-13 23:46 preflight: `game_jvms.sh` empty; disk 85 GB free; memory 11 GB available, swap 1 of 15 GB used;
  4 jars pending.
- 2026-12-13 23:48 to 23:51 installs (section 3); `check_all.py --fast` 74 run, 0 failed (WARN dirty_tree: the fixer's
  .qb edits). Perf session r1213b opened.
- 2026-12-13 23:53 drive r1213b0 started; steps 1 to 6 failed at prep within seconds: `prep_srv.sh` line 59 ran
  `ls development/creativeLabels/build/libs/creativeLabels-*.jar` under `set -euo pipefail`, and that build folder is
  gone (cleaned), so prep exited. Env fault, fixed in `tools/scratch_query/prep_srv.sh` (missing build jar now falls
  through to "swap: no build jar", as the other swaps do). Drive stopped and resumed 23:54 (failed steps rerun).
- 2026-12-13 23:55 `scratch_timer.py start r1213b0`, background wait; `resource_watch.sh` Monitor armed.
- 2026-12-13 23:58 clients fullscreen (O1): `run_captures.py` and `eval_client.py` write `fullscreen:true` unless
  `CE_CLIENT_FULLSCREEN=0`; gotchas.md line under Clients.

- 2026-12-13 23:55 steps 1 and 2 boot-failed (each waited 600 s): Creative Delight's Miner's Delight member refuses to
  load without `upstream/miners_delight-1.19.2-1.1.2.jar` in the game folder. The instance keeps its donor jars in one
  `upstream/` folder now, but `scratch_server.sh setup` still linked only the old `*_upstream` folders, so a scratch
  server had only the jars the port fetched from Downloads (the 1.19.2 jar is not there). Env fault, fixed in
  `tools/creative_labels_test/scratch_server.sh` (setup hard-links `upstream/*.jar` into `srv/upstream/`) and
  `tools/perf/eval/eval_client.py` (client setup links `upstream` like the `*_upstream` folders). Drive stopped and
  resumed 2026-12-14 00:00; step 1 boots past mod loading.

- 2026-12-14 00:03 to 00:09 steps 1 to 3 failed again, a new cause: the server stops at datapack load, "Creative
  Worldgen pack creativeworldgen:frostbittenbackport+immersive_weathering+rare_ice+terralith is broken" / "Can't find
  resource pack pack.mcmeta" (`perf/runs/r1213b0/s00/srv/logs/latest.log` line 2046), then "Failed to load datapacks,
  can't proceed with server load". **Product blocker** in the installed creativeworldgen-1.0.0.jar (installed
  2026-12-13 22:51, 1.0.0+f02fb3340): the pack folder
  `development/creativeWorldgen/src/main/resources/packs/frostbittenbackport+immersive_weathering+rare_ice+terralith/`
  (added by e092e1ef5, Lane A8, rare ice in ice caves, mod-integration #162) has no `pack.mcmeta`; the 9 sibling packs
  have one. Every full-pack server (and likely the owner's game) fails to start. Not fixed here (run default 2).
  Drive stopped 00:10 at a step boundary (3/11 failed, resumable `qrun.py drive resume r1213b0`).
- 2026-12-14 00:10 probe boot, no verdicts: in the s02 scratch folder only, the creativeworldgen jar copy got the
  sibling `frostbittenbackport+immersive_weathering+terralith/pack.mcmeta` zipped in: `Done (12.8 s)`, no other boot
  blocker. Stopped; `game_jvms.sh` empty. Q0 waits for a fixed creativeworldgen jar (builder), then `drive resume`.

- 2026-12-14 00:19 orchestrator installed creativeworldgen 1.0.0+236904638.dirty-8b5db9 (pack.mcmeta added,
  mod-integration #194), creativedelight 1.1.0 and creativeelements 1.0.0 (fix plan step 1). Q0 files lint clean with
  `--rows` at 00:20.
- 2026-12-14 00:21 resume. Runner fault: `drive status` right after the `setsid` resume said "driver not running", and
  a second `drive resume` (foreground, `timeout 60`) started a second driver; the two fought over the JVM. Both
  stopped by 00:26 (own pids), orphan s00 server stopped. The s00 boot reached `Done (`: **mod-integration #194
  verified** (no datapack error). SQ-MELT-06 got CRASH because its server was stopped under it: added to
  `perf/runs/r1213b0/rerun.txt`. Single driver resumed 00:26 (step 2). Gotcha added.
- 2026-12-14 00:27 timer wait and resource Monitor re-armed. Orchestrator note: since temperature #112 every bot is
  temperature-immune (TestImmunity); a row failing only because a bot does not get cold or hot is BATCH-FAULT "bot
  immunity".

- 2026-12-14 01:11 drive r1213b0 finished 11/11 steps; no stall, no resource alert. 01:14 to 01:26 rerun drive
  r1213b0r (SQ-MELT-06, rerun.txt). Judged by the runner (`qrun.py judge`, text evidence). No row failed only for bot
  temperature immunity: TestImmunity gates Elements level effects, damage, frost and cues only (TempEffects,
  PlayerFrost, TempCues); the failing temperature rows read `target_temperature`, Cold Sweat's own `warmth`, armor
  clothing rules and fish effects, which it does not touch.
- SQ-SRM-13 vs SQ-SALT-06: not the same cause. SALT-06 PASS with "NOTE rain cases: biome minecraft:plains, isRainingAt
  true". SRM-13 is about snow, not rain: at the located snowy taiga (y 140, season not set by the row) rain gave 0 snow
  layers and thunder 0 falling snow entities. Since the precipitation redesign, snowy taiga is a cold season type
  (snow line 192, `[temperature.precipitation] snowLineCold`, and "only where it is cold enough to snow" for Snow! Real
  Magic's falling snow), so off-season it rains at y 140. Likely a row fault (the row pins no winter season), to
  confirm in fix plan step 2.
- 2026-12-14 01:26 Q0 done; no game JVM.

## 8. Final verdicts


Wave 0, Q0 (drive r1213b0 and rerun r1213b0r, installed pack 2026-12-14 00:19, results `perf/runs/r1213b0/sNN_res`,
`perf/runs/r1213b0r/s00_res`).

| ID | Result | Evidence |
|---|---|---|
| SQ-SRM-13 | FAIL | rain: 0 snow layers on the platform (`count ... n=0`), 1 falling snow entity; thunder: 0 falling snow entities. Likely row fault after the precipitation redesign (no winter season, y 140 under the cold snow line 192) |
| SQ-SRM-06 | PASS | 6 checks |
| CSW-04 | FAIL | Hearth fueled (HotFuel 990, 14 coal) but c04 has no `cold_sweat:warmth` (effects=-) after 1500 ticks |
| CSW-40 | FAIL | Hearth HotFuel 990, potion and clay refused (fine), but c40 target 16.64 = world 16.64 and c40b 66.96 = world 66.96 |
| CSW-67 | FAIL | c67 target 17.05 = world, c67b 82.05 = world; no warmth or frigidness: the Hearth changes neither bot |
| CSW-55 | FAIL | tropical fish chilly, health 3.0 (fine); the cod in the frozen-ocean tank gets `creativeelements:hot` (want no creativeelements effect) |
| CSW-56 | PASS | 7 village villagers at 20/20; heads: 6 `wardrobe:snowy_helmet`, 1 `minecraft:leather_helmet` (allowed by ruling R2; the row's "no helmet" pass is to be rewritten); moved villager freezing |
| CSW-36 | FAIL | heat: bare, iron, netherite, leather all 74.99, Felsic 50.0; cold: all 5.625, Felsic 45.0: armor clothing rules change nothing, Felsic works. Far locate ran, no hang |
| FBB-05 | PASS | 15 checks |
| SQ-MELT-06 | FAIL | rerun r1213b0r: the ice at distance 4 from the torch is no longer ice (`SQ-MELT-06-torch_ice4_ice` missing); the other five lights keep their distance-4 ice. First try CRASH (runner stopped its server, see 7) |
| SQ-MELT-12 | PASS | 10 checks |
| CWG-13 | FAIL | qrun HARNESS (shell exit), but the shell checks are the pass: drift_judge walls 23 (max 0), permafrost under 1050 shallow-drift columns and cryosol under 23 deep ones (want 0); drift share 0.651 (O6 range) |
| SQ-SALT-06 | PASS | 9 checks; rain cases isRainingAt true in plains |

Counts: PASS 5, FAIL 8 (product unless the fix plan proves a row fault; SQ-SRM-13 likely a row fault).
