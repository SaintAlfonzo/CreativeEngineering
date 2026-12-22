# Scratch run 2026-12-22 (r1222): followups of the 2026-12-15 to 2026-12-22 runs

Queued, not run. Prepared 2026-12-22 by the followups session (scope A to E: code fixes, batch-fault repairs, missing
rows, doc corrections, this queue). The run starts only when the owner asks (skill `scratch-test`). Prep record:
[ledger.md](../../perf/runs/r1222/ledger.md), agent rules [agent_rules.md](../../perf/runs/r1222/agent_rules.md).

## 0. Performance capture

Bulk run: `tools/perf/session/perf_session.sh start r1222` before the first boot, JFR on, `report` without `--prune`
at the end (run default 4).

## 1. Scope

Taken: every row the prep changed or wrote.

| Part | What | Ids |
|---|---|---|
| A | product fix SQ-NE-08 (Creative Delight); six FAIL rows found to be batch faults and repaired | CSW-87, SQ-NE-08, SQ-NE-01, SQ-FGD-20, SQ-CAT-07, SQ-TER-06; pair CQ-SRM-04 |
| B | repaired batch-fault rows | PF-43, SQ-EF-08, SQ-FSD-05, SQ-WG30-E03, SQ-EFB-21, SQ-MELT-P2, SQ-IP-50, SQ-NP-01, SQ-NW-05; pair SQ-TSY-01; own launches FBB-35, CQ-FBB-35b, FBB-36, CQ-BUG-02, CQ-CPT-02 |
| C | new rows in `tools/scratch_query/batches/r1222/` (91) and rows named by a TODO `queue` or reworded in place | c1a_worldgen 6, c1b_blocks 10, c2_crops 31, c3_kitchen 25, c3b_kitchen 11, c4_ui 5, c5_server 3, c5_client 17 (CQ-WGP-01 superseded); SQ-GAP-08, SQ-MG-16, SQ-MG-24, CQ-GAP-02 |

Not taken:
- Owner rulings pending (the brief's skip list, plus SQ-PS15B-11 and SQ-PS15B-16 on `blockrunner #26`): no row
  changed for them.
- Of the 247 writeup ids r1219 listed as having no server row, about 70 already have a row under another id
  (`@from`, title or pass text; [aliases.csv](../../perf/runs/r1222/aliases.csv)). r1219's `scope.py` matched ids
  only. These rows were not changed and are not queued. The rest of the 247: stale tests, owner looks, client-only
  tests, and perf-suite steps (STRS-30, -32, -35, -36, -40). Each is named per id in the ledger.
- FBB-36 waits for a Minecraft 26.4 client jar on the machine. SQ-EFB-16 needs a new square from an earth-fill-on
  census. PF-44 needs a rewrite (the Workspace fixture is gone).

## 2. Tools

`qrun.py drive` for the server plans; `run_captures.py serve` plus `qrun.py client` for the client list; `qrun.py pair`
for the pairs. Plan builder [mkplan.py](../../tools/scratch_query/batches/r1222/mkplan.py) (a copy of r1219's).
Client launch recipes: `tools/scratch_query/batches/r1218/client_end.sh` (`dh`, `cpt02`) and the
`r1212fbb/client.qb` header (bare Frostbitten serve).

## 3. Jars

| Jar | mods/ | build/libs | Rows |
|---|---|---|---|
| creativedelight-1.1.0 | 1.1.0+307f30d8a.dirty-19bb49.2612221337 (installed 2026-12-22 13:56) | same | SQ-NE-08 and every food row |
| creativeatmosphere, creativecommon, creativecompat, creativeloot, backportedPowerGrid | installed 2026-12-17 to 2026-12-19 | rebuilt 2026-12-19 05:48 from 307f30d8a, not installed (`jarstamp.py pending`) | prep_srv.sh swaps the newer build jars in; record the stamps at preflight |

## 4. Order

Estimates: `mkplan.py` charges 4 min per boot plus each row's median earlier wall time (90 s for a row that never
ran), so the new rows count low. The agents' dry runs are added beside it.

| Step | Plan | Rows | Estimate |
|---|---|---|---|
| 1 | rehearsal `server_all.plan.rehearse.json` (short rows that never passed) | 81 | 3.5 to 4.5 h (34 boots) |
| 2 | `qrehearse.py perf/runs/r1222/server_all.plan.json --rest r1222reh`, then the rest of server_1 and server_2 | 28 at most | about 1 h |
| 3 | worldgen_1 (fresh worlds) | 10 | 1 to 2.5 h (c1a sections: 6 fresh worlds) |
| 4 | long_1 (NW-21 pregen at density 4, ST-335 End pregen, SQ-EFB-21, SQ-TER-06) | 4 | 1.5 to 2.5 h |
| 5 | client list [client_list.txt](../../perf/runs/r1222/client_list.txt) on one plain launch | 16 | 20 to 40 min |
| 6 | own launches [client_own.txt](../../perf/runs/r1222/client_own.txt) (FBB L3, L4; CQ-BUG-02; CQ-CPT-02; FBB-36 deferred) | 4 | about 40 min |
| 7 | pairs [client_pair_list.txt](../../perf/runs/r1222/client_pair_list.txt) | 3 | about 45 min |

Total about 10 to 13 h unattended. Prescreen of the full plan: 55 steps, 0 likely, 16 risk (live config edits with a
watcher waitlog; shared waitlog text in rows of different sections), 0 stale
([prescreen_server_all.txt](../../perf/runs/r1222/prescreen_server_all.txt)). Free disk at prep: 37 GB.

Start (when the owner asks; claim [RUNNER.md](RUNNER.md) and run the B1 preflight first):

```
python3 tools/scratch_query/qrun.py drive start r1222reh --plan-json perf/runs/r1222/server_all.plan.rehearse.json
```

## 5. Row map

TODO rows and their test ids are in the `log` lines dated 2026-12-22 ("r1222 prep") of each row; per-id outcomes in
the ledger.

## 6. After the run

Judge (scratch-judge per RES dir), write back per B5, owner looks to the owner with shot links. The doc text the prep
found stale (cold_sweat.md CSW-87 lines, fungi_delight.md 2.3, structure_tuning.md 3.30, can_parity.md CP-31, food.md
FO-30, alcohol_part_b.md VB-94, vintage_delight.md VTD-26, blockrunner.md BR-67, mob_spawns.md MS-09) is corrected
at plan finish once the run confirms it.

## 7. Run notes

- 2026-12-22 prep: queued. No boot.

## 8. Final verdicts

(after the run)
