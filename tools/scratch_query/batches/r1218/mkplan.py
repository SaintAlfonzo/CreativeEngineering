#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1218: split perf/runs/r1218/server_all.plan.json (qrerun.py output) into drive plans, steps cheapest first.

    python3 tools/scratch_query/batches/r1218/mkplan.py

A step is one (phase, file, section, group); its cost is 4 min boot + the median earlier wall time of its rows
(perf verdicts), or the row writer's estimate for rows new in r1218. Server steps go cheapest first into
server_1 / server_2 (split at half the step count), then worldgen, then long. Writes perf/runs/r1218/
server_1.plan.json, server_2.plan.json, worldgen.plan.json, long.plan.json and steps.csv; ids in ids_deferred.txt are left out.
"""
import csv
import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
INST = HERE.parents[3]
sys.path.insert(0, str(HERE.parent.parent))
import qbacklog  # noqa: E402
import qrows  # noqa: E402

RUN = INST / 'perf/runs/r1218'
NEW_MIN = {'CSW-217': 4, 'CSW-225': 1, 'CSW-226': 4, 'CSW-227': 6, 'CSW-67': 6, 'CSW-228': 6, 'CSW-229': 3,
		   'CSW-231': 8, 'CSW-235': 8, 'CSW-230': 5, 'CSW-237': 25, 'CSW-238': 15, 'CSW-240': 25, 'CSW-242': 10,
		   'CWG-17': 15, 'FBB-39': 20, 'LOOT-15': 3, 'LOOT-16': 3, 'SRM-39': 3, 'EF-35': 7, 'EF-37': 5,
		   'EF-42': 3, 'PETS-05': 1, 'VBV-05': 1}


def main():
	defer = {l.split()[0] for l in open(RUN / 'ids_deferred.txt') if l.strip() and not l.startswith('#')}
	plan = [x for x in json.load(open(RUN / 'server_all.plan.json')) if x['id'] not in defer]
	dur = qbacklog.durations()
	groups = {}
	for x in plan:
		f = qrows.load(INST / x['file'])
		g = 'A'
		for sec in f['sections']:
			if sec['key'] == x['section']:
				for kind, r in sec['items']:
					if kind == 'row' and r['id'].split()[0] == x['id']:
						g = (qrows.effective(sec, r).get('group') or 'A').strip()[:1].upper()
		groups.setdefault((x['phase'], x['file'], x['section'], g), []).append(x)
	cost = lambda k: 4 + sum(NEW_MIN.get(x['id'], dur.get(x['id'], 90) / 60) for x in groups[k])
	srv = sorted((k for k in groups if k[0] == 'server'), key=lambda k: (cost(k), k[1]))
	half = (len(srv) + 1) // 2
	parts = {'server_1': srv[:half], 'server_2': srv[half:],
			 'worldgen': sorted((k for k in groups if k[0] == 'worldgen'), key=cost),
			 'long': sorted((k for k in groups if k[0] not in ('server', 'worldgen')), key=cost)}
	with open(RUN / 'steps.csv', 'w', newline='', encoding='utf-8') as fh:
		w = csv.writer(fh)
		w.writerow(['plan', 'step', 'phase', 'file', 'section', 'group', 'ids', 'est_min'])
		for name, keys in parts.items():
			out = [x for k in keys for x in groups[k]]
			json.dump(out, open(RUN / ('%s.plan.json' % name), 'w'), indent=1)
			for n, k in enumerate(keys, 1):
				w.writerow([name, n, k[0], k[1], k[2], k[3], ' '.join(x['id'] for x in groups[k]), round(cost(k))])
			print('%s: %d steps, %d rows, about %.1f h' % (name, len(keys), len(out), sum(cost(k) for k in keys) / 60))


if __name__ == '__main__':
	main()
