#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Parallel edits of one table keep every edit (process #15): 24 todo.py processes at once on a copy of todo.csv, and
# 40 parallel table_io.append calls on a new file. Headless; about 2 s.
set -euo pipefail
INST="$(cd "$(dirname "$0")/.." && pwd)"
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
cd "$INST"
head -c 0 /dev/null > "$T/err"
python3 - "$T" <<'PY'
import sys
sys.path.insert(0, 'tools')
import todo_rows as tr
rows = tr.load()[:60]
tr.save(rows, sys.argv[1] + '/todo.csv')
PY
before=$(python3 tools/todo.py families --file "$T/todo.csv" | wc -l)
fam=$(python3 -c "
import sys; sys.path.insert(0, 'tools')
import todo_rows as tr
print(next(r['family'] for r in tr.load('$T/todo.csv') if r['family']))")
for i in $(seq 24); do
	python3 tools/todo.py add --file "$T/todo.csv" --family "$fam" --change "lock test $i" >> "$T/out" 2>> "$T/err" &
done
for i in $(seq 40); do
	python3 -c "import sys; sys.path.insert(0, 'tools'); import table_io; table_io.append('$T/a.csv', ['n'], ['$i'])" &
done
wait
python3 - "$T" "$before" <<'PY'
import sys
sys.path.insert(0, 'tools')
import table_io
import todo_rows as tr
t = sys.argv[1]
rows = tr.load(t + '/todo.csv')
new = [r for r in rows if r['change'].startswith('lock test ')]
ok = len(rows) == 84 and len(new) == 24 and len({r['id'] for r in new}) == 24
_, head, a = table_io.read(t + '/a.csv')
ok2 = head == ['n'] and sorted(int(r[0]) for r in a) == list(range(1, 41))
print('table lock: %s, %s' % ('24 parallel rows kept, ids unique' if ok else 'FAIL rows %d new %d' % (len(rows), len(new)),
							  '40 parallel appends kept' if ok2 else 'FAIL appends %d' % len(a)))
sys.exit(0 if ok and ok2 else 1)
PY
[ ! -s "$T/err" ] || { head -5 "$T/err"; exit 1; }
