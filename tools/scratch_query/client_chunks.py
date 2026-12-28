#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Run a long client batch list over several short capture-client launches (r1215, 2026-12-15).

One capture client fills its 6 GB heap after about an hour with a few resource reloads (old generation 99 %, the driver
heartbeat stops, the rest of the list is lost). This starts a fresh client every --chunk lines, and again when a client dies.
    client_chunks.py LIST RESDIR [--chunk 12] [--from N] -- SERVE ARGS...
    LIST: lines `BATCH ID,ID,...` without reset lines; the r1210c reset batch is put before each one.
    SERVE ARGS: passed to run_captures.py serve. Keeps RUNNER.md's Updated line current. A line cut off by a client death
    is retried once on the next client, then skipped. Stops only the client it started. Log: RESDIR/chunks.log.
"""
import datetime
import os
import re
import signal
import subprocess
import sys
import time
from pathlib import Path

INST = Path(__file__).resolve().parents[2]
GAME = Path(os.path.expanduser('~/.cache/ce_capture/game'))
RESET = 'tools/scratch_query/batches/r1210c/reset.qb CQ-R1210C-RESET'


def alive(pid):
	try:
		os.kill(pid, 0)
		return 'State:\tZ' not in Path('/proc/%d/status' % pid).read_text()
	except OSError:
		return False


def main(argv):
	cut = argv.index('--')
	opts, serve = argv[:cut], argv[cut + 1:]
	chunk = int(opts[opts.index('--chunk') + 1]) if '--chunk' in opts else 12
	start = int(opts[opts.index('--from') + 1]) - 1 if '--from' in opts else 0
	lines = [l.strip() for l in open(opts[0]) if l.strip()]
	res = Path(opts[1])
	log = open(res / 'chunks.log', 'a')

	def say(s):
		log.write(datetime.datetime.now().strftime('%Y-%m-%d %H:%M ') + s + '\n')
		log.flush()

	def beat(phase):
		p = INST / 'feature_writeup/testing/RUNNER.md'
		s = p.read_text()
		s = re.sub(r'^Updated: .*$', 'Updated: ' + datetime.datetime.now().strftime('%Y-%m-%d %H:%M'), s, count=1, flags=re.M)
		p.write_text(re.sub(r'^Phase: .*$', 'Phase: ' + phase, s, count=1, flags=re.M))

	def stop(pid):
		subprocess.run([sys.executable, 'tools/client_capture/run_captures.py', 'stop'], cwd=INST, timeout=90,
					   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
		for sig in (None, signal.SIGTERM, signal.SIGKILL):
			if sig and alive(pid):
				os.kill(pid, sig)
			for _ in range(30):
				if not alive(pid):
					return
				time.sleep(1)

	def settle():
		"""Wait until the one-JVM guard lists nothing: a client that is exiting stays listed for some seconds."""
		for _ in range(60):
			if not subprocess.run(['bash', 'tools/scratch_query/game_jvms.sh'], cwd=INST, capture_output=True, text=True).stdout.strip():
				return
			time.sleep(1)

	i, launch, tries = start, 0, {}
	while i < len(lines):
		launch += 1
		settle()
		beat('client launch %d, batch %d of %d' % (launch, i + 1, len(lines)))
		with open(res / ('serve_c%d.log' % launch), 'w') as f:
			rc = subprocess.run([sys.executable, 'tools/client_capture/run_captures.py', 'serve', *serve], cwd=INST,
								stdout=f, stderr=subprocess.STDOUT).returncode
		if rc:
			say('launch %d failed rc=%d' % (launch, rc))
			if launch - len(lines) // chunk > 4:
				say('too many failed launches: stop')
				return 1
			time.sleep(20)
			continue
		pid = int((GAME / 'cdev_channel/pid').read_text())
		say('launch %d serving, pid %d' % (launch, pid))
		end = min(i + chunk, len(lines))
		while i < end:
			beat('client launch %d, batch %d of %d' % (launch, i + 1, len(lines)))
			say('batch %d start %s' % (i + 1, lines[i][:150]))
			tries[i] = tries.get(i, 0) + 1
			dead = False
			for l in (RESET, lines[i]):
				b, ids = l.split()
				stem = b.replace('tools/scratch_query/batches/', '').replace('/', '_')[:-3]
				out = subprocess.run([sys.executable, 'tools/scratch_query/qrun.py', 'client', str(GAME), b,
									  str(res / (stem + '_res')), '--rows', ids], cwd=INST, text=True,
									 stdout=subprocess.PIPE, stderr=subprocess.STDOUT).stdout
				if 'reset.qb' not in b:
					log.write(out)
					log.flush()
				dead = dead or not alive(pid) or 'not serving' in out or 'ABORT: capture driver' in out
				if dead:
					break
			if dead:
				say('client gone at batch %d (try %d)' % (i + 1, tries[i]))
				if tries[i] > 1:
					i += 1
				break
			i += 1
		stop(pid)
		say('launch %d stopped' % launch)
	say('all done')
	return 0


if __name__ == '__main__':
	sys.exit(main(sys.argv[1:]))
