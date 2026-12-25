#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Offline tests for the perf report tools (feature_writeup/perf.md 3.7), run by tools/test_perf_report.sh.

1. report_md on a synthetic parse cache: top causes, a slow tick explained by GC and a slow entity, the missing-event
   reasons (old jar, off in the .jfc, hook never ran, deep level off), a T2 event table, the loading timeline from a
   log, the drill-down, and that no log line with a token or a player name is quoted.
1b. The T2 hooks (perf.md 3.8): per-id tables at the normal and deep level, the deep window and its cost, run
   conditions, T2 rows in the top causes, slow places, who posted a slow listener call.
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
	4: ['com.SaintAlfonzo.creativecommon.perf.PerfListeners$Timed#invoke', 'net.minecraftforge.eventbus.EventBus#post',
		'com.example.modx.Poster#fire', 'net.minecraft.server.level.ServerLevel#tick'] + ROOT_FRAMES,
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
	check('(measured, `FunctionStats`)' in md and 'eugene:tick' in md, 'T2 table shows FunctionStats')
	check('Sampled: `commands, functions` 30.0%' in md, 'sampled stand-in for functions')
	check('other game JVMs | 1 ' in md, 'other game JVMs from the process list, own pid left out')
	load = md.split('## Loading')[1].split('\n## ')[0]
	check('| JEI ingredient filter |' in load and 'Building ingredient filter 9.8 s' in md, 'loading timeline with JEI')
	check('integrated server start to player joined 17 s' in load, 'span server start to join')
	check('jeistuff' in load, 'loading stage sampled mods')
	check('SECRETTOKEN123' not in md and 'SomePlayer' not in md, 'no token or player name quoted from the log')
	check('ExecutionContext' not in md, 'sanity')


def test_report_t2(tmp):
	"""T2 hooks (perf.md 3.8): per-id tables at the normal and deep level, deep window and cost, top causes, slow places."""
	tmp = os.path.join(tmp, 't2')
	os.makedirs(tmp)
	parsed, log = synthetic(tmp)
	t0 = int(time.mktime((2026, 11, 28, 23, 40, 20, 0, 0, -1)) * 1000) + 60000
	ev = []
	for s_ in range(20):
		t = t0 + s_ * 1000 + 999
		ev.append({'type': 'creativecommon.RandomTickStats', 't': t, 'dur': 0, 'dimension': 'minecraft:overworld',
				   'kind': 'block', 'id': 'modx:fast_crop', 'calls': 3000, 'timed': 300, 'time': 40.0, 'self': 30.0, 'longest': 0.9})
		ev.append({'type': 'creativecommon.RandomTickStats', 't': t, 'dur': 0, 'dimension': 'minecraft:overworld',
				   'kind': 'block', 'id': 'minecraft:grass_block', 'calls': 900, 'timed': 90, 'time': 4.0, 'self': 4.0, 'longest': 0.1})
		ev.append({'type': 'creativecommon.WeatherStats', 't': t, 'dur': 0, 'dimension': 'minecraft:overworld',
				   'chunks': 9000, 'time': 6.0, 'longest': 0.2, 'randomTickLoop': 50.0})
		ev.append({'type': 'creativecommon.NeighborUpdateStats', 't': t, 'dur': 0, 'dimension': 'minecraft:overworld',
				   'id': 'minecraft:observer', 'calls': 200, 'time': 10.0, 'self': 10.0, 'longest': 0.3})
		ev.append({'type': 'creativecommon.SpawnStats', 't': t, 'dur': 0, 'dimension': 'minecraft:overworld',
				   'category': 'monster', 'chunks': 400, 'attempts': 300, 'spawns': 2, 'time': 12.0, 'longest': 1.5})
		ev.append({'type': 'creativecommon.ListenerStats', 't': t, 'dur': 0, 'event': 'net.minecraftforge.event.TickEvent$LevelTickEvent',
				   'listener': 'com.example.modx.Handler#onTick', 'mod': 'modx', 'calls': 60, 'time': 8.0, 'longest': 0.5})
		if 10 <= s_ < 19:  # deep window 10 s to 19 s
			ev.append({'type': 'creativecommon.SpawnAttempt', 't': t, 'dur': 0, 'dimension': 'minecraft:overworld',
					   'category': 'monster', 'entityType': 'modx:walker', 'result': 'failed placement or spawn rules', 'count': 40})
			ev.append({'type': 'creativecommon.FunctionLine', 't': t, 'dur': 0, 'function': 'eugene:tick', 'entry': 3,
					   'command': 'execute as @e[type=modx:walker] run function eugene:step', 'calls': 20, 'time': 7.0, 'longest': 1.0})
	ev.append({'type': 'creativecommon.PerfLevel', 't': t0 - 5000, 'dur': 0, 'level': 'normal', 'until': 0, 'deepCostPct': 0})
	ev.append({'type': 'creativecommon.PerfLevel', 't': t0 + 10000, 'dur': 0, 'level': 'deep-start', 'until': t0 + 19000,
			   'deepCostPct': 0})
	ev.append({'type': 'creativecommon.PerfLevel', 't': t0 + 10000, 'dur': 9000.0, 'level': 'deep', 'until': t0 + 19000,
			   'deepCostPct': 0.42})
	ev.append({'type': 'creativecommon.RunConditions', 't': t0, 'dur': 0, 'renderDistance': 12, 'simulationDistance': 8,
			   'players': 1, 'dedicated': True, 'timerPairNanos': 2400.0, 'strides': 'random ticks 1/16, listeners 1/64'})
	ev.append({'type': 'creativecommon.ScheduledTickSlow', 't': t0 + 12000, 'dur': 0, 'dimension': 'minecraft:overworld',
			   'kind': 'neighbor update', 'id': 'minecraft:observer', 'x': 10, 'y': 64, 'z': -3, 'tickTime': 3.5})
	ev.append({'type': 'creativecommon.ListenerSlow', 't': t0 + 13000, 'dur': 0, 'stack': 4,
			   'event': 'net.minecraftforge.event.TickEvent$LevelTickEvent', 'listener': 'com.example.modx.Handler#onTick',
			   'mod': 'modx', 'callTime': 6.0})
	with open(os.path.join(parsed, 'events.jsonl'), 'a') as fh:
		for e in ev:
			fh.write(json.dumps(e) + '\n')
	names = ['ServerTick', 'LevelTick', 'SlowEntityTick', 'EntityTypeTicks']
	for scope in report_md.SCOPES:
		if scope[2] in ('built', 'T2') and scope[0] not in ('entities', 'block_entities', 'kubejs', 'chunk_waits'):
			names += scope[3] + scope[4]
	names += ['PerfLevel', 'RunConditions']
	with open(os.path.join(parsed, 'types.tsv'), 'w') as fh:
		for n in names:
			fh.write('creativecommon.%s\t1\n' % n)
	idx = {'classes': {'com.example.modx.Brain': 'modx', 'com.example.modx.Poster': 'modx'}, 'mixins': {}, 'overwrites': {},
		   'key': [['modx.jar', 1]]}
	args = types.SimpleNamespace(recording=os.path.join(tmp, 'test.jfr'), include_startup=False, skip=0, last=0,
								 mods=tmp, slow_tick=100.0, stacks=[], log=log, md_out=os.path.join(tmp, 't2.md'))
	at = pr.Attributor(idx, {})
	keep = {}
	data = pr.analyze(parsed, idx, {}, args, at, keep)
	md = report_md.render(parsed, data, at, keep['stacks'], keep['events'], args)
	with open(args.md_out, 'w') as fh:
		fh.write(md)
	rt = md.split('## Random ticks and weather')[1].split('\n## ')[0]
	check('hook cost | 0.05 ms per tick' in md, 'cost of the timed calls: 8200 clock read pairs of 2.4 us over 400 ticks')
	check("of the hook's own clock reads" in md, 'entity times without the hook')
	check('Normal level:' in rt and '| minecraft:overworld | block | modx:fast_crop |' in rt and 'self ms/tick' in rt
		  and rt.index('modx:fast_crop') < rt.index('minecraft:grass_block'),
		  'random ticks: per-id table at the normal level')
	check('Random tick loop in all:' in rt and '| minecraft:overworld | 1' in rt, 'weather table with the random tick loop')
	check('Deep level (' in md and 'failed placement or spawn rules' in md, 'spawn attempts at the deep level')
	check('| eugene:tick | 3 | execute as @e' in md, 'function lines at the deep level')
	check('deep cost | 0.42%' in md, 'deep cost in the run conditions')
	check('12 / 8 (recorded)' in md and '2400 ns per clock read pair' in md and 'listeners 1/64' in md,
		  'render and simulation distance, timer cost and strides from RunConditions')
	check('measured on 10.0% of the calls' in rt and ', 10% timed' in md, 'a timing stride is stated with the rows')
	causes = md.split('## Top causes: server tick')[1].split('\n## ')[0]
	check('| random tick | modx | modx:fast_crop |' in causes and 'measured (self)' in causes, 'random tick id in the top causes')
	check('10 64 -3' in md, 'slow neighbor update by place')
	check('Poster#fire' in md, 'slow listener: who posted the event')
	check('deep level off' not in md.split('## Spawning')[1].split('\n## ')[0], 'no deep-off note inside a deep window')
	sched = md.split('## Scheduled ticks and neighbor updates')[1].split('\n## ')[0]
	check('minecraft:observer' in sched and 'hook not applied or never ran' in sched and '`ScheduledTickStats`' in sched,
		  'present and missing events side by side')


def test_report_t5(tmp):
	"""T5 loading events (perf.md 3.9): measured stage timeline, reload listeners, scripts, saved data with the fixer named,
	data fixes, JEI steps, plugins and filter parts, measured items in the loading causes."""
	tmp = os.path.join(tmp, 't5')
	os.makedirs(tmp)
	parsed, log = synthetic(tmp)
	t0 = int(time.mktime((2026, 11, 28, 23, 40, 20, 0, 0, -1)) * 1000)
	jvm = t0 - 3000
	ev = []

	def stage(name, at, side='client', world=0):
		ev.append({'type': 'creativecommon.LoadStage', 't': at, 'dur': 0, 'stage': name, 'sinceJvmStart': float(at - jvm),
				   'world': world, 'side': side})
	stage('mods constructing', jvm + 4000)
	stage('common setup', jvm + 9000)
	stage('mods loaded', jvm + 20000)
	stage('title screen', jvm + 40000)
	stage('world open', jvm + 50000, world=1)
	stage('server started', jvm + 56000, world=1)
	stage('join', jvm + 58000, world=1)
	stage('ready', jvm + 75000, world=1)
	ev.append({'type': 'creativecommon.ReloadListener', 't': jvm + 21000, 'dur': 15000.0, 'reload': 1, 'kind': 'resource packs',
			   'listener': 'ModelManager', 'listenerClass': 'net.minecraft.client.resources.model.ModelManager',
			   'prepare': 9000.0, 'prepareTasks': 3, 'apply': 2500.0, 'applyTasks': 1, 'listeners': 2})
	ev.append({'type': 'creativecommon.ReloadListener', 't': jvm + 21000, 'dur': 15000.0, 'reload': 1, 'kind': 'resource packs',
			   'listener': 'Brain textures', 'listenerClass': 'com.example.modx.Brain',
			   'prepare': 300.0, 'prepareTasks': 1, 'apply': 10.0, 'applyTasks': 1, 'listeners': 2})
	ev.append({'type': 'creativecommon.ScriptLoad', 't': jvm + 50500, 'dur': 0, 'scriptType': 'server', 'pack': 'kubejs',
			   'file': 'server_scripts/recipes.js', 'time': 1800.0, 'failed': False})
	for k in range(1761):
		ev.append({'type': 'creativecommon.SavedDataRead', 't': jvm + 51000 + k, 'dur': 0, 'id': 'ip_reservoirs/r_%d_%d' % (k, -k),
				   'readTime': 1.0, 'fixTime': 18.0, 'vanillaFixTime': 0.5, 'fromVersion': 1343, 'toVersion': 3120,
				   'fixers': 'com.railwayteam.railways.mixin.NbtUtilsMixin'})
	ev.append({'type': 'creativecommon.DataFixStats', 't': jvm + 56000, 'dur': 0, 'fixType': 'SAVED_DATA', 'calls': 1761,
			   'upgraded': 1761, 'time': 31698.0, 'vanillaTime': 880.0, 'longest': 40.0, 'fixers': 'x'})
	ev.append({'type': 'creativecommon.DataFixStats', 't': jvm + 56000, 'dur': 0, 'fixType': 'CHUNK', 'calls': 400,
			   'upgraded': 0, 'time': 1200.0, 'vanillaTime': 100.0, 'longest': 9.0, 'fixers': 'x'})
	ev.append({'type': 'creativecommon.JeiStage', 't': jvm + 59000, 'dur': 0, 'stage': 'Registering recipes',
			   'plugin': 'modx:jei_plugin', 'time': 2600.0})
	ev.append({'type': 'creativecommon.JeiStage', 't': jvm + 62000, 'dur': 0, 'stage': 'Building ingredient filter', 'plugin': '',
			   'time': 12000.0})
	ev.append({'type': 'creativecommon.JeiStage', 't': jvm + 58500, 'dur': 0, 'stage': 'Starting JEI', 'plugin': '', 'time': 16000.0})
	for pre, part, ms in (('#', 'tooltip', 6600.0), ('^', 'color', 3500.0), ('', 'name (no prefix)', 400.0)):
		ev.append({'type': 'creativecommon.JeiFilterPart', 't': jvm + 74000, 'dur': 0, 'prefix': pre, 'part': part, 'calls': 30000,
				   'timed': 7500, 'strings': 90000, 'time': ms, 'longest': 4.0})
	with open(os.path.join(parsed, 'events.jsonl'), 'a') as fh:
		for e in ev:
			fh.write(json.dumps(e) + '\n')
	with open(os.path.join(parsed, 'types.tsv'), 'w') as fh:
		for n in ['ServerTick', 'LevelTick', 'SlowEntityTick', 'EntityTypeTicks'] + report_md.SCOPES[-1][3]:
			fh.write('creativecommon.%s\t1\n' % n)
	idx = {'classes': {'com.example.modx.Brain': 'modx', 'com.railwayteam.railways.mixin.NbtUtilsMixin': 'railways'},
		   'mixins': {}, 'overwrites': {}, 'key': [['modx.jar', 1]]}
	args = types.SimpleNamespace(recording=os.path.join(tmp, 'test.jfr'), include_startup=False, skip=0, last=0,
								 mods=tmp, slow_tick=100.0, stacks=[], log=log, md_out=os.path.join(tmp, 't5.md'))
	at = pr.Attributor(idx, {})
	keep = {}
	data = pr.analyze(parsed, idx, {}, args, at, keep)
	md = report_md.render(parsed, data, at, keep['stacks'], keep['events'], args)
	with open(args.md_out, 'w') as fh:
		fh.write(md)
	load = md.split('## Loading')[1].split('\n## ')[0]
	check('| mods loaded | client | 0 | 20.0 | 20.0 | reload resource packs: ModelManager 11.5 s' in load,
		  'timeline: a stage with its biggest measured item')
	check('| world open | client | 1 | 50.0 | 6.0 |' in load and 'saved data (1761 files) 33.5 s' in load,
		  'timeline: world open holds the saved-data reads')
	check('world open to join 8.0 s; join to ready 17.0 s' in load, 'measured spans')
	check('Hooks on the data fixer (mixins on `NbtUtils.update`): com.railwayteam.railways.mixin.NbtUtilsMixin (railways)' in load
		  and '| ip_reservoirs/r_#_# | 1761 |' in load and '1343 -> 3120' in load, 'saved data: grouped ids, fixer named with its mod')
	check('| CHUNK | 400 | 0 |' in load, 'data fixes by type')
	check('| Registering recipes | modx:jei_plugin | 2.60 |' in load and '| tooltip | # | 30000 | 25% |' in load
		  and '55%' in load, 'JEI plugins and filter parts with the share of the filter step')
	check('| server | kubejs | server_scripts/recipes.js | 1 | 1.80 |' in load, 'KubeJS script files')
	check('### From the log (coarse)' in load, 'the log timeline stays below the measured one')
	causes = md.split('## Top causes: loading')[1].split('\n## ')[0]
	check('saved-data reads (1761 files' in causes and 'JEI filter part: tooltip' in causes and 'measured stage' in causes
		  and 'log stage' not in causes, 'loading causes: measured items, measured stages replace the log stages')
	check('Measured data missing' not in load, 'no missing note when every T5 event is there')


JAVA_SRC = 'public class Spin { public static void main(String[] a) throws Exception { long x = 0; ' \
		   'long end = System.currentTimeMillis() + 1500; while (System.currentTimeMillis() < end) x += a.length; ' \
		   'System.out.println(x > -1 ? "" : "x"); } }\n'


def test_report_t4(tmp):
	"""T4 client frames (perf.md 3.11): frame percentiles, CPU against waiting, long frames explained, stages, renderers,
	client ticks, render-thread listeners, chunk builds, hooks and other mixins, slow renders at the deep level."""
	tmp = os.path.join(tmp, 't4')
	os.makedirs(tmp)
	parsed, log = synthetic(tmp)
	t0 = int(time.mktime((2026, 11, 28, 23, 40, 20, 0, 0, -1)) * 1000) + 60000
	ev = []
	long_k = 300
	for k in range(600):  # 10 s at 60 fps; frame 300 is 120 ms
		t = t0 + k * 16 + (104 if k > long_k else 0)
		fr = 120.0 if k == long_k else 14.0
		e = {'type': 'creativecommon.ClientFrame', 't': t, 'dur': fr, 'interval': 0 if k == 0 else (16.0 if k != long_k + 1 else 120.0),
			 'frame': fr, 'ticks': 1, 'tickTime': 1.0, 'tasks': 0.5, 'levelRenders': 1, 'chunkLayers': 4.0, 'chunkSetup': 1.0,
			 'entities': 90.0 if k == long_k else 2.0, 'blockEntities': 1.0, 'particles': 0.5, 'skyWeather': 0.5, 'lighting': 0.0,
			 'gui': 1.0, 'swap': 2.0, 'fpsWait': 0.0, 'other': fr - 13.5 - (88.0 if k == long_k else 0.0)}
		e['level'] = e['chunkLayers'] + e['chunkSetup'] + e['entities'] + e['blockEntities'] + e['particles'] + e['skyWeather']
		e['cpu'] = fr - 2.0
		if k == long_k:
			e['sections'] = 'level render/entities 90.0; level render/layer solid 3.0'
		ev.append(e)
	ev.append({'type': 'jdk.GarbageCollection', 't': t0 + long_k * 16 + 20, 'dur': 80.0, 'name': 'G1New', 'cause': 'test',
			   'sumOfPauses': 80.0, 'longestPause': 80.0})
	for s_ in range(10):
		t = t0 + s_ * 1000 + 999
		for ctx, st, grp, ms in (('level render', 'layer solid', 'chunk layers', 180.0), ('level render', 'entities', 'entities', 120.0),
								 ('frame', 'buffer swap', 'swap', 120.0)):
			ev.append({'type': 'creativecommon.RenderStageStats', 't': t, 'dur': 0, 'context': ctx, 'stage': st, 'group': grp,
					   'calls': 60, 'time': ms, 'longest': 4.0, 'frames': 60})
		ev.append({'type': 'creativecommon.RendererStats', 't': t, 'dur': 0, 'kind': 'entity', 'id': 'minecraft:pig', 'mod': 'minecraft',
				   'renderer': 'net.minecraft.client.renderer.entity.PigRenderer', 'calls': 1200, 'timed': 300, 'time': 60.0, 'longest': 0.4})
		ev.append({'type': 'creativecommon.RendererStats', 't': t, 'dur': 0, 'kind': 'block entity', 'id': 'modx:display', 'mod': 'modx',
				   'renderer': 'com.example.modx.DisplayRenderer', 'calls': 600, 'timed': 150, 'time': 30.0, 'longest': 1.2})
		ev.append({'type': 'creativecommon.ClientTickStats', 't': t, 'dur': 0, 'ticks': 20, 'time': 20.0, 'longest': 3.0, 'frames': 60,
				   'mostPerFrame': 2})
		ev.append({'type': 'creativecommon.ClientListenerStats', 't': t, 'dur': 0, 'event': 'com.jozufozu.flywheel.event.RenderLayerEvent',
				   'listener': 'com.jozufozu.flywheel.backend.Backend#onRenderLayer', 'mod': 'flywheel', 'calls': 300, 'timed': 300,
				   'time': 45.0, 'longest': 0.8})
		ev.append({'type': 'creativecommon.ChunkBuildStats', 't': t, 'dur': 0, 'builder': 'rubidium', 'builds': 50, 'time': 100.0,
				   'longest': 6.0, 'threads': 3})
	ev.append({'type': 'creativecommon.ClientHooks', 't': t0 + 500, 'dur': 0, 'frames': 600, 'levelFrames': 600,
			   'notRun': 'client: frame limiter (only with a frame rate limit)',
			   'others': 'LevelRenderer.renderChunkLayer: sodium...chunk_rendering.MixinWorldRenderer (overwrite)',
			   'renderDistance': 16, 'simulationDistance': 8, 'fpsLimit': 260, 'vsync': False, 'graphics': 'FANCY',
			   'window': '2560x1440 gui 3.0', 'integratedServer': True, 'timerPairNanos': 2400.0,
			   'strides': 'entity renderers 1/4, block entity renderers 1/4, listeners 1/1'})
	ev.append({'type': 'creativecommon.PerfLevel', 't': t0 + 2000, 'dur': 6000.0, 'level': 'deep', 'until': t0 + 8000, 'deepCostPct': 0.3})
	ev.append({'type': 'creativecommon.RendererSlow', 't': t0 + long_k * 16 + 50, 'dur': 0, 'kind': 'block entity', 'id': 'modx:display',
			   'renderer': 'com.example.modx.DisplayRenderer', 'x': 5, 'y': 70, 'z': -9, 'callTime': 12.0})
	with open(os.path.join(parsed, 'events.jsonl'), 'a') as fh:
		for e in ev:
			fh.write(json.dumps(e) + '\n')
	with open(os.path.join(parsed, 'samples.tsv'), 'a') as fh:
		for k in range(12):  # render-thread samples inside the long frame
			fh.write('%d\tRender thread\t0\n' % (t0 + long_k * 16 + 5 + k * 10))
	names = ['ServerTick', 'LevelTick', 'PerfLevel', 'RunConditions']
	for scope in report_md.SCOPES:
		if scope[0] == 'client':
			names += scope[3] + scope[4]
	with open(os.path.join(parsed, 'types.tsv'), 'w') as fh:
		for n in names:
			fh.write('creativecommon.%s\t1\n' % n)
	idx = {'classes': {'com.example.modx.Brain': 'modx'}, 'mixins': {}, 'overwrites': {}, 'key': [['modx.jar', 1]]}
	args = types.SimpleNamespace(recording=os.path.join(tmp, 'test.jfr'), include_startup=False, skip=0, last=0, mods=tmp,
								 slow_tick=100.0, slow_frame=50.0, stacks=[], log=log, md_out=os.path.join(tmp, 't4.md'))
	at = pr.Attributor(idx, {})
	keep = {}
	data = pr.analyze(parsed, idx, {}, args, at, keep)
	md = report_md.render(parsed, data, at, keep['stacks'], keep['events'], args)
	with open(args.md_out, 'w') as fh:
		fh.write(md)
	cl = md.split('## Client frames')[1].split('\n## ')[0]
	check('**Frames** (measured, 600 frames' in cl and 'fps mean' in cl and 'longest 120 ms' in cl, 'client: frame percentiles')
	check('waiting 2.00 ms (buffer swap 2.00' in cl and 'GPU time is not measured' in cl, 'client: CPU against waiting')
	check('| buffer swap (waits for vsync or the GPU) | 2.000 |' in cl, 'client: frame split table')
	lf = cl.split('**Long frames')[1]
	check('1 of 600 frames' in lf and 'entities 90' in lf and 'GC 80 ms' in lf, 'client: long frame explained by parts and GC')
	check('level render/entities 90.0' in lf and 'slow renders 12 ms: modx:display 12' in lf and '12: modx 12' in lf,
		  'client: long frame sections, deep slow render and render-thread samples')
	check('| level render | layer solid | chunk layers | 1.00 | 3.000 |' in cl, 'client: render stage table per frame')
	check('| entity | minecraft:pig | minecraft |' in cl and 'measured on 25.0% of the calls' in cl, 'client: renderers with stride')
	check('200 ticks (20.0 per second)' in cl and 'at most 2 in one frame' in cl, 'client: client ticks')
	check('Backend#onRenderLayer | RenderLayerEvent | flywheel |' in cl, 'client: render-thread listeners')
	check('500 section meshes' in cl and 'up to 3 threads' in cl, 'client: chunk builds')
	check('Slow render calls (over 1 ms)' in cl and '5 70 -9' in cl, 'client: slow render calls at the deep level')
	check('frame limiter (only with a frame rate limit)' in cl and 'MixinWorldRenderer (overwrite)' in cl, 'client: hooks and other mixins')
	check('render distance 16' in cl and 'vsync off' in cl and '(none)' in cl, 'client: conditions')
	causes = md.split('## Top causes: client frame')[1].split('\n## ')[0]
	check('| 1 | stage | chunk layers | level render / layer solid |' in causes and 'frame / buffer swap' not in causes,
		  'client: top causes rank stages, waiting left out')
	check('flywheel' in causes and 'minecraft:pig' in causes, 'client: renderers and listeners in the causes')
	t2 = os.path.join(tmp, '..', 't2', 't2.md')  # RunConditions dedicated, no client events
	check(os.path.exists(t2) and 'A dedicated server recording: no client frames.' in open(t2).read(), 'client: dedicated server says so')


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
		test_report_t2(tmp)
		test_report_t5(tmp)
		test_report_t4(tmp)
		test_parse(tmp)
	finally:
		shutil.rmtree(tmp, ignore_errors=True)
	if FAILS:
		print('%d FAILED' % len(FAILS))
		sys.exit(1)
	print('all passed')


if __name__ == '__main__':
	main()
