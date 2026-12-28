#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Backlog run planner: open TODO rows of some plans -> test ids -> drive steps, cheapest rows cleared first.

    qbacklog.py RUN PLAN [PLAN ...] [--no-plan] [--status Testing,In Progress,Bug] [--boot-secs 240] [--row-secs 90]

PLAN is a todo.csv `plan` value (plan_food_farming.md); `--no-plan` adds the rows whose `plan` is empty. A TODO row is taken when its status is in --status and its
`tests` field has an open S or C tier (S, S~, C, C~). Its test ids are read from the row's own fields (tests, log,
details, change) and from the lines of its linked writeups that name the row (`family #N`). Each id is looked up in the
row library (qrows.all_files, QROWS_DIR) plus every batch under tools/scratch_query/batches/; superseded and draft rows
are left out, and an id the row library marks @superseded stays out even when an older run-only copy (a qbundle.py
bundle, an old batch) of it has no mark.

Cost: a row id costs the median wall time of its earlier verdicts (perf/runs/*/*_res/verdicts/ID.json), else
--row-secs; a drive step (rows file, section, world group) adds --boot-secs once. Steps are picked greedily by
(TODO rows whose server ids are then all planned, plus a quarter per row partly covered) per minute, so the rows that
clear for the least time go first. Client ids (CQ-, @client true, a client @phase) are listed apart, in the same greedy order by TODO row.

Writes perf/runs/RUN/backlog/: rows.csv (TODO row, status, tests, server ids, client ids, ids not found, cost),
plan.json (for `qrun.py drive start RUN --plan-json`), client_ids.txt, unmapped.txt (open rows with no runnable id).
"""

import csv
import glob
import json
import os
import re
import statistics
import sys
import time
from pathlib import Path

HERE = Path(__file__).resolve().parent
INST = HERE.parent.parent
sys.path.insert(0, str(HERE))
import qrows  # noqa: E402

ID_RX = re.compile(r'\b(?:SQ|CQ)-[A-Z0-9]+-\d+[a-z]?\b|\b[A-Z][A-Z0-9]{1,6}-\d{2,4}[a-z]?\b')
LINK_RX = re.compile(r'\]\(([^)#]+\.md)')
OPEN = {'S', 'S~', 'C', 'C~'}


def opt(argv, name, default):
	return argv[argv.index(name) + 1] if name in argv else default


def library():
	"""id -> (file, section, row, meta) over the row library and every run batch; a runnable row wins over a draft."""
	idx = {}
	lib_files = list(qrows.all_files())
	files = lib_files + sorted(Path(p) for p in glob.glob(str(HERE / 'batches/**/*.qb'), recursive=True))
	lib_set = set(lib_files)
	seen = set()
	for p in files:
		if p in seen:
			continue
		seen.add(p)
		try:
			f = qrows.load(p)
		except (Exception, SystemExit):  # noqa: BLE001  (an old batch the current parser refuses)
			continue
		for sec in f['sections']:
			for kind, r in sec['items']:
				if kind != 'row':
					continue
				m = qrows.effective(sec, r)
				good = qrows.runnable(r) and not m.get('superseded') and not m.get('draft')
				key = r['id'].split()[0]
				old = idx.get(key)
				# the row library first, then newer batch files: a later runnable copy replaces an older one only
				# when the older is not runnable. A row library row marked @superseded is final: a run-only copy
				# made before the mark (qbundle.py bundles) must not bring it back (r1212: SQ-CS2-02, SQ-SPF-100).
				# Not final when the mark names the row's own id: that row moved ("runnable row SQ-SRM-06 in ...")
				sup = old[3].get('superseded') if old else None
				final = bool(old and old[0] in lib_set and sup and not re.search(rf"(?<![\w-]){re.escape(key)}(?![\w-])", str(sup)))
				if old is None or (not old[4] and good and not final):
					idx[key] = (p, sec, r, m, good)
	return idx


def durations():
	out = {}
	for v in glob.glob(str(INST / 'perf/runs/*/*_res/verdicts/*.json')):
		try:
			d = json.load(open(v))
			a = time.mktime(time.strptime(d['started'], '%Y-%m-%d %H:%M:%S'))
			b = time.mktime(time.strptime(d['ended_at'], '%Y-%m-%d %H:%M:%S'))
		except Exception:  # noqa: BLE001
			continue
		if 0 < b - a < 4 * 3600:
			out.setdefault(d['id'].split()[0], []).append(b - a)
	return {k: statistics.median(v) for k, v in out.items()}


def short(row_id):
	return row_id.split('/')[-1]


def ids_for(r, cache):
	text = ' '.join(r[k] for k in ('tests', 'log', 'details', 'change'))
	found = set(ID_RX.findall(text))
	tag = short(r['id'])
	for link in LINK_RX.findall(r['writeup']):
		p = os.path.normpath(INST / 'feature_writeup/todo' / link)
		if p not in cache:
			try:
				cache[p] = open(p, encoding='utf-8').read().splitlines()
			except OSError:
				cache[p] = []
		for line in cache[p]:
			if re.search(re.escape(tag) + r'\b', line):
				found |= set(ID_RX.findall(line))
	return found


def main(argv):
	if len(argv) < 2:
		sys.exit(__doc__)
	run, plans = argv[0], [a for a in argv[1:] if a.endswith('.md')] + ([''] if '--no-plan' in argv else [])
	status = set(opt(argv, '--status', 'Testing,In Progress,Bug').split(','))
	boot, rowdef = float(opt(argv, '--boot-secs', '240')), float(opt(argv, '--row-secs', '90'))
	out = INST / 'perf/runs' / run / 'backlog'
	out.mkdir(parents=True, exist_ok=True)
	todo = list(csv.DictReader(open(INST / 'feature_writeup/todo/todo.csv', encoding='utf-8')))
	lib, dur, cache = library(), durations(), {}
	titled = {}   # TODO short id ('food-tuning #63') -> runnable row ids whose title names it
	for key, (p, sec, r, m, good) in lib.items():
		if good:
			for tag in re.findall(r'([a-z][a-z0-9-]+ #\d+)', r.get('title', '') or ''):
				titled.setdefault(tag, set()).add(key)
	rows = []
	for r in todo:
		if r['plan'] not in plans or r['status'] not in status or not (set(r['tests'].split()) & OPEN):
			continue
		tiers = set(r['tests'].split())
		srv, cli, miss = set(), set(), set()
		want = ids_for(r, cache) | titled.get(short(r['id']), set())
		seen = set()
		while want:
			i = want.pop()
			if i in seen:
				continue
			seen.add(i)
			hit = lib.get(i) or lib.get('SQ-' + i) or lib.get('CQ-' + i)
			if not hit:
				if i.startswith(('SQ-', 'CQ-')):
					miss.add(i)
				continue
			i = hit[2]['id'].split()[0]
			sup = hit[3].get('superseded')
			if sup:
				# "@superseded shot in CQ-RPI-52": follow the row that took it over
				want |= set(x for x in ID_RX.findall(str(sup)) if x != i)
			if not hit[4]:
				if not sup:
					miss.add(i)
			elif hit[3].get('client') == 'true' or i.startswith('CQ-') or (hit[3].get('phase') or '').startswith('client'):
				if tiers & {'C', 'C~'}:
					cli.add(i)
			elif tiers & {'S', 'S~'}:
				srv.add(i)
		rows.append({'row': r['id'], 'status': r['status'], 'tests': r['tests'], 'srv': srv, 'cli': cli, 'miss': miss})
	cost = {i: dur.get(i, rowdef) for x in rows for i in x['srv'] | x['cli']}

	def step_of(i):
		p, sec, r, m, _ = lib[i]
		g = (m.get('group') or 'A').strip()[:1].upper()
		return (m.get('phase') or 'server', os.path.relpath(p, INST), sec['key'], g)
	steps = {}
	for x in rows:
		for i in x['srv']:
			steps.setdefault(step_of(i), set()).add(i)
	planned, order = set(), []
	while steps:
		def gain(k):
			ids = planned | steps[k]
			full = sum(1 for x in rows if x['srv'] and x['srv'] <= ids and not x['srv'] <= planned)
			part = sum(1 for x in rows if x['srv'] & steps[k] and not x['srv'] <= ids)
			secs = boot + sum(cost[i] for i in steps[k])
			return (full + 0.25 * part) / (secs / 60.0)
		k = max(steps, key=gain)
		order.append((k, sorted(steps.pop(k))))
		planned |= set(order[-1][1])
	plan = []
	for (ph, f, secn, g), ids in order:
		for i in ids:
			m = lib[i][3]
			plan.append({'id': lib[i][2]['id'], 'file': f, 'section': secn, 'phase': ph, 'state': 'open',
						 'why': 'backlog ' + run, 'tier': m.get('tier') or 'T2', 'client': False})
	(out / 'plan.json').write_text(json.dumps(plan, indent=1))
	# client ids: TODO rows cheapest first
	rows.sort(key=lambda x: sum(cost[i] for i in x['cli']) if x['cli'] else 1e9)
	cl = list(dict.fromkeys(i for x in rows for i in sorted(x['cli'])))
	(out / 'client_ids.txt').write_text(''.join(i + '\n' for i in cl))
	with open(out / 'rows.csv', 'w', newline='', encoding='utf-8') as fh:
		w = csv.writer(fh)
		w.writerow(['row', 'status', 'tests', 'server_ids', 'client_ids', 'not_found', 'secs'])
		for x in rows:
			w.writerow([x['row'], x['status'], x['tests'], ' '.join(sorted(x['srv'])), ' '.join(sorted(x['cli'])),
						' '.join(sorted(x['miss'])), int(sum(cost[i] for i in x['srv'] | x['cli']))])
	un = [x['row'] for x in rows if not x['srv'] and not x['cli']]
	(out / 'unmapped.txt').write_text(''.join(u + '\n' for u in un))
	secs = sum(boot for _ in order) + sum(cost[i] for _, ids in order for i in ids)
	print('%d TODO rows; %d with server ids, %d with client ids, %d unmapped' % (
		len(rows), sum(1 for x in rows if x['srv']), sum(1 for x in rows if x['cli']), len(un)))
	print('server: %d ids in %d steps, about %.1f h; client: %d ids, about %.1f h' % (
		len(plan), len(order), secs / 3600, len(cl), sum(cost[i] for i in cl) / 3600))
	print('wrote %s' % os.path.relpath(out, INST))
	return 0


if __name__ == '__main__':
	sys.exit(main(sys.argv[1:]))
