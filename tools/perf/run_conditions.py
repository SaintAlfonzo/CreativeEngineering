#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Run conditions next to a recording: a sidecar <recording>.cond.json that perf_report.py shows in the report header.

    python3 tools/perf/run_conditions.py <recording.cond.json> <game pid> start|end

`tools/perf/sp.sh wait` calls it when it starts the recording and again after the game exits. Each call adds one
snapshot under its phase: render and simulation distance from options.txt, RAM and swap from /proc/meminfo, and the
other java processes running a game (pids only, found by working folder; a command line is never read: the
client's holds its login token).
"""
import json
import os
import sys
import time

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
OPTION_KEYS = ('renderDistance', 'simulationDistance', 'maxFps', 'graphicsMode', 'enableVsync')


def options(root):
	out = {}
	path = os.path.join(root, 'options.txt')
	try:
		with open(path, encoding='utf8', errors='replace') as fh:
			for line in fh:
				k, _, v = line.strip().partition(':')
				if k in OPTION_KEYS:
					out[k] = v
		out['options_mtime'] = int(os.path.getmtime(path))
	except OSError:
		pass
	return out


def meminfo():
	out = {}
	try:
		with open('/proc/meminfo') as fh:
			for line in fh:
				k, _, v = line.partition(':')
				if k in ('MemTotal', 'MemAvailable', 'SwapTotal', 'SwapFree'):
					out[k] = int(v.split()[0]) * 1024
	except OSError:
		pass
	if 'SwapTotal' in out and 'SwapFree' in out:
		out['SwapUsed'] = out['SwapTotal'] - out['SwapFree']
	return out


def game_jvms(own_pid):
	"""Other java processes whose working folder holds a mods/ folder: a game or server. Pids only."""
	others = []
	for p in os.listdir('/proc'):
		if not p.isdigit() or p == str(own_pid):
			continue
		try:
			with open('/proc/%s/comm' % p) as fh:
				if fh.read().strip() != 'java':
					continue
			cwd = os.readlink('/proc/%s/cwd' % p)
		except OSError:
			continue
		if os.path.isdir(os.path.join(cwd, 'mods')):
			others.append(int(p))
	return sorted(others)


def snapshot(own_pid, root=ROOT):
	snap = {'time': time.strftime('%Y-%m-%d %H:%M:%S'), 'epoch_ms': int(time.time() * 1000), 'pid': own_pid}
	snap.update(options(root))
	snap['memory'] = meminfo()
	snap['other_game_jvms'] = game_jvms(own_pid)
	try:
		snap['load_avg'] = list(os.getloadavg())
	except OSError:
		pass
	return snap


def main():
	if len(sys.argv) != 4 or sys.argv[3] not in ('start', 'end'):
		sys.exit(__doc__.split('\n\n')[1])
	path, pid, phase = sys.argv[1], int(sys.argv[2]), sys.argv[3]
	data = {}
	if os.path.exists(path):
		with open(path, encoding='utf8') as fh:
			data = json.load(fh)
	data[phase] = snapshot(pid)
	with open(path, 'w', encoding='utf8') as fh:
		json.dump(data, fh, indent=1)


if __name__ == '__main__':
	main()
