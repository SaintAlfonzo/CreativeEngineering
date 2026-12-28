#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Client verdicts of run r1224 for section 8.2 of its run doc: the newest verdict of each row id under perf/runs/r1224c/.

	client_table.py [--counts]

Prints the counts, the rows that are no LOOK as `| ID | Result | Step | Title |`, then the ids that wait for the owner's
look on one line per batch, with the folder of their shots.
"""
import collections
import glob
import json
import os
import sys
from pathlib import Path

INST = Path(__file__).resolve().parents[4]
RES = INST / 'perf/runs/r1224c'
SKIP = ('CQ-R1210C-RESET',)


def main(argv):
	last = {}
	for f in glob.glob(str(RES / '**/verdicts/*.json'), recursive=True):
		v = json.load(open(f))
		t = os.path.getmtime(Path(f).parents[1] / 'rows' / (v['id'] + '.log')) if (Path(f).parents[1] / 'rows' / (v['id'] + '.log')).exists() else os.path.getmtime(f)
		if v['id'] in SKIP or (v['id'] in last and last[v['id']][0] > t):
			continue
		parts = Path(f).relative_to(RES).parts
		last[v['id']] = (t, v.get('verdict') or v.get('result'), parts[0], parts[-3], str(v.get('title') or '').replace('|', '/')[:110])
	n = collections.Counter(x[1] for x in last.values())
	print(len(last), 'rows:', ', '.join('%s %d' % kv for kv in n.most_common()))
	if '--counts' in argv:
		return
	print('\n| ID | Result | Step | Title |\n|---|---|---|---|')
	for i, (t, r, step, res, title) in sorted(last.items(), key=lambda kv: (kv[1][1] == 'PASS', kv[0])):
		if r != 'LOOK':
			print('| %s | %s | %s | %s |' % (i, r, step, title))
	looks = collections.defaultdict(list)
	for i, (t, r, step, res, title) in sorted(last.items()):
		if r == 'LOOK':
			looks[res].append(i)
	print('\n| Batch | Shots | Rows that wait for a look |\n|---|---|---|')
	for res, ids in sorted(looks.items()):
		d = 'test_captures/judgement/qrun_' + res
		print('| %s | %s | %s |' % (res[:-4], '[folder](../../%s/)' % d if (INST / d).is_dir() else 'no folder', ', '.join(ids)))


if __name__ == '__main__':
	main(sys.argv[1:])
