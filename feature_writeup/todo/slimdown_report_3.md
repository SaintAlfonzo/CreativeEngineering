# Process slim-down: session 3 report (archive plans, remove the scratch queue)

Date: 2026-12-01. Prompt: [prompt_process_slimdown.md](prompt_process_slimdown.md), "Session 3". Run unattended (owner,
2026-12-01): borderline plans went to `old_plans_need_execute/` by default; they are listed below with the rule applied.
Placement data, the rule per plan and each plan's hash before the move: [slimdown_plans.csv](slimdown_plans.csv).

| Measure | Before | After |
|---|---|---|
| `plan_*.md` in `feature_writeup/` | 84 | 2 (`plan_1.3.0.md`, `plan_1.3.1.md`, kept: see "Not moved") |
| [plans_archive/](../plans_archive/) | - | 12 |
| [old_plans_need_execute/](../old_plans_need_execute/README.md) | - | 71, plus a README listing each |
| Plans whose content changed in the move | - | 0 (sha1 compare, `slimdown_check.py plans`) |
| TODO rows whose `plan` field was rewritten to the new path (`todo.py set`) | - | 405 |
| Outlier rows of archived plans with a log entry (reason) | - | 12 |
| Files whose links or paths to a moved plan were updated (docs, skills, tools; not plans) | - | 154 |
| `.qb` row files / rows | 207 / 3920 | 0 (also `rows/_accepted.csv`, `rows/_lint_baseline.csv`) |
| `scratch_queue.md`, `scratch_queue_archive.md` | 2 | 0; 95 links to them in 70 docs became plain text "(removed 2026-12-01)" |
| Queue tests copied into TODO row logs (`todo.py log`) | - | 434 tests into 96 rows |
| check_all checks | 53 | 52 (`queue_rows` lint gone) |
| Broken relative links inside moved plans (not fixed, by rule) | - | 649: 614 caused by the move, 35 already broken or to the removed queue |

## Rule applied

Rows of a plan: rows whose `plan` field names it now or did before the consolidation commit d42da0849, plus the rows
the consolidation ledger ([plan_consolidation_2026-12-01.csv](../plan_consolidation_2026-12-01.csv)) moved out of it. Closed = Complete,
Deployed or Abandoned.

- **R1 archive:** more than half the rows closed, at least one row passed a tier or closed, and a rerun or retest is
  recorded in the plan or the rows' logs. Its open rows stay in `todo.csv` as outliers with a log entry.
- **R2 archive:** a release plan recorded DEPLOYED (1.0.5 never deployed but was folded whole into the deployed 1.0.6).
- **R3 old plans:** everything else. The "Status 2026-12-01: closed" headers were read as evidence, but most such plans
  have their open rows moved to the combined plans or `plan_1.3.1.md`, so by row data they are not closed.

Archived (12): plan_1.0.3 to plan_1.0.9 (R2); plan_cb_polish (6 of 8), plan_cc_publish_1_3 (8 of 8), plan_passthrough
(1 of 1), plan_rowfix_r1118 (4 of 7), plan_wave1_publish (15 of 22) (R1).

Outliers (stay open in `todo.csv`; each has a log entry): plan_cb_polish: `creativebrewing/publish #18`,
`creativeengineering/carve #1` (Testing; carried by plan_combined_other_jars). plan_rowfix_r1118: `generators-and-tests
#23`, `#24` (Testing), `#26` (Planned) (carried by plan_1.3.1). plan_wave1_publish: `creative-common-publish #22`,
`creative-compat-publish #8`, `#22`, `#23`, `raspberry-pie-publish #21`, `#22`, `#23` (Testing, in-game checks; carried by
plan_1.3.1).

## Borderline plans (24, all to old_plans_need_execute by the safe default)

| Plan | Why borderline |
|---|---|
| plan_wave2_publish | 7 of 10 rows closed, but no rerun or retest recorded |
| plan_wave1_rebuild | 7 of 14 closed: half, not most (published 2026-12-01; the rest are checks) |
| plan_misc_1117 | 1 of 2 closed |
| plan_rules_fixes | 12 of 30 closed (40 percent); SQ-RFX / CQ-RFX never run |
| plan_combined_bugfixes, plan_combined_common, plan_combined_compat, plan_combined_rp | no rows of their own: merged into plan_1.3.1 the same day, header says closed |
| plan_blockrunner_audit, plan_flesh_recipes, plan_jei_tab_tweaks, plan_portal_changes, plan_rustic_fold_in, plan_scratch_bugfix_1103, plan_visceral_heap, plan_worldgen_edit | no linked rows; header says built, waiting on tests; rows that cite them are mostly Testing |
| plan_breeding_audit, plan_prescratch_fixes | no linked rows; header says executed, live check never run |
| plan_exec_1117 | no linked rows; lanes-only plan; cited by 1 Complete and 1 Testing row |
| plan_hearth_crow_salt | no linked rows; crow part superseded by plan_hearth_crow_swap; cited rows open |
| plan_portal_gun, plan_power_grid, plan_scratch_testing_expansion | no linked rows and no status header; cited rows open or nothing built |
| plan_rules_fixes_followup | no linked rows; header PLANNED; cited by 1 Complete row |

## Not moved

- `plan_1.3.0.md`, `plan_1.3.1.md`: live release plans, edited by a concurrent session today (1334a3e77) and holding
  218 open rows merged today. Moving them under that session would break its paths; they are the current plans, not
  old ones. Not on the closed list. `plan_1.3.1.md` has 50 links to moved plans that now break (plans are not edited).
- `plan_consolidation_2026-12-01.csv` (a ledger, not a plan) and `plantable.md` (a writeup).
- No file was skipped for someone else's uncommitted changes (only `tools/.nested_jars/backportedDisplay-*.jar` was dirty).

## Scratch queue removal

- Open queue tests (latest result not PASS, not superseded, not in an archived section) not already named by a TODO
  row's `queue`, `tests`, `log`, `details`, `change` or `work` field: their title and pass text went into a log entry of
  the TODO row named in the section title (or, failing that, the row citing most ids of the same code). Counts: 2323
  last PASS, 234 superseded, 77 archived, 828 covered by a row, 434 copied, 24 with no TODO row to hold them (in git
  history only): CQ-CDTX-01, CQ-CHK-01, CQ-CLOG-02, SQ-CDFO-01, CQ-CDFO-01, CQ-FBS-01 to -03, CQ-FLR-01 to -03,
  CQ-LTC-01, CQ-PNE-01 to -09, CQ-JB-01, CQ-TXR-01, CQ-XAC-01.
- Code: `qrows.py render` and `migrate`, the queue rendering in `qblocks.py` (run history `read_runs` kept for
  `qplan.py`), `unrun_rows.py`, the `queue_rows` check_all lint, cleanup's four `queue_*` metrics and thresholds, the
  PROC-20 render test, run_captures' "covers a queue row" check, and the `.qb` scopes in `iso_dates.py`,
  `us_spelling.py`, `test_prefix_lint.py`. The runner (`qrun.py`, `qplan.py`, `qdrive.py`, `qrowlint.py`) still works on
  a `.qb` a run writes; its skill steps are session 4 work. Forced skill edits only: the render line in `release` and
  `scratch-test`, and the queue links in `scratch-test` and its gotchas.
- Changes elsewhere: `test_prefix_lint.py` counts the two plan folders as quoting docs; cleanup's
  `plans_all_complete_open` skips them; README gained one line pointing at both folders.

## Checks

- `python3 tools/slimdown_check.py plans`: OK (83 moved, 12 archived, 2 kept; 649 broken links inside moved plans).
  `slimdown_check.py rules`: OK.
- `python3 tools/check_all.py --fast`: see the hand-over; `test_perf_gen` failed twice under load (load average 6 to 8,
  a different timing assertion each time) and passed alone (27 of 27); it is the flaky perf timing test named in the
  session 1 and 2 reports. No `check_known.csv` entry added.

## Spot-check sample (seed 20261201)

Archived:

| Plan | Rule | Rows that justified it |
|---|---|---|
| plan_1.0.5 | R2: folded whole into the deployed 1.0.6 | none linked; cited by `farming/wild-crops #3` In Progress, `seasons #2` Testing |
| plan_1.0.6 | R2: DEPLOYED 2026-10-14 | none linked; cited by `structures/rates-and-groups #6` Testing |
| plan_wave1_publish | R1: 15 of 22 closed | `creative-common-publish #21`, `#23`, `creative-compat-publish #14` to `#16` Complete, ...; outliers above |
| plan_rowfix_r1118 | R1: 4 of 7 closed | `generators-and-tests #20`, `#21`, `#22`, `#25` Complete; `#23`, `#24` Testing, `#26` Planned |
| plan_cc_publish_1_3 | R1: 8 of 8 closed | `creative-common-publish #1` to `#8` Complete |

Old plans:

| Plan | Rule | Rows that justified it |
|---|---|---|
| plan_easy_fixes_1122 | R3: 0 of 11 closed | `alcohol/vineryport #24`, `blockrunner #18`, `blocks/framed-and-decor #2`, `dishes/ingredients #28`, ... all Testing |
| plan_combined_bugfixes | R3, borderline: merged into plan_1.3.1 | none linked now; its 72 ledger rows (dest `bugfix`) carry `plan_1.3.1.md` |
| plan_combined_compat | R3, borderline: merged into plan_1.3.1 | none linked now; its 25 ledger rows (dest `compat`) carry `plan_1.3.1.md` |
| plan_hearth_crow_salt | R3, borderline: no linked rows | cited by `blocks/new #19` Testing, `blocks/new #8` Pinned, `largecontent/mod-additions #59` Planned, `#60` Testing |
| plan_creative_tips | R3: 0 of 5 closed | `ui/loadingtips #1`, `#4`, `#5` Testing, `#2` Planned, `#3` In Progress |
