#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Open tests of TODO rows by target version (plan_1.4_open_testing.md step 1).

    qopen.py OUT.csv [--versions 1.4.0,1.4.0+] [--status Testing]

A TODO row is taken when its version and status match and its `tests` field holds an open S or C tier (S, S~, C, C~;
a field of bare test ids counts by their mode). Test ids come from qbacklog.ids_for (the row's own text and the writeup
lines that name it) plus the batch rows whose title or notes name the TODO row (`family #N`). Per id: mode (server,
client), kind (`shot` when its only client judgement is a picture), newest verdict and day, any earlier PASS.
Columns: id, version, open_S, open_C, server_ids, client_ids (each `ID=STATE`), missing (no runnable id for an open
tier). STATE: pass (any recorded PASS, owner 2026-11-28), look (newest is an owner look or an open LOOK), never, or the
newest result in lower case; a trailing * marks a row with stale sources or a dead id (qrowlint is not run here).
"""

import collections
import csv
import glob
import json
import re
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
INST = HERE.parent.parent
sys.path.insert(0, str(HERE))
import qbacklog  # noqa: E402

TODO = INST / 'feature_writeup/todo/todo.csv'


def verdicts():
	"""id -> [(ended, verdict, run dir)], oldest first."""
	out = collections.defaultdict(list)
	for p in glob.glob(str(INST / 'perf/runs/**/verdicts/*.json'), recursive=True):
		try:
			d = json.load(open(p, encoding='utf-8'))
		except (OSError, ValueError):
			continue
		v = d.get('verdict') or d.get('result') or '?'
		out[d['id'].split()[0]].append((d.get('ended_at') or d.get('started') or '', v, str(Path(p).parent.parent.relative_to(INST / 'perf/runs'))))
	for v in out.values():
		v.sort()
	return out


def is_client(p, sec, r, m):
	return r['id'].startswith('CQ-') or str(m.get('client', '')).lower() == 'true' or 'client' in str(m.get('phase', '')) \
		or str(m.get('group', '')).startswith('client') or str(m.get('family', '')).startswith('client')


def row_text(r):
	return json.dumps(r, default=str)


def tiers(field):
	toks = re.split(r'[\s,()]+', field)
	return (any(t in ('S', 'S~') for t in toks), any(t in ('C', 'C~') for t in toks))


def state(vs):
	if not vs:
		return 'never'
	if any(v == 'PASS' for _, v, _ in vs):
		return 'pass'
	return vs[-1][1].lower()


def select(versions, statuses):
	lib = qbacklog.library()
	ver = verdicts()
	named = collections.defaultdict(set)
	for key, (p, sec, r, m, good) in lib.items():
		for t in re.findall(r'([a-z0-9&-]+(?:/[a-z0-9&-]+)? #\d+)', row_text(r)):
			named[t].add(key)
	cache, out = {}, []
	for t in csv.DictReader(open(TODO, encoding='utf-8')):
		if t['version'] not in versions or t['status'] not in statuses:
			continue
		s, c = tiers(t['tests'])
		own = set(qbacklog.ID_RX.findall(t['tests']))
		ids = {i for i in qbacklog.ids_for(t, cache)} | named[t['id']] | named[qbacklog.short(t['id'])]
		full = {}
		for i in ids:
			for k in (i, 'SQ-' + i, 'CQ-' + i):
				if k in lib:
					full[k] = lib[k]
		if own and not s and not c:
			s = any(not is_client(*lib[k][:4]) for k in own if k in lib)
			c = any(is_client(*lib[k][:4]) for k in own if k in lib) or not s
		if not s and not c:
			continue
		srv = sorted(k for k, v in full.items() if not is_client(*v[:4]))
		cli = sorted(k for k, v in full.items() if is_client(*v[:4]))
		out.append({'todo': t, 's': s, 'c': c, 'srv': srv, 'cli': cli})
	return lib, ver, out


def main(argv):
	versions = argv[argv.index('--versions') + 1].split(',') if '--versions' in argv else ['1.4.0', '1.4.0+']
	statuses = argv[argv.index('--status') + 1].split(',') if '--status' in argv else ['Testing']
	lib, ver, rows = select(versions, statuses)

	def fmt(ids):
		return ' '.join(f"{i}={state(ver.get(i, []))}{'' if lib[i][4] else '!'}" for i in ids)
	with open(argv[1], 'w', encoding='utf-8', newline='') as f:
		w = csv.writer(f, lineterminator='\n')
		w.writerow(['id', 'version', 'open_S', 'open_C', 'server_ids', 'client_ids', 'missing'])
		for x in sorted(rows, key=lambda x: (x['todo']['version'], x['todo']['id'])):
			miss = ' '.join(t for t, o, ids in (('S', x['s'], x['srv']), ('C', x['c'], x['cli'])) if o and not any(lib[i][4] for i in ids))
			w.writerow([x['todo']['id'], x['todo']['version'], 'yes' if x['s'] else '', 'yes' if x['c'] else '', fmt(x['srv']), fmt(x['cli']), miss])
	c = collections.Counter()
	for x in rows:
		for t, o, ids in (('S', x['s'], x['srv']), ('C', x['c'], x['cli'])):
			if o:
				c[t] += 1
				st = {state(ver.get(i, [])) for i in ids}
				c[f"{t} {'no id' if not ids else 'all pass' if st == {'pass'} else 'some pass' if 'pass' in st else '/'.join(sorted(st))}"] += 1
	print(len(rows), 'rows')
	for k, n in sorted(c.items()):
		print(f'{n:5d} {k}')


if __name__ == '__main__':
	if len(sys.argv) < 2 or sys.argv[1] in ('-h', '--help'):
		print(__doc__)
		sys.exit(0)
	main(sys.argv)
