#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1224 scope: open S and C test ids of the pack 1.4.0 rows (plan_finish_off.md, scratch_run_2026-12-23b.md).

    python3 tools/scratch_query/batches/r1224/scope.py

Rows: `version` 1.4.0+ (any open status) and `version` 1.4.0 with status Bug, Testing or In Progress, each with an
open S or C tier (or a tests field that only names ids, read as S and C). Ids, change days and the taken rule (never /
notpass / stale) are r1219's (batches/r1219/scope.py); code days come from qlatest.py outputs in
perf/runs/r1224/latest. Nothing is left out for another run: r1218 and the food pass are over.

Writes perf/runs/r1224/scope.json (one record per id with the TODO rows naming it), rows.csv (one line per TODO row:
open tiers, ids per kind and need, what is known to fail) and prints the counts.
"""
import collections
import csv
import json
import os
import re
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
SQ = HERE.parent.parent
INST = SQ.parent.parent
for p in (SQ, SQ.parent, SQ / 'batches/r1218'):
	sys.path.insert(0, str(p))
import qbacklog  # noqa: E402
import scope as s1218  # noqa: E402  (batches/r1218/scope.py)

RUN = INST / 'perf/runs/r1224'
OPEN_S, OPEN_C = {'S', 'S~'}, {'C', 'C~'}
VERDICT_ENTRY = re.compile(r'\b(PASS|FAIL|BATCH-FAULT|LOOK|HARNESS|OWNER)\b')


def in_scope(r):
	return (r['version'] == '1.4.0+' and r['status'] in ('Bug', 'Testing', 'In Progress')) or (
		r['version'] == '1.4.0' and r['status'] in ('Bug', 'Testing', 'In Progress'))


def change_entry(r):
	r = dict(r)
	r['log'] = '; '.join(e for e in s1218.qlatest.ENTRY.split(r['log']) if not VERDICT_ENTRY.search(e[:90]))
	return s1218.change_entry(r)


def code_days():
	out, p = {}, RUN / 'latest/ids.csv'
	if p.exists():
		for r in csv.DictReader(open(p, encoding='utf-8')):
			if r['source'] == 'code' and r['change_day']:
				out[r['id']] = max(out.get(r['id'], ''), r['change_day'])
	return out


def client_verdicts(ver):
	"""Client result folders sit one level deeper than s1218.verdicts looks."""
	import glob
	for v in glob.glob(str(INST / 'perf/runs/*/*/**/*_res/verdicts/*.json'), recursive=True):
		try:
			d = json.load(open(v))
		except (OSError, ValueError):
			continue
		i = (d.get('id') or os.path.basename(v)[:-5]).split()[0]
		rec = (d.get('ended_at') or d.get('started') or '', d.get('verdict') or d.get('result') or '?',
			   v.split('/perf/runs/')[1].split('/')[0])
		if rec not in ver.setdefault(i, []):
			ver[i].append(rec)
	for k in ver:
		ver[k].sort()
	return ver


def main():
	todo = list(csv.DictReader(open(INST / 'feature_writeup/todo/todo.csv', encoding='utf-8')))
	lib, ver, cache, cdays = qbacklog.library(), client_verdicts(s1218.verdicts()), {}, code_days()
	titled = {}
	for key, (p, sec, r, m, good) in lib.items():
		if good:
			for tag in re.findall(r'([a-z][a-z0-9/-]+ #\d+)', r.get('title', '') or ''):
				titled.setdefault(tag, set()).add(key)
	ids, rows = {}, []
	for r in todo:
		if not in_scope(r):
			continue
		toks = set(r['tests'].replace(',', ' ').split())
		legacy = bool(r['tests'].strip()) and bool(s1218.LEGACY.match(r['tests'].strip())) and not (
			toks & {'S', 'C', 'P', 'T', 'M', 'S+', 'C+'})
		s_open, c_open = bool(toks & OPEN_S) or legacy, bool(toks & OPEN_C) or legacy
		if not (s_open or c_open):
			continue
		cday, cstamp, newer = change_entry(r)
		want = qbacklog.ids_for(r, cache) | titled.get(r['id'], set()) | titled.get(qbacklog.short(r['id']), set())
		seen, mine = set(), []
		while want:
			i = want.pop()
			if i in seen or i in s1218.NOT_TESTS:
				continue
			seen.add(i)
			if i in s1218.ALIAS:
				want |= set(s1218.ALIAS[i])
				continue
			hit = lib.get(i) or lib.get('SQ-' + i) or lib.get('CQ-' + i)
			if not hit:
				ids.setdefault(i, {'kind': 'missing', 'rows': []})['rows'].append(r['id'])
				mine.append(i)
				continue
			rid = hit[2]['id'].split()[0]
			sup = hit[3].get('superseded')
			if sup:
				want |= set(x for x in qbacklog.ID_RX.findall(str(sup)) if x != rid)
				if not hit[4]:
					continue
			m = hit[3]
			client = m.get('client') == 'true' or (rid.startswith('CQ-') and m.get('client') != 'false') or (
				m.get('phase') or '').startswith('client')
			kind = 'draft' if not hit[4] else ('owner' if m.get('owner') == 'true' else ('client' if client else 'server'))
			if (kind == 'server' and not s_open) or (kind == 'client' and not c_open):
				continue
			if rid in mine:
				continue
			mine.append(rid)
			hist = ver.get(rid, [])
			last = hist[-1] if hist else None
			passes = [(t, run) for t, v, run in hist if v == 'PASS']
			last_pass, pass_run = max(passes) if passes else ('', '')
			rec = ids.get(rid)
			if rec is None or rec['kind'] == 'missing':
				rec = ids[rid] = {'kind': kind, 'file': os.path.relpath(hit[0], INST), 'section': hit[1]['key'],
								  'phase': m.get('phase') or ('client' if client else 'server'), 'family': m.get('family') or '',
								  'rows': [], 'title': hit[2].get('title', ''), 'last_verdict': last[1] if last else 'NEVER',
								  'last_day': last[0][:16] if last else '', 'last_run': last[2] if last else '',
								  'last_pass': last_pass[:16], 'code_day': cdays.get(rid, ''), 'change_day': ''}
			rec['rows'].append(r['id'])
			if cday > rec['change_day']:
				rec['change_day'] = cday
				same = bool(last_pass) and last_pass[:10] == cday
				rec['same_after'] = same and bool((cstamp and last_pass[:16] > cstamp) or (pass_run and pass_run[:5] in newer))
		rows.append((r, s_open, c_open, mine))
	for rec in ids.values():
		if rec['kind'] == 'missing':
			rec['need'] = 'missing'
			continue
		lv, lp, ref = rec['last_verdict'], rec['last_pass'][:10], max(rec['change_day'], rec['code_day'])
		if lv == 'NEVER':
			rec['need'] = 'never'
		elif lv != 'PASS':
			rec['need'] = 'notpass'
		elif ref and (lp < ref or (lp == ref and not (rec['change_day'] == ref and rec.get('same_after')))):
			rec['need'] = 'stale'
		else:
			rec['need'] = 'current'
	(RUN / 'scope.json').write_text(json.dumps(ids, indent=1, sort_keys=True))
	with open(RUN / 'rows.csv', 'w', newline='', encoding='utf-8') as fh:
		w = csv.writer(fh)
		w.writerow(['row', 'family', 'version', 'status', 'tests', 's_open', 'c_open', 'ids', 'state', 'known_bad'])
		tot = collections.Counter()
		for r, so, co, mine in rows:
			recs = [ids[i] for i in mine if i in ids]
			runnable = [x for x in recs if x['kind'] in ('server', 'client')]
			if not runnable:
				state = 'no runnable id'
			elif all(x['need'] == 'current' for x in runnable):
				state = 'all current PASS'
			else:
				state = 'open ids'
			tot[(state, r['version'], 'S' if so else '-', 'C' if co else '-')] += 1
			bad = [i for i in mine if ids[i].get('last_verdict') in ('FAIL', 'BATCH-FAULT', 'HARNESS', 'CRASH', 'INCONCLUSIVE')]
			w.writerow([r['id'], r['family'], r['version'], r['status'], r['tests'], int(so), int(co), ' '.join(sorted(mine)), state, ' '.join(sorted(bad))])
	print('%d TODO rows, %d ids' % (len(rows), len(ids)))
	for k, n in sorted(tot.items(), key=lambda kv: -kv[1]):
		print('  rows %4d %s' % (n, k))
	for k, n in sorted(collections.Counter((v['kind'], v['need'], v.get('last_verdict', '')) for v in ids.values()).items(), key=lambda kv: -kv[1]):
		print('  ids  %4d %s' % (n, k))


if __name__ == '__main__':
	main()
