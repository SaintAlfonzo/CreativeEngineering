#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1219 scope: test ids that need a run after r1218 (1.4.0 follow-on, scratch_run_2026-12-18.md section 10).

    python3 tools/scratch_query/batches/r1219/scope.py [--page-plans-out]

Rows: TODO rows in Testing with `version` 1.4.0+ (any plan; `--page-plans-out` drops the plans of the TODO notes page
and the r1218 plans, for comparison only), plus the rows r1218 built (r1218 scope.BUILT_TODAY), each with an open S or
C tier (or a tier-less `tests` field, read as S and C). Ids as r1218 found them (qbacklog.ids_for,
row titles naming the row, aliases).

Per id: kind (server / client / owner / draft / missing), newest verdict, newest PASS, the row's newest code-change log
entry (r1218 scope.change_entry) and the code day of the id's own @code mapping (qlatest.py r1219 --since 2026-11-01 and
r1219/l1201 --since 2026-12-01, latest/ids.csv, source `code`). Taken (`need`):
  never        no verdict at all
  notpass      newest verdict FAIL, BATCH-FAULT, HARNESS, INCONCLUSIVE, NOT-RUN, CRASH, LOOK, ...
  stale        newest verdict PASS, but the PASS is older than the row's change day or the id's code day
               (same day counts as stale unless the PASS is after the jar stamp of the entry)
Left out, with the reason in `out`: r1218 runs it (ids in the r1218 lists and plans), food and farming pass (family
*/*/food or */*/farming and no verdict), current PASS.

Writes perf/runs/r1219/scope.json (one record per id, the TODO rows that name it) and perf/runs/r1219/r1218_files.txt
(batch files named in perf/runs/r1218*/ plans and drive state: not ours to edit).
"""
import csv
import glob
import json
import os
import re
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
SQ = HERE.parent.parent
INST = SQ.parent.parent
sys.path.insert(0, str(SQ))
sys.path.insert(0, str(SQ.parent))
sys.path.insert(0, str(SQ / 'batches/r1218'))
import qbacklog  # noqa: E402
import qfamily  # noqa: E402
import scope as s1218  # noqa: E402

RUN = INST / 'perf/runs/r1219'
R1218_PLANS = set(s1218.PLANS)
OPEN_S, OPEN_C = {'S', 'S~'}, {'C', 'C~'}


def page_plans():
	txt = open(INST / 'feature_writeup/todo/scratchpad.md', encoding='utf-8').read()
	blk = txt.split('## Open plans, dont touch')[1].split('## Prompt scratchpad')[0]
	return {os.path.basename(m) for m in re.findall(r'([\w./-]+\.md)', blk)}


def ids_of(p):
	out = set()
	if Path(p).exists():
		for line in open(p):
			line = line.split('#', 1)[0].strip()
			if line:
				out.add(line.split()[0].split(',')[0])
	return out


def r1218_running():
	"""(ids, files) of every r1218 list, plan and drive state."""
	ids, files = set(), set()
	for d in glob.glob(str(INST / 'perf/runs/r1218*')):
		for p in glob.glob(d + '/*.plan*.json') + glob.glob(d + '/drive/*.json') + ([d] if d.endswith('.json') else []):
			try:
				data = json.load(open(p))
			except (OSError, ValueError):
				continue
			stack = [data]
			while stack:
				x = stack.pop()
				if isinstance(x, dict):
					if 'id' in x and isinstance(x['id'], str):
						ids.add(x['id'].split()[0])
					if isinstance(x.get('file'), str) and x['file'].endswith('.qb'):
						files.add(os.path.relpath(INST / x['file'], INST) if not os.path.isabs(x['file']) else os.path.relpath(x['file'], INST))
					stack.extend(x.values())
				elif isinstance(x, list):
					stack.extend(x)
		for p in glob.glob(d + '/ids_*.txt') + glob.glob(d + '/rerun*.txt'):
			ids |= ids_of(p)
		for p in glob.glob(d + '/client*list.txt'):
			for line in open(p):
				parts = line.split()
				if len(parts) >= 2:
					files.add(parts[0])
					ids |= set(parts[1].split(','))
	for p in glob.glob(str(SQ / 'batches/r1218/ids_*.txt')):
		ids |= ids_of(p)
	return ids, files


VERDICT_ENTRY = re.compile(r'\b(PASS|FAIL|BATCH-FAULT|LOOK|HARNESS|OWNER)\b')


def change_entry(r):
	"""r1218 scope.change_entry, but an entry that reports a verdict (a run log line such as 'SQ-X PASS on rewritten
	steps') is not a code change."""
	r = dict(r)
	r['log'] = '; '.join(e for e in s1218.qlatest.ENTRY.split(r['log']) if not VERDICT_ENTRY.search(e[:90]))
	return s1218.change_entry(r)


def code_days():
	"""id -> newest code day of its narrow @code mapping, over qlatest.py outputs (r1219 since 2026-11-01 and
	r1219/l1201 since 2026-12-01: the narrow filter counts files in the window, so the two differ)."""
	out = {}
	for p in (RUN / 'latest/ids.csv', RUN / 'l1201/latest/ids.csv'):
		if not p.exists():
			continue
		for r in csv.DictReader(open(p, encoding='utf-8')):
				if r['source'] == 'code' and r['change_day']:
					out[r['id']] = max(out.get(r['id'], ''), r['change_day'])
	return out


def main():
	RUN.mkdir(parents=True, exist_ok=True)
	# part B of the brief names no plan exclusion (only part A does): every 1.4.0+ Testing row; --page-plans-out drops
	# the rows of the TODO notes page plans and the r1218 plans (the part A rule), for comparison
	excl = (page_plans() | R1218_PLANS) if '--page-plans-out' in sys.argv else set()
	todo = list(csv.DictReader(open(INST / 'feature_writeup/todo/todo.csv', encoding='utf-8')))
	lib, ver, cache = qbacklog.library(), s1218.verdicts(), {}
	cdays = code_days()
	run1218, files1218 = r1218_running()
	newest = qfamily.newest(qfamily.batch_files())
	res = qfamily.latest_results()
	food = {rid for rid, r in newest.items() if rid not in res and (
		qfamily.row_matches(r['meta'], '*/*/food') or qfamily.row_matches(r['meta'], '*/*/farming'))}
	titled = {}
	for key, (p, sec, r, m, good) in lib.items():
		if good:
			for tag in re.findall(r'([a-z][a-z0-9/-]+ #\d+)', r.get('title', '') or ''):
				titled.setdefault(tag, set()).add(key)
	ids = {}
	nrows = 0
	for r in todo:
		built1218 = r['id'] in s1218.BUILT_TODAY
		if r['status'] != 'Testing' or not (built1218 or (r['version'] == '1.4.0+' and os.path.basename(r['plan']) not in excl)):
			continue
		toks = set(r['tests'].replace(',', ' ').split())
		legacy = bool(r['tests'].strip()) and bool(s1218.LEGACY.match(r['tests'].strip())) and not (toks & {'S', 'C', 'P', 'T', 'M', 'S+', 'C+'})
		s_open, c_open = bool(toks & OPEN_S) or legacy, bool(toks & OPEN_C) or legacy
		if not (s_open or c_open):
			continue
		nrows += 1
		cday, cstamp, newer = ('2026-12-18', '', '') if built1218 else change_entry(r)
		want = qbacklog.ids_for(r, cache) | titled.get(r['id'], set()) | titled.get(qbacklog.short(r['id']), set())
		seen = set()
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
				rec = ids.setdefault(i, {'kind': 'missing', 'rows': []})
				rec['rows'].append(r['id'])
				continue
			rid = hit[2]['id'].split()[0]
			sup = hit[3].get('superseded')
			if sup:
				want |= set(x for x in qbacklog.ID_RX.findall(str(sup)) if x != rid)
				if not hit[4]:
					continue
			m = hit[3]
			client = m.get('client') == 'true' or rid.startswith('CQ-') or (m.get('phase') or '').startswith('client')
			kind = 'draft' if not hit[4] else ('owner' if m.get('owner') == 'true' else ('client' if client else 'server'))
			if (kind == 'server' and not s_open) or (kind == 'client' and not c_open):
				continue
			hist = ver.get(rid, [])
			last = hist[-1] if hist else None
			passes = [(t, run) for t, v, run in hist if v == 'PASS']
			last_pass, pass_run = max(passes) if passes else ('', '')
			code_day = cdays.get(rid, '')
			rec = ids.get(rid)
			if rec is None or rec.get('kind') == 'missing':
				rec = ids[rid] = {'kind': kind, 'file': os.path.relpath(hit[0], INST), 'section': hit[1]['key'],
								  'phase': m.get('phase') or ('client' if client else 'server'),
								  'family': m.get('family') or '', 'rows': [], 'title': hit[2].get('title', ''),
								  'last': ('%s %s %s' % (last[0][:16], last[1], last[2])) if last else '',
								  'last_verdict': last[1] if last else 'NEVER', 'last_day': last[0][:10] if last else '',
								  'last_pass': last_pass[:16], 'pass_run': pass_run, 'code_day': code_day,
								  'change_day': '', 'built1218': False}
			rec['rows'].append(r['id'])
			rec['built1218'] = rec['built1218'] or built1218
			if cday > rec['change_day']:
				rec['change_day'] = cday
				same = bool(last_pass) and last_pass[:10] == cday
				rec['same_after'] = same and ((cstamp and last_pass[:16] > cstamp) or (pass_run and pass_run[:5] in newer))
	for rid, rec in ids.items():
		if rec['kind'] == 'missing':
			rec['need'], rec['out'] = '', 'no batch row'
			continue
		lv, lp = rec['last_verdict'], rec['last_pass'][:10]
		ref = max(rec['change_day'], rec['code_day'])
		if lv == 'NEVER':
			need = 'never'
		elif lv != 'PASS':
			need = 'notpass'
		elif ref and (lp < ref or (lp == ref and not (rec['change_day'] == ref and rec.get('same_after')))):
			need = 'stale'
		else:
			need = ''
		out = ''
		if rid in run1218:
			out = 'r1218 runs it'
		elif rid in food:
			out = 'food and farming pass (never-run food or farming family)'
		elif not need:
			out = 'current PASS'
		rec['need'], rec['out'], rec['ref_day'] = need, out, ref
	(RUN / 'scope.json').write_text(json.dumps(ids, indent=1, sort_keys=True))
	(RUN / 'r1218_files.txt').write_text('\n'.join(sorted(files1218)) + '\n')
	import collections
	c = collections.Counter((v['kind'], v['need'], v['out']) for v in ids.values())
	print('%d TODO rows, %d ids' % (nrows, len(ids)))
	for k, n in sorted(c.items(), key=lambda kv: -kv[1]):
		print('  %4d %s' % (n, k))


if __name__ == '__main__':
	main()
