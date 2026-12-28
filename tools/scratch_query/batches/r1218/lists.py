#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1218: perf/runs/r1218/scope.json (scope.py) -> id lists, client lists and the row map.

    python3 tools/scratch_query/batches/r1218/scope.py && python3 tools/scratch_query/batches/r1218/lists.py
    then: qrerun.py perf/runs/r1218/ids_server.txt --out perf/runs/r1218/server_all.plan.json; mkplan.py

Writes perf/runs/r1218/: cls.json, ids_server.txt (cheapest first), ids_client.txt, ids_owner.txt (owner rows and
writeup tests with no batch row), client_list.txt and client_pair_list.txt (client_chunks.py / qrun.py pair lines,
CQ-SH-03b first and alone), row_map.csv; and copies them to tools/scratch_query/batches/r1218/.
ids_deferred.txt is hand-kept and read here.
"""
import collections
import csv
import json
import shutil
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
INST = HERE.parents[3]
sys.path.insert(0, str(HERE.parent.parent))
sys.path.insert(0, str(HERE))
import qbacklog  # noqa: E402
import scope  # noqa: E402

RUN = INST / 'perf/runs/r1218'
PAIR = ('client_pair', 'rejoin', 'C3_pair')
FIRST = 'CQ-SH-03b'   # five-reload row: alone and first on a fresh client (generators-and-tests #81)


def main():
	sc = json.load(open(RUN / 'scope.json'))
	wt = scope.writeup_tests()
	lib, dur = qbacklog.library(), qbacklog.durations()
	defer = {l.split()[0] for l in open(RUN / 'ids_deferred.txt') if l.strip() and not l.startswith('#')}
	srv, cli, own, need = (collections.defaultdict(set) for _ in range(4))
	close, skipped = collections.defaultdict(list), set()
	for x in sc:
		if not (x['s_open'] or x['c_open']):
			continue
		ids = x['ids']
		s = [i for i, v in ids.items() if v['kind'] == 'server' and i not in defer]
		c = [i for i, v in ids.items() if v['kind'] == 'client']
		m = [i for i, v in ids.items() if v['kind'] == 'missing' and ((i in wt and wt[i][2] == ' ') or (i.startswith('CQ-') and x['c_open']))]
		if x['s_open']:
			op = [i for i in s if not ids[i]['passed_after']]
			skipped |= {i for i in s if ids[i]['passed_after']}
			for i in op:
				srv[i].add(x['row'])
			if s and not op and not [i for i in m if 'client' not in wt[i][3][:60].lower()]:
				close[x['row']].append('S')
		if x['c_open']:
			op = [i for i in c if not ids[i]['passed_after']]
			for i in op:
				cli[i].add(x['row'])
			if c and not op:
				close[x['row']].append('C')
		for i, v in ids.items():
			if v['kind'] == 'owner':
				own[i].add(x['row'])
		for i in m:
			need[i].add(x['row'])
	skipped -= set(srv)
	json.dump({'srv': {k: sorted(v) for k, v in srv.items()}, 'cli': {k: sorted(v) for k, v in cli.items()},
			   'own': {k: sorted(v) for k, v in own.items()}, 'need': {k: sorted(v) for k, v in need.items()},
			   'close': sorted(close.items()), 'skipped': sorted(skipped)}, open(RUN / 'cls.json', 'w'), indent=1)
	cost = lambda i: (dur.get(i, 90), i)
	(RUN / 'ids_server.txt').write_text('# r1218 server ids, cheapest first; TODO rows after the id\n' + ''.join(
		'%s  # %s\n' % (i, ', '.join(sorted(srv[i]))) for i in sorted(srv, key=cost)))
	(RUN / 'ids_client.txt').write_text('# r1218 client ids, cheapest first; TODO rows after the id\n' + ''.join(
		'%s  # %s\n' % (i, ', '.join(sorted(cli[i]))) for i in sorted(cli, key=cost)))
	lines = ['# r1218 owner ids: @owner rows, and writeup tests with no batch row that need the owner\'s eyes, a real '
			 'player or a JEI / tooltip look']
	lines += ['%s  # @owner row; %s' % (i, ', '.join(sorted(r))) for i, r in sorted(own.items())]
	lines += [('%s  # no batch row, look (%s:%d); %s' % (i, wt[i][0], wt[i][1], ', '.join(sorted(r))) if i in wt else
			   '%s  # client id named by the row, no batch row (look); %s' % (i, ', '.join(sorted(r))))
			  for i, r in sorted(need.items())]
	(RUN / 'ids_owner.txt').write_text('\n'.join(lines) + '\n')
	byf = {}
	for i in sorted(cli, key=cost):
		byf.setdefault(str(Path(lib[i][0]).relative_to(INST)), []).append(i)
	out, pair = [], []
	for f, v in sorted(byf.items(), key=lambda kv: sum(dur.get(i, 90) for i in kv[1])):
		if FIRST in v:
			v.remove(FIRST)
			out.insert(0, '%s %s' % (f, FIRST))
		for k in range(0, len(v), 8):
			(pair if any(p in f for p in PAIR) else out).append('%s %s' % (f, ','.join(v[k:k + 8])))
	(RUN / 'client_list.txt').write_text('\n'.join(out) + '\n')
	(RUN / 'client_pair_list.txt').write_text('\n'.join(pair) + '\n')
	with open(RUN / 'row_map.csv', 'w', newline='', encoding='utf-8') as fh:
		w = csv.writer(fh)
		w.writerow(['todo_row', 'plan', 'tests', 'run_server', 'run_client', 'owner', 'deferred', 'passed_skip', 'note'])
		for x in sorted(sc, key=lambda x: (x['plan'], x['row'])):
			if not (x['s_open'] or x['c_open']):
				continue
			ids = x['ids']
			s = sorted(i for i in ids if x['row'] in srv.get(i, ()))
			c = sorted(i for i in ids if x['row'] in cli.get(i, ()))
			o = sorted(i for i in ids if x['row'] in own.get(i, ()) or x['row'] in need.get(i, ()))
			d = sorted(i for i in ids if i in defer)
			ps = sorted(i for i, v in ids.items() if v.get('passed_after') and i not in s and i not in c)
			note = []
			if close.get(x['row']):
				note.append('tier can close: ' + ' '.join(close[x['row']]))
			if not (s or c or o or d or ps):
				note.append('no test id found')
			if x['legacy']:
				note.append('tests field without a tier letter, read as S and C')
			w.writerow([x['row'], x['plan'], x['tests'], ' '.join(s), ' '.join(c), ' '.join(o), ' '.join(d),
						' '.join(ps), '; '.join(note)])
	for f in ('ids_server.txt', 'ids_client.txt', 'ids_owner.txt', 'ids_deferred.txt', 'client_list.txt',
			  'client_pair_list.txt', 'row_map.csv'):
		shutil.copy(RUN / f, HERE / f)
	rows = [x for x in sc if x['s_open'] or x['c_open']]
	print('%d rows in scope, %d with an open S or C tier; ids: server %d, client %d, owner %d, deferred %d, '
		  'skipped as passed %d; tier can close on %d rows; no test id on %d rows' % (
			  len(sc), len(rows), len(srv), len(cli), len(lines) - 1, len(defer), len(skipped), len(close),
			  sum(1 for x in rows if not x['ids'])))


if __name__ == '__main__':
	main()
