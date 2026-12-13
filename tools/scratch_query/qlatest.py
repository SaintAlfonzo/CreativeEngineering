#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Test list for the latest pack changes: ids with no PASS, or no PASS since a change relevant to them (2026-12-12).

    qlatest.py RUN [--since YYYY-MM-DD] [--narrow N] [--shared K] [--likely IDS.txt] [--fixed IDS.txt]

Two sources, both limited to changes on or after --since (default 2026-12-10, the r1212 "up to date" line):
  todo   TODO rows in Testing / In Progress / Bug with an open S or C tier and a log entry on or after --since that
         records a code change (built, fixed, installed, rewrote, ...; scratch run entries do not count). Their test
         ids (qbacklog.ids_for; a bare id resolves to its SQ- / CQ- row) are taken when the id has no PASS after the day of the row's newest such entry.
  code   rows whose own code mapping (@code / @@code) is narrow (an entry covering at most --narrow tracked files,
         default 25, mapped by at most --shared runnable rows, default 12) and holds a file committed (or edited, uncommitted) on or after --since and after the row's last
         PASS day. Wide or shared entries (a whole jar tree, a tag file 600 rows map) are left out: they re-plan
         nearly every row on any edit.
A PASS on the change day itself counts as stale (the build may be later the same day).

Kinds of a taken id: never (no verdict), notpass (newest verdict not PASS), stale (PASS, but before the change).
Batch-fault state: bf_open (newest verdict BATCH-FAULT and the row not @reviewed after it: waits for the fixer),
bf_fixed (rewritten after it, or listed in --fixed), likely (a qprescreen.py likely fault, ids in --likely: waits
for the fixer like bf_open), harness (newest HARNESS: often a product zero, r1212 3.4; runs in place). The list is ordered by phase (qrows.PHASES), then rows needing no fix before
bf_fixed before bf_open within a phase, then by rows file and section, so one drive step holds one file section.

Writes perf/runs/RUN/latest/: ids.csv (id, kind, bf, source, todo, change_day, last, phase, file, section, est_s,
order), groups.csv (group order, phase, file, section, ids, bf_open ids, est_min), plan.json (runnable server rows
in order, `qrun.py drive start RUN --plan-json`), client_ids.txt, bf_order.txt (bf_open and likely ids in the order the runner
reaches them: the fixer's queue), not_found.txt (ids named by a TODO row with no runnable row).
"""
import csv
import glob
import json
import os
import re
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent))
import qbacklog  # noqa: E402
import qrows  # noqa: E402
import qrowlint  # noqa: E402

INST = HERE.parent.parent
OPEN_TIER = re.compile(r'(^|\s)[SC]~?(\s|$)')
ENTRY = re.compile(r'(?:^|; )(?=2026-\d\d-\d\d )')
CHANGE = re.compile(r'\b(built|fixed|fix|installed|rewr\w*|changed|added|moved|ported|split|removed)\b', re.I)
RUN_ENTRY = re.compile(r'\b(scratch|r1[12]\d\d\w*)\b')
BF = ('BATCH-FAULT',)


def opt(argv, name, default):
	return argv[argv.index(name) + 1] if name in argv else default


def verdicts():
	"""id -> sorted [(time, verdict)] over every perf/runs/*/*_res/verdicts/ID.json."""
	out = {}
	for v in glob.glob(str(INST / 'perf/runs/*/*_res/verdicts/*.json')):
		try:
			d = json.load(open(v))
		except (OSError, ValueError):
			continue
		i = (d.get('id') or os.path.basename(v)[:-5]).split()[0]
		t = d.get('ended_at') or d.get('started') or ''
		out.setdefault(i, []).append((t, d.get('verdict') or d.get('result') or '?'))
	for k in out:
		out[k].sort()
	return out


def todo_changes(since):
	"""[(todo row, change day)] for open-tier rows with a code-change log entry on or after since."""
	out = []
	with open(INST / 'feature_writeup/todo/todo.csv', encoding='utf-8') as fh:
		for r in csv.DictReader(fh):
			if r['status'] not in ('Testing', 'In Progress', 'Bug') or not OPEN_TIER.search(r['tests']):
				continue
			days = [e[:10] for e in ENTRY.split(r['log']) if re.match(r'2026-\d\d-\d\d', e) and e[:10] >= since
					and not RUN_ENTRY.search(e[11:40]) and CHANGE.search(e)]
			if days:
				out.append((r, max(days)))
	return out


_count = {}


def tracked(path):
	p = path.split('#')[0].rstrip('/')
	if p not in _count:
		r = subprocess.run(['git', 'ls-files', '--', p], cwd=INST, capture_output=True, text=True)
		_count[p] = len(r.stdout.splitlines())
	return _count[p]


def recent_files(since):
	"""file -> newest change day on or after since (commits, then uncommitted edits as today)."""
	out = {}
	r = subprocess.run(['git', 'log', '--since', since + 'T00:00', '--name-only', '--format=@%cs', '--',
						'development', 'kubejs', 'data', 'config', 'defaultconfigs'], cwd=INST, capture_output=True,
					   text=True)
	day = ''
	for line in r.stdout.splitlines():
		if line.startswith('@'):
			day = line[1:]
		elif line and line not in out:
			out[line] = day
	r = subprocess.run(['git', 'diff', '--name-only', 'HEAD', '--', 'development', 'kubejs', 'data', 'config'],
					   cwd=INST, capture_output=True, text=True)
	import time
	today = time.strftime('%Y-%m-%d')
	for line in r.stdout.splitlines():
		out[line] = today
	return {f: d for f, d in out.items() if not re.search(r'(mods\.toml|LICENSE|\.md|\.png|pack\.mcmeta)$', f)}


def main(argv):
	if not argv or argv[0].startswith('-'):
		print(__doc__)
		return 2
	run = argv[0]
	since = opt(argv, '--since', '2026-12-10')
	narrow = int(opt(argv, '--narrow', '25'))
	shared = int(opt(argv, '--shared', '12'))
	ids_of = lambda f: set(l.split()[0] for l in open(f) if l.strip() and not l.startswith('#')) if f else set()
	likely, fixed = ids_of(opt(argv, '--likely', '')), ids_of(opt(argv, '--fixed', ''))
	lib = qbacklog.library()
	ver = verdicts()
	dur = qbacklog.durations()
	cache = {}
	want = {}   # id -> {source, todo, day}
	not_found = []

	def take(i, source, todo, day):
		e = want.setdefault(i, {'source': set(), 'todo': set(), 'day': day})
		e['source'].add(source)
		if todo:
			e['todo'].add(todo)
		e['day'] = min(e['day'], day)

	for r, day in todo_changes(since):
		for i in sorted(qbacklog.ids_for(r, cache)):
			# TODO rows often name a test without its SQ- / CQ- prefix (ELB-07 for SQ-ELB-07)
			if i not in lib:
				i = next((pre + i for pre in ('SQ-', 'CQ-') if pre + i in lib), i)
			if i not in lib:
				not_found.append((i, r['id']))
				continue
			take(i, 'todo', r['id'], day)

	recent = recent_files(since)
	users = {}
	for i, (p, sec, r, m, good) in lib.items():
		if good:
			for c in set(x.split('#')[0].rstrip('/') for x in (m.get('code') or '').split()):
				users[c] = users.get(c, 0) + 1
	for i, (p, sec, r, m, good) in lib.items():
		if not good:
			continue
		hist = ver.get(i, [])
		passes = [t[:10] for t, v in hist if v == 'PASS']
		last_pass = max(passes) if passes else ''
		for c in (m.get('code') or '').split():
			base = c.split('#')[0].rstrip('/')
			if users.get(base, 0) > shared or tracked(base) > narrow:
				continue
			days = [d for f, d in recent.items() if (f == base or f.startswith(base + '/')) and d >= last_pass]
			if days:
				take(i, 'code', '', min(days))
				break

	rows = []
	for i, e in want.items():
		p, sec, r, m, good = lib[i]
		hist = ver.get(i, [])
		passes = [t[:10] for t, v in hist if v == 'PASS']
		if passes and max(passes) > e['day']:
			continue   # passed after the change
		last = hist[-1] if hist else None
		kind = 'never' if not hist else ('stale' if last[1] == 'PASS' else 'notpass')
		bf = ''
		if last and last[1] == 'HARNESS':
			bf = 'harness'   # often a product zero (r1212 3.4): runs in place, not the fixer's
		elif last and last[1] in BF:
			bf = 'bf_fixed' if (qrowlint.reviewed(sec, r) or '') > last[0][:10] else 'bf_open'
		if bf == 'bf_open' and i in fixed:
			bf = 'bf_fixed'
		elif not bf and i in likely:
			bf = 'likely' if i not in fixed else 'bf_fixed'
		phase = m.get('phase') or 'server'
		# a client file without @@phase (r1204y ymb_client.qb: r1212 ran YMB rows in a server drive)
		client = (m.get('client') == 'true' or phase == 'client' or i.startswith('CQ-')
				  or 'client' in os.path.basename(p))
		if client:
			phase = 'client'
		rows.append({'id': i, 'kind': kind, 'bf': bf, 'source': '+'.join(sorted(e['source'])),
					 'todo': '; '.join(sorted(e['todo'])), 'change_day': e['day'],
					 'last': '%s %s' % (last[0][:16], last[1]) if last else '',
					 'phase': phase, 'file': os.path.relpath(p, INST), 'section': sec['key'],
					 'est_s': int(dur.get(i, 90)), 'client': client, 'good': good})

	ph = {k: n for n, k in enumerate(qrows.PHASES)}
	bfr = {'': 0, 'harness': 0, 'bf_fixed': 1, 'bf_open': 2, 'likely': 2}
	# a group is one rows file section in one phase; it waits (sorts later) by its worst row, so the fixer has time
	groups = {}
	for x in rows:
		groups.setdefault((x['phase'], x['file'], x['section']), []).append(x)
	gkey = lambda k: (ph.get(k[0], 9), max(bfr[x['bf']] for x in groups[k]),
					  -len(groups[k]) / max(1, sum(x['est_s'] for x in groups[k])), k[1], str(k[2]))
	order = sorted(groups, key=gkey)
	out = INST / 'perf/runs' / run / 'latest'
	out.mkdir(parents=True, exist_ok=True)
	n = 0
	ordered = []
	with open(out / 'groups.csv', 'w', newline='', encoding='utf-8') as gf:
		gw = csv.writer(gf)
		gw.writerow(['group', 'phase', 'file', 'section', 'ids', 'bf_open', 'est_min'])
		for g, k in enumerate(order, 1):
			xs = sorted(groups[k], key=lambda x: (bfr[x['bf']], x['id']))
			for x in xs:
				n += 1
				x['order'] = n
				x['group'] = g
				ordered.append(x)
			gw.writerow([g, k[0], k[1], k[2], ' '.join(x['id'] for x in xs),
						 ' '.join(x['id'] for x in xs if x['bf'] in ('bf_open', 'likely')),
						 round((240 + sum(x['est_s'] for x in xs)) / 60)])
	cols = ['order', 'group', 'id', 'kind', 'bf', 'source', 'todo', 'change_day', 'last', 'phase', 'file', 'section',
			'est_s']
	with open(out / 'ids.csv', 'w', newline='', encoding='utf-8') as fh:
		w = csv.writer(fh)
		w.writerow(cols)
		for x in ordered:
			w.writerow([x[c] for c in cols])
	plan = [{'id': x['id'], 'file': x['file'], 'section': x['section'], 'phase': x['phase'],
			 'state': x['kind'], 'client': False} for x in ordered if not x['client']]
	json.dump(plan, open(out / 'plan.json', 'w'), indent=1)
	open(out / 'client_ids.txt', 'w').write(''.join(x['id'] + '\n' for x in ordered if x['client']))
	open(out / 'bf_order.txt', 'w').write(''.join('%d %s %s group %d %s\n' % (x['order'], x['id'], x['bf'], x['group'],
														x['file']) for x in ordered if x['bf'] in ('bf_open', 'likely')))
	open(out / 'not_found.txt', 'w').write(''.join('%s %s\n' % t for t in sorted(set(not_found))))
	srv = [x for x in ordered if not x['client']]
	print('%d ids (%d server in %d groups, %d client); kinds: %s; bf_open %d, likely %d, bf_fixed %d; not found %d' % (
		len(ordered), len(srv), len({x['group'] for x in srv}), len(ordered) - len(srv),
		{k: sum(1 for x in ordered if x['kind'] == k) for k in ('never', 'notpass', 'stale')},
		sum(1 for x in ordered if x['bf'] == 'bf_open'), sum(1 for x in ordered if x['bf'] == 'likely'),
		sum(1 for x in ordered if x['bf'] == 'bf_fixed'),
		len(set(not_found))))
	print('server estimate %.1f h; written to %s' % (
		sum(240 + sum(x['est_s'] for x in groups[k]) for k in order if k[0] != 'client') / 3600,
		os.path.relpath(out, INST)))
	return 0


if __name__ == '__main__':
	sys.exit(main(sys.argv[1:]))
