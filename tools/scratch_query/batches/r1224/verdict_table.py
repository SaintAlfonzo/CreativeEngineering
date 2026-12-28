#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Final verdict table of run r1224: the last verdict of each row id over the drives named, in the order given.
	python3 tools/scratch_query/batches/r1224/verdict_table.py DRIVE [DRIVE ...]
Prints the counts and `| ID | Result | Drive | Title |` rows, the rows that did not pass first."""
import collections
import glob
import json
import sys
from pathlib import Path

INST = Path(__file__).resolve().parents[4]


def main(drives):
	last = {}
	for d in drives:
		for f in sorted(glob.glob(str(INST / 'perf/runs' / d / '*_res/verdicts/*.json'))):
			v = json.load(open(f))
			last[v['id']] = (v.get('verdict') or v.get('result'), d, str(v.get('title') or '').replace('|', '/')[:110])
	print(dict(collections.Counter(r for r, _, _ in last.values())), 'rows', len(last))
	print('\n| ID | Result | Drive | Title |\n|---|---|---|---|')
	for i, (r, d, t) in sorted(last.items(), key=lambda x: (x[1][0] == 'PASS', x[0])):
		print('| %s | %s | %s | %s |' % (i, r, d, t))


if __name__ == '__main__':
	main(sys.argv[1:])
