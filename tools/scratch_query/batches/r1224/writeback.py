#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1224: one TODO log per tested row, from the verdict files, and the tier marks of rows whose S tests all passed.

	writeback.py MAP.csv DRIVE [DRIVE ...] [--apply]

MAP.csv: test,todo,close (header row): one line per test id and TODO row; close=1 when that test is the row's whole
open S tier. A later drive's verdict of the same id wins. S or S~ becomes S+ when every close=1 test of the row passed; a
test id named in `tests` gets its own +. Without --apply it prints what it would do. A row whose tests all carry + is
listed at the end (its status is set by hand).
"""
import collections
import csv
import glob
import json
import re
import subprocess
import sys
from pathlib import Path

INST = Path(__file__).resolve().parents[4]
DOC = 'scratch_run_2026-12-23b.md'


def main(argv):
	apply_ = '--apply' in argv
	args = [a for a in argv if not a.startswith('--')]
	verdict = {}
	for drive in args[1:]:
		for f in glob.glob(str(INST / 'perf/runs' / drive / '*_res/verdicts/*.json')):
			v = json.load(open(f))
			verdict[v['id']] = (v.get('verdict') or v.get('result'), drive)
	rows = {r['id']: r for r in csv.DictReader(open(INST / 'feature_writeup/todo/todo.csv'))}
	by = collections.OrderedDict()
	for m in csv.DictReader(open(args[0])):
		if m['todo'] not in rows:
			sys.exit('no TODO row ' + m['todo'])
		by.setdefault(m['todo'], []).append((m['test'], m['close'] == '1'))
	for rid, tests in by.items():
		fam, num = rid.rsplit(' ', 1)
		done = [(t, c) + verdict[t] for t, c in tests if t in verdict]
		missing = [t for t, c in tests if t not in verdict]
		if not done:
			print('-- %s: no verdict for %s' % (rid, ' '.join(missing)))
			continue
		text = 'r1224 (%s): %s' % (DOC, '; '.join('%s %s (%s)' % (t, r, d) for t, c, r, d in done))
		cur = new = rows[rid]['tests']
		for t, c, r, d in done:
			if r == 'PASS':
				new = re.sub(r'(?<![\w-])%s(?![\w+-])' % re.escape(t), t + '+', new)
		closing = [r for t, c, r, d in done if c]
		if closing and all(r == 'PASS' for r in closing) and not [t for t, c in tests if c and t in missing]:
			new = re.sub(r'(?<!\S)S~?(?!\S)', 'S+', new)
		print('%s | %s%s' % (rid, text, '' if new == cur else ' | tests %s -> %s' % (cur, new)))
		if apply_:
			subprocess.run([sys.executable, 'tools/todo.py', 'log', fam, num, text], cwd=INST, check=True, stdout=subprocess.DEVNULL)
			if new != cur:
				subprocess.run([sys.executable, 'tools/todo.py', 'set', fam, num, 'tests=' + new], cwd=INST, check=True, stdout=subprocess.DEVNULL)
		if new and all(x.endswith('+') for x in re.split(r'[ ,]+', new) if x) and rows[rid]['status'] in ('Testing', 'Bug'):
			print('   ALL PASSED: %s (%s)' % (rid, rows[rid]['status']))


if __name__ == '__main__':
	main(sys.argv[1:])
