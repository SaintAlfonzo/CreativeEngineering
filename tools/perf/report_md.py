# SPDX-License-Identifier: GPL-3.0-only
"""The Markdown report (perf/reports/<name>.md), written by perf_report.py next to the HTML report.

Layout (feature_writeup/perf.md 3.7): header with run conditions, ranked top causes, slow ticks, then one section per
scope. Every scope lists the pack events (Creative Common hooks) it reads in SCOPES below; a scope whose events are
missing says why (old jar, off in the .jfc, deep level off, hook not applied) and shows what the CPU samples can tell
instead. Rows T2 to T5 of plan_load_tick_perf.md add their events by name here: an event listed in SCOPES and present in
the recording is shown by the generic table even before the scope gets its own renderer.

Every cost row says whether it is measured (a hook timed it) or sampled (CPU samples, with a 95% range).
"""
import bisect
import collections
import datetime
import glob
import gzip
import json
import os
import re
import time

import perf_report as pr

# key, title, plan row, normal-level events, deep-level events. Names without the 'creativecommon.' prefix.
# Every row's events are built: T2 (perf.md 3.8), T3 (3.10, rendered by report_t3.py), T4 (3.11), T5 (3.9).
SCOPES = [
	('entities', 'Entities', 'built', ['EntityTypeTicks', 'SlowEntityTick'], []),
	('block_entities', 'Block entities', 'built', ['BlockEntityTypeTicks', 'SlowBlockEntityTick'], []),
	('kubejs', 'KubeJS handlers', 'built', ['KubeJSHandlerStats', 'KubeJSHandler'], []),
	('chunk_waits', 'Chunk waits', 'built', ['ChunkWaitStats', 'ChunkWait'], []),
	('random_ticks', 'Random ticks and weather', 'built', ['RandomTickStats', 'WeatherStats'], ['RandomTickSlow']),
	('spawning', 'Spawning', 'built', ['SpawnStats'], ['SpawnAttempt']),
	('functions', 'Datapack functions and command blocks', 'built', ['FunctionStats', 'CommandBlockStats'], ['FunctionLine']),
	('scheduled', 'Scheduled ticks and neighbor updates', 'built', ['ScheduledTickStats', 'NeighborUpdateStats'],
	 ['ScheduledTickSlow']),
	('listeners', 'Event listeners', 'built', ['ListenerStats'], ['ListenerSlow']),
	('ai', 'Entity AI and pathfinding', 'built', ['PathfindStats'], ['GoalStats', 'PathSlow']),
	('worldgen', 'World generation', 'built', ['ChunkStatusStats', 'ChunkQueueStats', 'FeatureStats', 'CarverStats',
											'StructureStats', 'SurfaceStats', 'BiomeLookupStats'],
	 ['NoiseRouterStats', 'DensityFunctionStats']),
	('lighting', 'Lighting', 'built', ['LightStats'], ['LightCause']),
	('client', 'Client frames', 'built', ['ClientFrame', 'RenderStageStats', 'RendererStats', 'ClientTickStats',
										 'ClientListenerStats', 'ChunkBuildStats', 'ClientHooks'], ['RendererSlow']),
	('loading', 'Loading', 'built', ['LoadStage', 'ReloadListener', 'ScriptLoad', 'SavedDataRead', 'DataFixStats', 'JeiStage',
								  'JeiFilterPart'], []),
]
# Level and run-condition events (T2): PerfLevel {level, until}, RunConditions {renderDistance, simulationDistance, ...}
LEVEL_EVENT = 'PerfLevel'
COND_EVENT = 'RunConditions'
# The sampled stand-in for a scope without its events: tick phases (perf_report.PHASES names) or frame matches.
SAMPLED_PHASES = {
	'random_ticks': ['random ticks, weather'],
	'spawning': ['mob spawning'],
	'functions': ['commands, functions'],
	'scheduled': ['scheduled block/fluid ticks', 'block events'],
	'entities': ['entity tick'],
	'block_entities': ['block entity tick'],
}
SAMPLED_FRAMES = {
	'ai': [('pathfinding', 'net.minecraft.world.level.pathfinder.'), ('AI goals', 'net.minecraft.world.entity.ai.goal.'),
		   ('brains (villagers, piglins, ...)', 'net.minecraft.world.entity.ai.behavior.')],
	'lighting': [('light engine', 'net.minecraft.world.level.lighting.'),
				 ('light tasks', 'net.minecraft.server.level.ThreadedLevelLightEngine')],
}
# Log lines that mark loading stages, in launch order: (stage, regex). The first match after the previous stage wins.
LOAD_STAGES = [
	('mod loading', r'ModLauncher running'),
	('resource reload', r'Reloading ResourceManager'),
	('title screen', r'Sound engine started'),  # idle until a world is opened
	('world datapacks', r'Loaded \d+/\d+ KubeJS server scripts'),
	('integrated server start', r'Starting integrated minecraft server|Starting minecraft server version'),
	('spawn area', r'Preparing spawn area|Preparing start region'),
	('server ready', r'Time elapsed: \d+ ms|Done \(\d'),
	('player joined', r'joined the game'),
	('JEI start', r'Starting JEI\.\.\.'),
	('JEI ingredient filter', r'Building ingredient filter\.\.\.'),
	('JEI done', r'Starting JEI took'),
]
RENDER_THREADS = ('Render thread', 'main')  # a client's render thread is the JVM's main thread
IDLE_STAGES = ('JVM start', 'title screen')  # waiting for the player, not loading
TOOK_RE = re.compile(r'\]: (.{3,120}?) took ([\d.]+) ?(ms|s|milliseconds|seconds)\b')
GAME_PREFIXES = ('net.minecraft.', 'com.mojang.', 'net.minecraftforge.')
LOG_TS = re.compile(r'^\[(\d\d):(\d\d):(\d\d)')
NOT_QUOTED = ('joined the game', 'ModLauncher running', '--')


# ── small helpers ──

def esc(v):
	return str(v).replace('|', '\\|').replace('\n', ' ')


def table(head, rows):
	if not rows:
		return ''
	out = ['| ' + ' | '.join(head) + ' |', '|' + '|'.join('---' for _ in head) + '|']
	out += ['| ' + ' | '.join(esc(c) for c in r) + ' |' for r in rows]
	return '\n'.join(out) + '\n'


def f(v, d=1):
	if v is None:
		return '-'
	return ('%.' + str(d) + 'f') % v


def pct_ci(k, n):
	if not n:
		return '-'
	return '%.1f%% +/- %.1f' % (100.0 * k / n, pr.ci95(k, n))


def clock(ms):
	return time.strftime('%Y-%m-%d %H:%M:%S', time.localtime(ms / 1000.0))


def short(frame, n=90):
	return frame if len(frame) <= n else '...' + frame[-(n - 3):]


class Ctx:
	"""Everything the sections share: window, samples, events by type, pack type table."""

	def __init__(self, parsed, data, at, stacks, events, args):
		self.parsed, self.data, self.at, self.stacks, self.args = parsed, data, at, stacks, args
		w = data['window']
		self.lo, self.hi, self.secs, self.period = w['start_ms'], w['end_ms'], w['seconds'], w['period_ms']
		self.all_events = events
		self.by = collections.defaultdict(list)
		for e in events:
			self.by[e['type']].append(e)
		self.win = lambda typ: [e for e in self.by.get(typ, []) if self.lo <= e['t'] <= self.hi]
		self.types = None
		tp = os.path.join(parsed, 'types.tsv')
		if os.path.exists(tp):
			self.types = {}
			for row in pr.tsv(tp):
				if len(row) >= 2:
					self.types[row[0].replace('creativecommon.', '')] = row[1]
		self.samples = [(int(t), th, int(sid)) for t, th, sid in pr.tsv(os.path.join(parsed, 'samples.tsv'))]
		self.samples.sort()
		self.ticks = self.win('creativecommon.ServerTick')
		self.n_ticks = len(self.ticks)
		self.mean_tick = (sum(e['dur'] for e in self.ticks) / self.n_ticks) if self.ticks else (data['tick']['median'] or 0)
		self.has_pack = any(k.startswith('creativecommon.') for k in self.by)

	def pack(self, name):
		return self.win('creativecommon.' + name)

	def deep_windows(self):
		"""Deep windows: closed ones ('deep', t = start, until = end), plus an open one ('deep-start', until = planned
		end) that no closed window covers (the recording was dumped while it ran)."""
		out, opened = [], []
		for e in self.by.get('creativecommon.' + LEVEL_EVENT, []):
			lv = e.get('level') or ''
			if lv == 'deep':
				out.append((e['t'], e.get('until') or e['t']))
			elif lv == 'deep-start':
				opened.append((e['t'], e.get('until') or self.hi))
		for a, b in opened:
			if not any(x - 2000 <= a <= y for x, y in out):
				out.append((a, b))
		return sorted(out)

	def missing_reason(self, name, deep=False):
		"""Why a pack event has no data in the window, or None when it has some."""
		if self.pack(name):
			return None
		if not self.has_pack:
			return 'no pack events in this recording (Creative Common before 1.1.03, or not recorded with ce-server.jfc)'
		if self.types is None:
			return 'not recorded (parse cache without types.tsv; delete perf/parsed/<name>/ to re-parse)'
		if name not in self.types:
			return 'old jar: this Creative Common build does not define it'
		if self.types[name] == '0':
			return 'off in the recording settings (.jfc)'
		if deep and not self.deep_windows():
			return 'deep level off during the window (`/cdevperf deep <seconds>` or `tools/perf/sp.sh deep`)'
		if self.by.get('creativecommon.' + name):
			return 'recorded outside this window only (try --include-startup)'
		return 'hook not applied or never ran (`/cdevperf status` lists hooks that never ran)'

	def server_samples(self):
		for t, th, sid in self.samples:
			if th == 'Server thread' and self.lo <= t <= self.hi:
				yield t, sid


# ── the hooks' own time ──

def drop_hook_cost(c):
	"""Takes the entity and block entity hooks' own time out of the results (performance-and-server #21). Both time every
	call: one of the two clock reads falls inside the measured time, both inside the server tick. The other timed hooks
	time few calls (a stride) and only count towards the tick. Sets c.hook_ms_tick, None without a measured clock cost."""
	c.hook_ms_tick = None
	pair = next((e['timerPairNanos'] for e in reversed(c.by.get('creativecommon.' + COND_EVENT, [])) if e.get('timerPairNanos')), None)
	if not pair or not c.n_ticks:
		return
	reads = sum(e.get('timed') or 0 for t in c.by for e in c.win(t) if t.startswith('creativecommon.') and t != 'creativecommon.JeiFilterPart')
	for kind, stat in (('entities', 'EntityTypeTicks'), ('block_entities', 'BlockEntityTypeTicks')):
		calls = collections.Counter()
		for e in c.pack(stat):
			key = e.get('entityType') or e.get('blockEntityType') or '?'
			calls[key] += e.get('ticks') or 0
		reads += sum(calls.values())
		ce = (c.data.get('ce') or {}).get(kind)
		if not ce:
			continue
		half = pair / 2e6
		scale = lambda now, was: now / was if was else 0
		ce['hook_ms'] = min(ce['total_ms'], half * sum(calls.values()))
		ce['total_ms'] -= ce['hook_ms']
		by_mod = collections.Counter()
		for k, n in calls.items():
			by_mod[k.split(':')[0]] += n
		for rows, count in ((ce['types'], lambda x: calls[x['type']]), (ce['mods'], lambda x: by_mod[x['mod']])):
			for row in rows:
				now = max(0.0, row['total_ms'] - half * count(row))
				k = scale(now, row['total_ms'])
				for field in ('total_ms', 'ms_s', 'mean_us', 'pct'):
					if row.get(field):
						row[field] *= k
			rows.sort(key=lambda x: -x['total_ms'])
	c.hook_ms_tick = reads * pair / 1e6 / c.n_ticks


# ── run conditions ──

def conditions(c):
	d, info = c.data, c.data['info']
	rows = []
	rec = d['recording']
	rows.append(['recording', '%s, %s to %s (%.0f s in the window%s)' % (
		rec, clock(c.lo), clock(c.hi), c.secs, ', after the first tick' if d['window']['startup_cut'] else '')])
	rows.append(['sampling', 'every %.0f ms; %d server-thread samples' % (c.period, d['server']['samples'])])
	# level
	lv = c.by.get('creativecommon.' + LEVEL_EVENT, [])
	if lv:
		deep = c.deep_windows()
		rows.append(['level', 'normal, deep for %s' % ', '.join('%s to %s' % (clock(a)[11:], clock(b)[11:]) for a, b in deep)
					 if deep else 'normal'])
		cost = [e.get('deepCostPct') for e in lv if (e.get('level') == 'deep' and e.get('deepCostPct') is not None)]
		rows.append(['deep cost', '%.2f%% of server tick time (estimated by the pack: deep timer calls x nanoTime cost)' % max(cost)
					 if cost else 'not measured' + (' (no deep window closed inside the recording)' if deep else '')])
	else:
		rows.append(['level', 'normal only (no level events: Creative Common before T2)' if c.has_pack else 'no pack hooks'])
	side = sidecar(c)
	ce = c.by.get('creativecommon.' + COND_EVENT, [])
	if ce:
		e = ce[-1]
		rows.append(['render / simulation distance', '%s / %s (recorded)' % (e.get('renderDistance'), e.get('simulationDistance'))])
		if e.get('timerPairNanos'):
			rows.append(['hook timer', '%.0f ns per clock read pair (System.nanoTime); last strides: %s' % (
				e['timerPairNanos'], e.get('strides') or '-')])
		if c.hook_ms_tick is not None:
			rows.append(['hook cost', '%.2f ms per tick for the timed calls (mean tick %.2f ms, about %.2f without the hooks); entity and '
						 'block entity times below are without it' % (c.hook_ms_tick, c.mean_tick, max(0, c.mean_tick - c.hook_ms_tick))])
	elif side.get('start', {}).get('renderDistance'):
		s = side['start']
		rows.append(['render / simulation distance', '%s / %s (options.txt at recording start)' % (
			s.get('renderDistance'), s.get('simulationDistance'))])
	else:
		rows.append(['render / simulation distance', options_now(c)])
	# loaded chunks and players per dimension
	lt = c.pack('LevelTick')
	if lt:
		dims = collections.defaultdict(list)
		for e in lt:
			dims[e.get('dimension') or '?'].append(e.get('loadedChunks') or 0)
		rows.append(['loaded chunks', ', '.join('%s %.0f (max %d)' % (k.replace('minecraft:', ''), sum(v) / len(v), max(v))
												  for k, v in sorted(dims.items(), key=lambda kv: -max(kv[1])) if max(v))])
		rows.append(['players', str(max((e.get('players') or 0) for e in c.ticks) if c.ticks else '-')])
	else:
		rows.append(['loaded chunks', 'not recorded (%s)' % c.missing_reason('LevelTick')])
	for label, stat, key in (('entities ticked per tick', 'EntityTypeTicks', 'entityType'),
							 ('block entities ticked per tick', 'BlockEntityTypeTicks', 'blockEntityType')):
		ev = c.pack(stat)
		if ev and c.n_ticks:
			per = collections.Counter()
			for e in ev:
				per[e.get(key) or '?'] += e.get('ticks') or 0
			tot = sum(per.values()) / c.n_ticks
			rows.append([label, '%.0f; most: %s' % (tot, ', '.join('%s %.0f' % (k, v / c.n_ticks) for k, v in per.most_common(5)))])
		else:
			rows.append([label, 'not recorded (%s)' % c.missing_reason(stat)])
	# memory
	heap = [v for _, v in d['heap_series']]
	hm = info.get('heap_max_mb')
	rows.append(['heap', 'max %s MB; after GC median %s MB, highest %s MB' % (
		f(hm, 0), f(sorted(heap)[len(heap) // 2], 0) if heap else '-', f(max(heap), 0) if heap else '-')])
	pm = c.by.get('jdk.PhysicalMemory', [])
	if pm:
		used = [e.get('usedSize') or 0 for e in pm]
		rows.append(['RAM', '%.1f GB, used %.1f to %.1f GB' % ((pm[-1].get('totalSize') or 0) / 2 ** 30, min(used) / 2 ** 30,
															max(used) / 2 ** 30)])
	sw = []
	for ph in ('start', 'end'):
		m = side.get(ph, {}).get('memory', {})
		if 'SwapUsed' in m:
			sw.append('%s %.2f of %.1f GB' % (ph, m['SwapUsed'] / 2 ** 30, m['SwapTotal'] / 2 ** 30))
	if sw:
		rows.append(['swap used', ', '.join(sw)])
	else:
		cm = [e.get('swapMemoryUsage') for e in c.by.get('jdk.ContainerMemoryUsage', []) if e.get('swapMemoryUsage')]
		rows.append(['swap used', 'not recorded (no sidecar; record with `tools/perf/sp.sh wait`)' + (
			'; JFR container memory plus swap peaked at %.1f GB' % (max(cm) / 2 ** 30) if cm else '')])
	# other game JVMs: the recording's own process list (pids only), else the sidecar
	own = next((e.get('pid') for e in c.by.get('jdk.JVMInformation', [])), None)
	snaps = collections.defaultdict(set)
	for e in c.by.get('jdk.SystemProcess', []):
		if e.get('game') and str(e.get('pid')) != str(own):
			snaps[e['t']].add(e.get('pid'))
		else:
			snaps.setdefault(e['t'], set())
	others = [len(v) for v in snaps.values()]
	if others:
		rows.append(['other game JVMs', '%d (most at one time, JFR process list)' % max(others) if max(others)
					 else 'none (JFR process list)'])
	elif side:
		o = sorted({p for ph in ('start', 'end') for p in side.get(ph, {}).get('other_game_jvms', [])})
		rows.append(['other game JVMs', ('%d: pids %s' % (len(o), ', '.join(map(str, o)))) if o else 'none'])
	else:
		rows.append(['other game JVMs', 'not recorded'])
	rows.append(['JVM, CPU, OS', '%s; %s; %s' % (info.get('jvm', '?'), info.get('cpu', '?'), info.get('os', '?'))])
	rows.append(['attribution', '%d jars from %s' % (d['jar_count'], d['mods_dir'])])
	return '## Run conditions\n\n' + table(['', 'value'], rows)


def sidecar(c):
	rec = c.args.recording
	p = re.sub(r'\.jfr$', '', rec) + '.cond.json'
	if os.path.isfile(p):
		try:
			with open(p, encoding='utf8') as fh:
				return json.load(fh)
		except (OSError, ValueError):
			pass
	return {}


def options_now(c):
	"""options.txt of this instance, for a client recording made here: says whether it held during the recording."""
	path = os.path.join(pr.ROOT, 'options.txt')
	if not os.path.basename(c.args.recording).startswith('sp-') or not os.path.exists(path):
		return 'not recorded'
	vals = {}
	with open(path, encoding='utf8', errors='replace') as fh:
		for line in fh:
			k, _, v = line.strip().partition(':')
			if k in ('renderDistance', 'simulationDistance'):
				vals[k] = v
	mt = os.path.getmtime(path) * 1000
	when = ('options.txt unchanged since before the recording' if mt <= c.lo else
			'options.txt saved during the recording: value at its end' if mt <= c.hi else
			'options.txt changed after the recording: current value, may differ')
	return '%s / %s (%s)' % (vals.get('renderDistance', '?'), vals.get('simulationDistance', '?'), when)


# ── top causes ──

def cause_rows(c, cells, cell_loc, n_srv):
	rows = []
	for (ph, mod), k in cells.items():
		loc = cell_loc[(ph, mod)].most_common(1)
		ms = c.mean_tick * k / n_srv if n_srv else 0
		rows.append({'scope': ph, 'mod': mod, 'feature': '', 'loc': loc[0][0] if loc else '', 'ms': ms,
					 'share': pct_ci(k, n_srv), 'how': 'sampled'})
	ce = c.data.get('ce') or {}
	nt = c.n_ticks or 1
	for kind, scope in (('entities', 'entity'), ('block_entities', 'block entity')):
		for r in (ce.get(kind) or {}).get('types', [])[:10]:
			rows.append({'scope': scope, 'mod': r['mod'], 'feature': r['type'], 'loc': '%.1f per tick, longest %.1f ms' % (
				r['per_tick'], r['max_ms']), 'ms': r['total_ms'] / nt, 'share': '%.1f%%' % (r['pct'] or 0), 'how': 'measured'})
	for r in (ce.get('kubejs') or [])[:10]:
		rows.append({'scope': 'KubeJS', 'mod': r['source'].split(':')[0], 'feature': r['event'],
					 'loc': '%s:%s' % (r['source'], r['line']), 'ms': r['total_ms'] / nt, 'share': '%.1f%%' % (r['pct'] or 0),
					 'how': 'measured'})
	cw = ce.get('chunk_waits')
	if cw:
		rows.append({'scope': 'chunk waits', 'mod': cw['who'][0]['mod'] if cw.get('who') else '-', 'feature': 'waiting for chunks',
					 'loc': cw['who'][0]['site'] if cw.get('who') else '', 'ms': cw['waited_ms'] / nt,
					 'share': '%.1f%%' % (cw['pct'] or 0), 'how': 'measured'})
	rows += t2_cause_rows(c)
	gc = c.win('jdk.GarbageCollection')
	if gc and c.n_ticks:
		pause = sum(e.get('sumOfPauses') or 0 for e in gc)
		rows.append({'scope': 'garbage collection', 'mod': 'jvm', 'feature': '%d collections' % len(gc),
					 'loc': 'longest pause %.0f ms' % max(e.get('longestPause') or 0 for e in gc), 'ms': pause / nt,
					 'share': '-', 'how': 'measured (stops every thread)'})
	rows.sort(key=lambda r: -r['ms'])
	return rows


def top_causes(c, rows, limit=15):
	out = ['## Top causes: server tick\n',
		   'Ranked by milliseconds per tick (mean tick %.1f ms over %d ticks). Sampled rows are a tick phase and the mod whose '
		   'code ran (`minecraft/forge` = vanilla or Forge code); their milliseconds are the share times the mean tick. '
		   'Measured rows overlap them: an entity type is inside `entity tick`.\n' % (c.mean_tick, c.n_ticks)]
	out.append(table(['#', 'scope', 'mod', 'feature', 'where', 'ms/tick', 'share', 'how'],
					 [[i + 1, r['scope'], r['mod'], r['feature'], short(r['loc'], 70), f(r['ms'], 2), r['share'], r['how']]
					  for i, r in enumerate(rows[:limit])]))
	return '\n'.join(out)


# ── slow ticks ──

def slow_ticks(c, sample_info, threshold, limit=15):
	ticks = sorted((e for e in c.ticks if e['dur'] >= threshold), key=lambda e: -e['dur'])
	head = '## Slow ticks (%.0f ms and over)\n\n' % threshold
	if not c.ticks:
		return head + 'No per-tick events: %s. The 100-tick average peaked at %s ms.\n' % (
			c.missing_reason('ServerTick'), f(c.data['tick']['max'], 0))
	if not ticks:
		return head + 'None of the %d ticks in the window.\n' % c.n_ticks
	gcs = c.win('jdk.GarbageCollection')
	slow_e = c.pack('SlowEntityTick') + c.pack('SlowBlockEntityTick')
	waits = c.pack('ChunkWait')
	kjs = c.pack('KubeJSHandler')
	levels = c.pack('LevelTick')
	times = [s[0] for s in sample_info]
	rows = []
	causes = collections.Counter()
	for e in ticks:
		a, b = e['t'], e['t'] + e['dur']
		why = []
		gc = sum(g.get('sumOfPauses') or 0 for g in gcs if g['t'] < b and g['t'] + g['dur'] > a)
		if gc >= 1:
			why.append('GC %.0f ms' % gc)
			causes['GC'] += gc
		se = sorted((x for x in slow_e if a <= x['t'] <= b), key=lambda x: -(x.get('tickTime') or 0))
		if se:
			s_ms = sum(x.get('tickTime') or 0 for x in se)
			why.append('slow (block) entities %.0f ms: %s' % (s_ms, ', '.join('%s %.0f' % (
				x.get('entityType') or x.get('blockEntityType'), x.get('tickTime') or 0) for x in se[:3])))
			causes['slow entities, block entities'] += s_ms
		cw = [x for x in waits if a <= x['t'] <= b]
		if cw:
			w_ms = sum(x.get('waitTime') or 0 for x in cw)
			why.append('chunk wait %.0f ms (%d)' % (w_ms, len(cw)))
			causes['chunk waits'] += w_ms
		kj = [x for x in kjs if a <= x['t'] <= b]
		if kj:
			k_ms = sum(x['dur'] for x in kj)
			why.append('KubeJS %.0f ms (%s:%s)' % (k_ms, kj[0].get('source'), kj[0].get('line')))
			causes['KubeJS'] += k_ms
		lv = collections.Counter()
		for x in levels:
			if a <= x['t'] <= b:
				lv[(x.get('dimension') or '?').replace('minecraft:', '')] += x['dur']
		dim = ', '.join('%s %.0f' % kv for kv in lv.most_common(2) if kv[1] >= 1)
		# samples inside the tick
		i, j = bisect.bisect_left(times, a), bisect.bisect_right(times, b)
		ph = collections.Counter()
		mods = collections.Counter()
		loc = collections.Counter()
		for _, p, m, l in sample_info[i:j]:
			ph[p] += 1
			mods[m] += 1
			loc[l] += 1
		n = j - i
		samp = '; '.join(filter(None, [
			', '.join('%s %d%%' % (k, 100 * v // n) for k, v in ph.most_common(2)) if n else '',
			', '.join('%s %d%%' % (k, 100 * v // n) for k, v in mods.most_common(2) if k != pr.NOT_A_MOD) if n else '',
			short(loc.most_common(1)[0][0], 60) if n else '']))
		rows.append([clock(a)[11:], '%.0f' % ((a - c.lo) / 1000), '%.0f' % e['dur'], '; '.join(why) or '-', dim,
					 ('%d: ' % n + samp) if n else 'no samples'])
	total = sum(e['dur'] for e in ticks)
	per_s = len(sample_info) / c.secs if c.secs else 0
	out = [head, '%d of %d ticks (%.1f%%), %.1f s in all. Measured parts inside them: %s. The rest is in the sampled '
				 'columns: the server thread got %.0f of %.0f possible samples per second (JFR samples a few threads per '
				 'period), so a slow tick has few samples and its sampled columns are hints, not shares.\n' % (
		len(ticks), c.n_ticks, 100.0 * len(ticks) / c.n_ticks, total / 1000,
		', '.join('%s %.1f s' % (k, v / 1000) for k, v in causes.most_common()) or 'none', per_s, 1000 / c.period)]
	out.append(table(['time', 's', 'ms', 'measured inside', 'dimensions ms', 'samples: phases; mods; top method'],
					 rows[:limit]))
	if len(rows) > limit:
		out.append('\n%d more not listed.\n' % (len(rows) - limit))
	return '\n'.join(out)


# ── scope sections ──

def generic(c, name):
	"""Any pack event: group by its text fields, add up its counts and times."""
	ev = c.pack(name)
	if not ev:
		return ''
	skip = {'type', 't', 'dur', 'eventThread', 'stack'}
	keys = [k for k, v in ev[0].items() if k not in skip and isinstance(v, str)]
	nums = [k for k, v in ev[0].items() if k not in skip and isinstance(v, (int, float)) and not isinstance(v, bool)]
	agg = collections.defaultdict(lambda: collections.defaultdict(float))
	for e in ev:
		a = agg[tuple(e.get(k) for k in keys)]
		a['events'] += 1
		a['dur'] += e['dur']
		for k in nums:
			v = e.get(k) or 0
			if k.startswith(('longest', 'max')):
				a[k] = max(a[k], v)
			elif k not in ('x', 'y', 'z', 'line', 'tick', 'chunkX', 'chunkZ'):
				a[k] += v
	sort = 'time' if 'time' in nums else 'dur'
	cols = ['events'] + ([] if sort == 'time' else ['dur']) + [k for k in nums if k not in ('x', 'y', 'z', 'line', 'tick')]
	rows = sorted(agg.items(), key=lambda kv: -kv[1][sort])[:25]
	return '**%s** (measured, %d events)\n\n' % (name, len(ev)) + table(
		keys + cols + ['ms/s'], [list(k) + [f(v[col], 2 if isinstance(v[col], float) and v[col] < 100 else 0) for col in cols]
								 + [f(v[sort] / c.secs if c.secs else 0, 2)] for k, v in rows])


def measured_block(c, key, normal, deep, renderer=None):
	out = []
	present = [n for n in normal + deep if c.pack(n)]
	if present:
		body = renderer(c) if renderer else ''.join(generic(c, n) + '\n' for n in present)
		out.append(body)
	out.append(missing_line(c, normal, deep))
	return '\n'.join(out)


def missing_line(c, normal, deep, tail=''):
	"""One line per reason: 'Measured data missing (old jar: ...): `A`, `B` (deep).'"""
	why = collections.OrderedDict()
	for name in normal + deep:
		r = c.missing_reason(name, deep=name in deep)
		if r:
			why.setdefault(r, []).append('`%s`%s' % (name, ' (deep)' if name in deep else ''))
	if not why:
		return ''
	return ' '.join('Measured data missing (%s): %s.' % (r, ', '.join(ns)) for r, ns in why.items()) + tail + '\n'


def render_entities(c, kind):
	ce = (c.data.get('ce') or {}).get(kind)
	if not ce:
		return ''
	out = ['Measured: %.0f ms in all, %.2f ms per tick%s.\n' % (ce['total_ms'], ce['total_ms'] / (c.n_ticks or 1),
			', without %.2f ms per tick of the hook\'s own clock reads' % (ce['hook_ms'] / (c.n_ticks or 1)) if ce.get('hook_ms') else '')]
	out.append(table(['type', 'mod', 'per tick', 'ms/s', 'mean us', 'longest ms', 'share of tick'],
					 [[r['type'], r['mod'], f(r['per_tick'], 1), f(r['ms_s'], 2), f(r['mean_us'], 0), f(r['max_ms'], 1),
					   '%.1f%%' % (r['pct'] or 0)] for r in ce['types'][:15]]))
	if ce['slow']:
		out.append('\nSlow single ticks (%d), by place:\n' % ce['slow_count'])
		out.append(table(['type', 'dimension', 'position', 'count', 'longest ms', 'first s', 'last s'],
						 [[r['type'], r['dim'], r['pos'], r['count'], f(r['max_ms'], 1), f(r['first'], 0), f(r['last'], 0)]
						  for r in ce['slow'][:10]]))
	return '\n'.join(out)


def render_kubejs(c):
	k = (c.data.get('ce') or {}).get('kubejs')
	if not k:
		return ''
	return 'Measured: %.0f ms in all, %.2f ms per tick (server-thread calls).\n\n' % (
		c.data['ce']['kubejs_total_ms'], c.data['ce']['kubejs_total_ms'] / (c.n_ticks or 1)) + table(
		['event', 'script:line', 'calls', 'ms/s', 'mean us', 'longest ms', 'over 5 ms', 'share of tick'],
		[[r['event'], '%s:%s' % (r['source'], r['line']), r['calls'], f(r['ms_s'], 2), f(r['mean_us'], 0), f(r['max_ms'], 1),
		  r['slow'], '%.1f%%' % (r['pct'] or 0)] for r in k[:15]])


def render_chunk_waits(c):
	cw = (c.data.get('ce') or {}).get('chunk_waits')
	if not cw:
		return ''
	out = ['Measured: %d requests, %.0f ms waited (%.1f%% of tick time), longest %.1f ms, %d waits over 1 ms.\n' % (
		cw['requests'], cw['waited_ms'], cw['pct'] or 0, cw['longest_ms'], cw['slow'])]
	out.append(table(['mod', 'call site', 'phase', 'count', 'ms', 'longest ms', 'dimensions'],
					 [[r['mod'], short(r['site'], 70), r['phase'], r['count'], f(r['total_ms'], 0), f(r['max_ms'], 1), r['dims']]
					  for r in cw['who'][:10]]))
	return '\n'.join(out)


# T2 events (perf.md 3.8): per event the fields to group by and a caption. Totals add 'time' (and 'self', time without
# the timed hooks nested inside), counts add up, 'longest' is the maximum. Slow-call events list places.
T2_TOTALS = {
	'RandomTickStats': (['dimension', 'kind', 'id'], 'Random ticks per block or fluid and dimension (after the idle random tick rules)'),
	'WeatherStats': (['dimension'], 'Chunk ticks per dimension: weather (thunder, ice and snow, precipitation) and the random tick loop'),
	'SpawnStats': (['dimension', 'category'], 'Spawning per dimension and mob category (attempts: a position with a player in range)'),
	'SpawnAttempt': (['category', 'entityType', 'result'], 'Spawn attempts by entity type and result'),
	'FunctionStats': (['function'], 'Datapack functions (outermost call; nested functions are inside)'),
	'CommandBlockStats': (['dimension', 'position', 'command'], 'Command blocks by position'),
	'FunctionLine': (['function', 'entry', 'command'], 'Function lines (time of the line alone)'),
	'ScheduledTickStats': (['dimension', 'kind', 'id'], 'Scheduled block and fluid ticks'),
	'NeighborUpdateStats': (['dimension', 'id'], 'Neighbor updates by receiving block'),
	'ListenerStats': (['event', 'listener', 'mod'], 'Forge event listeners (server thread)'),
	'PathfindStats': (['entityType'], 'Path searches per entity type'),
	'GoalStats': (['entityType', 'goal', 'phase'], 'AI goals: canUse checks and goal ticks'),
}
T2_SLOW = {
	'RandomTickSlow': (['dimension', 'kind', 'id'], 'tickTime', 'Slow random ticks (over 0.5 ms), by place'),
	'ScheduledTickSlow': (['dimension', 'kind', 'id'], 'tickTime', 'Slow scheduled ticks and neighbor updates (over 0.5 ms), by place'),
	'PathSlow': (['dimension', 'entityType', 'found'], 'searchTime', 'Slow path searches (over 2 ms), by place'),
	'ListenerSlow': (['event', 'listener', 'mod'], 'callTime', 'Slow listener calls (over 2 ms, any thread), with who posted the event'),
	'RendererSlow': (['kind', 'id', 'renderer'], 'callTime', 'Slow render calls (over 1 ms), by place'),
}
T2_SKIP_SUM = ('entry', 'x', 'y', 'z')


def t2_totals(c, name, limit=20):
	ev = c.pack(name)
	if not ev:
		return ''
	keys, caption = T2_TOTALS[name]
	nums = [k for k, v in ev[0].items() if k not in keys and k not in ('type', 't', 'dur', 'eventThread', 'stack')
			and isinstance(v, (int, float)) and not isinstance(v, bool)]
	agg = collections.defaultdict(lambda: collections.defaultdict(float))
	for e in ev:
		a = agg[tuple(e.get(k) for k in keys)]
		for k in nums:
			v = e.get(k) or 0
			a[k] = max(a[k], v) if k.startswith('longest') else a[k] + v
	sort = 'self' if 'self' in nums else 'time' if 'time' in nums else 'count'
	tick_ms = c.mean_tick * c.n_ticks if c.n_ticks else 0
	order = [k for k in ('calls', 'chunks', 'timed', 'attempts', 'spawns', 'commands', 'noPath', 'count') if k in nums]
	timed = 'time' in nums
	head = keys + order + (['ms/tick', 'self ms/tick' if 'self' in nums else None, 'mean us', 'longest ms', 'share of tick']
						   if timed else [])
	head = [h for h in head if h]
	rows = []
	for k, a in sorted(agg.items(), key=lambda kv: -kv[1][sort])[:limit]:
		r = [str(x) for x in k] + [f(a[o], 0) for o in order]
		if timed:
			n = a.get('calls') or a.get('chunks') or 0
			r += [f(a['time'] / (c.n_ticks or 1), 3)] + ([f(a['self'] / (c.n_ticks or 1), 3)] if 'self' in nums else [])
			r += [f(1000 * a['time'] / n, 1) if n else '-', f(a.get('longest', 0), 2),
				  '%.2f%%' % (100 * a['time'] / tick_ms) if tick_ms else '-']
		rows.append(r)
	extra = ''
	if name == 'WeatherStats':
		loop = sum(a.get('randomTickLoop', 0) for a in agg.values())
		extra = '\nRandom tick loop in all: %.3f ms per tick (the random ticks above plus picking positions).\n' % (loop / (c.n_ticks or 1))
	more = ' (top %d of %d)' % (limit, len(agg)) if len(agg) > limit else ''
	how = 'measured'
	if 'timed' in nums:
		calls = sum(a.get('calls') or a.get('chunks') or 0 for a in agg.values())
		timed = sum(a.get('timed', 0) for a in agg.values())
		if calls and timed < calls:
			how = 'measured on %.1f%% of the calls (a timing stride; times scaled to all calls)' % (100.0 * timed / calls)
	return '**%s**%s (%s, `%s`)\n\n' % (caption, more, how, name) + table(head, rows) + extra


def t2_slow(c, name, limit=12):
	ev = c.pack(name)
	if not ev:
		return ''
	keys, tf, caption = T2_SLOW[name]
	agg = collections.OrderedDict()
	for e in ev:
		if name == 'ListenerSlow':
			place = poster(c, e)
		else:
			place = '%s %s %s' % (e.get('x'), e.get('y'), e.get('z'))
		k = tuple(str(e.get(x)) for x in keys) + (place,)
		a = agg.setdefault(k, [0, 0.0, 0.0, e['t'], e['t']])
		v = e.get(tf) or 0
		a[0] += 1
		a[1] += v
		a[2] = max(a[2], v)
		a[4] = e['t']
	rows = [list(k) + [a[0], f(a[1], 1), f(a[2], 2), f((a[3] - c.lo) / 1000, 0), f((a[4] - c.lo) / 1000, 0)]
			for k, a in sorted(agg.items(), key=lambda kv: -kv[1][1])[:limit]]
	return '**%s** (deep, %d calls, `%s`)\n\n' % (caption, len(ev), name) + table(
		keys + ['posted from' if name == 'ListenerSlow' else 'position', 'count', 'ms', 'longest ms', 'first s', 'last s'], rows)


def poster(c, e):
	"""The first frame below the event bus in a ListenerSlow stack: who posted the event."""
	frames, _ = (c.stacks or {}).get(e.get('stack', -1), ([], False))
	for fr in frames:
		if 'PerfListeners' in fr or 'net.minecraftforge.eventbus.' in fr:
			continue
		return short(c.at.pretty(fr), 70) if c.at else short(fr, 70)
	return '?'


def render_t2(c, key):
	_, _, _, normal, deep = next(s for s in SCOPES if s[0] == key)
	out = []
	body = [t2_totals(c, n) if n in T2_TOTALS else t2_slow(c, n) if n in T2_SLOW else generic(c, n) for n in normal]
	body = [b for b in body if b]
	if body:
		out.append('Normal level:\n')
		out += [b + '\n' for b in body]
	dbody = [t2_totals(c, n) if n in T2_TOTALS else t2_slow(c, n) if n in T2_SLOW else generic(c, n) for n in deep]
	dbody = [b for b in dbody if b]
	if dbody:
		win = c.deep_windows()
		out.append('Deep level (%s):\n' % (', '.join('%s to %s' % (clock(a)[11:], clock(b)[11:]) for a, b in win)
											  if win else 'events present, no window mark'))
		out += [b + '\n' for b in dbody]
	return '\n'.join(out)


def t2_cause_rows(c):
	"""Measured T2 rows for the top causes: the biggest ids per hook, by self time where there is one."""
	rows = []
	nt = c.n_ticks or 1
	tick_ms = c.mean_tick * c.n_ticks if c.n_ticks else 0
	for name, scope, fields in (('RandomTickStats', 'random tick', ('id', 'dimension')),
								('WeatherStats', 'weather', ('dimension',)),
								('SpawnStats', 'spawning', ('category', 'dimension')),
								('FunctionStats', 'function', ('function',)),
								('CommandBlockStats', 'command block', ('position', 'dimension')),
								('ScheduledTickStats', 'scheduled tick', ('id', 'dimension')),
								('NeighborUpdateStats', 'neighbor update', ('id', 'dimension')),
								('ListenerStats', 'event listener', ('listener', 'event')),
								('PathfindStats', 'pathfinding', ('entityType',))):
		agg = collections.defaultdict(lambda: [0.0, 0.0, 0.0, 0, 0])
		for e in c.pack(name):
			a = agg[tuple(e.get(k) for k in fields)]
			a[0] += e.get('self', e.get('time')) or 0
			a[1] += e.get('time') or 0
			a[2] = max(a[2], e.get('longest') or 0)
			n = e.get('calls') or e.get('chunks') or 0
			a[3] += n
			a[4] += e.get('timed', n) or 0
		for k, a in sorted(agg.items(), key=lambda kv: -kv[1][0])[:5]:
			feat = str(k[0])
			mod = ''
			if name in ('RandomTickStats', 'FunctionStats', 'ScheduledTickStats', 'NeighborUpdateStats', 'PathfindStats') and ':' in feat:
				mod = feat.split(':')[0]
			elif name == 'ListenerStats':
				mod = next((e.get('mod') for e in c.pack(name) if e.get('listener') == k[0]), '') or ''
			unit = 'chunks' if name == 'WeatherStats' else 'calls'
			rows.append({'scope': scope, 'mod': mod or '-', 'feature': feat,
						 'loc': '; '.join([', '.join(str(x) for x in k[1:])] if len(k) > 1 else [])
						 + ('; ' if len(k) > 1 else '') + '%d %s, longest %.1f ms' % (a[3], unit, a[2]),
						 'ms': a[0] / nt, 'share': '%.1f%%' % (100 * a[0] / tick_ms) if tick_ms else '-',
						 'how': ('measured (self)' if name not in ('WeatherStats', 'SpawnStats', 'FunctionStats',
																  'CommandBlockStats', 'ListenerStats', 'PathfindStats')
								 else 'measured') + (', %.0f%% timed' % (100.0 * a[4] / a[3]) if a[3] and a[4] < a[3] else '')})
	return rows


# ── client frames (T4, perf.md 3.11) ──

# ClientFrame fields that split a frame, in report order: (field, label). They add up to the frame.
FRAME_PARTS = [('tickTime', 'client ticks'), ('tasks', 'scheduled tasks'), ('chunkLayers', 'chunk layers'),
			   ('chunkSetup', 'chunk setup (culling, rebuild scheduling, uploads)'), ('entities', 'entities'),
			   ('blockEntities', 'block entities'), ('particles', 'particles'), ('skyWeather', 'sky and weather'),
			   ('lighting', 'client lighting'), ('gui', 'GUI, screens, toasts'), ('other', 'other'),
			   ('swap', 'buffer swap (waits for vsync or the GPU)'), ('fpsWait', 'frame limiter')]


def pctl(sorted_vals, p):
	if not sorted_vals:
		return None
	k = min(len(sorted_vals) - 1, max(0, int(round(p / 100.0 * (len(sorted_vals) - 1)))))
	return sorted_vals[k]


def render_samples(c):
	"""(t, mod, method) per render-thread CPU sample in the window, in time order (cached)."""
	if getattr(c, '_render_samples', None) is None:
		out = []
		for t, th, sid in c.samples:
			if th not in RENDER_THREADS or not (c.lo <= t <= c.hi):
				continue
			frames, _ = (c.stacks or {}).get(sid, ([], False))
			if c.at and frames:
				w, _, i = c.at.blame(frames)
				loc = c.at.pretty(frames[i]) if 0 <= i < len(frames) else c.at.pretty(frames[0])
			else:
				w, loc = pr.NOT_A_MOD, frames[0] if frames else '?'
			out.append((t, w, loc))
		out.sort()
		c._render_samples = out
	return c._render_samples


def client_frame_stats(c):
	ev = c.pack('ClientFrame')
	if not ev:
		return None
	n = len(ev)
	iv = sorted(e.get('interval') or 0 for e in ev if (e.get('interval') or 0) > 0)
	fr = sorted(e.get('frame') or 0 for e in ev)
	tot = sum(fr) or 1
	parts = {k: sum(e.get(k) or 0 for e in ev) for k, _ in FRAME_PARTS}
	return {'n': n, 'iv': iv, 'fr': fr, 'tot': tot, 'parts': parts, 'cpu': sum(e.get('cpu') or 0 for e in ev),
			'level': sum(e.get('level') or 0 for e in ev), 'renders': sum(e.get('levelRenders') or 0 for e in ev)}


def client_causes(c, limit=15):
	"""Top causes for the client frame: measured stages (self time), renderers and listeners, ms per frame."""
	fs = client_frame_stats(c)
	if not fs:
		return ''
	nf = fs['n']
	rows = []
	agg = collections.defaultdict(lambda: [0.0, 0, ''])
	for e in c.pack('RenderStageStats'):
		a = agg[(e.get('context'), e.get('stage'))]
		a[0] += e.get('time') or 0
		a[1] += e.get('calls') or 0
		a[2] = e.get('group') or ''
	for (ctx, st), a in agg.items():
		if a[2] in ('swap', 'frame limiter'):
			continue  # waiting, not CPU work: in the frame split above
		rows.append(['stage', a[2], '%s / %s' % (ctx, st), '%d calls' % a[1], a[0] / nf, 'measured (self)'])
	ragg = collections.defaultdict(lambda: [0.0, 0, 0, '', ''])
	for e in c.pack('RendererStats'):
		a = ragg[(e.get('kind'), e.get('id'))]
		a[0] += e.get('time') or 0
		a[1] += e.get('calls') or 0
		a[2] += e.get('timed') or 0
		a[3], a[4] = e.get('mod') or '?', e.get('renderer') or '?'
	for (kind, typ), a in ragg.items():
		rows.append(['%s renderer' % kind, a[3], typ, short(a[4], 50), a[0] / nf,
					 'measured' + (', %.0f%% timed' % (100.0 * a[2] / a[1]) if a[1] and a[2] < a[1] else '')])
	lagg = collections.defaultdict(lambda: [0.0, 0, 0, ''])
	for e in c.pack('ClientListenerStats'):
		a = lagg[(e.get('listener'), e.get('event'))]
		a[0] += e.get('time') or 0
		a[1] += e.get('calls') or 0
		a[2] += e.get('timed') or 0
		a[3] = e.get('mod') or '?'
	for (li, evn), a in lagg.items():
		rows.append(['listener', a[3], short(li, 60), evn.split('.')[-1].replace('$', '.'), a[0] / nf,
					 'measured' + (', %.0f%% timed' % (100.0 * a[2] / a[1]) if a[1] and a[2] < a[1] else '')])
	rows.sort(key=lambda r: -r[4])
	mean = fs['tot'] / nf
	out = ['## Top causes: client frame\n',
		   'Ranked by milliseconds per frame (mean frame %.2f ms of CPU and waiting over %d frames). Stages are self times of '
		   'the profiler sections (they add up to the frame); renderers and listeners are inside stages (an entity type is '
		   'inside `level render / entities`, a Flywheel listener inside a chunk layer). Waiting (buffer swap, frame '
		   'limiter) is left out.\n' % (mean, nf)]
	out.append(table(['#', 'scope', 'mod or group', 'feature', 'where', 'ms/frame', 'share of frame', 'how'],
					 [[i + 1, r[0], r[1], r[2], r[3], f(r[4], 3), '%.1f%%' % (100 * r[4] / mean) if mean else '-', r[5]]
					  for i, r in enumerate(rows[:limit])]))
	return '\n'.join(out)


def long_frames(c, threshold, limit=15):
	ev = sorted((e for e in c.pack('ClientFrame') if (e.get('frame') or 0) >= threshold), key=lambda e: -(e.get('frame') or 0))
	head = '**Long frames (%.0f ms and over)**\n\n' % threshold
	if not ev:
		return head + 'None of the %d frames.\n' % len(c.pack('ClientFrame'))
	gcs = c.win('jdk.GarbageCollection')
	slow_r = c.pack('RendererSlow')
	slow_l = c.pack('ListenerSlow')
	rs = render_samples(c)
	times = [s[0] for s in rs]
	rows = []
	causes = collections.Counter()
	for e in ev:
		a, b = e['t'], e['t'] + (e.get('frame') or e['dur'])
		why = []
		parts = sorted(((e.get(k) or 0, lab) for k, lab in FRAME_PARTS), reverse=True)
		why.append(', '.join('%s %.0f' % (lab.split(' (')[0], v) for v, lab in parts[:3] if v >= 1))
		for v, lab in parts[:2]:
			if v >= 1:
				causes[lab.split(' (')[0]] += v
		gc = sum(g.get('sumOfPauses') or 0 for g in gcs if g['t'] < b and g['t'] + g['dur'] > a)
		if gc >= 1:
			why.append('GC %.0f ms' % gc)
			causes['GC'] += gc
		sr = [x for x in slow_r if a <= x['t'] <= b]
		if sr:
			why.append('slow renders %.0f ms: %s' % (sum(x.get('callTime') or 0 for x in sr), ', '.join(
				'%s %.0f' % (x.get('id'), x.get('callTime') or 0) for x in sorted(sr, key=lambda x: -(x.get('callTime') or 0))[:2])))
		sl = [x for x in slow_l if a <= x['t'] <= b]
		if sl:
			why.append('slow listeners %.0f ms (%s)' % (sum(x.get('callTime') or 0 for x in sl), short(sl[0].get('listener') or '?', 40)))
		i, j = bisect.bisect_left(times, a), bisect.bisect_right(times, b)
		mods, loc = collections.Counter(), collections.Counter()
		for _, m, l in rs[i:j]:
			mods[m] += 1
			loc[l] += 1
		n = j - i
		samp = ('%d: %s; %s' % (n, ', '.join('%s %d' % kv for kv in mods.most_common(2)),
								short(loc.most_common(1)[0][0], 50))) if n else 'no samples'
		rows.append([clock(a)[11:], '%.0f' % ((a - c.lo) / 1000), '%.0f' % (e.get('frame') or 0),
					 '%.0f' % (e.get('interval') or 0), '; '.join(x for x in why if x) or '-',
					 short(e.get('sections') or '-', 90), samp])
	out = [head, '%d of %d frames, %.1f s in all. Biggest measured parts inside them: %s. Sections are the frame\'s biggest '
				 'profiler sections by self time; samples are render-thread CPU samples inside the frame (hints).\n' % (
		len(ev), len(c.pack('ClientFrame')), sum(e.get('frame') or 0 for e in ev) / 1000,
		', '.join('%s %.1f s' % (k, v / 1000) for k, v in causes.most_common(5)) or 'none')]
	out.append(table(['time', 's', 'ms', 'interval ms', 'measured parts; GC; slow calls', 'top sections (ms)',
					  'samples: mods; top method'], rows[:limit]))
	if len(rows) > limit:
		out.append('\n%d more not listed.\n' % (len(rows) - limit))
	return '\n'.join(out)


def render_client(c):
	fs = client_frame_stats(c)
	out = []
	hooks = c.pack('ClientHooks')
	if hooks:
		h = hooks[-1]
		out.append('Client: render distance %s, simulation distance %s, frame rate limit %s%s, vsync %s, graphics %s, '
				   'window %s, %s; timer pair %.0f ns; strides: %s.\n' % (
			h.get('renderDistance'), h.get('simulationDistance'), h.get('fpsLimit'),
			' (none)' if (h.get('fpsLimit') or 0) >= 260 else '', 'on' if h.get('vsync') else 'off', h.get('graphics'),
			h.get('window'), 'integrated server' if h.get('integratedServer') else 'remote server or title screen',
			h.get('timerPairNanos') or 0, h.get('strides') or '-'))
	if fs:
		iv, fr, nf = fs['iv'], fs['fr'], fs['n']
		mean_iv = sum(iv) / len(iv) if iv else 0
		out.append('**Frames** (measured, %d frames, `ClientFrame`): %s fps mean, 1%% low %s fps; frame interval median %s ms, '
				   'p90 %s, p99 %s, p99.9 %s, longest %s ms. %d level renders (%.2f per frame; more than 1: portal views).\n' % (
			nf, f(1000 / mean_iv, 0) if mean_iv else '-', f(1000 / pctl(iv, 99), 0) if iv and pctl(iv, 99) else '-',
			f(pctl(iv, 50), 1), f(pctl(iv, 90), 1), f(pctl(iv, 99), 1), f(pctl(iv, 99.9), 1), f(iv[-1] if iv else None, 0),
			fs['renders'], fs['renders'] / nf))
		tot = fs['tot']
		swap, fps = fs['parts']['swap'], fs['parts']['fpsWait']
		out.append('CPU time %.2f ms per frame, waiting %.2f ms (buffer swap %.2f, frame limiter %.2f). GPU time is not '
				   'measured: a GPU-bound frame shows as a long buffer swap (the driver waits there), and with vsync on the swap '
				   'also holds the wait for the next refresh.\n' % (fs['cpu'] / nf, (swap + fps) / nf, swap / nf, fps / nf))
		out.append(table(['part of the frame', 'ms/frame', 'share'],
						 [[lab, f(fs['parts'][k] / nf, 3), '%.1f%%' % (100.0 * fs['parts'][k] / tot)] for k, lab in FRAME_PARTS]
						 + [['(level render in all: layers, setup, entities, ... above)', f(fs['level'] / nf, 3),
							 '%.1f%%' % (100.0 * fs['level'] / tot)]]))
		out.append('\n' + long_frames(c, getattr(c.args, 'slow_frame', None) or 50.0))
	st = c.pack('RenderStageStats')
	if st:
		nf = fs['n'] if fs else max(1, int(c.secs * 60))
		agg = collections.defaultdict(lambda: [0.0, 0, 0.0, 0, ''])
		for e in st:
			a = agg[(e.get('context'), e.get('stage'))]
			a[0] += e.get('time') or 0
			a[1] += e.get('calls') or 0
			a[2] = max(a[2], e.get('longest') or 0)
			a[3] += e.get('frames') or 0
			a[4] = e.get('group') or ''
		tot = sum(a[0] for a in agg.values()) or 1
		rows = sorted(agg.items(), key=lambda kv: -kv[1][0])
		out.append('\n**Render stages** (measured self time per profiler section and measured part, `RenderStageStats`; '
				   'top 30 of %d)\n\n' % len(rows) + table(
			['context', 'stage', 'group', 'calls per frame', 'ms/frame', 'longest ms', 'share'],
			[[k[0], k[1], a[4], f(a[1] / nf, 2), f(a[0] / nf, 3), f(a[2], 2), '%.1f%%' % (100 * a[0] / tot)] for k, a in rows[:30]]))
	rv = c.pack('RendererStats')
	if rv:
		nf = fs['n'] if fs else max(1, int(c.secs * 60))
		agg = collections.defaultdict(lambda: [0.0, 0, 0, 0.0, '', ''])
		for e in rv:
			a = agg[(e.get('kind'), e.get('id'))]
			a[0] += e.get('time') or 0
			a[1] += e.get('calls') or 0
			a[2] += e.get('timed') or 0
			a[3] = max(a[3], e.get('longest') or 0)
			a[4], a[5] = e.get('mod') or '?', e.get('renderer') or '?'
		calls, timed = sum(a[1] for a in agg.values()), sum(a[2] for a in agg.values())
		how = 'measured' if timed >= calls else 'measured on %.1f%% of the calls (a timing stride; times scaled to all calls)' % (
			100.0 * timed / calls if calls else 0)
		rows = sorted(agg.items(), key=lambda kv: -kv[1][0])
		out.append('\n**Renderers per entity and block entity type** (%s, `RendererStats`; completed render calls, culled ones '
				   'are not counted; top 25 of %d)\n\n' % (how, len(rows)) + table(
			['kind', 'type', 'mod', 'renderer', 'per frame', 'ms/frame', 'mean us', 'longest ms'],
			[[k[0], k[1], a[4], short(a[5], 60), f(a[1] / nf, 1), f(a[0] / nf, 3), f(1000 * a[0] / a[1], 1) if a[1] else '-',
			  f(a[3], 2)] for k, a in rows[:25]]))
	tk = c.pack('ClientTickStats')
	if tk:
		n = sum(e.get('ticks') or 0 for e in tk)
		t = sum(e.get('time') or 0 for e in tk)
		out.append('\n**Client ticks** (measured, `ClientTickStats`): %d ticks (%.1f per second), mean %s ms, longest %s ms, '
				   'at most %d in one frame (a frame catches up on missed ticks after a stall).\n' % (
			n, n / len(tk), f(t / n, 2) if n else '-', f(max(e.get('longest') or 0 for e in tk), 1),
			max(e.get('mostPerFrame') or 0 for e in tk)))
	ls = c.pack('ClientListenerStats')
	if ls:
		nf = fs['n'] if fs else max(1, int(c.secs * 60))
		agg = collections.defaultdict(lambda: [0.0, 0, 0, 0.0, ''])
		for e in ls:
			a = agg[(e.get('listener'), e.get('event'))]
			a[0] += e.get('time') or 0
			a[1] += e.get('calls') or 0
			a[2] += e.get('timed') or 0
			a[3] = max(a[3], e.get('longest') or 0)
			a[4] = e.get('mod') or '?'
		calls, timed = sum(a[1] for a in agg.values()), sum(a[2] for a in agg.values())
		how = 'measured' if timed >= calls else 'measured on %.1f%% of the calls (scaled)' % (100.0 * timed / calls if calls else 0)
		rows = sorted(agg.items(), key=lambda kv: -kv[1][0])
		out.append('\n**Event listeners on the render thread** (%s, `ClientListenerStats`; top 20 of %d)\n\n' % (how, len(rows)) + table(
			['listener', 'event', 'module', 'calls per frame', 'ms/frame', 'longest ms'],
			[[short(k[0], 70), (k[1] or '').split('.')[-1].replace('$', '.'), a[4], f(a[1] / nf, 2), f(a[0] / nf, 3), f(a[3], 2)]
			 for k, a in rows[:20]]))
	cb = c.pack('ChunkBuildStats')
	if cb:
		n = sum(e.get('builds') or 0 for e in cb)
		t = sum(e.get('time') or 0 for e in cb)
		out.append('\n**Chunk builds** (measured on the builder threads, `ChunkBuildStats`): %d section meshes (%.1f per second), '
				   'mean %s ms, longest %s ms, %.0f ms of builder time per second (seconds with builds) over up to %d threads. Not frame time: the '
				   'render thread only schedules and uploads them (`chunk setup`).\n' % (
			n, n / len(cb), f(t / n, 2) if n else '-', f(max(e.get('longest') or 0 for e in cb), 1),
			t / len(cb), max(e.get('threads') or 0 for e in cb)))
	sl = t2_slow(c, 'RendererSlow')
	win = c.deep_windows()
	if win and not sl:
		sl = 'No render call took 1 ms or more.\n'
	if sl:
		out.append('\nDeep level (%s):\n\n' % (', '.join('%s to %s' % (clock(a)[11:], clock(b)[11:]) for a, b in win)
											   if win else 'events present, no window mark') + sl)
	if hooks:
		h = hooks[-1]
		out.append('\nHooks that never ran (of %d frames, %d in a level): %s.\n' % (
			h.get('frames') or 0, h.get('levelFrames') or 0, h.get('notRun') or 'none'))
		out.append('Other mods\' mixins on the hooked methods (from `@MixinMerged`): %s.\n' % (h.get('others') or '-'))
	return '\n'.join(out)


RENDERERS = {
	'entities': lambda c: render_entities(c, 'entities'),
	'block_entities': lambda c: render_entities(c, 'block_entities'),
	'kubejs': render_kubejs,
	'chunk_waits': render_chunk_waits,
	'client': render_client,
}
for _k in ('random_ticks', 'spawning', 'functions', 'scheduled', 'listeners', 'ai'):
	RENDERERS[_k] = (lambda k: lambda c: render_t2(c, k))(_k)
import report_t3  # noqa: E402  T3 world generation and lighting (perf.md 3.10)
RENDERERS['worldgen'] = report_t3.render_worldgen
RENDERERS['lighting'] = report_t3.render_lighting


def sampled_phase_block(c, phases):
	srv = c.data['server']
	n = srv['samples']
	out = []
	for ph in phases:
		r = next((x for x in srv['phases'] if x['phase'] == ph), None)
		if not r:
			out.append('Sampled: no server-thread samples in `%s`.\n' % ph)
			continue
		out.append('Sampled: `%s` %.1f%% +/- %.1f of server-thread samples (about %.2f ms per tick); mods inside: %s.\n' % (
			ph, r['pct'], r['ci'], c.mean_tick * r['pct'] / 100, ', '.join('%s %.0f%%' % (m, p) for m, p in r['mods'])))
	return '\n'.join(out)


def sampled_frames_block(c, matches, frame_hits, n):
	out = []
	for label, prefix in matches:
		k = frame_hits.get(prefix, 0)
		out.append('Sampled: %s (`%s*` on the stack) %s of server-thread samples.\n' % (label, prefix, pct_ci(k, n)))
	return '\n'.join(out)


def sampled_handlers(c):
	h = c.data['server']['handlers']
	if not h:
		return 'Sampled: no Forge event handler frames on the server thread.\n'
	return 'Sampled stand-in: the Forge handler each server-thread sample ran under.\n\n' + table(
		['handler', 'mod', 'share', 'event source'],
		[[short(r['handler'], 80), r['mod'], '%.1f%%' % r['pct'], short(r['source'], 60)] for r in h[:12]])


def sampled_worldgen(c):
	out = []
	cg = c.data['chunkgen']
	if cg:
		out.append("Minecraft's own per-chunk timing (`minecraft.ChunkGeneration`, measured per status):\n")
		out.append(table(['status', 'chunks', 'total s', 'mean ms'],
						 [[r['status'], r['count'], f(r['total_s'], 1), f(r['mean_ms'], 1)] for r in cg[:12]]))
	g = next((x for x in c.data['groups'] if x['group'] == 'Worker-Main'), None)
	if g:
		out.append('\nSampled: worldgen workers (`Worker-Main`) %.1f%% of all samples; mods: %s.\n' % (
			g['pct'], ', '.join('%s %.0f%%' % (m['mod'], m['pct']) for m in g['mods'][:6])))
	dens = report_t3.sampled_density(c)
	if dens:
		out.append(dens)
	return '\n'.join(out) or 'Sampled: no chunk generation in the window.\n'


def dedicated_recording(c):
	"""True when the run conditions say dedicated; without them, when no render thread was sampled."""
	cond = c.pack(COND_EVENT)
	if cond:
		return any(e.get('dedicated') for e in cond)
	return not any(x['group'] == 'Render thread' for x in c.data.get('groups') or [])


def sampled_client(c):
	out = []
	for name in RENDER_THREADS:
		g = next((x for x in c.data['groups'] if x['group'] == name), None)
		if g:
			out.append('Sampled: render thread %.1f%% of all samples; mods: %s.\n' % (
				g['pct'], ', '.join('%s %.1f%%' % (m['mod'], m['pct']) for m in g['mods'][:8])))
	return '\n'.join(out) or 'Sampled: no render thread (a dedicated server recording).\n'


# ── loading (T5 coarse: log stages plus samples) ──

def find_log(c):
	if c.args.log:
		return c.args.log if os.path.exists(c.args.log) else None
	if not os.path.basename(c.args.recording).startswith('sp-'):
		return None
	t0 = c.samples[0][0] if c.samples else c.lo
	day = datetime.date.fromtimestamp(t0 / 1000)
	cands = [os.path.join(pr.ROOT, 'logs', 'latest.log')]
	for dd in (-1, 0, 1):
		cands += glob.glob(os.path.join(pr.ROOT, 'logs', '%s-*.log.gz' % (day + datetime.timedelta(days=dd)).isoformat()))
	best, best_ov = None, 0
	for p in cands:
		rng = log_range(p)
		if not rng:
			continue
		ov = min(rng[1], c.hi) - max(rng[0], t0)
		if ov > best_ov:
			best, best_ov = p, ov
	return best


def log_lines(path):
	op = gzip.open if path.endswith('.gz') else open
	with op(path, 'rt', encoding='utf8', errors='replace') as fh:
		for line in fh:
			yield line


def log_times(path):
	"""(epoch ms, line) for every stamped line. The date comes from the file name (archives) or the file time
    (latest.log, counted back over midnight)."""
	raw = []
	last = None
	day = 0
	for line in log_lines(path):
		m = LOG_TS.match(line)
		if not m:
			continue
		s = int(m[1]) * 3600 + int(m[2]) * 60 + int(m[3])
		if last is not None and s < last - 3600:
			day += 1
		last = s
		raw.append((day, s, line))
	if not raw:
		return []
	m = re.match(r'(\d{4}-\d\d-\d\d)-\d+\.log\.gz$', os.path.basename(path))
	if m:
		first = datetime.date.fromisoformat(m[1])
	else:
		mt = datetime.datetime.fromtimestamp(os.path.getmtime(path))
		end_day = mt.date()
		if raw[-1][1] > mt.hour * 3600 + mt.minute * 60 + mt.second + 60:
			end_day -= datetime.timedelta(days=1)
		first = end_day - datetime.timedelta(days=raw[-1][0])
	out = []
	for d, s, line in raw:
		dt = datetime.datetime.combine(first + datetime.timedelta(days=d), datetime.time()) + datetime.timedelta(seconds=s)
		out.append((int(time.mktime(dt.timetuple()) * 1000), line))
	return out


def log_range(path):
	try:
		lt = log_times(path)
	except (OSError, EOFError, ValueError):
		return None
	return (lt[0][0], lt[-1][0]) if lt else None


def took_ms(m):
	v = float(m.group(2))
	return v * 1000 if m.group(3) in ('s', 'seconds') else v


# ── loading, measured (T5 events, perf.md 3.9) ──

def load_ev(c, name):
	"""Every event of a loading type, window or not (loading comes before the first server tick)."""
	return sorted(c.by.get('creativecommon.' + name, []), key=lambda e: e['t'])


def load_missing(c, names, t_rec, jvm):
	why = collections.OrderedDict()
	late = t_rec and jvm and t_rec - jvm > 20000
	sides = {e.get('side') for e in load_ev(c, 'LoadStage')}
	for n in names:
		if load_ev(c, n):
			continue
		if n.startswith('Jei') and sides == {'dedicated server'}:
			why.setdefault('JEI runs on clients only', []).append('`%s`' % n)
			continue
		r = c.missing_reason(n)
		if r and r.startswith('hook not applied') and late:
			r = ('recording started %.0f s after JVM start, after most of loading (record from launch: '
				 '`tools/perf/sp.sh launch-args`)' % ((t_rec - jvm) / 1000))
		if r:
			why.setdefault(r, []).append('`%s`' % n)
	return ' '.join('Measured data missing (%s): %s.' % (r, ', '.join(ns)) for r, ns in why.items())


def mod_of(c, cls):
	o, kind = c.at.owner(cls + '#x')
	return o if kind == 'mod' else None


def ms_s(v):
	return f((v or 0) / 1000, 2)


def id_group(i):
	"""Saved-data ids with numbers or hashes in them grouped: 'ip_reservoirs/r_12_-3' -> 'ip_reservoirs/r_#_#'."""
	return re.sub(r'-?\d+', '#', i or '?')


def load_items(c):
	"""(start ms, end ms, label, ms, kind) of every measured loading item, for the stage timeline and the causes."""
	items = []
	for e in load_ev(c, 'ReloadListener'):
		ms = (e.get('prepare') or 0) + (e.get('apply') or 0)
		items.append((e['t'], e['t'] + e['dur'], 'reload %s: %s' % (e.get('kind') or '?', e.get('listener')), ms, 'reload listener'))
	for e in load_ev(c, 'ScriptLoad'):
		items.append((e['t'], e['t'] + e['dur'], 'KubeJS %s %s' % (e.get('scriptType'), e.get('file')), e.get('time') or 0, 'script'))
	for e in load_ev(c, 'JeiStage'):
		if e.get('plugin'):
			items.append((e['t'], e['t'] + e['dur'], 'JEI %s: %s' % (e.get('stage'), e.get('plugin')), e.get('time') or 0, 'JEI plugin'))
		else:
			items.append((e['t'], e['t'] + e['dur'], 'JEI ' + (e.get('stage') or '?'), e.get('time') or 0, 'JEI step'))
	return items


def loading_measured(c, sample_info_all, t_rec, jvm):
	"""The T5 part of the Loading section; returns (text, rank rows). Empty text when no T5 event was recorded."""
	names = SCOPES[-1][3]
	if not any(load_ev(c, n) for n in names):
		return '', []
	out, rank = [], []
	stages = load_ev(c, 'LoadStage')
	items = load_items(c)
	saved = load_ev(c, 'SavedDataRead')
	times = [x[0] for x in sample_info_all]
	if stages:
		base = jvm or (stages[0]['t'] - (stages[0].get('sinceJvmStart') or 0))
		rows = []
		if jvm and stages[0]['t'] - jvm > 500:
			rows.append(['JVM start (launcher, mod discovery, until the first mark)', '', 0, '0.0', f((stages[0]['t'] - jvm) / 1000, 1),
						 '-', ''])
		for i, e in enumerate(stages):
			end = stages[i + 1]['t'] if i + 1 < len(stages) else None
			dur = (end - e['t']) / 1000 if end else None
			inside = []
			if end:
				# top-level items only: a JEI step holds its plugins, so plugins show when no step covers them
				inside = sorted((x for x in items if e['t'] <= x[0] < end), key=lambda x: -x[3])[:3]
				sd = [x for x in saved if e['t'] <= x['t'] < end]
				if sd:
					tot = sum((x.get('readTime') or 0) + (x.get('fixTime') or 0) for x in sd)
					inside.append((0, 0, 'saved data (%d files)' % len(sd), tot, 'saved data'))
					inside = sorted(inside, key=lambda x: -x[3])[:3]
			samp = ''
			if end and times:
				a, b = bisect.bisect_left(times, e['t']), bisect.bisect_left(times, end)
				cnt = collections.Counter()
				for _, grp, mod in sample_info_all[a:b]:
					if mod != pr.NOT_A_MOD:
						cnt[(grp, mod)] += 1
				samp = ', '.join('%s %s %.1f s' % ('main (render)' if g == 'main' else g.replace(' thread', ''), m, k * c.period / 1000)
								 for (g, m), k in cnt.most_common(3))
			label = e.get('stage') or '?'
			rows.append([label, e.get('side') or '', e.get('world') or 0, f((e['t'] - base) / 1000, 1), f(dur, 1),
						 '; '.join('%s %.1f s' % (x[2], x[3] / 1000) for x in inside) or '-', samp or ('no samples' if end else '')])
			if dur and label not in ('title screen', 'world closed') and not (label == 'ready' and e.get('side') == 'client'):
				big = inside[0] if inside else None
				rank.append((dur, 'stage: ' + label, (0, big[2], big[3]) if big else None, 'measured stage'))
		first = {}
		for e in stages:
			first[(e.get('stage'), e.get('world') or 0)] = first.get((e.get('stage'), e.get('world') or 0), e['t'])
		w = max((e.get('world') or 0) for e in stages)

		def span(a, wa, b, wb):
			ta, tb = (base if a == 'JVM start' else first.get((a, wa))), first.get((b, wb))
			return '%.1f s' % ((tb - ta) / 1000) if ta and tb and tb >= ta else '-'
		out.append('Measured spans: JVM start to title screen %s; world open to join %s; join to ready %s; world open to ready %s'
				   '%s.\n' % (span('JVM start', 0, 'title screen', 0), span('world open', w, 'join', w), span('join', w, 'ready', w),
							   span('world open', w, 'ready', w), ' (world %d of this JVM)' % w if w > 1 else ''))
		out.append('Measured stage marks (`LoadStage`); a stage lasts until the next mark. Biggest measured items inside '
				   '(reload listeners: prepare + apply CPU time; JEI steps hold their plugins):\n')
		out.append(table(['stage', 'side', 'world', 'starts s', 'lasts s', 'biggest measured inside', 'sampled mods (thread, mod, CPU s)'], rows))
	# reload listeners
	rl = load_ev(c, 'ReloadListener')
	if rl:
		by = collections.OrderedDict()
		for e in rl:
			by.setdefault(e.get('reload'), []).append(e)
		lines = []
		for rid, es in by.items():
			lines.append('reload %s (%s): %d listeners, %.1f s from start to done, prepare %.1f s and apply %.1f s CPU in all' % (
				rid, es[0].get('kind'), len(es), (es[0]['dur'] or 0) / 1000, sum(x.get('prepare') or 0 for x in es) / 1000,
				sum(x.get('apply') or 0 for x in es) / 1000))
		out.append('\n**Reload listeners** (measured, `ReloadListener`): ' + '; '.join(lines) + '. Prepare runs on worker threads '
				   'next to other listeners, apply on the game thread one after another.\n')
		top = sorted(rl, key=lambda e: -((e.get('prepare') or 0) + (e.get('apply') or 0)))[:15]
		out.append(table(['reload', 'kind', 'listener', 'mod', 'prepare s', 'tasks', 'apply s', 'tasks'],
						 [[e.get('reload'), e.get('kind'), short(e.get('listener') or '?', 70),
						   mod_of(c, e.get('listenerClass') or '') or ('minecraft' if (e.get('listenerClass') or '').startswith('net.minecraft.') else '-'),
						   ms_s(e.get('prepare')), e.get('prepareTasks'), ms_s(e.get('apply')), e.get('applyTasks')] for e in top]))
		for e in top[:5]:
			ms = (e.get('prepare') or 0) + (e.get('apply') or 0)
			if ms >= 1000:
				rank.append((ms / 1000, 'reload listener: ' + short(e.get('listener') or '?', 60), None, 'measured'))
	# scripts
	sc = load_ev(c, 'ScriptLoad')
	if sc:
		per = collections.defaultdict(lambda: [0, 0.0])
		for e in sc:
			per[e.get('scriptType')][0] += 1
			per[e.get('scriptType')][1] += e.get('time') or 0
		out.append('\n**KubeJS script files** (measured, `ScriptLoad`; evaluating the file, not its event handlers later): ' +
				   ', '.join('%s %d files %.1f s' % (k, v[0], v[1] / 1000) for k, v in sorted(per.items(), key=lambda kv: -kv[1][1])) +
				   ' (a type loads again on every reload).\n')
		agg = collections.defaultdict(lambda: [0, 0.0, 0.0])
		for e in sc:
			a = agg[(e.get('scriptType'), e.get('pack'), e.get('file'))]
			a[0] += 1
			a[1] += e.get('time') or 0
			a[2] = max(a[2], e.get('time') or 0)
		out.append(table(['type', 'pack', 'file', 'loads', 's', 'longest ms'],
						 [list(k) + [v[0], ms_s(v[1]), f(v[2], 0)] for k, v in sorted(agg.items(), key=lambda kv: -kv[1][1])[:12]]))
		for k, v in per.items():
			if v[1] >= 1000:
				rank.append((v[1] / 1000, 'KubeJS %s scripts (%d file loads)' % (k, v[0]), None, 'measured'))
	# saved data and data fixes
	if saved:
		rd = sum(e.get('readTime') or 0 for e in saved)
		fx = sum(e.get('fixTime') or 0 for e in saved)
		va = sum(e.get('vanillaFixTime') or 0 for e in saved)
		fixers = sorted({e.get('fixers') for e in saved if e.get('fixers')})
		named = []
		for fs in fixers:
			for m in fs.split(', '):
				if m in ('vanilla', '?'):
					continue
				named.append('%s (%s)' % (m, mod_of(c, m) or 'mod not found'))
		out.append('\n**Saved-data files** (measured, `SavedDataRead`): %d reads, %.1f s reading and parsing, %.1f s in the data '
				   'fixer: vanilla DataFixerUpper %.1f s, the hooks on it %.1f s. Hooks on the data fixer (mixins on '
				   '`NbtUtils.update`): %s.\n' % (len(saved), rd / 1000, fx / 1000, va / 1000, (fx - va) / 1000,
												 ', '.join(named) or 'none'))
		agg = collections.defaultdict(lambda: [0, 0.0, 0.0, 0.0, set()])
		for e in saved:
			a = agg[id_group(e.get('id'))]
			a[0] += 1
			a[1] += e.get('readTime') or 0
			a[2] += e.get('fixTime') or 0
			a[3] += e.get('vanillaFixTime') or 0
			a[4].add('%s -> %s' % (e.get('fromVersion'), e.get('toVersion')))
		out.append(table(['file (numbers as #)', 'files', 'read s', 'fix s', 'vanilla fix s', 'hooks s', 'data versions'],
						 [[k, v[0], ms_s(v[1]), ms_s(v[2]), ms_s(v[3]), ms_s(v[2] - v[3]), ', '.join(sorted(v[4])[:3])]
						  for k, v in sorted(agg.items(), key=lambda kv: -(kv[1][1] + kv[1][2]))[:12]]))
		if rd + fx >= 1000:
			k, v = max(agg.items(), key=lambda kv: kv[1][1] + kv[1][2])
			rank.append(((rd + fx) / 1000, 'saved-data reads (%d files; data fixer %.1f s, hooks %.1f s)' % (
				len(saved), fx / 1000, (fx - va) / 1000), (0, '%s x%d' % (k, v[0]), v[1] + v[2]), 'measured'))
	df = load_ev(c, 'DataFixStats')
	if df:
		agg = collections.defaultdict(lambda: [0, 0, 0.0, 0.0, 0.0])
		for e in df:
			a = agg[e.get('fixType')]
			a[0] += e.get('calls') or 0
			a[1] += e.get('upgraded') or 0
			a[2] += e.get('time') or 0
			a[3] += e.get('vanillaTime') or 0
			a[4] = max(a[4], e.get('longest') or 0)
		out.append('\n**Data fixes by type** (measured, `DataFixStats`; whole recording, loading and play):\n')
		out.append(table(['type', 'calls', 'older data', 's', 'vanilla s', 'hooks s', 'longest ms'],
						 [[k, v[0], v[1], ms_s(v[2]), ms_s(v[3]), ms_s(v[2] - v[3]), f(v[4], 1)]
						  for k, v in sorted(agg.items(), key=lambda kv: -kv[1][2])]))
		for k, v in agg.items():
			if v[2] >= 1000 and k != 'SAVED_DATA':
				rank.append((v[2] / 1000, 'data fixer: %s (%d calls, hooks %.1f s)' % (k, v[0], (v[2] - v[3]) / 1000), None, 'measured'))
	# JEI
	js = load_ev(c, 'JeiStage')
	if js:
		steps = [e for e in js if not e.get('plugin')]
		plugins = [e for e in js if e.get('plugin')]
		if steps:
			out.append('\n**JEI steps** (measured, `JeiStage`): ' + ', '.join(
				'%s %.1f s' % (e.get('stage'), (e.get('time') or 0) / 1000) for e in steps) + '.\n')
			for e in steps:
				if (e.get('time') or 0) >= 5000 and e.get('stage') != 'Starting JEI':
					rank.append(((e.get('time') or 0) / 1000, 'JEI: ' + e.get('stage'), None, 'measured'))
		if plugins:
			agg = collections.defaultdict(float)
			per_plugin = collections.defaultdict(float)
			for e in plugins:
				agg[(e.get('stage'), e.get('plugin'))] += e.get('time') or 0
				per_plugin[e.get('plugin')] += e.get('time') or 0
			out.append('JEI plugins, biggest first (all steps: ' + ', '.join(
				'%s %.1f s' % (k, v / 1000) for k, v in sorted(per_plugin.items(), key=lambda kv: -kv[1])[:5]) + '):\n')
			out.append(table(['step', 'plugin', 's'], [[k[0], k[1], ms_s(v)] for k, v in
														sorted(agg.items(), key=lambda kv: -kv[1])[:15]]))
			for k, v in sorted(per_plugin.items(), key=lambda kv: -kv[1])[:3]:
				if v >= 1000:
					rank.append((v / 1000, 'JEI plugin: ' + k, None, 'measured'))
	fp = load_ev(c, 'JeiFilterPart')
	if fp:
		filt = [e for e in js if not e.get('plugin') and 'ingredient filter' in (e.get('stage') or '').lower()]
		ft = filt[-1].get('time') if filt else None
		last = max(e['t'] for e in fp)
		parts = [e for e in fp if e['t'] >= last - 1000]  # the last filter build
		tot = sum(e.get('time') or 0 for e in parts)
		out.append('\n**JEI ingredient filter parts** (measured, `JeiFilterPart`, the last build): making the search strings '
				   '%.1f s%s; the rest is the search tree.\n' % (tot / 1000, ' of the %.1f s filter step' % (ft / 1000) if ft else ''))
		out.append(table(['part', 'prefix', 'calls', 'timed', 'strings', 's', 'share of the step', 'longest ms'],
						 [[e.get('part'), e.get('prefix') or '(none)', e.get('calls'),
						   '%.0f%%' % (100.0 * (e.get('timed') or 0) / e['calls']) if e.get('calls') else '-', e.get('strings'),
						   ms_s(e.get('time')), '%.0f%%' % (100.0 * (e.get('time') or 0) / ft) if ft else '-', f(e.get('longest'), 1)]
						  for e in sorted(parts, key=lambda e: -(e.get('time') or 0))]))
		for e in parts:
			if (e.get('time') or 0) >= 1000:
				rank.append(((e.get('time') or 0) / 1000, 'JEI filter part: %s' % e.get('part'), None, 'measured'))
	miss = load_missing(c, names, t_rec, jvm)
	if miss:
		out.append('\n' + miss + '\n')
	return '\n'.join(out), rank


def loading(c, sample_info_all):
	out = ['## Loading\n']
	jvm = next((e.get('jvmStartTime') for e in c.by.get('jdk.JVMInformation', [])), None)
	t_rec = c.samples[0][0] if c.samples else None
	measured, m_rank = loading_measured(c, sample_info_all, t_rec, jvm)
	if measured:
		out.append(measured)
		out.append('### From the log (coarse)\n')
	else:
		out.append(load_missing(c, SCOPES[-1][3], t_rec, jvm) + ' Coarse timeline from the log and samples instead.\n')
	path = find_log(c)
	stages = []
	took = []
	lag = 0
	if path:
		lines = log_times(path)
		if jvm:
			lines = [x for x in lines if x[0] >= jvm - 5000]
		k = 0
		for ms, line in lines:
			for j in range(k, len(LOAD_STAGES)):
				if re.search(LOAD_STAGES[j][1], line):
					stages.append((LOAD_STAGES[j][0], ms))
					k = j + 1
					break
			m = TOOK_RE.search(line)
			if m and not any(s in line for s in NOT_QUOTED):
				v = took_ms(m)
				if v >= 300:
					what = m.group(1).strip()
					took.append((ms, 'Game start (launch to title, Forge count)' if what == 'Game' else what, v))
			if "Can't keep up" in line:
				lag += 1
	lw = c.by.get('minecraft.LoadWorld', [])
	first_tick = None
	if c.data['window']['startup_cut']:
		first_tick = c.lo
	if jvm:
		stages.insert(0, ('JVM start', jvm))
	if first_tick:
		stages.append(('first server tick', first_tick))
	stages.sort(key=lambda s: s[1])
	if not stages:
		c.load_rank = sorted(m_rank, key=lambda r: -r[0])
		return '\n'.join(out) + 'No log for this recording (pass `--log FILE`) and no JVM start time.\n'
	base = stages[0][1]
	out.append('Log: %s. Recording started %s after JVM start%s.\n' % (
		os.path.relpath(path, pr.ROOT) if path else 'none found (pass `--log FILE`)',
		'%.0f s' % ((t_rec - jvm) / 1000) if t_rec and jvm else '?',
		'; earlier stages have no samples' if t_rec and jvm and t_rec - jvm > 3000 else ''))
	if lw:
		out.append('`minecraft.LoadWorld` (measured): %.1f s.\n' % (lw[0]['dur'] / 1000))
	times = [s[0] for s in sample_info_all]
	rows = []
	stage_rank = []
	for i, (name, ms) in enumerate(stages):
		end = stages[i + 1][1] if i + 1 < len(stages) else None
		dur = (end - ms) / 1000 if end else None
		items = sorted((t for t in took if ms <= t[0] <= (end or ms) and t[2] < (dur or 0) * 1000 + 1000),
					   key=lambda t: -t[2])[:3] if end else []
		samp = ''
		if end:
			a, b = bisect.bisect_left(times, ms), bisect.bisect_left(times, end)
			cnt = collections.Counter()
			for _, grp, mod in sample_info_all[a:b]:
				if mod != pr.NOT_A_MOD:
					cnt[(grp, mod)] += 1
			samp = ', '.join('%s %s %.1f s' % ('main (render)' if g == 'main' else g.replace(' thread', ''), m, k * c.period / 1000)
							 for (g, m), k in cnt.most_common(4))
		rows.append([name, f((ms - base) / 1000, 0), f(dur, 1), '; '.join('%s %.1f s' % (t[1], t[2] / 1000) for t in items),
					 samp or ('no samples' if end else '')])
		if dur and name not in IDLE_STAGES:
			stage_rank.append((dur, 'stage: ' + name, items[0] if items else None, 'log stage'))
	out.append(table(['stage', 'starts s', 'lasts s', 'longest log timings inside', 'sampled mods (thread, mod, CPU s)'],
					 rows))
	out.append('\nCPU s = samples x period for one thread (a busy thread reads about right, many threads read low). '
			   "%d \"Can't keep up\" lines.\n" % lag)
	for ms, what, v in took:
		if v >= 5000:
			stage_rank.append((v / 1000, what, None, 'log timing'))
	if m_rank:
		# measured stage marks replace the log stages; log timings stay (JEI's own lines, Forge's counts)
		# and measured JEI steps replace JEI's own "... took" lines
		jei = {e.get('stage') for e in load_ev(c, 'JeiStage') if not e.get('plugin')}
		stage_rank = [r for r in stage_rank if r[3] != 'log stage' and not (r[3] == 'log timing' and r[1] in jei)] + m_rank
	c.load_rank = sorted(stage_rank, key=lambda r: -r[0])
	at = dict(stages)

	def span(a, b):
		return '%.0f s' % ((at[b] - at[a]) / 1000) if a in at and b in at and at[b] >= at[a] else '-'
	at_log = next((i for i, x in enumerate(out) if x.startswith('Log: ')), 2)
	out.insert(at_log + 1, 'Spans: JVM start to title screen %s; world opened (datapacks) to player joined %s; integrated server '
				  'start to player joined %s; JEI %s.\n' % (
		span('JVM start', 'title screen'), span('world datapacks', 'player joined'),
		span('integrated server start', 'player joined'), span('JEI start', 'JEI done')))
	return '\n'.join(out)


# ── drill-down ──

def drill(c, target, depth=12, prune=2.0):
	at = c.at
	phases = {p for p, _ in pr.PHASES}
	srv = target in phases
	mods = {r['mod'] for r in c.data['server']['mods']} | {m['mod'] for g in c.data['groups'] for m in g['mods']}
	mode = 'phase' if srv else 'mod' if target in mods else 'method'
	matched = []
	threads = collections.Counter()
	for t, th, sid in c.samples:
		if not c.lo <= t <= c.hi or (mode == 'phase' and th != 'Server thread'):
			continue
		frames, _ = c.stacks.get(sid, ([], False))
		if not frames:
			continue
		if mode == 'phase':
			if at.phase(frames) != target:
				continue
			idx = max((i for i, fr in enumerate(frames) if (pr.PHASE_OF.get(fr) or pr.PHASE_OF.get(at.pretty(fr))) == target),
					  default=len(frames) - 1)
		elif mode == 'mod':
			w, _, i = at.blame(frames)
			if w != target:
				continue
			idx = i
			while idx + 1 < len(frames) and at.owner(frames[idx + 1])[0] == target:
				idx += 1
		else:
			hits = [i for i, fr in enumerate(frames) if target in at.pretty(fr)]
			if not hits:
				continue
			idx = max(hits)
		matched.append((frames, idx))
		threads[pr.thread_group(th)] += 1
	n = len(matched)
	head = '### Drill-down: `%s` (%s)\n\n' % (target, mode)
	if not n:
		return head + 'No samples in the window match.\n'
	n_srv = c.data['server']['samples']
	out = [head, '%d samples; %s. Server-thread share %s.\n' % (
		n, ', '.join('%s %d' % kv for kv in threads.most_common(5)), pct_ci(threads.get('Server thread', 0), n_srv))]
	callers = collections.Counter()
	for frames, idx in matched:
		chain = [at.pretty(fr) for fr in frames[idx + 1:] if not fr.startswith(('java.', 'jdk.')) and '$$Lambda' not in fr][:6]
		callers[' <- '.join(short(x, 70) for x in chain)] += 1
	out.append('Callers, outward from the anchor frame:\n\n```')
	for ch, k in callers.most_common(8):
		out.append('%5.1f%%  %s' % (100.0 * k / n, ch or '(root)'))
	out.append('```\n\nCall tree, inward from the anchor (branches under %.0f%% left out):\n\n```' % prune)
	tree = {}
	for frames, idx in matched:
		node = tree
		for fr in frames[idx::-1][:depth]:
			ch = node.setdefault(at.pretty(fr), [0, {}])
			ch[0] += 1
			node = ch[1]

	def walk(node, ind):
		for name, (k, kids) in sorted(node.items(), key=lambda kv: -kv[1][0]):
			if 100.0 * k / n < prune:
				continue
			out.append('%5.1f%% %s%s' % (100.0 * k / n, '  ' * ind, short(name, 110)))
			walk(kids, ind + 1)
	walk(tree, 0)
	out.append('```\n')
	return '\n'.join(out)


# ── the report ──

def render(parsed, data, at, stacks, events, args):
	c = Ctx(parsed, data, at, stacks, events, args)
	drop_hook_cost(c)
	c.load_rank = []
	n_srv = data['server']['samples']
	# one pass over the samples: per-sample phase/mod/location for slow ticks and causes, frame matches for stand-ins
	cells = collections.Counter()
	cell_loc = collections.defaultdict(collections.Counter)
	sample_info = []
	frame_hits = collections.Counter()
	prefixes = [p for m in SAMPLED_FRAMES.values() for _, p in m]
	for t, sid in c.server_samples():
		frames, _ = stacks.get(sid, ([], False))
		w, _, i = at.blame(frames)
		ph = at.phase(frames)
		if w == pr.NOT_A_MOD:
			loc = (at.ticked(frames, pr.TICKED_MARKERS[ph]) if ph in pr.TICKED_MARKERS else None) \
				  or next((at.pretty(fr) for fr in frames if fr.startswith(GAME_PREFIXES)), None) \
				  or (at.pretty(frames[0]) if frames else '?')
		else:
			loc = at.pretty(frames[i]) if frames else '?'
		cells[(ph, w)] += 1
		cell_loc[(ph, w)][loc] += 1
		sample_info.append((t, ph, w, loc))
		for p in prefixes:
			if any(fr.startswith(p) for fr in frames):
				frame_hits[p] += 1
	sample_all = []
	for t, th, sid in c.samples:
		frames, _ = stacks.get(sid, ([], False))
		sample_all.append((t, pr.thread_group(th), at.blame(frames)[0] if frames else pr.NOT_A_MOD))
	causes = cause_rows(c, cells, cell_loc, n_srv)
	load = loading(c, sample_all)

	out = ['# Perf report: %s\n' % data['recording'],
		   'Generated %s by `tools/perf/perf_report.py` (Markdown report, feature_writeup/perf.md 3.7). '
		   'HTML report with charts: `%s.html`.\n' % (data['generated'], os.path.basename(re.sub(r'\.md$', '', args.md_out)))]
	t = data['tick']
	tk = (data.get('ce') or {}).get('ticks')
	out.append('Server tick: 100-tick average median %s ms, p95 %s ms, highest %s ms%s.\n' % (
		f(t['median'], 1), f(t['p95'], 1), f(t['max'], 0),
		'; single ticks (measured) median %s ms, p95 %s, p99 %s, longest %s ms, %d of %d over 50 ms, server thread busy %.0f%%'
		% (f(tk['median'], 1), f(tk['p95'], 1), f(tk['p99'], 1), f(tk['max'], 0), tk['over50'], tk['count'], tk['busy_pct'])
		if tk else ''))
	out.append(conditions(c))
	out.append(top_causes(c, causes))
	if c.load_rank:
		out.append('## Top causes: loading\n')
		out.append('Stages, measured loading items over 1 s (T5 events, perf.md 3.9) and log timings over 5 s, longest first; '
				   'items nest (a stage holds its items, JEI start holds its ingredient filter), the idle title screen is left out.\n')
		out.append(table(['#', 'item', 's', 'from', 'biggest timed item inside'],
						 [[i + 1, name, f(dur, 1), kind, '%s %.1f s' % (it[1], it[2] / 1000) if it else '-']
						  for i, (dur, name, it, kind) in enumerate(c.load_rank[:10])]))
	out.append(client_causes(c))
	out.append(slow_ticks(c, sample_info, args.slow_tick))
	# per dimension
	dims = (data.get('ce') or {}).get('dims')
	out.append('## Server tick by dimension\n')
	if dims:
		big = [r for r in dims if r['chunks'] >= 1 or (r['pct'] or 0) >= 0.1]
		rest = [r for r in dims if r not in big]
		out.append(table(['dimension', 'ticks', 'mean ms', 'p95 ms', 'longest ms', 'share of tick', 'loaded chunks', 'players'],
						 [[r['dim'], r['ticks'], f(r['mean_ms'], 2), f(r['p95_ms'], 1), f(r['max_ms'], 0),
						   '%.1f%%' % (r['pct'] or 0), f(r['chunks'], 0), r['players']] for r in big]))
		if rest:
			out.append('\n%d more dimensions without loaded chunks: %.2f ms per tick together, longest single %.0f ms (%s).\n' % (
				len(rest), sum(r['mean_ms'] for r in rest), max(r['max_ms'] for r in rest),
				max(rest, key=lambda r: r['max_ms'])['dim']))
	else:
		out.append('Measured data missing: `LevelTick`: %s.\n' % c.missing_reason('LevelTick'))
	out.append('## Tick phases (sampled)\n')
	out.append(table(['phase', 'share', 'ms/tick', 'mods inside'],
					 [[r['phase'], '%.1f%% +/- %.1f' % (r['pct'], r['ci']), f(c.mean_tick * r['pct'] / 100, 2),
					   ', '.join('%s %.0f%%' % (m, p) for m, p in r['mods'])] for r in data['server']['phases']]))
	out.append('\nServer thread by mod (sampled): ' + ', '.join(
		'%s %.1f%%' % (r['mod'], r['pct']) for r in data['server']['mods'][:12]) + '.\n')
	for key, title, row, normal, deep in SCOPES:
		if key == 'loading':
			continue
		out.append('## %s%s\n' % (title, '' if row == 'built' else ' (pack hooks: row %s)' % row))
		if key == 'client' and not any(c.pack(n) for n in normal + deep) and dedicated_recording(c):
			out.append('A dedicated server recording: no client frames.\n')
			continue
		out.append(measured_block(c, key, normal, deep, RENDERERS.get(key)))
		if key in SAMPLED_PHASES:
			out.append(sampled_phase_block(c, SAMPLED_PHASES[key]))
		if key in SAMPLED_FRAMES:
			out.append(sampled_frames_block(c, SAMPLED_FRAMES[key], frame_hits, n_srv))
		if key == 'listeners':
			out.append(sampled_handlers(c))
		if key == 'worldgen':
			out.append(sampled_worldgen(c))
		if key == 'client':
			out.append(sampled_client(c))
	out.append(load)
	out.append('## Threads (sampled)\n')
	out.append(table(['thread group', 'share of all samples', 'mods'],
					 [[g['group'], '%.1f%%' % g['pct'], ', '.join('%s %.0f%%' % (m['mod'], m['pct']) for m in g['mods'][:5])]
					  for g in data['groups'][:12]]))
	gc = data['gc']
	out.append('\n## Memory and garbage collection\n\nAllocation %.0f MB/s; %d collections, %.0f ms paused in all, longest %.0f ms. '
			   'Allocating most: %s.\n' % (data['alloc']['total_mb_s'], gc['count'], gc['pause_ms'], gc['longest_ms'],
										  ', '.join('%s %.0f MB/s' % (r['mod'], r['mb_s']) for r in data['alloc']['mods'][:6])))
	for target in args.stacks or []:
		out.append(drill(c, target))
	out.append('## Method and limits\n\n'
			   '- Sampled: JFR CPU samples every %.0f ms; a share k of n samples has a 95%% range of 1.96 x sqrt(p(1-p)/n). '
			   'Milliseconds from shares assume the mean tick and read low when many threads are busy.\n'
			   '- Measured: Creative Common hooks (perf.md 3.6); missing ones say why: old jar, off in the .jfc, deep level off, '
			   'hook not applied.\n'
			   '- Drill-down: `--stacks <phase|mod|method>` (repeatable) adds the call chains behind a share.\n'
			   '- Loading: the log gives stage boundaries to the second; samples cover only what the recording saw.\n'
			   % c.period)
	if data['unresolved_mixins']:
		out.append('- Mixin frames not traced to a mod: %s.\n' % ', '.join('%s (%d)' % (short(m, 60), k)
																	   for m, k in data['unresolved_mixins'][:5]))
	return '\n'.join(x for x in out if x)


def print_drill(parsed, data, at, stacks, events, args):
	c = Ctx(parsed, data, at, stacks, events, args)
	return '\n'.join(drill(c, t) for t in args.stacks)
