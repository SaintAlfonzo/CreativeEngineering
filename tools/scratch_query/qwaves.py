#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Wave inventory of a scratch run: which server tests are still to run, in the owner's order (r1203, 2026-12-02).

    qwaves.py [RUN]    writes perf/runs/RUN/waves.csv and w1/w2/w3.plan.json (RUN: r1203)

Offline, safe to rerun: the ids of EXCLUDE (reruns and batch-fault fixes) are left out, so rerun it when those change.
  W1  built 1.3.0 / 1.3.1 changes: r1201d's unfinished steps and its two unrun plans, then the server tests of TODO rows
      in Testing with an open S tier, in a 1.3.x plan or built since the 1.2.02 deploy, not passed since the build
  W2  no verdict in any run; tests that exist only in a writeup's test list are has_steps=no
  W3  every other row by the date of its newest verdict, oldest first
W1 and W2 run in phase order, cheapest step first (scratch-test run default 6); W3 by date. A drive step is a whole
section, so W3 steps stand at the date of their oldest row. Client and owner tests are counted, not listed.
"""
import collections
import csv
import json
import os
import re
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
INST = HERE.parent.parent
os.environ.setdefault('QROWS_DIR', str(HERE / 'batches/r1201d/rows'))
sys.path.insert(0, str(HERE))
import qblocks  # noqa: E402
import qdrive  # noqa: E402
import qrerun  # noqa: E402
import qrows  # noqa: E402

RUNS = INST / 'perf/runs'
OLD = RUNS / 'r1201d'
EXCLUDE = [OLD / 'rerun.txt', RUNS / 'r1203/rerun_bf2.txt']
LAST_DEPLOY = '2026-11-09'   # 1.2.02: anything built from that day on is 1.3.0 or 1.3.1
COLS = ['wave', 'order', 'id', 'file', 'has_steps', 'last_verdict', 'last_date', 'todo_row', 'note']
OPEN_S = re.compile(r'(^|\s)S~?(\s|$)|SQ-')
BUILT = re.compile(r'(\d{4}-\d\d-\d\d) (?:built|fixed)\b|\b(?:built|fixed) (\d{4}-\d\d-\d\d)', re.I)
NO_RUN = re.compile(r'NOT.RUN|DEFERRED|SKIP|OPEN|BLOCKED|N/A')   # a run doc word that is no verdict
REDO = ('BATCH-FAULT', 'HARNESS', 'CRASH')   # run, but no answer about the feature
CARRIED = re.compile(r'((?:SQ)-[A-Za-z0-9]+-[A-Za-z0-9]+)[^|;]*\[(?:never run|last run: (?!PASS))')
TEST_LINE = re.compile(r'\s*- \[ \] \*\*([A-Z][A-Z0-9]{1,6}-\d+[a-z]?)\b(.*)')
CLIENTISH = re.compile(r'\[game|CQ-|\b(JEI|JEED|WTHIT|tooltips?|hover|textures?|sprites?|GUI|screen|HUD|F3|render\w*|'
					   r'particles?|sounds?|icons?|looks?|model|shader|menu|button|page|click\w*|inventory|wear|name[sd]?|'
					   r'shows?|see|search|first person|third person|config screen|toasts?|relog|rejoin)\b', re.I)

# rows that only set up a later row of their section (captures, forceloads, bots): planned with it, even when excluded
SETUP = {'SQ-CS2-03': 'SQ-CS2-01', **{'SQ-WO-%d' % n: 'SQ-WO-14' for n in range(15, 31)}}


def short(i):
	return i.split()[0]


def newest(last, i):
	old = re.search(r'\*\*(PASS|PARTIAL) (\d{4}-\d\d-\d\d)', i)   # WG30.qb keeps old results in the id text
	return last.get(i) or last.get(short(i)) or (old and (old[2], old[1], 'row id')) or ('', '', '')


def verdicts():
	"""id (a run doc gives its first word) -> (date time, verdict, run) of its newest result; a verdict file wins over a run doc of the same day"""
	qblocks.VERDICT_ROOT = Path('/nonexistent')   # run docs only: read_runs() dates a whole run by its last day
	out = {}
	for rid, run in qblocks.read_runs().items():
		for i, w in run['results'].items():
			if not NO_RUN.match(w):
				out[short(i)] = max(out.get(short(i), ('',)), (run['date'], w, rid))
	for p in RUNS.glob('*/**/verdicts/*.json'):
		try:
			d = json.loads(p.read_text())
		except (OSError, ValueError):
			continue
		t = d.get('ended_at') or d.get('started') or ''
		i = d.get('id') or p.stem
		if t >= out.get(i, ('',))[0]:
			out[i] = (t, (d.get('verdict') or d.get('result') or 'OTHER').upper(), p.relative_to(RUNS).parts[0])
	return out


def todo_tests():
	"""[(todo row, build day, [test ids])] of the built 1.3.x changes with an open S tier; and short id -> todo row id"""
	scope, owner = [], {}
	for r in csv.DictReader(open(INST / 'feature_writeup/todo/todo.csv', newline='', encoding='utf-8')):
		ids = [i for f in ('tests', 'queue') for i in qblocks.expand_ids(r[f].replace(' SQ-', ', SQ-').replace(' CQ-', ', CQ-'))]
		ids += CARRIED.findall(r['log'])
		if not ids:
			ids = re.findall(r'\bSQ-[A-Za-z0-9]+-[A-Za-z0-9]+', r['details'] + ' ' + r['log'])
		for i in ids:
			owner.setdefault(i, r['id'])
		built = max([a or b for a, b in BUILT.findall(r['details'] + '; ' + r['log'])] or [''])
		if r['status'] == 'Testing' and OPEN_S.search(r['tests']) and (
				'plan_1.3.' in r['plan'] or built >= LAST_DEPLOY):
			scope.append((r, built, list(dict.fromkeys(ids))))
	return scope, owner


def writeup_tests(covered):
	"""(server [(id, doc)], client count) of the open tests that only a writeup's test list holds"""
	checks = (INST / 'feature_writeup/testing/user_checks.md').read_text()
	eyes = set(re.findall(r'^- \*\*([A-Z0-9]+-\d+[a-z]?)\b', checks, re.M))
	srv, client = {}, set()
	for p in sorted((INST / 'feature_writeup').glob('*.md')):
		for m in map(TEST_LINE.match, p.read_text(errors='replace').splitlines()):
			if not m or 'SQ-' in m[2] or 'SQ-' + m[1] in covered or re.search(r'\bPASS|\bmoved to\b|\bretired\b', m[2]):
				continue   # a scratch row runs it, or it has a result
			if '[scratch' not in m[2] and (m[1] in eyes or CLIENTISH.search(m[2])):
				client.add(m[1])
			else:
				srv.setdefault(m[1], 'feature_writeup/' + p.name)
	return srv, len(client - set(srv))


def main(argv):
	run = RUNS / (argv[0] if argv else 'r1203')
	skip = {i for p in EXCLUDE for i in qrerun.read_ids(p)}
	last = verdicts()
	scope, owner = todo_tests()
	rows, left = {}, collections.Counter()   # full id -> (file, section, row, meta)
	known = known_rows = qrerun.index()
	for i, hit in known.items():
		m = hit[3]
		if (m.get('draft') or '').startswith('run-log entry'):
			continue   # an old verdict kept as text, not a test
		kind = ('superseded' if m.get('superseded') else 'owner' if m.get('owner') == 'true' else
				'client' if m.get('client') == 'true' or i.startswith('CQ-') else 'excluded' if i in skip or
				short(i) in skip and short(i) not in known else '')
		if kind:
			left[kind] += 1
		else:
			rows[i] = hit
	known = {short(i) for i in known} | skip
	full = collections.defaultdict(list)
	for i in rows:
		full[short(i)].append(i)
	wave, note = {}, {}

	def put(w, i, why):
		for f in [i] if i in rows else full.get(i, []):
			if f not in wave:
				wave[f], note[f] = w, why

	# W1: r1201d's leftovers, then the TODO rows
	for n, s in enumerate(json.loads((OLD / 'drive/state.json').read_text())['steps'], 1):
		if n >= 90:
			for i in s['rows']:
				if newest(last, i)[2] != 'r1201d':
					put('W1', i, 'r1201d step %d' % n)
	for p in ('drive_c2', 'drive_c3p'):
		for x in json.loads((OLD / (p + '.plan.json')).read_text()):
			if newest(last, x['id'])[1] != 'PASS':   # some passed in a rerun after the plan's cited fault
				put('W1', x['id'], '%s: %s' % (p, x['why']))
	docs, client = writeup_tests(known)
	nosteps = []
	for r, built, ids in scope:
		srv = [i for i in ids if i.startswith('SQ-')]
		for i in srv:
			v = newest(last, i)
			if not v[1] or v[1] in REDO or v[0][:10] < built:   # FAIL, LOOK or INCONCLUSIVE since: a fix or a judge, not a run
				put('W1', i, 'open S tier' + (', built ' + built if built else ''))
				if i not in known:
					nosteps.append(('W1', i, '', r['id'], 'not in any rows file: ' + r['change'][:80]))
		if not srv:
			named = [i for i in re.findall(r'\b[A-Z][A-Z0-9]{1,6}-\d+[a-z]?\b', r['details'] + r['log'] + r['tests']) if i in docs]
			for i in dict.fromkeys(named or ['TODO ' + r['id']]):
				nosteps.append(('W1', i, docs.pop(i, ''), r['id'], 'open S tier, no scratch row: ' + r['change'][:80]))
	for i in rows:
		wave.setdefault(i, 'W3' if newest(last, i)[1] else 'W2')
	left['client'] += client
	nosteps += [('W2', i, f, '', 'writeup test list only') for i, f in docs.items()]

	out = []
	for w in ('W1', 'W2', 'W3'):
		plan = [{'id': i, 'file': os.path.relpath(h[0], INST), 'section': h[1]['key'], 'state': 'failed', 'client': False,
				 'why': note.get(i, ''), 'tier': h[3].get('tier') or 'T2', 'phase': h[3].get('phase') or 'server'}
				for i, h in rows.items() if wave[i] == w and qrows.runnable(h[2]) and not h[3].get('draft')]
		have = {x['id'] for x in plan}
		for x in list(plan):
			i = SETUP.get(x['id'])
			if i and i not in have:   # in the phase of the row it serves: the driver makes one step per phase
				have.add(i)
				plan.append({**x, 'id': i, 'why': 'setup of a later row'})
		plan.sort(key=lambda x: (x['file'], str(x['section']), known_rows[x['id']][2]['line']))   # file order in a step
		steps, _ = qdrive.build_steps(plan)
		by = {x['id']: x for x in plan}
		day = lambda i: newest(last, i)[0][:10] or '9999'  # noqa: E731
		phase = lambda s: qrows.PHASES.index(s['phase'])  # noqa: E731
		for s in steps:
			s['own'] = [i for i in s['rows'] if i in by]   # without the boot setup rows the driver adds itself
		steps.sort(key=lambda s: (min(map(day, s['own'])), phase(s), s['est']) if w == 'W3' else (phase(s), s['est']))
		plan = [by[i] for s in steps for i in s['own']]
		(run / (w.lower() + '.plan.json')).write_text(json.dumps(plan, indent=1))
		have = {x['id'] for x in plan}
		todo = [(i, os.path.relpath(known_rows[i][0], INST), 'yes' if i in have else 'no') for i in
				[x['id'] for x in plan] + sorted((i for i in rows if wave[i] == w and i not in have), key=day)]
		lines = [(i, f, h, owner.get(short(i), ''), note.get(i, '' if i in rows else 'setup of a later row')) for i, f, h in todo]
		lines += [(i, f, 'no', t, n) for ww, i, f, t, n in dict.fromkeys(nosteps) if ww == w]
		for n, (i, f, h, t, why) in enumerate(lines, 1):
			v = newest(last, i)
			out.append([w, n, i, f, h, v[1], v[0][:10], t, why])
		print('%s: %d rows, %d with steps in %d drive steps, about %.1f h; %d without steps' % (
			w, len(lines), len(plan), len(steps), sum(s['est'] for s in steps) / 3600, len(lines) - len(plan)))
	with open(run / 'waves.csv', 'w', newline='', encoding='utf-8') as fh:
		csv.writer(fh, lineterminator='\n').writerows([COLS] + out)
	print('not listed: ' + ', '.join('%s %d' % kv for kv in left.items()))
	return 0


if __name__ == '__main__':
	sys.exit(main(sys.argv[1:]))
