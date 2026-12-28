#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Check-ins for a `qrun.py drive` run by a systemd user timer, so no agent has to poll (skill scratch-test, B3).

    scratch_timer.py start RUN [--every MIN=5] [--stall MIN=10] [--no-trim]
                                          start the timer scratch-check-RUN (survives the session, not a reboot)
    scratch_timer.py wait RUN [--until N] block until something needs the runner, print it, exit. Run it as ONE
                                          background task: no model turn is used until it returns. Events that came
                                          while nobody waited are delivered at once.
    scratch_timer.py status [RUN]         last check-in of the run; without RUN the active timers
    scratch_timer.py stop RUN             stop the timer
    scratch_timer.py check RUN            one check-in (what the timer runs)

Each check-in runs drive_watch.py once, checks memory, swap, load and disk, trims finished steps (qtrim.py; off with
--no-trim), writes perf/runs/RUN/checkin/status.json and appends to checkin/events.log only when there is an event:
  FINISHED, DRIVER-DEAD   the drive ended or its driver is gone (the timer then stops itself)
  STALL                   no interaction for --stall minutes; again at every further --stall minutes
  ORPHAN-JVM              a game JVM is up for --stall minutes with no step running
  RESOURCES               memory, swap, load or disk over its limit at two reads 30 s apart
  CHECK-FAILED            the check itself failed
`wait` adds BATCH n/N (--until steps finished) and TIMER-DEAD (no check-in for three intervals). Never kills a game.
"""
import argparse
import json
import os
import shutil
import subprocess
import sys
import time
from pathlib import Path

HERE = Path(__file__).resolve().parent
INST = HERE.parents[1]
FIN = ('done', 'failed', 'incomplete', 'stopped')


def unit(run):
	return 'scratch-check-' + run


def load(p, default):
	try:
		return json.loads(p.read_text())
	except (OSError, ValueError):
		return default


def save(p, data):
	tmp = p.with_suffix('.tmp')
	tmp.write_text(json.dumps(data, indent=1))
	tmp.replace(p)


def resources():
	m = {l.split(':')[0]: int(l.split()[1]) / 1024 for l in open('/proc/meminfo')}
	over = []
	if m['MemAvailable'] < 1000:
		over.append('mem %d MB' % m['MemAvailable'])
	if m['SwapTotal'] - m['SwapFree'] > 11000:
		over.append('swap %d MB' % (m['SwapTotal'] - m['SwapFree']))
	if os.getloadavg()[0] > 20:
		over.append('load %.0f' % os.getloadavg()[0])
	free = shutil.disk_usage(INST).free / 1e9
	if free < 7:
		over.append('disk %.1f GB' % free)
	return ' '.join(over)


def steps_of(run):
	st = load(INST / 'perf/runs' / run / 'drive/state.json', {})
	steps = st.get('steps', [])
	return steps, sum(s['status'] in FIN for s in steps), [i for i, s in enumerate(steps) if s['status'] == 'running']


def watch(run, stall):
	"""(first line, full text) of one drive_watch.py pass; TIMEOUT means nothing to report."""
	try:
		r = subprocess.run([sys.executable, str(HERE / 'drive_watch.py'), run, '--max', '0', '--every', '1', '--stall',
							str(stall)], capture_output=True, text=True, timeout=60)
	except subprocess.TimeoutExpired:
		return 'CHECK-FAILED no readable drive state', ''
	txt = r.stdout.strip()
	if r.returncode or not txt:
		return 'CHECK-FAILED drive_watch.py: ' + (r.stderr.strip().splitlines() or ['no output'])[-1], ''
	return txt.splitlines()[0], txt


def check(run, stall, trim):
	d = INST / 'perf/runs' / run / 'checkin'
	d.mkdir(parents=True, exist_ok=True)
	old = load(d / 'status.json', {})
	head, text = watch(run, stall)
	_, fin, running = steps_of(run)
	kind, now, events = head.split()[0], time.time(), []
	key = ''
	if kind == 'STALL':
		key = 'STALL %s %d' % (running, int(float(head.split()[1])) // max(1, int(stall)))
	elif kind != 'TIMEOUT':
		key = head
	if key and key != old.get('key'):
		events.append(text or head)
	orphan = old.get('orphan')
	if kind == 'TIMEOUT' and not running:
		jv = subprocess.run(['bash', str(HERE / 'game_jvms.sh')], capture_output=True, text=True).stdout.strip()
		orphan = (orphan or now) if jv else None
		if orphan and now - orphan >= stall * 60:
			events.append('ORPHAN-JVM no step running, JVMs: ' + jv)
			orphan = now
	else:
		orphan = None
	hot = resources()
	if hot:
		time.sleep(30)
		hot = resources()
	if hot and not old.get('hot'):
		events.append('RESOURCES ' + hot)
	if events:
		with open(d / 'events.log', 'a') as f:
			for e in events:
				f.write(json.dumps({'time': time.strftime('%Y-%m-%d %H:%M'), 'event': e}) + '\n')
	save(d / 'status.json', {'time': time.strftime('%Y-%m-%d %H:%M'), 'epoch': now, 'result': 'ok' if kind == 'TIMEOUT' else head,
							'finished': fin, 'key': key, 'orphan': orphan, 'hot': hot})
	if kind in ('FINISHED', 'DRIVER-DEAD'):
		subprocess.run(['systemctl', '--user', 'stop', unit(run) + '.timer'], capture_output=True)
	elif trim:
		subprocess.run([sys.executable, str(HERE / 'qtrim.py'), run, '--apply'], capture_output=True)


def wait(run, until):
	d = INST / 'perf/runs' / run / 'checkin'
	seen, log, begun = d / 'seen', d / 'events.log', time.time()
	while True:
		lines = log.read_text().splitlines() if log.exists() else []
		n = int(seen.read_text()) if seen.exists() else 0
		if len(lines) > n:
			seen.write_text(str(len(lines)))
			for l in lines[n:]:
				e = json.loads(l)
				print('EVENT %s %s' % (e['time'], e['event']))
			return
		steps, fin, _ = steps_of(run)
		if until and fin >= until:
			print('BATCH %d/%d' % (fin, len(steps)))
			return
		st = load(d / 'status.json', {})
		every = load(d / 'timer.json', {}).get('every', 5)
		if time.time() - max(begun, st.get('epoch', 0)) > every * 180 + 120:
			print('TIMER-DEAD last check-in %s: scratch_timer.py start %s' % (st.get('time', 'never'), run))
			return
		time.sleep(10)


def start(run, every, stall, trim):
	if not (INST / 'perf/runs' / run / 'drive/state.json').exists():
		sys.exit('no drive state for ' + run)
	d = INST / 'perf/runs' / run / 'checkin'
	d.mkdir(exist_ok=True)
	(d / 'status.json').unlink(missing_ok=True)
	save(d / 'timer.json', {'every': every, 'stall': stall})
	subprocess.run(['systemctl', '--user', 'stop', unit(run) + '.timer'], capture_output=True)
	cmd = ['systemd-run', '--user', '--unit=' + unit(run), '--collect', '--on-active=5s', '--on-unit-active=%gmin' % every,
		   '--timer-property=AccuracySec=5s', '--working-directory=' + str(INST), '--setenv=PATH=' + os.environ['PATH'],
		   sys.executable, str(HERE / 'scratch_timer.py'), 'check', run, '--stall', str(stall)]
	sys.exit(subprocess.run(cmd + ([] if trim else ['--no-trim'])).returncode)


def main():
	ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
	ap.add_argument('what', choices=['start', 'wait', 'status', 'stop', 'check'])
	ap.add_argument('run', nargs='?')
	ap.add_argument('--every', type=float, default=5)
	ap.add_argument('--stall', type=float, default=10)
	ap.add_argument('--until', type=int, default=0)
	ap.add_argument('--no-trim', action='store_true')
	a = ap.parse_args()
	if a.what == 'status' and not a.run:
		sys.exit(subprocess.run(['systemctl', '--user', 'list-timers', 'scratch-check-*', '--no-pager']).returncode)
	if not a.run:
		ap.error('RUN is needed')
	if a.what == 'start':
		start(a.run, a.every, a.stall, not a.no_trim)
	elif a.what == 'wait':
		wait(a.run, a.until)
	elif a.what == 'check':
		check(a.run, a.stall, not a.no_trim)
	elif a.what == 'stop':
		sys.exit(subprocess.run(['systemctl', '--user', 'stop', unit(a.run) + '.timer']).returncode)
	else:
		print(json.dumps(load(INST / 'perf/runs' / a.run / 'checkin/status.json', {'result': 'no check-in yet'}), indent=1))


if __name__ == '__main__':
	main()
