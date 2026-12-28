#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1219ff scope (plan_scratch_food_farming.md, second pass): rows tagged */*/food or */*/farming whose latest result
is NEVER (newest copy of each id, qfamily.latest_results()), minus the ids r1218 tests.

    python3 tools/scratch_query/batches/r1219ff/scope.py

Writes perf/runs/r1219ff/scope.json: per id its side, family, file, section, line, owner / draft / superseded flags,
whether its file loads in qrows (drivable) and whether r1218 runs it. lists.py turns it into the id lists.
"""
import json
import os
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
SQ = HERE.parent.parent
INST = SQ.parent.parent
sys.path.insert(0, str(SQ))
import qfamily  # noqa: E402
import qrows  # noqa: E402

RUN = INST / 'perf/runs/r1219ff'
R1218 = SQ / 'batches/r1218'


def ids_of(p):
	out = set()
	if Path(p).exists():
		for l in open(p):
			l = l.split('#', 1)[0].strip()
			if l:
				out.add(l.split()[0])
	return out


def main():
	RUN.mkdir(parents=True, exist_ok=True)
	rows = qfamily.newest(qfamily.batch_files())
	res = qfamily.latest_results()
	r1218 = ids_of(R1218 / 'ids_server.txt') | ids_of(R1218 / 'ids_client.txt')
	loads = {}
	out = []
	for rid, r in rows.items():
		m = r['meta']
		if not (qfamily.row_matches(m, '*/*/food') or qfamily.row_matches(m, '*/*/farming')):
			continue
		if rid in res:
			continue
		f = r['file']
		if f not in loads:
			try:
				qrows.load(Path(f))
				loads[f] = True
			except (SystemExit, ValueError):
				loads[f] = False
		out.append({'id': rid, 'family': m.get('family', ''), 'side': (m.get('family') or '/').split('/')[0],
					'file': os.path.relpath(f, INST), 'section': r.get('section'), 'line': r['line'],
					'title': r.get('title', ''), 'owner': str(m.get('owner', '')).strip().lower() in ('true', '1', 'yes'),
					'draft': bool(m.get('draft')), 'superseded': bool(m.get('superseded')),
					'drivable': loads[f], 'r1218': rid in r1218})
	json.dump(out, open(RUN / 'scope.json', 'w'), indent=1)
	print('%d never-run food/farming ids (%d server, %d client); old-format file %d; in r1218 %d; superseded %d, '
		  'draft %d, owner %d' % (len(out), sum(x['side'] == 'server' for x in out), sum(x['side'] == 'client' for x in out),
								 sum(not x['drivable'] for x in out), sum(x['r1218'] for x in out),
								 sum(x['superseded'] for x in out), sum(x['draft'] for x in out), sum(x['owner'] for x in out)))


if __name__ == '__main__':
	main()
