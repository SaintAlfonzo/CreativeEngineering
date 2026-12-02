#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1201d plan builder (scratch run 2026-12-01 section 2): one drive plan in scope tiers, steps ranked by rows per
estimated minute inside each tier, the known likely fails last.

Rows: the queue rows restored from git (819129056^, the commit before the queue removal) into
tools/scratch_query/batches/r1201d/rows/ (run with QROWS_DIR pointing there).

Tiers (run doc scratch_run_2026-12-01.md 2.2):
  a   release gate: `qrun.py plan --release --json` (T3 rows, T1 of every own jar)
  b   r1130w2 leftovers: its pending and stopped drive steps, plus perf/runs/r1130w2/rerun.txt
  c1  other open server-side rows (`plan --check --failed --never --json`): never run, LOOK, INCONCLUSIVE, HARNESS
  c2  rows whose last verdict is BATCH-FAULT (run after the batch-fix wave)
  c3  rows whose last verdict is a product FAIL (likely to fail again)
  p   postponed: the known likely fails and the held /dumpall rows (POSTPONED below)
Left out: drafts, client rows (drive skips them; listed for the client block), OWNER-verdict rows.

    QROWS_DIR=... python3 mkplan.py REL.json FN.json OUT.plan.json OUT_steps.csv
"""
import csv
import json
import re
import sys
from pathlib import Path

INST = Path(__file__).resolve().parents[4]
sys.path.insert(0, str(INST / 'tools/scratch_query'))
import qdrive  # noqa: E402

RUN = INST / 'perf/runs/r1130w2'
NEWDIR = 'tools/scratch_query/batches/r1201d/rows/'
POSTPONED = {
	'SQ-VDF-04': 'zucchini boat sequenced assembly, maybe stale dump (owner question 4)',
	'SQ-DCM-02': 'Splash Milk alias, needs /dumpall then rerun (creativecommon/publish #5)',
	'SQ-CDFW-02': 'compares with the instance tag dump (2026-11-19); refresh is owner question 15',
}
# coordinator GO 2026-12-02 (plan_1.3.1.md sections 11, 12): testable now -> c1; needs a row-text fix -> c2 (fixer wave)
FORCE = dict([(i, 'c1') for i in ('SQ-JFP-01 SQ-JFP-02 SQ-JFP-03 SQ-JFP-04 SQ-JFP-05 SQ-JFP-01b SQ-PS15-07 SQ-RFX-02 '
								  'SQ-RFX-03 SQ-RFX-08 SQ-RFX-11 SQ-RFX-19 SQ-POT-04v SQ-CDJ-09 SQ-MDP-05').split()] +
			 [(i, 'c2') for i in ('SQ-FN-02 SQ-FN-03 SQ-FDB-07 SQ-PF-01 SQ-PF-02 SQ-MELT-01 SQ-IP-15 SQ-AR-01 SQ-WCD-04 '
								  'SQ-SPF-40 SQ-SPF-52 SQ-HH-1232').split()])
# deferred, not planned: SQ-UPG boot 1 needs the frozen 1.2.02 jar set; deploy/latest is 1.3.0 now and neither
# deploy/history (names only) nor jar_archive holds it (run doc 1.6)
DEFER_RE = re.compile(r'^SQ-UPG-')
DUMP = {'id': 'PRB-DUMP-01', 'file': 'tools/scratch_query/batches/r1201d/dump.qb', 'section': 1, 'phase': 'server',
		'state': 'never', 'why': 'first-boot /dumpall (run default 5)', 'tier': '', 'client': False}
# prescreen "likely var": a row reads a capture set by rows the selection skips; run the capture rows in the same step
CAPTURES = {'SQ-CS2-03': ['SQ-CS2-01'], 'SQ-VH-07': ['SQ-VH-04', 'SQ-VH-06']}


def main(rel_p, fn_p, out_p, csv_p):
	rel = json.load(open(rel_p))
	fn = json.load(open(fn_p))
	by_id = {x['id']: x for x in fn}
	tiers = {k: [] for k in ('a', 'b', 'c1', 'c2', 'c3', 'p')}
	seen = set()
	why = {}
	deferred = []

	def put(t, x):
		if x['id'] in seen or x.get('client') or x['state'] == 'draft' or x['why'].startswith('OWNER'):
			return
		if DEFER_RE.match(x['id']):
			deferred.append(x['id'])
			seen.add(x['id'])
			return
		t = FORCE.get(x['id'], t)
		seen.add(x['id'])
		for c in CAPTURES.get(x['id'], []):
			if c not in seen:
				seen.add(c)
				tiers[t].append(dict(x, id=c, state='capture', why='sets a capture ' + x['id'] + ' reads'))
		if x['id'] in POSTPONED:
			why[x['id']] = POSTPONED[x['id']]
			t = 'p'
		tiers[t].append(x)

	tiers['a'].append(DUMP)
	seen.add(DUMP['id'])
	for x in rel:
		put('a', x)
	st = json.load(open(RUN / 'drive/state.json'))
	for s in st['steps']:
		if s['status'] in ('pending', 'stopped'):
			f = NEWDIR + Path(s['file']).name
			for rid in s['rows']:
				put('b', by_id.get(rid) or {'id': rid, 'file': f, 'section': s['section'], 'phase': s['phase'],
											'state': 'r1130w2', 'why': 'r1130w2 pending', 'tier': '', 'client': False})
	for rid in (RUN / 'rerun.txt').read_text().split():
		if rid in by_id:
			put('b', by_id[rid])
	for x in fn:
		if x['phase'] not in ('server', 'longwait', 'worldgen', 'long'):
			continue
		w = x['why']
		t = 'c2' if w.startswith('BATCH-FAULT') else 'c3' if w.startswith('FAIL') else 'c1'
		if x['state'] in ('never', 'failed'):
			put(t, x)
	# held rows are not in fn when their last result is an old PASS: add them from their rows file
	import qrows
	for f in qrows.all_files():
		for sec in qrows.load(f)['sections']:
			for kind, r in sec['items']:
				if kind == 'row' and (r['id'] in POSTPONED or r['id'] in FORCE) and r['id'] not in seen:
					put('p', {'id': r['id'], 'file': NEWDIR + Path(f).name, 'section': sec['key'], 'phase': 'server',
							  'state': 'held', 'why': 'named by the coordinator', 'tier': '', 'client': False})
	out, rows_csv, per_tier = [], [], {}
	order = ('a', 'b', 'c1', 'c2', 'c3', 'p')
	phase_rank = {'priority': 0, 'server': 1, 'longwait': 2, 'worldgen': 3, 'client': 4, 'long': 5}
	n = 0
	for t in order:
		if not tiers[t]:
			continue
		steps, _ = qdrive.build_steps(tiers[t])
		rows_of = {x['id']: x for x in tiers[t]}
		steps.sort(key=lambda s: (phase_rank.get(s['phase'], 9), -len(s['rows']) / max(s['est'] / 60.0, 1)))
		for s in steps:
			n += 1
			k0 = len(out)
			for rid in s['rows']:
				out.append(rows_of.get(rid) or {'id': rid, 'file': s['file'], 'section': s['section'], 'phase': s['phase'],
												 'state': 'boot-dependency', 'why': 'lower @boot row brought along',
												 'tier': '', 'client': False})
			per_tier.setdefault(t, []).extend(out[k0:])
			rows_csv.append([n, t, s['phase'], s['file'].replace(NEWDIR, ''), s['section'], s['group'],
							 len(s['rows']), round(s['est'] / 60.0, 1),
							 round(len(s['rows']) / max(s['est'] / 60.0, 1), 2),
							 ' '.join(s['rows'][:6]) + (' ...' if len(s['rows']) > 6 else ''),
							 '; '.join(sorted({why[r] for r in s['rows'] if r in why}))])
	json.dump(out, open(out_p, 'w'), indent=1)
	tdir = Path(out_p).parent / 'tiers'
	tdir.mkdir(exist_ok=True)
	for t in order:
		json.dump(per_tier.get(t, []), open(tdir / (t + '.plan.json'), 'w'), indent=1)
	print('deferred (not planned): ' + ' '.join(deferred))
	with open(csv_p, 'w', newline='') as fh:
		w = csv.writer(fh)
		w.writerow(['step', 'tier', 'phase', 'file', 'section', 'group', 'rows', 'est_min', 'rows_per_min', 'ids',
					'postponed_why'])
		w.writerows(rows_csv)
	for t in order:
		r = [x for x in rows_csv if x[1] == t]
		print('tier %-3s steps %3d rows %4d est %6.0f min' % (t, len(r), sum(x[6] for x in r), sum(x[7] for x in r)))


if __name__ == '__main__':
	main(*sys.argv[1:5])
