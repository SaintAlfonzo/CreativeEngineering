#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Order a backlog plan oldest first: never-run ids, then ids by the date of their newest verdict (r1212 wave 2).

    qoldest.py PLAN.json OUT.json [--take N] [--skip IDS.txt] [--fresh YYYY-MM-DD] [--pass-only-fresh]

PLAN.json: a qbacklog.py plan (list of {id, file, section, ...}). Newest verdict per id is read from every
perf/runs/*/*_res/verdicts/ID.json (`ended_at`, else `started`). Ids listed in --skip (one per line) are left out; with
--fresh D, ids whose newest verdict is a PASS on or after D are left out (up to date). The first N entries (--take,
default all) are written to OUT.json in the order never-run, then oldest verdict first; a summary goes to stdout.
"""
import glob
import json
import os
import sys
from pathlib import Path

INST = Path(__file__).resolve().parents[2]


def newest():
	out = {}
	for v in glob.glob(str(INST / 'perf/runs/*/*_res/verdicts/*.json')):
		i = os.path.basename(v)[:-5]
		try:
			d = json.load(open(v))
		except (OSError, ValueError):
			continue
		t = d.get('ended_at') or d.get('started') or ''
		r = d.get('verdict') or d.get('result') or '?'
		if i not in out or t > out[i][0]:
			out[i] = (t, r)
	return out


def main(argv):
	if len(argv) < 2:
		sys.exit(__doc__)
	plan = json.load(open(argv[0]))
	take = int(argv[argv.index('--take') + 1]) if '--take' in argv else len(plan)
	skip = set()
	if '--skip' in argv:
		skip = set(Path(argv[argv.index('--skip') + 1]).read_text().split())
	fresh = argv[argv.index('--fresh') + 1] if '--fresh' in argv else None
	nv = newest()
	rows = []
	for e in plan:
		if e['id'] in skip:
			continue
		t, r = nv.get(e['id'], ('', 'never'))
		if fresh and r == 'PASS' and t[:10] >= fresh:
			continue
		rows.append((t, e, r))
	rows.sort(key=lambda x: x[0])
	sel = rows[:take]
	json.dump([e for _, e, _ in sel], open(argv[1], 'w'), indent=1)
	never = sum(1 for t, _, _ in sel if not t)
	print('%d candidates, %d taken (%d never run); last taken verdict %s' % (
		len(rows), len(sel), never, sel[-1][0][:16] if sel and sel[-1][0] else 'never'))


if __name__ == '__main__':
	main(sys.argv[1:])
