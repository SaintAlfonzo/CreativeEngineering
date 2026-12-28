#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Distant Horizons A/B on the capture client (performance-and-server #49, feature_writeup/perf.md section 21).

    dh_bench.py port OLD.toml GENERATED.toml OUT.toml   put OLD's values into a config file a newer jar generated;
                                                        prints every key that is gone, new or of another type
    dh_bench.py run RES --world-src DIR [--jar JAR] [--toml FILE] [--set KEY=VALUE]... [--cap SECS] [--quick]
                                                        one launch, one arm: RES/summary.json, samples.csv, fps.csv,
                                                        client.log, raw/ (frames); the played world stays in
                                                        ~/.cache/ce_capture/game/saves/dhbench_<RES name>

One launch does: teleport to unexplored land (cold view, until the stored terrain has not changed for 40 s, or --cap),
frame rate standing in 4 directions, a flight in 32-block steps, frame rate again, a full collection and the live heap.
Coverage is read from outside (rows of detail level 0 in the world's DistantHorizons.sqlite, 64 x 64 blocks each), so it
means the same for every version. Holds the one-JVM rule through run_captures.py; claim RUNNER.md first.
"""
import csv
import json
import os
import re
import shutil
import signal
import sqlite3
import statistics
import subprocess
import sys
import tempfile
import threading
import time

INST = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '../..'))
GAME = os.path.expanduser('~/.cache/ce_capture/game')
sys.path.insert(0, os.path.join(INST, 'tools/client_capture'))
SITE = (-6000, 170, -6000)
HZ = os.sysconf('SC_CLK_TCK')
SETTLE_S = 40


def toml_keys(path):
	"""[(section, key, raw value, line number)] of a night-config toml with one value per line."""
	out, sec = [], ''
	for n, line in enumerate(open(path, encoding='utf-8')):
		s = line.strip()
		if s.startswith('#') or not s:
			continue
		m = re.fullmatch(r'\[(.+)\]', s)
		if m:
			sec = m.group(1)
			continue
		k, eq, v = s.partition('=')
		if eq:
			out.append((sec, k.strip(), v.strip(), n))
	return out


def kind(v):
	return 'str' if v[:1] in '"\'' else 'bool' if v in ('true', 'false') else 'list' if v[:1] == '[' else 'num'


def port(old, gen, dst, sets=()):
	have = {(s, k): v for s, k, v, _ in toml_keys(old)}
	lines = open(gen, encoding='utf-8').read().split('\n')
	seen, sets = set(), dict(x.split('=', 1) for x in sets)
	for s, k, v, n in toml_keys(gen):
		want = have.get((s, k))
		seen.add((s, k))
		if k in sets:
			want = sets.pop(k)
		elif k == '_version' or want == v:
			continue
		elif want is None:
			print('new      [%s] %s = %s' % (s, k, v))
			continue
		elif kind(want) != kind(v):
			print('type     [%s] %s: old %s, new default %s (kept new)' % (s, k, want, v))
			continue
		print('carried  [%s] %s: %s -> %s' % (s, k, v, want))
		lines[n] = lines[n][:lines[n].index('=') + 1] + ' ' + want
	for (s, k), v in have.items():
		if (s, k) not in seen:
			print('gone     [%s] %s = %s' % (s, k, v))
	if sets:
		sys.exit('no such key: ' + ', '.join(sets))
	open(dst, 'w', encoding='utf-8').write('\n'.join(lines))


class Sampler(threading.Thread):
	def __init__(self, pid, world):
		super().__init__(daemon=True)
		self.pid, self.world, self.rows, self.on = pid, world, [], True

	def read(self):
		# Never open the live database: a second process on its WAL index killed the client (SIGBUS in the mod's SQLite,
		# r1227dh). Copy the main file and the WAL, read the copy; a copy torn by a write gives an error and no sample.
		n = mod = size = 0
		live = os.path.join(self.world, 'data', 'DistantHorizons.sqlite')
		if os.path.exists(live):
			with tempfile.TemporaryDirectory(prefix='dhbench_') as d:
				for x in ('', '-wal'):
					if os.path.exists(live + x):
						size += os.path.getsize(live + x)
						shutil.copyfile(live + x, os.path.join(d, 'c.sqlite' + x))
				try:
					c = sqlite3.connect(os.path.join(d, 'c.sqlite'))
					n, mod = c.execute('select count(*), coalesce(max(LastModifiedUnixDateTime),0) from FullData '
									   'where DetailLevel=0').fetchone()
					c.close()
				except sqlite3.Error:
					return None
		st = open('/proc/%d/stat' % self.pid).read().rsplit(')', 1)[1].split()
		rss = int(re.search(r'VmRSS:\s+(\d+)', open('/proc/%d/status' % self.pid).read()).group(1)) // 1024
		return (time.time(), n, mod, size, (int(st[11]) + int(st[12])) / HZ, rss)

	def run(self):
		while self.on:
			try:
				r = self.read()
			except (OSError, AttributeError):  # the client is gone
				return
			if r:
				self.rows.append(r)
			time.sleep(4)


def fps_lines():
	"""[(epoch-free index, fps)] from the KubeJS client log; the script logs one line per 20 client ticks."""
	p = os.path.join(GAME, 'logs/kubejs/client.log')
	txt = open(p, errors='replace').read() if os.path.exists(p) else ''
	return [int(x) for x in re.findall(r'\[perfeval\] fps (\d+)', txt)]


def stats(v):
	v = sorted(v)
	if not v:
		return None
	return {'n': len(v), 'median': statistics.median(v), 'p10': v[len(v) // 10], 'min': v[0]}


def heap(pid):
	subprocess.run(['jcmd', str(pid), 'GC.run'], stdout=subprocess.DEVNULL, timeout=120)
	time.sleep(3)
	out = subprocess.run(['jcmd', str(pid), 'GC.heap_info'], capture_output=True, text=True, timeout=60).stdout
	return sum(int(x) for x in re.findall(r'(?:heap|ZHeap)\s.*?used (\d+)K', out)) // 1024 or out[:300]


def run(a):
	import run_captures as rc
	from chan import Channel
	res = os.path.abspath(a.pop(0))
	os.makedirs(os.path.join(res, 'raw'), exist_ok=True)
	quick, cap = rc.flag(a, '--quick'), int(rc.opt(a, '--cap', '480'))
	src, jar, toml, sets = rc.opt(a, '--world-src'), rc.opt(a, '--jar'), rc.opt(a, '--toml'), rc.opts(a, '--set')
	name = 'dhbench_' + os.path.basename(res)
	shutil.rmtree(os.path.join(GAME, 'saves', name), ignore_errors=True)
	args = [sys.executable, 'tools/client_capture/run_captures.py', 'serve', '--xmx', '6G', '--dh', '--world', name,
			'--world-src', os.path.abspath(src), '--option', 'maxFps=260', '--option', 'renderDistance=8',
			'--option', 'simulationDistance=5', '--option', 'enableVsync=false',
			'--file', os.path.join(INST, 'tools/perf/eval/client_fps_log.js') + '=kubejs/client_scripts/zz_perfeval_fps.js']
	if toml:
		use = os.path.join(res, 'DistantHorizons_in.toml')
		shutil.copy(toml, use)
		if sets:
			port(toml, toml, use, sets)
		args += ['--file', use + '=config/DistantHorizons.toml']
	if jar:
		args += ['--jar', os.path.abspath(jar)]
	t0 = time.time()
	with open(os.path.join(res, 'serve.log'), 'w') as f:
		if subprocess.run(args, cwd=INST, stdout=f, stderr=subprocess.STDOUT).returncode:
			sys.exit('serve failed, see serve.log')
	pid = int(open(os.path.join(GAME, 'cdev_channel/pid')).read())
	ch = Channel(os.path.join(GAME, 'cdev_channel'))
	out = {'arm': os.path.basename(res), 'jar': os.path.basename(jar or 'pack jar'), 'set': sets,
		   'boot_s': round(time.time() - t0), 'phases': {}}
	world = os.path.join(GAME, 'saves', name)

	def do(rid, *steps, timeout=300):
		r = ch.request(rid, list(steps), timeout=timeout)
		if r.get('status') != 'ok':
			print('step failed', rid, r.get('error'))
		for f in r.get('files', []):
			shutil.copy(os.path.join(GAME, 'cdev_channel/raw', f), os.path.join(res, 'raw', f))
		return r

	def cmd(c):
		return {'cmd': c, 'allow_fail': True}

	def window(label, secs):
		n = len(fps_lines())
		time.sleep(secs)
		out['phases'][label] = stats(fps_lines()[n:])
	smp = Sampler(pid, world)
	try:
		smp.start()
		do('setup', cmd('gamemode spectator @s'), *[cmd('gamerule %s false' % g) for g in (
			'doDaylightCycle', 'doWeatherCycle', 'doMobSpawning')], cmd('time set noon'), cmd('weather clear'),
			{'wait': 100})
		before = None
		while not before:
			before = smp.read()
		out['rows_at_join'] = before[1]
		x, y, z = SITE
		start = time.time()
		do('cold', cmd('tp @s %d %d %d 45 15' % SITE), {'wait': 100})
		n_fps, last, shot = len(fps_lines()), (0, 0, time.time()), False
		while time.time() - start < cap:
			time.sleep(2)
			r = smp.rows[-1]
			if (r[1], r[2]) != last[:2]:
				last = (r[1], r[2], time.time())
			elif time.time() - last[2] > SETTLE_S and r[1] > before[1]:
				break
			if not shot and time.time() - start > 60:
				shot = True
				do('cold_60s', {'capture': {'name': 'cold_60s'}})
		rows = [r for r in smp.rows if r[0] >= start]
		base = before[1]
		out['cold'] = {
			'settled_s': round(last[2] - start) if time.time() - start < cap else None,
			'sections_at_s': {s: next((r[1] - base for r in reversed(rows) if r[0] - start <= s), 0)
							  for s in (15, 30, 60, 120, 240, 480)},
			'sections_end': rows[-1][1] - base, 'cpu_s': round(rows[-1][4] - before[4]),
			'wall_s': round(rows[-1][0] - start), 'fps': stats(fps_lines()[n_fps:]),
			'rss_max_mb': max(r[5] for r in rows), 'db_mb': round(rows[-1][3] / 1e6, 1)}
		for yaw in (45, 135, 225, 315):
			do('turn', cmd('tp @s %d %d %d %d 10' % (x, y, z, yaw)), {'wait': 40})
			window('still_%d' % yaw, 6 if quick else 15)
			do('still', {'capture': {'name': 'still_%d' % yaw}})
		n = len(fps_lines())
		for i in range(10 if quick else 45):
			do('fly', cmd('tp @s %d %d %d 270 10' % (x + 32 * (i + 1), y, z)), {'wait': 15})
		out['phases']['flight'] = stats(fps_lines()[n:])
		out['live_heap_mb'] = heap(pid)
		out['rows_end'] = smp.rows[-1][1]
	finally:
		smp.on = False
		with open(os.path.join(res, 'summary.json'), 'w') as f:
			json.dump(out, f, indent=1)
		with open(os.path.join(res, 'samples.csv'), 'w', newline='') as f:
			w = csv.writer(f)
			w.writerow(['epoch', 'sections', 'last_modified', 'db_bytes', 'cpu_s', 'rss_mb'])
			w.writerows(smp.rows)
		with open(os.path.join(res, 'fps.csv'), 'w', newline='') as f:
			w = csv.writer(f)
			w.writerow(['fps'])
			w.writerows([x] for x in fps_lines())
		try:
			ch.op('stop')
		except Exception as e:  # the client may be gone already
			print('stop:', e)
		for sig in (None, signal.SIGTERM, signal.SIGKILL):
			if sig and rc.alive(pid):
				os.kill(pid, sig)
			for _ in range(40):
				if not rc.alive(pid):
					break
				time.sleep(1)
		shutil.copy(os.path.join(GAME, 'logs/latest.log'), os.path.join(res, 'client.log'))
		shutil.copy(os.path.join(GAME, 'config/DistantHorizons.toml'), os.path.join(res, 'DistantHorizons_out.toml'))
	print(json.dumps(out, indent=1))


if __name__ == '__main__':
	what = sys.argv[1:2]
	if what == ['port'] and len(sys.argv) >= 5:
		port(*sys.argv[2:5])
	elif what == ['run'] and len(sys.argv) > 2:
		run(sys.argv[2:])
	else:
		sys.exit(__doc__)
