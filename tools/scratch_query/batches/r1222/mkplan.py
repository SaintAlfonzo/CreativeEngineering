#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1222: split perf/runs/r1222/server_all.plan.json (qrerun.py output) into drive plans of at most about 4 h.

    python3 tools/scratch_query/batches/r1222/mkplan.py [--max-min 240]

A step is one (phase, file, section, world group); its cost is 4 min boot + the median earlier wall time of its rows
(perf verdicts, 90 s unknown). Server-phase steps go cheapest first and are packed in order into server_1,
server_2, ... (a new plan when the next step would pass --max-min); worldgen steps follow in worldgen_N plans, then
every other phase (long) in long_N. Writes perf/runs/r1222/<name>.plan.json and steps.csv (plan, step, phase, file,
section, group, ids, est_min). Ids in ids_deferred.txt (when present) are left out. Copy of batches/r1219/mkplan.py.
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

RUN = INST / 'perf/runs/r1222'


def main(argv):
	cap = float(argv[argv.index('--max-min') + 1]) if '--max-min' in argv else 240
	defer = {l.split()[0] for l in open(RUN / 'ids_deferred.txt') if l.strip() and not l.startswith('#')} if (RUN / 'ids_deferred.txt').exists() else set()
	plan = [x for x in json.load(open(RUN / 'server_all.plan.json')) if x['id'] not in defer]
	dur = qbacklog.durations()
	groups, loaded = {}, {}
	for x in plan:
		if x['file'] not in loaded:
			loaded[x['file']] = qrows.load(INST / x['file'])
		g = 'A'
		for sec in loaded[x['file']]['sections']:
			if sec['key'] == x['section']:
				for kind, r in sec['items']:
					if kind == 'row' and r['id'].split()[0] == x['id']:
						g = (qrows.effective(sec, r).get('group') or 'A').strip()[:1].upper()
		groups.setdefault((x['phase'], x['file'], x['section'], g), []).append(x)
	cost = lambda k: 4 + sum(dur.get(x['id'], 90) / 60 for x in groups[k])
	kinds = [('server', lambda k: k[0] == 'server'), ('worldgen', lambda k: k[0] == 'worldgen'),
			 ('long', lambda k: k[0] not in ('server', 'worldgen'))]
	parts = []
	for name, test in kinds:
		keys = sorted((k for k in groups if test(k)), key=lambda k: (cost(k), k[1]))
		cur, tot, n = [], 0.0, 1
		for k in keys:
			if cur and tot + cost(k) > cap:
				parts.append(('%s_%d' % (name, n), cur))
				cur, tot, n = [], 0.0, n + 1
			cur.append(k)
			tot += cost(k)
		if cur:
			parts.append(('%s_%d' % (name, n), cur))
	with open(RUN / 'steps.csv', 'w', newline='', encoding='utf-8') as fh:
		w = csv.writer(fh)
		w.writerow(['plan', 'step', 'phase', 'file', 'section', 'group', 'ids', 'est_min'])
		for name, keys in parts:
			out = [x for k in keys for x in groups[k]]
			json.dump(out, open(RUN / ('%s.plan.json' % name), 'w'), indent=1)
			for n, k in enumerate(keys, 1):
				w.writerow([name, n, k[0], k[1], k[2], k[3], ' '.join(x['id'] for x in groups[k]), round(cost(k))])
			print('%s: %d steps, %d rows, about %.1f h' % (name, len(keys), len(out), sum(cost(k) for k in keys) / 60))


if __name__ == '__main__':
	main(sys.argv[1:])
