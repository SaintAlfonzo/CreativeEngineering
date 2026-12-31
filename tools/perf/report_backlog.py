#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Write the missing reports of old perf recordings, then delete the raw recordings (feature_writeup/perf.md 14).

    report_backlog.py [--apply] [--runs-only] [--jobs N]      without --apply it lists the work;
                                     --runs-only leaves perf/sessions alone, --jobs writes N run reports at a time (default 1)

1. Closed sessions (not perf/sessions/CURRENT) with unprocessed recordings: session_report.py process + summary.
2. Recordings in perf/runs/<run>/<step>/srv/perf/exit/ (runs without a session):
   perf/reports/runs/<run>/<step>_<n>.html, .md and .summary.json.
A recording is deleted only after its own report exists; a failed one stays and is listed at the end. Steps of a live
run are skipped (qclean.py's rule). Before every parse it waits until no game JVM is up and no drive is running for
3 minutes (parsing loads the CPU a test server is measured on). Log: perf/cleanup/report_backlog.log.
Start it detached: systemd-run --user --unit=perf-backlog --collect nice -n 15 python3 tools/perf/report_backlog.py --apply
"""
import glob
import json
import os
import shutil
import subprocess
import sys
import time
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

INST = Path(__file__).resolve().parents[2]
sys.path[:0] = [str(INST / 'tools/scratch_query'), str(INST / 'tools/perf/session')]
import qclean  # noqa: E402
import session_report  # noqa: E402

LOG = INST / 'perf/cleanup/report_backlog.log'


def say(msg):
	line = time.strftime('%Y-%m-%d %H:%M ') + msg
	print(line, flush=True)
	with open(LOG, 'a') as f:
		f.write(line + '\n')


def busy():
	if subprocess.run(['bash', str(INST / 'tools/scratch_query/game_jvms.sh')], capture_output=True, text=True).stdout.strip():
		return True
	for s in glob.glob(str(INST / 'perf/runs/*/drive/state.json')):
		try:
			st = json.load(open(s))
		except ValueError:
			return True
		if st.get('status') == 'running' and st.get('pid') and os.path.exists('/proc/%d' % st['pid']):
			return True
	return False


def idle():
	"""Return at once when nothing runs; after the start or a busy spell only when it stayed quiet for 3 minutes."""
	need, told = (0 if idle.ready else 3), False
	quiet = 0
	while True:
		if busy():
			need, quiet = 3, 0
			if not told:
				say('waiting: a game server or a drive is running')
				told = True
		elif quiet >= need:
			idle.ready = True
			return
		else:
			quiet += 1
		time.sleep(60)


idle.ready = False


def main():
	apply, runs_only = '--apply' in sys.argv, '--runs-only' in sys.argv
	jobs = int(sys.argv[sys.argv.index('--jobs') + 1]) if '--jobs' in sys.argv else 1
	cur = INST / 'perf/sessions/CURRENT'
	cur = cur.read_text().strip() if cur.exists() else ''
	todo = []
	for d in sorted((INST / 'perf/sessions').iterdir()):
		if runs_only or not d.is_dir() or d.name == cur:
			continue
		n = sum(1 for b in (d / 'boots').glob('*') if not (b / 'ticks.tsv').exists() and (list(b.glob('*.jfr')) or (b / 'repo').is_dir()))
		if n:
			todo.append((d, n))
	cl = qclean.Cleaner(str(INST), 'old')
	recorded = cl.recorded_steps()
	recs = []
	for f in sorted((INST / 'perf/runs').glob('*/*/srv/perf/exit/*.jfr')):
		srv = f.parents[2]
		run, step = srv.parents[1].name, srv.parent.name
		if run.startswith(cur or '\0') or cl.is_live(srv) or (run, step) in recorded:
			continue
		recs.append((f, run, step))
	say('%d sessions (%d boots), %d run recordings (%.1f GB)' % (len(todo), sum(n for _, n in todo), len(recs), sum(f.stat().st_size for f, _, _ in recs) / 1e9))
	if not apply:
		for d, n in todo:
			print('  session %s: %d boots' % (d.name, n))
		return
	failed = []
	for d, n in todo:
		say('session %s: %d boots' % (d.name, n))
		session_report.process(str(d), True, idle)
		s = session_report.summarize(str(d))
		(d / 'summary.json').write_text(json.dumps(s, indent=1))
		session_report.write_md(str(d), s, None)
		left = [b.name for b in (d / 'boots').glob('*') if not (b / 'ticks.tsv').exists() and list(b.glob('*.jfr'))]
		failed += ['%s/%s' % (d.name, b) for b in left]

	def one(item):
		i, (f, run, step) = item
		if not f.exists():
			return
		idle()
		out = INST / 'perf/reports/runs' / run / ('%s_%d.html' % (step, i))
		out.parent.mkdir(parents=True, exist_ok=True)
		name = 'run_%s_%s_%d' % (run, step, i)
		r = subprocess.run([sys.executable, str(INST / 'tools/perf/perf_report.py'), str(f), '--include-startup', '--name', name,
							'--mods', str(INST / 'mods'), '--out', str(out)], capture_output=True, text=True)
		ok = r.returncode == 0 and out.exists() and out.with_suffix('.md').exists()
		shutil.rmtree(INST / 'perf/parsed' / name, ignore_errors=True)
		if ok:
			f.unlink()
		else:
			failed.append('%s/%s' % (run, step))
			say('FAILED %s/%s: %s' % (run, step, (r.stderr.strip().splitlines() or ['?'])[-1][:200]))
		if i % 25 == 24:
			say('%d/%d run recordings' % (i + 1, len(recs)))

	with ThreadPoolExecutor(jobs) as pool:
		list(pool.map(one, enumerate(recs)))
	say('finished; %d failed and kept: %s; free %.1f GB' % (len(failed), ' '.join(failed), qclean.free_gb(INST)))


if __name__ == '__main__':
	main()
