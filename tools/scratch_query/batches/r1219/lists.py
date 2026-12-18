#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1219: perf/runs/r1219/scope.json (scope.py) -> id lists, client lines and why.csv.

    python3 tools/scratch_query/batches/r1219/scope.py && python3 tools/scratch_query/batches/r1219/lists.py
    then: qrerun.py perf/runs/r1219/ids_server.txt --out perf/runs/r1219/server_all.plan.json; mkplan.py

Per id (scope.py `need`): never, notpass or stale, and not run by r1218 nor owned by the food and farming pass.
  server / client list   never; stale (PASS older than the row's change or the id's @code day); HARNESS,
                         INCONCLUSIVE, NOT-RUN, CRASH; FAIL or LOOK when code changed after that verdict;
                         BATCH-FAULT when the row was fixed after it (qlatest bf_fixed, or perf/runs/r1219/fixed.txt:
                         rows this pass rewrote, step E)
  owner                  @owner rows, newest verdict OWNER, writeup tests with no batch row that read as a look, and
                         client ids a row names that have no batch row
  deferred               FAIL or LOOK with no change since (judge the existing log or wait for the fix), BATCH-FAULT not
                         fixed (deferred_fixes.md or a rewrite pass), drafts, writeup tests with no batch row that
                         need a server row written, ids in perf/runs/r1219/defer_extra.txt
Order (most valuable first): rows r1218 built, then not-passed, then never run, then stale by age (days between the
newest PASS and the change). Caps: server about 8 h (4 min a drive step + each id's median time, 90 s unknown), client
about 4 h (1.75 min an id all-in, as r1218 measured); ids past a cap go to ids_cut.txt.

Writes perf/runs/r1219/: ids_server.txt, ids_client.txt, ids_owner.txt, ids_deferred.txt, ids_cut.txt, why.csv,
client_list.txt, client_pair_list.txt (client_chunks.py / qrun.py pair lines), and copies to this folder.
"""
import csv
import datetime
import json
import re
import shutil
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
INST = HERE.parents[3]
sys.path.insert(0, str(HERE.parent.parent))
sys.path.insert(0, str(HERE.parent / 'r1218'))
import qbacklog  # noqa: E402
import scope as s1218  # noqa: E402

RUN = INST / 'perf/runs/r1219'
SERVER_CAP, CLIENT_CAP = 480, 240
PAIR = ('client_pair', 'rejoin', 'C3_pair')
RUN_AGAIN = {'HARNESS', 'INCONCLUSIVE', 'NOT-RUN', 'CRASH', 'ERROR', 'TIMEOUT', '?'}
LOOKISH = re.compile(r'\b(look|looks|screen|tooltip|JEI|client|see|seen|visual|render|sound|feel|in game|hover|icon|'
					 r'texture|model|particle|GUI|menu|play)\b', re.I)


def ids_of(p):
	out = set()
	if Path(p).exists():
		for line in open(p):
			line = line.split('#', 1)[0].strip()
			if line:
				out.add(line.split()[0])
	return out


def days(a, b):
	try:
		return (datetime.date.fromisoformat(b) - datetime.date.fromisoformat(a)).days
	except ValueError:
		return 0


def main():
	sc = json.load(open(RUN / 'scope.json'))
	wt = s1218.writeup_tests()
	dur = qbacklog.durations()
	bf = {}
	for p in (RUN / 'latest/ids.csv', RUN / 'l1201/latest/ids.csv'):
		if p.exists():
			for r in csv.DictReader(open(p, encoding='utf-8')):
				if r['bf']:
					bf[r['id']] = r['bf']
	fixed = ids_of(RUN / 'fixed.txt')
	extra = {}
	if (RUN / 'defer_extra.txt').exists():
		for line in open(RUN / 'defer_extra.txt'):
			if line.strip() and not line.startswith('#'):
				i, _, why = line.partition('#')
				extra[i.strip()] = why.strip()
	srv, cli, own, dfr, why = [], [], [], [], {}
	for i, v in sc.items():
		rows = ', '.join(sorted(set(v['rows'])))
		if v.get('out') and v['kind'] != 'missing':
			continue
		if v['kind'] == 'missing':
			if i in wt and wt[i][2] == ' ':
				text = wt[i][3]
				if LOOKISH.search(text[:200]) or i.startswith('CQ-'):
					own.append(i)
					why[i] = ('owner', 'no batch row; writeup test reads as a look (%s:%d)' % (wt[i][0], wt[i][1]), rows)
				else:
					dfr.append(i)
					why[i] = ('deferred', 'no batch row; open writeup test (%s:%d) needs a server row written' % (wt[i][0], wt[i][1]), rows)
			elif i.startswith('CQ-'):
				own.append(i)
				why[i] = ('owner', 'client id named by the row, no batch row (look)', rows)
			continue
		need, lv, ld, ref = v['need'], v['last_verdict'], v['last_day'], v.get('ref_day', '')
		if i in extra:
			dfr.append(i)
			why[i] = ('deferred', extra[i], rows)
			continue
		if v['kind'] == 'draft':
			dfr.append(i)
			why[i] = ('deferred', 'draft row (no steps): write the steps first', rows)
			continue
		if v['kind'] == 'owner' or lv == 'OWNER':
			own.append(i)
			why[i] = ('owner', '@owner row' if v['kind'] == 'owner' else 'newest verdict OWNER (%s)' % v['last'], rows)
			continue
		side = srv if v['kind'] == 'server' else cli
		changed = bool(ref) and ref > ld
		if need == 'never':
			reason = 'never run'
		elif need == 'stale':
			reason = 'stale: PASS %s, change %s (%d days)' % (v['last_pass'][:10], ref, days(v['last_pass'][:10], ref))
		elif lv == 'FAIL':
			if not changed:
				dfr.append(i)
				why[i] = ('deferred', 'FAIL %s, no code change since: waits on its product fix' % v['last'], rows)
				continue
			reason = 'FAIL %s, code changed %s' % (v['last'], ref)
		elif lv == 'LOOK':
			if not changed:
				dfr.append(i)
				why[i] = ('deferred', 'open LOOK %s, no change since: judge the existing log (scratch-judge), no rerun' % v['last'], rows)
				continue
			reason = 'open LOOK %s, code changed %s' % (v['last'], ref)
		elif lv == 'BATCH-FAULT':
			if i in fixed or bf.get(i) == 'bf_fixed':
				reason = 'BATCH-FAULT %s, row fixed since (%s)' % (v['last'], 'this pass, step E' if i in fixed else 'qlatest bf_fixed')
			else:
				dfr.append(i)
				why[i] = ('deferred', 'BATCH-FAULT %s, not fixed: rewrite first (deferred_fixes.md or a rewrite pass)' % v['last'], rows)
				continue
		elif lv in RUN_AGAIN:
			reason = '%s %s: run again' % (lv, v['last'])
		else:
			reason = 'newest verdict %s %s' % (lv, v['last'])
		rank = (0 if v['built1218'] else 1 if need == 'notpass' else 2 if need == 'never' else 3,
				-days(v['last_pass'][:10], ref) if need == 'stale' else 0, i)
		side.append((rank, i, v))
		why[i] = ('server' if side is srv else 'client', reason, rows)
	srv.sort(key=lambda x: x[0])
	cli.sort(key=lambda x: x[0])
	# caps
	steps, total, s_keep, s_cut = set(), 0.0, [], []
	for rank, i, v in srv:
		key = (v['file'], v['section'])
		add = dur.get(i, 90) / 60 + (0 if key in steps else 4)
		if total + add > SERVER_CAP:
			s_cut.append(i)
			why[i] = ('cut', 'server cap (8 h): ' + why[i][1], why[i][2])
			continue
		total += add
		steps.add(key)
		s_keep.append((i, v))
	c_total, c_keep, c_cut = 0.0, [], []
	for rank, i, v in cli:
		add = max(1.75, dur.get(i, 0) / 60 + 0.5)
		if c_total + add > CLIENT_CAP:
			c_cut.append(i)
			why[i] = ('cut', 'client cap (4 h): ' + why[i][1], why[i][2])
			continue
		c_total += add
		c_keep.append((i, v))
	hdr = lambda t: '# r1219 %s (scratch_run_2026-12-18.md section 10); TODO rows after the id; reasons in why.csv\n' % t
	(RUN / 'ids_server.txt').write_text(hdr('server ids, most valuable first, about %.1f h' % (total / 60)) + ''.join(
		'%s  # %s\n' % (i, why[i][1][:90]) for i, v in s_keep))
	(RUN / 'ids_client.txt').write_text(hdr('client ids, most valuable first, about %.1f h' % (c_total / 60)) + ''.join(
		'%s  # %s\n' % (i, why[i][1][:90]) for i, v in c_keep))
	(RUN / 'ids_owner.txt').write_text(hdr('owner-eye ids (no run: the owner looks)') + ''.join(
		'%s  # %s; %s\n' % (i, why[i][1], why[i][2]) for i in sorted(own)))
	(RUN / 'ids_deferred.txt').write_text(hdr('deferred ids, with the reason') + ''.join(
		'%s  # %s\n' % (i, why[i][1]) for i in sorted(dfr)))
	(RUN / 'ids_cut.txt').write_text(hdr('ids past the caps (server 8 h, client 4 h): next pass') + ''.join(
		'%s  # %s\n' % (i, why[i][1]) for i in s_cut + c_cut))
	with open(RUN / 'why.csv', 'w', newline='', encoding='utf-8') as fh:
		w = csv.writer(fh)
		w.writerow(['id', 'list', 'why', 'todo_rows', 'file', 'last_verdict', 'last_pass', 'change_day'])
		for i in sorted(why):
			v = sc[i]
			w.writerow([i, why[i][0], why[i][1], why[i][2], v.get('file', ''), v.get('last', ''), v.get('last_pass', ''),
						v.get('ref_day', '')])
	byf = {}
	for i, v in c_keep:
		byf.setdefault(v['file'], []).append(i)
	out, pair = [], []
	for f, ids in sorted(byf.items(), key=lambda kv: sum(dur.get(i, 90) for i in kv[1])):
		for k in range(0, len(ids), 8):
			(pair if any(p in f for p in PAIR) else out).append('%s %s' % (f, ','.join(ids[k:k + 8])))
	(RUN / 'client_list.txt').write_text('\n'.join(out) + '\n')
	(RUN / 'client_pair_list.txt').write_text('\n'.join(pair) + ('\n' if pair else ''))
	for f in ('ids_server.txt', 'ids_client.txt', 'ids_owner.txt', 'ids_deferred.txt', 'ids_cut.txt', 'why.csv',
			  'client_list.txt', 'client_pair_list.txt'):
		shutil.copy(RUN / f, HERE / f)
	print('server %d (%.1f h), client %d (%.1f h, %d lines + %d pair), owner %d, deferred %d, cut %d server + %d client' % (
		len(s_keep), total / 60, len(c_keep), c_total / 60, len(out), len(pair), len(own), len(dfr), len(s_cut), len(c_cut)))


if __name__ == '__main__':
	main()
