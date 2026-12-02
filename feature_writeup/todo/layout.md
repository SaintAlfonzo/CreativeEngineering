# Work layout: TODO rows and the docs around them

Since 2026-12-01 (process slim-down session 2; rulings in [scratchpad.md](scratchpad.md), "Process slim-down (owner,
2026-12-01)").

**Rule:** a single change gets only a row. A plan is created only for work with an order or that spans several
sessions. No doc copies row text: it links the row id.

## Doc types

| Type | What it holds | Where | Lifetime |
|---|---|---|---|
| (a) TODO row | The unit of work: change, status, tests, log, decisions. Links to its writeups go in the `writeup` field, its plan in `plan` | [todo.csv](todo.csv), edited only with `python3 tools/todo.py` | Kept; Complete rows stay as the record |
| (b) Small plan | Execution status only: order, who does each step, what is built, run state, blockers. Lists row ids, never row text | `feature_writeup/plan_<name>.md`, from [templates/small_plan.md](templates/small_plan.md) | Archived when its rows close |
| (c) Disposable doc | Working notes for one or a few rows (a brief, an investigation) | `feature_writeup/briefs/` | Archived once the rows are implemented |
| (d) Design doc | A medium or large feature with many decisions, written to guide exploration before code: goal, constraints, options with trade-offs, decisions to make and who makes them, the decision log, the build steps it hands over | `feature_writeup/design_<name>.md`, from [templates/design_doc.md](templates/design_doc.md) | Archived once built |
| (e) Feature or process writeup | Durable description of how a feature or process works, and its test list | `feature_writeup/<feature>.md`, listed in the [README](../README.md) Index | Kept; updated at plan finish or milestone |

## Rows

- Columns: `id`, `family`, `table` (unused), `status`, `priority`, `tests`, `work`, `change`, `details`, `decisions`,
  `writeup`, `feature`, `plan`, `source`, `queue`, `log`, `updated`, `category`. `category` is the old per-category
  file name (kept in [rows_old/](rows_old/) for one release, with the old TODO layout prose in
  [rows_old/layout.md](rows_old/layout.md)); a family keeps one category.
- Status: **Bug**, **Planned**, **Pinned** (held on purpose; the row says until what), **In Progress**, **Testing**
  (built, a test tier still open), **Complete** (every tier in `tests` passed).
- Tests: tiers `S` scratch, `C` client, `P` play, `T` tuning, each marked `+` passed or `~` partly passed; `none` when
  nothing is tested in game.
- Ids never change: a new row takes its family's slug and next number (`todo.py add`).
- Commands: `todo.py find TEXT [--open]`, `show ID`, `add --family F --change TEXT`, `set ID field=value`,
  `log ID TEXT`, `move ID --family F`, `families`, `lint`.
