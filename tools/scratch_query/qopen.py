#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Open tests of TODO rows by target version (plan_1.4_open_testing.md step 1).

    qopen.py OUT.csv [--versions 1.4.0,1.4.0+] [--status Testing] [--looks OUT.md]

A TODO row is taken when its version and status match and its `tests` field holds an open S or C tier (S, S~, C, C~;
a field of bare test ids counts by their mode). Test ids come from qbacklog.ids_for (the row's own text and the writeup
lines that name it) plus the batch rows whose title or notes name the TODO row (`family #N`). Per id: mode (server,
client), kind (`shot` when its only client judgement is a picture), newest verdict and day, any earlier PASS.
Columns: id, version, open_S, open_C, server_ids, client_ids (each `ID=STATE`), missing (no runnable id for an open
tier). STATE: pass (any recorded PASS, owner 2026-11-28), look (newest is an owner look or an open LOOK), never, or the
newest result in lower case; a trailing * marks a row with stale sources or a dead id (qrowlint is not run here).
--looks writes the client checks that wait for the owner's eyes, oldest shot first, with links to the pictures: every
client id in state look whose TODO rows carry no later owner verdict (`Owner look ... ID ... pass` or `fail`) in `log`.
"""

import collections
import csv
import glob
import json
import os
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


def owner_judged(i, day, rows):
	"""True when a log entry of one of the rows records the owner's verdict on id i, or closes its screenshot look, on or after that day."""
	bare = re.sub(r'^[CS]Q-', '', i)
	for t in rows:
		for e in re.split(r'; (?=\d{4}-\d\d-\d\d )', t['log']):
			if re.search(r'owner look', e, re.I) and re.search(rf'(?<![\w])(?:[CS]Q-)?{re.escape(bare)}(?!\d)', e) \
					and re.search(r'\b(pass|fail)|screenshot look closed', e, re.I) and e[:10] >= day:
				return True
	return False


def looks(out, lib, ver, rows):
	by = collections.defaultdict(list)
	for x in rows:
		# a row whose tests field never named a client tier still has the look open; a ticked tier or id is judged
		tests = x['todo']['tests']
		for i in x['cli'] if x['c'] or not re.search(r'\bC[~+]', tests) else []:
			if f'{i}+' not in tests and state(ver.get(i, [])) == 'look':
				by[i].append(x['todo'])
	items, judged = [], 0
	for i, ts in by.items():
		end, _, run = ver[i][-1]
		if owner_judged(i, end[:10], ts):
			judged += 1
			continue
		d = json.load(open(INST / 'perf/runs' / run / 'verdicts' / f'{i}.json', encoding='utf-8'))
		shots = [q for q in d.get('shots') or [] if (INST / q).is_file()]
		text = ' / '.join(l['text'] for l in d.get('looks') or [] if not l.get('verdict'))
		items.append((end, i, d.get('title') or '', text, shots, ts))
	items.sort()
	base = Path(out).resolve().parent
	with open(out, 'w', encoding='utf-8') as f:
		f.write('<!-- SPDX-License-Identifier: GPL-3.0-only -->\n# Client looks that wait for the owner (1.4.0 and 1.4.0+)\n\n')
		f.write(f'Written by `tools/scratch_query/qopen.py ... --looks`; do not edit. {len(items)} checks, oldest picture first. The text checks of each\n'
			'passed; only the look is open. A verdict goes on the TODO row (`tools/todo.py log`). Pictures are on this machine only.\n')
		for head, pick in (('With pictures', lambda x: x[4]), ('No picture kept: look in game or capture again', lambda x: not x[4])):
			f.write(f'\n## {head}\n\n')
			for end, i, title, text, shots, ts in filter(pick, items):
				t = re.sub(r'\s+', ' ', text).replace('|', '/')
				f.write(f"- **{i}** ({end[:10]}) {title.replace('|', '/')} -> {t[:260]}{'...' if len(t) > 260 else ''} | " + ', '.join(f"`{t['id']}`" for t in ts)
					+ (' | ' + ' '.join(f"[{Path(q).stem.split('_', 1)[-1]}]({os.path.relpath(INST / q, base)})" for q in shots[:8]) if shots else '') + '\n')
	print(len(items), 'looks open,', sum(1 for x in items if x[4]), 'with pictures,', judged, 'already judged by the owner')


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
	if '--looks' in argv:
		looks(argv[argv.index('--looks') + 1], lib, ver, rows)
	print(len(rows), 'rows')
	for k, n in sorted(c.items()):
		print(f'{n:5d} {k}')


if __name__ == '__main__':
	if len(sys.argv) < 2 or sys.argv[1] in ('-h', '--help'):
		print(__doc__)
		sys.exit(0)
	main(sys.argv)
