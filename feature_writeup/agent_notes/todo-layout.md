# todo-layout

TODO rows as data: one file, [todo/todo.csv](../todo/todo.csv), since 2026-12-01 (process slim-down session 2).
Doc types (row, small plan, disposable doc, design doc, writeup) and the columns: [todo/layout.md](../todo/layout.md).
Before that: rows in `todo/rows/<category>.csv` (kept in [todo/rows_old/](../todo/rows_old/) for one release, with the
old TODO layout prose) rendered into a generated TODO.md, per-doc Open work blocks and a feature status table, all
removed; history in [todo/TODO_history.md](../todo/TODO_history.md) and git.

- **Edits:** `tools/todo.py` only (`add --family [--category]`, `set`, `log`, `move`, `show`, `find`, `families`,
  `lint`). It writes `updated` and the stable order (category, then status rank, then id). Library `tools/todo_rows.py`;
  check `todo_rows` in `check_all`.
- **Families:** a family exists while it has a row and keeps one `category` (the old file name). A new family needs
  `--category`.
- **Ids (D17):** old ids (`family/sub #n`) never change. A new row takes its family's slug and the next number.
- **Details carry no status words.** "Built", "absent", run results go in `log`; `todo.py lint --changed` FAILs new
  Details text with them.
- **Gotcha:** `todo.py set|log` take the row id as separate words with the `#n` last; the tool splits on the word
  starting with `#`.
- `todo/scratchpad.md` is the owner's inbox; intake turns notes into rows with `todo.py add --source`.
