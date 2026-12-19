#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""TODO write-back for run r1218 drives (skill scratch-test B5): one `todo.py log` per TODO row tested in the named
drives, and `tests=` with the S tier set to `S+` when every server id of the row (row_map.csv `run_server`) has its
newest r1218 verdict PASS.

    writeback.py DRIVE [DRIVE ...] [--all-drives D1,D2,...] [--runner LABEL] [--apply]

DRIVE: perf/runs/<DRIVE>/s*_res verdicts whose rows get a log line (the drives this runner ran). --all-drives: every
r1218 drive, oldest first, read for the newest verdict of each id (default: r1218reh,r1218s1,r1218r1 + DRIVE...).
Dry run without --apply (prints the todo.py commands).
"""
import csv
import glob
import json
import re
import subprocess
import sys
from pathlib import Path

INST = Path(__file__).resolve().parents[4]
ROWMAP = INST / 'tools/scratch_query/batches/r1218/row_map.csv'
DOC = '[run doc](../testing/scratch_run_2026-12-18.md)'


def verdicts(drive):
	out = {}
	for f in sorted(glob.glob(str(INST / 'perf/runs' / drive / 's*_res/verdicts/*.json'))):
		d = json.load(open(f))
		out[d['id']] = (d.get('verdict') or d.get('result'), d.get('ended_at', ''), drive)
	return out


def main(argv):
	apply = '--apply' in argv
	argv = [a for a in argv if a != '--apply']
	alld = None
	if '--all-drives' in argv:
		i = argv.index('--all-drives')
		alld = argv[i + 1].split(',')
		del argv[i:i + 2]
	runner = 'runner B'
	if '--runner' in argv:
		i = argv.index('--runner')
		runner = argv[i + 1]
		del argv[i:i + 2]
	mine = argv
	alld = alld or ['r1218reh', 'r1218s1', 'r1218r1'] + mine
	newest = {}
	for d in alld:
		for k, v in verdicts(d).items():
			newest[k] = v
	tested = {}
	for d in mine:
		for k, v in verdicts(d).items():
			tested.setdefault(k, []).append((d, v[0]))
	cmds = []
	for r in csv.DictReader(open(ROWMAP)):
		ids = r['run_server'].split()
		hit = [i for i in ids if i in tested]
		if not hit:
			continue
		parts = []
		for i in hit:
			runs = ', '.join('%s %s' % (d, v) for d, v in tested[i])
			parts.append('%s %s' % (i, runs))
		allpass = all(newest.get(i, ('', '', ''))[0] == 'PASS' for i in ids)
		text = 'r1218 (%s): ' % runner + '; '.join(parts)
		setcmd = None
		if allpass:
			cur = subprocess.run(['python3', 'tools/todo.py', 'show', r['todo_row']], cwd=INST,
				capture_output=True, text=True).stdout
			m = re.search(r'^tests\s+(.*)$', cur, re.M)
			t = m.group(1).strip() if m else ''
			new = re.sub(r'(?<![\w-])S~?(?![\w+~-])', 'S+', t, count=1)
			if new != t:
				text += '; every server id PASS, S tier closed'
				setcmd = ['python3', 'tools/todo.py', 'set'] + r['todo_row'].split() + ['tests=' + new]
			else:
				text += '; every server id of the row PASS (tests field has no S tier to close)'
		text += ' ' + DOC
		cmds.append(['python3', 'tools/todo.py', 'log'] + r['todo_row'].split() + [text])
		if setcmd:
			cmds.append(setcmd)
	for c in cmds:
		print(' '.join(c[2:-1]), repr(c[-1]))
		if apply:
			res = subprocess.run(c, cwd=INST, capture_output=True, text=True)
			if res.returncode:
				print('  FAILED:', res.stderr.strip()[:300])


if __name__ == '__main__':
	main(sys.argv[1:])
