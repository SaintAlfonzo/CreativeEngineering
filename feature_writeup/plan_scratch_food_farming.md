<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run: never-run food and farming rows (2026-12-09)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record for one long unattended scratch run (skill
`scratch-test`). Row status stays in `todo.csv`: link row ids. Open decisions:
[plan_scratch_food_farming_decisions.md](plan_scratch_food_farming_decisions.md).

## Scope

Rows tagged `*/*/food` or `*/*/farming` (`tools/scratch_query/families.csv`) whose latest result is NEVER
(newest copy of each id, `qfamily.latest_results()`). NOT-RUN, failed, BATCH-FAULT, LOOK, OWNER and DEFERRED rows are
not in this run (owner, 2026-12-09). The table below still counts NOT-RUN too; drop those rows when the list is built. Budget about 16 h wall clock. Server rows first; client rows only after the server pass
finishes (owner, 2026-12-09).

| Side | Runtype | Food | Farming | Total |
|---|---|---|---|---|
| server | data | 175 | 6 | 181 |
| server | player | 112 | 67 | 179 |
| server | blocks | 55 | 67 | 122 |
| server | load | 72 | 6 | 78 |
| server | entities | 17 | 26 | 43 |
| server | jarsets | 36 | 0 | 36 |
| **server** | | 467 | 172 | **639** in 130 batch files |
| client | world | 105 | 16 | 121 |
| client | jei | 44 | 30 | 74 |
| client | tooltips | 35 | 14 | 49 |
| client | screens | 22 | 21 | 43 |
| client | input, load | 6 | 0 | 6 |
| **client** | | 212 | 81 | **293** in 66 batch files |

Counts as of 2026-12-09. Regenerate the list: `qfamily.py select --family '*/*/food' --open` and the same for
`farming`, then keep only rows whose latest result is NEVER.

## Rulings

- Scope is never-run rows only (owner, 2026-12-09).
- Install the latest jars first (owner, 2026-12-09). Done 2026-12-09 02:03: rebuilt and installed Creative Common,
  Creative Compat, Creative Calendar and Backported Power Grid (`jarstamp.py pending`: 0). The install gate refused on
  `test_lines` (another session's uncommitted `plan_cold_sweat.md`, unrelated to the jars), so `-PskipChecks` was used.

- Start now, unattended, with resource and hang watch (owner, 2026-12-09; D3).
- Run record: [scratch_run_2026-12-09b.md](testing/scratch_run_2026-12-09b.md) (scope recount: 334 server and 242
  client never-run ids; 169 server rows drivable, 152 in old-format batches deferred).

## Time budget

`qrun.py dry` over the selection (commands only, no boots): server 639 rows, 2.9 to 11.5 h; client 293 rows, 1.7 to
2.6 h. Boots, prep, world groups and judging come on top, so treat the server pass as 10 to 13 h and the client pass as
a stretch goal for the last 3 to 6 h. Decide at the step boundary after the server pass: if under 2 h remain, stop and
hand over instead of starting a client boot.

## Order (scratch-test run default 6, narrowed)

1. **Preflight (B1), about 30 min.** Claim RUNNER.md, `check_all.py --fast`, `game_jvms.sh` empty, `df -h /` (need
   about 40 GB), `jarstamp.py pending` (Creative Common and Creative Compat are built, not installed: install them
   first or the rows that need them wait; done 2026-12-09, see Rulings), `/dumpall` early.
2. **Rehearse and prescreen (B1), about 45 min.** `qprescreen.py --plan-json PLAN`; the server batches carry 48 lint E
   and 82 W: fix the E rows in the run's `.qb` (run default 11) before the first boot. `qrehearse.py` on the short
   rows that never passed.
3. **Server, cheapest first (about 10 to 13 h).** One drive, `qrun.py drive start r1209ff --plan-json PLAN`:
   data (181), load (78), jarsets (36), then blocks (122), entities (43), player (179), longest last. Perf capture on.
   `qrerun.py` takes only rows in the rows-file layout (35 of the 639); the other batches run by path with
   `--rows`, from the `qfamily.py select` lines.
4. **Judge (B4), rolling.** A `scratch-judge` agent after each phase turns LOOK into PASS, FAIL or BATCH-FAULT and
   fixes simple batch faults (default 11).
5. **Client (only if time remains).** One client launch, `qrun.py client`, in the order tooltips, screens, jei, world,
   input; rows that need the owner's eyes stay LOOK. Client rows start clean ([client rows](agent_notes/README.md)).
6. **Write back and hand over (B5, B6).** Verdict table in a new `testing/scratch_run_<date>.md` section, `todo.py log`
   on each touched row, `RUNNER.md` released, commit and push to `agent_staging`.

## Risks

- Never-run rows sit in old batches (`r1101`, `r1201d`, `r1205`): stale steps are likely. Expect a high
  BATCH-FAULT rate; fix in-run, do not patch pack code.
- `qfamily` counts 483 of the ids as "not in any rows file" for `qrerun.py`; they run by batch path.
- A concurrent run: RUNNER.md currently shows r1209oxd (Creative Oxidation client rows). Do not start until it is
  released.
- Another session's uncommitted `plan_cold_sweat.md` edits fail `check_all` `test_lines`; log it, carry on.

## Progress

- 2026-12-09 02:11 server drive r1209ff started (run doc section 7).
- 2026-12-09 04:59 server drive done (41 steps); reruns r1209ffr (46 ids) and r1209ffr2 (1) done 06:09.
- 2026-12-09 06:12 to 09:05 client pass over 7 launches; ended early: rows that fall-kill the player left later rows
  on a dead player, and the capture world's spawn area is damaged (fresh world needed).
- 2026-12-09 09:10 judged and written back; totals in the run doc section 8. Finished.
- 2026-12-18 15:25 queued again by the owner at the end of run r1218 (after its client block and finish): a second
  pass under the same rulings, ids whose latest result is still NEVER (the 152 deferred old-format server rows and the
  client rows the 2026-12-09 pass did not reach), fresh capture world for the client pass. Run record:
  [scratch_run_2026-12-18.md](testing/scratch_run_2026-12-18.md) section 9.
