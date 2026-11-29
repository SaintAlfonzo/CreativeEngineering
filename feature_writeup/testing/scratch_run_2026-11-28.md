# Scratch run 2026-11-28: r1128g wave 1 gate and r1128q r1126q rerun

Runner: subagent of the wave 1 rebuild orchestrator ([plan_wave1_rebuild.md](../plan_wave1_rebuild.md) P7, TODO
`publish-readiness #9`). Owner ruling 2026-11-28: the r1126q rerun drive
([plan_scratch_fixes_r1126q.md](../plan_scratch_fixes_r1126q.md) section 9) runs in the same campaign on the same jars.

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
