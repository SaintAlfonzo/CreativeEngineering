#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Trim the finished steps of a running drive, which qclean.py skips (skill scratch-test, "Disk space and cleanup").

    qtrim.py RUN [RUN ...] [--apply]      dry run without --apply

Only steps with status done, and never the two newest started steps. For each:
  always      srv/kubejs/exported files byte-identical to the instance's own kubejs/exported (no data lost)
  if all PASS (a FAIL or HARNESS step keeps its srv/ as evidence) the rest of srv/ by qclean --old's rules: logs/, crash-reports/, top-level
              files, changed exported files and unrecorded srv/perf stay
Same protections as qclean.py (live JVM folder, OUT named by path in a tool). Log: perf/cleanup/<time>_trim.csv.
"""
import csv
import datetime
import filecmp
import json
import os
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import qclean  # noqa: E402


def main():
	apply = '--apply' in sys.argv
	cl = qclean.Cleaner(str(HERE.parent.parent), 'old')
	inst = cl.root / 'kubejs/exported'
	recorded, rows = cl.recorded_steps(), []
	for run in [a for a in sys.argv[1:] if not a.startswith('--')]:
		state = cl.perf / 'runs' / run / 'drive/state.json'
		steps = json.loads(state.read_text())['steps'] if state.exists() else []
		started = sorted((s for s in steps if s.get('started')), key=lambda s: s['started'])
		for st in started[:-2]:
			out = Path(st.get('out') or '')
			srv = out / 'srv'
			if st.get('status') != 'done' or not st.get('out') or not srv.is_dir() or cl.is_live(srv) or (run, out.name) in cl.refs:
				continue
			exp = srv / 'kubejs/exported'
			if exp.is_dir() and not exp.is_symlink() and not (srv / 'kubejs').is_symlink():
				for d, _, fs in os.walk(exp):
					for f in fs:
						p = Path(d) / f
						o = inst / p.relative_to(exp)
						if not p.is_symlink() and o.is_file() and not os.path.samefile(p, o) and filecmp.cmp(p, o, shallow=False):
							rows.append((p, qclean.size(p), 'same as the instance copy'))
			res = Path(st.get('res') or str(out) + '_res') / 'verdicts'
			vs = [json.loads(f.read_text()).get('verdict') for f in res.glob('*.json')]
			if vs and all(v == 'PASS' for v in vs):
				keep = set(qclean.SRV_KEEP) | {'kubejs/exported'}
				if (run, out.name) not in recorded:
					keep.add('perf')
				cl.cands = []
				cl.add_srv(srv, 'step finished and judged', keep, None)
				rows += [(c[1], qclean.size(c[1]), c[2]) for c in cl.cands]
	print('%d paths, %.2f GB, %s' % (len(rows), sum(r[1] for r in rows) / 1e9, 'deleting' if apply else 'dry run'))
	if not apply or not rows:
		return
	log = cl.perf / 'cleanup' / (datetime.datetime.now().strftime('%Y-%m-%d_%H%M') + '_trim.csv')
	log.parent.mkdir(exist_ok=True)
	with open(log, 'w', newline='') as f:
		w = csv.writer(f)
		w.writerow(['path', 'bytes', 'reason'])
		for p, b, why in rows:
			qclean.remove(p)
			w.writerow([os.path.relpath(p, cl.root), b, why])
	print('free now %.1f GB' % qclean.free_gb(cl.root))


if __name__ == '__main__':
	main()
