#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""TODO write-back for run r1218 drives (skill scratch-test B5): one `todo.py log` per TODO row tested in the named
drives, and `tests=` with the S tier set to `S+` when every server id of the row (row_map.csv `run_server`) has its
newest r1218 verdict PASS.

    writeback.py DRIVE [DRIVE ...] [--all-drives D1,D2,...] [--runner LABEL] [--apply]

DRIVE: perf/runs/<DRIVE>/s*_res verdicts whose rows get a log line (the drives this runner ran). --all-drives: every
r1218 drive, oldest first, read for the newest verdict of each id (default: r1218reh,r1218s1,r1218r1 + DRIVE...).
Dry run without --apply (prints the todo.py commands).

    writeback.py --client RESDIR [RESDIR ...] [--runner LABEL] [--apply]

--client (runner D, client block): RESDIR are client result folders (`perf/runs/r1218c/client/*_res`, reruns after
them, oldest first; the newest verdict per id wins); the ids come from row_map.csv `run_client` and the tier closed is C.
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


CLIENT_NOTES = {  # runner D, r1218c: verdicts that need their reason in the TODO log
	'CQ-FBB-35b': 'void (wrong launch: needs the bare Frostbitten-only launches, pinned by creative-split #15; deferred)',
	'FBB-35': 'void (wrong launch: needs the bare Frostbitten-only launches, pinned by creative-split #15; deferred)',
	'FBB-36': 'void (wrong launch: needs the bare Frostbitten-only launches, pinned by creative-split #15; deferred)',
	'CQ-SRM-04': 'FAIL (pair: the survival client walking +x stops at x 71065.7 against the 5-layer snow strip and never '
				 'reaches the snowy poppy, as in r1211w3b; no rubber-banding line; SRM-07, SRM-24 say walk-through)',
	'CQ-CMP-56a': 'setup PASS',
}


def client_verdicts(res):
	out = {}
	for f in sorted(glob.glob(str(INST / res / 'verdicts/*.json'))):
		d = json.load(open(f))
		out[d['id']] = (d.get('verdict') or d.get('result'), d.get('ended_at', ''), 'r1218c rerun' if 'rerun' in str(res) else ('r1218p' if '/pair' in str(res) or 'rejoin' in str(res) else 'r1218c'))
	return out


def main(argv):
	client = '--client' in argv
	argv = [a for a in argv if a != '--client']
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
	get = client_verdicts if client else verdicts
	col, tier, what = ('run_client', 'C', 'client') if client else ('run_server', 'S', 'server')
	alld = mine if client else (alld or ['r1218reh', 'r1218s1', 'r1218r1'] + mine)
	newest = {}
	for d in alld:
		for k, v in get(d).items():
			newest[k] = v
	tested = {}
	for d in mine:
		for k, v in get(d).items():
			tested.setdefault(k, []).append((v[2] if client else d, v[0]))
	cmds = []
	for r in csv.DictReader(open(ROWMAP)):
		ids = r[col].split()
		hit = [i for i in ids if i in tested]
		if not hit:
			continue
		parts = []
		for i in hit:
			if client:
				v = tested[i][-1][1]
				word = CLIENT_NOTES.get(i) or {'LOOK': 'owner look (text checks pass)'}.get(v, v)
				fixed = ' after a batch fix' if any(x[1] == 'BATCH-FAULT' for x in tested[i][:-1]) else ''
				parts.append('%s %s%s' % (i, word, fixed))
				continue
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
			new = re.sub(r'(?<![\w-])%s~?(?![\w+~-])' % tier, tier + '+', t, count=1)
			if new != t:
				text += '; every %s id PASS, %s tier closed' % (what, tier)
				setcmd = ['python3', 'tools/todo.py', 'set'] + r['todo_row'].split() + ['tests=' + new]
			else:
				text += '; every %s id of the row PASS (tests field has no %s tier to close)' % (what, tier)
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
