#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1224: client tier marks and TODO logs from the classification of the open C rows.

	client_writeback.py [--apply] [--open]

Reads perf/runs/r1224/client_class_{food,ui,world}.csv (row, class, test_ids, reason) and every verdict file under
perf/runs/. The newest verdict of a test id counts. A row of class server, covered, auto or shot whose tests all have a
newest PASS gets C+; one with a look left keeps its C and its log names the looks; one with a fault or no verdict keeps
its C (--open lists it). A row is logged only when one of its tests ran in this run or its C closes. Without --apply it
prints what it would do. A row whose tiers then all carry + is listed (its status is set by hand).
"""
import collections
import csv
import glob
import json
import os
import re
import subprocess
import sys
from pathlib import Path

INST = Path(__file__).resolve().parents[4]
DOC = 'scratch_run_2026-12-23b.md'
C_OPEN = r'(?<!\S)C~?(?!\S)'


def verdicts():
	"""id -> (verdict, run, mtime) of its newest verdict file."""
	out = {}
	for f in glob.glob(str(INST / 'perf/runs/**/verdicts/*.json'), recursive=True):
		try:
			v = json.load(open(f))
		except ValueError:
			continue
		t = os.path.getmtime(f)
		run = Path(f).relative_to(INST / 'perf/runs').parts[0]
		if v.get('id') and (v['id'] not in out or t > out[v['id']][2]):
			out[v['id']] = (v.get('verdict') or v.get('result'), run, t)
	return out


def main(argv):
	apply_, show_open = '--apply' in argv, '--open' in argv
	last = verdicts()
	rows = {r['id']: r for r in csv.DictReader(open(INST / 'feature_writeup/todo/todo.csv'))}
	n = collections.Counter()
	for part in ('food', 'ui', 'world'):
		for m in csv.DictReader(open(INST / ('perf/runs/r1224/client_class_%s.csv' % part))):
			rid, cur = m['row'], rows[m['row']]['tests']
			if m['class'] in ('not_built', 'play_only'):
				n[m['class']] += 1
				continue
			if not re.search(C_OPEN, cur):
				n['no open C'] += 1
				continue
			got = [(t,) + last.get(t, ('no verdict', '', 0)) for t in m['test_ids'].split()]
			kinds = {g[1] for g in got}
			state = 'closed' if got and kinds == {'PASS'} else 'look' if got and kinds <= {'PASS', 'LOOK'} else 'open'
			n[state] += 1
			if state == 'open':
				if show_open:
					print('OPEN %s | %s' % (rid, '; '.join('%s %s %s' % g[:3] for g in got)))
				continue
			if state == 'look' and not any(g[2].startswith('r1224') for g in got):
				continue
			text = 'r1224 client (%s): %s%s' % (DOC, '; '.join('%s %s (%s)' % g[:3] for g in got),
				', shots wait for the owner' if state == 'look' else '')
			new = re.sub(C_OPEN, 'C+', cur) if state == 'closed' else cur
			print('%s | %s%s' % (rid, text, '' if new == cur else ' | tests %s -> %s' % (cur, new)))
			if apply_:
				fam, num = rid.rsplit(' ', 1)
				subprocess.run([sys.executable, 'tools/todo.py', 'log', fam, num, text], cwd=INST, check=True, stdout=subprocess.DEVNULL)
				if new != cur:
					subprocess.run([sys.executable, 'tools/todo.py', 'set', fam, num, 'tests=' + new], cwd=INST, check=True, stdout=subprocess.DEVNULL)
			if all(x.endswith('+') for x in re.split(r'[ ,]+', new) if x) and rows[rid]['status'] in ('Testing', 'Bug'):
				print('   ALL PASSED: %s (%s)' % (rid, rows[rid]['status']))
	print(dict(n))


if __name__ == '__main__':
	main(sys.argv[1:])
