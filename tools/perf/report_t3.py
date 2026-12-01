# SPDX-License-Identifier: GPL-3.0-only
"""World generation and lighting sections of the Markdown report (feature_writeup/perf.md 3.10, row T3 of
plan_load_tick_perf.md 3b). Called by report_md.py (RENDERERS and sampled_worldgen); kept apart so T3 and the other
rows edit different files.

Worldgen and lighting run on the worker pool and the light mailbox, not in the server tick, so these sections report
milliseconds per second of the window (summed over threads) instead of per tick, and join no tick top causes.
"""
import collections

import perf_report as pr
import report_md as rm

STATUS_ORDER = ['empty', 'structure_starts', 'structure_references', 'biomes', 'noise', 'surface', 'carvers',
				'liquid_carvers', 'features', 'light', 'spawn', 'heightmaps', 'full']
DENSITY_SWITCH = '-Dcreativecommon.perf.densityFunctions=true'
DENSITY_CLASS = ('net.minecraft.world.level.levelgen.DensityFunctions', 'net.minecraft.world.level.levelgen.NoiseChunk$',
				 'net.minecraft.world.level.levelgen.Beardifier', 'net.minecraft.world.level.levelgen.Aquifer',
				 'net.minecraft.world.level.levelgen.OreVeinifier', 'net.minecraft.util.CubicSpline')
NOISE_CLASS = 'net.minecraft.world.level.levelgen.synth.'
WORKER = 'Worker-Main'


def agg(ev, keys):
	"""Group events by keys; numbers add up, longest* / max / queueMax take the maximum."""
	out = collections.OrderedDict()
	for e in ev:
		k = tuple(e.get(x) for x in keys)
		a = out.setdefault(k, collections.defaultdict(float))
		a['events'] += 1
		for n, v in e.items():
			if n in keys or n in ('type', 't', 'dur', 'eventThread', 'stack') or isinstance(v, (str, bool)) or v is None:
				continue
			a[n] = max(a[n], v) if n.startswith(('longest', 'max')) or n == 'queueMax' else a[n] + v
	return out


def ns(ident):
	return ident.split(':')[0] if ident and ':' in ident and not ident.startswith('(') else '-'


def timed_note(rows):
	calls = sum(a.get('calls', 0) for a in rows)
	timed = sum(a.get('timed', calls) for a in rows) if any('timed' in a for a in rows) else calls
	if calls and timed < calls:
		return 'measured on %.1f%% of the calls (a per-id timing stride; times scaled to all calls)' % (100.0 * timed / calls)
	return 'measured'


def per_s(c, v):
	return v / c.secs if c.secs else 0


def ranked(c, name, keys, caption, extra_cols, limit=20, mod_key=None, mod_fn=None):
	"""A per-id table: keys, mod, calls, extras, ms in the window, ms/s, mean us, longest ms."""
	ev = c.pack(name)
	if not ev:
		return ''
	g = agg(ev, keys)
	rows = sorted(g.items(), key=lambda kv: -kv[1].get('time', 0))
	head = list(keys) + (['mod'] if mod_key or mod_fn else []) + ['calls'] + [h for h, _ in extra_cols] + [
		'ms', 'ms/s', 'mean us', 'longest ms']
	out_rows = []
	for k, a in rows[:limit]:
		r = [str(x) for x in k]
		if mod_fn:
			r.append(mod_fn(k) or '-')
		elif mod_key:
			r.append(ns(k[keys.index(mod_key)]))
		n = a.get('calls', 0)
		r.append(rm.f(n, 0))
		r += [rm.f(a.get(field, 0), 0) for _, field in extra_cols]
		r += [rm.f(a.get('time', 0), 1), rm.f(per_s(c, a.get('time', 0)), 2),
			  rm.f(1000 * a['time'] / n, 1) if n and a.get('time') else '-', rm.f(a.get('longest', 0), 2)]
		out_rows.append(r)
	more = ' (top %d of %d)' % (limit, len(g)) if len(g) > limit else ''
	return '**%s**%s (%s, `%s`)\n\n' % (caption, more, timed_note(list(g.values())), name) + rm.table(head, out_rows)


def statuses(c):
	ev = c.pack('ChunkStatusStats')
	if not ev:
		return ''
	g = agg(ev, ['status', 'dimension', 'thread'])
	order = {s: i for i, s in enumerate(STATUS_ORDER)}
	rows = sorted(g.items(), key=lambda kv: (order.get(kv[0][0], 99), kv[0][1] or '', kv[0][2] or ''))
	out_rows = []
	for (st, dim, th), a in rows:
		n = a.get('chunks', 0)
		out_rows.append([st, dim, th, rm.f(n, 0), rm.f(per_s(c, n), 1), rm.f(a.get('time', 0), 0),
						 rm.f(a['time'] / n, 2) if n else '-', rm.f(a['wall'] / n, 1) if n else '-',
						 rm.f(a.get('longestWall', 0), 0)])
	full = sum(a.get('chunks', 0) for (st, _, _), a in g.items() if st == 'full')
	busiest = max(g.items(), key=lambda kv: kv[1].get('time', 0))
	head = ('Measured: %d chunks reached `full` (%.1f per second); the most thread time went to `%s` (%.0f ms on %s). '
			'"On thread" is the time inside the status call; "until done" runs to the end of its async part (the noise fill '
			'runs on another worker) and includes waiting for a free worker.\n\n' % (
				full, per_s(c, full), busiest[0][0], busiest[1].get('time', 0), busiest[0][2]))
	return head + '**Chunk statuses** (measured, every call, `ChunkStatusStats`)\n\n' + rm.table(
		['status', 'dimension', 'thread', 'chunks', 'per s', 'on thread ms', 'mean ms', 'until done mean ms', 'longest until done ms'],
		out_rows)


def queues(c):
	ev = c.pack('ChunkQueueStats')
	if not ev:
		return ''
	g = agg(ev, ['dimension', 'queue'])
	rows = [[d, q, rm.f(a['sum'] / a['samples'], 1) if a.get('samples') else '-', rm.f(a.get('max', 0), 0), rm.f(a.get('samples', 0), 0)]
			for (d, q), a in sorted(g.items(), key=lambda kv: -kv[1].get('max', 0)) if a.get('max', 0) > 0]
	if not rows:
		return 'Chunk task queues: empty in every sample (`ChunkQueueStats`).\n'
	return '**Chunk task queues** (sampled once per server tick, `ChunkQueueStats`)\n\n' + rm.table(
		['dimension', 'queue', 'mean', 'max', 'ticks sampled'], rows)


def biomes(c):
	return ranked(c, 'BiomeLookupStats', ['source'], 'Biome source lookups (outermost call; every caller)', [],
				  mod_fn=lambda k: rm.mod_of(c, k[0]) or ('minecraft' if '.' not in (k[0] or '') else None))


def structures(c):
	ev = c.pack('StructureStats')
	if not ev:
		return ''
	g = agg(ev, ['phase', 'structure', 'dimension'])
	rows = sorted(g.items(), key=lambda kv: -kv[1].get('time', 0))[:20]
	out_rows = []
	for (ph, s, d), a in rows:
		n = a.get('calls', 0)
		ran = n - a.get('canceled', 0)
		out_rows.append([ph, s, d, ns(s), rm.f(n, 0), rm.f(a.get('made', 0), 0) if ph == 'start' else '-',
						 rm.f(a.get('canceled', 0), 0) if ph == 'start' else '-', rm.f(a.get('time', 0), 1),
						 rm.f(per_s(c, a.get('time', 0)), 2), rm.f(1000 * a['time'] / ran, 1) if ran and a.get('time') else '-',
						 rm.f(a.get('longest', 0), 2)])
	more = ' (top 20 of %d)' % len(g) if len(g) > 20 else ''
	return ('**Structures: starts (`start`, made = starts created, canceled = vetoed before running by the pack\'s structure '
			'rules) and pieces placed per chunk (`place`)**%s (%s, `StructureStats`)\n\n' % (more, timed_note(list(g.values())))
			+ rm.table(['phase', 'structure', 'dimension', 'mod', 'calls', 'made', 'canceled', 'ms', 'ms/s', 'mean us', 'longest ms'],
					   out_rows))


def surface(c):
	ev = c.pack('SurfaceStats')
	if not ev:
		return ''
	g = agg(ev, ['settings', 'dimension'])
	rows = [[s, d, rm.f(a.get('chunks', 0), 0), rm.f(a.get('time', 0), 0), rm.f(per_s(c, a.get('time', 0)), 2),
			 rm.f(a['time'] / a['chunks'], 2) if a.get('chunks') else '-', rm.f(a.get('longest', 0), 1)]
			for (s, d), a in sorted(g.items(), key=lambda kv: -kv[1].get('time', 0))]
	return '**Surface building** (measured, every chunk, `SurfaceStats`)\n\n' + rm.table(
		['noise settings', 'dimension', 'chunks', 'ms', 'ms/s', 'mean ms', 'longest ms'], rows)


def deep_cost(c, names):
	"""Clock reads of the deep worldgen timers per second of the window (worker time, not tick time)."""
	cond = c.pack(rm.COND_EVENT)
	pair = (cond[-1].get('timerPairNanos') if cond else None) or 0
	timed = sum(e.get('timed') or 0 for n in names for e in c.pack(n))
	if not pair or not timed or not c.secs:
		return ''
	return ('Deep worldgen timers: %d timed calls x %.0f ns per clock read pair = about %.0f ms of worker time per second '
			'of the window (spread over the worldgen threads).\n' % (timed, pair, timed * pair / 1e6 / c.secs))


def noise_parts(c):
	ev = c.pack('NoiseRouterStats')
	if not ev:
		return ''
	g = agg(ev, ['part'])
	rows = [[p, rm.f(a.get('calls', 0), 0), rm.f(a.get('time', 0), 1), rm.f(a.get('self', 0), 1),
			 rm.f(per_s(c, a.get('self', 0)), 2), rm.f(1e6 * a['time'] / a['calls'], 2) if a.get('calls') else '-',
			 rm.f(a.get('longest', 0), 2)]
			for (p,), a in sorted(g.items(), key=lambda kv: -kv[1].get('self', 0))]
	return ('**Noise router parts** (deep, %s, `NoiseRouterStats`; self leaves out the parts nested inside: the aquifer '
			'and ore veins run inside a block state, the Beardifier inside the density functions)\n\n' % timed_note(list(g.values()))
			+ rm.table(['part', 'calls', 'ms', 'self ms', 'self ms/s', 'mean ns', 'longest ms'], rows))


def density_functions(c):
	ev = c.pack('DensityFunctionStats')
	if not ev:
		if c.pack('NoiseRouterStats') or c.deep_windows():
			return ('Named density functions: not wrapped. They are wrapped only when a world loads with the launch switch '
					'`%s` (the noise router loses their names when the level is loaded; perf.md 3.10). Sampled shares per '
					'density function class follow.\n' % DENSITY_SWITCH)
		return ''
	g = agg(ev, ['function', 'kind'])
	rows = [[fn, kind, ns(fn), rm.f(a.get('calls', 0), 0), rm.f(a.get('values', 0), 0), rm.f(a.get('time', 0), 1),
			 rm.f(a.get('self', 0), 1), rm.f(per_s(c, a.get('self', 0)), 2)]
			for (fn, kind), a in sorted(g.items(), key=lambda kv: -kv[1].get('self', 0))[:25]]
	return ('**Named density functions** (deep, launch switch `%s`, %s, `DensityFunctionStats`; time includes the named '
			'functions inside, self leaves them out)\n\n' % (DENSITY_SWITCH, timed_note(list(g.values())))
			+ rm.table(['function', 'kind', 'mod', 'calls', 'values', 'ms', 'self ms', 'self ms/s'], rows))


def render_worldgen(c):
	out = []
	body = [statuses(c), queues(c),
			ranked(c, 'FeatureStats', ['feature', 'dimension'], 'Placed features (top level of the features status)',
				   [('placed', 'placed')], mod_key='feature'),
			structures(c),
			ranked(c, 'CarverStats', ['carver', 'dimension'], 'Configured carvers', [('carved', 'carved')], mod_key='carver'),
			surface(c), biomes(c)]
	body = [b for b in body if b]
	if body:
		out.append('Normal level (worker and server threads, milliseconds summed over threads; not part of the server tick):\n')
		out += [b + '\n' for b in body]
	dbody = [b for b in (noise_parts(c), density_functions(c), deep_cost(c, ['NoiseRouterStats', 'DensityFunctionStats'])) if b]
	if dbody:
		out.append('Deep level:\n')
		out += [b + '\n' for b in dbody]
	return '\n'.join(out)


def render_lighting(c):
	out = []
	ev = c.pack('LightStats')
	if ev:
		g = agg(ev, ['dimension'])
		rows = []
		for (d,), a in sorted(g.items(), key=lambda kv: -kv[1].get('time', 0)):
			other = max(0.0, a.get('time', 0) - a.get('blockTime', 0) - a.get('skyTime', 0))
			rows.append([d, rm.f(a.get('batches', 0), 0), rm.f(per_s(c, a.get('tasks', 0)), 0), rm.f(per_s(c, a.get('time', 0)), 2),
						 rm.f(per_s(c, a.get('blockTime', 0)), 2), rm.f(per_s(c, a.get('skyTime', 0)), 2), rm.f(per_s(c, other), 2),
						 rm.f(a.get('longest', 0), 1), rm.f(a.get('queueMax', 0), 0)])
		out.append('Normal level (the light engine runs its batches on a worker; ms per second of the window):\n')
		out.append('**Light engine per dimension** (measured, every batch, `LightStats`; tasks = chunk lighting, block checks '
				   'and section updates queued)\n\n' + rm.table(
					   ['dimension', 'batches', 'tasks/s', 'ms/s', 'block ms/s', 'sky ms/s', 'tasks ms/s', 'longest batch ms',
						'longest queue'], rows))
	ce = c.pack('LightCause')
	if ce:
		g = agg(ce, ['block', 'dimension'])
		rows = [[b, d, ns(b), rm.f(a.get('calls', 0), 0), rm.f(per_s(c, a.get('calls', 0)), 1)]
				for (b, d), a in sorted(g.items(), key=lambda kv: -kv[1].get('calls', 0))[:20]]
		out.append('Deep level:\n')
		out.append('**Block changes that queued a light check** (deep, every call, `LightCause`: the block placed by '
				   '`Level.setBlock`)\n\n' + rm.table(['block', 'dimension', 'mod', 'checks', 'per s'], rows))
	return '\n'.join(out)


def sampled_density(c):
	"""Worker samples by the innermost density function class on the stack (the normal level's noise detail)."""
	n = 0
	by = collections.Counter()
	synth = 0
	for t, th, sid in c.samples:
		if not (c.lo <= t <= c.hi) or pr.thread_group(th) != WORKER:
			continue
		n += 1
		frames, _ = (c.stacks or {}).get(sid, ([], False))
		cls = None
		hit_synth = False
		for fr in frames:
			k = fr.partition('#')[0]
			if k.startswith(NOISE_CLASS):
				hit_synth = True
				continue
			if k.startswith(DENSITY_CLASS) or 'densityfunction' in k.lower():
				cls = k
				break
		if cls:
			by[cls] += 1
			synth += hit_synth
	if not n or not by:
		return ''
	inside = sum(by.values())
	rows = [[rm.short(k.replace('net.minecraft.world.level.levelgen.', ''), 70), rm.mod_of(c, k) or 'minecraft', rm.pct_ci(v, n)]
			for k, v in by.most_common(12)]
	return ('\nSampled: density functions (innermost density function class on the stack) in %s of worldgen worker samples, '
			'%s of them inside noise sampling (`levelgen.synth`):\n\n' % (rm.pct_ci(inside, n), rm.pct_ci(synth, inside))
			+ rm.table(['density function class', 'mod', 'share of worker samples'], rows))
