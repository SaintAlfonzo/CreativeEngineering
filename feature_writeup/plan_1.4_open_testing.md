<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4 open testing plan (2026-12-30)

**Type:** plan ([layout.md](todo/layout.md) type b) and the run doc index of its execution. Row status and row text stay
in `todo.csv`.

Rows: [rows.csv](todo/open_testing_1_4/rows.csv), a snapshot of 2026-12-30; step 1 rebuilds it. No open questions.
Run rules: skill `scratch-test`. The run is authorized (T4) and starts when the start gate holds.

## Scope

Rows of versions `1.4.0` and `1.4.0+`, status `Testing`, with an `S` or `C` tier not yet `+`.

| Count (snapshot) | Rows |
|---|---|
| All | 929 |
| Open `S` (server) | 216; 132 name an existing batch test |
| Open `C` (client) | 812; 668 name an existing batch test |
| No batch test found | 193 |

A row can be open in both tiers. A named batch test may be stale or cover only part of its row.

Out: tiers `P` (play) and `T` (tuning), batch rows marked `@owner`, anything that needs a behavior or feature choice,
rows not yet built.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| T1 | "build a plan to start executing the open and decision free 1.4.0+ testing after the build sessions work is complete" | Plan now, run after the leftovers build | 2026-12-30 | owner, coordinator session |
| T2 | "1.4.0 and 1.4.0+" | Both versions, the 1.4.0 leftovers first | 2026-12-30 | owner, coordinator session |
| T3 | "Server + checkable client" | All server tests; client tests a log or a clear pass rule can judge. Screenshots that need the owner are collected for one review | 2026-12-30 | owner, coordinator session |
| T4 | "can you start an opus high effort execution of the test plan when the current agent says its done?" | The run is authorized: the coordinator session starts a fresh Opus agent at high effort once the leftovers session reports steps 8 and 9 done and the start gate holds | 2026-12-30 | owner, coordinator session |

## Start gate

All of these, checked before step 1:

- [plan_1.4.0_leftovers.md](plan_1.4.0_leftovers.md) steps 8 and 9 are done and committed.
- [RUNNER.md](testing/RUNNER.md) is `idle` and no game JVM is up (the update pipeline session shares the machine).
- `python3 tools/jarstamp.py pending` lists nothing.
- Dumps in `kubejs/exported` match the installed jars.

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 Select (offline) | Rebuild rows.csv. Tick tiers already passed in r1228b and r1229 but not written back. Mark each test: server, client with a text check, client screenshot only, stale, missing. `qrun.py lint`, `qrun.py dry`, `qprescreen.py`; record the time estimate here | `scratch-judge`, then `doc-pass` for ticks | yes | done 2026-12-30 (r1230) | - |
| 2 Server, existing tests | Open `S` with a current test: cheapest first, then worldgen (fresh world per group) | runner | yes | done 2026-12-30: 4 rows left to run, 3 PASS, 1 batch fault | - |
| 3 Server, missing tests | Write batch rows for open `S` without one, rehearse (`qrehearse.py`), run | `general-purpose` writes, runner runs | yes (`r1230/a_server.qb`) | done 2026-12-30: 21 PASS | - |
| 4 Client, existing tests | Open `C` with a text check; screenshot-only tests are skipped here | runner | yes | done 2026-12-30: 15 rows, 7 PASS, 8 with new shots for the owner | - |
| 5 Client, missing tests | Write rows only where a log or count can judge the result; the rest go to step 6's list | `general-purpose`, runner | yes (`r1230/k_client.qb`, `p_pair.qb`) | done 2026-12-30: 27 rows, 22 PASS, 4 FAIL, 1 batch fault | - |
| 6 Hand over | Verdicts to TODO rows, FAILs as rows, one list of what needs the owner (with image links), `check_all.py --docs` | runner | yes | done 2026-12-30 | owner: [owner_looks.md](todo/open_testing_1_4/owner_looks.md) and the questions in the run doc 3.4 |

## Step rules

- One claim in RUNNER.md, one run doc per run (`testing/scratch_run_<date>.md`), results in `perf/runs/<run id>/`.
- Product bugs are logged with a TODO row and are not fixed in-run (skill default 2). Test faults are fixed and rerun.
- Commit at the end of each step, push to `agent_staging`.
- Run it as `qrun.py drive` with `scratch_timer.py`, so a long queue needs no polling.
- A step too long for one sitting stops at a row boundary; the run doc names what is left.

## Running changes

- 2026-12-30: plan written. Nothing run.
- 2026-12-30: step 1. Most open tiers had already passed and were not written back (evidence rows named only the first id of a
  `@from` list): 283 tiers ticked from recorded verdicts, 90 rows Complete. Nearly every "never run" draft is superseded by a later row.
  `tools/scratch_query/qopen.py` rebuilds `rows.csv`.
- 2026-12-30: steps 2 and 3. Run doc: [scratch_run_2026-12-30.md](testing/scratch_run_2026-12-30.md).
- 2026-12-30: steps 4 to 6. Findings, rows not run and owner questions: run doc section 3. Four new rows: `jei-ordering #18`,
  `hostile-delight #10`, `soups-salads-and-sandwiches #1`, `cooking-recipes #4`. About 185 draft client rows and 138 open client rows without a
  test id were not run: only a look or hand play can judge them. `qopen.py --looks` writes the owner's picture list.
