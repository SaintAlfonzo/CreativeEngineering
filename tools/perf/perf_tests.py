#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Offline tests for the perf report tools (feature_writeup/perf.md 3.7), run by tools/test_perf_report.sh.

1. report_md on a synthetic parse cache: top causes, a slow tick explained by GC and a slow entity, the missing-event
   reasons (old jar, off in the .jfc, hook never ran, deep level off), a T2-style event shown by the generic table, the
   loading timeline from a log, the drill-down, and that no log line with a token or a player name is quoted.
2. PerfParse.java on a real JFR recording of a tiny JVM started with a fake token argument: types.tsv and version are
   written, the token is in no output file.
"""
import json
import os
import shutil
import subprocess
import sys
import tempfile
import time
import types

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import perf_report as pr  # noqa: E402
import report_md  # noqa: E402

FAILS = []


def check(cond, what):
	print(('ok   ' if cond else 'FAIL ') + what)
	if not cond:
		FAILS.append(what)


SRV = 'Server thread'
ROOT_FRAMES = ['net.minecraft.server.MinecraftServer#tickServer', 'net.minecraft.server.MinecraftServer#runServer']
STACKS = {
	# leaf first
	0: ['com.example.modx.Brain#think', 'com.example.modx.Brain#tick', 'net.minecraft.server.level.ServerLevel#tickNonPassenger',
		'net.minecraft.server.level.ServerLevel#tick'] + ROOT_FRAMES,
	1: ['net.minecraft.commands.arguments.selector.EntitySelector#findEntities',
		'net.minecraft.server.ServerFunctionManager#tick'] + ROOT_FRAMES,
	2: ['net.minecraft.world.level.chunk.LevelChunk#getBlockState', 'net.minecraft.server.level.ServerLevel#tickChunk',
		'net.minecraft.server.level.ServerLevel#tick'] + ROOT_FRAMES,
	3: ['com.example.jeistuff.Filter#build', 'mezz.jei.Start#run'],
}


def synthetic(tmp):
	parsed = os.path.join(tmp, 'parsed')
	os.makedirs(parsed)
	t0 = int(time.mktime((2026, 11, 28, 23, 40, 20, 0, 0, -1)) * 1000)
	with open(os.path.join(parsed, 'stacks.tsv'), 'w') as fh:
		for i, fr in STACKS.items():
			fh.write('%d\t0\t%s\n' % (i, ';'.join(fr)))
	with open(os.path.join(parsed, 'samples.tsv'), 'w') as fh:
		# loading samples on the render thread (main) before the first tick
		for k in range(200):
			fh.write('%d\tmain\t3\n' % (t0 + 2000 + k * 10))
		# 20 s of server samples: modx entity 50%, functions 30%, random ticks 20%
		for k in range(2000):
			sid = 0 if k % 10 < 5 else 1 if k % 10 < 8 else 2
			fh.write('%d\t%s\t%d\n' % (t0 + 60000 + k * 10, SRV, sid))
	for name in ('alloc.tsv', 'blocked.tsv'):
		open(os.path.join(parsed, name), 'w').close()
	ev = [{'type': 'samplePeriod', 't': t0, 'value': '10 ms'},
		  {'type': 'jdk.JVMInformation', 't': t0, 'dur': 0, 'jvmVersion': 'OpenJDK 17 for test', 'jvmArguments': '-Xmx1g',
		   'jvmStartTime': t0 - 3000, 'pid': '4242'},
		  {'type': 'jdk.SystemProcess', 't': t0 + 1000, 'pid': '4242', 'game': True},
		  {'type': 'jdk.SystemProcess', 't': t0 + 1000, 'pid': '777', 'game': True}]
	for k in range(400):  # 20 s of ticks at 50 ms, tick 200 is 300 ms long
		t = t0 + 60000 + k * 50
		ev.append({'type': 'creativecommon.ServerTick', 't': t, 'dur': 300.0 if k == 200 else 20.0, 'tick': k, 'players': 1})
		ev.append({'type': 'creativecommon.LevelTick', 't': t, 'dur': 15.0, 'dimension': 'minecraft:overworld',
				   'loadedChunks': 900, 'players': 1})
	slow_t = t0 + 60000 + 200 * 50
	ev.append({'type': 'jdk.GarbageCollection', 't': slow_t + 10, 'dur': 120.0, 'name': 'G1New', 'cause': 'test',
			   'sumOfPauses': 120.0, 'longestPause': 120.0})
	ev.append({'type': 'creativecommon.SlowEntityTick', 't': slow_t + 150, 'dur': 0, 'dimension': 'minecraft:overworld',
			   'entityType': 'modx:walker', 'x': 1, 'y': 2, 'z': 3, 'tickTime': 140.0})
	for s in range(20):
		ev.append({'type': 'creativecommon.EntityTypeTicks', 't': t0 + 60000 + s * 1000 + 999, 'dur': 0,
				   'entityType': 'modx:walker', 'ticks': 20, 'time': 150.0, 'longest': 12.0})
		# a T2-style event that has no renderer yet: the generic table must show it
		ev.append({'type': 'creativecommon.FunctionStats', 't': t0 + 60000 + s * 1000 + 999, 'dur': 0,
				   'function': 'eugene:tick', 'calls': 20, 'commands': 500, 'time': 90.0, 'longest': 8.0})
	with open(os.path.join(parsed, 'events.jsonl'), 'w') as fh:
		for e in ev:
			fh.write(json.dumps(e) + '\n')
	with open(os.path.join(parsed, 'types.tsv'), 'w') as fh:
		for name, en in (('ServerTick', 1), ('LevelTick', 1), ('SlowEntityTick', 1), ('EntityTypeTicks', 1), ('FunctionStats', 1),
						 ('FunctionLine', 1), ('SpawnStats', 1), ('RandomTickStats', 0)):
			fh.write('creativecommon.%s\t%d\n' % (name, en))
	with open(os.path.join(parsed, 'version'), 'w') as fh:
		fh.write(pr.PARSE_VERSION + '\n')
	log = os.path.join(tmp, '2026-11-28-1.log.gz')
	import gzip
	lines = [
		'[23:40:17] [main/INFO]: ModLauncher running: args [--username, SomePlayer, --accessToken, SECRETTOKEN123]',
		'[23:40:30] [main/INFO]: Reloading ResourceManager: a, b',
		'[23:40:40] [Render thread/INFO]: Sound engine started',
		'[23:40:50] [Render thread/INFO]: Loaded 10/10 KubeJS server scripts in 0.2 s',
		'[23:40:55] [Server thread/INFO]: Starting integrated minecraft server version 1.19.2',
		'[23:41:05] [Render thread/INFO]: Preparing spawn area: 0%',
		'[23:41:10] [Render thread/INFO]: Time elapsed: 4208 ms',
		'[23:41:12] [Server thread/INFO]: SomePlayer joined the game',
		'[23:41:13] [Render thread/INFO]: Starting JEI...',
		'[23:41:15] [Render thread/INFO]: Building ingredient filter...',
		'[23:41:25] [Render thread/INFO]: Building ingredient filter took 9.84 s',
		'[23:41:26] [Render thread/INFO]: Starting JEI took 13.2 s',
	]
	with gzip.open(log, 'wt') as fh:
		fh.write('\n'.join(lines) + '\n')
	return parsed, log


def test_report(tmp):
	parsed, log = synthetic(tmp)
	idx = {'classes': {'com.example.modx.Brain': 'modx', 'com.example.jeistuff.Filter': 'jeistuff'}, 'mixins': {},
		   'overwrites': {}, 'key': [['modx.jar', 1]]}
	args = types.SimpleNamespace(recording=os.path.join(tmp, 'test.jfr'), include_startup=False, skip=0, last=0,
								 mods=tmp, slow_tick=100.0, stacks=['modx', 'commands, functions'], log=log,
								 md_out=os.path.join(tmp, 'test.md'))
	at = pr.Attributor(idx, {})
	keep = {}
	data = pr.analyze(parsed, idx, {}, args, at, keep)
	md = report_md.render(parsed, data, at, keep['stacks'], keep['events'], args)
	with open(args.md_out, 'w') as fh:
		fh.write(md)
	for head in ('## Run conditions', '## Top causes: server tick', '## Slow ticks', '## Entities', '## Spawning',
				 '## Datapack functions', '## Loading', '## Method and limits', '### Drill-down: `modx` (mod)'):
		check(head in md, 'section ' + head)
	causes = md.split('## Top causes: server tick')[1].split('##')[0]
	check('| 1 | entity tick | modx |' in causes, 'top cause 1 is modx in entity tick')
	slow = md.split('## Slow ticks')[1].split('\n## ')[0]
	check('1 of 400 ticks' in slow, 'one slow tick found')
	check('GC 120 ms' in slow and 'modx:walker 140' in slow, 'slow tick explained by GC and the slow entity')
	check('old jar: this Creative Common build does not define it' in md, 'reason: old jar')
	check('off in the recording settings (.jfc)): `RandomTickStats`' in md, 'reason: off in the .jfc')
	check('hook not applied or never ran' in md and '`SpawnStats`' in md, 'reason: hook never ran')
	check('deep level off during the window' in md and '`FunctionLine` (deep)' in md, 'reason: deep level off')
	check('**FunctionStats** (measured' in md and 'eugene:tick' in md, 'generic table shows a T2-style event')
	check('Sampled: `commands, functions` 30.0%' in md, 'sampled stand-in for functions')
	check('other game JVMs | 1 ' in md, 'other game JVMs from the process list, own pid left out')
	load = md.split('## Loading')[1].split('\n## ')[0]
	check('| JEI ingredient filter |' in load and 'Building ingredient filter 9.8 s' in md, 'loading timeline with JEI')
	check('integrated server start to player joined 17 s' in load, 'span server start to join')
	check('jeistuff' in load, 'loading stage sampled mods')
	check('SECRETTOKEN123' not in md and 'SomePlayer' not in md, 'no token or player name quoted from the log')
	check('ExecutionContext' not in md, 'sanity')


JAVA_SRC = 'public class Spin { public static void main(String[] a) throws Exception { long x = 0; ' \
		   'long end = System.currentTimeMillis() + 1500; while (System.currentTimeMillis() < end) x += a.length; ' \
		   'System.out.println(x > -1 ? "" : "x"); } }\n'


def test_parse(tmp):
	if not shutil.which('java'):
		print('skip PerfParse test: no java')
		return
	d = os.path.join(tmp, 'jfr')
	os.makedirs(d)
	src = os.path.join(d, 'Spin.java')
	with open(src, 'w') as fh:
		fh.write(JAVA_SRC)
	rec = os.path.join(d, 'rec.jfr')
	r = subprocess.run(['java', '-XX:StartFlightRecording=filename=%s,settings=profile' % rec, src, '--accessToken',
						'SECRETTOKEN123'], capture_output=True, text=True, timeout=120)
	if not os.path.exists(rec):
		check(False, 'JFR recording written (%s)' % r.stderr.strip()[-200:])
		return
	out = os.path.join(d, 'parsed')
	r = subprocess.run(['java', os.path.join(HERE, 'PerfParse.java'), out, rec], capture_output=True, text=True, timeout=300)
	check(r.returncode == 0, 'PerfParse ran')
	check(os.path.exists(os.path.join(out, 'types.tsv')), 'types.tsv written')
	with open(os.path.join(out, 'version')) as fh:
		check(fh.read().strip() == pr.PARSE_VERSION, 'parse version matches perf_report.PARSE_VERSION')
	leaked = []
	for name in os.listdir(out):
		with open(os.path.join(out, name), errors='replace') as fh:
			if 'SECRETTOKEN123' in fh.read():
				leaked.append(name)
	check(not leaked, 'token argument in no parse output (%s)' % ', '.join(leaked))


def main():
	tmp = tempfile.mkdtemp(prefix='perf_tests_')
	try:
		test_report(tmp)
		test_parse(tmp)
	finally:
		shutil.rmtree(tmp, ignore_errors=True)
	if FAILS:
		print('%d FAILED' % len(FAILS))
		sys.exit(1)
	print('all passed')


if __name__ == '__main__':
	main()
