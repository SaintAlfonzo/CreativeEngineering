# <Name> plan (YYYY-MM-DD)

**Type:** small plan ([layout.md](../layout.md) type b). Execution status only: no row text, no design. Each step names
its TODO row ids; what a row changes and why is in the row and its writeup.

Rows: `python3 tools/todo.py find --plan plan_<name>.md`. Design doc (if any): `design_<name>.md` (link it).

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `family #n`, `family #m` | agent / owner | YYYY-MM-DD or no | not run / scratch PASS (run id) / FAIL (run id) | none |
| 2 | `family #k` | | | | step 1 |

## Run log

- YYYY-MM-DD HH:MM: what ran, where (run doc link), outcome in one line.
