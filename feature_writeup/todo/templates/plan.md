# <Name> plan (YYYY-MM-DD)

**Type:** plan ([layout.md](../layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_<name>.md --open`. Open decisions: `plan_<name>_decisions.md` (link it
while it exists).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `family #n`, `family #m` | agent / owner | YYYY-MM-DD or no | not run / scratch PASS (run id) / FAIL (run id) | none / decision id |

## Running changes

- YYYY-MM-DD HH:MM: what was built, run or found, with row ids and the run doc link, in one line.
