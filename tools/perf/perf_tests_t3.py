#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Offline test of the T3 report sections (feature_writeup/perf.md 3.10), run by tools/test_perf_gen.sh: the World
generation section (chunk statuses in pipeline order, queues, features, structures with canceled starts, carvers,
surface, biome lookups with the wrapping mod, noise router parts and named density functions at the deep level, the
launch switch line when they are missing, the deep cost) and the sampled share per density function class from worker
samples; the Lighting section (block and sky apart, tasks, light update causes at the deep level). Builds on the
synthetic parse cache of perf_tests.py.
"""
import json
import re
import os
import shutil
import sys
import tempfile
import time
import types

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import perf_report as pr  # noqa: E402
import perf_tests as pt  # noqa: E402
import report_md  # noqa: E402

DF = 'net.minecraft.world.level.levelgen.DensityFunctions'
WORKER_STACKS = {
	50: ['net.minecraft.world.level.levelgen.synth.ImprovedNoise#noise', 'net.minecraft.world.level.levelgen.synth.PerlinNoise#getValue',
		 DF + '$ShiftedNoise#compute', DF + '$Ap2#compute', 'net.minecraft.world.level.levelgen.NoiseChunk#fillSlice'],
	51: ['com.example.terrainmod.densityfunction.Cliffs#compute', DF + '$Ap2#compute',
		 'net.minecraft.world.level.levelgen.NoiseChunk#fillSlice'],
	52: ['net.minecraft.world.level.levelgen.feature.TreeFeature#place', 'net.minecraft.world.level.chunk.ChunkGenerator#applyBiomeDecoration'],
}


def build(tmp, with_density):
	parsed, log = pt.synthetic(tmp)
	t0 = int(time.mktime((2026, 11, 28, 23, 40, 20, 0, 0, -1)) * 1000) + 60000
	with open(os.path.join(parsed, 'stacks.tsv'), 'a') as fh:
		for i, fr in WORKER_STACKS.items():
			fh.write('%d\t0\t%s\n' % (i, ';'.join(fr)))
	with open(os.path.join(parsed, 'samples.tsv'), 'a') as fh:
		for k in range(1000):  # worldgen worker: 50% noise sampling under ShiftedNoise, 30% a mod's density function, 20% features
			sid = 50 if k % 10 < 5 else 51 if k % 10 < 8 else 52
			fh.write('%d\tWorker-Main-%d\t%d\n' % (t0 + k * 20, 3 + k % 2, sid))
	ev = []
	for s_ in range(20):
		t = t0 + s_ * 1000 + 999
		for st, th, n, on, wall in (('noise', 'Worker-Main', 40, 20.0, 400.0), ('features', 'Worker-Main', 40, 400.0, 520.0),
									('structure_starts', 'Worker-Main', 40, 8.0, 9.0), ('full', 'Server thread', 40, 12.0, 30.0)):
			ev.append({'type': 'creativecommon.ChunkStatusStats', 't': t, 'dur': 0, 'dimension': 'minecraft:overworld',
					   'status': st, 'thread': th, 'chunks': n, 'time': on, 'wall': wall, 'longest': on / n * 3,
					   'longestWall': wall / n * 4})
		ev.append({'type': 'creativecommon.ChunkQueueStats', 't': t, 'dur': 0, 'dimension': 'minecraft:overworld',
				   'queue': 'chunk statuses in flight', 'samples': 20, 'sum': 2000, 'max': 180})
		ev.append({'type': 'creativecommon.ChunkQueueStats', 't': t, 'dur': 0, 'dimension': '(worldgen worker pool)',
				   'queue': 'queued worker tasks', 'samples': 20, 'sum': 600, 'max': 64})
		ev.append({'type': 'creativecommon.FeatureStats', 't': t, 'dur': 0, 'dimension': 'minecraft:overworld',
				   'feature': 'modtrees:giant_oak', 'calls': 40, 'timed': 10, 'time': 300.0, 'longest': 9.0, 'placed': 12})
		ev.append({'type': 'creativecommon.FeatureStats', 't': t, 'dur': 0, 'dimension': 'minecraft:overworld',
				   'feature': 'minecraft:ore_iron', 'calls': 800, 'timed': 25, 'time': 20.0, 'longest': 0.4, 'placed': 300})
		ev.append({'type': 'creativecommon.StructureStats', 't': t, 'dur': 0, 'dimension': 'minecraft:overworld',
				   'structure': 'minecraft:village_plains', 'phase': 'start', 'calls': 5, 'timed': 2, 'time': 6.0, 'longest': 3.0,
				   'made': 1, 'canceled': 2})
		ev.append({'type': 'creativecommon.StructureStats', 't': t, 'dur': 0, 'dimension': 'minecraft:overworld',
				   'structure': 'minecraft:village_plains', 'phase': 'place', 'calls': 30, 'timed': 30, 'time': 15.0,
				   'longest': 2.0, 'made': 0, 'canceled': 0})
		ev.append({'type': 'creativecommon.CarverStats', 't': t, 'dur': 0, 'dimension': 'minecraft:overworld',
				   'carver': 'minecraft:cave', 'calls': 120, 'timed': 120, 'time': 30.0, 'longest': 1.0, 'carved': 50})
		ev.append({'type': 'creativecommon.SurfaceStats', 't': t, 'dur': 0, 'dimension': 'minecraft:overworld',
				   'settings': 'minecraft:overworld', 'chunks': 40, 'time': 60.0, 'longest': 4.0})
		ev.append({'type': 'creativecommon.BiomeLookupStats', 't': t, 'dur': 0,
				   'source': 'com.teamabnormals.blueprint.common.world.modification.ModdedBiomeSource', 'calls': 90000,
				   'timed': 2000, 'time': 70.0, 'longest': 0.05})
		ev.append({'type': 'creativecommon.LightStats', 't': t, 'dur': 0, 'dimension': 'minecraft:overworld', 'batches': 30,
				   'tasks': 900, 'time': 80.0, 'blockTime': 20.0, 'skyTime': 50.0, 'longest': 9.0, 'queueMax': 1200})
		if 10 <= s_ < 19:  # deep window
			ev.append({'type': 'creativecommon.NoiseRouterStats', 't': t, 'dur': 0,
					   'part': 'block states (final density per block, aquifer and ore veins inside)', 'calls': 98000,
					   'timed': 400, 'time': 90.0, 'self': 50.0, 'longest': 0.02})
			ev.append({'type': 'creativecommon.NoiseRouterStats', 't': t, 'dur': 0, 'part': 'aquifer (NoiseBasedAquifer)',
					   'calls': 98000, 'timed': 400, 'time': 40.0, 'self': 40.0, 'longest': 0.01})
			ev.append({'type': 'creativecommon.LightCause', 't': t, 'dur': 0, 'dimension': 'minecraft:overworld',
					   'block': 'modlamps:flicker_lamp', 'calls': 400})
			if with_density:
				ev.append({'type': 'creativecommon.DensityFunctionStats', 't': t, 'dur': 0, 'function': 'tectonic:overworld/cliffs',
						   'kind': 'fillArray', 'calls': 5000, 'timed': 300, 'time': 120.0, 'self': 100.0, 'longest': 0.5,
						   'values': 245000})
	ev.append({'type': 'creativecommon.PerfLevel', 't': t0 + 10000, 'dur': 9000.0, 'level': 'deep', 'until': t0 + 19000,
			   'deepCostPct': 0.1})
	ev.append({'type': 'creativecommon.RunConditions', 't': t0, 'dur': 0, 'renderDistance': 12, 'simulationDistance': 8,
			   'players': 1, 'dedicated': True, 'timerPairNanos': 2400.0, 'strides': 'random ticks 1/1'})
	with open(os.path.join(parsed, 'events.jsonl'), 'a') as fh:
		for e in ev:
			fh.write(json.dumps(e) + '\n')
	names = ['ServerTick', 'LevelTick', 'PerfLevel', 'RunConditions']
	for scope in report_md.SCOPES:
		if scope[0] in ('worldgen', 'lighting'):
			names += scope[3] + scope[4]
	with open(os.path.join(parsed, 'types.tsv'), 'w') as fh:
		for n in names:
			fh.write('creativecommon.%s\t1\n' % n)
	idx = {'classes': {'com.teamabnormals.blueprint.common.world.modification.ModdedBiomeSource': 'blueprint',
					   'com.example.terrainmod.densityfunction.Cliffs': 'terrainmod'}, 'mixins': {}, 'overwrites': {},
		   'key': [['modx.jar', 1]]}
	args = types.SimpleNamespace(recording=os.path.join(tmp, 'test.jfr'), include_startup=False, skip=0, last=0, mods=tmp,
								 slow_tick=100.0, stacks=[], log=log, md_out=os.path.join(tmp, 't3.md'))
	at = pr.Attributor(idx, {})
	keep = {}
	data = pr.analyze(parsed, idx, {}, args, at, keep)
	return report_md.render(parsed, data, at, keep['stacks'], keep['events'], args)


def section(md, title):
	return md.split('## ' + title)[1].split('\n## ')[0] if '## ' + title in md else ''


def main():
	tmp = tempfile.mkdtemp(prefix='perf_tests_t3_')
	check = pt.check
	try:
		a = os.path.join(tmp, 'a')
		os.makedirs(a)
		md = build(a, True)
		wg = section(md, 'World generation')
		check(wg and '(pack hooks: row' not in wg.split('\n')[0], 'World generation is a built scope')
		check('**Chunk statuses**' in wg and wg.index('| structure_starts |') < wg.index('| noise |') < wg.index('| features |')
			  < wg.index('| full |'), 'chunk statuses in pipeline order')
		check(re.search(r'Measured: \d+ chunks reached `full` \([\d.]+ per second\); the most thread time went to `features`', wg),
			  'chunk summary line')
		check('| minecraft:overworld | chunk statuses in flight | 100.0 | 180 |' in wg, 'queue mean and max')
		check(wg.index('modtrees:giant_oak') < wg.index('minecraft:ore_iron') and '| modtrees:giant_oak | minecraft:overworld | modtrees |' in wg,
			  'features by time with the mod from the namespace')
		check('measured on' in wg.split('**Placed features')[1].split('**')[1], 'feature stride stated')
		m = re.search(r'\| start \| minecraft:village_plains \| minecraft:overworld \| minecraft \| (\d+) \| (\d+) \| (\d+) \|', wg)
		check(m and int(m.group(2)) * 5 == int(m.group(1)) and int(m.group(3)) == 2 * int(m.group(2)), 'structure starts: made and canceled')
		check('| minecraft:cave | minecraft:overworld | minecraft |' in wg and '| minecraft:overworld | minecraft:overworld |' in wg,
			  'carvers and surface')
		check('ModdedBiomeSource | blueprint |' in wg, 'biome lookups name the wrapping mod')
		check('Deep level:' in wg and '**Noise router parts**' in wg and wg.index('block states') < wg.index('aquifer (Noise'),
			  'noise router parts at the deep level, by self time')
		check('| tectonic:overworld/cliffs | fillArray | tectonic |' in wg and 'launch switch' in wg, 'named density functions with the switch named')
		check('Deep worldgen timers:' in wg and 'ms of worker time per second' in wg, 'deep cost in worker time')
		check('Sampled: density functions' in wg and 'Cliffs' in wg and 'ShiftedNoise' in wg and '| terrainmod |' in wg,
			  'sampled share per density function class, with the mod')
		check('of them inside noise sampling' in wg, 'noise sampling share')
		li = section(md, 'Lighting')
		m = re.search(r'\| minecraft:overworld \| \d+ \| \d+ \| ([\d.]+) \| ([\d.]+) \| ([\d.]+) \| ([\d.]+) \| 9\.0 \| 1200 \|', li)
		check(m and abs(float(m.group(1)) - 1.6 * float(m.group(2)) * 2.5) < 0.1 and abs(float(m.group(3)) - 2.5 * float(m.group(2))) < 0.05
			  and abs(float(m.group(4)) - 0.5 * float(m.group(2))) < 0.05,
			  'light per dimension: tasks/s, ms/s, block and sky apart, the rest, longest batch and queue')
		check('| modlamps:flicker_lamp | minecraft:overworld | modlamps | 3600 |' in li, 'light update causes at the deep level')
		check('Measured data missing' not in wg and 'Measured data missing' not in li, 'no missing notes with every T3 event there')

		b = os.path.join(tmp, 'b')
		os.makedirs(b)
		md = build(b, False)
		wg = section(md, 'World generation')
		check('Named density functions: not wrapped' in wg and '-Dcreativecommon.perf.densityFunctions=true' in wg,
			  'without the launch switch the report says how to wrap them')
	finally:
		shutil.rmtree(tmp, ignore_errors=True)
	if pt.FAILS:
		print('%d FAILED' % len(pt.FAILS))
		sys.exit(1)
	print('all passed')


if __name__ == '__main__':
	main()
