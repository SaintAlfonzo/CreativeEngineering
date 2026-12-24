#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1224: row ids -> drive plan, over every batch folder (qrerun.py only searches the standard rows folders).

	python3 tools/scratch_query/batches/r1224/mkplan.py OUT.plan.json ID|FILE.qb|LIST.txt ... [--skip ID ...]

A FILE.qb argument takes every runnable server row in it; LIST.txt holds one id a line (# comments). A row in a
batches/r1224 file wins over an older copy of the same id. Steps (phase, file, section) are ordered server, worldgen,
long, cheapest first (4 min a boot plus the median earlier wall time of the rows, 90 s unknown). Client, draft and
unknown ids are printed and left out.
"""
import json
import os
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
INST = HERE.parents[3]
sys.path.insert(0, str(HERE.parent.parent))
import qbacklog  # noqa: E402
import qrows  # noqa: E402

PH = {'server': 0, 'worldgen': 1}


def rows_of(path):
	for sec in qrows.load(path)['sections']:
		for kind, r in sec['items']:
			if kind == 'row':
				yield sec, r, qrows.effective(sec, r)


def main(argv):
	skip = set(argv[argv.index('--skip') + 1:]) if '--skip' in argv else set()
	args = argv[:argv.index('--skip')] if '--skip' in argv else argv
	out, args = Path(args[0]), args[1:]
	want, lib, mine = [], None, {}
	for p in sorted(HERE.glob('*.qb')):
		for sec, r, m in rows_of(p):
			mine[r['id'].split()[0]] = (p, sec, r, m, qrows.runnable(r) and not m.get('draft') and not m.get('superseded'))
	for a in args:
		if a.endswith('.qb'):
			want += [r['id'].split()[0] for _, r, _ in rows_of(a)]
		elif a.endswith('.txt'):
			want += [x.split()[0] for x in open(a) if x.strip() and not x.startswith('#')]
		else:
			want.append(a)
	dur, plan, steps = qbacklog.durations(), [], {}
	for i in dict.fromkeys(want):
		if i in skip:
			continue
		hit = mine.get(i)
		if not hit:
			lib = lib or qbacklog.library()
			hit = lib.get(i) or lib.get('SQ-' + i)
		if not hit or not hit[4]:
			print('left out (%s): %s' % ('draft or superseded' if hit else 'unknown', i))
			continue
		p, sec, r, m, _ = hit
		if m.get('client') == 'true' or (m.get('phase') or '').startswith('client') or (i.startswith('CQ-') and m.get('client') != 'false'):
			print('left out (client): %s' % i)
			continue
		k = (m.get('phase') or 'server', os.path.relpath(p, INST), sec['key'])
		steps.setdefault(k, []).append({'id': r['id'], 'file': k[1], 'section': k[2], 'phase': k[0], 'state': 'open',
										'why': 'r1224', 'tier': m.get('tier') or 'T2', 'client': False})
	cost = {k: 4 + sum(dur.get(x['id'].split()[0], 90) / 60 for x in v) for k, v in steps.items()}
	for k in sorted(steps, key=lambda k: (PH.get(k[0], 2), cost[k])):
		plan += steps[k]
	out.write_text(json.dumps(plan, indent=1))
	print('%d rows, %d steps, about %.1f h -> %s' % (len(plan), len(steps), sum(cost.values()) / 60, out))


if __name__ == '__main__':
	main(sys.argv[1:])
