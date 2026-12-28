# Scratch run 2026-12-08 (r1208fr)

Owner request (2026-12-08): "start executing food_farming and raspberry_pie tests, lowest effort (highest row cleared
number desired) first"; run autonomously, subagents run and judge, resource and hang watch.

## 0. Performance capture

`perf_session.sh start r1208fr` before the first boot; JFR on. Summary: perf/sessions/r1208fr/summary.md (session closed at the wrap-up).

## 1. Scope

Taken: every TODO row with `plan` = plan_food_farming.md or plan_raspberry_pie.md, status Testing, In Progress or Bug,
with an open S or C tier (168 rows). Test ids per row: ids named in the row's fields, ids in its linked writeups on
lines naming the row, and batch rows whose title names the row; superseded rows followed to the row that took them over
(`tools/scratch_query/qbacklog.py`, new this run). Output: `perf/runs/r1208fr/backlog/` (rows.csv, plan.json,
client_ids.txt, unmapped.txt).

- 24 rows with runnable server ids: 62 ids, 26 drive steps, about 6 h.
- 14 rows with runnable client ids: 12 ids, about 20 min plus client boots.
- 131 rows with no runnable row for their open tier (unmapped.txt): mostly Food Tuning client checks; rows for them
  are the high-effort tail, written after the mapped rows run, cheapest first, as time allows.

Not taken: rows of other plans; Planned and Pinned rows; owner-only design-feel rows (`@owner`), whose shots go to the
owner.

Order (lowest effort first): drive steps picked greedily by TODO rows fully covered (plus a quarter per row partly
covered) per minute, using each id's median earlier run time and 240 s per boot. Then the client block, then the tail.

## 2. Tools

qbacklog.py (planner, new), qprescreen.py, qrun.py drive, scratch_timer.py (check-ins), resource_watch.sh (Monitor),
run_captures.py serve + qrun.py client for client rows. qclean.py fixed this run: a JVM whose cwd is the instance root
(a logic-test harness from another session) held every path in the instance; it is now ignored.

## 3. Jars

`jarstamp.py pending` at preflight: backportedPowerGrid, creativeCalendar, creativeCommon built, not installed in
`mods/`; prep_srv.sh swaps the newer build jars into each srv (verdicts are against them, stamps in each step's
`pinned.json`). No jar is installed to `mods/` by this run.

## 4. Order

| Step | Setup | Run | Estimate |
|---|---|---|---|
| Preflight | claim, check_all --fast, qclean, prescreen fixes (subagent) | none | 30 min |
| Server drive r1208fr | `qrun.py drive start r1208fr --plan-json perf/runs/r1208fr/backlog/plan.json` | 26 steps | about 6 h |
| Judge + reruns | scratch-judge per RES dir; rerun.txt as r1208frr | as needed | 1 h |
| Client block | run_captures.py serve, qrun.py client | 12 ids | 1 h |
| Tail | new rows for unmapped rows, cheapest first | as time allows | open |

## 5. Row map

`perf/runs/r1208fr/backlog/rows.csv` (TODO row, tiers, server ids, client ids, ids not found, seconds).

## 6. After the run

TODO logs and `+` tiers (B5), FAIL rows, perf summary, RUNNER.md released.

## 7. Run notes

- 2026-12-08 17:57 claimed RUNNER.md. check_all --fast: 62 run, 2 FAIL, both tooling outside the run (tab_indent: 1
  file to convert; test_perf_gen: noise parts self time), logged for the hand-over.
- 18:05 disk 19.4 GB free; qclean --old deleted 0 GB: a java logic harness (another session, cwd = instance root)
  held every path. qclean.py fix (above); rerun freed 10.7 GB (recordings), 30.1 GB free.
- 18:08 qbacklog.py plan written; qprescreen: 26 steps, 8 likely findings on 6 rows (SQ-CS2-03, SQ-HOP-06,
  SQ-PS15-07, -11, SQ-RD-26, SQ-CORN-04), 38 stale; fix subagent started.
- 18:12 prescreen fixes back (subagent): SQ-HOP-06, SQ-RD-26 forceload around the locate; SQ-PS15-07, -11 @@code
  paths -> creativeElements; SQ-CORN-04 rhome setup moved into the row; SQ-CS2-03 superseded in the bundle copy too (left
  out); 20 stale rows in steps 1 to 10 read and marked @reviewed (no behavior change). Plan regenerated: 61 ids, 25 steps;
  prescreen 0 likely, 6 risk, 15 stale (past step 10). Rehearsal skipped: most rows already ran in earlier runs.
- 18:13 drive r1208fr started (systemd unit r1208fr-drive), check-in timer scratch-check-r1208fr; ETA about 02:00 (34 steps by the driver count).
  Tail subagents writing `batches/r1208/client_tail.qb` (74 C-only Testing rows) and `server_tail.qb` (15 rows).
- 18:18 server tail rows back (subagent): `batches/r1208/server_tail.qb`, 11 rows (SQ-CBA-19, SQ-RPI-104 to -111,
  SQ-SY-22, SQ-FDI-07) for 11 TODO rows, group A, lint and prescreen clean; skipped food-tuning #50, #55, #56,
  scratch-1115-follow-ups #24 (client only). Runs as drive r1208frt after r1208fr. Earlier results the planner missed
  (titles without TODO ids): SQ-RPI-100, -101, -102 PASS, SQ-RPI-99, -103 LOOK (r1203d s20): judged with the new rows.
- 18:27 client tail rows back (subagent): `batches/r1208/client_tail.qb`, 58 rows for 67 of the 74 C-only rows
  (12 text-judged, 18 text + LOOK, 26 LOOK from shots, 2 `@owner`); lint 0 E, 25 W (cfgedit: CQ-RPI-101, -107, -108,
  CQ-FDI-11, -12 edit the client toml live; rerun on `serve --config` if shots show no change). food-tuning #8 maps to
  CQ-RPI-52. Skipped (harness cannot): raspberry-pie-publish #22, #23 (widget hovers), food/types-and-tuning #2 (values
  undocumented), textures/food #10 (not in game), interface #24 (capture window too narrow), largecontent/mod-additions
  #63 (attack held during shot), #90 (needs a pair run). Owner question: CQ-RPI-110 uses the pack gate 5
  (`minFoodsToActivate`); user check CQ-RPI-54 says 10.
  Client block order: client_ids.txt (12 ids), then client_tail.qb text-judged rows first.
- 18:39 judge 1 (s00 to s06, 17 rows): PASS 14, FAIL 1, BATCH-FAULT 2. SQ-W3D-13 FAIL: `[wild-crops] 5 overworld
  biomes ... match no rule` (terralith cave/crystal_caves, cave/desert_caves, cave/ice_caves, mountain_steppe,
  skylands), already tracked as wild-crops #14 (Bug). BF-FIX SQ-ROLL-11: stale expectation (no eating at full hunger)
  -> golden roll always edible (mod-updates #5, plan_1.3.1.md R4-2); rerun queued. BF-FIX SQ-HH-1257: day zombies
  burned before the read -> `time set midnight` first; rerun queued. Doc follow-ups for a doc pass: roll_delight.md
  ROLL-25 still says "not eaten at full hunger"; food.md says 31 food types (32 now).
- 18:40 family tags applied to the run's 24 batch files (`qfamily.py fill --apply`, plan_test_families.md TF-6, asked by
  the test-families session); check_known family_tags entry removed after `qfamily.py check` came back clean.
- 18:43 driver died after step 9: its qrows (loaded at 18:13) did not know `@@family` and exited on w3_play.qb:6
  ("unknown section field @@family"). Environment fault, no row affected. 18:45 `drive resume r1208fr` (unit
  r1208fr-drive2) on the current qrows; timer restarted. Gotcha added: a running driver keeps the parser it started with.
- 18:47 owner: "gently wrap up". `drive stop r1208fr`; step 10 (w3_play.qb, SQ-W3G-06) had not finished booting
  (no verdict, resumes first). Driver stopped 18:48, no game JVM left. Timer, resource watch stopped; perf session
  closed and reported. TODO rows written back (section 8).

## 8. Final verdicts

Drive r1208fr: 9 of 34 steps done, 19 rows judged: PASS 15, FAIL 2, BATCH-FAULT 2.

| ID | Result | Evidence |
|---|---|---|
| SQ-CF-02 | PASS | benefits empty, 5 / false / 256, no attribute warning |
| SQ-FO-01 | PASS | 1664 foods, 32 types, 358 canned sources, no Missing line |
| SQ-FO-02 | PASS | qrun checks |
| SQ-MDL-01 | PASS | one "27 drop pools" line, no loot-drops warning |
| SQ-PCK-02 | PASS | both pancake tags hold the 7 listed ids, all in food_type/sweet |
| SQ-SWP-03 | PASS | 1 stack rewritten, banana x5 "Kept" |
| SQ-HTD-01 | PASS | six foods poison:1:100:0.2, all hazard |
| SQ-HTD-04 | PASS | qrun checks |
| SQ-LGM-11 | PASS | nausea 92 ticks left of 100, no poison |
| SQ-ROLL-01 | PASS | qrun checks |
| SQ-ROLL-10 | PASS | qrun checks |
| SQ-ROLL-12 | PASS | slice from cutting only, no Roll Delight roll can |
| SQ-HH-309 | PASS | qrun checks |
| SQ-HH-439 | PASS | qrun checks |
| SQ-GLD-17 | PASS | qrun checks |
| SQ-W3D-13 | FAIL | `[wild-crops] 5 overworld biomes ... match no rule` (wild-crops #14, Bug) |
| SQ-W4D-08 | FAIL | `Failed to parse recipe 'hostiledelight:grollrecp'` and `grolllrecp`: component key 'ingredients' (hostile-delight #4, Bug) |
| SQ-ROLL-11 | BATCH-FAULT | stale expectation; fixed, rerun queued (rerun.txt) |
| SQ-HH-1257 | BATCH-FAULT | day zombies burned; fixed, rerun queued (rerun.txt) |

S tier closed: creativedelight/swappers #3, food/types-and-tuning #4, #11, largecontent/mod-additions #46,
hearth-and-harvest #8 (status left Bug: its test passes, the owner decides whether the bug is closed).

### Resume

1. Claim RUNNER.md. `systemd-run --user --unit=r1208fr-drive --collect -p OOMPolicy=continue -E PATH="$PATH" -E
   JFR_MAX=300m --working-directory="$PWD" python3 tools/scratch_query/qrun.py drive resume r1208fr` (25 steps left,
   about 5 h, step 10 first); `scratch_timer.py start r1208fr`; a new perf session.
2. Reruns: `perf/runs/r1208fr/rerun.plan.json` (SQ-ROLL-11, SQ-HH-1257) as drive r1208frr.
3. Server tail: `batches/r1208/server_tail.qb` (11 rows) as drive r1208frt (plan: `qrun.py plan --json` on the file).
4. Client block: `perf/runs/r1208fr/backlog/client_ids.txt` (12 ids), then `batches/r1208/client_tail.qb` (58 rows,
   text-judged rows first).

### Owner questions

- CQ-RPI-110: pack gate `minFoodsToActivate` 5 vs user check CQ-RPI-54's 10. Answered 2026-12-08: 5 (plan_raspberry_pie.md GATE-1).
- hearth-and-harvest #8: SQ-HH-439 passes; close the Bug?
