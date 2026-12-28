# Work layout: TODO rows and the docs around them

Since 2026-12-01 (process slim-down session 2; rulings in [scratchpad.md](scratchpad.md), "Process slim-down (owner,
2026-12-01)").

**Rule:** a single change gets only a row. Work with an order, or that spans several sessions, gets one plan. No doc
copies row text: it links the row id.

**Where things live (owner, 2026-12-04):** todos only in `todo.csv`; the running record of a batch in its one plan doc,
which several agents may add to; its open decisions in one `plan_<name>_decisions.md`. An answered decision becomes a
ruling in the plan and is deleted from the decisions doc, which stays when empty, with a note saying
so (owner, 2026-12-05). No other decision lists, in briefs
or elsewhere.

## Doc types

| Type | What it holds | Where | Lifetime |
|---|---|---|---|
| (a) TODO row | The unit of work: change, status, tests, log, decisions. Links to its writeups go in the `writeup` field, its plan in `plan` | [todo.csv](todo.csv), edited only with `python3 tools/todo.py` | Kept; Complete rows stay as the record |
| (b) Plan | The running record of a batch: scope, rulings, order, what is built, run state, findings. May grow large. Lists row ids, never row text | `feature_writeup/plan_<name>.md`, from [templates/plan.md](templates/plan.md) | Archived when its rows close |
| (b2) Decisions doc | Only the plan's questions still waiting on the owner, with a recommended option each | `feature_writeup/plan_<name>_decisions.md`, from [templates/decisions.md](templates/decisions.md) | Shrinks with each answer; kept when empty, with a note |
| (c) Disposable doc | Working notes for one or a few rows (a brief, an investigation) | `feature_writeup/briefs/` | Archived once the rows are implemented |
| (d) Design doc | A medium or large feature with many decisions, written to guide exploration before code: goal, constraints, options with trade-offs, decisions to make and who makes them, the decision log, the build steps it hands over | `feature_writeup/design_<name>.md`, from [templates/design_doc.md](templates/design_doc.md) | Archived once built |
| (e) Feature or process writeup | Durable description of how a feature or process works, and its test list | `feature_writeup/<feature>.md`, listed in the [README](../README.md) Index | Kept; updated at plan finish or milestone |

## Rows

- Columns: `id`, `family`, `table` (unused), `status`, `priority`, `tests`, `work`, `change`, `details`, `decisions`,
  `writeup`, `feature`, `plan`, `source`, `queue`, `log`, `updated`, `category`, `version`. `category` is the old per-category
  file name (kept in [rows_old/](rows_old/) for one release, with the old TODO layout prose in
  [rows_old/layout.md](rows_old/layout.md)); a family keeps one category.
- `version` (added 2026-12-17, [plan_finish_off.md](../plan_finish_off.md)): the target the owner set. A pack version
  (`1.4.0` finish-off work, `1.4.0+` built rows waiting on tests), or an owner-defined plan key (`cave`,
  `advanced_electricity_mode`) for a future version whose number and order are not set yet. Only the owner assigns
  later versions and keys; empty means not designated. `todo.py add` never sets it. `todo.py find --version 1.4.0`,
  `--version none` for rows without one.
- Status: **Bug**, **Planned**, **Pinned** (held on purpose; the row says until what), **In Progress**, **Testing**
  (built, a test tier still open), **Complete** (every tier in `tests` passed).
- Tests: tiers `S` scratch, `C` client, `P` play, `T` tuning, each marked `+` passed or `~` partly passed; `none` when
  nothing is tested in game.
- Several sessions may edit at once: `todo.py`, `tools/table_io.py`, the runner claim and rerun lists take a lock on the file's folder and
  replace the file in one step (`tools/test_table_lock.sh`). A script that writes such a table goes through `table_io.locked`.
- Ids never change: a new row takes its family's slug and next number (`todo.py add`).
- Commands: `todo.py find TEXT [--open]`, `show ID`, `add --family F --change TEXT`, `set ID field=value`,
  `log ID TEXT`, `move ID --family F`, `families`, `lint`.
