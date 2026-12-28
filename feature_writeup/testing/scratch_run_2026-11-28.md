# Scratch run 2026-11-28: r1128g wave 1 gate and r1128q r1126q rerun

Runner: subagent of the wave 1 rebuild orchestrator ([plan_wave1_rebuild.md](../old_plans_need_execute/plan_wave1_rebuild.md) P7, TODO
`publish-readiness #9`). Owner ruling 2026-11-28: the r1126q rerun drive
([plan_scratch_fixes_r1126q.md](../old_plans_need_execute/plan_scratch_fixes_r1126q.md) section 9) runs in the same campaign on the same jars.

## 0. Performance capture

Perf session `r1128g` (`perf_session.sh start r1128g`, JFR on), covering the gate drive, the client block and the
r1128q drive.

## 1. Scope

Taken:

- r1128g gate, server: plan_wave1_rebuild.md section 4 boots (SQ-CC12-01, -02, -03 full pack, SQ-RPS-01, -04, -10,
  -11), changes since the last gate (SQ-TER-07, SQ-RDB-02, SQ-RFX-28, SQ-POT-02, SQ-NS-01, SQ-CMP-40, SQ-SRM-05), the P4
  rows (SQ-CMP-43, -44, -45, SQ-RPS-16), open verdicts (SQ-CCO-08, SQ-MELT-11, -17, -18, -20, SQ-RPI-11, -12, -13,
  -92). List `perf/runs/r1128g/gate_ids.txt`, plan `gate_ids.plan.json` (27 rows, 22 steps).
- r1128g gate, client: CQ-CC13-02, CQ-CC13-05 (Common alone), CQ-CMP-21, -26, -33, -36, -41, CQ-MELT-02 (full pack),
  CQ-RPS-14, -15 (Raspberry Pie isolated pair).
- r1128q: `perf/runs/r1126q/rerun2.txt` plus every test id of plan_scratch_fixes_r1126q.md sections 3 to 6, minus the
  ids already in the gate, plus SQ-HH-321 (capture for SQ-HH-322). List `perf/runs/r1128q/ids.txt` (155 ids), plan
  `ids.plan.json` (154 rows, 72 steps; SQ-TSY-01 is a client row, left out).
- R2b (`perf/runs/r1126q/start_r2b.sh`, 318 rows) only if time allows after the gate is judged.

Not taken: the rest of the queue.

## 2. Tools

`qrun.py drive` (gate and r1128q), `qrerun.py` (plans from id lists), `qrun.py client` with `run_captures.py serve`,
`qrun.py pair` (Raspberry Pie), new `tools/scratch_query/cli_drops.py` (client drop list for a modset spec; replaces
the hand-made `rps_drops.txt`).

## 3. Jars

`NOSWAP=1`: the run uses the installed jars only. No DROPJARS (the 4 jars r1126q dropped have mod_sides.md rows now).

| Jar | mods/ stamp | Rows |
|---|---|---|
| creativecommon-1.3.0.jar | 1.3.0+e6bb01ddc clean | all |
| creativecompat-1.0.0.jar | 1.0.0+e6bb01ddc clean | CC12, CMP, NS, POT, RFX, SRM, TER, MELT |
| solRaspberryPie-1.0.0.jar | 1.0.0+e6bb01ddc clean | RPS, RPI |
| creativedevtools-1.0.0.jar | e6bb01ddc | all (verbs) |
| creativecalendar, creativeloot | 1.0.0+235159e21 installed; 5f2cecc32 builds pending | r1128q |

`jarstamp.py pending`: creativeCalendar and creativeLoot 5f2cecc32 built, not installed. Their content equals the
installed jars except `META-INF/MANIFEST.MF` and `META-INF/ce-build.json` (zip compare 2026-11-28 21:0x), so they were
not installed.

## 4. Order

1. Gate server drive r1128g (22 steps, about 1 h).
2. Gate client block: Common-alone client, full-pack client, Raspberry Pie pair (about 45 min).
3. Gate judge (scratch-judge), in parallel with step 4.
4. r1128q drive (72 steps, about 5 h).
5. r1128q judge; R2b if time allows.

## 5. Row map

Plans `perf/runs/r1128g/gate_ids.plan.json` and `perf/runs/r1128q/ids.plan.json` (one step per rows file, section and
world group). Results `perf/runs/r1128g/sNN_res/`, `perf/runs/r1128q/sNN_res/`, client results in
`perf/runs/r1128g/cli_*`, `pair_*`.

## 6. After the run

Gate result on TODO `publish-readiness #9`; product FAILs in the r1126q rerun on their TODO rows; Run log entry in the
queue.

## 7. Run notes

- 21:05 RUNNER.md claimed (r1128g). `check_all.py --fast` exit 0 (47 run, 0 failed). `game_jvms.sh` empty. `df -h /`
  82 GB free (need about 30 GB with margin, no cleanup). `session_role.py test`.
- 21:0x pre-screen of the gate plan: 0 likely, 1 risk (SQ-CC12-02 /reload truncates the KubeJS log), 11 stale rows.
  Stale sources read: creative_engineering.md (CC12), flower_pots.md (false-premise note, POT-02), RpMixinPlugin.java
  (Carrot defaults mixin added, RPS boot rows), raspberry_pie.md (RPI-13, -92), CompatConfig / CWGConfig and
  us_spelling.py (RFX-28): none changes what the rows check; `@reviewed 2026-11-28` set on the 11 rows.
- 21:0x SQ-CMP-45 was draft: steps written (standalone Common + Compat + Cozy: 12 level 3 fishermen, `execute if
  data` rolls offers, at least one ancient fish offer; then `qmodset.py switch OUT pack` + restart: 12 MCA fishermen,
  no ancient fish offer). The Cozy guide text half of the old draft is client-side and stays out. Lint clean.
- 21:09 perf session r1128g open; gate drive r1128g started (`perf/runs/r1128g/start_gate.sh`, NOSWAP=1).
- r1128q pre-screen: 12 likely on 10 rows (SQ-HH-322 capture from SQ-HH-321: added -321 to the list; the rest are
  structure ids absent from the item dumps, bot-loaded or locate coordinates, already judged in r1126q), 46 stale.

## 8. Final verdicts
- 22:00 gate drive r1128g done, 22/22 steps (21:09 to 22:00). judge-1 (s00 to s08) and judge-2 (s09 to s21),
  scratch-judge: PASS 20, BATCH-FAULT 7, FAIL 0. BF-FIX SQ-CMP-45: villagers summoned at y -60 in the normal group B
  world suffocated (3 and 4 of 12 alive) -> summons at y 120 with NoGravity; rerun. BF-FIX SQ-MELT-11, -18, -20: the
  I26 rewrite's `randomtick` advances no game time, so the scheduled melt ticks of packed ice, blue ice and the icicle
  never ran -> `cdevtest tickwarp 6000` after the first randomtick; rerun. BF-FIX SQ-CCO-08: the look read the gravity
  modifier from `data get Attributes`, which never shows it -> `attribute ... forge:entity_gravity get`; rerun.
  BF-FIX SQ-RPI-92: the shell diff ran at `Done (` before the defaultconfigs copy line -> waitlog on the
  `Updated ... ladder.json` line; rerun (r1128gr2). SQ-RDB-02 BATCH-FAULT, not simple: the 2026-11-10 tag baseline
  predates the physics, flavorable and surface tag families, and the allowlist is truncated; five more Rustic coffees
  (dark, honey, milk, pumpkin, syrup) stay in `physics/family/container` (ruling R8 named three) -> owner question.
- 22:03 gate rerun drive r1128gr started (5 rows: SQ-CMP-45, SQ-MELT-11, -18, -20, SQ-CCO-08).
- 22:05 a game JVM appeared, pid 555013, cwd the instance, `--launchTarget forgeclient`, started 22:04: the owner's own
  client. Not ours, never touched; the drive waits (one game JVM at a time). Offline work meanwhile.
- 22:14 the owner's client (pid 555013) exited; the r1128gr drive went on (step 2). SQ-CCO-08 rerun (step 1): both zombies read forge:entity_gravity 0.08, End zombie at near-terminal vanilla speed; both spawn at y 1900, above the End build height (256), where r1123ccr from y 200 PASSED; second fault on the row in this run, so BATCH-FAULT, not simple (hypothesis: no low gravity above build height; proposed rewrite End spawn y 250, reads 1 s apart).
- 22:33 Common-alone client (cli_alone.sh, 419 drops): the single-player world never got created (CREATING): the capture game's own `kubejs/` (the pack's, 156 MB) loaded as a datapack with KubeJS and its worldgen names Terralith density functions; it also carries the pack lang the row must not see. Environment fault: stopped my client (pid 610007, channel stop timed out, killed), held `GAME/kubejs` aside as `kubejs.hold_r1128g` with an empty `kubejs/` for this launch only (restored after), relaunched.
- 22:40 the held-aside folder did not help: `run_captures.py serve` re-copies `kubejs/`, `config/`, `defaultconfigs/`
  and `resourcepacks/` from the instance on every launch (`eval_client.setup`); the second launch failed the same way
  (Tectonic density function) and exited. Harness fix: `run_captures.py serve --bare` (new `make_bare`): after the
  copy, empties `kubejs/`, `defaultconfigs/`, `resourcepacks/` and `config/` (fresh config), the client-side twin of a
  modset's `kubejs = "probes"`, `config = "empty"`; the next launch without it copies the pack back. Used for the
  Common-alone client and, through `QPAIR_CLI_LAUNCH`, the Raspberry Pie pair client. `GAME/kubejs` restored.
  Coordinator note 22:4x confirmed: run blocker, not a Common FAIL.
- 22:45 bare Common-alone client served (pid 651568, 5 jars). CQ-CC13-05: 18 of 18 tooltip checks passed, PASS
  (text). Client stopped 22:47.
- 22:49 full-pack capture client (pid 653927, Distant Horizons dropped) served; `cli_full_rows.sh`: CQ-CMP-21 FAIL
  (target `corpse:corpse` not found), CQ-CMP-26 LOOK, CQ-CMP-33 LOOK, CQ-CMP-36 FAIL (target `trashcans:item_trash_can`
  not found), CQ-CMP-41 CRASH 22:52:31: `NoClassDefFoundError: creativeworldgen/worldgen/DistantClip` in the client's
  integrated server. Cause: another session installed `creativeworldgen-1.0.0.jar` 1.0.0+08161b8ba.dirty into `mods/` at
  22:52:17 (jar_archive/installed.csv) under the running client (GAME/mods holds hard links); the class was not loaded
  yet when its jar was replaced. Environment fault from outside the run, not a Compat result. The rows script then
  hung on the dead client; stopped it (own pids). CQ-CMP-41, CQ-CC13-02, CQ-MELT-02 rerun on a fresh client.
- 22:5x coordinator relay: the owner's other session fixes SQ-MELT-11 / -18 product gaps in Compat Java and the five
  Rustic coffees; r1128q waits for its clean Compat install; this run owns the SQ-CCO-08 and SQ-RDB-02 row rewrites,
  the SQ-MELT-11 / -18 / -20 row faults (icicle light layer, cry_lava2 grass spread, shared cells) and a salt_pk probe.
- 22:55 salt_pk probe (coordinator request; batch `tools/scratch_query/batches/r1128/melt_saltpk_probe.qb`, own group A
  full-pack server in the scratchpad, fresh world): packed ice beside a salt block (y -60 and embedded -61) stays packed
  ice through randomtick 3000 and tickwarp 6 x 600; packed ice alone stays; cryosol beside salt -> dirt during the
  randomtick, then grass. `cdevtest state`: packed_ice and `salt:salt_block` both `random_ticking=false`, cryosol
  `true`: nothing ticks the salt_pk pair, so no melt is ever scheduled. States `perf/runs/r1128g/prb_saltpk_states.txt`.
  (qrun was cut by a 175 s foreground cap after the sixth warp; the states were read from the server log.) Sent to the
  main conversation 22:59. Probe server stopped.
- 23:00 full-pack client relaunched (pid 712681, `cli_full_rows2.sh`): CQ-CMP-41 LOOK (no crash this time), CQ-CC13-02
  LOOK, CQ-MELT-02 LOOK; CQ-CMP-36 rerun `cli_cmp_r` LOOK (the 22:5x FAIL, target not found, did not reproduce).
  The client ended with the session restart at about 23:05 (no JVM at 23:07).
- 23:07 session restart (coordinator): commit by path; r1128q stays held until the new Compat jar (fbf4e78e9, salt
  fix 64ea788ce) is installed by whoever the coordinator names; this run does not install it.
- 23:1x Raspberry Pie pair (`qmodset.py build` rps only + Common, Devtools, KubeJS, Rhino, Architectury in
  `perf/runs/r1128g/rpsA`; bare client through `QPAIR_CLI_LAUNCH`): CQ-RPS-14 LOOK (98 of 98 checks, owner shots),
  CQ-RPS-15 BATCH-FAULT (the launch lacked the row's `--config dietLog extraWidth="x"`; 31 of 32 checks passed,
  generated extraWidth = 48).
- 23:1x client judge (scratch-judge): CQ-CC13-02 PASS, CQ-MELT-02 PASS, CQ-CMP-36 PASS (rerun; first run
  BATCH-FAULT), CQ-CMP-41 LOOK (shots; first run CRASH reclassified BATCH-FAULT, the creativeworldgen swap), CQ-CMP-33
  LOOK (shots), CQ-CMP-21 FAIL and CQ-CMP-26 FAIL: `/kill PerfEval` spawned no corpse (cdevtest entities n=0); the same
  steps spawned one on 2026-11-25 (r1124w7, Compat f16c9ef00); summoned corpses work (CQ-CMP-33). Cause not found:
  possible product regression (Compat, Common or the Corpse mod) or environment; needs a diagnostic rerun.
- 23:2x coordinator: Compat 1.0.0+1b3c60f03 clean installed by the other session (sha1 54d99f4d...; salt:salt_block and
  7 salt lick stages in extraRandomTickBlocks, eight Rustic coffees in physics food). Row fixes (row-fix agent):
  SQ-MELT-11 stone rings under the cryosol cells, SQ-MELT-18 icicle in the air layer, SQ-MELT-18 and -20 on their own
  cells, SQ-CCO-08 spawn y 250 with 1 s reads, SQ-RDB-02 allowlist of the physics / flavorable / surface tag families,
  untruncated diff (`rdb_compare.py --all`), eight-coffee check. Committed cb9cfe09c.
- Compat gate rows rerun on 1b3c60f03 (with r1128q, one drive `perf/runs/r1128q/all_ids.plan.json`, 163 rows, 75
  steps): SQ-CC12-02, -03 (boots with Compat), SQ-MELT-11, -17, -18, -20 (melting), SQ-RDB-02 (item physics),
  SQ-RFX-28 (Compat config defaults changed), SQ-CCO-08 (row fix), SQ-SLT-03 (salt dust, in the r1128q list). Not
  rerun, with reason: SQ-CMP-40 and SQ-NS-01 (nightstand handler, untouched), SQ-CMP-43, -44 (tier and deny tags, not
  physics), SQ-CMP-45 (Cozy trades), SQ-POT-02 (flower pots), SQ-TER-07 (structure tags), SQ-SRM-05 (snow on grass,
  no salt or heat source), CQ-CC13-02 and CQ-MELT-02 (saltable tooltip from tags, unchanged), CQ-CMP-21, -26, -33,
  -36, -41 (corpse, trash can and fog code untouched by the fix).
- 23:3x coordinator: CQ-CMP-21, -26 reclassified BATCH-FAULT (the 22:49:10 /kill made no death; the client's pack scripts mismatched the installed creativeworldgen); diagnostic client rerun after r1128q (Health, Pos, corpse entities right after /kill). r1128q steps 1 to 3 (full pack, 381 jars): bee_nests.js loaded, 0 KubeJS handler errors, no idLoaded error.
- 23:37 HOLD (owner order, relayed): another session stopped r1128q at step 5 (SQ-BREED-03, BREED.qb) while the owner
  profiles a dev client; no game JVM may start until released. Step 5 marked for rerun (`perf/runs/r1128q/rerun.txt`,
  memory pressure from the client beside the server from 23:34). Steps 1 to 4 judged (scratch-judge): SQ-BBQ-06,
  SQ-BBQ-12, SQ-BM-02 PASS; SQ-ROLL-11 FAIL (the golden roll is eaten at full hunger; roll_delight.md ROLL-25 says
  refused, golden_food.md and food.md 3.10 say golden foods are always edible: owner ruling, logged on
  `food/types-and-tuning #3`). Resume: `qrun.py drive resume r1128q`.

## 8. Final verdicts

### 8.1 Wave 1 gate (r1128g, interim 2026-11-28 23:45)

Jars: Common 1.3.0+e6bb01ddc, Raspberry Pie 1.0.0+e6bb01ddc, Devtools e6bb01ddc; Compat 1.0.0+e6bb01ddc for these
verdicts (Compat 1.0.0+1b3c60f03 installed 23:1x, its reruns are in r1128q, held).

| ID | Result | Evidence |
|---|---|---|
| SQ-CC12-01 | PASS | Common-only boot, 1.3.0, swap summary, 0 startup errors (r1128g s00) |
| SQ-CC12-02 | PASS | Common + Compat + Calendar, 0 KubeJS errors; rerun on 1b3c60f03 pending (r1128q) |
| SQ-CC12-03 | PASS | full pack, 766 aliases, third-party optional-class lines only; rerun on 1b3c60f03 pending |
| SQ-RPS-01, -04, -10, -11 | PASS | Raspberry Pie isolated boots (text) |
| SQ-RPS-16 | PASS | Carrot hearts off by default (text) |
| SQ-TER-07 | PASS | both tags hold the ported structures; absent-mods lines name real absent mods |
| SQ-RDB-02 | BATCH-FAULT | 2026-11-10 tag baseline predates the physics, flavorable, surface families; row rewritten (cb9cfe09c), rerun on 1b3c60f03 pending |
| SQ-RFX-28 | PASS | config spelling; a dev date in a player-facing comment (cosmetic); rerun pending |
| SQ-POT-02 | PASS | framed and hanging pot counts equal the vanilla pot (124) |
| SQ-NS-01 | PASS | nightstand: no hopper transfer (ruling N5) |
| SQ-CMP-40 | PASS | jar and config lines as expected |
| SQ-CMP-43 | PASS | Compat alone fills the surface tiers and the vein undo deny tag |
| SQ-CMP-44 | PASS | 18 of 29 tags equal the dump, 11 differences explained; rs_connector / rs_relay and ctd_ losses for the owner |
| SQ-CMP-45 | PASS | standalone 10 of 12 fishermen offer ancient fish; full pack none (r1128gr, steps written this run) |
| SQ-SRM-05 | PASS | snowed pad stays, bare pad grasses |
| SQ-CCO-08 | BATCH-FAULT | zombies spawned above the End build height (y 1900); row rewritten to y 250, rerun pending |
| SQ-MELT-11 | FAIL | salt_pk: packed ice beside salt never melts (probe: neither block random ticks); fixed in Compat 1b3c60f03 (64ea788ce); cry_lava2 a row fault (grass spread), fixed; rerun pending |
| SQ-MELT-17 | PASS | snowy stone decor melts to the plain block |
| SQ-MELT-18 | FAIL | icicle stays: icicle in the grass layer with block light 0 (row fault per the other session's diagnosis), row fixed; rerun pending |
| SQ-MELT-20 | PASS | after the tickwarp fix (r1128gr) |
| SQ-RPI-11, -12, -13 | PASS | text; SQ-RPI-13 live pot run stays an owner check |
| SQ-RPI-92 | PASS | after the waitlog fix (r1128gr2) |
| CQ-CC13-05 | PASS | bare Common-alone client: 18 of 18 potion names |
| CQ-CC13-02 | PASS | saltable tooltip lines (text) |
| CQ-MELT-02 | PASS | saltable tooltip under the Compat key (text) |
| CQ-CMP-36 | PASS | trash can screen, contents deleted on close (rerun cli_cmp_r) |
| CQ-CMP-41 | PASS | owner shot review 2026-11-29: all good; owner shots `test_captures/judgement/qrun_cli_cmp41/` (fog start, warped forest, portal view) |
| CQ-CMP-33 | PASS | owner shot review 2026-11-29: all good; owner shots `test_captures/judgement/qrun_cli_cmp/CQ-CMP-33_*` |
| CQ-RPS-14 | PASS | owner shot review 2026-11-29: all good; 98 of 98 checks; owner shots `test_captures/judgement/qrun_pair_rps/CQ-RPS-14_*` |
| CQ-CMP-21, -26 | BATCH-FAULT | `/kill PerfEval` made no death in that client (other session's cause hunt); diagnostic client rerun pending |
| CQ-RPS-15 | BATCH-FAULT | launch lacked the row's `--config extraWidth="x"`; 31 of 32 checks passed; shots `qrun_pair_rps/CQ-RPS-15_*` |

Counts (37 rows): PASS 27, FAIL 2, BATCH-FAULT 5, LOOK 3 (owner shots). No product FAIL left open on the release
jars except SQ-MELT-11 salt_pk, fixed in the Compat jar now installed (1b3c60f03) and waiting for its rerun.
- 23:56 hold lifted (relay); `qrun.py drive resume r1128q` (step 5 SQ-BREED-03 reruns as the stopped step).

### 8.2 Stop (owner, 2026-11-29 00:35)

The owner first set steps 60 to 87 aside, then stopped the run. The runner agent was stopped by the owner; the
orchestrator requested `qrun.py drive stop r1128q` at 00:35 during step 21 (EN.qb, SQ-EDL-04, marked for rerun).
Resumable: `python3 tools/scratch_query/qrun.py drive resume r1128q` (state perf/runs/r1128q/drive/state.json).

- Run, not judged (steps 5 to 20): SQ-BREED-03, SQ-CBA-03, SQ-CBB-10, -11, SQ-CBM-04, SQ-CBO-32, SQ-CBP-07, SQ-CC12-02,
  -03, SQ-CCO-08, -16, SQ-DDP-07, SQ-CDNS-11, SQ-PS-05, SQ-CM-33, SQ-CSN-02, SQ-CS-04, SQ-CDFO-03. Logs under
  perf/runs/r1128q/s04 to s19 `_res`. Gate rows among them: SQ-CC12-02, -03, SQ-CCO-08.
- Wave 1 gate reruns not reached (Compat 1b3c60f03): SQ-SLT-03 (step 27), SQ-MELT-11, -17, -18, -20 (step 32),
  SQ-RDB-02 (step 53), SQ-RFX-28 (step 59).
- Wave 1 client rows not run: CQ-CMP-21, -26 diagnostic client (right after `/kill PerfEval`: `/data get entity
  PerfEval Health`, `/data get entity PerfEval Pos`, `/cdevtest entities 0 101 2 64 type=corpse:corpse nbt`, the log
  lines of that second; if the player stays alive at full health, the hunt moves to what absorbs outOfWorld at
  3.4E38); CQ-RPS-15 with the row's `--config extraWidth="x"` launch option.
- r1126q rows not reached (steps 21 to 87, 127 rows; 60 to 87 set aside by the owner for a later fix): listed by
  `qrun.py drive status r1128q`.

- 2026-11-29: owner judged the CQ-CMP-41, CQ-CMP-33 and CQ-RPS-14 shots: all good (PASS). Gate counts now PASS 30, FAIL 2 (fixed, rerun pending), BATCH-FAULT 5, LOOK 0.

### 8.3 Wave 1 gate finish (r1129g, 2026-11-29 03:02 to 03:55)

Runner subagent of the end-of-session test pass (plan_wave1_rebuild.md 7, "Left to finish P7" items 1 to 3; owner
rulings plan_load_tick_perf.md R17). Jars: `mods/` as installed, `NOSWAP=1` (newer perf builds of Common, Compat,
Devtools and Raspberry Pie in build/libs and jar_archive/perf_hold/ not used): Common 1.3.0+e6bb01ddc (sha1 f3b3ad2a...),
Compat 1.0.0+1b3c60f03 (54d99f4d...), Raspberry Pie 1.0.0+e6bb01ddc (735a868d...), Devtools e6bb01ddc. Perf capture
skipped (short targeted run). Drives `perf/runs/r1129g` (5 steps, 8 rows), reruns `r1129gr`, `r1129gr2`; clients
`perf/runs/r1129g/cli_*`, pair `pair_rps15`; run-only probe `tools/scratch_query/batches/r1129/cmp_kill_diag.qb`.

Run notes:

- 03:02 `session_role.py test`; RUNNER.md claimed. `check_all.py --fast` exit 0 (50 run, 0 failed). `game_jvms.sh`
  empty, 70 GB free (no cleanup). `jarstamp.py pending`: Common, Compat, Devtools a1ec37ac8 and Raspberry Pie
  40bc5af4f built, not installed (perf builds, held by the orchestrator). Release jar sha1s in `mods/` equal the plan 7
  table.
- 03:0x item 1, judged the r1128q gate rows (s10 to s12): SQ-CC12-02, -03 PASS. SQ-CCO-08 BATCH-FAULT: both zombies
  read gravity 0.08 and the End one landed at vanilla speed. Cause: the CCO set has no Compat, and since the wave 2
  carve (6255b4b3e, 2026-11-24) the dedicated-server biome-list build is Compat's `CreateGravityServerStartMixin`;
  without it Create Gravity's list stays empty until a reload (upstream behavior, documented in that mixin). r1123ccr
  passed before the carve. Row fix: `> reload` plus a waitlog on Create Gravity's `Reloaded configuration` before the
  summons (third fix on the row; done anyway because the cause is proven from the source and the fix only adds a setup
  step). Rerun in r1129g step 1: PASS.
- 03:05 drive r1129g (item 2, 8 rows): SQ-CCO-08, SQ-SLT-03, SQ-MELT-11, -17, -18 PASS, SQ-MELT-20 FAIL (wall cell not
  melted), SQ-RDB-02, SQ-RFX-28 PASS (looks judged from text). 03:21 done.
- BF-FIX SQ-MELT-20: rerun r1129gr (with a `cdevtest state` read of the wall cell) melted the wall but missed the slab.
  Shaped Architect's Palette packed ice steps on `slowMeltChance` 0.05 per roll, one roll about every 100 ticks
  (melting.md), so 6000 ticks leave each of the 7 blocks a 4.6 % chance of no step (about 28 % that one of them
  misses). Fix: `tickwarp 24000` (about 240 rolls). Rerun r1129gr2: PASS (14 checks). The r1129g and r1129gr results
  reclassified BATCH-FAULT. SQ-MELT-11 and -18 use the same 6000-tick wait for slow-tier blocks and passed; they carry
  the same small flake risk (not changed).
- 03:33 full-pack capture client (Distant Horizons dropped) for item 3, CQ-CMP-21 and -26 diagnostic: `/kill PerfEval`
  reports "Killed" and Common's damage log sees outOfWorld 3.4E38, but Health stays 20, Pos unchanged, no corpse; Instant
  Damage XI (6144 magic) does nothing either; "PerfEval fell out of the world" follows 5 to 15 s later. Cause:
  NumaRevive (`numarevive-1.19-1.2-RELEASE.jar`, third-party, `config/numarevive-common.toml` `death_time = 30`,
  `damage = false`): a lethal hit puts the player into its critical state instead of a death, so no corpse exists when
  the row looks for it. Not a Common, Compat or Corpse regression. Relaunched with `--drop "numarevive-*.jar"`: `/kill`
  killed at once, respawn at the spawn point, corpse with the iron chestplate (PRB-CMPKILL-01). Rows CQ-CMP-21, -26
  rerun: all checks passed, LOOKs open (owner shots, `test_captures/judgement/qrun_cli_cmp_nr2/`). Row fix: both rows
  now `time set noon` and `weather clear` (the fresh capture world starts at night; the first shots were dark) and carry
  a note that their client needs `--drop "numarevive-*.jar"`.
- 03:49 Raspberry Pie pair (r1128g/rpsA server, same jar sha1s; `cli_drops.py` drop list) with the row's `--config
  config/solraspberrypie-client.toml:dietLog:extraWidth="x"`: CQ-RPS-15 32 of 32 checks passed (Forge corrected
  extraWidth to 48; HARDEST after EASIEST), LOOK open for the owner (sort-order shots `test_captures/judgement/qrun_pair_rps15/`).
- `game_jvms.sh` empty after each client; all JVMs were this run's own.
- P8 agent part (gate has no product FAIL): tags moved locally (annotated, not pushed): `creativecommon-1.3.0` ->
  e6bb01ddc, `creativecompat-1.0.0` -> 1b3c60f03, `solraspberrypie-1.0.0` -> e6bb01ddc. Upload folder
  `deploy/wave1_upload/` (untracked): the three jars from `mods/` with `SHA1SUMS.txt` (equal to plan 7), the three file
  changelogs and three page texts from `project_pages/`, `raspberry_pie_sources/` (`rp_libs.py sources`:
  solapplepie 2.2.0 sha1 dfa2f096..., SoL-Carrot 1.14.0 at ddb1729 sha1 440210b0...).
- Queue Run log entry not added: the Run log sits in SALT.qb's rendered block and no run since r1125blk2 added one
  (run default 3).

| ID | Result | Evidence |
|---|---|---|
| SQ-CC12-02 | PASS | r1128q s10: Common, Compat 1b3c60f03, Calendar, Devtools; config written, 0 KubeJS errors (server and startup) |
| SQ-CC12-03 | PASS | r1128q s11: full pack, no mixin apply error, third-party optional-class lines only, 26 of 26 jar startup files, 766 aliases |
| SQ-CCO-08 | PASS | r1129g s00 after the `/reload` fix: End zombie gravity 0.016, Motion[1] -0.716 vs overworld -2.777 at 0.08 |
| SQ-SLT-03 | PASS | r1129g s01: only the allowed FAIL lines; salt:salt_block beside water dissolves in 1 tick (Compat 1b3c60f03) |
| SQ-MELT-11 | PASS | r1129g s02: 20 checks (salt_pk melts on Compat 1b3c60f03) |
| SQ-MELT-17 | PASS | r1129g s02: 11 checks |
| SQ-MELT-18 | PASS | r1129g s02: 13 checks |
| SQ-MELT-20 | PASS | r1129gr2 after the 24000-tick fix: 14 checks (r1129g, r1129gr BATCH-FAULT: one 5 % slow roll missed) |
| SQ-RDB-02 | PASS | r1129g s03: recipes 267=267, loot and items SAME, tag differences all allowlisted, coffees food 8/8 |
| SQ-RFX-28 | PASS | r1129g s04: no broken config comments; dev dates and plan refs still in some player-facing comments (cosmetic) |
| CQ-CMP-21 | PASS | owner shots judged 2026-11-29: "good for now" (player check in game still owed); all checks passed with NumaRevive dropped; owner shots `test_captures/judgement/qrun_cli_cmp_nr2/CQ-CMP-21_*` |
| CQ-CMP-26 | PASS | owner shots judged 2026-11-29: "good for now, needs player check" (player check in game still owed); all checks passed, no `custom elytra failed` line; owner shots `qrun_cli_cmp_nr2/CQ-CMP-26_*` |
| CQ-RPS-15 | PASS (sort order, width); FINDING hover | owner 2026-11-29: everything but the Already Tasted hover looks correct (p3 shots show no hover tooltip there, p4 Not Yet Tried does); TODO raspberry-pie-publish #39, row step tasted_hover added; 32 of 32 checks with the extraWidth launch option; owner shots `test_captures/judgement/qrun_pair_rps15/CQ-RPS-15_*` |

Wave 1 gate now: every server row PASS, no product FAIL open, no jar rebuilt; LOOK 0 (owner shot review 2026-11-29: CQ-CMP-21, -26 PASS with a player check owed, CQ-RPS-15 PASS except the Already Tasted hover, raspberry-pie-publish #39). Left for the owner: `git push -f origin creativecommon-1.3.0
creativecompat-1.0.0 solraspberrypie-1.0.0`, the uploads from `deploy/wave1_upload/` (Common, Compat, Raspberry Pie,
then the Raspberry Pie GitHub release on its tag with the two source zips).

### 8.4 r1128q resume and cause-hunt reads (test pass part 3, 2026-11-29)

Runner subagent of the unattended four-plan orchestrator (owner ruling R17, plan_load_tick_perf.md 6). Scope: r1128q
steps 21 to 87 minus the wave 1 gate rows already passed in r1129g (SQ-SLT-03, SQ-MELT-11, -17, -18, -20, SQ-RDB-02,
SQ-RFX-28, in `perf/runs/r1128q/drive/skip.txt`); judging of steps 5 to 20 (8.2 list); the cause-hunt reads of commit
2e93a971a in a separate drive `r1129q3` (SQ-JFP-01c, SQ-HH-448, -1300, SQ-CDFL-05, SQ-NS-01 and the run-only batch
`tools/scratch_query/batches/r1129/q3_causehunt.qb`: PRB-ENDCEN-01 End census, PRB-TPF10-01 SQ-TPF-10 with fire on and
off); SQ-JFP-01b, SQ-HH-228, -307, SQ-BLC-01, SQ-GFB-02 and SQ-TPF-10 (as is) are in r1128q steps 28 to 85. Chain
`perf/runs/r1129q3/chain.sh` (r1129q3, then `drive resume r1128q`), NOSWAP=1. Perf capture skipped (resume of a
targeted rerun drive; each step's own logs kept).

Jars in `mods/` at the start (jarstamp): Common 1.3.0+db1d73598, Compat and Devtools a1ec37ac8, Raspberry Pie and
Labels 40bc5af4f, Creative Delight, Worldgen, Calendar, Loot 2e93a971a, Brewing ac5d4ff23, Engineering 049a239c1.dirty,
Equipment 933fe3b20.dirty, Magic c9668bef. `jarstamp.py pending` empty.

Run notes:

- 07:36 `session_role.py test`; RUNNER.md claimed. `check_all.py --fast` exit 0 (50 run, 0 failed). `game_jvms.sh`
  empty, 66 GB free (need about 35 GB with margin, no cleanup).
- 07:4x pre-screen `qprescreen.py r1128q`: 10 likely on 8 rows, all known from the r1128q pre-screen (8.1 notes: dead
  structure ids in the item dump, `nsmfix` old-save ids, bot- or locate-loaded coordinates); 41 stale; none changed.
- 07:42 chain started (r1129q3 6 steps, 7 rows).
- 07:4x judge (scratch-judge) of r1128q steps 5 to 20: PASS 14 (with SQ-CC12-02, -03 from 8.3), BATCH-FAULT 2
  (SQ-BREED-03: latest.log rolled over at midnight inside the row, rerun; SQ-CCO-08 as 8.3), FAIL 1 SQ-CDNS-11.
- SQ-CDNS-11 product FAIL: the bot sneak-used Inky Cap Scrambled Eggs on stone, `use PASS`, nothing placed. Cause:
  Creative Delight's Display Delight dish blocks (`compat/DisplayDelightDishBlocks`) have no block item, and the Display
  Delight member's `InterationManager.tryPlaceItem` placed through `target.asItem().useOn(...)`, which is `Items.AIR`
  for them: no dish block was ever placed. Fix ec8b35ea0 (`placeItemless`: placement context, state, survival, one
  food used); Creative Delight 1.1.0+ec8b35ea0 installed 07:5x (installToMods; scratch servers run pinned copies, so
  steps from r1129q3 step 4 on use it). Row back to the omelet (plan B6) plus the inky eggs; rerun listed in
  `perf/runs/r1128q/rerun.txt`. Changelog bullet (Eggs), placeable_food.md, TODO `placeable-food #4` log.
- 07:59 r1129q3 done (6 steps): SQ-HH-448, SQ-HH-1300, SQ-JFP-01c, SQ-NS-01 PASS; SQ-CDFL-05 BATCH-FAULT (BF-FIX:
  no player joined, and Moonlight adds the duplicate bone_broth soft fluid on the join data sync (r1128q s14: the ERROR
  came at the bot's login), so the 0 count proved nothing -> a bot joins before the grep; rerun listed in
  `perf/runs/r1129q3/rerun.txt`). PRB-TPF10-01: fire on 0 items and 2 fire blocks, fire off 4 items: Debugify's
  MC-206922 fix works, the drops burn in the bolt's fire (vanilla). BF-FIX SQ-TPF-10: the row now sets doFireTick
  false itself (SQ-TPF-00's gamerule was missing when it ran alone); r1128q step 64 PASS. PRB-ENDCEN-01: census 48 s,
  end_house 13 slots, 8 predicted no (biome), 5 maybe, all 5 misses `not_tried` (tryGenerateStructure never reached for
  the slot); every End structure, minecraft:end_city included, reads 0 built with only `not_tried` misses. Either no
  End structure generates in the pack or the census misreads the End; PRB-ENDCEN-02 (locate end_city) queued.
- 07:59 r1128q resumed (`drive resume`, step 21); steps 53 and 59 dropped by skip.txt (gate rows), step 32 ran
  SQ-MELT-19 only.
- 08:4x SQ-JFP-01b FAIL again (jar stays empty, tank 4000, both pump phases) with the control passing: product finding
  `jars #15`. Read: Moonlight `SelfItemDisplayTileMixin.getCapability` answers ITEM_HANDLER only and passes the rest to
  super, so the attached capability is reachable; PRB-JFP-01 (tank verb per face, pipe state) queued.
- 09:2x, 10:5x, 12:5x judges (scratch-judge) of steps 21 to 39, 40 to 58, 60 to 78; their BF fixes committed
  (0b317afc8, a19e0dc19), rerun ids in `perf/runs/r1128q/rerun.txt`.
- 12:5x SQ-CWG-10 FAIL: `build_deploy.py --dry-run` raised KeyError 'rustic_upstream' (old deploy/history snapshots
  keep the retired category). Fix 8c697d16a (RETIRED_CATEGORIES, fallback for unknown categories), dry run stages 1.2.3
  cleanly; rerun listed. Dev tooling only, no changelog bullet.
- 13:0x a parallel planning session (plan_batch_faults_perf_1129.md, owner rulings 2026-11-29) added Bug rows for
  SQ-HH-1563 (`hearth-and-harvest #7`), SQ-PS15-07 (`seasoning #30`), SQ-PS15-27 (`new-blocks #1`) from the verdicts;
  this run logs on the existing rows and adds no duplicates.
- 15:2x owner request (coordinator relay): SQ-FN-02 rolled 10 x 500 `/loot spawn` at the batch default pace 2 (2.8 h).
  Rewritten (7a585a0ea): each burst at `pace 0.02`, back to 2 after it. The running row had about 43 min left: its
  qrun (own pid) was stopped at 3715 of 5000 spawns (7 of 10 pairs counted, `perf/runs/r1128q/partial/SQ-FN-02_partial.txt`);
  the drive went on with step 81. FN-02 and the 5 unreached step 80 rows (SQ-DW-02, -RD-27, -WCD-02, -LE-06,
  -WCD-06) went to the rerun list. No loot table sampler verb exists; noted for plan_batch_faults_perf_1129.md A7.
- 15:50 the parallel session installed Compat 1.0.0+8c43ad257.dirty (jar fluid pipes fill Moonlight's soft fluid map
  at server start, `jars #15`; Rare Ice from world generation only) and added its fixed rows (SQ-JFP-01 to -05, -01b,
  SQ-PS15-07, -27, -27b and ten rewritten batch faults) to `perf/runs/r1128q/rerun.txt`. Steps 81 to 87 ran on it.
- 16:10 r1128q drive done: 85 of 87 steps. Step 41 (SQ-PROC-14, deploy/latest mod set) failed the boot: deploy/latest
  is an update payload (1.2.02 base), so creativeworldgen and creativedelight miss mes, lootjs, terralith and others
  (the row's own @fails case); not run, deferred (needs an install payload, release work). Step 80 incomplete (above).
- 16:14 rerun drive r1129qr started (`perf/runs/r1129qr/start.sh`, 64 rows in 41 steps: rerun.txt 58 ids, SQ-CDFL-05,
  SQ-VP-15 as the capture source of SQ-WCD-06, the probes PRB-JFP-01, PRB-POT-01, PRB-ENDCEN-02, PRB-MUSH-01).
  Pre-screen: the remaining likely findings are known (structure ids, locate coordinates, MDP-06's removed cup id).
- 16:3x owner priority (coordinator relay): Common, Compat and Raspberry Pie rows first. r1129qr paused at the step 5
  boundary (STOP file; 5 of 41 steps done, resume `qrun.py drive resume r1129qr`). Results so far: SQ-CDNS-11 PASS
  (omelet and inky cap eggs both placed, CD ec8b35ea0; `placeable-food #4` Complete), SQ-FCK-14, SQ-FO-13, -15 PASS.
- 16:3x Compat rebuilt clean from HEAD and installed: 1.0.0+bfad551b7 (was 8c43ad257.dirty from the other session; the
  held 7814a08d7 jar not installed, it predates the tooltip and jar fluid fixes).

### 8.5 r1129ccr: Common, Compat and Raspberry Pie rows (owner priority, 2026-11-29)

Scope: every row of the CC, CC12, CC13, CCB, CCO, CPP, CMP, RPS, RPI, PF, TT codes plus rows whose section jars are
only creativecommon, creativecompat, solraspberrypie and creativedevtools, in state jar-changed, failed or never on the
current jars (`qrun.py plan --jars creativecommon,creativecompat,solraspberrypie --never --failed --rewritten --client`,
filtered; drafts left out): 305 rows, server 256 (`perf/runs/r1129ccr/server.plan.json`, 96 drive steps), client 49
(`client.plan.json`). Blocked: SQ-PF-13 (needs `cdevtest sleep`, plan_batch_faults_perf_1129.md A7). Jars: Common
1.3.0+db1d73598, Compat 1.0.0+bfad551b7, Devtools a1ec37ac8, Raspberry Pie 40bc5af4f (all clean). NOSWAP=1, no perf
session (rows record their own perf where they need it).

Run notes:

- 16:37 drive r1129ccr started. Pre-screen: 21 likely on 18 rows, all coordinate reads a teleport, bot or earlier row
  of the same section loads (CC-08, -16, CCO-07, -11, PB, PTH, SV) or markers made in another boot (PF-11, -12,
  PTH-13); rows that passed with the same steps before; left as they are.
- 17:0x owner ruling (AskUserQuestion 2026-11-29, relayed by the coordinator): of the 247 jar-changed rows only the 72
  whose tested code changed since their last PASS stamp run (`perf/runs/r1129ccr/select/stale_keep.txt`; method,
  table and checker `stale_classification.csv`, `stale_check.py` there); the 175 in `select/stale_skip.txt` are not
  rerun (their ids went into `perf/runs/r1129ccr/drive/skip.txt` at the step 9 boundary; rows already run keep their
  results). Added after the drive: the T1 smoke rows of Common (SQ-SMK-01 to -04) and Compat (SQ-SMK-18 to -20); the
  boot rows (SQ-CC12-01, -02, -03, SQ-RPS-01, -04, -10, -11) are in the plan already. Remaining: 47 steps, 87 rows.
  Tooling note in plan_batch_faults_perf_1129.md A5 (per-row changed-code check instead of the forced `--jars`).
- 17:09 owner "stop testing gently" (relayed): STOP file at the step 14 boundary; SQ-CCO-12a finished, drive stopped
  (14 of 96 steps, resumable). No JVM left. Client rows and r1129qr not started. Quick judge of r1129ccr steps 1 to 14
  and r1129qr steps 1 to 5 (scratch-judge, no row edits in the wind-down).

### 8.6 Stop and resume point (2026-11-29 17:1x)

| Run | State | Resume |
|---|---|---|
| r1128q | done 85 of 87 steps (41 SQ-PROC-14 cannot boot on the update payload in deploy/latest; 80 cut, its 6 rows in the rerun list) | nothing to resume; SQ-PROC-14 waits for an install payload |
| r1129qr | stopped at step 6 of 41 (rerun list plus probes) | `NOSWAP=1 python3 tools/scratch_query/qrun.py drive resume r1129qr` (plan `perf/runs/r1129qr/ids.plan.json`) |
| r1129ccr | stopped at step 15 of 96; `drive/skip.txt` holds the 175 stale_skip ids (keep it) | `NOSWAP=1 python3 tools/scratch_query/qrun.py drive resume r1129ccr`; then SQ-SMK-01 to -04, -18 to -20; then the client plan `perf/runs/r1129ccr/client.plan.json` minus the stale_skip ids (CQ-TT-07, CQ-RPS-15 first) |

Verdicts (latest per row, `qrun.py table` over the RES dirs):

- r1128q steps 5 to 87 (s04 to s86): PASS 85, BATCH-FAULT 38, FAIL 11, INCONCLUSIVE 5, OWNER 3, HARNESS 2, LOOK 1
  (SQ-DW-03, step 87, unjudged). FAILs: SQ-CDNS-11 (fixed ec8b35ea0, rerun PASS in r1129qr), SQ-JFP-01b (fixed by
  the parallel session in Compat 5940f33ee, rerun pending), SQ-PS15-07, -27 (Rare Ice, fixed 5940f33ee, rerun
  pending), SQ-CWG-10 (build_deploy KeyError, fixed 8c697d16a, rerun pending), SQ-HH-1563 (`hearth-and-harvest #7`),
  SQ-HH-307 (wild mums rate, `largecontent/mod-additions #71`), SQ-MND-18 (pot drop, `licence/cd #4`, probe
  PRB-POT-01 queued), SQ-FDB-07 (`largecontent/mod-additions #18`), SQ-SHB-08 (`mod-integration #44`), SQ-GFB-02
  (`pack/server #25`). HARNESS: SQ-RB-22 (captures from sibling rows), SQ-MIN-03 (fixed, rerun pending).
- r1129q3 (cause hunt): PASS 6, BATCH-FAULT 1 (SQ-CDFL-05, fixed, rerun pending).
- r1129qr steps 1 to 5: PASS 6 (SQ-BREED-03, -CDNS-11, -FCK-14, -FO-13, -FO-15, -SWP-06).
- r1129ccr steps 1 to 14: 31 rows, Common 23 PASS; Compat 8 rows PASS 4, FAIL 2 (SQ-BRA-03 untiered walkable
  blocks, `blockrunner #20` owner decision; SQ-BRA-07 mosaic masonry and copper fence speeds, `blockrunner #19`),
  BATCH-FAULT 2 (SQ-BRA-05, -06: BlockRunner's modifier is client-side, full blocks read "no modifier" on a server;
  needs a client row); Raspberry Pie 0 rows reached.

Rerun list waiting (r1129qr resume covers it): `perf/runs/r1128q/rerun.txt` (58 ids) plus SQ-CDFL-05, SQ-VP-15 and
the probes PRB-JFP-01, PRB-POT-01, PRB-ENDCEN-02 (End: does end_city generate), PRB-MUSH-01 (mushroom fields).
